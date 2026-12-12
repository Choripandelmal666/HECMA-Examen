import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { obtenerUsuarioActual } from '../data/auth'
import { iniciarPagoTransbank } from '../data/api'

export default function Checkout({ carrito }) {
  const navigate = useNavigate()
  const [nombre, setNombre] = useState('')
  const [correo, setCorreo] = useState(() => obtenerUsuarioActual()?.correo || '')
  const [direccion, setDireccion] = useState('')
  const [error, setError] = useState('')
  const [procesando, setProcesando] = useState(false)

  const total = carrito.reduce(
    (suma, item) => suma + item.precio * item.cantidad,
    0
  )

  async function pagar(e) {
    e.preventDefault()

    if (carrito.length === 0) {
      navigate('/compra-error')
      return
    }

    if (!nombre.trim() || !correo.trim() || !direccion.trim()) {
      setError('Completa nombre, correo y dirección de entrega.')
      return
    }

    setProcesando(true)
    setError('')
    try {
      const usuario = obtenerUsuarioActual()
      const pago = await iniciarPagoTransbank({
        usuarioId: usuario?.id || null,
        nombre: nombre.trim(),
        correo: correo.trim(),
        direccion: direccion.trim(),
        items: carrito.map((item) => ({
          productoId: item.id,
          cantidad: item.cantidad,
        })),
      })
      const formulario = document.createElement('form')
      formulario.method = 'POST'
      formulario.action = pago.url
      const campoToken = document.createElement('input')
      campoToken.type = 'hidden'
      campoToken.name = 'token_ws'
      campoToken.value = pago.token
      formulario.appendChild(campoToken)
      document.body.appendChild(formulario)
      formulario.submit()
    } catch (pagoError) {
      setError(pagoError.message || 'No fue posible iniciar el pago. Intenta nuevamente.')
      setProcesando(false)
    }
  }

  return (
    <section>
      <h1 className="mb-4">Checkout</h1>
      <p>Total a pagar: <strong>${total.toLocaleString('es-CL')}</strong></p>

      {error && <p className="text-danger">{error}</p>}

      <form onSubmit={pagar}>
        <div className="mb-3">
          <label className="form-label">Nombre</label>
          <input
            className="form-control"
            value={nombre}
            onChange={(e) => setNombre(e.target.value)}
          />
        </div>
        <div className="mb-3">
          <label className="form-label">Correo para la confirmación</label>
          <input
            className="form-control"
            type="email"
            autoComplete="email"
            maxLength={254}
            required
            value={correo}
            onChange={(e) => setCorreo(e.target.value)}
          />
        </div>
        <div className="mb-3">
          <label className="form-label">Dirección de entrega</label>
          <input
            className="form-control"
            value={direccion}
            onChange={(e) => setDireccion(e.target.value)}
          />
        </div>
        <button type="submit" className="btn btn-primary" disabled={procesando}>
          {procesando ? 'Conectando con Transbank...' : 'Pagar con Transbank'}
        </button>
      </form>

      <p className="mt-3">
        <Link to="/carrito">Volver al carrito</Link>
      </p>
    </section>
  )
}