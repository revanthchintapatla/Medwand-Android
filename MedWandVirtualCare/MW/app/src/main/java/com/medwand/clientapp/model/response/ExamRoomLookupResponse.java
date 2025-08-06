package com.medwand.clientapp.model.response;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.TimeZone;

/**
 * Created by Yadrian Serrano Garcia on 12/4/21
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class ExamRoomLookupResponse extends MedWandApiResponse{
    private String examId;
    private String companyName;
    private String examType;
    private String bearerToken;
    private String expireDateTimeUtc;
    private Date expireDateTime;
    private String appTarget;

    public ExamRoomLookupResponse() {
    }

    public ExamRoomLookupResponse(boolean actionResult, String actionResponse, String actionMessages, String actionDateUtc, String environment, String examId, String companyName, String examType, String bearerToken, String expireDateTimeUtc, String appTarget) {
        super(actionResult, actionResponse, actionMessages, actionDateUtc, environment);
        this.examId = examId;
        this.companyName = companyName;
        this.examType = examType;
        this.bearerToken = bearerToken;
        this.expireDateTimeUtc = expireDateTimeUtc;
        this.appTarget = appTarget;
    }

    public String getExamId() {
        return examId;
    }

    public void setExamId(String examId) {
        this.examId = examId;
    }

    public String getBearerToken() {
        return bearerToken;
    }

    public void setBearerToken(String bearerToken) {
        this.bearerToken = bearerToken;
    }

    public String getExpireDateTimeUtc() {
        return expireDateTimeUtc;
    }

    public void setExpireDateTimeUtc(String expireDateTimeUtc) {
        this.expireDateTimeUtc = expireDateTimeUtc;

        updateExpireDateTime();
    }

    public void updateExpireDateTime(){
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss");//2021-12-05T07:59:31Z
        formatter.setTimeZone(TimeZone.getTimeZone("UTC"));
        try {
            this.expireDateTime = formatter.parse(expireDateTimeUtc);
        } catch (ParseException e) {
            e.printStackTrace();
        }
    }

    public Date getExpireDateTime() {
//        if(expireDateTime == null)
            updateExpireDateTime();

        return expireDateTime;
    }

    public String getExamType() {
        return examType;
    }

    public void setExamType(String examType) {
        this.examType = examType;
    }

    public String getAppTarget() {
        return appTarget;
    }

    public void setAppTarget(String appTarget) {
        this.appTarget = appTarget;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public void setExpireDateTime(Date expireDateTime) {
        this.expireDateTime = expireDateTime;
    }

}
