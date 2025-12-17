package com.example.orto_sudoku;

import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class GameActivity extends AppCompatActivity {
    private static final int SIZE = 9;
    private int[][] puzzle;
    private int[][] solution;
    private boolean[][] givens;
    private SudokuBoardView boardView;
    private int difficulty;
    private boolean isEasy;
    private boolean isHard;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        int empty = getIntent().getIntExtra("emptyCells", 40);
        difficulty = getIntent().getIntExtra("difficulty", 1);
        isEasy = (difficulty == 0);
        isHard = (difficulty == 2);

        SudokuGenerator gen = new SudokuGenerator();
        puzzle = gen.generatePuzzle(empty);

        // obtener solución llenando una copia; si falla o tiene ceros, pedir una solución completa
        solution = copyGrid(puzzle);
        boolean solved = gen.solve(solution);
        if (!solved || hasEmptyCells(solution)) {
            solution = gen.generatePuzzle(0); // genera una solución completa
        }

        // máscara de celdas iniciales (givens)
        givens = new boolean[SIZE][SIZE];
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                givens[r][c] = (puzzle[r][c] != 0);
            }
        }

        boardView = findViewById(R.id.sudokuBoard);
        boardView.setPuzzle(puzzle);
        boardView.setSolution(solution);
        boardView.setGivens(givens);
        // sólo mostrar errores si NO es difícil
        boardView.setShowErrors(!isHard);

        // permitir tocar celdas y mostrar selector numérico
        boardView.setOnCellTouchListener((r, c) -> {
            if (givens[r][c]) {
                Toast.makeText(this, "No puedes cambiar una celda inicial", Toast.LENGTH_SHORT).show();
                return;
            }
            showNumberPicker(r, c);
        });

        Button hint = findViewById(R.id.btn_hint);
        Button finish = findViewById(R.id.btn_finish);

        // pista sólo en modo fácil: deshabilitada y con alpha para indicar estado en medio/difícil
        hint.setEnabled(isEasy);
        hint.setAlpha(isEasy ? 1f : 0.4f);

        hint.setOnClickListener(v -> {
            if (!isEasy) {
                Toast.makeText(this, "Pistas disponibles solo en Fácil", Toast.LENGTH_SHORT).show();
                return;
            }
            int[] cell = findEmptyCell(puzzle);
            if (cell == null) {
                Toast.makeText(this, "No quedan huecos", Toast.LENGTH_SHORT).show();
                return;
            }
            int r = cell[0], c = cell[1];
            puzzle[r][c] = solution[r][c];
            // marcar la celda como ya resuelta (no como original)
            givens[r][c] = false;
            boardView.setPuzzle(puzzle);
            boardView.setGivens(givens);
            // desactivar pista si ya no quedan huecos
            if (findEmptyCell(puzzle) == null) {
                hint.setEnabled(false);
                hint.setAlpha(0.4f);
            }
        });

        finish.setOnClickListener(v -> finish());
    }

    private void showNumberPicker(int row, int col) {
        final CharSequence[] items = new CharSequence[]{"1","2","3","4","5","6","7","8","9","Borrar"};
        AlertDialog.Builder b = new AlertDialog.Builder(this)
                .setTitle("Elige número")
                .setItems(items, (dialog, which) -> {
                    if (which >= 0 && which <= 8) {
                        int val = which + 1;
                        puzzle[row][col] = val;
                    } else { // borrar
                        puzzle[row][col] = 0;
                    }
                    boardView.setPuzzle(puzzle);
                    boardView.setGivens(givens);
                    dialog.dismiss();
                })
                .setNegativeButton("Cancelar", (d, i) -> d.dismiss());
        b.show();
    }

    private int[] findEmptyCell(int[][] grid) {
        for (int r = 0; r < grid.length; r++) {
            for (int c = 0; c < grid[r].length; c++) {
                if (grid[r][c] == 0) return new int[]{r, c};
            }
        }
        return null;
    }

    private boolean hasEmptyCells(int[][] grid) {
        for (int r = 0; r < grid.length; r++) {
            for (int c = 0; c < grid[r].length; c++) {
                if (grid[r][c] == 0) return true;
            }
        }
        return false;
    }

    private int[][] copyGrid(int[][] src) {
        int n = src.length;
        int[][] dst = new int[n][n];
        for (int i = 0; i < n; i++) System.arraycopy(src[i], 0, dst[i], 0, n);
        return dst;
    }
}
