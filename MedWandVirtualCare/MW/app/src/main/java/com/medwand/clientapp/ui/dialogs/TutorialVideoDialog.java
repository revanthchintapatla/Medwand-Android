package com.medwand.clientapp.ui.dialogs;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.Point;
import android.graphics.drawable.ColorDrawable;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.view.Display;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import androidx.navigation.Navigation;
import com.medwand.clientapp.R;
import com.medwand.clientapp.databinding.DialogTutorialVideoBinding;
import com.medwand.clientapp.ui.fragments.sensors.SelfExamFragmentDirections;
import com.medwand.clientapp.utility.MWTutorial;


/**
 * Created by Yadrian Serrano Garcia on 12/12/20
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class TutorialVideoDialog extends Dialog {
    private DialogTutorialVideoBinding binding;

    private Activity activity;
    private String messageTitle;
    private String messageTxt;
    private String buttonPositiveTxt;
    private View.OnClickListener onClickPositiveButton;
    private String buttonNegativeTxt;
    private View.OnClickListener onClickNegativeButton;
    private @MWTutorial.MWTutorialType int tutorialType;
    private View fragmentView;

    public TutorialVideoDialog(Activity activity, View.OnClickListener onClickNegativeButton, @MWTutorial.MWTutorialType int tutorialType, View fragmentView) {
        super(activity);
        this.activity = activity;
        this.messageTxt = "";
        this.buttonPositiveTxt = activity.getString(R.string.pause);
        this.onClickPositiveButton = null;
        this.buttonNegativeTxt = activity.getString(R.string.close_txt);;
        this.onClickNegativeButton = onClickNegativeButton;
        this.tutorialType = tutorialType;
        this.messageTitle = getMessageTitle();
        this.fragmentView = fragmentView;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));

        requestWindowFeature(Window.FEATURE_NO_TITLE);

        setCanceledOnTouchOutside(false);

        binding = DialogTutorialVideoBinding.inflate(getLayoutInflater(), null, false);
        setContentView(binding.getRoot());

        binding.setMessageTitle(messageTitle);
        binding.setMessageTxt(messageTxt);
        binding.setButtonPositiveTxt(buttonPositiveTxt);
        binding.buttonPositive.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(binding.buttonPositive.getText().toString().equalsIgnoreCase(activity.getString(R.string.pause))){
                    startPlayingVideo(false);
                }else {
                    startPlayingVideo(true);
                }
            }
        });
        binding.setButtonNegativeTxt(buttonNegativeTxt);

        if(onClickNegativeButton == null)
            onClickNegativeButton = new View.OnClickListener() {
                @Override
                public void onClick(View view1) {
                    dismiss();
                }
            };

        binding.buttonNegative.setOnClickListener((v)->{

            binding.videoView.stopPlayback();

            if(onClickNegativeButton != null)
                onClickNegativeButton.onClick(v);

            dismiss();
        });


        binding.videoView.setVideoURI(getVideoUri());
        startPlayingVideo(true);
        binding.videoView.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
            @Override
            public void onCompletion(MediaPlayer mediaPlayer) {
                binding.buttonPositive.setText(activity.getString(R.string.play));
            }
        });

        fixDialogSize();

        binding.buttonVideoSettings.setOnClickListener((v)->{


//            dismiss();
//            Navigation.findNavController(fragmentView).navigate(SelfExamFragmentDirections.actionSelfExamFragmentToSettingFragment());
//new SettingFragment()
//            CustomFullScreenDialog customAlertDialog = new CustomFullScreenDialog(activity, "", new SettingFragment(), (v1)->{
//
//            }, true);
//            customAlertDialog.show( ((AppCompatActivity)activity).getSupportFragmentManager(),"dialog");
//            binding.buttonNegative.callOnClick();



            Navigation.findNavController(fragmentView).navigate(SelfExamFragmentDirections.actionSelfExamFragmentToSettingFragment(true));
            dismiss();
        });
    }

    public String getMessageTitle(){

        switch (tutorialType){
            case MWTutorial.TEMPERATURE:
                return activity.getString(R.string.temperature_title);
            case MWTutorial.STETHOSCOPE:
                return activity.getString(R.string.stethoscope_title);
        }

        return activity.getString(R.string.temperature_title);
    }

    public Uri getVideoUri(){
        int videoResource = R.raw.video_temperature;

        switch (tutorialType){
            case MWTutorial.INTRODUCTION:
                videoResource = R.raw.video_introduction_new;
                break;
            case MWTutorial.TEMPERATURE:
                videoResource = R.raw.video_temperature;
                break;
            case MWTutorial.STETHOSCOPE:
                videoResource = R.raw.video_stethoscope;
                break;
            case MWTutorial.STETHOSCOPE_ABDOMINAL:
                videoResource = R.raw.video_stethoscope;
                break;
            case MWTutorial.STETHOSCOPE_HEART:
                videoResource = R.raw.video_stethoscope;
                break;
            case MWTutorial.STETHOSCOPE_LUNG:
                videoResource = R.raw.video_stethoscope;
                break;
        }

        return Uri.parse("android.resource://" + getContext().getPackageName() + "/" + videoResource);
    }

    public void fixDialogSize() {
        // Store access variables for window and blank point
        Window window = getWindow();
        Point size = new Point();
        // Store dimensions of the screen in `size`
        Display display = window.getWindowManager().getDefaultDisplay();
        display.getSize(size);
        // Set the width of the dialog proportional to 75% of the screen width

        float ratio = 16.00f/9.00f;

        float newWidth = size.x * 0.95f;
        float newHeight = newWidth / ratio;

        int addTopAndBottom = getContext().getResources().getDimensionPixelSize(R.dimen.title_bar_height) + getContext().getResources().getDimensionPixelSize(R.dimen.dialog_button_height);

        if(size.x < size.y) {
            window.setLayout((int) newWidth, (int) newHeight + addTopAndBottom);
        }
        else {
            newWidth = size.x * 0.75f;
            newHeight = newWidth / ratio;
            window.setLayout((int)newWidth, (int)newHeight + addTopAndBottom);
        }

        window.setGravity(Gravity.CENTER);
    }

    public void startPlayingVideo(boolean start){
        if(start) {
            binding.videoView.start();
            binding.buttonPositive.setText(activity.getString(R.string.pause));
        }else{
            binding.videoView.pause();
            binding.buttonPositive.setText(activity.getString(R.string.play));
        }
    }

    public void hidePositiveButton(){
        if(binding.buttonPositive != null)
            binding.buttonPositive.setVisibility(View.GONE);
    }

    public void hideNegativeButton(){
        if(binding.buttonNegative != null)
            binding.buttonNegative.setVisibility(View.GONE);
    }


}
