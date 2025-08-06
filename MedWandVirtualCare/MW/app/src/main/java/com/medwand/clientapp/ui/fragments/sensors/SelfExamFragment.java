package com.medwand.clientapp.ui.fragments.sensors;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothManager;
import android.content.Context;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ImageView;
import android.widget.Toast;
import android.widget.ToggleButton;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;

import com.medwand.clientapp.bluetooth.DeviceCategory;
import com.medwand.clientapp.databinding.LayoutSensorButtonBinding;
import com.medwand.clientapp.model.BleDeviceType;
import com.medwand.clientapp.model.MWRecord;
import com.medwand.clientapp.model.PatientRecord;
import com.medwand.clientapp.model.response.ExamRoomPatientEntryResponse;
import com.medwand.clientapp.model.ExamType;
import com.medwand.clientapp.ui.dialogs.GenericLoadingScreen;
import com.medwand.clientapp.ui.dialogs.SelectSensorDialog;
import com.medwand.clientapp.ui.dialogs.InviteDialog;
import com.medwand.clientapp.ui.fragments.bluetooth.BluetoothPermissionsFragment;
import com.medwand.clientapp.ui.fragments.bluetooth.new_device.BleNewDeviceWizardFragment;
import com.medwand.clientapp.ui.fragments.bluetooth.sensors.BleBloodPressureFragment;
import com.medwand.clientapp.ui.fragments.bluetooth.sensors.BleGlucometerFragment;
import com.medwand.clientapp.ui.fragments.bluetooth.sensors.BleSpirometerFragment;
import com.medwand.clientapp.ui.fragments.bluetooth.sensors.BleWeightScaleFragment;
import com.medwand.clientapp.ui.fragments.remoteexam.ContainerRemoteExamFragmentArgs;
import com.medwand.clientapp.ui.fragments.remoteexam.RemoteStethoscopeFragment;
import com.medwand.clientapp.MainActivity;
import com.medwand.clientapp.MedWandApplication;
import com.medwand.clientapp.R;
import com.medwand.clientapp.databinding.FragmentSelfExamBinding;
import com.medwand.clientapp.ui.fragments.bluetooth.BleViewModel;
import com.medwand.clientapp.utility.Constants;
import com.medwand.clientapp.utility.UtilityManager;

import java.io.File;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.function.Function;

/**
 * Created by Yadrian Serrano Garcia on 8/8/20
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class SelfExamFragment extends BaseExamFragment implements AdapterView.OnItemClickListener, View.OnClickListener {

    protected FragmentSelfExamBinding binding;
    protected BaseExamFragment currentFragment;
    private List<LayoutSensorButtonBinding> sensorButtonLayoutList;
    private ExamRoomPatientEntryResponse patientEntryResponse;

    public static final int REMOTE_STETHOSCOPE = 345;

    public static boolean sensorButtonsEnabled = true;

    private SelectSensorDialog selectSensorDialog = null;

    public GenericLoadingScreen genericLoadingScreen = null;
    private boolean isInitializing = true;
    public boolean shouldShowSelectSensorDialog = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentSelfExamBinding.inflate(inflater, container, false);
        updateButtonSelection(0);
        if(examViewModel.getLiveDataCurrentExam() != null && examViewModel.getLiveDataCurrentExam().getValue() != null)
            updateButtonSelection(examViewModel.getLiveDataCurrentExam().getValue());
        MedWandApplication.getInstance().getMedWandComponent().inject(SelfExamFragment.this);

        if(!isRemoteExam)
            binding.setIsLoadingPage(true);
        binding.setRoomName("");

        isInitializing = true;
        initView();
        return binding.getRoot();
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if(UtilityManager.examType != ExamType.REMOTE)
            examRecordViewModel.cleanAllData();
    }

    @Override
    public void initView() {
        super.initView();
        sensorButtonsEnabled = true;
        ((MainActivity)getActivity()).getSupportActionBar().setHomeAsUpIndicator(R.drawable.ic_menu_24px);
        binding.setIsRemoteExam(isRemoteExam);
        binding.buttonHelp.setVisibility(View.GONE);
        if(UtilityManager.examType != ExamType.PCC_EXAM) binding.buttonInvite.setEnabled(false);
        if(!isRemoteExam()) {
            binding.buttonHome.setOnClickListener(this);
            binding.buttonInvite.setOnClickListener(this);
            binding.buttonSummary.setOnClickListener(this);
            binding.buttonHelp.setOnClickListener(this);

            ////////// FOR DEMO MODE ALL SENSORS ARE ENABLE BY DEFAULT

            if(medWandViewModel.getExamRoomPatientEntryResponseData().getValue() == null) {
                ExamRoomPatientEntryResponse examRoomPatientEntryResponse = new ExamRoomPatientEntryResponse();
                examRoomPatientEntryResponse.setThermometerEnabled(true);
                examRoomPatientEntryResponse.setPulseOximeterEnabled(true);
                examRoomPatientEntryResponse.setStethoscopeEnabled(true);
                examRoomPatientEntryResponse.setOtoscopeEnabled(true);
                examRoomPatientEntryResponse.setBloodPressureEnabled(true);
                examRoomPatientEntryResponse.setWeightScaleEnabled(true);
                examRoomPatientEntryResponse.setGlucometerEnabled(true);
                examRoomPatientEntryResponse.setSpirometerEnabled(true);
                examRoomPatientEntryResponse.setRespiratoryEnabled(true);
                examRoomPatientEntryResponse.setHeightScaleEnabled(true);

                medWandViewModel.getExamRoomPatientEntryResponseData().setValue(examRoomPatientEntryResponse);
            }
            binding.buttonSensors.setOnClickListener(this);
        }
        updateButtonSelection(0);
        switchFragment(new HomeSelfExamFragment());
        updateExamButtonVisibility();
        initFavoriteSensors();
        if(isRemoteExam() == false && !UtilityManager.getMWSettings().isAutoPlayVideoHome())
            onClickId(R.id.buttonSensors);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        isInitializing = false;
        if(UtilityManager.isQtMedicalAppAvailable(getContext()) == false){
            medWandViewModel.getExamRoomPatientEntryResponseData().getValue().setQtMedicalEcgEnabled(false);
        }
    }

    public void initFavoriteSensors(){
        sensorButtonLayoutList = new LinkedList<>();
        List<String> listFavoriteSensors = UtilityManager.getMWSettings().getFavoriteSensors();
        for (int i = 0; i < listFavoriteSensors.size(); i++) {
            binding.layoutFavoriteIcons.addView(drawFavoriteSensor(listFavoriteSensors.get(i)));
        }
    }

    public void updateButtonSelection(int number){
        binding.setSelectedButton(number);
        if(sensorButtonLayoutList != null) {
            for (LayoutSensorButtonBinding layout : sensorButtonLayoutList) {
                layout.setSelectedButton(number);
                layout.notifyChange();
            }
        }
    }

    public View drawFavoriteSensor(String sensor){
        LayoutSensorButtonBinding bindingLayoutSensor = LayoutSensorButtonBinding.inflate(getLayoutInflater(), null, false);
        sensorButtonLayoutList.add(bindingLayoutSensor);

        int sensorTitle = 0;
        int sensorIcon = 0;
        View.OnClickListener onClickListener = null;
        boolean isEnabled = true;
        switch (sensor){
            case "temperature":{
                sensorTitle = R.string.temperature_title;
                sensorIcon = R.drawable.ic_temperature;
                if(!medWandViewModel.getExamRoomPatientEntryResponseData().getValue().isThermometerEnabled()){
                    isEnabled = false;
                }else
                bindingLayoutSensor.buttonAction.setOnClickListener((v)->{
                    if(!sensorButtonsEnabled){
                        Toast.makeText(getContext(), getString(R.string.button_disabled), Toast.LENGTH_SHORT).show();
                        return;
                    }

                    updateButtonSelection(1);
                    switchFragment(new ThermometerFragment(), onClickListener);
                });
                bindingLayoutSensor.setButtonNumber(1);
                break;
            }
            case "spo2":{
                sensorTitle = R.string.spo2_title;
                sensorIcon = R.drawable.ic_spo2;
                if(!medWandViewModel.getExamRoomPatientEntryResponseData().getValue().isPulseOximeterEnabled()){
                    isEnabled = false;
                }else
                bindingLayoutSensor.buttonAction.setOnClickListener((v)->{
                    if(!sensorButtonsEnabled){
                        Toast.makeText(getContext(), getString(R.string.button_disabled), Toast.LENGTH_SHORT).show();
                        return;
                    }
                    updateButtonSelection(2);
                    switchFragment(new Spo2Fragment(false), onClickListener);
                });
                bindingLayoutSensor.setButtonNumber(2);
                break;
            }
            case "stethoscope":{
                sensorTitle = R.string.stethoscope_title;
                sensorIcon = R.drawable.ic_stethoscope;
                if(!medWandViewModel.getExamRoomPatientEntryResponseData().getValue().isStethoscopeEnabled()){
                    isEnabled = false;
                }else
                bindingLayoutSensor.buttonAction.setOnClickListener((v)->{
                    if(!sensorButtonsEnabled){
                        Toast.makeText(getContext(), getString(R.string.button_disabled), Toast.LENGTH_SHORT).show();
                        return;
                    }
                    updateButtonSelection(3);
                    switchFragment(new StethoscopeFragment(), onClickListener);
                });
                bindingLayoutSensor.setButtonNumber(3);
                break;
            }
            case "camera":{
                sensorTitle = R.string.camera;
                sensorIcon = R.drawable.ic_camera_normal;
                if(!medWandViewModel.getExamRoomPatientEntryResponseData().getValue().isOtoscopeEnabled()){
                    isEnabled = false;
                }else
                bindingLayoutSensor.buttonAction.setOnClickListener((v)->{
                    if(!sensorButtonsEnabled){
                        Toast.makeText(getContext(), getString(R.string.button_disabled), Toast.LENGTH_SHORT).show();
                        return;
                    }
                    updateButtonSelection(4);
                    switchFragment(new CameraFragment(), onClickListener);
                });
                bindingLayoutSensor.setButtonNumber(4);
                break;
            }
            case "blood_pressure":{
                sensorTitle = R.string.blood_pressure;
                sensorIcon = R.drawable.ic_blood_pressure;
                if(!medWandViewModel.getExamRoomPatientEntryResponseData().getValue().isBloodPressureEnabled()){
                    isEnabled = false;
                }else
                bindingLayoutSensor.buttonAction.setOnClickListener((v)->{
                    if(!sensorButtonsEnabled){
                        Toast.makeText(getContext(), getString(R.string.button_disabled), Toast.LENGTH_SHORT).show();
                        return;
                    }

                    updateButtonSelection(8);
                    if (requiresBluetoothPermissions()) goToBluetoothPermissions(DeviceCategory.BLOOD_PRESSURE);
                    else switchFragment(new BleBloodPressureFragment(), onClickListener);
                });
                bindingLayoutSensor.setButtonNumber(8);
                break;
            }
            case "weight_scale":{
                sensorTitle = R.string.weight_scale;
                sensorIcon = R.drawable.ic_scale;
                if(!medWandViewModel.getExamRoomPatientEntryResponseData().getValue().isWeightScaleEnabled()){
                    isEnabled = false;
                }else
                bindingLayoutSensor.buttonAction.setOnClickListener((v)->{
                    if(!sensorButtonsEnabled){
                        Toast.makeText(getContext(), getString(R.string.button_disabled), Toast.LENGTH_SHORT).show();
                        return;
                    }

                    updateButtonSelection(9);
                    if (requiresBluetoothPermissions()) goToBluetoothPermissions(DeviceCategory.WEIGHT_SCALE);
                    else switchFragment(new BleWeightScaleFragment(), onClickListener);
                });
                bindingLayoutSensor.setButtonNumber(9);
                break;
            }
            case "glucometer":{
                sensorTitle = R.string.glucometer;
                sensorIcon = R.drawable.ic_glucometer;
                if(!medWandViewModel.getExamRoomPatientEntryResponseData().getValue().isGlucometerEnabled()){
                    isEnabled = false;
                }else
                bindingLayoutSensor.buttonAction.setOnClickListener((v)->{
                    if(!sensorButtonsEnabled){
                        Toast.makeText(getContext(), getString(R.string.button_disabled), Toast.LENGTH_SHORT).show();
                        return;
                    }

                    updateButtonSelection(10);
                    if (requiresBluetoothPermissions()) goToBluetoothPermissions(DeviceCategory.GLUCOMETER);
                    else switchFragment(new BleGlucometerFragment(), onClickListener);
                });
                bindingLayoutSensor.setButtonNumber(10);
                break;
            }
            case "spirometer":{
                sensorTitle = R.string.spirometer;
                sensorIcon = R.drawable.ic_breath_svgrepo_com;
                if(!medWandViewModel.getExamRoomPatientEntryResponseData().getValue().isSpirometerEnabled()){
                    isEnabled = false;
                }else
                bindingLayoutSensor.buttonAction.setOnClickListener((v)->{
                    if(!sensorButtonsEnabled){
                        Toast.makeText(getContext(), getString(R.string.button_disabled), Toast.LENGTH_SHORT).show();
                        return;
                    }

                    updateButtonSelection(11);
                    if (requiresBluetoothPermissions()) goToBluetoothPermissions(DeviceCategory.SPIROMETER);
                    else switchFragment(new BleSpirometerFragment(), onClickListener);
                });
                bindingLayoutSensor.setButtonNumber(11);
                break;
            }
            case "respiratory":{
                sensorTitle = R.string.respiration_rate;
                sensorIcon = R.drawable.ic_respiratory;
                if(!medWandViewModel.getExamRoomPatientEntryResponseData().getValue().isRespiratoryEnabled()){
                    isEnabled = false;
                }else
                bindingLayoutSensor.buttonAction.setOnClickListener((v)->{
                    if(!sensorButtonsEnabled){
                        Toast.makeText(getContext(), getString(R.string.button_disabled), Toast.LENGTH_SHORT).show();
                        return;
                    }
                    updateButtonSelection(12);
                    switchFragment(new RespiratoryFragment(), onClickListener);
                });
                bindingLayoutSensor.setButtonNumber(12);
                bindingLayoutSensor.imageView.setScaleType(ImageView.ScaleType.FIT_CENTER);
                break;
            }
            case "height":{
                sensorTitle = R.string.height;
                sensorIcon = R.drawable.ic_ruler;
                if(!medWandViewModel.getExamRoomPatientEntryResponseData().getValue().isHeightScaleEnabled()){
                    isEnabled = false;
                }else
                bindingLayoutSensor.buttonAction.setOnClickListener((v)->{
                    if(!sensorButtonsEnabled){
                        Toast.makeText(getContext(), getString(R.string.button_disabled), Toast.LENGTH_SHORT).show();
                        return;
                    }
                    updateButtonSelection(13);
                    switchFragment(new HeightFragment(), onClickListener);
                });
                bindingLayoutSensor.setButtonNumber(13);
                bindingLayoutSensor.imageView.setScaleType(ImageView.ScaleType.FIT_CENTER);
                break;
            }
            case "pain_level":{
                sensorTitle = R.string.painLevel;
                sensorIcon = R.drawable.ic_painlevel;
                if(!medWandViewModel.getExamRoomPatientEntryResponseData().getValue().isPainLevelEnabled()){
                    isEnabled = false;
                }else
                    bindingLayoutSensor.buttonAction.setOnClickListener((v)->{
                        if(!sensorButtonsEnabled){
                            Toast.makeText(getContext(), getString(R.string.button_disabled), Toast.LENGTH_SHORT).show();
                            return;
                        }
                        updateButtonSelection(14);
                        switchFragment(new PainLevelFragment(), onClickListener);
                    });
                bindingLayoutSensor.setButtonNumber(14);
                bindingLayoutSensor.imageView.setScaleType(ImageView.ScaleType.FIT_CENTER);
                break;
            }
            case "qt_medical":{
                sensorTitle = R.string.qt_medical;
                sensorIcon = R.drawable.ic_qt_medical_logo;
                if(!medWandViewModel.getExamRoomPatientEntryResponseData().getValue().isQtMedicalEcgEnabled()){
                    isEnabled = false;
                }else
                    bindingLayoutSensor.buttonAction.setOnClickListener((v)->{
                        if(!sensorButtonsEnabled){
                            Toast.makeText(getContext(), getString(R.string.button_disabled), Toast.LENGTH_SHORT).show();
                            return;
                        }
                        updateButtonSelection(15);
                        switchFragment(new QtMedicalFragment(), onClickListener);
                    });
                bindingLayoutSensor.setButtonNumber(15);
                bindingLayoutSensor.imageView.setScaleType(ImageView.ScaleType.FIT_CENTER);
                break;
            }
            case "waist_size":{
                sensorTitle = R.string.waist_size;
                sensorIcon = R.drawable.waist_size_icon;
                if(!medWandViewModel.getExamRoomPatientEntryResponseData().getValue().isWaistSizeEnabled()){
                    isEnabled = false;
                }else
                    bindingLayoutSensor.buttonAction.setOnClickListener((v)->{
                        if(!sensorButtonsEnabled){
                            Toast.makeText(getContext(), getString(R.string.button_disabled), Toast.LENGTH_SHORT).show();
                            return;
                        }
                        updateButtonSelection(16);
                        switchFragment(new WaistSizeFragment(), onClickListener);
                    });
                bindingLayoutSensor.setButtonNumber(16);
                bindingLayoutSensor.imageView.setScaleType(ImageView.ScaleType.FIT_CENTER);
                break;
            }
            case "glucose_tolerance_test":{
                sensorTitle = R.string.glucose_tolerance_test;
                sensorIcon = R.drawable.glucose_tolerance_test_icon;
                if(!medWandViewModel.getExamRoomPatientEntryResponseData().getValue().isGlucoseToleranceTestEnabled()){
                    isEnabled = false;
                }else
                    bindingLayoutSensor.buttonAction.setOnClickListener((v)->{
                        if(!sensorButtonsEnabled){
                            Toast.makeText(getContext(), getString(R.string.button_disabled), Toast.LENGTH_SHORT).show();
                            return;
                        }
                        updateButtonSelection(17);
                        switchFragment(new GlucoseToleranceTestFragment(), onClickListener);
                    });
                bindingLayoutSensor.setButtonNumber(17);
                bindingLayoutSensor.imageView.setScaleType(ImageView.ScaleType.FIT_CENTER);
                break;
            }
            case "cholesterol":{
                sensorTitle = R.string.cholesterol;
                sensorIcon = R.drawable.cholesterol_icon;
                if(!medWandViewModel.getExamRoomPatientEntryResponseData().getValue().isCholesterolEnabled()){
                    isEnabled = false;
                }else
                    bindingLayoutSensor.buttonAction.setOnClickListener((v)->{
                        if(!sensorButtonsEnabled){
                            Toast.makeText(getContext(), getString(R.string.button_disabled), Toast.LENGTH_SHORT).show();
                            return;
                        }
                        updateButtonSelection(18);
                        switchFragment(new CholesterolFragment(), onClickListener);
                    });
                bindingLayoutSensor.setButtonNumber(18);
                bindingLayoutSensor.imageView.setScaleType(ImageView.ScaleType.FIT_CENTER);
                break;
            }
            case "lab_notes":{
                sensorTitle = R.string.lab_notes;
                sensorIcon = R.drawable.lab_notes_icon;
                if(!medWandViewModel.getExamRoomPatientEntryResponseData().getValue().isLabNotesEnabled()){
                    isEnabled = false;
                }else
                    bindingLayoutSensor.buttonAction.setOnClickListener((v)->{
                        if(!sensorButtonsEnabled){
                            Toast.makeText(getContext(), getString(R.string.button_disabled), Toast.LENGTH_SHORT).show();
                            return;
                        }
                        updateButtonSelection(19);
                        switchFragment(new LabNotesFragment(), onClickListener);
                    });
                bindingLayoutSensor.setButtonNumber(19);
                bindingLayoutSensor.imageView.setScaleType(ImageView.ScaleType.FIT_CENTER);
                break;
            }
        }

        bindingLayoutSensor.imageView.setImageResource(sensorIcon);
        if(isEnabled == false){
            bindingLayoutSensor.imageView.setColorFilter(ContextCompat.getColor(getContext(), R.color.button_disabled), android.graphics.PorterDuff.Mode.SRC_IN);
        }
        bindingLayoutSensor.textViewTitle.setText(sensorTitle);
        return bindingLayoutSensor.getRoot();
    }

    public void updateExamButtonVisibility(){
        if(getArguments() == null || ContainerRemoteExamFragmentArgs.fromBundle(getArguments()) == null) return;

        ExamRoomPatientEntryResponse patientEntryResponse = ContainerRemoteExamFragmentArgs.fromBundle(getArguments()).getPatientEntry();
        this.patientEntryResponse = patientEntryResponse;
        if(patientEntryResponse == null) return;

        binding.setInviteDoctorEnabled(patientEntryResponse.isInviteDoctorEnabled());
        if(patientEntryResponse.isInviteDoctorEnabled()) binding.buttonInvite.setEnabled(true);
    }

    @Override
    public void onItemClick(AdapterView<?> adapterView, View view, int i, long id) {
        switch ((int)id){
            case Constants.ID_TEMPERATURE: {
                Navigation.findNavController(requireView()).navigate(SelfExamFragmentDirections.actionSelfExamFragmentToTemperatureFragment());
                break;
            }case Constants.ID_SPO2: {
                Navigation.findNavController(requireView()).navigate(SelfExamFragmentDirections.actionSelfExamFragmentToSpo2Fragment());
                break;
            }case Constants.ID_CAMERA: {
                Navigation.findNavController(requireView()).navigate(SelfExamFragmentDirections.actionSelfExamFragmentToCameraFragment());
                break;
            }case Constants.ID_STETHOSCOPE: {
                Navigation.findNavController(requireView()).navigate(SelfExamFragmentDirections.actionSelfExamFragmentToStethoscopeFragment());
                break;
            }case Constants.ID_IR_CAMERA: {
                Navigation.findNavController(requireView()).navigate(SelfExamFragmentDirections.actionSelfExamFragmentToIRCameraFragment());
                break;
            }case Constants.ID_EXIT: {
                ((MainActivity)getActivity()).processOnBack();//onBackPressed();
                break;
            }
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        binding.setIsLoadingPage(false);
    }

    private void removeBadStethoscopeRecordings() {
        PatientRecord patientRecord = examRecordViewModel.getPatientRecord();
        List<MWRecord<String>> recordings = patientRecord.getStethoscopeRecords();
        List<MWRecord<String>> badRecords = new ArrayList<>();
        for (MWRecord<String> recording : recordings) {
            String wavFilename = recording.getData();
            File mp3Path = new File(wavFilename.replace(".wav", ".mp3"));
            if (!mp3Path.exists()) badRecords.add(recording);
        }
        for (MWRecord<String> badRecord : badRecords) {
            recordings.remove(badRecord);
            patientRecord.setTotalStethoscopeRecords(patientRecord.getTotalStethoscopeRecords() - 1);
        }
    }

    @Override
    public View getCurrentView() {
        return binding.getRoot();
    }

    public boolean onEndSelfExam(NavController navController){
        if (medWandSession != null) medWandSession.unregisterAllMedWandListeners();
        Navigation.findNavController(requireView()).navigate(SelfExamFragmentDirections.actionSelfExamFragmentToSummaryFragment());
        return false;
    }

    @Override
    public void onClick(View view) {
        onClickId(view.getId());
    }

    public void switchToHome(View.OnClickListener onClickListener){
        if(getActivity() != null)
        getActivity().runOnUiThread(()->{

            updateButtonSelection(0);
            switchFragment(new HomeSelfExamFragment(), onClickListener);
        });
    }

    public void switchToHomeShowSelectSensor(View.OnClickListener onClickListener){
        if(getActivity() != null)
            getActivity().runOnUiThread(()->{
                shouldShowSelectSensorDialog = true;
                updateButtonSelection(0);
                switchFragment(new HomeSelfExamFragment(), onClickListener);
            });
    }

    public void onClickId(int id){
        onClickId(id, null);
    }

    public void onClickId(int id, View.OnClickListener onClickListener){
        if(id == R.id.buttonSensors){
            if(!sensorButtonsEnabled){
                Toast.makeText(getContext(), getString(R.string.button_disabled), Toast.LENGTH_SHORT).show();
                return;
            }
            selectSensorDialog = new SelectSensorDialog(getActivity(), SelfExamFragment.this, binding.getSelectedButton(), medWandViewModel.getExamRoomPatientEntryResponseData().getValue());
            selectSensorDialog.show();
            selectSensorDialog.setOnDismissListener(dialog -> {
                medWandViewModel.isSelectSensorDialogShowing = false;
                selectSensorDialog = null;
            });
            medWandViewModel.isSelectSensorDialogShowing = true;
            UtilityManager.hideKeyboard(getActivity());
            return;
        }

        if(!sensorButtonsEnabled){
            Toast.makeText(getContext(), getString(R.string.button_disabled), Toast.LENGTH_SHORT).show();
            return;
        }

        if(currentFragment instanceof BaseCameraFragment){
            ((BaseCameraFragment)currentFragment).disconnectCamera();
        }


        switch (id){
            case R.id.buttonHome:{
                switchToHome(onClickListener);
                break;
            }
            case R.id.buttonTemperature:{
                updateButtonSelection(1);
                switchFragment(new ThermometerFragment(), onClickListener);
                break;
            }
            case R.id.buttonSpo2:{
                updateButtonSelection(2);
                switchFragment(new Spo2Fragment(false), onClickListener);
                break;
            }
            case R.id.buttonSpo2Manual:{
                updateButtonSelection(2);
                switchFragment(new Spo2ManualFragment(), onClickListener);
                break;
            }
            case R.id.buttonStethoscope:{
                updateButtonSelection(3);
                switchFragment(new StethoscopeFragment(), onClickListener);
                break;
            }
            case REMOTE_STETHOSCOPE: {
                updateButtonSelection(3);
                switchFragment(new RemoteStethoscopeFragment(), onClickListener);
                break;
            }
            case R.id.buttonCamera:{
                updateButtonSelection(4);
                switchFragment(new CameraFragment(), onClickListener);
                break;
            }
            case R.id.buttonBloodPressure:{
                updateButtonSelection(8);
                if (requiresBluetoothPermissions()) goToBluetoothPermissions(DeviceCategory.BLOOD_PRESSURE);
                else switchFragment(new BleBloodPressureFragment(), onClickListener);
                break;
            }
            case R.id.buttonBloodPressureManual:{
                updateButtonSelection(8);
                switchFragment(new BloodPressureFragment(), onClickListener);
                break;
            }
            case R.id.buttonWeightScale:{
                updateButtonSelection(9);
                if (requiresBluetoothPermissions()) goToBluetoothPermissions(DeviceCategory.WEIGHT_SCALE);
                else switchFragment(new BleWeightScaleFragment(), onClickListener);
                break;
            }
            case R.id.buttonWeightScaleManual:{
                updateButtonSelection(9);
                switchFragment(new WeightScaleManualEntryFragment(), onClickListener);
                break;
            }
            case R.id.buttonGlucometer:{
                updateButtonSelection(10);
                if (requiresBluetoothPermissions()) goToBluetoothPermissions(DeviceCategory.GLUCOMETER);
                else switchFragment(new BleGlucometerFragment(), onClickListener);
                break;
            }
            case R.id.buttonGlucometerManual:{
                updateButtonSelection(10);
                switchFragment(new GlucometerFragment(), onClickListener);
                break;
            }
//            case R.id.buttonGlucometerForaV10:{
//                updateButtonSelection(10);
//                switchFragment(new ForaGlucometerBleFragment(ForaGlucometerBleFragment.GlucometerBleDeviceType.FORA_PREMIUM_V10), onClickListener);
//                break;
//            }

            case R.id.buttonSpirometer:{
                updateButtonSelection(11);
                if (requiresBluetoothPermissions()) goToBluetoothPermissions(DeviceCategory.SPIROMETER);
                else switchFragment(new BleSpirometerFragment(), onClickListener);
                break;
            }
            case R.id.buttonSpirometerManual:{
                updateButtonSelection(11);
                switchFragment(new SpirometerFragment(), onClickListener);
                break;
            }
//            case R.id.buttonSpirometerBle:{
//                updateButtonSelection(11);
//                switchFragment(new SpirometerBleFragment(), onClickListener);
//                break;
//            }
            case R.id.buttonRespiratory:{
                updateButtonSelection(12);
                switchFragment(new RespiratoryFragment(), onClickListener);
                break;
            }case R.id.buttonHeight:{
                updateButtonSelection(13);
                switchFragment(new HeightFragment(), onClickListener);
                break;
            }case R.id.buttonPainLevel:{
                updateButtonSelection(14);
                switchFragment(new PainLevelFragment(), onClickListener);
                break;
            }case R.id.buttonQtMedical:{
                updateButtonSelection(15);
                switchFragment(new QtMedicalFragment(), onClickListener);
                break;
            }
            case R.id.buttonWaistSize:{
                updateButtonSelection(16);
                switchFragment(new WaistSizeFragment(), onClickListener);
                break;
            }
            case R.id.buttonGlucoseToleranceTest:{
                updateButtonSelection(17);
                switchFragment(new GlucoseToleranceTestFragment(), onClickListener);
                break;
            }
            case R.id.buttonCholesterol:{
                updateButtonSelection(18);
                switchFragment(new CholesterolFragment(), onClickListener);
                break;
            }
            case R.id.buttonLabNotes:{
                updateButtonSelection(19);
                switchFragment(new LabNotesFragment(), onClickListener);
                break;
            }
            case R.id.buttonInvite:{
                displayInviteDialog(null);
                break;
            }case R.id.buttonSummary:{
                if(!sensorButtonsEnabled){
                    Toast.makeText(getContext(), getString(R.string.button_disabled), Toast.LENGTH_SHORT).show();
                    return;
                }
                updateButtonSelection(6);
                onDetach();
//                ((MainActivity)getActivity()).onBackPressed();
                ((MainActivity)getActivity()).processOnBack();
                break;
            }
            case R.id.buttonHelp:{
//                currentFragment.showTutorialDialog(currentFragment.getTutorialType());
                break;
            }
        }
    }

    private void displayInviteDialog(Function<Void,Void> onCancel) {
        InviteDialog inviteDialog = new InviteDialog(getActivity(), view-> {
            //convert into a remote exam;
            UtilityManager.examType = ExamType.REMOTE;
            Navigation.findNavController(requireView()).navigate(SelfExamFragmentDirections.actionSelfExamFragmentToRemoteExamFragment(patientEntryResponse));

        },onCancel, medWandViewModel);

        inviteDialog.show(((AppCompatActivity)getActivity()).getSupportFragmentManager(),"inviteDialog");
    }

    public void switchFragment(BaseExamFragment fragment){
        switchFragment(fragment, null);
    }

    public void switchFragment(BaseExamFragment fragment, View.OnClickListener onClickListener){

        if(getActivity() == null || (!(fragment instanceof HomeSelfExamFragment) && currentFragment != null && fragment.getClass() == currentFragment.getClass()) ){
            if(fragment.getClass() == currentFragment.getClass() && currentFragment instanceof OtherSensorsLauncherFragment){
                // do nothing and let proceed
            }else {
                if (onClickListener != null)
                    onClickListener.onClick(null);
                return;
            }
        }

        if(!sensorButtonsEnabled){
            Toast.makeText(getContext(), getString(R.string.button_disabled), Toast.LENGTH_SHORT).show();
            return;
        }

        updateLoadingPage(true);

        examViewModel.getLiveDataCurrentExam().setValue(binding.getSelectedButton());
        if(fragment instanceof CameraFragment)
            binding.buttonHelp.setVisibility(View.GONE);
        else
            if(!isRemoteExam()) {
                binding.buttonHelp.setVisibility(View.GONE);
            }

        if(fragment instanceof BaseCameraFragment){
            ((BaseCameraFragment)fragment).setSelfExamFragment(this);
        }else
        if(fragment instanceof ThermometerFragment){
            ((ThermometerFragment)fragment).setSelfExamFragment(this);
        }else
        if(fragment instanceof BaseExamFragment){
            ((BaseExamFragment)fragment).setSelfExamFragment(this);
        }

        if (medWandViewModel != null && medWandSession != null) {
            medWandSession.unregisterMedWandListener(currentFragment);
        }

        if (!isRemoteExam()) {
            // Lock navigation when switching sensors
            Log.d("UI Lock", "Locking - change to fragment: " + fragment.getClass());
            startNavigationLock(); // Remote Exam handled separately
        }



        currentFragment = fragment;
        fragment.setOnClickListenerCallback(onClickListener);
        currentFragment.setRemoteExam(isRemoteExam);
        currentFragment.setRemoteExamViewModel(remoteExamViewModel);

        binding.textViewSelectOption.setVisibility(View.GONE);

        //currentFragment.addMedWandEventListener();
        if (medWandViewModel != null && medWandSession != null) {
            medWandSession.unregisterMedWandListener(currentFragment);
            medWandSession.registerMedWandListener(currentFragment);
        }

//        getActivity().getSupportFragmentManager().beginTransaction().replace(R.id.layoutExamContainer, fragment).commit();
        getActivity().getSupportFragmentManager().beginTransaction().replace(R.id.layoutExamContainer, fragment).addToBackStack(null).commit();
    }

    public void startNavigationLock() {
        if (isInitializing) return;
        if (!isRemoteExam()) sensorButtonsEnabled = false; // Lock UI
        // If there is current a loading screen showing - remove it before showing a new loading screen
        if (genericLoadingScreen != null) {
            getActivity().getSupportFragmentManager().beginTransaction().remove(genericLoadingScreen).commit();
        }
        // Show Loading Dialog
        genericLoadingScreen = new GenericLoadingScreen();
        getActivity().getSupportFragmentManager().beginTransaction().add(R.id.frameLoading, genericLoadingScreen).addToBackStack(null).commit();
//        genericLoadingScreenDialog = new GenericLoadingScreenDialog(unused -> {
//            genericLoadingScreenDialog = null; // Reference is null after dismissed
//            return null;
//        });
//        genericLoadingScreenDialog.show(requireActivity().getSupportFragmentManager(), "genericLoadingScreen");
    }

    public void stopNavigationLock() {
        sensorButtonsEnabled = true; // Unlock UI
        // Hide Loading Dialog
        if (genericLoadingScreen == null) return;
        Log.d("UI Lock", "Unlocking UI");
        getActivity().getSupportFragmentManager().beginTransaction().remove(genericLoadingScreen).commit();
        genericLoadingScreen = null;
        //if (genericLoadingScreenDialog != null) genericLoadingScreenDialog.dismiss();
    }

    private void finishNavigatingToFragment(BaseExamFragment nextFragment, View.OnClickListener nextFragmentOnClickListener) {
        currentFragment = nextFragment;
        nextFragment.setOnClickListenerCallback(nextFragmentOnClickListener);
        currentFragment.setRemoteExam(isRemoteExam);
        currentFragment.setRemoteExamViewModel(remoteExamViewModel);
        binding.textViewSelectOption.setVisibility(View.GONE);
        if (medWandViewModel != null && medWandSession != null) {
            medWandSession.unregisterMedWandListener(currentFragment);
            medWandSession.registerMedWandListener(currentFragment);
        }
        getActivity().getSupportFragmentManager().beginTransaction().replace(R.id.layoutExamContainer, nextFragment).addToBackStack(null).commit();
    }


    public void removeCurrentFragment(){
        currentFragment = null;
//        getActivity().getSupportFragmentManager().beginTransaction().replace(R.id.layoutExamContainer, null).commit();
        getActivity().getSupportFragmentManager().beginTransaction().remove(getActivity().getSupportFragmentManager().findFragmentById(R.id.layoutExamContainer)).commit();
    }

    @Override
    public void onDestroy() {
//        if (getActivity() != null)
//            getActivity().unregisterReceiver(((MainActivity)getActivity()).medWandDetachedBroadcastReceiver);
        if (selectSensorDialog != null) selectSensorDialog.dismiss();
        super.onDestroy();
    }

    @Override
    public void onDetach() {
        super.onDetach();
        if(currentFragment != null)
            currentFragment.onDetach();
    }

    public void handleDoctorLeftTheExam() {
        if (selectSensorDialog != null) selectSensorDialog.dismiss();
    }

    public BaseExamFragment getCurrentFragment() {
        return currentFragment;
    }

    public void updateLoadingPage(boolean isloading){
        if(isRemoteExam) return;
        try{
//            MWLog.e("           === LOADING PAGE " + isloading);
            binding.setIsLoadingPage(isloading);
        }catch (Exception ex){}
    }

    public void goToGlucometerFragment() {
        updateButtonSelection(10);
        if (requiresBluetoothPermissions()) goToBluetoothPermissions(DeviceCategory.GLUCOMETER);
        else switchFragment(new BleGlucometerFragment(), null);
    }

    public void goToSpirometerFragment() {
        updateButtonSelection(11);
        if (requiresBluetoothPermissions()) goToBluetoothPermissions(DeviceCategory.SPIROMETER);
        else switchFragment(new BleSpirometerFragment(), null);
    }

    public void goToBloodPressureFragment() {
        updateButtonSelection(8);
        if (requiresBluetoothPermissions()) goToBluetoothPermissions(DeviceCategory.BLOOD_PRESSURE);
        else switchFragment(new BleBloodPressureFragment(), null);
    }

    public void goToWeightScaleFragment() {
        updateButtonSelection(9);
        if (requiresBluetoothPermissions()) goToBluetoothPermissions(DeviceCategory.WEIGHT_SCALE);
        else switchFragment(new BleWeightScaleFragment(), null);
    }

    public void goToGlucometerManualEntry() {
        updateButtonSelection(10);
        switchFragment(new GlucometerFragment());
    }

    public void goToSpirometerManualEntry() {
        updateButtonSelection(11);
        switchFragment(new SpirometerFragment());
    }

    public void goToBloodPressureManualEntry() {
        updateButtonSelection(8);
        switchFragment(new BloodPressureFragment());
    }

    public void goToWeightScaleManualEntry() {
        updateButtonSelection(9);
        switchFragment(new WeightScaleManualEntryFragment());
    }

    public void goToSpo2ManualEntry() {
        updateButtonSelection(2);
        switchFragment(new Spo2ManualFragment());
    }

    public void goToMedWandSpo2WithoutAck() {
        updateButtonSelection(2);
        switchFragment(new Spo2Fragment(true));
    }

    public void goToNewDeviceWizard(DeviceCategory deviceCategory) {
        switchFragment(new BleNewDeviceWizardFragment(deviceCategory));
    }

    public void goToBluetoothPermissions(DeviceCategory deviceCategory) {
        switchFragment(new BluetoothPermissionsFragment(deviceCategory));
    }

    private boolean requiresBluetoothPermissions() {
        String[] permissions = UtilityManager.getBlePermissionListForApiLevel();
        BluetoothManager bluetoothManager = (BluetoothManager) getContext().getSystemService(Context.BLUETOOTH_SERVICE);
        BluetoothAdapter bluetoothAdapter = bluetoothManager.getAdapter();

        return !UtilityManager.hasPermissions(getActivity(), permissions) || !bluetoothAdapter.isEnabled();
    }
}
