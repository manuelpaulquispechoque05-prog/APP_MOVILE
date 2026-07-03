package com.paulquispe.clubatletismo.business.engine;

public class CronometroEngine {

    private long elapsed;
    private long startTime;
    private boolean running;

    public void start() {
        if (running) return;
        running = true;
        startTime = System.currentTimeMillis() - elapsed;
    }

    public void stop() {
        running = false;
    }

    public void reset() {
        running = false;
        elapsed = 0;
        startTime = 0;
    }

    public void tick() {
        if (running) {
            elapsed = System.currentTimeMillis() - startTime;
        }
    }

    public long getElapsed() {
        return elapsed;
    }

    public boolean isRunning() {
        return running;
    }

    public void setRunning(boolean running) {
        this.running = running;
    }

    public void setElapsedAndSync(long elapsed) {
        this.elapsed = elapsed;
        this.startTime = System.currentTimeMillis() - elapsed;
    }

    public static String formatTime(long millis) {
        long minutes = millis / 60000;
        long seconds = (millis % 60000) / 1000;
        long centiseconds = (millis % 1000) / 10;
        return String.format("%02d:%02d.%02d", minutes, seconds, centiseconds);
    }
}
