package com.medwand.clientapp.network;

import com.medwand.clientapp.model.request.BeginSaveExamRequest;
import com.medwand.clientapp.model.request.CancelExamInvitationCommand;
import com.medwand.clientapp.model.request.CommitDataRequest;
import com.medwand.clientapp.model.request.CreateMultipleLogEntryCommand;
import com.medwand.clientapp.model.request.CurrentClientRequest;
import com.medwand.clientapp.model.request.ExamReadingRequest;
import com.medwand.clientapp.model.response.CurrentClientResponse;
import com.medwand.clientapp.model.response.ExamRoomCheckInResponse;
import com.medwand.clientapp.model.request.ExamRoomLookupRequest;
import com.medwand.clientapp.model.response.ExamRoomLookupResponse;
import com.medwand.clientapp.model.response.ExamRoomPatientEntryResponse;
import com.medwand.clientapp.model.response.FirmwareCheckResponse;
import com.medwand.clientapp.model.response.FirmwareDownloadResponse;
import com.medwand.clientapp.model.request.CreateSingleLogEntryCommand;
import com.medwand.clientapp.model.response.MedWandApiResponse;
import com.medwand.clientapp.model.request.MedWandDecryptRequest;
import com.medwand.clientapp.model.request.RequestFirmwareCheck;
import com.medwand.clientapp.model.pcc.PCCCreateAppointmentRequest;
import com.medwand.clientapp.model.pcc.PCCInviteResponse;
import com.medwand.clientapp.model.pcc.PccCreateAppointmentResult;
import com.medwand.clientapp.model.pcc.PccFacilityResponse;
import com.medwand.clientapp.model.request.RequestPCCData;
import com.medwand.clientapp.model.request.SaveMediaRequest;
import com.medwand.clientapp.model.request.SensorDataRequest;
import com.medwand.clientapp.model.pcc.PccPatientResponse;
import com.medwand.clientapp.model.pcc.RequestPCCInvite;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Header;
import retrofit2.http.Headers;
import retrofit2.http.POST;
import retrofit2.http.Url;

/**
 * Created by Yadrian Serrano Garcia on 5/4/20
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public interface IMedWandAPI {
    @POST
    @Headers({"Content-Type: application/json"})
    Call<ExamRoomLookupResponse> requestExamRoomLookup(@Url String url, @Body ExamRoomLookupRequest examRoomLookupRequest);

    @POST
    @Headers({"Content-Type: application/json"})
    Call<ExamRoomCheckInResponse> requestExamRoomCheckIn(@Url String url);

    @POST
    @Headers({"Content-Type: application/json"})
    Call<ExamRoomPatientEntryResponse> requestExamRoomPatientEntry(@Url String url);

    @POST
    @Headers({"Content-Type: application/json"})
    Call<MedWandApiResponse> requestExamRoomPatientEntered(@Url String url);

    @POST
    @Headers({"Content-Type: application/json"})
    Call<MedWandApiResponse> requestBeginSaveExam(@Url String url, @Body BeginSaveExamRequest beginSaveExamRequest);

    @POST
    @Headers({"Content-Type: application/json"})
    Call<MedWandApiResponse> requestSaveSensorData(@Url String url, @Body SensorDataRequest sensorDataRequest);

    @POST
    @Headers({"Content-Type: application/json"})
    Call<MedWandApiResponse> requestSaveMediaData(@Url String url, @Body SaveMediaRequest saveMediaRequest);

    @POST
    @Headers({"Content-Type: application/json"})
    Call<MedWandApiResponse> requestCommitData(@Url String url, @Body CommitDataRequest commitDataRequest);

    @POST
    @Headers({"Content-Type: application/json"})
    Call<MedWandApiResponse> requestSaveReadingData(@Url String url, @Body ExamReadingRequest sensorDataRequest);

    @POST
    @Headers({"Content-Type: application/json"})
    Call<MedWandApiResponse> requestExamCommitData(@Url String url,@Body CommitDataRequest commitDataRequest);

    @POST
    @Headers({"Content-Type: application/json"})
    Call<MedWandApiResponse> requestDecryptData(@Url String url, @Body MedWandDecryptRequest medWandDecryptRequest);

    @POST
    @Headers({"Content-Type: application/json"})
    Call<List<PccFacilityResponse>> requestPCCData(@Url String url, @Body RequestPCCData requestPCCData);

    @POST
    @Headers({"Content-Type: application/json"})
    Call<List<PccPatientResponse>> requestPCCPatients(@Url String url, @Body RequestPCCData requestPCCData);

    @POST
    @Headers({"Content-Type: application/json"})
    Call<PccCreateAppointmentResult> requestCreatePCCAppointment(@Url String url, @Body PCCCreateAppointmentRequest pccCreateAppointmentRequest);

    @POST
    @Headers({"Content-Type: application/json"})
    Call<PCCInviteResponse> requestPCCInvite(@Url String url, @Body RequestPCCInvite requestPCCInvite);

    @POST
    @Headers({"Content-Type: application/json"})
    Call<PCCInviteResponse> requestPCCJoinReady(@Url String url, @Body RequestPCCInvite requestPCCInvite);

    @POST
    @Headers({"Content-Type: application/json"})
    Call<MedWandApiResponse> logoutPCC(@Url String url, @Body RequestPCCData requestPCCData);

    @POST
    @Headers({"Content-Type: application/json"})
    Call<PCCInviteResponse> requestInviteCode(@Url String url, @Body RequestPCCInvite requestPCCInvite);

    @POST
    @Headers({"Content-Type: application/json"})
    Call<MedWandApiResponse> cancelInviteCode(@Url String url, @Body CancelExamInvitationCommand cancelExamInvitationCommand);

    @POST
    @Headers({"Content-Type: application/json"})
    Call<FirmwareCheckResponse> requestFirmwareCheck(@Header("apiKey") String apiKey, @Header("apiSecret") String apiSecret, @Url String url, @Body RequestFirmwareCheck requestFirmwareCheck);

    @POST
    @Headers({"Content-Type: application/json"})
    Call<CurrentClientResponse> requestCurrentClient(@Header("apiKey") String apiKey, @Header("apiSecret") String apiSecret, @Url String url, @Body CurrentClientRequest currentClientRequest);


    @POST
    @Headers({"Content-Type: application/json"})
    Call<FirmwareDownloadResponse> requestDownloadFirmware(@Header("apiKey") String apiKey, @Header("apiSecret") String apiSecret, @Url String url, @Body RequestFirmwareCheck requestFirmwareCheck);

    @POST
    @Headers({"Content-Type: application/json"})
    Call<MedWandApiResponse> requestCommitSingleLogEntryCommand(@Header("apiKey") String apiKey, @Header("apiSecret") String apiSecret, @Url String url, @Body CreateSingleLogEntryCommand createSingleLogEntryCommand);

    @POST
    @Headers({"Content-Type: application/json"})
    Call<MedWandApiResponse> requestCommitMultipleLogEntryCommand(@Header("apiKey") String apiKey, @Header("apiSecret") String apiSecret, @Url String url, @Body CreateMultipleLogEntryCommand createMultipleLogEntryCommand);


}
