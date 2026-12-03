import { useCallback, useEffect, useState } from 'react'
import {
  ArcElement, BarElement, CategoryScale, Chart as ChartJS, Filler, Legend, LinearScale, LineElement,
  PointElement, Tooltip,
} from 'chart.js'
import { Bar, Doughnut, Line } from 'react-chartjs-2'
import TarjetaIndicador from '../componentes/TarjetaIndicador.jsx'
import {
  mensajeDeError, obtenerComparativo, obtenerIngresosPorRuta, obtenerMediosPago, obtenerResumen,
  obtenerVentasPorDia,
} from '../servicios/servicioApi.js'
import { diaCorto, fechaIso, haceDias, mesActual, nombreMedio, soles } from '../utilidades/formato.js'

ChartJS.register(ArcElement, BarElement, CategoryScale, Filler, Legend, LinearScale, LineElement, PointElement, Tooltip)

const AZUL = '#0D1B2A'
const DORADO = '#D4AF37'
const PALETA = ['#0D1B2A', '#D4AF37', '#8C8C8C', '#3A5A80', '#A88B1F']

// Texto con flecha para una variación en %
function textoVariacion(valor) {
  if (valor === null || valor === undefined) return 'Sin mes anterior para comparar'
  const flecha = valor > 0 ? '▲' : valor < 0 ? '▼' : '='
  return `${flecha} ${Math.abs(valor).toFixed(1)} % frente al mes anterior`
}

const claseVariacion = (valor) => (valor > 0 ? 'text-success' : valor < 0 ? 'text-danger' : 'text-secondary')

// Panel gerencial: indicadores, comparativo mensual y tres gráficos
function PanelAnalisis() {
  const [desde, setDesde] = useState(haceDias(29))
  const [hasta, setHasta] = useState(fechaIso())
  const [mes, setMes] = useState(mesActual())
  const [datos, setDatos] = useState(null)
  const [error, setError] = useState('')
  const [cargando, setCargando] = useState(true)

  const cargar = useCallback(async (d, h, m) => {
    try {
      const [resumen, comparativo, ventas, rutas, medios] = await Promise.all([
        obtenerResumen(), obtenerComparativo(m), obtenerVentasPorDia(d, h),
        obtenerIngresosPorRuta(d, h), obtenerMediosPago(d, h),
      ])
      setDatos({ resumen, comparativo, ventas, rutas, medios })
    } catch (e) {
      setError(mensajeDeError(e))
    } finally {
      setCargando(false)
    }
  }, [])

  // Primera carga: últimos 30 días y mes actual
  useEffect(() => {
    let vigente = true
    Promise.all([
      obtenerResumen(), obtenerComparativo(mesActual()), obtenerVentasPorDia(haceDias(29), fechaIso()),
      obtenerIngresosPorRuta(haceDias(29), fechaIso()), obtenerMediosPago(haceDias(29), fechaIso()),
    ])
      .then(([resumen, comparativo, ventas, rutas, medios]) => {
        if (vigente) setDatos({ resumen, comparativo, ventas, rutas, medios })
      })
      .catch((e) => {
        if (vigente) setError(mensajeDeError(e))
      })
      .finally(() => {
        if (vigente) setCargando(false)
      })
    return () => {
      vigente = false
    }
  }, [])

  const aplicar = (evento) => {
    evento.preventDefault()
    if (desde > hasta) {
      setError('La fecha «Desde» no puede ser posterior a «Hasta»')
      return
    }
    setCargando(true)
    setError('')
    cargar(desde, hasta, mes)
  }

  const opciones = { responsive: true, maintainAspectRatio: false, plugins: { legend: { display: false } } }
  const opcionesDona = { ...opciones, plugins: { legend: { display: true, position: 'bottom' } } }

  return (
    <>
      <div className="d-flex flex-wrap justify-content-between align-items-end gap-3 mb-4">
        <div>
          <h1 className="h3 mb-1">Panel de análisis</h1>
          <p className="text-secondary mb-0">Vista gerencial: tendencias y comparaciones</p>
        </div>
        <form className="filtro-fechas" onSubmit={aplicar}>
          <div>
            <label className="form-label small mb-1" htmlFor="desde">Desde</label>
            <input className="form-control form-control-sm" id="desde" type="date" value={desde}
              onChange={(e) => setDesde(e.target.value)} required />
          </div>
          <div>
            <label className="form-label small mb-1" htmlFor="hasta">Hasta</label>
            <input className="form-control form-control-sm" id="hasta" type="date" value={hasta}
              onChange={(e) => setHasta(e.target.value)} required />
          </div>
          <div>
            <label className="form-label small mb-1" htmlFor="mes">Mes a comparar</label>
            <input className="form-control form-control-sm" id="mes" type="month" value={mes}
              onChange={(e) => setMes(e.target.value)} required />
          </div>
          <button className="btn btn-dorado btn-sm" type="submit" disabled={cargando}>Aplicar</button>
        </form>
      </div>

      {error && <div className="alert alert-danger">{error}</div>}
      {cargando && !datos && <p className="text-secondary">Cargando datos…</p>}

      {datos && (
        <>
          <section className="row g-3 mb-4">
            <div className="col-6 col-lg-3">
              <TarjetaIndicador titulo="Ingresos de hoy" valor={soles(datos.resumen.ingresosHoy)} />
            </div>
            <div className="col-6 col-lg-3">
              <TarjetaIndicador titulo="Pasajes de hoy" valor={datos.resumen.pasajesHoy} />
            </div>
            <div className="col-6 col-lg-3">
              <TarjetaIndicador titulo="Salidas de hoy" valor={datos.resumen.salidasHoy} />
            </div>
            <div className="col-6 col-lg-3">
              <TarjetaIndicador titulo="Ocupación de hoy" valor={`${datos.resumen.ocupacionHoy.toFixed(0)} %`} />
            </div>
          </section>

          <section className="tarjeta-panel mb-4">
            <h2 className="h5">Comparativo mensual</h2>
            <div className="row g-3 align-items-center mb-3">
              <div className="col-md-4">
                <span className="text-secondary small">{datos.comparativo.mesActual.mes}</span>
                <div className="fs-4 fw-bold">{soles(datos.comparativo.mesActual.ingresos)}</div>
                <span className="small text-secondary">{datos.comparativo.mesActual.pasajes} pasajes</span>
              </div>
              <div className="col-md-4">
                <span className="text-secondary small">{datos.comparativo.mesAnterior.mes}</span>
                <div className="fs-4 fw-bold">{soles(datos.comparativo.mesAnterior.ingresos)}</div>
                <span className="small text-secondary">{datos.comparativo.mesAnterior.pasajes} pasajes</span>
              </div>
              <div className="col-md-4">
                <span className={`fw-semibold ${claseVariacion(datos.comparativo.variacionPorcentaje)}`}>
                  {textoVariacion(datos.comparativo.variacionPorcentaje)}
                </span>
              </div>
            </div>
            <div className="table-responsive">
              <table className="table align-middle tabla-marca mb-0">
                <thead>
                  <tr>
                    <th>Ruta</th><th className="text-end">Este mes</th>
                    <th className="text-end">Mes anterior</th><th className="text-end">Variación</th>
                  </tr>
                </thead>
                <tbody>
                  {datos.comparativo.porRuta.map((fila) => (
                    <tr key={fila.ruta}>
                      <td>{fila.ruta}</td>
                      <td className="text-end">{soles(fila.ingresosActual)}</td>
                      <td className="text-end">{soles(fila.ingresosAnterior)}</td>
                      <td className={`text-end ${claseVariacion(fila.variacionPorcentaje)}`}>
                        {fila.variacionPorcentaje === null
                          ? '—'
                          : `${fila.variacionPorcentaje > 0 ? '+' : ''}${fila.variacionPorcentaje.toFixed(1)} %`}
                      </td>
                    </tr>
                  ))}
                  {datos.comparativo.porRuta.length === 0 && (
                    <tr><td colSpan="4" className="text-center text-secondary">Sin ventas en estos meses</td></tr>
                  )}
                </tbody>
              </table>
            </div>
          </section>

          <section className="row g-3">
            <div className="col-12">
              <div className="tarjeta-panel">
                <h2 className="h5">Ventas por día</h2>
                <div className="contenedor-grafico">
                  <Line options={opciones} data={{
                    labels: datos.ventas.map((v) => diaCorto(v.fecha)),
                    datasets: [{
                      label: 'Ingresos (S/)', data: datos.ventas.map((v) => v.total), borderColor: DORADO,
                      backgroundColor: 'rgba(212, 175, 55, 0.18)', fill: true, tension: 0.3,
                    }],
                  }} />
                </div>
              </div>
            </div>
            <div className="col-lg-7">
              <div className="tarjeta-panel">
                <h2 className="h5">Ingresos por ruta</h2>
                <div className="contenedor-grafico">
                  <Bar options={{ ...opciones, indexAxis: 'y' }} data={{
                    labels: datos.rutas.map((r) => r.ruta),
                    datasets: [{ label: 'Ingresos (S/)', data: datos.rutas.map((r) => r.ingresos), backgroundColor: AZUL }],
                  }} />
                </div>
              </div>
            </div>
            <div className="col-lg-5">
              <div className="tarjeta-panel">
                <h2 className="h5">Medios de pago</h2>
                <div className="contenedor-grafico">
                  <Doughnut options={opcionesDona} data={{
                    labels: datos.medios.map((m) => nombreMedio(m.metodo)),
                    datasets: [{ data: datos.medios.map((m) => m.total), backgroundColor: PALETA }],
                  }} />
                </div>
              </div>
            </div>
          </section>
        </>
      )}
    </>
  )
}

export default PanelAnalisis
