import React from 'react';
import { Card } from 'react-bootstrap';

const Ventas = () => {
  return (
    <div>
      <div className="d-flex justify-content-between align-items-center mb-4">
        <h2><i className="fas fa-cash-register me-2"></i>Punto de Venta</h2>
      </div>

      <Card className="shadow-sm">
        <Card.Body className="text-center py-5">
          <i className="fas fa-tools fa-3x text-muted mb-3"></i>
          <h4 className="text-muted">Módulo en Desarrollo</h4>
          <p className="text-muted">
            El módulo de ventas está siendo implementado. Próximamente estará disponible con:
          </p>
          <ul className="list-unstyled text-muted">
            <li><i className="fas fa-check text-success me-2"></i>Punto de venta interactivo</li>
            <li><i className="fas fa-check text-success me-2"></i>Gestión de facturas</li>
            <li><i className="fas fa-check text-success me-2"></i>Reportes de ventas</li>
            <li><i className="fas fa-check text-success me-2"></i>Múltiples métodos de pago</li>
          </ul>
        </Card.Body>
      </Card>
    </div>
  );
};

export default Ventas;
