package com.medwand.clientapp.ui.dialogs;

import android.app.Dialog;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.Window;
import androidx.annotation.NonNull;
import com.medwand.clientapp.MainActivity;
import com.medwand.clientapp.MedWandSession;
import com.medwand.clientapp.databinding.DialogMedwandInfoBinding;

public class MedWandInfoDialog extends Dialog {

    private DialogMedwandInfoBinding binding;
    private MedWandSession medWandSession;

    public MedWandInfoDialog(@NonNull MainActivity mainActivity) {
        super(mainActivity);
        this.medWandSession = mainActivity.medWandSession;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setCanceledOnTouchOutside(false);
        binding = DialogMedwandInfoBinding.inflate(getLayoutInflater(), null, false);
        setContentView(binding.getRoot());
        binding.buttonCloseDialog.setOnClickListener((v -> dismiss()));
        handleUI();
    }



    private void handleUI(){
        MedWandSession.MedWandInfo medWandInfo = medWandSession.getMedWandInfo();
        if (medWandInfo == null) return;
        binding.textUdi.setText(medWandInfo.getUdi());
        binding.textFirmware.setText(medWandInfo.getFirmware());
    }
}
