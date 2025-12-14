package ec.edu.espe.inventory.service;

import ec.edu.espe.inventory.dto.MovimientoInventarioDTO;
import ec.edu.espe.inventory.entity.MovimientoInventario;
import ec.edu.espe.inventory.exception.ResourceNotFoundException;
import ec.edu.espe.inventory.repository.MovimientoInventarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MovimientoInventarioService {

    private final MovimientoInventarioRepository movimientoRepository;

    public List<MovimientoInventarioDTO> findAll() {
        return movimientoRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public MovimientoInventarioDTO findById(Long id) {
        MovimientoInventario movimiento = movimientoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Movimiento no encontrado con ID: " + id));
        return convertToDTO(movimiento);
    }

    public List<MovimientoInventarioDTO> findByStock(Long stockId) {
        return movimientoRepository.findByStockId(stockId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<MovimientoInventarioDTO> findBySucursal(Long sucursalId) {
        return movimientoRepository.findByStockSucursalId(sucursalId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<MovimientoInventarioDTO> findByTipoMovimiento(MovimientoInventario.TipoMovimiento tipoMovimiento) {
        return movimientoRepository.findByTipoMovimiento(tipoMovimiento)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<MovimientoInventarioDTO> findByFechaRango(LocalDateTime fechaInicio, LocalDateTime fechaFin) {
        return movimientoRepository.findByFechaMovimientoBetween(fechaInicio, fechaFin)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<MovimientoInventarioDTO> findByStockAndFecha(Long stockId, LocalDateTime fechaInicio, LocalDateTime fechaFin) {
        return movimientoRepository.findByStockIdAndFechaBetween(stockId, fechaInicio, fechaFin)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<MovimientoInventarioDTO> findBySucursalAndFecha(Long sucursalId, LocalDateTime fechaInicio, LocalDateTime fechaFin) {
        return movimientoRepository.findBySucursalIdAndFechaBetween(sucursalId, fechaInicio, fechaFin)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<MovimientoInventarioDTO> getUltimosMovimientos() {
        return movimientoRepository.findTop10ByOrderByFechaMovimientoDesc()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    private MovimientoInventarioDTO convertToDTO(MovimientoInventario movimiento) {
        MovimientoInventarioDTO dto = new MovimientoInventarioDTO();
        dto.setId(movimiento.getId());
        dto.setTipoMovimiento(movimiento.getTipoMovimiento());
        dto.setCantidad(movimiento.getCantidad());
        dto.setCantidadAnterior(movimiento.getCantidadAnterior());
        dto.setCantidadNueva(movimiento.getCantidadNueva());
        dto.setObservacion(movimiento.getObservacion());
        dto.setUsuario(movimiento.getUsuario());
        dto.setNumeroDocumento(movimiento.getNumeroDocumento());
        dto.setFechaMovimiento(movimiento.getFechaMovimiento());

        if (movimiento.getStock() != null) {
            dto.setStockId(movimiento.getStock().getId());
            dto.setMedicamentoNombre(movimiento.getStock().getMedicamentoNombre());

            if (movimiento.getStock().getSucursal() != null) {
                dto.setSucursalNombre(movimiento.getStock().getSucursal().getNombre());
            }
        }

        return dto;
    }
}
