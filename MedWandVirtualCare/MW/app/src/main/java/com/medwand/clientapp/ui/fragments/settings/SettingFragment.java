package com.medwand.clientapp.ui.fragments.settings;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.navigation.Navigation;

import com.medwand.clientapp.BuildConfig;
import com.medwand.clientapp.R;
import com.medwand.clientapp.databinding.FragmentSettingBinding;
import com.medwand.clientapp.ui.fragments.BasicFragment;
import com.medwand.clientapp.utility.UtilityManager;

/**
 * Created by Yadrian Serrano Garcia on 6/8/21
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class SettingFragment extends BasicFragment implements View.OnClickListener {

    FragmentSettingBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentSettingBinding.inflate(inflater, container, false);

        initView();
        return binding.getRoot();
    }

    @Override
    public void initView() {
        super.initView();

        binding.setMwSettings(UtilityManager.getMWSettings());

        binding.buttonCancel.setOnClickListener(this);

        binding.buttonHelpSystem.setOnClickListener(this);
        binding.buttonAudioVideo.setOnClickListener(this);
        binding.buttonTaskBar.setOnClickListener(this);
        binding.buttonUnitScale.setOnClickListener(this);

        binding.setAppVersion(getString(R.string.appVersionTxt, BuildConfig.VERSION_NAME)); //UtilityManager.getEnvironmentName()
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
            case R.id.buttonHelpSystem:{
                Navigation.findNavController(binding.getRoot()).navigate(SettingFragmentDirections.actionSettingFragmentToSettingHelpSystemFragment());
                break;
            }
            case R.id.buttonAudioVideo:{
                Navigation.findNavController(binding.getRoot()).navigate(SettingFragmentDirections.actionSettingFragmentToSettingAudioVideoFragment());
                break;
            }
            case R.id.buttonTaskBar:{
                Navigation.findNavController(binding.getRoot()).navigate(SettingFragmentDirections.actionSettingFragmentToSettingTaskBarFragment());
                break;
            }
            case R.id.buttonUnitScale:{
                Navigation.findNavController(binding.getRoot()).navigate(SettingFragmentDirections.actionSettingFragmentToSettingUnitScaleFragment());
                break;
            }
        }
    }

    @Override
    public void onPause() {
        super.onPause();
    }

}