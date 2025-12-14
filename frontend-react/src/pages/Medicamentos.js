import React, { useState, useEffect } from 'react';
import { Button, Table, Card, Form, Row, Col, Modal } from 'react-bootstrap';
import { catalogService } from '../services/api';
import toast from 'react-hot-toast';

const Medicamentos = () => {
  const [medicamentos, setMedicamentos] = useState([]);
  const [categorias, setCategorias] = useState([]);
  const [laboratorios, setLaboratorios] = useState([]);
  const [loading, setLoading] = useState(true);
  const [showModal, setShowModal] = useState(false);
  const [editingMedicamento, setEditingMedicamento] = useState(null);
  const [searchTerm, setSearchTerm] = useState('');

  const [formData, setFormData] = useState({
    nombre: '',
    descripcion: '',
    principioActivo: '',
    concentracion: '',
    formaFarmaceutica: '',
    precio: '',
    codigoBarras: '',
    requiereReceta: false,
    fechaVencimiento: '',
    categoriaId: '',
    laboratorioId: ''
  });

  useEffect(() => {
    fetchData();
  }, []);

  const fetchData = async () => {
    try {
      setLoading(true);
      const [medicamentosRes, categoriasRes, laboratoriosRes] = await Promise.all([
        catalogService.getMedicamentos(),
        catalogService.getCategorias(),
        catalogService.getLaboratorios()
      ]);

      setMedicamentos(medicamentosRes.data);
      setCategorias(categoriasRes.data);
      setLaboratorios(laboratoriosRes.data);
    } catch (error) {
      console.error('Error fetching data:', error);
      toast.error('Error al cargar los datos');
    } finally {
      setLoading(false);
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      if (editingMedicamento) {
        await catalogService.updateMedicamento(editingMedicamento.id, formData);
        toast.success('Medicamento actualizado correctamente');
      } else {
        await catalogService.createMedicamento(formData);
        toast.success('Medicamento creado correctamente');
      }

      handleCloseModal();
      fetchData();
    } catch (error) {
      console.error('Error saving medicamento:', error);
      toast.error(error.message || 'Error al guardar el medicamento');
    }
  };

  const handleEdit = (medicamento) => {
    setEditingMedicamento(medicamento);
    setFormData({
      nombre: medicamento.nombre,
      descripcion: medicamento.descripcion || '',
      principioActivo: medicamento.principioActivo,
      concentracion: medicamento.concentracion,
      formaFarmaceutica: medicamento.formaFarmaceutica,
      precio: medicamento.precio,
      codigoBarras: medicamento.codigoBarras || '',
      requiereReceta: medicamento.requiereReceta,
      fechaVencimiento: medicamento.fechaVencimiento || '',
      categoriaId: medicamento.categoriaId || '',
      laboratorioId: medicamento.laboratorioId || ''
    });
    setShowModal(true);
  };

  const handleDelete = async (id) => {
    if (window.confirm('¿Está seguro de eliminar este medicamento?')) {
      try {
        await catalogService.deleteMedicamento(id);
        toast.success('Medicamento eliminado correctamente');
        fetchData();
      } catch (error) {
        console.error('Error deleting medicamento:', error);
        toast.error('Error al eliminar el medicamento');
      }
    }
  };

  const handleCloseModal = () => {
    setShowModal(false);
    setEditingMedicamento(null);
    setFormData({
      nombre: '',
      descripcion: '',
      principioActivo: '',
      concentracion: '',
      formaFarmaceutica: '',
      precio: '',
      codigoBarras: '',
      requiereReceta: false,
      fechaVencimiento: '',
      categoriaId: '',
      laboratorioId: ''
    });
  };

  const filteredMedicamentos = medicamentos.filter(medicamento =>
    medicamento.nombre.toLowerCase().includes(searchTerm.toLowerCase()) ||
    medicamento.principioActivo.toLowerCase().includes(searchTerm.toLowerCase())
  );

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
        <h2><i className="fas fa-pills me-2"></i>Gestión de Medicamentos</h2>
        <Button variant="primary" onClick={() => setShowModal(true)}>
          <i className="fas fa-plus me-2"></i>Nuevo Medicamento
        </Button>
      </div>

      <Card className="shadow-sm mb-4">
        <Card.Body>
          <Row>
            <Col md={6}>
              <Form.Group>
                <Form.Label>Buscar Medicamentos</Form.Label>
                <Form.Control
                  type="text"
                  placeholder="Buscar por nombre o principio activo..."
                  value={searchTerm}
                  onChange={(e) => setSearchTerm(e.target.value)}
                />
              </Form.Group>
            </Col>
          </Row>
        </Card.Body>
      </Card>

      <Card className="shadow-sm">
        <Card.Body>
          <Table responsive striped hover>
            <thead>
              <tr>
                <th>Nombre</th>
                <th>Principio Activo</th>
                <th>Concentración</th>
                <th>Precio</th>
                <th>Categoría</th>
                <th>Laboratorio</th>
                <th>Receta</th>
                <th>Acciones</th>
              </tr>
            </thead>
            <tbody>
              {filteredMedicamentos.map((medicamento) => (
                <tr key={medicamento.id}>
                  <td>{medicamento.nombre}</td>
                  <td>{medicamento.principioActivo}</td>
                  <td>{medicamento.concentracion}</td>
                  <td>${medicamento.precio}</td>
                  <td>{medicamento.categoriaNombre}</td>
                  <td>{medicamento.laboratorioNombre}</td>
                  <td>
                    <span className={`badge ${medicamento.requiereReceta ? 'bg-warning' : 'bg-success'}`}>
                      {medicamento.requiereReceta ? 'Sí' : 'No'}
                    </span>
                  </td>
                  <td>
                    <Button
                      variant="outline-primary"
                      size="sm"
                      className="me-2"
                      onClick={() => handleEdit(medicamento)}
                    >
                      <i className="fas fa-edit"></i>
                    </Button>
                    <Button
                      variant="outline-danger"
                      size="sm"
                      onClick={() => handleDelete(medicamento.id)}
                    >
                      <i className="fas fa-trash"></i>
                    </Button>
                  </td>
                </tr>
              ))}
            </tbody>
          </Table>
        </Card.Body>
      </Card>

      {/* Modal para crear/editar medicamento */}
      <Modal show={showModal} onHide={handleCloseModal} size="lg">
        <Modal.Header closeButton>
          <Modal.Title>
            {editingMedicamento ? 'Editar Medicamento' : 'Nuevo Medicamento'}
          </Modal.Title>
        </Modal.Header>
        <Form onSubmit={handleSubmit}>
          <Modal.Body>
            <Row>
              <Col md={6}>
                <Form.Group className="mb-3">
                  <Form.Label>Nombre *</Form.Label>
                  <Form.Control
                    type="text"
                    required
                    value={formData.nombre}
                    onChange={(e) => setFormData({...formData, nombre: e.target.value})}
                  />
                </Form.Group>
              </Col>
              <Col md={6}>
                <Form.Group className="mb-3">
                  <Form.Label>Principio Activo *</Form.Label>
                  <Form.Control
                    type="text"
                    required
                    value={formData.principioActivo}
                    onChange={(e) => setFormData({...formData, principioActivo: e.target.value})}
                  />
                </Form.Group>
              </Col>
            </Row>
            <Row>
              <Col md={6}>
                <Form.Group className="mb-3">
                  <Form.Label>Concentración *</Form.Label>
                  <Form.Control
                    type="text"
                    required
                    value={formData.concentracion}
                    onChange={(e) => setFormData({...formData, concentracion: e.target.value})}
                  />
                </Form.Group>
              </Col>
              <Col md={6}>
                <Form.Group className="mb-3">
                  <Form.Label>Forma Farmacéutica *</Form.Label>
                  <Form.Control
                    type="text"
                    required
                    value={formData.formaFarmaceutica}
                    onChange={(e) => setFormData({...formData, formaFarmaceutica: e.target.value})}
                  />
                </Form.Group>
              </Col>
            </Row>
            <Row>
              <Col md={6}>
                <Form.Group className="mb-3">
                  <Form.Label>Precio *</Form.Label>
                  <Form.Control
                    type="number"
                    step="0.01"
                    required
                    value={formData.precio}
                    onChange={(e) => setFormData({...formData, precio: e.target.value})}
                  />
                </Form.Group>
              </Col>
              <Col md={6}>
                <Form.Group className="mb-3">
                  <Form.Label>Código de Barras</Form.Label>
                  <Form.Control
                    type="text"
                    value={formData.codigoBarras}
                    onChange={(e) => setFormData({...formData, codigoBarras: e.target.value})}
                  />
                </Form.Group>
              </Col>
            </Row>
            <Row>
              <Col md={6}>
                <Form.Group className="mb-3">
                  <Form.Label>Categoría</Form.Label>
                  <Form.Select
                    value={formData.categoriaId}
                    onChange={(e) => setFormData({...formData, categoriaId: e.target.value})}
                  >
                    <option value="">Seleccionar categoría</option>
                    {categorias.map((categoria) => (
                      <option key={categoria.id} value={categoria.id}>
                        {categoria.nombre}
                      </option>
                    ))}
                  </Form.Select>
                </Form.Group>
              </Col>
              <Col md={6}>
                <Form.Group className="mb-3">
                  <Form.Label>Laboratorio</Form.Label>
                  <Form.Select
                    value={formData.laboratorioId}
                    onChange={(e) => setFormData({...formData, laboratorioId: e.target.value})}
                  >
                    <option value="">Seleccionar laboratorio</option>
                    {laboratorios.map((laboratorio) => (
                      <option key={laboratorio.id} value={laboratorio.id}>
                        {laboratorio.nombre}
                      </option>
                    ))}
                  </Form.Select>
                </Form.Group>
              </Col>
            </Row>
            <Row>
              <Col md={6}>
                <Form.Group className="mb-3">
                  <Form.Check
                    type="checkbox"
                    label="Requiere Receta Médica"
                    checked={formData.requiereReceta}
                    onChange={(e) => setFormData({...formData, requiereReceta: e.target.checked})}
                  />
                </Form.Group>
              </Col>
              <Col md={6}>
                <Form.Group className="mb-3">
                  <Form.Label>Fecha de Vencimiento</Form.Label>
                  <Form.Control
                    type="date"
                    value={formData.fechaVencimiento}
                    onChange={(e) => setFormData({...formData, fechaVencimiento: e.target.value})}
                  />
                </Form.Group>
              </Col>
            </Row>
            <Form.Group className="mb-3">
              <Form.Label>Descripción</Form.Label>
              <Form.Control
                as="textarea"
                rows={3}
                value={formData.descripcion}
                onChange={(e) => setFormData({...formData, descripcion: e.target.value})}
              />
            </Form.Group>
          </Modal.Body>
          <Modal.Footer>
            <Button variant="secondary" onClick={handleCloseModal}>
              Cancelar
            </Button>
            <Button variant="primary" type="submit">
              {editingMedicamento ? 'Actualizar' : 'Crear'}
            </Button>
          </Modal.Footer>
        </Form>
      </Modal>
    </div>
  );
};

export default Medicamentos;
