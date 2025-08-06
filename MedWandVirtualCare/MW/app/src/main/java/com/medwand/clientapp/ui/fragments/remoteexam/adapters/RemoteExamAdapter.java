package com.medwand.clientapp.ui.fragments.remoteexam.adapters;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentStatePagerAdapter;

import com.medwand.clientapp.ui.fragments.remoteexam.RemoteExamFragment;
import com.medwand.clientapp.ui.fragments.remoteexam.chat.ChatFragment;

import java.util.ArrayList;

/**
 * Created by Yadrian Serrano Garcia on 7/12/21
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class RemoteExamAdapter extends FragmentStatePagerAdapter {

    private ArrayList<Fragment> fragments;
//    private RemoteExamViewModel remoteExamViewModel;

    public RemoteExamAdapter(@NonNull FragmentManager fm, int behavior) {
        super(fm, behavior);

        this.fragments = new ArrayList<>();
//        this.remoteExamViewModel = remoteExamViewModel;

        RemoteExamFragment remoteExamFragment = new RemoteExamFragment();
//        remoteExamFragment.setRemoteExamViewModel(remoteExamViewModel);

        ChatFragment chatFragment = new ChatFragment();
//        chatFragment.setRemoteExamViewModel(remoteExamViewModel);

        this.fragments.add(remoteExamFragment);
//        this.fragments.add(chatFragment);
    }

    @NonNull
    @Override
    public Fragment getItem(int position) {
        return fragments.get(position);
    }

    @Override
    public int getCount() {
        return fragments.size();
    }

    public RemoteExamFragment getRemoteExamFragment(){
        return (RemoteExamFragment)fragments.get(0);
    }
}
