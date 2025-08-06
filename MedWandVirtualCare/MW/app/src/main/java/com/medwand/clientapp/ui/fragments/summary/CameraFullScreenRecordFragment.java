package com.medwand.clientapp.ui.fragments.summary;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.view.GestureDetector;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.navigation.Navigation;

import com.medwand.clientapp.databinding.FragmentCameraFullscreenBinding;
import com.medwand.clientapp.ui.fragments.sensors.BaseExamFragment;

import java.io.File;

/**
 * Created by Yadrian Serrano Garcia on 12/29/20
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class CameraFullScreenRecordFragment extends BaseExamFragment {

    private FragmentCameraFullscreenBinding binding;
    private ScaleGestureDetector scaleGestureDetector;
    private GestureDetector gestureDetector;
    private float scaleFactor = 1.0f;
    private float posX = 0.0f, posY = 0.0f;
    private boolean ignore = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentCameraFullscreenBinding.inflate(inflater, container, false);

        initView();
        return binding.getRoot();
    }

    @Override
    public void initView() {
        super.initView();

        String path = CameraFullScreenRecordFragmentArgs.fromBundle(getArguments()).getImagePath();

        if(path != null) {
            File imgFile = new File(path);

            if (imgFile.exists()) {
                Bitmap myBitmap = BitmapFactory.decodeFile(imgFile.getAbsolutePath());
                binding.imageViewPicture.setImageBitmap(myBitmap);
            }
        }

        binding.imageViewClose.setOnClickListener((v)->{
            Navigation.findNavController(binding.getRoot()).navigateUp();
        });

        scaleGestureDetector = new ScaleGestureDetector(getActivity(), new ScaleListener());
        gestureDetector = new GestureDetector(getActivity(), new GestureListener());


        binding.imageViewPicture.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                scaleGestureDetector.onTouchEvent(event);
                gestureDetector.onTouchEvent(event);
                return true;
            }
        });



    }

    @Override
    public View getCurrentView() {
        return binding.getRoot();
    }

    private class ScaleListener extends ScaleGestureDetector.SimpleOnScaleGestureListener {
        @Override
        public boolean onScale(ScaleGestureDetector detector) {
            scaleFactor *= detector.getScaleFactor();
            scaleFactor = Math.max(0.1f, Math.min(scaleFactor, 10.0f));
            binding.imageViewPicture.setScaleX(scaleFactor);
            binding.imageViewPicture.setScaleY(scaleFactor);
            return true;
        }
    }

    private class GestureListener extends GestureDetector.SimpleOnGestureListener {
        @Override
        public boolean onDown(MotionEvent e) {
            ignore = true;
            return super.onDown(e);
        }

        @Override
        public boolean onScroll(MotionEvent e1, MotionEvent e2, float distanceX, float distanceY) {
            if(ignore == false) {
                if (e2.getAction() == MotionEvent.ACTION_MOVE && scaleFactor > 1.0f) {
                    posX -= distanceX * scaleFactor;
                    posY -= distanceY * scaleFactor;
                    binding.imageViewPicture.setTranslationX(posX);
                    binding.imageViewPicture.setTranslationY(posY);
                }
            }

            ignore = !ignore;
            return true;
        }
    }
}
