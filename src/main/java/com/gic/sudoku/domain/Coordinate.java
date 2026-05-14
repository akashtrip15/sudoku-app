package com.gic.sudoku.domain;

import java.util.*;

public record Coordinate(int row, int col) {
    public String toFriendlyString() {
        return (char) ('A' + row) + String.valueOf(col + 1);
    }
}
