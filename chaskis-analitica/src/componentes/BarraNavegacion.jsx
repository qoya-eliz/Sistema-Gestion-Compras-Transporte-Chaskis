import { NavLink, Outlet, useNavigate } from 'react-router-dom'
import { cerrarSesion, leerUsuario } from '../servicios/servicioApi.js'
import LogoMarca from './LogoMarca.jsx'

// Barra superior con el menú; las páginas se dibujan debajo
function BarraNavegacion() {
  const navegar = useNavigate()
  const usuario = leerUsuario()

  const salir = () => {
    cerrarSesion()
    navegar('/ingreso')
  }

  return (
    <>
      <nav className="navbar navbar-expand-md barra-marca">
        <div className="container">
          <NavLink className="navbar-brand d-flex align-items-center gap-2" to="/">
            <LogoMarca />
            <span className="subtitulo-marca">Analítica</span>
          </NavLink>
          <button
            className="navbar-toggler boton-menu"
            type="button"
            data-bs-toggle="collapse"
            data-bs-target="#menu-principal"
            aria-controls="menu-principal"
            aria-label="Abrir menú"
          >
            <span className="navbar-toggler-icon"></span>
          </button>
          <div className="collapse navbar-collapse" id="menu-principal">
            <ul className="navbar-nav me-auto mb-2 mb-md-0">
              <li className="nav-item"><NavLink className="nav-link" to="/" end>Panel de análisis</NavLink></li>
              <li className="nav-item"><NavLink className="nav-link" to="/buses">Gestión de flota</NavLink></li>
              <li className="nav-item"><NavLink className="nav-link" to="/manifiesto">Manifiesto</NavLink></li>
            </ul>
            <div className="d-flex align-items-center gap-3">
              <span className="usuario-barra">{usuario?.nombre}</span>
              <button className="btn btn-dorado btn-sm" onClick={salir}>Cerrar sesión</button>
            </div>
          </div>
        </div>
      </nav>
      <main className="container py-4">
        <Outlet />
      </main>
    </>
  )
}

export default BarraNavegacion
