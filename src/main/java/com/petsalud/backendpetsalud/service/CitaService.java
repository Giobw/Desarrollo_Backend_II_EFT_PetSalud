package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.entity.Cita;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface CitaService {
    Cita agendarCita(Long mascotaId, Long veterinarioId, LocalDateTime fechaHora, String motivo);
    Optional<Cita> obtenerCitaPorId(Long id);
    Cita actualizarEstadoCita(Long id, String nuevoEstado);
    void cancelarCita(Long id);
    List<Cita> listarTodasLasCitas();
    List<Cita> listarCitasPorMascota(Long mascotaId);
    List<Cita> listarCitasPorVeterinario(Long veterinarioId);
    List<Cita> listarCitasEntreFechas(LocalDateTime inicio, LocalDateTime fin);

    /** Crea una notificación de recordatorio para el dueño de cada cita agendada en las próximas {@code horas}. */
    int enviarRecordatoriosDeCitas(int horas);
}
