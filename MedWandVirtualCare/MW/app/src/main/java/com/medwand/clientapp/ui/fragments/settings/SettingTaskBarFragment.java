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
import com.medwand.clientapp.databinding.FragmentTaskbarSettingBinding;
import com.medwand.clientapp.model.MWSettings;
import com.medwand.clientapp.ui.dialogs.GenericAlertDialog;
import com.medwand.clientapp.ui.fragments.BasicFragment;
import com.medwand.clientapp.utility.UtilityManager;

/**
 * Created by Yadrian Serrano Garcia on 6/8/21
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class SettingTaskBarFragment extends BasicFragment implements View.OnClickListener {

    FragmentTaskbarSettingBinding binding;
    private MWSettings mwSettings;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentTaskbarSettingBinding.inflate(inflater, container, false);

        initView();
        return binding.getRoot();
    }

    @Override
    public void initView() {
        super.initView();

        mwSettings = UtilityManager.getMWSettings();

//        binding.setMwSettings(UtilityManager.getMWSettings());

        binding.buttonCancel.setOnClickListener(this);
        binding.buttonSave.setOnClickListener(this);

        binding.setAppVersion(getString(R.string.appVersionTxt, BuildConfig.VERSION_NAME)); //UtilityManager.getEnvironmentName()

        for (int i = 0; i < mwSettings.getFavoriteSensors().size(); i++) {
            String sensor  = mwSettings.getFavoriteSensors().get(i);
            switch (sensor){
                case "temperature":{
                    binding.switchTemperature.setChecked(true);
                    break;
                }
                case "spo2":{
                    binding.switchSpo2.setChecked(true);
                    break;
                }
                case "stethoscope":{
                    binding.switchStethsocope.setChecked(true);
                    break;
                }
                case "camera":{
                    binding.switchCamera.setChecked(true);
                    break;
                }
                case "blood_pressure":{
                    binding.switchBloodpressure.setChecked(true);
                    break;
                }
                case "weight_scale":{
                    binding.switchWeight.setChecked(true);
                    break;
                }
                case "glucometer":{
                    binding.switchGlucometer.setChecked(true);
                    break;
                }
                case "spirometer":{
                    binding.switchSpirometer.setChecked(true);
                    break;
                }
                case "respiratory":{
                    binding.switchRespiratory.setChecked(true);
                    break;
                }
                case "height":{
                    binding.switchHeight.setChecked(true);
                    break;
                }
                case "pain_level":{
                    binding.switchPainLevel.setChecked(true);
                    break;
                }
                case "qt_medical":{
                    binding.switchQtMedical.setChecked(true);
                    break;
                }
                case "waist_size":{
                    binding.switchWaistSize.setChecked(true);
                    break;
                }
                case "glucose_tolerance_test":{
                    binding.switchGlucoseToleranceTest.setChecked(true);
                    break;
                }
                case "cholesterol": {
                    binding.switchCholesterol.setChecked(true);
                    break;
                }
                case "lab_notes": {
                    binding.switchLabNotes.setChecked(true);
                    break;
                }
            }

        }

        binding.switchTemperature.setOnCheckedChangeListener(( compoundButton, isChecked) -> {
            if(isChecked){
                try {
                    mwSettings.addFavoriteSensor("temperature");
                }catch (IllegalArgumentException ex){
                    compoundButton.setChecked(false);
                    showDialogMaxSelectionAllowed();
                }
            }
            else
                mwSettings.removeFavoriteSensor("temperature");
        });
        binding.switchSpo2.setOnCheckedChangeListener(( compoundButton, isChecked) -> {
            if(isChecked) {
                try {
                    mwSettings.addFavoriteSensor("spo2");
                }catch (IllegalArgumentException ex){
                    compoundButton.setChecked(false);
                    showDialogMaxSelectionAllowed();
                }
            }
            else
                mwSettings.removeFavoriteSensor("spo2");
        });
        binding.switchStethsocope.setOnCheckedChangeListener(( compoundButton, isChecked) -> {
            if(isChecked) {
                try {
                    mwSettings.addFavoriteSensor("stethoscope");
                }catch (IllegalArgumentException ex){
                    compoundButton.setChecked(false);
                    showDialogMaxSelectionAllowed();
                }

            }
            else
                mwSettings.removeFavoriteSensor("stethoscope");
        });
        binding.switchCamera.setOnCheckedChangeListener(( compoundButton, isChecked) -> {
            if(isChecked) {
                try {
                    mwSettings.addFavoriteSensor("camera");
                }catch (IllegalArgumentException ex){
                    compoundButton.setChecked(false);
                    showDialogMaxSelectionAllowed();
                }
            }
            else
                mwSettings.removeFavoriteSensor("camera");
        });
        binding.switchTemperature.setOnCheckedChangeListener(( compoundButton, isChecked) -> {
            if(isChecked) {
                try {
                    mwSettings.addFavoriteSensor("temperature");
                }catch (IllegalArgumentException ex){
                    compoundButton.setChecked(false);
                    showDialogMaxSelectionAllowed();
                }
            }
            else
                mwSettings.removeFavoriteSensor("temperature");
        });
        binding.switchWeight.setOnCheckedChangeListener(( compoundButton, isChecked) -> {
            if(isChecked) {
                try {
                    mwSettings.addFavoriteSensor("weight_scale");
                }catch (IllegalArgumentException ex){
                    compoundButton.setChecked(false);
                    showDialogMaxSelectionAllowed();
                }
            }
            else
                mwSettings.removeFavoriteSensor("weight_scale");
        });
        binding.switchBloodpressure.setOnCheckedChangeListener(( compoundButton, isChecked) -> {
            if(isChecked) {
                try {
                    mwSettings.addFavoriteSensor("blood_pressure");
                }catch (IllegalArgumentException ex){
                    compoundButton.setChecked(false);
                    showDialogMaxSelectionAllowed();
                }
            }
            else
                mwSettings.removeFavoriteSensor("blood_pressure");
        });
        binding.switchGlucometer.setOnCheckedChangeListener(( compoundButton, isChecked) -> {
            if(isChecked) {
                try {

                    mwSettings.addFavoriteSensor("glucometer");
                }catch (IllegalArgumentException ex){
                    compoundButton.setChecked(false);
                    showDialogMaxSelectionAllowed();
                }
            }
            else
                mwSettings.removeFavoriteSensor("glucometer");
        });
        binding.switchSpirometer.setOnCheckedChangeListener(( compoundButton, isChecked) -> {
            if(isChecked) {
                try {
                    mwSettings.addFavoriteSensor("spirometer");
                }catch (IllegalArgumentException ex){
                    compoundButton.setChecked(false);
                    showDialogMaxSelectionAllowed();
                }

            }
            else
                mwSettings.removeFavoriteSensor("spirometer");
        });


        binding.switchRespiratory.setOnCheckedChangeListener(( compoundButton, isChecked) -> {
            if(isChecked) {
                try {
                    mwSettings.addFavoriteSensor("respiratory");
                }catch (IllegalArgumentException ex){
                    compoundButton.setChecked(false);
                    showDialogMaxSelectionAllowed();
                }

            }
            else
                mwSettings.removeFavoriteSensor("respiratory");
        });
        binding.switchHeight.setOnCheckedChangeListener(( compoundButton, isChecked) -> {
            if(isChecked) {
                try {
                    mwSettings.addFavoriteSensor("height");
                }catch (IllegalArgumentException ex){
                    compoundButton.setChecked(false);
                    showDialogMaxSelectionAllowed();
                }

            }
            else
                mwSettings.removeFavoriteSensor("height");
        });
        binding.switchPainLevel.setOnCheckedChangeListener(( compoundButton, isChecked) -> {
            if(isChecked) {
                try {
                    mwSettings.addFavoriteSensor("pain_level");
                }catch (IllegalArgumentException ex){
                    compoundButton.setChecked(false);
                    showDialogMaxSelectionAllowed();
                }

            }
            else
                mwSettings.removeFavoriteSensor("pain_level");
        });
        binding.switchQtMedical.setOnCheckedChangeListener(( compoundButton, isChecked) -> {
            if(isChecked) {
                try {
                    mwSettings.addFavoriteSensor("qt_medical");
                }catch (IllegalArgumentException ex){
                    compoundButton.setChecked(false);
                    showDialogMaxSelectionAllowed();
                }

            }
            else
                mwSettings.removeFavoriteSensor("qt_medical");
        });
        binding.switchWaistSize.setOnCheckedChangeListener(( compoundButton, isChecked) -> {
            if(isChecked){
                try {
                    mwSettings.addFavoriteSensor("waist_size");
                } catch (IllegalArgumentException ex){
                    compoundButton.setChecked(false);
                    showDialogMaxSelectionAllowed();
                }
            }
            else mwSettings.removeFavoriteSensor("waist_size");
        });
        binding.switchGlucoseToleranceTest.setOnCheckedChangeListener(( compoundButton, isChecked) -> {
            if(isChecked){
                try {
                    mwSettings.addFavoriteSensor("glucose_tolerance_test");
                } catch (IllegalArgumentException ex){
                    compoundButton.setChecked(false);
                    showDialogMaxSelectionAllowed();
                }
            }
            else mwSettings.removeFavoriteSensor("glucose_tolerance_test");
        });
        binding.switchCholesterol.setOnCheckedChangeListener(( compoundButton, isChecked) -> {
            if(isChecked){
                try {
                    mwSettings.addFavoriteSensor("cholesterol");
                } catch (IllegalArgumentException ex){
                    compoundButton.setChecked(false);
                    showDialogMaxSelectionAllowed();
                }
            }
            else mwSettings.removeFavoriteSensor("cholesterol");
        });
        binding.switchLabNotes.setOnCheckedChangeListener(( compoundButton, isChecked) -> {
            if(isChecked){
                try {
                    mwSettings.addFavoriteSensor("lab_notes");
                } catch (IllegalArgumentException ex){
                    compoundButton.setChecked(false);
                    showDialogMaxSelectionAllowed();
                }
            }
            else mwSettings.removeFavoriteSensor("lab_notes");
        });


    }

    public void showDialogMaxSelectionAllowed(){
        GenericAlertDialog customAlertDialog = new GenericAlertDialog(getActivity(), getString(R.string.alert), getString(R.string.only_n_sensors_allowed), getString(R.string.ok), new View.OnClickListener() {
            @Override
            public void onClick(View view) {
            }
        }, null, null);
        customAlertDialog.show();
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
                UtilityManager.setMWSettings(mwSettings);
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