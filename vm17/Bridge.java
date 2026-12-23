package port;
import android.content.*;
import android.text.*;
import android.view.*;
import android.widget.*;
public final class Bridge {
 public static void digit(EditText field,int key,KeyEvent event){
  Editable s=field.getText();
  int a=field.getSelectionStart(), b=field.getSelectionEnd();
  if(a<0||b<0)a=b=s.length();
  int lo=Math.min(a,b),hi=Math.max(a,b);
  if(key==67){s.delete(lo==hi?Math.max(0,lo-1):lo,hi);return;}
  String ch=key>=7&&key<=16?Integer.toString(key-7):key==17?"*":key==18?"#":null;
  if(ch==null){field.onKeyDown(key,event);return;}
  s.replace(lo,hi,ch);field.setSelection(Math.min(lo+1,field.length()));
 }
 static String action(View v){
  if(v instanceof TextView){
   switch(((TextView)v).getText().toString().trim()){
    case "无线网络":return "WIFI_SETTINGS";
    case "蓝牙":return "BLUETOOTH_SETTINGS";
    case "定位服务":return "LOCATION_SOURCE_SETTINGS";
    case "蜂窝移动数据":case "更多无线和网络设置":return "WIRELESS_SETTINGS";
    case "声音和振动":case "声音与振动":return "SOUND_SETTINGS";
    case "屏幕和字体":case "显示与亮度":return "DISPLAY_SETTINGS";
    case "关于本机":case "关于手机":return "DEVICE_INFO_SETTINGS";
    case "应用管理":return "MANAGE_APPLICATIONS_SETTINGS";
    case "存储空间":return "INTERNAL_STORAGE_SETTINGS";
    case "无障碍":case "无障碍功能":return "ACCESSIBILITY_SETTINGS";
    case "日期和时间":return "DATE_SETTINGS";
    case "一步":return "step";
    case "手机管理":return "manager";
   }
  }
  if(v instanceof ViewGroup){ViewGroup g=(ViewGroup)v;for(int i=0;i<g.getChildCount();i++){String x=action(g.getChildAt(i));if(x!=null)return x;}}
  return null;
 }
 public static boolean open(View v){
  String x=action(v);if(x==null)return false;
  Context c=v.getContext();
  Intent i=x.equals("step")?new Intent().setClassName("com.smartisanos.sidebar","com.smartisanos.sidebar.setting.SettingActivity"):x.equals("manager")?new Intent().setClassName("com.smartisanos.security","com.smartisanos.securitycenter.MainActivity"):new Intent("android.settings."+x).setPackage("com.android.settings");
  try{c.startActivity(i);}catch(RuntimeException e){Toast.makeText(c,"当前设备无法打开该设置",Toast.LENGTH_SHORT).show();}
  return true;
 }
 public static String wifi(Context c) {
  if(c==null)return "";
  android.net.ConnectivityManager cm=c.getSystemService(android.net.ConnectivityManager.class);
  try{
   for(android.net.Network net:cm.getAllNetworks()){
    android.net.NetworkCapabilities caps=cm.getNetworkCapabilities(net);
    if(caps!=null&&caps.hasTransport(android.net.NetworkCapabilities.TRANSPORT_WIFI))return "已连接";
   }
   return c.getSystemService(android.net.wifi.WifiManager.class).isWifiEnabled()?"未连接":"已关闭";
  } catch(RuntimeException ignored){return "";}
 }
}
