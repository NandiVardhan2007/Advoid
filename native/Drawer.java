import com.reandroid.arsc.chunk.xml.*;
import java.nio.file.*;
import java.util.zip.*;
class Drawer {
 public static void main(String[] args) throws Exception {
  try(ZipFile z=new ZipFile("native-test.apk")) {
   var doc=AndroidManifestBlock.load(z.getInputStream(z.getEntry("AndroidManifest.xml")));
   if(!"app.morphe.android.youtube".equals(doc.getPackageName())) throw new IllegalStateException();
   int count=0;
   var iter=doc.recursiveAttributes();
   while(iter.hasNext()){
    var a=(ResXmlAttribute)iter.next();
    if("android.intent.category.LAUNCHER".equals(a.getDataAsString())){
     a.setDataAsString("android.intent.category.INFO");
     count++;
    }
   }
   if(count!=8)throw new IllegalStateException("Unexpected category count "+count);
   doc.refreshFull();
   Files.write(Path.of("drawer-manifest.bin"),doc.getBytes());
  }
 }
}
