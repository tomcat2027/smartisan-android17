package local.r2os;
import android.app.Instrumentation;
import android.os.Bundle;
import android.net.Uri;
import android.content.*;
import android.database.Cursor;
public class Probe extends Instrumentation {
 public void onCreate(Bundle args){start();}
 public void onStart(){
  Bundle report=new Bundle();
  try{
   ContentResolver cr=getTargetContext().getContentResolver();
   if(getTargetContext().getPackageName().endsWith("nodisturb")){
    for(String table:new String[]{"blacklist","whitelist","keyword"}){
     Uri uri=Uri.parse("content://com.smartisanos.nodisturb.provider/"+table);
     try(Cursor c=cr.query(uri,null,null,null,null)){report.putInt(table,c.getCount());}
    }
    Uri uri=Uri.parse("content://com.smartisanos.nodisturb.provider/keyword");
    ContentValues values=new ContentValues();
    String tag="R2-"+java.util.UUID.randomUUID();
    values.put("kw_keyword",tag);
    String[] a={tag};
    try{
     cr.insert(uri,values);
     try(Cursor c=cr.query(uri,null,"kw_keyword=?",a,null)){if(c.getCount()!=1)throw new IllegalStateException("keyword");}
    }finally{if(cr.delete(uri,"kw_keyword=?",a)!=1)throw new IllegalStateException("cleanup");}
    report.putString("rules","insert/query/delete PASS");
   }else{
    Bundle b=new Bundle();b.putString("text","锤子手机 北京天气 Android 17");
    int[] out=null;
    for(int i=0;i<3&&out==null;i++){
     Bundle r=cr.call(Uri.parse("content://com.smartisanos.textparticiple.call"),"METHOD_TEXT_PARTICIPLE",null,b);
     if(r!=null)out=r.getIntArray("segment");
    }
    if(out==null||out.length<2)throw new IllegalStateException("segment");
    report.putString("segment",java.util.Arrays.toString(out));
   }
   report.putString("result","PASS");finish(-1,report);
  }catch(Throwable t){report.putString("error",android.util.Log.getStackTraceString(t));finish(0,report);}
 }
}
