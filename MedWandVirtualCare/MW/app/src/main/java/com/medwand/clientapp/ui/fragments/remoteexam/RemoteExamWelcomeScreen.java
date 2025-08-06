package com.medwand.clientapp.ui.fragments.remoteexam;

import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;

import com.medwand.clientapp.BuildConfig;
import com.medwand.clientapp.MainActivity;
import com.medwand.clientapp.MedWandSession;
import com.medwand.clientapp.data.MedWandViewModel;
import com.medwand.clientapp.model.MedWandEnvironment;
import com.medwand.clientapp.model.PatientRecord;
import com.medwand.clientapp.model.response.ExamRoomCheckInResponse;
import com.medwand.clientapp.model.response.ExamRoomPatientEntryResponse;
import com.medwand.clientapp.model.ExamType;
import com.medwand.clientapp.model.pcc.PccFacilityResponse;
import com.medwand.clientapp.model.pcc.PccPatientResponse;
import com.medwand.clientapp.network.controller.MedWandInterceptor;
import com.medwand.clientapp.MedWandApplication;
import com.medwand.clientapp.R;
import com.medwand.clientapp.databinding.FragmentRemoteExamWelcomeBinding;
import com.medwand.clientapp.ui.dialogs.GenericAlertDialog;
import com.medwand.clientapp.ui.fragments.sensors.BaseExamFragment;
import com.medwand.clientapp.utility.UtilityManager;

import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

import javax.inject.Inject;

/**
 * Created by Yadrian Serrano Garcia on 12/5/21
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class RemoteExamWelcomeScreen extends BaseExamFragment implements Observer<ExamRoomCheckInResponse>, View.OnClickListener {


    @Inject
    protected MedWandInterceptor medWandInterceptor;
    private MedWandViewModel medWandViewModel;

    private FragmentRemoteExamWelcomeBinding binding;
    private boolean isClosingToUpdate = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentRemoteExamWelcomeBinding.inflate(inflater, container, false);

        setHasOptionsMenu(true);

        medWandViewModel = new ViewModelProvider(getActivity()).get(MedWandViewModel.class);

        medWandViewModel.cleanNonPccData();
        MedWandApplication.getInstance().getMedWandComponent().inject(RemoteExamWelcomeScreen.this);

        UtilityManager.processedDeepLink = true;

        initView();

        return binding.getRoot();
    }

    @Override
    public void initView() {
        String languageTag = getResources().getConfiguration().getLocales().get(0).toLanguageTag();
        if(medWandViewModel.getMWLogInstance() == null) {
            boolean isDebuggable = false;
            if(getContext() != null)
                isDebuggable = ((getContext().getApplicationInfo().flags & ApplicationInfo.FLAG_DEBUGGABLE) != 0);
            medWandViewModel.createMWLogInstance(getContext().getContentResolver(), getContext().getCacheDir(),isDebuggable);
        }
        medWandViewModel.getMWLogInstance().logDeviceAndVersionInfo(languageTag, UtilityManager.getCurrentMethodName());

        binding.setShowProgress(true);
        binding.setExamCheckIn(new ExamRoomCheckInResponse());
        binding.setExamWillStartInMinutes(0);
        String token = UtilityManager.currentDeepLink;
//        if(RemoteExamWelcomeScreenArgs.fromBundle(getArguments()) != null ) {
//            token = RemoteExamWelcomeScreenArgs.fromBundle(getArguments()).getToken();
//            UtilityManager.currentDeepLink = token;
//        }else{
//            token = UtilityManager.currentDeepLink;
//        }

        if(token == null || token.isEmpty()){
            if(RemoteExamWelcomeScreenArgs.fromBundle(getArguments()) != null){
                token = RemoteExamWelcomeScreenArgs.fromBundle(getArguments()).getToken();
                UtilityManager.currentDeepLink = token;
            }
        }

        if(token == null || token.isEmpty()) Navigation.findNavController(requireView()).navigateUp();

        medWandInterceptor.setExamToken(token);
        medWandViewModel.getExamRoomCheckInResponseData().observe(getViewLifecycleOwner(), this);
        medWandViewModel.examRoomCheckIn();

        binding.buttonStartRemoteExam.setOnClickListener(this);
        binding.buttonExit.setOnClickListener(this);

//        Handler handler = new Handler(Looper.getMainLooper());
//        ExecutorService executorService = Executors.newSingleThreadExecutor();
//        executorService.execute(() -> {
//            // Added isExamRecovery() check to prevent client update dialog from showing during an exam recovery
//            boolean shouldShowClientUpdateDialog = medWandViewModel.shouldShowClientUpdateDialog() && !UtilityManager.isExamRecovery(getActivity());
//            if (shouldShowClientUpdateDialog) {
//                handler.post(() -> {
//                    GenericAlertDialog updateClientDialog = new GenericAlertDialog(getActivity(), getString(R.string.update_available), getString(R.string.update_dialog_description),
//                            getString(R.string.update), (v) -> {
//                                    String url;
//                                    if(Constants.OS_NAME.equals("Android"))
//                                        url = UtilityManager.MEDWAND_API_HOST.replace("api", "vcms") + "/client";
//                                    else {
//                                        url = UtilityManager.MEDWAND_API_HOST.replace("api", "clientapp");
//                                        if (url.contains("dev")) url = url.replace("dev", "cloud");
//                                        else if (url.contains("com")) url = url.replace("com", "cloud");
//                                    }
//                                    Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
//                                    browserIntent.setPackage("com.android.chrome");
//                                    startActivity(browserIntent);
//                                    isClosingToUpdate = true;
//                                },
//                            getString(R.string.skip), (v) -> { /* dismiss */ }
//                    );
//                    updateClientDialog.show();
//                });
//            }
//        });

        medWandViewModel.getExamRoomPatientEntryResponseData().observe(getViewLifecycleOwner(), new Observer<ExamRoomPatientEntryResponse>() {
            @Override
            public void onChanged(ExamRoomPatientEntryResponse examRoomPatientEntryResponse) {
                if(examRoomPatientEntryResponse != null) {
                    medWandViewModel.getMWLogInstance().logStartExam(UtilityManager.getCurrentMethodName());
                    UtilityManager.updateTemperatureUnit(examRoomPatientEntryResponse.getThermometerUnit());
                    UtilityManager.updateWeightUnit(examRoomPatientEntryResponse.getWeightUnit());
                    UtilityManager.updateLiveSwitchConnectionType(examRoomPatientEntryResponse.getLiveSwitchConnectionType());
                    medWandViewModel.stopTimerExam();
//                    medWandViewModel.getExamRoomPatientEntryResponseData().setValue(null);
                     Navigation.findNavController(requireView()).navigate(RemoteExamWelcomeScreenDirections.actionRemoteExamWelcomeScreenToRemoteExamPermissionFragment(examRoomPatientEntryResponse));
                }
            }
        });
        // Footer Information
        binding.setAppVersion(getString(R.string.appVersionTxt, BuildConfig.VERSION_NAME));
        binding.textPrivacyPolicy.setOnClickListener((v) -> {
            Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://medwand.com/legal.html#privacypol"));
            startActivity(browserIntent);
        });
        // Register to get updates on current MedWand firmware to display in footer
        if (getActivity() != null) {
            MedWandSession medWandSession = ((MainActivity) getActivity()).medWandSession;
            medWandSession.registerMedWandSessionInterface(medWandSessionInterface);
        }

    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        handleFirmwareUpdateTestDialog();
    }

    @Override
    public void onStop() {
        if (isClosingToUpdate && getActivity() != null) UtilityManager.closeAppAndKillProcess(getActivity());
        // unregister updates to MedWand firmware for footer
        if (getActivity() != null) {
            MedWandSession medWandSession = ((MainActivity) getActivity()).medWandSession;
            medWandSession.unregisterMedWandSessionInterface(medWandSessionInterface);
        }
        super.onStop();
    }

    public void processTimer(){
        medWandViewModel.getExamStartTimeData().observe(getViewLifecycleOwner(), new Observer<Long>() {
            @Override
            public void onChanged(Long aLong) {
                long scheduled = binding.getExamCheckIn().getScheduledDate().getTime();

                TimeZone timeZone = TimeZone.getTimeZone("UTC");
                Calendar calendar = Calendar.getInstance(timeZone);

                long currentTime = calendar.getTimeInMillis();



                long result = scheduled - currentTime;
                int examStartInMinutes = (int)((result/1000)/60);

//                MWLog.e("Scheduled " + scheduled + " currenTime " + currentTime + " result " + result + " minutes: " + examStartInMinutes);

                binding.setExamWillStartInMinutes(examStartInMinutes);
            }
        });
        medWandViewModel.startTimerExam();
    }

    @Override
    public View getCurrentView() {
        return binding.getRoot();
    }

    @Override
    public void onChanged(ExamRoomCheckInResponse examRoomCheckInResponse) {
        if(examRoomCheckInResponse == null){
            GenericAlertDialog customAlertDialog = new GenericAlertDialog(getActivity(), getString(R.string.error), getString(R.string.exam_not_longer_available),
                    getString(R.string.ok), (v)->{
                UtilityManager.closeAppAndKillProcess(getActivity());
            }, null, null);

            customAlertDialog.setOnDismissListener(dialogInterface -> UtilityManager.closeAppAndKillProcess(getActivity()));
            customAlertDialog.show();
            return;
        }
        binding.setExamCheckIn(examRoomCheckInResponse);
        binding.setShowProgress(false);
        processTimer();
    }

    @Override
    public void onClick(View view) {
        switch (view.getId()){
            case R.id.buttonStartRemoteExam:{
                binding.setShowProgress(true);
                medWandViewModel.stopTimerExam();
                medWandViewModel.examRoomPatientEntry();
                break;
            }
            case R.id.buttonExit:{
                medWandViewModel.stopTimerExam();

                if(UtilityManager.examType == ExamType.PCC_EXAM){
                    cleanAllData();
                    Navigation.findNavController(requireView()).navigateUp();
                    return;
                }

                if(getActivity() != null){
                    UtilityManager.closeAppAndKillProcess(getActivity());
                }
                break;
            }
        }
    }

    public void cleanAllData(){
        List<PccPatientResponse> pccPatientResponseList = null;
        List<PccFacilityResponse> pccFacilityResponseList = null;
        String pccSessionToken = null;
        String pccCustomerId = null;

        pccPatientResponseList = medWandViewModel.getPccPatientList().getValue();
        pccFacilityResponseList = medWandViewModel.getPccFacilityList().getValue();
        pccSessionToken = medWandViewModel.getPccSessionToken().getValue();
        pccCustomerId = medWandViewModel.getPccCustomerId().getValue();

        if(examRecordViewModel.getLiveDataPatientRecord() != null)
            examRecordViewModel.getLiveDataPatientRecord().setValue(null);

        getActivity().getViewModelStore().clear();

        medWandViewModel.cleanAllData();
        if(examViewModel != null)
            examViewModel.cleanAllData();
        if(examRecordViewModel != null)
            examRecordViewModel.cleanAllData();
        if(remoteExamViewModel != null)
            remoteExamViewModel.cleanAllData();

            medWandViewModel = new ViewModelProvider(getActivity()).get(MedWandViewModel.class);

            medWandViewModel.getPccPatientList().setValue(pccPatientResponseList);
            medWandViewModel.getPccFacilityList().setValue(pccFacilityResponseList);
            medWandViewModel.getPccSessionToken().setValue(pccSessionToken);
            medWandViewModel.getPccCustomerId().setValue(pccCustomerId);
    }

    private void handleFirmwareUpdateTestDialog() {
        if (!UtilityManager.medWandEnvironment.equals(MedWandEnvironment.DEVELOPMENT) || getActivity() == null) return;
        MainActivity mainActivity = ((MainActivity)getActivity());
        GenericAlertDialog firmwareTestDialog = new GenericAlertDialog(mainActivity,"Firmware Test", "Do you want to test the firmware update?",
                "Yes", view -> { mainActivity.medWandSession.isFirmwareTest = true; },
                "No", view -> { mainActivity.medWandSession.isFirmwareTest = false; }
        );
        firmwareTestDialog.show();
    }

    private MedWandSession.MedWandSessionInterface medWandSessionInterface = new MedWandSession.MedWandSessionInterface() {
        @Override
        public void onMedWandFirmwareVersion(String version) {
            if (version != null && !version.isEmpty())
                binding.setDeviceFirmwareVersion(getString(R.string.deviceFirmwareVersion, version));
        }

        @Override
        public void onMedWandAvailable() {/* ignored */}

        @Override
        public void onNotifyFirmwareUpdateStarted() {/* ignored */}
    };
}
