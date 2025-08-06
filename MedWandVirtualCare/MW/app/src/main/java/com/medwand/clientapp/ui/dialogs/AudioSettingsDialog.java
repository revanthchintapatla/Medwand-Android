package com.medwand.clientapp.ui.dialogs;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.database.ContentObserver;
import android.graphics.drawable.ColorDrawable;
import android.media.AudioManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.Window;
import android.widget.CompoundButton;
import android.widget.SeekBar;

import androidx.annotation.NonNull;

import com.medwand.clientapp.R;
import com.medwand.clientapp.databinding.DialogAudioSettingsBinding;
import com.medwand.clientapp.model.MWSettings;
import com.medwand.clientapp.utility.UtilityManager;

/**
 * Created by Yadrian Serrano Garcia on 10/20/22
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class AudioSettingsDialog extends Dialog implements SeekBar.OnSeekBarChangeListener {
    private Activity activity;
    private DialogAudioSettingsBinding binding;
    private SettingsContentObserver settingsContentObserver;
    private AudioManager audioManager;

    public AudioSettingsDialog(@NonNull Activity activity) {
        super(activity);
        this.activity = activity;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));

        audioManager = (AudioManager) getContext().getSystemService(Context.AUDIO_SERVICE);

        requestWindowFeature(Window.FEATURE_NO_TITLE);

        setCanceledOnTouchOutside(false);

        binding = DialogAudioSettingsBinding.inflate(getLayoutInflater(), null, false);
        setContentView(binding.getRoot());

        settingsContentObserver = new SettingsContentObserver(getContext(), new Handler(Looper.getMainLooper()));

        if(UtilityManager.getMWSettings().isHardwareButtonSetStethoscope()){
            activity.setVolumeControlStream(AudioManager.STREAM_MUSIC);
            setVolumeControlStream(AudioManager.STREAM_MUSIC);
        }else{
            activity.setVolumeControlStream(AudioManager.STREAM_VOICE_CALL);
            setVolumeControlStream(AudioManager.STREAM_VOICE_CALL);
        }

        binding.buttonPositive.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                MWSettings mwSettings = UtilityManager.getMWSettings();
                mwSettings.setHardwareButtonSetStethoscope(binding.switchHardwareButton.isChecked());
                UtilityManager.setMWSettings(mwSettings);

                UtilityManager.updateVolumeControlPreferene(activity);

                dismiss();
            }
        });

        binding.buttonNegative.setOnClickListener((v)->{
            UtilityManager.updateVolumeControlPreferene(activity);
            dismiss();
        });

        binding.switchHardwareButton.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean checkedStethoscope) {
                if(checkedStethoscope){
                    activity.setVolumeControlStream(AudioManager.STREAM_MUSIC);
                    setVolumeControlStream(AudioManager.STREAM_MUSIC);
                }else{
                    activity.setVolumeControlStream(AudioManager.STREAM_VOICE_CALL);
                    setVolumeControlStream(AudioManager.STREAM_VOICE_CALL);
                }
            }
        });

        binding.switchHardwareButton.setChecked(UtilityManager.getMWSettings().isHardwareButtonSetStethoscope());

        initView();
    }

    public void initView(){
        AudioManager audioManager = (AudioManager) getContext().getSystemService(Context.AUDIO_SERVICE);

        binding.seekBarConferenceVolume.setMax(audioManager.getStreamMaxVolume(AudioManager.STREAM_VOICE_CALL));
        binding.seekBarStethoscopeVolume.setMax(audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC));

        int conferenceVolume = audioManager.getStreamVolume(AudioManager.STREAM_VOICE_CALL);
        int stethoscopeVolume = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC);
        binding.seekBarStethoscopeVolume.setProgress(stethoscopeVolume);
        binding.seekBarConferenceVolume.setProgress(conferenceVolume);

        binding.seekBarConferenceVolume.setOnSeekBarChangeListener(this);
        binding.seekBarStethoscopeVolume.setOnSeekBarChangeListener(this);

    }

    @Override
    public void onProgressChanged(SeekBar seekBar, int progress, boolean b) {

        switch (seekBar.getId()){
            case R.id.seekBarConferenceVolume:
                this.audioManager.setStreamVolume(AudioManager.STREAM_VOICE_CALL, progress, 0);
                break;
            case R.id.seekBarStethoscopeVolume:
                this.audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, progress, 0);
                break;
        }
    }

    @Override
    public void onStartTrackingTouch(SeekBar seekBar) {

    }

    @Override
    public void onStopTrackingTouch(SeekBar seekBar) {

    }

    public class SettingsContentObserver extends ContentObserver {
        private AudioManager audioManager;

        public SettingsContentObserver(Context context, Handler handler) {
            super(handler);
            audioManager = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
        }

        @Override
        public boolean deliverSelfNotifications() {
            return false;
        }

        @Override
        public void onChange(boolean selfChange) {
            int currentVolumeStethoscope = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC);
            int currentVolumeConference = audioManager.getStreamVolume(AudioManager.STREAM_VOICE_CALL);

            if(currentVolumeStethoscope != binding.seekBarStethoscopeVolume.getProgress()) {
                binding.seekBarStethoscopeVolume.setOnSeekBarChangeListener(null);
                binding.seekBarStethoscopeVolume.setProgress(currentVolumeStethoscope);
                binding.seekBarStethoscopeVolume.setOnSeekBarChangeListener(AudioSettingsDialog.this);
            }
            if(currentVolumeConference != binding.seekBarConferenceVolume.getProgress()) {
                binding.seekBarConferenceVolume.setOnSeekBarChangeListener(null);
                binding.seekBarConferenceVolume.setProgress(currentVolumeConference);
                binding.seekBarConferenceVolume.setOnSeekBarChangeListener(AudioSettingsDialog.this);
            }
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        getContext().getContentResolver().registerContentObserver(android.provider.Settings.System.CONTENT_URI, true, settingsContentObserver);
    }

    @Override
    protected void onStop() {
        super.onStop();
        getContext().getContentResolver().unregisterContentObserver(settingsContentObserver);
    }
}
