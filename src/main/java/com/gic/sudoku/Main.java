package com.gic.sudoku;


import com.gic.sudoku.engine.GameEngine;
import com.gic.sudoku.parser.CommandParser;
import com.gic.sudoku.validator.BoardValidator;
import com.gic.sudoku.validator.StandardBoardValidator;

public class Main {
    public static void main(String[] args) {
        BoardValidator validator = new StandardBoardValidator();
        CommandParser parser = new CommandParser();
        GameEngine game = new GameEngine(validator, parser);
        game.run();
    }
}

