package r2;
import android.view.View;
public final class Grid {
 static boolean shown;
 static final java.util.WeakHashMap<View,Boolean> decorated=new java.util.WeakHashMap<>();
 public static void arrange(View root){
  View[] cells=new View[12];
  for(int i=0;i<9;i++)cells[i]=root.findViewById(0x7f0a0427+i);
  cells[9]=root.findViewById(0x7f0a028e);
  cells[10]=root.findViewById(0x7f0a0426);
  cells[11]=root.findViewById(0x7f0a0430);
  for(View v:cells)if(v==null||v.getParent()!=cells[0].getParent())return;
  View parent=(View)cells[0].getParent();
  int width=parent.getWidth(),height=parent.getHeight();
  if(width<640||height<width*1.25f)return;
  // easy_password_keyboard, 1080 px: side insets 36, margins 12, row 222.
  float scale=width/1080f;
  int top=Math.round((cells[0].getTop()+cells[10].getBottom()-888*scale)/2);
  if(top<0||top+888*scale>height)return;
  for(int i=0;i<12;i++){
   View v=cells[i];if(v.getVisibility()==View.GONE)continue;
   int x=Math.round((48+i%3*336)*scale),y=top+Math.round((12+i/3*222)*scale);
   int w=Math.round(312*scale),h=Math.round(198*scale);
   v.measure(View.MeasureSpec.makeMeasureSpec(w,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(h,View.MeasureSpec.EXACTLY));
   v.layout(x,y,x+w,y+h);
  }
  View entry=root.findViewById(0x7f0a066c);
  if(entry!=null&&!decorated.containsKey(entry)){
   try{
    int l=entry.getPaddingLeft(),t=entry.getPaddingTop(),r=entry.getPaddingRight(),b=entry.getPaddingBottom();
    android.graphics.drawable.Drawable frame=Controls.art(entry.getContext(),"pin_input_text_bg.9");
    decorated.put(entry,true);
    entry.setBackgroundTintList(null);
    entry.setBackground(frame);
    entry.setPadding(l,t,r,b);
    android.util.Log.i("R2Grid","PIN art attached");
   }catch(Exception ignored){}
  }
  PinArt.decorate(cells[9]);
  if(!shown){android.util.Log.i("R2Grid","factory PIN layout width="+width+" top="+top);shown=true;}
 }
}
