package com.wvdpocket;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Path;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.view.accessibility.AccessibilityEvent;

/** Optional input bridge: no touch interception, node inspection, global actions, or speech. */
public final class WvdAccessibilityService extends AccessibilityService {
    public static final String ACTION_START = "com.wvdpocket.accessibility.START_SESSION";
    public static final String ACTION_STOP = "com.wvdpocket.accessibility.STOP_SESSION";
    public static final String ACTION_TAP = "com.wvdpocket.accessibility.TAP";
    public static final String EXTRA_PACKAGE = "target_package";
    public static final String EXTRA_X = "tap_x";
    public static final String EXTRA_Y = "tap_y";
    private final Handler main = new Handler(Looper.getMainLooper());
    private String targetPackage, foregroundPackage;
    private boolean sessionActive, sessionRequested, gestureInProgress, receiverRegistered;
    private long lastGestureAt = Long.MIN_VALUE;
    private final BroadcastReceiver commands = new BroadcastReceiver() {
        @Override public void onReceive(Context context, Intent intent) {
            if (intent == null || intent.getAction() == null) return;
            if (ACTION_START.equals(intent.getAction())) {
                String pkg = intent.getStringExtra(EXTRA_PACKAGE);
                if (pkg == null || pkg.trim().isEmpty()) { stopSession(); return; }
                targetPackage = pkg.trim();
                sessionRequested = true;
                sessionActive = targetPackage.equals(foregroundPackage);
            } else if (ACTION_STOP.equals(intent.getAction())) stopSession();
            else if (ACTION_TAP.equals(intent.getAction())) dispatchRequestedTap(intent.getFloatExtra(EXTRA_X,-1f), intent.getFloatExtra(EXTRA_Y,-1f));
        }
    };
    public static void startSession(Context c, String pkg) { Intent i=new Intent(ACTION_START).setPackage(c.getPackageName()); i.putExtra(EXTRA_PACKAGE,pkg); c.sendBroadcast(i); }
    public static void stopSession(Context c) { c.sendBroadcast(new Intent(ACTION_STOP).setPackage(c.getPackageName())); }
    public static void requestTap(Context c,float x,float y) { Intent i=new Intent(ACTION_TAP).setPackage(c.getPackageName()); i.putExtra(EXTRA_X,x); i.putExtra(EXTRA_Y,y); c.sendBroadcast(i); }
    @Override protected void onServiceConnected() {
        super.onServiceConnected(); IntentFilter f=new IntentFilter(); f.addAction(ACTION_START); f.addAction(ACTION_STOP); f.addAction(ACTION_TAP);
        if(Build.VERSION.SDK_INT>=33) registerReceiver(commands,f,Context.RECEIVER_NOT_EXPORTED); else registerReceiver(commands,f); receiverRegistered=true;
    }
    @Override public void onAccessibilityEvent(AccessibilityEvent e) {
        if(e==null) return; int t=e.getEventType();
        if(t!=AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED && t!=AccessibilityEvent.TYPE_WINDOWS_CHANGED) return;
        CharSequence p=e.getPackageName(); foregroundPackage=p==null?null:p.toString();
        if(sessionRequested && AccessibilityInputPolicy.shouldStopSession(foregroundPackage,targetPackage)) stopSession();
        else if(sessionRequested && targetPackage != null && targetPackage.equals(foregroundPackage)) sessionActive=true;
    }
    private void dispatchRequestedTap(float x,float y) {
        if(Build.VERSION.SDK_INT<24) return;
        android.util.DisplayMetrics dm=getResources().getDisplayMetrics();
        boolean valid=x>=0 && y>=0 && x<dm.widthPixels && y<dm.heightPixels;
        boolean target=targetPackage!=null && targetPackage.equals(foregroundPackage);
        if(!AccessibilityInputPolicy.mayDispatch(true,sessionActive,target,gestureInProgress,valid,System.currentTimeMillis(),lastGestureAt)) return;
        Path path=new Path(); path.moveTo(x,y);
        GestureDescription gesture=new GestureDescription.Builder().addStroke(new GestureDescription.StrokeDescription(path,0,65)).build();
        gestureInProgress=true; lastGestureAt=System.currentTimeMillis();
        boolean accepted = dispatchGesture(gesture,new GestureResultCallback(){
            @Override public void onCompleted(GestureDescription d){gestureInProgress=false;}
            @Override public void onCancelled(GestureDescription d){gestureInProgress=false;}
        },main);
        if (!accepted) gestureInProgress=false;
    }
    private void stopSession(){sessionActive=false; sessionRequested=false; targetPackage=null; gestureInProgress=false; lastGestureAt=Long.MIN_VALUE;}
    @Override public void onInterrupt(){stopSession();}
    @Override public boolean onUnbind(Intent i){stopSession();return super.onUnbind(i);}
    @Override public void onDestroy(){stopSession(); if(receiverRegistered){try{unregisterReceiver(commands);}catch(IllegalArgumentException ignored){}} super.onDestroy();}
}
