package com.medwand.clientapp.firmware;

import android.app.Dialog;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import androidx.lifecycle.ViewModelProvider;
import com.medwand.clientapp.MainActivity;
import com.medwand.clientapp.MedWandSession;
import com.medwand.clientapp.R;
import com.medwand.clientapp.data.MedWandViewModel;
import com.medwand.clientapp.databinding.DialogFragmentFirmwareUpdateBinding;
import mw.medwandcomm.IMedWandListener;
import mw.medwandcomm.MedWandReading;
import mw.medwandcomm.MedWandStatus;
import mw.medwandcomm.UpdaterStatus;
import org.jetbrains.annotations.NotNull;

public class FirmwareUpdateDialog extends DialogFragment {
    private DialogFragmentFirmwareUpdateBinding binding;
    private MainActivity mainActivity;
    private MedWandViewModel medWandViewModel;

    public FirmwareUpdateDialog(MainActivity mainActivity) {
        this.mainActivity = mainActivity;
    }

    @Override
    public void onCreate(@Nullable @org.jetbrains.annotations.Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if(medWandViewModel == null) medWandViewModel = new ViewModelProvider(mainActivity).get(MedWandViewModel.class);
    }

    @Nullable
    @Override
    public @org.jetbrains.annotations.Nullable View onCreateView(@NonNull @NotNull LayoutInflater inflater, @Nullable @org.jetbrains.annotations.Nullable ViewGroup container, @Nullable @org.jetbrains.annotations.Nullable Bundle savedInstanceState) {
        binding = DialogFragmentFirmwareUpdateBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull @NotNull View view, @Nullable @org.jetbrains.annotations.Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        mainActivity.medWandSession.registerMedWandSessionFirmwareInterface(medWandSessionFirmwareInterface);
        mainActivity.medWandSession.startFirmwareUpdate();
    }

    @Override
    public void onStart() {
        super.onStart();
        Dialog dialog = getDialog();
        if (dialog == null) return;
        int width = ViewGroup.LayoutParams.MATCH_PARENT;
        int height = ViewGroup.LayoutParams.MATCH_PARENT;
        dialog.getWindow().setLayout(width, height);
    }

    @Override
    public void onStop() {
        mainActivity.medWandSession.unregisterMedWandSessionFirmwareInterface(medWandSessionFirmwareInterface);
        super.onStop();
    }

    @Override
    public int getTheme() { return R.style.FullScreenDialog; }

    private MedWandSession.MedWandSessionFirmwareInterface medWandSessionFirmwareInterface = new MedWandSession.MedWandSessionFirmwareInterface() {
        @Override
        public void showFirmwareUpdate() {/* ignored */}

        @Override
        public void onProgressUpdate(UpdaterStatus firmwareUpdateStatus, int progress) {
            new Handler(Looper.getMainLooper()).post(() -> {
                //Update Percentage
                String percentage = progress + "%";
                binding.textPercentage.setText(percentage);
                //Update step counter
                if (firmwareUpdateStatus.equals(UpdaterStatus.DONE)) return;
                String step = Integer.toString(firmwareUpdateStatus.ordinal());
                String maxSteps = Integer.toString(UpdaterStatus.VERIFYING.ordinal());
                binding.textStepCounter.setText(getString(R.string.step_counter, step, maxSteps));
            });
        }

        @Override
        public void onFirmwareUpdateComplete() {
            dismiss();
        }

        @Override
        public void onMedWandDetached() {
            new Handler(Looper.getMainLooper()).post(() -> binding.textMedWandDisconnected.setVisibility(View.VISIBLE));
        }

        @Override
        public void onMedWandAttached() {
            new Handler(Looper.getMainLooper()).post(() -> binding.textMedWandDisconnected.setVisibility(View.GONE));
        }
    };
}
