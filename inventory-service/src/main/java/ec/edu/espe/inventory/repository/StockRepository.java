package ec.edu.espe.inventory.repository;

import ec.edu.espe.inventory.entity.Stock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StockRepository extends JpaRepository<Stock, Long> {

    List<Stock> findByEstadoTrue();

    List<Stock> findBySucursalIdAndEstadoTrue(Long sucursalId);

    Optional<Stock> findBySucursalIdAndMedicamentoIdAndEstadoTrue(Long sucursalId, Long medicamentoId);

    List<Stock> findByMedicamentoIdAndEstadoTrue(Long medicamentoId);

    @Query("SELECT s FROM Stock s WHERE s.cantidad <= s.stockMinimo AND s.estado = true")
    List<Stock> findStocksBajos();

    @Query("SELECT s FROM Stock s WHERE s.sucursal.id = :sucursalId AND s.cantidad <= s.stockMinimo AND s.estado = true")
    List<Stock> findStocksBajosPorSucursal(@Param("sucursalId") Long sucursalId);

    @Query("SELECT s FROM Stock s WHERE s.cantidad >= s.stockMaximo AND s.estado = true")
    List<Stock> findStocksAltos();

    @Query("SELECT s FROM Stock s WHERE s.medicamentoNombre LIKE %:nombre% AND s.estado = true")
    List<Stock> findByMedicamentoNombreContaining(@Param("nombre") String nombre);

    @Query("SELECT COUNT(s) FROM Stock s WHERE s.sucursal.id = :sucursalId AND s.estado = true")
    Long contarStocksPorSucursal(@Param("sucursalId") Long sucursalId);
}
