package com.wvdpocket;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.graphics.Bitmap;
import android.graphics.PixelFormat;
import android.hardware.display.DisplayManager;
import android.hardware.display.VirtualDisplay;
import android.media.Image;
import android.media.ImageReader;
import android.media.projection.MediaProjection;
import android.media.projection.MediaProjectionManager;
import android.os.Build;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.IBinder;
import android.util.DisplayMetrics;
import android.view.WindowManager;

import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.TextRecognizer;
import com.google.mlkit.vision.text.chinese.ChineseTextRecognizerOptions;

import java.nio.ByteBuffer;

/** User-authorized screen capture session with on-device Chinese OCR; no game input is sent. Runtime evidence is recorded by the 0.079 wrapper. */
public class ScreenCaptureService extends Service {
    public static final String EXTRA_RESULT_CODE = "projection_result_code";
    public static final String EXTRA_RESULT_DATA = "projection_result_data";
    private static final String CHANNEL = "wvd_screen_capture";
    private static final int NOTIFICATION_ID = 5202;
    private MediaProjection projection;
    private VirtualDisplay virtualDisplay;
    private ImageReader imageReader;
    private HandlerThread workerThread;
    private Handler worker;
    private TextRecognizer recognizer;
    private long lastFrameAt;
    private String lastText = "";
    private volatile boolean recognitionInFlight;
    private final CaptureSessionGuard captureGuard = new CaptureSessionGuard();

    @Override public IBinder onBind(Intent intent) { return null; }

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent == null) { stopSelf(startId); return START_NOT_STICKY; }
        int resultCode = intent.getIntExtra(EXTRA_RESULT_CODE, 0);
        Intent resultData;
        if (Build.VERSION.SDK_INT >= 33) resultData = intent.getParcelableExtra(EXTRA_RESULT_DATA, Intent.class);
        else resultData = intent.getParcelableExtra(EXTRA_RESULT_DATA);
        CaptureSessionGuard.Result gate = captureGuard.consume(resultCode, resultData != null,
                projection != null || virtualDisplay != null);
        if (gate == CaptureSessionGuard.Result.ALREADY_ACTIVE) {
            // A duplicate start request must not tear down the already-running capture session.
            return START_NOT_STICKY;
        }
        if (gate != CaptureSessionGuard.Result.ACCEPTED) {
            stopSelf(startId);
            return START_NOT_STICKY;
        }
        // Start foreground only after the Activity has returned a successful, user-approved token.
        startCaptureForeground();
        try {
            MediaProjectionManager manager = (MediaProjectionManager) getSystemService(Context.MEDIA_PROJECTION_SERVICE);
            projection = manager.getMediaProjection(resultCode, resultData);
            if (projection == null) { stopSelf(startId); return START_NOT_STICKY; }
            workerThread = new HandlerThread("wvd-screen-ocr"); workerThread.start(); worker = new Handler(workerThread.getLooper());
            recognizer = TextRecognition.getClient(new ChineseTextRecognizerOptions.Builder().build());
            getSharedPreferences("wvd-pocket", MODE_PRIVATE).edit()
                    .putBoolean("live_ocr_running", true)
                    .putString("last_live_ocr_error", "")
                    .apply();
            DisplayMetrics metrics = new DisplayMetrics();
            WindowManager wm = (WindowManager) getSystemService(WINDOW_SERVICE);
            wm.getDefaultDisplay().getRealMetrics(metrics);
            int width = metrics.widthPixels, height = metrics.heightPixels, density = metrics.densityDpi;
            imageReader = ImageReader.newInstance(width, height, PixelFormat.RGBA_8888, 2);
            imageReader.setOnImageAvailableListener(this::onImageAvailable, worker);
            projection.registerCallback(new MediaProjection.Callback() { @Override public void onStop() { stopSelf(); } }, worker);
            virtualDisplay = projection.createVirtualDisplay("WVDPocketScreenCapture", width, height, density,
                    DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR, imageReader.getSurface(), null, worker);
            if (virtualDisplay == null) stopSelf(startId);
        } catch (SecurityException | IllegalStateException error) { stopSelf(startId); }
        return START_NOT_STICKY;
    }

    private void startCaptureForeground() {
        NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= 26) nm.createNotificationChannel(new NotificationChannel(CHANNEL, "WVD Pocket screen OCR", NotificationManager.IMPORTANCE_LOW));
        Notification notification = Build.VERSION.SDK_INT >= 26
                ? new Notification.Builder(this, CHANNEL).setContentTitle("WVD Pocket 正在识别游戏画面").setContentText("屏幕采集已由你授权；停止请返回应用关闭识别").setSmallIcon(android.R.drawable.ic_menu_view).setOngoing(true).build()
                : new Notification.Builder(this).setContentTitle("WVD Pocket screen OCR").setSmallIcon(android.R.drawable.ic_menu_view).setOngoing(true).build();
        if (Build.VERSION.SDK_INT >= 29) startForeground(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION);
        else startForeground(NOTIFICATION_ID, notification);
    }

    private void onImageAvailable(ImageReader reader) {
        Image image = null;
        try {
            image = reader.acquireLatestImage(); if (image == null) return;
            long now = System.currentTimeMillis();
            if (now - lastFrameAt < 1200 || recognitionInFlight) return;
            lastFrameAt = now;
            Image.Plane plane = image.getPlanes()[0]; ByteBuffer buffer = plane.getBuffer();
            int width = image.getWidth(), height = image.getHeight(), pixelStride = plane.getPixelStride();
            int rowPadding = plane.getRowStride() - pixelStride * width;
            Bitmap padded = Bitmap.createBitmap(width + rowPadding / pixelStride, height, Bitmap.Config.ARGB_8888);
            padded.copyPixelsFromBuffer(buffer);
            Bitmap bitmap = Bitmap.createBitmap(padded, 0, 0, width, height); padded.recycle();
            recognitionInFlight = true;
            try {
                recognizer.process(InputImage.fromBitmap(bitmap, 0))
                    .addOnSuccessListener(result -> {
                        String raw = result.getText();
                        if (raw != null && !raw.trim().isEmpty()) {
                            android.content.SharedPreferences.Editor live = getSharedPreferences("wvd-pocket", MODE_PRIVATE).edit()
                                    .putLong("last_live_ocr_at", System.currentTimeMillis())
                                    .putBoolean("live_ocr_running", true)
                                    .putString("last_live_ocr_error", "");
                            if (!raw.equals(lastText)) {
                                lastText = raw;
                                GameStateParser.ParsedState parsed = GameStateParser.parse(raw);
                                live.putString("last_live_ocr_text", raw)
                                        .putString("last_live_game_state", parsed.toJson());
                                LocalLearningDbHelper db = new LocalLearningDbHelper(this);
                                try {
                                    try {
                                        org.json.JSONObject context = new org.json.JSONObject(parsed.toJson());
                                        context.put("source", "MediaProjection");
                                        context.put("confidenceKnown", false);
                                        context.put("actionEligible", false);
                                        db.recordObservation(true, "live_screen_chinese_ocr", raw, null, 0.0, context.toString());
                                    } catch (Exception invalidContext) {
                                        db.recordObservation(true, "live_screen_chinese_ocr", raw, null, 0.0,
                                                "{}");
                                    }
                                } finally { db.close(); }
                            }
                            live.apply();
                        }
                    })
                    .addOnFailureListener(error -> getSharedPreferences("wvd-pocket", MODE_PRIVATE).edit()
                            .putString("last_live_ocr_error", error.getClass().getSimpleName())
                            .apply())
                    .addOnCompleteListener(task -> {
                        recognitionInFlight = false;
                        if (!bitmap.isRecycled()) bitmap.recycle();
                    });
            } catch (RuntimeException dispatchError) {
                recognitionInFlight = false;
                if (!bitmap.isRecycled()) bitmap.recycle();
                throw dispatchError;
            }
        } catch (Exception error) {
            getSharedPreferences("wvd-pocket", MODE_PRIVATE).edit()
                    .putString("last_live_ocr_error", error.getClass().getSimpleName())
                    .apply();
            // Unknown capture/OCR failures never produce game actions.
        } finally { if (image != null) image.close(); }
    }

    @Override public void onDestroy() {
        getSharedPreferences("wvd-pocket", MODE_PRIVATE).edit()
                .putBoolean("live_ocr_running", false)
                .apply();
        if (virtualDisplay != null) virtualDisplay.release();
        if (imageReader != null) imageReader.close();
        if (projection != null) projection.stop();
        if (recognizer != null) recognizer.close();
        if (workerThread != null) workerThread.quitSafely();
        stopForeground(true); super.onDestroy();
    }
}
