package com.petsalud.backendpetsalud.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.hateoas.server.core.Relation;

import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "mascotas")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Relation(collectionRelation = "mascotas", itemRelation = "mascota")
@Schema(description = "Mascota registrada en la clínica y asociada a un propietario")
public class Mascota {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "Identificador único", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @Schema(description = "Nombre de la mascota", example = "Luna", requiredMode = Schema.RequiredMode.REQUIRED)
    private String nombre;

    @Schema(description = "Especie", example = "Gato", requiredMode = Schema.RequiredMode.REQUIRED)
    private String especie;

    @Schema(description = "Raza", example = "Siamés")
    private String raza;

    @Schema(description = "Fecha de nacimiento (no puede ser futura)", example = "2022-05-10")
    private LocalDate fechaNacimiento;

    @Schema(description = "Sexo", example = "Hembra")
    private String sexo;

    // Relaciones
    @ManyToOne
    @JoinColumn(name = "usuario_id")
    @Schema(description = "Propietario de la mascota (se asigna desde la ruta)", hidden = true)
    private Usuario propietario;

    // Las colecciones no se serializan: se navegan mediante los enlaces HATEOAS "citas" y "expedientes"
    @OneToMany(mappedBy = "mascota", cascade = CascadeType.ALL)
    @JsonIgnore
    private List<Cita> citas;

    @OneToMany(mappedBy = "mascota", cascade = CascadeType.ALL)
    @JsonIgnore
    private List<ExpedienteMedico> expedientesMedicos;
}
