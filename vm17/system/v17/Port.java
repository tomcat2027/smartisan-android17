package r2;
import android.util.Log;
import java.util.HashSet;
public final class Port{
 static final HashSet<String> seen=new HashSet<>();
 public static synchronized void trace(String action){
  if(seen.add(action))Log.i("R2Window",action);
 }
}
