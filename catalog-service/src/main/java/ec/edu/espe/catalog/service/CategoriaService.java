package ec.edu.espe.catalog.service;

import ec.edu.espe.catalog.dto.CategoriaDTO;
import ec.edu.espe.catalog.entity.Categoria;
import ec.edu.espe.catalog.exception.ResourceNotFoundException;
import ec.edu.espe.catalog.exception.DuplicateResourceException;
import ec.edu.espe.catalog.repository.CategoriaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;

    public List<CategoriaDTO> findAll() {
        return categoriaRepository.findByEstadoTrue()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public CategoriaDTO findById(Long id) {
        Categoria categoria = categoriaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categoría no encontrada con ID: " + id));
        return convertToDTO(categoria);
    }

    public List<CategoriaDTO> buscarPorNombre(String nombre) {
        return categoriaRepository.findByNombreContainingIgnoreCaseAndEstadoTrue(nombre)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public CategoriaDTO save(CategoriaDTO categoriaDTO) {
        // Validar nombre único
        if (categoriaRepository.findByNombreIgnoreCase(categoriaDTO.getNombre()).isPresent()) {
            throw new DuplicateResourceException("Ya existe una categoría con el nombre: " + categoriaDTO.getNombre());
        }

        Categoria categoria = convertToEntity(categoriaDTO);
        Categoria savedCategoria = categoriaRepository.save(categoria);
        return convertToDTO(savedCategoria);
    }

    public CategoriaDTO update(Long id, CategoriaDTO categoriaDTO) {
        Categoria existingCategoria = categoriaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categoría no encontrada con ID: " + id));

        // Validar nombre único (excepto la actual)
        categoriaRepository.findByNombreIgnoreCase(categoriaDTO.getNombre())
                .ifPresent(cat -> {
                    if (!cat.getId().equals(id)) {
                        throw new DuplicateResourceException("Ya existe una categoría con el nombre: " + categoriaDTO.getNombre());
                    }
                });

        updateEntityFromDTO(existingCategoria, categoriaDTO);
        Categoria updatedCategoria = categoriaRepository.save(existingCategoria);
        return convertToDTO(updatedCategoria);
    }

    public void delete(Long id) {
        Categoria categoria = categoriaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categoría no encontrada con ID: " + id));
        categoria.setEstado(false);
        categoriaRepository.save(categoria);
    }

    private CategoriaDTO convertToDTO(Categoria categoria) {
        CategoriaDTO dto = new CategoriaDTO();
        dto.setId(categoria.getId());
        dto.setNombre(categoria.getNombre());
        dto.setDescripcion(categoria.getDescripcion());
        dto.setEstado(categoria.getEstado());
        dto.setFechaCreacion(categoria.getFechaCreacion());
        dto.setFechaActualizacion(categoria.getFechaActualizacion());
        return dto;
    }

    private Categoria convertToEntity(CategoriaDTO dto) {
        Categoria categoria = new Categoria();
        updateEntityFromDTO(categoria, dto);
        return categoria;
    }

    private void updateEntityFromDTO(Categoria categoria, CategoriaDTO dto) {
        categoria.setNombre(dto.getNombre());
        categoria.setDescripcion(dto.getDescripcion());
        if (dto.getEstado() != null) {
            categoria.setEstado(dto.getEstado());
        }
    }
}
