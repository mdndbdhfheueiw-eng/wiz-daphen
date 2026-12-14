package com.wvdpocket;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * In-memory queue/state coordinator for the safe task planner.
 * It does not generate taps, accessibility gestures, or game commands.
 * A future, separately permissioned executor must own dispatch and verification.
 */
public final class TaskExecutionCoordinator {
    public enum State { PENDING, READY, VERIFYING, SUCCEEDED, RETRY_WAIT, PAUSED, BLOCKED }
    public static final class Task {
        public final String id;
        public final AutoTaskEngine.Input gate;
        private State state = State.PENDING;
        private int attempts;
        private String note = "等待检查";
        private boolean pausedByQueue;
        Task(String id, AutoTaskEngine.Input gate) { this.id=id; this.gate=gate; }
        public State getState(){ return state; }
        public int getAttempts(){ return attempts; }
        public String getNote(){ return note; }
    }
    private final List<Task> tasks = new ArrayList<>();
    private boolean paused;

    public synchronized boolean enqueue(String id, AutoTaskEngine.Input gate) {
        if (id == null || id.trim().isEmpty() || gate == null) return false;
        for (Task t:tasks) if (t.id.equals(id)) return false;
        tasks.add(new Task(id,gate));
        return true;
    }

    /** Evaluates the first pending/retryable task. READY means approved for a future executor, not dispatched. */
    public synchronized Task prepareNext() {
        if (paused) return null;
        for (Task t:tasks) {
            if (t.state != State.PENDING && t.state != State.RETRY_WAIT) continue;
            AutoTaskEngine.Decision d=AutoTaskEngine.evaluate(t.gate);
            if (d == AutoTaskEngine.Decision.EXECUTE_STEP) {
                t.state=State.READY; t.note="安全条件通过，等待执行器接管";
            } else if (d == AutoTaskEngine.Decision.WAIT_FOR_PROGRESS) {
                t.state=State.RETRY_WAIT; t.note="等待游戏状态产生进展";
            } else if (d == AutoTaskEngine.Decision.BLOCK_FORBIDDEN_ACTION) {
                t.state=State.BLOCKED; t.note="命中禁止动作，永久阻止本步骤";
            } else {
                t.state=State.PAUSED; t.note="前置条件不完整或风险未知，暂停复核";
            }
            return t;
        }
        return null;
    }

    /** Called only by a future executor after it reports dispatch; this class itself never dispatches. */
    public synchronized boolean markDispatched(String id) {
        Task t=find(id);
        if (t==null || t.state!=State.READY || paused) return false;
        t.state=State.VERIFYING; t.attempts++; t.note="已由外部执行器报告发送，等待画面/库存核验";
        return true;
    }

    /** Success requires positive evidence. A failed/uncertain result never silently counts as success. */
    public synchronized boolean verify(String id, boolean positiveEvidence, boolean retryAllowed) {
        Task t=find(id);
        if (t==null || t.state!=State.VERIFYING) return false;
        if (positiveEvidence) {
            t.state=State.SUCCEEDED; t.note="已取得正向结果证据";
        } else if (retryAllowed && t.attempts < t.gate.maxRetries) {
            t.state=State.RETRY_WAIT; t.note="未取得正向证据，等待状态刷新后有限重试";
        } else {
            t.state=State.PAUSED; t.note="结果无法确认，暂停并保留现场";
        }
        return true;
    }

    public synchronized void pauseAll(String reason) {
        paused=true;
        for(Task t:tasks) if(t.state==State.PENDING || t.state==State.READY || t.state==State.RETRY_WAIT) {
            t.state=State.PAUSED; t.pausedByQueue=true; t.note=reason==null?"用户/安全条件要求暂停":reason;
        }
    }
    public synchronized void resumeQueue(){
        paused=false;
        for(Task t:tasks) if(t.state==State.PAUSED && t.pausedByQueue) {
            t.state=State.PENDING; t.pausedByQueue=false; t.note="已恢复，等待重新检查安全条件";
        }
    }
    public synchronized boolean isPaused(){ return paused; }
    public synchronized List<Task> snapshot(){ return Collections.unmodifiableList(new ArrayList<>(tasks)); }
    private Task find(String id){ for(Task t:tasks) if(t.id.equals(id)) return t; return null; }
}
