package local.r2os;
import android.app.Instrumentation;
import android.content.*;
import android.hardware.biometrics.BiometricManager;
import android.net.Uri;
import android.os.Bundle;
public class Status extends Instrumentation{
 public static boolean unavailable(Context c){
  // An availability query never authenticates anyone. No enrollment is unavailable.
  return c.getSystemService(BiometricManager.class).canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_WEAK)!=BiometricManager.BIOMETRIC_SUCCESS;
 }
 public void onCreate(Bundle b){start();}
 public void onStart(){
  Bundle result=new Bundle();
  Context c=getTargetContext();
  Bundle answer=c.getContentResolver().call(Uri.parse("content://com.smartisanos.keyguard.status.provider"),"check_biometrics_available",null,null);
  boolean match=answer!=null&&answer.containsKey("available")&&answer.getBoolean("available")!=unavailable(c);
  result.putBoolean("available",answer!=null&&answer.getBoolean("available"));
  result.putString("check_biometrics_available",match?"PASS":"FAIL");
  finish(match?-1:0,result);
 }
}
