package ec.edu.espe.catalog.repository;

import ec.edu.espe.catalog.entity.Laboratorio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LaboratorioRepository extends JpaRepository<Laboratorio, Long> {

    List<Laboratorio> findByEstadoTrue();

    Optional<Laboratorio> findByNombreIgnoreCase(String nombre);

    List<Laboratorio> findByNombreContainingIgnoreCaseAndEstadoTrue(String nombre);

    List<Laboratorio> findByPaisIgnoreCaseAndEstadoTrue(String pais);
}
