package com.example.orto_sudoku;

import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class GameActivity extends AppCompatActivity {
    private static final int SIZE = 9;
    private int[][] puzzle;
    private int[][] solution;
    private boolean[][] givens;
    private SudokuBoardView boardView;
    private int difficulty;
    private boolean isEasy;
    private boolean isHard;

    private long startTimeMillis;
    private int hintsUsed = 0;
    private String playerName = "Jugador";
    private boolean gameFinished = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        int empty = getIntent().getIntExtra("emptyCells", 40);
        difficulty = getIntent().getIntExtra("difficulty", 1);
        isEasy = (difficulty == 0);
        isHard = (difficulty == 2);

        String pn = getIntent().getStringExtra("playerName");
        if (pn != null && !pn.trim().isEmpty()) playerName = pn;

        startTimeMillis = System.currentTimeMillis();
        hintsUsed = 0;
        gameFinished = false;

        SudokuGenerator gen = new SudokuGenerator();
        puzzle = gen.generatePuzzle(empty);

        solution = copyGrid(puzzle);
        boolean solved = gen.solve(solution);
        if (!solved || hasEmptyCells(solution)) {
            solution = gen.generatePuzzle(0);
        }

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
        boardView.setShowErrors(!isHard);

        boardView.setOnCellTouchListener((r, c) -> {
            if (givens[r][c]) {
                Toast.makeText(this, "No puedes cambiar una celda inicial", Toast.LENGTH_SHORT).show();
                return;
            }
            showNumberPicker(r, c);
        });

        Button hint = findViewById(R.id.btn_hint);
        Button finish = findViewById(R.id.btn_finish);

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
            hintsUsed++;
            // marcar la celda como ya resuelta (no como original)
            givens[r][c] = false;
            boardView.setPuzzle(puzzle);
            boardView.setGivens(givens);
            if (findEmptyCell(puzzle) == null) {
                hint.setEnabled(false);
                hint.setAlpha(0.4f);
            }
            checkCompletion();
        });

        finish.setOnClickListener(v -> finish());
    }

    private void showNumberPicker(int row, int col) {
        final CharSequence[] items = new CharSequence[]{"1","2","3","4","5","6","7","8","9","Borrar"};
        androidx.appcompat.app.AlertDialog.Builder b = new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Elige número")
                .setItems(items, (dialog, which) -> {
                    if (which >= 0 && which <= 8) {
                        int val = which + 1;
                        puzzle[row][col] = val;
                    } else {
                        puzzle[row][col] = 0;
                    }
                    boardView.setPuzzle(puzzle);
                    boardView.setGivens(givens);
                    dialog.dismiss();
                    checkCompletion();
                })
                .setNegativeButton("Cancelar", (d, i) -> d.dismiss());
        b.show();
    }

    private void checkCompletion() {
        if (gameFinished) return;
        if (hasEmptyCells(puzzle)) return;
        if (isSolved()) {
            onPuzzleSolved();
        } else {
            Toast.makeText(this, "El tablero está completo pero contiene errores.", Toast.LENGTH_SHORT).show();
        }
    }

    private boolean isSolved() {
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                if (puzzle[r][c] != solution[r][c]) return false;
            }
        }
        return true;
    }

    private void onPuzzleSolved() {
        gameFinished = true;
        long elapsedSec = (System.currentTimeMillis() - startTimeMillis) / 1000;
        String msg = "¡Victoria!\nTiempo: " + elapsedSec + " s\nPistas usadas: " + hintsUsed;
        AlertDialog.Builder b = new AlertDialog.Builder(this)
                .setTitle("¡Victoria!")
                .setMessage(msg)
                .setPositiveButton("Guardar puntuación", (d, i) -> {
                    sendScoreToServer(playerName, difficultyToText(difficulty), (int) elapsedSec, hintsUsed);
                })
                .setNegativeButton("Cerrar", (d, i) -> d.dismiss());
        b.setCancelable(false);
        b.show();
    }

    private void sendScoreToServer(String username, String difficultyText, int timeSec, int hints) {
        ScoresApi api = ApiClient.getApi();
        ScorePayload payload = new ScorePayload(username, difficultyText, timeSec, hints);
        Call<ScorePayload> call = api.postScore(payload);
        call.enqueue(new Callback<ScorePayload>() {
            @Override
            public void onResponse(Call<ScorePayload> call, Response<ScorePayload> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(GameActivity.this, "Puntuación guardada", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(GameActivity.this, "Error guardando: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onFailure(Call<ScorePayload> call, Throwable t) {
                Toast.makeText(GameActivity.this, "Fallo conexión: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private String difficultyToText(int d) {
        switch (d) {
            case 0: return "facil";
            case 2: return "dificil";
            default: return "media";
        }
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
