package com.medwand.clientapp.ui.fragments.bluetooth.sensors;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Html;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.lifecycle.ViewModelProvider;
import com.medwand.clientapp.R;
import com.medwand.clientapp.bluetooth.DeviceCategory;
import com.medwand.clientapp.bluetooth.MwBleManager;
import com.medwand.clientapp.bluetooth.MwBleObject;
import com.medwand.clientapp.databinding.FragmentBleWeightScaleBinding;
import com.medwand.clientapp.model.DeviceInformation;
import com.medwand.clientapp.model.ExamType;
import com.medwand.clientapp.model.MedWandStatusNaming;
import com.medwand.clientapp.model.OtherVitals;
import com.medwand.clientapp.ui.dialogs.GenericAlertDialog;
import com.medwand.clientapp.ui.fragments.bluetooth.BleKnownDevicesFragment;
import com.medwand.clientapp.ui.fragments.bluetooth.BleViewModel;
import com.medwand.clientapp.ui.fragments.bluetooth.readingtype.WeightScaleReading;
import com.medwand.clientapp.ui.fragments.sensors.BaseExamFragment;
import com.medwand.clientapp.utility.MWTutorial;
import com.medwand.clientapp.utility.UtilityManager;
import org.jetbrains.annotations.NotNull;

import java.util.Calendar;
import java.util.LinkedList;
import java.util.Locale;

public class BleWeightScaleFragment extends BaseExamFragment {

    private BleViewModel bleViewModel;
    private FragmentBleWeightScaleBinding binding;
    private Fragment displayingFragment = null;
    private boolean isReadingTaken = false;
    private MwBleManager.Callback callback;
    private boolean isMetric = false;

    @Nullable
    @Override
    public @org.jetbrains.annotations.Nullable View onCreateView(@NonNull @NotNull LayoutInflater inflater, @Nullable @org.jetbrains.annotations.Nullable ViewGroup container, @Nullable @org.jetbrains.annotations.Nullable Bundle savedInstanceState) {
        binding = FragmentBleWeightScaleBinding.inflate(inflater, container, false);
        if (bleViewModel == null) bleViewModel = new ViewModelProvider(requireActivity()).get(BleViewModel.class);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull @NotNull View view, @Nullable @org.jetbrains.annotations.Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        initHelpTutorial();
        binding.cardKnownDevices.setVisibility(View.GONE);
        setUiInitial();
        bleViewModel.bleNavCommand.observe(getViewLifecycleOwner(), this::handleNavigation);

        // For Training Mode and Offline Mode use local unit setting, online exams use exam setting
        if(UtilityManager.examType == ExamType.DEMO_MODE || UtilityManager.examType == ExamType.OFFLINE)
            isMetric = UtilityManager.getMWSettings().isWeightScaleUnitKg();
        else isMetric = examViewModel.isKilograms();
        // Set the UI to display the current unit
        String unitLabel = isMetric ? getString(R.string.kg) : getString(R.string.lbs);
        binding.textUnitLabel.setText(unitLabel);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (selfExamFragment != null && !isRemoteExam()) selfExamFragment.stopNavigationLock();
    }

    private void handleNavigation(BleViewModel.BleNavigation bleNavigation) {
        if (bleNavigation == null) return;
        switch (bleNavigation) {
            case CLOSE_KNOWN_DEVICES:
                closeKnownDevices();
                connectDevice();
                break;
            case WEIGHT_SCALE_MANUAL_ENTRY:
                selfExamFragment.goToWeightScaleManualEntry();
                break;
            case NEW_WEIGHT_SCALE_WIZARD:
                selfExamFragment.goToNewDeviceWizard(DeviceCategory.WEIGHT_SCALE);
                break;
        }
        bleViewModel.bleNavCommand.postValue(null);
    }

    private void connectDevice() {
        new Handler(Looper.getMainLooper()).post(this::setUiReading);
        if (callback != null) bleViewModel.mwBleManager.unregisterCallback(callback);
        callback = new MwBleManager.Callback();
        callback.setOnWeightScaleReading(weightScaleReading -> {
            new Handler(Looper.getMainLooper()).post(() -> handleNewReading(weightScaleReading));
            return null;
        });
        callback.setOnDeviceDisconnected(mwBleObject -> {
            Log.d("WeightScale", "onDeviceDisconnected() called");
            if (!isReadingTaken && !bleViewModel.mwBleManager.isScanning()) connectDevice();
            return null;
        });
        bleViewModel.mwBleManager.registerCallback(callback);
        Log.d("WeightScale", "Searching for device to take reading");
        bleViewModel.mwBleManager.connectDevice();
    }

    private void handleNewReading(WeightScaleReading weightScaleReading) {
        isReadingTaken = true;
        // Get weight from reading and handle unit and rounding
        double weight = isMetric ? weightScaleReading.weightValueKg : weightScaleReading.weightValueLbs;
        weight = Double.parseDouble(String.format(Locale.US, "%.1f", weight));
        binding.textReading.setText(String.valueOf(weight));

        // Save reading to exam results
        initPatientRecord();
        OtherVitals otherVitals = getOtherVitals();
        otherVitals.setWeight(weight);
        otherVitals.setWeightUnitKg(isMetric);
        saveOtherVitals(otherVitals);
        examRecordViewModel.getPatientRecord().WeightDeviceInfo = getDeviceInformation();
        new Handler(Looper.getMainLooper()).post(this::setUiInitial);
        if(isRemoteExam()){
            String timestamp = UtilityManager.formatDateTimeStamp(Calendar.getInstance().getTime());
            if (examRecordViewModel.getPatientRecord().WeightDeviceInfo != null) {
                String deviceName = examRecordViewModel.getPatientRecord().WeightDeviceInfo.deviceName;
                remoteExamViewModel.getLiveSwitch().sendCommandData("$read!$weightscale|ACK|" + timestamp + "|<" + weight + "," + deviceName + ">");
            }
            else remoteExamViewModel.getLiveSwitch().sendCommandData("$read!$weightscale|ACK|" + timestamp + "|<" + weight + ">");
        }
        bleViewModel.mwBleManager.unregisterCallback(callback);
    }

    private DeviceInformation getDeviceInformation() {
        MwBleObject device = bleViewModel.mwBleManager.getCurrentDevice();
        if (device == null) return null;
        String serialNumber = device.getSerialNumber();
        if (serialNumber == null) serialNumber = "-";
        return new DeviceInformation(
                device.getDeviceName(),
                device.getModelNumber(),
                serialNumber,
                device.getFirmwareVersion(),
                "--"
        );
    }

    private void openKnownDevices(DeviceCategory deviceCategory) {
        binding.cardKnownDevices.setVisibility(View.VISIBLE);
        FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
        displayingFragment = new BleKnownDevicesFragment(deviceCategory);
        fragmentTransaction.replace(R.id.frameKnownDevices, displayingFragment);
        fragmentTransaction.commit();
    }

    private void closeKnownDevices() {
        if (displayingFragment == null) return;
        FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
        fragmentTransaction.remove(displayingFragment);
        fragmentTransaction.commit();
        displayingFragment = null;
        binding.cardKnownDevices.setVisibility(View.GONE);
    }

    private void setUiInitial() {
        binding.layoutStatus.setVisibility(View.GONE);
        String previousReading = "--";
        if(examRecordViewModel.getPatientRecord() != null && examRecordViewModel.getPatientRecord().getOtherVitals() != null && examRecordViewModel.getPatientRecord().getOtherVitals().getWeight() != null) {
            previousReading = String.valueOf(examRecordViewModel.getPatientRecord().getOtherVitals().getWeight());
            binding.layoutStatus.setVisibility(View.VISIBLE);
            binding.textStatus.setText(getString(R.string.captured));
        }
        binding.textReading.setText(previousReading);
        binding.buttonStart.setText(getString(R.string.start_txt));
        binding.buttonStart.setBackgroundColor(getResources().getColor(R.color.mw_green_w, null));
        binding.buttonStart.setOnClickListener(v -> openKnownDevices(DeviceCategory.WEIGHT_SCALE));
        updateMedWandStatus(MedWandStatusNaming.NO_STARTED);
    }

    private void setUiReading() {
        binding.layoutStatus.setVisibility(View.VISIBLE);
        binding.textStatus.setText(getString(R.string.waiting_for_reading));
        updateMedWandStatus(MedWandStatusNaming.CONNECTING_BLE);
        binding.textReading.setText("--");
        binding.buttonStart.setText(R.string.stop_capture);
        binding.buttonStart.setBackgroundColor(getResources().getColor(R.color.mw_red_w, null));
        binding.buttonStart.setOnClickListener(v -> {
            bleViewModel.mwBleManager.stopScanning();
            bleViewModel.mwBleManager.unregisterCallback(callback);
            setUiInitial();
        });
    }

    public void initHelpTutorial(){
        if(getResources().getBoolean(R.bool.isPhone) && !isRemoteExam() && !UtilityManager.displayedTemperatureTutorial(getContext()) && UtilityManager.getMWSettings().isShowHelpInstructions()) {
            showTutorialDialog(MWTutorial.WEIGHT_SCALE_BLE);
        }
        // Hide the instruction panel if we are in a remote exam
        if (isRemoteExam && binding.layoutInformationContainer != null) binding.layoutInformationContainer.setVisibility(View.GONE);
        // Show the instructions in a dialog in a remote exam
        if(isRemoteExam()) showTutorialDialog(MWTutorial.WEIGHT_SCALE_BLE);

        if(binding.layoutCardViewInformation != null) {
            binding.layoutCardViewInformation.rightButtonContainer.setVisibility(View.INVISIBLE);
            binding.layoutCardViewInformation.leftButtonContainer.setVisibility(View.INVISIBLE);
            helpImages = new LinkedList<>();
            helpImages.add(R.drawable.ic_scale);
            helpImagePosition = 0;
            binding.setTotalImages(helpImages.size());
            binding.layoutCardViewInformation.imageTutorial.setImageResource(helpImages.get(helpImagePosition));
            binding.layoutCardViewInformation.textViewHelpText.setText(Html.fromHtml(getString(R.string.ble_instructions_weight_scale)));
        }
        binding.setShowPlayVideo(false);
        updateButtonState();
        binding.helpButton.setOnClickListener((v)-> showTutorialDialog(MWTutorial.WEIGHT_SCALE_BLE));
    }

    public void updateButtonState(){
        if(binding.layoutCardViewInformation != null) {
            binding.layoutCardViewInformation.buttonPrevious.setEnabled(helpImagePosition > 0);
            binding.layoutCardViewInformation.buttonNext.setEnabled(helpImagePosition + 1 < helpImages.size());
        }

        binding.setCurrentPosition(helpImagePosition + 1);
    }

    @Override
    public View getCurrentView() {
        return binding.getRoot();
    }
}
