package com.medwand.clientapp.network.controller;

import com.medwand.clientapp.model.request.ExamRoomLookupRequest;
import com.medwand.clientapp.model.response.ExamRoomLookupResponse;
import com.medwand.clientapp.model.ExamType;
import com.medwand.clientapp.network.IMedWandAPI;
import com.medwand.clientapp.utility.Constants;
import com.medwand.clientapp.utility.UtilityManager;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;

import okhttp3.FormBody;
import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okio.Buffer;

/**
 * Created by Yadrian Serrano Garcia on 5/4/20
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class MedWandInterceptor implements Interceptor {

    private IMedWandAPI medWandAPI;
    public static ExamRoomLookupResponse examRoomLookupResponse;
    private String examToken;

    public MedWandInterceptor(IMedWandAPI medWandAPI) {
        this.medWandAPI = medWandAPI;
    }

    @Override
    public Response intercept(Chain chain) throws IOException {

        if(isBearerTokenExpired()){
            fetchExamRoomLookup();
        }

        String authorization = "";
        if(examRoomLookupResponse != null){
            authorization = examRoomLookupResponse.getBearerToken();
        }

        Request request = chain.request();
        RequestBody requestBody = request.body();

        String subtype = requestBody.contentType().subtype();

        if(subtype.contains("json")){
            requestBody = processApplicationJsonRequestBody(requestBody);
        }
        else if(subtype.contains("form")){
            requestBody = processFormDataRequestBody(requestBody);
        }

        if(requestBody != null) {
            Request.Builder requestBuilder = request.newBuilder();
            request = requestBuilder
                    .addHeader("Authorization", "Bearer " + authorization)
                    .post(requestBody)
                    .build();
        }

        return chain.proceed(request);
    }

    private String bodyToString(final RequestBody request){
        try {
            final RequestBody copy = request;
            final Buffer buffer = new Buffer();
            if(copy != null)
                copy.writeTo(buffer);
            else
                return "";
            return buffer.readUtf8();
        }
        catch (final IOException e) {
            return "";
        }
    }

    private RequestBody processApplicationJsonRequestBody(RequestBody requestBody){
        String customReq = bodyToString(requestBody);
        try {
            JSONObject obj = new JSONObject();
            if(customReq != null && !customReq.trim().isEmpty()){
                obj = new JSONObject(customReq);
            }
            if(examRoomLookupResponse != null && examRoomLookupResponse.getExamId() != null)
                obj.put("examId", examRoomLookupResponse.getExamId());
            if(getExamToken() != null)
                obj.put("token", getExamToken());
            return RequestBody.create(requestBody.contentType(), obj.toString());
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return null;
    }

    private RequestBody processFormDataRequestBody(RequestBody requestBody){
        RequestBody formBody = new FormBody.Builder()
                .add("examId", examRoomLookupResponse.getExamId())
                .add("token", getExamToken())
                .build();
        String postBodyString = bodyToString(requestBody);
        postBodyString += ((postBodyString.length() > 0) ? "&" : "") +  bodyToString(formBody);
        return RequestBody.create(requestBody.contentType(), postBodyString);
    }

    private void fetchExamRoomLookup() {
        try{
            retrofit2.Response<ExamRoomLookupResponse> response = medWandAPI.requestExamRoomLookup(UtilityManager.getMedWandApiURL(Constants.EXAM_LOOK_UP_URL), new ExamRoomLookupRequest(examToken, 60)).execute();
            examRoomLookupResponse = response.body();
            if(examRoomLookupResponse.getExamType() != null && UtilityManager.examType != ExamType.PCC_EXAM)
                UtilityManager.setExamType(examRoomLookupResponse.getExamType());
            if(examRoomLookupResponse.getAppTarget() != null)
                UtilityManager.setAppTarget(examRoomLookupResponse.getAppTarget());
        }catch (Exception ex){}
    }

    public boolean isBearerTokenExpired(){
        if(examRoomLookupResponse == null)
            return true;

        Date expirationDate = examRoomLookupResponse.getExpireDateTime();
        TimeZone timeZone = TimeZone.getTimeZone("UTC");
        Calendar calendar = Calendar.getInstance(timeZone);
        Date currentDate = calendar.getTime();

        return expirationDate.getTime() - currentDate.getTime() < 60; // call renew if token expire in one minute
    }

    public String getExamToken() {
        return examToken;
    }

    public void setExamToken(String examToken) {
        this.examRoomLookupResponse = null;
        this.examToken = examToken;
    }
}
