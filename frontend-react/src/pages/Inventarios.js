import React, { useState, useEffect } from 'react';
import { Button, Table, Card, Form, Row, Col, Badge } from 'react-bootstrap';
import { inventoryService } from '../services/api';
import toast from 'react-hot-toast';

const Inventarios = () => {
  const [sucursales, setSucursales] = useState([]);
  const [stocks, setStocks] = useState([]);
  const [selectedSucursal, setSelectedSucursal] = useState('');
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetchSucursales();
  }, []);

  useEffect(() => {
    if (selectedSucursal) {
      fetchStocksBySucursal(selectedSucursal);
    } else {
      fetchAllStocks();
    }
  }, [selectedSucursal]);

  const fetchSucursales = async () => {
    try {
      const response = await inventoryService.getSucursales();
      setSucursales(response.data);
    } catch (error) {
      console.error('Error fetching sucursales:', error);
      toast.error('Error al cargar sucursales');
    }
  };

  const fetchAllStocks = async () => {
    try {
      setLoading(true);
      const response = await inventoryService.getStocks();
      setStocks(response.data);
    } catch (error) {
      console.error('Error fetching stocks:', error);
      toast.error('Error al cargar inventario');
    } finally {
      setLoading(false);
    }
  };

  const fetchStocksBySucursal = async (sucursalId) => {
    try {
      setLoading(true);
      const response = await inventoryService.getStocksBySucursal(sucursalId);
      setStocks(response.data);
    } catch (error) {
      console.error('Error fetching stocks by sucursal:', error);
      toast.error('Error al cargar inventario de la sucursal');
    } finally {
      setLoading(false);
    }
  };

  const getStockBadge = (stock) => {
    if (stock.bajoStock) {
      return <Badge bg="danger">Bajo Stock</Badge>;
    } else if (stock.altoStock) {
      return <Badge bg="warning">Alto Stock</Badge>;
    } else {
      return <Badge bg="success">Normal</Badge>;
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
        <h2><i className="fas fa-boxes me-2"></i>Gestión de Inventarios</h2>
      </div>

      <Card className="shadow-sm mb-4">
        <Card.Body>
          <Row>
            <Col md={6}>
              <Form.Group>
                <Form.Label>Filtrar por Sucursal</Form.Label>
                <Form.Select
                  value={selectedSucursal}
                  onChange={(e) => setSelectedSucursal(e.target.value)}
                >
                  <option value="">Todas las sucursales</option>
                  {sucursales.map((sucursal) => (
                    <option key={sucursal.id} value={sucursal.id}>
                      {sucursal.nombre} - {sucursal.ciudad}
                    </option>
                  ))}
                </Form.Select>
              </Form.Group>
            </Col>
          </Row>
        </Card.Body>
      </Card>

      <Card className="shadow-sm">
        <Card.Header>
          <h5 className="mb-0">
            Inventario {selectedSucursal && `- ${sucursales.find(s => s.id == selectedSucursal)?.nombre}`}
          </h5>
        </Card.Header>
        <Card.Body>
          <Table responsive striped hover>
            <thead>
              <tr>
                <th>Medicamento</th>
                <th>Sucursal</th>
                <th>Stock Actual</th>
                <th>Stock Mínimo</th>
                <th>Stock Máximo</th>
                <th>Ubicación</th>
                <th>Estado</th>
              </tr>
            </thead>
            <tbody>
              {stocks.map((stock) => (
                <tr key={stock.id}>
                  <td>{stock.medicamentoNombre}</td>
                  <td>{stock.sucursalNombre}</td>
                  <td>
                    <strong className={stock.bajoStock ? 'text-danger' : 'text-success'}>
                      {stock.cantidad}
                    </strong>
                  </td>
                  <td>{stock.stockMinimo}</td>
                  <td>{stock.stockMaximo}</td>
                  <td>{stock.ubicacion || '-'}</td>
                  <td>{getStockBadge(stock)}</td>
                </tr>
              ))}
            </tbody>
          </Table>
          {stocks.length === 0 && (
            <p className="text-center text-muted mt-3">
              No se encontraron registros de inventario
            </p>
          )}
        </Card.Body>
      </Card>
    </div>
  );
};

export default Inventarios;
