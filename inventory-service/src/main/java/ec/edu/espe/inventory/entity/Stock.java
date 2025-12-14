package ec.edu.espe.inventory.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "stocks",
       uniqueConstraints = @UniqueConstraint(columnNames = {"sucursal_id", "medicamento_id"}))
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Stock {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "El ID del medicamento es obligatorio")
    @Column(name = "medicamento_id", nullable = false)
    private Long medicamentoId;

    @Size(max = 200, message = "El nombre del medicamento no puede exceder 200 caracteres")
    @Column(name = "medicamento_nombre", length = 200)
    private String medicamentoNombre; // Cache del nombre del medicamento

    @NotNull(message = "La cantidad es obligatoria")
    @Min(value = 0, message = "La cantidad no puede ser negativa")
    @Column(nullable = false)
    private Integer cantidad = 0;

    @NotNull(message = "El stock mínimo es obligatorio")
    @Min(value = 0, message = "El stock mínimo no puede ser negativo")
    @Column(name = "stock_minimo", nullable = false)
    private Integer stockMinimo;

    @NotNull(message = "El stock máximo es obligatorio")
    @Min(value = 1, message = "El stock máximo debe ser mayor a 0")
    @Column(name = "stock_maximo", nullable = false)
    private Integer stockMaximo;

    @Size(max = 50, message = "La ubicación no puede exceder 50 caracteres")
    @Column(length = 50)
    private String ubicacion; // Pasillo, estante, etc.

    @Column(name = "estado", nullable = false)
    private Boolean estado = true;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sucursal_id", nullable = false)
    private Sucursal sucursal;

    @OneToMany(mappedBy = "stock", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<MovimientoInventario> movimientos;

    @CreationTimestamp
    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;

    @UpdateTimestamp
    @Column(name = "fecha_actualizacion", nullable = false)
    private LocalDateTime fechaActualizacion;

    // Métodos de utilidad
    public Boolean esBajoStock() {
        return cantidad <= stockMinimo;
    }

    public Boolean esAltoStock() {
        return cantidad >= stockMaximo;
    }
}
