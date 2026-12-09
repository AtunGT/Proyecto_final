package gasolinera.model;

import java.util.concurrent.ThreadLocalRandom;

public final class Azar {

    private Azar() {
    }

    public static double variar(double base) {
        return base * ThreadLocalRandom.current().nextDouble(0.5, 1.5);
    }

    public static double entre(double min, double max) {
        return min >= max ? min : ThreadLocalRandom.current().nextDouble(min, max);
    }
}
