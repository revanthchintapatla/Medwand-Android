package com.medwand.clientapp.ui.fragments.remoteexam;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.RelativeLayout;
import android.widget.Spinner;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.Observer;

import com.medwand.clientapp.data.RemoteExamViewModel;
import com.medwand.clientapp.databinding.VideoFragmentBinding;
import com.medwand.clientapp.liveswitch.LiveSwitch;
import com.medwand.clientapp.model.IceLinkMessage;
import com.medwand.clientapp.ui.dialogs.AudioSettingsDialog;
import com.medwand.clientapp.ui.fragments.BasicFragment;

import java.util.List;

/**
 * Created by Yadrian Serrano Garcia on 6/26/21
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class VideoFragment extends BasicFragment implements View.OnClickListener, Observer<List<IceLinkMessage>>, LiveSwitch.OnReceivedTextListener {

    private VideoFragmentBinding binding;

    private RemoteExamViewModel remoteExamViewModel;
    private boolean initializingCameraSelection;
    private boolean localMediaStarted;
    private boolean userPreferenceMicMuted;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = VideoFragmentBinding.inflate(inflater, container, false);

        initView();

        return binding.getRoot();
    }

    @Override
    public void initView() {
        initializingCameraSelection = true;

        userPreferenceMicMuted = false;
        binding.setIsMicMute(false);
        binding.setIsSpeakerMute(false);
        binding.setIsCameraMute(false);

        binding.imageViewMuteSwitch.setOnClickListener((v)->{
            binding.setIsMicMute(!binding.getIsMicMute());
            userPreferenceMicMuted = binding.getIsMicMute();
            remoteExamViewModel.muteMic(binding.getIsMicMute());
        });

        binding.imageViewMuteSpeaker.setOnClickListener((v)->{
            binding.setIsSpeakerMute(!binding.getIsSpeakerMute());
            remoteExamViewModel.muteSpeaker(binding.getIsSpeakerMute());
        });
//        binding.imageViewVolumeSettings.setOnClickListener((v)->{
//            AudioSettingsDialog audioSettingsDialog = new AudioSettingsDialog(getActivity());
//            audioSettingsDialog.show();
//        });

        binding.imageViewMuteCamera.setOnClickListener((v)->{
            binding.setIsCameraMute(!binding.getIsCameraMute());
            remoteExamViewModel.muteCamera(binding.getIsCameraMute());
        });

        binding.buttonJoinConference.setOnClickListener(this);
    }

    @Override
    public View getCurrentView() {
        return binding.getRoot();
    }

    @Override
    public void onReceivedText(String name, String message) {

    }

    @Override
    public void onPeerJoined(String name) {

    }

    @Override
    public void onPeerLeft(String name) {

    }

    @Override
    public void onClientRegistered() {

    }

    @Override
    public void onClientUnregistered() {

    }

    @Override
    public void onClick(View view) {

        if(view.getId() == binding.buttonJoinConference.getId()) {
            binding.buttonJoinConference.setVisibility(View.GONE);
            remoteExamViewModel.getLiveSwitch().joinTheConference();
        }

    }

    @Override
    public void onChanged(List<IceLinkMessage> iceLinkMessages) {

    }

    public void setRemoteExamViewModel(RemoteExamViewModel remoteExamViewModel) {
        this.remoteExamViewModel = remoteExamViewModel;
    }

    public Spinner getSpinnerCameraSelection() {
        return binding.spinnerCameraSelection;
    }

    public RelativeLayout getVideoContainer() {
        return binding.videoContainer;
    }

    public void addRemoteView(FrameLayout frameLayout) {
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
        );

        // Calculate the aspect ratio of the parent RelativeLayout
        int parentWidth = binding.videoContainerRemote.getWidth();
        int parentHeight = binding.videoContainerRemote.getHeight();
        float aspectRatio = (float) parentWidth / parentHeight;

        // Calculate and set the dimensions to maintain the aspect ratio
        if (aspectRatio > 0) {
            if (parentWidth > parentHeight) {
                params.width = (int) (parentHeight * aspectRatio);
            } else {
                params.height = (int) (parentWidth / aspectRatio);
            }
        }

//        Drawable roundedDrawable = ContextCompat.getDrawable(getContext(), R.drawable.background_with_round_border);*/

        frameLayout.setLayoutParams(params);

        binding.videoContainerRemote.addView(frameLayout);
    }
}
