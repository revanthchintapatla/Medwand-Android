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
import com.medwand.clientapp.databinding.FragmentSelectPatientBinding;
import com.medwand.clientapp.model.ExamType;
import com.medwand.clientapp.model.pcc.PccPatientResponse;
import com.medwand.clientapp.ui.fragments.BasicFragment;
import com.medwand.clientapp.utility.UtilityManager;
import org.jetbrains.annotations.NotNull;

import java.util.LinkedList;
import java.util.List;

/**
 * Created by Yadrian Serrano Garcia on 11/14/22
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class SelectPatientFragment extends BasicFragment implements View.OnClickListener {

    private FragmentSelectPatientBinding binding;
    private ListViewPatientAdapter listViewPatientAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentSelectPatientBinding.inflate(inflater, container, false);

        medWandViewModel = new ViewModelProvider(getActivity()).get(MedWandViewModel.class);

        MedWandApplication.getInstance().getMedWandComponent().inject(SelectPatientFragment.this);

        initView();
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull @NotNull View view, @Nullable @org.jetbrains.annotations.Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        // If we are recovering an exam then get the PccPatientResponse from the cache
//        if (UtilityManager.isExamRecovery(getActivity())) {
//            PccPatientResponse pccPatientResponseCache = UtilityManager.getPccPatientResponseCache();
//            // If we have the cached response then do the same thing as a buttonExamine click
//            if (pccPatientResponseCache != null) {
//                medWandViewModel.getPccSelectedPatient().postValue(pccPatientResponseCache);
//                medWandViewModel.getPccSelectedPatient().setValue(pccPatientResponseCache);
//                medWandViewModel.requestCreatePCCAppointment();
//            }
//        }
    }

    @Override
    public void initView() {
        super.initView();

        binding.setShowProgress(true);

        UtilityManager.examType = ExamType.PCC_EXAM;

        listViewPatientAdapter = new ListViewPatientAdapter(getActivity(), new LinkedList<>(), medWandViewModel);
        binding.listviewFacilities.setAdapter(listViewPatientAdapter);

        medWandViewModel.getPccPatientList().observe(getViewLifecycleOwner(), new Observer<List<PccPatientResponse>>() {
            @Override
            public void onChanged(List<PccPatientResponse> pccPatientResponses) {
                if(pccPatientResponses == null) return;
                listViewPatientAdapter = new ListViewPatientAdapter(getActivity(), pccPatientResponses, medWandViewModel);
                binding.listviewFacilities.setAdapter(listViewPatientAdapter);

                binding.setShowProgress(false);
            }
        });

        binding.editTextSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                listViewPatientAdapter.getFilter().filter(charSequence);
            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });

        medWandViewModel.getPccExamToken().observe(getViewLifecycleOwner(), new Observer<String>() {
            @Override
            public void onChanged(String examToken) {
                if(examToken != null)
                Navigation.findNavController(requireView()).navigate(SelectPatientFragmentDirections.actionSelectPatientFragmentToRemoteExamWelcomeScreen(examToken));
//                Navigation.findNavController(requireView()).navigate(LoginFragmentDirections.actionLoginFragmentToRemoteExamWelcomeScreen(examToken));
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

        binding.backButton.setOnClickListener(view -> {
//            Navigation.findNavController(requireView()).navigateUp();
            Navigation.findNavController(requireView()).navigate(SelectPatientFragmentDirections.actionSelectPatientFragmentToSearchFacilityFragment());
        });

    }

    @Override
    public View getCurrentView() {
        return binding.getRoot();
    }


    @Override
    public void onClick(View view) {

    }
}
