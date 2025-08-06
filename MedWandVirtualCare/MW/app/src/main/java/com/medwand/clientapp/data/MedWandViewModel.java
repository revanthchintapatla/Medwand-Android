package com.medwand.clientapp.data;

import android.content.ContentResolver;
import android.content.Context;
import android.net.Uri;
import android.os.Build;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;

import androidx.fragment.app.FragmentActivity;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.google.gson.Gson;
import com.medwand.clientapp.R;
import com.medwand.clientapp.model.*;
import com.medwand.clientapp.model.request.BeginSaveExamRequest;
import com.medwand.clientapp.model.request.CommitDataRequest;
import com.medwand.clientapp.model.request.CreateSingleLogEntryCommand;
import com.medwand.clientapp.model.request.ExamReadingRequest;
import com.medwand.clientapp.model.response.ExamRoomCheckInResponse;
import com.medwand.clientapp.model.response.ExamRoomPatientEntryResponse;
import com.medwand.clientapp.model.response.FirmwareCheckResponse;
import com.medwand.clientapp.model.pcc.PccFacilityResponse;
import com.medwand.clientapp.model.request.SaveMediaRequest;
import com.medwand.clientapp.BuildConfig;
import com.medwand.clientapp.model.pcc.PccPatientResponse;
import com.medwand.clientapp.network.controller.MedWandAPIController;
import com.medwand.clientapp.utility.Constants;
import com.medwand.clientapp.utility.MWLog;
import com.medwand.clientapp.utility.UtilityManager;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import mw.medwandcomm.Controller;

/**
 * Created by Yadrian Serrano Garcia on 5/4/20
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class MedWandViewModel extends ViewModel {

    private MedWandAPIController medWandAPIController;
    private MWLog mwLog;
    private MutableLiveData<ExamRoomCheckInResponse> examRoomCheckInResponseData;
    private MutableLiveData<ExamRoomPatientEntryResponse> examRoomPatientEntryResponseData;
    private MutableLiveData<Long> examStartTimeData;
    private CountDownTimer countDownTimer;
    private MutableLiveData<Boolean> savedExamStatus;
    private MutableLiveData<String> savingStatusMessage;
    private RemoteExamData remoteExamData;

    private MutableLiveData<String> pccSessionToken;
    private MutableLiveData<String> pccCustomerId;
    private MutableLiveData<List<PccFacilityResponse>> pccFacilityList;
    private MutableLiveData<List<PccPatientResponse>> pccPatientList;
    private MutableLiveData<PccPatientResponse> pccSelectedPatient;
    private MutableLiveData<String> pccExamToken;
    private MutableLiveData<String> remoteExamInviteCode;
    private MutableLiveData<Boolean> remoteExamJoinReady;
    private MutableLiveData<FirmwareCheckResponse> firmwareCheckResponse;
    private MutableLiveData<String> firmwareFilePath;
    private MutableLiveData<Boolean> shouldClearCache = new MutableLiveData<>(false);
    //public MutableLiveData<Boolean> isMedWandDisconnected = new MutableLiveData<>(false);
    public Uri intentDataUri = null;
    public OfflineExamInfo offlineExamInfo = null;
    //public com.mw.otoscopecomm.Controller otoscopeComm;
    //public MedWandSession medWandSession;

    public ArrayList<ExamReadingRequest<String>> examReadingRequests;
    public ArrayList<ExamReadingRequest<String>> examReadingFailures;

    public boolean isSelectSensorDialogShowing = false;

    public MedWandViewModel() {
        this.medWandAPIController = new MedWandAPIController(this);
    }

    public void createMWLogInstance(ContentResolver contentResolver, File cacheDir, boolean isDebuggable) {
        String examId = "";
        if (examRoomCheckInResponseData != null && examRoomCheckInResponseData.getValue() != null)
            examId = examRoomCheckInResponseData.getValue().getExamId();
        this.mwLog = new MWLog(this, contentResolver, cacheDir, isDebuggable);
    }

    public MWLog getMWLogInstance() {
        return mwLog;
    }

    public void setShouldClearCacheValue(boolean shouldClearCacheValue){
        shouldClearCache.setValue(shouldClearCacheValue);
    }

    public MutableLiveData<Boolean> getShouldClearCache(){
        return shouldClearCache;
    }

    public void examRoomCheckIn() {
        ExamRoomCheckInResponse cachedResponse = UtilityManager.getExamRoomCheckInResponseCache();
        if (cachedResponse == null) {
            if (examRoomCheckInResponseData == null) {
                examRoomCheckInResponseData = new MutableLiveData<>();
            }

            medWandAPIController.fetchExamRoomCheckIn(UtilityManager.getMedWandApiURL(Constants.EXAM_CHECK_IN_URL));
        } else examRoomCheckInResponseData.setValue(cachedResponse);
    }

    public void examRoomPatientEntry() {
        ExamRoomPatientEntryResponse cachedResponse = UtilityManager.getExamRoomPatientEntryResponseCache();
        if (cachedResponse == null) {
            if (examRoomPatientEntryResponseData == null) {
                examRoomPatientEntryResponseData = new MutableLiveData<>();
            }

            medWandAPIController.fetchExamRoomPatientEntry(UtilityManager.getMedWandApiURL(Constants.EXAM_PATIENT_IN_URL));
        } else {
            examRoomPatientEntryResponseData.setValue(cachedResponse);
        }
//        medWandAPIController.fetchExamRoomPatientEntry(UtilityManager.getMedWandApiURL(UtilityManager.examType == ExamType.ON_SITE || UtilityManager.examType == ExamType.PCC_EXAM? Constants.EXAM_DOCTOR_IN_URL : Constants.EXAM_PATIENT_IN_URL));
    }

    public MutableLiveData<ExamRoomCheckInResponse> getExamRoomCheckInResponseData() {
        if (examRoomCheckInResponseData == null) {
            examRoomCheckInResponseData = new MutableLiveData<>();
        }
        return examRoomCheckInResponseData;
    }

    public MutableLiveData<ExamRoomPatientEntryResponse> getExamRoomPatientEntryResponseData() {
        if (examRoomPatientEntryResponseData == null) {
            examRoomPatientEntryResponseData = new MutableLiveData<>();
        }

        return examRoomPatientEntryResponseData;
    }

    public void saveExamResponsesToCache() {
        if (examRoomCheckInResponseData != null) UtilityManager.setExamRoomCheckInResponseCache(examRoomCheckInResponseData.getValue());
        if (examRoomPatientEntryResponseData != null) UtilityManager.setExamRoomPatientEntryResponseCache(examRoomPatientEntryResponseData.getValue());
        if (pccSelectedPatient != null) UtilityManager.setPccPatientResponseCache(pccSelectedPatient.getValue());
        if (offlineExamInfo != null) UtilityManager.setOfflineExamInfoCache(offlineExamInfo);
    }

    public MutableLiveData<Long> getExamStartTimeData() {
        if (examStartTimeData == null)
            examStartTimeData = new MutableLiveData<>();
        return examStartTimeData;
    }

    public void startTimerExam() {
        if (examStartTimeData == null)
            examStartTimeData = new MutableLiveData<>();

        examStartTimeData.setValue(0l);

        if (countDownTimer != null)
            countDownTimer.cancel();

        countDownTimer = new CountDownTimer(100000000, 1000) {
            @Override
            public void onTick(long l) {
                if (examStartTimeData != null)
                    examStartTimeData.setValue(l);
            }

            @Override
            public void onFinish() {

            }
        };
        countDownTimer.start();
    }

    public void stopTimerExam() {
        if (countDownTimer != null)
            countDownTimer.cancel();
    }

    public void notifyThatPatientEnteredTheExamRoom() {
        medWandAPIController.fetchExamRoomPatientEntered(UtilityManager.getMedWandApiURL(Constants.EXAM_PATIENT_ENTERED_URL));
    }

    public void saveRemoteExam(FragmentActivity activity, ExamRecordViewModel examRecordViewModel) {
        PatientRecord patientRecord = examRecordViewModel.getPatientRecord();

        BeginSaveExamRequest beginSaveExamRequest = new BeginSaveExamRequest();
        beginSaveExamRequest.setExamId(getExamRoomCheckInResponseData().getValue().getExamId());
        beginSaveExamRequest.setStartDateUtc(UtilityManager.formatDateTimeStampUTC(patientRecord.getDateStarted()));
        beginSaveExamRequest.setEndDateUtc(UtilityManager.formatDateTimeStampUTC(patientRecord.getDateEnded()));
        beginSaveExamRequest.setClientDeviceOs(Build.MANUFACTURER + " " + Build.MODEL + ", SDK " + Build.VERSION.SDK_INT);
        beginSaveExamRequest.setClientVersion(BuildConfig.VERSION_NAME);
        beginSaveExamRequest.setWebDeviceOs("");
        beginSaveExamRequest.setWebVersion("");

        if (remoteExamData != null) {
            if (remoteExamData.getWebAppDevice() != null)
                beginSaveExamRequest.setWebDeviceOs(remoteExamData.getWebAppDevice());
            if (remoteExamData.getWebAppVersion() != null)
                beginSaveExamRequest.setWebVersion(remoteExamData.getWebAppVersion());
            if (remoteExamData.getPatientNotes() != null)
                beginSaveExamRequest.setNotesForPatient(remoteExamData.getPatientNotes());
            if (remoteExamData.getDoctorNotes() != null)
                beginSaveExamRequest.setNotesForDoctor(remoteExamData.getDoctorNotes());
        }
        ExecutorService executorService = Executors.newSingleThreadExecutor();
        executorService.execute(() -> {
            medWandAPIController.beginSaveExam(UtilityManager.getMedWandApiURL(Constants.EXAM_SAVE_BEGIN_URL), beginSaveExamRequest, patientRecord);
        });
    }

    public String generateSyncJsonString(PatientRecord patientRecord) {
        ArrayList<ExamReadingRequest<String>> examReadingRequests = createExamReadingRequestArrayList(patientRecord);
        String patientNotes = remoteExamData != null ? remoteExamData.getPatientNotes() : "";
        String practitionerNotes = remoteExamData != null ? remoteExamData.getDoctorNotes() : "";
        SyncModel syncModel = new SyncModel(examReadingRequests, patientNotes, practitionerNotes, false);
        String jsonToSend = new Gson().toJson(syncModel);
        String commandToSendSync = "$sync!" + jsonToSend;
        return commandToSendSync;
    }

    public void handleExamReadingRequestQueue(PatientRecord patientRecord) {
        final long DELAY = 200;
        Handler handler = new Handler(Looper.getMainLooper());

        examReadingRequests = createExamReadingRequestArrayList(patientRecord);
        examReadingFailures = new ArrayList<>();
        for (ExamReadingRequest<String> examReadingRequest : examReadingRequests) {
            // Set Device Serial to Unknown if we do not have a value for it
            if (examReadingRequest.getDeviceSerial() == null || examReadingRequest.getDeviceSerial().isEmpty()) {
                examReadingRequest.setDeviceSerial("Unknown");
            }
            getMWLogInstance().verbose(UtilityManager.getCurrentMethodName(), UtilityManager.stringify(examReadingRequest),examReadingRequest.getSensor() + "-" + examReadingRequest.getSortOrder());
            handler.post(() -> updateSavingStatusMessage(examReadingRequest));
            if (!medWandAPIController.sendSynchronousExamReadingRequest(examReadingRequest)) {
                examReadingFailures.add(examReadingRequest);
            }
            SystemClock.sleep(DELAY);
        }

        if(examReadingFailures.isEmpty()) {
            if (commitSavingData()) {
                getMWLogInstance().logEndExam(UtilityManager.getCurrentMethodName());
                handler.post(() -> setShouldClearCacheValue(true));
                handler.post(() -> getSavedExamStatus().setValue(true));
                UtilityManager.clearExamRecoveryCache();
                return;
            }
        }
        for (ExamReadingRequest<String> examReadingFailure : examReadingFailures) {
            examReadingRequests.remove(examReadingFailure);
        }
        handler.post(() -> getSavedExamStatus().setValue(false));
    }

    public void exitAndDiscardFailed() {
        ExecutorService executorService = Executors.newSingleThreadExecutor();
        executorService.execute(this::commitSavingData);
    }

    private void updateSavingStatusMessage(ExamReadingRequest<String> examReadingRequest) {
        String sensor = examReadingRequest.getSensor();
        String sortOrder = Integer.toString(examReadingRequest.getSortOrder());
        String savingStatusMessage = UtilityManager.currentActivity.getString(R.string.uploading_reading_type, sensor, sortOrder);
        getSavingStatusMessage().setValue(savingStatusMessage);
    }

    private void updateStoringResultsStatusMessage() {
        new Handler(Looper.getMainLooper()).post(() -> {
            getSavingStatusMessage().setValue(UtilityManager.currentActivity.getString(R.string.storing_your_results));
        });
    }

    public ArrayList<ExamReadingRequest<String>> createExamReadingRequestArrayList(PatientRecord patientRecord) {
        final int SENSOR_SORT_ORDER = 1;
        ArrayList<ExamReadingRequest<String>> examReadingRequestArrayList = new ArrayList<>();
        // Temperature
        if (patientRecord.getMedWandReading().TempObject != null && !patientRecord.getMedWandReading().TempObject.isEmpty()) {
            DeviceInformation deviceInformation = patientRecord.TempDeviceInfo;
            String sensor = "Thermometer";
            String sensorMode = "Default";
            String sensorSettings = "unit:" + (UtilityManager.getMWSettings().isCurrentReadingThermometerScaleIsCelsius() ? "Celsius" : "Fahrenheit");
            String sensorData = patientRecord.getMedWandReading().TempObject.substring(0, patientRecord.getMedWandReading().TempObject.indexOf(";"));
            if (UtilityManager.getMWSettings().isCurrentReadingThermometerScaleIsCelsius()) {
                sensorData = String.format(Locale.US, "%.2f", UtilityManager.convertToCelsius(Double.parseDouble(sensorData)));
            }
            examReadingRequestArrayList.add(createExamReadingRequest(SENSOR_SORT_ORDER, deviceInformation, sensor, sensorMode, sensorSettings, sensorData));
        }

        // Spo2
        if (patientRecord.getMedWandReading().Spo2 != null && !patientRecord.getMedWandReading().Spo2.isEmpty()) {
            DeviceInformation deviceInformation = patientRecord.SPo2DeviceInfo;
            String sensor = "SpO2";
            String sensorMode = "Default";
            String sensorSettings = "";
            String sensorData = patientRecord.getMedWandReading().Spo2;

            examReadingRequestArrayList.add(createExamReadingRequest(SENSOR_SORT_ORDER, deviceInformation, sensor, sensorMode, sensorSettings, sensorData));
        }

        // Pulse Rate
        if (patientRecord.getMedWandReading().PulseRate != null && !patientRecord.getMedWandReading().PulseRate.isEmpty()) {
            DeviceInformation deviceInformation = patientRecord.SPo2DeviceInfo;
            String sensor = "PulseRate";
            String sensorMode = "Default";
            String sensorSettings = "";
            String sensorData = patientRecord.getMedWandReading().PulseRate;

            examReadingRequestArrayList.add(createExamReadingRequest(SENSOR_SORT_ORDER, deviceInformation, sensor, sensorMode, sensorSettings, sensorData));
        }

        // Stethoscope
        List<MWRecord<String>> stethoscopeRecords = patientRecord.getCopyOf(patientRecord.getStethoscopeRecords());
        if (stethoscopeRecords != null) {
            for (int i = 0; i < stethoscopeRecords.size(); i++) {
                MWRecord<String> mwRecord = stethoscopeRecords.get(i);
                int sortOrder = Integer.parseInt(stethoscopeRecords.get(i).getId());
                DeviceInformation deviceInformation = patientRecord.StethoscopeDeviceInfo;
                String sensor = "Stethoscope";
                String sensorMode = mwRecord.getMode();
                String sensorSettings = "";
                String audioPath = mwRecord.getData();
                // TODO investigate file conversion
                File outputFile = new File(audioPath.replace(".wav", ".mp3"));
                String sensorData = "";
                if (outputFile.exists()) {
                    sensorData = "data:audio/mp3;base64," + UtilityManager.encodeFileToBase64(outputFile);
                }
                String key = mwRecord.getId();

                ExamReadingRequest<String> examReadingRequest =
                        createExamReadingRequest(sortOrder, deviceInformation, sensor, sensorMode, sensorSettings, sensorData);
                examReadingRequest.setKey(key);
                examReadingRequestArrayList.add(examReadingRequest);
            }
        }

        // Otoscope
        List<MWRecord<String>> cameraPhotos = patientRecord.getCopyOf(patientRecord.getCameraPhotos());
        if (cameraPhotos != null) {
            for (int i = 0; i < cameraPhotos.size(); i++) {
                MWRecord<String> mwRecord = cameraPhotos.get(i);
                int sortOrder = Integer.parseInt(cameraPhotos.get(i).getId());
                DeviceInformation deviceInformation = patientRecord.CameraDeviceInfo;
                String sensor = "Otoscope";
                String sensorMode = mwRecord.getMode();
                String sensorSettings = "";
                String sensorData = "";
                File outputFile = new File(mwRecord.getData());
                if(outputFile.exists())
                    sensorData = "data:image/jpeg;base64," + UtilityManager.encodeFileToBase64(outputFile);
                String key = "#" + mwRecord.getId();

                ExamReadingRequest<String> examReadingRequest =
                        createExamReadingRequest(sortOrder, deviceInformation, sensor, sensorMode, sensorSettings, sensorData);
                examReadingRequest.setKey(key);
                examReadingRequestArrayList.add(examReadingRequest);
            }
        }

        // Blood Pressure
        if (patientRecord.getOtherVitals() != null && patientRecord.getOtherVitals().getBloodPressureSystolic()  != null) {
            DeviceInformation deviceInformation = patientRecord.BloodPressureDeviceInfo;
            String sensor = "BloodPressure";
            String sensorMode = "Default";
            String sensorSettings = "";
            String sensorData = patientRecord.getOtherVitals().getBloodPressureSystolic() + "/" + patientRecord.getOtherVitals().getBloodPressureDiastolic();

            examReadingRequestArrayList.add(createExamReadingRequest(SENSOR_SORT_ORDER, deviceInformation, sensor, sensorMode, sensorSettings, sensorData));
        }

        // Weight Scale
        if (patientRecord.getOtherVitals() != null && patientRecord.getOtherVitals().getWeight() != null) {
            DeviceInformation deviceInformation = patientRecord.WeightDeviceInfo;
            String sensor = "WeightScale";
            String sensorMode = "Default";
            String sensorSettings = "unit:" + (UtilityManager.getMWSettings().isCurrentReadingWeightScaleIsKilograms() ? "Kilograms" : "Pounds");
            String sensorData = patientRecord.getOtherVitals().getWeight() + "";

            examReadingRequestArrayList.add(createExamReadingRequest(SENSOR_SORT_ORDER, deviceInformation, sensor, sensorMode, sensorSettings, sensorData));
        }

        // Glucometer
        if (patientRecord.getOtherVitals() != null && patientRecord.getOtherVitals().getGlucoseLevel() != null) {
            DeviceInformation deviceInformation = patientRecord.GlucometerDeviceInfo;
            String sensor = "Glucometer";
            String sensorMode = "Default";
            String sensorSettings = "";
            String sensorData = patientRecord.getOtherVitals().getGlucoseLevel() + "";

            examReadingRequestArrayList.add(createExamReadingRequest(SENSOR_SORT_ORDER, deviceInformation, sensor, sensorMode, sensorSettings, sensorData));
        }

        // Spirometer PEF
        if (patientRecord.getOtherVitals() != null && patientRecord.getOtherVitals().getSpirometerPEF() != null) {
            DeviceInformation deviceInformation = patientRecord.SpirometerDeviceInfo;
            String sensor = "SpirometerPef";
            String sensorMode = "Default";
            String sensorSettings = "";
            String sensorData = patientRecord.getOtherVitals().getSpirometerPEF() + "";

            examReadingRequestArrayList.add(createExamReadingRequest(1, deviceInformation, sensor, sensorMode, sensorSettings, sensorData));
        }

        // Spirometer FEV1
        if (patientRecord.getOtherVitals() != null && patientRecord.getOtherVitals().getSpirometerFEV1() != null) {
            DeviceInformation deviceInformation = patientRecord.SpirometerDeviceInfo;
            String sensor = "SpirometerFev1";
            String sensorMode = "Default";
            String sensorSettings = "";
            String sensorData = patientRecord.getOtherVitals().getSpirometerFEV1() + "";

            examReadingRequestArrayList.add(createExamReadingRequest(2, deviceInformation, sensor, sensorMode, sensorSettings, sensorData));
        }

        // Spirometer FVC
        if (patientRecord.getOtherVitals() != null && patientRecord.getOtherVitals().getSpirometerFVC() != null) {
            DeviceInformation deviceInformation = patientRecord.SpirometerDeviceInfo;
            String sensor = "SpirometerFvc";
            String sensorMode = "Default";
            String sensorSettings = "";
            String sensorData = patientRecord.getOtherVitals().getSpirometerFVC() + "";

            examReadingRequestArrayList.add(createExamReadingRequest(3, deviceInformation, sensor, sensorMode, sensorSettings, sensorData));
        }

        // Respiratory
        if (patientRecord.getOtherVitals() != null && patientRecord.getOtherVitals().getRespiratoryRate() != null) {
            DeviceInformation deviceInformation = patientRecord.RespiratoryDeviceInfo;
            String sensor = "Respiratory";
            String sensorMode = "Default";
            String sensorSettings = "";
            String sensorData = patientRecord.getOtherVitals().getRespiratoryRate() + "";

            examReadingRequestArrayList.add(createExamReadingRequest(SENSOR_SORT_ORDER, deviceInformation, sensor, sensorMode, sensorSettings, sensorData));
        }

        // Pain Level
        if (patientRecord.getOtherVitals() != null && patientRecord.getOtherVitals().isStoredPainLevel()) {
            DeviceInformation deviceInformation = patientRecord.PainLevelDeviceInfo;
            String sensor = "PainLevel";
            String sensorMode = "Default";
            String sensorSettings = "unit:" + (patientRecord.getOtherVitals().isNumericalScale() ? "Numerical" : "PAINAD");
            String sensorData = patientRecord.getOtherVitals().isNumericalScale()
                    ? patientRecord.getOtherVitals().getNumericalValue() + ""
                    : ("{BodyLanguage:" + patientRecord.getOtherVitals().getBodyValue() +
                    ", Breathing:" + patientRecord.getOtherVitals().getBreathingValue() +
                    ", Consolability:" + patientRecord.getOtherVitals().getConsolabilityValue() +
                    ", FacialExpression:" + patientRecord.getOtherVitals().getFacialValue() +
                    ", NegativeVocalization:" + patientRecord.getOtherVitals().getVocalizationValue() + "}"
            );

            examReadingRequestArrayList.add(createExamReadingRequest(SENSOR_SORT_ORDER, deviceInformation, sensor, sensorMode, sensorSettings, sensorData));
        }

        // Qt Medical
        if (patientRecord.getQtMedicalRecord() != null) {
            MWRecord<QtMedicalData> mwRecord = patientRecord.getQtMedicalRecord();
            int sortOrder = Integer.parseInt(mwRecord.getId());
            DeviceInformation deviceInformation = patientRecord.QtMedicalDeviceInfo;
            String sensor = "QtMedicalEcg";
            String sensorMode = "Default";
            String sensorSettings = "";
            String sensorData = "data:image/jpeg;base64," + mwRecord.getData().base64;
            String key = "#" + sortOrder;

            ExamReadingRequest<String> examReadingRequest =
                    createExamReadingRequest(sortOrder, deviceInformation, sensor, sensorMode, sensorSettings, sensorData);
            examReadingRequest.setKey(key);
            examReadingRequestArrayList.add(examReadingRequest);
        }

        // Height
        if (patientRecord.getOtherVitals() != null && patientRecord.getOtherVitals().getHeight() != null) {
            DeviceInformation deviceInformation = patientRecord.HeightDeviceInfo;
            String sensor = "HeightScale";
            String sensorMode = "Default";
            String sensorSettings = "unit:" + examRoomPatientEntryResponseData.getValue().getHeightUnit();
            String sensorData = patientRecord.getOtherVitals().getHeight() + "";

            examReadingRequestArrayList.add(createExamReadingRequest(SENSOR_SORT_ORDER, deviceInformation, sensor, sensorMode, sensorSettings, sensorData));
        }

        // Waist Size
        if (patientRecord.getOtherVitals() != null && patientRecord.getOtherVitals().getWaistSize() != null) {
            DeviceInformation deviceInformation = patientRecord.WaistSizeDeviceInfo;
            String sensor = "WaistSize";
            String sensorMode = "Default";
            String sensorSettings = "unit:" + examRoomPatientEntryResponseData.getValue().getWaistUnit();
            String sensorData = patientRecord.getOtherVitals().getWaistSize() + "";
            examReadingRequestArrayList.add(createExamReadingRequest(SENSOR_SORT_ORDER, deviceInformation, sensor, sensorMode, sensorSettings, sensorData));
        }

        // Cholesterol LDL
        if (patientRecord.getOtherVitals() != null && patientRecord.getOtherVitals().getCholesterolLdl() != null) {
            DeviceInformation deviceInformation = patientRecord.CholesterolDeviceInfo;
            String sensor = "CholesterolLdl";
            String sensorMode = "Default";
            String sensorSettings = "";
            String sensorData = patientRecord.getOtherVitals().getCholesterolLdl() + "";

            examReadingRequestArrayList.add(createExamReadingRequest(1, deviceInformation, sensor, sensorMode, sensorSettings, sensorData));
        }

        // Cholesterol HDL
        if (patientRecord.getOtherVitals() != null && patientRecord.getOtherVitals().getCholesterolHdl() != null) {
            DeviceInformation deviceInformation = patientRecord.CholesterolDeviceInfo;
            String sensor = "CholesterolHdl";
            String sensorMode = "Default";
            String sensorSettings = "";
            String sensorData = patientRecord.getOtherVitals().getCholesterolHdl() + "";

            examReadingRequestArrayList.add(createExamReadingRequest(2, deviceInformation, sensor, sensorMode, sensorSettings, sensorData));
        }

        // Cholesterol Total
        if (patientRecord.getOtherVitals() != null && patientRecord.getOtherVitals().getCholesterolTotal() != null) {
            DeviceInformation deviceInformation = patientRecord.CholesterolDeviceInfo;
            String sensor = "CholesterolTotal";
            String sensorMode = "Default";
            String sensorSettings = "";
            String sensorData = patientRecord.getOtherVitals().getCholesterolTotal() + "";

            examReadingRequestArrayList.add(createExamReadingRequest(3, deviceInformation, sensor, sensorMode, sensorSettings, sensorData));
        }

        // Glucose Tolerance Test Initial
        if (patientRecord.getOtherVitals() != null && patientRecord.getOtherVitals().getGttInitial() != null) {
            DeviceInformation deviceInformation = patientRecord.GlucoseToleranceTestDeviceInfo;
            String sensor = "GTTInitial";
            String sensorMode = "Default";
            String sensorSettings = "";
            String sensorData = patientRecord.getOtherVitals().getGttInitial() + "";
            examReadingRequestArrayList.add(createExamReadingRequest(1, deviceInformation, sensor, sensorMode, sensorSettings, sensorData));
        }

        // Glucose Tolerance Test 1 Hr
        if (patientRecord.getOtherVitals() != null && patientRecord.getOtherVitals().getGtt1Hour() != null) {
            DeviceInformation deviceInformation = patientRecord.GlucoseToleranceTestDeviceInfo;
            String sensor = "GTT1Hour";
            String sensorMode = "Default";
            String sensorSettings = "";
            String sensorData = patientRecord.getOtherVitals().getGtt1Hour() + "";
            examReadingRequestArrayList.add(createExamReadingRequest(2, deviceInformation, sensor, sensorMode, sensorSettings, sensorData));
        }

        // Glucose Tolerance Test 2 Hr
        if (patientRecord.getOtherVitals() != null && patientRecord.getOtherVitals().getGtt2Hour() != null) {
            DeviceInformation deviceInformation = patientRecord.GlucoseToleranceTestDeviceInfo;
            String sensor = "GTT2Hour";
            String sensorMode = "Default";
            String sensorSettings = "";
            String sensorData = patientRecord.getOtherVitals().getGtt2Hour() + "";
            examReadingRequestArrayList.add(createExamReadingRequest(3, deviceInformation, sensor, sensorMode, sensorSettings, sensorData));
        }

        // Glucose Tolerance Test 3 Hr
        if (patientRecord.getOtherVitals() != null && patientRecord.getOtherVitals().getGtt3Hour() != null) {
            DeviceInformation deviceInformation = patientRecord.GlucoseToleranceTestDeviceInfo;
            String sensor = "GTT3Hour";
            String sensorMode = "Default";
            String sensorSettings = "";
            String sensorData = patientRecord.getOtherVitals().getGtt3Hour() + "";
            examReadingRequestArrayList.add(createExamReadingRequest(4, deviceInformation, sensor, sensorMode, sensorSettings, sensorData));
        }

        // Lab Notes
        if (patientRecord.getOtherVitals() != null && patientRecord.getOtherVitals().getLabNotes() != null && !patientRecord.getOtherVitals().getLabNotes().isEmpty()) {
            DeviceInformation deviceInformation = patientRecord.LabNotesDeviceInfo;
            String sensor = "LabNotes";
            String sensorMode = "Default";
            String sensorSettings = "";
            String sensorData = patientRecord.getOtherVitals().getLabNotes();

            examReadingRequestArrayList.add(createExamReadingRequest(SENSOR_SORT_ORDER, deviceInformation, sensor, sensorMode, sensorSettings, sensorData));
        }

        return examReadingRequestArrayList;
    }

    private ExamReadingRequest<String> createExamReadingRequest(int sortOrder, DeviceInformation deviceInformation, String sensor, String sensorMode, String sensorSettings, String sensorData) {
        String examId = "";
        if (UtilityManager.examType != ExamType.OFFLINE) examId = getExamRoomCheckInResponseData().getValue().getExamId();
        else examId = null;
        return new ExamReadingRequest<>(
                examId,
                sortOrder,
                deviceInformation.getDeviceName(),
                deviceInformation.getDeviceModel(),
                deviceInformation.getDeviceSerialNumber(),
                deviceInformation.getDeviceFirmware(),
                sensor,
                deviceInformation.getDeviceSensorId(),
                sensorMode,
                sensorSettings,
                sensorData
        );
    }

    public void failedSavingExam(String errorMessage) {
        getSavingStatusMessage().setValue(errorMessage);

//        if(UtilityManager.medWandEnvironment == MedWandEnvironment.PRODUCTION)
        getSavedExamStatus().setValue(false);
    }

    public void saveMediaData(Controller medWandCommV2, PatientRecord patientRecord, int mediaPos) {
        if (patientRecord == null)
            failedSavingExam("Patient Record is NULL when trying to saveMediaData ");

        SaveMediaRequest saveMediaRequest = new SaveMediaRequest();
        saveMediaRequest.setExamId(getExamRoomCheckInResponseData().getValue().getExamId());
        saveMediaRequest.setSettings("<id:test>");

        int tempPos = mediaPos;
        List<MWRecord<String>> cameraPhotos = patientRecord.getCameraPhotos();
        if (tempPos < cameraPhotos.size()) {
            saveMediaRequest.setType(1);
            saveMediaRequest.setSortOrder(tempPos);
            saveMediaRequest = getMediaOtoscopeRequest(cameraPhotos.get(tempPos), saveMediaRequest);
        } else {
            tempPos = tempPos - cameraPhotos.size();
            List<MWRecord<String>> stethoscopeRecords = patientRecord.getStethoscopeRecords();
            if (tempPos < stethoscopeRecords.size()) {
                saveMediaRequest.setType(2);
                saveMediaRequest.setSortOrder(tempPos);
                saveMediaRequest = getMediaStethoscopeRequest(stethoscopeRecords.get(tempPos), saveMediaRequest);
            } else {
                //WE are done request execute commit
                commitSavingData();
                return;
            }
        }

        medWandAPIController.requestSaveMediaData(UtilityManager.getMedWandApiURL(Constants.EXAM_SAVE_MEDIA_URL), saveMediaRequest, medWandCommV2, patientRecord, mediaPos);
    }

    public boolean commitSavingData() {
        updateStoringResultsStatusMessage();
        CommitDataRequest commitDataRequest = new CommitDataRequest();
        commitDataRequest.setExamId(getExamRoomCheckInResponseData().getValue().getExamId());
        commitDataRequest.setTokenId(getPccSessionToken().getValue());
        return medWandAPIController.requestCommitData(UtilityManager.getMedWandApiURL(Constants.EXAM_COMMIT_DATA_URL), commitDataRequest);
    }

    private SaveMediaRequest getMediaStethoscopeRequest(MWRecord<String> mwRecord, SaveMediaRequest saveMediaRequest) {
        String audioPath = mwRecord.getData();
        String mode = mwRecord.getMode();

        saveMediaRequest.setData("data:audio/wav;base64," + UtilityManager.encodeFileToBase64(new File(audioPath)));
        saveMediaRequest.setMode(mode);
        return saveMediaRequest;
    }

    public SaveMediaRequest getMediaOtoscopeRequest(MWRecord<String> mwRecord, SaveMediaRequest saveMediaRequest) {

        saveMediaRequest.setData("data:image/png;base64," + UtilityManager.encodeFileToBase64(new File(mwRecord.getData())));
        saveMediaRequest.setMode(mwRecord.getMode());

        return saveMediaRequest;
    }

    public MutableLiveData<Boolean> getSavedExamStatus() {
        if (savedExamStatus == null) savedExamStatus = new MutableLiveData<>();
        return savedExamStatus;
    }

    public void setRemoteExamData(RemoteExamData remoteExamData) {
        this.remoteExamData = remoteExamData;
    }

    public RemoteExamData getRemoteExamData() {
        if (remoteExamData == null)
            remoteExamData = new RemoteExamData();
        return remoteExamData;
    }

    public MutableLiveData<String> getSavingStatusMessage() {
        if (savingStatusMessage == null)
            savingStatusMessage = new MutableLiveData<>();
        return savingStatusMessage;
    }

    public String decriptSessionInfoForPCC(String session) {
        return medWandAPIController.fetchDecryptionValue(session);
    }

    public void requestPCCFacilities() {
        medWandAPIController.fetchPCCFacilities();
    }

    public void requestPCCPatients(String facilityId) {
        medWandAPIController.fetchPCCPatients(facilityId);
    }

    public void requestCreatePCCAppointment() {
        medWandAPIController.fetchCreationPCCAppointment();
    }

    public void requestPCCInviteCode() {
        medWandAPIController.fetchPCCInviteCode(getExamRoomCheckInResponseData().getValue().getExamId());
    }

    public void requestMedWandInviteCode() {
        medWandAPIController.fetchMedWandInviteCode(getExamRoomCheckInResponseData().getValue().getExamId());
    }

    public void cancelInviteCode(String joinCode) {
        medWandAPIController.cancelInviteCode(joinCode);
    }

    public void requestPCCJoinReady() {
        medWandAPIController.fetchPCCJoinReady(getRemoteExamInviteCode().getValue());
    }

    public void requestMedWandJoinReady() {
        medWandAPIController.fetchMedWandJoinReady(getRemoteExamInviteCode().getValue());
    }

    public void logoutPCC() {
        medWandAPIController.logoutPCC();
    }

    public MutableLiveData<String> getPccSessionToken() {
        if (pccSessionToken == null)
            pccSessionToken = new MutableLiveData<>();
        return pccSessionToken;
    }

    public MutableLiveData<List<PccFacilityResponse>> getPccFacilityList() {
        if (pccFacilityList == null)
            pccFacilityList = new MutableLiveData<>();
        return pccFacilityList;
    }

    public MutableLiveData<List<PccPatientResponse>> getPccPatientList() {
        if (pccPatientList == null)
            pccPatientList = new MutableLiveData<>();
        return pccPatientList;
    }

    public MutableLiveData<String> getPccCustomerId() {
        if (pccCustomerId == null)
            pccCustomerId = new MutableLiveData<>();
        return pccCustomerId;
    }

    public MutableLiveData<PccPatientResponse> getPccSelectedPatient() {
        if (pccSelectedPatient == null)
            pccSelectedPatient = new MutableLiveData<>();
        return pccSelectedPatient;
    }

    public MutableLiveData<String> getPccExamToken() {
        if (pccExamToken == null)
            pccExamToken = new MutableLiveData<>();
        return pccExamToken;
    }

    public MutableLiveData<String> getRemoteExamInviteCode() {
        if (remoteExamInviteCode == null)
            remoteExamInviteCode = new MutableLiveData<>();
        return remoteExamInviteCode;
    }

    public boolean isRemoteExamInviteCodeNull() {
        return remoteExamInviteCode == null;
    }

    public MutableLiveData<Boolean> getRemoteExamJoinReady() {
        if (remoteExamJoinReady == null) {
            remoteExamJoinReady = new MutableLiveData<>();
            remoteExamJoinReady.setValue(false);
        }

        return remoteExamJoinReady;
    }

    public void cleanAllData() {

        pccExamToken = null;
        pccSelectedPatient = null;

        pccCustomerId = null;

        pccPatientList = null;

        pccFacilityList = null;

        pccSessionToken = null;

        remoteExamData = null;
        savingStatusMessage = null;

        savedExamStatus = null;

        countDownTimer = null;

        examStartTimeData = null;

        examRoomPatientEntryResponseData = null;

        examRoomCheckInResponseData = null;

        /*
        private MedWandAPIController medWandAPIController;
         */
    }

    public void cleanNonPccData() {
        remoteExamData = null;
        savingStatusMessage = null;

        savedExamStatus = null;

        countDownTimer = null;

        examStartTimeData = null;

        examRoomPatientEntryResponseData = null;

        examRoomCheckInResponseData = null;
    }

    public void requestCheckFirmware(String firmwareVersion, String generation) {
        medWandAPIController.fetchFirmwareCheck(firmwareVersion, generation);
    }

    public void requestDownloadFirmware(String firmwareVersion, String generation) {
        medWandAPIController.fetchDownloadFirmware(firmwareVersion, generation);
    }

    public MutableLiveData<FirmwareCheckResponse> getFirmwareCheckResponse() {
        if (this.firmwareCheckResponse == null)
            this.firmwareCheckResponse = new MutableLiveData<>();
        return firmwareCheckResponse;
    }

    public void setFirmwareCheckResponse(FirmwareCheckResponse response) {
        if (this.firmwareCheckResponse == null)
            this.firmwareCheckResponse = new MutableLiveData<>();
        this.firmwareCheckResponse.setValue(response);
    }

//    public boolean shouldShowClientUpdateDialog() {
//        return medWandAPIController.checkCurrentClientVersion();
//    }

    public MutableLiveData<String> getFirmwareFilePath() {
        if (this.firmwareFilePath == null)
            this.firmwareFilePath = new MutableLiveData<>();
        return firmwareFilePath;
    }

    public void completeFirmwareUpdate(String firmwareVersion, String generation, String uid) {
        medWandAPIController.completeFirmwareUpdate(firmwareVersion, generation, uid);
    }

    public void resetFirmwareCheckData() {
        this.firmwareCheckResponse = new MutableLiveData<>();
        this.firmwareFilePath = new MutableLiveData<>();
    }

    public void commitSingleLogEntryCommand(CreateSingleLogEntryCommand createSingleLogEntryCommand) {
        medWandAPIController.commitSingleLogEntryCommand(createSingleLogEntryCommand);
    }

    public void commitMultipleLogEntryCommand(List<CreateSingleLogEntryCommand> createSingleLogEntryCommands) {
        medWandAPIController.commitMultipleLogEntryCommand(createSingleLogEntryCommands);
    }

    public ArrayList<ExamReadingRequest<String>> getOfflineModeExamReadingRequestArrayList(PatientRecord patientRecord, Context context) {
        final int SENSOR_SORT_ORDER = 1;
        ArrayList<ExamReadingRequest<String>> examReadingRequestArrayList = new ArrayList<>();
        // Temperature
        if (patientRecord.getMedWandReading().TempObject != null && !patientRecord.getMedWandReading().TempObject.isEmpty()) {
            DeviceInformation deviceInformation = patientRecord.TempDeviceInfo;
            String sensor = "Thermometer";
            String sensorMode = "Default";
            String sensorSettings = "unit:" + (UtilityManager.getMWSettings().isThermometerScaleIsCelsius() ? "Celsius" : "Fahrenheit");
            String sensorData = patientRecord.getMedWandReading().TempObject.substring(0, patientRecord.getMedWandReading().TempObject.indexOf(";"));
            if (UtilityManager.getMWSettings().isThermometerScaleIsCelsius()) {
                sensorData = String.format(Locale.US, "%.2f", UtilityManager.convertToCelsius(Double.parseDouble(sensorData)));
            }
            examReadingRequestArrayList.add(createExamReadingRequest(SENSOR_SORT_ORDER, deviceInformation, sensor, sensorMode, sensorSettings, sensorData));
        }

        // Spo2
        if (patientRecord.getMedWandReading().Spo2 != null && !patientRecord.getMedWandReading().Spo2.isEmpty()) {
            DeviceInformation deviceInformation = patientRecord.SPo2DeviceInfo;
            String sensor = "SpO2";
            String sensorMode = "Default";
            String sensorSettings = "";
            String sensorData = patientRecord.getMedWandReading().Spo2;

            examReadingRequestArrayList.add(createExamReadingRequest(SENSOR_SORT_ORDER, deviceInformation, sensor, sensorMode, sensorSettings, sensorData));
        }

        // Pulse Rate
        if (patientRecord.getMedWandReading().PulseRate != null && !patientRecord.getMedWandReading().PulseRate.isEmpty()) {
            DeviceInformation deviceInformation = patientRecord.SPo2DeviceInfo;
            String sensor = "PulseRate";
            String sensorMode = "Default";
            String sensorSettings = "";
            String sensorData = patientRecord.getMedWandReading().PulseRate;

            examReadingRequestArrayList.add(createExamReadingRequest(SENSOR_SORT_ORDER, deviceInformation, sensor, sensorMode, sensorSettings, sensorData));
        }

        // Stethoscope
        List<MWRecord<String>> stethoscopeRecords = patientRecord.getCopyOf(patientRecord.getStethoscopeRecords());
        if (stethoscopeRecords != null) {
            for (int i = 0; i < stethoscopeRecords.size(); i++) {
                MWRecord<String> mwRecord = stethoscopeRecords.get(i);
                int sortOrder = Integer.parseInt(stethoscopeRecords.get(i).getId());
                DeviceInformation deviceInformation = patientRecord.StethoscopeDeviceInfo;
                String sensor = "Stethoscope";
                String sensorMode = mwRecord.getMode();
                String sensorSettings = "";
                String audioPath = mwRecord.getData();
                // TODO investigate file conversion
                File outputFile = new File(audioPath.replace(".wav", ".mp3"));
                String sensorData = "";
                if (outputFile.exists()) {
                    sensorData = "data:audio/mp3;base64," + UtilityManager.encodeFileToBase64(outputFile);
                }

                ExamReadingRequest<String> examReadingRequest =
                        createExamReadingRequest(sortOrder, deviceInformation, sensor, sensorMode, sensorSettings, sensorData);
                examReadingRequestArrayList.add(examReadingRequest);
            }
        }

        // Otoscope
        List<MWRecord<String>> cameraPhotos = patientRecord.getCopyOf(patientRecord.getCameraPhotos());
        if (cameraPhotos != null) {
            for (int i = 0; i < cameraPhotos.size(); i++) {
                MWRecord<String> mwRecord = cameraPhotos.get(i);
                int sortOrder = Integer.parseInt(cameraPhotos.get(i).getId());
                DeviceInformation deviceInformation = patientRecord.CameraDeviceInfo;
                String sensor = "Otoscope";
                String sensorMode = mwRecord.getMode();
                String sensorSettings = "";
                String sensorData = "";
                File outputFile = new File(mwRecord.getData());
                if(outputFile.exists())
                    sensorData = "data:image/jpeg;base64," + UtilityManager.encodeFileToBase64(outputFile);

                ExamReadingRequest<String> examReadingRequest =
                        createExamReadingRequest(sortOrder, deviceInformation, sensor, sensorMode, sensorSettings, sensorData);
                examReadingRequestArrayList.add(examReadingRequest);
            }
        }

        // Blood Pressure
        if (patientRecord.getOtherVitals() != null && patientRecord.getOtherVitals().getBloodPressureSystolic() != null) {
            DeviceInformation deviceInformation = patientRecord.BloodPressureDeviceInfo;
            String sensor = "BloodPressure";
            String sensorMode = "Default";
            String sensorSettings = "";
            String sensorData = patientRecord.getOtherVitals().getBloodPressureSystolic() + "/" + patientRecord.getOtherVitals().getBloodPressureDiastolic();

            examReadingRequestArrayList.add(createExamReadingRequest(SENSOR_SORT_ORDER, deviceInformation, sensor, sensorMode, sensorSettings, sensorData));
        }

        // Weight Scale
        if (patientRecord.getOtherVitals() != null && patientRecord.getOtherVitals().getWeight() != null) {
            DeviceInformation deviceInformation = patientRecord.WeightDeviceInfo;
            String sensor = "WeightScale";
            String sensorMode = "Default";
            String sensorSettings = "unit:" + (UtilityManager.getMWSettings().isWeightScaleUnitKg() ? "Kilograms" : "Pounds");
            String sensorData = patientRecord.getOtherVitals().getWeight() + "";

            examReadingRequestArrayList.add(createExamReadingRequest(SENSOR_SORT_ORDER, deviceInformation, sensor, sensorMode, sensorSettings, sensorData));
        }

        // Glucometer
        if (patientRecord.getOtherVitals() != null && patientRecord.getOtherVitals().getGlucoseLevel() != null) {
            DeviceInformation deviceInformation = patientRecord.GlucometerDeviceInfo;
            String sensor = "Glucometer";
            String sensorMode = "Default";
            String sensorSettings = "";
            String sensorData = patientRecord.getOtherVitals().getGlucoseLevel() + "";

            examReadingRequestArrayList.add(createExamReadingRequest(SENSOR_SORT_ORDER, deviceInformation, sensor, sensorMode, sensorSettings, sensorData));
        }

        // Spirometer PEF
        if (patientRecord.getOtherVitals() != null && patientRecord.getOtherVitals().getSpirometerPEF() != null) {
            DeviceInformation deviceInformation = patientRecord.SpirometerDeviceInfo;
            String sensor = "SpirometerPef";
            String sensorMode = "Default";
            String sensorSettings = "";
            String sensorData = patientRecord.getOtherVitals().getSpirometerPEF() + "";

            examReadingRequestArrayList.add(createExamReadingRequest(1, deviceInformation, sensor, sensorMode, sensorSettings, sensorData));
        }

        // Spirometer FEV1
        if (patientRecord.getOtherVitals() != null && patientRecord.getOtherVitals().getSpirometerFEV1() != null) {
            DeviceInformation deviceInformation = patientRecord.SpirometerDeviceInfo;
            String sensor = "SpirometerFev1";
            String sensorMode = "Default";
            String sensorSettings = "";
            String sensorData = patientRecord.getOtherVitals().getSpirometerFEV1() + "";

            examReadingRequestArrayList.add(createExamReadingRequest(2, deviceInformation, sensor, sensorMode, sensorSettings, sensorData));
        }

        // Spirometer FVC
        if (patientRecord.getOtherVitals() != null && patientRecord.getOtherVitals().getSpirometerFVC() != null) {
            DeviceInformation deviceInformation = patientRecord.SpirometerDeviceInfo;
            String sensor = "SpirometerFvc";
            String sensorMode = "Default";
            String sensorSettings = "";
            String sensorData = patientRecord.getOtherVitals().getSpirometerFVC() + "";

            examReadingRequestArrayList.add(createExamReadingRequest(3, deviceInformation, sensor, sensorMode, sensorSettings, sensorData));
        }

        // Respiratory
        if (patientRecord.getOtherVitals() != null && patientRecord.getOtherVitals().getRespiratoryRate() != null) {
            DeviceInformation deviceInformation = patientRecord.RespiratoryDeviceInfo;
            String sensor = "Respiratory";
            String sensorMode = "Default";
            String sensorSettings = "";
            String sensorData = patientRecord.getOtherVitals().getRespiratoryRate() + "";

            examReadingRequestArrayList.add(createExamReadingRequest(SENSOR_SORT_ORDER, deviceInformation, sensor, sensorMode, sensorSettings, sensorData));
        }

        // Pain Level
        if (patientRecord.getOtherVitals() != null && patientRecord.getOtherVitals().isStoredPainLevel()) {
            DeviceInformation deviceInformation = patientRecord.PainLevelDeviceInfo;
            String sensor = "PainLevel";
            String sensorMode = "Default";
            String sensorSettings = "unit:" + (patientRecord.getOtherVitals().isNumericalScale() ? "Numerical" : "PAINAD");
            String sensorData = patientRecord.getOtherVitals().isNumericalScale()
                    ? patientRecord.getOtherVitals().getNumericalValue() + ""
                    : ("{BodyLanguage:" + patientRecord.getOtherVitals().getBodyValue() +
                    ", Breathing:" + patientRecord.getOtherVitals().getBreathingValue() +
                    ", Consolability:" + patientRecord.getOtherVitals().getConsolabilityValue() +
                    ", FacialExpression:" + patientRecord.getOtherVitals().getFacialValue() +
                    ", NegativeVocalization:" + patientRecord.getOtherVitals().getVocalizationValue() + "}"
            );

            examReadingRequestArrayList.add(createExamReadingRequest(SENSOR_SORT_ORDER, deviceInformation, sensor, sensorMode, sensorSettings, sensorData));
        }

        // Height
        if (patientRecord.getOtherVitals() != null && patientRecord.getOtherVitals().getHeight() != null) {
            DeviceInformation deviceInformation = patientRecord.HeightDeviceInfo;
            String sensor = "HeightScale";
            String sensorMode = "Default";
            String unit = UtilityManager.getMWSettings().isHeightScaleIsCentimeter() ? "Centimeters" : "Inches";
            String sensorSettings = "unit:" + unit;
            String sensorData = patientRecord.getOtherVitals().getHeight() + "";

            examReadingRequestArrayList.add(createExamReadingRequest(SENSOR_SORT_ORDER, deviceInformation, sensor, sensorMode, sensorSettings, sensorData));
        }

        // Waist Size
        if (patientRecord.getOtherVitals() != null && patientRecord.getOtherVitals().getWaistSize() != null) {
            DeviceInformation deviceInformation = patientRecord.WaistSizeDeviceInfo;
            String sensor = "WaistSize";
            String sensorMode = "Default";
            String unit = UtilityManager.getMWSettings().isWaistUnitCentimeters() ? "Centimeters" : "Inches";
            String sensorSettings = "unit:" + unit;
            String sensorData = patientRecord.getOtherVitals().getWaistSize() + "";
            examReadingRequestArrayList.add(createExamReadingRequest(SENSOR_SORT_ORDER, deviceInformation, sensor, sensorMode, sensorSettings, sensorData));
        }

        // Cholesterol LDL
        if (patientRecord.getOtherVitals() != null && patientRecord.getOtherVitals().getCholesterolLdl() != null) {
            DeviceInformation deviceInformation = patientRecord.CholesterolDeviceInfo;
            String sensor = "CholesterolLdl";
            String sensorMode = "Default";
            String sensorSettings = "";
            String sensorData = patientRecord.getOtherVitals().getCholesterolLdl() + "";

            examReadingRequestArrayList.add(createExamReadingRequest(1, deviceInformation, sensor, sensorMode, sensorSettings, sensorData));
        }

        // Cholesterol HDL
        if (patientRecord.getOtherVitals() != null && patientRecord.getOtherVitals().getCholesterolHdl() != null) {
            DeviceInformation deviceInformation = patientRecord.CholesterolDeviceInfo;
            String sensor = "CholesterolHdl";
            String sensorMode = "Default";
            String sensorSettings = "";
            String sensorData = patientRecord.getOtherVitals().getCholesterolHdl() + "";

            examReadingRequestArrayList.add(createExamReadingRequest(2, deviceInformation, sensor, sensorMode, sensorSettings, sensorData));
        }

        // Cholesterol Total
        if (patientRecord.getOtherVitals() != null && patientRecord.getOtherVitals().getCholesterolTotal() != null) {
            DeviceInformation deviceInformation = patientRecord.CholesterolDeviceInfo;
            String sensor = "CholesterolTotal";
            String sensorMode = "Default";
            String sensorSettings = "";
            String sensorData = patientRecord.getOtherVitals().getCholesterolTotal() + "";

            examReadingRequestArrayList.add(createExamReadingRequest(3, deviceInformation, sensor, sensorMode, sensorSettings, sensorData));
        }

        // Glucose Tolerance Test Initial
        if (patientRecord.getOtherVitals() != null && patientRecord.getOtherVitals().getGttInitial() != null) {
            DeviceInformation deviceInformation = patientRecord.GlucoseToleranceTestDeviceInfo;
            String sensor = "GTTInitial";
            String sensorMode = "Default";
            String sensorSettings = "";
            String sensorData = patientRecord.getOtherVitals().getGttInitial() + "";
            examReadingRequestArrayList.add(createExamReadingRequest(1, deviceInformation, sensor, sensorMode, sensorSettings, sensorData));
        }

        // Glucose Tolerance Test 1 Hr
        if (patientRecord.getOtherVitals() != null && patientRecord.getOtherVitals().getGtt1Hour() != null) {
            DeviceInformation deviceInformation = patientRecord.GlucoseToleranceTestDeviceInfo;
            String sensor = "GTT1Hour";
            String sensorMode = "Default";
            String sensorSettings = "";
            String sensorData = patientRecord.getOtherVitals().getGtt1Hour() + "";
            examReadingRequestArrayList.add(createExamReadingRequest(2, deviceInformation, sensor, sensorMode, sensorSettings, sensorData));
        }

        // Glucose Tolerance Test 2 Hr
        if (patientRecord.getOtherVitals() != null && patientRecord.getOtherVitals().getGtt2Hour() != null) {
            DeviceInformation deviceInformation = patientRecord.GlucoseToleranceTestDeviceInfo;
            String sensor = "GTT2Hour";
            String sensorMode = "Default";
            String sensorSettings = "";
            String sensorData = patientRecord.getOtherVitals().getGtt2Hour() + "";
            examReadingRequestArrayList.add(createExamReadingRequest(3, deviceInformation, sensor, sensorMode, sensorSettings, sensorData));
        }

        // Glucose Tolerance Test 3 Hr
        if (patientRecord.getOtherVitals() != null && patientRecord.getOtherVitals().getGtt3Hour() != null) {
            DeviceInformation deviceInformation = patientRecord.GlucoseToleranceTestDeviceInfo;
            String sensor = "GTT3Hour";
            String sensorMode = "Default";
            String sensorSettings = "";
            String sensorData = patientRecord.getOtherVitals().getGtt3Hour() + "";
            examReadingRequestArrayList.add(createExamReadingRequest(4, deviceInformation, sensor, sensorMode, sensorSettings, sensorData));
        }

        // Lab Notes
        if (patientRecord.getOtherVitals() != null && patientRecord.getOtherVitals().getLabNotes() != null && !patientRecord.getOtherVitals().getLabNotes().isEmpty()) {
            DeviceInformation deviceInformation = patientRecord.LabNotesDeviceInfo;
            String sensor = "LabNotes";
            String sensorMode = "Default";
            String sensorSettings = "";
            String sensorData = patientRecord.getOtherVitals().getLabNotes();

            examReadingRequestArrayList.add(createExamReadingRequest(SENSOR_SORT_ORDER, deviceInformation, sensor, sensorMode, sensorSettings, sensorData));
        }

        for (ExamReadingRequest<String> examReadingRequest : examReadingRequestArrayList) {
            // Set Device Serial to Unknown if we do not have a value for it
            if (examReadingRequest.getDeviceSerial() == null || examReadingRequest.getDeviceSerial().isEmpty()) {
                examReadingRequest.setDeviceSerial("Unknown");
            }
        }

        return examReadingRequestArrayList;
    }
}
