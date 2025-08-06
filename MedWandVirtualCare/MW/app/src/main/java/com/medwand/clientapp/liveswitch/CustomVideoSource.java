package com.medwand.clientapp.liveswitch;

import android.view.View;


import com.jiangdg.ausbc.callback.IPreviewDataCallBack;
import com.medwand.clientapp.ui.fragments.sensors.BaseCameraFragment;
import fm.liveswitch.DataBuffer;
import fm.liveswitch.Future;
import fm.liveswitch.Promise;
import fm.liveswitch.VideoBuffer;
import fm.liveswitch.VideoFormat;
import fm.liveswitch.VideoFrame;
import fm.liveswitch.VideoSource;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class CustomVideoSource extends VideoSource implements BaseCameraFragment.MWCameraInterface {

    //private MultiCameraClient.ICamera mwCamera;
    private List<BaseCameraFragment.MWCameraInterface> mwCameraInterfaces;
    private View.OnClickListener cameraReadyCallback;
    private boolean pendingCallback;

    public CustomVideoSource(List<BaseCameraFragment.MWCameraInterface> mwCameraInterfaces) {
        super(VideoFormat.getRgba());
        //this.mwCamera = mwCamera;
        this.mwCameraInterfaces = mwCameraInterfaces;
//        this.mwCamera.registerCameraListener(this);

    }

    @Override
    protected Future<Object> doStart() {
        Promise<Object> promise = new Promise<Object>();

        promise.resolve(null);

//        if(mwCamera != null) TODO replace this
//            mwCamera.registerCameraListener(this);
        if(mwCameraInterfaces != null) mwCameraInterfaces.add(this);

        return promise;
    }

    @Override
    protected Future<Object> doStop() {
        Promise<Object> promise = new Promise<Object>();

//        if(mwCamera != null) TODO replace this
//            mwCamera.unregisterCameraListener(this);
        if(mwCameraInterfaces != null) mwCameraInterfaces.remove(this);

        promise.resolve(null);
        return promise;
    }

    @Override
    public String getLabel() {
        return "MedWand_Camera";
    }

//    @Override
//    public void onCameraInitialized() {
//
//    }
//
//    @Override
//    public void onOpen() {
//
//    }
//
//    @Override
//    public void onClose() {
//
//    }
//
//    @Override
//    public void onStartPreview() {
//
//    }
//
//    @Override
//    public void onStopPreview() {
//
//    }
//
//    @Override
//    public void onError(Exception e) {
//
//    }

//    @Override TODO replace with IPreviewDataCallback
//    public void onFrameAvailable(ByteBuffer byteBuffer, int width, int height) {
//
//        byte[] byteArray = new byte[byteBuffer.remaining()];
//        byteBuffer.get(byteArray);
//
//        DataBuffer dataBuffer = DataBuffer.wrap(byteArray);
//        VideoBuffer videoBuffer = new VideoBuffer(width, height, dataBuffer, this.getOutputFormat());
//        VideoFrame videoFrame = new VideoFrame(videoBuffer);
//
//        this.raiseFrame(videoFrame);
//
//        if(pendingCallback){
//            pendingCallback = false;
//            if(cameraReadyCallback != null)
//                cameraReadyCallback.onClick(null);
//            cameraReadyCallback = null;
//        }
//    }

//    @Override
//    public void onCapturePicture(String s) {
//
//    }
//
//    @Override
//    public void onRecordedVideo(String s) {
//
//    }
//
//    @Override
//    public void onCameraDetached() {
//
//    }

    public void drawFrameInUI(byte[] byteArray, int width, int height){
//        Bitmap bitmap = getBitmap(byteArray);
//        if(bitmap != null)
//            customPreview.setImageBitmap(bitmap);
    }

//    public Bitmap getBitmap(byte[] mFrame){
//        int mFrameWidth = UVCCamera.DEFAULT_PREVIEW_WIDTH;
//        int mFrameHeight = UVCCamera.DEFAULT_PREVIEW_HEIGHT;
//
//        if (mFrame != null) {
//            YuvImage yuv = new YuvImage(mFrame, ImageFormat.NV21, mFrameWidth, mFrameHeight, null);
//            ByteArrayOutputStream os = new ByteArrayOutputStream(mFrame.length);
//            boolean result = yuv.compressToJpeg(new Rect(0, 0, mFrameWidth, mFrameHeight), 100, os);
//            if(result) {
//                byte[] bytes = os.toByteArray();
//                return BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
//            }
//        }
//
//        return null;
//    }

    public void setCameraReadyCallback(View.OnClickListener cameraReadyCallback) {
        this.cameraReadyCallback = cameraReadyCallback;
        if(cameraReadyCallback != null){
            pendingCallback = true;
        }
    }

//    public void setMwCamera(MultiCameraClient.ICamera mwCamera) {
//        this.mwCamera = mwCamera;
//    }

    @Override
    public void onPreviewData(@Nullable byte[] data, int width, int height, @NotNull IPreviewDataCallBack.DataFormat format) {
        DataBuffer dataBuffer = DataBuffer.wrap(data);
        VideoBuffer videoBuffer = new VideoBuffer(width, height, dataBuffer, this.getOutputFormat());
        VideoFrame videoFrame = new VideoFrame(videoBuffer);
        this.raiseFrame(videoFrame);
//        if(pendingCallback){
//            pendingCallback = false;
//            if(cameraReadyCallback != null)
//                cameraReadyCallback.onClick(null);
//            cameraReadyCallback = null;
//        }
    }

    @Override
    public void onCameraOpened() {
        if(pendingCallback){
            pendingCallback = false;
            if(cameraReadyCallback != null)
                cameraReadyCallback.onClick(null);
            cameraReadyCallback = null;
        }
    }
}
