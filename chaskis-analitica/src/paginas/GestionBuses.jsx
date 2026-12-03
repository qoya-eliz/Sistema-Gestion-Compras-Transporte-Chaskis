import { useCallback, useEffect, useState } from 'react'
import ModalBus from '../componentes/ModalBus.jsx'
import ModalConfirmacion from '../componentes/ModalConfirmacion.jsx'
import {
  actualizarBus, anularBus, buscarBus, crearBus, listarBuses, mensajeDeError,
} from '../servicios/servicioApi.js'

// Gestión de flota: usa los 5 endpoints del CRUD de buses
function GestionBuses() {
  const [buses, setBuses] = useState([])
  const [todos, setTodos] = useState(false)
  const [placa, setPlaca] = useState('')
  const [buscando, setBuscando] = useState(false)
  const [aviso, setAviso] = useState(null)
  const [cargando, setCargando] = useState(true)

  // Ventana de crear o editar: null = cerrada, {bus: null} = nuevo
  const [formulario, setFormulario] = useState(null)
  const [erroresCampo, setErroresCampo] = useState({})
  const [errorGeneral, setErrorGeneral] = useState('')
  const [guardando, setGuardando] = useState(false)

  // Ventana de confirmar la desactivación
  const [aDesactivar, setADesactivar] = useState(null)
  const [errorDesactivar, setErrorDesactivar] = useState('')
  const [desactivando, setDesactivando] = useState(false)

  const cargar = useCallback(async (verTodos) => {
    try {
      setBuses(await listarBuses(verTodos))
    } catch (e) {
      setAviso({ tipo: 'danger', texto: mensajeDeError(e) })
    } finally {
      setCargando(false)
    }
  }, [])

  // Primera carga: solo los activos
  useEffect(() => {
    let vigente = true
    listarBuses(false)
      .then((lista) => {
        if (vigente) setBuses(lista)
      })
      .catch((e) => {
        if (vigente) setAviso({ tipo: 'danger', texto: mensajeDeError(e) })
      })
      .finally(() => {
        if (vigente) setCargando(false)
      })
    return () => {
      vigente = false
    }
  }, [])

  // Recarga la lista mostrando «Cargando…»
  const recargar = (verTodos) => {
    setCargando(true)
    cargar(verTodos)
  }

  const cambiarTodos = (evento) => {
    setTodos(evento.target.checked)
    setBuscando(false)
    setPlaca('')
    recargar(evento.target.checked)
  }

  const buscar = async (evento) => {
    evento.preventDefault()
    if (!placa.trim()) return
    setAviso(null)
    setBuscando(true)
    try {
      setBuses([await buscarBus(placa.trim())])
    } catch (e) {
      setBuses([])
      setAviso({ tipo: e.response?.status === 404 ? 'warning' : 'danger', texto: mensajeDeError(e) })
    }
  }

  const verTodos = () => {
    setBuscando(false)
    setPlaca('')
    setAviso(null)
    recargar(todos)
  }

  const abrirFormulario = (bus) => {
    setErroresCampo({})
    setErrorGeneral('')
    setFormulario({ bus })
  }

  const guardar = async (datos) => {
    setGuardando(true)
    setErroresCampo({})
    setErrorGeneral('')
    try {
      if (formulario.bus) {
        await actualizarBus(formulario.bus.id, datos)
      } else {
        await crearBus(datos)
      }
      setAviso({ tipo: 'success', texto: formulario.bus ? 'Bus actualizado' : 'Bus creado' })
      setFormulario(null)
      setBuscando(false)
      setPlaca('')
      recargar(todos)
    } catch (e) {
      if (e.response?.status === 400 && e.response.data?.errores) {
        setErroresCampo(e.response.data.errores)
      } else {
        // 409 (placa repetida) y otros errores
        setErrorGeneral(mensajeDeError(e))
      }
    } finally {
      setGuardando(false)
    }
  }

  const desactivar = async () => {
    setDesactivando(true)
    setErrorDesactivar('')
    try {
      const respuesta = await anularBus(aDesactivar.id)
      setADesactivar(null)
      setAviso({ tipo: 'success', texto: respuesta.mensaje })
      setBuscando(false)
      setPlaca('')
      recargar(todos)
    } catch (e) {
      setErrorDesactivar(mensajeDeError(e))
    } finally {
      setDesactivando(false)
    }
  }

  return (
    <>
      <div className="d-flex flex-wrap justify-content-between align-items-end gap-3 mb-4">
        <div>
          <h1 className="h3 mb-1">Gestión de flota</h1>
          <p className="text-secondary mb-0">Buses de la empresa, por API</p>
        </div>
        <button className="btn btn-dorado" onClick={() => abrirFormulario(null)}>Nuevo bus</button>
      </div>

      {aviso && (
        <div className={`alert alert-${aviso.tipo} alert-dismissible`} role="alert">
          {aviso.texto}
          <button type="button" className="btn-close" aria-label="Cerrar" onClick={() => setAviso(null)}></button>
        </div>
      )}

      <section className="tarjeta-panel">
        <div className="d-flex flex-wrap justify-content-between align-items-center gap-3 mb-3">
          <form className="d-flex gap-2" onSubmit={buscar}>
            <input className="form-control" placeholder="Buscar por placa (ABC-123)" value={placa}
              onChange={(e) => setPlaca(e.target.value.toUpperCase())} aria-label="Placa a buscar" maxLength={7} />
            <button className="btn btn-azul" type="submit">Buscar</button>
            {buscando && <button className="btn btn-contorno" type="button" onClick={verTodos}>Ver todos</button>}
          </form>
          <div className="form-check form-switch">
            <input className="form-check-input" type="checkbox" role="switch" id="todos"
              checked={todos} onChange={cambiarTodos} />
            <label className="form-check-label" htmlFor="todos">Incluir inactivos</label>
          </div>
        </div>

        <div className="table-responsive">
          <table className="table align-middle tabla-marca mb-0">
            <thead>
              <tr>
                <th>Placa</th><th>Servicio</th><th>Marca y modelo</th><th>Año</th>
                <th>Asientos</th><th>Estado</th><th></th>
              </tr>
            </thead>
            <tbody>
              {buses.map((bus) => (
                <tr key={bus.id} className={bus.activo ? '' : 'fila-inactiva'}>
                  <td className="fw-semibold">{bus.placa}</td>
                  <td>{bus.servicio}</td>
                  <td>{bus.marca} {bus.modelo}</td>
                  <td>{bus.anio}</td>
                  <td>{bus.asientos}</td>
                  <td>
                    {bus.activo
                      ? <span className={`badge ${bus.estado === 'OPERATIVO' ? 'text-bg-success' : 'text-bg-warning'}`}>
                          {bus.estado === 'OPERATIVO' ? 'Operativo' : 'Mantenimiento'}</span>
                      : <span className="badge text-bg-secondary">Inactivo</span>}
                  </td>
                  <td className="text-end text-nowrap">
                    <button className="btn btn-sm btn-contorno me-2" onClick={() => abrirFormulario(bus)}>Editar</button>
                    {bus.activo && (
                      <button className="btn btn-sm btn-outline-danger"
                        onClick={() => { setErrorDesactivar(''); setADesactivar(bus) }}>Desactivar</button>
                    )}
                  </td>
                </tr>
              ))}
              {!cargando && buses.length === 0 && (
                <tr><td colSpan="7" className="text-center text-secondary py-4">No hay buses para mostrar</td></tr>
              )}
              {cargando && (
                <tr><td colSpan="7" className="text-center text-secondary py-4">Cargando…</td></tr>
              )}
            </tbody>
          </table>
        </div>
      </section>

      {formulario && (
        <ModalBus bus={formulario.bus} erroresCampo={erroresCampo} errorGeneral={errorGeneral}
          guardando={guardando} onGuardar={guardar} onCerrar={() => setFormulario(null)} />
      )}
      {aDesactivar && (
        <ModalConfirmacion titulo="Desactivar bus"
          mensaje={`¿Desactivar el bus ${aDesactivar.placa}? Dejará de aparecer en la lista de activos.`}
          textoBoton="Sí, desactivar" error={errorDesactivar} trabajando={desactivando}
          onConfirmar={desactivar} onCancelar={() => setADesactivar(null)} />
      )}
    </>
  )
}

export default GestionBuses
