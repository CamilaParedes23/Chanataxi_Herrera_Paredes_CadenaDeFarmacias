package ec.edu.espe.inventory.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "movimientos_inventario")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MovimientoInventario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "El tipo de movimiento es obligatorio")
    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_movimiento", nullable = false)
    private TipoMovimiento tipoMovimiento;

    @NotNull(message = "La cantidad es obligatoria")
    @Min(value = 1, message = "La cantidad debe ser mayor a 0")
    @Column(nullable = false)
    private Integer cantidad;

    @NotNull(message = "La cantidad anterior es obligatoria")
    @Min(value = 0, message = "La cantidad anterior no puede ser negativa")
    @Column(name = "cantidad_anterior", nullable = false)
    private Integer cantidadAnterior;

    @NotNull(message = "La cantidad nueva es obligatoria")
    @Min(value = 0, message = "La cantidad nueva no puede ser negativa")
    @Column(name = "cantidad_nueva", nullable = false)
    private Integer cantidadNueva;

    @Size(max = 300, message = "La observación no puede exceder 300 caracteres")
    @Column(length = 300)
    private String observacion;

    @Size(max = 100, message = "El usuario no puede exceder 100 caracteres")
    @Column(length = 100)
    private String usuario;

    @Size(max = 50, message = "El número de documento no puede exceder 50 caracteres")
    @Column(name = "numero_documento", length = 50)
    private String numeroDocumento; // Número de factura, orden, etc.

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "stock_id", nullable = false)
    private Stock stock;

    @CreationTimestamp
    @Column(name = "fecha_movimiento", nullable = false, updatable = false)
    private LocalDateTime fechaMovimiento;

    public enum TipoMovimiento {
        ENTRADA_COMPRA("Entrada por compra"),
        ENTRADA_DEVOLUCION("Entrada por devolución"),
        ENTRADA_AJUSTE("Entrada por ajuste"),
        SALIDA_VENTA("Salida por venta"),
        SALIDA_VENCIMIENTO("Salida por vencimiento"),
        SALIDA_DANADO("Salida por daño"),
        SALIDA_AJUSTE("Salida por ajuste"),
        TRANSFERENCIA_ENTRADA("Transferencia de entrada"),
        TRANSFERENCIA_SALIDA("Transferencia de salida");

        private final String descripcion;

        TipoMovimiento(String descripcion) {
            this.descripcion = descripcion;
        }

        public String getDescripcion() {
            return descripcion;
        }
    }
}
