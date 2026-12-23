import org.jf.dexlib2.*;
import org.jf.dexlib2.writer.pool.*;
import org.jf.dexlib2.writer.io.*;
import java.io.*;
class Extract{
 public static void main(String[] a)throws Exception{
 var op=Opcodes.forApi(30);var pool=new DexPool(op);
 var z=DexFileFactory.loadDexContainer(new File("framework.jar"),op);
 for(var n:z.getDexEntryNames())for(var cl:z.getEntry(n).getDexFile().getClasses())if(cl.getType().matches("L("+a[0]+")(\\$.*)?;")){System.out.println(cl.getType());pool.internClass(cl);}
 pool.writeTo(new FileDataStore(new File("classes3.dex")));
 }}
