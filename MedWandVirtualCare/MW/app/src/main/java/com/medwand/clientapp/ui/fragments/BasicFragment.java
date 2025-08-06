package com.medwand.clientapp.ui.fragments;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;

import com.medwand.clientapp.NavGraphDirections;
import com.medwand.clientapp.R;
import com.medwand.clientapp.data.MedWandViewModel;
import com.medwand.clientapp.model.ExamType;
import com.medwand.clientapp.ui.fragments.pcc.SearchFacilityFragment;
import com.medwand.clientapp.ui.fragments.remoteexam.ContainerRemoteExamFragment;
import com.medwand.clientapp.ui.fragments.remoteexam.RemoteExamPermissionFragment;
import com.medwand.clientapp.MedWandApplication;
import com.medwand.clientapp.utility.UtilityManager;

/**
 * Created by Yadrian Serrano Garcia on 5/4/20
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public abstract class BasicFragment extends Fragment {

    protected MedWandViewModel medWandViewModel;

    public BasicFragment() {
        MedWandApplication.getInstance().getMedWandComponent().inject(BasicFragment.this);
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getActivity().getWindow().setStatusBarColor(getActivity().getColor(R.color.mw_background));
        getActivity().getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);

        if(medWandViewModel == null)
            medWandViewModel = new ViewModelProvider(getActivity()).get(MedWandViewModel.class);
    }

    public void initView(){

    }

    @Override
    public void onResume() {
        super.onResume();
    }

    @Override
    public void onPause() {
        super.onPause();
    }

    public abstract View getCurrentView();

    public void onNewDeepLinkToken(String deepLinkToken) {
        if(this instanceof LandingFragment){
            ((LandingFragment)this).startRemoteExamWithToken(deepLinkToken);
            return;
        }

        if( !(this instanceof RemoteExamPermissionFragment) && UtilityManager.processedDeepLink == false ){
            startRemoteExamWithToken(deepLinkToken);
//            Navigation.findNavController(requireView()).navigate(NavGraphDirections.navigateToLoginFragment(deepLinkToken));
            return;
        }

        if(UtilityManager.processedDeepLink){
            if(!deepLinkToken.equals(UtilityManager.currentDeepLink)){
                if(this instanceof ContainerRemoteExamFragment){
                    ( (ContainerRemoteExamFragment) this ).stop();
                }
                Navigation.findNavController(requireView()).navigate(NavGraphDirections.navigateToLoginFragment(deepLinkToken));
            }
            return;
        }
    }

    public void startRemoteExamWithToken(String token){
        if(UtilityManager.examType == ExamType.PCC_EXAM) {
            if(this instanceof SearchFacilityFragment){
            }
            else
                Navigation.findNavController(requireView()).navigate(NavGraphDirections.navigateToSearchFacilityFragment());
//            Navigation.findNavController(requireView()).navigate(LoginFragmentDirections.actionLoginFragmentToSearchFacilityFragment());
        }
        else {
            Navigation.findNavController(requireView()).navigate(NavGraphDirections.navigateToRemoteExamWelcomeScreen(token));
//            Navigation.findNavController(requireView()).navigate(LoginFragmentDirections.actionLoginFragmentToRemoteExamWelcomeScreen(token));
        }
    }

}
