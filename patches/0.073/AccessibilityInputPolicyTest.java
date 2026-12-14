package com.wvdpocket;
import org.junit.Test;
import static org.junit.Assert.*;
public class AccessibilityInputPolicyTest {
 @Test public void refusesUnlessExplicitSessionAndTargetAreActive(){assertFalse(AccessibilityInputPolicy.mayDispatch(true,false,true,false,true,1000,Long.MIN_VALUE));assertFalse(AccessibilityInputPolicy.mayDispatch(true,true,false,false,true,1000,Long.MIN_VALUE));assertTrue(AccessibilityInputPolicy.mayDispatch(true,true,true,false,true,1000,Long.MIN_VALUE));}
 @Test public void serializesAndRateLimits(){assertFalse(AccessibilityInputPolicy.mayDispatch(true,true,true,true,true,1000,Long.MIN_VALUE));assertFalse(AccessibilityInputPolicy.mayDispatch(true,true,true,false,true,1200,1000));assertTrue(AccessibilityInputPolicy.mayDispatch(true,true,true,false,true,1400,1000));}
 @Test public void stopsWhenTargetLeavesForeground(){assertTrue(AccessibilityInputPolicy.shouldStopSession("com.android.launcher","com.game.target"));assertFalse(AccessibilityInputPolicy.shouldStopSession("com.game.target","com.game.target"));assertTrue(AccessibilityInputPolicy.shouldStopSession(null,"com.game.target"));}
}
