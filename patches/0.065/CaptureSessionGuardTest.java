package com.wvdpocket;
import org.junit.Test;import static org.junit.Assert.*;
public class CaptureSessionGuardTest{
 @Test public void acceptsOneValidUserApprovedToken(){CaptureSessionGuard g=new CaptureSessionGuard();assertEquals(CaptureSessionGuard.Result.ACCEPTED,g.consume(-1,true,false));}
 @Test public void rejectsReusedToken(){CaptureSessionGuard g=new CaptureSessionGuard();assertEquals(CaptureSessionGuard.Result.ACCEPTED,g.consume(-1,true,false));assertEquals(CaptureSessionGuard.Result.TOKEN_ALREADY_CONSUMED,g.consume(-1,true,false));}
 @Test public void rejectsMissingToken(){assertEquals(CaptureSessionGuard.Result.MISSING_TOKEN,new CaptureSessionGuard().consume(-1,false,false));}
 @Test public void rejectsDeniedConsent(){assertEquals(CaptureSessionGuard.Result.INVALID_RESULT_CODE,new CaptureSessionGuard().consume(0,true,false));}
 @Test public void rejectsParallelActiveSession(){assertEquals(CaptureSessionGuard.Result.ALREADY_ACTIVE,new CaptureSessionGuard().consume(-1,true,true));}
}
