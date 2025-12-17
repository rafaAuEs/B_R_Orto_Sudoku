package com.example.orto_sudoku;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class SudokuGenerator {
    private static final int SIZE = 9;
    private final Random rand = new Random();

    public int[][] generatePuzzle(int emptyCells) {
        int[][] solution = new int[SIZE][SIZE];
        generateSolution(solution);
        int[][] puzzle = copy(solution);

        int removed = 0;
        int attempts = 0;
        while (removed < emptyCells && attempts < emptyCells * 10) {
            int r = rand.nextInt(SIZE);
            int c = rand.nextInt(SIZE);
            if (puzzle[r][c] == 0) { attempts++; continue; }

            int backup = puzzle[r][c];
            puzzle[r][c] = 0;

            int[][] copyForCheck = copy(puzzle);
            int count = countSolutions(copyForCheck, 2);
            if (count == 1) {
                removed++;
            } else {
                puzzle[r][c] = backup; // revert to keep uniqueness
            }
            attempts++;
        }
        return puzzle;
    }

    private void generateSolution(int[][] board) {
        fillBoard(board);
    }

    private boolean fillBoard(int[][] board) {
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                if (board[r][c] == 0) {
                    List<Integer> nums = numbersShuffled();
                    for (int n : nums) {
                        if (isSafe(board, r, c, n)) {
                            board[r][c] = n;
                            if (fillBoard(board)) return true;
                            board[r][c] = 0;
                        }
                    }
                    return false;
                }
            }
        }
        return true; // full
    }

    private List<Integer> numbersShuffled() {
        List<Integer> nums = new ArrayList<>();
        for (int i = 1; i <= 9; i++) nums.add(i);
        Collections.shuffle(nums, rand);
        return nums;
    }

    private boolean isSafe(int[][] board, int row, int col, int num) {
        for (int i = 0; i < SIZE; i++) {
            if (board[row][i] == num) return false;
            if (board[i][col] == num) return false;
        }
        int br = row / 3 * 3;
        int bc = col / 3 * 3;
        for (int r = br; r < br + 3; r++) for (int c = bc; c < bc + 3; c++)
            if (board[r][c] == num) return false;
        return true;
    }

    private int countSolutions(int[][] board, int limit) {
        return solveCount(board, limit, 0);
    }

    private int solveCount(int[][] board, int limit, int found) {
        if (found >= limit) return found;
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                if (board[r][c] == 0) {
                    for (int n = 1; n <= 9; n++) {
                        if (isSafe(board, r, c, n)) {
                            board[r][c] = n;
                            found = solveCount(board, limit, found);
                            if (found >= limit) return found;
                            board[r][c] = 0;
                        }
                    }
                    return found;
                }
            }
        }
        return found + 1; // found a full solution
    }

    // Nuevo: resuelve y llena 'board' con una solución si existe
    public boolean solve(int[][] board) {
        return solveBacktrack(board);
    }

    private boolean solveBacktrack(int[][] board) {
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                if (board[r][c] == 0) {
                    for (int n = 1; n <= 9; n++) {
                        if (isSafe(board, r, c, n)) {
                            board[r][c] = n;
                            if (solveBacktrack(board)) return true;
                            board[r][c] = 0;
                        }
                    }
                    return false;
                }
            }
        }
        return true; // lleno -> solución encontrada
    }

    private int[][] copy(int[][] src) {
        int[][] dst = new int[SIZE][SIZE];
        for (int i = 0; i < SIZE; i++) System.arraycopy(src[i], 0, dst[i], 0, SIZE);
        return dst;
    }
}
