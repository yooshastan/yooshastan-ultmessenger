package com.yooshastan.ultmessenger.video;
public final class UltResearchRecordTest {
    static final String ID="bd658504-a68d-4b2d-9a42-4748c34927c1";
    static void check(boolean ok){if(!ok)throw new AssertionError();}
    public static void main(String[] args){
        String s=UltResearchRecord.encode(7183035,ID,1,1,100,UltResearchRecord.Event.START,-1);
        check(s!=null&&s.contains("\"event\":\"download_start\"")&&!s.contains("duration_ms"));
        s=UltResearchRecord.encode(7183035,ID,2,1,150,UltResearchRecord.Event.COMPLETE,50);
        check(s!=null&&s.contains("\"duration_ms\":50"));
        check(UltResearchRecord.encode(1,ID,3,2,150,UltResearchRecord.Event.INCOMPLETE,20).contains("download_incomplete"));
        check(UltResearchRecord.encode(1,"bad",1,1,100,UltResearchRecord.Event.START,-1)==null);
        check(UltResearchRecord.encode(1,ID,257,1,100,UltResearchRecord.Event.START,-1)==null);
        check(UltResearchRecord.encode(1,ID,1,129,100,UltResearchRecord.Event.START,-1)==null);
        check(UltResearchRecord.encode(1,ID,1,1,100,UltResearchRecord.Event.COMPLETE,-1)==null);
        check(UltResearchRecord.encode(1,ID,1,1,100,UltResearchRecord.Event.COMPLETE,101)==null);
        System.out.println("Ultgram research encoder: 8 checks passed");
    }
}
