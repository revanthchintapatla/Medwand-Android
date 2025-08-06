package com.medwand.clientapp.ui.dialogs;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.View;
import android.view.Window;

import com.medwand.clientapp.databinding.DialogSelectCustomAlertBinding;

/**
 * Created by Yadrian Serrano Garcia on 12/12/20
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class SelectCustomAlertDialog extends Dialog {
    private DialogSelectCustomAlertBinding binding;

    private Activity activity;
    private View.OnClickListener onClickPositiveButton;
    private View.OnClickListener onClickNegativeButton;

    public SelectCustomAlertDialog(Activity activity, View.OnClickListener onClickPositiveButton, View.OnClickListener onClickNegativeButton) {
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

        binding = DialogSelectCustomAlertBinding.inflate(getLayoutInflater(), null, false);
        setContentView(binding.getRoot());

        binding.buttonPositive.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onClickPositiveButton.onClick(view);
                dismiss();
            }
        });

        if(onClickNegativeButton == null)
            onClickNegativeButton = new View.OnClickListener() {
                @Override
                public void onClick(View view1) {
                    dismiss();
                }
            };

        binding.buttonNegative.setOnClickListener(onClickNegativeButton);

//        binding.radioButtonGroup.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
//            @Override
//            public void onCheckedChanged(RadioGroup radioGroup, int i) {
//                binding.buttonPositive.setEnabled(true);
//            }
//        });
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

    public String getFromEmail(){
        return binding.editEmailFrom.getText().toString();
    }

    public String getToEmail(){
        return binding.editEmailTo.getText().toString();
    }

}
