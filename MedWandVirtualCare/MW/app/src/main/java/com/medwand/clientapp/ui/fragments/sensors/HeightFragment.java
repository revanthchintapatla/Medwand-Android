package com.medwand.clientapp.ui.fragments.sensors;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.Html;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.medwand.clientapp.R;
import com.medwand.clientapp.databinding.FragmentHeightBinding;
import com.medwand.clientapp.model.ExamType;
import com.medwand.clientapp.model.MedWandStatusNaming;
import com.medwand.clientapp.model.OtherVitals;
import com.medwand.clientapp.utility.Constants;
import com.medwand.clientapp.utility.MWTutorial;
import com.medwand.clientapp.utility.UtilityManager;

import java.util.Calendar;
import java.util.LinkedList;

/**
 * Created by Yadrian Serrano Garcia on 11/3/21
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class HeightFragment extends ManualEntryBaseFragment implements View.OnClickListener, CompoundButton.OnCheckedChangeListener {
    private FragmentHeightBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentHeightBinding.inflate(inflater, container, false);
        binding.setIsRemoteExam(isRemoteExam);

        initView();

        return binding.getRoot();
    }

    @Override
    public void initView() {
        medWandViewModel.getMWLogInstance().verbose(UtilityManager.getCurrentMethodName(),"", "");
        super.initView();

        examViewModel.setLiveDataMedWandStatusNaming(MedWandStatusNaming.CONNECTING_MANUAL);

        binding.setPreviousHeightTxt(null);
        binding.setHeightTxt(null);
        binding.setUnitInInches(true);

        if(UtilityManager.examType == ExamType.DEMO_MODE || UtilityManager.examType == ExamType.OFFLINE) {
            binding.setUnitInInches(UtilityManager.getMWSettings().isHeightScaleIsCentimeter() == false);
        }else
            binding.setUnitInInches(medWandViewModel.getExamRoomPatientEntryResponseData().getValue().getHeightUnit() == null || medWandViewModel.getExamRoomPatientEntryResponseData().getValue().getHeightUnit().equalsIgnoreCase("Inches"));

        binding.layoutCardViewInformation.leftButtonContainer.setVisibility(View.GONE);
        binding.layoutCardViewInformation.rightButtonContainer.setVisibility(View.GONE);
        binding.layoutCardViewInformation.textViewCurrentImagePosition.setVisibility(View.GONE);
        binding.layoutCardViewInformation.imageTutorial.setMaxHeight(400);

        if(examRecordViewModel.getPatientRecord() != null && examRecordViewModel.getPatientRecord().getOtherVitals() != null && examRecordViewModel.getPatientRecord().getOtherVitals().getHeight() != null ){

            float prevHeight = examRecordViewModel.getPatientRecord().getOtherVitals().getHeight();
            float prevHeightInches = 0;
            float prevHeightCm = 0;
            if(examRecordViewModel.getPatientRecord().getOtherVitals().isHeightUnitCm()){
                prevHeightCm = prevHeight;
                prevHeightInches = (float)UtilityManager.precisionRound(prevHeight / 2.54f, 1 );
            }else{
                prevHeightInches = prevHeight;
                prevHeightCm = (float)UtilityManager.precisionRound(prevHeight * 2.54f, 1 );
            }

            binding.setPreviousHeightTxt(examRecordViewModel.getPatientRecord().getOtherVitals().getHeight());
            binding.setPreviousHeightInches(prevHeightInches);
            binding.setPreviousHeightCm(prevHeightCm);
        }

//        binding.buttonStart.setChecked(true);

        binding.buttonStart.setOnClickListener((v)->{
            startStopStreaming(true);
//            binding.setEnableSave(false);
        });

        initHelpTutorial();

        binding.editTextHeightValue.requestFocus();

        binding.setEnableSave(false);
        binding.editTextHeightValue.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void afterTextChanged(Editable editable) {
                binding.setEnableSave(!binding.editTextHeightValue.getText().toString().isEmpty());
            }
        });

    }

    public void initHelpTutorial(){
        if(getResources().getBoolean(R.bool.isPhone) && !isRemoteExam() && !UtilityManager.displayedTemperatureTutorial(getContext()) && UtilityManager.getMWSettings().isShowHelpInstructions()) {
            showTutorialDialog(MWTutorial.HEIGHT, (v)->{
                new Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        UtilityManager.showKeyboard(getContext());
                    }
                }, 100);
            });
        }else{
            new Handler(Looper.getMainLooper()).postDelayed(()->{
                if(isDetached() || getActivity() == null || binding.editTextHeightValue == null) return;
                binding.editTextHeightValue.requestFocus();
                UtilityManager.showKeyboard(getContext());
            }, 50);
        }

        if(binding.layoutCardViewInformation != null) {
            binding.layoutCardViewInformation.buttonPrevious.setOnClickListener(this);
            binding.layoutCardViewInformation.buttonNext.setOnClickListener(this);
            binding.layoutCardViewInformation.buttonPlayVideo.setOnClickListener(this);
            binding.setShowPlayVideo(false);
            helpImages = new LinkedList<>();
            helpImages.add(R.drawable.ic_ruler);
//        helpImages.add(R.drawable.glucometer2);
//        helpImages.add(R.drawable.glucometer3);
            helpImagePosition = 0;
            binding.setTotalImages(helpImages.size());
            binding.layoutCardViewInformation.imageTutorial.setImageResource(helpImages.get(helpImagePosition));
            updateButtonState();
            binding.layoutCardViewInformation.textViewHelpText.setText(Html.fromHtml(getString(R.string.tutorial_height)));
        }

        binding.helpButton.setOnClickListener((v)->{
            showTutorialDialog(MWTutorial.HEIGHT);
        });
    }

    public void updateButtonState(){

        binding.layoutCardViewInformation.buttonPrevious.setEnabled(helpImagePosition > 0);
        binding.layoutCardViewInformation.buttonNext.setEnabled(helpImagePosition + 1 < helpImages.size());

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
        binding.editTextHeightValue.clearFocus();
        //end of non ble logic

    }

    private void saveMeasurementValue() {
        String readingValue = binding.editTextHeightValue.getText().toString();
        float readingValueFloat = Float.parseFloat(readingValue);

        float prevHeight = readingValueFloat;
        Float prevHeightInches = null;
        Float prevHeightCm = null;
        if(binding.getUnitInInches() == false){
            prevHeightCm = prevHeight;
            prevHeightInches = (float)UtilityManager.precisionRound(prevHeight / 2.54f, 1);
        }else{
            prevHeightInches = prevHeight;
            prevHeightCm = (float)UtilityManager.precisionRound(prevHeight * 2.54f, 1);
        }

        binding.setPreviousHeightTxt(readingValueFloat);
        binding.setPreviousHeightInches(prevHeightInches);
        binding.setPreviousHeightCm(prevHeightCm);




        initPatientRecord();
        OtherVitals otherVitals = getOtherVitals();
        otherVitals.setHeight(readingValueFloat);

        if(UtilityManager.examType == ExamType.DEMO_MODE || UtilityManager.examType == ExamType.OFFLINE)
            otherVitals.setHeightUnitCm(UtilityManager.getMWSettings().isHeightScaleIsCentimeter());
        else {
            boolean isUnitCm = false;
            if(medWandViewModel.getExamRoomPatientEntryResponseData().getValue() != null && medWandViewModel.getExamRoomPatientEntryResponseData().getValue().getHeightUnit() != null)
                isUnitCm = !medWandViewModel.getExamRoomPatientEntryResponseData().getValue().getHeightUnit().equalsIgnoreCase("Inches");
            otherVitals.setHeightUnitCm(isUnitCm);
        }

        saveOtherVitals(otherVitals);

        examViewModel.setLiveDataMedWandStatusNaming(MedWandStatusNaming.NO_STARTED);

        if(isRemoteExam()){
            String timestamp = UtilityManager.formatDateTimeStamp(Calendar.getInstance().getTime());
            remoteExamViewModel.getLiveSwitch().sendCommandData("$read!$heightscale|ACK|" + timestamp + "|<" + readingValue + "," + Constants.MANUAL_ENTRY_DEVICE_NAME + ">");
        }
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

    public String getSensorName(){
        return "height";
    }

    @Override
    public void onResume() {
        super.onResume();
        if (selfExamFragment != null && !isRemoteExam()) selfExamFragment.stopNavigationLock();
    }
}
