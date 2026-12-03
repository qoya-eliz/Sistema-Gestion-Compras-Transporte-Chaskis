import { Navigate, Outlet } from 'react-router-dom'
import { hayToken, leerUsuario } from '../servicios/servicioApi.js'

// Solo deja pasar a quien tiene sesión de ADMIN
function RutaProtegida() {
  const usuario = leerUsuario()
  if (!hayToken() || usuario?.rol !== 'ADMIN') {
    return <Navigate to="/ingreso" replace />
  }
  return <Outlet />
}

export default RutaProtegida
