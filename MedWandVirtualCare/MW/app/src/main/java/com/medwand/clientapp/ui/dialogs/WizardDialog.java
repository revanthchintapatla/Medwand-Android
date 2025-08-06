package com.medwand.clientapp.ui.dialogs;

import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.medwand.clientapp.R;
import com.medwand.clientapp.data.ExamRecordViewModel;
import com.medwand.clientapp.databinding.DialogWizardBinding;
import com.medwand.clientapp.liveswitch.LiveSwitch;
import com.medwand.clientapp.model.TutorialPage;

import java.util.ArrayList;
import java.util.List;


/**
 * Created by Yadrian Serrano Garcia on 12/12/20
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class WizardDialog extends DialogFragment {
    private DialogWizardBinding binding;
    protected ExamRecordViewModel examRecordViewModel;

    private String titleTxt;
    private View.OnClickListener onClickCloseButton;
    private View.OnClickListener onClickNext;

    private List<TutorialPage> listTutorialPage;
    private int position = 0;
    private LiveSwitch liveSwitch;

    public WizardDialog(String titleTxt, View.OnClickListener onClickNext, View.OnClickListener onClickCloseButton, LiveSwitch liveSwitch) {
        this.onClickNext = onClickNext;
        this.titleTxt = titleTxt;
        this.onClickCloseButton = onClickCloseButton;
        this.liveSwitch = liveSwitch;
    }

//    @Override
//    public void onCreate(@Nullable Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        setStyle(DialogFragment.STYLE_NO_FRAME, R.style.FullScreenDialog);
//    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = DialogWizardBinding.inflate(getLayoutInflater(), null, false);

        initTutorialPage();
        initView();

        return binding.getRoot();
    }

    public void initTutorialPage(){
        listTutorialPage = new ArrayList<TutorialPage>();

        position = 0;
    }

    public void updateUI(){
        try {
            if(getContext() == null) return;

            TutorialPage tutorialPage = listTutorialPage.get(position);
            binding.imageViewHelp.setImageDrawable(getResources().getDrawable(tutorialPage.getImage(), null));
            binding.textViewHelp.setText(tutorialPage.getDescription());

            if (liveSwitch != null)
                liveSwitch.sendCommand("cmd!BloodPressure|Step|" + (position + 1));
        }catch (Exception ex){}
    }

    private void initView() {
        binding.setTitleTxt(titleTxt);
        binding.setShowProgress(false);

        binding.buttonClose.setOnClickListener((v)->{
            if(liveSwitch != null)
                liveSwitch.sendCommand("cmd!BloodPressure|Step|0");
            onClickCloseButton.onClick(v);
            dismiss();
        });
        binding.buttonNext.setOnClickListener((v)->{
            position++;

            if(position >= listTutorialPage.size()){
                binding.setShowProgress(true);
                onClickNext.onClick(v);
                if(liveSwitch != null)
                    liveSwitch.sendCommand("cmd!BloodPressure|Step|" + (position + 1));
//                dismiss();
                return;
            }

            updateUI();

        });

        updateUI();
    }

    @Override
    public void onResume() {
        super.onResume();

    }

    @Override
    public void onStart()
    {
        super.onStart();
        Dialog dialog = getDialog();
        if (dialog != null)
        {
            int width = ViewGroup.LayoutParams.MATCH_PARENT;
            int height = ViewGroup.LayoutParams.MATCH_PARENT;
            dialog.getWindow().setLayout(width, height);
        }
    }

    @Override
    public int getTheme() {
        return R.style.FullScreenDialog;
    }

    public void onConnectionError(){
        position = 3;
        updateUI();
        binding.setShowProgress(false);
    }

    public void onNoReadingDetected(){
        position = 0;
        updateUI();
        binding.setShowProgress(false);
    }

    public void onReadingCompleted(){
        dismiss();
    }

    //    @Override
//    protected void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
//
//        requestWindowFeature(Window.FEATURE_NO_TITLE);
//
//        binding = LayoutCustomFullScreenDialogBinding.inflate(getLayoutInflater(), null, false);
//        setContentView(binding.getRoot());
//
//        binding.setButtonCloseTxt(activity.getString(R.string.close_txt));
//
//        binding.buttonClose.setOnClickListener((v)->{
//            dismiss();
//        });
//        FragmentTransaction fragmentTransaction = ((FragmentActivity)activity).getSupportFragmentManager().beginTransaction();
//        fragmentTransaction.replace(R.id.dialogFragmentContainer, baseExamFragment);
//        fragmentTransaction.commit();
//    }

}
