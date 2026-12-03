import { useState } from 'react'
import { Navigate, useNavigate } from 'react-router-dom'
import LogoMarca from '../componentes/LogoMarca.jsx'
import { guardarSesion, hayToken, iniciarSesion, leerUsuario, mensajeDeError } from '../servicios/servicioApi.js'

// Ingreso: solo entra el administrador
function PaginaIngreso() {
  const navegar = useNavigate()
  const [correo, setCorreo] = useState('')
  const [contrasena, setContrasena] = useState('')
  const [error, setError] = useState('')
  const [cargando, setCargando] = useState(false)

  if (hayToken() && leerUsuario()?.rol === 'ADMIN') {
    return <Navigate to="/" replace />
  }

  const enviar = async (evento) => {
    evento.preventDefault()
    setError('')
    setCargando(true)
    try {
      const datos = await iniciarSesion(correo, contrasena)
      if (datos.rol !== 'ADMIN') {
        // Las demás cuentas no guardan sesión
        setError('Tu cuenta no tiene acceso a este panel')
        return
      }
      guardarSesion(datos)
      navegar('/')
    } catch (e) {
      setError(mensajeDeError(e))
    } finally {
      setCargando(false)
    }
  }

  return (
    <div className="pantalla-ingreso">
      <form className="tarjeta-ingreso" onSubmit={enviar}>
        <div className="text-center mb-4">
          <LogoMarca alto={48} />
          <h1 className="h4 mt-3 mb-1">Chaskis Analítica</h1>
          <p className="text-secondary mb-0">Panel gerencial y gestión de flota</p>
        </div>
        {error && <div className="alert alert-danger" role="alert">{error}</div>}
        <div className="mb-3">
          <label className="form-label" htmlFor="correo">Correo electrónico</label>
          <input className="form-control" id="correo" type="email" value={correo}
            onChange={(e) => setCorreo(e.target.value)} autoComplete="username" required />
        </div>
        <div className="mb-4">
          <label className="form-label" htmlFor="contrasena">Contraseña</label>
          <input className="form-control" id="contrasena" type="password" value={contrasena}
            onChange={(e) => setContrasena(e.target.value)} autoComplete="current-password" required />
        </div>
        <button className="btn btn-dorado w-100" type="submit" disabled={cargando}>
          {cargando ? 'Ingresando…' : 'Iniciar sesión'}
        </button>
      </form>
    </div>
  )
}

export default PaginaIngreso
