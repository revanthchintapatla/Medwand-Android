package com.medwand.clientapp.ui.fragments;

import android.app.Activity;
import android.content.ContentResolver;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.MimeTypeMap;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.documentfile.provider.DocumentFile;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;

import com.medwand.clientapp.MainActivity;
import com.medwand.clientapp.MedWandSession;
import com.medwand.clientapp.data.MedWandViewModel;
import com.medwand.clientapp.BuildConfig;
import com.medwand.clientapp.MedWandApplication;
import com.medwand.clientapp.R;
import com.medwand.clientapp.data.ExamRecordViewModel;
import com.medwand.clientapp.databinding.FragmentLandingBinding;
import com.medwand.clientapp.model.PatientRecord;
import com.medwand.clientapp.model.response.ExamRoomPatientEntryResponse;
import com.medwand.clientapp.model.ExamType;
import com.medwand.clientapp.ui.dialogs.AboutDialogFragment;
import com.medwand.clientapp.ui.dialogs.GenericAlertDialog;
import com.medwand.clientapp.ui.dialogs.ExamRoomLoginDialog;
import com.medwand.clientapp.ui.dialogs.MedWandInfoDialog;
import com.medwand.clientapp.utility.Constants;
import com.medwand.clientapp.utility.MWSnackbar;
import com.medwand.clientapp.utility.MedWandCommLicense;
import com.medwand.clientapp.utility.UtilityManager;

import java.io.File;
import java.util.Locale;

import mw.medwandcomm.IMedWandListener;

import mw.medwandcomm.MedWandReading;
import mw.medwandcomm.MedWandStatus;

/**
 * Created by Yadrian Serrano Garcia on 8/13/20
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class LandingFragment extends BasicFragment implements View.OnClickListener {

    private FragmentLandingBinding binding;
    protected ExamRecordViewModel examRecordViewModel;
    protected int deviceNotFoundCounter;
    private String deepLinkToken;
    private boolean isOfflineModeWaitingPermission = false;
    private GenericAlertDialog deviceNotFoundDialog;
    private MedWandInfoDialog medWandInfoDialog;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentLandingBinding.inflate(inflater, container, false);
        deepLinkToken = "";
        if (examRecordViewModel == null && getActivity() != null)
            examRecordViewModel = new ViewModelProvider(getActivity()).get(ExamRecordViewModel.class);
        medWandViewModel = new ViewModelProvider(getActivity()).get(MedWandViewModel.class);
        MedWandApplication.getInstance().getMedWandComponent().inject(LandingFragment.this);
        initView();
        return binding.getRoot();
    }

    @Override
    public void initView() {
        super.initView();
        String languageTag = getResources().getConfiguration().getLocales().get(0).toLanguageTag();
        if(medWandViewModel.getMWLogInstance() == null) {
            boolean isDebuggable = false;
            if(getContext() != null)
                isDebuggable = ((getContext().getApplicationInfo().flags & ApplicationInfo.FLAG_DEBUGGABLE) != 0);
            medWandViewModel.createMWLogInstance(getContext().getContentResolver(), getContext().getCacheDir(), isDebuggable);
        }
        medWandViewModel.getMWLogInstance().logDeviceAndVersionInfo(languageTag, UtilityManager.getCurrentMethodName());

        binding.setEnableMedWandApp(UtilityManager.enableMedWandApp);

        initFlavorIndependent();

        binding.buttonStartMedWand.setOnClickListener(this);
        binding.buttonExitApp.setOnClickListener(this);
        binding.buttonSettings.setOnClickListener(this);
        binding.buttonAbout.setOnClickListener(this);
        binding.buttonOfflineMode.setOnClickListener(this);
        binding.buttonDemoMode.setOnClickListener(this);
        binding.buttonMedWandInfo.setOnClickListener(this);

        binding.setAppVersion(getString(R.string.appVersionTxt, BuildConfig.VERSION_NAME)); //UtilityManager.getEnvironmentName()

        // Register to get updates on current MedWand firmware to display in footer
        if (getActivity() != null) {
            MedWandSession medWandSession = ((MainActivity) getActivity()).medWandSession;
            medWandSession.registerMedWandSessionInterface(medWandSessionInterface);
            medWandSession.registerMedWandListener(iMedWandListener);
        }

        binding.medwandLogo.setOnClickListener(this);
        binding.textPrivacyPolicy.setOnClickListener((v) -> {
            Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://medwand.com/legal.html#privacypol"));
            startActivity(browserIntent);
        });
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        // If we restarted from offline mode then automatically click the Offline Mode button
        boolean isOfflineMode = false;
        if (getActivity() != null) isOfflineMode = getActivity().getIntent().getBooleanExtra(Constants.INTENT_EXTRA_OFFLINE_MODE, false);
        if (isOfflineMode) onClick(binding.buttonOfflineMode);
        // If we have the exam recovery flag then automatically click the training mode button
        //if (UtilityManager.isExamRecovery(getActivity()) && !isOfflineMode) onClick(binding.buttonDemoMode);
    }

    public void initFlavorIndependent() {

        binding.buttonStartRemote.setVisibility(View.GONE);
        binding.buttonStoredData.setVisibility(View.GONE);

        switch (BuildConfig.FLAVOR) {
            case "sdktest":
                binding.buttonStoredData.setVisibility(View.VISIBLE);
                binding.buttonStoredData.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        UtilityManager.openFolder(getActivity(), getActivity().getExternalFilesDir(null));
                    }
                });
                break;
            case "demo":
                binding.buttonStoredData.setVisibility(View.VISIBLE);
                binding.buttonStoredData.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        UtilityManager.openFolder(getActivity(), getActivity().getExternalFilesDir(null));
                    }
                });

//                binding.buttonStartRemote.setVisibility(View.VISIBLE);
                binding.buttonStartRemote.setOnClickListener(this);
                break;

            case "remoteexam":
//                binding.buttonStoredData.setVisibility(View.VISIBLE);
                binding.buttonStartRemote.setOnClickListener(this);
                binding.buttonStoredData.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        UtilityManager.openFolder(getActivity(), Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS));
                    }
                });
                break;
        }

    }

    @Override
    public void onClick(View view) {
        // medWandViewModel.getMWLogInstance().debug("ui.fragments.LandingFragment.onClick()","object","info");
        switch (view.getId()) {
            case R.id.buttonOfflineMode:
                UtilityManager.examType = ExamType.OFFLINE;
                Navigation.findNavController(requireView()).navigate(LandingFragmentDirections.actionLandingToOfflineTerms());
                break;
            case R.id.buttonDemoMode:
                UtilityManager.examType = ExamType.DEMO_MODE;
                medWandViewModel.getMWLogInstance().logStartExam(UtilityManager.getCurrentMethodName());
                Navigation.findNavController(requireView()).navigate(LandingFragmentDirections.actionLandingFragmentToSelfExamFragment(true, new ExamRoomPatientEntryResponse()));
                break;
            case R.id.buttonAbout:
                AboutDialogFragment aboutDialogFragment = new AboutDialogFragment(getActivity());
                aboutDialogFragment.show();
                break;
            case R.id.buttonMedWandInfo:
                MedWandSession medWandSession = ((MainActivity)getActivity()).medWandSession;
                if (medWandSession.isMedWandAttached() && medWandSession.isMedWandConnected())
                    openMedWandInfoDialog();
                else showMedWandNotFoundDialog();
                break;
            case R.id.buttonStartMedWand: {
                Navigation.findNavController(requireView()).navigate(LandingFragmentDirections.actionLandingFragmentToSelfExamFragment(true, new ExamRoomPatientEntryResponse()));
                break;
            }
            case R.id.buttonStartRemote: {
                if (UtilityManager.checkRemoteExamPermission(this))
                    startRemoteExam();
                break;
            }
            case R.id.buttonSettings: {
                Navigation.findNavController(requireView()).navigate(LandingFragmentDirections.actionLandingFragmentToSettingFragment(true));
                break;
            }
            case R.id.buttonExitApp: {
                GenericAlertDialog genericAlertDialog = new GenericAlertDialog(
                        getActivity(),
                        getString(R.string.exit),
                        getString(R.string.are_you_sure_to_exit),
                        getString(R.string.text_yes),
                        v -> UtilityManager.closeAppAndKillProcess(getActivity()),
                        getString(R.string.text_no),
                        null
                );
                genericAlertDialog.show();
                break;
            }

        }
    }

    public boolean isValidExamRoomData(String examRoom, String patientName) {
        return examRoom != null && !examRoom.isEmpty() && patientName != null && !patientName.isEmpty();
    }

    public void startRemoteExam() {
        ExamRoomLoginDialog examRoomLoginDialog = new ExamRoomLoginDialog(getActivity(), null, null);
        examRoomLoginDialog.show();
        examRoomLoginDialog.setOnClickPositiveButton((v) -> {

            String examRoom = examRoomLoginDialog.getExamRoom();
            String patientName = examRoomLoginDialog.getPatientName();

            if (isValidExamRoomData(examRoom, patientName)) {
                Navigation.findNavController(requireView()).navigate(LandingFragmentDirections.actionLandingFragmentToRemoteExamFragment(null));
                examRoomLoginDialog.dismiss();
            } else {
                Toast.makeText(getActivity(), getString(R.string.invalid_exam_room_data), Toast.LENGTH_LONG).show();
            }

        });
    }

    @Override
    public View getCurrentView() {
        return binding.getRoot();
    }


    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        if (grantResults.length > 0) {
            switch (requestCode) {
                case Constants.REQUEST_REMOTE_EXAM_PERMISSION:
                    boolean granted = true;
                    for (int i = 0; i < grantResults.length; i++) {
                        if (grantResults[i] != PackageManager.PERMISSION_GRANTED) {
                            granted = false;
                        }
                    }
                    if (granted) {
                        startRemoteExam();
                    } else {
                        GenericAlertDialog customAlertDialog = new GenericAlertDialog(
                                getActivity(),
                                "",
                                getString(R.string.remote_exam_permission),
                                getString(R.string.ok),
                                null,
                                null,
                                null
                        );
                        customAlertDialog.show();
                    }
                    break;
                case Constants.REQUEST_STORAGE_PERMISSION:
                    if (isOfflineModeWaitingPermission && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                        isOfflineModeWaitingPermission = false;
                        UtilityManager.examType = ExamType.DEMO_MODE;
                        medWandViewModel.getMWLogInstance().logStartExam(UtilityManager.getCurrentMethodName());
                        Navigation.findNavController(requireView()).navigate(LandingFragmentDirections.actionLandingFragmentToSelfExamFragment(true, new ExamRoomPatientEntryResponse()));
                    }
                    break;
            }
        }
    }

    @Override
    public void onStop() {
        // unregister updates to MedWand firmware for footer
        if (getActivity() != null) {
            MedWandSession medWandSession = ((MainActivity) getActivity()).medWandSession;
            medWandSession.unregisterMedWandSessionInterface(medWandSessionInterface);
            medWandSession.unregisterMedWandListener(iMedWandListener);
        }
        super.onStop();
    }

    public void startRemoteExamWithToken(String token) {
        if (UtilityManager.examType == ExamType.PCC_EXAM) {
            Navigation.findNavController(requireView()).navigate(LandingFragmentDirections.actionLandingFragmentToSearchFacilityFragment());
        } else {
            Navigation.findNavController(requireView()).navigate(LandingFragmentDirections.actionLandingFragmentToRemoteExamWelcomeScreen(token));
        }
    }

    private void openMedWandInfoDialog() {
        if (medWandInfoDialog != null) return;
        new Handler(Looper.getMainLooper()).post(() -> {
            medWandInfoDialog = new MedWandInfoDialog((MainActivity) getActivity());
            medWandInfoDialog.setOnDismissListener(dialog -> medWandInfoDialog = null);
            medWandInfoDialog.show();
        });
    }

    private void showMedWandNotFoundDialog() {
        if (deviceNotFoundDialog != null) return;
        deviceNotFoundDialog = new GenericAlertDialog(
                getActivity(),
                getString(R.string.device_not_found),
                getString(R.string.connect_medwand_device),
                getString(R.string.cancel),
                (v) -> {},
                null,
                null
        );
        deviceNotFoundDialog.setOnDismissListener(dialogInterface -> deviceNotFoundDialog = null);
        deviceNotFoundDialog.show();
    }

    private MedWandSession.MedWandSessionInterface medWandSessionInterface = new MedWandSession.MedWandSessionInterface() {
        @Override
        public void onMedWandFirmwareVersion(String version) {
            if (version != null && !version.isEmpty())
                binding.setDeviceFirmwareVersion(getString(R.string.deviceFirmwareVersion, version));
        }

        @Override
        public void onMedWandAvailable() {
            if (deviceNotFoundDialog != null) {
                deviceNotFoundDialog.dismiss();
                openMedWandInfoDialog();
            }
        }

        @Override
        public void onNotifyFirmwareUpdateStarted() {/* ignored */}
    };

    private IMedWandListener iMedWandListener = new IMedWandListener() {

        @Override
        public void OnDeviceDetached() {
            if (medWandInfoDialog != null) medWandInfoDialog.dismiss();
            binding.setDeviceFirmwareVersion("");
        }

        @Override
        public void DeviceErrorReceived(Exception e) {/*ignored*/}

        @Override
        public void ReadingReceived(MedWandReading medWandReading) {/*ignored*/}

        @Override
        public void StatusChanged(MedWandStatus medWandStatus) {/*ignored*/}

        @Override
        public void OnDeviceAttached() {/*ignored*/}

        @Override
        public void OnPermissionChanged(boolean b) {/*ignored*/}

        @Override
        public void OnRequestedPermission() {/*ignored*/}
    };
}
