import com.itsaky.androidide.utils.ProjectArchive;
import java.io.*;
import java.nio.file.*;
import java.util.zip.*;
public class ArchiveChecks {
 public static void main(String[] args) throws Exception {
  Path base=Files.createTempDirectory("roundtrip"), src=Files.createDirectory(base.resolve("student"));
  Files.writeString(src.resolve("settings.gradle.kts"),"include(\":app\")");
  Files.writeString(src.resolve("gradle.properties"),"org.gradle.caching=true\napiToken=bad");
  for(String n:new String[]{"local.properties",".env","release.jks","google-services.json","id_rsa"})Files.writeString(src.resolve(n),"bad");
  Files.createDirectories(src.resolve("app/src/main/java/org/build"));
  String xml="مرحبا";
  Files.writeString(src.resolve("app/src/main/java/org/build/A.java"),xml);
  ByteArrayOutputStream out=new ByteArrayOutputStream();
  ProjectArchive.exportProject(src.toFile(),out);
  Path copy=ProjectArchive.unpack(new ByteArrayInputStream(out.toByteArray()),base.toFile()).toPath();
  if(!Files.readString(copy.resolve("app/src/main/java/org/build/A.java")).equals(xml))throw new Error();
  for(File f:copy.toFile().listFiles())if(f.isFile()&&Files.readString(f.toPath()).contains("bad"))throw new Error();
  if(!Files.readString(copy.resolve("gradle.properties")).contains("org.gradle.caching=true"))throw new Error();
  for(String path:new String[]{"../escape","/root","C:/bad","a\\evil","wrong.txt"}){
   out.reset();
   try(ZipOutputStream z=new ZipOutputStream(out)){z.putNextEntry(new ZipEntry(path)); z.write(65);}
   try{ProjectArchive.unpack(new ByteArrayInputStream(out.toByteArray()),base.toFile());throw new Error(path);}
   catch(IOException expected){}
  }
  if(base.toFile().listFiles().length!=2)throw new Error();
  System.out.println("PASS archive roundtrip, config, exclusions, traversal, missing root, cleanup");
 }
}
