import React from 'react';
import { Navbar as BNavbar, Nav, Container } from 'react-bootstrap';
import { Link } from 'react-router-dom';

const Navbar = () => {
  return (
    <BNavbar bg="primary" variant="dark" expand="lg" className="shadow-sm">
      <Container>
        <BNavbar.Brand as={Link} to="/">
          <i className="fas fa-pills me-2"></i>
          Pharmacy System
        </BNavbar.Brand>
        <BNavbar.Toggle aria-controls="basic-navbar-nav" />
        <BNavbar.Collapse id="basic-navbar-nav">
          <Nav className="me-auto">
            <Nav.Link as={Link} to="/">
              <i className="fas fa-home me-1"></i>
              Dashboard
            </Nav.Link>
            <Nav.Link as={Link} to="/medicamentos">
              <i className="fas fa-pills me-1"></i>
              Medicamentos
            </Nav.Link>
            <Nav.Link as={Link} to="/inventarios">
              <i className="fas fa-boxes me-1"></i>
              Inventarios
            </Nav.Link>
            <Nav.Link as={Link} to="/ventas">
              <i className="fas fa-cash-register me-1"></i>
              Ventas
            </Nav.Link>
            <Nav.Link as={Link} to="/clientes">
              <i className="fas fa-users me-1"></i>
              Clientes
            </Nav.Link>
          </Nav>
        </BNavbar.Collapse>
      </Container>
    </BNavbar>
  );
};

export default Navbar;
