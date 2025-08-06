package com.medwand.clientapp.liveswitch;

import android.content.Context;
import android.view.View;

import com.medwand.clientapp.ui.fragments.sensors.BaseCameraFragment;
import com.medwand.clientapp.utility.CameraMode;

import fm.liveswitch.AudioConfig;
import fm.liveswitch.AudioSource;
import fm.liveswitch.LayoutScale;
import fm.liveswitch.VideoConfig;
import fm.liveswitch.VideoSource;
import fm.liveswitch.ViewSink;
import fm.liveswitch.android.CameraPreview;
import fm.liveswitch.yuv.ImageConverter;

import java.util.List;

public class CameraLocalMediaOtoscope extends LocalMedia<View> {
    private CameraPreview viewSink;
    private VideoConfig videoConfig = new VideoConfig(640, 480, 30);
    //private Controller mwCamera;
    //private MultiCameraClient.ICamera mwCamera;
    private List<BaseCameraFragment.MWCameraInterface> mwCameraInterfaces;
    private LiveSwitch liveSwitch;

    @Override
    protected ViewSink<View> createViewSink() {
        return null;
    }

    @Override
    protected VideoSource createVideoSource() {
        return new CustomVideoSource(mwCameraInterfaces);
    }


    public CameraLocalMediaOtoscope(Context context, boolean enableSoftwareH264, boolean disableAudio, boolean disableVideo, AecContext aecContext, boolean enableSimulcast, List<BaseCameraFragment.MWCameraInterface> mwCameraInterfaces, LiveSwitch liveSwitch) {
        super(context, enableSoftwareH264, disableAudio, disableVideo, aecContext);
        this.context = context;
        //this.mwCamera = mwCamera;
        this.mwCameraInterfaces = mwCameraInterfaces;
        this.liveSwitch = liveSwitch;

        viewSink = new CameraPreview(context, LayoutScale.Contain);

        this.setVideoSimulcastDisabled(!enableSimulcast);

        super.initialize();
    }

    public View getView()
    {
        return viewSink.getView();
    }

    public void setCameraMode(@CameraMode.CameraModeType int cameraMode) {
        double targetScale = CameraMode.getTargetScale(cameraMode);

        if(getActiveVideoConverter() == null){
            return;
        }

        ((ImageConverter)getActiveVideoConverter()).setTargetScale(targetScale);
    }

    public void setPendingCallBack(View.OnClickListener callback){
        ((CustomVideoSource)getVideoSource()).setCameraReadyCallback(callback);
    }

    @Override
    protected AudioSource createAudioSource(AudioConfig audioConfig) {
        return new CustomAudioSourceStethoscope2(this.context, audioConfig, liveSwitch);
    }

//    public void setMwCamera(MultiCameraClient.ICamera mwCamera) {
//        this.mwCamera = mwCamera;
//        ((CustomVideoSource)getVideoSource()).setMwCamera(mwCamera);
//    }
}