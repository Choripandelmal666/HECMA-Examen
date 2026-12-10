import { render, screen, waitFor } from '@testing-library/react'
import * as productosData from '../src/data/productos'
import Categorias from '../src/pages/Categorias'

describe('Valida que las categorías se muestren', () => {
  it('muestra categorías', async () => {
    vi.spyOn(productosData, 'obtenerProductos').mockResolvedValue([
      { id: 'cloro-gel', nombre: 'Cloro gel 900 ml', marca: 'J&P Quimicos', precio: 1600, categoria: 'Limpiadores', oferta: false, imagen: '/imagenes/cloro-gel.jpg' },
      { id: 'trapero', nombre: 'Trapero con ojal', marca: 'Importado', precio: 700, categoria: 'Complementos', oferta: true, imagen: '/imagenes/trapero.jpg' },
    ])

    render(<Categorias agregarAlCarrito={vi.fn()} />)

    await waitFor(() => {
      expect(screen.getByText(/Categorías/i)).toBeInTheDocument()
    })
  })
})
