import { useEffect, useState } from 'react'
import { Link, useLocation, useNavigate } from 'react-router-dom'
import { obtenerUsuarioActual, cerrarSesion, esAdmin, esVendedor } from '../data/auth'

export default function Navbar() {
  const location = useLocation()
  const navigate = useNavigate()
  const [usuario, setUsuario] = useState(null)
  const [menuAbierto, setMenuAbierto] = useState(false)

  useEffect(() => {
    function leer() {
      setUsuario(obtenerUsuarioActual())
    }
    leer()
    window.addEventListener('hecma-sesion', leer)
    return () => window.removeEventListener('hecma-sesion', leer)
  }, [location.pathname])

  function salir() {
    cerrarSesion()
    setUsuario(null)
    navigate('/login')
  }

  const vendedor = esVendedor(usuario)
  const admin = esAdmin(usuario)

  return (
    <nav className="navbar navbar-expand-lg navbar-dark navbar-custom shadow-sm">
      <div className="container">
        <Link className="navbar-brand d-flex align-items-center gap-2" to={vendedor ? '/productos' : '/'}>
          <img src="/referencia-hecma/hecma-logo.png" alt="HECMA Comercializadora" className="navbar-logo" />
        </Link>

        <button
          type="button"
          className="navbar-toggler d-lg-none"
          aria-label="Abrir menú"
          aria-expanded={menuAbierto}
          onClick={() => setMenuAbierto((valor) => !valor)}
        >
          <span className="navbar-toggler-icon" />
        </button>

        <div className={`navbar-nav flex-row flex-wrap gap-3 hecma-nav-links ${menuAbierto ? 'show-mobile' : ''}`}>
          {vendedor ? (
            <>
              <Link className="nav-link" to="/productos">Productos</Link>
              <Link className="nav-link" to="/ordenes">Órdenes</Link>
            </>
          ) : (
            <>
              <Link className="nav-link" to="/">Inicio</Link>
              <Link className="nav-link" to="/productos">Catálogo</Link>
              <Link className="nav-link" to="/blog">Noticias</Link>
              <Link className="nav-link" to="/contacto">Contacto</Link>
              {admin && <Link className="nav-link" to="/ordenes">Órdenes</Link>}
              {admin && <Link className="nav-link" to="/admin">Admin</Link>}
            </>
          )}
        </div>

        <div className="navbar-nav flex-row flex-wrap gap-2 ms-auto align-items-center">
          {usuario ? (
            <>
              {usuario.fotoPerfil && (
                <img src={usuario.fotoPerfil} alt="" className="foto-nav" />
              )}
              <span className="navbar-text me-2">
                Hola, {usuario.nombreUsuario || usuario.nombre}
              </span>
              {!vendedor && <Link className="nav-link" to="/perfil">Perfil</Link>}
              <button type="button" className="btn btn-sm btn-outline-light" onClick={salir}>
                Salir
              </button>
            </>
          ) : (
            <>
              <Link className="nav-link" to="/login">Login</Link>
              <Link className="nav-link" to="/registro">Registro</Link>
            </>
          )}
        </div>
      </div>
    </nav>
  )
}
