package ec.edu.espe.inventory.dto;

import ec.edu.espe.inventory.entity.MovimientoInventario;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MovimientoInventarioDTO {

    private Long id;

    @NotNull(message = "El tipo de movimiento es obligatorio")
    private MovimientoInventario.TipoMovimiento tipoMovimiento;

    @NotNull(message = "La cantidad es obligatoria")
    @Min(value = 1, message = "La cantidad debe ser mayor a 0")
    private Integer cantidad;

    private Integer cantidadAnterior;
    private Integer cantidadNueva;

    @Size(max = 300, message = "La observación no puede exceder 300 caracteres")
    private String observacion;

    @Size(max = 100, message = "El usuario no puede exceder 100 caracteres")
    private String usuario;

    @Size(max = 50, message = "El número de documento no puede exceder 50 caracteres")
    private String numeroDocumento;

    @NotNull(message = "El ID del stock es obligatorio")
    private Long stockId;

    private String medicamentoNombre;
    private String sucursalNombre;

    private LocalDateTime fechaMovimiento;
}
