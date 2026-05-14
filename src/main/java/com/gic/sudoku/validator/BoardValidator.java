package com.gic.sudoku.validator;

import com.gic.sudoku.domain.SudokuCell;

import java.util.HashSet;
import java.util.Set;

public interface BoardValidator {
    ValidationResult validateGrid(SudokuCell[][] grid);
}



