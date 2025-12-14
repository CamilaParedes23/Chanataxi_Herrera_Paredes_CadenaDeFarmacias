package ec.edu.espe.inventory.controller;

import ec.edu.espe.inventory.dto.MovimientoInventarioDTO;
import ec.edu.espe.inventory.entity.MovimientoInventario;
import ec.edu.espe.inventory.service.MovimientoInventarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/movimientos")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class MovimientoInventarioController {

    private final MovimientoInventarioService movimientoService;

    @GetMapping
    public ResponseEntity<List<MovimientoInventarioDTO>> getAllMovimientos() {
        List<MovimientoInventarioDTO> movimientos = movimientoService.findAll();
        return ResponseEntity.ok(movimientos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<MovimientoInventarioDTO> getMovimientoById(@PathVariable Long id) {
        MovimientoInventarioDTO movimiento = movimientoService.findById(id);
        return ResponseEntity.ok(movimiento);
    }

    @GetMapping("/stock/{stockId}")
    public ResponseEntity<List<MovimientoInventarioDTO>> getMovimientosByStock(@PathVariable Long stockId) {
        List<MovimientoInventarioDTO> movimientos = movimientoService.findByStock(stockId);
        return ResponseEntity.ok(movimientos);
    }

    @GetMapping("/sucursal/{sucursalId}")
    public ResponseEntity<List<MovimientoInventarioDTO>> getMovimientosBySucursal(@PathVariable Long sucursalId) {
        List<MovimientoInventarioDTO> movimientos = movimientoService.findBySucursal(sucursalId);
        return ResponseEntity.ok(movimientos);
    }

    @GetMapping("/tipo/{tipoMovimiento}")
    public ResponseEntity<List<MovimientoInventarioDTO>> getMovimientosByTipo(
            @PathVariable MovimientoInventario.TipoMovimiento tipoMovimiento) {
        List<MovimientoInventarioDTO> movimientos = movimientoService.findByTipoMovimiento(tipoMovimiento);
        return ResponseEntity.ok(movimientos);
    }

    @GetMapping("/fecha")
    public ResponseEntity<List<MovimientoInventarioDTO>> getMovimientosByFecha(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fechaInicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fechaFin) {
        List<MovimientoInventarioDTO> movimientos = movimientoService.findByFechaRango(fechaInicio, fechaFin);
        return ResponseEntity.ok(movimientos);
    }

    @GetMapping("/stock/{stockId}/fecha")
    public ResponseEntity<List<MovimientoInventarioDTO>> getMovimientosByStockAndFecha(
            @PathVariable Long stockId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fechaInicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fechaFin) {
        List<MovimientoInventarioDTO> movimientos = movimientoService.findByStockAndFecha(stockId, fechaInicio, fechaFin);
        return ResponseEntity.ok(movimientos);
    }

    @GetMapping("/sucursal/{sucursalId}/fecha")
    public ResponseEntity<List<MovimientoInventarioDTO>> getMovimientosBySucursalAndFecha(
            @PathVariable Long sucursalId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fechaInicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fechaFin) {
        List<MovimientoInventarioDTO> movimientos = movimientoService.findBySucursalAndFecha(sucursalId, fechaInicio, fechaFin);
        return ResponseEntity.ok(movimientos);
    }

    @GetMapping("/ultimos")
    public ResponseEntity<List<MovimientoInventarioDTO>> getUltimosMovimientos() {
        List<MovimientoInventarioDTO> movimientos = movimientoService.getUltimosMovimientos();
        return ResponseEntity.ok(movimientos);
    }
}
