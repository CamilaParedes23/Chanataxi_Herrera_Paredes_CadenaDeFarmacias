package ec.edu.espe.inventory.controller;

import ec.edu.espe.inventory.dto.StockDTO;
import ec.edu.espe.inventory.service.StockService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/stocks")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class StockController {

    private final StockService stockService;

    @GetMapping
    public ResponseEntity<List<StockDTO>> getAllStocks() {
        List<StockDTO> stocks = stockService.findAll();
        return ResponseEntity.ok(stocks);
    }

    @GetMapping("/{id}")
    public ResponseEntity<StockDTO> getStockById(@PathVariable Long id) {
        StockDTO stock = stockService.findById(id);
        return ResponseEntity.ok(stock);
    }

    @GetMapping("/sucursal/{sucursalId}")
    public ResponseEntity<List<StockDTO>> getStocksBySucursal(@PathVariable Long sucursalId) {
        List<StockDTO> stocks = stockService.findBySucursal(sucursalId);
        return ResponseEntity.ok(stocks);
    }

    @GetMapping("/medicamento/{medicamentoId}")
    public ResponseEntity<List<StockDTO>> getStocksByMedicamento(@PathVariable Long medicamentoId) {
        List<StockDTO> stocks = stockService.findByMedicamento(medicamentoId);
        return ResponseEntity.ok(stocks);
    }

    @GetMapping("/medicamento/{medicamentoId}/sucursal/{sucursalId}")
    public ResponseEntity<StockDTO> getStockByMedicamentoAndSucursal(
            @PathVariable Long medicamentoId,
            @PathVariable Long sucursalId) {
        Optional<StockDTO> stock = stockService.findByMedicamentoAndSucursal(medicamentoId, sucursalId);
        return stock.map(ResponseEntity::ok)
                   .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/alertas/bajos")
    public ResponseEntity<List<StockDTO>> getStocksBajos() {
        List<StockDTO> stocks = stockService.getStocksBajos();
        return ResponseEntity.ok(stocks);
    }

    @GetMapping("/alertas/bajos/sucursal/{sucursalId}")
    public ResponseEntity<List<StockDTO>> getStocksBajosPorSucursal(@PathVariable Long sucursalId) {
        List<StockDTO> stocks = stockService.getStocksBajosPorSucursal(sucursalId);
        return ResponseEntity.ok(stocks);
    }

    @GetMapping("/alertas/altos")
    public ResponseEntity<List<StockDTO>> getStocksAltos() {
        List<StockDTO> stocks = stockService.getStocksAltos();
        return ResponseEntity.ok(stocks);
    }

    @GetMapping("/buscar")
    public ResponseEntity<List<StockDTO>> buscarStocks(@RequestParam String medicamentoNombre) {
        List<StockDTO> stocks = stockService.buscarPorNombreMedicamento(medicamentoNombre);
        return ResponseEntity.ok(stocks);
    }

    @PostMapping
    public ResponseEntity<StockDTO> createStock(@Valid @RequestBody StockDTO stockDTO) {
        StockDTO savedStock = stockService.save(stockDTO);
        return new ResponseEntity<>(savedStock, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<StockDTO> updateStock(
            @PathVariable Long id,
            @Valid @RequestBody StockDTO stockDTO) {
        StockDTO updatedStock = stockService.update(id, stockDTO);
        return ResponseEntity.ok(updatedStock);
    }

    @PutMapping("/{id}/cantidad")
    public ResponseEntity<StockDTO> actualizarCantidad(
            @PathVariable Long id,
            @RequestParam Integer cantidad,
            @RequestParam(required = false) String observacion,
            @RequestParam(defaultValue = "Sistema") String usuario) {
        StockDTO updatedStock = stockService.actualizarCantidad(id, cantidad, observacion, usuario);
        return ResponseEntity.ok(updatedStock);
    }

    @PutMapping("/{id}/reducir")
    public ResponseEntity<StockDTO> reducirStock(
            @PathVariable Long id,
            @RequestParam Integer cantidad,
            @RequestParam(required = false) String observacion,
            @RequestParam(defaultValue = "Sistema") String usuario) {
        StockDTO updatedStock = stockService.reducirStock(id, cantidad, observacion, usuario);
        return ResponseEntity.ok(updatedStock);
    }

    @PutMapping("/{id}/aumentar")
    public ResponseEntity<StockDTO> aumentarStock(
            @PathVariable Long id,
            @RequestParam Integer cantidad,
            @RequestParam(required = false) String observacion,
            @RequestParam(defaultValue = "Sistema") String usuario) {
        StockDTO updatedStock = stockService.aumentarStock(id, cantidad, observacion, usuario);
        return ResponseEntity.ok(updatedStock);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStock(@PathVariable Long id) {
        stockService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
