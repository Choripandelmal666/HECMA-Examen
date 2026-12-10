import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { crearPublicacion, eliminarPublicacion, obtenerBlog } from '../data/api'
import { esAdmin, obtenerUsuarioActual } from '../data/auth'
import SelectorImagen from '../components/SelectorImagen'

const articulosBlog = [
  {
    id: 'pisos-brillantes',
    categoria: 'Consejos',
    titulo: 'Cómo mantener el brillo de los pisos',
    extracto: 'El mantenedor de pisos J&P alarga la limpieza en cerámica, baldosas y mármol.',
    contenidoCompleto: 'El mantenedor de pisos J&P está formulado para pisos duros: cerámicos, baldosas, flexit y mármol. Elimina el polvo y las manchas y resalta el brillo natural. En casa alcanza el formato de 900 ml. Para pasillos y locales, el bidón de 5 litros rinde más y tiene precio especial sobre 3 unidades.',
    imagen: '/imagenes/mantenedor-pisos-900.jpg',
    enlaceProducto: '/productos/mantenedor-pisos-900',
    fecha: '10 de diciembre, 2026',
  },
  {
    id: 'lavaloza-cocina',
    categoria: 'Recomendación',
    titulo: 'Lavalozas para la cocina de cada día',
    extracto: 'Limón de 1 litro o cítricos de 2 litros: los dos cortan la grasa sin dejar olor.',
    contenidoCompleto: 'La lavaloza aroma limón de AILEDA rinde en el lavaplatos diario y protege las manos. Si la cocina es de un local o una familia grande, el formato de 2 litros de cítricos frescos concentra más lavados por envase. HECMA las trae al detalle y con precio menor al llevar 3 unidades.',
    imagen: '/imagenes/lavaloza-limon.jpg',
    enlaceProducto: '/productos/lavaloza-limon',
    fecha: '2 de diciembre, 2026',
  },
  {
    id: 'elegir-detergente',
    categoria: 'Reseña',
    titulo: 'Líquido o polvo: cómo elegir el detergente',
    extracto: 'Rosa y jazmín para ropa de uso frecuente. Polvo de 1 kg cuando se lava por carga.',
    contenidoCompleto: 'El detergente líquido aroma rosa y jazmín trae microcápsulas de fragancia y sirve para el lavado frecuente. El detergente en polvo de 1 kg está pensado para que la suciedad no vuelva a pegarse en la tela. Los dos están en el catálogo de HECMA, con precio de distribuidora.',
    imagen: '/imagenes/detergente-rosa.jpg',
    enlaceProducto: '/productos/detergente-rosa',
    fecha: '25 de noviembre, 2026',
  },
]

export default function Blog() {
  const [articulos, setArticulos] = useState(articulosBlog)
  const [articuloSeleccionado, setArticuloSeleccionado] = useState(null)
  const [titulo, setTitulo] = useState('')
  const [categoria, setCategoria] = useState('Reseña')
  const [extracto, setExtracto] = useState('')
  const [contenido, setContenido] = useState('')
  const [imagen, setImagen] = useState('')
  const [aviso, setAviso] = useState('')
  const sesion = obtenerUsuarioActual()

  useEffect(() => {
    obtenerBlog()
      .then((lista) => {
        if (Array.isArray(lista) && lista.length > 0) {
          setArticulos(lista)
        }
      })
      .catch(() => {})
  }, [])

  async function publicar(e) {
    e.preventDefault()
    if (!titulo.trim() || !contenido.trim() || !imagen) {
      setAviso('El post necesita título, contenido y una imagen.')
      return
    }
    const post = {
      id: titulo.toLowerCase().replaceAll(' ', '-') + '-' + Date.now(),
      categoria,
      titulo: titulo.trim(),
      extracto: extracto.trim() || titulo.trim(),
      contenidoCompleto: contenido.trim(),
      imagen,
      enlaceProducto: null,
      fecha: new Date().toLocaleDateString('es-CL'),
    }
    try {
      const creado = await crearPublicacion(post)
      setArticulos((lista) => [creado, ...lista])
      setTitulo('')
      setExtracto('')
      setContenido('')
      setImagen('')
      setAviso('Post publicado.')
    } catch (error) {
      setAviso(error.message)
    }
  }

  async function borrarPost(id) {
    if (!window.confirm('¿Borrar este post?')) return
    await eliminarPublicacion(id)
    setArticulos((lista) => lista.filter((item) => item.id !== id))
  }

  const abrirModal = (articulo) => {
    setArticuloSeleccionado(articulo)
  }

  const cerrarModal = () => {
    setArticuloSeleccionado(null)
  }

  return (
    <section className="container py-4">
      {/* Encabezado */}
      <div className="text-center text-md-start mb-5">
        <p className="text-uppercase fw-bold text-primary mb-2">HECMA Noticias</p>
        <h1 className="mb-3 titulo-principal">Novedades de la distribuidora</h1>
        <p className="text-secondary col-lg-8 fs-5">
          Consejos de aseo, productos nuevos y recomendaciones para el hogar.
        </p>
      </div>

      {esAdmin(sesion) && (
      <form className="panel-oscuro mb-5 p-4" onSubmit={publicar}>
        <h2 className="h4">Publicar en el blog</h2>
            <div className="row g-3">
              <div className="col-md-8">
                <input className="form-control" placeholder="Título" value={titulo} onChange={(e) => setTitulo(e.target.value)} />
              </div>
              <div className="col-md-4">
                <select className="form-select" value={categoria} onChange={(e) => setCategoria(e.target.value)}>
                  <option>Reseña</option>
                  <option>Recomendación</option>
                  <option>Consejos</option>
                </select>
              </div>
              <div className="col-12">
                <input className="form-control" placeholder="Extracto" value={extracto} onChange={(e) => setExtracto(e.target.value)} />
              </div>
              <div className="col-12">
                <textarea className="form-control" rows="4" placeholder="Contenido" value={contenido} onChange={(e) => setContenido(e.target.value)} />
              </div>
              <div className="col-12">
                <label className="form-label">Imagen del post</label>
                <SelectorImagen id="imagenBlog" preview={imagen} onChange={setImagen} />
              </div>
              <div className="col-12">
                <button type="submit" className="btn btn-primary">Publicar post</button>
              </div>
            </div>
            {aviso && <p className="mt-3 mb-0">{aviso}</p>}
      </form>
      )}

      {/*¡Nos cambiamos! */}
      <div className="panel-oscuro mb-5 p-4 p-md-5">
        <div className="row align-items-center g-4">
          <div className="col-lg-8">
            <span className="badge bg-primary text-dark mb-3 px-3 py-2 text-uppercase fw-bold">
              ¡Gran Noticia!
            </span>
            <h2 className="h2 mb-3">¡Nos cambiamos de casa! 🚚✨</h2>
            <p className="text-secondary mb-4">
              Crecemos junto a ustedes. A partir de este mes nos trasladamos a un nuevo local mucho más amplio, con mayor stock, zona de escucha exclusiva y un rincón de café para los amantes de la buena música.
            </p>
            <div className="d-flex flex-wrap gap-4">
              <div>
                <strong className="d-block text-primary">Nueva Dirección:</strong>
                <span className="small text-light">Av. Providencia 1234, Local 45</span>
              </div>
              <div>
                <strong className="d-block text-primary">Horario de Atención:</strong>
                <span className="small text-light">Lunes a Sábado, 10:00 - 20:00 hrs</span>
              </div>
            </div>
          </div>
          <div className="col-lg-4 text-center">
            <div className="p-4 rounded-3 border border-light border-opacity-15 bg-black bg-opacity-25">
              <h5 className="fw-bold mb-2">¡Te esperamos!</h5>
              <p className="small text-secondary mb-0">Ven a conocer nuestra nueva sucursal con sorpresas y descuentos de inauguración.</p>
            </div>
          </div>
        </div>
      </div>

      {/* Publicaciones */}
      <div className="mb-4 d-flex justify-content-between align-items-center flex-wrap gap-3">
        <h2 className="h4 mb-0 fw-bold">Últimas Publicaciones</h2>
        <div className="btn-group" role="group">
          <button type="button" className="btn btn-outline-light btn-sm active">Todos</button>
          <button type="button" className="btn btn-outline-light btn-sm">Reseñas</button>
          <button type="button" className="btn btn-outline-light btn-sm">Consejos</button>
        </div>
      </div>

      <div className="row g-4">
        {articulos.map((articulo) => (
          <div key={articulo.id} className="col-12 col-md-6 col-lg-4">
            <article className="card-producto h-100 d-flex flex-column">
              <div className="position-relative">
                <img 
                  src={articulo.imagen} 
                  className="card-img-top object-fit-cover" 
                  style={{ height: '220px' }} 
                  alt={articulo.titulo} 
                />
                <span className="position-absolute top-0 start-0 m-3 badge bg-primary text-dark">
                  {articulo.categoria}
                </span>
              </div>
              <div className="card-body p-4 d-flex flex-column flex-grow-1 text-start">
                <small className="text-secondary mb-2">{articulo.fecha}</small>
                <h2 className="h5 mb-2 fw-bold">{articulo.titulo}</h2>
                <p className="text-secondary small mb-4 flex-grow-1">
                  {articulo.extracto}
                </p>
                <div>
                  {}
                  <button 
                    onClick={() => abrirModal(articulo)} 
                    className="btn btn-primary btn-sm px-4"
                  >
                    Leer artículo
                  </button>
                  {esAdmin(sesion) && (
                    <button type="button" className="btn btn-sm btn-danger ms-2" onClick={() => borrarPost(articulo.id)}>
                      Borrar
                    </button>
                  )}
                </div>
              </div>
            </article>
          </div>
        ))}
      </div>

      {}
      {articuloSeleccionado && (
        <div 
          className="modal fade show d-block" 
          tabIndex="-1" 
          style={{ backgroundColor: 'rgba(0, 0, 0, 0.75)', backdropFilter: 'blur(5px)' }}
          onClick={cerrarModal}
        >
          <div 
            className="modal-dialog modal-lg modal-dialog-centered"
            onClick={(e) => e.stopPropagation()}
          >
            <div className="modal-content panel-oscuro border border-light border-opacity-25 shadow-lg">
              <div className="modal-header border-bottom border-light border-opacity-15">
                <div>
                  <span className="badge bg-primary text-dark mb-1">{articuloSeleccionado.categoria}</span>
                  <small className="d-block text-secondary">{articuloSeleccionado.fecha}</small>
                  <h3 className="h4 mb-0 fw-bold text-white">{articuloSeleccionado.titulo}</h3>
                </div>
                <button 
                  type="button" 
                  className="btn-close btn-close-white" 
                  onClick={cerrarModal}
                  aria-label="Cerrar"
                ></button>
              </div>
              <div className="modal-body py-4">
                <img 
                  src={articuloSeleccionado.imagen} 
                  className="img-fluid rounded-3 mb-4 w-100 object-fit-cover shadow" 
                  style={{ maxHeight: '300px' }} 
                  alt={articuloSeleccionado.titulo} 
                />
                <p className="text-secondary fs-6 lh-base mb-0">
                  {articuloSeleccionado.contenidoCompleto}
                </p>
              </div>
              <div className="modal-footer border-top border-light border-opacity-15 d-flex justify-content-between">
                {articuloSeleccionado.enlaceProducto ? (
                  <Link to={articuloSeleccionado.enlaceProducto} className="btn btn-outline-light btn-sm">
                    Ver producto relacionado
                  </Link>
                ) : (
                  <span></span>
                )}
                <button type="button" className="btn btn-secondary btn-sm" onClick={cerrarModal}>
                  Cerrar
                </button>
              </div>
            </div>
          </div>
        </div>
      )}
    </section>
  )
}
