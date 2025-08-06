package com.medwand.clientapp.ui.dialogs;

import android.app.Activity;
import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.FragmentTransaction;

import com.medwand.clientapp.databinding.DialogGenericFullScreenBinding;
import com.medwand.clientapp.ui.fragments.BasicFragment;
import com.medwand.clientapp.R;
import com.medwand.clientapp.data.ExamRecordViewModel;



/**
 * Created by Yadrian Serrano Garcia on 12/12/20
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class GenericFullScreenDialog extends DialogFragment {
    private DialogGenericFullScreenBinding binding;
    protected ExamRecordViewModel examRecordViewModel;

    private Activity activity;
    private BasicFragment baseExamFragment;
    private String titleTxt;
    private View.OnClickListener onClickCloseButton;


    public GenericFullScreenDialog(Activity activity, String titleTxt, BasicFragment baseExamFragment, View.OnClickListener onClickCloseButton) {
        this.activity = activity;
        this.baseExamFragment = baseExamFragment;
        this.titleTxt = titleTxt;
        this.onClickCloseButton = onClickCloseButton;
    }

//    @Override
//    public void onCreate(@Nullable Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        setStyle(DialogFragment.STYLE_NO_FRAME, R.style.FullScreenDialog);
//    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        binding = DialogGenericFullScreenBinding.inflate(getLayoutInflater(), null, false);


        initView();

        return binding.getRoot();
    }

    private void initView() {
        binding.setTitleTxt(titleTxt);
        binding.setButtonCloseTxt(activity.getString(R.string.close_txt));

        binding.buttonClose.setOnClickListener((v)->{
            onClickCloseButton.onClick(v);
            dismiss();
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        showFragment(baseExamFragment);
    }

    public void showFragment(BasicFragment newBaseExamFragment){
        FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
        if(fragmentTransaction != null && newBaseExamFragment != null) {
            fragmentTransaction.replace(R.id.dialogFragmentContainer, newBaseExamFragment);
            fragmentTransaction.commit();
        }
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
