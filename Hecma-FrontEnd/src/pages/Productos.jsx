import { useEffect, useState } from 'react'
import TarjetaProducto from '../components/TarjetaProducto'
import { obtenerProductos } from '../data/productos'

export default function Productos({ agregarAlCarrito }) {
  const [busqueda, setBusqueda] = useState('')
  const [listaProductos, setListaProductos] = useState([])

  useEffect(() => {
    async function cargar() {
      const productos = await obtenerProductos()
      setListaProductos(productos)
    }

    cargar()
  }, [])

  const filtrados = listaProductos.filter((producto) => {
    const texto = busqueda.toLowerCase()
    return (
      producto.nombre.toLowerCase().includes(texto) ||
      (producto.marca || '').toLowerCase().includes(texto)
    )
  })

  return (
    <section>
      <h1 className="mb-4 text-center">Catálogo de aseo</h1>

      <div className="row mb-4 justify-content-center">
        <div className="col-12 col-md-6">
          <input
            type="text"
            className="form-control"
            placeholder="Buscar por nombre o marca..."
            value={busqueda}
            onChange={(e) => setBusqueda(e.target.value)}
          />
        </div>
      </div>

      <div className="row justify-content-center g-4">
        {filtrados.map((producto) => (
          <TarjetaProducto
            key={producto.id}
            id={producto.id}
            nombre={producto.nombre}
            marca={producto.marca}
            precio={producto.precio}
            imagen={producto.imagen}
            agregarAlCarrito={agregarAlCarrito}
          />
        ))}
      </div>
    </section>
  )
}