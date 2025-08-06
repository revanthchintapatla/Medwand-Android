package com.medwand.clientapp.ui.fragments.tutorial;

import android.app.Dialog;
import android.graphics.Point;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.text.Html;
import android.view.Display;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.viewpager.widget.ViewPager;

import com.medwand.clientapp.data.TutorialFragmentViewModel;
import com.medwand.clientapp.R;
import com.medwand.clientapp.databinding.FragmentTutorialBaseBinding;
import com.medwand.clientapp.utility.MWTutorial;
import com.medwand.clientapp.utility.UtilityManager;

import java.util.LinkedList;
import java.util.List;

/**
 * Created by Yadrian Serrano Garcia on 8/9/20
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class TutorialBaseFragment extends DialogFragment implements View.OnClickListener, ViewPager.OnPageChangeListener {
    private FragmentTutorialBaseBinding binding;
    private @MWTutorial.MWTutorialType
    int tutorialType;

    private TutorialFragmentViewModel tutorialFragmentViewModel;
    private int helpImagePosition;
    private List<Integer> helpImages;
    private boolean showCloseButton;
    private View.OnClickListener onCloseClickListener;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentTutorialBaseBinding.inflate(inflater, container, false);
        getDialog().getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));

        if (tutorialFragmentViewModel == null)
            tutorialFragmentViewModel = new ViewModelProvider(this).get(TutorialFragmentViewModel.class);

        if (tutorialFragmentViewModel.getTutorialType() != 0)
            tutorialType = tutorialFragmentViewModel.getTutorialType();

        tutorialFragmentViewModel.setTutorialType(tutorialType);

        initView();
        return binding.getRoot();
    }

    public void initView() {
        initHelpImagesAndText();
        updateButtonState();

        binding.buttonPrevious.setOnClickListener(this);
        binding.buttonNext.setOnClickListener(this);
        binding.buttonClose.setOnClickListener(this);
        binding.buttonPlayVideo.setOnClickListener(this);

        if (tutorialType == MWTutorial.STETHOSCOPE_ABDOMINAL || tutorialType == MWTutorial.STETHOSCOPE_LUNG || tutorialType == MWTutorial.STETHOSCOPE_HEART || tutorialType == MWTutorial.STETHOSCOPE || tutorialType == MWTutorial.TEMPERATURE) {
            binding.setShowPlayVideo(true);
        } else {
            binding.setShowPlayVideo(false);
        }

        binding.setShowCloseButton(showCloseButton);
        UtilityManager.hideKeyboard(getActivity());
    }

    public void initHelpImagesAndText() {
        helpImages = new LinkedList<>();
        helpImagePosition = 0;
        switch (tutorialType) {
            case MWTutorial.TEMPERATURE:
                helpImages.add(R.drawable.ic_thermometer_1);
                helpImages.add(R.drawable.ic_thermometer_2);
                helpImages.add(R.drawable.ic_thermometer_3);
                binding.textViewHelpText.setText(Html.fromHtml(getString(R.string.tutorial_temperature)));
                binding.textViewTitle.setText(R.string.temperature_title);
                break;
            case MWTutorial.SPO2:
                helpImages.add(R.drawable.ic_pulse_ox_1);
                helpImages.add(R.drawable.ic_pulse_ox_2);
                helpImages.add(R.drawable.ic_pulse_ox_3);
                binding.textViewHelpText.setText(Html.fromHtml(getString(R.string.tutorial_spo2)));
                binding.textViewTitle.setText(R.string.spo2_title);
                break;
            case MWTutorial.SPO2_MANUAL:
                helpImages.add(R.drawable.ic_spo2);
                binding.textViewHelpText.setText(Html.fromHtml(getString(R.string.tutorial_spo2_manual)));
                binding.textViewTitle.setText(R.string.spo2_title);
                break;
            case MWTutorial.STETHOSCOPE:
                helpImages.add(R.drawable.ic_steth_1);
                binding.textViewHelpText.setText(Html.fromHtml(getString(R.string.tutorial_stethoscope_default)));
                binding.textViewTitle.setText(R.string.stethoscope_title);
                break;
            case MWTutorial.CAMERA:
                helpImages.add(R.drawable.ic_camera_1);
                binding.textViewHelpText.setText(Html.fromHtml(getString(R.string.tutorial_camera)));
                binding.textViewTitle.setText(R.string.camera_title);
                break;
            case MWTutorial.STETHOSCOPE_HEART:
                helpImages.add(R.drawable.ic_stethdiagrammheart);
                binding.textViewHelpText.setText(Html.fromHtml(getString(R.string.tutorial_stethoscope_heart)));
                binding.textViewTitle.setText(R.string.stethoscope_title);
                break;
            case MWTutorial.STETHOSCOPE_LUNG:
                helpImages.add(R.drawable.ic_stethdiagrammlungs);
                binding.textViewHelpText.setText(Html.fromHtml(getString(R.string.tutorial_stethoscope_lungs)));
                binding.textViewTitle.setText(R.string.stethoscope_title);
                break;
            case MWTutorial.STETHOSCOPE_ABDOMINAL:
                helpImages.add(R.drawable.ic_stethdiagramfabdominals);
                binding.textViewHelpText.setText(Html.fromHtml(getString(R.string.tutorial_stethoscope_abdominal)));
                binding.textViewTitle.setText(R.string.stethoscope_title);
                break;
            case MWTutorial.WEIGHT_SCALE:
                helpImages.add(R.drawable.ic_scale);
                binding.textViewHelpText.setText(Html.fromHtml(getString(R.string.tutorial_weight_scale)));
                binding.textViewTitle.setText(R.string.weight_scale);
                break;
            case MWTutorial.WEIGHT_SCALE_BLE:
                helpImages.add(R.drawable.ic_scale);
                binding.textViewHelpText.setText(Html.fromHtml(getString(R.string.ble_instructions_weight_scale)));
                binding.textViewTitle.setText(R.string.weight_scale);
                break;
            case MWTutorial.BLOOD_PRESSURE:
                helpImages.add(R.drawable.ic_blood_pressure);
                binding.textViewHelpText.setText(Html.fromHtml(getString(R.string.tutorial_blood_pressure)));
                binding.textViewTitle.setText(R.string.blood_pressure);
                break;
            case MWTutorial.BLOOD_PRESSURE_BLE:
                helpImages.add(R.drawable.ic_blood_pressure);
                binding.textViewHelpText.setText(Html.fromHtml(getString(R.string.ble_instructions_blood_pressure)));
                binding.textViewTitle.setText(R.string.blood_pressure);
                break;
            case MWTutorial.GLUCOMETER:
                helpImages.add(R.drawable.ic_glucometer);
                binding.textViewHelpText.setText(Html.fromHtml(getString(R.string.tutorial_glucometer)));
                binding.textViewTitle.setText(R.string.glucometer);
                break;
            case MWTutorial.GLUCOMETER_BLE:
                helpImages.add(R.drawable.ic_glucometer);
                binding.textViewHelpText.setText(Html.fromHtml(getString(R.string.ble_instructions_glucometer)));
                binding.textViewTitle.setText(R.string.glucometer);
                break;
            case MWTutorial.SPIROMETER:
                helpImages.add(R.drawable.ic_breath_svgrepo_com);
                binding.textViewHelpText.setText(Html.fromHtml(getString(R.string.tutorial_spirometer)));
                binding.textViewTitle.setText(R.string.spirometer);
                break;
            case MWTutorial.SPIROMETER_BLE:
                helpImages.add(R.drawable.ic_breath_svgrepo_com);
                binding.textViewHelpText.setText(Html.fromHtml(getString(R.string.ble_instructions_spirometer)));
                binding.textViewTitle.setText(R.string.spirometer);
                break;
            case MWTutorial.HEIGHT:
                helpImages.add(R.drawable.ic_ruler);
                binding.textViewHelpText.setText(Html.fromHtml(getString(R.string.tutorial_height)));
                binding.textViewTitle.setText(R.string.height_scale);
                break;
            case MWTutorial.RESPIRATORY:
                helpImages.add(R.drawable.ic_respiratory);
                binding.textViewHelpText.setText(Html.fromHtml(getString(R.string.tutorial_respiratory)));
                binding.textViewTitle.setText(R.string.respiratory);
                break;
            case MWTutorial.PAIN_LEVEL:
                helpImages.add(R.drawable.painscale);
                binding.textViewHelpText.setText(Html.fromHtml(getString(R.string.tutorial_pain_level)));
                binding.textViewTitle.setText(R.string.painLevel);
                break;
            case MWTutorial.QT_MEDICAL:
                helpImages.add(R.drawable.help1image);
                binding.textViewHelpText.setText(Html.fromHtml(getString(R.string.qt_medical_tutorial)));
                binding.textViewTitle.setText(R.string.qt_medical);
                break;
            case MWTutorial.WAIST_SIZE:
                helpImages.add(R.drawable.waist_size_icon);
                binding.textViewHelpText.setText(Html.fromHtml(getString(R.string.tutorial_waist_size)));
                binding.textViewTitle.setText(R.string.waist_size);
                break;
            case MWTutorial.GLUCOSE_TOLERANCE_TEST:
                helpImages.add(R.drawable.glucose_tolerance_test_icon);
                binding.textViewHelpText.setText(Html.fromHtml(getString(R.string.tutorial_glucose_tolerance_test)));
                binding.textViewTitle.setText(R.string.glucose_tolerance_test);
                break;
            case MWTutorial.CHOLESTEROL:
                helpImages.add(R.drawable.cholesterol_icon);
                binding.textViewHelpText.setText(Html.fromHtml(getString(R.string.tutorial_cholesterol)));
                binding.textViewTitle.setText(R.string.cholesterol);
                break;
            case MWTutorial.LAB_NOTES:
                helpImages.add(R.drawable.lab_notes_icon);
                binding.textViewHelpText.setText(Html.fromHtml(getString(R.string.tutorial_lab_notes)));
                binding.textViewTitle.setText(R.string.lab_notes);
                break;
        }
        binding.setTotalImages(helpImages.size());
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        Dialog dialog = super.onCreateDialog(savedInstanceState);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        return dialog;
    }

    public void onResume() {
        if (getDialog() != null) {
            // Store access variables for window and blank point
            Window window = getDialog().getWindow();
            Point size = new Point();
            // Store dimensions of the screen in `size`
            Display display = window.getWindowManager().getDefaultDisplay();
            display.getSize(size);
            // Set the width of the dialog proportional to 75% of the screen width
            if (size.x < size.y)
                window.setLayout((int) (size.x * 0.95), (int) (size.y * 1.00));
            else
                window.setLayout((int) (size.x * 0.75), (int) (size.y * 0.95));
            window.setGravity(Gravity.CENTER);
        }
        // Call super onResume after sizing
        super.onResume();
    }

    @Override
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.buttonPrevious: {
                if (helpImagePosition > 0)
                    helpImagePosition--;
                updateButtonState();
                break;
            }
            case R.id.buttonNext: {
                if (helpImagePosition < helpImages.size() - 1)
                    helpImagePosition++;
                updateButtonState();
                break;
            }
            case R.id.buttonClose: {
                dismiss();
                if (onCloseClickListener != null) {
                    onCloseClickListener.onClick(view);
                }
                break;
            }
            case R.id.buttonPlayVideo: {
                UtilityManager.showVideoDialog(getActivity(), tutorialType, requireView());
                break;
            }
        }
    }

    public void updateButtonState() {
        binding.imageTutorial.setImageResource(helpImages.get(helpImagePosition));
        binding.buttonPrevious.setEnabled(helpImagePosition > 0);
        binding.buttonNext.setEnabled(helpImagePosition + 1 < helpImages.size());

        binding.setCurrentPosition(helpImagePosition + 1);
    }

    public void setTutorialType(@MWTutorial.MWTutorialType int tutorialType) {
        this.tutorialType = tutorialType;
        if (tutorialFragmentViewModel != null)
            tutorialFragmentViewModel.setTutorialType(tutorialType);
    }

    @Override
    public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {

    }

    @Override
    public void onPageSelected(int position) {
    }

    @Override
    public void onPageScrollStateChanged(int state) {

    }

    public boolean isShowCloseButton() {
        return showCloseButton;
    }

    public void setShowCloseButton(boolean showCloseButton) {
        this.showCloseButton = showCloseButton;
    }

    public void setOnCloseClickListener(View.OnClickListener onCloseClickListener) {
        this.onCloseClickListener = onCloseClickListener;
    }

    public View.OnClickListener getOnCloseClickListener() {
        return onCloseClickListener;
    }
}
