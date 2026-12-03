import axios from 'axios'

const CLAVE_TOKEN = 'tokenChaskis'
const CLAVE_USUARIO = 'usuarioChaskis'

// Instancia con la dirección de la API
const api = axios.create({ baseURL: import.meta.env.VITE_URL_API })

// Agrega el token a cada petición
api.interceptors.request.use((config) => {
  const token = sessionStorage.getItem(CLAVE_TOKEN)
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

// Si el token venció o no sirve, borra la sesión y vuelve a Ingreso
api.interceptors.response.use(
  (respuesta) => respuesta,
  (error) => {
    const esLogin = error.config?.url?.includes('/api/auth/login')
    if (error.response?.status === 401 && !esLogin) {
      cerrarSesion()
      window.location.hash = '#/ingreso'
    }
    return Promise.reject(error)
  },
)

// ---------- Sesión ----------

export function guardarSesion(datos) {
  sessionStorage.setItem(CLAVE_TOKEN, datos.token)
  sessionStorage.setItem(CLAVE_USUARIO, JSON.stringify({ nombre: datos.nombre, rol: datos.rol }))
}

export function cerrarSesion() {
  sessionStorage.removeItem(CLAVE_TOKEN)
  sessionStorage.removeItem(CLAVE_USUARIO)
}

export function hayToken() {
  return Boolean(sessionStorage.getItem(CLAVE_TOKEN))
}

export function leerUsuario() {
  const texto = sessionStorage.getItem(CLAVE_USUARIO)
  return texto ? JSON.parse(texto) : null
}

// Texto de error para mostrar al usuario
export function mensajeDeError(error) {
  if (!error.response) {
    return 'No se pudo conectar con la API. Revisa que esté encendida.'
  }
  return error.response.data?.mensaje || 'Ocurrió un error inesperado'
}

// ---------- Autenticación ----------

export const iniciarSesion = (correo, contrasena) =>
  api.post('/api/auth/login', { correo, contrasena }).then((r) => r.data)

// ---------- Buses ----------

export const listarBuses = (todos = false) =>
  api.get('/api/buses/listar', { params: { todos } }).then((r) => r.data)

export const buscarBus = (placa) =>
  api.get(`/api/buses/busca/${encodeURIComponent(placa)}`).then((r) => r.data)

export const crearBus = (bus) => api.post('/api/buses/save', bus).then((r) => r.data)

export const actualizarBus = (id, bus) => api.put(`/api/buses/actualiza/${id}`, bus).then((r) => r.data)

export const anularBus = (id) => api.delete(`/api/buses/anula/${id}`).then((r) => r.data)

// ---------- Análisis ----------

export const obtenerResumen = () => api.get('/api/reportes/resumen').then((r) => r.data)

export const obtenerVentasPorDia = (desde, hasta) =>
  api.get('/api/reportes/ventas-por-dia', { params: { desde, hasta } }).then((r) => r.data)

export const obtenerIngresosPorRuta = (desde, hasta) =>
  api.get('/api/reportes/ingresos-por-ruta', { params: { desde, hasta } }).then((r) => r.data)

export const obtenerMediosPago = (desde, hasta) =>
  api.get('/api/reportes/medios-pago', { params: { desde, hasta } }).then((r) => r.data)

export const obtenerComparativo = (mes) =>
  api.get('/api/reportes/comparativo-mensual', { params: { mes } }).then((r) => r.data)

// ---------- Viajes ----------

export const listarViajes = (fecha) => api.get('/api/viajes/listar', { params: { fecha } }).then((r) => r.data)

export const obtenerManifiesto = (id) => api.get(`/api/viajes/${id}/manifiesto`).then((r) => r.data)

export default api
