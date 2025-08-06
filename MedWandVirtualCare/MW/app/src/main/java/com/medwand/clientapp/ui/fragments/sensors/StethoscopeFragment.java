package com.medwand.clientapp.ui.fragments.sensors;

import android.content.Context;
import android.content.DialogInterface;
import android.content.pm.PackageManager;
import android.database.ContentObserver;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbManager;
import android.media.AudioDeviceInfo;
import android.media.AudioManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.Html;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.SeekBar;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.Observer;

import com.arthenica.ffmpegkit.ReturnCode;
import com.medwand.clientapp.databinding.FragmentStethoscopeBinding;
import com.medwand.clientapp.model.ExamType;
import com.medwand.clientapp.model.MWRecord;
import com.medwand.clientapp.model.MedWandStatusNaming;
import com.medwand.clientapp.ui.dialogs.GenericAlertDialog;
import com.medwand.clientapp.ui.fragments.summary.StethoscopeRecordFragment;
import com.medwand.clientapp.R;
import com.medwand.clientapp.ui.dialogs.GenericFullScreenDialog;
import com.medwand.clientapp.utility.*;

import mw.medwandcomm.MedWandStatus;
import mw.medwandcomm.StethoscopeFilter;
import mw.stethoscopecomm.MWStethoscopeObserver;
import mw.stethoscopecomm.Controller;
import mw.stethoscopecomm.IMWStethoscope;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;

/**
 * Created by Yadrian Serrano Garcia on 8/18/20
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class StethoscopeFragment extends BaseExamFragment implements IMWStethoscope, View.OnClickListener, CompoundButton.OnCheckedChangeListener, Observer<Integer>, SeekBar.OnSeekBarChangeListener {

    protected FragmentStethoscopeBinding binding;
    private mw.stethoscopecomm.Controller stethoscopeComm;
    private int pendingAction = 0;
    private List<Integer> helpImages;
    private int helpImagePosition;
    private SettingsContentObserver settingsContentObserver;
    private static final int MAX_TIMER_SECONDS = 30;
    private boolean isPlayingVideo;
    private boolean showHighVolumeAlert = false;
    private boolean showingVolumeAlert = false;
    private int pendingEvent;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentStethoscopeBinding.inflate(inflater, container, false);

        examViewModel.getLiveDataTimerCount().observe(getViewLifecycleOwner(), this);

        binding.setIsReading(false);

        setHasOptionsMenu(true);

        initView();

        binding.buttonRecord.setEnabled(false);

        binding.setIsStethoscopeFound(true);

        return binding.getRoot();
    }

    public void initializeStethoscope(){
        try {
            //stethoscopeComm = new mw.stethoscopecomm.Controller(getContext(), UtilityManager.medWandCommV2);
            stethoscopeComm = medWandSession.getStethoscopeComm(getContext());
            //stethoscopeComm.setInputGain(0);

            new Handler(Looper.getMainLooper()).post(() -> {
                // Must create this observer on the main thread or else an Exception is thrown
                new MWStethoscopeObserver(stethoscopeComm, this, getLifecycle());
            });
            //new MWStethoscopeObserver(stethoscopeComm, this, getLifecycle());
        } catch (Exception e) {
            //Log.e("StethoscopeFragment", e.getMessage());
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
//            binding.seekBarMedWandVolume.setMax((int) (stethoscopeComm.MAX_INPUT_GAIN * 10));
            binding.seekBarMedWandVolume.setMax(36);
            binding.seekBarMedWandVolume.setProgress(0);
            resetStethoscopeSensitivity();
//            binding.seekBarMedWandVolume.setProgress((int) (stethoscopeComm.getInputGain() * 10));
            binding.seekBarMasterVolume.setMax(stethoscopeComm.getMaxVolume());
            binding.seekBarMasterVolume.setProgress(audioManager.getStreamVolume(AudioManager.STREAM_MUSIC));

            updateCurrentState();

            updateButtonRecordStatus();

            onClick(null);

            sensorIsBusy = false;
        });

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
//                String deviceString = "USB Manager Device Found - productName:" + device.getProductName() + " pID:" + device.getProductId() + " vID:" + device.getVendorId() + " deviceID:" + device.getDeviceId()
//                        + " manufacturerName:" + device.getManufacturerName() + " serialNumber:" + device.getSerialNumber() + " version:" + device.getVersion() + " hashCode:" + device.hashCode() + " deviceName:" + device.getDeviceName() + " toString:" + device.toString();
//                medWandViewModel.getMWLogInstance().debug(UtilityManager.getCurrentMethodName(), "", deviceString);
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

    public void resetStethoscopeSensitivity(){
        try{
//            if(UtilityManager.medWandCommV2 != null)
//                UtilityManager.medWandCommV2.SetStethoscopeSensitivity(0); // resetting stethoscope sensitivity to avoid ear damage
            medWandSession.setStethoscopeSensitivity(0);
            binding.seekBarMedWandVolume.setProgress(0);
        }catch (Exception ex){}
    }

    @Override
    public void initView() {
        medWandViewModel.getMWLogInstance().verbose(UtilityManager.getCurrentMethodName(), "", "");
        super.initView();

        settingsContentObserver = new SettingsContentObserver(getContext(), new Handler(Looper.getMainLooper()));

        binding.setIsRecording(false);
        binding.setEnableReviewButton(true);

        binding.buttonDefault.setOnClickListener(this);
        binding.buttonHeart.setOnClickListener(this);
        binding.buttonLung.setOnClickListener(this);
        binding.buttonBowel.setOnClickListener(this);



        binding.buttonRecord.setOnCheckedChangeListener(this);
        isPlayingVideo = true;


        binding.setActiveFilter(StethoscopeFilter.Default);

        if(binding.layoutCardViewInformation != null) {
            binding.layoutCardViewInformation.leftButtonContainer.setVisibility(View.GONE);
            binding.layoutCardViewInformation.rightButtonContainer.setVisibility(View.GONE);
            binding.layoutCardViewInformation.textViewCurrentImagePosition.setVisibility(View.GONE);
            binding.layoutCardViewInformation.buttonPrevious.setOnClickListener(this);
            binding.layoutCardViewInformation.buttonNext.setOnClickListener(this);
            binding.layoutCardViewInformation.buttonPlayVideo.setOnClickListener(this);
            binding.setCurrentPosition(0);
            binding.setTotalImages(1);
            helpImages = new LinkedList<>();
            helpImages.add(R.drawable.ic_steth_1);
            helpImagePosition = 0;
            binding.layoutCardViewInformation.imageTutorial.setImageResource(helpImages.get(helpImagePosition));
            binding.layoutCardViewInformation.textViewHelpText.setText(Html.fromHtml(getString(R.string.tutorial_stethoscope_default)));
        }

        binding.setShowPlayVideo(true);

        if(examRecordViewModel.getPatientRecord() == null || examRecordViewModel.getPatientRecord().getStethoscopeRecords() == null)
            binding.setRecordingCount(0);
        else
            binding.setRecordingCount(examRecordViewModel.getPatientRecord().getStethoscopeRecords().size());

        binding.helpButton.setOnClickListener((v)->{
            switch (binding.getActiveFilter()){
                case Default:
                    showTutorialDialog(MWTutorial.STETHOSCOPE);
                    break;
                case Heart:
                    showTutorialDialog(MWTutorial.STETHOSCOPE_HEART);
                    break;
                case Lungs:
                    showTutorialDialog(MWTutorial.STETHOSCOPE_LUNG);
                    break;
                case Bowel:
                    showTutorialDialog(MWTutorial.STETHOSCOPE_ABDOMINAL);
                    break;
            }
        });

        binding.textViewMedWandVolume.setText(getString(R.string.medwand_volume));


        binding.decreaseMasterVolume.setOnClickListener(this);
        binding.increaseMasterVolume.setOnClickListener(this);
        binding.decreaseMedWandVolume.setOnClickListener(this);
        binding.increaseMedWandVolume.setOnClickListener(this);
        binding.textViewMedWandVolume.setOnClickListener(this);
        binding.seekBarMasterVolume.setOnSeekBarChangeListener(this);
        binding.seekBarMedWandVolume.setOnSeekBarChangeListener(this);


        binding.seekBarMasterVolume.setEnabled(false);
        binding.seekBarMedWandVolume.setEnabled(false);

        binding.buttonReview.setOnClickListener(this);
        checkMedWandAvailable();
        // Auto-play video logic
        if(getResources().getBoolean(R.bool.isPhone) && !isRemoteExam() && !UtilityManager.displayedStethoscopeTutorial(getContext()) && UtilityManager.getMWSettings().isShowHelpInstructions()) {
            showTutorialDialog(MWTutorial.STETHOSCOPE);
            new Handler(Looper.getMainLooper()).postDelayed(()->{
                showVideoDialog();
            }, 60);
        }else{
            showVideoDialog();
        }
    }

    public Controller getStethoscopeComm() {
        return stethoscopeComm;
    }

    public FragmentStethoscopeBinding getBinding() {
        return binding;
    }

    private void showVideoDialog() {
        if((UtilityManager.examType == ExamType.PATIENT || UtilityManager.examType == ExamType.DEMO_MODE) && UtilityManager.getMWSettings().isAutoPlayVideoStethoscope()){
            UtilityManager.showVideoDialog(getActivity(), MWTutorial.STETHOSCOPE, (v)->{
                isPlayingVideo = false;
            }, binding.getRoot());
        }
    }

    public void updateButtonRecordStatus(){
        binding.buttonRecord.setEnabled(stethoscopeComm != null && medWandSession.isMedWandAttached() && stethoscopeComm.isDeviceSupported() && medWandSession.getActiveFilter() != null && medWandSession.getActiveFilter() != StethoscopeFilter.Default);
    }

    public void updateCurrentState(){
        if(!medWandSession.isMedWandAttached()){
            binding.setCurrentState("Default");
            return;
        }
        String prefix = getString(R.string.listening);
        String suffix = getString(R.string.heart);

        if(binding.getIsRecording())
            prefix = getString(R.string.recording);

        switch (medWandSession.getActiveFilter()){
            case Heart: {
                suffix = getString(R.string.heart);
                break;
            }
            case Lungs: {
                suffix = getString(R.string.lungs);
                break;
            }
            case Bowel: {
                suffix = getString(R.string.bowel);
                break;
            }
        }

        binding.setCurrentState(prefix + " " + suffix);
    }

    @Override
    public void onCreateOptionsMenu(@NonNull Menu menu, @NonNull MenuInflater inflater) {
//        inflater.inflate(R.menu.stethoscope_menu, menu);
//        super.onCreateOptionsMenu(menu, inflater);
    }

    @Override
    public View getCurrentView() {
        return binding.getRoot();
    }

    @Override
    public void onResume() {
        super.onResume();
//        stethoscopeComm.registerListener(this);

        pendingAction = Constants.START_LISTENING;
        if(UtilityManager.checkAudioPermission(this) && medWandSession.isMedWandAttached() && stethoscopeComm != null && medWandSession.isMedWandConnected() && stethoscopeComm.isDeviceSupported() && !isPlayingVideo) {
            stethoscopeComm.startStreamingAudio();
        }

        getContext().getContentResolver().registerContentObserver(android.provider.Settings.System.CONTENT_URI, true, settingsContentObserver);


        if(selfExamFragment != null)
            selfExamFragment.updateLoadingPage(false);
        // Stop Navigation Lock
        if (selfExamFragment != null && !isRemoteExam()) selfExamFragment.stopNavigationLock();
    }

    @Override
    public void onPause() {
        super.onPause();
//        stethoscopeComm.unregisterListener(this);
        if (binding.getIsRecording()) binding.buttonRecord.setChecked(true);
//        onClick(binding.buttonDefault);
//        if(stethoscopeComm != null) {
//            stethoscopeComm.stopStreamingAudio();
//            getContext().getContentResolver().unregisterContentObserver(settingsContentObserver);
//            stop();
//        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {

        if(medWandSession.isMedWandAttached() || stethoscopeComm == null) return;

        if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            switch (pendingAction){
                case Constants.START_LISTENING:
                    if(medWandSession.isMedWandConnected() && stethoscopeComm.isDeviceSupported() && !isPlayingVideo)
                        stethoscopeComm.startStreamingAudio();
                    break;
                case Constants.START_RECORDING:
                    if(stethoscopeComm.isDeviceSupported())
                    record();
                    break;
                case Constants.START_PLAYING:
                    play();
                    break;
            }

            if(pendingAction == Constants.START_LISTENING && stethoscopeComm.isDeviceSupported() && !isPlayingVideo){
                stethoscopeComm.startStreamingAudio();
            }
        }  else {
            if(requestCode == Constants.REQUEST_AUDIO_PERMISSION) {
                hideDialog();
                selfExamFragment.switchToHome(null);
                UtilityManager.showSnackbar(getActivity(), getCurrentView(), getString(R.string.audio_permission_required), MWSnackbar.NOTIFICATION);
            }
            if(requestCode == Constants.REQUEST_STORAGE_PERMISSION)
                UtilityManager.showSnackbar(getActivity(), getCurrentView(), getString(R.string.storage_permission_required), MWSnackbar.NOTIFICATION);
        }

    }

    @Override
    public void onMaxAmplitudeChange(double amplitude) {
//        MWLog.e("UtilityManager.medWandCommV2.ActiveFilter " + UtilityManager.medWandCommV2.ActiveFilter);
        if(binding.getActiveFilter() != null && binding.getActiveFilter() != StethoscopeFilter.Default) {
            getActivity().runOnUiThread(() -> {
                binding.mwAudio.updateAmplitude((float) amplitude);
            });
        }
    }

    @Override
    public void onStopPlaying() {
        binding.setIsPlayingAudio(false);
    }

    public void onStreamingAudio(byte[] bytes, int i, int i1) {

    }

    private MWRecord<String> currentMwRecord;

    public void record(){
        if (sensorIsBusy) return;
        sensorIsBusy = true;
        pendingAction = Constants.START_RECORDING;
        if(UtilityManager.checkAudioPermission(this) && UtilityManager.checkStoragePermission(this) && medWandSession.isMedWandConnected()) {
            File path = stethoscopeComm.startRecordingAudio();
            if(path != null) {
                initPatientRecord();
                //String filterName = UtilityManager.medWandCommV2.ActiveFilter.name();
                String filterName = medWandSession.getActiveFilter().name();
                if(filterName.equalsIgnoreCase("Bowel")) filterName = Constants.STETHOSCOPE_FILTER_ABDOMINAL;


//                filterName = "Stethoscope-" + filterName + "-" + UtilityManager.formatDateDash(Calendar.getInstance().getTime());

                examRecordViewModel.getPatientRecord().setTotalStethoscopeRecords(examRecordViewModel.getPatientRecord().getTotalStethoscopeRecords() + 1);

                MWRecord<String> mwRecord = new MWRecord<>();
                Date currentDate = Calendar.getInstance().getTime();
                mwRecord.setId(examRecordViewModel.getPatientRecord().getTotalStethoscopeRecords() + "");
                mwRecord.setMode(filterName);
                mwRecord.setDate(currentDate);
                mwRecord.setData(path.getAbsolutePath());
                mwRecord.setName("Stethoscope " + mwRecord.getMode() + " " + String.format("%03d", Integer.parseInt(mwRecord.getId())));

                currentMwRecord = mwRecord;
                examRecordViewModel.getPatientRecord().getStethoscopeRecords().add(mwRecord);
                examRecordViewModel.getPatientRecord().StethoscopeDeviceInfo = medWandSession.getMedWandDeviceInformation();
            }
            binding.mwAudio.cleanAmplitude(Constants.START_RECORDING);
            stethoscopeComm.setMute(false);
            binding.setMute(stethoscopeComm.isMute());
            binding.setIsRecording(true);

            examViewModel.setIsStreaming(true);
            binding.setIsReading(true);
            examViewModel.getLiveDataTimerCount().setValue(0);
            examViewModel.startTimer(MAX_TIMER_SECONDS * 1000);
        }
        updateCurrentState();

        int recordingCount = 0;
        if(examRecordViewModel != null && examRecordViewModel.getPatientRecord() != null)
            recordingCount = examRecordViewModel.getPatientRecord().getStethoscopeRecords().size() - 1;
        if(recordingCount < 0)
            recordingCount = 0;
        binding.setRecordingCount(recordingCount);
    }

    public void play(){
        pendingAction = Constants.START_PLAYING;
        if(UtilityManager.checkAudioPermission(this) && UtilityManager.checkStoragePermission(this)) {
            stethoscopeComm.stopStreamingAudio();
            binding.mwAudio.cleanAmplitude(Constants.START_PLAYING);
            stethoscopeComm.startPlayingAudio();
            binding.setIsPlayingAudio(stethoscopeComm.isPlayingAudio());
            binding.setMute(stethoscopeComm.isMute());
        }
    }

    private void stop() {
        updateMedWandStatus(MedWandStatusNaming.SAVING);
        examViewModel.setIsStreaming(false);
        binding.setIsReading(false);
        boolean startStreamingAudio = stethoscopeComm.isRecordingAudio();
        stethoscopeComm.stopPlayingAudio();
        stethoscopeComm.stopRecordingAudio();
        binding.setIsRecording(false);
        binding.setIsFileRecorded(stethoscopeComm.isAudioRecorded());
        binding.setIsPlayingAudio(stethoscopeComm.isPlayingAudio());

        if(startStreamingAudio && UtilityManager.checkAudioPermission(this) && medWandSession.isMedWandAttached()) {
            binding.mwAudio.cleanAmplitude(Constants.START_LISTENING);
            stethoscopeComm.startStreamingAudio();
        }

        updateCurrentState();
        binding.setTimerCount(null);
        binding.buttonRecord.setEnabled(false);
        binding.seekBarMedWandVolume.setEnabled(false);
        binding.seekBarMasterVolume.setEnabled(false);

        if(currentMwRecord != null){
            FFmpegKitHelper.convert(currentMwRecord.getData(), fFmpegSession -> {
                ReturnCode returnCode = fFmpegSession.getReturnCode();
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
                new Handler(Looper.getMainLooper()).post(() -> {
                    binding.buttonRecord.setEnabled(true);
                    binding.seekBarMedWandVolume.setEnabled(true);
                    binding.seekBarMasterVolume.setEnabled(true);
                    if (binding.getActiveFilter() == StethoscopeFilter.Default) binding.setEnableReviewButton(true);
                    updateMedWandStatus(lastMedWandStatusNaming);
                });
            });
        }
    }

    private void audioCompleteStop() {
        if(stethoscopeComm == null) return;

        examViewModel.setIsStreaming(false);
        binding.setIsReading(false);
        stethoscopeComm.stopPlayingAudio();
        stethoscopeComm.stopStreamingAudio();
        stethoscopeComm.stopRecordingAudio();
        binding.setIsRecording(false);
        binding.setIsFileRecorded(stethoscopeComm.isAudioRecorded());
        binding.setIsPlayingAudio(stethoscopeComm.isPlayingAudio());

        updateCurrentState();
        binding.setTimerCount(null);
    }

    public void stopRecording(){
        if(stethoscopeComm == null) return;
        if(!stethoscopeComm.isRecordingAudio()) return;
        binding.buttonRecord.setChecked(true);
    }

    public boolean isMedWandInitialized(){
        return medWandSession.isMedWandAttached() && (medWandSession.getMedWandStatus() == MedWandStatus.Connected || medWandSession.getMedWandStatus() == MedWandStatus.Ready || medWandSession.getMedWandStatus() == MedWandStatus.Reading || medWandSession.getMedWandStatus() == MedWandStatus.Starting);
    }

    @Override
    public void onClick(View v) {

        int viewId = v == null ? pendingEvent : v.getId();

        switch (viewId){
            case R.id.buttonPrevious:{
                if(helpImagePosition > 0)
                    helpImagePosition --;
                if(binding.layoutCardViewInformation != null)
                    binding.layoutCardViewInformation.imageTutorial.setImageResource(helpImages.get(helpImagePosition));
                break;
            }
            case R.id.buttonNext:{
                if(helpImagePosition < helpImages.size() - 1)
                    helpImagePosition++;
                if(binding.layoutCardViewInformation != null)
                    binding.layoutCardViewInformation.imageTutorial.setImageResource(helpImages.get(helpImagePosition));

                break;
            }
            case R.id.buttonDefault:{
                if(sensorIsBusy) return;
                binding.setEnableReviewButton(true);

                stopStethoscope();
                resetStethoscopeSensitivity();
                updateMedWandStatus(MedWandStatusNaming.NO_STARTED);
                binding.setShowPlayVideo(true);
                break;
            }
            case R.id.buttonHeart:
                if(sensorIsBusy) return;
                if(binding.getActiveFilter() == StethoscopeFilter.Heart) return;
                binding.setShowPlayVideo(false);
                sensorIsBusy = true;

                if(!isMedWandInitialized()){
                    updateMedWandStatus(MedWandStatusNaming.CONNECTING);
                    connectToMedWandDevice();

                    pendingEvent = R.id.buttonHeart;
                    return;
                }else{
                    if(stethoscopeComm == null)
                        onMedWandReady();
                    //StatusChanged(MedWandStatus.Ready);
                }
                if(!isStethoscopeFound()) {
                    binding.setIsStethoscopeFound(false);
                    updateMedWandStatus(MedWandStatusNaming.NOT_FOUND);
                    return;
                }
                if(medWandSession.isMedWandConnected() && (medWandSession.getActiveFilter() != StethoscopeFilter.Heart || !binding.buttonRecord.isEnabled())) {
                    stopRecording();
                    resetStethoscopeSensitivity();
                    SelfExamFragment.sensorButtonsEnabled = false;
                    binding.setEnableReviewButton(false);
                    //UtilityManager.medWandCommV2.StethoscopeFilter(StethoscopeFilter.Heart);
                    medWandSession.setStethoscopeFilter(StethoscopeFilter.Heart);
                    if(binding.layoutCardViewInformation != null) {
                        binding.layoutCardViewInformation.imageTutorial.setImageResource(R.drawable.ic_stethdiagrammheart);
                        binding.layoutCardViewInformation.textViewHelpText.setText(Html.fromHtml(getString(R.string.tutorial_stethoscope_heart)));
                    }
                    updateButtonRecordStatus();
                    if((UtilityManager.examType == ExamType.PATIENT || UtilityManager.examType == ExamType.LOCAL) && UtilityManager.getMWSettings().isAutoPlayVideoStethoscope())
                        showTutorialDialog(MWTutorial.STETHOSCOPE_HEART, (v1)->{ stethoscopeComm.startStreamingAudio();});
                    else
                        stethoscopeComm.startStreamingAudio();
                    updateMedWandStatus(MedWandStatusNaming.CONNECTED);
                    binding.seekBarMedWandVolume.setEnabled(stethoscopeComm.isDeviceSupported());
                    binding.seekBarMasterVolume.setEnabled(stethoscopeComm.isDeviceSupported());
                    sensorIsBusy = false;
                }
                break;
            case R.id.buttonLung:
                if(sensorIsBusy) return;
                if(binding.getActiveFilter() == StethoscopeFilter.Lungs) return;
                binding.setShowPlayVideo(false);
                sensorIsBusy = true;

                if(!isMedWandInitialized()){
                    updateMedWandStatus(MedWandStatusNaming.CONNECTING);
                    connectToMedWandDevice();

                    pendingEvent = R.id.buttonLung;
                    return;
                }else{
                    if(stethoscopeComm == null)
                        onMedWandReady();
                    //StatusChanged(MedWandStatus.Ready);
                }
                if(!isStethoscopeFound()) {
                    binding.setIsStethoscopeFound(false);
                    updateMedWandStatus(MedWandStatusNaming.NOT_FOUND);
                    return;
                }
                if(medWandSession.isMedWandConnected() && (medWandSession.getActiveFilter() != StethoscopeFilter.Lungs || !binding.buttonRecord.isEnabled())) {
                    stopRecording();
                    resetStethoscopeSensitivity();
                    SelfExamFragment.sensorButtonsEnabled = false;
                    binding.setEnableReviewButton(false);
                    //UtilityManager.medWandCommV2.StethoscopeFilter(StethoscopeFilter.Lungs);
                    medWandSession.setStethoscopeFilter(StethoscopeFilter.Lungs);
                    if(binding.layoutCardViewInformation != null) {
                        binding.layoutCardViewInformation.imageTutorial.setImageResource(R.drawable.ic_stethdiagrammlungs);
                        binding.layoutCardViewInformation.textViewHelpText.setText(Html.fromHtml(getString(R.string.tutorial_stethoscope_lungs)));
                    }
                    updateButtonRecordStatus();
                    if((UtilityManager.examType == ExamType.PATIENT || UtilityManager.examType == ExamType.LOCAL) && UtilityManager.getMWSettings().isAutoPlayVideoStethoscope())
                        showTutorialDialog(MWTutorial.STETHOSCOPE_LUNG, (v1)->{ stethoscopeComm.startStreamingAudio();});
                    else
                        stethoscopeComm.startStreamingAudio();
                    updateMedWandStatus(MedWandStatusNaming.CONNECTED);
                    binding.seekBarMedWandVolume.setEnabled(stethoscopeComm.isDeviceSupported());
                    binding.seekBarMasterVolume.setEnabled(stethoscopeComm.isDeviceSupported());
                    sensorIsBusy = false;
                }
                break;
            case R.id.buttonBowel:
                if(sensorIsBusy) return;
                if(binding.getActiveFilter() == StethoscopeFilter.Bowel) return;
                binding.setShowPlayVideo(false);
                sensorIsBusy = true;

                if(!isMedWandInitialized()){
                    updateMedWandStatus(MedWandStatusNaming.CONNECTING);
                    connectToMedWandDevice();

                    pendingEvent = R.id.buttonBowel;
                    return;
                }else{
                    if(stethoscopeComm == null)
                        onMedWandReady();
                        //StatusChanged(MedWandStatus.Ready);
                }
                if(!isStethoscopeFound()) {
                    binding.setIsStethoscopeFound(false);
                    updateMedWandStatus(MedWandStatusNaming.NOT_FOUND);
                    return;
                }
                if(medWandSession.isMedWandConnected() && (medWandSession.getActiveFilter() != StethoscopeFilter.Bowel || !binding.buttonRecord.isEnabled())) {
                    stopRecording();
                    resetStethoscopeSensitivity();
                    SelfExamFragment.sensorButtonsEnabled = false;
                    binding.setEnableReviewButton(false);
                    //UtilityManager.medWandCommV2.StethoscopeFilter(StethoscopeFilter.Bowel);
                    medWandSession.setStethoscopeFilter(StethoscopeFilter.Bowel);
                    if(binding.layoutCardViewInformation != null) {
                        binding.layoutCardViewInformation.imageTutorial.setImageResource(R.drawable.ic_stethdiagramfabdominals);
                        binding.layoutCardViewInformation.textViewHelpText.setText(Html.fromHtml(getString(R.string.tutorial_stethoscope_abdominal)));
                    }
                    updateButtonRecordStatus();
                    if((UtilityManager.examType == ExamType.PATIENT || UtilityManager.examType == ExamType.LOCAL) && UtilityManager.getMWSettings().isAutoPlayVideoStethoscope())
                        showTutorialDialog(MWTutorial.STETHOSCOPE_ABDOMINAL, (v1)->{ stethoscopeComm.startStreamingAudio();});
                    else
                        stethoscopeComm.startStreamingAudio();
                    updateMedWandStatus(MedWandStatusNaming.CONNECTED);
                    binding.seekBarMedWandVolume.setEnabled(stethoscopeComm.isDeviceSupported());
                    binding.seekBarMasterVolume.setEnabled(stethoscopeComm.isDeviceSupported());
                    sensorIsBusy = false;
                }
                break;
            case R.id.decreaseMasterVolume:{
                increaseMasterVolume(false);
                break;
            }
            case R.id.increaseMasterVolume:{
                increaseMasterVolume(true);
                break;
            }
            case R.id.decreaseMedWandVolume:{
                increaseMedWandVolume(false);
                break;
            }
            case R.id.increaseMedWandVolume:{
                increaseMedWandVolume(true);
                break;
            }
            case R.id.buttonReview:{
                GenericFullScreenDialog customAlertDialog = new GenericFullScreenDialog(getActivity(), getString(R.string.review_stethoscope), new StethoscopeRecordFragment(), (v1)->{
                    binding.setRecordingCount(examRecordViewModel.getPatientRecord().getStethoscopeRecords().size());
                });
                customAlertDialog.show(getChildFragmentManager(),"dialog");
                break;
            }
            case R.id.buttonPlayVideo:{
                UtilityManager.showVideoDialog(getActivity(), MWTutorial.STETHOSCOPE, (v1)->{
                    if(stethoscopeComm != null && medWandSession.isMedWandAttached() && medWandSession.getActiveFilter() != StethoscopeFilter.Default) {
                        stethoscopeComm.startStreamingAudio();
                        isPlayingVideo = false;
                    }
                }, requireView());
                stopRecording();
                audioCompleteStop();
                return;
            }
            case R.id.textViewMedWandVolume:{
                handleSensitivityTap();
                break;
            }
//            case R.id.buttonStop:
//                stop();
//                break;
//            case R.id.buttonMute:
//                if(!binding.getIsPlayingAudio() && UtilityManager.medWandCommV2.IsConnected) {
//                    if(mwStethoscope.isMute()){
//                        binding.mwAudio.cleanAmplitude(Constants.START_LISTENING);
//                    }
//
//
//                    pendingAction = Constants.START_LISTENING;
//                    if(UtilityManager.checkAudioPermission(this)) {
//                        mwStethoscope.setMute(!binding.getMute());
//                        binding.setMute(mwStethoscope.isMute());
//                    }
//                }
//                break;
        }

//        if(UtilityManager.medWandCommV2 != null)
//            binding.setActiveFilter(UtilityManager.medWandCommV2.ActiveFilter);
        if(medWandSession.isMedWandAttached())
            binding.setActiveFilter(medWandSession.getActiveFilter());

        updateCurrentState();
    }

    @Override
    public void onCheckedChanged(CompoundButton compoundButton, boolean checked) {
        if(!checked){
            if(!stethoscopeComm.isRecordingAudio() && !stethoscopeComm.isPlayingAudio() && !sensorIsBusy) {
                record();
            }
        } else {
            stop();
        }
    }

    @Override
    public int getTutorialType() {
        return MWTutorial.STETHOSCOPE;
    }

    @Override
    public void onDetach() {
        super.onDetach();
        if(stethoscopeComm != null)
            stethoscopeComm.stopStreamingAudio();
    }

    @Override
    public void onChanged(Integer value) {
        int timerCount = MAX_TIMER_SECONDS - value;
        if(value != 0)
            binding.setTimerCount(timerCount);
        if(timerCount <= 0){
            stopRecording();
        }
    }

    public void increaseMasterVolume(boolean increase){
        int value = increase ? 1 : -1;
        binding.seekBarMasterVolume.setProgress(binding.seekBarMasterVolume.getProgress() + value);
    }

    public void increaseMedWandVolume(boolean increase){
        int value = increase ? 1 : -1;
        binding.seekBarMedWandVolume.setProgress(binding.seekBarMedWandVolume.getProgress() + value);
    }

    @Override
    public void onProgressChanged(SeekBar seekBar, int progress, boolean userAction) {
        AudioManager audioManager = (AudioManager) getContext().getSystemService(Context.AUDIO_SERVICE);
        switch (seekBar.getId()) {
            case R.id.seekBarMasterVolume: {
//                if(progress != audioManager.getStreamVolume(AudioManager.STREAM_MUSIC))
//                    audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, progress, 0);
                if(progress != stethoscopeComm.getVolume())
                    stethoscopeComm.setVolume(progress);
               break;
            }
            case R.id.seekBarMedWandVolume: {
                binding.textViewMedWandVolume.setText(getString(R.string.medwand_volume));

//                float calculatedInputGain = ((float)progress)/10.0f;
//                MWLog.e("PROGRESS " + progress +" INPUTGAIN " + calculatedInputGain);
//                stethoscopeComm.setInputGain(calculatedInputGain);

                int calculatedInputGain = progress;


//                try{
//                    String response = UtilityManager.medWandCommV2.SetStethoscopeSensitivitySync(progress);
//                    binding.setMedwandStatus("Send: " + progress + " Response: " + response);
//                }catch (Exception ex){
//                    MWLog.e(ex);
//                }

//                try{
//                    UtilityManager.medWandCommV2.SetStethoscopeSensitivity(progress);
//                }catch (Exception ex){}
                medWandSession.setStethoscopeSensitivity(progress);
                float percent85 = 30.06f;

//                float percent85 = mw.stethoscopecomm.Controller.MAX_INPUT_GAIN*85/100;
                if(calculatedInputGain >= percent85){
                    if(showHighVolumeAlert == false) {
                        if(showingVolumeAlert == false){
                            showingVolumeAlert = true;
                            UtilityManager.showAlert(getActivity(), getString(R.string.stethoscope_title), getString(R.string.high_volume_warning), getString(R.string.ok), new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface dialogInterface, int i) {
                                    showingVolumeAlert = false;
                                }
                            });
                        }
                    }

                    showHighVolumeAlert = true;
//                    CustomAlertDialog2 customAlertDialog = new CustomAlertDialog2(getActivity(), getString(R.string.stethoscope_title), getString(R.string.high_volume_warning), getString(R.string.ok), new View.OnClickListener() {
//                        @Override
//                        public void onClick(View view1) {
//
//                        }
//                    }, null, null);
//                    customAlertDialog.show();

                }else{
                    showHighVolumeAlert = false;
                }
//                audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, (progress * audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)) / 100, 0);
                if (isShowSensitivityEnabled) {
                    String sensitivityLabel = getString(R.string.medwand_volume) + "(" + progress + ")";
                    binding.textViewMedWandVolume.setText(sensitivityLabel);
                }
                break;
            }
        }
    }

    @Override
    public void onStartTrackingTouch(SeekBar seekBar) {

    }

    @Override
    public void onStopTrackingTouch(SeekBar seekBar) {

    }

    public class SettingsContentObserver extends ContentObserver {
        private AudioManager audioManager;

        public SettingsContentObserver(Context context, Handler handler) {
            super(handler);
            audioManager = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
        }

        @Override
        public boolean deliverSelfNotifications() {
            return false;
        }

        @Override
        public void onChange(boolean selfChange) {
            int currentVolume = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC);

            if(currentVolume != binding.seekBarMasterVolume.getProgress()) {
                binding.seekBarMasterVolume.setOnSeekBarChangeListener(null);
                binding.seekBarMasterVolume.setProgress(currentVolume);
                binding.seekBarMasterVolume.setOnSeekBarChangeListener(StethoscopeFragment.this);
            }
        }
    }

    @Override
    public void onMedWandReady() {
        super.onMedWandReady();
        SelfExamFragment.sensorButtonsEnabled = false;
        getActivity().runOnUiThread(()->{
            updateMedWandStatus( MedWandStatusNaming.CONNECTED );
        });
        initializeStethoscope();
        sensorIsBusy = false;
    }

    @Override
    public void onShowDeviceNotFoundDialog() {
        super.onShowDeviceNotFoundDialog();
    }

//    @Override
//    public void notifyMedWandAvailable() {
//        super.notifyMedWandAvailable();
//        if (isRemoteExam()) remoteExamViewModel.getLiveSwitch().sendCommand("$cmd!ACK|Stethoscope");
//    }

    @Override
    public void StatusChanged(MedWandStatus medWandStatus) {
        super.StatusChanged(medWandStatus);
        if(medWandStatus == MedWandStatus.Ready) updateMedWandStatus(MedWandStatusNaming.NO_STARTED);
    }

    @Override
    public void DeviceErrorReceived(Exception e) {
        super.DeviceErrorReceived(e);
    }

    @Override
    public void OnPermissionChanged(boolean permissionGranted) {
        super.OnPermissionChanged(permissionGranted);

        if(!permissionGranted)
            getActivity().runOnUiThread(()-> {
                updateMedWandStatus(MedWandStatusNaming.NO_STARTED);
                SelfExamFragment.sensorButtonsEnabled = true;
                sensorIsBusy = false;
            });
    }

    public void updateMedWandStatus(MedWandStatusNaming medWandStatusNaming){
        if(medWandStatusNaming == MedWandStatusNaming.NO_STARTED && lastMedWandStatusNaming == MedWandStatusNaming.PERMISSION_DENIED) return;
        if (medWandStatusNaming != MedWandStatusNaming.SAVING) lastMedWandStatusNaming = medWandStatusNaming;

        String statusName = medWandStatusNaming.getNaming();
        if(medWandSession.isMedWandAttached()){
            statusName = statusName.replaceAll("<FILTER>", medWandSession.getActiveFilter().name());
        }

        binding.setMedwandStatus(statusName);
        if(remoteExamViewModel != null && remoteExamViewModel.getLiveSwitch() != null)
            remoteExamViewModel.getLiveSwitch().sendCommandData("$status!" + statusName);

        if(medWandStatusNaming == MedWandStatusNaming.NOT_FOUND || medWandStatusNaming == MedWandStatusNaming.NO_STARTED){
            SelfExamFragment.sensorButtonsEnabled = true;
            sensorIsBusy = false;
        }
    }

    @Override
    public void OnDeviceDetached() {
        super.OnDeviceDetached();
        if(getActivity() != null && lastMedWandStatusNaming != MedWandStatusNaming.NO_STARTED)
            getActivity().runOnUiThread(()->{
                updateMedWandStatus(MedWandStatusNaming.DEVICE_DISCONNECTED);
                stopStethoscope();
            });
        else
        {
            stopStethoscope();
        }
        showMedWandNotFoundDialog();
    }

    public void stopStethoscope(){
//        if(UtilityManager.medWandCommV2 != null)
//            UtilityManager.medWandCommV2.StethoscopeFilter(StethoscopeFilter.Default);
        medWandSession.setStethoscopeFilter(StethoscopeFilter.Default);

        binding.setActiveFilter(StethoscopeFilter.Default);
        binding.buttonRecord.setEnabled(false);
        try{
            stopRecording();
            if(stethoscopeComm != null)
                stethoscopeComm.stopStreamingAudio();
        }catch (Exception exception){}
//        disconnectFromMedWandDevice();

        new Handler().postDelayed(()->{
            if(getActivity() != null)
            getActivity().runOnUiThread(()->{
                binding.mwAudio.cleanAmplitude(Constants.START_LISTENING);
            });
        }, 200);

        SelfExamFragment.sensorButtonsEnabled = true;
        sensorIsBusy = false;
    }

    @Override
    public void startStopStreaming(boolean startStreaming, boolean sleepMode) {
        super.startStopStreaming(startStreaming, sleepMode);
        if(!startStreaming){
//            binding.buttonDefault.callOnClick();

            stopStethoscope();
            resetStethoscopeSensitivity();
            binding.buttonRecord.setChecked(true);
            updateMedWandStatus(MedWandStatusNaming.NO_STARTED);
        }

    }

    private int sensitivityTapCounter = 0;
    private boolean isShowSensitivityEnabled = false;
    private long lastTapTime = 0;

    private void handleSensitivityTap() {
        sensitivityTapCounter++;
        if (sensitivityTapCounter == 1) {
            // Begin state
            lastTapTime = System.currentTimeMillis();
            return;
        }
        if (System.currentTimeMillis() - lastTapTime > 7000) {
            // Reset State
            lastTapTime = 0;
            sensitivityTapCounter = 0;
            return;
        }
        // Gesture Event
        if (sensitivityTapCounter >= 7) displaySensitivity();
    }
    private void displaySensitivity() {
        isShowSensitivityEnabled = true;
        int currentSensitivity = binding.seekBarMedWandVolume.getProgress();
        String sensitivityLabel = getString(R.string.medwand_volume) + "(" + currentSensitivity + ")";
        binding.textViewMedWandVolume.setText(sensitivityLabel);
    }
}
