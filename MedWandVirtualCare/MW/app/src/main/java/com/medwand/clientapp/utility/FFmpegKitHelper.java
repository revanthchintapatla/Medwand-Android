package com.medwand.clientapp.utility;

import android.util.Log;
import com.arthenica.ffmpegkit.FFmpegKit;
import com.arthenica.ffmpegkit.FFmpegSession;
import com.arthenica.ffmpegkit.FFmpegSessionCompleteCallback;

public class FFmpegKitHelper {
    public static void convert(String inputPath, FFmpegSessionCompleteCallback completeCallback) {
        String outputPath = inputPath.replace(".wav",".mp3");
        FFmpegSession fFmpegSession = FFmpegKit.executeAsync("-i " + inputPath + " " + outputPath, completeCallback);
    }
}
