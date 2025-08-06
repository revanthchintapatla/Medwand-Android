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
import com.medwand.clientapp.databinding.FragmentGlucoseToleranceTestBinding;
import com.medwand.clientapp.model.DeviceInformation;
import com.medwand.clientapp.model.MedWandStatusNaming;
import com.medwand.clientapp.model.OtherVitals;
import com.medwand.clientapp.model.response.GlucoseToleranceTestObject;
import com.medwand.clientapp.utility.Constants;
import com.medwand.clientapp.utility.MWTutorial;
import com.medwand.clientapp.utility.UtilityManager;
import org.jetbrains.annotations.NotNull;

import java.util.Calendar;
import java.util.LinkedList;

public class GlucoseToleranceTestFragment extends ManualEntryBaseFragment implements View.OnClickListener, CompoundButton.OnCheckedChangeListener {

    private FragmentGlucoseToleranceTestBinding binding;

    @Nullable
    @Override
    public @org.jetbrains.annotations.Nullable View onCreateView(@NonNull @NotNull LayoutInflater inflater, @Nullable @org.jetbrains.annotations.Nullable ViewGroup container, @Nullable @org.jetbrains.annotations.Nullable Bundle savedInstanceState) {
        binding = FragmentGlucoseToleranceTestBinding.inflate(inflater, container, false);
        binding.setIsRemoteExam(isRemoteExam);
        initView();
        return binding.getRoot();
    }

    @Override
    public void initView() {
        medWandViewModel.getMWLogInstance().verbose(UtilityManager.getCurrentMethodName(),"", "");
        super.initView();
        binding.setGlucoseToleranceTestObj(null);
        binding.setPreviousGlucoseToleranceTestObj(null);
        binding.setIsGttDataAvailable(false);
        if(binding.layoutCardViewInformation != null) {
            binding.layoutCardViewInformation.leftButtonContainer.setVisibility(View.GONE);
            binding.layoutCardViewInformation.rightButtonContainer.setVisibility(View.GONE);
            binding.layoutCardViewInformation.textViewCurrentImagePosition.setVisibility(View.GONE);
            binding.layoutCardViewInformation.imageTutorial.setMaxHeight(400);
        }
        if(examRecordViewModel.getPatientRecord() != null && examRecordViewModel.getPatientRecord().getOtherVitals() != null && examRecordViewModel.getPatientRecord().getOtherVitals().getGttInitial() != null){
            binding.setPreviousGlucoseToleranceTestObj(new GlucoseToleranceTestObject(examRecordViewModel.getPatientRecord().getOtherVitals().getGttInitial(), examRecordViewModel.getPatientRecord().getOtherVitals().getGtt1Hour(), examRecordViewModel.getPatientRecord().getOtherVitals().getGtt2Hour(), examRecordViewModel.getPatientRecord().getOtherVitals().getGtt3Hour()));
            binding.setIsGttDataAvailable(true);
            binding.setGlucoseToleranceTestObj(binding.getPreviousGlucoseToleranceTestObj());
        }
        binding.buttonStart.setOnClickListener((v)-> startStopStreaming(true));
        initHelpTutorial();
        binding.editTextGttInitial.requestFocus();
        binding.setEnableSave(false);
        TextWatcher textWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {/*ignore*/}

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {/*ignore*/}

            @Override
            public void afterTextChanged(Editable editable) { updateEnableSaveButtonStatus(); }
        };
        binding.editTextGttInitial.addTextChangedListener(textWatcher);
        binding.editTextGtt1hr.addTextChangedListener(textWatcher);
        binding.editTextGtt2hr.addTextChangedListener(textWatcher);
        examViewModel.setLiveDataMedWandStatusNaming(MedWandStatusNaming.CONNECTING_MANUAL);
    }

    public void updateEnableSaveButtonStatus(){
        binding.setEnableSave(!binding.editTextGttInitial.getText().toString().isEmpty()
                && !binding.editTextGtt1hr.getText().toString().isEmpty()
                && !binding.editTextGtt2hr.getText().toString().isEmpty()
        );
    }

    public void initHelpTutorial(){
        if(getResources().getBoolean(R.bool.isPhone) && !isRemoteExam() && !UtilityManager.displayedTemperatureTutorial(getContext()) && UtilityManager.getMWSettings().isShowHelpInstructions()) {
            showTutorialDialog(MWTutorial.GLUCOSE_TOLERANCE_TEST, (v)->{
                new Handler().postDelayed(() -> UtilityManager.showKeyboard(getContext()), 100);
            });
        } else {
            new Handler(Looper.getMainLooper()).postDelayed(()->{
                if(isDetached() || getActivity() == null || binding.editTextGttInitial == null) return;
                binding.editTextGttInitial.requestFocus();
                UtilityManager.showKeyboard(getContext());
            }, 50);
        }

        if(binding.layoutCardViewInformation != null) {
            binding.layoutCardViewInformation.buttonPrevious.setOnClickListener(this);
            binding.layoutCardViewInformation.buttonNext.setOnClickListener(this);
            binding.layoutCardViewInformation.buttonPlayVideo.setOnClickListener(this);
            helpImages = new LinkedList<>();
            helpImages.add(R.drawable.glucose_tolerance_test_icon);
            helpImagePosition = 0;
            binding.setTotalImages(helpImages.size());
            binding.layoutCardViewInformation.imageTutorial.setImageResource(helpImages.get(helpImagePosition));
            binding.layoutCardViewInformation.textViewHelpText.setText(Html.fromHtml(getString(R.string.tutorial_glucose_tolerance_test)));
        }
        binding.setShowPlayVideo(false);
        updateButtonState();
        binding.helpButton.setOnClickListener((v)-> showTutorialDialog(MWTutorial.GLUCOSE_TOLERANCE_TEST));
    }

    public void updateButtonState(){
        if(binding.layoutCardViewInformation != null) {
            binding.layoutCardViewInformation.buttonPrevious.setEnabled(helpImagePosition > 0);
            binding.layoutCardViewInformation.buttonNext.setEnabled(helpImagePosition + 1 < helpImages.size());
        }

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
    public void onCheckedChanged(CompoundButton compoundButton, boolean checked) {
        if(compoundButton.getId() == binding.buttonStart.getId()) startStopStreaming(!checked);
    }

    @Override
    public void startStopStreaming(boolean startStreaming, boolean sleepMode) {
        if(examViewModel == null) return;

        Integer gttInitial = null;
        Integer gtt1Hr = null;
        Integer gtt2Hr = null;
        Integer gtt3Hr = null;

        try{
            gttInitial = Integer.parseInt(binding.editTextGttInitial.getText().toString());
        }catch (Exception ex){}

        try{
            gtt1Hr = Integer.parseInt(binding.editTextGtt1hr.getText().toString());
        }catch (Exception ex){}

        try{
            gtt2Hr = Integer.parseInt(binding.editTextGtt2hr.getText().toString());
        }catch (Exception ex){}

        try {
            String gtt3HourString = binding.editTextGtt3hr.getText().toString();
            if (!gtt3HourString.isEmpty()) gtt3Hr = Integer.parseInt(gtt3HourString);
        } catch (Exception ex){}

        GlucoseToleranceTestObject glucoseToleranceTestObject = new GlucoseToleranceTestObject(gttInitial, gtt1Hr, gtt2Hr, gtt3Hr);

        saveMeasurementValue(glucoseToleranceTestObject);

        //change the edittext focus
        UtilityManager.hideKeyboard(getActivity());
        binding.editTextGttInitial.clearFocus();
        binding.editTextGtt1hr.clearFocus();
        binding.editTextGtt2hr.clearFocus();
        binding.editTextGtt3hr.clearFocus();
    }

    private void saveMeasurementValue(GlucoseToleranceTestObject glucoseToleranceTestObject) {

        binding.setGlucoseToleranceTestObj(glucoseToleranceTestObject);
        binding.setPreviousGlucoseToleranceTestObj(glucoseToleranceTestObject);
        binding.setIsGttDataAvailable(true);

        initPatientRecord();
        OtherVitals otherVitals = getOtherVitals();
        otherVitals.setGttInitial(glucoseToleranceTestObject.getGttInitial());
        otherVitals.setGtt1Hour(glucoseToleranceTestObject.getGtt1Hour());
        otherVitals.setGtt2Hour(glucoseToleranceTestObject.getGtt2Hour());
        otherVitals.setGtt3Hour(glucoseToleranceTestObject.getGtt3Hour());

        examRecordViewModel.getPatientRecord().GlucoseToleranceTestDeviceInfo = new DeviceInformation();

        saveOtherVitals(otherVitals);
        examViewModel.setLiveDataMedWandStatusNaming(MedWandStatusNaming.NO_STARTED);

        if(isRemoteExam()){
            String timestamp = UtilityManager.formatDateTimeStamp(Calendar.getInstance().getTime());
            String gtt3Hr = glucoseToleranceTestObject.getGtt3Hour() != null ? glucoseToleranceTestObject.getGtt3Hour() + "" : "--";
            remoteExamViewModel.getLiveSwitch().sendCommandData("$read!$glucoseToleranceTest|ACK|" + timestamp + "|<"+ glucoseToleranceTestObject.getGttInitial()+","+ glucoseToleranceTestObject.getGtt1Hour()+"," + glucoseToleranceTestObject.getGtt2Hour() + ","  + gtt3Hr + "," + Constants.MANUAL_ENTRY_DEVICE_NAME + ">");
        }
    }
}
