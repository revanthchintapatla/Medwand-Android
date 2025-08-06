package com.medwand.clientapp.ui.dialogs;

import android.app.Dialog;
import android.content.Context;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.medwand.clientapp.BuildConfig;
import com.medwand.clientapp.databinding.DialogAboutBinding;
import com.medwand.clientapp.utility.Constants;
import com.medwand.clientapp.utility.UtilityManager;

public class AboutDialogFragment extends Dialog {

    private DialogAboutBinding binding;

    public AboutDialogFragment(@NonNull Context context) {
        super(context);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setCanceledOnTouchOutside(false);
        binding = DialogAboutBinding.inflate(getLayoutInflater(), null, false);
        setContentView(binding.getRoot());


        String completeVersion = BuildConfig.VERSION_NAME;
        // Parse app version to major, minor, build, rev with "0" padding
        String major = completeVersion.substring(0, completeVersion.indexOf("."));
        String publishedVersion = major;
        if (major.length() < 2) major = "0" + major;
        String ver = completeVersion.substring(completeVersion.indexOf(".") + 1);
        String minor = ver.substring(0, ver.indexOf("."));
        if (minor.length() < 2) minor = "0" + minor;
        ver = ver.substring(ver.indexOf(".") + 1);
        String build = ver.substring(0, ver.indexOf("."));
        for (int i = build.length(); i < 3; i++) build = "0" + build;
        String rev = ver.substring(ver.indexOf(".") + 1);
        for (int i = rev.length(); i < 3; i++) rev = "0" + rev;

        String udiDi = Constants.DI_CURRENT_RELEASE;
        String udiVer = major + minor + build + rev;
        String fullUdi = "(01)" + udiDi + "(10)" + udiVer;
        binding.textCompleteVer.setText(completeVersion);
        binding.textPublishedVer.setText(publishedVersion);
        binding.textUdi.setText(fullUdi);
        binding.buttonCloseDialog.setOnClickListener((v) -> dismiss());
    }
}
