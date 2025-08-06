package com.medwand.clientapp.ui.fragments.sensors;

import android.bluetooth.BluetoothDevice;
import android.os.Bundle;
import android.os.Handler;
import android.text.Editable;
import android.text.Html;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.medwand.clientapp.model.DeviceInformation;
import com.medwand.clientapp.model.GenericCharacteristic;
import com.medwand.clientapp.model.MedWandStatusNaming;
import com.medwand.clientapp.model.OtherVitals;
import com.medwand.clientapp.model.response.SpirometerResponse;
import com.medwand.clientapp.model.SpirometerTypeCharacteristic;
import com.medwand.clientapp.R;
import com.medwand.clientapp.databinding.FragmentSpirometerBinding;
import com.medwand.clientapp.utility.Constants;
import com.medwand.clientapp.utility.MWTutorial;
import com.medwand.clientapp.utility.UtilityManager;
//import com.medwand.clientapp.utility.ble.BLESpirometerService;

import java.util.Calendar;
import java.util.LinkedList;

/**
 * Created by Yadrian Serrano Garcia on 11/16/21
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class SpirometerFragment  extends BleBaseFragment implements View.OnClickListener, CompoundButton.OnCheckedChangeListener {
    private FragmentSpirometerBinding binding;
    //private BLESpirometerService bleSpirometerService;
    private boolean isSpirometerConnected;
    private boolean isUserTakingMeasurment;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentSpirometerBinding.inflate(inflater, container, false);
        binding.setIsRemoteExam(isRemoteExam);

        initView();

        return binding.getRoot();
    }

    @Override
    public void initView() {
        medWandViewModel.getMWLogInstance().verbose(UtilityManager.getCurrentMethodName(),"", "");
        super.initView();

        isSpirometerConnected = false;
        isUserTakingMeasurment = false;
        binding.setSpirometerObj(null);
        binding.setPreviousSpirometerObj(null);
        binding.setIsSpirometerDataAvailable(false);
        if(binding.layoutCardViewInformation != null) {
            binding.layoutCardViewInformation.leftButtonContainer.setVisibility(View.GONE);
            binding.layoutCardViewInformation.rightButtonContainer.setVisibility(View.GONE);
            binding.layoutCardViewInformation.textViewCurrentImagePosition.setVisibility(View.GONE);
            binding.layoutCardViewInformation.imageTutorial.setMaxHeight(400);
        }

        if(examRecordViewModel.getPatientRecord() != null && examRecordViewModel.getPatientRecord().getOtherVitals() != null && examRecordViewModel.getPatientRecord().getOtherVitals().getSpirometerPEF() != null){
            binding.setPreviousSpirometerObj(new SpirometerResponse(examRecordViewModel.getPatientRecord().getOtherVitals().getSpirometerPEF(), examRecordViewModel.getPatientRecord().getOtherVitals().getSpirometerFEV1(), examRecordViewModel.getPatientRecord().getOtherVitals().getSpirometerFVC()));
            binding.setIsSpirometerDataAvailable(true);
            binding.setSpirometerObj(binding.getPreviousSpirometerObj());
        }

        //bleSpirometerService = new BLESpirometerService(getActivity(), this, mwBleConnection);

        binding.buttonStart.setOnClickListener((v)->{
            startStopStreaming(true);
//            binding.setEnableSave(false);
        });

        //bleSpirometerService.disconnect();
//        binding.buttonStart.setChecked(true);

        initHelpTutorial();

        binding.editTextPEFValue.requestFocus();
        binding.setEnableSave(false);

        TextWatcher textWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void afterTextChanged(Editable editable) {
                updateEnableSaveButtonStatus();
            }
        };
        binding.editTextPEFValue.addTextChangedListener(textWatcher);
        binding.editTextFVCValue.addTextChangedListener(textWatcher);
        binding.editTextFEV1Value.addTextChangedListener(textWatcher);



        examViewModel.setLiveDataMedWandStatusNaming(MedWandStatusNaming.CONNECTING_MANUAL);
    }

    public void updateEnableSaveButtonStatus(){
        binding.setEnableSave(!binding.editTextFEV1Value.getText().toString().isEmpty()
                && !binding.editTextFVCValue.getText().toString().isEmpty()
                && !binding.editTextPEFValue.getText().toString().isEmpty()
        );
    }

    @Override
    public void onResume() {
        super.onResume();
        if (selfExamFragment != null && !isRemoteExam()) selfExamFragment.stopNavigationLock();
//        binding.setBleSensorConnectionStatus(MedWandStatusNaming.NO_STARTED);
    }

    public void initHelpTutorial(){
        if(getResources().getBoolean(R.bool.isPhone) && !isRemoteExam() && !UtilityManager.displayedTemperatureTutorial(getContext()) && UtilityManager.getMWSettings().isShowHelpInstructions()) {
            showTutorialDialog(MWTutorial.SPIROMETER, (v)->{
                new Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        UtilityManager.showKeyboard(getContext());
                    }
                }, 100);
            });
        }else{
            UtilityManager.showKeyboard(getContext());
        }
        if(binding.layoutCardViewInformation != null) {
            binding.layoutCardViewInformation.buttonPrevious.setOnClickListener(this);
            binding.layoutCardViewInformation.buttonNext.setOnClickListener(this);
            binding.layoutCardViewInformation.buttonPlayVideo.setOnClickListener(this);
            helpImages = new LinkedList<>();
            helpImages.add(R.drawable.ic_breath_svgrepo_com);
//        helpImages.add(R.drawable.spirometer2);
            helpImagePosition = 0;
            binding.setTotalImages(helpImages.size());
            binding.layoutCardViewInformation.imageTutorial.setImageResource(helpImages.get(helpImagePosition));
            binding.layoutCardViewInformation.textViewHelpText.setText(Html.fromHtml(getString(R.string.tutorial_spirometer)));
        }
        binding.setShowPlayVideo(false);

        updateButtonState();

        binding.helpButton.setOnClickListener((v)->{
            showTutorialDialog(MWTutorial.SPIROMETER);
        });
    }

    public void updateButtonState(){
        if(binding.layoutCardViewInformation != null) {
            binding.layoutCardViewInformation.buttonPrevious.setEnabled(helpImagePosition > 0);
            binding.layoutCardViewInformation.buttonNext.setEnabled(helpImagePosition + 1 < helpImages.size());
        }

        binding.setCurrentPosition(helpImagePosition + 1);
    }

    @Override
    public void onClick(View view) {
        switch (view.getId()){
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
        }
    }

    @Override
    public View getCurrentView() {
        return binding.getRoot();
    }

    @Override
    public void onDeviceFound(BluetoothDevice device) {
        super.onDeviceFound(device);
        //bleSpirometerService.connectToDevice(device);
    }

    @Override
    public void onBleDataUpdate(GenericCharacteristic genericCharacteristic) {
        super.onBleDataUpdate(genericCharacteristic);

        if(!isUserTakingMeasurment) return;

        SpirometerTypeCharacteristic typeCharacteristic = (SpirometerTypeCharacteristic)genericCharacteristic.getTypeCharacteristic();

        switch (typeCharacteristic){
            case NOTIFY_READ_WRITE:{

                SpirometerResponse spirometerResponse = (SpirometerResponse)genericCharacteristic.getValue();
                saveMeasurementValue(spirometerResponse);

//                binding.buttonStart.setEnabled(false);

                //waiting 500 milliseconds before end the connection with the device to allow the device acknowledge the last command.
//                new Handler().postDelayed(()->{
//                    binding.buttonStart.setEnabled(true);
//                    mwBleConnection.stopScan();
//                    bleSpirometerService.disconnect();
//                    binding.buttonStart.setChecked(true);
//                }, 500);


                break;
            }
        }

    }

    public String getSensorName(){
        return "spirometer";
    }

    @Override
    public void onCheckedChanged(CompoundButton compoundButton, boolean checked) {
        if(compoundButton.getId() == binding.buttonStart.getId()){
            startStopStreaming(!checked);
        }
    }

    @Override
    public void startStopStreaming(boolean startStreaming, boolean sleepMode) {

        if(examViewModel == null) return;

        Integer pef = null;
        Float fev1 = null;
        Float fvc = null;

        try{
            pef = Integer.parseInt(binding.editTextPEFValue.getText().toString());
        }catch (Exception ex){}

        try{
            fev1 = Float.parseFloat(binding.editTextFEV1Value.getText().toString());
        }catch (Exception ex){}

        try{
            fvc = Float.parseFloat(binding.editTextFVCValue.getText().toString());
        }catch (Exception ex){}

        SpirometerResponse spirometerResponse = new SpirometerResponse(pef, fev1, fvc);

        saveMeasurementValue(spirometerResponse);

        //change the edittext focus
        UtilityManager.hideKeyboard(getActivity());
        binding.editTextPEFValue.clearFocus();
        binding.editTextFEV1Value.clearFocus();
        binding.editTextFVCValue.clearFocus();
        //end of non ble logic

//        if(startStreaming){
//            binding.setIsSpirometerDataAvailable(false);
//            isUserTakingMeasurment = true;
//            if(isSpirometerConnected == false) {
//                examViewModel.setLiveDataMedWandStatusNaming(MedWandStatusNaming.CONNECTING);
//                mwBleConnection.startBleConnection();
//            }else{
//                examViewModel.setLiveDataMedWandStatusNaming(MedWandStatusNaming.NO_STARTED);
//            }
//        }else {
//            isUserTakingMeasurment = false;
//            examViewModel.setLiveDataMedWandStatusNaming(MedWandStatusNaming.NO_STARTED);
////                mwBleConnection.stopScan();
////                bleSpirometerService.disconnect();
//        }
    }

    private void saveMeasurementValue(SpirometerResponse spirometerResponse) {

        binding.setSpirometerObj(spirometerResponse);
        binding.setPreviousSpirometerObj(spirometerResponse);
        binding.setIsSpirometerDataAvailable(true);

        initPatientRecord();
        OtherVitals otherVitals = getOtherVitals();
        otherVitals.setSpirometerPEF(spirometerResponse.getPef());
        otherVitals.setSpirometerFEV1(spirometerResponse.getFev1());
        otherVitals.setSpirometerFVC(spirometerResponse.getFvc());

        examRecordViewModel.getPatientRecord().SpirometerDeviceInfo = new DeviceInformation();

        saveOtherVitals(otherVitals);
        examViewModel.setLiveDataMedWandStatusNaming(MedWandStatusNaming.NO_STARTED);

        if(isRemoteExam()){
            String timestamp = UtilityManager.formatDateTimeStamp(Calendar.getInstance().getTime());
            remoteExamViewModel.getLiveSwitch().sendCommandData("$read!$spirometer|ACK|" + timestamp + "|<"+spirometerResponse.getPef()+","+spirometerResponse.getFev1()+"," + spirometerResponse.getFvc() + "," + Constants.MANUAL_ENTRY_DEVICE_NAME + ">");
        }
        selfExamFragment.goToSpirometerFragment();
    }

    @Override
    public void onBleDeviceConnected() {
        super.onBleDeviceConnected();

        if(getActivity() != null)
            UtilityManager.savePreferenceValue(getActivity(), "spirometer_ble_connected", true);
        isSpirometerConnected = true;
    }

    @Override
    public void onBleDeviceDisconnected() {
        super.onBleDeviceDisconnected();

        if(getActivity() != null)
            UtilityManager.savePreferenceValue(getActivity(), "spirometer_ble_connected", false);
        isSpirometerConnected = false;
        isUserTakingMeasurment = false;
//        binding.buttonStart.setChecked(true);
    }

    @Override
    public void onChanged(MedWandStatusNaming medWandStatusNaming) {
        super.onChanged(medWandStatusNaming);
        binding.setBleSensorConnectionStatus(medWandStatusNaming);
    }

    public String getEmptyReading(){
        return "<--,--,-->";
    }
}
