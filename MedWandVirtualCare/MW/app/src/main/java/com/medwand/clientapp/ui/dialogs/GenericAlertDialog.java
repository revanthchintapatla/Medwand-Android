package com.medwand.clientapp.ui.dialogs;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.widget.LinearLayout;

import com.medwand.clientapp.databinding.DialogGenericAlertBinding;

/**
 * Created by Yadrian Serrano Garcia on 12/12/20
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class GenericAlertDialog extends Dialog {
    private DialogGenericAlertBinding binding;

    private final String messageTitle;
    private final String messageTxt;
    private final String buttonPositiveTxt;
    private final View.OnClickListener onClickPositiveButton;
    private final String buttonNegativeTxt;
    private final View.OnClickListener onClickNegativeButton;
    private final String buttonNeutralTxt;
    private final View.OnClickListener onClickNeutralButton;
    private final String buttonYellowTxt;
    private final View.OnClickListener onClickYellowButton;

    public GenericAlertDialog(Activity activity, String messageTitle, String messageTxt,
                              String buttonPositiveTxt, View.OnClickListener onClickPositiveButton,
                              String buttonNegativeTxt, View.OnClickListener onClickNegativeButton
    ) {
        super(activity);
        this.messageTitle = messageTitle;
        this.messageTxt = messageTxt;
        this.buttonPositiveTxt = buttonPositiveTxt;
        this.onClickPositiveButton = onClickPositiveButton;
        this.buttonNegativeTxt = buttonNegativeTxt;
        this.onClickNegativeButton = onClickNegativeButton;
        this.buttonNeutralTxt = null;
        this.onClickNeutralButton = null;
        this.buttonYellowTxt = null;
        this.onClickYellowButton = null;
    }
    public GenericAlertDialog(Activity activity, String messageTitle, String messageTxt,
                              String buttonPositiveTxt, View.OnClickListener onClickPositiveButton,
                              String buttonNegativeTxt, View.OnClickListener onClickNegativeButton,
                              String buttonNeutralTxt, View.OnClickListener onClickNeutralButton,
                              String buttonYellowTxt, View.OnClickListener onClickYellowButton
    ) {
        super(activity);
        this.messageTitle = messageTitle;
        this.messageTxt = messageTxt;
        this.buttonPositiveTxt = buttonPositiveTxt;
        this.onClickPositiveButton = onClickPositiveButton;
        this.buttonNegativeTxt = buttonNegativeTxt;
        this.onClickNegativeButton = onClickNegativeButton;
        this.buttonNeutralTxt = buttonNeutralTxt;
        this.onClickNeutralButton = onClickNeutralButton;
        this.buttonYellowTxt = buttonYellowTxt;
        this.onClickYellowButton = onClickYellowButton;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));

        requestWindowFeature(Window.FEATURE_NO_TITLE);
        
        setCanceledOnTouchOutside(false);

        binding = DialogGenericAlertBinding.inflate(getLayoutInflater(), null, false);
        setContentView(binding.getRoot());


        binding.setMessageTitle(messageTitle);
        binding.setMessageTxt(messageTxt);
        binding.setButtonPositiveTxt(buttonPositiveTxt);
        binding.buttonPositive.setOnClickListener(view -> {
            if(onClickPositiveButton != null)
                onClickPositiveButton.onClick(view);
            dismiss();
        });

        if(buttonNegativeTxt == null){
            binding.buttonNegative.setVisibility(View.GONE);
        }else {
            binding.setButtonNegativeTxt(buttonNegativeTxt);
            View.OnClickListener onClickListener = v -> {
                if (onClickNegativeButton != null)
                    onClickNegativeButton.onClick(v);
                dismiss();
            };
            binding.buttonNegative.setOnClickListener(onClickListener);
        }
        if(buttonNeutralTxt == null) {
            binding.buttonNeutral.setVisibility(View.GONE);
        } else {
            binding.setButtonNeutralTxt(buttonNeutralTxt);
            View.OnClickListener onClickListener = v -> {
                if (onClickNeutralButton != null)
                    onClickNeutralButton.onClick(v);
                dismiss();
            };
            binding.buttonNeutral.setOnClickListener(onClickListener);
        }

        if(buttonYellowTxt == null) {
            binding.buttonYellow.setVisibility(View.GONE);
        } else {
            binding.setButtonYellowTxt(buttonYellowTxt);
            View.OnClickListener onClickListener = v -> {
                if (onClickYellowButton != null)
                    onClickYellowButton.onClick(v);
                dismiss();
            };
            binding.buttonYellow.setOnClickListener(onClickListener);
        }

        // Set button orientation to vertical if on a phone and showing more than positive and negative buttons
        if (binding.layoutButtons != null && (buttonNeutralTxt != null || buttonYellowTxt != null))
            binding.layoutButtons.setOrientation(LinearLayout.VERTICAL);
    }

    @Override
    public void onBackPressed() {/* Do Nothing */}
}
