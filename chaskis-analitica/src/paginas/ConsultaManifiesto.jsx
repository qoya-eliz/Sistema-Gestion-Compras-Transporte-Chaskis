import { useEffect, useState } from 'react'
import { fechaHora, fechaIso, hora } from '../utilidades/formato.js'
import { listarViajes, mensajeDeError, obtenerManifiesto } from '../servicios/servicioApi.js'

const CLASE_ESTADO = { ABORDO: 'text-bg-success', AUSENTE: 'text-bg-danger', PENDIENTE: 'text-bg-secondary' }
const TEXTO_ESTADO = { ABORDO: 'Abordó', AUSENTE: 'Ausente', PENDIENTE: 'Pendiente' }

// Elegir un viaje y ver su manifiesto (JSON anidado)
function ConsultaManifiesto() {
  const [fecha, setFecha] = useState(fechaIso())
  const [viajes, setViajes] = useState([])
  const [viajeId, setViajeId] = useState('')
  const [manifiesto, setManifiesto] = useState(null)
  const [error, setError] = useState('')
  const [cargando, setCargando] = useState(false)

  // Al cambiar la fecha se cargan los viajes de ese día
  useEffect(() => {
    let vigente = true
    listarViajes(fecha)
      .then((lista) => {
        if (vigente) {
          setViajes(lista)
          setViajeId('')
          setManifiesto(null)
          setError('')
        }
      })
      .catch((e) => {
        if (vigente) setError(mensajeDeError(e))
      })
    return () => {
      vigente = false
    }
  }, [fecha])

  const consultar = async (evento) => {
    evento.preventDefault()
    if (!viajeId) return
    setCargando(true)
    setError('')
    try {
      setManifiesto(await obtenerManifiesto(viajeId))
    } catch (e) {
      setManifiesto(null)
      setError(mensajeDeError(e))
    } finally {
      setCargando(false)
    }
  }

  const abordaron = manifiesto ? manifiesto.pasajeros.filter((p) => p.estado === 'ABORDO').length : 0

  return (
    <>
      <h1 className="h3 mb-1">Manifiesto de pasajeros</h1>
      <p className="text-secondary">Elige un viaje para ver sus choferes y pasajeros</p>

      <form className="tarjeta-panel mb-4" onSubmit={consultar}>
        <div className="row g-3 align-items-end">
          <div className="col-md-3">
            <label className="form-label" htmlFor="fecha">Fecha de salida</label>
            <input className="form-control" id="fecha" type="date" value={fecha}
              onChange={(e) => setFecha(e.target.value)} required />
          </div>
          <div className="col-md-7">
            <label className="form-label" htmlFor="viaje">Viaje</label>
            <select className="form-select" id="viaje" value={viajeId} onChange={(e) => setViajeId(e.target.value)} required>
              <option value="">{viajes.length === 0 ? 'No hay viajes en esa fecha' : 'Elige un viaje…'}</option>
              {viajes.map((v) => (
                <option key={v.id} value={v.id}>
                  {hora(v.salida)} · {v.origen} → {v.destino} · {v.servicio} · {v.placa}
                </option>
              ))}
            </select>
          </div>
          <div className="col-md-2">
            <button className="btn btn-dorado w-100" type="submit" disabled={!viajeId || cargando}>
              {cargando ? 'Consultando…' : 'Consultar'}
            </button>
          </div>
        </div>
      </form>

      {error && <div className="alert alert-danger">{error}</div>}

      {manifiesto && (
        <section className="tarjeta-panel">
          <div className="row g-3 mb-3">
            <div className="col-md-6">
              <h2 className="h5 mb-1">{manifiesto.ruta}</h2>
              <div className="text-secondary">Salida {fechaHora(manifiesto.salida)}</div>
              <div>Bus <strong>{manifiesto.bus}</strong></div>
            </div>
            <div className="col-md-6">
              <div className="text-secondary small">Choferes</div>
              <ul className="list-unstyled mb-0">
                <li><strong>Principal:</strong> {manifiesto.choferes[0]}</li>
                <li><strong>Relevo:</strong> {manifiesto.choferes[1]}</li>
              </ul>
            </div>
          </div>
          <p className="small text-secondary">
            {manifiesto.pasajeros.length} pasajeros · {abordaron} abordaron
          </p>
          <div className="table-responsive">
            <table className="table align-middle tabla-marca mb-0">
              <thead>
                <tr><th>Asiento</th><th>Código de boleto</th><th>Pasajero</th><th>Estado</th></tr>
              </thead>
              <tbody>
                {manifiesto.pasajeros.map((p) => (
                  <tr key={p.codigoBoleto}>
                    <td>{p.asiento}</td>
                    <td className="text-nowrap">{p.codigoBoleto}</td>
                    <td>{p.nombre}</td>
                    <td><span className={`badge ${CLASE_ESTADO[p.estado]}`}>{TEXTO_ESTADO[p.estado]}</span></td>
                  </tr>
                ))}
                {manifiesto.pasajeros.length === 0 && (
                  <tr><td colSpan="4" className="text-center text-secondary py-4">Este viaje no tiene pasajeros</td></tr>
                )}
              </tbody>
            </table>
          </div>
        </section>
      )}
    </>
  )
}

export default ConsultaManifiesto
