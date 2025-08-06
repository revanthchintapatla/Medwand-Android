package com.medwand.clientapp.ui.dialogs;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.drawable.ColorDrawable;
import android.media.AudioManager;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;

import androidx.annotation.NonNull;

import com.medwand.clientapp.R;
import com.medwand.clientapp.databinding.DialogSelectSensorBinding;
import com.medwand.clientapp.model.response.ExamRoomPatientEntryResponse;
import com.medwand.clientapp.model.ExamType;
import com.medwand.clientapp.ui.fragments.sensors.SelfExamFragment;
import com.medwand.clientapp.utility.UtilityManager;

/**
 * Created by Yadrian Serrano Garcia on 10/20/22
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class SelectSensorDialog extends Dialog {
    private Activity activity;
    private DialogSelectSensorBinding binding;
    private SelfExamFragment selfExamFragment;
    private int selectedButton;
    private ExamRoomPatientEntryResponse examRoomPatientEntryResponse;

    public SelectSensorDialog(@NonNull Activity activity, SelfExamFragment selfExamFragment, int selectedButton, ExamRoomPatientEntryResponse examRoomPatientEntryResponse) {
        super(activity);
        this.activity = activity;
        this.selfExamFragment = selfExamFragment;
        this.selectedButton = selectedButton;
        this.examRoomPatientEntryResponse = examRoomPatientEntryResponse;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));

        requestWindowFeature(Window.FEATURE_NO_TITLE);

        setCanceledOnTouchOutside(false);

        binding = DialogSelectSensorBinding.inflate(getLayoutInflater(), null, false);
        setContentView(binding.getRoot());

        binding.setMwSettings(UtilityManager.getMWSettings());
        binding.setSelectedButton(selectedButton);


        binding.setExamRoomPatientEntryResponse(examRoomPatientEntryResponse);

        if (UtilityManager.getMWSettings().isHardwareButtonSetStethoscope()) {
            activity.setVolumeControlStream(AudioManager.STREAM_MUSIC);
            setVolumeControlStream(AudioManager.STREAM_MUSIC);
        } else {
            activity.setVolumeControlStream(AudioManager.STREAM_VOICE_CALL);
            setVolumeControlStream(AudioManager.STREAM_VOICE_CALL);
        }

        initView();
    }

    public void initView() {
        binding.buttonAbout.setOnClickListener((v) -> {
            AboutDialogFragment aboutDialogFragment = new AboutDialogFragment(activity);
            aboutDialogFragment.show();
        });
        binding.buttonCloseDialog.setOnClickListener((v)->{
            dismiss();
        });
        binding.buttonTemperature.setOnClickListener((v)->{
            if(examRoomPatientEntryResponse.isThermometerEnabled()) {
                selfExamFragment.onClickId(R.id.buttonTemperature);
                dismiss();
            }
        });
        binding.buttonSpo2.setOnClickListener((v)->{
            if(examRoomPatientEntryResponse.isPulseOximeterEnabled()) {
                selfExamFragment.onClickId(R.id.buttonSpo2);
                dismiss();
            }
        });
        binding.buttonStethoscope.setOnClickListener((v)->{
            if(examRoomPatientEntryResponse.isStethoscopeEnabled()) {
                if (selfExamFragment.isRemoteExam())
                    selfExamFragment.onClickId(SelfExamFragment.REMOTE_STETHOSCOPE);
                else
                    selfExamFragment.onClickId(R.id.buttonStethoscope);
                dismiss();
            }
        });

        binding.buttonCamera.setOnClickListener((v)->{
            if(examRoomPatientEntryResponse.isOtoscopeEnabled()) {
                selfExamFragment.onClickId(R.id.buttonCamera);
                dismiss();
            }
        });
        binding.buttonBloodPressure.setOnClickListener((v)->{
            if(examRoomPatientEntryResponse.isBloodPressureEnabled()) {
                selfExamFragment.onClickId(R.id.buttonBloodPressure);
                dismiss();
            }
        });
        binding.buttonWeightScale.setOnClickListener((v)->{
            if(examRoomPatientEntryResponse.isWeightScaleEnabled()) {
                selfExamFragment.onClickId(R.id.buttonWeightScale);
                dismiss();
            }
        });
        binding.buttonGlucometer.setOnClickListener((v)->{
            if(examRoomPatientEntryResponse.isGlucometerEnabled()) {
                selfExamFragment.onClickId(R.id.buttonGlucometer);
                dismiss();
            }
        });
        binding.buttonSpirometer.setOnClickListener((v)->{
            if(examRoomPatientEntryResponse.isSpirometerEnabled()) {
                selfExamFragment.onClickId(R.id.buttonSpirometer);
                dismiss();
            }
        });
        binding.buttonRespiratory.setOnClickListener((v)->{
            if(examRoomPatientEntryResponse.isRespiratoryEnabled()) {
                selfExamFragment.onClickId(R.id.buttonRespiratory);
                dismiss();
            }
        });
        binding.buttonHeight.setOnClickListener((v)->{
            if(examRoomPatientEntryResponse.isHeightScaleEnabled()) {
                selfExamFragment.onClickId(R.id.buttonHeight);
                dismiss();
            }
        });
        binding.buttonPainLevel.setOnClickListener((v)->{
            if(examRoomPatientEntryResponse.isPainLevelEnabled()) {
                selfExamFragment.onClickId(R.id.buttonPainLevel);
                dismiss();
            }
        });
        binding.buttonQtMedical.setOnClickListener((v)->{
            if(examRoomPatientEntryResponse.isQtMedicalEcgEnabled()) {
                selfExamFragment.onClickId(R.id.buttonQtMedical);
                dismiss();
            }
        });
        binding.buttonWaistSize.setOnClickListener((v) -> {
            if (examRoomPatientEntryResponse.isWaistSizeEnabled()) {
                selfExamFragment.onClickId(R.id.buttonWaistSize);
                dismiss();
            }
        });
        binding.buttonGlucoseToleranceTest.setOnClickListener((v) -> {
            if (examRoomPatientEntryResponse.isGlucoseToleranceTestEnabled()) {
                selfExamFragment.onClickId(R.id.buttonGlucoseToleranceTest);
                dismiss();
            }
        });
        binding.buttonCholesterol.setOnClickListener((v) -> {
            if(examRoomPatientEntryResponse.isCholesterolEnabled()) {
                selfExamFragment.onClickId(R.id.buttonCholesterol);
                dismiss();
            }
        });
        binding.buttonLabNotes.setOnClickListener((v) -> {
            if(examRoomPatientEntryResponse.isLabNotesEnabled()) {
                selfExamFragment.onClickId(R.id.buttonLabNotes);
                dismiss();
            }
        });
        if(binding.buttonHome != null) {
            binding.buttonHome.setOnClickListener((v) -> {
                dismiss();
                selfExamFragment.onClickId(R.id.buttonHome);
                //dismiss();
            });
        }

        if(binding.buttonSummary != null) {
            binding.buttonSummary.setOnClickListener((v) -> {
                selfExamFragment.onClickId(R.id.buttonSummary);
                dismiss();
            });
        }

        if(binding.buttonInvite != null) {
            binding.buttonInvite.setOnClickListener((v) -> {
                selfExamFragment.onClickId(R.id.buttonInvite);
                dismiss();
            });
        }

        if(getContext().getResources().getBoolean(R.bool.isPhone)) {
            if (UtilityManager.examType != ExamType.PCC_EXAM && UtilityManager.examType != ExamType.ON_SITE)
                binding.buttonInvite.setVisibility(View.INVISIBLE);
        }
    }

    @Override
    public void onStart()
    {
        super.onStart();
        Dialog dialog = this;
        if (dialog != null && getContext().getResources().getBoolean(R.bool.isPhone)) {
            int width = ViewGroup.LayoutParams.MATCH_PARENT;
            int height = ViewGroup.LayoutParams.WRAP_CONTENT;
            dialog.getWindow().setLayout(width, height);
        }
    }

}
