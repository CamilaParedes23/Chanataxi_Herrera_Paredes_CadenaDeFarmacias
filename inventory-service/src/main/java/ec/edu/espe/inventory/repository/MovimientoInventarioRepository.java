package ec.edu.espe.inventory.repository;

import ec.edu.espe.inventory.entity.MovimientoInventario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface MovimientoInventarioRepository extends JpaRepository<MovimientoInventario, Long> {

    List<MovimientoInventario> findByStockId(Long stockId);

    List<MovimientoInventario> findByStockSucursalId(Long sucursalId);

    List<MovimientoInventario> findByTipoMovimiento(MovimientoInventario.TipoMovimiento tipoMovimiento);

    @Query("SELECT m FROM MovimientoInventario m WHERE m.fechaMovimiento BETWEEN :fechaInicio AND :fechaFin")
    List<MovimientoInventario> findByFechaMovimientoBetween(@Param("fechaInicio") LocalDateTime fechaInicio,
                                                           @Param("fechaFin") LocalDateTime fechaFin);

    @Query("SELECT m FROM MovimientoInventario m WHERE m.stock.id = :stockId AND m.fechaMovimiento BETWEEN :fechaInicio AND :fechaFin")
    List<MovimientoInventario> findByStockIdAndFechaBetween(@Param("stockId") Long stockId,
                                                           @Param("fechaInicio") LocalDateTime fechaInicio,
                                                           @Param("fechaFin") LocalDateTime fechaFin);

    @Query("SELECT m FROM MovimientoInventario m WHERE m.stock.sucursal.id = :sucursalId AND m.fechaMovimiento BETWEEN :fechaInicio AND :fechaFin")
    List<MovimientoInventario> findBySucursalIdAndFechaBetween(@Param("sucursalId") Long sucursalId,
                                                              @Param("fechaInicio") LocalDateTime fechaInicio,
                                                              @Param("fechaFin") LocalDateTime fechaFin);

    List<MovimientoInventario> findTop10ByOrderByFechaMovimientoDesc();
}
