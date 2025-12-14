package ec.edu.espe.catalog.controller;

import ec.edu.espe.catalog.dto.LaboratorioDTO;
import ec.edu.espe.catalog.service.LaboratorioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/laboratorios")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class LaboratorioController {

    private final LaboratorioService laboratorioService;

    @GetMapping
    public ResponseEntity<List<LaboratorioDTO>> getAllLaboratorios() {
        List<LaboratorioDTO> laboratorios = laboratorioService.findAll();
        return ResponseEntity.ok(laboratorios);
    }

    @GetMapping("/{id}")
    public ResponseEntity<LaboratorioDTO> getLaboratorioById(@PathVariable Long id) {
        LaboratorioDTO laboratorio = laboratorioService.findById(id);
        return ResponseEntity.ok(laboratorio);
    }

    @GetMapping("/buscar")
    public ResponseEntity<List<LaboratorioDTO>> buscarLaboratorios(
            @RequestParam(required = false) String nombre,
            @RequestParam(required = false) String pais) {

        List<LaboratorioDTO> laboratorios;

        if (nombre != null && !nombre.trim().isEmpty()) {
            laboratorios = laboratorioService.buscarPorNombre(nombre);
        } else if (pais != null && !pais.trim().isEmpty()) {
            laboratorios = laboratorioService.buscarPorPais(pais);
        } else {
            laboratorios = laboratorioService.findAll();
        }

        return ResponseEntity.ok(laboratorios);
    }

    @PostMapping
    public ResponseEntity<LaboratorioDTO> createLaboratorio(@Valid @RequestBody LaboratorioDTO laboratorioDTO) {
        LaboratorioDTO savedLaboratorio = laboratorioService.save(laboratorioDTO);
        return new ResponseEntity<>(savedLaboratorio, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<LaboratorioDTO> updateLaboratorio(
            @PathVariable Long id,
            @Valid @RequestBody LaboratorioDTO laboratorioDTO) {
        LaboratorioDTO updatedLaboratorio = laboratorioService.update(id, laboratorioDTO);
        return ResponseEntity.ok(updatedLaboratorio);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteLaboratorio(@PathVariable Long id) {
        laboratorioService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
