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
import com.medwand.clientapp.databinding.FragmentHelpSystemSettingBinding;
import com.medwand.clientapp.databinding.FragmentSettingBinding;
import com.medwand.clientapp.model.ExamType;
import com.medwand.clientapp.model.MWSettings;
import com.medwand.clientapp.ui.fragments.BasicFragment;
import com.medwand.clientapp.utility.UtilityManager;

/**
 * Created by Yadrian Serrano Garcia on 6/8/21
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class SettingHelpSystemFragment extends BasicFragment implements View.OnClickListener {

    FragmentHelpSystemSettingBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentHelpSystemSettingBinding.inflate(inflater, container, false);

        initView();
        return binding.getRoot();
    }

    @Override
    public void initView() {
        super.initView();

        binding.setAppVersion(getString(R.string.appVersionTxt, BuildConfig.VERSION_NAME)); //UtilityManager.getEnvironmentName()

        binding.setMwSettings(UtilityManager.getMWSettings());

        binding.buttonCancel.setOnClickListener(this);
        binding.buttonSave.setOnClickListener(this);

        boolean showButtons =  true;
//        if(getArguments() != null)
//            showButtons = SettingFragmentArgs.fromBundle(getArguments()).getShowButtons();

        binding.setShowButton(showButtons);

    }

    @Override
    public View getCurrentView() {
        return binding.getRoot();
    }

    @Override
    public void onResume() {
        super.onResume();

        binding.setMwSettings(UtilityManager.getMWSettings());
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
                mwSettings.setAutoPlayVideoHome(binding.switchHome.isChecked());
                mwSettings.setAutoPlayVideoTemperature(binding.switchTemperature.isChecked());
                mwSettings.setAutoPlayVideoStethoscope(binding.switchStethoscope.isChecked());
                mwSettings.setShowHelpInstructions(binding.switchHelpInstructions.isChecked());
                UtilityManager.setMWSettings(mwSettings);
                Navigation.findNavController(requireView()).navigateUp();
                break;
            }
        }
    }

    @Override
    public void onPause() {
        super.onPause();
    }

}