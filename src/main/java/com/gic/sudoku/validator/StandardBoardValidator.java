package com.gic.sudoku.validator;

import com.gic.sudoku.domain.SudokuCell;

public class StandardBoardValidator implements BoardValidator {
    @Override
    public ValidationResult validateGrid(SudokuCell[][] grid) {
        // 1. Validate Rows
        for (int r = 0; r < 9; r++) {
            boolean[] seen = new boolean[10];
            for (int c = 0; c < 9; c++) {
                int val = grid[r][c].getValue();
                if (val != 0) {
                    if (seen[val]) {
                        return ValidationResult.invalid("Number " + val + " already exists in Row " + (char) ('A' + r) + ".");
                    }
                    seen[val] = true;
                }
            }
        }

        // 2. Validate Columns
        for (int c = 0; c < 9; c++) {
            boolean[] seen = new boolean[10];
            for (int r = 0; r < 9; r++) {
                int val = grid[r][c].getValue();
                if (val != 0) {
                    if (seen[val]) {
                        return ValidationResult.invalid("Number " + val + " already exists in Column " + (c + 1) + ".");
                    }
                    seen[val] = true;
                }
            }
        }

        // 3. Validate 3x3 Subgrids
        for (int blockRow = 0; blockRow < 3; blockRow++) {
            for (int blockCol = 0; blockCol < 3; blockCol++) {
                boolean[] seen = new boolean[10];
                for (int r = blockRow * 3; r < blockRow * 3 + 3; r++) {
                    for (int c = blockCol * 3; c < blockCol * 3 + 3; c++) {
                        int val = grid[r][c].getValue();
                        if (val != 0) {
                            if (seen[val]) {
                                return ValidationResult.invalid("Number " + val + " already exists in the same 3×3 subgrid.");
                            }
                            seen[val] = true;
                        }
                    }
                }
            }
        }

        return ValidationResult.valid();
    }
}
