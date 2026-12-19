package veri;

import java.time.LocalTime;

public final class Logger {
    private static Logger instance;

    private Logger() {}

    public static synchronized Logger getInstance() {
        if (instance == null) instance = new Logger();
        return instance;
    }

    public void log(String mesaj) {
        System.out.println("[LOG " + LocalTime.now().withNano(0) + "] " + mesaj);
    }
}