package ec.edu.espe.customer.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "prescripciones")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Prescripcion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El número de prescripción es obligatorio")
    @Size(max = 50)
    @Column(name = "numero_prescripcion", nullable = false, unique = true, length = 50)
    private String numeroPrescripcion;

    @NotNull(message = "El ID del medicamento es obligatorio")
    @Column(name = "medicamento_id", nullable = false)
    private Long medicamentoId;

    @Size(max = 200)
    @Column(name = "medicamento_nombre", length = 200)
    private String medicamentoNombre;

    @NotBlank(message = "El nombre del médico es obligatorio")
    @Size(max = 200, message = "El nombre del médico no puede exceder 200 caracteres")
    @Column(name = "medico_nombre", nullable = false, length = 200)
    private String medicoNombre;

    @Size(max = 20)
    @Column(name = "medico_registro", length = 20)
    private String medicoRegistro;

    @Size(max = 100)
    @Column(name = "especialidad", length = 100)
    private String especialidad;

    @NotNull(message = "La dosis es obligatoria")
    @Size(max = 100, message = "La dosis no puede exceder 100 caracteres")
    @Column(nullable = false, length = 100)
    private String dosis;

    @NotNull(message = "La frecuencia es obligatoria")
    @Size(max = 100, message = "La frecuencia no puede exceder 100 caracteres")
    @Column(nullable = false, length = 100)
    private String frecuencia;

    @NotNull(message = "La duración es obligatoria")
    @Size(max = 100, message = "La duración no puede exceder 100 caracteres")
    @Column(nullable = false, length = 100)
    private String duracion;

    @Size(max = 300)
    @Column(length = 300)
    private String indicaciones;

    @NotNull(message = "La fecha de emisión es obligatoria")
    @PastOrPresent(message = "La fecha de emisión no puede ser futura")
    @Column(name = "fecha_emision", nullable = false)
    private LocalDate fechaEmision;

    @Future(message = "La fecha de vencimiento debe ser futura")
    @Column(name = "fecha_vencimiento")
    private LocalDate fechaVencimiento;

    @NotNull(message = "El estado es obligatorio")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoPrescripcion estado = EstadoPrescripcion.ACTIVA;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cliente_id", nullable = false)
    private Cliente cliente;

    @CreationTimestamp
    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;

    public enum EstadoPrescripcion {
        ACTIVA("Activa"),
        UTILIZADA("Utilizada"),
        VENCIDA("Vencida"),
        CANCELADA("Cancelada");

        private final String descripcion;

        EstadoPrescripcion(String descripcion) {
            this.descripcion = descripcion;
        }

        public String getDescripcion() {
            return descripcion;
        }
    }
}
