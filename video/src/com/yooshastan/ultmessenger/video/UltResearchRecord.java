package com.yooshastan.ultmessenger.video;
final class UltResearchRecord {
    enum Event { START, COMPLETE, INCOMPLETE }
    static String encode(long build,String session,int seq,int job,long now,Event event,long duration){
        if(build<=0||session==null||!session.matches("[0-9a-f]{8}-[0-9a-f]{4}-4[0-9a-f]{3}-[89ab][0-9a-f]{3}-[0-9a-f]{12}")||
            seq<1||seq>256||job<1||job>128||now<0||event==null||
            (event==Event.START?duration!=-1:duration<0||duration>now))return null;
        String name=event==Event.START?"download_start":event==Event.COMPLETE?"download_complete":"download_incomplete";
        return "{\"schema\":1,\"app\":\"ultgram\",\"build\":"+build+",\"clock\":\"android_elapsed_ms\",\"session_id\":\""+session+
            "\",\"seq\":"+seq+",\"elapsed_ms\":"+now+",\"event\":\""+name+"\",\"job\":"+job+
            (event==Event.START?"":",\"duration_ms\":"+duration)+"}\n";
    }
    private UltResearchRecord(){}
}
