package com.medwand.clientapp.ui.fragments.sensors;

import android.view.View;
import android.widget.SeekBar;

import com.medwand.clientapp.R;
import com.medwand.clientapp.utility.UtilityManager;

/**
 * Created by Yadrian Serrano Garcia on 5/7/20
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class CameraFragment extends BaseCameraFragment {

    @Override
    public void initView() {
        super.initView();

        binding.buttonWhiteLed.setOnClickListener(this);
        binding.seekBarWhiteLed.setOnSeekBarChangeListener(this);
        binding.setIsIRCamera(false);
    }

    @Override
    public void onClick(View v) {
        super.onClick(v);

        boolean addTimer = false;
        switch (v.getId()) {
            case R.id.buttonWhiteLed:
                handler.removeCallbacksAndMessages(null);
                if (binding.getWhiteLedActive()) {
                    binding.setWhiteLedActive(false);
                } else {
                    deselectControlButtons();
                    binding.setWhiteLedActive(true);
                    addTimer = true;
                }
                break;
        }
        if (addTimer)
            addTimerToControlButtons();
    }

    @Override
    public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
        super.onProgressChanged(seekBar, progress, fromUser);
        switch (seekBar.getId()) {
            case R.id.seekBarWhiteLed:
//                try {
//                    if(UtilityManager.medWandCommV2 != null)
//                        UtilityManager.medWandCommV2.LedWhiteIntensity(seekBar.getProgress());
//                } catch (Exception e) {
//                    e.printStackTrace();
//                }
                medWandSession.setLedWhiteIntensity(seekBar.getProgress());
                break;
        }
    }

    public void setLedWhiteIntensity(int value) {
        medWandSession.setLedWhiteIntensity(value);
    }

    @Override
    public void deselectControlButtons() {
        super.deselectControlButtons();
        binding.setWhiteLedActive(false);
    }

    @Override
    public void onResume() {
        super.onResume();
    }

}
