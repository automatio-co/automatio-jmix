package ai.automatio;

import java.time.Duration;

/** A client for the tests: it talks to e2e/stand-in.mjs instead of automatio.ai. */
public final class StandIn {
    private static final Automatio.Clock CLOCK = new Automatio.Clock() {
        @Override
        public void sleep(Duration time) throws InterruptedException {
            Thread.sleep(time.toMillis());
        }

        @Override
        public long nanos() {
            return System.nanoTime();
        }
    };

    private StandIn() {}

    public static Automatio client(String key) {
        String real = System.getenv("AUTOMATIO_API_KEY");
        return real != null ? new Automatio(real) : new Automatio(key, "http://127.0.0.1:18090/api/v1", CLOCK);
    }
}
