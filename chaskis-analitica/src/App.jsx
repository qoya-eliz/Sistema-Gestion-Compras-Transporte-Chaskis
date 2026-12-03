import { Navigate, Route, Routes } from 'react-router-dom'
import BarraNavegacion from './componentes/BarraNavegacion.jsx'
import RutaProtegida from './componentes/RutaProtegida.jsx'
import PaginaIngreso from './paginas/PaginaIngreso.jsx'
import PanelAnalisis from './paginas/PanelAnalisis.jsx'
import GestionBuses from './paginas/GestionBuses.jsx'
import ConsultaManifiesto from './paginas/ConsultaManifiesto.jsx'

// Rutas de la aplicación: solo el ingreso es público
function App() {
  return (
    <Routes>
      <Route path="/ingreso" element={<PaginaIngreso />} />
      <Route element={<RutaProtegida />}>
        <Route element={<BarraNavegacion />}>
          <Route path="/" element={<PanelAnalisis />} />
          <Route path="/buses" element={<GestionBuses />} />
          <Route path="/manifiesto" element={<ConsultaManifiesto />} />
        </Route>
      </Route>
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  )
}

export default App
