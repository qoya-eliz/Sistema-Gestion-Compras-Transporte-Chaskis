// Una tarjeta con un número grande
function TarjetaIndicador({ titulo, valor, detalle }) {
  return (
    <div className="tarjeta-indicador">
      <span className="titulo-indicador">{titulo}</span>
      <strong className="valor-indicador">{valor}</strong>
      {detalle && <span className="detalle-indicador">{detalle}</span>}
    </div>
  )
}

export default TarjetaIndicador
