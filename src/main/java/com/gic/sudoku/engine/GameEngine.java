package com.gic.sudoku.engine;

import com.gic.sudoku.domain.Coordinate;
import com.gic.sudoku.domain.SudokuBoard;
import com.gic.sudoku.domain.SudokuCell;
import com.gic.sudoku.parser.CommandParser;
import com.gic.sudoku.validator.BoardValidator;

import java.util.Scanner;

public class GameEngine {
    private final BoardValidator validator;
    private final CommandParser parser;
    private SudokuBoard board;

    public GameEngine(BoardValidator validator, CommandParser parser) {
        this.validator = validator;
        this.parser = parser;
        this.board = new SudokuBoard();
    }

    public void run() {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Welcome to Sudoku!\n");
        System.out.println("Here is your puzzle:");
        System.out.print(board.render());

        while (true) {
            System.out.println("\nEnter command (e.g., A3 4, C5 clear, hint, check, quit):");
            String input = scanner.hasNextLine() ? scanner.nextLine() : "quit";
            CommandParser.ParsedCommand cmd = parser.parse(input);

            if (cmd.type() == CommandParser.CommandType.QUIT) {
                System.out.println("Thanks for playing!");
                break;
            }

            processCommand(cmd);

            if (board.isCompleteAndValid(validator)) {
                System.out.println("\nYou have successfully completed the Sudoku puzzle!");
                System.out.println("Press Enter to play again...");
                if (scanner.hasNextLine()) scanner.nextLine();
                board = new SudokuBoard();
                System.out.println("Here is your puzzle:");
                System.out.print(board.render());
            }
        }
        scanner.close();
    }

    private void processCommand(CommandParser.ParsedCommand cmd) {
        try {
            switch (cmd.type()) {
                case PLACEMENT -> executePlacement(cmd.target(), cmd.value());
                case CLEAR -> executeClear(cmd.target());
                case HINT -> System.out.println(board.getHint());
                case CHECK -> {
                    var result = validator.validateGrid(board.getRawGrid());
                    System.out.println(result.getFailureMessage());
                }
                default -> System.out.println("Invalid move. " + cmd.errorDetails());
            }
        } catch (IllegalStateException | IllegalArgumentException ex) {
            System.out.println("\nInvalid move. " + ex.getMessage());
            System.out.println("\nCurrent grid:");
            System.out.print(board.render());
        }
    }

    private void executePlacement(Coordinate coord, int val) {
        SudokuCell cell = board.getCell(coord);
        cell.setValue(val);
        System.out.println("\nMove accepted.");
        System.out.println("\nCurrent grid:");
        System.out.print(board.render());
    }

    private void executeClear(Coordinate coord) {
        SudokuCell cell = board.getCell(coord);
        cell.clear();
        System.out.println("\nCell cleared.");
        System.out.println("\nCurrent grid:");
        System.out.print(board.render());
    }
}

