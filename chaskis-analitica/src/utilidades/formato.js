// Formatos de dinero y fechas

const formatoSoles = new Intl.NumberFormat('es-PE', { style: 'currency', currency: 'PEN' })

export const soles = (valor) => formatoSoles.format(valor ?? 0)

// Fecha de hoy como AAAA-MM-DD (hora local)
export function fechaIso(fecha = new Date()) {
  const mes = String(fecha.getMonth() + 1).padStart(2, '0')
  const dia = String(fecha.getDate()).padStart(2, '0')
  return `${fecha.getFullYear()}-${mes}-${dia}`
}

// Mes actual como AAAA-MM
export const mesActual = () => fechaIso().slice(0, 7)

// Hace N días como AAAA-MM-DD
export function haceDias(dias) {
  const fecha = new Date()
  fecha.setDate(fecha.getDate() - dias)
  return fechaIso(fecha)
}

export const hora = (iso) => (iso ? iso.slice(11, 16) : '')

export function fechaHora(iso) {
  if (!iso) return ''
  const [fecha, horaTexto] = iso.split('T')
  const [anio, mes, dia] = fecha.split('-')
  return `${dia}/${mes}/${anio} ${horaTexto.slice(0, 5)}`
}

export function diaCorto(fechaTexto) {
  const [, mes, dia] = fechaTexto.split('-')
  return `${dia}/${mes}`
}

const NOMBRES_MEDIO = { YAPE: 'Yape', PLIN: 'Plin', TARJETA: 'Tarjeta', TRANSFERENCIA: 'Transferencia' }
export const nombreMedio = (clave) => NOMBRES_MEDIO[clave] ?? clave
