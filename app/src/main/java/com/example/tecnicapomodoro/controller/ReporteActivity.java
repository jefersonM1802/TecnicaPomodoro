package com.example.tecnicapomodoro.controller;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.text.InputType;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.tecnicapomodoro.R;
import com.example.tecnicapomodoro.model.AppRepositorio;
import com.example.tecnicapomodoro.model.Asignatura;
import com.example.tecnicapomodoro.model.Objetivo;
import com.example.tecnicapomodoro.model.Progreso;
import com.example.tecnicapomodoro.model.ReporteSemanal;
import com.example.tecnicapomodoro.model.SesionUsuario;
import com.example.tecnicapomodoro.view.UiUtil;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

// RF12 reporte semanal, RF13 grafico de barras, RF14 y RF15 sugerencia de meta
public class ReporteActivity extends AppCompatActivity {

    private AppRepositorio repo;
    private int estudianteId;
    private long inicioSemana;

    private TextView tvResumen;
    private LinearLayout contenedorBarras;

    private int totalMinutos;
    private int totalPomodoros;
    private double promedioCumplimiento;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reporte);
        UiUtil.ajustarBordes(findViewById(R.id.raiz));
        setTitle("Reporte semanal");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        repo = new AppRepositorio(this);
        estudianteId = SesionUsuario.id(this);
        inicioSemana = inicioDeSemana(System.currentTimeMillis());

        tvResumen = findViewById(R.id.tvResumen);
        contenedorBarras = findViewById(R.id.contenedorBarras);
        Button btnGuardar = findViewById(R.id.btnGuardarReporte);
        Button btnHistorial = findViewById(R.id.btnVerHistorial);

        btnGuardar.setOnClickListener(v -> guardarReporte());
        btnHistorial.setOnClickListener(v -> startActivity(new Intent(this, HistorialActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarReporte();
    }

    // RF12: junta los datos de la semana
    private void cargarReporte() {
        repo.ejecutar(() -> {
            List<Progreso> lista = new ArrayList<>();
            for (Asignatura a : repo.asignaturas().listar(estudianteId)) {
                Objetivo o = repo.asignaturas().obtenerObjetivo(a.getId());
                if (o == null) continue;
                int minutos = repo.pomodoros().minutosAsignaturaDesde(a.getId(), inicioSemana);
                Progreso p = new Progreso(a.getNombre(), a.getColor(), minutos,
                        o.getMetaSemanalMin(), o.calcularCumplimiento(minutos));
                p.setAsignaturaId(a.getId());
                lista.add(p);
            }
            totalMinutos = repo.pomodoros().minutosDesde(estudianteId, inicioSemana);
            totalPomodoros = repo.pomodoros().pomodorosDesde(estudianteId, inicioSemana);
            return lista;
        }, lista -> mostrarReporte(lista), this::mostrarError);
    }

    private void mostrarReporte(List<Progreso> lista) {
        double suma = 0;
        for (Progreso p : lista) {
            suma = suma + p.getCumplimiento();
        }
        if (lista.size() > 0) {
            promedioCumplimiento = suma / lista.size();
        } else {
            promedioCumplimiento = 0;
        }

        SimpleDateFormat formato = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        tvResumen.setText("Semana desde el " + formato.format(new Date(inicioSemana)) + "\n"
                + "Tiempo estudiado: " + totalMinutos + " min\n"
                + "Pomodoros completados: " + totalPomodoros + "\n"
                + "Cumplimiento promedio: " + Math.round(promedioCumplimiento) + " %");

        // RF13: grafico de barras simple con ProgressBar
        contenedorBarras.removeAllViews();
        if (lista.size() == 0) {
            TextView tvVacio = new TextView(this);
            tvVacio.setText("No hay asignaturas con meta");
            contenedorBarras.addView(tvVacio);
            return;
        }
        for (Progreso p : lista) {
            TextView tvNombre = new TextView(this);
            tvNombre.setText(p.getNombre() + ": " + p.getMinutos() + " de " + p.getMeta()
                    + " min (" + Math.round(p.getCumplimiento()) + " %)");
            tvNombre.setPadding(0, 24, 0, 4);

            ProgressBar barra = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
            barra.setMax(100);
            int avance = (int) p.getCumplimiento();
            if (avance > 100) avance = 100;
            barra.setProgress(avance);
            barra.setProgressTintList(ColorStateList.valueOf(UiUtil.color(p.getColor())));

            tvNombre.setOnClickListener(v -> mostrarSugerencia(p));
            barra.setOnClickListener(v -> mostrarSugerencia(p));

            contenedorBarras.addView(tvNombre);
            contenedorBarras.addView(barra);
        }
    }

    // RF13: guarda el reporte de la semana en el historial
    private void guardarReporte() {
        repo.ejecutar(() -> {
            ReporteSemanal reporte = repo.reportes().buscar(estudianteId, inicioSemana);
            boolean esNuevo = false;
            if (reporte == null) {
                esNuevo = true;
                reporte = new ReporteSemanal();
                reporte.setEstudianteId(estudianteId);
                reporte.setSemanaInicio(inicioSemana);
            }
            reporte.setMinutos(totalMinutos);
            reporte.setPomodoros(totalPomodoros);
            reporte.setCumplimiento(promedioCumplimiento);
            if (esNuevo) {
                repo.reportes().insertar(reporte);
            } else {
                repo.reportes().actualizar(reporte);
            }
            return esNuevo;
        }, esNuevo -> {
            if (esNuevo) {
                Toast.makeText(this, "Reporte guardado en el historial", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Reporte de esta semana actualizado", Toast.LENGTH_SHORT).show();
            }
        }, this::mostrarError);
    }

    // RF14: calcula la meta sugerida
    private int calcularMetaSugerida(int minutos, int meta) {
        double cumplimiento = minutos * 100.0 / meta;
        int nuevaMeta = meta;
        if (cumplimiento >= 120) {
            nuevaMeta = (int) (meta * 1.2);   // le fue muy bien: subir 20 %
        } else if (cumplimiento < 50) {
            nuevaMeta = (int) (meta * 0.8);   // le falta mucho: bajar 20 %
        }
        if (nuevaMeta < 30) nuevaMeta = 30;
        if (nuevaMeta > 3000) nuevaMeta = 3000;
        return nuevaMeta;
    }

    // RF14 y RF15: muestra la sugerencia y deja aceptar, modificar o rechazar
    private void mostrarSugerencia(Progreso p) {
        int sugerida = calcularMetaSugerida(p.getMinutos(), p.getMeta());

        if (sugerida == p.getMeta()) {
            new AlertDialog.Builder(this)
                    .setTitle(p.getNombre())
                    .setMessage("Vas bien con tu meta, no hay sugerencia de ajuste.")
                    .setPositiveButton("OK", null)
                    .show();
            return;
        }

        String mensaje;
        if (sugerida > p.getMeta()) {
            mensaje = "Superaste tu meta. Te sugerimos subirla a " + sugerida + " min.";
        } else {
            mensaje = "Vas lejos de tu meta. Te sugerimos bajarla a " + sugerida + " min.";
        }

        new AlertDialog.Builder(this)
                .setTitle("Sugerencia para " + p.getNombre())
                .setMessage("Meta actual: " + p.getMeta() + " min\n" + mensaje)
                .setPositiveButton("Aceptar", (d, w) -> cambiarMeta(p, sugerida))
                .setNeutralButton("Modificar", (d, w) -> modificarMeta(p, sugerida))
                .setNegativeButton("Rechazar", (d, w) ->
                        Toast.makeText(this, "Sugerencia rechazada", Toast.LENGTH_SHORT).show())
                .show();
    }

    // RF15: el usuario escribe su propia meta
    private void modificarMeta(Progreso p, int sugerida) {
        EditText etMeta = new EditText(this);
        etMeta.setInputType(InputType.TYPE_CLASS_NUMBER);
        etMeta.setText(String.valueOf(sugerida));

        AlertDialog dialogo = new AlertDialog.Builder(this)
                .setTitle("Nueva meta para " + p.getNombre())
                .setView(etMeta)
                .setPositiveButton("Guardar", null)
                .setNegativeButton("Cancelar", null)
                .show();

        dialogo.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            int meta = numero(etMeta.getText().toString());
            if (meta < 30 || meta > 3000) {
                etMeta.setError("La meta debe estar entre 30 y 3000 minutos");
                return;
            }
            dialogo.dismiss();
            cambiarMeta(p, meta);
        });
    }

    private void cambiarMeta(Progreso p, int nuevaMeta) {
        repo.ejecutar(() -> {
            Objetivo o = repo.asignaturas().obtenerObjetivo(p.getAsignaturaId());
            o.ajustarMeta(nuevaMeta);
            repo.asignaturas().guardarObjetivo(o);
            return true;
        }, ok -> {
            Toast.makeText(this, "Meta actualizada a " + nuevaMeta + " min", Toast.LENGTH_SHORT).show();
            cargarReporte();
        }, this::mostrarError);
    }

    // la semana empieza el lunes
    private long inicioDeSemana(long ms) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(ms);
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        int dia = c.get(Calendar.DAY_OF_WEEK);      // domingo = 1 ... sabado = 7
        int diasDesdeLunes = (dia + 5) % 7;
        c.add(Calendar.DAY_OF_MONTH, -diasDesdeLunes);
        return c.getTimeInMillis();
    }

    private int numero(String texto) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            return -1;
        }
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
