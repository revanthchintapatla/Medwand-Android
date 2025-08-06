package com.medwand.clientapp.ui.fragments.remoteexam;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;

import com.medwand.clientapp.ui.fragments.sensors.SelfExamFragment;
import com.medwand.clientapp.utility.UtilityManager;

import mw.medwandcomm.MedWandReading;

/**
 * Created by Yadrian Serrano Garcia on 6/24/21
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class RemoteExamFragment extends SelfExamFragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        isRemoteExam = true;
        View view = super.onCreateView(inflater, container, savedInstanceState);

        //TODO: Make sure that we initialise properly the patient record for remote exams
//        initPatientRecord();

        medWandViewModel.notifyThatPatientEnteredTheExamRoom();
        if(examRecordViewModel.getPatientRecord() == null)
            examRecordViewModel.createPatientRecord();

        return view;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if(medWandViewModel.isRemoteExamInviteCodeNull())
            examRecordViewModel.cleanAllData();
    }

    @Override
    public void onResume() {
        isRemoteExam = true;
        super.onResume();
    }

    @Override
    public void ReadingReceived(MedWandReading medWandReading) {}

    public void cleanExam() {
        if(examRecordViewModel.getLiveDataPatientRecord() != null)
            examRecordViewModel.getLiveDataPatientRecord().setValue(null);
    }

    public boolean onEndSelfExam(NavController navController){
        UtilityManager.processedDeepLink = false;
        UtilityManager.currentDeepLink = null;
        Navigation.findNavController(requireView()).navigate(ContainerRemoteExamFragmentDirections.actionRemoteExamFragmentToRemoteSessionCompletedFragment());

        return false;
    }
}
