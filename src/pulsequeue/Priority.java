package pulsequeue;

import java.awt.Color;

public enum Priority {
    HIGH(1, "High", new Color(0xD3, 0x2F, 0x2F)),
    MEDIUM(2, "Medium", new Color(0xF5, 0x7C, 0x00)),
    LOW(3, "Low", new Color(0x38, 0x8E, 0x3C));

    private final int rank;
    private final String label;
    private final Color color;

    Priority(int rank, String label, Color color) {
        this.rank = rank;
        this.label = label;
        this.color = color;
    }

    public int getRank() {
        return rank;
    }

    public String getLabel() {
        return label;
    }

    public Color getColor() {
        return color;
    }

    @Override
    public String toString() {
        return label;
    }
}
