package com.medwand.clientapp.ui.fragments.summary;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import androidx.navigation.Navigation;
import com.bumptech.glide.Glide;
import com.medwand.clientapp.R;
import com.medwand.clientapp.databinding.FragmentCameraRecordBinding;
import com.medwand.clientapp.databinding.LayoutSummaryImageItemBinding;
import com.medwand.clientapp.model.MWRecord;
import com.medwand.clientapp.ui.fragments.sensors.BaseExamFragment;
import com.medwand.clientapp.utility.UtilityManager;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * Created by Yadrian Serrano Garcia on 9/1/20
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class CameraRecordFragment extends BaseExamFragment {

    private FragmentCameraRecordBinding binding;

    private boolean isSelfExamFragment;

    private List<View> listImageItems;


    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentCameraRecordBinding.inflate(inflater, container, false);
        initView();
        return binding.getRoot();
    }

    @Override
    public void initView() {
        super.initView();
        List<MWRecord<String>> listPhotos = null;
        listImageItems = new ArrayList<>();

        if(examRecordViewModel != null && examRecordViewModel.getPatientRecord() != null)
            listPhotos = examRecordViewModel.getPatientRecord().getCameraPhotos();


        if(listPhotos != null && listPhotos.size() > 0) {
            binding.setRecordsAvailable(true);
            for (int i = 0; i < listPhotos.size(); i++) {
                LayoutSummaryImageItemBinding view = LayoutSummaryImageItemBinding.inflate(getLayoutInflater(), null, false);
                view.getRoot().setId(View.generateViewId());
                int width = getResources().getDimensionPixelSize(R.dimen.summary_camera_item_width);
                int height = getResources().getDimensionPixelSize(R.dimen.summary_camera_item_height);
                view.getRoot().setLayoutParams(new ViewGroup.LayoutParams(width, height));
                ImageView imageView = view.imageView;
                TextView textViewName = view.textViewName;
                MWRecord<String> currentRecord = listPhotos.get(i);
                textViewName.setText(currentRecord.getName().replaceFirst("Otoscope ", ""));
                String path = currentRecord.getData();
                File imgFile = new  File(path);
                if(imgFile.exists()) Glide.with(view.getRoot()).load(imgFile).into(imageView);
                imageView.setOnClickListener(v -> {
                    if(!isSelfExamFragment) // Only show if in Summary screen - ignore if from BaseCameraFragment "Review"
                        Navigation.findNavController(v).navigate(SummaryFragmentDirections.actionCameraFullScreenRecordFragment(path));
                });
                Button buttonDelete = view.buttonDelete;
                final List<MWRecord<String>> finalListPhotos = listPhotos;
                final View finalView = view.getRoot();
                final String photoId = listPhotos.get(i).getId();
                buttonDelete.setOnClickListener((v)->{
                    UtilityManager.showDeleteConfirmationDialog(getActivity(), (v1)->{
                        if(examRecordViewModel != null) examRecordViewModel.deletePhotoById(photoId);
                        updateRecordsAvailable(finalListPhotos);
                        binding.flowImages.removeView(finalView);
                        binding.layoutImages.removeView(finalView);
                    }, getString(R.string.are_you_sure_delete_image));
                });
                binding.layoutImages.addView(view.getRoot(), i);
                binding.flowImages.addView(view.getRoot());
            }
        }else
            binding.setRecordsAvailable(false);
    }

    @Override
    public View getCurrentView() {
        return binding.getRoot();
    }

    public void updateRecordsAvailable(List<MWRecord<String>> listPhotos){
        binding.setRecordsAvailable(listPhotos != null && listPhotos.size() > 0);
    }

    public void setSelfExamFragment(boolean selfExamFragment) {
        this.isSelfExamFragment = selfExamFragment;
    }
}
