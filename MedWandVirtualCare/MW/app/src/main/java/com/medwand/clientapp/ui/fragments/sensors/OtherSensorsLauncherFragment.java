package com.medwand.clientapp.ui.fragments.sensors;

import android.content.DialogInterface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.medwand.clientapp.databinding.FragmentOtherSensorsLauncherBinding;
import com.medwand.clientapp.model.BleDeviceType;
import com.medwand.clientapp.ui.dialogs.BleDeviceChoiceDialog;

/**
 * Created by Yadrian Serrano Garcia on 02/10/23
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class OtherSensorsLauncherFragment extends BaseExamFragment{
    private FragmentOtherSensorsLauncherBinding binding;
    private BleDeviceType bleDeviceType;
    BleDeviceChoiceDialog bleDeviceChoiceDialog;

    public OtherSensorsLauncherFragment(BleDeviceType bleDeviceType) {
        this.bleDeviceType = bleDeviceType;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentOtherSensorsLauncherBinding.inflate(inflater, container, false);
        initView();
        return binding.getRoot();
    }

    @Override
    public void initView() {
        super.initView();
        bleDeviceChoiceDialog = new BleDeviceChoiceDialog(getActivity(), bleDeviceType, selfExamFragment);
        bleDeviceChoiceDialog.setOnDismissListener(dialog -> bleDeviceChoiceDialog = null);
        bleDeviceChoiceDialog.show();
        binding.buttonStart.setOnClickListener((v)-> bleDeviceChoiceDialog.show());
    }

    @Override
    public void onResume() {
        super.onResume();
//        BleDeviceChoiceDialog bleDeviceChoiceDialog = new BleDeviceChoiceDialog(getActivity(), bleDeviceType, selfExamFragment);
//        bleDeviceChoiceDialog.show();
    }

    @Override
    public View getCurrentView() {
        return binding.getRoot();
    }

    public void setBleDeviceType(BleDeviceType bleDeviceType) {
        this.bleDeviceType = bleDeviceType;
    }

    public BleDeviceType getBleDeviceType() {
        return bleDeviceType;
    }

    @Override
    public void onStop() {
        if (bleDeviceChoiceDialog != null) bleDeviceChoiceDialog.dismiss();
        super.onStop();
    }
}
