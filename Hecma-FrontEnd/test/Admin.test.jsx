import { render, screen, waitFor } from '@testing-library/react'
import * as authData from '../src/data/auth'
import * as productosData from '../src/data/productos'
import Admin from '../src/pages/Admin'

describe('Admin', () => {
  it('muestra admin', async () => {
    vi.spyOn(authData, 'esAdmin').mockReturnValue(true)
    vi.spyOn(productosData, 'obtenerProductos').mockResolvedValue([
      { id: 'cloro-gel', nombre: 'Cloro gel 900 ml', marca: 'J&P Quimicos', precio: 1600, categoria: 'Limpiadores', oferta: false, imagen: '/imagenes/cloro-gel.jpg' },
    ])

    render(<Admin />)

    await waitFor(() => {
      expect(screen.getByText(/Panel admin/i)).toBeInTheDocument()
    })
  })
})
