package com.example.orto_sudoku;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class UsernameActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_username);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        int empty = getIntent().getIntExtra("emptyCells", 40);
        int difficulty = getIntent().getIntExtra("difficulty", 1);

        EditText nameInput = findViewById(R.id.edt_player_name);
        Button play = findViewById(R.id.btn_play);
        Button back = findViewById(R.id.btn_back_username);

        play.setOnClickListener(v -> {
            String name = nameInput.getText().toString().trim();
            if (name.isEmpty()) name = "Jugador";
            Intent it = new Intent(this, GameActivity.class);
            it.putExtra("emptyCells", empty);
            it.putExtra("playerName", name);
            it.putExtra("difficulty", difficulty);
            startActivity(it);
            finish();
        });

        back.setOnClickListener(v -> finish());
    }
}
