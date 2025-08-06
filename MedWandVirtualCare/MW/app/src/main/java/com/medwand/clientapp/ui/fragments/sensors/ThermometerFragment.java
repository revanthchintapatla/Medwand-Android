package com.medwand.clientapp.ui.fragments.sensors;

import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.Looper;
import android.text.Html;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.Observer;

import com.medwand.clientapp.BuildConfig;
import com.medwand.clientapp.R;
import com.medwand.clientapp.databinding.FragmentThermometerBinding;
import com.medwand.clientapp.model.ExamType;
import com.medwand.clientapp.model.MedWandStatusNaming;
import com.medwand.clientapp.ui.dialogs.GenericAlertDialog;
import com.medwand.clientapp.utility.MWTutorial;
import com.medwand.clientapp.utility.UtilityManager;

import mw.medwandcomm.MWLifecycleObserver;
import mw.medwandcomm.MedWandReading;
import mw.medwandcomm.MedWandSensor;
import mw.medwandcomm.MedWandStatus;
import org.jetbrains.annotations.NotNull;

import java.util.Calendar;
import java.util.LinkedList;
import java.util.List;

/**
 * Created by Yadrian Serrano Garcia on 8/8/20
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class ThermometerFragment extends BaseExamFragment implements CompoundButton.OnCheckedChangeListener, View.OnClickListener, Observer<Integer> {

    private static final int MAX_TIMER_SECONDS = 10;
    private FragmentThermometerBinding binding;
    private List<Integer> helpImages;
    private int helpImagePosition;
    private boolean processingError;
    private CountDownTimer badStateTimer;
    private final int BAD_STATE_TIMEOUT = 5000;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentThermometerBinding.inflate(inflater, container, false);

        // TODO does this need to be replaced in MedWandSession?
//        if(UtilityManager.medWandCommV2 != null)
//            new MWLifecycleObserver(UtilityManager.medWandCommV2, this, getLifecycle());

        examViewModel.getLiveDataTimerCount().observe(getViewLifecycleOwner(), this);

        binding.setIsRemoteExam(isRemoteExam);
        binding.setIsReading(false);

        binding.setIsCelsius(examViewModel.isCelsius());
        binding.switchDegrees.setChecked(examViewModel.isCelsius());
        binding.switchContainer.setVisibility(UtilityManager.examType == ExamType.LOCAL ? View.VISIBLE : View.GONE);
        setHasOptionsMenu(true);
        binding.setTemperatureStatus(0);

        initView();

        if(examRecordViewModel.getPatientRecord() != null && examRecordViewModel.getPatientRecord().getMedWandReading() != null && examRecordViewModel.getPatientRecord().getMedWandReading().TempObject != null) {
            MedWandReading previousReading = new MedWandReading();
            previousReading.TempObject = examRecordViewModel.getPatientRecord().getMedWandReading().TempObject.split(";")[0];
            binding.setMedWandReading(previousReading);
            binding.setPreviousReading(previousReading);
        }

        return binding.getRoot();
    }

    @Override
    public void initView() {
        medWandViewModel.getMWLogInstance().verbose(UtilityManager.getCurrentMethodName(),"", "");
        super.initView();

        binding.buttonStart.setOnCheckedChangeListener(this);



//        if(examViewModel.getMedWandReading() != null)
//            binding.setMedWandReading(examRecordViewModel.getPatientRecord().getMedWandReading());

//        binding.switchDegrees.setOnClickListener(this);
        binding.switchDegrees.setOnCheckedChangeListener(this);
//        binding.setCurrentState(getString(R.string.no_captured));
        if(binding.layoutCardViewInformation != null) {
            binding.layoutCardViewInformation.buttonPrevious.setOnClickListener(this);
            binding.layoutCardViewInformation.buttonNext.setOnClickListener(this);
            helpImages = new LinkedList<>();
            helpImages.add(R.drawable.ic_thermometer_1);
            helpImages.add(R.drawable.ic_thermometer_2);
            helpImages.add(R.drawable.ic_thermometer_3);
            helpImagePosition = 0;
            binding.setTotalImages(helpImages.size());
            binding.layoutCardViewInformation.buttonPlayVideo.setOnClickListener(this);
            binding.layoutCardViewInformation.textViewHelpText.setText(Html.fromHtml(getString(R.string.tutorial_temperature)));
        }
        binding.setShowPlayVideo(true);

        updateButtonState();

        binding.helpButton.setOnClickListener((v)->{
            showTutorialDialog(MWTutorial.TEMPERATURE);
        });
        checkMedWandAvailable();

        // Autoplay video logic
        if(getResources().getBoolean(R.bool.isPhone) && !isRemoteExam() && !UtilityManager.displayedTemperatureTutorial(getContext()) && UtilityManager.getMWSettings().isShowHelpInstructions()) {
            showTutorialDialog(MWTutorial.TEMPERATURE);
            new Handler(Looper.getMainLooper()).postDelayed(()->{
                showVideoDialog();
            }, 60);
//            UtilityManager.updateTemperatureTutorial(getContext());
        }else{
            if(!isRemoteExam() )
                showVideoDialog();
        }
    }

    public void showVideoDialog(){
        if( (UtilityManager.examType == ExamType.PATIENT || UtilityManager.examType == ExamType.DEMO_MODE) && UtilityManager.getMWSettings().isAutoPlayVideoTemperature())
            UtilityManager.showVideoDialog(getActivity(), MWTutorial.TEMPERATURE, binding.getRoot());
    }

    @Override
    public void onCreateOptionsMenu(@NonNull Menu menu, @NonNull MenuInflater inflater) {
//        inflater.inflate(R.menu.temperature_menu, menu);
//        super.onCreateOptionsMenu(menu, inflater);
//        updateSwitchTitle(menu.findItem(R.id.action_degree_switch));
    }

    public void updateSwitchTitle(MenuItem item){
        if(examViewModel.isCelsius()){
            item.setTitle(R.string.celsius_degree);
        }else
            item.setTitle(R.string.fahrenheit_degree);
    }

    public void startStreaming(){
        medWandViewModel.getMWLogInstance().verbose(UtilityManager.getCurrentMethodName(), "", "");
        binding.buttonStart.setEnabled(true);
        binding.setTemperatureStatus(0);
        binding.setMedWandReading(null);
        examViewModel.setIsStreaming(true);
        binding.setIsReading(true);
        if(!isRemoteExam && !BuildConfig.FLAVOR.equals("sdktest"))
            examViewModel.getLiveDataTimerCount().setValue(0);
        examViewModel.getLiveDataIsStopping().setValue(false);
        if(BuildConfig.FLAVOR.equals("sdktest"))
            examViewModel.startTimer();
        else {
            if (!isRemoteExam)
                examViewModel.startTimer(MAX_TIMER_SECONDS * 1000);
        }
        examViewModel.setMedWandReading(null);
        //UtilityManager.medWandCommV2.StartSensor(MedWandSensor.Temperature);
        medWandSession.startSensor(MedWandSensor.Temperature);


        if(examRecordViewModel.getPatientRecord() != null && examRecordViewModel.getPatientRecord().getMedWandReading() != null) {
            examRecordViewModel.getPatientRecord().getMedWandReading().TempObject = null;
        }
        binding.setPreviousReading(null);
        updateMedWandStatus( MedWandStatusNaming.READING );

        if(onClickListenerCallbackStartStop != null){
            onClickListenerCallbackStartStop.onClick(null);
            onClickListenerCallbackStartStop = null;
        }
    }

    public void startStopStreaming(boolean startStreaming){
        startStopStreaming(startStreaming, null);
    }

    public void startStopStreaming(boolean startStreaming, boolean sleepMode){
        startStopStreaming(startStreaming, null, sleepMode);
    }

    public void startStopStreaming(boolean startStreaming, View.OnClickListener onClickListenerCallbackStartStop, boolean sleepMode){
        medWandViewModel.getMWLogInstance().verbose(UtilityManager.getCurrentMethodName(), "", "");
        if(examViewModel == null){
            return;
        }

        if(startStreaming && examViewModel.isStreaming()) return;

        if((startStreaming == !binding.getIsReading()) || isRemoteExam) {
            medWandViewModel.getMWLogInstance().verbose(UtilityManager.getCurrentMethodName(), "", "UI Locked");
            SelfExamFragment.sensorButtonsEnabled = false;
        } else {
            return;
        }

        if(startStreaming){
            medWandViewModel.getMWLogInstance().verbose(UtilityManager.getCurrentMethodName(), "", "startStreaming = true");
            this.onClickListenerCallbackStartStop = onClickListenerCallbackStartStop;
            badStateTimer = null;
            updateMedWandStatus( MedWandStatusNaming.CONNECTING );
            binding.buttonStart.setEnabled(false);
            connectToMedWandDevice();

        }else {
            medWandViewModel.getMWLogInstance().verbose(UtilityManager.getCurrentMethodName(), "", "startStreaming = false");
            this.onClickListenerCallbackStartStop = onClickListenerCallbackStartStop;
            if(binding.getMedwandStatus() != MedWandStatusNaming.NOT_FOUND)
                updateMedWandStatus( MedWandStatusNaming.DISCONNECTING );
            if(!isRemoteExam)
                binding.setTimerCount(null);
            binding.setIsReading(false);
            examViewModel.getLiveDataIsStopping().postValue(true);
            try {
                binding.buttonStart.setEnabled(false);
                //UtilityManager.medWandCommV2.StopSensor();
                medWandSession.stopSensor();
            } catch (Exception exception) {
                medWandViewModel.getMWLogInstance().error(UtilityManager.getCurrentMethodName(), UtilityManager.stringify(exception), exception.getMessage());
            }

            binding.buttonStart.setOnCheckedChangeListener(null);
            binding.buttonStart.setChecked(true);
            binding.buttonStart.setOnCheckedChangeListener(this);

            // Don't call this callback until we receive ACK from MedWand
//            if(onClickListenerCallbackStartStop != null){
//                onClickListenerCallbackStartStop.onClick(null);
//            }
            if(sleepMode) {
                SelfExamFragment.sensorButtonsEnabled = true;
                medWandViewModel.getMWLogInstance().verbose(UtilityManager.getCurrentMethodName(),"","sleepMode == true, UI Unlocked");
                binding.buttonStart.setEnabled(true);
                binding.buttonStart.setChecked(true);
                stopACK(null);
                binding.setMedWandReading(new MedWandReading());
            }
        }
    }

    public void stopACK(MedWandReading medWandReading){
        medWandViewModel.getMWLogInstance().verbose(UtilityManager.getCurrentMethodName(), UtilityManager.stringify(medWandReading),"");
        if(!isRemoteExam && !BuildConfig.FLAVOR.equals("sdktest"))
            binding.setTimerCount(null);
//        binding.setCurrentState(getString(R.string.ready));
//        binding.buttonStart.setTextOn(getString(R.string.start));
        binding.buttonStart.setEnabled(true);

        updateMedWandStatus( MedWandStatusNaming.NO_STARTED);

        if(medWandReading != null && medWandReading.TempObject != null){
            binding.setTemperatureStatus(0);

            if(medWandReading.TempAmbient.equalsIgnoreCase("Low")){
                binding.setTemperatureStatus(-2);
            }else
            if(medWandReading.TempAmbient.equalsIgnoreCase("High")){
                binding.setTemperatureStatus(2);
            }else {
                if (medWandReading.TempObject.equalsIgnoreCase("Low")) {
                    binding.setTemperatureStatus(-1);
                }
                if (medWandReading.TempObject.equalsIgnoreCase("High")) {
                    binding.setTemperatureStatus(1);
                }
            }
        }

        if(medWandReading == null || medWandReading.TempObject == null || medWandReading.TempObject.equalsIgnoreCase("Low")|| medWandReading.TempObject.equalsIgnoreCase("High") || medWandReading.TempObject.equalsIgnoreCase("Error") || medWandReading.TempObject.equalsIgnoreCase("Reading")){
            medWandReading = examViewModel.getMedWandReading();
        }

        if(medWandReading == null || medWandReading.TempObject == null || medWandReading.TempObject.equalsIgnoreCase("Low")|| medWandReading.TempObject.equalsIgnoreCase("High") || medWandReading.TempObject.equalsIgnoreCase("Error") || medWandReading.TempObject.equalsIgnoreCase("Reading")){
            medWandReading = null;
        }

        if(medWandReading != null) {
            binding.setPreviousReading(medWandReading);
            initPatientRecord();
            examRecordViewModel.getPatientRecord().getMedWandReading().TempObject = medWandReading.TempObject == null ? null : medWandReading.TempObject +";" + binding.getIsCelsius() ;
            examRecordViewModel.getPatientRecord().TempDeviceInfo = medWandSession.getMedWandDeviceInformation();
        }
        try {
            examViewModel.setIsStreaming(false);
            binding.setIsReading(false);

            if(medWandReading != null)
                binding.setMedWandReading(medWandReading);

        } catch (Exception e) {
            e.printStackTrace();
        }

        new Handler(Looper.getMainLooper()).postDelayed(()->{
            SelfExamFragment.sensorButtonsEnabled = true;
            medWandViewModel.getMWLogInstance().verbose(UtilityManager.getCurrentMethodName(), "","UI Unlocked");
            // Unlock doctor side here because we are done stopping
            if(onClickListenerCallbackStartStop != null){
                onClickListenerCallbackStartStop.onClick(null);
                onClickListenerCallbackStartStop = null;
            }
        }, 1000);
    }

    @Override
    public View getCurrentView() {
        return binding.getRoot();
    }

    @Override
    public void onDetach() {
        super.onDetach();

        if(examViewModel.isStreaming() && !examViewModel.getLiveDataIsStopping().getValue()){
            try {
                //UtilityManager.medWandCommV2.StopSensor();
                medWandSession.stopSensor();
                SelfExamFragment.sensorButtonsEnabled = true;
            }catch (Exception ex){
               medWandViewModel.getMWLogInstance().error(UtilityManager.getCurrentMethodName(), UtilityManager.stringify(ex), ex.getMessage());
            }
        }

        processingError = false;

    }

    @Override
    public void onCheckedChanged(CompoundButton compoundButton, boolean checked) {
        if(compoundButton.getId() == binding.buttonStart.getId()) {
            startStopStreaming(!checked);
            medWandViewModel.getMWLogInstance().verbose(UtilityManager.getCurrentMethodName(),"",UtilityManager.getMedWandStatusForLogging());
        }

        if(compoundButton.getId() == binding.switchDegrees.getId()){
            binding.setIsCelsius(!binding.getIsCelsius());
        }
    }

    @Override
    public void OnDeviceDetached() {
        super.OnDeviceDetached();
//        if (isRemoteExam) {
//            String timestamp = UtilityManager.formatDateTimeStamp(Calendar.getInstance().getTime());
//            remoteExamViewModel.getLiveSwitch().sendCommandData("$read!$temp|disconnected|" + timestamp +"|<null,null>");
//        }
            getActivity().runOnUiThread(()->{
                if(getActivity() != null && lastMedWandStatusNaming != MedWandStatusNaming.NO_STARTED) {
                    medWandViewModel.getMWLogInstance().verbose(UtilityManager.getCurrentMethodName(),"","");
                    binding.buttonStart.setEnabled(true);
                    binding.buttonStart.setChecked(true);
                    startStopStreaming(false);
                    stopACK(null);

                    ReadingReceived(emptyMedWandReading());
                    updateMedWandStatus(MedWandStatusNaming.DEVICE_DISCONNECTED);

                }
                //disconnectFromMedWandDevice(); handled in MedWandSession
            });
            showMedWandNotFoundDialog();
    }

    public MedWandReading emptyMedWandReading(){
        MedWandReading medWandReading = new MedWandReading();
        medWandReading.MessageType = "temp";
        medWandReading.Status = "disconnected";

        return medWandReading;
    }

    public void showErrorTemperature(String tempAmbient){

        String messageText = getString(R.string.error_high_temperature);
        if(tempAmbient.equalsIgnoreCase("Low"))
            messageText = getString(R.string.error_low_temperature);

        GenericAlertDialog customAlertDialog = new GenericAlertDialog(getActivity(), getString(R.string.temperature_error), messageText,
                getString(R.string.ok), (v)->{}, null, null);

        customAlertDialog.show();
    }

    @Override
    public void ReadingReceived(MedWandReading medWandReading) {
        medWandViewModel.getMWLogInstance().verbose(UtilityManager.getCurrentMethodName(), UtilityManager.stringify(medWandReading), "");
        if(!isAdded()) return;
        cancelBadStateTimer();
        super.ReadingReceived(medWandReading);

        if(medWandReading != null && medWandReading.Status != null && medWandReading.Status.equals("disconnected")){
            binding.setMedWandReading(medWandReading);
            return;
        }

        if(processingError) return;

        if(examViewModel.isStreaming() && medWandReading != null && medWandReading.MessageType != null && medWandReading.MessageType.equals("temp")) {
            binding.setShowProgress(false);

//            if(medWandReading.TempAmbient != null && (medWandReading.TempAmbient.equalsIgnoreCase("Low") || medWandReading.TempAmbient.equalsIgnoreCase("High"))){
//                processingError =  true;
//                medWandReading.TempObject = getString(R.string.error);
//                binding.setMedWandReading(medWandReading);
//                getActivity().runOnUiThread(()->{
//                    showErrorTemperature(medWandReading.TempAmbient);
//                });
//                try{
//                    UtilityManager.medWandCommV2.StopSensor();
//                }catch (Exception exception){}
//                return;
//            }

//            if(BuildConfig.FLAVOR.equals("sdktest"))
//                binding.setSdkTestReadingValue(UtilityManager.formatDateSdkTest(medWandReading.TimeStamp) +" SDK.Receive: " + medWandReading.rawValue);

            if(medWandReading.Status.contains("ACK")){
                if(!medWandReading.TempObject.equalsIgnoreCase("Error")) {
                    examViewModel.setMedWandReading(medWandReading);
                }

                binding.setMedWandReading(medWandReading);
                if(getActivity() != null)
                    getActivity().runOnUiThread(()->{
                        stopACK(medWandReading);
                    });
                return;
            }

//            if(medWandReading.TempObject != null) {
//                if(examViewModel.getMedWandReading() == null && !medWandReading.TempObject.equals("Low")  && !medWandReading.TempObject.equals("High")) {
//                    examViewModel.setMedWandReading(medWandReading);
//                }
//                else{
//                    if(!medWandReading.TempObject.equals("Low")  && !medWandReading.TempObject.equals("High") && Float.valueOf(examViewModel.getMedWandReading().TempObject) < Float.valueOf(medWandReading.TempObject)){
//                        examViewModel.setMedWandReading(medWandReading);
//                    }
//                }
//            }

//            if(binding.getMedWandReading() == null || binding.getMedWandReading().TempObject.equalsIgnoreCase("Low") || binding.getMedWandReading().TempObject.equalsIgnoreCase("High") || binding.getMedWandReading().TempObject.equalsIgnoreCase("Error") || Float.valueOf(binding.getMedWandReading().TempObject) < Float.valueOf(medWandReading.TempObject))
            binding.setMedWandReading(medWandReading);
        }
    }

    @Override
    public void onClick(View view) {
        switch (view.getId()){
            case R.id.switchDegrees: {
//                binding.setIsCelsius(!binding.getIsCelsius());
                break;
            }
            case R.id.buttonPrevious:{
                if(helpImagePosition > 0)
                    helpImagePosition --;
                if(binding.layoutCardViewInformation != null)
                    binding.layoutCardViewInformation.imageTutorial.setImageResource(helpImages.get(helpImagePosition));
                updateButtonState();
                break;
            }
            case R.id.buttonNext:{
                if(helpImagePosition < helpImages.size() - 1)
                    helpImagePosition++;
                if(binding.layoutCardViewInformation != null)
                    binding.layoutCardViewInformation.imageTutorial.setImageResource(helpImages.get(helpImagePosition));
                updateButtonState();
                break;
            }
            case R.id.buttonPlayVideo:{
                UtilityManager.showVideoDialog(getActivity(), MWTutorial.TEMPERATURE, requireView());
                break;
            }
        }
    }

    public void updateButtonState(){
        if(binding.layoutCardViewInformation != null) {
            binding.layoutCardViewInformation.buttonPrevious.setEnabled(helpImagePosition > 0);
            binding.layoutCardViewInformation.buttonNext.setEnabled(helpImagePosition + 1 < helpImages.size());
        }

        binding.setCurrentPosition(helpImagePosition + 1);
    }

    @Override
    public void onChanged(Integer value) {

        if(value != 0) {
            if(BuildConfig.FLAVOR.equals("sdktest"))
                binding.setTimerCount(value);
            else {
                int timerCount = MAX_TIMER_SECONDS - value;
                binding.setTimerCount(timerCount);
                if(timerCount <= 0){
                    binding.buttonStart.setChecked(true);
                }
            }

        }

    }

    @Override
    public int getTutorialType() {
        return MWTutorial.TEMPERATURE;
    }

    @Override
    public void onResume() {
        super.onResume();

        if(selfExamFragment != null)
            selfExamFragment.updateLoadingPage(false);

        updateMedWandStatus( MedWandStatusNaming.NO_STARTED);
        // Stop Navigation Lock
        if (selfExamFragment != null && !isRemoteExam()) selfExamFragment.stopNavigationLock();
    }

    @Override
    public void StatusChanged(MedWandStatus medWandStatus) {
        super.StatusChanged(medWandStatus);
        if(medWandStatus == MedWandStatus.Ready) updateMedWandStatus(MedWandStatusNaming.NO_STARTED);
//        if(medWandStatus == MedWandStatus.Ready){
//            getActivity().runOnUiThread(()->{
//                updateMedWandStatus( MedWandStatusNaming.CONNECTED );
//                startStreaming();
//            });
//
//        }
    }

    @Override
    public void onMedWandReady() {
        super.onMedWandReady();
        getActivity().runOnUiThread(()->{
            updateMedWandStatus( MedWandStatusNaming.CONNECTED );
            startStreaming();
        });
    }

    @Override
    public void onShowDeviceNotFoundDialog() {
        binding.buttonStart.setEnabled(true);
        binding.buttonStart.setChecked(true);
    }

    @Override
    public void notifyMedWandAvailable() {
        if (isRemoteExam() && isNavigating){
            remoteExamViewModel.getLiveSwitch().sendCommand("$cmd!ACK|Temperature");
            selfExamFragment.stopNavigationLock();
        }
        super.notifyMedWandAvailable();
    }

    @Override
    public void DeviceErrorReceived(Exception e) {
        medWandViewModel.getMWLogInstance().verbose(UtilityManager.getCurrentMethodName(), UtilityManager.stringify(e), e.getMessage());
        super.DeviceErrorReceived(e);
    }

    @Override
    public void OnPermissionChanged(boolean permissionGranted) {
        super.OnPermissionChanged(permissionGranted);

        if(!permissionGranted)
            getActivity().runOnUiThread(()-> {
                medWandViewModel.getMWLogInstance().verbose(UtilityManager.getCurrentMethodName(), "", "permissionGranted == false");
                binding.buttonStart.setEnabled(true);
                binding.buttonStart.setChecked(true);
                updateMedWandStatus(MedWandStatusNaming.NO_STARTED);
                SelfExamFragment.sensorButtonsEnabled = true;

//                disconnectFromMedWandDevice();
            });
    }

    public void updateMedWandStatus(MedWandStatusNaming medWandStatusNaming){
        if(medWandStatusNaming == MedWandStatusNaming.NO_STARTED && lastMedWandStatusNaming == MedWandStatusNaming.PERMISSION_DENIED) return;
        lastMedWandStatusNaming = medWandStatusNaming;
        binding.setMedwandStatus(medWandStatusNaming);

        if(medWandStatusNaming == MedWandStatusNaming.DISCONNECTING && badStateTimer == null) {
            medWandViewModel.getMWLogInstance().verbose(UtilityManager.getCurrentMethodName(), "","medWandStatusNaming == MedWandStatusNaming.DISCONNECTING");
            // CountDownTimer created to reset MedWandCommV2 state
            badStateTimer = new CountDownTimer(BAD_STATE_TIMEOUT, 3000) {
                @Override
                public void onTick(long millisUntilFinished) {

                }

                @Override
                public void onFinish() {
                    medWandViewModel.getMWLogInstance().error(UtilityManager.getCurrentMethodName(),"", "Bad Disconnect - showing dialog");
                    clearMedWandCommAndUnlockUi();
                    showMedWandNotFoundDialog();
//                    GenericAlertDialog badStateDialog = new GenericAlertDialog(getActivity(), getString(R.string.device_no_connected), getString(R.string.connect_medwand_device),
//                            getString(R.string.ok), (v) -> badStateTimer = null, null, null);
//                    badStateDialog.show();
                }
            }.start();
        }

        super.updateMedWandStatus(medWandStatusNaming);
    }

    public void setThermometerUnit(boolean isCelsius){
        getActivity().runOnUiThread(()->{
            examViewModel.setIsCelsius(isCelsius);
            binding.setIsCelsius(isCelsius);
        });
    }

    private void cancelBadStateTimer(){
        if(badStateTimer != null)
            badStateTimer.cancel();
    }

    private void clearMedWandCommAndUnlockUi() {
        stopACK(null);
        ReadingReceived(emptyMedWandReading());
//        try {
//            UtilityManager.medWandCommV2.RemoveEventListener(this);
//        } catch (Exception ignore) {
//        }
//        UtilityManager.medWandCommV2.Dispose();
//        UtilityManager.medWandCommV2 = null;
        binding.buttonStart.setChecked(true);
        SelfExamFragment.sensorButtonsEnabled = true;
        medWandViewModel.getMWLogInstance().verbose(UtilityManager.getCurrentMethodName(), "", "MedWandCommV2 reset, UI Unlocked");
    }

}
