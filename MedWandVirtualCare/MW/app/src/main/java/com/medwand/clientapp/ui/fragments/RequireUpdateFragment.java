package com.medwand.clientapp.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.medwand.clientapp.MainActivity;
import com.medwand.clientapp.databinding.FragmentRequireUpdateBinding;
import org.jetbrains.annotations.NotNull;

public class RequireUpdateFragment extends Fragment {
    private FragmentRequireUpdateBinding binding;

    @Nullable
    @Override
    public @org.jetbrains.annotations.Nullable View onCreateView(@NonNull @NotNull LayoutInflater inflater, @Nullable @org.jetbrains.annotations.Nullable ViewGroup container, @Nullable @org.jetbrains.annotations.Nullable Bundle savedInstanceState) {
        binding = FragmentRequireUpdateBinding.inflate(inflater, container, false);
        binding.buttonUpdate.setOnClickListener(v -> handleOpenInAppUpdate());
        return binding.getRoot();
    }

    private void handleOpenInAppUpdate() {
        if (getActivity() != null && getActivity() instanceof MainActivity) {
            MainActivity mainActivity = (MainActivity) getActivity();
            mainActivity.checkForInAppUpdate();
        }
    }
}
