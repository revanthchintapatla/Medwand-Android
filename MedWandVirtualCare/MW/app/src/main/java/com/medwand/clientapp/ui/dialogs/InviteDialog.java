package com.medwand.clientapp.ui.dialogs;

import android.app.Activity;
import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import androidx.lifecycle.Observer;

import com.medwand.clientapp.R;
import com.medwand.clientapp.data.MedWandViewModel;
import com.medwand.clientapp.databinding.DialogInviteBinding;
import com.medwand.clientapp.model.ExamType;
import com.medwand.clientapp.utility.UtilityManager;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Function;

/**
 * Created by Yadrian Serrano Garcia on 12/14/22
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class InviteDialog extends DialogFragment {
    private DialogInviteBinding binding;

    private Activity activity;
    private View.OnClickListener onClickConvertToRemoteExam;
    private MedWandViewModel medWandViewModel;
    private final int DELAY_SECONDS = 5; //10 seconds
    private boolean isCheckingReadyEndpoint;
    private boolean stopThread;
    private Function<Void,Void> onCancel;

    public InviteDialog(Activity activity, View.OnClickListener onDoctorJoined,Function<Void,Void> onCancel, MedWandViewModel medWandViewModel) {
        this.activity = activity;
        this.onClickConvertToRemoteExam = onDoctorJoined;
        this.medWandViewModel = medWandViewModel;
        this.isCheckingReadyEndpoint = false;
        this.stopThread = false;
        this.onCancel = onCancel;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = DialogInviteBinding.inflate(getLayoutInflater(), null, false);

        initView();

        return binding.getRoot();
    }

    private void initView() {
        medWandViewModel.getRemoteExamInviteCode().observe(getViewLifecycleOwner(), new Observer<String>() {
            @Override
            public void onChanged(String joinCode) {
                if(joinCode != null && !joinCode.isEmpty()){
                    binding.setJoinCode(joinCode);
                    startCheckingIfDoctorJoined();
                }
            }
        });

        if(UtilityManager.examType == ExamType.PCC_EXAM)
            medWandViewModel.requestPCCInviteCode();
        else
            medWandViewModel.requestMedWandInviteCode();

        medWandViewModel.getRemoteExamJoinReady().observe(getViewLifecycleOwner(), new Observer<Boolean>() {
            @Override
            public void onChanged(Boolean joined) {
                if(joined){
                    onClickConvertToRemoteExam.onClick(null);
                    InviteDialog.this.dismiss();
                }
            }
        });

        binding.buttonCancel.setOnClickListener(view -> {
            ExecutorService executorService = Executors.newSingleThreadExecutor();
            executorService.execute(() -> {
                String joinCode = binding.getJoinCode();
                if(joinCode != null && !joinCode.isEmpty())
                    medWandViewModel.cancelInviteCode(joinCode);
                this.stopThread = true;
                dismiss();
            });
        });
    }

    public void startCheckingIfDoctorJoined(){
        if(isCheckingReadyEndpoint) return;

        isCheckingReadyEndpoint = true;
        stopThread = false;
        new Thread(new Runnable() {
            @Override
            public void run() {
                while (medWandViewModel.getRemoteExamJoinReady().getValue() == false && stopThread == false){
                    if(UtilityManager.examType == ExamType.PCC_EXAM)
                        medWandViewModel.requestPCCJoinReady();
                    else
                        medWandViewModel.requestMedWandJoinReady();

                    try{
                        Thread.sleep(DELAY_SECONDS * 1000);
                    }catch (Exception ex){}
                }
            }
        }).start();
    }

    @Override
    public void onResume() {
        super.onResume();
    }

    @Override
    public void onStart()
    {
        super.onStart();
        Dialog dialog = getDialog();
        if (dialog != null)
        {
            int width = ViewGroup.LayoutParams.MATCH_PARENT;
            int height = ViewGroup.LayoutParams.MATCH_PARENT;
            dialog.getWindow().setLayout(width, height);
        }
    }

    @Override
    public int getTheme() {
        return R.style.FullScreenDialog;
    }

}
