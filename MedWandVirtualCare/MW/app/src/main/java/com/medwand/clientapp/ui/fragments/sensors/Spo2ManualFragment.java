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
import com.medwand.clientapp.databinding.FragmentSpo2ManualBinding;
import com.medwand.clientapp.model.DeviceInformation;
import com.medwand.clientapp.model.MedWandStatusNaming;
import com.medwand.clientapp.utility.Constants;
import com.medwand.clientapp.utility.MWTutorial;
import com.medwand.clientapp.utility.UtilityManager;
import mw.medwandcomm.MedWandReading;
import org.jetbrains.annotations.NotNull;

import java.util.Calendar;
import java.util.LinkedList;

public class Spo2ManualFragment extends BaseExamFragment{

    private FragmentSpo2ManualBinding binding;

    @Nullable
    @Override
    public @org.jetbrains.annotations.Nullable View onCreateView(@NonNull @NotNull LayoutInflater inflater, @Nullable @org.jetbrains.annotations.Nullable ViewGroup container, @Nullable @org.jetbrains.annotations.Nullable Bundle savedInstanceState) {
        binding = FragmentSpo2ManualBinding.inflate(inflater, container, false);
        // Handle instructions panel
        if (binding.layoutCardViewInformation != null && binding.layoutInformationContainer != null) {
            binding.layoutCardViewInformation.leftButtonContainer.setVisibility(View.GONE);
            binding.layoutCardViewInformation.rightButtonContainer.setVisibility(View.GONE);
            binding.layoutCardViewInformation.textViewCurrentImagePosition.setVisibility(View.GONE);
            binding.layoutCardViewInformation.imageTutorial.setMaxHeight(400);
            binding.layoutInformationContainer.setVisibility(isRemoteExam() ? View.GONE : View.VISIBLE);
        }
        initHelpTutorial();

        // Init screen
        binding.setPreviousReading(null);
        binding.buttonStart.setOnClickListener( v -> handleSaveReading());
        binding.editTextSpo2Value.requestFocus();
        TextWatcher textWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {/*ignore*/}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {/*ignore*/}

            @Override
            public void afterTextChanged(Editable s) {
                boolean bothFieldsPopulated = !binding.editTextSpo2Value.getText().toString().isEmpty() && !binding.editTextPulseRateValue.getText().toString().isEmpty();
                binding.setEnableSave(bothFieldsPopulated);
            }
        };
        binding.editTextSpo2Value.addTextChangedListener(textWatcher);
        binding.editTextPulseRateValue.addTextChangedListener(textWatcher);
        binding.setEnableSave(false);
        return binding.getRoot();
    }

    private void handleSaveReading() {
        String spo2Reading = binding.editTextSpo2Value.getText().toString();
        String pulseRateReading = binding.editTextPulseRateValue.getText().toString();
        Integer spo2Value = null;
        Integer pulseRateValue = null;
        try {
            spo2Value = Integer.valueOf(spo2Reading);
            pulseRateValue = Integer.valueOf(pulseRateReading);
        } catch (NumberFormatException e) { return; }

        initPatientRecord();
        examRecordViewModel.getPatientRecord().getMedWandReading().Spo2 = spo2Reading;
        examRecordViewModel.getPatientRecord().getMedWandReading().PulseRate = pulseRateReading;
        examRecordViewModel.getPatientRecord().SPo2DeviceInfo = new DeviceInformation();
        binding.setPreviousReading(examRecordViewModel.getPatientRecord().getMedWandReading());

        examViewModel.setLiveDataMedWandStatusNaming(MedWandStatusNaming.NO_STARTED);
        if(isRemoteExam()){
            String timestamp = UtilityManager.formatDateTimeStamp(Calendar.getInstance().getTime());
            remoteExamViewModel.getLiveSwitch().sendCommandData("$read!$spo2|ACK|" + timestamp + "|<" + spo2Value + "," + pulseRateValue + "," + Constants.MANUAL_ENTRY_DEVICE_NAME + ">");
        }
        UtilityManager.hideKeyboard(getActivity());
        binding.editTextSpo2Value.clearFocus();
        binding.editTextPulseRateValue.clearFocus();
        selfExamFragment.goToMedWandSpo2WithoutAck();
    }

    public void initHelpTutorial(){
        if(getResources().getBoolean(R.bool.isPhone) && !isRemoteExam() && !UtilityManager.displayedTemperatureTutorial(getContext()) && UtilityManager.getMWSettings().isShowHelpInstructions()) {
            showTutorialDialog(MWTutorial.SPO2_MANUAL, (v)->{
                new Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        UtilityManager.showKeyboard(getContext());
                    }
                }, 100);
            });
        }else{
            new Handler(Looper.getMainLooper()).postDelayed(()->{
                if(isDetached() || getActivity() == null || binding.editTextSpo2Value == null) return;
                binding.editTextSpo2Value.requestFocus();
                UtilityManager.showKeyboard(getContext());
            }, 50);
        }

        if(binding.layoutCardViewInformation != null) {
            binding.layoutCardViewInformation.buttonPrevious.setOnClickListener(v -> {});
            binding.layoutCardViewInformation.buttonNext.setOnClickListener(v -> {});
            binding.layoutCardViewInformation.buttonPlayVideo.setOnClickListener(v -> {});
            binding.setShowPlayVideo(false);
            helpImages = new LinkedList<>();
            helpImages.add(R.drawable.ic_spo2);
            helpImagePosition = 0;
            binding.setTotalImages(helpImages.size());
            binding.layoutCardViewInformation.imageTutorial.setImageResource(helpImages.get(helpImagePosition));
            updateButtonState();
            binding.layoutCardViewInformation.textViewHelpText.setText(Html.fromHtml(getString(R.string.tutorial_spo2_manual)));
        }

        binding.helpButton.setOnClickListener((v)->{
            showTutorialDialog(MWTutorial.SPO2_MANUAL);
        });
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
    public void onStop() {
        UtilityManager.hideKeyboard(getActivity());
        binding.editTextSpo2Value.clearFocus();
        binding.editTextPulseRateValue.clearFocus();
        super.onStop();
    }

    @Override
    public View getCurrentView() {
        return binding.getRoot();
    }
}
