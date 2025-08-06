package com.medwand.clientapp.ui.dialogs;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.View;
import android.view.Window;

import androidx.annotation.NonNull;

import com.medwand.clientapp.BuildConfig;
import com.medwand.clientapp.databinding.DialogExamRoomLoginBinding;

/**
 * Created by Yadrian Serrano Garcia on 6/23/21
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class ExamRoomLoginDialog extends Dialog {
    private DialogExamRoomLoginBinding binding;

    private Activity activity;
    private View.OnClickListener onClickPositiveButton;
    private View.OnClickListener onClickNegativeButton;

    public ExamRoomLoginDialog(Activity activity, View.OnClickListener onClickPositiveButton, View.OnClickListener onClickNegativeButton) {
        super(activity);
        this.activity = activity;
        this.onClickPositiveButton = onClickPositiveButton;
        this.onClickNegativeButton = onClickNegativeButton;
        setCanceledOnTouchOutside(false);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));

        requestWindowFeature(Window.FEATURE_NO_TITLE);

        binding = DialogExamRoomLoginBinding.inflate(getLayoutInflater(), null, false);
        setContentView(binding.getRoot());

        initView();
    }

    private void initView() {
        if(onClickPositiveButton != null)
            binding.buttonPositive.setOnClickListener((v)->{
                onClickPositiveButton.onClick(v);
                dismiss();
            });

            binding.buttonNegative.setOnClickListener((v)->{
                if(onClickNegativeButton != null)
                    onClickNegativeButton.onClick(v);
                dismiss();
            });

        if(BuildConfig.DEBUG){
            binding.editExamRoom.setText("ygarcia");
            binding.editPatientName.setText("Yadrian");
        }
    }

    public void setOnClickPositiveButton(View.OnClickListener onClickPositive){
        binding.buttonPositive.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onClickPositive.onClick(view);
//                dismiss();
            }
        });
    }

    public String getExamRoom(){
        return binding.editExamRoom.getText().toString();
    }

    public String getPatientName(){
        return binding.editPatientName.getText().toString();
    }

}
