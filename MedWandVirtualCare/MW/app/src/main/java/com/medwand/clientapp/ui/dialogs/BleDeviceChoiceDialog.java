package com.medwand.clientapp.ui.dialogs;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.Point;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Display;
import android.view.Gravity;
import android.view.View;
import android.view.Window;

import androidx.annotation.NonNull;

import com.medwand.clientapp.R;
import com.medwand.clientapp.databinding.DialogBleChoiceBinding;
import com.medwand.clientapp.model.BleDeviceType;
import com.medwand.clientapp.ui.fragments.sensors.SelfExamFragment;
import com.medwand.clientapp.utility.Constants;

public class BleDeviceChoiceDialog extends Dialog {
    private Activity activity;
    private DialogBleChoiceBinding binding;
    private BleDeviceType bleDeviceType;
    private SelfExamFragment selfExamFragment;

    public BleDeviceChoiceDialog(@NonNull Activity activity, BleDeviceType bleDeviceType, SelfExamFragment selfExamFragment) {
        super(activity);
        this.activity = activity;
        this.bleDeviceType = bleDeviceType;
        this.selfExamFragment = selfExamFragment;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));

        binding = DialogBleChoiceBinding.inflate(getLayoutInflater(), null, false);
        setContentView(binding.getRoot());

        initView();
    }

    public void initView(){
        binding.setDevice2Name(null);
        binding.setDevice2Info(null);

        switch (bleDeviceType){
            case WeightScale:
                binding.setDevice1Name(activity.getString(R.string.weight_scale));
                binding.setDevice1Info(activity.getString(R.string.weight_scale_fora_tng_550));
                binding.imageViewManualEntry.setImageResource(R.drawable.ic_scale);
                binding.imageViewDevice.setImageResource(R.drawable.ic_scale);
                break;
            case BloodPressure:
                binding.imageViewManualEntry.setImageResource(R.drawable.ic_blood_pressure);
                binding.imageViewDevice.setImageResource(R.drawable.ic_blood_pressure);
                binding.setDevice1Name(activity.getString(R.string.blood_pressure));
                binding.setDevice1Info(activity.getString(R.string.blood_pressure_fora_p20b));
                binding.imageViewDevice2.setImageResource(R.drawable.ic_blood_pressure);
                binding.setDevice2Name(activity.getString(R.string.blood_pressure));
                binding.setDevice2Info(Constants.OMRON_BP7000);
                break;
            case Glucometer:
                binding.setDevice1Name(activity.getString(R.string.glucometer));
                binding.setDevice1Info(activity.getString(R.string.blood_pressure_fora_v10));
                binding.imageViewManualEntry.setImageResource(R.drawable.ic_glucometer);
                binding.imageViewDevice.setImageResource(R.drawable.ic_glucometer);
                break;
            case Spirometer:
                binding.setDevice1Name(activity.getString(R.string.spirometer));
                binding.setDevice1Info(activity.getString(R.string.spirolink_b1));
                binding.imageViewManualEntry.setImageResource(R.drawable.ic_breath_svgrepo_com);
                binding.imageViewDevice.setImageResource(R.drawable.ic_breath_svgrepo_com);
                break;
        }

        binding.buttonClose.setOnClickListener((v)->{
            if(selfExamFragment != null && selfExamFragment.isRemoteExam() && selfExamFragment.getRemoteExamViewModel() != null && selfExamFragment.getRemoteExamViewModel().getLiveSwitch() != null) {
                selfExamFragment.getRemoteExamViewModel().getLiveSwitch().sendCommandData("$status!" + getContext().getString(R.string.no_device_selected) + "|false");
            }
            this.dismiss();
        });

        setCanceledOnTouchOutside(false);

        binding.cardViewStartManually.setOnClickListener((v)->{
//            if(selfExamFragment != null && selfExamFragment.isRemoteExam() && selfExamFragment.getRemoteExamViewModel() != null && selfExamFragment.getRemoteExamViewModel().getLiveSwitch() != null) {
//                selfExamFragment.getRemoteExamViewModel().getLiveSwitch().sendCommandData("$status!" + getContext().getString(R.string.waiting_for_reading) + "|false");
//            }
            switch (bleDeviceType){
                case WeightScale:
                    this.dismiss();
                    new Handler(Looper.getMainLooper()).postDelayed(()->{
                        selfExamFragment.onClickId(R.id.buttonWeightScaleManual);
                    }, 50);
                    break;
                case BloodPressure:
                    this.dismiss();
                    new Handler(Looper.getMainLooper()).postDelayed(()->{
                        selfExamFragment.onClickId(R.id.buttonBloodPressureManual);
                    }, 50);
                    break;
                case Glucometer:
                    this.dismiss();
                    new Handler(Looper.getMainLooper()).postDelayed(()->{
                        selfExamFragment.onClickId(R.id.buttonGlucometerManual);
                    }, 50);
                    break;
                case Spirometer:
                    this.dismiss();
                    new Handler(Looper.getMainLooper()).postDelayed(()->{
                        selfExamFragment.onClickId(R.id.buttonSpirometerManual);
                    }, 50);
                    break;
            }

        });

        binding.cardViewStartDevice1.setOnClickListener((v)->{
            switch (bleDeviceType){
                case WeightScale:
                    selfExamFragment.onClickId(R.id.buttonWeightScaleFora550);
                    this.dismiss();
                    break;
                case BloodPressure:
                    selfExamFragment.onClickId(R.id.buttonBloodPressureForaP20b);
                    this.dismiss();
                    break;
                case Glucometer:
                    selfExamFragment.onClickId(R.id.buttonGlucometerForaV10);
                    this.dismiss();
                    break;
                case Spirometer:
                    selfExamFragment.onClickId(R.id.buttonSpirometerBle);
                    this.dismiss();
                    break;
            }

        });

        binding.cardViewStartDevice2.setOnClickListener((v -> {
            // Only the Omron BP7000 Cuff belongs here for now
            dismiss();
            selfExamFragment.onClickId(R.id.buttonBloodPressureOmronBP7000);
        }));

        binding.buttonStartManually.setVisibility(View.GONE);
        binding.buttonStartDevice.setVisibility(View.GONE);

        if(selfExamFragment != null && selfExamFragment.isRemoteExam() && selfExamFragment.getRemoteExamViewModel() != null && selfExamFragment.getRemoteExamViewModel().getLiveSwitch() != null) {
            selfExamFragment.getRemoteExamViewModel().getLiveSwitch().sendCommandData("$status!" + getContext().getString(R.string.waiting_for_device_selection) + "|true");
        }
    }

    @Override
    protected void onStart() {
        if(getContext().getResources().getBoolean(R.bool.isPhone)) {
            // Store access variables for window and blank point
            Window window = getWindow();
            Point size = new Point();
            // Store dimensions of the screen in `size`
            Display display = window.getWindowManager().getDefaultDisplay();
            display.getSize(size);
            window.setLayout((int) (size.x * 0.95), window.getAttributes().height);
            window.setGravity(Gravity.CENTER);
        }
        super.onStart();
    }

}
