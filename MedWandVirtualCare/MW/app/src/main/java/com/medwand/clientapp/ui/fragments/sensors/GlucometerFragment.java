package com.medwand.clientapp.ui.fragments.sensors;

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
import com.medwand.clientapp.model.response.GlucometerResponse;
import com.medwand.clientapp.model.MedWandStatusNaming;
import com.medwand.clientapp.model.OtherVitals;
import com.medwand.clientapp.R;
import com.medwand.clientapp.databinding.FragmentGlucometerBinding;
import com.medwand.clientapp.utility.Constants;
import com.medwand.clientapp.utility.MWTutorial;
import com.medwand.clientapp.utility.UtilityManager;

import java.util.Calendar;
import java.util.LinkedList;

/**
 * Created by Yadrian Serrano Garcia on 11/11/21
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class GlucometerFragment extends ManualEntryBaseFragment implements View.OnClickListener, CompoundButton.OnCheckedChangeListener {
    private FragmentGlucometerBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentGlucometerBinding.inflate(inflater, container, false);
        binding.setIsRemoteExam(isRemoteExam);


        initView();

        return binding.getRoot();
    }

    @Override
    public void initView() {
        medWandViewModel.getMWLogInstance().verbose(UtilityManager.getCurrentMethodName(),"", "");
        super.initView();

//        binding.buttonStart.setOnCheckedChangeListener(this);

        binding.setPreviousGlucoseResult(-1);
        binding.setGlucometerObj(null);

        if(binding.layoutCardViewInformation != null) {
            binding.layoutCardViewInformation.leftButtonContainer.setVisibility(View.GONE);
            binding.layoutCardViewInformation.rightButtonContainer.setVisibility(View.GONE);
            binding.layoutCardViewInformation.textViewCurrentImagePosition.setVisibility(View.GONE);
            binding.layoutCardViewInformation.imageTutorial.setMaxHeight(400);
        }

        if(examRecordViewModel.getPatientRecord() != null && examRecordViewModel.getPatientRecord().getOtherVitals() != null && examRecordViewModel.getPatientRecord().getOtherVitals().getGlucoseLevel() != null){
            binding.setPreviousGlucoseResult(examRecordViewModel.getPatientRecord().getOtherVitals().getGlucoseLevel());
            GlucometerResponse glucometerResponse = new GlucometerResponse();
            glucometerResponse.setGlucoseResult(binding.getPreviousGlucoseResult());
            binding.setGlucometerObj(glucometerResponse);
        }

//        binding.buttonStart.setChecked(true);

        binding.buttonStart.setOnClickListener((v)->{
            startStopStreaming(true);
//            binding.setEnableSave(false);
        });

        initHelpTutorial();

        binding.editTextGlucometerValue.requestFocus();

        binding.setEnableSave(false);
        binding.editTextGlucometerValue.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void afterTextChanged(Editable editable) {
                binding.setEnableSave(!binding.editTextGlucometerValue.getText().toString().isEmpty());
            }
        });


        examViewModel.setLiveDataMedWandStatusNaming(MedWandStatusNaming.CONNECTING_MANUAL);
    }

    public void initHelpTutorial(){
        if(getResources().getBoolean(R.bool.isPhone) && !isRemoteExam() && !UtilityManager.displayedTemperatureTutorial(getContext()) && UtilityManager.getMWSettings().isShowHelpInstructions()) {
            showTutorialDialog(MWTutorial.GLUCOMETER, (v)->{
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
        }

        binding.setShowPlayVideo(false);

        if(binding.layoutCardViewInformation != null) {
            helpImages = new LinkedList<>();
            helpImages.add(R.drawable.ic_glucometer);
//        helpImages.add(R.drawable.glucometer2);
//        helpImages.add(R.drawable.glucometer3);
            helpImagePosition = 0;
            binding.setTotalImages(helpImages.size());
            binding.layoutCardViewInformation.imageTutorial.setImageResource(helpImages.get(helpImagePosition));
            binding.layoutCardViewInformation.textViewHelpText.setText(Html.fromHtml(getString(R.string.tutorial_glucometer)));
        }
        updateButtonState();

        binding.helpButton.setOnClickListener((v)->{
            showTutorialDialog(MWTutorial.GLUCOMETER);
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

    /*@Override
    public void onBleDataUpdate(GenericCharacteristic genericCharacteristic) {
        super.onBleDataUpdate(genericCharacteristic);
        if(genericCharacteristic == null) return;

        GlucometerShortCommand glucometerShortCommand = (GlucometerShortCommand)genericCharacteristic.getTypeCharacteristic();

        switch (glucometerShortCommand){
            case GET_RECORD:{
                GlucometerResponse glucometerResponse = (GlucometerResponse)genericCharacteristic.getValue();
                binding.setGlucometerObj(glucometerResponse);
                binding.setPreviousGlucoseResult(glucometerResponse.getGlucoseResult());



                initPatientRecord();
                OtherVitals otherVitals = getOtherVitals();
                otherVitals.setGlucoseLevel(glucometerResponse.getGlucoseResult());

                saveOtherVitals(otherVitals);

                examViewModel.setLiveDataMedWandStatusNaming(MedWandStatusNaming.NO_STARTED);

                if(isRemoteExam()){
                    String timestamp = UtilityManager.formatDateTimeStamp(Calendar.getInstance().getTime());
                    remoteExamViewModel.getLiveSwitch().sendCommandData("$read!$glucometer|ACK|" + timestamp + "|<" + glucometerResponse.getGlucoseResult() + ">");
                }

                mwBleConnection.stopScan();
                bleGlucometerService.disconnect();
                binding.buttonStart.setChecked(true);

                break;
            }
        }

    }*/


    @Override
    public void onCheckedChanged(CompoundButton compoundButton, boolean checked) {

        if(compoundButton.getId() == binding.buttonStart.getId()){
            startStopStreaming(!checked);
        }
    }

    @Override
    public void startStopStreaming(boolean startStreaming, boolean sleepMode) {
        if(examViewModel == null) return;

        saveMeasurementValue();

        //change the edittext focus
        UtilityManager.hideKeyboard(getActivity());
        binding.editTextGlucometerValue.clearFocus();
        //end of non ble logic

//        if(startStreaming){
//            binding.setGlucometerObj(null);
//            examViewModel.setLiveDataMedWandStatusNaming(MedWandStatusNaming.CONNECTING);
//            if(UtilityManager.hasBlePermissions(getActivity())){
//                iHealthBleHelper.discoverGlucometer();
//            }else{
//                requestPermissions(iHealthBleHelper.blePermissions(), Constants.PERMISSION_REQUESTED_COARSE_LOCATION);
//            }
//        }else {
//            iHealthBleHelper.disconnect();
//            examViewModel.setLiveDataMedWandStatusNaming(MedWandStatusNaming.NO_STARTED);
//        }
    }

    private void saveMeasurementValue() {
        String readingValue = binding.editTextGlucometerValue.getText().toString();
        Integer intValue = null;
        try {
            intValue = Integer.parseInt(readingValue);
        } catch (Exception ex){}
        GlucometerResponse glucometerResponse = new GlucometerResponse();
        glucometerResponse.setGlucoseResult(intValue);
        binding.setGlucometerObj(glucometerResponse);
        binding.setPreviousGlucoseResult(glucometerResponse.getGlucoseResult());

        initPatientRecord();
        OtherVitals otherVitals = getOtherVitals();
        otherVitals.setGlucoseLevel(glucometerResponse.getGlucoseResult());

        examRecordViewModel.getPatientRecord().GlucometerDeviceInfo = new DeviceInformation();
        saveOtherVitals(otherVitals);

        examViewModel.setLiveDataMedWandStatusNaming(MedWandStatusNaming.NO_STARTED);

        if(isRemoteExam()){
            String timestamp = UtilityManager.formatDateTimeStamp(Calendar.getInstance().getTime());
            remoteExamViewModel.getLiveSwitch().sendCommandData("$read!$glucometer|ACK|" + timestamp + "|<" + readingValue+ "," + Constants.MANUAL_ENTRY_DEVICE_NAME + ">");
        }

        selfExamFragment.goToGlucometerFragment();
    }

    @Override
    public void onPermissionGranted(){
    }

    @Override
    public void onConnectedToDevice(String mac) {
        super.onConnectedToDevice(mac);
        UtilityManager.savePreferenceValue(getActivity(), "glucometer_ble_connected", true);
//        iHealthBleHelper.requestGlucometerOfflineData(mac);
//        Hs2sControl hs2Control = iHealthDevicesManager.getInstance().getHs2sControl(mac);
//        hs2Control.getDeviceInfo();

    }

    @Override
    public void onChanged(MedWandStatusNaming medWandStatusNaming) {
        super.onChanged(medWandStatusNaming);
        binding.setBleSensorConnectionStatus(medWandStatusNaming);
    }

    public String getSensorName(){
        return "glucometer";
    }

    @Override
    public void onResume() {
        super.onResume();
        if (selfExamFragment != null && !isRemoteExam()) selfExamFragment.stopNavigationLock();
//        binding.setBleSensorConnectionStatus(MedWandStatusNaming.NO_STARTED);
    }

    public void processReadingResult(String readingValue, boolean isError){
        if(!isError) {
            int intValue = Integer.parseInt(readingValue);
            GlucometerResponse glucometerResponse = new GlucometerResponse();
            glucometerResponse.setGlucoseResult(intValue);
            binding.setGlucometerObj(glucometerResponse);
            binding.setPreviousGlucoseResult(glucometerResponse.getGlucoseResult());

            initPatientRecord();
            OtherVitals otherVitals = getOtherVitals();
            otherVitals.setGlucoseLevel(glucometerResponse.getGlucoseResult());

            saveOtherVitals(otherVitals);
        }else {
            GlucometerResponse glucometerResponse = new GlucometerResponse();
            glucometerResponse.setGlucoseResult(-1);
            glucometerResponse.setErrorMessage(readingValue);
            binding.setGlucometerObj(glucometerResponse);
        }

        examViewModel.setLiveDataMedWandStatusNaming(MedWandStatusNaming.NO_STARTED);

        if(isRemoteExam()){
            String timestamp = UtilityManager.formatDateTimeStamp(Calendar.getInstance().getTime());
            remoteExamViewModel.getLiveSwitch().sendCommandData("$read!$glucometer|ACK|" + timestamp + "|<" + readingValue + "," + Constants.MANUAL_ENTRY_DEVICE_NAME + ">");
        }

    }

}
