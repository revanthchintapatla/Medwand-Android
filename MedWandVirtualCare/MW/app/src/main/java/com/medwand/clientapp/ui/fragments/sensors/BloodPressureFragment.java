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
import androidx.appcompat.app.AppCompatActivity;

import com.medwand.clientapp.model.DeviceInformation;
import com.medwand.clientapp.model.MedWandStatusNaming;
import com.medwand.clientapp.model.OtherVitals;
import com.medwand.clientapp.R;
import com.medwand.clientapp.databinding.FragmentBloodpressureBinding;
import com.medwand.clientapp.ui.dialogs.WizardDialog;
import com.medwand.clientapp.utility.Constants;
import com.medwand.clientapp.utility.MWTutorial;
import com.medwand.clientapp.utility.UtilityManager;

import java.util.Calendar;
import java.util.LinkedList;

/**
 * Created by Yadrian Serrano Garcia on 11/3/21
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class BloodPressureFragment extends ManualEntryBaseFragment implements View.OnClickListener, CompoundButton.OnCheckedChangeListener {
    private FragmentBloodpressureBinding binding;
    private WizardDialog customAlertDialog;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentBloodpressureBinding.inflate(inflater, container, false);
        binding.setIsRemoteExam(isRemoteExam);


        initView();

        return binding.getRoot();
    }

    @Override
    public void initView() {
        medWandViewModel.getMWLogInstance().verbose(UtilityManager.getCurrentMethodName(), "", "");
        super.initView();

        binding.setIsBloodPressureAvailable(false);
        binding.setHeartBeat(0);
        binding.setUpperSystolic(0);
        binding.setLowerDiastolic(0);
        binding.setPreviousLowerDiastolic(-1);
        binding.setPreviousUpperSystolic(-1);

        if(binding.layoutCardViewInformation != null) {
            binding.layoutCardViewInformation.leftButtonContainer.setVisibility(View.GONE);
            binding.layoutCardViewInformation.rightButtonContainer.setVisibility(View.GONE);
            binding.layoutCardViewInformation.textViewCurrentImagePosition.setVisibility(View.GONE);
            binding.layoutCardViewInformation.imageTutorial.setMaxHeight(400);
        }

        if(examRecordViewModel.getPatientRecord() != null && examRecordViewModel.getPatientRecord().getOtherVitals() != null && examRecordViewModel.getPatientRecord().getOtherVitals().getBloodPressureDiastolic() != null && examRecordViewModel.getPatientRecord().getOtherVitals().getBloodPressureSystolic() != null ){
            binding.setPreviousLowerDiastolic(examRecordViewModel.getPatientRecord().getOtherVitals().getBloodPressureDiastolic());
            binding.setPreviousUpperSystolic(examRecordViewModel.getPatientRecord().getOtherVitals().getBloodPressureSystolic());
            binding.setIsBloodPressureAvailable(true);
        }

//        binding.buttonStart.setOnCheckedChangeListener(this);
        binding.buttonStart.setOnClickListener((v)->{
            startStopStreaming(true);

//            binding.setEnableSave(false);
        });

        initHelpTutorial();
        binding.setEnableSave(false);

        binding.editTextUpperSystolicValue.requestFocus();

        binding.editTextUpperSystolicValue.addTextChangedListener(new TextWatcher() {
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
        });

        binding.editTextLowerSystolicValue.addTextChangedListener(new TextWatcher() {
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
        });

        examViewModel.setLiveDataMedWandStatusNaming(MedWandStatusNaming.CONNECTING_MANUAL);
    }

    public void updateEnableSaveButtonStatus(){
        binding.setEnableSave(!binding.editTextUpperSystolicValue.getText().toString().isEmpty() && !binding.editTextLowerSystolicValue.getText().toString().isEmpty());
    }

    public void initHelpTutorial(){
        if(getResources().getBoolean(R.bool.isPhone) && !isRemoteExam() && !UtilityManager.displayedTemperatureTutorial(getContext()) && UtilityManager.getMWSettings().isShowHelpInstructions()) {
            showTutorialDialog(MWTutorial.BLOOD_PRESSURE, (v)->{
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

//        binding.layoutCardViewInformation.buttonPrevious.setOnClickListener(this);
//        binding.layoutCardViewInformation.buttonNext.setOnClickListener(this);
//        binding.layoutCardViewInformation.buttonPlayVideo.setOnClickListener(this);
        binding.setShowPlayVideo(false);

        if(binding.layoutCardViewInformation != null) {
            helpImages = new LinkedList<>();
            helpImages.add(R.drawable.ic_blood_pressure);
//        helpImages.add(R.drawable.bloodpressure_meter2);
//        helpImages.add(R.drawable.bloodpressure_meter3);
//        helpImages.add(R.drawable.bloodpressure_meter4);
            helpImagePosition = 0;
            binding.setTotalImages(helpImages.size());
            binding.layoutCardViewInformation.imageTutorial.setImageResource(helpImages.get(helpImagePosition));
            binding.layoutCardViewInformation.textViewHelpText.setText(Html.fromHtml(getString(R.string.tutorial_blood_pressure)));
        }
        updateButtonState();



        binding.helpButton.setOnClickListener((v)->{
            showTutorialDialog(MWTutorial.BLOOD_PRESSURE, (view) -> {
                UtilityManager.showKeyboard(getContext());
            });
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

//                binding.layoutCardViewInformation.imageTutorial.setImageResource(helpImages.get(helpImagePosition));
                updateButtonState();
                break;
            }
            case R.id.buttonNext:{
                if(helpImagePosition < helpImages.size() - 1)
                    helpImagePosition++;
//                binding.layoutCardViewInformation.imageTutorial.setImageResource(helpImages.get(helpImagePosition));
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
        return "bloodpressure";
    }

    @Override
    public void onPermissionGranted(){
    }

    @Override
    public void onCheckedChanged(CompoundButton compoundButton, boolean checked) {
        if(compoundButton.getId() == binding.buttonStart.getId()){


            if(!checked){
                customAlertDialog = new WizardDialog("", (v1)->{
                    startStopStreaming(true);
                }, (v1)->{
//                    binding.buttonStart.setChecked(true);
                    startStopStreaming(false);
                }, remoteExamViewModel == null ? null : remoteExamViewModel.getLiveSwitch());
                customAlertDialog.show( ((AppCompatActivity)getActivity()).getSupportFragmentManager(),"dialog");
            }
            else
                startStopStreaming(!checked);
        }
    }

    public void executeStartStreaming(){
        if(examViewModel == null){
            return;
        }

        examViewModel.setLiveDataMedWandStatusNaming(MedWandStatusNaming.CONNECTING);
        if(UtilityManager.hasBlePermissions(getActivity())){

        }else{

        }
    }

    @Override
    public void startStopStreaming(boolean startStreaming, boolean sleepMode) {
        if(examViewModel == null) return;

        saveMeasurementValue();

        //change the edittext focus
        UtilityManager.hideKeyboard(getActivity());
        binding.editTextUpperSystolicValue.clearFocus();
        binding.editTextLowerSystolicValue.clearFocus();
        //end of non ble logic
    }

    private void saveMeasurementValue() {
        String sys = binding.editTextUpperSystolicValue.getText().toString();
        String dia = binding.editTextLowerSystolicValue.getText().toString();
        Integer sysInt = null;
        Integer diaInt = null;
        try{
            sysInt = Integer.parseInt(sys);
        }catch ( Exception ex){}
        try{
            diaInt = Integer.parseInt(dia);
        }catch ( Exception ex){}

        binding.setIsBloodPressureAvailable(true);
        binding.setUpperSystolic(sysInt);
        binding.setLowerDiastolic(diaInt);

        OtherVitals otherVitals = getOtherVitals();

        otherVitals.setBloodPressureSystolic(sysInt);
        otherVitals.setBloodPressureDiastolic(diaInt);

        binding.setPreviousLowerDiastolic(diaInt);
        binding.setPreviousUpperSystolic(sysInt);

        initPatientRecord();

        examRecordViewModel.getPatientRecord().BloodPressureDeviceInfo = new DeviceInformation();
        saveOtherVitals(otherVitals);
        examViewModel.setLiveDataMedWandStatusNaming(MedWandStatusNaming.NO_STARTED);

        if(customAlertDialog != null)
            customAlertDialog.onReadingCompleted();

        if(isRemoteExam()){
            String timestamp = UtilityManager.formatDateTimeStamp(Calendar.getInstance().getTime());
            remoteExamViewModel.getLiveSwitch().sendCommandData("$read!$bloodpressure|ACK|"+ timestamp +"|<"+sysInt+"," + diaInt + "," + Constants.MANUAL_ENTRY_DEVICE_NAME + ">");
        }
        selfExamFragment.goToBloodPressureFragment();
    }

    @Override
    public void onChanged(MedWandStatusNaming medWandStatusNaming) {
        super.onChanged(medWandStatusNaming);
        binding.setBleSensorConnectionStatus(medWandStatusNaming);
    }

    public String getEmptyReading(){
        return "<--,-->";
    }

    @Override
    public void onResume() {
        super.onResume();
        if (selfExamFragment != null && !isRemoteExam()) selfExamFragment.stopNavigationLock();
//        binding.setBleSensorConnectionStatus(MedWandStatusNaming.NO_STARTED);
    }

    @Override
    public void onConnectedToDevice(String mac) {
        super.onConnectedToDevice(mac);
    }

    @Override
    public void onDetach() {
        super.onDetach();
        if(customAlertDialog != null){
            customAlertDialog.dismiss();
        }
    }

    @Override
    public void onDoctorLeftTheExam(View.OnClickListener onClickListenerCallback) {
        super.onDoctorLeftTheExam(onClickListenerCallback);

        if(customAlertDialog != null){
            customAlertDialog.dismiss();
        }
    }
}
