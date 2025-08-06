package com.medwand.clientapp.ui.fragments.settings;

import android.content.Context;
import android.database.ContentObserver;
import android.media.AudioManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.SeekBar;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.navigation.Navigation;

import com.medwand.clientapp.BuildConfig;
import com.medwand.clientapp.R;
import com.medwand.clientapp.databinding.FragmentSettingAudioVideoBinding;
import com.medwand.clientapp.model.MWSettings;
import com.medwand.clientapp.ui.fragments.BasicFragment;
import com.medwand.clientapp.utility.UtilityManager;

/**
 * Created by Yadrian Serrano Garcia on 6/8/21
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class SettingAudioVideoFragment extends BasicFragment implements View.OnClickListener, SeekBar.OnSeekBarChangeListener{

    FragmentSettingAudioVideoBinding binding;
    private SettingsContentObserver settingsContentObserver;
    private AudioManager audioManager;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentSettingAudioVideoBinding.inflate(inflater, container, false);

        initView();
        return binding.getRoot();
    }

    @Override
    public void initView() {
        super.initView();

        binding.setAppVersion(getString(R.string.appVersionTxt, BuildConfig.VERSION_NAME)); //UtilityManager.getEnvironmentName()

        audioManager = (AudioManager) getContext().getSystemService(Context.AUDIO_SERVICE);

        binding.setMwSettings(UtilityManager.getMWSettings());

        binding.buttonCancel.setOnClickListener(this);
        binding.buttonSave.setOnClickListener(this);

        AudioManager audioManager = (AudioManager) getContext().getSystemService(Context.AUDIO_SERVICE);

        binding.seekBarConferenceVolume.setMax(audioManager.getStreamMaxVolume(AudioManager.STREAM_VOICE_CALL));
        binding.seekBarStethoscopeVolume.setMax(audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC));

        int conferenceVolume = audioManager.getStreamVolume(AudioManager.STREAM_VOICE_CALL);
        int stethoscopeVolume = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC);
        binding.seekBarStethoscopeVolume.setProgress(stethoscopeVolume);
        binding.seekBarConferenceVolume.setProgress(conferenceVolume);

        binding.seekBarConferenceVolume.setOnSeekBarChangeListener(this);
        binding.seekBarStethoscopeVolume.setOnSeekBarChangeListener(this);

        settingsContentObserver = new SettingAudioVideoFragment.SettingsContentObserver(getContext(), new Handler(Looper.getMainLooper()));

        if(UtilityManager.getMWSettings().isHardwareButtonSetStethoscope()){
            getActivity().setVolumeControlStream(AudioManager.STREAM_MUSIC);
//            setVolumeControlStream(AudioManager.STREAM_MUSIC);
        }else{
            getActivity().setVolumeControlStream(AudioManager.STREAM_VOICE_CALL);
//            setVolumeControlStream(AudioManager.STREAM_VOICE_CALL);
        }

        binding.switchHardwareButton.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean checkedStethoscope) {
                if (checkedStethoscope) getActivity().setVolumeControlStream(AudioManager.STREAM_MUSIC);
                else getActivity().setVolumeControlStream(AudioManager.STREAM_VOICE_CALL);
            }
        });


        binding.switchHardwareButton.setChecked(UtilityManager.getMWSettings().isHardwareButtonSetStethoscope());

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
                binding.seekBarStethoscopeVolume.setOnSeekBarChangeListener(SettingAudioVideoFragment.this);
            }
            if(currentVolumeConference != binding.seekBarConferenceVolume.getProgress()) {
                binding.seekBarConferenceVolume.setOnSeekBarChangeListener(null);
                binding.seekBarConferenceVolume.setProgress(currentVolumeConference);
                binding.seekBarConferenceVolume.setOnSeekBarChangeListener(SettingAudioVideoFragment.this);
            }
        }
    }

    @Override
    public void onStart() {
        super.onStart();
        getContext().getContentResolver().registerContentObserver(android.provider.Settings.System.CONTENT_URI, true, settingsContentObserver);
    }

    @Override
    public void onStop() {
        super.onStop();
        getContext().getContentResolver().unregisterContentObserver(settingsContentObserver);
    }

    @Override
    public View getCurrentView() {
        return binding.getRoot();
    }

    @Override
    public void onClick(View view) {
        switch (view.getId()){
            case R.id.buttonCancel:{
                Navigation.findNavController(requireView()).navigateUp();
                break;
            }
            case R.id.buttonSave:{
                MWSettings mwSettings = UtilityManager.getMWSettings();
                mwSettings.setHardwareButtonSetStethoscope(binding.switchHardwareButton.isChecked());
                UtilityManager.setMWSettings(mwSettings);

                UtilityManager.updateVolumeControlPreferene(getActivity());

                Navigation.findNavController(requireView()).navigateUp();
                break;
            }
        }
    }

    @Override
    public void onPause() {
        super.onPause();
//        UtilityManager.setMWSettings(new MWSettings(binding.switchHome.isChecked(), binding.switchTemperature.isChecked(), binding.switchStethoscope.isChecked(), binding.switchTemperatureScale.isChecked()));
    }

}