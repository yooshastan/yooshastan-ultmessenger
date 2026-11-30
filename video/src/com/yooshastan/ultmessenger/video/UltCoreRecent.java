package com.yooshastan.ultmessenger.video;

/** Bounded process-local last completed website worker interval per account slot.
 * Owner is used only to prevent stale cross-account observations, never exported.
 * No timers, identifiers in output, persistence or network access.
 */
final class UltCoreRecent {
    private static final long TTL=300000L;
    private long owner, start=-1, end=-1;
    private String outcome="unknown";
    synchronized void record(long currentOwner,long a,long b,String result) {
        if(currentOwner==0 || a<0 || b<=a || b-a>TTL) { clear(); return; }
        if(!("saved_local".equals(result)||"not_saved".equals(result)||"cancel_requested".equals(result)||"blocked_before_work".equals(result))) { clear(); return; }
        if(owner==currentOwner && end>=0 && a<end) { clear(); return; }
        owner=currentOwner; start=a; end=b; outcome=result;
    }
    private void clear() { owner=0; start=-1; end=-1; outcome="unknown"; }
    synchronized String fields(long currentOwner,long now) {
        if(currentOwner==0||owner!=currentOwner||end<0||now<end||now-end>TTL){
            clear();
        }
        return "\nlast_job_start_ms="+start+"\nlast_job_end_ms="+end+"\nlast_job_outcome="+outcome+"\n";
    }
}
