package com.gic.sudoku.domain;

public class SudokuCell {
    private final Coordinate coordinate;
    private int value;
    private final boolean isPreFilled;

    public SudokuCell(Coordinate coordinate, int initialValue, boolean isPreFilled) {
        this.coordinate = coordinate;
        this.value = initialValue;
        this.isPreFilled = isPreFilled;
    }

    public Coordinate getCoordinate() { return coordinate; }
    public int getValue() { return value; }
    public boolean isPreFilled() { return isPreFilled; }
    public boolean isEmpty() { return value == 0; }

    public void setValue(int newValue) {
        if (isPreFilled) {
            throw new IllegalStateException("Cell " + coordinate.toFriendlyString() + " is pre-filled and immutable.");
        }
        if (newValue < 0 || newValue > 9) {
            throw new IllegalArgumentException("Value must be between 1 and 9 (or 0 to clear).");
        }
        this.value = newValue;
    }

    public void clear() {
        setValue(0);
    }
}

