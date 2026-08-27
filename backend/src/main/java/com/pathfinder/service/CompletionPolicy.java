package com.pathfinder.service;

public final class CompletionPolicy {
    private CompletionPolicy() {}
    public static int score(int content, int practice, int project, int assessment) {
        return Math.max(0, Math.min(100, (content * 40 + practice * 20 + project * 20 + assessment * 20) / 100));
    }
}
