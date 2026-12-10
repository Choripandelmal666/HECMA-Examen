import { render, screen, waitFor } from '@testing-library/react'
import * as productosData from '../src/data/productos'
import DetalleProducto from '../src/pages/DetalleProducto'

describe('Valida que el detalle del producto se muestre', () => {
  it('muestra el producto', async () => {
    vi.spyOn(productosData, 'obtenerProductos').mockResolvedValue([
      { id: 'cloro-gel', nombre: 'Cloro gel 900 ml', marca: 'J&P Quimicos', precio: 1600, anio: '2026', descripcion: 'Limpiador desinfectante.', imagen: '/imagenes/cloro-gel.jpg' },
    ])

    render(<DetalleProducto agregarAlCarrito={vi.fn()} />)

    await waitFor(() => {
      expect(screen.getByText(/Cloro gel 900 ml/i)).toBeInTheDocument()
    })
  })
})
