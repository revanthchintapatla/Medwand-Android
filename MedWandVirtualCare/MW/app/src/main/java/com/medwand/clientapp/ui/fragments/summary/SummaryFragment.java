package com.medwand.clientapp.ui.fragments.summary;

import android.os.Bundle;
import android.text.InputFilter;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.*;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.FragmentTransaction;
import androidx.navigation.Navigation;
import com.medwand.clientapp.R;
import com.medwand.clientapp.databinding.FragmentSummaryBinding;
import com.medwand.clientapp.databinding.LayoutSummarySensorBinding;
import com.medwand.clientapp.model.ExamType;
import com.medwand.clientapp.model.OtherVitals;
import com.medwand.clientapp.model.PatientRecord;
import com.medwand.clientapp.model.ui.SummarySensorModel;
import com.medwand.clientapp.ui.dialogs.GenericAlertDialog;
import com.medwand.clientapp.ui.fragments.sensors.BaseExamFragment;
import com.medwand.clientapp.utility.DisableEmojiInputFilter;
import com.medwand.clientapp.utility.UtilityManager;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Locale;

public class SummaryFragment extends BaseExamFragment {

    private FragmentSummaryBinding binding;
    private GenericAlertDialog saveAndExitDialog;

    @Nullable
    @Override
    public @org.jetbrains.annotations.Nullable View onCreateView(@NonNull @NotNull LayoutInflater inflater, @Nullable @org.jetbrains.annotations.Nullable ViewGroup container, @Nullable @org.jetbrains.annotations.Nullable Bundle savedInstanceState) {
        binding = FragmentSummaryBinding.inflate(inflater, container, false);
        // Init patient/practitioner notes
        binding.layoutPatientNotes.textNotesHeader.setText(getString(R.string.patient_note));
        binding.layoutPractitionerNotes.textNotesHeader.setText(getString(R.string.doctor_note));
        if (medWandViewModel.getRemoteExamData().getPatientNotes() != null && !medWandViewModel.getRemoteExamData().getPatientNotes().isEmpty()) {
            binding.layoutPatientNotes.editTextNotes.setText(medWandViewModel.getRemoteExamData().getPatientNotes());
        }
        if (medWandViewModel.getRemoteExamData().getDoctorNotes() != null && !medWandViewModel.getRemoteExamData().getDoctorNotes().isEmpty()) {
            binding.layoutPractitionerNotes.editTextNotes.setText(medWandViewModel.getRemoteExamData().getDoctorNotes());
        }
        binding.layoutPatientNotes.editTextNotes.setOnClickListener( v -> dismissNotesKeyboard());
        binding.layoutPractitionerNotes.editTextNotes.setOnClickListener( v -> dismissNotesKeyboard());
        binding.layoutPatientNotes.editTextNotes.setFilters(new InputFilter[] { new DisableEmojiInputFilter() });
        binding.layoutPractitionerNotes.editTextNotes.setFilters(new InputFilter[] { new DisableEmojiInputFilter() });
        switch (UtilityManager.examType) {
            case NONE:
            case LOCAL:
            case DEMO_MODE:
            case REMOTE:
                binding.layoutPatientNotes.getRoot().setVisibility(View.GONE);
                binding.layoutPractitionerNotes.getRoot().setVisibility(View.GONE);
                break;
            case PATIENT:
                binding.layoutPatientNotes.getRoot().setVisibility(View.VISIBLE);
                binding.layoutPractitionerNotes.getRoot().setVisibility(View.GONE);
                break;
            case OFFLINE:
            case PCC_EXAM:
            case ON_SITE:
                binding.layoutPatientNotes.getRoot().setVisibility(View.VISIBLE);
                binding.layoutPractitionerNotes.getRoot().setVisibility(View.VISIBLE);
                break;

        }

        // Populate Sensor Section
        ArrayList<SummarySensorModel> sensors = getSensorModels();
        for (int i = 0; i < sensors.size() ; i++) {
            LayoutSummarySensorBinding sensorView = LayoutSummarySensorBinding.inflate(getLayoutInflater(), null, false);
            sensorView.getRoot().setId(View.generateViewId());
            int width = getResources().getDimensionPixelSize(R.dimen.summary_sensor_width);
            int height = getResources().getDimensionPixelSize(R.dimen.summary_sensor_height);
            sensorView.getRoot().setLayoutParams(new ViewGroup.LayoutParams(width, height));
            sensorView.imageSensor.setImageResource(sensors.get(i).getIconId());
            sensorView.textSensorHeader.setText(sensors.get(i).getTitle());
            // Component 1
            if (sensors.get(i).getLabel1() != null) sensorView.textReading1Label.setText(sensors.get(i).getLabel1());
            if (sensors.get(i).getValue1() != null) sensorView.textReading1Value.setText(sensors.get(i).getValue1());
            else if (sensors.get(i).getNumComponents() >= 1) sensorView.textReading1Value.setText("--");
            if (sensors.get(i).getUnit1() != null) sensorView.textReading1Unit.setText(sensors.get(i).getUnit1());
            // Component 2
            if (sensors.get(i).getLabel2() != null) sensorView.textReading2Label.setText(sensors.get(i).getLabel2());
            if (sensors.get(i).getValue2() != null) sensorView.textReading2Value.setText(sensors.get(i).getValue2());
            else if (sensors.get(i).getNumComponents() >= 2) sensorView.textReading2Value.setText("--");
            if (sensors.get(i).getUnit2() != null) sensorView.textReading2Unit.setText(sensors.get(i).getUnit2());
            // Component 3
            if (sensors.get(i).getLabel3() != null) sensorView.textReading3Label.setText(sensors.get(i).getLabel3());
            if (sensors.get(i).getValue3() != null) sensorView.textReading3Value.setText(sensors.get(i).getValue3());
            else if (sensors.get(i).getNumComponents() >= 3) sensorView.textReading3Value.setText("--");
            if (sensors.get(i).getUnit3() != null) sensorView.textReading3Unit.setText(sensors.get(i).getUnit3());
            // Component 4
            if (sensors.get(i).getLabel4() != null) sensorView.textReading4Label.setText(sensors.get(i).getLabel4());
            if (sensors.get(i).getValue4() != null) sensorView.textReading4Value.setText(sensors.get(i).getValue4());
            else if (sensors.get(i).getNumComponents() >= 4) sensorView.textReading4Value.setText("--");
            if (sensors.get(i).getUnit4() != null) sensorView.textReading4Unit.setText(sensors.get(i).getUnit4());
            // Device Name
            if (sensors.get(i).getDeviceName() != null) sensorView.textDeviceName.setText(sensors.get(i).getDeviceName());
            else sensorView.textDeviceName.setText("--");

            binding.layoutSensors.addView(sensorView.getRoot(), i);
            binding.flowSensors.addView(sensorView.getRoot());
        }

        // Stethoscope, Camera, Qt Medical
        FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
        StethoscopeRecordFragment stethoscopeRecordFragment = new StethoscopeRecordFragment();
        fragmentTransaction.replace(R.id.frameLayoutStethoscope, stethoscopeRecordFragment);
        CameraRecordFragment cameraRecordFragment = new CameraRecordFragment();
        fragmentTransaction.replace(R.id.frameLayoutCamera, cameraRecordFragment);
        QtMedicalRecordFragment qtMedicalRecordFragment = new QtMedicalRecordFragment();
        fragmentTransaction.replace(R.id.frameLayoutQtMedicalEcg, qtMedicalRecordFragment);
        fragmentTransaction.commit();

        // Lab Notes
        if (examRecordViewModel.getPatientRecord() != null && examRecordViewModel.getPatientRecord().getOtherVitals() != null && examRecordViewModel.getPatientRecord().getOtherVitals().getLabNotes() != null) {
            binding.textLabNotes.setText(examRecordViewModel.getPatientRecord().getOtherVitals().getLabNotes());
            binding.textNoLabNotes.setVisibility(View.GONE);
        } else {
          binding.textNoLabNotes.setVisibility(View.VISIBLE);
        }

        // Bottom Buttons
        binding.buttonReturnSession.setOnClickListener(v -> {
            updatePatientAndDoctorNotes();
            if (getActivity() != null) getActivity().onBackPressed();
        });
        binding.buttonSaveExit.setOnClickListener( v -> {
            updatePatientAndDoctorNotes();
            showSaveAndExitDialog();
        });
        return binding.getRoot();
    }

    private void dismissNotesKeyboard() {
        if (ViewCompat.getRootWindowInsets(binding.getRoot()) == null || getActivity() == null) return;
        boolean isKeyboardVisible = ViewCompat.getRootWindowInsets(binding.getRoot()).isVisible(WindowInsetsCompat.Type.ime());
        if (isKeyboardVisible) {
            UtilityManager.hideKeyboard(getActivity());
            binding.layoutPatientNotes.editTextNotes.clearFocus();
            binding.layoutPractitionerNotes.editTextNotes.clearFocus();
        }
    }

    private void updatePatientAndDoctorNotes() {
        String patientNote = binding.layoutPatientNotes.editTextNotes.getText().toString();
        if (patientNote != null && !patientNote.isEmpty()) medWandViewModel.getRemoteExamData().setPatientNotes(patientNote);

        String doctorNote = binding.layoutPractitionerNotes.editTextNotes.getText().toString();
        if (doctorNote != null && !doctorNote.isEmpty()) medWandViewModel.getRemoteExamData().setDoctorNotes(doctorNote);
    }

    private void showSaveAndExitDialog() {
        saveAndExitDialog = new GenericAlertDialog(
                getActivity(),
                getString(R.string.exit_session),
                getString(R.string.are_you_sure),
                getString(R.string.text_yes_exit),
                view -> {
                    UtilityManager.processedDeepLink = false;
                    UtilityManager.currentDeepLink = null;
                    Navigation.findNavController(requireView()).navigate(SummaryFragmentDirections.actionSummaryToSessionCompleted());
                },
                getString(R.string.cancel),
                null
        );
        saveAndExitDialog.setOnDismissListener(dialog -> saveAndExitDialog = null);
        saveAndExitDialog.show();
    }

    @Override
    public View getCurrentView() {
        return binding.getRoot();
    }

    private ArrayList<SummarySensorModel> getSensorModels() {
        ArrayList<SummarySensorModel> sensorModels = new ArrayList<>();
        PatientRecord patientRecord = examRecordViewModel.getPatientRecord();
        OtherVitals otherVitals = patientRecord.getOtherVitals();
        // Thermometer
        String temperatureValue = null;
        boolean isCelsius = false;
        if (patientRecord.getMedWandReading() != null && patientRecord.getMedWandReading().TempObject != null) {
            temperatureValue = patientRecord.getMedWandReading().TempObject;
            if (temperatureValue != null) {
                String[] tempSplit = temperatureValue.split(";");
                if (Boolean.parseBoolean(tempSplit[1])) {
                    isCelsius = true;
                    temperatureValue = UtilityManager.convertToCelsius(Double.parseDouble(tempSplit[0])) + "";
                } else {
                    isCelsius = false;
                    temperatureValue = tempSplit[0];
                }
                if (temperatureValue != null) temperatureValue = String.format(Locale.US, "%.1f", Float.parseFloat(temperatureValue));
            } else temperatureValue = null;
        } else {
            if (UtilityManager.examType == ExamType.DEMO_MODE || UtilityManager.examType == ExamType.OFFLINE)
                isCelsius = UtilityManager.getMWSettings().isThermometerScaleIsCelsius();
            else isCelsius = medWandViewModel.getExamRoomPatientEntryResponseData().getValue().getThermometerUnit() == null || medWandViewModel.getExamRoomPatientEntryResponseData().getValue().getThermometerUnit().equalsIgnoreCase("Celsius");
        }
        String tempUnit = isCelsius ? getString(R.string.celsius_degree) : getString(R.string.fahrenheit_degree);
        String tempDeviceName = patientRecord.TempDeviceInfo != null ? patientRecord.TempDeviceInfo.getDeviceName() : null;
        sensorModels.add (new SummarySensorModel(R.drawable.ic_temperature, getString(R.string.temperature_title), tempDeviceName,
                null, temperatureValue, tempUnit));
        // Pulse Oximeter
        String spo2Value = null;
        String pulseRateValue = null;
        if (patientRecord.getMedWandReading() != null && patientRecord.getMedWandReading().Spo2 != null)
            spo2Value = patientRecord.getMedWandReading().Spo2;
        if (patientRecord.getMedWandReading() != null && patientRecord.getMedWandReading().PulseRate != null)
            pulseRateValue = patientRecord.getMedWandReading().PulseRate;
        String spo2DeviceName = patientRecord.SPo2DeviceInfo != null ? patientRecord.SPo2DeviceInfo.getDeviceName() : null;
        sensorModels.add(new SummarySensorModel(R.drawable.ic_spo2, getString(R.string.spo2_title), spo2DeviceName,
                getString(R.string.spo2_txt), spo2Value, "%",
                getString(R.string.pulse_rate), pulseRateValue, getString(R.string.ppm)));

        // Blood Pressure
        String systolicValue = null;
        String diastolicValue = null;
        if (otherVitals != null && otherVitals.getBloodPressureSystolic() != null)
            systolicValue = otherVitals.getBloodPressureSystolic() + "";
        if (otherVitals != null && otherVitals.getBloodPressureDiastolic() != null)
            diastolicValue = otherVitals.getBloodPressureDiastolic() + "";
        String bloodPressureDeviceName = patientRecord.BloodPressureDeviceInfo != null && otherVitals != null && otherVitals.getBloodPressureSystolic() != null ? patientRecord.BloodPressureDeviceInfo.getDeviceName() : null;
        sensorModels.add(new SummarySensorModel(R.drawable.ic_blood_pressure, getString(R.string.blood_pressure), bloodPressureDeviceName,
                null, systolicValue, getString(R.string.systolic),
                null, diastolicValue, getString(R.string.diastolic)));

        // Weight Scale
        boolean isKg = false;
        if (otherVitals != null) isKg = otherVitals.isWeightUnitKg();
        else {
            if (UtilityManager.examType == ExamType.DEMO_MODE || UtilityManager.examType == ExamType.OFFLINE)
                isKg = UtilityManager.getMWSettings().isWeightScaleUnitKg();
            else isKg = medWandViewModel.getExamRoomPatientEntryResponseData().getValue().getWeightUnit() == null || medWandViewModel.getExamRoomPatientEntryResponseData().getValue().getWeightUnit().equalsIgnoreCase("Kilograms");
        }
        String weightValue = null;
        if (otherVitals != null && otherVitals.getWeight() != null) weightValue = otherVitals.getWeight() + "";
        String weightUnit = isKg ? getString(R.string.kg) : getString(R.string.lbs);
        String weightDeviceName = patientRecord.WeightDeviceInfo != null && otherVitals != null && otherVitals.getWeight() != null  ? patientRecord.WeightDeviceInfo.getDeviceName() : null;
        sensorModels.add(new SummarySensorModel(R.drawable.ic_scale, getString(R.string.weight_scale), weightDeviceName,
                null, weightValue, weightUnit));

        // Height Scale
        boolean isHeightCm = false;
        if (otherVitals != null) isHeightCm = otherVitals.isHeightUnitCm();
        else {
            if (UtilityManager.examType == ExamType.DEMO_MODE || UtilityManager.examType == ExamType.OFFLINE) isHeightCm = UtilityManager.getMWSettings().isHeightScaleIsCentimeter();
            else isHeightCm = medWandViewModel.getExamRoomPatientEntryResponseData().getValue().getHeightUnit() == null || medWandViewModel.getExamRoomPatientEntryResponseData().getValue().getHeightUnit().equalsIgnoreCase("Inches");
        }
        String heightValue = null;
        if (otherVitals != null && otherVitals.getHeight() != null) heightValue = otherVitals.getHeight() + "";
        String heightUnit = isHeightCm ? getString(R.string.cm) : getString(R.string.inches);
        String heightDeviceName = patientRecord.HeightDeviceInfo != null && otherVitals != null && otherVitals.getHeight() != null ? patientRecord.HeightDeviceInfo.getDeviceName() : null;
        sensorModels.add(new SummarySensorModel(R.drawable.ic_ruler, getString(R.string.height_scale), heightDeviceName,
                null, heightValue, heightUnit));

        // Glucometer
        String glucometerValue = null;
        if (otherVitals != null && otherVitals.getGlucoseLevel() != null) glucometerValue = otherVitals.getGlucoseLevel() + "";
        String glucometerDeviceName = patientRecord.GlucometerDeviceInfo != null && otherVitals != null && otherVitals.getGlucoseLevel() != null ? patientRecord.GlucometerDeviceInfo.getDeviceName() : null;
        sensorModels.add(new SummarySensorModel(R.drawable.ic_glucometer, getString(R.string.glucometer), glucometerDeviceName,
                null, glucometerValue, getString(R.string.glucose_level_unit)));

        // Respiratory
        String respiratoryValue = null;
        if (otherVitals != null && otherVitals.getRespiratoryRate() != null) respiratoryValue = otherVitals.getRespiratoryRate() + "";
        String respiratoryDeviceName = patientRecord.RespiratoryDeviceInfo != null && otherVitals != null && otherVitals.getRespiratoryRate() != null ? patientRecord.RespiratoryDeviceInfo.getDeviceName() : null;
        sensorModels.add(new SummarySensorModel(R.drawable.ic_respiratory, getString(R.string.respiratory), respiratoryDeviceName,
                null, respiratoryValue, getString(R.string.bpm)));

        // Pain Level
        String painLevelValue = null;
        if (otherVitals != null && otherVitals.isStoredPainLevel()){
            if (otherVitals.isNumericalScale()) painLevelValue = otherVitals.getNumericalValue() + "";
            else painLevelValue = otherVitals.getNoneNumericalValue() + "";
        }
        String painLevelUnit = null;
        if(otherVitals != null) painLevelUnit = otherVitals.isNumericalScale() ? "Numeric" : "PAINAD";
        String painLevelDeviceName = patientRecord.PainLevelDeviceInfo != null && otherVitals != null && otherVitals.isStoredPainLevel() ? patientRecord.PainLevelDeviceInfo.getDeviceName() : null;
        sensorModels.add(new SummarySensorModel(R.drawable.ic_painlevel, getString(R.string.painLevel), painLevelDeviceName,
                null, painLevelValue, painLevelUnit));

        // Spirometer
        String pefValue = null;
        String fev1Value = null;
        String fvcValue = null;
        if (otherVitals != null && otherVitals.getSpirometerPEF() != null) pefValue = otherVitals.getSpirometerPEF() + "";
        if (otherVitals != null && otherVitals.getSpirometerFEV1() != null) fev1Value = otherVitals.getSpirometerFEV1() + "";
        if (otherVitals != null && otherVitals.getSpirometerFVC() != null) fvcValue = otherVitals.getSpirometerFVC() + "";
        String spirometerDeviceName = patientRecord.SpirometerDeviceInfo != null && otherVitals != null && otherVitals.getSpirometerPEF()  != null ? patientRecord.SpirometerDeviceInfo.getDeviceName() : null;
        sensorModels.add(new SummarySensorModel(R.drawable.ic_breath_svgrepo_com, getString(R.string.spirometer), spirometerDeviceName,
                getString(R.string.pef), pefValue, null,
                getString(R.string.fev1), fev1Value, null,
                getString(R.string.fvc), fvcValue, null));

        // Waist Size
        boolean isWaistSizeCm = false;
        if (otherVitals != null) isWaistSizeCm = otherVitals.isHeightUnitCm();
        else {
            if (UtilityManager.examType == ExamType.DEMO_MODE || UtilityManager.examType == ExamType.OFFLINE) isWaistSizeCm = UtilityManager.getMWSettings().isWaistUnitCentimeters();
            else isWaistSizeCm = medWandViewModel.getExamRoomPatientEntryResponseData().getValue().getWaistUnit() == null || medWandViewModel.getExamRoomPatientEntryResponseData().getValue().getWaistUnit().equalsIgnoreCase("Inches");
        }
        String waistSizeValue = null;
        if (otherVitals != null && otherVitals.getWaistSize() != null) waistSizeValue = otherVitals.getWaistSize() + "";
        String waistSizeUnit = isWaistSizeCm ? getString(R.string.cm) : getString(R.string.inches);
        String waistSizeDeviceName = patientRecord.WaistSizeDeviceInfo != null && otherVitals != null && otherVitals.getWaistSize() != null ? patientRecord.WaistSizeDeviceInfo.getDeviceName() : null;
        sensorModels.add(new SummarySensorModel(R.drawable.waist_size_icon, getString(R.string.waist_size), waistSizeDeviceName,
                null, waistSizeValue, waistSizeUnit));

        // Glucose Tolerance Test
        String gttInitialValue = null;
        String gtt1HourValue = null;
        String gtt2HourValue = null;
        String gtt3HourValue = null;
        if (otherVitals != null && otherVitals.getGttInitial() != null) gttInitialValue = otherVitals.getGttInitial() + "";
        if (otherVitals != null && otherVitals.getGtt1Hour() != null) gtt1HourValue = otherVitals.getGtt1Hour() + "";
        if (otherVitals != null && otherVitals.getGtt2Hour() != null) gtt2HourValue = otherVitals.getGtt2Hour() + "";
        if (otherVitals != null && otherVitals.getGtt3Hour() != null) gtt3HourValue = otherVitals.getGtt3Hour() + "";
        String glucoseToleranceTestDeviceName = patientRecord.GlucoseToleranceTestDeviceInfo != null && otherVitals != null && otherVitals.getGttInitial() != null ? patientRecord.GlucoseToleranceTestDeviceInfo.getDeviceName() : null;
        sensorModels.add(new SummarySensorModel(R.drawable.glucose_tolerance_test_icon, getString(R.string.glucose_tolerance_test), glucoseToleranceTestDeviceName,
                getString(R.string.glucose_tolerance_test_initial), gttInitialValue, getString(R.string.glucose_level_unit),
                getString(R.string.glucose_tolerance_test_1_hr), gtt1HourValue, getString(R.string.glucose_level_unit),
                getString(R.string.glucose_tolerance_test_2_hr), gtt2HourValue, getString(R.string.glucose_level_unit),
                getString(R.string.glucose_tolerance_test_3_hr), gtt3HourValue, getString(R.string.glucose_level_unit)));

        // Cholesterol
        String ldlCholesterolValue = null;
        String hdlCholesterolValue = null;
        String totalCholesterolValue = null;
        if (otherVitals != null && otherVitals.getCholesterolLdl() != null) ldlCholesterolValue = otherVitals.getCholesterolLdl() + "";
        if (otherVitals != null && otherVitals.getCholesterolHdl() != null) hdlCholesterolValue = otherVitals.getCholesterolHdl() + "";
        if (otherVitals != null && otherVitals.getCholesterolTotal() != null) totalCholesterolValue = otherVitals.getCholesterolTotal() + "";
        String cholesterolDeviceName = patientRecord.CholesterolDeviceInfo != null && otherVitals != null && otherVitals.getCholesterolLdl() != null ? patientRecord.CholesterolDeviceInfo.getDeviceName() : null;
        sensorModels.add(new SummarySensorModel(R.drawable.cholesterol_icon, getString(R.string.cholesterol), cholesterolDeviceName,
                getString(R.string.ldl), ldlCholesterolValue, getString(R.string.glucose_level_unit),
                getString(R.string.hdl), hdlCholesterolValue, getString(R.string.glucose_level_unit),
                getString(R.string.total_cholesterol), totalCholesterolValue, getString(R.string.glucose_level_unit)));

        return sensorModels;
    }
}
