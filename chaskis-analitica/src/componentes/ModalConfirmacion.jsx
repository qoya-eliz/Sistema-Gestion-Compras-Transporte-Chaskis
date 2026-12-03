// Ventana para confirmar una acción; muestra el error si la API la rechaza
function ModalConfirmacion({ titulo, mensaje, textoBoton, error, trabajando, onConfirmar, onCancelar }) {
  return (
    <>
      <div className="modal d-block" tabIndex="-1" role="dialog" aria-modal="true">
        <div className="modal-dialog modal-dialog-centered">
          <div className="modal-content">
            <div className="modal-header encabezado-modal">
              <h2 className="modal-title fs-5">{titulo}</h2>
              <button type="button" className="btn-close btn-close-white" aria-label="Cerrar" onClick={onCancelar}></button>
            </div>
            <div className="modal-body">
              <p className="mb-0">{mensaje}</p>
              {error && <div className="alert alert-danger mt-3 mb-0">{error}</div>}
            </div>
            <div className="modal-footer">
              <button type="button" className="btn btn-contorno" onClick={onCancelar}>Cancelar</button>
              <button type="button" className="btn btn-dorado" onClick={onConfirmar} disabled={trabajando}>
                {trabajando ? 'Procesando…' : textoBoton}
              </button>
            </div>
          </div>
        </div>
      </div>
      <div className="modal-backdrop fade show"></div>
    </>
  )
}

export default ModalConfirmacion
