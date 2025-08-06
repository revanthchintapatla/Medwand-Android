package com.medwand.clientapp.ui.fragments.summary;

import android.media.MediaMetadataRetriever;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.SeekBar;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.medwand.clientapp.databinding.FragmentStethoscopeRecordBinding;
import com.medwand.clientapp.databinding.LayoutAudioItemBinding;
import com.medwand.clientapp.model.MWRecord;
import com.medwand.clientapp.R;
import com.medwand.clientapp.ui.fragments.sensors.BaseExamFragment;
import com.medwand.clientapp.utility.UtilityManager;

/**
 * Created by Yadrian Serrano Garcia on 8/31/20
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class StethoscopeRecordFragment extends BaseExamFragment implements SeekBar.OnSeekBarChangeListener {

    private FragmentStethoscopeRecordBinding binding;
    private MediaPlayer mediaPlayer;
    private LayoutAudioItemBinding playingAudioItem;
    private boolean isPlayingThreadLive;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentStethoscopeRecordBinding.inflate(inflater, container, false);

        initView();
        return binding.getRoot();
    }

    @Override
    public void initView() {
        super.initView();
        updateListRecorded();

    }

    public void startPlayThread(){

        if(isPlayingThreadLive) return;

        new Thread(()->{
            isPlayingThreadLive = true;
            while (isPlayingThreadLive){
                if(mediaPlayer != null && playingAudioItem != null){
                    int position = mediaPlayer.getCurrentPosition();// / 1000;
                    getActivity().runOnUiThread(()->{
                        playingAudioItem.seekBarProgress.setProgress(position);
                    });
                    try{Thread.sleep(100);}catch (Exception ex){}
                }
            }
        }).start();
    }



    public void updateListRecorded(){
        binding.layoutStethoscopeContainer.removeAllViews();
        binding.setRecordsAvailable(false);
        if(examRecordViewModel != null && examRecordViewModel.getPatientRecord() != null && examRecordViewModel.getPatientRecord().getStethoscopeRecords() != null && examRecordViewModel.getPatientRecord().getStethoscopeRecords().size() > 0){

            for (int i = 0; i < examRecordViewModel.getPatientRecord().getStethoscopeRecords().size(); i++) {
                MWRecord<String> mwRecord = examRecordViewModel.getPatientRecord().getStethoscopeRecords().get(i);
                addAudioRecordedView(mwRecord.getData(), i + 1 < examRecordViewModel.getPatientRecord().getStethoscopeRecords().size(), mwRecord.getMode() + " " + String.format("%03d", Integer.parseInt(mwRecord.getId())), i);
            }
            binding.setRecordsAvailable(examRecordViewModel.getPatientRecord().getStethoscopeRecords().size() > 0);
        }

    }

    public void addAudioRecordedView(String path, boolean isNotTheLastOne, String filterName, int position){
        LayoutAudioItemBinding layoutAudioItemBinding = LayoutAudioItemBinding.inflate(getLayoutInflater(), null, false);
        layoutAudioItemBinding.setAudioPath(path);
        layoutAudioItemBinding.setShowDivider(isNotTheLastOne);
        layoutAudioItemBinding.setAudioTime(getDuration(path));
        layoutAudioItemBinding.seekBarProgress.setEnabled(false);
        layoutAudioItemBinding.setFilterName(filterName);
        layoutAudioItemBinding.imageViewPlayButton.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean checked) {
                if (mediaPlayer != null) {
                    mediaPlayer.stop();
                }
                if(playingAudioItem != null && playingAudioItem != layoutAudioItemBinding) {
                    playingAudioItem.imageViewPlayButton.setChecked(false);
                    playingAudioItem.seekBarProgress.setEnabled(false);
                }
                if(checked) {
                    mediaPlayer = MediaPlayer.create(getContext(), Uri.parse(path));
                    layoutAudioItemBinding.seekBarProgress.setEnabled(true);
                    layoutAudioItemBinding.seekBarProgress.setMax(mediaPlayer.getDuration());
                    startPlayThread();
                    mediaPlayer.start();
                    playingAudioItem = layoutAudioItemBinding;
                    mediaPlayer.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
                        @Override
                        public void onCompletion(MediaPlayer mediaPlayer) {
                            layoutAudioItemBinding.imageViewPlayButton.setChecked(false);
                            layoutAudioItemBinding.seekBarProgress.setEnabled(false);
                            isPlayingThreadLive = false;
                        }
                    });
                    layoutAudioItemBinding.seekBarProgress.setOnSeekBarChangeListener(StethoscopeRecordFragment.this);
                }
            }
        });

        layoutAudioItemBinding.buttonDelete.setOnClickListener((v)->{

            UtilityManager.showDeleteConfirmationDialog(getActivity(), (v1)->{
                if(examRecordViewModel != null){
                    examRecordViewModel.deleteStethoscopeRecord(position);
                }
                updateListRecorded();
            }, getString(R.string.are_you_sure_delete_recording));
        });
//        setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                if(mediaPlayer != null) {
//                    mediaPlayer.stop();
//                }
//
//                mediaPlayer = MediaPlayer.create(getContext(), Uri.parse(path));
//                mediaPlayer.start();
//            }
//        });
        binding.layoutStethoscopeContainer.addView(layoutAudioItemBinding.getRoot());
    }

    public String getDuration(String path) {
        MediaMetadataRetriever mediaMetadataRetriever = new MediaMetadataRetriever();
        mediaMetadataRetriever.setDataSource(path);
        String durationStr = mediaMetadataRetriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION);
        return UtilityManager.formatAudioTime(Long.parseLong(durationStr));
    }

    @Override
    public void onDetach() {
        super.onDetach();
        if(mediaPlayer != null)
            mediaPlayer.stop();
        isPlayingThreadLive = false;
    }

    @Override
    public View getCurrentView() {
        return binding.getRoot();
    }

    @Override
    public void onProgressChanged(SeekBar seekBar, int progress, boolean userChanged) {
        if(mediaPlayer != null && userChanged){
            mediaPlayer.seekTo(progress);
        }
    }

    @Override
    public void onStartTrackingTouch(SeekBar seekBar) {

    }

    @Override
    public void onStopTrackingTouch(SeekBar seekBar) {

    }
}
