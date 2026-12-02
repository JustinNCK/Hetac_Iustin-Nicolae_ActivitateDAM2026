package com.seminar10;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.room.Room;

public class AdaugaMasinaActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_adauga_masina);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        MasinaDatabase database = Room.databaseBuilder(
                getApplicationContext(),
                MasinaDatabase.class,
                "MasinaDatabase"
        ).allowMainThreadQueries().build();

        EditText culoare_et = findViewById(R.id.culoare_ET);
        EditText capacitate_et = findViewById(R.id.capacitate_ET);
        Button btnSalvare = findViewById(R.id.salvare_BTN);

        Intent it = getIntent();
        int idEditare = it.getIntExtra("id", -1);
        if (idEditare != -1) {
            culoare_et.setText(it.getStringExtra("culoare"));
            capacitate_et.setText(String.valueOf(it.getDoubleExtra("capacitate", 0)));
        }

        btnSalvare.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String culoare = culoare_et.getText().toString();
                double capacitate = Double.parseDouble(capacitate_et.getText().toString());

                Masina masina = new Masina(culoare, capacitate);
                if (idEditare != -1) {
                    masina.setId(idEditare);
                    database.masinaDAO().update(masina);
                    Toast.makeText(getApplicationContext(), "Masina a fost modificata", Toast.LENGTH_LONG).show();
                } else {
                    database.masinaDAO().insertMasina(masina);
                    Toast.makeText(getApplicationContext(), "Masina a fost salvata", Toast.LENGTH_LONG).show();
                }
                finish();
            }
        });
    }
}