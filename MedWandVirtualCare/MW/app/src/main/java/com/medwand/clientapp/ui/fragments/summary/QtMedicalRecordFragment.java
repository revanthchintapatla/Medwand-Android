package com.medwand.clientapp.ui.fragments.summary;

import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import androidx.navigation.Navigation;
import com.medwand.clientapp.databinding.FragmentQtmedicalRecordBinding;
import com.medwand.clientapp.model.MWRecord;
import com.medwand.clientapp.model.QtMedicalData;
import com.medwand.clientapp.ui.fragments.sensors.BaseExamFragment;
import com.medwand.clientapp.utility.UtilityManager;

/**
 * Created by Yadrian Serrano Garcia on 9/1/20
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class QtMedicalRecordFragment extends BaseExamFragment {

    private FragmentQtmedicalRecordBinding binding;
    private boolean isSelfExamFragment;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentQtmedicalRecordBinding.inflate(inflater, container, false);
        initView();
        return binding.getRoot();
    }

    @Override
    public void initView() {
        super.initView();

        MWRecord<QtMedicalData> qtMedicalRecord = examRecordViewModel.getPatientRecord().getQtMedicalRecord();
        if (qtMedicalRecord != null) {
            binding.setRecordsAvailable(true);
            Bitmap bitmap = UtilityManager.getBitmapFromString(qtMedicalRecord.getData().base64);
            binding.imagePdf.setImageBitmap(bitmap);
            String path = qtMedicalRecord.getData().pdfPath;
            binding.imagePdf.setOnClickListener(v -> {
                if (!isSelfExamFragment)
                    Navigation.findNavController(v).navigate(SummaryFragmentDirections.actionSummaryToQtMedicalFullscreen(path));
            });
        }
        else binding.setRecordsAvailable(false);
    }

    @Override
    public View getCurrentView() {
        return binding.getRoot();
    }

    public void setSelfExamFragment(boolean selfExamFragment) {
        this.isSelfExamFragment = selfExamFragment;
    }

    public boolean isSelfExamFragment() {
        return isSelfExamFragment;
    }
}
