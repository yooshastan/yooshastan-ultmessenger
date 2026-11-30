package com.yooshastan.ultmessenger.video;
public final class ResearchRetentionTest {
 public static void main(String[] args)throws Exception{
  java.io.File dir=java.nio.file.Files.createTempDirectory("kt").toFile();
  try{
   for(int i=0;i<=ResearchRetention.ARCHIVES+2;i++)
    java.nio.file.Files.writeString(ResearchRetention.rotate(dir).toPath(),Integer.toString(i));
   if(!java.nio.file.Files.readString(ResearchRetention.file(dir,0).toPath()).equals(Integer.toString(ResearchRetention.ARCHIVES+2))||
      !java.nio.file.Files.readString(ResearchRetention.file(dir,ResearchRetention.ARCHIVES).toPath()).equals("2")||
      dir.listFiles().length!=ResearchRetention.ARCHIVES+1)throw new AssertionError("rotation");
   System.out.println("bounded retention passed");
  } finally {for(java.io.File f:dir.listFiles())f.delete();dir.delete();}
 }
}
