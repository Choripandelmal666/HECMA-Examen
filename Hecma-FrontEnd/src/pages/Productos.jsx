import { useEffect, useState } from 'react'
import TarjetaProducto from '../components/TarjetaProducto'
import { obtenerProductos } from '../data/productos'

export default function Productos({ agregarAlCarrito }) {
  const [busqueda, setBusqueda] = useState('')
  const [listaProductos, setListaProductos] = useState([])
  const [categoria, setCategoria] = useState('Todas')
  const [orden, setOrden] = useState('destacados')

  useEffect(() => {
    async function cargar() {
      const productos = await obtenerProductos()
      setListaProductos(productos)
    }

    cargar()
  }, [])

  const categorias = ['Todas', ...new Set(listaProductos.map((producto) => producto.categoria).filter(Boolean))]

  const filtrados = listaProductos
    .filter((producto) => {
      const texto = busqueda.trim().toLowerCase()
      const coincideBusqueda = !texto ||
        producto.nombre.toLowerCase().includes(texto) ||
        (producto.marca || '').toLowerCase().includes(texto)
      const coincideCategoria = categoria === 'Todas' || producto.categoria === categoria
      return coincideBusqueda && coincideCategoria
    })
    .sort((a, b) => {
      if (orden === 'precio') return Number(a.precio) - Number(b.precio)
      if (orden === 'nombre') return a.nombre.localeCompare(b.nombre, 'es')
      return 0
    })

  return (
    <section className="catalogo-hecma">
      <header className="catalogo-cabecera">
        <div>
          <p className="catalogo-eyebrow">Compra directa</p>
          <h1>Catálogo</h1>
          <p>Productos de limpieza al detalle y con precio especial por volumen.</p>
        </div>
      </header>

      <div className="catalogo-contenido">
        <div className="catalogo-tools">
          <input
            type="search"
            className="form-control catalogo-busqueda"
            placeholder="Buscar producto o marca"
            value={busqueda}
            onChange={(e) => setBusqueda(e.target.value)}
          />
          <select
            className="form-select catalogo-orden"
            value={orden}
            onChange={(e) => setOrden(e.target.value)}
          >
            <option value="destacados">Ordenar: destacados</option>
            <option value="precio">Precio: menor a mayor</option>
            <option value="nombre">Nombre: A a Z</option>
          </select>
        </div>

        <div className="catalogo-chips">
          {categorias.map((nombre) => (
            <button
              key={nombre}
              type="button"
              className={`catalogo-chip ${categoria === nombre ? 'active' : ''}`}
              onClick={() => setCategoria(nombre)}
            >
              {nombre}
            </button>
          ))}
        </div>

        <div className="catalogo-layout">
          <aside className="catalogo-filtros">
            <h2>Categorías</h2>
            {categorias.map((nombre) => (
              <label key={nombre}>
                <input
                  type="radio"
                  name="categoria"
                  value={nombre}
                  checked={categoria === nombre}
                  onChange={() => setCategoria(nombre)}
                />
                <span>{nombre}</span>
              </label>
            ))}
          </aside>

          <div className="catalogo-resultados">
            <div className="catalogo-resultados-linea">
              <span>{filtrados.length} productos encontrados</span>
              <span>Precios en pesos chilenos</span>
            </div>
            {filtrados.length === 0 ? (
              <div className="catalogo-vacio">
                <h2>Sin resultados</h2>
                <p>Prueba con otro término o categoría.</p>
              </div>
            ) : (
              <div className="row justify-content-center g-3 catalogo-grid">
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
            )}
          </div>
        </div>
      </div>
    </section>
  )
}