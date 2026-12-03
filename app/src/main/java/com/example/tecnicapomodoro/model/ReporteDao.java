package com.example.tecnicapomodoro.model;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface ReporteDao {

    @Insert
    long insertar(ReporteSemanal reporte);

    @Update
    void actualizar(ReporteSemanal reporte);

    @Delete
    void eliminar(ReporteSemanal reporte);

    @Query("SELECT * FROM reporte_semanal WHERE estudianteId = :estudianteId AND semanaInicio = :semana LIMIT 1")
    ReporteSemanal buscar(int estudianteId, long semana);

    @Query("SELECT * FROM reporte_semanal WHERE estudianteId = :estudianteId ORDER BY semanaInicio DESC")
    List<ReporteSemanal> listar(int estudianteId);
}
