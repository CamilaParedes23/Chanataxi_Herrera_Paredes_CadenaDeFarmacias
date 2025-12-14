package ec.edu.espe.catalog.controller;

import ec.edu.espe.catalog.dto.MedicamentoDTO;
import ec.edu.espe.catalog.service.MedicamentoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/medicamentos")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class MedicamentoController {

    private final MedicamentoService medicamentoService;

    @GetMapping
    public ResponseEntity<List<MedicamentoDTO>> getAllMedicamentos() {
        List<MedicamentoDTO> medicamentos = medicamentoService.findAll();
        return ResponseEntity.ok(medicamentos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<MedicamentoDTO> getMedicamentoById(@PathVariable Long id) {
        MedicamentoDTO medicamento = medicamentoService.findById(id);
        return ResponseEntity.ok(medicamento);
    }

    @GetMapping("/buscar")
    public ResponseEntity<List<MedicamentoDTO>> buscarMedicamentos(
            @RequestParam(required = false) String nombre,
            @RequestParam(required = false) String principio,
            @RequestParam(required = false) Long categoriaId,
            @RequestParam(required = false) Long laboratorioId,
            @RequestParam(required = false) BigDecimal precioMin,
            @RequestParam(required = false) BigDecimal precioMax,
            @RequestParam(required = false) String termino) {

        List<MedicamentoDTO> medicamentos;

        if (termino != null && !termino.trim().isEmpty()) {
            medicamentos = medicamentoService.buscarGeneral(termino);
        } else if (nombre != null && !nombre.trim().isEmpty()) {
            medicamentos = medicamentoService.buscarPorNombre(nombre);
        } else if (principio != null && !principio.trim().isEmpty()) {
            medicamentos = medicamentoService.buscarPorPrincipio(principio);
        } else if (categoriaId != null) {
            medicamentos = medicamentoService.buscarPorCategoria(categoriaId);
        } else if (laboratorioId != null) {
            medicamentos = medicamentoService.buscarPorLaboratorio(laboratorioId);
        } else if (precioMin != null && precioMax != null) {
            medicamentos = medicamentoService.buscarPorRangoPrecio(precioMin, precioMax);
        } else {
            medicamentos = medicamentoService.findAll();
        }

        return ResponseEntity.ok(medicamentos);
    }

    @PostMapping
    public ResponseEntity<MedicamentoDTO> createMedicamento(@Valid @RequestBody MedicamentoDTO medicamentoDTO) {
        MedicamentoDTO savedMedicamento = medicamentoService.save(medicamentoDTO);
        return new ResponseEntity<>(savedMedicamento, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<MedicamentoDTO> updateMedicamento(
            @PathVariable Long id,
            @Valid @RequestBody MedicamentoDTO medicamentoDTO) {
        MedicamentoDTO updatedMedicamento = medicamentoService.update(id, medicamentoDTO);
        return ResponseEntity.ok(updatedMedicamento);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMedicamento(@PathVariable Long id) {
        medicamentoService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
