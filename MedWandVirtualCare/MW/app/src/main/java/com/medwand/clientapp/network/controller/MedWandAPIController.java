package com.medwand.clientapp.network.controller;

import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;

import com.medwand.clientapp.BuildConfig;
import com.medwand.clientapp.MedWandApplication;
import com.medwand.clientapp.data.MedWandViewModel;
import com.medwand.clientapp.model.request.BeginSaveExamRequest;
import com.medwand.clientapp.model.request.CancelExamInvitationCommand;
import com.medwand.clientapp.model.request.CommitDataRequest;
import com.medwand.clientapp.model.request.CreateMultipleLogEntryCommand;
import com.medwand.clientapp.model.request.CurrentClientRequest;
import com.medwand.clientapp.model.request.ExamReadingRequest;
import com.medwand.clientapp.model.response.CurrentClientResponse;
import com.medwand.clientapp.model.response.ExamRoomCheckInResponse;
import com.medwand.clientapp.model.response.ExamRoomPatientEntryResponse;
import com.medwand.clientapp.model.ExamType;
import com.medwand.clientapp.model.response.FirmwareCheckResponse;
import com.medwand.clientapp.model.response.FirmwareDownloadResponse;
import com.medwand.clientapp.model.request.CreateSingleLogEntryCommand;
import com.medwand.clientapp.model.response.MedWandApiResponse;
import com.medwand.clientapp.model.request.MedWandDecryptRequest;
import com.medwand.clientapp.model.PatientRecord;
import com.medwand.clientapp.model.request.RequestFirmwareCheck;
import com.medwand.clientapp.model.pcc.PCCCreateAppointmentRequest;
import com.medwand.clientapp.model.pcc.PCCInviteResponse;
import com.medwand.clientapp.model.pcc.PccCreateAppointmentResult;
import com.medwand.clientapp.model.pcc.PccFacilityResponse;
import com.medwand.clientapp.model.request.RequestPCCData;
import com.medwand.clientapp.model.request.SaveMediaRequest;
import com.medwand.clientapp.model.pcc.PccPatientResponse;
import com.medwand.clientapp.model.pcc.RequestPCCInvite;
import com.medwand.clientapp.network.IMedWandAPI;
import com.medwand.clientapp.utility.Constants;
import com.medwand.clientapp.utility.UtilityManager;

import java.io.IOException;
import java.io.InputStream;
import java.time.Clock;
import java.util.Comparator;
import java.util.List;

import javax.inject.Inject;
import javax.inject.Named;
import javax.net.ssl.SSLHandshakeException;

import mw.medwandcomm.Controller;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Created by Yadrian Serrano Garcia on 5/4/20
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class MedWandAPIController {

    @Inject
    @Named("medWandAPIPrivate")
    IMedWandAPI medWandAPI;

    @Inject
    @Named("medWandAPIPublic")
    IMedWandAPI medWandAPIPublic;

    private MedWandViewModel medWandViewModel;

    public MedWandAPIController(MedWandViewModel medWandViewModel) {
        this.medWandViewModel = medWandViewModel;
        MedWandApplication.getInstance().getMedWandComponent().inject(MedWandAPIController.this);
    }

    public MedWandViewModel getMedWandViewModel() {
        return medWandViewModel;
    }

    public void fetchExamRoomCheckIn(String url){
        Call<ExamRoomCheckInResponse> examRoomCheckInResponseCall = medWandAPI.requestExamRoomCheckIn(url);
        examRoomCheckInResponseCall.enqueue(new Callback<ExamRoomCheckInResponse>() {
            @Override
            public void onResponse(Call<ExamRoomCheckInResponse> call, Response<ExamRoomCheckInResponse> response) {
                medWandViewModel.getExamRoomCheckInResponseData().setValue(response.body());
            }

            @Override
            public void onFailure(Call<ExamRoomCheckInResponse> call, Throwable t) {
                medWandViewModel.getExamRoomCheckInResponseData().setValue(null);
            }
        });
    }

    public void fetchExamRoomPatientEntry(String url){
        Call<ExamRoomPatientEntryResponse> examRoomPatientEntryResponseCall = medWandAPI.requestExamRoomPatientEntry(url);
        examRoomPatientEntryResponseCall.enqueue(new Callback<ExamRoomPatientEntryResponse>() {
            @Override
            public void onResponse(Call<ExamRoomPatientEntryResponse> call, Response<ExamRoomPatientEntryResponse> response) {
                ExamRoomPatientEntryResponse examRoomPatientEntryResponse = response.body();
                if(UtilityManager.examType == ExamType.PATIENT)
                    examRoomPatientEntryResponse.setInviteDoctorEnabled(false);
                medWandViewModel.getExamRoomPatientEntryResponseData().setValue(examRoomPatientEntryResponse);
            }

            @Override
            public void onFailure(Call<ExamRoomPatientEntryResponse> call, Throwable t) {}
        });
    }

    public void fetchExamRoomPatientEntered(String url){
        Call<MedWandApiResponse> examRoomPatientEntryResponseCall = medWandAPI.requestExamRoomPatientEntered(url);
        examRoomPatientEntryResponseCall.enqueue(new Callback<MedWandApiResponse>() {
            @Override
            public void onResponse(Call<MedWandApiResponse> call, Response<MedWandApiResponse> response) {
            }

            @Override
            public void onFailure(Call<MedWandApiResponse> call, Throwable t) {}
        });
    }

    public void beginSaveExam(String url, BeginSaveExamRequest beginSaveExamRequest, PatientRecord patientRecord){
        Call<MedWandApiResponse> examRoomPatientEntryResponseCall = medWandAPI.requestBeginSaveExam(url, beginSaveExamRequest);
        try {
            Response<MedWandApiResponse> medWandApiResponse = examRoomPatientEntryResponseCall.execute();
            MedWandApiResponse response = medWandApiResponse.body();
            if(response == null) response = new MedWandApiResponse();
            medWandViewModel.getMWLogInstance().info(UtilityManager.getCurrentMethodName(),UtilityManager.stringify(response), response.getActionMessages());
            if(medWandApiResponse.isSuccessful() && response.isActionResult()) {
                medWandViewModel.handleExamReadingRequestQueue(patientRecord);
            } else {
                medWandViewModel.getMWLogInstance().error(UtilityManager.getCurrentMethodName(),medWandApiResponse.raw().toString(),response.getActionMessages());
                medWandViewModel.getMWLogInstance().error(UtilityManager.getCurrentMethodName(),medWandApiResponse.headers().toString(),response.getActionMessages());
                if(medWandApiResponse.body() != null)
                    medWandViewModel.getMWLogInstance().error(UtilityManager.getCurrentMethodName(),medWandApiResponse.body().toString(),response.getActionMessages());
                if(medWandApiResponse.errorBody() != null)
                    medWandViewModel.getMWLogInstance().error(UtilityManager.getCurrentMethodName(),medWandApiResponse.errorBody().toString(),response.getActionMessages());
            }
        } catch (IOException ioException) {
            medWandViewModel.getMWLogInstance().error(UtilityManager.getCurrentMethodName(),ioException.toString(),ioException.getMessage());
        }
    }


    public void beginSaveExamAsync(String url, BeginSaveExamRequest beginSaveExamRequest, Controller medWandCommV2, PatientRecord patientRecord){
        Call<MedWandApiResponse> examRoomPatientEntryResponseCall = medWandAPI.requestBeginSaveExam(url, beginSaveExamRequest);
        examRoomPatientEntryResponseCall.enqueue(new Callback<MedWandApiResponse>() {
            @Override
            public void onResponse(Call<MedWandApiResponse> call, Response<MedWandApiResponse> response) {
                if(response != null && response.body() != null && response.body().isActionResult()){
                    medWandViewModel.handleExamReadingRequestQueue(patientRecord);
                    // medWandViewModel.sendTemperatureData(patientRecord);
                }
                else medWandViewModel.failedSavingExam("Error saving exam, please try again later.");
            }

            @Override
            public void onFailure(Call<MedWandApiResponse> call, Throwable t) {
                medWandViewModel.failedSavingExam("Error requesting the begin to save an exam: " + t != null ? t.getMessage() : "");
            }
        });
    }

    public void requestSaveMediaData(String url, SaveMediaRequest saveMediaRequest, Controller medWandCommV2, PatientRecord patientRecord, int mediaPos){
        Call<MedWandApiResponse> examRoomPatientEntryResponseCall = medWandAPI.requestSaveMediaData(url, saveMediaRequest);
        examRoomPatientEntryResponseCall.enqueue(new Callback<MedWandApiResponse>() {
            @Override
            public void onResponse(Call<MedWandApiResponse> call, Response<MedWandApiResponse> response) {
                if(response != null && response.body() != null && response.body().isActionResult()){
                    medWandViewModel.saveMediaData(medWandCommV2, patientRecord, mediaPos + 1);
                } else medWandViewModel.failedSavingExam("Error saving exam, please try again later.");
            }

            @Override
            public void onFailure(Call<MedWandApiResponse> call, Throwable t) {
                medWandViewModel.failedSavingExam(t != null ? t.getMessage() : "Error when requesting to save sensor data");
            }
        });
    }

    public boolean requestCommitData(String url, CommitDataRequest commitDataRequest){
        Call<MedWandApiResponse> examRoomPatientEntryResponseCall = medWandAPI.requestCommitData(url, commitDataRequest);
        Handler handler = new Handler(Looper.getMainLooper());
        try {
            Response<MedWandApiResponse> medWandApiResponse = examRoomPatientEntryResponseCall.execute();
            MedWandApiResponse response = medWandApiResponse.body();
            if(response == null) response = new MedWandApiResponse();
            medWandViewModel.getMWLogInstance().info(UtilityManager.getCurrentMethodName(),UtilityManager.stringify(response), response.getActionMessages());
            if(medWandApiResponse.isSuccessful() && response.isActionResult()) {
                //handler.post(() -> medWandViewModel.saveDataIsCompleted(true));
                return true;
            } else {
                medWandViewModel.getMWLogInstance().error(UtilityManager.getCurrentMethodName(),medWandApiResponse.raw().toString(),response.getActionMessages());
                medWandViewModel.getMWLogInstance().error(UtilityManager.getCurrentMethodName(),medWandApiResponse.headers().toString(),response.getActionMessages());
                if(medWandApiResponse.body() != null)
                    medWandViewModel.getMWLogInstance().error(UtilityManager.getCurrentMethodName(),medWandApiResponse.body().toString(),response.getActionMessages());
                if(medWandApiResponse.errorBody() != null)
                    medWandViewModel.getMWLogInstance().error(UtilityManager.getCurrentMethodName(),medWandApiResponse.errorBody().toString(),response.getActionMessages());
            }
        } catch (IOException ioException) {
            medWandViewModel.getMWLogInstance().error(UtilityManager.getCurrentMethodName(),ioException.toString(),ioException.getMessage());
        }
        //handler.post(() -> medWandViewModel.saveDataIsCompleted(false));
        return false;
    }

//    public void requestCommitDataAsync(String url, CommitDataRequest commitDataRequest){
//        Call<MedWandApiResponse> examRoomPatientEntryResponseCall = medWandAPI.requestCommitData(url, commitDataRequest);
//        examRoomPatientEntryResponseCall.enqueue(new Callback<MedWandApiResponse>() {
//            @Override
//            public void onResponse(Call<MedWandApiResponse> call, Response<MedWandApiResponse> response) {
//                if(response != null && response.body() != null && response.body().isActionResult()){
//                    medWandViewModel.saveDataIsCompleted();
//                } else medWandViewModel.failedSavingExam("Error saving exam, please try again later.");
//
//            }
//
//            @Override
//            public void onFailure(Call<MedWandApiResponse> call, Throwable t) {
//                medWandViewModel.failedSavingExam(t != null ? t.getMessage() : "Error when requesting to save sensor data");
//            }
//        });
//    }

    public boolean sendSynchronousExamReadingRequest(ExamReadingRequest<String> examReadingRequest) {
        Call<MedWandApiResponse> medWandApiResponseCall =
                medWandAPI.requestSaveReadingData(UtilityManager.getExamSaveReadingEndpointUrl(), examReadingRequest);

        try {
            Response<MedWandApiResponse> medWandApiResponse = medWandApiResponseCall.execute();
            MedWandApiResponse response = medWandApiResponse.body();
            if(response == null) response = new MedWandApiResponse();
            medWandViewModel.getMWLogInstance().verbose(UtilityManager.getCurrentMethodName(),UtilityManager.stringify(response), response.getActionMessages());
            if(medWandApiResponse.isSuccessful() && response.isActionResult()) return true;
            medWandViewModel.getMWLogInstance().error(UtilityManager.getCurrentMethodName(),medWandApiResponse.raw().toString(),response.getActionMessages());
            medWandViewModel.getMWLogInstance().error(UtilityManager.getCurrentMethodName(),medWandApiResponse.headers().toString(),response.getActionMessages());
            if(medWandApiResponse.body() != null)
                medWandViewModel.getMWLogInstance().error(UtilityManager.getCurrentMethodName(),medWandApiResponse.body().toString(),response.getActionMessages());
            if(medWandApiResponse.errorBody() != null)
                medWandViewModel.getMWLogInstance().error(UtilityManager.getCurrentMethodName(),medWandApiResponse.errorBody().toString(),response.getActionMessages());
        } catch (IOException ioException) {
            medWandViewModel.getMWLogInstance().error(UtilityManager.getCurrentMethodName(),ioException.toString(),ioException.getMessage());
        }
        return false;
    }

    public String fetchDecryptionValue(String session) {
        String url = UtilityManager.getMedWandApiURL(Constants.DECRYPT_SESSION_URL);

        MedWandDecryptRequest medWandDecryptRequest = new MedWandDecryptRequest();
        medWandDecryptRequest.key = "MwInternalCrossSite";
        medWandDecryptRequest.value = session;

        Call<MedWandApiResponse> decryptDataRequest = medWandAPIPublic.requestDecryptData(url, medWandDecryptRequest);
        try {
            decryptDataRequest.enqueue(new Callback<MedWandApiResponse>() {
                @Override
                public void onResponse(Call<MedWandApiResponse> call, Response<MedWandApiResponse> response) {
                    if(response != null && response.body() != null && response.body().isActionResult()){
                        String tokenId = response.body().getValue().split("tokenId:")[1];
                        medWandViewModel.getPccSessionToken().setValue(tokenId);
                        String customerId = response.body().getValue().split("customerId:")[1].split(",")[0];
                        medWandViewModel.getPccCustomerId().setValue(customerId);
                        fetchPCCFacilities();
                    }
                }

                @Override
                public void onFailure(Call<MedWandApiResponse> call, Throwable t) {}
            });

        }catch (Exception ex){}

        return "";
    }

    public void fetchPCCFacilities(){
        String url = UtilityManager.getMedWandApiURL(Constants.GET_PCC_FACILITIES_URL);

        RequestPCCData pccRequestData = new RequestPCCData();
        pccRequestData.tokenId = medWandViewModel.getPccSessionToken().getValue();

        Call<List<PccFacilityResponse>> decryptDataRequest = medWandAPIPublic.requestPCCData(url, pccRequestData);
        try {
            decryptDataRequest.enqueue(new Callback<List<PccFacilityResponse>>() {
                @Override
                public void onResponse(Call<List<PccFacilityResponse>> call, Response<List<PccFacilityResponse>> response) {
                    if(response != null && response.body() != null)
                        medWandViewModel.getPccFacilityList().setValue(response.body());
                }

                @Override
                public void onFailure(Call<List<PccFacilityResponse>> call, Throwable t) {}
            });

//            Response<MedWandApiResponse> response = decryptDataRequest.execute();
//
//            if(response != null && response.body() != null && response.body().isActionResult()){
//                MWLog.e("We got a response after commiting the exam data... " + response.body().isActionResult());
//                MWLog.e("The data we got is "+ response.body().getValue());
//                String tokenId = response.body().getValue().split("tokenId:")[1];
//                return tokenId;
//            }
        }catch (Exception ex){}
    }

    public void fetchPCCPatients(String facilityId){
        String url = UtilityManager.getMedWandApiURL(Constants.GET_PCC_PATIENTS_URL);

        RequestPCCData pccRequestData = new RequestPCCData();
        pccRequestData.tokenId = medWandViewModel.getPccSessionToken().getValue();
        pccRequestData.facilityId = facilityId;

        Call<List<PccPatientResponse>> decryptDataRequest = medWandAPIPublic.requestPCCPatients(url, pccRequestData);
        try {
            decryptDataRequest.enqueue(new Callback<List<PccPatientResponse>>() {
                @Override
                public void onResponse(Call<List<PccPatientResponse>> call, Response<List<PccPatientResponse>> response) {
                    if(response != null && response.body() != null){
                        List<PccPatientResponse> pccPatientResponseList = response.body();
                        pccPatientResponseList.sort(new Comparator<PccPatientResponse>() {
                            @Override
                            public int compare(PccPatientResponse pccPatientResponse, PccPatientResponse t1) {
                                return pccPatientResponse.lastName.compareToIgnoreCase(t1.lastName);
                            }
                        });
                        medWandViewModel.getPccPatientList().setValue(pccPatientResponseList);
                    }
                }

                @Override
                public void onFailure(Call<List<PccPatientResponse>> call, Throwable t) {}
            });

        }catch (Exception ex){}
    }

    public void fetchCreationPCCAppointment() {///medwand/implementation/Pcc/appointment/create
        String url = UtilityManager.getMedWandApiURL(Constants.GET_PCC_CREATE_APPOINTMENT_URL);

        Clock clock = Clock.systemUTC();

        PCCCreateAppointmentRequest pCCCreateAppointmentRequest = new PCCCreateAppointmentRequest();
        pCCCreateAppointmentRequest.tokenId = medWandViewModel.getPccSessionToken().getValue();
        pCCCreateAppointmentRequest.customerId = medWandViewModel.getPccCustomerId().getValue();
        pCCCreateAppointmentRequest.customerPatientId = medWandViewModel.getPccSelectedPatient().getValue().patientId;
        pCCCreateAppointmentRequest.patientName = medWandViewModel.getPccSelectedPatient().getValue().getFullName();
        pCCCreateAppointmentRequest.examType = "OnSite";
        pCCCreateAppointmentRequest.scheduledDateUtc = clock.instant().toString();
//        pCCCreateAppointmentRequest.doctorName = " ";
//        pCCCreateAppointmentRequest.customerDoctorId = " ";

        Call<PccCreateAppointmentResult> decryptDataRequest = medWandAPIPublic.requestCreatePCCAppointment(url, pCCCreateAppointmentRequest);
        try {
            decryptDataRequest.enqueue(new Callback<PccCreateAppointmentResult>() {
                @Override
                public void onResponse(Call<PccCreateAppointmentResult> call, Response<PccCreateAppointmentResult> response) {
                    if(response != null && response.body() != null){
//                        String patientUrl = response.body().patientToken; //response.body().doctorUrl;
                        String examToken = response.body().patientToken;
                        UtilityManager.currentDeepLink = examToken;
                        medWandViewModel.getPccExamToken().setValue(examToken);
                    }
                }

                @Override
                public void onFailure(Call<PccCreateAppointmentResult> call, Throwable t) {}
            });

        }catch (Exception ex){}
    }

    public void fetchPCCInviteCode(String examId){
        String url = UtilityManager.getMedWandApiURL(Constants.GET_PCC_INVITE_CODE_URL);

        RequestPCCInvite pccRequestData = new RequestPCCInvite();
        pccRequestData.tokenId = medWandViewModel.getPccSessionToken().getValue();
        pccRequestData._for = "Doctor";
        pccRequestData.examId = examId;

        Call<PCCInviteResponse> decryptDataRequest = medWandAPIPublic.requestPCCInvite(url, pccRequestData);
        try {
            decryptDataRequest.enqueue(new Callback<PCCInviteResponse>() {
                @Override
                public void onResponse(Call<PCCInviteResponse> call, Response<PCCInviteResponse> response) {
                    if(response != null && response.body() != null){
                        PCCInviteResponse pccInviteResponse = response.body();
                        medWandViewModel.getRemoteExamInviteCode().setValue(pccInviteResponse.joinCode);
                    }
                }

                @Override
                public void onFailure(Call<PCCInviteResponse> call, Throwable t) {}
            });

        }catch (Exception ex){}
    }

    public void fetchPCCJoinReady(String joinCode){
        String url = UtilityManager.getMedWandApiURL(Constants.GET_PCC_READY_URL);

        RequestPCCInvite pccRequestData = new RequestPCCInvite();
        pccRequestData.tokenId = medWandViewModel.getPccSessionToken().getValue();
        pccRequestData._for = "Doctor";
        pccRequestData.joinCode = joinCode;

        Call<PCCInviteResponse> decryptDataRequest = medWandAPIPublic.requestPCCJoinReady(url, pccRequestData);
        try {
            decryptDataRequest.enqueue(new Callback<PCCInviteResponse>() {
                @Override
                public void onResponse(Call<PCCInviteResponse> call, Response<PCCInviteResponse> response) {
                    if(response != null && response.body() != null){
                        PCCInviteResponse pccInviteResponse = response.body();
                        medWandViewModel.getRemoteExamJoinReady().setValue(pccInviteResponse.actionResult);
                    }
                }

                @Override
                public void onFailure(Call<PCCInviteResponse> call, Throwable t) {}
            });

        }catch (Exception ex){}
    }

    public void fetchMedWandJoinReady(String joinCode){
        String url = UtilityManager.getMedWandApiURL(Constants.GET_MEDWAND_READY_URL);

        RequestPCCInvite pccRequestData = new RequestPCCInvite();
        pccRequestData.tokenId = MedWandInterceptor.examRoomLookupResponse.getBearerToken();
        pccRequestData._for = "Doctor";
        pccRequestData.joinCode = joinCode;

        Call<PCCInviteResponse> decryptDataRequest = medWandAPI.requestPCCJoinReady(url, pccRequestData);
        try {
            decryptDataRequest.enqueue(new Callback<PCCInviteResponse>() {
                @Override
                public void onResponse(Call<PCCInviteResponse> call, Response<PCCInviteResponse> response) {
                    if(response != null && response.body() != null){
                        PCCInviteResponse pccInviteResponse = response.body();
                        medWandViewModel.getRemoteExamJoinReady().setValue(pccInviteResponse.actionResult);
                    }
                }

                @Override
                public void onFailure(Call<PCCInviteResponse> call, Throwable t) {}
            });

        }catch (Exception ex){}
    }

    public void logoutPCC(){
        String url = UtilityManager.getMedWandApiURL(Constants.GET_PCC_LOGOUT_URL);

        RequestPCCData pccRequestData = new RequestPCCData();
        pccRequestData.tokenId = medWandViewModel.getPccSessionToken().getValue();

        Call<MedWandApiResponse> decryptDataRequest = medWandAPIPublic.logoutPCC(url, pccRequestData);
        try {
            decryptDataRequest.enqueue(new Callback<MedWandApiResponse>() {
                @Override
                public void onResponse(Call<MedWandApiResponse> call, Response<MedWandApiResponse> response) {
                    UtilityManager.closeAppAndKillProcess(UtilityManager.currentActivity);
                }

                @Override
                public void onFailure(Call<MedWandApiResponse> call, Throwable t) {
                    UtilityManager.closeAppAndKillProcess(UtilityManager.currentActivity);
                }
            });

        }catch (Exception ex){}
    }

    public void fetchMedWandInviteCode(String examId){
        String url = UtilityManager.getMedWandApiURL(Constants.GET_MEDWAND_INVITE_CODE_URL);

        RequestPCCInvite pccRequestData = new RequestPCCInvite();
        pccRequestData.tokenId = MedWandInterceptor.examRoomLookupResponse.getBearerToken();
        pccRequestData._for = "Doctor";
        pccRequestData.examId = examId;

        Call<PCCInviteResponse> decryptDataRequest = medWandAPI.requestInviteCode(url, pccRequestData);
        try {
            decryptDataRequest.enqueue(new Callback<PCCInviteResponse>() {
                @Override
                public void onResponse(Call<PCCInviteResponse> call, Response<PCCInviteResponse> response) {
                    if(response != null && response.body() != null){
                        PCCInviteResponse pccInviteResponse = response.body();
                        medWandViewModel.getRemoteExamInviteCode().setValue(pccInviteResponse.joinCode);
                    }
                }

                @Override
                public void onFailure(Call<PCCInviteResponse> call, Throwable t) {}
            });

        }catch (Exception ex){}
    }

    public void cancelInviteCode(String joinCode) {
        String url = UtilityManager.getMedWandApiURL(Constants.COMMAND_INVITE_CANCEL);
        CancelExamInvitationCommand cancelExamInvitationCommand = new CancelExamInvitationCommand();
        cancelExamInvitationCommand.joinCode = joinCode;
        Call<MedWandApiResponse> cancelInviteCodeRequest = medWandAPI.cancelInviteCode(url, cancelExamInvitationCommand);
        try {
            Response<MedWandApiResponse> medWandApiResponse = cancelInviteCodeRequest.execute();
        } catch (Exception e){}
    }

    public void fetchFirmwareCheck(String firmwareVersion, String generation) {
        String url;
        String apiKey;
        String apiSecret;
        String[] keySecret = UtilityManager.getSecretAndKey();
        apiKey = keySecret[0];//"19b61751-1521-44c5-8b79-e2590571e353";
        apiSecret = keySecret[1]; //"3vS9PllTAKKic7DyEOs8MbPuppI7Bh9hUG1KoPXMCoEDj0OdGNE4hnjRTex5de7i";
        if(UtilityManager.MEDWAND_API_HOST == null || UtilityManager.MEDWAND_API_HOST.isEmpty())
            url = Constants.MEDWAND_API_BASE + Constants.MEDWAND_API_EXT_PROD + Constants.GET_MEDWAND_FIRMWARE_CHECK_URL;
        else
            url = UtilityManager.getMedWandApiURL(Constants.GET_MEDWAND_FIRMWARE_CHECK_URL);

        RequestFirmwareCheck requestFirmwareCheck = new RequestFirmwareCheck();
        requestFirmwareCheck.setVersion(firmwareVersion);
        requestFirmwareCheck.setGeneration(generation);

        Call<FirmwareCheckResponse> firmwareCheckRequest = medWandAPIPublic.requestFirmwareCheck(apiKey, apiSecret, url, requestFirmwareCheck);
        try {
            firmwareCheckRequest.enqueue(new Callback<FirmwareCheckResponse>() {
                @Override
                public void onResponse(Call<FirmwareCheckResponse> call, Response<FirmwareCheckResponse> response) {
                    if(response != null && response.body() != null){
                        FirmwareCheckResponse firmwareCheckResponse = response.body();
                        medWandViewModel.setFirmwareCheckResponse(firmwareCheckResponse);
                    }
                    else medWandViewModel.setFirmwareCheckResponse(null);
                }

                @Override
                public void onFailure(Call<FirmwareCheckResponse> call, Throwable t) {
                    if (t instanceof SSLHandshakeException) {
                        FirmwareCheckResponse firmwareCheckResponse = new FirmwareCheckResponse();
                        firmwareCheckResponse.setIsSSLHandshakeException(true);
                        medWandViewModel.setFirmwareCheckResponse(firmwareCheckResponse);
                    }
                    else medWandViewModel.setFirmwareCheckResponse(null);
                }
            });

        }catch (Exception ex){}
    }

//    public boolean checkCurrentClientVersion() {
//        String url = UtilityManager.getMedWandApiURL(Constants.GET_MEDWAND_CURRENT_CLIENT_URL);
//        CurrentClientRequest currentClientRequest = new CurrentClientRequest();
//        String[] keySecret = UtilityManager.getSecretAndKey();
//        String apiKey = keySecret[0];
//        String apiSecret = keySecret[1];
//        Call<CurrentClientResponse> currentClientCall = medWandAPIPublic.requestCurrentClient(apiKey, apiSecret, url, currentClientRequest);
//        try {
//            CurrentClientResponse currentClientResponse = currentClientCall.execute().body();
//            if (currentClientResponse == null) return false;
//            return currentClientResponse.osName.equals(Constants.OS_NAME) && !currentClientResponse.version.equals(BuildConfig.VERSION_NAME);
//        } catch (Exception e) {
//            return false;
//        }
//    }

    public void fetchDownloadFirmware(String firmwareVersion, String generation) {
        // local firmware update
//        String localFirmwareJson = UtilityManager.inputStreamToString(localFirmwareInputStream);
//        if (localFirmwareJson == null) medWandViewModel.getFirmwareFilePath().setValue(null);
//        FirmwareDownloadResponse localFirmwareUpdate = new Gson().fromJson(localFirmwareJson, FirmwareDownloadResponse.class);
//        if(localFirmwareUpdate != null && localFirmwareUpdate.getValue() != null && localFirmwareUpdate.getValue().isEmpty() == false){
//            String filePath = UtilityManager.saveFirmwareBase64ToFile(localFirmwareUpdate.getValue());
//            medWandViewModel.getFirmwareFilePath().setValue(filePath);
//        }

        String url = UtilityManager.getMedWandApiURL(Constants.GET_MEDWAND_DOWNLOAD_FIRMWARE_URL);
        if(UtilityManager.MEDWAND_API_HOST == null || UtilityManager.MEDWAND_API_HOST.isEmpty())
            url = Constants.MEDWAND_API_BASE + Constants.MEDWAND_API_EXT_PROD + Constants.GET_MEDWAND_DOWNLOAD_FIRMWARE_URL;
        else
            url = UtilityManager.getMedWandApiURL(Constants.GET_MEDWAND_DOWNLOAD_FIRMWARE_URL);

        RequestFirmwareCheck requestFirmwareCheck = new RequestFirmwareCheck();
        requestFirmwareCheck.setVersion(firmwareVersion);
        requestFirmwareCheck.setGeneration(generation);

        String[] keySecret = UtilityManager.getSecretAndKey();

        String apiKey = keySecret[0];//"19b61751-1521-44c5-8b79-e2590571e353";
        String apiSecret = keySecret[1]; //"3vS9PllTAKKic7DyEOs8MbPuppI7Bh9hUG1KoPXMCoEDj0OdGNE4hnjRTex5de7i";

        Call<FirmwareDownloadResponse> firmwareCheckRequest = medWandAPIPublic.requestDownloadFirmware(apiKey, apiSecret, url, requestFirmwareCheck);
        try {
            firmwareCheckRequest.enqueue(new Callback<FirmwareDownloadResponse>() {
                @Override
                public void onResponse(Call<FirmwareDownloadResponse> call, Response<FirmwareDownloadResponse> response) {
                    if(response != null && response.body() != null){
                        FirmwareDownloadResponse firmwareDownloadResponse = response.body();
                        if(firmwareDownloadResponse != null && firmwareDownloadResponse.getValue() != null && firmwareDownloadResponse.getValue().isEmpty() == false){
//                            String fileValue = "";
//                            String filePath = UtilityManager.saveBase64ToFile(fileValue, "MedWandLatestFirmware.med");
                            String filePath = UtilityManager.saveFirmwareBase64ToFile(firmwareDownloadResponse.getValue());
                            medWandViewModel.getFirmwareFilePath().setValue(filePath);
                        }
//                        medWandViewModel.setFirmwareCheckResponse(firmwareCheckResponse);
                    }
                }

                @Override
                public void onFailure(Call<FirmwareDownloadResponse> call, Throwable t) {
                    medWandViewModel.getFirmwareFilePath().setValue(null);
                }
            });

        }catch (Exception ex){}
    }

    public void completeFirmwareUpdate(String firmwareVersion, String generation, String uid) {
        String url = UtilityManager.getMedWandApiURL(Constants.GET_MEDWAND_COMPLETE_FIRMWARE_URL);
        RequestFirmwareCheck requestFirmwareCheck = new RequestFirmwareCheck();
        requestFirmwareCheck.setVersion(firmwareVersion);
        requestFirmwareCheck.setGeneration(generation);
        requestFirmwareCheck.setUdi(uid);
        String[] keySecret = UtilityManager.getSecretAndKey();
        String apiKey = keySecret[0];//"19b61751-1521-44c5-8b79-e2590571e353";
        String apiSecret = keySecret[1]; //"3vS9PllTAKKic7DyEOs8MbPuppI7Bh9hUG1KoPXMCoEDj0OdGNE4hnjRTex5de7i";
        Call<FirmwareDownloadResponse> firmwareCheckRequest = medWandAPIPublic.requestDownloadFirmware(apiKey, apiSecret, url, requestFirmwareCheck);
        try {
            firmwareCheckRequest.enqueue(new Callback<FirmwareDownloadResponse>() {
                @Override
                public void onResponse(Call<FirmwareDownloadResponse> call, Response<FirmwareDownloadResponse> response) {
                    // if(response != null && response.body() != null){}
                }

                @Override
                public void onFailure(Call<FirmwareDownloadResponse> call, Throwable t) {}
            });

        }catch (Exception ex){}
    }

    public void commitSingleLogEntryCommand(CreateSingleLogEntryCommand createSingleLogEntryCommand){
        String url = UtilityManager.getMedWandApiURL(Constants.SINGLE_LOG_ENTRY_COMMAND_URL);
        String[] keySecret = UtilityManager.getSecretAndKey();
        if (keySecret == null || keySecret.length < 2) return;
        String apiKey = keySecret[0];
        String apiSecret = keySecret[1];
        Call<MedWandApiResponse> commitSingleLogEntryRequest = medWandAPIPublic.requestCommitSingleLogEntryCommand(apiKey, apiSecret, url, createSingleLogEntryCommand);
        try{
            commitSingleLogEntryRequest.enqueue(new Callback<MedWandApiResponse>(){

                @Override
                public void onResponse(@NonNull Call<MedWandApiResponse> call, @NonNull Response<MedWandApiResponse> response) {}

                @Override
                public void onFailure(@NonNull Call<MedWandApiResponse> call, @NonNull Throwable t) {}
            });
        } catch(Exception ignore){}
    }

    public void commitMultipleLogEntryCommand(List<CreateSingleLogEntryCommand> createSingleLogEntryCommands){
        String url = UtilityManager.getMedWandApiURL(Constants.MULTIPLE_LOG_ENTRY_COMMAND_URL);
        String[] keySecret = UtilityManager.getSecretAndKey();
        if (keySecret == null || keySecret.length < 2) return;
        String apiKey = keySecret[0];
        String apiSecret = keySecret[1];
        CreateMultipleLogEntryCommand createMultipleLogEntryCommand = new CreateMultipleLogEntryCommand(createSingleLogEntryCommands);
        Call<MedWandApiResponse> commitMultipleLogEntryRequest = medWandAPIPublic.requestCommitMultipleLogEntryCommand(apiKey, apiSecret, url, createMultipleLogEntryCommand);
        try{
            commitMultipleLogEntryRequest.enqueue(new Callback<MedWandApiResponse>(){
                @Override
                public void onResponse(@NonNull Call<MedWandApiResponse> call, @NonNull Response<MedWandApiResponse> response) {/* Do nothing */}
                @Override
                public void onFailure(@NonNull Call<MedWandApiResponse> call, @NonNull Throwable t) {/* Do nothing */}
            });
        } catch(Exception ignore){}
    }
}
