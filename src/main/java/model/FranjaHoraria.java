package model;

import java.time.LocalDateTime;

public class FranjaHoraria {

    final LocalDateTime horaInicio;
    final LocalDateTime horaFin;

    public FranjaHoraria(LocalDateTime horaInicio, LocalDateTime horaFin) {
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
    }

    public LocalDateTime getHoraInicio() {
        return horaInicio;
    }

    public LocalDateTime getHoraFin() {
        return horaFin;
    }

}
