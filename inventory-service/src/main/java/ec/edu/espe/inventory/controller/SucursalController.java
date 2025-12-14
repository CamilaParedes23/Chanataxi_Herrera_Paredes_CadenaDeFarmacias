package ec.edu.espe.inventory.controller;

import ec.edu.espe.inventory.dto.SucursalDTO;
import ec.edu.espe.inventory.service.SucursalService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sucursales")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class SucursalController {

    private final SucursalService sucursalService;

    @GetMapping
    public ResponseEntity<List<SucursalDTO>> getAllSucursales() {
        List<SucursalDTO> sucursales = sucursalService.findAll();
        return ResponseEntity.ok(sucursales);
    }

    @GetMapping("/{id}")
    public ResponseEntity<SucursalDTO> getSucursalById(@PathVariable Long id) {
        SucursalDTO sucursal = sucursalService.findById(id);
        return ResponseEntity.ok(sucursal);
    }

    @GetMapping("/buscar")
    public ResponseEntity<List<SucursalDTO>> buscarSucursales(
            @RequestParam(required = false) String nombre,
            @RequestParam(required = false) String ciudad,
            @RequestParam(required = false) String provincia) {

        List<SucursalDTO> sucursales;

        if (nombre != null && !nombre.trim().isEmpty()) {
            sucursales = sucursalService.buscarPorNombre(nombre);
        } else if (ciudad != null && !ciudad.trim().isEmpty()) {
            sucursales = sucursalService.buscarPorCiudad(ciudad);
        } else if (provincia != null && !provincia.trim().isEmpty()) {
            sucursales = sucursalService.buscarPorProvincia(provincia);
        } else {
            sucursales = sucursalService.findAll();
        }

        return ResponseEntity.ok(sucursales);
    }

    @PostMapping
    public ResponseEntity<SucursalDTO> createSucursal(@Valid @RequestBody SucursalDTO sucursalDTO) {
        SucursalDTO savedSucursal = sucursalService.save(sucursalDTO);
        return new ResponseEntity<>(savedSucursal, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<SucursalDTO> updateSucursal(
            @PathVariable Long id,
            @Valid @RequestBody SucursalDTO sucursalDTO) {
        SucursalDTO updatedSucursal = sucursalService.update(id, sucursalDTO);
        return ResponseEntity.ok(updatedSucursal);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSucursal(@PathVariable Long id) {
        sucursalService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
