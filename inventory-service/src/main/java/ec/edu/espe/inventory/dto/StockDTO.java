package ec.edu.espe.inventory.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StockDTO {

    private Long id;

    @NotNull(message = "El ID del medicamento es obligatorio")
    private Long medicamentoId;

    private String medicamentoNombre;

    @NotNull(message = "La cantidad es obligatoria")
    @Min(value = 0, message = "La cantidad no puede ser negativa")
    private Integer cantidad;

    @NotNull(message = "El stock mínimo es obligatorio")
    @Min(value = 0, message = "El stock mínimo no puede ser negativo")
    private Integer stockMinimo;

    @NotNull(message = "El stock máximo es obligatorio")
    @Min(value = 1, message = "El stock máximo debe ser mayor a 0")
    private Integer stockMaximo;

    @Size(max = 50, message = "La ubicación no puede exceder 50 caracteres")
    private String ubicacion;

    private Boolean estado;

    @NotNull(message = "El ID de la sucursal es obligatorio")
    private Long sucursalId;

    private String sucursalNombre;

    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;

    // Campos calculados
    private Boolean bajoStock;
    private Boolean altoStock;
}
