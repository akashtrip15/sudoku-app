package com.gic.sudoku.parser;

import com.gic.sudoku.domain.Coordinate;

import java.util.regex.Pattern;

public class CommandParser {
    public enum CommandType { PLACEMENT, CLEAR, HINT, CHECK, QUIT, INVALID }
    public record ParsedCommand(CommandType type, Coordinate target, int value, String errorDetails) {}

    private static final Pattern PLACEMENT_PATTERN = Pattern.compile("^[A-I][1-9]\\s+[1-9]$", Pattern.CASE_INSENSITIVE);
    private static final Pattern CLEAR_PATTERN = Pattern.compile("^[A-I][1-9]\\s+clear$", Pattern.CASE_INSENSITIVE);

    public ParsedCommand parse(String rawInput) {
        if (rawInput == null || rawInput.strip().isEmpty()) {
            return new ParsedCommand(CommandType.INVALID, null, 0, "Input cannot be empty.");
        }

        String sanitized = rawInput.strip().toLowerCase();

        switch (sanitized) {
            case "quit" -> { return new ParsedCommand(CommandType.QUIT, null, 0, ""); }
            case "hint" -> { return new ParsedCommand(CommandType.HINT, null, 0, ""); }
            case "check" -> { return new ParsedCommand(CommandType.CHECK, null, 0, ""); }
        }

        if (PLACEMENT_PATTERN.matcher(sanitized).matches()) {
            String[] tokens = sanitized.split("\\s+");
            Coordinate coord = mapCoordinates(tokens[0]);
            int targetValue = Integer.parseInt(tokens[1]);
            return new ParsedCommand(CommandType.PLACEMENT, coord, targetValue, "");
        }

        if (CLEAR_PATTERN.matcher(sanitized).matches()) {
            String[] tokens = sanitized.split("\\s+");
            Coordinate coord = mapCoordinates(tokens[0]);
            return new ParsedCommand(CommandType.CLEAR, coord, 0, "");
        }

        return new ParsedCommand(CommandType.INVALID, null, 0, "Unknown command format or metrics out of bounds.");
    }

    private Coordinate mapCoordinates(String cellToken) {
        int row = cellToken.charAt(0) - 'a';
        int col = cellToken.charAt(1) - '1';
        return new Coordinate(row, col);
    }
}

