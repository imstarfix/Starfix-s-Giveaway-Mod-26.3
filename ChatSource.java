package com.starfix.giveaway.chat;

/** A read-only live chat connection running on its own thread. */
public abstract class ChatSource implements Runnable {
    public interface Listener {
        void message(String viewerId, String displayName, String text);
    }

    protected final Listener listener;
    protected volatile boolean stopped;
    private volatile String status = "connecting...";
    private Thread thread;

    protected ChatSource(Listener listener) {
        this.listener = listener;
    }

    public String status() {
        return status;
    }

    protected void status(String s) {
        status = s;
    }

    public void start() {
        thread = new Thread(this, "giveaway-" + getClass().getSimpleName());
        thread.setDaemon(true);
        thread.start();
    }

    public void stop() {
        stopped = true;
        if (thread != null) thread.interrupt();
    }

    @Override
    public void run() {
        while (!stopped) {
            try {
                connect();
            } catch (InterruptedException e) {
                return;
            } catch (Exception e) {
                status("error: " + e.getMessage());
            }
            if (stopped) return;
            try {
                Thread.sleep(4000);
            } catch (InterruptedException e) {
                return;
            }
        }
    }

    protected abstract void connect() throws Exception;
}
