package com.medwand.clientapp.model;

import com.medwand.clientapp.MedWandApplication;
import com.medwand.clientapp.R;

/**
 * Created by Yadrian Serrano Garcia on 2/1/22
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public enum ExamType {
    NONE,
    LOCAL,
    DEMO_MODE,
    OFFLINE,
    PCC_EXAM,
    REMOTE,
    ON_SITE,
    PATIENT;

    public String getName(ExamType examType){
        switch (examType){
            case REMOTE:
                return MedWandApplication.getInstance().getString(R.string.exam_type_remote);
            case ON_SITE:
                return MedWandApplication.getInstance().getString(R.string.exam_type_onsite);
            case PATIENT:
                return MedWandApplication.getInstance().getString(R.string.exam_type_patient);
        }

        return "";
    }
}
