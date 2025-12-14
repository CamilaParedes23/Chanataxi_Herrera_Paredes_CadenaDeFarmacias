package ec.edu.espe.inventory.service;

import ec.edu.espe.inventory.dto.StockDTO;
import ec.edu.espe.inventory.dto.MovimientoInventarioDTO;
import ec.edu.espe.inventory.entity.Stock;
import ec.edu.espe.inventory.entity.Sucursal;
import ec.edu.espe.inventory.entity.MovimientoInventario;
import ec.edu.espe.inventory.exception.ResourceNotFoundException;
import ec.edu.espe.inventory.exception.DuplicateResourceException;
import ec.edu.espe.inventory.exception.InsufficientStockException;
import ec.edu.espe.inventory.repository.StockRepository;
import ec.edu.espe.inventory.repository.SucursalRepository;
import ec.edu.espe.inventory.repository.MovimientoInventarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class StockService {

    private final StockRepository stockRepository;
    private final SucursalRepository sucursalRepository;
    private final MovimientoInventarioRepository movimientoRepository;

    public List<StockDTO> findAll() {
        return stockRepository.findByEstadoTrue()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public StockDTO findById(Long id) {
        Stock stock = stockRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Stock no encontrado con ID: " + id));
        return convertToDTO(stock);
    }

    public List<StockDTO> findBySucursal(Long sucursalId) {
        return stockRepository.findBySucursalIdAndEstadoTrue(sucursalId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<StockDTO> findByMedicamento(Long medicamentoId) {
        return stockRepository.findByMedicamentoIdAndEstadoTrue(medicamentoId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public Optional<StockDTO> findByMedicamentoAndSucursal(Long medicamentoId, Long sucursalId) {
        return stockRepository.findBySucursalIdAndMedicamentoIdAndEstadoTrue(sucursalId, medicamentoId)
                .map(this::convertToDTO);
    }

    public List<StockDTO> getStocksBajos() {
        return stockRepository.findStocksBajos()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<StockDTO> getStocksBajosPorSucursal(Long sucursalId) {
        return stockRepository.findStocksBajosPorSucursal(sucursalId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<StockDTO> getStocksAltos() {
        return stockRepository.findStocksAltos()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<StockDTO> buscarPorNombreMedicamento(String nombre) {
        return stockRepository.findByMedicamentoNombreContaining(nombre)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public StockDTO save(StockDTO stockDTO) {
        // Validar que no exista el mismo medicamento en la misma sucursal
        Optional<Stock> existingStock = stockRepository.findBySucursalIdAndMedicamentoIdAndEstadoTrue(
                stockDTO.getSucursalId(), stockDTO.getMedicamentoId());

        if (existingStock.isPresent()) {
            throw new DuplicateResourceException("Ya existe stock para este medicamento en esta sucursal");
        }

        Stock stock = convertToEntity(stockDTO);
        Stock savedStock = stockRepository.save(stock);

        // Registrar movimiento inicial
        registrarMovimiento(savedStock, MovimientoInventario.TipoMovimiento.ENTRADA_AJUSTE,
                           savedStock.getCantidad(), 0, savedStock.getCantidad(),
                           "Stock inicial", "Sistema");

        return convertToDTO(savedStock);
    }

    public StockDTO update(Long id, StockDTO stockDTO) {
        Stock existingStock = stockRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Stock no encontrado con ID: " + id));

        updateEntityFromDTO(existingStock, stockDTO);
        Stock updatedStock = stockRepository.save(existingStock);
        return convertToDTO(updatedStock);
    }

    public StockDTO actualizarCantidad(Long stockId, Integer nuevaCantidad, String observacion, String usuario) {
        Stock stock = stockRepository.findById(stockId)
                .orElseThrow(() -> new ResourceNotFoundException("Stock no encontrado con ID: " + stockId));

        Integer cantidadAnterior = stock.getCantidad();
        stock.setCantidad(nuevaCantidad);

        Stock updatedStock = stockRepository.save(stock);

        // Determinar tipo de movimiento
        MovimientoInventario.TipoMovimiento tipoMovimiento;
        Integer cantidadMovimiento;

        if (nuevaCantidad > cantidadAnterior) {
            tipoMovimiento = MovimientoInventario.TipoMovimiento.ENTRADA_AJUSTE;
            cantidadMovimiento = nuevaCantidad - cantidadAnterior;
        } else {
            tipoMovimiento = MovimientoInventario.TipoMovimiento.SALIDA_AJUSTE;
            cantidadMovimiento = cantidadAnterior - nuevaCantidad;
        }

        registrarMovimiento(updatedStock, tipoMovimiento, cantidadMovimiento,
                           cantidadAnterior, nuevaCantidad, observacion, usuario);

        return convertToDTO(updatedStock);
    }

    public StockDTO reducirStock(Long stockId, Integer cantidad, String observacion, String usuario) {
        Stock stock = stockRepository.findById(stockId)
                .orElseThrow(() -> new ResourceNotFoundException("Stock no encontrado con ID: " + stockId));

        if (stock.getCantidad() < cantidad) {
            throw new InsufficientStockException(
                "Stock insuficiente. Disponible: " + stock.getCantidad() + ", Solicitado: " + cantidad);
        }

        Integer cantidadAnterior = stock.getCantidad();
        stock.setCantidad(cantidadAnterior - cantidad);

        Stock updatedStock = stockRepository.save(stock);

        registrarMovimiento(updatedStock, MovimientoInventario.TipoMovimiento.SALIDA_VENTA,
                           cantidad, cantidadAnterior, updatedStock.getCantidad(), observacion, usuario);

        return convertToDTO(updatedStock);
    }

    public StockDTO aumentarStock(Long stockId, Integer cantidad, String observacion, String usuario) {
        Stock stock = stockRepository.findById(stockId)
                .orElseThrow(() -> new ResourceNotFoundException("Stock no encontrado con ID: " + stockId));

        Integer cantidadAnterior = stock.getCantidad();
        stock.setCantidad(cantidadAnterior + cantidad);

        Stock updatedStock = stockRepository.save(stock);

        registrarMovimiento(updatedStock, MovimientoInventario.TipoMovimiento.ENTRADA_COMPRA,
                           cantidad, cantidadAnterior, updatedStock.getCantidad(), observacion, usuario);

        return convertToDTO(updatedStock);
    }

    public void delete(Long id) {
        Stock stock = stockRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Stock no encontrado con ID: " + id));
        stock.setEstado(false);
        stockRepository.save(stock);
    }

    private void registrarMovimiento(Stock stock, MovimientoInventario.TipoMovimiento tipo,
                                   Integer cantidad, Integer cantidadAnterior, Integer cantidadNueva,
                                   String observacion, String usuario) {
        MovimientoInventario movimiento = new MovimientoInventario();
        movimiento.setStock(stock);
        movimiento.setTipoMovimiento(tipo);
        movimiento.setCantidad(cantidad);
        movimiento.setCantidadAnterior(cantidadAnterior);
        movimiento.setCantidadNueva(cantidadNueva);
        movimiento.setObservacion(observacion);
        movimiento.setUsuario(usuario);

        movimientoRepository.save(movimiento);
    }

    private StockDTO convertToDTO(Stock stock) {
        StockDTO dto = new StockDTO();
        dto.setId(stock.getId());
        dto.setMedicamentoId(stock.getMedicamentoId());
        dto.setMedicamentoNombre(stock.getMedicamentoNombre());
        dto.setCantidad(stock.getCantidad());
        dto.setStockMinimo(stock.getStockMinimo());
        dto.setStockMaximo(stock.getStockMaximo());
        dto.setUbicacion(stock.getUbicacion());
        dto.setEstado(stock.getEstado());
        dto.setFechaCreacion(stock.getFechaCreacion());
        dto.setFechaActualizacion(stock.getFechaActualizacion());
        dto.setBajoStock(stock.esBajoStock());
        dto.setAltoStock(stock.esAltoStock());

        if (stock.getSucursal() != null) {
            dto.setSucursalId(stock.getSucursal().getId());
            dto.setSucursalNombre(stock.getSucursal().getNombre());
        }

        return dto;
    }

    private Stock convertToEntity(StockDTO dto) {
        Stock stock = new Stock();
        updateEntityFromDTO(stock, dto);
        return stock;
    }

    private void updateEntityFromDTO(Stock stock, StockDTO dto) {
        stock.setMedicamentoId(dto.getMedicamentoId());
        stock.setMedicamentoNombre(dto.getMedicamentoNombre());
        stock.setCantidad(dto.getCantidad());
        stock.setStockMinimo(dto.getStockMinimo());
        stock.setStockMaximo(dto.getStockMaximo());
        stock.setUbicacion(dto.getUbicacion());

        if (dto.getEstado() != null) {
            stock.setEstado(dto.getEstado());
        }

        if (dto.getSucursalId() != null) {
            Sucursal sucursal = sucursalRepository.findById(dto.getSucursalId())
                    .orElseThrow(() -> new ResourceNotFoundException("Sucursal no encontrada con ID: " + dto.getSucursalId()));
            stock.setSucursal(sucursal);
        }
    }
}
