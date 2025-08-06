package com.medwand.clientapp.ui.fragments.remoteexam;

import android.Manifest;
import android.animation.ArgbEvaluator;
import android.animation.ValueAnimator;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.graphics.Point;
import android.os.Bundle;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.viewpager2.widget.ViewPager2;

import com.medwand.clientapp.data.RemoteExamViewModel;
import com.medwand.clientapp.model.AvailabilityReason;
import com.medwand.clientapp.model.response.ExamRoomPatientEntryResponse;
import com.medwand.clientapp.model.IceLinkMessage;
import com.medwand.clientapp.ui.fragments.remoteexam.adapters.PortraitExamAdapter;
import com.medwand.clientapp.ui.fragments.remoteexam.adapters.RemoteExamAdapter;
import com.medwand.clientapp.ui.fragments.remoteexam.chat.ChatFragment;
import com.medwand.clientapp.R;
import com.medwand.clientapp.databinding.FragmentContainerRemoteExamBinding;
import com.medwand.clientapp.ui.dialogs.GenericAlertDialog;
import com.medwand.clientapp.ui.fragments.sensors.BaseExamFragment;
import com.medwand.clientapp.utility.UtilityManager;

import java.util.ArrayList;
import java.util.List;

import fm.liveswitch.EncodingInfo;
import fm.liveswitch.Future;
import fm.liveswitch.IAction0;
import fm.liveswitch.IAction1;
import fm.liveswitch.LocalMedia;
import fm.liveswitch.SourceInput;
import fm.liveswitch.VideoEncodingConfig;
import mw.medwandcomm.MedWandReading;

/**
 * Created by Yadrian Serrano Garcia on 6/23/21
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class ContainerRemoteExamFragment extends BaseExamFragment implements View.OnClickListener, Observer<List<IceLinkMessage>>, AdapterView.OnItemSelectedListener {

    private FragmentContainerRemoteExamBinding binding;

    private boolean initializingConnection;
    private RemoteExamFragment remoteExamFragment;
    private ChatFragment chatFragment;
    private Point pointPosition;
    private RemoteExamAdapter remoteExamAdapter;
    private int countMessage = 0;
    private boolean showingAnimation = false;
    private boolean initializingCameraSelection;

    private ArrayList<Integer> sendEncodings;
    private ArrayList<Integer> recvEncodings;
    private String prefix = "Bitrate: ";
    private boolean localMediaStarted;
    private boolean userPreferenceMicMuted;
    private ViewPager2 viewPager;
    PortraitExamAdapter portraitExamAdapter;

    private boolean isChatNotifying = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentContainerRemoteExamBinding.inflate(inflater, container, false);
        binding.setSelectedButton(0);

        initView();

        return binding.getRoot();
    }

    public void onMutedStethoscope(boolean muted) {
        boolean isMicMuted = !muted;
        if (muted) {
            isMicMuted = userPreferenceMicMuted;
        }

        binding.setIsMicMute(isMicMuted);
        remoteExamViewModel.muteMic(binding.getIsMicMute());
    }

    @Override
    public void initView() {
        super.initView();

        viewPager = binding.getRoot().findViewById(R.id.viewPagerVideoExam);

        binding.setIsConferenceFullScreen(false);

        remoteExamViewModel = new ViewModelProvider(this).get(RemoteExamViewModel.class);

        initializingConnection = remoteExamViewModel.getExamRoomPatientEntryResponse() == null;
        binding.setExpendedFullScreen(false);

        initializingCameraSelection = true;

        userPreferenceMicMuted = false;
        binding.setIsMicMute(false);
        binding.setIsSpeakerMute(false);
        binding.setIsCameraMute(false);

        if (binding.imageViewMuteSwitch != null)
            binding.imageViewMuteSwitch.setOnClickListener((v) -> {
                binding.setIsMicMute(!binding.getIsMicMute());
                userPreferenceMicMuted = binding.getIsMicMute();
                remoteExamViewModel.muteMic(binding.getIsMicMute());
            });

        if (binding.imageViewMuteSpeaker != null)
            binding.imageViewMuteSpeaker.setOnClickListener((v) -> {
                binding.setIsSpeakerMute(!binding.getIsSpeakerMute());
                remoteExamViewModel.muteSpeaker(binding.getIsSpeakerMute());
            });

//        if (binding.imageViewVolumeSettings != null)
//            binding.imageViewVolumeSettings.setOnClickListener((v) -> {
//                AudioSettingsDialog audioSettingsDialog = new AudioSettingsDialog(getActivity());
//                audioSettingsDialog.show();
//            });

        if (binding.imageViewMuteCamera != null)
            binding.imageViewMuteCamera.setOnClickListener((v) -> {
                binding.setIsCameraMute(!binding.getIsCameraMute());
                remoteExamViewModel.muteCamera(binding.getIsCameraMute());
            });

        initViewPager();
//        showRemoteExamFragment();
        if (getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE)
            showChatFragment();
        else {
            chatFragment = getChatFragment();
            if (binding.layoutVideoChat != null)
                binding.layoutVideoChat.setVisibility(View.GONE);
            /*binding.buttonChatMessage.setOnClickListener((v)->{
                binding.viewpagerContainer.setCurrentItem(1);
            });*/

        }

        remoteExamViewModel.initialize(getActivity(), remoteExamFragment, this, medWandViewModel);
        if (initializingConnection) {
            ExamRoomPatientEntryResponse patientEntryResponse = ContainerRemoteExamFragmentArgs.fromBundle(getArguments()).getPatientEntry();
            remoteExamViewModel.updatePatientEntryResponse(patientEntryResponse);
        }

        binding.buttonExit.setOnClickListener(this);

        if (binding.buttonJoinConference != null)
            binding.buttonJoinConference.setOnClickListener(this);
        if (binding.buttonExpand != null)
            binding.buttonExpand.setOnClickListener(this);
//        binding.buttonExpand.setVisibility(View.GONE);

        if (viewPager == null)
            startLiveSwitch();
        else
            new Handler().postDelayed(() -> {
                startLiveSwitch();
            }, 300);

    }

    @Override
    public void onResume() {
        if (remoteExamFragment != null && remoteExamFragment.getCurrentFragment() != null && !remoteExamFragment.getCurrentFragment().isDeviceNotFoundDialogShowing())
            remoteExamViewModel.getLiveSwitch().sendAvailabilityCommand(true, null);
        super.onResume();
    }

    @Override
    public void onStop() {
        remoteExamViewModel.getLiveSwitch().sendAvailabilityCommand(false, AvailabilityReason.AppInBackground);
        super.onStop();
    }

    private ChatFragment getChatFragment() {
        if (portraitExamAdapter != null)
            return portraitExamAdapter.getChatFragment();
        return null;
    }

    private VideoFragment getVideoFragment() {
        if (portraitExamAdapter != null)
            return portraitExamAdapter.getVideoFragment();
        return null;
    }

    @Override
    public View getCurrentView() {
        return binding.getRoot();
    }

    public void initViewPager() {
        if (viewPager == null) {
            initViewPagerOld();
            return;
        }
        viewPager.setOffscreenPageLimit(3);

        portraitExamAdapter = new PortraitExamAdapter(this, remoteExamViewModel);
        viewPager.setAdapter(portraitExamAdapter);
        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {
                super.onPageScrolled(position, positionOffset, positionOffsetPixels);
                setCurrentItemViewPager(position);
            }
        });

        viewPager.setCurrentItem(PortraitExamAdapter.CONFERENCE_POSITION);

        if(binding.viewPagerNavChat == null || binding.viewPagerNavConference == null || binding.viewPagerNavSensor == null) return;

        binding.viewPagerNavChat.setOnClickListener(v -> viewPager.setCurrentItem(PortraitExamAdapter.CHAT_POSITION));
        binding.viewPagerNavConference.setOnClickListener(v -> viewPager.setCurrentItem(PortraitExamAdapter.CONFERENCE_POSITION));
        binding.viewPagerNavSensor.setOnClickListener(v -> viewPager.setCurrentItem(PortraitExamAdapter.SENSOR_POSITION));

        remoteExamFragment = portraitExamAdapter.getRemoteExamFragment();
        remoteExamFragment.setRemoteExamViewModel(remoteExamViewModel);
        remoteExamViewModel.getLiveDataMessage().observe(getViewLifecycleOwner(), iceLinkMessages -> {
            if (viewPager.getCurrentItem() == PortraitExamAdapter.CHAT_POSITION) return;
            if(iceLinkMessages == null || iceLinkMessages.isEmpty()) return;
            isChatNotifying = true;
            ValueAnimator chatAnim = new ValueAnimator();
            chatAnim.setIntValues(getContext().getColor(R.color.white),getContext().getColor(R.color.mw_red));
            chatAnim.setEvaluator(new ArgbEvaluator());
            chatAnim.addUpdateListener(animation -> {
                if(binding.imageViewChat == null) return;
                if (viewPager.getCurrentItem() == PortraitExamAdapter.CHAT_POSITION) {
                    chatAnim.cancel();
                    isChatNotifying = false;
                    binding.viewPagerNavChat.setCardBackgroundColor(getContext().getColor(R.color.mw_blue_new_light));
                }
                else binding.viewPagerNavChat.setCardBackgroundColor((Integer) animation.getAnimatedValue());
            });
            chatAnim.setDuration(500);
            chatAnim.setRepeatCount(8);
            chatAnim.setRepeatMode(ValueAnimator.REVERSE);
            chatAnim.start();
        });
        if (getResources().getBoolean(R.bool.isPhone)) {
            remoteExamViewModel.getShouldForceViewPagerToSensorFragment().observe(getViewLifecycleOwner(), shouldForceViewPagerToSensorFragment -> {
                if (shouldForceViewPagerToSensorFragment && viewPager != null && viewPager.getCurrentItem() != PortraitExamAdapter.SENSOR_POSITION)
                    viewPager.setCurrentItem(PortraitExamAdapter.SENSOR_POSITION);
            });
        }
    }

    private void setCurrentItemViewPager(int position){
        if(isViewPagerNavBarNull()) return;
        resetAllViewPagerNavItems();
        switch(position){
            case PortraitExamAdapter.CHAT_POSITION:
                isChatNotifying = false;
                binding.viewPagerNavChatDot.setVisibility(View.VISIBLE);
                binding.imageViewChat.setColorFilter(getContext().getColor(R.color.white));
                binding.viewPagerNavChat.setCardBackgroundColor(getContext().getColor(R.color.mw_blue_new_light));
                break;
            case PortraitExamAdapter.CONFERENCE_POSITION:
                binding.viewPagerNavConferenceDot.setVisibility(View.VISIBLE);
                binding.imageViewConference.setColorFilter(getContext().getColor(R.color.white));
                binding.viewPagerNavConference.setCardBackgroundColor(getContext().getColor(R.color.mw_blue_new_light));
                break;
            case PortraitExamAdapter.SENSOR_POSITION:
                binding.viewPagerNavSensorDot.setVisibility(View.VISIBLE);
                binding.imageViewSensor.setColorFilter(getContext().getColor(R.color.white));
                binding.viewPagerNavSensor.setCardBackgroundColor(getContext().getColor(R.color.mw_blue_new_light));
                break;
        }
    }
    private void resetAllViewPagerNavItems(){
        binding.viewPagerNavChatDot.setVisibility(View.INVISIBLE);
        binding.viewPagerNavConferenceDot.setVisibility(View.INVISIBLE);
        binding.viewPagerNavSensorDot.setVisibility(View.INVISIBLE);


        binding.imageViewChat.setColorFilter(getContext().getColor(R.color.mw_gray_w));
        binding.imageViewConference.setColorFilter(getContext().getColor(R.color.mw_gray_w));
        binding.imageViewSensor.setColorFilter(getContext().getColor(R.color.mw_gray_w));

        if(!isChatNotifying)
            binding.viewPagerNavChat.setCardBackgroundColor(getContext().getColor(R.color.white));
        binding.viewPagerNavConference.setCardBackgroundColor(getContext().getColor(R.color.white));
        binding.viewPagerNavSensor.setCardBackgroundColor(getContext().getColor(R.color.white));
    }

    private boolean isViewPagerNavBarNull() {
        if(binding.viewPagerNavChatDot == null || binding.viewPagerNavConferenceDot == null || binding.viewPagerNavSensorDot == null) return true;
        if(binding.imageViewChat == null || binding.imageViewConference == null || binding.imageViewSensor == null) return true;
        if(binding.viewPagerNavChat == null || binding.viewPagerNavConference == null || binding.viewPagerNavSensor == null) return true;

        return false;
    }

    public void initViewPagerOld() {
        binding.viewpagerContainer.setOffscreenPageLimit(2);
        remoteExamAdapter = new RemoteExamAdapter(getChildFragmentManager(), 0);
        binding.viewpagerContainer.setAdapter(remoteExamAdapter);
        remoteExamFragment = remoteExamAdapter.getRemoteExamFragment();
        remoteExamFragment.setRemoteExamViewModel(remoteExamViewModel);
    }

    public void showRemoteExamFragment() {
        UtilityManager.hideKeyboard(getActivity());

        if (remoteExamFragment == null) {
            remoteExamFragment = new RemoteExamFragment();
            remoteExamFragment.setRemoteExamViewModel(remoteExamViewModel);
        }

        getActivity().getSupportFragmentManager().beginTransaction().replace(R.id.layoutMainContainer, remoteExamFragment).commit();
    }

    public void showChatFragment() {
        UtilityManager.hideKeyboard(getActivity());

        if (chatFragment == null) {
            chatFragment = new ChatFragment();
            chatFragment.setRemoteExamViewModel(remoteExamViewModel);
        }

        getActivity().getSupportFragmentManager().beginTransaction().replace(R.id.layoutChatContainer, chatFragment).commit();
    }

    @Override
    public void ReadingReceived(MedWandReading medWandReading) {
//        if(remoteExamViewModel != null) {
//            try{
//                remoteExamViewModel.ReadingReceived(medWandReading);
//            }catch (Exception exception){
//                MWLog.e(exception);
//            }
//        }
    }

    @Override
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.buttonExit:
                GenericAlertDialog customAlertDialog = new GenericAlertDialog(
                        getActivity(),
                        getString(R.string.exit_session),
                        getString(R.string.are_you_sure),
                        getString(R.string.text_yes_exit),
                        v -> {
                            UtilityManager.processedDeepLink = false;
                            UtilityManager.currentDeepLink = null;
                            NavController navController = Navigation.findNavController(requireView());
                            if (remoteExamViewModel != null) {
                                remoteExamViewModel.sendExitMessage();
                                remoteExamViewModel.getRemoteExamFragment().onEndSelfExam(navController);
                            }
                            stop();
                        },
                        getString(R.string.cancel),
                        null
                );
                customAlertDialog.show();
                break;
            case R.id.buttonJoinConference: {
                binding.buttonJoinConference.setVisibility(View.GONE);
                remoteExamViewModel.getLiveSwitch().joinTheConference();
                break;
            }
            case R.id.buttonExpand: {
                binding.setExpendedFullScreen(!binding.getExpendedFullScreen());

                binding.setIsConferenceFullScreen(!binding.getIsConferenceFullScreen());

                LinearLayout.LayoutParams layoutParams = (LinearLayout.LayoutParams) binding.layoutVideoChat.getLayoutParams();
                if (binding.getIsConferenceFullScreen()) {
                    layoutParams.setMargins(0, 0, 0, 0);
                    binding.layoutVideoChat.setLayoutParams(layoutParams);
                } else {
                    int marginValue = (int) getResources().getDimension(R.dimen.dimen_10_dp);
                    layoutParams.setMargins(marginValue, marginValue, 0, marginValue);
                    binding.layoutVideoChat.setLayoutParams(layoutParams);
                }

                break;
            }
        }
    }

    public void showRemoteExamFullScreen(boolean fullscreen) {
        if (fullscreen) {
            binding.layoutChatContainer.setVisibility(View.GONE);
            binding.layoutMainContainer.setVisibility(View.GONE);
        } else {
            binding.layoutChatContainer.setVisibility(View.VISIBLE);
            binding.layoutMainContainer.setVisibility(View.VISIBLE);
        }
    }

    public void startMessageAnimation() {
        /*countMessage = 0;
        if(!showingAnimation)
            new Thread(() -> {
                binding.buttonChatMessage.setCardBackgroundColor(ContextCompat.getColor(getContext(), R.color.mw_light_gray_w));
                while (countMessage++ < 10){
                    if(binding.messageIcon != null && getContext() != null)
                        binding.messageIcon.setColorFilter(ContextCompat.getColor(getContext(), R.color.mw_green_w), android.graphics.PorterDuff.Mode.SRC_IN);
//                    binding.messageIcon.setBackgroundColor(getResources().getColor(R.color.mw_green_w, null));
                    try { Thread.sleep(200); }catch (Exception ex){}
                        if(binding.messageIcon != null && getContext() != null)
                    binding.messageIcon.setColorFilter(ContextCompat.getColor(getContext(), R.color.mw_light_gray_5), android.graphics.PorterDuff.Mode.SRC_IN);
//                    binding.messageIcon.setBackgroundColor(getResources().getColor(R.color.mw_light_gray_5, null));
                    try { Thread.sleep(200); }catch (Exception ex){}
                }
                binding.buttonChatMessage.setCardBackgroundColor(ContextCompat.getColor(getContext(), R.color.white));

                showingAnimation = false;
            }).start();

        showingAnimation = true;*/
    }

    @Override
    public void onChanged(List<IceLinkMessage> iceLinkMessages) {
        startMessageAnimation();
    }

    @Override
    public void onNothingSelected(AdapterView<?> adapterView) {

    }

    public FragmentContainerRemoteExamBinding getBinding() {
        return binding;
    }

    public void registerRemoteContextMenu(View view, EncodingInfo[] encodings) {
        String id = view.getContentDescription().toString();
        recvEncodings = new ArrayList<>();
        remoteExamViewModel.getLiveSwitch().contextMenuItemFlag.put(id + "DisableAudio", false);
        remoteExamViewModel.getLiveSwitch().contextMenuItemFlag.put(id + "DisableVideo", false);
        if (encodings != null && encodings.length > 1) {
            for (int i = 0; i < encodings.length; i++) {
                int bitrate = getBitrate(encodings[i].toString());
                recvEncodings.add(bitrate);
                remoteExamViewModel.getLiveSwitch().contextMenuItemFlag.put(id + prefix + bitrate, i == 0);
            }
        }
        registerForContextMenu(view);
    }

    private int getBitrate(String encoding) {
        String[] str = encoding.split(",");
        for (int i = 0; i < str.length; i++) {
            if (str[i].contains("Bitrate")) {
                return Integer.parseInt(str[i].split(":")[1].trim());
            }
        }
        return 0;
    }

    public void registerLocalContextMenu(View view, VideoEncodingConfig[] encodings) {
        String id = view.getContentDescription().toString();
        sendEncodings = new ArrayList<>();
        remoteExamViewModel.getLiveSwitch().contextMenuItemFlag.put("MuteAudio", false);
        remoteExamViewModel.getLiveSwitch().contextMenuItemFlag.put("MuteVideo", false);
        remoteExamViewModel.getLiveSwitch().contextMenuItemFlag.put("DisableAudio", false);
        remoteExamViewModel.getLiveSwitch().contextMenuItemFlag.put("DisableVideo", false);
        if (encodings != null && encodings.length > 1) {
            for (int i = 0; i < encodings.length; i++) {
                int bitrate = getBitrate(encodings[i].toString());
                sendEncodings.add(bitrate);
                remoteExamViewModel.getLiveSwitch().contextMenuItemFlag.put(id + prefix + bitrate, true);
            }
        }
        registerForContextMenu(view);
    }

    private void startLiveSwitch() {
        if (!localMediaStarted) {
            List<Fragment> fragments = getActivity().getSupportFragmentManager().getFragments();
//            final VideoChatFragment videoChatFragment = (VideoChatFragment)(fragments.get(0) instanceof VideoChatFragment ? fragments.get(0) : fragments.get(1));
//            final TextChatFragment textChatFragment = (TextChatFragment)(fragments.get(0) instanceof TextChatFragment ? fragments.get(0) : fragments.get(1));

            remoteExamViewModel.getLiveSwitch().videoChatFragmentLayout = this;

            RelativeLayout videoContainer = binding.videoContainer;
            if (viewPager != null) {
                videoContainer = portraitExamAdapter.getVideoContainer();
            }

            RelativeLayout finalVideoContainer = videoContainer;

            IAction0 startFn = () -> {
                remoteExamViewModel.getLiveSwitch().startLocalMedia(this, finalVideoContainer).then(o -> {
                    return remoteExamViewModel.getLiveSwitch().joinAsync(chatFragment);
                }, e -> {
                    medWandViewModel.getMWLogInstance().error(UtilityManager.getCurrentMethodName(), "", "Could not start local media");
                });
            };

            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
                List<String> requiredPermissions = new ArrayList<>(3);

                if (ContextCompat.checkSelfPermission(getContext(), Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
                    requiredPermissions.add(Manifest.permission.RECORD_AUDIO);
                }
                if (ContextCompat.checkSelfPermission(getContext(), Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
                    requiredPermissions.add(Manifest.permission.CAMERA);
                }
                //if (ContextCompat.checkSelfPermission(getContext(), Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                    //requiredPermissions.add(Manifest.permission.WRITE_EXTERNAL_STORAGE);
                //}
                if (ContextCompat.checkSelfPermission(getContext(), Manifest.permission.READ_PHONE_STATE) != PackageManager.PERMISSION_GRANTED) {
                    requiredPermissions.add(Manifest.permission.READ_PHONE_STATE);
                }

                if (requiredPermissions.size() == 0) {
                    startFn.invoke();
                } else {
                    if (shouldShowRequestPermissionRationale(Manifest.permission.RECORD_AUDIO) || shouldShowRequestPermissionRationale(Manifest.permission.CAMERA)
                            //|| shouldShowRequestPermissionRationale(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                            || shouldShowRequestPermissionRationale(Manifest.permission.READ_PHONE_STATE)) {
                        Toast.makeText(getActivity(), "Access to camera, microphone, storage, and phone call state is required", Toast.LENGTH_SHORT).show();
                    }

                    requestPermissions(requiredPermissions.toArray(new String[0]), 1);
                    return;
                }
            } else {
                startFn.invoke();
            }
        }
        localMediaStarted = true;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == 1) {
            // stream api not used here bc not supported under api 24

            boolean permissionsGranted = true;
            for (int grantResult : grantResults) {
                if (grantResult != PackageManager.PERMISSION_GRANTED) {
                    permissionsGranted = false;
                }
            }

            if (permissionsGranted) {
                startLiveSwitch();
            } else {
                Toast.makeText(getContext(), "Cannot connect without access to camera and microphone", Toast.LENGTH_SHORT).show();
//                for (int i = 0; i < grantResults.length; i++) {
//                    if (grantResults[i] != PackageManager.PERMISSION_GRANTED) {}
//                }
                stop();
            }
        } else {
            Toast.makeText(getContext(), "Unknown permission requested", Toast.LENGTH_SHORT).show();
        }
    }

    public void stop() {
//        if (localMediaStarted)
//        {
        binding.setIsMicMute(false);
        userPreferenceMicMuted = false;
        remoteExamViewModel.muteMic(false);
        Future<Object> promise = remoteExamViewModel.getLiveSwitch().leaveAsync();
        if (promise == null) {
            stopLocalMediaAndFinish();
        } else {
            promise.then(new IAction1<Object>() {
                @Override
                public void invoke(Object o) {
                    stopLocalMediaAndFinish();
                }
            }).fail(new IAction1<Exception>() {
                @Override
                public void invoke(Exception e) {
                    medWandViewModel.getMWLogInstance().error(UtilityManager.getCurrentMethodName(), "", "Could not leave conference");
                }
            });
        }
//        }
        localMediaStarted = false;
    }

    private void stopLocalMediaAndFinish() {
        remoteExamViewModel.getLiveSwitch().stopLocalMedia().then(new IAction1<LocalMedia>() {
            @Override
            public void invoke(LocalMedia o) {

            }
        }).fail(new IAction1<Exception>() {
            @Override
            public void invoke(Exception e) {
                medWandViewModel.getMWLogInstance().error(UtilityManager.getCurrentMethodName(), "", "Could not stop local media");
            }
        });
    }

    public void updateSpinnerCameraSelection(SourceInput[] sourceInputs, SourceInput currentSourceInput) {
        if (sourceInputs == null || sourceInputs.length == 0) {
            binding.spinnerCameraSelection.setVisibility(View.GONE);
            return;
        }
        initializingCameraSelection = true;

        Spinner cameraSelectionSpinner = null;

        if(binding.spinnerCameraSelection != null)
            cameraSelectionSpinner = binding.spinnerCameraSelection;
        else if (getVideoFragment() != null && getVideoFragment().getSpinnerCameraSelection() != null)
            cameraSelectionSpinner = getVideoFragment().getSpinnerCameraSelection();

        cameraSelectionSpinner.setVisibility(View.VISIBLE);

        ArrayAdapter<SourceInput> adapter = new ArrayAdapter<SourceInput>(getContext(), android.R.layout.simple_spinner_item, sourceInputs);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        cameraSelectionSpinner.setAdapter(adapter);
        cameraSelectionSpinner.setOnItemSelectedListener(this);

        String currentSourceInputName = "Front";
        if (currentSourceInput != null) {
            currentSourceInputName = currentSourceInput.toString();
        }
        for (int i = 0; i < sourceInputs.length; i++) {
            if (sourceInputs[i].toString().contains(currentSourceInputName)) {
                cameraSelectionSpinner.setSelection(i);
                break;
            }
        }
    }

    @Override
    public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
//        if(!initializingCameraSelection)
        remoteExamViewModel.changeCamera((SourceInput) adapterView.getItemAtPosition(i));
        initializingCameraSelection = false;
    }

    public void onDoctorJoinedTheSession() {
        if (getActivity() != null)
            getActivity().runOnUiThread(() -> {
                binding.buttonExit.setVisibility(View.GONE);
            });

        onSomeoneJoinedTheSession();
    }

    public void onSomeoneJoinedTheSession() {
//        remoteExamViewModel.muteSpeaker(binding.getIsSpeakerMute());
        remoteExamViewModel.muteMic(binding.getIsMicMute());
    }

    public void onDoctorLeftTheSession() {
        if (getActivity() != null)
            getActivity().runOnUiThread(() -> {
                binding.buttonExit.setVisibility(View.VISIBLE);
                if (remoteExamFragment != null) {
                    if (remoteExamFragment.getCurrentFragment() != null)
                        remoteExamFragment.getCurrentFragment().onDoctorLeftTheExam(v -> {
                            remoteExamFragment.onClickId(R.id.buttonHome);
                        });

//                    new Handler().postDelayed(()->{
//                        remoteExamFragment.onClickId(R.id.buttonHome, (v) -> {
//                        });
//                    }, 200);
                }
            });
    }


    public void onKeyPressed(int keyCode) {

        if (chatFragment != null) {
            chatFragment.onKeyPressed(keyCode);
        }
    }

    public boolean addRemoteView(FrameLayout view) {
        if (portraitExamAdapter != null) {
            portraitExamAdapter.getVideoFragment().addRemoteView(view);
            return true;
        }

        return false;
    }
}
