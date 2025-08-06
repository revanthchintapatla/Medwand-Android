package com.medwand.clientapp.ui.dialogs;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.medwand.clientapp.databinding.FragmentLoadingScreenBinding;
import org.jetbrains.annotations.NotNull;

public class GenericLoadingScreen extends Fragment {
    private FragmentLoadingScreenBinding binding;

    public GenericLoadingScreen() {

    }

    @Nullable
    @Override
    public @org.jetbrains.annotations.Nullable View onCreateView(@NonNull @NotNull LayoutInflater inflater, @Nullable @org.jetbrains.annotations.Nullable ViewGroup container, @Nullable @org.jetbrains.annotations.Nullable Bundle savedInstanceState) {
        binding = FragmentLoadingScreenBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

//    @Override
//    public void onDismiss(@NonNull @NotNull DialogInterface dialog) {
//        onDismiss.apply(null);
//        super.onDismiss(dialog);
//    }

//    @Override
//    public void onStart() {
//        super.onStart();
//        Dialog dialog = getDialog();
//        if (dialog == null) return;
//        int width = ViewGroup.LayoutParams.MATCH_PARENT;
//        int height = ViewGroup.LayoutParams.MATCH_PARENT;
//        dialog.getWindow().setLayout(width, height);
//    }
//
//    @Override
//    public int getTheme() {
//        return R.style.FullScreenDialog;
//    }
}
