package com.medwand.clientapp.ui.fragments.sensors;

import android.Manifest;
import android.animation.Animator;
import android.animation.ObjectAnimator;
import android.app.ActivityManager;
import android.content.ComponentCallbacks2;
import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.*;
import android.hardware.usb.UsbDevice;
import android.media.MediaPlayer;
import android.opengl.GLES20;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Html;
import android.view.*;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.widget.*;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.jiangdg.ausbc.MultiCameraClient;
import com.jiangdg.ausbc.callback.ICameraStateCallBack;
import com.jiangdg.ausbc.callback.IDeviceConnectCallBack;
import com.jiangdg.ausbc.callback.IPreviewDataCallBack;
import com.jiangdg.ausbc.camera.CameraUVC;
import com.jiangdg.ausbc.camera.bean.CameraRequest;
import com.jiangdg.ausbc.render.env.RotateType;
import com.jiangdg.ausbc.utils.Logger;
import com.jiangdg.ausbc.utils.SettableFuture;
import com.jiangdg.ausbc.widget.AspectRatioTextureView;
import com.jiangdg.ausbc.widget.IAspectRatio;
import com.jiangdg.usb.USBMonitor;
import com.medwand.clientapp.databinding.FragmentCameraBinding;
import com.medwand.clientapp.model.MWRecord;
import com.medwand.clientapp.model.MedWandStatusNaming;
import com.medwand.clientapp.model.RunnableContainer;
import com.medwand.clientapp.ui.fragments.summary.CameraRecordFragment;
import com.medwand.clientapp.R;
import com.medwand.clientapp.ui.dialogs.GenericAlertDialog;
import com.medwand.clientapp.ui.dialogs.GenericFullScreenDialog;
import com.medwand.clientapp.utility.CameraMode;
import com.medwand.clientapp.utility.Constants;
import com.medwand.clientapp.utility.MWTutorial;
import com.medwand.clientapp.utility.UtilityManager;

import fm.liveswitch.Future;
import kotlin.jvm.internal.TypeIntrinsics;
import mw.medwandcomm.MedWandStatus;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Copyright (c) 2020 MedWand Solutions, Inc
 *
 * @author Created by Yadrian Serrano Garcia on 6/23/20
 */
public class BaseCameraFragment extends BaseExamFragment implements ICameraStateCallBack, IPreviewDataCallBack, SeekBar.OnSeekBarChangeListener, CompoundButton.OnCheckedChangeListener, View.OnClickListener, PopupMenu.OnMenuItemClickListener, AdapterView.OnItemSelectedListener, ComponentCallbacks2{ //, ComponentCallbacks2

    protected FragmentCameraBinding binding;
    protected int statusBarColor;
    protected Handler handler;
    protected Handler handlerZoomMove;
    protected final int CONTROL_TIMER = 3000;
    //protected List<MWSize> supportedSizeList;
    protected boolean showCameraControls;
    protected boolean statusNoUpdated;

    private List<Integer> helpImages;
    private int helpImagePosition;
    private boolean capturePhoto;
    private boolean processingError;
    private View.OnClickListener photoCapturedCallBack;
    private @CameraMode.CameraModeType int selectedCameraMode = CameraMode.NONE;
    private @CameraMode.CameraModeType int pendingCameraMode = CameraMode.NONE;

    private View.OnClickListener switchFilterPendingAction;
    private View.OnClickListener switchFilterFailAction;
    private View.OnClickListener switchFilterPendingActionLocal;
    //private MWOtoscopeObserver mwOtoscopeObserver = null;
    private MultiCameraClient mCameraClient = null;
    private IAspectRatio mCameraView = null;
    private HashMap<Integer, MultiCameraClient.ICamera> mCameraMap = null;
    private SettableFuture<MultiCameraClient.ICamera> mCurrentCamera = null;
    private AtomicBoolean mRequestPermission;
    private List<MWCameraInterface> mwCameraInterfaces = null;


    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentCameraBinding.inflate(inflater, container, false);
        mRequestPermission = new AtomicBoolean(false);
        mCameraMap = new HashMap<>();
        mwCameraInterfaces = new ArrayList<>();

//        resumingFirstTime = true;
        initView();

        return binding.getRoot();
    }

    @Override
    public void initView() {
        resumingFirstTime = true;
        medWandViewModel.getMWLogInstance().verbose(UtilityManager.getCurrentMethodName(), "", "");
        super.initView();

        /*UtilityManager.medWandCommV2 = null;
        try {
            if(UtilityManager.medWandCommV2 != null) {
                MWLog.e("FullStopSensor in initView");
                UtilityManager.medWandCommV2.FullStopSensor();
            }
        }catch (Exception ex){
            MWLog.e(ex);
        }*/

        if(getResources().getBoolean(R.bool.isPhone) && !isRemoteExam() && !UtilityManager.displayedCameraTutorial(getContext()) && UtilityManager.getMWSettings().isShowHelpInstructions()) {
            showTutorialDialog(MWTutorial.CAMERA);
//            new Handler(Looper.getMainLooper()).postDelayed(()->{
//                UtilityManager.showVideoDialog(getActivity(), MWTutorial.CAMERA);
//            }, 60);
        }else{
//            UtilityManager.showVideoDialog(getActivity(), MWTutorial.CAMERA);
        }

        binding.setIsCameraReady(false);
        binding.setEnableReviewButton(true);

        binding.setShowProgress(true);
        binding.setAutoFocus(true);

        binding.setIsIRCamera(true);
        binding.setIsRemoteExam(isRemoteExam());

        binding.setIsOtoscopeMode(false);
        binding.setCameraMode(CameraMode.NONE);

        binding.buttonBrightness.setOnClickListener(this);
        binding.buttonContrast.setOnClickListener(this);
        binding.buttonFocus.setOnClickListener(this);
        binding.buttonExpand.setOnClickListener(this);
        binding.buttonSettings.setOnClickListener(this);

        binding.buttonCapture.setOnClickListener(this);
        binding.layoutCamera.setOnClickListener(this);

        binding.seekBarBrightness.setOnSeekBarChangeListener(this);
        binding.seekBarContrast.setOnSeekBarChangeListener(this);
        binding.seekBarFocus.setOnSeekBarChangeListener(this);
        binding.setCurrentState(getString(R.string.connecting));
        binding.setIsCapturing(false);

        initTutorial();

        handler = new Handler();
        handlerZoomMove = new Handler();

        deselectControlButtons();
        binding.setExpandActive(false);

        binding.seekBarWhiteLed.setEnabled(false);
        binding.seekBarFocus.setEnabled(false);

        binding.decreaseLight.setEnabled(false);
        binding.increaseLight.setEnabled(false);

        showCameraControls = true;
        binding.layoutControls.setVisibility(View.GONE);

        binding.setPhotoTaken(0);
        if(examRecordViewModel.getPatientRecord() != null && examRecordViewModel.getPatientRecord().getCameraPhotos() != null)
            binding.setPhotoTaken(examRecordViewModel.getPatientRecord().getCameraPhotos().size());


        binding.decreaseLight.setOnClickListener(this);
        binding.increaseLight.setOnClickListener(this);
        binding.decreaseFocus.setOnClickListener(this);
        binding.increaseFocus.setOnClickListener(this);

        binding.switchAutoFocus.setOnCheckedChangeListener(this);

        if(binding.layoutCardViewInformation != null) {
            binding.layoutCardViewInformation.leftButtonContainer.setVisibility(View.GONE);
            binding.layoutCardViewInformation.rightButtonContainer.setVisibility(View.GONE);
            binding.layoutCardViewInformation.textViewCurrentImagePosition.setVisibility(View.GONE);
            binding.layoutCardViewInformation.buttonPrevious.setOnClickListener(this);
            binding.layoutCardViewInformation.buttonNext.setOnClickListener(this);
            binding.layoutCardViewInformation.buttonPlayVideo.setOnClickListener(this);
            binding.setShowPlayVideo(false);
            helpImages = new LinkedList<>();
            helpImages.add(R.drawable.ic_camera_1);
            helpImagePosition = 0;
            binding.layoutCardViewInformation.imageTutorial.setImageResource(helpImages.get(helpImagePosition));
            binding.layoutCardViewInformation.textViewHelpText.setText(Html.fromHtml(getString(R.string.tutorial_camera)));
        }

        binding.helpButton.setOnClickListener((v)->{
            showTutorialDialog(MWTutorial.CAMERA);
        });


        binding.buttonReview.setOnClickListener(this);

        initSpinnerCameraMode();

        initCameraControls();

        updateMedWandStatus( MedWandStatusNaming.CONNECTING );

        binding.layoutControlOtoscope.layoutControl.setAlpha(0.2f);

        checkMedWandAvailable();
    }

    public void initCamera(){
        updateMedWandStatus(MedWandStatusNaming.CONNECTING);

        binding.cameraView.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View view, MotionEvent motionEvent) {
                return true;
            }
        });

        initCameraResolution();

        connectToCamera();
    }

    private void initCameraControls() {
        binding.layoutControlOtoscope.buttonZoomOut.setOnClickListener((v)->{
            zoomCamera(false);
        });
        binding.layoutControlOtoscope.buttonZoomIn.setOnClickListener((v)->{
            zoomCamera(true);
        });
        binding.layoutControlOtoscope.buttonZoomReset.setOnClickListener((v)->{
            resetCameraZoom();
        });
        binding.layoutControlOtoscope.buttonMoveLeft.setOnClickListener((v)->{
            moveCamera(true, false);
        });
        binding.layoutControlOtoscope.buttonMoveRight.setOnClickListener((v)->{
            moveCamera(true, true);
        });
        binding.layoutControlOtoscope.buttonMoveUp.setOnClickListener((v)->{
            moveCamera(false,  false);
        });
        binding.layoutControlOtoscope.buttonMoveDown.setOnClickListener((v)->{
            moveCamera(false, true);
        });
        binding.layoutControlOtoscope.buttonMoveReset.setOnClickListener((v)->{
            resetCameraPosition();
        });

    }

    public void resetCameraZoom(){
        updateLayoutZoomMoveControlVisibility();
        binding.layoutCameraContainer.setScaleX(1);
        binding.layoutCameraContainer.setScaleY(1);
    }

    public void updateLayoutZoomMoveControlVisibility(){
        binding.layoutControlOtoscope.layoutControl.setAlpha(1.0f);
        handlerZoomMove.removeCallbacksAndMessages(null);
        handlerZoomMove.postDelayed(()->{
//            binding.layoutControlOtoscope.layoutControl.setAlpha(0.2f);
            ObjectAnimator animator = ObjectAnimator.ofFloat(binding.layoutControlOtoscope.layoutControl, "alpha", 1f, 0.2f);
            animator.setDuration(300);
            animator.start();

        }, 5000);
    }

    public void zoomCamera(boolean up){
        updateLayoutZoomMoveControlVisibility();
        float scale = 0.1f;
        if(isRemoteExam())
            scale = 0.02f;
        if(!up){
            scale *=-1;
        }
        if(binding.layoutCameraContainer.getScaleX() + scale < 1) return;
        binding.layoutCameraContainer.setScaleX(binding.layoutCameraContainer.getScaleX() + scale);
        binding.layoutCameraContainer.setScaleY(binding.layoutCameraContainer.getScaleY() + scale);
    }

    public void moveCamera(boolean horizontal, boolean add){
        updateLayoutZoomMoveControlVisibility();
        float move = 6;
        if(isRemoteExam)
            move = 14;
        if(!add) move *= -1;
        if(horizontal){
            binding.cameraView.setX(binding.cameraView.getX() + move);
        }else{
            binding.cameraView.setY(binding.cameraView.getY() + move);
        }
    }

    public void resetCameraPosition(){
        updateLayoutZoomMoveControlVisibility();
        binding.cameraView.setX(0);
        binding.cameraView.setY(0);
    }

    public void connectToCameraInLocalMode(){
        SelfExamFragment.sensorButtonsEnabled = false;
        sensorIsBusy = true;
        processingError = false;
        if(!medWandSession.isMedWandAttached() || !(medWandSession.getMedWandStatus() == MedWandStatus.Connected || medWandSession.getMedWandStatus() == MedWandStatus.Ready || medWandSession.getMedWandStatus() == MedWandStatus.Reading || medWandSession.getMedWandStatus() == MedWandStatus.Starting)){
            updateMedWandStatus( MedWandStatusNaming.CONNECTING );
            connectToMedWandDevice();
        }else{
            initCamera();
        }
    }

    private void initSpinnerCameraMode(){
        binding.spinnerCameraMode.setVisibility(View.GONE);
        binding.buttonNone.setOnClickListener((v)->{
            if(sensorIsBusy) return;
                changeCameraMode(CameraMode.NONE, null);
                binding.setEnableReviewButton(true);
        });
        binding.buttonOtoscope.setOnClickListener((v)->{
            if(sensorIsBusy) return;

            if(selectedCameraMode == CameraMode.NONE) {
                switchFilterPendingActionLocal = (v1)->{ changeCameraMode(CameraMode.OTOSCOPE, null); };
                pendingCameraMode = CameraMode.OTOSCOPE;
                connectToCameraInLocalMode();
            }else
            changeCameraMode(CameraMode.OTOSCOPE, null);
        });
//        binding.buttonOtoscopePro.setOnClickListener((v)->{
//            if(selectedCameraMode == CameraMode.NONE) {
//                switchFilterPendingActionLocal = (v1)->{ changeCameraMode(CameraMode.OTOSCOPE_PRO, null); };
//                connectToCameraInLocalMode();
//            }else
//                changeCameraMode(CameraMode.OTOSCOPE_PRO, null);
//        });
        binding.buttonDermatoscope.setOnClickListener((v)->{
            if(sensorIsBusy) return;

            if(selectedCameraMode == CameraMode.NONE) {
                switchFilterPendingActionLocal = (v1)->{ changeCameraMode(CameraMode.DERMATOSCOPE, null); };
                pendingCameraMode = CameraMode.DERMATOSCOPE;
                connectToCameraInLocalMode();
            }else
                changeCameraMode(CameraMode.DERMATOSCOPE, null);
        });
    }

    private void initCameraResolution() {
        // Ben - We don't need to set the initial resolution here anymore
    }

    public void initTutorial(){
    }

    public void connectToCamera() {
        if (UtilityManager.hasCameraPermissionsForMedWand(getActivity())) {
            try {
                updateMedWandStatus(MedWandStatusNaming.PERMISSION_REQUESTED);
                // NEW
                IAspectRatio cameraView = getCameraView();
                if (cameraView instanceof TextureView) handleTextureView((TextureView) cameraView);
                else if (cameraView instanceof SurfaceView) handleSurfaceView((SurfaceView) cameraView);
                else cameraView = null;

                mCameraView = cameraView;
                if (cameraView == null) {
                    // offscreen render
                    registerMultiCamera();
                } else {
                    ViewGroup.LayoutParams layoutParams = new FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            Gravity.CENTER
                    );
                    if (getCameraViewContainer() != null) {
                        getCameraViewContainer().removeAllViews();
                        getCameraViewContainer().addView((View) mCameraView, layoutParams);
                    }
                }
                binding.cameraView.setVisibility(View.VISIBLE); // Set visible here so that onSurfaceAvailable() gets called
                // Ben - we don't need to explicitly call connect() anymore - handled within mCameraClient
                //medWandViewModel.otoscopeComm.connect(binding.cameraView);
//                binding.setShowProgress(otoscopeComm.isRequestingCameraFirstTime());
            } catch (Exception ex) {/* ignore */}
        } else {
            updateMedWandStatus(MedWandStatusNaming.PERMISSION_REQUESTED);
            requestPermissions(new String[]{Manifest.permission.CAMERA}, Constants.REQUEST_CAMERA_PERMISSION);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {

        if (grantResults.length > 0) {
            switch (requestCode) {
                case Constants.REQUEST_CAMERA_PERMISSION:
                    if (grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                        connectToCamera();
                    } else {
//                        Navigation.findNavController(requireView()).navigateUp();
                        processPermissionDenied();
                        showPermissionErrorDialog(getString(R.string.camera_permission_required));
                    }
                    break;
                case Constants.REQUEST_STORAGE_PERMISSION:
                    // changed because storage permission never granted and not needed
                    binding.buttonCapture.callOnClick();
//                    if (grantResults[0] == PackageManager.PERMISSION_GRANTED) {
//                        binding.buttonCapture.callOnClick();
//                    } else {
//                        UtilityManager.showSnackbar(getActivity(), getCurrentView(), getString(R.string.camera_storage_permission_required), MWSnackbar.NOTIFICATION);
//                    }
                    break;
            }
        }

    }

    @Override
    public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
        switch (seekBar.getId()) {
            case R.id.seekBarBrightness:
                try {
                    // Ben - removed, unused
                    //medWandViewModel.otoscopeComm.setBrightness(seekBar.getProgress());
                } catch (Exception ex) {
                }
                break;
            case R.id.seekBarContrast:
                try {
                    // Ben - removed, unused
                    //medWandViewModel.otoscopeComm.setContrast(seekBar.getProgress());
                } catch (Exception ex) {
                }
                break;
            case R.id.seekBarFocus:
                try{
                    if(binding.getIsCameraReady()) {
                        binding.seekBarFocus.setEnabled(false);
//                        otoscopeComm.setDynamicFocus(seekBar.getProgress());

                        setFocusOtoscope(seekBar.getProgress());

                        new Handler(Looper.getMainLooper()).postDelayed(()->{
                            if(getActivity() != null){
                                getActivity().runOnUiThread(()->{
                                    binding.seekBarFocus.setEnabled(!binding.getAutoFocus());
                                });
                            }
                        }, 100);
                    }

                }catch (Exception ex){}
                break;
        }
    }

    public void setFocusOtoscope(int progress){
        setManualFocus(progress);
    }

    @Override
    public void onStartTrackingTouch(SeekBar seekBar) {
        handler.removeCallbacksAndMessages(null);
    }

    @Override
    public void onStopTrackingTouch(SeekBar seekBar) {
        addTimerToControlButtons();
    }

    public void resetCameraAutoFocus(){
        binding.switchAutoFocus.setChecked(true);
    }

    @Override
    public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
        binding.switchAutoFocus.setEnabled(false);
        if(buttonView.getId() == binding.switchAutoFocus.getId()){
            int focusValue = 0;
            try{
                if(!isChecked){
                    focusValue = 50;
                    binding.setAutoFocus(false);
                }else {
                    binding.setAutoFocus(true);
                }
            }catch (Exception ex){}

            boolean isAutoFocus = binding.getAutoFocus();

            binding.seekBarFocus.setEnabled(!isAutoFocus);

            try{
                //medWandViewModel.otoscopeComm.setAutoFocus(isAutoFocus); Ben - replaced this
                setAutoFocus(isAutoFocus);
            }catch (Exception ex){
            }

            int finalFocusValue = focusValue;
            new Handler(Looper.getMainLooper()).postDelayed(()->{
                try{
                    binding.seekBarFocus.setProgress(finalFocusValue);
                }catch (Exception ex){
                }

                if(SelfExamFragment.sensorButtonsEnabled) return;

                binding.switchAutoFocus.setEnabled(true);
            }, 100);

        }
    }

    @Override
    public void onResume() {
        super.onResume();
        initResume();
    }

    public void initResume() {
        medWandSession.stopSensor();

        if(showCameraControls){
            showCameraControls = false;
//            animateControls(true);
        }

        if(selfExamFragment != null) selfExamFragment.updateLoadingPage(false);

        if(!statusNoUpdated) {
            statusNoUpdated = true;
            if(resumingFirstTime)
                updateMedWandStatus( MedWandStatusNaming.NO_STARTED);
            resumingFirstTime = false;
        }
        // Stop Navigation Lock
        if(selfExamFragment != null) selfExamFragment.stopNavigationLock();
    }

    @Override
    public void onPause() {
        super.onPause();
        shutdownPause();
//        capturePhoto = false;
//        otoscopeComm.unregisterCameraListener(this);
    }

    public void shutdownPause() {
        capturePhoto = false;
//        medWandViewModel.otoscopeComm.unregisterCameraListener(this);
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        context.registerComponentCallbacks(this);
    }

    @Override
    public void onDetach() {
        requireContext().unregisterComponentCallbacks(this);
        super.onDetach();

        binding.seekBarWhiteLed.setProgress(0);
        disconnectCamera();
    }

    public void disconnectCamera(){
        capturePhoto = false;
        unRegisterMultiCamera();
        medWandSession.setLedWhiteIntensity(0);
    }

    @Override
    public void onStart() {
        super.onStart();
        initStart();
//        statusBarColor = getActivity().getWindow().getStatusBarColor();
    }

    public void initStart() {
        statusBarColor = getActivity().getWindow().getStatusBarColor();
    }

    @Override
    public void onStop() {
        super.onStop();
//        getActivity().getWindow().setStatusBarColor(statusBarColor);
    }

    @Override
    public void onClick(View v) {
        boolean addTimer = false;
        switch (v.getId()) {
            case R.id.buttonBrightness:
                handler.removeCallbacksAndMessages(null);
                if (binding.getBrightnessActive()) {
                    binding.setBrightnessActive(false);
                } else {
                    deselectControlButtons();
                    binding.setBrightnessActive(true);
                    addTimer = true;
                }
                break;
            case R.id.buttonContrast:
                handler.removeCallbacksAndMessages(null);
                if (binding.getContrastActive()) {
                    binding.setContrastActive(false);
                } else {
                    deselectControlButtons();
                    binding.setContrastActive(true);
                    addTimer = true;
                }
                break;
            case R.id.buttonFocus:
                handler.removeCallbacksAndMessages(null);
                if (binding.getFocusActive()) {
                    binding.setFocusActive(false);
                } else {
                    deselectControlButtons();
                    binding.setFocusActive(true);
                    addTimer = true;
                }
                break;
            case R.id.buttonCapture:
                if (UtilityManager.checkStoragePermission(this)) {
                    sensorIsBusy = true;
                    binding.buttonCapture.setText(R.string.waiting);
                    binding.buttonCapture.setEnabled(false);
                    binding.setEnableReviewButton(false);
                    startCaptureCountdown();
                }
                break;
            case R.id.buttonExpand:
                deselectControlButtons();
                binding.setExpandActive(!binding.getExpandActive());
//                otoscopeComm.expandImage(binding.getExpandActive());
                break;
            case R.id.layoutCamera:
                deselectControlButtons();
                break;
            case R.id.buttonSettings:
                deselectControlButtons();
                showPopup(v);
                break;
            case R.id.decreaseLight:
                binding.seekBarWhiteLed.incrementProgressBy(-1);
                break;
            case R.id.increaseLight:
                binding.seekBarWhiteLed.incrementProgressBy(1);
                break;
            case R.id.decreaseFocus:
                if(!binding.getAutoFocus() && binding.getIsCameraReady())
                    binding.seekBarFocus.incrementProgressBy(-1);
                break;
            case R.id.increaseFocus:
                if(!binding.getAutoFocus() && binding.getIsCameraReady())
                    binding.seekBarFocus.incrementProgressBy(1);
                break;
            case R.id.buttonReview:{
                if(binding.getPhotoTaken() == null || binding.getPhotoTaken() <= 0) break;

                CameraRecordFragment cameraRecordFragment = new CameraRecordFragment();
                cameraRecordFragment.setSelfExamFragment(true);
                GenericFullScreenDialog customAlertDialog = new GenericFullScreenDialog(getActivity(), getString(R.string.review_camera), cameraRecordFragment, (v1)->{
                    binding.setPhotoTaken(examRecordViewModel.getPatientRecord().getCameraPhotos().size());
                });
                customAlertDialog.show(getChildFragmentManager(),"dialog");
                break;
            }
            case R.id.buttonPlayVideo:{
                UtilityManager.showVideoDialog(getActivity(), MWTutorial.CAMERA, requireView());
                break;
            }
        }

        if (addTimer)
            addTimerToControlButtons();
    }
    public void startCaptureCountdown(){
        binding.captureCountDown.setVisibility(View.VISIBLE);
        binding.setIsCapturing(true);
        Timer timer = new Timer();
        binding.captureCountDown.setText("5");
        timer.schedule(new TimerTask() {
            int counter = 5;
            Handler handler = new Handler(Looper.getMainLooper());
            @Override
            public void run() {
                counter--;
                handler.post(() -> binding.captureCountDown.setText(Integer.toString(counter)));
                medWandViewModel.getMWLogInstance().verbose(UtilityManager.getCurrentMethodName(), Integer.toString(counter), "");

                if(counter <= 0) {
                    medWandViewModel.getMWLogInstance().verbose(UtilityManager.getCurrentMethodName(),"", "counter <= 0");
                    timer.cancel();
                    handler.post(() -> capturePhoto(null));
                }
            }
        },1000, 1000);

    }

    public void capturePhoto(View.OnClickListener photoCapturedCallBack){
        this.photoCapturedCallBack = photoCapturedCallBack;
        MediaPlayer mediaPlayer = MediaPlayer.create(getContext(), R.raw.camera);
        mediaPlayer.start();
        playCapturePhotoAnimation();
        // NEW - capture image with new library
        capturePhoto = true;
//        if(medWandViewModel.otoscopeComm != null)
//            medWandViewModel.otoscopeComm.capturePicture();
        //binding.captureCountDown.setVisibility(View.GONE);
        //sensorIsBusy = false;
    }

    public void animateControls(boolean show){
        animateControlLayout(show);
        animateCaptureLayout(show);
    }

    public void animateControlLayout(boolean show){

        float distance = getResources().getDimensionPixelSize(R.dimen.distanceCameraControls);
        if(show){
            binding.layoutControls.setVisibility(View.VISIBLE);
            float currentY = binding.layoutControls.getY();
            binding.layoutControls.animate().y(distance * -1).setDuration(0).setListener(new Animator.AnimatorListener() {
                @Override
                public void onAnimationStart(Animator animator) {

                }

                @Override
                public void onAnimationEnd(Animator animator) {
                    binding.layoutControls.animate().y(currentY).setDuration(500);
                }

                @Override
                public void onAnimationCancel(Animator animator) {

                }

                @Override
                public void onAnimationRepeat(Animator animator) {

                }
            });
        }else{
            binding.layoutControls.animate().y(distance * -1).setDuration(500).setListener(new Animator.AnimatorListener() {
                @Override
                public void onAnimationStart(Animator animator) {

                }

                @Override
                public void onAnimationEnd(Animator animator) {
                    binding.layoutControls.setVisibility(View.GONE);
                }

                @Override
                public void onAnimationCancel(Animator animator) {

                }

                @Override
                public void onAnimationRepeat(Animator animator) {

                }
            });
        }

    }

    public void animateCaptureLayout(boolean show){

        float distance = getResources().getDimensionPixelSize(R.dimen.distanceCameraCaptureButton);
        if(show){
            binding.buttonCapture.setVisibility(View.VISIBLE);

            binding.buttonCapture.animate().alpha(0).setDuration(0).setListener(new Animator.AnimatorListener() {
                @Override
                public void onAnimationStart(Animator animator) {

                }

                @Override
                public void onAnimationEnd(Animator animator) {
                    binding.buttonCapture.animate().alpha(1).setDuration(500);
                }

                @Override
                public void onAnimationCancel(Animator animator) {

                }

                @Override
                public void onAnimationRepeat(Animator animator) {

                }
            });
        }else{
            binding.buttonCapture.animate().alpha(0).setDuration(500).setListener(new Animator.AnimatorListener() {
                @Override
                public void onAnimationStart(Animator animator) {

                }

                @Override
                public void onAnimationEnd(Animator animator) {
                    binding.buttonCapture.setVisibility(View.GONE);
                }

                @Override
                public void onAnimationCancel(Animator animator) {

                }

                @Override
                public void onAnimationRepeat(Animator animator) {

                }
            });
        }

    }

    public void playCapturePhotoAnimation() {
        AlphaAnimation alphaAnimation = new AlphaAnimation(1.0f, 0.0f);
        alphaAnimation.setDuration(200);
        alphaAnimation.setRepeatCount(0);
        binding.layoutAnim.startAnimation(alphaAnimation);
        alphaAnimation.setAnimationListener(new Animation.AnimationListener() {
            @Override
            public void onAnimationStart(Animation animation) {
                binding.layoutAnim.setAlpha(1.0f);
                binding.layoutAnim.setVisibility(View.VISIBLE);
            }

            @Override
            public void onAnimationEnd(Animation animation) {
                binding.layoutAnim.setVisibility(View.GONE);
            }

            @Override
            public void onAnimationRepeat(Animation animation) {

            }
        });
    }

    public void addTimerToControlButtons() {
        handler.removeCallbacksAndMessages(null);
        handler.postDelayed(() -> {
            deselectControlButtons();
        }, CONTROL_TIMER);
    }

    public void deselectControlButtons() {
        binding.setBrightnessActive(false);
        binding.setContrastActive(false);
        binding.setFocusActive(false);
        binding.setSettingActive(false);
    }

    public void showPermissionErrorDialog(String message){
        GenericAlertDialog customAlertDialog = new GenericAlertDialog(getActivity(), getString(R.string.permission_denied), message,
                getString(R.string.ok), null, null, null);

        customAlertDialog.show();
    }

    public void onError(Exception e) {
        processingError = true;

        if(e != null && e.getMessage() != null && (e.getMessage().contains("We need your permission") || e.getMessage().contains("permission denied"))){
            processPermissionDenied();

            if(switchFilterFailAction != null){
                switchFilterFailAction.onClick(null);
                switchFilterFailAction = null;
                switchFilterPendingAction = null;
            }

            if(!processingError)
                showPermissionErrorDialog(e.getMessage());
            return;
        }

        updateMedWandStatus(MedWandStatusNaming.NOT_FOUND);
        if(switchFilterFailAction != null){
            switchFilterFailAction.onClick(null);
            switchFilterFailAction = null;
            switchFilterPendingAction = null;
        }

        if(processingError)return;

        GenericAlertDialog customAlertDialog = new GenericAlertDialog(
                getActivity(),
                getString(R.string.camera_failure),
                getString(R.string.camera_failure_description),
                getString(R.string.ok),
                (v)->{
                    if(BaseCameraFragment.this.isAdded() && selfExamFragment != null)
                        selfExamFragment.switchToHome(null);
                    },
                null,
                null
        );
        customAlertDialog.show();
    }

    public void showPopup(View view) {
        // Ben - removed this, appears unused
    }

    @Override
    public boolean onMenuItemClick(MenuItem item) {
        String[] arrayText = item.getTitle().toString().split(" x ");
        int width = Integer.parseInt(arrayText[0]);
        int height = Integer.parseInt(arrayText[1]);
        //medWandViewModel.otoscopeComm.updateResolution(width, height, binding.cameraView); Ben - replaced this
        mCurrentCamera.get().setRenderSize(width, height);
//        binding.setShowProgress(true);

        UtilityManager.saveResolution(getContext(), item.getTitle().toString());

        Toast.makeText(getContext(), "Updating resolution to " + item.getTitle(), Toast.LENGTH_SHORT).show();

//        animateControls(true);

        return false;
    }

    @Override
    public View getCurrentView() {
        return binding.getRoot();
    }

    @Override
    public int getTutorialType() {
        return MWTutorial.CAMERA;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        shutdownDestroy();
//        if(UtilityManager.medWandCommV2 != null) {
//            try {
//                UtilityManager.medWandCommV2.LedWhiteIntensity(0);
//            } catch (Exception e) {}
//        }
    }

    public void shutdownDestroy(){
        medWandSession.setLedWhiteIntensity(0);
//        if(UtilityManager.medWandCommV2 != null) {
//            try {
//                UtilityManager.medWandCommV2.LedWhiteIntensity(0);
//            } catch (Exception e) {}
//        }
    }

    @Override
    public void onItemSelected(AdapterView<?> adapterView, View view, int pos, long l) {
        //String selected = adapterView.getItemAtPosition(pos).toString();
        changeCameraMode(pos, null);
    }

    public void changeCameraMode(@CameraMode.CameraModeType int cameraMode, View.OnClickListener callback){
        changeCameraMode(cameraMode, null, callback);
    }

    public void changeCameraMode(@CameraMode.CameraModeType int cameraMode, RunnableContainer runnableContainer, View.OnClickListener callback){
//        checkMemoryStatus();

        // otoscopeComm.isConnected() boolean added because otoscopeComm is never null
        //if(medWandViewModel.otoscopeComm == null || !medWandViewModel.otoscopeComm.isConnected()) return; Ben - replaced this
        if (mCameraClient == null) return;

        resetCameraAutoFocus();

        sensorIsBusy = true;

        this.selectedCameraMode = cameraMode;

        binding.setCameraMode(cameraMode);

        int[] newResolution = CameraMode.getResolution(cameraMode);
        if(cameraMode == CameraMode.NONE){
            medWandSession.setLedWhiteIntensity(0);
//            if(UtilityManager.medWandCommV2 != null) {
//                try {
//                    UtilityManager.medWandCommV2.LedWhiteIntensity(0);
//                } catch (Exception e) {
//                    e.printStackTrace();
//                }
//            }
            binding.seekBarWhiteLed.setEnabled(false);
            binding.seekBarWhiteLed.setProgress(0);
            // Ben - this library lets us make cameraView invisible when off
            binding.cameraView.setVisibility(View.INVISIBLE);

            // Ben - removed this
//            if(medWandViewModel.otoscopeComm != null)
//                medWandViewModel.otoscopeComm.disconnect();
            if (mCameraClient != null) unRegisterMultiCamera();

            SelfExamFragment.sensorButtonsEnabled = true;
            sensorIsBusy = false;
        }else {
            binding.seekBarWhiteLed.setEnabled(true);
            binding.cameraView.setVisibility(View.VISIBLE);
            //medWandViewModel.otoscopeComm.updateResolution(newResolution[0], newResolution[1], binding.cameraView);
            updateResolution(newResolution[0], newResolution[1]);
        }
        binding.setIsOtoscopeMode(cameraMode == CameraMode.OTOSCOPE || cameraMode == CameraMode.OTOSCOPE_PRO);
        resetAllCameraControls();

        if(cameraMode == CameraMode.NONE){
            Future<Object> future = updateMedWandStatusFuture(MedWandStatusNaming.NO_STARTED);
            if (future != null) future.then(o -> {
                if(callback != null) callback.onClick(null);
                sensorIsBusy = false;
            });
            else {
                if(callback != null) callback.onClick(null);
                sensorIsBusy = false;
            }
            binding.setIsCameraReady(false);
            binding.seekBarFocus.setEnabled(false);
            binding.switchAutoFocus.setChecked(true);
            binding.switchAutoFocus.setEnabled(false);
            binding.decreaseLight.setEnabled(false);
            binding.increaseLight.setEnabled(false);
        }else {
            binding.decreaseLight.setEnabled(true);
            binding.increaseLight.setEnabled(true);
//            binding.seekBarFocus.setEnabled(!binding.switchAutoFocus.isChecked());
            if(lastMedWandStatusNaming != MedWandStatusNaming.CONNECTING) { //binding.getIsCameraReady() && Ben - removed this condition, preventing first Connected status in Remote Exam
                if (runnableContainer == null) {
                    updateMedWandStatus(MedWandStatusNaming.CONNECTED_OSCOPES);
                }
                else {
                    runnableContainer.setRunnable(new Runnable() {
                        @Override
                        public void run() {
                            updateMedWandStatus(MedWandStatusNaming.CONNECTED_OSCOPES);
                        }
                    });
                }
            }
            if(callback != null) callback.onClick(null);
            sensorIsBusy = false;
        }

        if(cameraMode == CameraMode.OTOSCOPE_PRO){
            binding.cameraView.setScaleY(-1);
            binding.cameraView.setScaleX(-1);
        }else{
            binding.cameraView.setScaleY(1);
            binding.cameraView.setScaleX(1);
        }

//        if(callback != null){
//            callback.onClick(null);
//        }
//        sensorIsBusy = false;
    }

    @Override
    public void onNothingSelected(AdapterView<?> adapterView) {

    }

    public void resetAllCameraControls(){
        binding.layoutControlOtoscope.buttonMoveReset.callOnClick();
        binding.layoutControlOtoscope.buttonZoomReset.callOnClick();
    }

    @Override
    public void onTrimMemory(int level) {
        switch (level) {

            case ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN:
//                releaseMemory();
                /*
                   Release any UI objects that currently hold memory.

                   The user interface has moved to the background.
                */

                break;

            case ComponentCallbacks2.TRIM_MEMORY_RUNNING_MODERATE:
                releaseMemory();
            case ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW:
                releaseMemory();
            case ComponentCallbacks2.TRIM_MEMORY_RUNNING_CRITICAL:
                releaseMemory();
                /*
                   Release any memory that your app doesn't need to run.

                   The device is running low on memory while the app is running.
                   The event raised indicates the severity of the memory-related event.
                   If the event is TRIM_MEMORY_RUNNING_CRITICAL, then the system will
                   begin killing background processes.
                */

                break;

            case ComponentCallbacks2.TRIM_MEMORY_BACKGROUND:
            case ComponentCallbacks2.TRIM_MEMORY_MODERATE:
            case ComponentCallbacks2.TRIM_MEMORY_COMPLETE:

                releaseMemory();
                /*
                   Release as much memory as the process can.

                   The app is on the LRU list and the system is running low on memory.
                   The event raised indicates where the app sits within the LRU list.
                   If the event is TRIM_MEMORY_COMPLETE, the process will be one of
                   the first to be terminated.
                */

                break;

            default:
//                releaseMemory();
                /*
                  Release any non-critical data structures.

                  The app received an unrecognized memory level value
                  from the system. Treat this as a generic low-memory message.
                */

                break;
        }
    }

    public void releaseMemory(){
        if(binding.spinnerCameraMode.getSelectedItemPosition() != 4)
            binding.spinnerCameraMode.setSelection(4);
    }

    public void checkMemoryStatus(){
        if(getActivity() == null || !isAdded()) return;
        ActivityManager activityManager = (ActivityManager) getActivity().getSystemService(Context.ACTIVITY_SERVICE);
        ActivityManager.MemoryInfo memoryInfo = new ActivityManager.MemoryInfo();
        activityManager.getMemoryInfo(memoryInfo);

        long MBValue = 1024 * 1024;
    }

    @Override
    public void onMedWandReady() {
        super.onMedWandReady();
        getActivity().runOnUiThread(()->{
            updateMedWandStatus( MedWandStatusNaming.CONNECTING );
            initCamera();
        });
    }

    @Override
    public void notifyMedWandAvailable() {
        if (!isRemoteExam()) return;
        if (isNavigating) {
            remoteExamViewModel.getLiveSwitch().sendCommand("$cmd!ACK|Camera");
            selfExamFragment.stopNavigationLock();
        }
        remoteExamViewModel.getLiveSwitch().sendCommand("$cmd!ACK|CameraMode|None");
        remoteExamViewModel.getLiveSwitch().sendCommand("$status!|false");
        super.notifyMedWandAvailable();
    }

    @Override
    public void StatusChanged(MedWandStatus medWandStatus) {
        super.StatusChanged(medWandStatus);
        if(medWandStatus == MedWandStatus.Ready) updateMedWandStatus(MedWandStatusNaming.NO_STARTED);
    }

    @Override
    public void OnDeviceDetached() {
        changeCameraMode(CameraMode.NONE, null);
        if (isRemoteExam())
            remoteExamViewModel.getLiveSwitch().sendCommand("$cmd!ACK|CameraMode|None");
        binding.setEnableReviewButton(true);
        updateMedWandStatus(MedWandStatusNaming.DEVICE_DISCONNECTED);
        showMedWandNotFoundDialog();
        super.OnDeviceDetached();
    }

    @Override
    public void DeviceErrorReceived(Exception e) {
        super.DeviceErrorReceived(e);
//        getActivity().runOnUiThread(()->{
//
////            startStopStreaming(false);
//
//            deviceNotFoundCounter++;
//            if(deviceNotFoundCounter > 3)
//            if(binding.getMedwandStatus() != MedWandStatusNaming.NOT_FOUND) {
//                GenericAlertDialog customAlertDialog = new GenericAlertDialog(
//                        getActivity(),
//                        getString(R.string.device_not_found),
//                        getString(R.string.connection_error_troubleshooting),
//                        getString(R.string.ok),
//                        (v) -> updateMedWandStatus(MedWandStatusNaming.NOT_FOUND),
//                        null,
//                        null
//                );
//
//                customAlertDialog.setOnDismissListener(dialogInterface -> {
//                    updateMedWandStatus(MedWandStatusNaming.NOT_FOUND);
//
//                    if(switchFilterFailAction != null){
//                        switchFilterFailAction.onClick(null);
//                        switchFilterFailAction = null;
//                        switchFilterPendingAction = null;
//                    }
//                });
//
//                updateMedWandStatus(MedWandStatusNaming.NOT_FOUND_WAITING_FOR_USER);
//                customAlertDialog.show();
//            }
//        });
    }

    @Override
    public void OnPermissionChanged(boolean permissionGranted) {
        super.OnPermissionChanged(permissionGranted);

        if(!permissionGranted)
            getActivity().runOnUiThread(()-> {
                processPermissionDenied();
            });
    }

    public void processPermissionDenied(){
//        disconnectDevice();
        updateMedWandStatus(MedWandStatusNaming.PERMISSION_DENIED);
        if(switchFilterFailAction != null){
            switchFilterFailAction.onClick(null);
            switchFilterFailAction = null;
            switchFilterPendingAction = null;
        }

        SelfExamFragment.sensorButtonsEnabled = true;
        sensorIsBusy = false;
    }

    public void updateMedWandStatus(MedWandStatusNaming medWandStatusNaming){
        if(medWandStatusNaming == MedWandStatusNaming.NO_STARTED && lastMedWandStatusNaming == MedWandStatusNaming.PERMISSION_DENIED) return;
        lastMedWandStatusNaming = medWandStatusNaming;

        if(medWandStatusNaming == MedWandStatusNaming.NOT_FOUND || medWandStatusNaming == MedWandStatusNaming.NO_STARTED){
            binding.setIsCameraReady(false);
        }

        String statusName = medWandStatusNaming.getNamingStatus();
//        if(medWandStatusNaming == MedWandStatusNaming.CONNECTING){
//            statusName = statusName.replaceAll("true", "false");
//        }

        String localStatusName = medWandStatusNaming.getNaming();

        String cameraMode = CameraMode.getName(selectedCameraMode);
        statusName = statusName.replaceAll("<FILTER>", cameraMode);
        localStatusName = localStatusName.replaceAll("<FILTER>", cameraMode);

        binding.setMedwandStatus(medWandStatusNaming);
        binding.setMedwandStatusText(localStatusName);

        if(isRemoteExam)
            remoteExamViewModel.getLiveSwitch().sendCommandData("$status!" + statusName);

        if(medWandStatusNaming == MedWandStatusNaming.NOT_FOUND || medWandStatusNaming == MedWandStatusNaming.NO_STARTED){
            SelfExamFragment.sensorButtonsEnabled = true;
            sensorIsBusy = false;
        }
    }

    // Same as updateMedWandStatus() except returns a Future
    public Future<Object> updateMedWandStatusFuture(MedWandStatusNaming medWandStatusNaming) {
        if(medWandStatusNaming == MedWandStatusNaming.NO_STARTED && lastMedWandStatusNaming == MedWandStatusNaming.PERMISSION_DENIED) return null;
        lastMedWandStatusNaming = medWandStatusNaming;

        if(medWandStatusNaming == MedWandStatusNaming.NOT_FOUND || medWandStatusNaming == MedWandStatusNaming.NO_STARTED){
            binding.setIsCameraReady(false);
        }

        String statusName = medWandStatusNaming.getNamingStatus();
//        if(medWandStatusNaming == MedWandStatusNaming.CONNECTING){
//            statusName = statusName.replaceAll("true", "false");
//        }

        String localStatusName = medWandStatusNaming.getNaming();

        String cameraMode = CameraMode.getName(selectedCameraMode);
        statusName = statusName.replaceAll("<FILTER>", cameraMode);
        localStatusName = localStatusName.replaceAll("<FILTER>", cameraMode);

        binding.setMedwandStatus(medWandStatusNaming);
        binding.setMedwandStatusText(localStatusName);

//        if(isRemoteExam)
//            remoteExamViewModel.getLiveSwitch().sendCommandData("$status!" + statusName);

        if(medWandStatusNaming == MedWandStatusNaming.NOT_FOUND || medWandStatusNaming == MedWandStatusNaming.NO_STARTED){
            SelfExamFragment.sensorButtonsEnabled = true;
            sensorIsBusy = false;
        }
        if(isRemoteExam)
            return remoteExamViewModel.getLiveSwitch().sendCommandDataFuture("$status!" + statusName);
        else return null;
    }

    public void otoscopeConnectToDevice(@CameraMode.CameraModeType int cameraMode, View.OnClickListener pendingAction, View.OnClickListener failAction) {
        // Ben - changed otoscopeComm null check to mCameraClient
        if(!medWandSession.isMedWandAttached() || mCameraClient == null || selectedCameraMode == CameraMode.NONE) {
            this.switchFilterPendingAction = pendingAction;
            this.switchFilterFailAction = failAction;
            updateMedWandStatus( MedWandStatusNaming.CONNECTING);
            pendingCameraMode = cameraMode;
            connectToMedWandDevice();
        }else {
            if(isRemoteExam) // Lock the Doctor side when we start changing camera modes - unlocked when done changing modes
                remoteExamViewModel.getLiveSwitch().sendCommandData("$status!|true");
            pendingAction.onClick(null);
        }
    }

    @Override
    public void onDoctorLeftTheExam(View.OnClickListener onClickListenerCallback) {
        super.onDoctorLeftTheExam(onClickListenerCallback);
        changeCameraMode(CameraMode.NONE, (v)->{
            disconnectCamera();
            if (onClickListenerCallback != null) onClickListenerCallback.onClick(null);
        });
    }

    @Override
    public void startStopStreaming(boolean startStreaming, boolean sleepMode) {
        super.startStopStreaming(startStreaming, sleepMode);
        if(!startStreaming){
            changeCameraMode(CameraMode.NONE, null);
        }
    }

    // New Camera library functions
    private void handleTextureView(TextureView textureView) {
        textureView.setSurfaceTextureListener(new TextureView.SurfaceTextureListener() {
            @Override
            public void onSurfaceTextureAvailable(@NonNull SurfaceTexture surface, int width, int height) {
                registerMultiCamera();
            }

            @Override
            public void onSurfaceTextureSizeChanged(@NonNull SurfaceTexture surface, int width, int height) {
                surfaceSizeChanged(width, height);
            }

            @Override
            public boolean onSurfaceTextureDestroyed(@NonNull SurfaceTexture surface) {
                unRegisterMultiCamera();
                return false;
            }

            @Override
            public void onSurfaceTextureUpdated(@NonNull SurfaceTexture surface) {/*Ignore*/}
        });
    }

    private void handleSurfaceView(SurfaceView surfaceView) {
        // This function is probably never reached but here just in case
        surfaceView.getHolder().addCallback(new SurfaceHolder.Callback() {
            @Override
            public void surfaceCreated(@NonNull SurfaceHolder holder) { registerMultiCamera(); }

            @Override
            public void surfaceChanged(@NonNull SurfaceHolder holder, int format, int width, int height) {
                surfaceSizeChanged(width, height);
            }

            @Override
            public void surfaceDestroyed(@NonNull SurfaceHolder holder) { unRegisterMultiCamera(); }
        });
    }

    protected final void registerMultiCamera() {
        BaseCameraFragment baseCameraFragment = this;
        this.mCameraClient = new MultiCameraClient(requireContext(), new IDeviceConnectCallBack() {
            public void onAttachDev(UsbDevice device) {
                if (device != null) {
                    if (!mCameraMap.containsKey(device.getDeviceId())) {
                        MultiCameraClient.ICamera camera = generateCamera(requireContext(), device);
                        mCameraMap.put(device.getDeviceId(), camera);
                        if (!mRequestPermission.get()) {
                            UsbDevice cameraDevice = getDefaultCamera();
                            if (cameraDevice != null) {
                                if (device.getVendorId() == cameraDevice.getVendorId() && device.getProductId() == cameraDevice.getProductId()) {
                                    Logger.INSTANCE.i("CameraFragment", "default camera pid: " + device.getProductId() + ", vid: " + device.getVendorId());
                                    requestPermission(device);
                                }
                            } else requestPermission(device);
                        }
                    }
                }
            }

            public void onDetachDec(UsbDevice device) {
                Integer deviceId = device != null ? device.getDeviceId() : null;
                MultiCameraClient.ICamera camera = (MultiCameraClient.ICamera) TypeIntrinsics.asMutableMap(mCameraMap).remove(deviceId);
                if (camera != null) camera.setUsbControlBlock((USBMonitor.UsbControlBlock)null);
                mRequestPermission.set(false);
                try {
                    if (mCurrentCamera != null) mCurrentCamera.cancel(true);
                    mCurrentCamera = null;
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            public void onConnectDev(UsbDevice device, USBMonitor.UsbControlBlock ctrlBlock) {
                if (device == null) return;
                if (ctrlBlock == null) return;
                MultiCameraClient.ICamera camera = mCameraMap.get(device.getDeviceId());
                if (camera == null) return;
                camera.setUsbControlBlock(ctrlBlock);
                try {
                    if (mCurrentCamera != null) mCurrentCamera.cancel(true);
                    mCurrentCamera = null;
                } catch (Exception e) {
                    e.printStackTrace();
                }
                mCurrentCamera = new SettableFuture<>();
                mCurrentCamera.set(camera);
                camera.addPreviewDataCallBack(baseCameraFragment);
                openCamera(mCameraView);
                Logger.INSTANCE.i("CameraFragment", "camera connection. pid: " + device.getProductId() + ", vid: " + device.getVendorId());
                if(isRemoteExam()) { // Ben - moved this here, correct?
                    //remoteExamViewModel.setMedWandCommV2(UtilityManager.medWandCommV2);
                    //remoteExamViewModel.getLiveSwitch().setMedWandCommV2(UtilityManager.medWandCommV2);
                    remoteExamViewModel.getLiveSwitch().setMwCamera(getCurrentCamera());
                    remoteExamViewModel.getLiveSwitch().setMWCameraInterfaces(mwCameraInterfaces);
                    if (!remoteExamViewModel.getLiveSwitch().isSfuUpstreamChannelConnected())
                        remoteExamViewModel.startOtoscope();

                    if(switchFilterPendingAction != null){
                        switchFilterPendingAction.onClick(null);
                        switchFilterPendingAction = null;
//                        switchFilterFailAction = null;
                    }
                }
            }

            public void onDisConnectDec(UsbDevice device, USBMonitor.UsbControlBlock ctrlBlock) {
                closeCamera();
                mRequestPermission.set(false);
            }

            public void onCancelDev(UsbDevice device) {
                mRequestPermission.set(false);
                try {
                    if (mCurrentCamera != null) mCurrentCamera.cancel(true);
                    mCurrentCamera = null;
                    onError(new Exception("We need your permission to access MedWand camera."));
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
        mCameraClient.register();
    }

    private void unRegisterMultiCamera() {
        if (getCurrentCamera() != null) getCurrentCamera().removePreviewDataCallBack(this);
        mCameraMap.forEach((integer, camera) -> camera.closeCamera());
        mCameraMap.clear();
        if (mCameraClient != null){
            mCameraClient.unRegister();
            mCameraClient.destroy();
        }
        mCameraClient = null;
    }

    private void requestPermission(UsbDevice device) {
        mRequestPermission.set(true);
        mCameraClient.requestPermission(device);
    }
    private void openCamera(IAspectRatio iAspectRatio) {
        if (getCurrentCamera() != null) {
            getCurrentCamera().openCamera(iAspectRatio, getCameraRequest());
            getCurrentCamera().setCameraStateCallBack(this);
        }
    }

    private void closeCamera() {
        if (getCurrentCamera() != null) getCurrentCamera().closeCamera();
    }

    private void surfaceSizeChanged(int surfaceWidth, int surfaceHeight) {
        if (getCurrentCamera() != null) getCurrentCamera().setRenderSize(surfaceWidth, surfaceHeight);
    }

    private IAspectRatio getCameraView() { return new AspectRatioTextureView(requireContext()); }

    private ViewGroup getCameraViewContainer() { return binding.cameraView; }

    private MultiCameraClient.ICamera getCurrentCamera() {
        try {
            return mCurrentCamera.get(2, TimeUnit.SECONDS);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    private CameraRequest getCameraRequest() {
        int[] resolution = CameraMode.getResolution(pendingCameraMode);
        return new CameraRequest.Builder()
                .setPreviewWidth(resolution[0])
                .setPreviewHeight(resolution[1])
                .setRenderMode(CameraRequest.RenderMode.OPENGL)
                .setDefaultRotateType(RotateType.ANGLE_0)
                .setAudioSource(CameraRequest.AudioSource.SOURCE_SYS_MIC)
                .setPreviewFormat(CameraRequest.PreviewFormat.FORMAT_MJPEG)
                .setAspectRatioShow(true)
                .setCaptureRawImage(false)
                .setRawPreviewData(false)
                .create();
    }
    private MultiCameraClient.ICamera generateCamera(Context context, UsbDevice device) { return new CameraUVC(context, device); }
    private UsbDevice getDefaultCamera() { return null; }

    @Override //ICameraStateCallback
    public void onCameraState(@NotNull MultiCameraClient.ICamera self, @NotNull ICameraStateCallBack.State code, @org.jetbrains.annotations.Nullable String msg) {
        switch (code) {
            case OPENED:
                // Copied from onCameraInitialized() - correct?
                binding.setShowProgress(false);
                if (mwCameraInterfaces != null){
                    for (MWCameraInterface callback: mwCameraInterfaces) {
                        callback.onCameraOpened();
                    }
                }
                break;
            case CLOSED:
                break;
            case ERROR:
                onError(null);
                break;
        }
    }

    @Override // Replaces onFrameAvailable()
    public void onPreviewData(@org.jetbrains.annotations.Nullable byte[] data, int width, int height, @NotNull IPreviewDataCallBack.DataFormat format) {
        if (mwCameraInterfaces != null){
            for (MWCameraInterface callback: mwCameraInterfaces) {
                callback.onPreviewData(data, width, height, format);
            }
        }
        if(!binding.getIsCameraReady()) {
            if(getActivity() != null)
                getActivity().runOnUiThread(()->{
                    binding.setIsCameraReady(true);
                    // Ben - removed these because they were locking the doctor/patient when the camera is turned off
                    //SelfExamFragment.sensorButtonsEnabled = false;
                    //updateMedWandStatus(MedWandStatusNaming.CONNECTED_OSCOPES);
                    if(switchFilterPendingActionLocal != null){
                        switchFilterPendingActionLocal.onClick(null);
                    }
                });
        }
        if (capturePhoto) {
            capturePhoto = false;
            saveRgbaFrameAsJpeg(width, height);
        }
    }

    private void setAutoFocus(boolean isAutoFocus) {
        if (getCurrentCamera() == null || !(getCurrentCamera() instanceof CameraUVC)) return;
        ((CameraUVC)getCurrentCamera()).setAutoFocus(isAutoFocus);
    }

    private void setManualFocus (int focus) {
        if (getCurrentCamera() == null || !(getCurrentCamera() instanceof CameraUVC)) return;
        ((CameraUVC)getCurrentCamera()).setManualFocus(focus);
    }

    private void updateResolution(int width, int height) {
        if (getCurrentCamera() != null) getCurrentCamera().updateResolution(width, height);
    }

    private void saveRgbaFrameAsJpeg(int width, int height) {
        ByteBuffer byteBuffer = ByteBuffer.allocateDirect(width * height * 4);
        byteBuffer.order(ByteOrder.LITTLE_ENDIAN);
        GLES20.glReadPixels( // Automatically gets pixels from cameraView (OpenGL)
                0,
                0,
                width,
                height,
                GLES20.GL_RGBA,
                GLES20.GL_UNSIGNED_BYTE,
                byteBuffer
        );
        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        bitmap.copyPixelsFromBuffer(byteBuffer);
        Matrix matrix = new Matrix();
        matrix.postRotate(180); // Fix upside down image
        matrix.preScale(-1, 1); // Fix mirrored image
        bitmap = Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), matrix, true);
        try {
            String fullPath = generateImagePath();
            FileOutputStream fileOutputStream = new FileOutputStream(fullPath);
            boolean isSuccessful = bitmap.compress(Bitmap.CompressFormat.JPEG, 100, fileOutputStream);
            if (isSuccessful) {
                getActivity().runOnUiThread(()->{
                    initPatientRecord();
                    examRecordViewModel.getPatientRecord().CameraDeviceInfo = medWandSession.getMedWandDeviceInformation();
                    examRecordViewModel.getPatientRecord().setTotalCameraPhotos(examRecordViewModel.getPatientRecord().getTotalCameraPhotos() + 1);
                    MWRecord<String> mwRecord = new MWRecord<>();
                    Date currentDate = Calendar.getInstance().getTime();
                    mwRecord.setId(examRecordViewModel.getPatientRecord().getTotalCameraPhotos() + "");
                    mwRecord.setMode(CameraMode.getName(this.selectedCameraMode));
                    mwRecord.setDate(currentDate);
                    mwRecord.setData(fullPath);
                    mwRecord.setName("Otoscope " + mwRecord.getMode() + " " + String.format("%03d", examRecordViewModel.getPatientRecord().getTotalCameraPhotos()));
                    if (this instanceof CameraFragment) examRecordViewModel.getPatientRecord().getCameraPhotos().add(mwRecord);
                    else examRecordViewModel.getPatientRecord().getIrCameraPhotos().add(mwRecord);
                    if(this.photoCapturedCallBack != null) this.photoCapturedCallBack.onClick(null);
                    this.photoCapturedCallBack = null;
                    binding.setPhotoTaken(examRecordViewModel.getPatientRecord().getCameraPhotos().size());
                    binding.buttonCapture.setText(R.string.take_photo);
                    binding.buttonCapture.setEnabled(true);
                    binding.setIsCapturing(false);
                    binding.captureCountDown.setVisibility(View.GONE);
                    sensorIsBusy = false;
                    binding.setEnableReviewButton(true);
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private String generateImagePath() {
        Date date = Calendar.getInstance().getTime();
        DateFormat dateFormat = new SimpleDateFormat("yyyy_MM_dd_hh_mm_ss", Locale.US);
        String name = ".mw_" + dateFormat.format(date) + ".jpg";
        File file = new File (requireContext().getCacheDir(), name);
        return file.getAbsolutePath();
    }

    public interface MWCameraInterface {
        public void onPreviewData(@org.jetbrains.annotations.Nullable byte[] data, int width, int height, @NotNull IPreviewDataCallBack.DataFormat format);
        public void onCameraOpened();
    }
}