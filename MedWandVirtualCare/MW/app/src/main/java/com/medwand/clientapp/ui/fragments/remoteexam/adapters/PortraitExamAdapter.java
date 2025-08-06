package com.medwand.clientapp.ui.fragments.remoteexam.adapters;

import android.widget.FrameLayout;
import android.widget.RelativeLayout;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.medwand.clientapp.data.RemoteExamViewModel;
import com.medwand.clientapp.ui.fragments.remoteexam.RemoteExamFragment;
import com.medwand.clientapp.ui.fragments.remoteexam.VideoFragment;
import com.medwand.clientapp.ui.fragments.remoteexam.chat.ChatFragment;

import java.util.ArrayList;

/**
 * Created by Yadrian Serrano Garcia on 7/28/23
 */
public class PortraitExamAdapter extends FragmentStateAdapter {

    private ArrayList<Fragment> fragments;
    public static final int CHAT_POSITION = 0;
    public static final int CONFERENCE_POSITION = 1;
    public static final int SENSOR_POSITION = 2;

    public PortraitExamAdapter(@NonNull Fragment fragment, RemoteExamViewModel remoteExamViewModel) {
        super(fragment);

        this.fragments = new ArrayList<>();
        VideoFragment videoFragment = new VideoFragment();
        RemoteExamFragment remoteExamFragment = new RemoteExamFragment();
        ChatFragment chatFragment = new ChatFragment();

        fragments.add(chatFragment);
        fragments.add(videoFragment);
        fragments.add(remoteExamFragment);


        videoFragment.setRemoteExamViewModel(remoteExamViewModel);
        chatFragment.setRemoteExamViewModel(remoteExamViewModel);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        return fragments.get(position);
    }

    @Override
    public int getItemCount() {
        return fragments.size();
    }

    public RelativeLayout getVideoContainer(){
        for( Fragment fragment : fragments){
            if(fragment instanceof VideoFragment){
                return ((VideoFragment)fragment).getVideoContainer();
            }
        }

        return null;
    }

    public VideoFragment getVideoFragment(){
        for( Fragment fragment : fragments){
            if(fragment instanceof VideoFragment){
                return ((VideoFragment)fragment);
            }
        }

        return null;
    }

    public ChatFragment getChatFragment() {
        return (ChatFragment)fragments.get(CHAT_POSITION);
    }

    public RemoteExamFragment getRemoteExamFragment() {
        return (RemoteExamFragment)fragments.get(SENSOR_POSITION);
    }
}
