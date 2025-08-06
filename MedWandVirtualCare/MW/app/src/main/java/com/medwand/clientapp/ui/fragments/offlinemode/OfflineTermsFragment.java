package com.medwand.clientapp.ui.fragments.offlinemode;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.navigation.Navigation;
import com.medwand.clientapp.databinding.FragmentOfflineTermsBinding;
import com.medwand.clientapp.ui.fragments.BasicFragment;
import com.medwand.clientapp.utility.Constants;
import org.jetbrains.annotations.NotNull;

public class OfflineTermsFragment extends BasicFragment {

    private FragmentOfflineTermsBinding binding;

    @Nullable
    @org.jetbrains.annotations.Nullable
    @Override
    public View onCreateView(@NonNull @NotNull LayoutInflater inflater, @Nullable @org.jetbrains.annotations.Nullable ViewGroup container, @Nullable @org.jetbrains.annotations.Nullable Bundle savedInstanceState) {
        binding = FragmentOfflineTermsBinding.inflate(inflater, container, false);
        binding.buttonDoNotAccept.setOnClickListener(v -> {
            Navigation.findNavController(requireView()).navigate(OfflineTermsFragmentDirections.actionOfflineTermsToLanding("")); // No deepLinkToken - empty string
        });
        binding.buttonAccept.setOnClickListener(v -> {
            Navigation.findNavController(requireView()).navigate(OfflineTermsFragmentDirections.actionOfflineTermsToOfflineExamInfo());
        });
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull @NotNull View view, @Nullable @org.jetbrains.annotations.Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        // If we have the Offline Mode flag set on the intent from a restart (previous exam) then bypass OfflineTermsFragment
        boolean isOfflineMode = false;
        if (getActivity() != null) isOfflineMode = getActivity().getIntent().getBooleanExtra(Constants.INTENT_EXTRA_OFFLINE_MODE, false);
        if (isOfflineMode) Navigation.findNavController(requireView()).navigate(OfflineTermsFragmentDirections.actionOfflineTermsToOfflineExamInfo());
    }

    @Override
    public View getCurrentView() {
        return binding.getRoot();
    }
}
