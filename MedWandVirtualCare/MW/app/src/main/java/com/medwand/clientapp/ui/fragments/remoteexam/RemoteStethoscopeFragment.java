package com.medwand.clientapp.ui.fragments.remoteexam;

import android.content.Context;
import android.content.DialogInterface;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbManager;
import android.media.AudioDeviceInfo;
import android.media.AudioManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.Html;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.arthenica.ffmpegkit.ReturnCode;
import com.medwand.clientapp.model.ExamType;
import com.medwand.clientapp.model.MWRecord;
import com.medwand.clientapp.R;
import com.medwand.clientapp.databinding.FragmentStethoscopeBinding;
import com.medwand.clientapp.model.MedWandStatusNaming;
import com.medwand.clientapp.ui.dialogs.GenericAlertDialog;
import com.medwand.clientapp.ui.fragments.sensors.BaseExamFragment;
import com.medwand.clientapp.ui.fragments.sensors.SelfExamFragment;
import com.medwand.clientapp.utility.Constants;
import com.medwand.clientapp.utility.FFmpegKitHelper;
import com.medwand.clientapp.utility.MWTutorial;
import com.medwand.clientapp.utility.UtilityManager;

import java.io.File;
import java.util.*;

import mw.medwandcomm.MedWandStatus;
import mw.medwandcomm.StethoscopeFilter;
import mw.stethoscopecomm.IMWStethoscope;
import mw.stethoscopecomm.MWStethoscopeObserver;

/**
 * Created by Yadrian Serrano Garcia on 8/18/20
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class RemoteStethoscopeFragment extends BaseExamFragment implements View.OnClickListener, IMWStethoscope {

    private FragmentStethoscopeBinding binding;
    private int pendingAction = 0;

    private List<Integer> helpImages;
    private int helpImagePosition;

    private boolean isStethoscopeConnected;
    private View.OnClickListener switchFilterPendingAction;
    private View.OnClickListener switchFilterFailAction;
    private boolean showHighVolumeAlert = false;
    private boolean showingVolumeAlert = false;

    private mw.stethoscopecomm.Controller stethoscopeComm;
    private MWRecord<String> currentMwRecord;
    private List<IMWStethoscope> stethoscopeInterfaces;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentStethoscopeBinding.inflate(inflater, container, false);

        setHasOptionsMenu(true);
        stethoscopeInterfaces = new ArrayList<>();
        initView();
        binding.setIsStethoscopeFound(true);
        remoteExamViewModel.getLiveSwitch().sendCommand("$cmd!ACK|StethoscopeFilter|Default");
        return binding.getRoot();
    }

    @Override
    public void initView() {
        super.initView();

        binding.setIsRemoteExam(true);
//        binding.setActiveFilter(StethoscopeFilter.Heart);

        if(binding.layoutCardViewInformation != null) {
            binding.layoutCardViewInformation.leftButtonContainer.setVisibility(View.GONE);
            binding.layoutCardViewInformation.rightButtonContainer.setVisibility(View.GONE);
            binding.layoutCardViewInformation.textViewCurrentImagePosition.setVisibility(View.GONE);
            binding.layoutCardViewInformation.buttonPrevious.setOnClickListener(this);
            binding.layoutCardViewInformation.buttonNext.setOnClickListener(this);
            binding.layoutCardViewInformation.buttonPlayVideo.setOnClickListener(this);
            binding.setShowPlayVideo(false);
            binding.setCurrentPosition(0);
            binding.setTotalImages(1);
            helpImages = new LinkedList<>();
            helpImages.add(R.drawable.ic_steth_1);
            helpImagePosition = 0;
            binding.layoutCardViewInformation.imageTutorial.setImageResource(helpImages.get(helpImagePosition));
            binding.layoutCardViewInformation.textViewHelpText.setText(Html.fromHtml(getString(R.string.tutorial_stethoscope_default)));
        }

        binding.mwAudio.cleanAmplitude(Constants.START_LISTENING);

        resumingFirstTime = true;

        if(examRecordViewModel.getPatientRecord() == null || examRecordViewModel.getPatientRecord().getStethoscopeRecords() == null)
            binding.setRecordingCount(0);
        else
            binding.setRecordingCount(examRecordViewModel.getPatientRecord().getStethoscopeRecords().size());
        checkMedWandAvailable();
    }

    @Override
    public void onCreateOptionsMenu(@NonNull Menu menu, @NonNull MenuInflater inflater) {}

    @Override
    public View getCurrentView() {
        return binding.getRoot();
    }

    public void onMaxAmplitudeChange(double amplitude) {
        if(getActivity() == null)
            return;
            getActivity().runOnUiThread(()->{
                binding.mwAudio.updateAmplitude((float) amplitude);
            });
    }

    @Override
    public void onStopPlaying() {}

    @Override
    public void onStreamingAudio(byte[] bytes, int i, int i1) {
        if (stethoscopeInterfaces == null) return;
        for (IMWStethoscope stethoscopeInterface : stethoscopeInterfaces) {
            stethoscopeInterface.onStreamingAudio(bytes, i, i1);
        }
    }

    public void resetStethoscopeSensitivity(){
        medWandSession.setStethoscopeSensitivity(0);
//        try{
////            if(UtilityManager.medWandCommV2 != null)
////                UtilityManager.medWandCommV2.SetStethoscopeSensitivity(0); // resetting stethoscope sensitivity to avoid ear damage
////            binding.seekBarMedWandVolume.setProgress(0);
//        }catch (Exception ex){}
    }

    @Override
    public int getTutorialType() {
        return MWTutorial.STETHOSCOPE;
    }

    @Override
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.buttonPrevious: {
                if (helpImagePosition > 0)
                    helpImagePosition--;
                if(binding.layoutCardViewInformation != null)
                    binding.layoutCardViewInformation.imageTutorial.setImageResource(helpImages.get(helpImagePosition));
                break;
            }
            case R.id.buttonNext: {
                if (helpImagePosition < helpImages.size() - 1)
                    helpImagePosition++;
                if(binding.layoutCardViewInformation != null)
                    binding.layoutCardViewInformation.imageTutorial.setImageResource(helpImages.get(helpImagePosition));

                break;
            }
            case R.id.buttonPlayVideo:{}
        }
    }

    public File initRemoteRecording(){
        File recordStethoscopePath = stethoscopeComm.startRecordingAudio();
        getActivity().runOnUiThread(()->{
            if(recordStethoscopePath != null) {
                initPatientRecord();
                String filterName = medWandSession.getActiveFilter().name();
                if(filterName.equalsIgnoreCase("Bowel")) filterName = Constants.STETHOSCOPE_FILTER_ABDOMINAL;

                examRecordViewModel.getPatientRecord().setTotalStethoscopeRecords(examRecordViewModel.getPatientRecord().getTotalStethoscopeRecords() + 1);

                MWRecord<String> mwRecord = new MWRecord<>();
                Date currentDate = Calendar.getInstance().getTime();
                mwRecord.setId(examRecordViewModel.getPatientRecord().getTotalStethoscopeRecords() + "");
                mwRecord.setMode(filterName);
                mwRecord.setDate(currentDate);
                mwRecord.setData(recordStethoscopePath.getAbsolutePath());
                mwRecord.setName("Stethoscope " + mwRecord.getMode() + " " + String.format("%03d", Integer.parseInt(mwRecord.getId()) ));

                currentMwRecord = mwRecord;
                examRecordViewModel.getPatientRecord().getStethoscopeRecords().add(mwRecord);
                examRecordViewModel.getPatientRecord().StethoscopeDeviceInfo = medWandSession.getMedWandDeviceInformation();

                updateMedWandStatus(MedWandStatusNaming.RECORDING);
            }
        });
        return recordStethoscopePath;
    }

    public void updateRecordingCount(){
        int recordingCount = examRecordViewModel.getPatientRecord().getStethoscopeRecords().size();
        binding.setRecordingCount(recordingCount);
    }

    public void stopRemoteRecording(){
        binding.mwAudio.cleanAmplitude(Constants.START_LISTENING);
        updateMedWandStatus( MedWandStatusNaming.SAVING);
        updateRecordingCount();
        stethoscopeComm.stopPlayingAudio();
        stethoscopeComm.stopRecordingAudio();
        binding.mwAudio.cleanAmplitude(Constants.START_LISTENING);
        stethoscopeComm.startStreamingAudio();

        if(currentMwRecord != null){
            String command = "$status!" + getString(R.string.state_connected) + " - <FILTER>|false";
            String filterName = medWandSession.getActiveFilter().name();
            if(filterName.equalsIgnoreCase("bowel"))
                filterName = "Abdomen";
            command = command.replaceAll("<FILTER>", filterName);
            String commandFinal = command;

            FFmpegKitHelper.convert(currentMwRecord.getData(), fFmpegSession -> {
                ReturnCode returnCode = fFmpegSession.getReturnCode();
                remoteExamViewModel.getLiveSwitch().sendCommandData(commandFinal);
                SystemClock.sleep(1000);
                remoteExamViewModel.getLiveSwitch().sendCommand("$cmd!ACK|RecordStop|<" + currentMwRecord.getId() + "," + currentMwRecord.getMode() + ">");
                remoteExamViewModel.savingComplete();
                if (returnCode.isValueSuccess()) {
                    if (examRecordViewModel != null && examRecordViewModel.getPatientRecord() != null && examRecordViewModel.getPatientRecord().getStethoscopeRecords() != null)
                        binding.setRecordingCount(examRecordViewModel.getPatientRecord().getStethoscopeRecords().size());
                } else {
                    // Conversion failed - remove that recording
                    medWandViewModel.getMWLogInstance().error(UtilityManager.getCurrentMethodName(),null, "FFmpegKitHelper.convert() failed");
                    examRecordViewModel.getPatientRecord().getStethoscopeRecords().remove(currentMwRecord);
                }
                currentMwRecord = null;
                sensorIsBusy = false;
            });
        }
    }

    @Override
    public void onMedWandReady() {
        super.onMedWandReady();
        if (!isStethoscopeFound()) {
            binding.setIsStethoscopeFound(false);
            if(switchFilterFailAction != null){
                switchFilterFailAction.onClick(null);
                switchFilterFailAction = null;
                switchFilterPendingAction = null;
            }
            updateMedWandStatus(MedWandStatusNaming.NOT_FOUND);
        } else if (!isStethoscopeConnected) {
            remoteExamViewModel.getLiveSwitch().setMwStethoscopeInterfaces(stethoscopeInterfaces);
            remoteExamViewModel.startStethoscope();
            initializeStethoscope();
            isStethoscopeConnected = true;
        }

        if(switchFilterPendingAction != null){
            switchFilterPendingAction.onClick(null);
            switchFilterPendingAction = null;
            switchFilterFailAction = null;
        }
    }

    @Override
    public void StatusChanged(MedWandStatus medWandStatus) {
        super.StatusChanged(medWandStatus);
//        if(medWandStatus == MedWandStatus.Ready){
//            if (!isStethoscopeFound()) {
//                binding.setIsStethoscopeFound(false);
//                if(switchFilterFailAction != null){
//                    switchFilterFailAction.onClick(null);
//                    switchFilterFailAction = null;
//                    switchFilterPendingAction = null;
//                }
//                updateMedWandStatus(MedWandStatusNaming.NOT_FOUND);
//            } else if (!isStethoscopeConnected) {
//                remoteExamViewModel.getLiveSwitch().setMwStethoscopeInterfaces(stethoscopeInterfaces);
//                remoteExamViewModel.startStethoscope();
//                initializeStethoscope();
//                isStethoscopeConnected = true;
//            }
//
//            if(switchFilterPendingAction != null){
//                switchFilterPendingAction.onClick(null);
//                switchFilterPendingAction = null;
//                switchFilterFailAction = null;
//            }
//
//        }
    }

    public void initializeStethoscope(){
        try {
            stethoscopeComm = medWandSession.getStethoscopeComm(getContext());
            //stethoscopeComm.setInputGain(0);
            new Handler(Looper.getMainLooper()).post(() -> {
                // Must create this observer on the main thread or else an Exception is thrown
                new MWStethoscopeObserver(stethoscopeComm, this, getLifecycle());
            });
        } catch (Exception e) {
            Log.e("StethoscopeFragment", e.getMessage());
        }

        if(stethoscopeComm.isDeviceSupported() == false){
            getActivity().runOnUiThread(()-> {
                binding.buttonHeart.setEnabled(false);
                binding.buttonLung.setEnabled(false);
                binding.buttonBowel.setEnabled(false);
            });
        }

        //UtilityManager.medWandCommV2.StethoscopeFilter(StethoscopeFilter.Default);
        medWandSession.setStethoscopeFilter(StethoscopeFilter.Default);

        AudioManager audioManager = (AudioManager) getContext().getSystemService(Context.AUDIO_SERVICE);

        getActivity().runOnUiThread(()-> {
            binding.seekBarMedWandVolume.setMax(36);
            binding.seekBarMedWandVolume.setProgress(0);
            resetStethoscopeSensitivity();
            binding.seekBarMasterVolume.setMax(stethoscopeComm.getMaxVolume());
            binding.seekBarMasterVolume.setProgress(audioManager.getStreamVolume(AudioManager.STREAM_MUSIC));
            sensorIsBusy = false;
        });
    }

    public void changeStethoscopeFilter(StethoscopeFilter stethoscopeFilter) {
        if (stethoscopeFilter.equals(StethoscopeFilter.Default)) {
            stopStethoscope();
            resetStethoscopeSensitivity();
            updateMedWandStatus(MedWandStatusNaming.NO_STARTED);
            return;
        }
        if(!isMedWandInitialized()){
            updateMedWandStatus(MedWandStatusNaming.CONNECTING);
            connectToMedWandDevice();
            //pendingEvent = R.id.buttonHeart;
            return;
        }
        else if(stethoscopeComm == null) onMedWandReady(); //StatusChanged(MedWandStatus.Ready);
        if(!isStethoscopeFound()) {
            binding.setIsStethoscopeFound(false);
            updateMedWandStatus(MedWandStatusNaming.NOT_FOUND);
            return;
        }
        if(medWandSession.getActiveFilter() != stethoscopeFilter) { //|| !binding.buttonRecord.isEnabled()
            //stopRecording(); we don't have this UI here
            resetStethoscopeSensitivity();
            SelfExamFragment.sensorButtonsEnabled = false;
            binding.setEnableReviewButton(false);
            //UtilityManager.medWandCommV2.StethoscopeFilter(stethoscopeFilter);
            medWandSession.setStethoscopeFilter(stethoscopeFilter);
            updateMedWandStatus(MedWandStatusNaming.CONNECTED_OSCOPES);
            if((UtilityManager.examType == ExamType.PATIENT || UtilityManager.examType == ExamType.LOCAL) && UtilityManager.getMWSettings().isAutoPlayVideoStethoscope()) {
                //showTutorialDialog(MWTutorial.STETHOSCOPE_HEART, (v1)->{ stethoscopeComm.startStreamingAudio();});
            }
            else stethoscopeComm.startStreamingAudio();
            binding.seekBarMedWandVolume.setEnabled(stethoscopeComm.isDeviceSupported());
            binding.seekBarMasterVolume.setEnabled(stethoscopeComm.isDeviceSupported());
            sensorIsBusy = false;
        }
    }

    public void stopStethoscope(){
        //if(UtilityManager.medWandCommV2 != null) UtilityManager.medWandCommV2.StethoscopeFilter(StethoscopeFilter.Default);
        medWandSession.setStethoscopeFilter(StethoscopeFilter.Default);
        try{
            if(stethoscopeComm != null) stethoscopeComm.stopStreamingAudio();
        }catch (Exception exception){
            exception.printStackTrace();
        }
        new Handler(Looper.getMainLooper()).postDelayed(()->{
            if(getActivity() != null) binding.mwAudio.cleanAmplitude(Constants.START_LISTENING);
        }, 200);
        SelfExamFragment.sensorButtonsEnabled = true;
        sensorIsBusy = false;
    }
    public boolean isMedWandInitialized(){
        return medWandSession.isMedWandAttached() && (medWandSession.getMedWandStatus() == MedWandStatus.Connected || medWandSession.getMedWandStatus() == MedWandStatus.Ready || medWandSession.getMedWandStatus() == MedWandStatus.Reading || medWandSession.getMedWandStatus() == MedWandStatus.Starting);
    }

    @Override
    public void notifyMedWandAvailable() {
        if(!isRemoteExam()) return;
        if (isNavigating) {
            remoteExamViewModel.getLiveSwitch().sendCommand("$cmd!ACK|Stethoscope");
            selfExamFragment.stopNavigationLock();
        }
        remoteExamViewModel.getLiveSwitch().sendCommand("$cmd!ACK|StethoscopeFilter|Default");
        remoteExamViewModel.getLiveSwitch().sendCommand("$status!|false");
        super.notifyMedWandAvailable();
    }

    @Override
    public void DeviceErrorReceived(Exception e) {
        super.DeviceErrorReceived(e);
//        getActivity().runOnUiThread(()->{
//
//            deviceNotFoundCounter++;
//            if(deviceNotFoundCounter > 3)
//            if(!binding.getMedwandStatus().equalsIgnoreCase(MedWandStatusNaming.NOT_FOUND.getNaming())) {
//                deviceNotFoundCounter = 0;
////                GenericAlertDialog customAlertDialog = new GenericAlertDialog(getActivity(), getString(R.string.device_not_found), getString(R.string.connection_error_troubleshooting),
////                        getString(R.string.ok), (v) -> {
////                    //updateMedWandStatus(MedWandStatusNaming.NOT_FOUND);
////                }, null, null);
//
//                updateMedWandStatus(MedWandStatusNaming.NOT_FOUND_WAITING_FOR_USER);
//                //customAlertDialog.show();
//                if(switchFilterFailAction != null){
//                    switchFilterFailAction.onClick(null);
//                    switchFilterFailAction = null;
//                    switchFilterPendingAction = null;
//                }
//                //UtilityManager.medWandCommV2 = null;
//                SelfExamFragment.sensorButtonsEnabled = true;
//                updateMedWandStatus(MedWandStatusNaming.NOT_FOUND);
//            }
//
//        });
    }

    @Override
    public void OnPermissionChanged(boolean permissionGranted) {
        super.OnPermissionChanged(permissionGranted);

        if(!permissionGranted)
            getActivity().runOnUiThread(()-> {
                if(switchFilterFailAction != null){
                    switchFilterFailAction.onClick(null);
                    switchFilterFailAction = null;
                    switchFilterPendingAction = null;
                }
            });
    }

    public void savingComplete() {
        if (lastMedWandStatusNaming == MedWandStatusNaming.RECORDING)
            binding.setMedwandStatus(getString(R.string.state_connected));
    }

    public void updateMedWandStatus(MedWandStatusNaming medWandStatusNaming){
        if(medWandStatusNaming == MedWandStatusNaming.NO_STARTED && lastMedWandStatusNaming == MedWandStatusNaming.PERMISSION_DENIED) return;
        if (medWandStatusNaming != MedWandStatusNaming.SAVING) lastMedWandStatusNaming = medWandStatusNaming;

        String statusName = medWandStatusNaming.getNamingStatus();

        String localStatusName = medWandStatusNaming.getNaming();
        if(medWandSession.isMedWandAttached() && medWandStatusNaming != MedWandStatusNaming.PERMISSION_DENIED){
            String filterName = medWandSession.getActiveFilter().name();
            if(filterName.equalsIgnoreCase("bowel"))
                filterName = "Abdomen";
            statusName = statusName.replaceAll("<FILTER>", filterName);
            localStatusName = localStatusName.replaceAll("<FILTER>", filterName);
        }

        binding.setMedwandStatus(localStatusName);
        remoteExamViewModel.getLiveSwitch().sendCommandData("$status!" + statusName);
    }

    @Override
    public void onResume() {
        super.onResume();

        if(lastMedWandStatusNaming == null || lastMedWandStatusNaming != MedWandStatusNaming.PERMISSION_REQUESTED) {
            if(resumingFirstTime) updateMedWandStatus( MedWandStatusNaming.NO_STARTED);
            resumingFirstTime = false;
        }
    }

    public void stethoscopeConnectToDevice(View.OnClickListener pendingAction, View.OnClickListener failAction, StethoscopeFilter newFilter){
        this.switchFilterPendingAction = pendingAction;
        this.switchFilterFailAction = failAction;
        updateMedWandStatus( MedWandStatusNaming.CONNECTING);
        connectToMedWandDevice();
    }

    public void setStethoscopeConnected(boolean stethoscopeConnected) {
        this.isStethoscopeConnected = stethoscopeConnected;
    }

    @Override
    public void OnDeviceDetached() {
        super.OnDeviceDetached();
        if (isRemoteExam()) {
            remoteExamViewModel.getLiveSwitch().sendCommand("$cmd!ACK|StethoscopeFilter|Default");
            remoteExamViewModel.getLiveSwitch().sendCommand("$status!|false");
        }
        if(getActivity() != null && lastMedWandStatusNaming != MedWandStatusNaming.NO_STARTED)
            stopStethoscope();
        else {
            switchFilterFailAction = null;
            switchFilterPendingAction = null;
            //disconnectFromMedWandDevice(); handled in MedWandSession
        }
        isStethoscopeConnected = false;
    }

    @Override
    public void onDoctorLeftTheExam(View.OnClickListener onClickListenerCallback) {
        super.onDoctorLeftTheExam(onClickListenerCallback);
        stopStethoscope();
        remoteExamViewModel.stopStethoscope(null);
        examRecordViewModel.getPatientRecord().getStethoscopeRecords().remove(currentMwRecord);
    }

    public void setStethoscopeSensitivity(int volNum) {

        float percent85 = 30.06f;
        if(volNum >= percent85) {
            if (showHighVolumeAlert == false) {
                if (showingVolumeAlert == false) {
                    showingVolumeAlert = true;
                    UtilityManager.showAlert(getActivity(), getString(R.string.stethoscope_title), getString(R.string.high_volume_warning), getString(R.string.ok), new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialogInterface, int i) {
                            showingVolumeAlert = false;
                        }
                    });
                }
            }
        }
        medWandSession.setStethoscopeSensitivity(volNum);
//        if(UtilityManager.medWandCommV2 != null) {
//            try {
//                UtilityManager.medWandCommV2.SetStethoscopeSensitivity(volNum);
//            } catch (Exception e) {}
//        }
    }

    public boolean isMedWandAttached() {
        return medWandSession.isMedWandAttached();
    }

    private boolean isStethoscopeFound() {
        int pID = 0xEAC1;
        int vID = 0x10C4;
        if(getContext() == null) return false;
        UsbManager usbManager = (UsbManager) getContext().getSystemService(Context.USB_SERVICE);
        HashMap<String, UsbDevice> deviceList = usbManager.getDeviceList();
        boolean foundWithUsbManager = false;
        UsbDevice usbDevice = null;
        if (deviceList != null && !deviceList.isEmpty()) {
            for (final UsbDevice device: deviceList.values() ) {
                if (device.getProductId() == pID && device.getVendorId() == vID){
                    usbDevice = device;
                    foundWithUsbManager = true;
                }
            }
        }
        if(!foundWithUsbManager) return false;

        AudioManager audioManager = (AudioManager) getContext().getSystemService(Context.AUDIO_SERVICE);
        for ( AudioDeviceInfo device : audioManager.getDevices(AudioManager.GET_DEVICES_INPUTS)) {
            String productName = device.getProductName().toString();
            String deviceString = "Audio Manager Device Found - productName:" + productName + " id:" + device.getId() + " address:" + device.getAddress() + " hashCode" + device.hashCode() + "toString:" + device.toString();
            medWandViewModel.getMWLogInstance().debug(UtilityManager.getCurrentMethodName(), "", deviceString);
            if (productName.contains(usbDevice.getProductName())) return true;
        }
        return false;
    }
}
