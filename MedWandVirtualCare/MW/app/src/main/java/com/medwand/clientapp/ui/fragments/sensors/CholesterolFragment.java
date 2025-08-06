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
import com.medwand.clientapp.databinding.FragmentCholesterolBinding;
import com.medwand.clientapp.model.DeviceInformation;
import com.medwand.clientapp.model.MedWandStatusNaming;
import com.medwand.clientapp.model.OtherVitals;
import com.medwand.clientapp.model.response.CholesterolObject;
import com.medwand.clientapp.utility.Constants;
import com.medwand.clientapp.utility.MWTutorial;
import com.medwand.clientapp.utility.UtilityManager;
import org.jetbrains.annotations.NotNull;

import java.util.Calendar;
import java.util.LinkedList;

public class CholesterolFragment extends ManualEntryBaseFragment implements View.OnClickListener, CompoundButton.OnCheckedChangeListener {

    private FragmentCholesterolBinding binding;

    @Nullable
    @Override
    public @org.jetbrains.annotations.Nullable View onCreateView(@NonNull @NotNull LayoutInflater inflater, @Nullable @org.jetbrains.annotations.Nullable ViewGroup container, @Nullable @org.jetbrains.annotations.Nullable Bundle savedInstanceState) {
        binding = FragmentCholesterolBinding.inflate(inflater, container, false);
        binding.setIsRemoteExam(isRemoteExam);
        initView();
        return binding.getRoot();
    }

    @Override
    public void initView() {
        medWandViewModel.getMWLogInstance().verbose(UtilityManager.getCurrentMethodName(),"", "");
        super.initView();
        binding.setCholesterolObj(null);
        binding.setPreviousCholesterolObj(null);
        binding.setIsCholesterolDataAvailable(false);
        if(binding.layoutCardViewInformation != null) {
            binding.layoutCardViewInformation.leftButtonContainer.setVisibility(View.GONE);
            binding.layoutCardViewInformation.rightButtonContainer.setVisibility(View.GONE);
            binding.layoutCardViewInformation.textViewCurrentImagePosition.setVisibility(View.GONE);
            binding.layoutCardViewInformation.imageTutorial.setMaxHeight(400);
        }
        if(examRecordViewModel.getPatientRecord() != null && examRecordViewModel.getPatientRecord().getOtherVitals() != null && examRecordViewModel.getPatientRecord().getOtherVitals().getCholesterolHdl() != null){
            binding.setPreviousCholesterolObj(new CholesterolObject(examRecordViewModel.getPatientRecord().getOtherVitals().getCholesterolHdl(), examRecordViewModel.getPatientRecord().getOtherVitals().getCholesterolLdl(), examRecordViewModel.getPatientRecord().getOtherVitals().getCholesterolTotal()));
            binding.setIsCholesterolDataAvailable(true);
            binding.setCholesterolObj(binding.getPreviousCholesterolObj());
        }
        binding.buttonStart.setOnClickListener((v)-> startStopStreaming(true));
        initHelpTutorial();
        binding.editTextLdl.requestFocus();
        binding.setEnableSave(false);
        TextWatcher textWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {/*ignore*/}

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {/*ignore*/}

            @Override
            public void afterTextChanged(Editable editable) { updateEnableSaveButtonStatus(); }
        };
        binding.editTextHdl.addTextChangedListener(textWatcher);
        binding.editTextLdl.addTextChangedListener(textWatcher);
        binding.editTextTotal.addTextChangedListener(textWatcher);
        examViewModel.setLiveDataMedWandStatusNaming(MedWandStatusNaming.CONNECTING_MANUAL);
    }

    public void updateEnableSaveButtonStatus(){
        binding.setEnableSave(!binding.editTextHdl.getText().toString().isEmpty()
                && !binding.editTextLdl.getText().toString().isEmpty()
                && !binding.editTextTotal.getText().toString().isEmpty()
        );
    }

    public void initHelpTutorial(){
        if(getResources().getBoolean(R.bool.isPhone) && !isRemoteExam() && !UtilityManager.displayedTemperatureTutorial(getContext()) && UtilityManager.getMWSettings().isShowHelpInstructions()) {
            showTutorialDialog(MWTutorial.CHOLESTEROL, (v)->{
                new Handler().postDelayed(() -> UtilityManager.showKeyboard(getContext()), 100);
            });
        } else {
            new Handler(Looper.getMainLooper()).postDelayed(()->{
                if(isDetached() || getActivity() == null || binding.editTextLdl == null) return;
                binding.editTextLdl.requestFocus();
                UtilityManager.showKeyboard(getContext());
            }, 50);
        }

        if(binding.layoutCardViewInformation != null) {
            binding.layoutCardViewInformation.buttonPrevious.setOnClickListener(this);
            binding.layoutCardViewInformation.buttonNext.setOnClickListener(this);
            binding.layoutCardViewInformation.buttonPlayVideo.setOnClickListener(this);
            helpImages = new LinkedList<>();
            helpImages.add(R.drawable.cholesterol_icon);
            helpImagePosition = 0;
            binding.setTotalImages(helpImages.size());
            binding.layoutCardViewInformation.imageTutorial.setImageResource(helpImages.get(helpImagePosition));
            binding.layoutCardViewInformation.textViewHelpText.setText(Html.fromHtml(getString(R.string.tutorial_cholesterol)));
        }
        binding.setShowPlayVideo(false);
        updateButtonState();
        binding.helpButton.setOnClickListener((v)-> showTutorialDialog(MWTutorial.CHOLESTEROL));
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

        Integer hdl = null;
        Integer ldl = null;
        Integer totalCholesterol = null;

        try{
            hdl = Integer.parseInt(binding.editTextHdl.getText().toString());
        }catch (Exception ex){}

        try{
            ldl = Integer.parseInt(binding.editTextLdl.getText().toString());
        }catch (Exception ex){}

        try{
            totalCholesterol = Integer.parseInt(binding.editTextTotal.getText().toString());
        }catch (Exception ex){}

        CholesterolObject cholesterolObject = new CholesterolObject(hdl, ldl, totalCholesterol);
        saveMeasurementValue(cholesterolObject);

        //change the edittext focus
        UtilityManager.hideKeyboard(getActivity());
        binding.editTextHdl.clearFocus();
        binding.editTextLdl.clearFocus();
        binding.editTextTotal.clearFocus();
    }

    private void saveMeasurementValue(CholesterolObject cholesterolObject) {

        binding.setCholesterolObj(cholesterolObject);
        binding.setPreviousCholesterolObj(cholesterolObject);
        binding.setIsCholesterolDataAvailable(true);

        initPatientRecord();
        OtherVitals otherVitals = getOtherVitals();
        otherVitals.setCholesterolHdl(cholesterolObject.getHdl());
        otherVitals.setCholesterolLdl(cholesterolObject.getLdl());
        otherVitals.setCholesterolTotal(cholesterolObject.getTotal());

        examRecordViewModel.getPatientRecord().CholesterolDeviceInfo = new DeviceInformation();

        saveOtherVitals(otherVitals);
        examViewModel.setLiveDataMedWandStatusNaming(MedWandStatusNaming.NO_STARTED);

        if(isRemoteExam()){
            String timestamp = UtilityManager.formatDateTimeStamp(Calendar.getInstance().getTime());
            remoteExamViewModel.getLiveSwitch().sendCommandData("$read!$cholesterol|ACK|" + timestamp + "|<" + cholesterolObject.getLdl() + ","+ cholesterolObject.getHdl() +"," + cholesterolObject.getTotal() + "," + Constants.MANUAL_ENTRY_DEVICE_NAME + ">");
        }
    }
}
