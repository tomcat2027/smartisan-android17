import org.jf.dexlib2.*;
import org.jf.dexlib2.iface.*;
import org.jf.dexlib2.iface.reference.*;
import org.jf.dexlib2.iface.instruction.*;
import java.util.*;
import java.io.*;
import java.util.zip.*;
public class Index{
 public static void main(String[] args)throws Exception{
  try(PrintWriter out=new PrintWriter(new BufferedWriter(new OutputStreamWriter(System.out)))){
   for(int a=1;a<args.length;a++)try(ZipFile archive=new ZipFile(args[a])){
    for(var entry:Collections.list(archive.entries())){
     if(!entry.getName().matches("classes[0-9]*\\.dex"))continue;
     System.err.println(args[a]+" "+entry.getName());
     try(var stream=new BufferedInputStream(archive.getInputStream(entry))){
      var dex=org.jf.dexlib2.dexbacked.DexBackedDexFile.fromInputStream(Opcodes.forApi(35),stream);
      for(ClassDef c:dex.getClasses()){
       String id=c.getType();
       out.println("C\t"+id+"\t"+c.getSuperclass()+"\t"+String.join(",",c.getInterfaces()));
       for(Field f:c.getFields())out.println("D\t"+f);
       for(Method m:c.getMethods()){
        out.println("D\t"+m);
        if(!args[0].equals("source")||!id.startsWith("Lcom/android/systemui/")||m.getImplementation()==null)continue;
        Set<String> refs=new TreeSet<>();
        for(Instruction i:m.getImplementation().getInstructions())if(i instanceof ReferenceInstruction){
         Reference r=((ReferenceInstruction)i).getReference();
         if(r instanceof MethodReference||r instanceof FieldReference||r instanceof TypeReference)refs.add(r.toString());
        }
        for(String ref:refs)out.println("R\t"+m+"\t"+ref);
       }
      }
     }
    }
   }
   if(out.checkError())throw new IOException("write failure");
  }
 }
}
