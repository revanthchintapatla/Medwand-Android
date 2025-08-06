package com.medwand.clientapp.ui.fragments.sensors;

import android.view.View;
import android.widget.SeekBar;

import com.medwand.clientapp.R;

/**
 * Created by Yadrian Serrano Garcia on 5/7/20
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class IRCameraFragment extends BaseCameraFragment {
    @Override
    public void initView() {
        super.initView();

        binding.buttonIrLed.setOnClickListener(this);
        binding.seekBarIRLed.setOnSeekBarChangeListener(this);
        binding.setIsIRCamera(true);
    }

    @Override
    public void onClick(View v) {
        super.onClick(v);

        boolean addTimer = false;
        switch (v.getId()){
            case R.id.buttonIrLed:
                handler.removeCallbacksAndMessages(null);
                if(binding.getIrLedActive()) {
                    binding.setIrLedActive(false);
                }else {
                    deselectControlButtons();
                    binding.setIrLedActive(true);
                    addTimer = true;
                }
                break;
        }

        if(addTimer)
            addTimerToControlButtons();
    }

    @Override
    public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
        super.onProgressChanged(seekBar, progress, fromUser);

        switch (seekBar.getId()){
            case R.id.seekBarIRLed:
                try {
//                    medWandCommV2.LedInfraRedIntensity(seekBar.getProgress());
                } catch (Exception e) {
                    e.printStackTrace();
                }
                break;
        }
    }

    @Override
    public void deselectControlButtons() {
        super.deselectControlButtons();

        binding.setIrLedActive(false);
    }

}
