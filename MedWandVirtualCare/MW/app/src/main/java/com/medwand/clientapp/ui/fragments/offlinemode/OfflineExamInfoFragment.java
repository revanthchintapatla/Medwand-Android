package com.medwand.clientapp.ui.fragments.offlinemode;

import android.app.DatePickerDialog;
import android.content.pm.ApplicationInfo;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputFilter;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.res.ResourcesCompat;
import androidx.navigation.Navigation;
import com.medwand.clientapp.R;
import com.medwand.clientapp.databinding.FragmentOfflineExamInfoBinding;
import com.medwand.clientapp.model.OfflineExamInfo;
import com.medwand.clientapp.model.response.ExamRoomPatientEntryResponse;
import com.medwand.clientapp.ui.fragments.BasicFragment;
import com.medwand.clientapp.utility.DisableEmojiInputFilter;
import com.medwand.clientapp.utility.UtilityManager;
import org.jetbrains.annotations.NotNull;

import java.util.Calendar;
import java.util.Date;

public class OfflineExamInfoFragment extends BasicFragment {

    private FragmentOfflineExamInfoBinding binding;
    private DatePickerDialog datePickerDialog = null;
    private OfflineExamInfo offlineExamInfo = null;

    @Nullable
    @org.jetbrains.annotations.Nullable
    @Override
    public View onCreateView(@NonNull @NotNull LayoutInflater inflater, @Nullable @org.jetbrains.annotations.Nullable ViewGroup container, @Nullable @org.jetbrains.annotations.Nullable Bundle savedInstanceState) {
        binding = FragmentOfflineExamInfoBinding.inflate(inflater, container, false);
        offlineExamInfo = new OfflineExamInfo();
        String locationIdLabel = getString(R.string.location_identifier) + " (" + getString(R.string.required) + ")";
        binding.layoutLocationId.textFieldLabel.setText(locationIdLabel);
        binding.layoutLocationId.textFieldLabel.setTextColor(getResources().getColor(R.color.mw_red_w, null));
        String patientIdLabel = getString(R.string.patient_identifier) + " (" + getString(R.string.required) + ")";
        binding.layoutPatientId.textFieldLabel.setText(patientIdLabel);
        binding.layoutPatientId.textFieldLabel.setTextColor(getResources().getColor(R.color.mw_red_w, null));
        binding.layoutPatientNumber.textFieldLabel.setText(getString(R.string.patient_number));
        binding.layoutClinicianName.textFieldLabel.setText(getString(R.string.clinician_name));
        binding.layoutMedicalOfficer.textFieldLabel.setText(getString(R.string.medical_officer));
        binding.buttonExit.setOnClickListener( v -> { if (getActivity() != null) UtilityManager.closeAppAndKillProcess(getActivity()); });
        binding.buttonStartExam.setOnClickListener( v -> { if(areRequiredFieldsFilled()) startExam(); });
        // Show a date picker when the Date of Birth field is clicked
        datePickerDialog = new DatePickerDialog(getContext());
        datePickerDialog.getDatePicker().setMaxDate(new Date().getTime());
        datePickerDialog.setOnDateSetListener((view, year, month, dayOfMonth) -> {
            // TODO - make format correct for user's locale
            String dateOfBirth = (month+1) + "/" + dayOfMonth + "/" + year;
            offlineExamInfo.dateOfBirth = dateOfBirth;
            binding.layoutDob.editTextFieldEntry.setText(dateOfBirth);
        });
        binding.layoutDob.textFieldLabel.setText(getString(R.string.date_of_birth));
        binding.layoutDob.editTextFieldEntry.setFocusable(false);
        binding.layoutDob.editTextFieldEntry.setClickable(true);
        View.OnClickListener dobClickListener = v -> datePickerDialog.show();
        binding.layoutDob.editTextFieldEntry.setOnClickListener(dobClickListener);
        binding.layoutDob.getRoot().setOnClickListener(dobClickListener);
        TextWatcher textWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {/*Do Nothing*/}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {/*Do Nothing*/}

            @Override
            public void afterTextChanged(Editable s) {// Handle Start Exam button color
                // Update OfflineExamInfo with valid input
                offlineExamInfo.locationId = binding.layoutLocationId.editTextFieldEntry.getText().toString();
                offlineExamInfo.patientId = binding.layoutPatientId.editTextFieldEntry.getText().toString();
                offlineExamInfo.patientNumber = binding.layoutPatientNumber.editTextFieldEntry.getText().toString();
                offlineExamInfo.clinicianName = binding.layoutClinicianName.editTextFieldEntry.getText().toString();
                offlineExamInfo.medicalOfficer = binding.layoutMedicalOfficer.editTextFieldEntry.getText().toString();
                // Update Start Exam button color
                int buttonDrawableId = R.drawable.square_button_gray;
                if (areRequiredFieldsFilled()) buttonDrawableId = R.drawable.square_button_blue;
                binding.buttonStartExam.setBackground(ResourcesCompat.getDrawable(getResources(), buttonDrawableId, null));
            }
        };
        binding.layoutLocationId.editTextFieldEntry.addTextChangedListener(textWatcher);
        binding.layoutPatientId.editTextFieldEntry.addTextChangedListener(textWatcher);
        binding.layoutPatientNumber.editTextFieldEntry.addTextChangedListener(textWatcher);
        binding.layoutClinicianName.editTextFieldEntry.addTextChangedListener(textWatcher);
        binding.layoutMedicalOfficer.editTextFieldEntry.addTextChangedListener(textWatcher);
        // Disable Emojis on EditTexts
        binding.layoutLocationId.editTextFieldEntry.setFilters(new InputFilter[] { new DisableEmojiInputFilter() });
        binding.layoutPatientId.editTextFieldEntry.setFilters(new InputFilter[] { new DisableEmojiInputFilter() });
        binding.layoutPatientNumber.editTextFieldEntry.setFilters(new InputFilter[] { new DisableEmojiInputFilter() });
        binding.layoutClinicianName.editTextFieldEntry.setFilters(new InputFilter[] { new DisableEmojiInputFilter() });
        binding.layoutMedicalOfficer.editTextFieldEntry.setFilters(new InputFilter[] { new DisableEmojiInputFilter() });
        // Sex Selector
        binding.layoutSex.radioMale.setOnCheckedChangeListener((buttonView, isChecked) -> handleSelectedSex(OfflineExamInfo.Sex.MALE, isChecked));
        binding.layoutSex.radioFemale.setOnCheckedChangeListener((buttonView, isChecked) -> handleSelectedSex(OfflineExamInfo.Sex.FEMALE, isChecked));
        binding.layoutSex.radioNotSpecified.setOnCheckedChangeListener((buttonView, isChecked) -> handleSelectedSex(OfflineExamInfo.Sex.NOT_SPECIFIED, isChecked));

        // Make sure we have an MWLog instance
        if(medWandViewModel.getMWLogInstance() == null) {
            boolean isDebuggable = false;
            if(getContext() != null)
                isDebuggable = ((getContext().getApplicationInfo().flags & ApplicationInfo.FLAG_DEBUGGABLE) != 0);
            medWandViewModel.createMWLogInstance(getContext().getContentResolver(), getContext().getCacheDir(), isDebuggable);
        }
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull @NotNull View view, @Nullable @org.jetbrains.annotations.Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
    }

    private boolean areRequiredFieldsFilled() {
        if (offlineExamInfo == null) return false;
        boolean isLocationIdValid = offlineExamInfo.locationId != null && !offlineExamInfo.locationId.trim().isEmpty();
        boolean isPatientIdValid = offlineExamInfo.patientId != null && !offlineExamInfo.patientId.trim().isEmpty();
        return isLocationIdValid && isPatientIdValid;
    }

    private void handleSelectedSex(OfflineExamInfo.Sex sex, boolean isChecked) {
        if (!isChecked) return;
        offlineExamInfo.sex = sex;
    }

    private void startExam() {
        UtilityManager.hideKeyboard(requireActivity());
        Date dateNow = Calendar.getInstance().getTime();
        offlineExamInfo.startDateString = UtilityManager.formatDateTimeStampUTC(dateNow);
        offlineExamInfo.startDate = dateNow;
        medWandViewModel.offlineExamInfo = offlineExamInfo;
        medWandViewModel.getMWLogInstance().logStartExam(UtilityManager.getCurrentMethodName());
        ExamRoomPatientEntryResponse patientEntry = new ExamRoomPatientEntryResponse();
        Navigation.findNavController(requireView()).navigate(OfflineExamInfoFragmentDirections.actionOfflineExamInfoToSelfExam(false, patientEntry));
    }

    @Override
    public void onDestroy() {
        if (datePickerDialog != null) datePickerDialog.dismiss();
        super.onDestroy();
    }

    @Override
    public View getCurrentView() { return binding.getRoot(); }
}
