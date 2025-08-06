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
import com.medwand.clientapp.databinding.FragmentBleGlucometerBinding;
import com.medwand.clientapp.model.DeviceInformation;
import com.medwand.clientapp.model.MedWandStatusNaming;
import com.medwand.clientapp.model.OtherVitals;
import com.medwand.clientapp.ui.dialogs.GenericAlertDialog;
import com.medwand.clientapp.ui.fragments.bluetooth.BleKnownDevicesFragment;
import com.medwand.clientapp.ui.fragments.bluetooth.BleViewModel;
import com.medwand.clientapp.ui.fragments.sensors.BaseExamFragment;
import com.medwand.clientapp.utility.MWTutorial;
import com.medwand.clientapp.utility.UtilityManager;
import org.jetbrains.annotations.NotNull;

import java.util.Calendar;
import java.util.LinkedList;

public class BleGlucometerFragment extends BaseExamFragment {
    private BleViewModel bleViewModel;
    private FragmentBleGlucometerBinding binding;
    private Fragment displayingFragment = null;
    private boolean isReadingTaken = false;
    private GenericAlertDialog genericAlertDialog;
    private MwBleManager.Callback callback;

    @Nullable
    @Override
    public @org.jetbrains.annotations.Nullable View onCreateView(@NonNull @NotNull LayoutInflater inflater, @Nullable @org.jetbrains.annotations.Nullable ViewGroup container, @Nullable @org.jetbrains.annotations.Nullable Bundle savedInstanceState) {
        binding = FragmentBleGlucometerBinding.inflate(inflater, container, false);
        if (bleViewModel == null) bleViewModel = new ViewModelProvider(requireActivity()).get(BleViewModel.class);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull @NotNull View view, @Nullable @org.jetbrains.annotations.Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        //if (!isDeviceConnected) openKnownDevices(DeviceCategory.GLUCOMETER);
        initHelpTutorial();
        binding.cardKnownDevices.setVisibility(View.GONE);
        setUiInitial();
        bleViewModel.bleNavCommand.observe(getViewLifecycleOwner(), this::handleNavigation);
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
            case GLUCOMETER_MANUAL_ENTRY:
                selfExamFragment.goToGlucometerManualEntry();
                break;
            case NEW_GLUCOMETER_WIZARD:
                selfExamFragment.goToNewDeviceWizard(DeviceCategory.GLUCOMETER);
                break;
        }
        bleViewModel.bleNavCommand.postValue(null);
    }

    private void connectDevice() {
        new Handler(Looper.getMainLooper()).post(this::setUiReading);
        if (callback != null) bleViewModel.mwBleManager.unregisterCallback(callback);
        callback = new MwBleManager.Callback();
        callback.setOnGlucometerReading(glucometerReading -> {
            new Handler(Looper.getMainLooper()).post(() -> handleNewReading(glucometerReading.readingValue));
            return null;
        });
        callback.setOnDeviceDisconnected(mwBleObject -> {
            Log.d("Glucometer", "onDeviceDisconnected() called");
            if (!isReadingTaken && !bleViewModel.mwBleManager.isScanning()) connectDevice();
            return null;
        });
        bleViewModel.mwBleManager.registerCallback(callback);
        Log.d("Glucometer", "Searching for device to take reading");
        bleViewModel.mwBleManager.connectDevice();
    }

    private void handleNewReading(int reading) {
        isReadingTaken = true;
        String readingString = String.valueOf(reading);
        binding.textReading.setText(readingString);
        // Save reading to exam results
        initPatientRecord();
        OtherVitals otherVitals = getOtherVitals();
        otherVitals.setGlucoseLevel(reading);
        saveOtherVitals(otherVitals);
        examRecordViewModel.getPatientRecord().GlucometerDeviceInfo = getDeviceInformation();
        new Handler(Looper.getMainLooper()).post(this::setUiInitial);
        if(isRemoteExam()){
            String timestamp = UtilityManager.formatDateTimeStamp(Calendar.getInstance().getTime());
            if (examRecordViewModel.getPatientRecord().GlucometerDeviceInfo != null) {
                String deviceName = examRecordViewModel.getPatientRecord().GlucometerDeviceInfo.deviceName;
                remoteExamViewModel.getLiveSwitch().sendCommandData("$read!$glucometer|ACK|" + timestamp + "|<" + reading + "," + deviceName + ">");
            }
            else remoteExamViewModel.getLiveSwitch().sendCommandData("$read!$glucometer|ACK|" + timestamp + "|<" + reading + ">");
        }
        if (genericAlertDialog == null) {
            new Handler(Looper.getMainLooper()).post(() -> {
                genericAlertDialog = new GenericAlertDialog(requireActivity(), "", getString(R.string.captured_turn_off_glucometer), getString(R.string.done),
                        null, null, null);
                genericAlertDialog.setOnDismissListener(dialog -> genericAlertDialog = null);
                genericAlertDialog.show();
            });
        }
        bleViewModel.mwBleManager.disconnectDevice(bleViewModel.mwBleManager.getCurrentDevice());
        bleViewModel.mwBleManager.unregisterCallback(callback);
    }

    private DeviceInformation getDeviceInformation() {
        MwBleObject device = bleViewModel.mwBleManager.getCurrentDevice();
        return new DeviceInformation(
                device.getDeviceName(),
                device.getModelNumber(),
                device.getSerialNumber(),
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
        if(examRecordViewModel.getPatientRecord() != null && examRecordViewModel.getPatientRecord().getOtherVitals() != null && examRecordViewModel.getPatientRecord().getOtherVitals().getGlucoseLevel() != null) {
            previousReading = String.valueOf(examRecordViewModel.getPatientRecord().getOtherVitals().getGlucoseLevel());
            binding.layoutStatus.setVisibility(View.VISIBLE);
            binding.textStatus.setText(getString(R.string.captured));
        }
        binding.textReading.setText(previousReading);
        binding.buttonStart.setText(getString(R.string.start_txt));
        binding.buttonStart.setBackgroundColor(getResources().getColor(R.color.mw_green_w, null));
        binding.buttonStart.setOnClickListener(v -> openKnownDevices(DeviceCategory.GLUCOMETER));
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
            showTutorialDialog(MWTutorial.GLUCOMETER_BLE);
        }
        // Hide the instruction panel if we are in a remote exam
        if (isRemoteExam && binding.layoutInformationContainer != null) binding.layoutInformationContainer.setVisibility(View.GONE);
        // Show the instructions in a dialog in a remote exam
        if(isRemoteExam()) showTutorialDialog(MWTutorial.GLUCOMETER_BLE);

        if(binding.layoutCardViewInformation != null) {
            binding.layoutCardViewInformation.rightButtonContainer.setVisibility(View.INVISIBLE);
            binding.layoutCardViewInformation.leftButtonContainer.setVisibility(View.INVISIBLE);
            helpImages = new LinkedList<>();
            helpImages.add(R.drawable.ic_glucometer);
            helpImagePosition = 0;
            binding.setTotalImages(helpImages.size());
            binding.layoutCardViewInformation.imageTutorial.setImageResource(helpImages.get(helpImagePosition));
            binding.layoutCardViewInformation.textViewHelpText.setText(Html.fromHtml(getString(R.string.ble_instructions_glucometer)));
        }
        binding.setShowPlayVideo(false);
        updateButtonState();
        binding.helpButton.setOnClickListener((v)-> showTutorialDialog(MWTutorial.GLUCOMETER_BLE));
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

    @Override
    public void onStop() {
        bleViewModel.mwBleManager.stopScanning();
        if (bleViewModel != null) bleViewModel.bleNavCommand.postValue(null);
        if (genericAlertDialog != null) genericAlertDialog.dismiss();
        super.onStop();
    }

    @Override
    public void onDoctorLeftTheExam(View.OnClickListener onClickListenerCallback) {
        startStopStreaming(false);
        super.onDoctorLeftTheExam(onClickListenerCallback);
    }
}
