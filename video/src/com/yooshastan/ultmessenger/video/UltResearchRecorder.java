package com.yooshastan.ultmessenger.video;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.os.SystemClock;
import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/** No raw download parameters. No network, new permission, or work on UI/packet callbacks. */
final class UltResearchRecorder {
    private static final ThreadPoolExecutor IO=new ThreadPoolExecutor(1,1,10,TimeUnit.SECONDS,
        new ArrayBlockingQueue<Runnable>(32),new ThreadPoolExecutor.DiscardPolicy());
    static {IO.allowCoreThreadTimeOut(true);}
    private static File target;
    private static String session;
    private static long build;
    private static int jobs,seq;
    private static boolean initialized,disabled;
    static final class Job {
        final long start;
        int id; // worker only; zero if admission did not record
        Job(long start){this.start=start;}
    }
    static Job begin(Context context){
        if(!UltResearchBuild.ENABLED)return null;
        try{
            Context app=context.getApplicationContext();
            if((app.getApplicationInfo().flags&ApplicationInfo.FLAG_DEBUGGABLE)==0)return null;
            Job j=new Job(SystemClock.elapsedRealtime());
            submit(()->{
                if(!initialized){
                    initialized=true;
                    File dir=app.getNoBackupFilesDir();
                    if(!new File(dir,"ys-research.enabled").isFile()){disabled=true;return;}
                    PackageInfo info=app.getPackageManager().getPackageInfo(app.getPackageName(),0);
                    build=android.os.Build.VERSION.SDK_INT>=28?info.getLongVersionCode():info.versionCode;
                    if(build<=0){disabled=true;return;}
                    session=UUID.randomUUID().toString();
                    target=new File(dir,"ys-research.jsonl");
                    try(FileOutputStream ignored=new FileOutputStream(target,false)){}
                }
                if(disabled||jobs>=128)return;
                j.id=++jobs;
                if(!record(j,j.start,UltResearchRecord.Event.START,-1))j.id=0;
            });
            return j;
        }catch(RuntimeException ignored){return null;}
    }
    static void finish(Job j,boolean completed){
        if(j==null)return;
        try{
            long now=SystemClock.elapsedRealtime();
            submit(()->{
                if(j.id==0||disabled)return;
                record(j,now,completed?UltResearchRecord.Event.COMPLETE:UltResearchRecord.Event.INCOMPLETE,now-j.start);
            });
        }catch(RuntimeException ignored){}
    }
    private static boolean record(Job j,long now,UltResearchRecord.Event e,long duration)throws Exception{
        if(target==null||seq>=256)return false;
        String line=UltResearchRecord.encode(build,session,++seq,j.id,now,e,duration);
        if(line==null)return false;
        byte[] b=line.getBytes(StandardCharsets.US_ASCII);
        if(target.length()+b.length>131072){disabled=true;return false;}
        try(FileOutputStream out=new FileOutputStream(target,true)){out.write(b);}
        return true;
    }
    private interface Work {void run()throws Exception;}
    private static void submit(Work w){
        IO.execute(()->{try{w.run();}catch(Exception ignored){disabled=true;target=null;}});
    }
    private UltResearchRecorder(){}
}
