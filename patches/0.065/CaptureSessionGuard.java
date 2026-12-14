package com.wvdpocket;
/** Enforces one user-approved MediaProjection token per service instance. */
public final class CaptureSessionGuard{
 public enum Result{ACCEPTED,INVALID_RESULT_CODE,MISSING_TOKEN,ALREADY_ACTIVE,TOKEN_ALREADY_CONSUMED}
 private boolean consumed;
 public synchronized Result consume(int resultCode,boolean hasToken,boolean alreadyActive){
  if(alreadyActive)return Result.ALREADY_ACTIVE;
  if(consumed)return Result.TOKEN_ALREADY_CONSUMED;
  if(resultCode!=-1)return Result.INVALID_RESULT_CODE;
  if(!hasToken)return Result.MISSING_TOKEN;
  consumed=true;return Result.ACCEPTED;
 }
}
