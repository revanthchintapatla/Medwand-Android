package com.medwand.clientapp.model.request;

/**
 * Created by Yadrian Serrano Garcia on 12/18/21
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class CommitDataRequest {
    private String examId;
//    private boolean copyToEhr;
    private String tokenId;

    public CommitDataRequest() {
    }

    public CommitDataRequest(String examId, boolean copyToEhr) {
        this.examId = examId;
//        this.copyToEhr = copyToEhr;
    }

    public CommitDataRequest(String examId, boolean copyToEhr, String tokenID) {
        this.examId = examId;
//        this.copyToEhr = copyToEhr;
        tokenId = tokenID;
    }

    public String getExamId() {
        return examId;
    }

    public void setExamId(String examId) {
        this.examId = examId;
    }

//    public boolean isCopyToEhr() {
//        return copyToEhr;
//    }

//    public void setCopyToEhr(boolean copyToEhr) {
//        this.copyToEhr = copyToEhr;
//    }

    public String getTokenId() {
        return tokenId;
    }

    public void setTokenId(String tokenId) {
        this.tokenId = tokenId;
    }
}
