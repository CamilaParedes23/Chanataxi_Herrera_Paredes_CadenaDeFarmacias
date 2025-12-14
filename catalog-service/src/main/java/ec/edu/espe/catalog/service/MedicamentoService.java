package ec.edu.espe.catalog.service;

import ec.edu.espe.catalog.dto.MedicamentoDTO;
import ec.edu.espe.catalog.entity.Medicamento;
import ec.edu.espe.catalog.entity.Categoria;
import ec.edu.espe.catalog.entity.Laboratorio;
import ec.edu.espe.catalog.exception.ResourceNotFoundException;
import ec.edu.espe.catalog.exception.DuplicateResourceException;
import ec.edu.espe.catalog.repository.MedicamentoRepository;
import ec.edu.espe.catalog.repository.CategoriaRepository;
import ec.edu.espe.catalog.repository.LaboratorioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class MedicamentoService {

    private final MedicamentoRepository medicamentoRepository;
    private final CategoriaRepository categoriaRepository;
    private final LaboratorioRepository laboratorioRepository;

    public List<MedicamentoDTO> findAll() {
        return medicamentoRepository.findByEstadoTrue()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public MedicamentoDTO findById(Long id) {
        Medicamento medicamento = medicamentoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Medicamento no encontrado con ID: " + id));
        return convertToDTO(medicamento);
    }

    public List<MedicamentoDTO> buscarPorNombre(String nombre) {
        return medicamentoRepository.findByNombreContainingIgnoreCaseAndEstadoTrue(nombre)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<MedicamentoDTO> buscarPorPrincipio(String principio) {
        return medicamentoRepository.findByPrincipoActivoContainingIgnoreCaseAndEstadoTrue(principio)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<MedicamentoDTO> buscarPorCategoria(Long categoriaId) {
        return medicamentoRepository.findByCategoriaIdAndEstadoTrue(categoriaId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<MedicamentoDTO> buscarPorLaboratorio(Long laboratorioId) {
        return medicamentoRepository.findByLaboratorioIdAndEstadoTrue(laboratorioId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<MedicamentoDTO> buscarPorRangoPrecio(BigDecimal precioMin, BigDecimal precioMax) {
        return medicamentoRepository.findByPrecioBetweenAndEstadoTrue(precioMin, precioMax)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<MedicamentoDTO> buscarGeneral(String termino) {
        return medicamentoRepository.buscarPorTermino(termino)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public MedicamentoDTO save(MedicamentoDTO medicamentoDTO) {
        // Validar código de barras único
        if (medicamentoDTO.getCodigoBarras() != null &&
            medicamentoRepository.findByCodigoBarras(medicamentoDTO.getCodigoBarras()).isPresent()) {
            throw new DuplicateResourceException("Ya existe un medicamento con el código de barras: " +
                                               medicamentoDTO.getCodigoBarras());
        }

        Medicamento medicamento = convertToEntity(medicamentoDTO);
        Medicamento savedMedicamento = medicamentoRepository.save(medicamento);
        return convertToDTO(savedMedicamento);
    }

    public MedicamentoDTO update(Long id, MedicamentoDTO medicamentoDTO) {
        Medicamento existingMedicamento = medicamentoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Medicamento no encontrado con ID: " + id));

        // Validar código de barras único (excepto el actual)
        if (medicamentoDTO.getCodigoBarras() != null) {
            medicamentoRepository.findByCodigoBarras(medicamentoDTO.getCodigoBarras())
                    .ifPresent(med -> {
                        if (!med.getId().equals(id)) {
                            throw new DuplicateResourceException("Ya existe un medicamento con el código de barras: " +
                                                               medicamentoDTO.getCodigoBarras());
                        }
                    });
        }

        updateEntityFromDTO(existingMedicamento, medicamentoDTO);
        Medicamento updatedMedicamento = medicamentoRepository.save(existingMedicamento);
        return convertToDTO(updatedMedicamento);
    }

    public void delete(Long id) {
        Medicamento medicamento = medicamentoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Medicamento no encontrado con ID: " + id));
        medicamento.setEstado(false);
        medicamentoRepository.save(medicamento);
    }

    private MedicamentoDTO convertToDTO(Medicamento medicamento) {
        MedicamentoDTO dto = new MedicamentoDTO();
        dto.setId(medicamento.getId());
        dto.setNombre(medicamento.getNombre());
        dto.setDescripcion(medicamento.getDescripcion());
        dto.setPrincipoActivo(medicamento.getPrincipoActivo());
        dto.setConcentracion(medicamento.getConcentracion());
        dto.setFormaFarmaceutica(medicamento.getFormaFarmaceutica());
        dto.setPrecio(medicamento.getPrecio());
        dto.setCodigoBarras(medicamento.getCodigoBarras());
        dto.setRequiereReceta(medicamento.getRequiereReceta());
        dto.setFechaVencimiento(medicamento.getFechaVencimiento());
        dto.setEstado(medicamento.getEstado());
        dto.setFechaCreacion(medicamento.getFechaCreacion());
        dto.setFechaActualizacion(medicamento.getFechaActualizacion());

        if (medicamento.getCategoria() != null) {
            dto.setCategoriaId(medicamento.getCategoria().getId());
            dto.setCategoriaNombre(medicamento.getCategoria().getNombre());
        }

        if (medicamento.getLaboratorio() != null) {
            dto.setLaboratorioId(medicamento.getLaboratorio().getId());
            dto.setLaboratorioNombre(medicamento.getLaboratorio().getNombre());
        }

        return dto;
    }

    private Medicamento convertToEntity(MedicamentoDTO dto) {
        Medicamento medicamento = new Medicamento();
        updateEntityFromDTO(medicamento, dto);
        return medicamento;
    }

    private void updateEntityFromDTO(Medicamento medicamento, MedicamentoDTO dto) {
        medicamento.setNombre(dto.getNombre());
        medicamento.setDescripcion(dto.getDescripcion());
        medicamento.setPrincipoActivo(dto.getPrincipoActivo());
        medicamento.setConcentracion(dto.getConcentracion());
        medicamento.setFormaFarmaceutica(dto.getFormaFarmaceutica());
        medicamento.setPrecio(dto.getPrecio());
        medicamento.setCodigoBarras(dto.getCodigoBarras());
        medicamento.setRequiereReceta(dto.getRequiereReceta());
        medicamento.setFechaVencimiento(dto.getFechaVencimiento());

        if (dto.getEstado() != null) {
            medicamento.setEstado(dto.getEstado());
        }

        if (dto.getCategoriaId() != null) {
            Categoria categoria = categoriaRepository.findById(dto.getCategoriaId())
                    .orElseThrow(() -> new ResourceNotFoundException("Categoría no encontrada con ID: " + dto.getCategoriaId()));
            medicamento.setCategoria(categoria);
        }

        if (dto.getLaboratorioId() != null) {
            Laboratorio laboratorio = laboratorioRepository.findById(dto.getLaboratorioId())
                    .orElseThrow(() -> new ResourceNotFoundException("Laboratorio no encontrado con ID: " + dto.getLaboratorioId()));
            medicamento.setLaboratorio(laboratorio);
        }
    }
}
