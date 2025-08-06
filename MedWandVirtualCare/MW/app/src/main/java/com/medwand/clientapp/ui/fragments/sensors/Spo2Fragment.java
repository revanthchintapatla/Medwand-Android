package com.medwand.clientapp.ui.fragments.sensors;

import android.app.Activity;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.text.Html;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.Observer;

import com.medwand.clientapp.BuildConfig;
import com.medwand.clientapp.R;
import com.medwand.clientapp.databinding.FragmentSpo2Binding;
import com.medwand.clientapp.model.MedWandStatusNaming;
import com.medwand.clientapp.model.response.ExamRoomPatientEntryResponse;
import com.medwand.clientapp.ui.dialogs.GenericAlertDialog;
import com.medwand.clientapp.utility.MWTutorial;
import com.medwand.clientapp.utility.UtilityManager;

import mw.medwandcomm.MedWandReading;
import mw.medwandcomm.MedWandSensor;
import mw.medwandcomm.MedWandStatus;
import org.jetbrains.annotations.NotNull;

import java.util.LinkedList;
import java.util.List;

/**
 * Created by Yadrian Serrano Garcia on 8/9/20
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class Spo2Fragment extends BaseExamFragment implements CompoundButton.OnCheckedChangeListener, Observer<Integer>, View.OnClickListener {

    private FragmentSpo2Binding binding;

    private List<Integer> helpImages;
    private int helpImagePosition;
    private static final int MAX_TIMER_SECONDS = 60;

    private CountDownTimer badStateTimer;
    private final int BAD_STATE_TIMEOUT = 5000;
    private boolean hasTimedOut = false;
    private GenericAlertDialog pulseOxOptionDialog = null;
    private boolean isNavFromManualSpo2 = false;

    public Spo2Fragment(boolean isNavFromManualSpo2) {
        this.isNavFromManualSpo2 = isNavFromManualSpo2;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentSpo2Binding.inflate(inflater, container, false);

        binding.setIsRemoteExam(isRemoteExam);
        binding.setIsReading(false);

        examViewModel.getLiveDataTimerCount().observe(getViewLifecycleOwner(), this);

        setHasOptionsMenu(true);

        initView();

        if (examRecordViewModel.getPatientRecord() != null && examRecordViewModel.getPatientRecord().getMedWandReading() != null && (examRecordViewModel.getPatientRecord().getMedWandReading().Spo2 != null || examRecordViewModel.getPatientRecord().getMedWandReading().PulseRate != null)) {
            binding.setPreviousReading(examRecordViewModel.getPatientRecord().getMedWandReading());
            binding.setMedWandReading(binding.getPreviousReading());
        }

        return binding.getRoot();
    }

    @Override
    public void initView() {
        medWandViewModel.getMWLogInstance().verbose(UtilityManager.getCurrentMethodName(), "", "");
        super.initView();

        binding.buttonStart.setOnCheckedChangeListener(this);

        if (getResources().getBoolean(R.bool.isPhone) && !isRemoteExam() && !UtilityManager.displayedSpo2Tutorial(getContext()) && UtilityManager.getMWSettings().isShowHelpInstructions()) {
            showTutorialDialog(MWTutorial.SPO2);
//            new Handler(Looper.getMainLooper()).postDelayed(()->{
//                UtilityManager.showVideoDialog(getActivity(), MWTutorial.SPO2);
//            }, 60);
        } else {
//            UtilityManager.showVideoDialog(getActivity(), MWTutorial.SPO2);
        }

        if (examViewModel.getMedWandReading() != null)
            binding.setMedWandReading(examViewModel.getMedWandReading());
        if (binding.layoutCardViewInformation != null) {
            binding.layoutCardViewInformation.buttonPrevious.setOnClickListener(this);
            binding.layoutCardViewInformation.buttonNext.setOnClickListener(this);
            binding.layoutCardViewInformation.buttonPlayVideo.setOnClickListener(this);
            helpImages = new LinkedList<>();
            helpImages.add(R.drawable.ic_pulse_ox_1);
            helpImages.add(R.drawable.ic_pulse_ox_2);
            helpImages.add(R.drawable.ic_pulse_ox_3);
            binding.setTotalImages(helpImages.size());
            helpImagePosition = 0;
            binding.layoutCardViewInformation.imageTutorial.setImageResource(helpImages.get(helpImagePosition));
            binding.layoutCardViewInformation.textViewHelpText.setText(Html.fromHtml(getString(R.string.tutorial_spo2)));
        }

        binding.setShowPlayVideo(false);

        updateButtonState();

        binding.helpButton.setOnClickListener((v) -> {
            showTutorialDialog(MWTutorial.SPO2);
        });
        checkMedWandAvailable();
    }

    public void updateButtonState() {
        if (binding.layoutCardViewInformation != null) {
            binding.layoutCardViewInformation.buttonPrevious.setEnabled(helpImagePosition > 0);
            binding.layoutCardViewInformation.buttonNext.setEnabled(helpImagePosition + 1 < helpImages.size());
        }

        binding.setCurrentPosition(helpImagePosition + 1);
    }

    @Override
    public void onCreateOptionsMenu(@NonNull Menu menu, @NonNull MenuInflater inflater) {
//        inflater.inflate(R.menu.spo2_menu, menu);
//        super.onCreateOptionsMenu(menu, inflater);
    }

    @Override
    public View getCurrentView() {
        return binding.getRoot();
    }

    @Override
    public void ReadingReceived(MedWandReading reading) {
        medWandViewModel.getMWLogInstance().verbose(UtilityManager.getCurrentMethodName(), UtilityManager.stringify(reading), "Top of method");
        if (!isAdded()) return;
        cancelBadStateTimer();
        super.ReadingReceived(reading);

        final MedWandReading medWandReading = reading;
        Activity activity = getActivity();
        if (activity != null) {
            activity.runOnUiThread(() -> {

                filterValues(medWandReading);

                if (!isRemoteExam())
                    updateStatusText(medWandReading);

                if (examViewModel.isStreaming() && medWandReading != null && medWandReading.MessageType != null && medWandReading.MessageType.equals("spo2")) {

//                    if(BuildConfig.FLAVOR.equals("sdktest"))
//                        binding.setSdkTestReadingValue(UtilityManager.formatDateSdkTest(medWandReading.TimeStamp) +" SDK.Receive: " + medWandReading.rawValue);

                    if (medWandReading.Status.contains("ACK")) {
                        if (getActivity() != null)
                            getActivity().runOnUiThread(() -> {
                                stopACK();
                            });
                        return;
                    }
                    binding.setShowProgress(false);
                    binding.setMedWandReading(medWandReading);

                    if (examViewModel.getMedWandReading() == null || medWandReading.Spo2 != "--" || medWandReading.PulseRate != "--") // || medWandReading.RespiratoryRate != "--"
                        examViewModel.setMedWandReading(medWandReading);
                }
            });
        }

    }

    public void filterValues(MedWandReading medWandReading) {
        if (binding.getMedWandReading() != null) {
            if (medWandReading.Spo2 == null || medWandReading.Spo2.replace('-', ' ').trim().isEmpty()) {
                medWandReading.Spo2 = binding.getMedWandReading().Spo2;
            }
            if (medWandReading.PulseRate == null || medWandReading.PulseRate.replace('-', ' ').trim().isEmpty()) {
                medWandReading.PulseRate = binding.getMedWandReading().PulseRate;
            }
//            if(medWandReading.RespiratoryRate == null || medWandReading.RespiratoryRate.replace('-',' ').trim().isEmpty()){
//                medWandReading.RespiratoryRate = binding.getMedWandReading().RespiratoryRate;
//            }
        }
    }

    public void updateStatusText(MedWandReading medWandReading) {
        switch (medWandReading.Status) {
            case "something on sensor":
                medWandReading.Status = getString(R.string.spo2_something_on_sensor);
                break;
            case "pulseOx success":
                medWandReading.Status = getString(R.string.spo2_pulse_ox_success);
                break;
            case "excessive motion":
                medWandReading.Status = getString(R.string.spo2_excessive_motion);
                break;
            case "algorithm is not ready":
                medWandReading.Status = getString(R.string.spo2_finger_off);
                break;
            case "ready to measure":
                medWandReading.Status = getString(R.string.spo2_finger_off);
                break;
            case "pressing too hard":
                medWandReading.Status = getString(R.string.spo2_pressing_too_hard);
                break;
            case "ACK":
                break;
            case "":
                medWandReading.Status = getString(R.string.reading);
                break;
            default:
                medWandReading.Status = getString(R.string.spo2_finger_off);
                break;
        }
    }

    @Override
    public void onCheckedChanged(CompoundButton compoundButton, boolean checked) {
        startStopStreaming(!checked);
    }

    public void startStreaming() {

        binding.buttonStart.setEnabled(true);
        binding.setMedWandReading(null);
        examViewModel.setIsStreaming(true);
        binding.setIsReading(true);
        examViewModel.getLiveDataIsStopping().setValue(false);

        if (BuildConfig.FLAVOR.equals("sdktest"))
            examViewModel.startTimer();
        else {
            if (!isRemoteExam)
                examViewModel.startTimer(MAX_TIMER_SECONDS * 1000);
        }
        examViewModel.setMedWandReading(null);

        if (examRecordViewModel.getPatientRecord() != null && examRecordViewModel.getPatientRecord().getMedWandReading() != null) {
            examRecordViewModel.getPatientRecord().getMedWandReading().Spo2 = null;
            examRecordViewModel.getPatientRecord().getMedWandReading().PulseRate = null;
        }
        binding.setPreviousReading(null);

        updateMedWandStatus(MedWandStatusNaming.READING);

        if (onClickListenerCallbackStartStop != null) {
            onClickListenerCallbackStartStop.onClick(null);
            onClickListenerCallbackStartStop = null;
        }

        //UtilityManager.medWandCommV2.StartSensor(MedWandSensor.Spo2);
        medWandSession.startSensor(MedWandSensor.Spo2);
    }


    public void startStopStreaming(boolean startStreaming, boolean sleepMode) {
        startStopStreaming(startStreaming, null);
    }

    public void startStopStreaming(boolean startStreaming, View.OnClickListener onClickListenerCallbackStartStop) {
        medWandViewModel.getMWLogInstance().verbose(UtilityManager.getCurrentMethodName(), Boolean.toString(startStreaming), "");
        if (examViewModel == null) {
            return;
        }

        if (startStreaming && examViewModel.isStreaming()) return;

        if ((startStreaming == binding.getIsReading()) && !isRemoteExam) {
            return;
        }

        if (startStreaming) {
            medWandViewModel.getMWLogInstance().verbose(UtilityManager.getCurrentMethodName(), "", "startStreaming == true");
            this.onClickListenerCallbackStartStop = onClickListenerCallbackStartStop;

            updateMedWandStatus(MedWandStatusNaming.CONNECTING);
            binding.buttonStart.setEnabled(false);
            SelfExamFragment.sensorButtonsEnabled = false;
            badStateTimer = null;
            connectToMedWandDevice();
        } else {
            medWandViewModel.getMWLogInstance().verbose(UtilityManager.getCurrentMethodName(), "", "startStreaming == false");
            this.onClickListenerCallbackStartStop = onClickListenerCallbackStartStop;
            binding.setTimerCount(null);

            if (binding.getMedwandStatus() != MedWandStatusNaming.NOT_FOUND) {
                updateMedWandStatus(MedWandStatusNaming.DISCONNECTING);
                medWandViewModel.getMWLogInstance().verbose(UtilityManager.getCurrentMethodName(), "", "binding.getMedwandStatus() != MedWandStatusNaming.NOT_FOUND");
            }

            try {
                examViewModel.getLiveDataIsStopping().postValue(true);
                binding.setIsReading(false);
                binding.setCurrentState(getString(R.string.stopping));

                if (examViewModel.getMedWandReading() != null) {
                    examViewModel.getMedWandReading().Status = getString(R.string.stopping);
                }
                binding.buttonStart.setOnCheckedChangeListener(null);
                binding.buttonStart.setChecked(true);
                binding.buttonStart.setOnCheckedChangeListener(this);

                // Don't call this callback until we receive ACK from MedWand
//                if (onClickListenerCallbackStartStop != null) {
//                    onClickListenerCallbackStartStop.onClick(null);
//                }
                binding.buttonStart.setEnabled(false);
                //UtilityManager.medWandCommV2.StopSensor();
                medWandSession.stopSensor();
            } catch (Exception e) {
                medWandViewModel.getMWLogInstance().error(UtilityManager.getCurrentMethodName(), "", e.toString());
            }
        }
    }

    public void stopACK() {
        medWandViewModel.getMWLogInstance().verbose(UtilityManager.getCurrentMethodName(), "", UtilityManager.getMedWandStatusForLogging());
        binding.setTimerCount(null);
        binding.buttonStart.setEnabled(true);
        updateMedWandStatus(MedWandStatusNaming.NO_STARTED);
        MedWandReading medWandReading = examViewModel.getMedWandReading();

        if (medWandReading != null && ((medWandReading.Spo2 != null && medWandReading.Spo2 != "" && medWandReading.Spo2 != "--") || (medWandReading.PulseRate != null && medWandReading.PulseRate != "" && medWandReading.PulseRate != "--"))) {
            initPatientRecord();
            examRecordViewModel.getPatientRecord().getMedWandReading().Spo2 = examViewModel.getMedWandReading().Spo2;
//                examRecordViewModel.getPatientRecord().getMedWandReading().RespiratoryRate = examViewModel.getMedWandReading().RespiratoryRate;
            examRecordViewModel.getPatientRecord().getMedWandReading().PulseRate = examViewModel.getMedWandReading().PulseRate;
            examRecordViewModel.getPatientRecord().SPo2DeviceInfo = medWandSession.getMedWandDeviceInformation();
            binding.setPreviousReading(examViewModel.getMedWandReading());
        } else {
            medWandReading = null;
        }

        try {
            examViewModel.setIsStreaming(false);
            binding.setIsReading(false);

            if (medWandReading != null) {
                examViewModel.getMedWandReading().Status = getString(R.string.spo2_ready);
                binding.setMedWandReading(examViewModel.getMedWandReading());
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        SelfExamFragment.sensorButtonsEnabled = true;
        medWandViewModel.getMWLogInstance().verbose(UtilityManager.getCurrentMethodName(), "", "UI Unlocked");
        // Unlock doctor side here because we are done stopping
        if (onClickListenerCallbackStartStop != null){
            onClickListenerCallbackStartStop.onClick(null);
            onClickListenerCallbackStartStop = null;
        }

        // If pulseOximeterOption is ManualEntry then show the option dialog
        ExamRoomPatientEntryResponse currentPatientEntry = medWandViewModel.getExamRoomPatientEntryResponseData().getValue();
        if (currentPatientEntry != null && currentPatientEntry.getPulseOximeterOption().equals("ManualEntry"))
            handlePulseOxOptionDialog();
    }

    private void handlePulseOxOptionDialog() {
        if (!hasTimedOut) return;
        hasTimedOut = false;
        if (examRecordViewModel.getPatientRecord().getMedWandReading().Spo2 != null && !examRecordViewModel.getPatientRecord().getMedWandReading().Spo2.isEmpty()) return;
        Log.d("Spo2", "Showing Pulse Ox Option Dialog");
        pulseOxOptionDialog = new GenericAlertDialog(requireActivity(), getString(R.string.spo2_timeout_dialog_header), getString(R.string.spo2_timeout_dialog_body),
                // Green - Retry
                getString(R.string.spo2_timeout_dialog_retry), v -> binding.buttonStart.setChecked(false),
                // Red - Cancel
                getString(R.string.spo2_timeout_dialog_cancel), v -> { /* Do Nothing */},
                // Blue - Manual Entry
                getString(R.string.spo2_timeout_dialog_manual), v -> selfExamFragment.goToSpo2ManualEntry(),
                // No Yellow Button
                null, null
        );
        pulseOxOptionDialog.setOnDismissListener(dialog -> pulseOxOptionDialog = null);
        pulseOxOptionDialog.show();
    }

    @Override
    public void onDetach() {
        super.onDetach();

        if (examViewModel.isStreaming() && !examViewModel.getLiveDataIsStopping().getValue()) {
            try {
                binding.buttonStart.setEnabled(true);
                //UtilityManager.medWandCommV2.StopSensor();
                medWandSession.stopSensor();
                SelfExamFragment.sensorButtonsEnabled = true;
            } catch (Exception e) {
                medWandViewModel.getMWLogInstance().error(UtilityManager.getCurrentMethodName(), "", e.toString());
            }
        }
    }

    @Override
    public void onDestroy() {
        if (pulseOxOptionDialog != null) pulseOxOptionDialog.dismiss();
        super.onDestroy();
    }

    public MedWandReading emptyMedWandReading() {
        MedWandReading medWandReading = new MedWandReading();
        medWandReading.MessageType = "spo2";
        medWandReading.Status = "disconnected";

        return medWandReading;
    }

    @Override
    public void OnDeviceDetached() {
        medWandViewModel.getMWLogInstance().verbose(UtilityManager.getCurrentMethodName(), "", "");
        super.OnDeviceDetached();

        if (getActivity() != null && lastMedWandStatusNaming != MedWandStatusNaming.NO_STARTED)
            getActivity().runOnUiThread(() -> {
                binding.buttonStart.setChecked(true);
                startStopStreaming(false);
                stopACK();

                ReadingReceived(emptyMedWandReading());
                updateMedWandStatus(MedWandStatusNaming.DEVICE_DISCONNECTED);
//                try {
//                    UtilityManager.medWandCommV2.RemoveEventListener(this);
//                } catch (Exception ex) {
//                }
//                UtilityManager.medWandCommV2 = null;
            });
        showMedWandNotFoundDialog();
    }

    @Override
    public void onChanged(Integer value) {
        if (value != 0) {
            if (BuildConfig.FLAVOR.equals("sdktest"))
                binding.setTimerCount(value);
            else {
                int timerCount = MAX_TIMER_SECONDS - value;
                binding.setTimerCount(timerCount);
                medWandViewModel.getMWLogInstance().verbose(UtilityManager.getCurrentMethodName(), null, "value=" + value + " timerCount=" + timerCount);
                if (timerCount <= 0) {
                    medWandViewModel.getMWLogInstance().verbose(UtilityManager.getCurrentMethodName(), null, "timerCount <= 0 true");
                    binding.buttonStart.setChecked(true);
                    hasTimedOut = true;
                }
            }
        }
    }

    @Override
    public int getTutorialType() {
        return MWTutorial.SPO2;
    }

    @Override
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.buttonPrevious: {
                if (helpImagePosition > 0)
                    helpImagePosition--;
                if (binding.layoutCardViewInformation != null)
                    binding.layoutCardViewInformation.imageTutorial.setImageResource(helpImages.get(helpImagePosition));
                updateButtonState();
                break;
            }
            case R.id.buttonNext: {
                if (helpImagePosition < helpImages.size() - 1)
                    helpImagePosition++;
                if (binding.layoutCardViewInformation != null)
                    binding.layoutCardViewInformation.imageTutorial.setImageResource(helpImages.get(helpImagePosition));
                updateButtonState();
                break;
            }
            case R.id.buttonPlayVideo: {
                UtilityManager.showVideoDialog(getActivity(), MWTutorial.SPO2, requireView());
                break;
            }
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        if (selfExamFragment != null)
            selfExamFragment.updateLoadingPage(false);

        updateMedWandStatus(MedWandStatusNaming.NO_STARTED);
        // Stop Navigation Lock
        if (selfExamFragment != null && !isRemoteExam()) selfExamFragment.stopNavigationLock();
    }

    @Override
    public void onMedWandReady() {
        super.onMedWandReady();
        getActivity().runOnUiThread(() -> {
            updateMedWandStatus(MedWandStatusNaming.CONNECTED);
            startStreaming();
        });
    }

    @Override
    public void onShowDeviceNotFoundDialog() {
        super.onShowDeviceNotFoundDialog();
        binding.buttonStart.setEnabled(true);
        binding.buttonStart.setChecked(true);
    }

    @Override
    public void notifyMedWandAvailable() {
        if (isRemoteExam() && isNavigating && !isNavFromManualSpo2){
            remoteExamViewModel.getLiveSwitch().sendCommand("$cmd!ACK|Spo2");
            selfExamFragment.stopNavigationLock();
        }
        super.notifyMedWandAvailable();
    }

    @Override
    public void StatusChanged(MedWandStatus medWandStatus) {
        medWandViewModel.getMWLogInstance().verbose(UtilityManager.getCurrentMethodName(), UtilityManager.stringify(medWandStatus), UtilityManager.getMedWandStatusForLogging());
        super.StatusChanged(medWandStatus);
        if(medWandStatus == MedWandStatus.Ready) updateMedWandStatus(MedWandStatusNaming.NO_STARTED);
    }

    @Override
    public void DeviceErrorReceived(Exception e) {
        medWandViewModel.getMWLogInstance().error(UtilityManager.getCurrentMethodName(), UtilityManager.stringify(e), UtilityManager.getMedWandStatusForLogging());
        super.DeviceErrorReceived(e);
    }

    @Override
    public void OnPermissionChanged(boolean permissionGranted) {
        super.OnPermissionChanged(permissionGranted);

        if (!permissionGranted)
            getActivity().runOnUiThread(() -> {
                binding.buttonStart.setEnabled(true);
                binding.buttonStart.setChecked(true);
                updateMedWandStatus(MedWandStatusNaming.NO_STARTED);
                SelfExamFragment.sensorButtonsEnabled = true;
            });
    }

    public void updateMedWandStatus(MedWandStatusNaming medWandStatusNaming) {
        if (medWandStatusNaming == MedWandStatusNaming.NO_STARTED && lastMedWandStatusNaming == MedWandStatusNaming.PERMISSION_DENIED)
            return;
        medWandViewModel.getMWLogInstance().verbose(UtilityManager.getCurrentMethodName(), medWandStatusNaming.getNamingStatus(),"Entered updateMedWandStatus()");
        lastMedWandStatusNaming = medWandStatusNaming;
        binding.setMedwandStatus(medWandStatusNaming);

        if(medWandStatusNaming == MedWandStatusNaming.DISCONNECTING && badStateTimer == null) {
            medWandViewModel.getMWLogInstance().verbose(UtilityManager.getCurrentMethodName(), null,"medWandStatusNaming == MedWandStatusNaming.DISCONNECTING");
            // CountDownTimer created to reset MedWandCommV2 state
            badStateTimer = new CountDownTimer(BAD_STATE_TIMEOUT, 3000) {
                @Override
                public void onTick(long millisUntilFinished) {

                }

                @Override
                public void onFinish() {
                    medWandViewModel.getMWLogInstance().error(UtilityManager.getCurrentMethodName(),null, "Bad Disconnect - showing dialog");
                    clearMedWandCommAndUnlockUi();
                    showMedWandNotFoundDialog();
//                    GenericAlertDialog badStateDialog = new GenericAlertDialog(getActivity(), getString(R.string.device_no_connected), getString(R.string.connect_medwand_device),
//                            getString(R.string.ok), (v) -> badStateTimer = null, null, null);
//                    badStateDialog.show();
                }
            }.start();
        }

        super.updateMedWandStatus(medWandStatusNaming);
    }

    private void cancelBadStateTimer(){
        if(badStateTimer != null)
            badStateTimer.cancel();
    }

    private void clearMedWandCommAndUnlockUi() {
        // startStopStreaming(false);
        stopACK();
        ReadingReceived(emptyMedWandReading());
        //updateMedWandStatus(MedWandStatusNaming.DEVICE_DISCONNECTED);
//        try {
//            UtilityManager.medWandCommV2.RemoveEventListener(this);
//        } catch (Exception ignore) {
//        }
//        UtilityManager.medWandCommV2.Dispose();
//        UtilityManager.medWandCommV2 = null;
        binding.buttonStart.setChecked(true);
        SelfExamFragment.sensorButtonsEnabled = true;
    }

}
