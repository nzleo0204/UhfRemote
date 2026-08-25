package com.leo.uhf.rfid.model;

/**
 * 保存 SDK 固定 Q 或动态 Q 参数的不可变快照。
 */
public final class QParams {
    public final boolean dynamic;
    public final int qValue;
    public final int minQ;
    public final int maxQ;
    public final int retryCount;
    public final int thresholdMultiplier;
    public final int toggleTarget;
    public final int repeatUntilNoTags;

    private QParams(boolean dynamic, int qValue, int minQ, int maxQ, int retryCount,
            int thresholdMultiplier, int toggleTarget, int repeatUntilNoTags) {
        this.dynamic = dynamic;
        this.qValue = qValue;
        this.minQ = minQ;
        this.maxQ = maxQ;
        this.retryCount = retryCount;
        this.thresholdMultiplier = thresholdMultiplier;
        this.toggleTarget = toggleTarget;
        this.repeatUntilNoTags = repeatUntilNoTags;
    }

    public static QParams fixed(int qValue, int retryCount, int toggleTarget,
            int repeatUntilNoTags) {
        return new QParams(false, qValue, 0, 15, retryCount, 1,
                toggleTarget, repeatUntilNoTags);
    }

    public static QParams dynamic(int startQ, int minQ, int maxQ, int retryCount,
            int thresholdMultiplier, int toggleTarget) {
        return new QParams(true, startQ, minQ, maxQ, retryCount,
                thresholdMultiplier, toggleTarget, 0);
    }
}
