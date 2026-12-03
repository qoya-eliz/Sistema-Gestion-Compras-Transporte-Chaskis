import { useState } from 'react'

const SERVICIOS = ['ECONOMICO', 'EJECUTIVO', 'VIP']

// Ventana para crear o editar un bus; muestra los errores del 400 por campo
function ModalBus({ bus, erroresCampo, errorGeneral, guardando, onGuardar, onCerrar }) {
  const editando = Boolean(bus)
  const [datos, setDatos] = useState(() => ({
    placa: bus?.placa ?? '',
    servicio: bus?.servicio ?? 'ECONOMICO',
    marca: bus?.marca ?? '',
    modelo: bus?.modelo ?? '',
    anio: bus?.anio ?? new Date().getFullYear(),
    estado: bus?.estado ?? 'OPERATIVO',
  }))

  const cambiar = (evento) => {
    const { name, value } = evento.target
    setDatos({ ...datos, [name]: name === 'placa' ? value.toUpperCase() : value })
  }

  const enviar = (evento) => {
    evento.preventDefault()
    onGuardar({ ...datos, anio: datos.anio === '' ? null : Number(datos.anio) })
  }

  // Clase y mensaje de un campo
  const clase = (campo) => `form-control ${erroresCampo[campo] ? 'is-invalid' : ''}`
  const mensaje = (campo) => erroresCampo[campo] && <div className="invalid-feedback">{erroresCampo[campo]}</div>

  return (
    <>
      <div className="modal d-block" tabIndex="-1" role="dialog" aria-modal="true">
        <div className="modal-dialog modal-dialog-centered">
          <form className="modal-content" onSubmit={enviar} noValidate>
            <div className="modal-header encabezado-modal">
              <h2 className="modal-title fs-5">{editando ? `Editar bus ${bus.placa}` : 'Nuevo bus'}</h2>
              <button type="button" className="btn-close btn-close-white" aria-label="Cerrar" onClick={onCerrar}></button>
            </div>
            <div className="modal-body">
              {errorGeneral && <div className="alert alert-danger">{errorGeneral}</div>}
              <div className="row g-3">
                <div className="col-sm-6">
                  <label className="form-label" htmlFor="placa">Placa</label>
                  <input className={clase('placa')} id="placa" name="placa" value={datos.placa} onChange={cambiar}
                    placeholder="ABC-123" maxLength={7} disabled={editando} />
                  {mensaje('placa')}
                </div>
                <div className="col-sm-6">
                  <label className="form-label" htmlFor="servicio">Servicio</label>
                  <select className={`form-select ${erroresCampo.servicio ? 'is-invalid' : ''}`} id="servicio" name="servicio"
                    value={datos.servicio} onChange={cambiar} disabled={editando}>
                    {SERVICIOS.map((s) => <option key={s} value={s}>{s}</option>)}
                  </select>
                  {mensaje('servicio')}
                </div>
                <div className="col-sm-6">
                  <label className="form-label" htmlFor="marca">Marca</label>
                  <input className={clase('marca')} id="marca" name="marca" value={datos.marca} onChange={cambiar} maxLength={40} />
                  {mensaje('marca')}
                </div>
                <div className="col-sm-6">
                  <label className="form-label" htmlFor="modelo">Modelo</label>
                  <input className={clase('modelo')} id="modelo" name="modelo" value={datos.modelo} onChange={cambiar} maxLength={40} />
                  {mensaje('modelo')}
                </div>
                <div className="col-sm-6">
                  <label className="form-label" htmlFor="anio">Año</label>
                  <input className={clase('anio')} id="anio" name="anio" type="number" value={datos.anio ?? ''} onChange={cambiar} />
                  {mensaje('anio')}
                </div>
                <div className="col-sm-6">
                  <label className="form-label" htmlFor="estado">Estado</label>
                  <select className={`form-select ${erroresCampo.estado ? 'is-invalid' : ''}`} id="estado" name="estado"
                    value={datos.estado} onChange={cambiar}>
                    <option value="OPERATIVO">Operativo</option>
                    <option value="MANTENIMIENTO">Mantenimiento</option>
                  </select>
                  {mensaje('estado')}
                </div>
              </div>
            </div>
            <div className="modal-footer">
              <button type="button" className="btn btn-contorno" onClick={onCerrar}>Cancelar</button>
              <button type="submit" className="btn btn-dorado" disabled={guardando}>
                {guardando ? 'Guardando…' : 'Guardar'}
              </button>
            </div>
          </form>
        </div>
      </div>
      <div className="modal-backdrop fade show"></div>
    </>
  )
}

export default ModalBus
