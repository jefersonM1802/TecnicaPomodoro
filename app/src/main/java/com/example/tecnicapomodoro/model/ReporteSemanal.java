package com.example.tecnicapomodoro.model;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "reporte_semanal",
        foreignKeys = @ForeignKey(entity = Estudiante.class, parentColumns = "id",
                childColumns = "estudianteId", onDelete = ForeignKey.CASCADE),
        indices = @Index("estudianteId"))
public class ReporteSemanal {

    @PrimaryKey(autoGenerate = true)
    private int id;
    private int estudianteId;
    private long semanaInicio;      // lunes de la semana en milisegundos
    private int minutos;
    private int pomodoros;
    private double cumplimiento;    // promedio de cumplimiento de las metas

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getEstudianteId() {
        return estudianteId;
    }

    public void setEstudianteId(int estudianteId) {
        this.estudianteId = estudianteId;
    }

    public long getSemanaInicio() {
        return semanaInicio;
    }

    public void setSemanaInicio(long semanaInicio) {
        this.semanaInicio = semanaInicio;
    }

    public int getMinutos() {
        return minutos;
    }

    public void setMinutos(int minutos) {
        this.minutos = minutos;
    }

    public int getPomodoros() {
        return pomodoros;
    }

    public void setPomodoros(int pomodoros) {
        this.pomodoros = pomodoros;
    }

    public double getCumplimiento() {
        return cumplimiento;
    }

    public void setCumplimiento(double cumplimiento) {
        this.cumplimiento = cumplimiento;
    }
}
