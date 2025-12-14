package ec.edu.espe.catalog.repository;

import ec.edu.espe.catalog.entity.Medicamento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface MedicamentoRepository extends JpaRepository<Medicamento, Long> {

    List<Medicamento> findByEstadoTrue();

    List<Medicamento> findByNombreContainingIgnoreCaseAndEstadoTrue(String nombre);

    List<Medicamento> findByPrincipoActivoContainingIgnoreCaseAndEstadoTrue(String principioActivo);

    List<Medicamento> findByCategoriaIdAndEstadoTrue(Long categoriaId);

    List<Medicamento> findByLaboratorioIdAndEstadoTrue(Long laboratorioId);

    Optional<Medicamento> findByCodigoBarras(String codigoBarras);

    List<Medicamento> findByRequiereRecetaAndEstadoTrue(Boolean requiereReceta);

    @Query("SELECT m FROM Medicamento m WHERE m.precio BETWEEN :precioMin AND :precioMax AND m.estado = true")
    List<Medicamento> findByPrecioBetweenAndEstadoTrue(@Param("precioMin") BigDecimal precioMin,
                                                       @Param("precioMax") BigDecimal precioMax);

    @Query("SELECT m FROM Medicamento m WHERE " +
           "(LOWER(m.nombre) LIKE LOWER(CONCAT('%', :termino, '%')) OR " +
           "LOWER(m.principioActivo) LIKE LOWER(CONCAT('%', :termino, '%'))) AND " +
           "m.estado = true")
    List<Medicamento> buscarPorTermino(@Param("termino") String termino);
}
