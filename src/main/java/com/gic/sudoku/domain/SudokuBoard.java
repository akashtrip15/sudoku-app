package com.gic.sudoku.domain;


import com.gic.sudoku.validator.BoardValidator;

public class SudokuBoard {

    private final SudokuCell[][] grid = new SudokuCell[9][9];
    private final int[][] solutionGrid = new int[9][9];

    public SudokuBoard() {
        generatePuzzle();
    }

    private void generatePuzzle() {
        int[][] solvedSeed = {
                {5, 3, 4, 6, 7, 8, 9, 1, 2},
                {6, 7, 2, 1, 9, 5, 3, 4, 8},
                {1, 9, 8, 3, 4, 2, 5, 6, 7},
                {8, 5, 9, 7, 6, 1, 4, 2, 3},
                {4, 2, 6, 8, 5, 3, 7, 9, 1},
                {7, 1, 3, 9, 2, 4, 8, 5, 6},
                {9, 6, 1, 5, 3, 7, 2, 8, 4},
                {2, 8, 7, 4, 1, 9, 6, 3, 5},
                {3, 4, 5, 2, 8, 6, 1, 7, 9}
        };

        int[][] initialMask = {
                {5, 3, 0, 0, 7, 0, 0, 0, 0},
                {6, 0, 0, 1, 9, 5, 0, 0, 0},
                {0, 9, 8, 0, 0, 0, 0, 6, 0},
                {8, 0, 0, 0, 6, 0, 0, 0, 3},
                {4, 0, 0, 8, 0, 3, 0, 0, 1},
                {7, 0, 0, 0, 2, 0, 0, 0, 6},
                {0, 6, 0, 0, 0, 0, 2, 8, 0},
                {0, 0, 0, 4, 1, 9, 0, 0, 5},
                {0, 0, 0, 0, 8, 0, 0, 7, 9}
        };

        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                solutionGrid[r][c] = solvedSeed[r][c];
                int startValue = initialMask[r][c];
                grid[r][c] = new SudokuCell(new Coordinate(r, c), startValue, startValue != 0);
            }
        }
    }

    public SudokuCell[][] getRawGrid() {
        return grid;
    }

    public SudokuCell getCell(Coordinate coord) {
        return grid[coord.row()][coord.col()];
    }

    public String getHint() {
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                if (grid[r][c].isEmpty()) {
                    Coordinate hintCoord = new Coordinate(r, c);
                    int targetValue = solutionGrid[r][c];
                    return "Hint: Cell " + hintCoord.toFriendlyString() + " = " + targetValue;
                }
            }
        }
        throw new IllegalStateException("No remaining empty cells available for hint.");
    }

    public boolean isCompleteAndValid(BoardValidator validator) {
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                if (grid[r][c].isEmpty()) return false;
            }
        }

        return validator.validateGrid(grid).isValid();
    }

    public String render() {
        StringBuilder sb = new StringBuilder();
        sb.append("    1 2 3 4 5 6 7 8 9\n");
        for (int r = 0; r < 9; r++) {
            sb.append("  ").append((char) ('A' + r));
            for (int c = 0; c < 9; c++) {
                int val = grid[r][c].getValue();
                sb.append(val == 0 ? " _" : " " + val);
            }
            sb.append("\n");
        }
        return sb.toString();
    }
}

