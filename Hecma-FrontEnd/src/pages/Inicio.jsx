import { Link } from 'react-router-dom'

const destacados = [
  {
    id: 'mantenedor-pisos-900',
    nombre: 'Mantenedor de pisos 900 ml',
    marca: 'J&P Químicos',
    precio: 1000,
    categoria: 'Limpiadores',
    descripcion: 'Especial para pisos duros. Resalta el brillo natural.',
    imagen: '/imagenes/mantenedor-pisos-900.jpg',
  },
  {
    id: 'lavaloza-limon',
    nombre: 'Lavaloza aroma limón 1 lt',
    marca: 'AILEDA',
    precio: 2800,
    categoria: 'Lavalozas',
    descripcion: 'Corta la grasa de la loza y protege las manos.',
    imagen: '/imagenes/lavaloza-limon.jpg',
  },
  {
    id: 'detergente-rosa',
    nombre: 'Detergente rosa y jazmín 2 lts',
    marca: 'AILEDA',
    precio: 7000,
    categoria: 'Detergentes',
    descripcion: 'Fragancia duradera para el lavado frecuente.',
    imagen: '/imagenes/detergente-rosa.jpg',
  },
]

export default function Inicio() {
  return (
    <div>
      <section className="hero-hecma mb-5">
        <div className="row align-items-center g-4">
          <div className="col-lg-5">
            <p className="text-uppercase fw-bold mb-2 hero-kicker">Nuevos productos</p>
            <h1 className="display-5 mb-3">NUEVOS PRODUCTOS!!</h1>
            <p className="fs-5 mb-4">
              Descubre nuestra nueva línea de productos de limpieza para el hogar y el local. Calidad y precio al detalle, para que mantengas tus espacios impecables.
            </p>
            <div className="d-flex flex-wrap gap-3">
              <Link to="/productos/mantenedor-pisos-900" className="btn btn-primary fw-bold px-4">
                COMPRA YA
              </Link>
              <span className="btn btn-precio">$1.000</span>
            </div>
          </div>
          <div className="col-lg-7">
            <div id="carruselHecma" className="carousel slide carrusel-hecma" data-bs-ride="carousel">
              <div className="carousel-inner">
                {destacados.map((producto, index) => (
                  <div key={producto.id} className={`carousel-item ${index === 0 ? 'active' : ''}`}>
                    <img
                      src={index === 0 ? '/referencia-hecma/products/hero-mantenedor.png' : producto.imagen}
                      className="d-block w-100 foto-producto"
                      alt={producto.nombre}
                    />
                  </div>
                ))}
              </div>
              <button className="carousel-control-prev" type="button" data-bs-target="#carruselHecma" data-bs-slide="prev">
                <span className="carousel-control-prev-icon" aria-hidden="true"></span>
                <span className="visually-hidden">Anterior</span>
              </button>
              <button className="carousel-control-next" type="button" data-bs-target="#carruselHecma" data-bs-slide="next">
                <span className="carousel-control-next-icon" aria-hidden="true"></span>
                <span className="visually-hidden">Siguiente</span>
              </button>
            </div>
          </div>
        </div>
      </section>

      <section>
        <div className="text-center mb-4">
          <h2>También te puede interesar...</h2>
          <p>Aseo para el hogar y el local, con precio al detalle.</p>
        </div>
        <div className="row g-4 justify-content-center">
          {destacados.map((producto) => (
            <div key={producto.id} className="col-12 col-md-6 col-lg-4">
              <div className="card-producto h-100 d-flex flex-column">
                <img src={producto.imagen} className="foto-producto" alt={producto.nombre} />
                <div className="card-body p-4 d-flex flex-column flex-grow-1">
                  <small className="text-uppercase fw-bold marca">{producto.marca}</small>
                  <h3 className="h5 mt-2">{producto.nombre}</h3>
                  <p className="mb-3">{producto.descripcion}</p>
                  <p className="fw-bold mb-3">${producto.precio.toLocaleString('es-CL')}</p>
                  <Link to={`/productos/${producto.id}`} className="btn btn-primary mt-auto">
                    Ver producto
                  </Link>
                </div>
              </div>
            </div>
          ))}
        </div>
      </section>
    </div>
  )
}
