package com.medwand.clientapp.ui.fragments.pcc;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;

import androidx.navigation.Navigation;
import com.medwand.clientapp.MedWandApplication;
import com.medwand.clientapp.data.MedWandViewModel;
import com.medwand.clientapp.databinding.FragmentSearchFacilityBinding;
import com.medwand.clientapp.model.pcc.PccFacilityResponse;
import com.medwand.clientapp.ui.fragments.BasicFragment;
import com.medwand.clientapp.utility.UtilityManager;
import org.jetbrains.annotations.NotNull;

import java.util.LinkedList;
import java.util.List;

/**
 * Created by Yadrian Serrano Garcia on 8/13/20
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class SearchFacilityFragment extends BasicFragment implements View.OnClickListener {

    private FragmentSearchFacilityBinding binding;
    private ListViewSearchAdapter listViewSearchAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentSearchFacilityBinding.inflate(inflater, container, false);

        medWandViewModel = new ViewModelProvider(getActivity()).get(MedWandViewModel.class);

        MedWandApplication.getInstance().getMedWandComponent().inject(SearchFacilityFragment.this);

        initView();
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull @NotNull View view, @Nullable @org.jetbrains.annotations.Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        // Exam Recovery - After we have the list of facilities, click the already-selected facility if it exists
//        if (UtilityManager.isExamRecovery(getActivity())) {
//            String cachedFacilityId = UtilityManager.getPccFacilityIdCache();
//            // Same code in buttonSelect onClickListener()
//            if (cachedFacilityId != null) {
//                medWandViewModel.requestPCCPatients(cachedFacilityId);
//                Navigation.findNavController(binding.getRoot()).navigate(SearchFacilityFragmentDirections.actionSearchFacilityFragmentToSelectPatientFragment2());
//            }
//        }
    }

    @Override
    public void initView() {
        super.initView();
        String languageTag = getResources().getConfiguration().getLocales().get(0).toLanguageTag();
        medWandViewModel.getMWLogInstance().logDeviceAndVersionInfo(languageTag, UtilityManager.getCurrentMethodName());

        binding.setShowProgress(true);

        medWandViewModel.getPccFacilityList().observe(getViewLifecycleOwner(), new Observer<List<PccFacilityResponse>>() {
            @Override
            public void onChanged(List<PccFacilityResponse> pccFacilityResponses) {
                listViewSearchAdapter = new ListViewSearchAdapter(getActivity(), pccFacilityResponses, medWandViewModel);
                binding.listviewFacilities.setAdapter(listViewSearchAdapter);
                binding.setShowProgress(false);
            }
        });

        listViewSearchAdapter = new ListViewSearchAdapter(getActivity(), new LinkedList<>(), medWandViewModel);
        binding.listviewFacilities.setAdapter(listViewSearchAdapter);

        binding.editTextSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                listViewSearchAdapter.getFilter().filter(charSequence);
            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });

        binding.buttonLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                binding.setShowProgress(true);
//                medWandViewModel.logoutPCC();
                UtilityManager.closeAppAndKillProcess(getActivity());
            }
        });

    }

    @Override
    public View getCurrentView() {
        return binding.getRoot();
    }


    @Override
    public void onClick(View view) {
//        if(view.getId() == binding.buttonSelect.getId()){
//
//
//        }
    }
}
