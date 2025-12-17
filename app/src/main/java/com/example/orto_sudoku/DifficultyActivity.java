package com.example.orto_sudoku;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class DifficultyActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_difficulty);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Button easy = findViewById(R.id.btn_easy);
        Button medium = findViewById(R.id.btn_medium);
        Button hard = findViewById(R.id.btn_hard);
        Button back = findViewById(R.id.btn_back);

        // ahora pasamos un entero difficulty: 0=fácil, 1=media, 2=difícil
        easy.setOnClickListener(v -> startUsernameForEmpty(30, 0));
        medium.setOnClickListener(v -> startUsernameForEmpty(40, 1));
        hard.setOnClickListener(v -> startUsernameForEmpty(50, 2));
        back.setOnClickListener(v -> finish());
    }

    private void startUsernameForEmpty(int empty, int difficulty) {
        Intent it = new Intent(this, UsernameActivity.class);
        it.putExtra("emptyCells", empty);
        it.putExtra("difficulty", difficulty);
        startActivity(it);
    }
}
