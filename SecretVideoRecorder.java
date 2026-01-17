package com.leadingedge.womensafety;

import android.content.Context;
import android.hardware.camera2.CameraManager;
import android.media.MediaRecorder;

public class SecretVideoRecorder {

    private static MediaRecorder recorder;

    public static void start(Context context) {
        try {
            recorder = new MediaRecorder();

            recorder.setAudioSource(MediaRecorder.AudioSource.MIC);
            recorder.setVideoSource(MediaRecorder.VideoSource.SURFACE);
            recorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4);
            recorder.setOutputFile(
                    context.getExternalFilesDir(null) + "/secret.mp4"
            );
            recorder.setVideoEncoder(MediaRecorder.VideoEncoder.H264);
            recorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC);
            recorder.setVideoSize(640, 480);
            recorder.setVideoFrameRate(30);

            recorder.prepare();
            recorder.start();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void stop() {
        try {
            recorder.stop();
            recorder.release();
        } catch (Exception ignored) {}
    }
}
