import React, { useState, useEffect } from 'react';
import { Row, Col, Card, Table } from 'react-bootstrap';
import { catalogService, inventoryService, salesService } from '../services/api';
import toast from 'react-hot-toast';

const Dashboard = () => {
  const [stats, setStats] = useState({
    totalMedicamentos: 0,
    totalSucursales: 0,
    stocksBajos: 0,
    ventasHoy: 0
  });
  const [stocksBajos, setStocksBajos] = useState([]);
  const [ultimosMovimientos, setUltimosMovimientos] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetchDashboardData();
  }, []);

  const fetchDashboardData = async () => {
    try {
      setLoading(true);

      // Cargar estadísticas
      const [medicamentos, sucursales, stocksBajosRes, movimientos] = await Promise.all([
        catalogService.getMedicamentos(),
        inventoryService.getSucursales(),
        inventoryService.getStocksBajos(),
        inventoryService.getUltimosMovimientos()
      ]);

      setStats({
        totalMedicamentos: medicamentos.data.length,
        totalSucursales: sucursales.data.length,
        stocksBajos: stocksBajosRes.data.length,
        ventasHoy: 0 // TODO: implementar cuando se tenga sales-service completo
      });

      setStocksBajos(stocksBajosRes.data.slice(0, 5)); // Solo los primeros 5
      setUltimosMovimientos(movimientos.data);

    } catch (error) {
      console.error('Error loading dashboard:', error);
      toast.error('Error al cargar el dashboard');
    } finally {
      setLoading(false);
    }
  };

  if (loading) {
    return (
      <div className="d-flex justify-content-center mt-5">
        <div className="spinner-border text-primary" role="status">
          <span className="visually-hidden">Cargando...</span>
        </div>
      </div>
    );
  }

  return (
    <div>
      <div className="d-flex justify-content-between align-items-center mb-4">
        <h2><i className="fas fa-tachometer-alt me-2"></i>Dashboard</h2>
      </div>

      {/* Tarjetas de estadísticas */}
      <Row className="mb-4">
        <Col md={3}>
          <Card className="text-center shadow-sm">
            <Card.Body>
              <div className="text-primary mb-2">
                <i className="fas fa-pills fa-2x"></i>
              </div>
              <h4 className="text-primary">{stats.totalMedicamentos}</h4>
              <p className="text-muted mb-0">Total Medicamentos</p>
            </Card.Body>
          </Card>
        </Col>
        <Col md={3}>
          <Card className="text-center shadow-sm">
            <Card.Body>
              <div className="text-info mb-2">
                <i className="fas fa-store fa-2x"></i>
              </div>
              <h4 className="text-info">{stats.totalSucursales}</h4>
              <p className="text-muted mb-0">Total Sucursales</p>
            </Card.Body>
          </Card>
        </Col>
        <Col md={3}>
          <Card className="text-center shadow-sm">
            <Card.Body>
              <div className="text-warning mb-2">
                <i className="fas fa-exclamation-triangle fa-2x"></i>
              </div>
              <h4 className="text-warning">{stats.stocksBajos}</h4>
              <p className="text-muted mb-0">Alertas de Stock</p>
            </Card.Body>
          </Card>
        </Col>
        <Col md={3}>
          <Card className="text-center shadow-sm">
            <Card.Body>
              <div className="text-success mb-2">
                <i className="fas fa-cash-register fa-2x"></i>
              </div>
              <h4 className="text-success">{stats.ventasHoy}</h4>
              <p className="text-muted mb-0">Ventas Hoy</p>
            </Card.Body>
          </Card>
        </Col>
      </Row>

      <Row>
        {/* Alertas de Stock Bajo */}
        <Col md={6}>
          <Card className="shadow-sm">
            <Card.Header>
              <h5 className="mb-0">
                <i className="fas fa-exclamation-triangle text-warning me-2"></i>
                Alertas de Stock Bajo
              </h5>
            </Card.Header>
            <Card.Body>
              {stocksBajos.length > 0 ? (
                <Table size="sm" className="mb-0">
                  <thead>
                    <tr>
                      <th>Medicamento</th>
                      <th>Sucursal</th>
                      <th>Stock</th>
                      <th>Mínimo</th>
                    </tr>
                  </thead>
                  <tbody>
                    {stocksBajos.map((stock) => (
                      <tr key={stock.id}>
                        <td>{stock.medicamentoNombre}</td>
                        <td>{stock.sucursalNombre}</td>
                        <td>
                          <span className="badge bg-warning">
                            {stock.cantidad}
                          </span>
                        </td>
                        <td>{stock.stockMinimo}</td>
                      </tr>
                    ))}
                  </tbody>
                </Table>
              ) : (
                <p className="text-muted text-center mb-0">
                  No hay alertas de stock bajo
                </p>
              )}
            </Card.Body>
          </Card>
        </Col>

        {/* Últimos Movimientos */}
        <Col md={6}>
          <Card className="shadow-sm">
            <Card.Header>
              <h5 className="mb-0">
                <i className="fas fa-history text-info me-2"></i>
                Últimos Movimientos
              </h5>
            </Card.Header>
            <Card.Body>
              {ultimosMovimientos.length > 0 ? (
                <Table size="sm" className="mb-0">
                  <thead>
                    <tr>
                      <th>Tipo</th>
                      <th>Medicamento</th>
                      <th>Cantidad</th>
                      <th>Fecha</th>
                    </tr>
                  </thead>
                  <tbody>
                    {ultimosMovimientos.slice(0, 5).map((movimiento) => (
                      <tr key={movimiento.id}>
                        <td>
                          <span className={`badge ${
                            movimiento.tipoMovimiento.includes('ENTRADA') 
                              ? 'bg-success' 
                              : 'bg-danger'
                          }`}>
                            {movimiento.tipoMovimiento}
                          </span>
                        </td>
                        <td>{movimiento.medicamentoNombre}</td>
                        <td>{movimiento.cantidad}</td>
                        <td>
                          {new Date(movimiento.fechaMovimiento).toLocaleDateString()}
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </Table>
              ) : (
                <p className="text-muted text-center mb-0">
                  No hay movimientos recientes
                </p>
              )}
            </Card.Body>
          </Card>
        </Col>
      </Row>
    </div>
  );
};

export default Dashboard;
