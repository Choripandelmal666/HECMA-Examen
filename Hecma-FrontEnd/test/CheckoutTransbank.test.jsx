import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { fireEvent, render, screen, waitFor } from '@testing-library/react'
import Checkout from '../src/pages/Checkout'
import { iniciarPagoTransbank } from '../src/data/api'

vi.mock('../src/data/api', () => ({ iniciarPagoTransbank: vi.fn() }))
vi.mock('../src/data/auth', () => ({ obtenerUsuarioActual: () => null }))

const carrito = [{ id: 'cloro-gel', precio: 1600, cantidad: 2 }]
let enviarFormulario

function pagarComoInvitado() {
  render(<Checkout carrito={carrito} />)
  const [nombre, correo, direccion] = screen.getAllByRole('textbox')
  fireEvent.change(nombre, { target: { value: 'Ana' } })
  fireEvent.change(correo, { target: { value: 'ana@example.com' } })
  fireEvent.change(direccion, { target: { value: 'Calle 123' } })
  fireEvent.click(screen.getByRole('button', { name: 'Pagar con Transbank' }))
}

describe('Checkout con Webpay Plus', () => {
  beforeEach(() => {
    iniciarPagoTransbank.mockReset()
    enviarFormulario = vi.spyOn(HTMLFormElement.prototype, 'submit').mockImplementation(() => {})
  })

  afterEach(() => {
    enviarFormulario.mock.contexts.forEach((formulario) => formulario.remove())
    vi.restoreAllMocks()
  })

  it('envía el pedido de invitado y entrega el token a Webpay mediante POST', async () => {
    const url = 'https://webpay.example.com/pagar'
    iniciarPagoTransbank.mockResolvedValueOnce({ url, token: 'token-de-prueba' })
    pagarComoInvitado()

    expect(iniciarPagoTransbank).toHaveBeenCalledWith({
      usuarioId: null,
      nombre: 'Ana',
      correo: 'ana@example.com',
      direccion: 'Calle 123',
      items: [{ productoId: 'cloro-gel', cantidad: 2 }],
    })
    await waitFor(() => expect(enviarFormulario).toHaveBeenCalledTimes(1))
    const formulario = enviarFormulario.mock.contexts[0]
    expect(formulario.method).toBe('post')
    expect(formulario.action).toBe(url)
    expect(formulario.querySelector('input[type="hidden"][name="token_ws"]')).toHaveValue('token-de-prueba')
  })

  it('muestra el error y permite reintentar sin enviar el formulario si falla el inicio del pago', async () => {
    iniciarPagoTransbank.mockRejectedValueOnce(new Error('Webpay no disponible'))
    pagarComoInvitado()

    expect(await screen.findByText('Webpay no disponible')).toBeInTheDocument()
    expect(enviarFormulario).not.toHaveBeenCalled()
    expect(screen.getByRole('button', { name: 'Pagar con Transbank' })).toBeEnabled()
  })
})
