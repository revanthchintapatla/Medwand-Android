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
import com.medwand.clientapp.databinding.FragmentWaistSizeBinding;
import com.medwand.clientapp.model.DeviceInformation;
import com.medwand.clientapp.model.ExamType;
import com.medwand.clientapp.model.MedWandStatusNaming;
import com.medwand.clientapp.model.OtherVitals;
import com.medwand.clientapp.utility.Constants;
import com.medwand.clientapp.utility.MWTutorial;
import com.medwand.clientapp.utility.UtilityManager;
import org.jetbrains.annotations.NotNull;

import java.util.Calendar;
import java.util.LinkedList;

public class WaistSizeFragment extends ManualEntryBaseFragment implements View.OnClickListener, CompoundButton.OnCheckedChangeListener {
    private FragmentWaistSizeBinding binding;

    @Nullable
    @Override
    public @org.jetbrains.annotations.Nullable View onCreateView(@NonNull @NotNull LayoutInflater inflater, @Nullable @org.jetbrains.annotations.Nullable ViewGroup container, @Nullable @org.jetbrains.annotations.Nullable Bundle savedInstanceState) {
        binding = FragmentWaistSizeBinding.inflate(inflater, container, false);
        binding.setIsRemoteExam(isRemoteExam());
        initView();
        return binding.getRoot();
    }
    @Override
    public void initView() {
        medWandViewModel.getMWLogInstance().verbose(UtilityManager.getCurrentMethodName(),"", "");
        super.initView();
        examViewModel.setLiveDataMedWandStatusNaming(MedWandStatusNaming.CONNECTING_MANUAL);

        binding.setPreviousWaistSizeTxt(null);
        binding.setWaistSizeTxt(null);
        binding.setUnitInInches(true);

        if(UtilityManager.examType == ExamType.DEMO_MODE || UtilityManager.examType == ExamType.OFFLINE) binding.setUnitInInches(UtilityManager.getMWSettings().isWaistUnitCentimeters() == false);
        else binding.setUnitInInches(medWandViewModel.getExamRoomPatientEntryResponseData().getValue().getWaistUnit() == null || medWandViewModel.getExamRoomPatientEntryResponseData().getValue().getWaistUnit().equalsIgnoreCase("Inches"));

        binding.layoutCardViewInformation.leftButtonContainer.setVisibility(View.GONE);
        binding.layoutCardViewInformation.rightButtonContainer.setVisibility(View.GONE);
        binding.layoutCardViewInformation.textViewCurrentImagePosition.setVisibility(View.GONE);
        binding.layoutCardViewInformation.imageTutorial.setMaxHeight(400);

        if(examRecordViewModel.getPatientRecord() != null && examRecordViewModel.getPatientRecord().getOtherVitals() != null && examRecordViewModel.getPatientRecord().getOtherVitals().getWaistSize() != null ){

            float prevWaistSize = examRecordViewModel.getPatientRecord().getOtherVitals().getWaistSize();
            float prevWaistSizeInches = 0;
            float prevWaistSizeCm = 0;
            if(examRecordViewModel.getPatientRecord().getOtherVitals().isWaistSizeUnitCm()){
                prevWaistSizeCm = prevWaistSize;
                prevWaistSizeInches = (float)UtilityManager.precisionRound(prevWaistSize / 2.54f, 1 );
            }else{
                prevWaistSizeInches = prevWaistSize;
                prevWaistSizeCm = (float)UtilityManager.precisionRound(prevWaistSize * 2.54f, 1 );
            }

            binding.setPreviousWaistSizeTxt(examRecordViewModel.getPatientRecord().getOtherVitals().getWaistSize());
            binding.setPreviousWaistSizeInches(prevWaistSizeInches);
            binding.setPreviousWaistSizeCm(prevWaistSizeCm);
        }

        binding.buttonStart.setOnClickListener((v)-> startStopStreaming(true));
        initHelpTutorial();
        binding.editTextWaistSizeValue.requestFocus();
        binding.setEnableSave(false);
        binding.editTextWaistSizeValue.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {/*ignore*/}

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {/*ignore*/}

            @Override
            public void afterTextChanged(Editable editable) {
                binding.setEnableSave(!binding.editTextWaistSizeValue.getText().toString().isEmpty());
            }
        });
    }

    public void initHelpTutorial(){
        if(getResources().getBoolean(R.bool.isPhone) && !isRemoteExam() && !UtilityManager.displayedTemperatureTutorial(getContext()) && UtilityManager.getMWSettings().isShowHelpInstructions()) {
            showTutorialDialog(MWTutorial.WAIST_SIZE, (v)->{
                new Handler().postDelayed(() -> UtilityManager.showKeyboard(getContext()), 100);
            });
        }else{
            new Handler(Looper.getMainLooper()).postDelayed(()->{
                if(isDetached() || getActivity() == null || binding.editTextWaistSizeValue == null) return;
                binding.editTextWaistSizeValue.requestFocus();
                UtilityManager.showKeyboard(getContext());
            }, 50);
        }

        if(binding.layoutCardViewInformation != null) {
            binding.layoutCardViewInformation.buttonPrevious.setOnClickListener(this);
            binding.layoutCardViewInformation.buttonNext.setOnClickListener(this);
            binding.layoutCardViewInformation.buttonPlayVideo.setOnClickListener(this);
            binding.setShowPlayVideo(false);
            helpImages = new LinkedList<>();
            helpImages.add(R.drawable.waist_size_icon);
            helpImagePosition = 0;
            binding.setTotalImages(helpImages.size());
            binding.layoutCardViewInformation.imageTutorial.setImageResource(helpImages.get(helpImagePosition));
            updateButtonState();
            binding.layoutCardViewInformation.textViewHelpText.setText(Html.fromHtml(getString(R.string.tutorial_waist_size)));
        }

        binding.helpButton.setOnClickListener((v)-> showTutorialDialog(MWTutorial.WAIST_SIZE));
    }
    public void updateButtonState(){
        binding.layoutCardViewInformation.buttonPrevious.setEnabled(helpImagePosition > 0);
        binding.layoutCardViewInformation.buttonNext.setEnabled(helpImagePosition + 1 < helpImages.size());
        binding.setCurrentPosition(helpImagePosition + 1);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (selfExamFragment != null && !isRemoteExam()) selfExamFragment.stopNavigationLock();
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
        if(compoundButton.getId() == binding.buttonStart.getId()) startStopStreaming(!checked);
    }

    @Override
    public void startStopStreaming(boolean startStreaming, boolean sleepMode) {
        if(examViewModel == null) return;
        saveMeasurementValue();
        //change the edittext focus
        UtilityManager.hideKeyboard(getActivity());
        binding.editTextWaistSizeValue.clearFocus();
    }

    private void saveMeasurementValue() {
        String readingValue = binding.editTextWaistSizeValue.getText().toString();
        float readingValueFloat = Float.parseFloat(readingValue);

        float prevWaistSize = readingValueFloat;
        Float prevWaistSizeInches = null;
        Float prevWaistSizeCm = null;
        if(binding.getUnitInInches() == false){
            prevWaistSizeCm = prevWaistSize;
            prevWaistSizeInches = (float)UtilityManager.precisionRound(prevWaistSize / 2.54f, 1);
        }else{
            prevWaistSizeInches = prevWaistSize;
            prevWaistSizeCm = (float)UtilityManager.precisionRound(prevWaistSize * 2.54f, 1);
        }

        binding.setPreviousWaistSizeTxt(readingValueFloat);
        binding.setPreviousWaistSizeInches(prevWaistSizeInches);
        binding.setPreviousWaistSizeCm(prevWaistSizeCm);

        initPatientRecord();
        OtherVitals otherVitals = getOtherVitals();
        otherVitals.setWaistSize(readingValueFloat);

        if(UtilityManager.examType == ExamType.DEMO_MODE || UtilityManager.examType == ExamType.OFFLINE)
            otherVitals.setWaistSizeUnitCm(UtilityManager.getMWSettings().isWaistUnitCentimeters());
        else {
            boolean isUnitCm = false;
            if(medWandViewModel.getExamRoomPatientEntryResponseData().getValue() != null && medWandViewModel.getExamRoomPatientEntryResponseData().getValue().getWaistUnit() != null)
                isUnitCm = !medWandViewModel.getExamRoomPatientEntryResponseData().getValue().getWaistUnit().equalsIgnoreCase("Inches");
            otherVitals.setWaistSizeUnitCm(isUnitCm);
        }
        examRecordViewModel.getPatientRecord().WaistSizeDeviceInfo = new DeviceInformation();
        saveOtherVitals(otherVitals);
        examViewModel.setLiveDataMedWandStatusNaming(MedWandStatusNaming.NO_STARTED);
        if(isRemoteExam()){
            String timestamp = UtilityManager.formatDateTimeStamp(Calendar.getInstance().getTime());
            remoteExamViewModel.getLiveSwitch().sendCommandData("$read!$waistSize|ACK|" + timestamp + "|<" + readingValue + "," + Constants.MANUAL_ENTRY_DEVICE_NAME + ">");
        }
    }
}
