import { render, screen } from '@testing-library/react'
import Checkout from '../src/pages/Checkout'

describe('Valida que el checkout se muestre', () => {
  it('muestra checkout', () => {
    render(<Checkout carrito={[{ id: 'cloro-gel', nombre: 'Cloro gel 900 ml', precio: 1600, cantidad: 1 }]} />)

    expect(screen.getByText(/Checkout/i)).toBeInTheDocument()
  })
})
