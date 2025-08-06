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

import com.google.gson.Gson;
import com.medwand.clientapp.model.DeviceInformation;
import com.medwand.clientapp.model.ExamType;
import com.medwand.clientapp.model.MedWandStatusNaming;
import com.medwand.clientapp.model.OtherVitals;
import com.medwand.clientapp.R;
import com.medwand.clientapp.databinding.FragmentWeightScaleBinding;
import com.medwand.clientapp.model.ihealth.WeightScaleOnlineResult;
import com.medwand.clientapp.utility.Constants;
import com.medwand.clientapp.utility.MWTutorial;
import com.medwand.clientapp.utility.UtilityManager;

import java.util.Calendar;
import java.util.LinkedList;
import java.util.Locale;

/**
 * Created by Yadrian Serrano Garcia on 11/3/21
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class WeightScaleManualEntryFragment extends ManualEntryBaseFragment implements View.OnClickListener, CompoundButton.OnCheckedChangeListener {
    private FragmentWeightScaleBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentWeightScaleBinding.inflate(inflater, container, false);
        binding.setIsRemoteExam(isRemoteExam);

        initView();

        return binding.getRoot();
    }

    @Override
    public void initView() {
        medWandViewModel.getMWLogInstance().verbose(UtilityManager.getCurrentMethodName(),"", "");
        super.initView();

        if(UtilityManager.examType == ExamType.LOCAL){
            binding.switchContainer.setVisibility(View.VISIBLE);
        }else {
            binding.switchContainer.setVisibility(View.GONE);
        }

        if(UtilityManager.examType == ExamType.DEMO_MODE || UtilityManager.examType == ExamType.OFFLINE) {
            binding.switchMeasurement.setChecked(UtilityManager.getMWSettings().isWeightScaleUnitKg());
            binding.setIsKilograms(UtilityManager.getMWSettings().isWeightScaleUnitKg());
        }else {
            binding.switchMeasurement.setChecked(examViewModel.isKilograms());
            binding.setIsKilograms(examViewModel.isKilograms());
        }

        binding.setWeightInPounds("");
        binding.setWeightInKg("");
        binding.setPreviousWeightInKg("");
        binding.setPreviousWeightInPounds("");
        if(binding.layoutCardViewInformation != null) {
            binding.layoutCardViewInformation.leftButtonContainer.setVisibility(View.GONE);
            binding.layoutCardViewInformation.rightButtonContainer.setVisibility(View.GONE);
            binding.layoutCardViewInformation.textViewCurrentImagePosition.setVisibility(View.GONE);
            binding.layoutCardViewInformation.imageTutorial.setMaxHeight(400);
        }

        if(examRecordViewModel.getPatientRecord() != null && examRecordViewModel.getPatientRecord().getOtherVitals() != null && examRecordViewModel.getPatientRecord().getOtherVitals().getWeight() != null){
            double weightInKg = 0;
            double weightInPound = 0;
            if(examRecordViewModel.getPatientRecord().getOtherVitals().isWeightUnitKg()){
                weightInKg = examRecordViewModel.getPatientRecord().getOtherVitals().getWeight();
                weightInPound = UtilityManager.precisionRound(examRecordViewModel.getPatientRecord().getOtherVitals().getWeight() * 2.2046226218488f, 1);// (Math.floor((examRecordViewModel.getPatientRecord().getOtherVitals().getWeight() * 2.2046226218488f) * 1e1) / 1e1);
            }else{
                weightInKg = UtilityManager.precisionRound(examRecordViewModel.getPatientRecord().getOtherVitals().getWeight() / 2.2046226218488f, 1); //(examRecordViewModel.getPatientRecord().getOtherVitals().getWeight() / 2.2046226218488f) * 1e1) / 1e1);
                weightInPound = examRecordViewModel.getPatientRecord().getOtherVitals().getWeight();
            }
            binding.setPreviousWeightInPounds(weightInPound + "");
            binding.setPreviousWeightInKg(weightInKg + "");
            binding.setWeightInPounds(binding.getPreviousWeightInPounds());
            binding.setWeightInKg(binding.getPreviousWeightInKg());
        }


        binding.switchMeasurement.setOnCheckedChangeListener(this);
        binding.buttonStart.setOnClickListener((v)->{
            startStopStreaming(true);
//            binding.setEnableSave(false);
        });
//        binding.buttonStart.setOnCheckedChangeListener(this);
//        binding.buttonStart.setChecked(true);

        initHelpTutorial();
        binding.editTextWeightValue.requestFocus();

        binding.setEnableSave(false);

        binding.editTextWeightValue.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void afterTextChanged(Editable editable) {
                binding.setEnableSave(!binding.editTextWeightValue.getText().toString().isEmpty());
            }
        });



        examViewModel.setLiveDataMedWandStatusNaming(MedWandStatusNaming.CONNECTING_MANUAL);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (selfExamFragment != null && !isRemoteExam()) selfExamFragment.stopNavigationLock();
    }

    public void initHelpTutorial(){
        if(getResources().getBoolean(R.bool.isPhone) && !isRemoteExam() && !UtilityManager.displayedTemperatureTutorial(getContext()) && UtilityManager.getMWSettings().isShowHelpInstructions()) {
            showTutorialDialog(MWTutorial.WEIGHT_SCALE, (v)->{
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
            helpImages.add(R.drawable.ic_scale);
//        helpImages.add(R.drawable.weightscale_2);
            helpImagePosition = 0;
            binding.setTotalImages(helpImages.size());
            updateButtonState();
            binding.layoutCardViewInformation.imageTutorial.setImageResource(helpImages.get(helpImagePosition));
            binding.layoutCardViewInformation.textViewHelpText.setText(Html.fromHtml(getString(R.string.tutorial_weight_scale)));
        }
        binding.setShowPlayVideo(false);

        binding.helpButton.setOnClickListener((v)->{
            showTutorialDialog(MWTutorial.WEIGHT_SCALE);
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

    public String getSensorName(){
        return "weightscale";
    }

    @Override
    public void onCheckedChanged(CompoundButton compoundButton, boolean checked) {
        if(compoundButton.getId() == binding.switchMeasurement.getId()){
            binding.setIsKilograms(checked);
        }
        if(compoundButton.getId() == binding.buttonStart.getId()){
            startStopStreaming(!checked);
        }
    }

    public void saveMeasurementValue(double weighInPound, double weightInKg, double value){
        if(weighInPound % ((int)weighInPound) == 0){
            binding.setWeightInPounds(String.format(Locale.US, "%.0f", weighInPound));
        }else{
            binding.setWeightInPounds(String.format(Locale.US, "%.1f", weighInPound));
        }

        if(weightInKg % ((int)weightInKg) == 0){
            binding.setWeightInKg(String.format(Locale.US, "%.0f", weightInKg));
        }else{
            binding.setWeightInKg(String.format(Locale.US, "%.1f", weightInKg));
        }

        initPatientRecord();
        OtherVitals otherVitals = getOtherVitals();
        otherVitals.setWeightUnitKg(binding.getIsKilograms());
        otherVitals.setWeight(value);

        binding.setPreviousWeightInKg(binding.getWeightInKg());
        binding.setPreviousWeightInPounds(binding.getWeightInPounds());

        examRecordViewModel.getPatientRecord().WeightDeviceInfo = new DeviceInformation();

        saveOtherVitals(otherVitals);

        if(isRemoteExam()){
            String timestamp = UtilityManager.formatDateTimeStamp(Calendar.getInstance().getTime());
            remoteExamViewModel.getLiveSwitch().sendCommandData("$read!$weightscale|ACK|" + timestamp + "|<" + value + "," + Constants.MANUAL_ENTRY_DEVICE_NAME + ">");
        }

        examViewModel.setLiveDataMedWandStatusNaming(MedWandStatusNaming.NO_STARTED);
        selfExamFragment.goToWeightScaleFragment();
    }

    @Override
    public void startStopStreaming(boolean startStreaming, boolean sleepMode) {

        if(examViewModel == null) return;


        //non ble logic
        double value = Double.parseDouble(binding.editTextWeightValue.getText().toString());

        Double weightInKg = null;
        Double weighInPound = null;

        boolean isScaleKg = false; //!UtilityManager.getMWSettings().isWeightScaleIsPounds();//CurrentReadingWeightScaleIsKilograms();

        if(UtilityManager.examType == ExamType.DEMO_MODE || UtilityManager.examType == ExamType.OFFLINE){
            isScaleKg = UtilityManager.getMWSettings().isWeightScaleUnitKg();
        }else{
            if(medWandViewModel.getExamRoomPatientEntryResponseData().getValue() != null && medWandViewModel.getExamRoomPatientEntryResponseData().getValue().getWeightUnit() != null)
                isScaleKg = medWandViewModel.getExamRoomPatientEntryResponseData().getValue().getWeightUnit().equalsIgnoreCase("Kilograms");
        }


        if(isScaleKg){//binding.switchMeasurement.isChecked()
            weightInKg = value;
            weighInPound = weightInKg * 2.2046226218488f;
        }else{
            weighInPound = value;
            weightInKg = weighInPound / 2.2046226218488f;
        }

        weightInKg = UtilityManager.precisionRound(weightInKg, 1);//(Math.floor(weightInKg * 1e1) / 1e1);
        weighInPound = UtilityManager.precisionRound(weighInPound, 1); //(Math.floor(weighInPound * 1e1) / 1e1);

        saveMeasurementValue(weighInPound, weightInKg, value);

        //change the edittext focus
        UtilityManager.hideKeyboard(getActivity());
        binding.editTextWeightValue.clearFocus();
        //end of non ble logic

    }

    @Override
    public void onConnectedToDevice(String mac) {

        super.onConnectedToDevice(mac);
        UtilityManager.savePreferenceValue(getActivity(), "weight_scale_ble_connected", true);

    }

    @Override
    public void onPermissionGranted(){

    }

    private void processReadingResponse(String mac, String message) {
//        WeightScaleAnonymousData[] weightScaleAnonymousDataArray = new Gson().fromJson(message, WeightScaleAnonymousData[].class);
        WeightScaleOnlineResult weightScaleOnlineResult = new Gson().fromJson(message, WeightScaleOnlineResult.class);

        /////////////////////////

        double weightInKg = weightScaleOnlineResult.getWeight();

        double weighInPound = weightInKg * 2.2046226218488f;

//        MWLog.e("Weight in Pound before flooring " + weighInPound);
        weighInPound = UtilityManager.precisionRound(weighInPound, 1);//(Math.floor(weighInPound * 1e1) / 1e1);//Float.parseFloat(String.format(Locale.US, "%.1f", weighInPound));
//        MWLog.e("Weight in Pound after flooring " + weighInPound);

        saveMeasurementValue(weighInPound, weightInKg, 0);

    }

    @Override
    public void onChanged(MedWandStatusNaming medWandStatusNaming) {
        super.onChanged(medWandStatusNaming);
        binding.setBleSensorConnectionStatus(medWandStatusNaming);
    }

    public void setWeightScaleUnit(boolean isKgs) {
        binding.setIsKilograms(isKgs);
    }
}
