package com.medwand.clientapp.ui.fragments.sensors;

import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.Html;
import android.text.InputFilter;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.CompoundButton;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import com.medwand.clientapp.R;
import com.medwand.clientapp.databinding.FragmentLabNotesBinding;
import com.medwand.clientapp.model.DeviceInformation;
import com.medwand.clientapp.model.MedWandStatusNaming;
import com.medwand.clientapp.model.OtherVitals;
import com.medwand.clientapp.utility.Constants;
import com.medwand.clientapp.utility.DisableEmojiInputFilter;
import com.medwand.clientapp.utility.MWTutorial;
import com.medwand.clientapp.utility.UtilityManager;
import org.jetbrains.annotations.NotNull;

import java.util.Calendar;
import java.util.LinkedList;

public class LabNotesFragment extends ManualEntryBaseFragment implements View.OnClickListener, CompoundButton.OnCheckedChangeListener {

    private FragmentLabNotesBinding binding;
    private final int MAX_CHARACTERS = 1000;

    @Nullable
    @Override
    public @org.jetbrains.annotations.Nullable View onCreateView(@NonNull @NotNull LayoutInflater inflater, @Nullable @org.jetbrains.annotations.Nullable ViewGroup container, @Nullable @org.jetbrains.annotations.Nullable Bundle savedInstanceState) {
        binding = FragmentLabNotesBinding.inflate(inflater, container, false);
        binding.setIsRemoteExam(isRemoteExam());
        initView();
        return binding.getRoot();
    }

    @Override
    public void initView() {
        medWandViewModel.getMWLogInstance().verbose(UtilityManager.getCurrentMethodName(),"", "");
        super.initView();
        examViewModel.setLiveDataMedWandStatusNaming(MedWandStatusNaming.CONNECTING_MANUAL);

        binding.setPreviousLabNotesTxt("");
        binding.setLabNotesTxt("");

        binding.layoutCardViewInformation.leftButtonContainer.setVisibility(View.GONE);
        binding.layoutCardViewInformation.rightButtonContainer.setVisibility(View.GONE);
        binding.layoutCardViewInformation.textViewCurrentImagePosition.setVisibility(View.GONE);
        binding.layoutCardViewInformation.imageTutorial.setMaxHeight(400);

        if (examRecordViewModel.unsavedLabNotes != null) {
            // Display the unsaved note and enable the save button
            binding.setPreviousLabNotesTxt(examRecordViewModel.unsavedLabNotes);
            binding.editTextLabNotes.setText(examRecordViewModel.unsavedLabNotes);
            binding.setEnableSave(true);
            binding.textStatusBar.setText("");
            binding.layoutStatusBar.setVisibility(View.GONE);
        } else if (examRecordViewModel.getPatientRecord() != null && examRecordViewModel.getPatientRecord().getOtherVitals() != null && examRecordViewModel.getPatientRecord().getOtherVitals().getLabNotes() != null && !examRecordViewModel.getPatientRecord().getOtherVitals().getLabNotes().isEmpty() ){
            // Has saved notes, no unsaved notes - display saved notes
            binding.setPreviousLabNotesTxt(examRecordViewModel.getPatientRecord().getOtherVitals().getLabNotes());
            binding.editTextLabNotes.setText(examRecordViewModel.getPatientRecord().getOtherVitals().getLabNotes());
            binding.setEnableSave(false);
            binding.textStatusBar.setText(getString(R.string.captured));
            binding.layoutStatusBar.setVisibility(View.VISIBLE);
        } else binding.setEnableSave(false);

        binding.buttonStart.setOnClickListener((v)-> startStopStreaming(true));
        initHelpTutorial();
        binding.editTextLabNotes.requestFocus();
        binding.editTextLabNotes.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {/*ignore*/}

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {/*ignore*/}

            @Override
            public void afterTextChanged(Editable editable) {
                if (isRemoteExam()) return;
                binding.setEnableSave(true);
                // Show character counter while editing
                binding.layoutStatusBar.setVisibility(View.VISIBLE);
                String characterCounterStatus = binding.editTextLabNotes.getText().toString().length() + "/" + MAX_CHARACTERS;
                binding.textStatusBar.setText(characterCounterStatus);
            }
        });
        // Dismiss keyboard by tapping the EditText
        binding.editTextLabNotes.setOnClickListener(v -> {
            if (ViewCompat.getRootWindowInsets(binding.getRoot()) == null || getActivity() == null) return;
            boolean isKeyboardVisible = ViewCompat.getRootWindowInsets(binding.getRoot()).isVisible(WindowInsetsCompat.Type.ime());
            if (isKeyboardVisible) {
                UtilityManager.hideKeyboard(getActivity());
                binding.editTextLabNotes.clearFocus();
                // If the entered text has not changed then show Captured, if it has changed then hide status bar
                String savedNotes = null;
                if(examRecordViewModel.getPatientRecord() != null && examRecordViewModel.getPatientRecord().getOtherVitals() != null && examRecordViewModel.getPatientRecord().getOtherVitals().getLabNotes() != null)
                    savedNotes = examRecordViewModel.getPatientRecord().getOtherVitals().getLabNotes();
                if (binding.editTextLabNotes.getText().toString().equals(savedNotes)) {
                    binding.textStatusBar.setText(getString(R.string.captured));
                    binding.layoutStatusBar.setVisibility(View.VISIBLE);
                } else {
                    binding.textStatusBar.setText("");
                    binding.layoutStatusBar.setVisibility(View.GONE);
                }
            }
        });
        binding.editTextLabNotes.setFilters(new InputFilter[] { new DisableEmojiInputFilter(), new InputFilter.LengthFilter(MAX_CHARACTERS) });
        binding.editTextLabNotes.setEnabled(!isRemoteExam()); // Disable edit for remote exam
        if(isRemoteExam()){
            binding.editTextLabNotes.setHint(""); // Don't show EditText hint in remote exam
            binding.buttonStart.setVisibility(View.GONE); // Hide save button for remote exam
        }
    }

    public void initHelpTutorial(){
        if(getResources().getBoolean(R.bool.isPhone) && !isRemoteExam() && !UtilityManager.displayedTemperatureTutorial(getContext()) && UtilityManager.getMWSettings().isShowHelpInstructions()) {
            showTutorialDialog(MWTutorial.LAB_NOTES, (v)->{
                if (!isRemoteExam()) // Don't show keyboard in remote exam
                    new Handler().postDelayed(() -> UtilityManager.showKeyboard(getContext()), 100);
            });
        }else if (!isRemoteExam()) { // Don't show keyboard in remote exam
            new Handler(Looper.getMainLooper()).postDelayed(()->{
                if(isDetached() || getActivity() == null ) return;
                binding.editTextLabNotes.requestFocus();
                UtilityManager.showKeyboard(getContext());
            }, 50);
        }

        if(binding.layoutCardViewInformation != null) {
            binding.layoutCardViewInformation.buttonPrevious.setOnClickListener(this);
            binding.layoutCardViewInformation.buttonNext.setOnClickListener(this);
            binding.layoutCardViewInformation.buttonPlayVideo.setOnClickListener(this);
            binding.setShowPlayVideo(false);
            helpImages = new LinkedList<>();
            helpImages.add(R.drawable.lab_notes_icon);
            helpImagePosition = 0;
            binding.setTotalImages(helpImages.size());
            binding.layoutCardViewInformation.imageTutorial.setImageResource(helpImages.get(helpImagePosition));
            updateButtonState();
            binding.layoutCardViewInformation.textViewHelpText.setText(Html.fromHtml(getString(R.string.tutorial_lab_notes)));
        }

        binding.helpButton.setOnClickListener((v)-> showTutorialDialog(MWTutorial.LAB_NOTES));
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
        // Store any unsaved lab notes
        if (examRecordViewModel != null) {
            String currentLabNotes = binding.editTextLabNotes.getText().toString();
            String savedLabNotes = null;
            if (examRecordViewModel.getPatientRecord() != null && examRecordViewModel.getPatientRecord().getOtherVitals() != null)
                savedLabNotes = examRecordViewModel.getPatientRecord().getOtherVitals().getLabNotes();
            if (!currentLabNotes.equals(savedLabNotes)) {
                examRecordViewModel.unsavedLabNotes = currentLabNotes;
            }
        }
        super.onStop();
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
        binding.editTextLabNotes.clearFocus();
    }

    public void onReceivedLabNotes(String labNotes) {
        // Display Lab Notes sent by doctor and save to PatientRecord
        binding.editTextLabNotes.setText(labNotes);
        binding.setPreviousLabNotesTxt(labNotes);
        initPatientRecord();
        OtherVitals otherVitals = getOtherVitals();
        otherVitals.setLabNotes(labNotes);
        examRecordViewModel.getPatientRecord().LabNotesDeviceInfo = new DeviceInformation();
        saveOtherVitals(otherVitals);
        examViewModel.setLiveDataMedWandStatusNaming(MedWandStatusNaming.NO_STARTED);
        binding.textStatusBar.setText(getString(R.string.captured));
        binding.layoutStatusBar.setVisibility(View.VISIBLE);
    }

    private void saveMeasurementValue() {
        String labNotes = binding.editTextLabNotes.getText().toString();
        binding.setPreviousLabNotesTxt(labNotes);
        initPatientRecord();
        OtherVitals otherVitals = getOtherVitals();
        otherVitals.setLabNotes(labNotes);
        examRecordViewModel.getPatientRecord().LabNotesDeviceInfo = new DeviceInformation();
        saveOtherVitals(otherVitals);
        examViewModel.setLiveDataMedWandStatusNaming(MedWandStatusNaming.NO_STARTED);
        binding.textStatusBar.setText(getString(R.string.captured));
        binding.layoutStatusBar.setVisibility(View.VISIBLE);
        binding.setEnableSave(false);
        examRecordViewModel.unsavedLabNotes = null;
    }
}
