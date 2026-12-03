package com.example.tecnicapomodoro.controller;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tecnicapomodoro.R;
import com.example.tecnicapomodoro.model.AppRepositorio;
import com.example.tecnicapomodoro.model.ReporteSemanal;
import com.example.tecnicapomodoro.model.SesionUsuario;
import com.example.tecnicapomodoro.view.ListaAdapter;
import com.example.tecnicapomodoro.view.UiUtil;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

// RF13: historial de reportes guardados
public class HistorialActivity extends AppCompatActivity {

    private AppRepositorio repo;
    private int estudianteId;
    private ListaAdapter<ReporteSemanal> adapter;
    private TextView tvVacio;
    private SimpleDateFormat formato = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_historial);
        UiUtil.ajustarBordes(findViewById(R.id.raiz));
        setTitle("Historial de reportes");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        repo = new AppRepositorio(this);
        estudianteId = SesionUsuario.id(this);
        tvVacio = findViewById(R.id.tvVacioHistorial);

        adapter = new ListaAdapter<>(
                r -> "Semana del " + formato.format(new Date(r.getSemanaInicio())),
                r -> r.getMinutos() + " min · " + r.getPomodoros() + " pomodoros · "
                        + Math.round(r.getCumplimiento()) + " % de cumplimiento",
                r -> colorCumplimiento(r.getCumplimiento()));
        adapter.alMantener(this::confirmarEliminar);

        RecyclerView recy = findViewById(R.id.recyHistorial);
        recy.setLayoutManager(new LinearLayoutManager(this));
        recy.setAdapter(adapter);

        cargar();
    }

    private void cargar() {
        repo.ejecutar(() -> repo.reportes().listar(estudianteId), lista -> {
            adapter.setItems(lista);
            if (lista.isEmpty()) {
                tvVacio.setVisibility(View.VISIBLE);
            } else {
                tvVacio.setVisibility(View.GONE);
            }
        }, this::mostrarError);
    }

    // verde si cumplio, naranja si va a la mitad, rojo si va bajo
    private String colorCumplimiento(double cumplimiento) {
        if (cumplimiento >= 100) return "#43A047";
        if (cumplimiento >= 50) return "#FB8C00";
        return "#E53935";
    }

    private void confirmarEliminar(ReporteSemanal r) {
        new AlertDialog.Builder(this)
                .setTitle("Eliminar reporte")
                .setMessage("¿Eliminar el reporte de la semana del "
                        + formato.format(new Date(r.getSemanaInicio())) + "?")
                .setPositiveButton("Eliminar", (d, w) -> repo.ejecutar(() -> {
                    repo.reportes().eliminar(r);
                    return true;
                }, ok -> cargar(), this::mostrarError))
                .setNegativeButton("Cancelar", null)
                .show();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void mostrarError(String mensaje) {
        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show();
    }
}
