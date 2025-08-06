package com.medwand.clientapp.ui.fragments.sensors;

import android.os.Bundle;
import android.text.Html;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.medwand.clientapp.R;
import com.medwand.clientapp.databinding.FragmentPainLevel2Binding;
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
public class PainLevelFragment extends ManualEntryBaseFragment implements View.OnClickListener{
    private FragmentPainLevel2Binding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentPainLevel2Binding.inflate(inflater, container, false);
        binding.setIsRemoteExam(isRemoteExam);

        initView();

        return binding.getRoot();
    }

    @Override
    public void initView() {
        medWandViewModel.getMWLogInstance().verbose(UtilityManager.getCurrentMethodName(),"", "");
        super.initView();

        binding.setIsNumericalScale(true);
        binding.setEnableSave(true);
        binding.setSelectedNumber(0);
        binding.setPreviousReadingAvailable(false);
        binding.setBreathingValue(0);
        binding.setVocalizationValue(0);
        binding.setFacialValue(0);
        binding.setBodyValue(0);
        binding.setConsolabilityValue(0);

        if(examRecordViewModel.getPatientRecord() != null && examRecordViewModel.getPatientRecord().getOtherVitals() != null && examRecordViewModel.getPatientRecord().getOtherVitals().isStoredPainLevel()){
            binding.setPreviousIsNumericalScale(examRecordViewModel.getPatientRecord().getOtherVitals().isNumericalScale());
            if(examRecordViewModel.getPatientRecord().getOtherVitals().isNumericalScale()){
                binding.setPreviousSelectedNumber(examRecordViewModel.getPatientRecord().getOtherVitals().getNumericalValue());
            }else{
                binding.setPreviousBreathingValue(examRecordViewModel.getPatientRecord().getOtherVitals().getBreathingValue());
                binding.setPreviousVocalizationValue(examRecordViewModel.getPatientRecord().getOtherVitals().getVocalizationValue());
                binding.setPreviousFacialValue(examRecordViewModel.getPatientRecord().getOtherVitals().getFacialValue());
                binding.setPreviousBodyValue(examRecordViewModel.getPatientRecord().getOtherVitals().getBodyValue());
                binding.setPreviousConsolabilityValue(examRecordViewModel.getPatientRecord().getOtherVitals().getConsolabilityValue());
            }
            binding.setPreviousReadingAvailable(true);
        }

        binding.buttonNumericScale.setOnClickListener((v)->{
            binding.setIsNumericalScale(true);
        });
        binding.buttonPainad.setOnClickListener((v)->{
            binding.setIsNumericalScale(false);
        });

        binding.buttonN0.setOnClickListener((v)->{
            binding.setSelectedNumber(0);
        });
        binding.buttonN1.setOnClickListener((v)->{
            binding.setSelectedNumber(1);
        });
        binding.buttonN2.setOnClickListener((v)->{
            binding.setSelectedNumber(2);
        });
        binding.buttonN3.setOnClickListener((v)->{
            binding.setSelectedNumber(3);
        });
        binding.buttonN4.setOnClickListener((v)->{
            binding.setSelectedNumber(4);
        });
        binding.buttonN5.setOnClickListener((v)->{
            binding.setSelectedNumber(5);
        });
        binding.buttonN6.setOnClickListener((v)->{
            binding.setSelectedNumber(6);
        });
        binding.buttonN7.setOnClickListener((v)->{
            binding.setSelectedNumber(7);
        });
        binding.buttonN8.setOnClickListener((v)->{
            binding.setSelectedNumber(8);
        });
        binding.buttonN9.setOnClickListener((v)->{
            binding.setSelectedNumber(9);
        });
        binding.buttonN10.setOnClickListener((v)->{
            binding.setSelectedNumber(10);
        });


        binding.buttonTBreathing0.setOnClickListener((v)->{
            binding.setBreathingValue(0);
        });
        binding.buttonTBreathing1.setOnClickListener((v)->{
            binding.setBreathingValue(1);
        });
        binding.buttonTBreathing2.setOnClickListener((v)->{
            binding.setBreathingValue(2);
        });

        binding.buttonNVocalization0.setOnClickListener((v)->{
            binding.setVocalizationValue(0);
        });
        binding.buttonNVocalization1.setOnClickListener((v)->{
            binding.setVocalizationValue(1);
        });
        binding.buttonNVocalization2.setOnClickListener((v)->{
            binding.setVocalizationValue(2);
        });

        binding.buttonFacial0.setOnClickListener((v)->{
            binding.setFacialValue(0);
        });
        binding.buttonFacial1.setOnClickListener((v)->{
            binding.setFacialValue(1);
        });
        binding.buttonFacial2.setOnClickListener((v)->{
            binding.setFacialValue(2);
        });

        binding.buttonBodyLanguage0.setOnClickListener((v)->{
            binding.setBodyValue(0);
        });
        binding.buttonBodyLanguage1.setOnClickListener((v)->{
            binding.setBodyValue(1);
        });
        binding.buttonBodyLanguage2.setOnClickListener((v)->{
            binding.setBodyValue(2);
        });

        binding.buttonConsolability0.setOnClickListener((v)->{
            binding.setConsolabilityValue(0);
        });
        binding.buttonConsolability1.setOnClickListener((v)->{
            binding.setConsolabilityValue(1);
        });
        binding.buttonConsolability2.setOnClickListener((v)->{
            binding.setConsolabilityValue(2);
        });

        if(binding.layoutCardViewInformation != null) {
            binding.layoutCardViewInformation.leftButtonContainer.setVisibility(View.GONE);
            binding.layoutCardViewInformation.rightButtonContainer.setVisibility(View.GONE);
            binding.layoutCardViewInformation.textViewCurrentImagePosition.setVisibility(View.GONE);
            binding.layoutCardViewInformation.imageTutorial.setMaxHeight(400);
        }

        binding.buttonStart.setOnClickListener((v)->{
            startStopStreaming(true);
        });

        initHelpTutorial();

    }

    @Override
    public void onResume() {
        super.onResume();
        if (selfExamFragment != null && !isRemoteExam()) selfExamFragment.stopNavigationLock();
//        binding.setBleSensorConnectionStatus(MedWandStatusNaming.NO_STARTED);
    }

    public void initHelpTutorial(){
        if(getResources().getBoolean(R.bool.isPhone) && !isRemoteExam() && !UtilityManager.displayedTemperatureTutorial(getContext()) && UtilityManager.getMWSettings().isShowHelpInstructions()) {
            showTutorialDialog(MWTutorial.PAIN_LEVEL);
        }else{

        }
        if(binding.layoutCardViewInformation != null) {
            binding.layoutCardViewInformation.buttonPrevious.setOnClickListener(this);
            binding.layoutCardViewInformation.buttonNext.setOnClickListener(this);
            binding.layoutCardViewInformation.buttonPlayVideo.setOnClickListener(this);
            helpImages = new LinkedList<>();
            helpImages.add(R.drawable.painscale);
//        helpImages.add(R.drawable.weightscale_2);
            helpImagePosition = 0;
            binding.setTotalImages(helpImages.size());
            binding.layoutCardViewInformation.textViewHelpText.setText(Html.fromHtml(getString(R.string.tutorial_pain_level)));
            binding.layoutCardViewInformation.imageTutorial.setImageResource(helpImages.get(helpImagePosition));
        }

        binding.setShowPlayVideo(false);

        updateButtonState();

        binding.helpButton.setOnClickListener((v)->{
            showTutorialDialog(MWTutorial.PAIN_LEVEL);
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
    public void startStopStreaming(boolean startStreaming, boolean sleepMode) {

        if(examViewModel == null) return;

        initPatientRecord();
        OtherVitals otherVitals = getOtherVitals();

        boolean isNumericalScale = binding.getIsNumericalScale();
        otherVitals.setNumericalScale(isNumericalScale);
        binding.setPreviousIsNumericalScale(isNumericalScale);
        String unitTxt = "Numerical";
        int resultValue = 0;
        if(isNumericalScale){
            int selectedNumber = binding.getSelectedNumber();
            otherVitals.setNumericalValue(binding.getSelectedNumber());
            binding.setPreviousSelectedNumber(binding.getSelectedNumber());
            resultValue = selectedNumber;
        }else{
            unitTxt = "PAINAD";
            otherVitals.setBreathingValue(binding.getBreathingValue());
            otherVitals.setVocalizationValue(binding.getVocalizationValue());
            otherVitals.setFacialValue(binding.getFacialValue());
            otherVitals.setBodyValue(binding.getBodyValue());
            otherVitals.setConsolabilityValue(binding.getConsolabilityValue());

            binding.setPreviousConsolabilityValue(binding.getConsolabilityValue());
            binding.setPreviousBodyValue(binding.getBodyValue());
            binding.setPreviousFacialValue(binding.getFacialValue());
            binding.setPreviousVocalizationValue(binding.getVocalizationValue());
            binding.setPreviousBreathingValue(binding.getBreathingValue());
            resultValue = binding.getBreathingValue() + binding.getVocalizationValue() + binding.getFacialValue() + binding.getBodyValue() + binding.getConsolabilityValue();
        }
        otherVitals.setStoredPainLevel(true);

        binding.setPreviousReadingAvailable(true);

        saveOtherVitals(otherVitals);

        if(isRemoteExam()){
            String timestamp = UtilityManager.formatDateTimeStamp(Calendar.getInstance().getTime());
            remoteExamViewModel.getLiveSwitch().sendCommandData("$read!painlevel|ACK|" + timestamp + "|<" +  unitTxt +"," +  resultValue + "," + Constants.MANUAL_ENTRY_DEVICE_NAME + ">");
        }


    }

    @Override
    public void onConnectedToDevice(String mac) {

        super.onConnectedToDevice(mac);
    }

    @Override
    public void onPermissionGranted(){

    }
    @Override
    public void onPause() {
        super.onPause();
    }

    @Override
    public void onChanged(MedWandStatusNaming medWandStatusNaming) {
        super.onChanged(medWandStatusNaming);
    }

}
