package port;
import android.content.*;
import android.content.res.loader.*;
import android.os.*;
import java.io.*;
public class R2{
 static ResourcesLoader loader;
 public static android.content.res.AssetManager assets;
 public static void inject(Context c){
 try{
 if(loader==null){
 File f=new File(c.getCacheDir(),"r2.apk");
 try(InputStream i=c.getAssets().open("r2.apk");OutputStream out=new FileOutputStream(f)){i.transferTo(out);}
 loader=new ResourcesLoader();
 try(ParcelFileDescriptor fd=ParcelFileDescriptor.open(f,ParcelFileDescriptor.MODE_READ_ONLY)){loader.addProvider(ResourcesProvider.loadFromApk(fd));}
 }
 c.getResources().addLoaders(loader);
 assets=c.getAssets();
 }catch(Exception e){android.util.Log.e("R2","resources",e);}
 }
}
