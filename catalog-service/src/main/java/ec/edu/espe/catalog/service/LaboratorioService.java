package ec.edu.espe.catalog.service;

import ec.edu.espe.catalog.dto.LaboratorioDTO;
import ec.edu.espe.catalog.entity.Laboratorio;
import ec.edu.espe.catalog.exception.ResourceNotFoundException;
import ec.edu.espe.catalog.exception.DuplicateResourceException;
import ec.edu.espe.catalog.repository.LaboratorioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class LaboratorioService {

    private final LaboratorioRepository laboratorioRepository;

    public List<LaboratorioDTO> findAll() {
        return laboratorioRepository.findByEstadoTrue()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public LaboratorioDTO findById(Long id) {
        Laboratorio laboratorio = laboratorioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Laboratorio no encontrado con ID: " + id));
        return convertToDTO(laboratorio);
    }

    public List<LaboratorioDTO> buscarPorNombre(String nombre) {
        return laboratorioRepository.findByNombreContainingIgnoreCaseAndEstadoTrue(nombre)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<LaboratorioDTO> buscarPorPais(String pais) {
        return laboratorioRepository.findByPaisIgnoreCaseAndEstadoTrue(pais)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public LaboratorioDTO save(LaboratorioDTO laboratorioDTO) {
        // Validar nombre único
        if (laboratorioRepository.findByNombreIgnoreCase(laboratorioDTO.getNombre()).isPresent()) {
            throw new DuplicateResourceException("Ya existe un laboratorio con el nombre: " + laboratorioDTO.getNombre());
        }

        Laboratorio laboratorio = convertToEntity(laboratorioDTO);
        Laboratorio savedLaboratorio = laboratorioRepository.save(laboratorio);
        return convertToDTO(savedLaboratorio);
    }

    public LaboratorioDTO update(Long id, LaboratorioDTO laboratorioDTO) {
        Laboratorio existingLaboratorio = laboratorioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Laboratorio no encontrado con ID: " + id));

        // Validar nombre único (excepto el actual)
        laboratorioRepository.findByNombreIgnoreCase(laboratorioDTO.getNombre())
                .ifPresent(lab -> {
                    if (!lab.getId().equals(id)) {
                        throw new DuplicateResourceException("Ya existe un laboratorio con el nombre: " + laboratorioDTO.getNombre());
                    }
                });

        updateEntityFromDTO(existingLaboratorio, laboratorioDTO);
        Laboratorio updatedLaboratorio = laboratorioRepository.save(existingLaboratorio);
        return convertToDTO(updatedLaboratorio);
    }

    public void delete(Long id) {
        Laboratorio laboratorio = laboratorioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Laboratorio no encontrado con ID: " + id));
        laboratorio.setEstado(false);
        laboratorioRepository.save(laboratorio);
    }

    private LaboratorioDTO convertToDTO(Laboratorio laboratorio) {
        LaboratorioDTO dto = new LaboratorioDTO();
        dto.setId(laboratorio.getId());
        dto.setNombre(laboratorio.getNombre());
        dto.setDireccion(laboratorio.getDireccion());
        dto.setTelefono(laboratorio.getTelefono());
        dto.setEmail(laboratorio.getEmail());
        dto.setPais(laboratorio.getPais());
        dto.setEstado(laboratorio.getEstado());
        dto.setFechaCreacion(laboratorio.getFechaCreacion());
        dto.setFechaActualizacion(laboratorio.getFechaActualizacion());
        return dto;
    }

    private Laboratorio convertToEntity(LaboratorioDTO dto) {
        Laboratorio laboratorio = new Laboratorio();
        updateEntityFromDTO(laboratorio, dto);
        return laboratorio;
    }

    private void updateEntityFromDTO(Laboratorio laboratorio, LaboratorioDTO dto) {
        laboratorio.setNombre(dto.getNombre());
        laboratorio.setDireccion(dto.getDireccion());
        laboratorio.setTelefono(dto.getTelefono());
        laboratorio.setEmail(dto.getEmail());
        laboratorio.setPais(dto.getPais());
        if (dto.getEstado() != null) {
            laboratorio.setEstado(dto.getEstado());
        }
    }
}
