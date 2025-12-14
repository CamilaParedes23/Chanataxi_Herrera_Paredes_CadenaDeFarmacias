package ec.edu.espe.catalog.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MedicamentoDTO {

    private Long id;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(min = 2, max = 200, message = "El nombre debe tener entre 2 y 200 caracteres")
    private String nombre;

    @Size(max = 500, message = "La descripción no puede exceder 500 caracteres")
    private String descripcion;

    @NotBlank(message = "El principio activo es obligatorio")
    @Size(max = 200, message = "El principio activo no puede exceder 200 caracteres")
    private String principioActivo;

    @NotBlank(message = "La concentración es obligatoria")
    @Size(max = 100, message = "La concentración no puede exceder 100 caracteres")
    private String concentracion;

    @NotBlank(message = "La forma farmacéutica es obligatoria")
    @Size(max = 100, message = "La forma farmacéutica no puede exceder 100 caracteres")
    private String formaFarmaceutica;

    @NotNull(message = "El precio es obligatorio")
    @DecimalMin(value = "0.01", message = "El precio debe ser mayor a 0")
    @Digits(integer = 8, fraction = 2, message = "El precio debe tener máximo 8 enteros y 2 decimales")
    private BigDecimal precio;

    @Size(max = 50, message = "El código de barras no puede exceder 50 caracteres")
    private String codigoBarras;

    private Boolean requiereReceta;

    @Future(message = "La fecha de vencimiento debe ser futura")
    private LocalDate fechaVencimiento;

    private Boolean estado;

    private Long categoriaId;
    private String categoriaNombre;

    private Long laboratorioId;
    private String laboratorioNombre;

    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;
}
