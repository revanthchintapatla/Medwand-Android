package com.medwand.clientapp.ui.fragments.summary;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.navigation.Navigation;

import com.github.barteksc.pdfviewer.listener.OnLoadCompleteListener;
import com.medwand.clientapp.databinding.FragmentQtmedicalFullscreenBinding;
import com.medwand.clientapp.ui.fragments.sensors.BaseExamFragment;

import java.io.File;

/**
 * Created by Yadrian Serrano Garcia on 12/29/20
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class QtMedicalFullScreenRecordFragment extends BaseExamFragment {

    private FragmentQtmedicalFullscreenBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentQtmedicalFullscreenBinding.inflate(inflater, container, false);

        initView();
        return binding.getRoot();
    }

    @Override
    public void initView() {
        super.initView();

        String path = QtMedicalFullScreenRecordFragmentArgs.fromBundle(getArguments()).getPdfPath();

        if(path != null) {
            loadPdfFromFile(new File(path));
        }

        binding.imageViewClose.setOnClickListener((v)->{
            Navigation.findNavController(binding.getRoot()).navigateUp();
        });

    }

    public void loadPdfFromFile(File pdfPath){

        binding.pdfView.zoomTo(2.0f);
        //library documentation: https://github.com/barteksc/AndroidPdfViewerV2
//        binding.pdfView.fitToWidth();
        binding.pdfView.fromFile(pdfPath)
                .enableSwipe(true) // allows to block changing pages using swipe
                .swipeHorizontal(false)
                .enableDoubletap(true)
                .defaultPage(0)
                .onLoad(new OnLoadCompleteListener() {
                    @Override
                    public void loadComplete(int nbPages) {
//                        binding.pdfView.fitToWidth();

                        binding.pdfView.zoomTo(2.23f);

                    }
                })
                .enableAntialiasing(true) // improve rendering a little bit on low-res screens
                // spacing between pages in dp. To define spacing color, set view background
                .spacing(0)
//                .invalidPageColor(Color.WHITE) // color of page that is invalid and cannot be loaded
                .load();
        binding.pdfView.setVisibility(View.VISIBLE);
    }

    @Override
    public View getCurrentView() {
        return binding.getRoot();
    }
}
