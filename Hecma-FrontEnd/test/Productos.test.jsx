import { render, screen, waitFor } from '@testing-library/react'
import * as productosData from '../src/data/productos'
import Productos from '../src/pages/Productos'

describe('Valida que los productos se muestren', () => {
  it('muestra productos', async () => {
    vi.spyOn(productosData, 'obtenerProductos').mockResolvedValue([
      { id: 'cloro-gel', nombre: 'Cloro gel 900 ml', marca: 'J&P Quimicos', precio: 1600, categoria: 'Limpiadores', oferta: false, imagen: '/imagenes/cloro-gel.jpg' },
      { id: 'trapero', nombre: 'Trapero con ojal', marca: 'Importado', precio: 700, categoria: 'Complementos', oferta: true, imagen: '/imagenes/trapero.jpg' },
    ])

    render(<Productos agregarAlCarrito={vi.fn()} />)

    await waitFor(() => {
      expect(screen.getByText(/Cloro gel 900 ml/i)).toBeInTheDocument()
    })
  })
})
