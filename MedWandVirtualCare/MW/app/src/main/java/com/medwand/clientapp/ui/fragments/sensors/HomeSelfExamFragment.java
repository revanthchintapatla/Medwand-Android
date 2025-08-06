package com.medwand.clientapp.ui.fragments.sensors;

import android.content.Intent;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.Observer;
import androidx.navigation.Navigation;

import com.medwand.clientapp.BuildConfig;
import com.medwand.clientapp.R;
import com.medwand.clientapp.databinding.FragmentHomeSelfExamBinding;
import com.medwand.clientapp.model.response.ExamRoomCheckInResponse;
import com.medwand.clientapp.model.ExamType;
import com.medwand.clientapp.model.PatientRecord;
import com.medwand.clientapp.ui.dialogs.AboutDialogFragment;
import com.medwand.clientapp.utility.UtilityManager;

import java.util.Calendar;
import java.util.Date;

/**
 * Created by Yadrian Serrano Garcia on 8/8/20
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class HomeSelfExamFragment extends BaseExamFragment {

    private FragmentHomeSelfExamBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentHomeSelfExamBinding.inflate(inflater, container, false);

        binding.setIsRemoteExam(isRemoteExam);

        initView();

        return binding.getRoot();
    }

    @Override
    public void initView() {
        super.initView();

        if(getResources().getBoolean(R.bool.isPhone)){
            binding.textViewSelectOption.setText(R.string.select_the_exam_phone);
        }
        else
            binding.textViewSelectOption.setText(R.string.select_the_exam);

        binding.videoView.setVideoURI(Uri.parse("android.resource://" + getContext().getPackageName() + "/" + R.raw.video_introduction_new));
        // startPlayingVideo(!getResources().getBoolean(R.bool.isPhone) && (UtilityManager.examType == ExamType.PATIENT || UtilityManager.examType == ExamType.DEMO_MODE) && UtilityManager.getMWSettings().isAutoPlayVideoHome());
        boolean isDialogShowing = medWandViewModel.isSelectSensorDialogShowing;
        startPlayingVideo((UtilityManager.examType == ExamType.PATIENT || UtilityManager.examType == ExamType.DEMO_MODE) && UtilityManager.getMWSettings().isAutoPlayVideoHome() && !isDialogShowing);

        binding.videoView.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
            @Override
            public void onCompletion(MediaPlayer mediaPlayer) {
                binding.buttonPlayVideo.setText(getString(R.string.play_video));
                if (UtilityManager.getMWSettings().isAutoPlayVideoHome() && selfExamFragment != null)
                    selfExamFragment.onClickId(R.id.buttonSensors);
            }
        });

        binding.buttonPlayVideo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(binding.buttonPlayVideo.getText().toString().equalsIgnoreCase(getString(R.string.pause_video))){
                    startPlayingVideo(false);
                }else {
                    startPlayingVideo(true);
                }
            }
        });

        if(UtilityManager.examType == ExamType.REMOTE || UtilityManager.examType == ExamType.ON_SITE || UtilityManager.examType == ExamType.PCC_EXAM){
            initRemoteAndOnsiteExam();
        }

        binding.buttonVideoSettings.setOnClickListener((v)->{
            startPlayingVideo(false);
//            CustomFullScreenDialog customAlertDialog = new CustomFullScreenDialog(getActivity(), "", new SettingFragment(), (v1)->{
//
//            }, true);
//            customAlertDialog.show( ((AppCompatActivity)getActivity()).getSupportFragmentManager(),"dialog");
            Navigation.findNavController(requireView()).navigate(SelfExamFragmentDirections.actionSelfExamFragmentToSettingFragment(true));
        });

        binding.textPrivacyPolicy.setOnClickListener((v)->{
            Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://medwand.com/legal.html#privacypol"));
            startActivity(browserIntent);
        });

        binding.buttonAbout.setOnClickListener((v -> {
            AboutDialogFragment aboutDialogFragment = new AboutDialogFragment(getActivity());
            aboutDialogFragment.show();
        }));

        binding.setAppVersion(getString(R.string.appVersionTxt2, getString(R.string.virtual_care),  BuildConfig.VERSION_NAME));//UtilityManager.getEnvironmentName()
    }

    public void initRemoteAndOnsiteExam(){
        ExamRoomCheckInResponse examRoomCheckInResponse = medWandViewModel.getExamRoomCheckInResponseData().getValue();
        binding.setCustomerName(examRoomCheckInResponse.getCustomerName());
        binding.setDoctorName(examRoomCheckInResponse.getDoctorName());
        binding.setPatientName(examRoomCheckInResponse.getPatientName());
    }

    public void startPlayingVideo(boolean start){
        if(start) {
            binding.videoView.start();
            binding.buttonPlayVideo.setText(getString(R.string.pause_video));
        }else{
            binding.videoView.pause();
            binding.buttonPlayVideo.setText(getString(R.string.play_video));
        }
    }

    @Override
    public View getCurrentView() {
        return binding.getRoot();
    }

    @Override
    public void onResume() {
        super.onResume();

        if(selfExamFragment != null)
            selfExamFragment.updateLoadingPage(false);

        if(UtilityManager.examType == ExamType.REMOTE || UtilityManager.examType == ExamType.ON_SITE || UtilityManager.examType == ExamType.PCC_EXAM)
            processTimer();
        // Stop Navigation Lock
        if (selfExamFragment != null && !isRemoteExam()) selfExamFragment.stopNavigationLock();
        // Show select sensor dialog if needed
        if (selfExamFragment != null && selfExamFragment.shouldShowSelectSensorDialog) {
            selfExamFragment.onClickId(R.id.buttonSensors);
            selfExamFragment.shouldShowSelectSensorDialog = false;
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        medWandViewModel.stopTimerExam();
    }

    public void processTimer(){
        medWandViewModel.getExamStartTimeData().observe(getViewLifecycleOwner(), new Observer<Long>() {
            @Override
            public void onChanged(Long aLong) {
                Date todayNow = Calendar.getInstance().getTime();

                binding.setCurrentDateTxt(UtilityManager.formatDate(todayNow));

                PatientRecord patientRecord = examRecordViewModel.getPatientRecord();
                long durationInMinutes = 0;
                if(patientRecord != null){
                    durationInMinutes = (todayNow.getTime() - patientRecord.getDateStarted().getTime()) / 1000;
                    durationInMinutes = durationInMinutes / 60; //converting the seconds to minutes;
                }

                binding.setExamDuration((int)durationInMinutes);
            }
        });
        medWandViewModel.startTimerExam();
    }
}
