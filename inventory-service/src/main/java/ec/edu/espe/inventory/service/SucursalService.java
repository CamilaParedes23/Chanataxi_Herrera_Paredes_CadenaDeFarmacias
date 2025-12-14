package ec.edu.espe.inventory.service;

import ec.edu.espe.inventory.dto.SucursalDTO;
import ec.edu.espe.inventory.entity.Sucursal;
import ec.edu.espe.inventory.exception.ResourceNotFoundException;
import ec.edu.espe.inventory.exception.DuplicateResourceException;
import ec.edu.espe.inventory.repository.SucursalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class SucursalService {

    private final SucursalRepository sucursalRepository;

    public List<SucursalDTO> findAll() {
        return sucursalRepository.findByEstadoTrue()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public SucursalDTO findById(Long id) {
        Sucursal sucursal = sucursalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sucursal no encontrada con ID: " + id));
        return convertToDTO(sucursal);
    }

    public List<SucursalDTO> buscarPorNombre(String nombre) {
        return sucursalRepository.findByNombreContainingIgnoreCaseAndEstadoTrue(nombre)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<SucursalDTO> buscarPorCiudad(String ciudad) {
        return sucursalRepository.findByCiudadIgnoreCaseAndEstadoTrue(ciudad)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<SucursalDTO> buscarPorProvincia(String provincia) {
        return sucursalRepository.findByProvinciaIgnoreCaseAndEstadoTrue(provincia)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public SucursalDTO save(SucursalDTO sucursalDTO) {
        // Validar nombre único
        if (sucursalRepository.findByNombreIgnoreCase(sucursalDTO.getNombre()).isPresent()) {
            throw new DuplicateResourceException("Ya existe una sucursal con el nombre: " + sucursalDTO.getNombre());
        }

        Sucursal sucursal = convertToEntity(sucursalDTO);
        Sucursal savedSucursal = sucursalRepository.save(sucursal);
        return convertToDTO(savedSucursal);
    }

    public SucursalDTO update(Long id, SucursalDTO sucursalDTO) {
        Sucursal existingSucursal = sucursalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sucursal no encontrada con ID: " + id));

        // Validar nombre único (excepto la actual)
        sucursalRepository.findByNombreIgnoreCase(sucursalDTO.getNombre())
                .ifPresent(suc -> {
                    if (!suc.getId().equals(id)) {
                        throw new DuplicateResourceException("Ya existe una sucursal con el nombre: " + sucursalDTO.getNombre());
                    }
                });

        updateEntityFromDTO(existingSucursal, sucursalDTO);
        Sucursal updatedSucursal = sucursalRepository.save(existingSucursal);
        return convertToDTO(updatedSucursal);
    }

    public void delete(Long id) {
        Sucursal sucursal = sucursalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sucursal no encontrada con ID: " + id));
        sucursal.setEstado(false);
        sucursalRepository.save(sucursal);
    }

    private SucursalDTO convertToDTO(Sucursal sucursal) {
        SucursalDTO dto = new SucursalDTO();
        dto.setId(sucursal.getId());
        dto.setNombre(sucursal.getNombre());
        dto.setDireccion(sucursal.getDireccion());
        dto.setCiudad(sucursal.getCiudad());
        dto.setProvincia(sucursal.getProvincia());
        dto.setTelefono(sucursal.getTelefono());
        dto.setEmail(sucursal.getEmail());
        dto.setGerente(sucursal.getGerente());
        dto.setEstado(sucursal.getEstado());
        dto.setFechaCreacion(sucursal.getFechaCreacion());
        dto.setFechaActualizacion(sucursal.getFechaActualizacion());
        return dto;
    }

    private Sucursal convertToEntity(SucursalDTO dto) {
        Sucursal sucursal = new Sucursal();
        updateEntityFromDTO(sucursal, dto);
        return sucursal;
    }

    private void updateEntityFromDTO(Sucursal sucursal, SucursalDTO dto) {
        sucursal.setNombre(dto.getNombre());
        sucursal.setDireccion(dto.getDireccion());
        sucursal.setCiudad(dto.getCiudad());
        sucursal.setProvincia(dto.getProvincia());
        sucursal.setTelefono(dto.getTelefono());
        sucursal.setEmail(dto.getEmail());
        sucursal.setGerente(dto.getGerente());
        if (dto.getEstado() != null) {
            sucursal.setEstado(dto.getEstado());
        }
    }
}
