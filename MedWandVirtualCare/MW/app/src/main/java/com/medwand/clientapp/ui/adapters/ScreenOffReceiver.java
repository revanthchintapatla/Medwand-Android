package com.medwand.clientapp.ui.adapters;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.medwand.clientapp.ui.fragments.sensors.SelfExamFragment;
import com.medwand.clientapp.utility.UtilityManager;

public class ScreenOffReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();
        if (action != null && action.equals(Intent.ACTION_SCREEN_OFF)) {
            try{
                if(UtilityManager.currentActivity != null){

                    NavHostFragment navHostFragment = (NavHostFragment)UtilityManager.currentActivity.getSupportFragmentManager().getPrimaryNavigationFragment();
                    if(navHostFragment != null) {
                        Fragment currentFragment = navHostFragment.getChildFragmentManager().getFragments().get(0);
                        if (currentFragment != null) {
                            if(currentFragment instanceof SelfExamFragment){
                                ((SelfExamFragment) currentFragment).getCurrentFragment().startStopStreaming(false, true);
                            }
                        }
                    }

                }
            }catch (Exception ex){}
        }
    }
}
