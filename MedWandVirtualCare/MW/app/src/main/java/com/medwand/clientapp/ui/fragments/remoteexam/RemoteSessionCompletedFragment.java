package com.medwand.clientapp.ui.fragments.remoteexam;

import android.animation.Animator;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.medwand.clientapp.MainActivity;
import com.medwand.clientapp.MedWandApplication;
import com.medwand.clientapp.R;
import com.medwand.clientapp.data.MedWandViewModel;
import com.medwand.clientapp.databinding.FragmentRemoteSessionCompletedBinding;
import com.medwand.clientapp.model.ExamResultsJson;
import com.medwand.clientapp.model.ExamType;
import com.medwand.clientapp.model.pcc.PccFacilityResponse;
import com.medwand.clientapp.model.pcc.PccPatientResponse;
import com.medwand.clientapp.model.request.ExamReadingRequest;
import com.medwand.clientapp.ui.dialogs.GenericAlertDialog;
import com.medwand.clientapp.ui.fragments.sensors.BaseExamFragment;
import com.medwand.clientapp.utility.OfflineModeJsonSerializer;
import com.medwand.clientapp.utility.UtilityManager;

import java.io.*;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * Created by Yadrian Serrano Garcia on 12/18/21
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class RemoteSessionCompletedFragment extends BaseExamFragment implements Observer<Boolean> {
    private FragmentRemoteSessionCompletedBinding binding;
    private boolean animateDots;
    private int totalStethoscopeRecording;
    private int finalizingNumber;
    private GenericAlertDialog customAlertDialog = null;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentRemoteSessionCompletedBinding.inflate(inflater, container, false);

        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        initView();
    }

    @Override
    public void initView() {
        showProgress(true);

        binding.setProgressMessage(getString(R.string.saving_exam_data));

        binding.setExamCheckIn(medWandViewModel.getExamRoomCheckInResponseData().getValue());
        binding.buttonExit.setOnClickListener((v) -> {
            boolean isPCCRelated = medWandViewModel.getPccCustomerId().getValue() != null && medWandViewModel.getPccCustomerId().getValue().isEmpty() == false;
            cleanAllData();
            if (UtilityManager.examType == ExamType.DEMO_MODE) {
                Navigation.findNavController(requireView()).navigate(RemoteSessionCompletedFragmentDirections.actionRemoteSessionCompletedFragmentToLoginFragment(""));
                return;
            } else if (UtilityManager.examType == ExamType.OFFLINE) {
                Navigation.findNavController(requireView()).navigate(RemoteSessionCompletedFragmentDirections.actionRemoteSessionCompletedToOfflineExamInfo());
                return;
            }

            if (UtilityManager.examType == ExamType.PCC_EXAM || isPCCRelated) {
                Navigation.findNavController(requireView()).navigate(RemoteSessionCompletedFragmentDirections.actionRemoteSessionCompletedFragmentToSelectPatientFragment());
                return;
            }
            UtilityManager.closeAppAndKillProcess(getActivity());
        });

        if (UtilityManager.examType == ExamType.OFFLINE) saveExamLocally();

        if (UtilityManager.examType == ExamType.DEMO_MODE || UtilityManager.examType == ExamType.OFFLINE) {
            medWandViewModel.getMWLogInstance().logEndExam(UtilityManager.getCurrentMethodName());
            medWandViewModel.getMWLogInstance().flushAndExport();
            clearActivityCache();
            UtilityManager.clearExamRecoveryCache();
            showProgress(false);
            return;
        }

        medWandViewModel.getSavedExamStatus().observe(getViewLifecycleOwner(), this);
        medWandViewModel.getSavingStatusMessage().observe(getViewLifecycleOwner(), (messageText) -> {
            binding.setProgressMessage(messageText);
        });
        medWandViewModel.getShouldClearCache().observe(getViewLifecycleOwner(), (shouldClearCache) -> {
            if(shouldClearCache) clearActivityCache();
        });

        endSelfExam();
//        if (FFmpegHelper.isConverting()) {
//            medWandViewModel.getMWLogInstance().info(UtilityManager.getCurrentMethodName(), "", "FFmpegHelper.isConverting() true");
//            totalStethoscopeRecording = FFmpegHelper.pendingTotal() + 1;
//            finalizingNumber = 1;
//            onProgress(null);
//            FFmpegHelper.registerCallbackListener(this);
//        } else {
//            endSelfExam();
//        }

    }

    public void cleanAllData() {
        List<PccPatientResponse> pccPatientResponseList = null;
        List<PccFacilityResponse> pccFacilityResponseList = null;
        String pccSessionToken = null;
        String pccCustomerId = null;
        boolean isPCCRelated = medWandViewModel.getPccCustomerId().getValue() != null && medWandViewModel.getPccCustomerId().getValue().isEmpty() == false;

        if (UtilityManager.examType == ExamType.PCC_EXAM || isPCCRelated) {
            pccPatientResponseList = medWandViewModel.getPccPatientList().getValue();
            pccFacilityResponseList = medWandViewModel.getPccFacilityList().getValue();
            pccSessionToken = medWandViewModel.getPccSessionToken().getValue();
            pccCustomerId = medWandViewModel.getPccCustomerId().getValue();
        }

        cleanExam();

        getActivity().getViewModelStore().clear();

        medWandViewModel.cleanAllData();
        if (examViewModel != null)
            examViewModel.cleanAllData();
        if (examRecordViewModel != null)
            examRecordViewModel.cleanAllData();
        if (remoteExamViewModel != null)
            remoteExamViewModel.cleanAllData();

        if (UtilityManager.examType == ExamType.PCC_EXAM || isPCCRelated) {
            medWandViewModel = new ViewModelProvider(getActivity()).get(MedWandViewModel.class);

            medWandViewModel.getPccPatientList().setValue(pccPatientResponseList);
            medWandViewModel.getPccFacilityList().setValue(pccFacilityResponseList);
            medWandViewModel.getPccSessionToken().setValue(pccSessionToken);
            medWandViewModel.getPccCustomerId().setValue(pccCustomerId);
        }
    }

    @Override
    public View getCurrentView() {
        return binding.getRoot();
    }

    public void saveExamLocally() {
        // save exam to public folder
        try {
            if (getContext() == null) return;
            ContentResolver contentResolver = getContext().getContentResolver();
            String locationId = medWandViewModel.offlineExamInfo.locationId;
            String patientId = medWandViewModel.offlineExamInfo.patientId;
            String saveTimeUtc = UtilityManager.formatDateTimeStampUtcForResultsJson(Calendar.getInstance().getTime());
            String directory = Environment.DIRECTORY_DOCUMENTS + "/MedWand/"+ locationId;
            Uri extVolumeUri = MediaStore.Files.getContentUri("external");
            OutputStream outputStream;
            ContentValues values = new ContentValues();
            // output results.json
            String filename = patientId + "_" + saveTimeUtc + ".json";
            values.put(MediaStore.MediaColumns.DISPLAY_NAME, filename);
            values.put(MediaStore.MediaColumns.MIME_TYPE, "text");
            values.put(MediaStore.MediaColumns.RELATIVE_PATH, directory);
            Uri fileUri = contentResolver.insert(extVolumeUri, values);
            outputStream = contentResolver.openOutputStream(fileUri);
            byte[] bytes = getResultsJson().getBytes();
            outputStream.write(bytes);
            outputStream.flush();
            outputStream.close();
            // Save captured images
//            for (int i = 0; i < examRecordViewModel.getPatientRecord().getCameraPhotos().size(); i++) {
//                String path = examRecordViewModel.getPatientRecord().getCameraPhotos().get(i).getData();
//                String mode = examRecordViewModel.getPatientRecord().getCameraPhotos().get(i).getMode();
//                FileInputStream fileInputStream = new FileInputStream(path);
//                String filename = "Camera-" + mode + "-" + (i+1) + ".jpg";
//                values.put(MediaStore.MediaColumns.DISPLAY_NAME, filename);
//                values.put(MediaStore.MediaColumns.MIME_TYPE, "image");
//                values.put(MediaStore.MediaColumns.RELATIVE_PATH, directory);
//                Uri fileUriPhoto = contentResolver.insert(extVolumeUri, values);
//                outputStream = contentResolver.openOutputStream(fileUriPhoto);
//                byte[] buffer = new byte[1024];
//                int read;
//                while ((read = fileInputStream.read(buffer)) != -1) {
//                    outputStream.write(buffer, 0, read);
//                }
//                fileInputStream.close();
//                fileInputStream = null;
//                outputStream.flush();
//                outputStream.close();
//            }
//            // Save Stethoscope Recordings
//            for (int i = 0; i < examRecordViewModel.getPatientRecord().getStethoscopeRecords().size(); i++) {
//                String path = examRecordViewModel.getPatientRecord().getStethoscopeRecords().get(i).getData();
//                String filter = examRecordViewModel.getPatientRecord().getStethoscopeRecords().get(i).getMode();
//                FileInputStream fileInputStream = new FileInputStream(path);
//                String filename = "Stethoscope-" + filter + "-" + (i+1) + ".mp3";
//                values.put(MediaStore.MediaColumns.DISPLAY_NAME, filename);
//                values.put(MediaStore.MediaColumns.MIME_TYPE, "audio/mpeg");
//                values.put(MediaStore.MediaColumns.RELATIVE_PATH, directory);
//                Uri fileUriStethoscope = contentResolver.insert(extVolumeUri, values);
//                outputStream = contentResolver.openOutputStream(fileUriStethoscope);
//                byte[] buffer = new byte[1024];
//                int read;
//                while ((read = fileInputStream.read(buffer)) != -1) {
//                    outputStream.write(buffer, 0, read);
//                }
//                fileInputStream.close();
//                fileInputStream = null;
//                outputStream.flush();
//                outputStream.close();
//            }
//            // Save ECG Readings as jpeg
//            for (int i = 0; i < examRecordViewModel.getPatientRecord().getEcgData().size(); i++) {
//                String filename = "Ecg-" + (i+1) + ".jpg";
//                values.put(MediaStore.MediaColumns.DISPLAY_NAME, filename);
//                values.put(MediaStore.MediaColumns.MIME_TYPE, "image");
//                values.put(MediaStore.MediaColumns.RELATIVE_PATH, directory);
//                Uri fileUriStethoscope = contentResolver.insert(extVolumeUri, values);
//                outputStream = contentResolver.openOutputStream(fileUriStethoscope);
//                SaveEcgHelper.generateEcgImage(getContext(), i, examRecordViewModel.getPatientRecord().getEcgData().get(i).getData(), outputStream);
//            }
        } catch (IOException ioException) {
            // TODO handle save failed
        }
    }

    private String getResultsJson() {
        Date dateNow = Calendar.getInstance().getTime();
        String practitionerNotes = medWandViewModel.getRemoteExamData().getDoctorNotes();
        String patientNotes = medWandViewModel.getRemoteExamData().getPatientNotes();
        ExamResultsJson results = new ExamResultsJson();
        results.appointmentId = "";
        results.doctorName = "";
        results.patientName = "";
        results.examType = "Offline";
        results.doctorEnterDateUtc = medWandViewModel.offlineExamInfo.startDateString;
        results.patientEnterDateUtc = medWandViewModel.offlineExamInfo.startDateString;
        results.startDateUtc = medWandViewModel.offlineExamInfo.startDateString;
        results.endDateUtc = UtilityManager.formatDateTimeStampUTC(dateNow);
        results.durationInMinutes = Integer.toString(UtilityManager.getDifferenceMinutes(medWandViewModel.offlineExamInfo.startDate, dateNow));
        results.practitionerNotes = practitionerNotes != null ? practitionerNotes : "";
        results.patientNotes = patientNotes != null ? patientNotes : "";
        results.htmlDocument = "";
        results.locationIdentifier = medWandViewModel.offlineExamInfo.locationId;
        results.patientIdentifier = medWandViewModel.offlineExamInfo.patientId;
        results.patientNumber = medWandViewModel.offlineExamInfo.patientNumber;
        results.clinicianName = medWandViewModel.offlineExamInfo.clinicianName;
        results.medicalOfficer = medWandViewModel.offlineExamInfo.medicalOfficer;
        results.dateOfBirth = medWandViewModel.offlineExamInfo.dateOfBirth;
        results.sex = medWandViewModel.offlineExamInfo.sex.name();
        results.readings = medWandViewModel.getOfflineModeExamReadingRequestArrayList(examRecordViewModel.getPatientRecord(), getContext());
        results.actionResult = true;
        results.actionResponse = "Success";
        results.actionMessages = "";
        results.actionDateUtc = UtilityManager.formatDateTimeStampUTC(dateNow);
        results.environment = "Offline";
        Gson gson = new GsonBuilder().registerTypeAdapter(ExamResultsJson.class, new OfflineModeJsonSerializer()).create();
        return gson.toJson(results);
    }

    public void endSelfExam() {
        if (examRecordViewModel.getPatientRecord() == null) {
            showProgress(false);
            return;
        }

        examRecordViewModel.getPatientRecord().setDateEnded(Calendar.getInstance().getTime());
        MedWandApplication.updatedRecordList = true;

        try {
            binding.setProgressMessage(getString(R.string.saving_exam_data));
            medWandViewModel.saveRemoteExam(getActivity(), examRecordViewModel);
//            cleanExam();
        } catch (Exception ex) {
            medWandViewModel.getMWLogInstance().error(UtilityManager.getCurrentMethodName(), ex.toString(), ex.getMessage());
            showProgress(false);
        }
    }

    public void cleanExam() {
        if (examRecordViewModel.getLiveDataPatientRecord() != null)
            examRecordViewModel.getLiveDataPatientRecord().setValue(null);
    }

    @Override
    public void onChanged(Boolean savingSuccess) {
        if (savingSuccess) {
            medWandViewModel.getMWLogInstance().flushAndExport();
            showProgress(false);
            return;
        }
        binding.setProgressMessage(getString(R.string.please_wait));
        // TODO Determine the message based on list of failures
        boolean isRemoteExam = UtilityManager.examType == ExamType.REMOTE;
        String message = getString(R.string.error_saving_data) + "\n";
        String buttonNeutralText = medWandViewModel.examReadingFailures.isEmpty() || isRemoteExam ? null : getString(R.string.returnToSession);
        String buttonYellowText = medWandViewModel.examReadingFailures.isEmpty() ? null : getString(R.string.exit_and_discard_failed);
        for (ExamReadingRequest<String> examReadingFailure : medWandViewModel.examReadingFailures) {
            message += "\n\t" + examReadingFailure.getSortOrder() + " - " + examReadingFailure.getSensor();
            if (!examReadingFailure.getSensorMode().equals("Default")) message += " - " + examReadingFailure.getSensorMode();
            message += " (Failed)";
        }


        customAlertDialog = new GenericAlertDialog(getActivity(), getString(R.string.error), message, getString(R.string.try_again), (View.OnClickListener) view -> endSelfExam(),
                getString(R.string.exit_without_save), (v) -> {
            cleanAllData();
            if (UtilityManager.examType == ExamType.DEMO_MODE) {
                Navigation.findNavController(requireView()).navigate(RemoteSessionCompletedFragmentDirections.actionRemoteSessionCompletedFragmentToLoginFragment(""));
                // Restart app instead of navigating back to LandingFragment
                //if (getActivity() != null) ((MainActivity)getActivity()).handleRestartApp(false);
                return;
            }
            if (UtilityManager.examType == ExamType.PCC_EXAM) {
                Navigation.findNavController(requireView()).navigate(RemoteSessionCompletedFragmentDirections.actionRemoteSessionCompletedFragmentToSelectPatientFragment());
                // Restart app instead of navigating back to SelectPatientFragment
                //if (getActivity() != null) ((MainActivity)getActivity()).handleRestartApp(false);
                return;
            }
            UtilityManager.closeAppAndKillProcess(getActivity());
        }, buttonNeutralText, (v) -> {
            Navigation.findNavController(requireView()).popBackStack();
        }, buttonYellowText, (v) -> {
            // TODO Send successful readings i.e. just commit here
            medWandViewModel.exitAndDiscardFailed();
            medWandViewModel.getSavedExamStatus().setValue(true);
//            if (UtilityManager.examType == ExamType.DEMO_MODE) {
//                Navigation.findNavController(requireView()).navigate(RemoteSessionCompletedFragmentDirections.actionRemoteSessionCompletedFragmentToLoginFragment(""));
//                return;
//            }
//            if (UtilityManager.examType == ExamType.PCC_EXAM) {
//                Navigation.findNavController(requireView()).navigate(RemoteSessionCompletedFragmentDirections.actionRemoteSessionCompletedFragmentToSelectPatientFragment());
//                return;
//            }
//             UtilityManager.closeAppAndKillProcess(getActivity());
        });
        customAlertDialog.show();
    }

    public void showProgress(boolean show) {
        binding.setShowProgress(show);
        animateDots = show;
        if (show) {
            animateDots();
        }
    }

    public void animateDots() {
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            animateDotVertically(binding.imageViewDot1);
        }, 200);
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            animateDotVertically(binding.imageViewDot2);
        }, 400);
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            animateDotVertically(binding.imageViewDot3);
        }, 600);

    }

    public void animateDotVertically(View view) {
        if (!isAdded() || getActivity() == null || getActivity().isFinishing()) return;
        int dotRadio = getResources().getDimensionPixelSize(R.dimen.dotRadio);
        int maxHeight = dotRadio * 3;
        float currentY = view.getY();
        view.animate().y(currentY - maxHeight).setDuration(500).setListener(new Animator.AnimatorListener() {
            @Override
            public void onAnimationStart(Animator animator) {

            }

            @Override
            public void onAnimationEnd(Animator animator) {
                view.animate().y(currentY).setDuration(500).setListener(new Animator.AnimatorListener() {
                    @Override
                    public void onAnimationStart(Animator animator) {

                    }

                    @Override
                    public void onAnimationEnd(Animator animator) {
                        if (animateDots && isAdded() && !isDetached()) animateDotVertically(view);
                    }

                    @Override
                    public void onAnimationCancel(Animator animator) {

                    }

                    @Override
                    public void onAnimationRepeat(Animator animator) {

                    }
                });
            }

            @Override
            public void onAnimationCancel(Animator animator) {

            }

            @Override
            public void onAnimationRepeat(Animator animator) {

            }
        });
    }


//    @Override
//    public void onProgress(String message) {
//        if (finalizingNumber > totalStethoscopeRecording) {
//            endSelfExam();
//            return;
//        }
//        medWandViewModel.getSavingStatusMessage().setValue(getString(R.string.finalizing_stethoscope_recording, finalizingNumber, totalStethoscopeRecording));
//        finalizingNumber++;
//    }

    @Override
    public void onResume() {
        Log.d("ONRESUME", "OnResume fired");
        super.onResume();
        if (customAlertDialog != null && customAlertDialog.isShowing()) {
            customAlertDialog.dismiss();
            customAlertDialog = null;
        }
    }

    private void clearActivityCache() {
        if (getActivity() != null && getActivity() instanceof MainActivity) ((MainActivity)getActivity()).clearActivityCache();
    }
}
