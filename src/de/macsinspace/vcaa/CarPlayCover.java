package de.macsinspace.vcaa;

import java.io.FileInputStream;

/**
 * CarPlay's cover art. The unit's CarPlay service never reports one, so
 * mib-cluster-map's carplay_cover fetches it from the iPod driver, writes a PNG
 * for the cockpit and names it in POINTER: "<count> <path>", or "<count> -"
 * for none. This watches that small file (in RAM) and passes on each change.
 * Without carplay_cover the file is missing: then it only looks every 2 s.
 */
final class CarPlayCover implements Runnable {
    static final String POINTER = "/tmp/clustermap-cover";
    private static final String PREFIX = "/var/app/icab/tmp/cp_cover_";
    private static final int WAIT_MS = 150;
    private static final int MISSING_WAIT_MS = 2000;

    interface Listener {
        /** path: the cover's file, or null for none. */
        void coverChanged(String path);
    }

    private final String pointer;
    private final String prefix;
    private final Listener listener;
    private boolean stopped;

    private CarPlayCover(String pointer, String prefix, Listener listener) {
        this.pointer = pointer;
        this.prefix = prefix;
        this.listener = listener;
    }

    static CarPlayCover start(Listener listener) {
        return start(POINTER, PREFIX, listener);
    }

    static CarPlayCover start(String pointer, String prefix, Listener listener) {
        CarPlayCover watcher = new CarPlayCover(pointer, prefix, listener);
        Thread thread = new Thread(watcher, "CarPlayCover");
        thread.setDaemon(true);
        thread.setPriority(Thread.MIN_PRIORITY);
        thread.start();
        return watcher;
    }

    synchronized void stop() {
        this.stopped = true;
        this.notifyAll();
    }

    public void run() {
        String last = "";
        while (true) {
            synchronized (this) {
                if (this.stopped) {
                    return;
                }
            }
            String line = this.read();
            String now = line == null ? "" : line;
            if (!now.equals(last)) {
                last = now;
                try {
                    this.listener.coverChanged(path(now, this.prefix));
                } catch (Throwable t) {
                    // the next change gets its own try
                }
            }
            synchronized (this) {
                if (this.stopped) {
                    return;
                }
                try {
                    this.wait(line == null ? MISSING_WAIT_MS : WAIT_MS);
                } catch (InterruptedException e) {
                    return;
                }
            }
        }
    }

    /** The cover named by a pointer line, or null. Only carplay_cover's own files. */
    static String path(String line, String prefix) {
        int space = line.indexOf(' ');
        if (space < 0) {
            return null;
        }
        String path = line.substring(space + 1).trim();
        return path.startsWith(prefix) ? path : null;
    }

    /** The pointer line, "" while it is empty, or null while the file is missing. */
    private String read() {
        FileInputStream in = null;
        try {
            in = new FileInputStream(this.pointer);
            byte[] buffer = new byte[200];
            int n = in.read(buffer);
            return n <= 0 ? "" : new String(buffer, 0, n).trim();
        } catch (Throwable t) {
            return null;
        } finally {
            try {
                if (in != null) {
                    in.close();
                }
            } catch (Throwable t) {
                // read already
            }
        }
    }
}
