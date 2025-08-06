package com.medwand.clientapp.ui.fragments.sensors;

import android.os.Bundle;
import android.util.Log;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.fragment.app.FragmentManager;
import androidx.lifecycle.ViewModelProvider;

import com.medwand.clientapp.MedWandSession;
import com.medwand.clientapp.R;
import com.medwand.clientapp.data.ExamViewModel;
import com.medwand.clientapp.data.MedWandViewModel;
import com.medwand.clientapp.data.RemoteExamViewModel;
import com.medwand.clientapp.model.DeviceInformation;
import com.medwand.clientapp.model.MedWandStatusNaming;
import com.medwand.clientapp.model.OtherVitals;
import com.medwand.clientapp.MainActivity;
import com.medwand.clientapp.data.ExamRecordViewModel;
import com.medwand.clientapp.ui.dialogs.GenericAlertDialog;
import com.medwand.clientapp.ui.fragments.BasicFragment;
import com.medwand.clientapp.ui.fragments.tutorial.TutorialBaseFragment;
import com.medwand.clientapp.utility.MWTutorial;
import com.medwand.clientapp.utility.MedWandCommLicense;
import com.medwand.clientapp.utility.UtilityManager;

import java.util.List;

import mw.medwandcomm.*;

/**
 * Created by Yadrian Serrano Garcia on 8/8/20
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public abstract class BaseExamFragment extends BasicFragment implements IMedWandListener {

    protected ExamViewModel examViewModel;
    protected MedWandViewModel medWandViewModel;
    protected RemoteExamViewModel remoteExamViewModel;
    protected ExamRecordViewModel examRecordViewModel;
    protected boolean isRemoteExam;
    protected View.OnClickListener onClickListenerCallback;
    protected View.OnClickListener onClickListenerCallbackStartStop;
    protected SelfExamFragment selfExamFragment;
    protected TutorialBaseFragment tutorialBaseFragment;
    protected List<Integer> helpImages;
    protected int helpImagePosition;
    protected MedWandStatusNaming lastMedWandStatusNaming;
    protected int deviceNotFoundCounter;
    protected boolean showingErrorDialog;
    protected boolean resumingFirstTime;
    protected boolean sensorIsBusy = false;
    protected MedWandSession medWandSession;
    protected GenericAlertDialog deviceNotFoundDialog;
    protected boolean isNavigating = false;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (examViewModel == null)
            examViewModel = new ViewModelProvider(this).get(ExamViewModel.class);
        if (examRecordViewModel == null && getActivity() != null)
            examRecordViewModel = new ViewModelProvider(getActivity()).get(ExamRecordViewModel.class);
        if (medWandViewModel == null && getActivity() != null)
            medWandViewModel = new ViewModelProvider(getActivity()).get(MedWandViewModel.class);
        initPatientRecord();
        if (getActivity() != null) medWandSession = ((MainActivity)getActivity()).medWandSession;
    }

    @Override
    public void onResume() {
        super.onResume();
        ((MainActivity) getActivity()).showImageViewLogo(false);
        if (onClickListenerCallback != null) {
            onClickListenerCallback.onClick(null);
            onClickListenerCallback = null;
        }
    }

    public void initPatientRecord() {
        if (examRecordViewModel.getPatientRecord() != null) return;
        // Added isExamRecovery() check to prevent clearing cached image/audio files on recovery
        //if (!UtilityManager.isExamRecovery(getActivity()) && getActivity() != null && getActivity() instanceof MainActivity) ((MainActivity)getActivity()).clearActivityCache();
        examRecordViewModel.createPatientRecord();
    }

    public void showTutorialDialog(@MWTutorial.MWTutorialType int tutorialType) {
        showTutorialDialog(tutorialType, null);
    }

    public void showTutorialDialog(@MWTutorial.MWTutorialType int tutorialType, View.OnClickListener onCloseClickListener) {

        FragmentManager fragmentManager = getActivity().getSupportFragmentManager();

        TutorialBaseFragment tutorialBaseFragment = new TutorialBaseFragment();
        tutorialBaseFragment.setTutorialType(tutorialType);
        tutorialBaseFragment.setShowCloseButton(true);
        tutorialBaseFragment.setOnCloseClickListener(onCloseClickListener);
        tutorialBaseFragment.show(fragmentManager, "tutorial" + tutorialType);

        this.tutorialBaseFragment = tutorialBaseFragment;
    }

    public void hideDialog() {
        if (tutorialBaseFragment != null && tutorialBaseFragment.isVisible()) {
            tutorialBaseFragment.dismiss();
            tutorialBaseFragment = null;
        }
    }

    public ExamRecordViewModel getExamRecordViewModel() {
        return examRecordViewModel;
    }

    public int getTutorialType() {
        return 0;
    }

    public void setRemoteExam(boolean remoteExam) {
        isRemoteExam = remoteExam;
    }

    public boolean isRemoteExam() {
        return isRemoteExam;
    }

    public void startStopStreaming(boolean startStreaming) {
        startStopStreaming(startStreaming, false);
    }

    public void startStopStreaming(boolean startStreaming, boolean sleepMode) {

    }

    public void startStopStreaming(boolean startStreaming, View.OnClickListener onClickListenerCallback) {
        startStopStreaming(startStreaming, onClickListenerCallback, false);
    }

    public void startStopStreaming(boolean startStreaming, View.OnClickListener onClickListenerCallback, boolean sleepMode) {
    }

    public void setOnClickListenerCallback(View.OnClickListener onClickListenerCallback) {
        this.onClickListenerCallback = onClickListenerCallback;
    }

    public View.OnClickListener getOnClickListenerCallback() {
        return onClickListenerCallback;
    }

    public void setSelfExamFragment(SelfExamFragment selfExamFragment) {
        this.selfExamFragment = selfExamFragment;
    }

    public void saveOtherVitals(OtherVitals otherVitals) {
        examViewModel.setOtherVitals(otherVitals);

        initPatientRecord();
        examRecordViewModel.getPatientRecord().setOtherVitals(otherVitals);

    }

    public OtherVitals getOtherVitals() {
        OtherVitals otherVitals = null;
        if (examRecordViewModel.getPatientRecord() != null) {
            otherVitals = examRecordViewModel.getPatientRecord().getOtherVitals();
        }
        if (otherVitals == null) {
            otherVitals = new OtherVitals();
        }

        return otherVitals;
    }

    public RemoteExamViewModel getRemoteExamViewModel() {
        return remoteExamViewModel;
    }

    public void setRemoteExamViewModel(RemoteExamViewModel remoteExamViewModel) {
        this.remoteExamViewModel = remoteExamViewModel;
    }

    @Override
    public void ReadingReceived(MedWandReading medWandReading) {
        if (remoteExamViewModel == null) return;
        medWandViewModel.getMWLogInstance().verbose(UtilityManager.getCurrentMethodName(), UtilityManager.stringify(medWandReading), "remoteExamViewModel != null");
        remoteExamViewModel.ReadingReceived(medWandReading);
    }

    @Override
    public void OnPermissionChanged(boolean permissionGranted) {
        if (getActivity() != null && permissionGranted == false && !showingErrorDialog) {
            getActivity().runOnUiThread(() -> {
                //if(isRemoteExam()){
                updateMedWandStatus(MedWandStatusNaming.PERMISSION_DENIED);

                //}
                if (!isRemoteExam()) {
                    showingErrorDialog = true;
                    GenericAlertDialog customAlertDialog = new GenericAlertDialog(
                            getActivity(),
                            getString(R.string.permission_denied),
                            getString(R.string.permission_needed),
                            getString(R.string.ok),
                            (v) -> {
                                showingErrorDialog = false;
                                //connectToMedWandDevice();
                            },
                            null,
                            null
                    );
                    customAlertDialog.setOnDismissListener(dialogInterface -> showingErrorDialog = false);
                    customAlertDialog.show();
                }

            });
        }
    }

    @Override
    public void OnDeviceDetached() {
        SelfExamFragment.sensorButtonsEnabled = true;
        sensorIsBusy = false;
        medWandViewModel.getMWLogInstance().verbose(UtilityManager.getCurrentMethodName(), "", "Unlocked UI");
    }

    @Override
    public void OnDeviceAttached() {
    }

    @Override
    public void DeviceErrorReceived(Exception e) {
        //medWandViewModel.getMWLogInstance().error(UtilityManager.getCurrentMethodName(), UtilityManager.stringify(e), e.toString());
//
    }

    @Override
    public void StatusChanged(MedWandStatus medWandStatus) {

    }

    public void onMedWandReady() {}
    public void onShowDeviceNotFoundDialog() {}

    public void connectToMedWandDevice() {
        medWandViewModel.getMWLogInstance().verbose(UtilityManager.getCurrentMethodName(), "", UtilityManager.getMedWandStatusForLogging());
        if (getActivity() != null) {
            getActivity().runOnUiThread(() -> {
                SelfExamFragment.sensorButtonsEnabled = false;
                if (medWandSession.isMedWandAttached() && medWandSession.isMedWandConnected()) onMedWandReady();
                else {
                    onShowDeviceNotFoundDialog();
                    showMedWandNotFoundDialog();
                }
            });
        }
    }

    public void checkMedWandAvailable() {
        isNavigating = true;
        if (getActivity() != null) {
            getActivity().runOnUiThread(() -> {
                SelfExamFragment.sensorButtonsEnabled = false;
                if (!medWandSession.isMedWandAttached() || !medWandSession.isMedWandConnected()) {
                    onShowDeviceNotFoundDialog();
                    showMedWandNotFoundDialog();
                }
                else {
                    //SelfExamFragment.sensorButtonsEnabled = true;
                    notifyMedWandAvailable();
                }
            });
        }
    }

    public void showMedWandNotFoundDialog() {
        if (deviceNotFoundDialog != null) return;
        deviceNotFoundDialog = new GenericAlertDialog(
                getActivity(),
                getString(R.string.device_not_found),
                getString(R.string.connect_medwand_device),
                getString(R.string.cancel),
                (v) -> {
                    updateMedWandStatus(MedWandStatusNaming.NOT_FOUND);
                    SelfExamFragment.sensorButtonsEnabled = true;
                    onMedWandNotFoundCancel();
                },
                null,
                null
        );
        deviceNotFoundDialog.setOnDismissListener(dialogInterface -> {
            //updateMedWandStatus(MedWandStatusNaming.NOT_FOUND);
            Log.d("BaseExamFragment", "deviceNotFoundDialog onDismiss()");
            medWandSession.unregisterMedWandSessionInterface(medWandSessionInterface);
            SelfExamFragment.sensorButtonsEnabled = true;
            if (isRemoteExam()) remoteExamViewModel.getLiveSwitch().sendAvailabilityCommand(true, null);
            deviceNotFoundDialog = null;
        });
        updateMedWandStatus(MedWandStatusNaming.NOT_FOUND_WAITING_FOR_USER);
        medWandSession.registerMedWandSessionInterface(medWandSessionInterface);
        deviceNotFoundDialog.show();
    }

    public void onMedWandNotFoundCancel() {
        // override in SelfExamFragment
        selfExamFragment.stopNavigationLock();
        if (isRemoteExam()) remoteExamViewModel.sendNavHomeCommand();
        selfExamFragment.switchToHome(null);
    }

    public void updateMedWandStatus(MedWandStatusNaming medWandStatusNaming) {
        medWandViewModel.getMWLogInstance().verbose(UtilityManager.getCurrentMethodName(), UtilityManager.stringify(medWandStatusNaming), UtilityManager.getMedWandStatusForLogging());
        if (isRemoteExam)
            remoteExamViewModel.getLiveSwitch().sendCommandData("$status!" + medWandStatusNaming.getNamingStatus());

        if (medWandStatusNaming != MedWandStatusNaming.NOT_FOUND && medWandStatusNaming != MedWandStatusNaming.NO_STARTED)
            return;
        medWandViewModel.getMWLogInstance().verbose(UtilityManager.getCurrentMethodName(), UtilityManager.stringify(medWandStatusNaming), UtilityManager.getMedWandStatusForLogging());
        if (!(this instanceof ThermometerFragment)) {
            SelfExamFragment.sensorButtonsEnabled = true;
        }
        sensorIsBusy = false;

    }

//    public Controller getMedWandCommV2() {
//        return UtilityManager.medWandCommV2;
//    }

    @Override
    public void OnRequestedPermission() {
        updateMedWandStatus(MedWandStatusNaming.PERMISSION_REQUESTED);
    }

    public void onDoctorLeftTheExam(View.OnClickListener onClickListenerCallback) {
        SelfExamFragment.sensorButtonsEnabled = true;
        if (selfExamFragment != null){
            selfExamFragment.stopNavigationLock(); // Hide loading screen (if showing) to allow return to Home
            selfExamFragment.handleDoctorLeftTheExam();
        }
        if (medWandSession.getMedWandStatus() == null && onClickListenerCallback != null) {
            onClickListenerCallback.onClick(null);
            return;
        }
        if (medWandSession.getMedWandStatus() == MedWandStatus.Starting || medWandSession.getMedWandStatus() == MedWandStatus.Reading) {
            medWandSession.stopSensor();
            if(onClickListenerCallback != null) onClickListenerCallback.onClick(null);
            //startStopStreaming(false, onClickListenerCallback);
        }
        else if (onClickListenerCallback != null) onClickListenerCallback.onClick(null);
    }

    public void notifyMedWandAvailable(){
        isNavigating = false;
        /* Implemented in MedWand sensors */
    }

    public boolean isDeviceNotFoundDialogShowing() { return deviceNotFoundDialog != null; }

    private MedWandSession.MedWandSessionInterface medWandSessionInterface = new MedWandSession.MedWandSessionInterface() {

        @Override
        public void onMedWandFirmwareVersion(String version) {/* ignored */}

        @Override
        public void onMedWandAvailable() {
            Log.d("BaseExamFragment", "onMedWandAvailable()");
            if (deviceNotFoundDialog != null){
                Log.d("BaseExamFragment", "onMedWandAvailable() dismissing deviceNotFoundDialog");
                deviceNotFoundDialog.dismiss();
            }
            notifyMedWandAvailable();
        }

        @Override
        public void onNotifyFirmwareUpdateStarted() {
            updateMedWandStatus(MedWandStatusNaming.UPDATING_FIRMWARE);
        }
    };

}
