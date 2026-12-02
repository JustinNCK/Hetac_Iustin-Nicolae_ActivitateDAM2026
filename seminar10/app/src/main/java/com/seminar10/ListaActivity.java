package com.seminar10;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.room.Room;

import java.util.List;

public class ListaActivity extends AppCompatActivity {

    private MasinaDatabase database;
    private List<Masina> lista;
    private ArrayAdapter<Masina> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_lista);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        database = Room.databaseBuilder(
                getApplicationContext(),
                MasinaDatabase.class,
                "MasinaDatabase"
        ).allowMainThreadQueries().build();

        lista = database.masinaDAO().getAllMasina();
        ListView lv = findViewById(R.id.lista_masini_LV);
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, lista);
        lv.setAdapter(adapter);

        EditText filtruEt = findViewById(R.id.filtru_culoare_ET);
        Button btnFiltrare = findViewById(R.id.filtrare_BTN);
        Button btnToate = findViewById(R.id.toate_BTN);

        btnFiltrare.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String culoare = filtruEt.getText().toString();
                lista.clear();
                lista.addAll(database.masinaDAO().getMasiniByCuloare(culoare));
                adapter.notifyDataSetChanged();
            }
        });

        btnToate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                lista.clear();
                lista.addAll(database.masinaDAO().getAllMasina());
                adapter.notifyDataSetChanged();
            }
        });

        lv.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Masina masina = lista.get(position);
                Intent it = new Intent(ListaActivity.this, AdaugaMasinaActivity.class);
                it.putExtra("id", masina.getId());
                it.putExtra("culoare", masina.getCuloare());
                it.putExtra("capacitate", masina.getCapacitateRezervor());
                startActivity(it);
            }
        });

        lv.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            @Override
            public boolean onItemLongClick(AdapterView<?> parent, View view, int position, long id) {
                Masina masina = lista.get(position);
                database.masinaDAO().delete(masina);
                lista.remove(position);
                adapter.notifyDataSetChanged();
                Toast.makeText(getApplicationContext(), "Masina stearsa", Toast.LENGTH_SHORT).show();
                return true;
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        lista.clear();
        lista.addAll(database.masinaDAO().getAllMasina());
        adapter.notifyDataSetChanged();
    }
}