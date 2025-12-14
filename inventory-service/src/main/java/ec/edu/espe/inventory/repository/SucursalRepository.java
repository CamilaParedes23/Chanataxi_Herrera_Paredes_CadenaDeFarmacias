package ec.edu.espe.inventory.repository;

import ec.edu.espe.inventory.entity.Sucursal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SucursalRepository extends JpaRepository<Sucursal, Long> {

    List<Sucursal> findByEstadoTrue();

    List<Sucursal> findByNombreContainingIgnoreCaseAndEstadoTrue(String nombre);

    List<Sucursal> findByCiudadIgnoreCaseAndEstadoTrue(String ciudad);

    List<Sucursal> findByProvinciaIgnoreCaseAndEstadoTrue(String provincia);

    Optional<Sucursal> findByNombreIgnoreCase(String nombre);
}
