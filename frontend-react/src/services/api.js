import axios from 'axios';

const BASE_URLS = {
  catalog: 'http://localhost:8081/catalog-service/api',
  inventory: 'http://localhost:8082/inventory-service/api',
  sales: 'http://localhost:8083/sales-service/api',
  customer: 'http://localhost:8084/customer-service/api'
};

// Crear instancias de axios para cada microservicio
const catalogAPI = axios.create({ baseURL: BASE_URLS.catalog });
const inventoryAPI = axios.create({ baseURL: BASE_URLS.inventory });
const salesAPI = axios.create({ baseURL: BASE_URLS.sales });
const customerAPI = axios.create({ baseURL: BASE_URLS.customer });

// Interceptores para manejo de errores
const errorHandler = (error) => {
  if (error.response) {
    console.error('Error Response:', error.response.data);
    throw error.response.data;
  } else if (error.request) {
    console.error('Error Request:', error.request);
    throw { message: 'No se pudo conectar con el servidor' };
  } else {
    console.error('Error:', error.message);
    throw { message: error.message };
  }
};

[catalogAPI, inventoryAPI, salesAPI, customerAPI].forEach(api => {
  api.interceptors.response.use(
    (response) => response,
    errorHandler
  );
});

// Servicios para Catalog Service
export const catalogService = {
  // Medicamentos
  getMedicamentos: () => catalogAPI.get('/medicamentos'),
  getMedicamento: (id) => catalogAPI.get(`/medicamentos/${id}`),
  createMedicamento: (data) => catalogAPI.post('/medicamentos', data),
  updateMedicamento: (id, data) => catalogAPI.put(`/medicamentos/${id}`, data),
  deleteMedicamento: (id) => catalogAPI.delete(`/medicamentos/${id}`),
  buscarMedicamentos: (params) => catalogAPI.get('/medicamentos/buscar', { params }),

  // Categorías
  getCategorias: () => catalogAPI.get('/categorias'),
  getCategoria: (id) => catalogAPI.get(`/categorias/${id}`),
  createCategoria: (data) => catalogAPI.post('/categorias', data),
  updateCategoria: (id, data) => catalogAPI.put(`/categorias/${id}`, data),
  deleteCategoria: (id) => catalogAPI.delete(`/categorias/${id}`),

  // Laboratorios
  getLaboratorios: () => catalogAPI.get('/laboratorios'),
  getLaboratorio: (id) => catalogAPI.get(`/laboratorios/${id}`),
  createLaboratorio: (data) => catalogAPI.post('/laboratorios', data),
  updateLaboratorio: (id, data) => catalogAPI.put(`/laboratorios/${id}`, data),
  deleteLaboratorio: (id) => catalogAPI.delete(`/laboratorios/${id}`)
};

// Servicios para Inventory Service
export const inventoryService = {
  // Sucursales
  getSucursales: () => inventoryAPI.get('/sucursales'),
  getSucursal: (id) => inventoryAPI.get(`/sucursales/${id}`),
  createSucursal: (data) => inventoryAPI.post('/sucursales', data),
  updateSucursal: (id, data) => inventoryAPI.put(`/sucursales/${id}`, data),
  deleteSucursal: (id) => inventoryAPI.delete(`/sucursales/${id}`),

  // Stocks
  getStocks: () => inventoryAPI.get('/stocks'),
  getStock: (id) => inventoryAPI.get(`/stocks/${id}`),
  getStocksBySucursal: (sucursalId) => inventoryAPI.get(`/stocks/sucursal/${sucursalId}`),
  getStocksBajos: () => inventoryAPI.get('/stocks/alertas/bajos'),
  createStock: (data) => inventoryAPI.post('/stocks', data),
  updateStock: (id, data) => inventoryAPI.put(`/stocks/${id}`, data),
  actualizarCantidad: (id, cantidad, observacion, usuario) =>
    inventoryAPI.put(`/stocks/${id}/cantidad`, null, {
      params: { cantidad, observacion, usuario }
    }),

  // Movimientos
  getMovimientos: () => inventoryAPI.get('/movimientos'),
  getMovimientosBySucursal: (sucursalId) => inventoryAPI.get(`/movimientos/sucursal/${sucursalId}`),
  getUltimosMovimientos: () => inventoryAPI.get('/movimientos/ultimos')
};

// Servicios para Sales Service
export const salesService = {
  getVentas: () => salesAPI.get('/ventas'),
  getVenta: (id) => salesAPI.get(`/ventas/${id}`),
  createVenta: (data) => salesAPI.post('/ventas', data),
  getReporteVentas: (params) => salesAPI.get('/ventas/reporte', { params })
};

// Servicios para Customer Service
export const customerService = {
  getClientes: () => customerAPI.get('/clientes'),
  getCliente: (id) => customerAPI.get(`/clientes/${id}`),
  createCliente: (data) => customerAPI.post('/clientes', data),
  updateCliente: (id, data) => customerAPI.put(`/clientes/${id}`, data),
  deleteCliente: (id) => customerAPI.delete(`/clientes/${id}`),

  getPrescripciones: () => customerAPI.get('/prescripciones'),
  getPrescripcion: (id) => customerAPI.get(`/prescripciones/${id}`),
  createPrescripcion: (data) => customerAPI.post('/prescripciones', data)
};
