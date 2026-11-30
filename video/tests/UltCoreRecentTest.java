package com.yooshastan.ultmessenger.video;
public final class UltCoreRecentTest {
    private static void expect(boolean ok){if(!ok)throw new AssertionError();}
    public static void main(String[] args){
        UltCoreRecent r=new UltCoreRecent();
        r.record(1,100,200,"saved_local");
        expect(r.fields(1,201).contains("last_job_outcome=saved_local"));
        expect(r.fields(2,201).contains("last_job_start_ms=-1"));
        r.record(2,300,400,"not_saved");
        expect(r.fields(2,300401).contains("last_job_outcome=unknown"));
        r.record(2,500,600,"cancel_requested");
        expect(r.fields(2,601).contains("last_job_outcome=cancel_requested"));
        r.record(2,700,800,"https://private");
        expect(!r.fields(2,801).contains("https"));
    }
}
