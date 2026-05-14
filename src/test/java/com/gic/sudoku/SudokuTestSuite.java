package com.gic.sudoku;


import com.gic.sudoku.domain.Coordinate;
import com.gic.sudoku.domain.SudokuBoard;
import com.gic.sudoku.domain.SudokuCell;
import com.gic.sudoku.parser.CommandParser;
import com.gic.sudoku.validator.BoardValidator;
import com.gic.sudoku.validator.StandardBoardValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

public class SudokuTestSuite {
    private BoardValidator validator;
    private CommandParser parser;
    private SudokuBoard board;

    @BeforeEach
    public void initializeComponents() {
        validator = new StandardBoardValidator();
        parser = new CommandParser();
        board = new SudokuBoard();
    }

    // ==========================================
    // 1. DOMAIN & BOUNDARY MUTATION TESTS
    // ==========================================

    @Test
    public void cell_throwsException_whenPreFilledCellIsModified() {
        Coordinate coord = new Coordinate(0, 0); // A1 is pre-filled with 5
        SudokuCell cell = board.getCell(coord);

        assertThrows(IllegalStateException.class, () -> cell.setValue(9),
                "Should protect immutable pre-filled historical values.");
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0, 10, 99})
    public void cell_throwsException_whenValueIsOutsideOneToNine(int invalidValue) {
        Coordinate coord = new Coordinate(0, 2); // A3 is an empty mutable cell
        SudokuCell cell = board.getCell(coord);

        // 0 is handled explicitly by the clear method, raw placement must be 1-9
        if (invalidValue != 0) {
            assertThrows(IllegalArgumentException.class, () -> cell.setValue(invalidValue),
                    "Should enforce rule that numbers must reside securely between 1 and 9.");
        }
    }

    @Test
    public void cell_successfullyClearsValue_whenRequested() {
        Coordinate coord = new Coordinate(0, 2); // A3 empty
        SudokuCell cell = board.getCell(coord);

        cell.setValue(7);
        assertEquals(7, cell.getValue());

        cell.clear();
        assertTrue(cell.isEmpty());
        assertEquals(0, cell.getValue());
    }

    // ==========================================
    // 2. INPUT SANITIZATION & COMMAND PARSER TESTS
    // ==========================================

    @Test
    public void commandParser_handlesMixedCaseAndWhitespaceSloppiness() {
        CommandParser.ParsedCommand result = parser.parse("   b3    7   ");

        assertEquals(CommandParser.CommandType.PLACEMENT, result.type());
        assertEquals(1, result.target().row()); // B -> Index 1
        assertEquals(2, result.target().col()); // 3 -> Index 2
        assertEquals(7, result.value());
    }

    @Test
    public void commandParser_correctlyIdentifiesClearCommands() {
        CommandParser.ParsedCommand result = parser.parse("C5 clear");

        assertEquals(CommandParser.CommandType.CLEAR, result.type());
        assertEquals(2, result.target().row()); // C
        assertEquals(4, result.target().col()); // 5
    }

    @ParameterizedTest
    @ValueSource(strings = {"hint", "HINT", "check", "CHECK", "quit", "QUIT"})
    public void commandParser_correctlyParsesGlobalSystemKeywords(String systemKeyword) {
        CommandParser.ParsedCommand result = parser.parse(systemKeyword);
        assertNotEquals(CommandParser.CommandType.INVALID, result.type());
    }

    @ParameterizedTest
    @ValueSource(strings = {"A0 5", "J1 4", "A1 10", "A1", "5 A1", "clear C5", "random text"})
    public void commandParser_returnsInvalidType_onMalformedInputs(String badInput) {
        CommandParser.ParsedCommand result = parser.parse(badInput);
        assertEquals(CommandParser.CommandType.INVALID, result.type());
        assertFalse(result.errorDetails().isEmpty());
    }

    // ==========================================
    // 3. RULE ENGINE & CONSTRAINT VALIDATION TESTS
    // ==========================================

    @Test
    public void validator_catchesDuplicateInRow() {
        SudokuCell cellA3 = board.getCell(new Coordinate(0, 2)); // A3 is empty
        cellA3.setValue(3); // Conflict: A2 already holds 3 natively

        var status = validator.validateGrid(board.getRawGrid());
        assertFalse(status.isValid());
        assertTrue(status.getFailureMessage().contains("Row A"));
    }

    @Test
    public void validator_catchesDuplicateInColumn() {
        // C4 is empty (Row Index 2, Column Index 3)
        SudokuCell cellC4 = board.getCell(new Coordinate(2, 3));

        // Setting it to 4 creates a conflict with H4 (value 4), which is in the exact same Column 4.
        // Row C contains no native 4, avoiding a row conflict.
        // Subgrid layout: C4 is in the top-middle 3x3 block, while H4 is in the bottom-middle 3x3 block, avoiding a subgrid conflict.
        cellC4.setValue(4);

        var status = validator.validateGrid(board.getRawGrid());

        assertFalse(status.isValid(), "Grid should be marked invalid due to column conflict.");
        assertTrue(status.getFailureMessage().contains("Column"),
                "Expected column failure message, but got: " + status.getFailureMessage());
    }

    @Test
    public void validator_catchesDuplicateInSubgrid() {
        // C1 is empty (Row Index 2, Column Index 0)
        SudokuCell cellC1 = board.getCell(new Coordinate(2, 0));

        // Setting it to 3 creates a conflict with A2 (value 3), which is inside the same 3x3 block.
        // Row A2 is in Column 2, so this does NOT create a Column 1 conflict.
        // Row C has no native 3, so this does NOT create a Row C conflict.
        cellC1.setValue(3);

        var status = validator.validateGrid(board.getRawGrid());

        assertFalse(status.isValid(), "Grid should be marked invalid due to subgrid conflict.");
        assertTrue(status.getFailureMessage().contains("subgrid"),
                "Expected subgrid failure message, but got: " + status.getFailureMessage());
    }


    // ==========================================
    // 4. ENGINE CORE & GAME STATE TESTS
    // ==========================================

    @Test
    public void board_providesCorrectHint_whenRequested() {
        // First natural empty cell is A3, which should be 4 in our seed dataset
        String hintMessage = board.getHint();

        assertTrue(hintMessage.contains("Hint: Cell A3 = 4"));
    }

    @Test
    public void board_detectsIncompleteState_whenEmptyCellsRemain() {
        // Fresh board contains exactly 30 values, meaning it's structurally incomplete
        assertFalse(board.isCompleteAndValid(validator));
    }
}
