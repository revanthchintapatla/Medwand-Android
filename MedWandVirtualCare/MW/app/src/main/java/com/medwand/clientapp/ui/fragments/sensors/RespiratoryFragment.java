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

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.medwand.clientapp.R;
import com.medwand.clientapp.databinding.FragmentRespiratoryRateBinding;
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
public class RespiratoryFragment extends ManualEntryBaseFragment implements View.OnClickListener{
    private FragmentRespiratoryRateBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentRespiratoryRateBinding.inflate(inflater, container, false);
        binding.setIsRemoteExam(isRemoteExam);

        initView();

        return binding.getRoot();
    }

    @Override
    public void initView() {
        medWandViewModel.getMWLogInstance().verbose(UtilityManager.getCurrentMethodName(),"", "");
        super.initView();

        examViewModel.setLiveDataMedWandStatusNaming(MedWandStatusNaming.CONNECTING_MANUAL);

        binding.setPreviousRespiratoryRate(-1.0f);
        binding.setRespiratoryRate(-1.0f);

        binding.layoutCardViewInformation.leftButtonContainer.setVisibility(View.GONE);
        binding.layoutCardViewInformation.rightButtonContainer.setVisibility(View.GONE);
        binding.layoutCardViewInformation.textViewCurrentImagePosition.setVisibility(View.GONE);
        binding.layoutCardViewInformation.imageTutorial.setMaxHeight(400);

        if(examRecordViewModel.getPatientRecord() != null && examRecordViewModel.getPatientRecord().getOtherVitals() != null && examRecordViewModel.getPatientRecord().getOtherVitals().getRespiratoryRate() != null){
            binding.setPreviousRespiratoryRate(examRecordViewModel.getPatientRecord().getOtherVitals().getRespiratoryRate());
        }

        binding.buttonStart.setOnClickListener((v)->{
            startStopStreaming(true);
        });

        initHelpTutorial();

        binding.setEnableSave(false);

        binding.editTextRespiratoryValue.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void afterTextChanged(Editable editable) {
                binding.setEnableSave(!binding.editTextRespiratoryValue.getText().toString().isEmpty());
            }
        });

        binding.editTextRespiratoryValue.requestFocus();
//        UtilityManager.showKeyboard(binding.editTextRespiratoryValue, getContext());



    }

    @Override
    public void onResume() {
        super.onResume();
        if (selfExamFragment != null && !isRemoteExam()) selfExamFragment.stopNavigationLock();
//        binding.setBleSensorConnectionStatus(MedWandStatusNaming.NO_STARTED);
    }

    public void initHelpTutorial(){
        if(getResources().getBoolean(R.bool.isPhone) && !isRemoteExam() && !UtilityManager.displayedTemperatureTutorial(getContext()) && UtilityManager.getMWSettings().isShowHelpInstructions()) {
            showTutorialDialog(MWTutorial.RESPIRATORY, (v)->{
                new Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        UtilityManager.showKeyboard(getContext());
                    }
                }, 100);
            });
        }else{
            new Handler(Looper.getMainLooper()).postDelayed(()->{
                if(isDetached() || getActivity() == null || binding.editTextRespiratoryValue == null) return;
                binding.editTextRespiratoryValue.requestFocus();
                UtilityManager.showKeyboard(getContext());
            }, 50);
        }

        if(binding.layoutCardViewInformation != null) {
            binding.layoutCardViewInformation.buttonPrevious.setOnClickListener(this);
            binding.layoutCardViewInformation.buttonNext.setOnClickListener(this);
            binding.layoutCardViewInformation.buttonPlayVideo.setOnClickListener(this);
            binding.setShowPlayVideo(false);
            helpImages = new LinkedList<>();
            helpImages.add(R.drawable.ic_respiratory);
//        helpImages.add(R.drawable.weightscale_2);
            helpImagePosition = 0;
            binding.setTotalImages(helpImages.size());
            binding.layoutCardViewInformation.imageTutorial.setImageResource(helpImages.get(helpImagePosition));
            updateButtonState();
            binding.layoutCardViewInformation.textViewHelpText.setText(Html.fromHtml(getString(R.string.tutorial_respiratory)));
        }

        binding.helpButton.setOnClickListener((v)->{
            showTutorialDialog(MWTutorial.RESPIRATORY);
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

    /*
    @Override
    public void onBleDataUpdate(GenericCharacteristic genericCharacteristic) {
        super.onBleDataUpdate(genericCharacteristic);

        WeightScaleTypeCharacteristic typeCharacteristic = (WeightScaleTypeCharacteristic)genericCharacteristic.getTypeCharacteristic();

        switch (typeCharacteristic){
            case WEIGHT_MEASUREMENT:{
                Integer value = (Integer) genericCharacteristic.getValue();

                MWLog.e("We got the weight value is " + value);

                float weighInPound = value.floatValue() / 100.0f;
                float weightInKg = weighInPound / 2.2046226218488f;

                binding.setWeightInPounds(String.format(Locale.US, "%.1f", weighInPound) );
                binding.setWeightInKg(String.format(Locale.US, "%.1f", weightInKg));

                initPatientRecord();
                OtherVitals otherVitals = getOtherVitals();
                otherVitals.setWeight((int)weighInPound);

                binding.setPreviousWeightInKg(binding.getWeightInKg());
                binding.setPreviousWeightInPounds(binding.getWeightInPounds());
                examViewModel.setLiveDataMedWandStatusNaming(MedWandStatusNaming.NO_STARTED);

                saveOtherVitals(otherVitals);

                if(isRemoteExam()){
                    String timestamp = UtilityManager.formatDateTimeStamp(Calendar.getInstance().getTime());
                    remoteExamViewModel.getLiveSwitch().sendCommandData("$read!$weightscale|ACK|" + timestamp + "|<" + weighInPound + ">");
                }

                mwBleConnection.stopScan();
                bleWeightScaleService.disconnect();
                binding.buttonStart.setChecked(true);

                break;
            }
        }

    }
     */

    public String getSensorName(){
        return "weightscale";
    }

    public void saveMeasurementValue(){
        String readingValue = binding.editTextRespiratoryValue.getText().toString();
        Float floatValue = null;
        try {
            floatValue = Float.parseFloat(readingValue);
        } catch (Exception ex) {}

        initPatientRecord();
        OtherVitals otherVitals = getOtherVitals();
        otherVitals.setRespiratoryRate(floatValue);

        saveOtherVitals(otherVitals);

        binding.setPreviousRespiratoryRate(floatValue);

        examViewModel.setLiveDataMedWandStatusNaming(MedWandStatusNaming.NO_STARTED);

        if(isRemoteExam()){
            String timestamp = UtilityManager.formatDateTimeStamp(Calendar.getInstance().getTime());
            remoteExamViewModel.getLiveSwitch().sendCommandData("$read!$respiratory|ACK|" + timestamp + "|<" + readingValue + "," + Constants.MANUAL_ENTRY_DEVICE_NAME + ">");
        }
    }

    @Override
    public void startStopStreaming(boolean startStreaming, boolean sleepMode) {
        if(examViewModel == null) return;

        saveMeasurementValue();

        //change the edittext focus
        UtilityManager.hideKeyboard(getActivity());
        binding.editTextRespiratoryValue.clearFocus();
    }

    @Override
    public void onConnectedToDevice(String mac) {

        super.onConnectedToDevice(mac);
    }

    @Override
    public void onPermissionGranted(){

    }

    @Override
    public void onChanged(MedWandStatusNaming medWandStatusNaming) {
        super.onChanged(medWandStatusNaming);
    }

}
