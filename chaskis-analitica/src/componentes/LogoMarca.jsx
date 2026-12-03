import { useState } from 'react'

// Logo dorado; si falta el archivo, se muestra el nombre en texto
function LogoMarca({ alto = 36 }) {
  const [falta, setFalta] = useState(false)

  if (falta) {
    return (
      <span className="logo-texto">
        <span className="logo-los">Los</span> <span className="logo-chaskis">Chaskis</span>
      </span>
    )
  }
  return (
    <img
      src="/img/logo-dorado.png"
      alt="Los Chaskis"
      height={alto}
      onError={() => setFalta(true)}
    />
  )
}

export default LogoMarca
