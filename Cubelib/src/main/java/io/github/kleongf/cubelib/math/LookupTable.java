package io.github.kleongf.cubelib.math;

import java.util.Map;
import java.util.TreeMap;

/** Piecewise-linear table of y = f(x), for example shooter speed by distance. */
public class LookupTable {
    /** What {@link #getValue} returns for x outside the table's range. */
    public enum OutOfRange {
        /** Use the value at the nearest end of the table. */
        CLAMP,
        /** Continue the line through the two nearest points. */
        EXTRAPOLATE
    }

    private final TreeMap<Double, Double> data = new TreeMap<>();
    private final OutOfRange outOfRange;

    public LookupTable() {
        this(OutOfRange.CLAMP);
    }

    public LookupTable(OutOfRange outOfRange) {
        this.outOfRange = outOfRange;
    }

    public LookupTable addData(double x, double y) {
        data.put(x, y);
        return this;
    }

    /** @throws IllegalStateException if the table is empty */
    public double getValue(double x) {
        if (data.isEmpty()) {
            throw new IllegalStateException("Lookup table is empty.");
        }
        if (data.size() == 1) {
            return data.firstEntry().getValue();
        }

        Map.Entry<Double, Double> lower = data.floorEntry(x);
        Map.Entry<Double, Double> upper = data.ceilingEntry(x);

        if (lower == null) {
            if (outOfRange == OutOfRange.CLAMP) return data.firstEntry().getValue();
            lower = data.firstEntry();
            upper = data.higherEntry(lower.getKey());
        } else if (upper == null) {
            if (outOfRange == OutOfRange.CLAMP) return data.lastEntry().getValue();
            upper = data.lastEntry();
            lower = data.lowerEntry(upper.getKey());
        } else if (lower.getKey().equals(upper.getKey())) {
            return lower.getValue();
        }

        double slope = (upper.getValue() - lower.getValue()) / (upper.getKey() - lower.getKey());
        return lower.getValue() + (x - lower.getKey()) * slope;
    }
}
