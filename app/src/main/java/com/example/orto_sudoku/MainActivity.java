package com.example.orto_sudoku;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Button newGame = findViewById(R.id.btn_new_game);
        Button scores = findViewById(R.id.btn_scores);
        Button exit = findViewById(R.id.btn_exit);

        newGame.setOnClickListener(v -> {
            Intent it = new Intent(this, DifficultyActivity.class);
            startActivity(it);
        });

        scores.setOnClickListener(v -> {
            startActivity(new Intent(this, ScoresActivity.class));
        });

        exit.setOnClickListener(v -> finish());
    }
}
