package cl.ufro.dci.redsocial.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Data
public class Usuario {
    private String correo;
    private Long idRed1;
    private Long idRed2;
    private LocalDate ultimaConexion;

    private Set<String> siguiendo = new HashSet<>();
    private Set<String> seguidores = new HashSet<>();

    @JsonIgnore
    public boolean isInactivo() {
        LocalDate fechaCorte = LocalDate.of(2024, 10, 17).minusYears(5); // 2019-10-17
        return ultimaConexion != null && ultimaConexion.isBefore(fechaCorte);
    }

    public int getCantidadSeguidores() {
        return seguidores.size();
    }

    public int getCantidadSiguiendo() {
        return siguiendo.size();
    }
}