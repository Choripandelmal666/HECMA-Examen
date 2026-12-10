import { API_URL, pedirJSON } from './api'

const CLAVE_PRODUCTOS = 'hecmaProductos'

export const listaProductos = [
  {
    id: 'mantenedor-pisos-900',
    nombre: 'Mantenedor de pisos 900 ml',
    marca: 'J&P Químicos',
    precio: 1000,
    anio: '2026',
    categoria: 'Limpiadores multipropósito',
    oferta: true,
    imagen: '/imagenes/mantenedor-pisos-900.jpg',
    descripcion: 'Elimina polvo y manchas en cerámica, baldosas, flexit y mármol. Resalta el brillo natural.'
  },
  {
    id: 'mantenedor-pisos-5l',
    nombre: 'Mantenedor de pisos 5 lts',
    marca: 'J&P Químicos',
    precio: 3500,
    anio: '2026',
    categoria: 'Limpiadores multipropósito',
    oferta: false,
    imagen: '/imagenes/mantenedor-pisos-5l.jpg',
    descripcion: 'Formato de bidón para locales y pasillos. Misma fórmula del mantenedor de 900 ml.'
  },
  {
    id: 'cloro-gel',
    nombre: 'Cloro gel 900 ml',
    marca: 'J&P Químicos',
    precio: 1600,
    anio: '2026',
    categoria: 'Limpiadores multipropósito',
    oferta: false,
    imagen: '/imagenes/cloro-gel.jpg',
    descripcion: 'Limpiador desinfectante espeso. Se adhiere a la superficie y remueve la suciedad.'
  },
  {
    id: 'limpia-vidrios',
    nombre: 'Limpia vidrios gatillo 500 ml',
    marca: 'J&P Químicos',
    precio: 1700,
    anio: '2026',
    categoria: 'Limpiadores multipropósito',
    oferta: false,
    imagen: '/imagenes/limpia-vidrios.jpg',
    descripcion: 'Limpia vidrios y superficies delicadas sin dejar manchas ni aureolas.'
  },
  {
    id: 'multiproposito-pino',
    nombre: 'Multipropósito Poder 4X pino 600 ml',
    marca: 'AILEDA',
    precio: 2500,
    anio: '2026',
    categoria: 'Limpiadores multipropósito',
    oferta: false,
    imagen: '/imagenes/multiproposito-pino.jpg',
    descripcion: 'Limpiador antibacteriano aroma pino fresco. Saca manchas rebeldes.'
  },
  {
    id: 'desengrasante-cocina',
    nombre: 'Desengrasante cocina y baño 500 ml',
    marca: 'J&P Químicos',
    precio: 1900,
    anio: '2026',
    categoria: 'Lavalozas y desengrasantes',
    oferta: false,
    imagen: '/imagenes/desengrasante-cocina.jpg',
    descripcion: 'Remueve grasa y restos de suciedad en cocina y baño.'
  },
  {
    id: 'lavaloza-limon',
    nombre: 'Lavaloza aroma limón 1 lt',
    marca: 'AILEDA',
    precio: 2800,
    anio: '2026',
    categoria: 'Lavalozas y desengrasantes',
    oferta: true,
    imagen: '/imagenes/lavaloza-limon.jpg',
    descripcion: 'Fórmula antigrasa. Protege las manos y elimina bacterias.'
  },
  {
    id: 'lavaloza-citricos',
    nombre: 'Lavaloza cítricos frescos 2 lts',
    marca: 'AILEDA',
    precio: 5000,
    anio: '2026',
    categoria: 'Lavalozas y desengrasantes',
    oferta: false,
    imagen: '/imagenes/lavaloza-citricos.jpg',
    descripcion: 'Formato de 2 litros para cocina de alto uso. Aroma cítricos frescos.'
  },
  {
    id: 'detergente-rosa',
    nombre: 'Detergente líquido rosa y jazmín 2 lts',
    marca: 'AILEDA',
    precio: 7000,
    anio: '2026',
    categoria: 'Detergentes y suavizantes',
    oferta: true,
    imagen: '/imagenes/detergente-rosa.jpg',
    descripcion: 'Detergente biodegradable con microcápsulas de aroma rosa y jazmín.'
  },
  {
    id: 'detergente-polvo',
    nombre: 'Detergente en polvo 1 kg',
    marca: 'AILEDA',
    precio: 2400,
    anio: '2026',
    categoria: 'Detergentes y suavizantes',
    oferta: false,
    imagen: '/imagenes/detergente-polvo.jpg',
    descripcion: 'Evita que la suciedad vuelva a depositarse en los tejidos. Formato 1 kg.'
  },
  {
    id: 'papelero',
    nombre: 'Papelero multiuso 18x30 cm',
    marca: 'Importado',
    precio: 3100,
    anio: '2026',
    categoria: 'Complementos de limpieza',
    oferta: false,
    imagen: '/imagenes/papelero.jpg',
    descripcion: 'Papelero de plástico resistente con patrón tipo madera.'
  },
  {
    id: 'trapero',
    nombre: 'Trapero con ojal blanco 52x68 cm',
    marca: 'Importado',
    precio: 700,
    anio: '2026',
    categoria: 'Complementos de limpieza',
    oferta: true,
    imagen: '/imagenes/trapero.jpg',
    descripcion: 'Buen poder de secado. No se contrae ni se deforma al lavarlo.'
  },
]

function leerLocal() {
  const datos = localStorage.getItem(CLAVE_PRODUCTOS)
  if (!datos) {
    localStorage.setItem(CLAVE_PRODUCTOS, JSON.stringify(listaProductos))
    return listaProductos
  }

  try {
    const lista = JSON.parse(datos)
    if (!Array.isArray(lista) || !lista[0]?.categoria) {
      localStorage.setItem(CLAVE_PRODUCTOS, JSON.stringify(listaProductos))
      return listaProductos
    }
    return lista
  } catch {
    localStorage.setItem(CLAVE_PRODUCTOS, JSON.stringify(listaProductos))
    return listaProductos
  }
}

export async function obtenerProductos() {
  try {
    const productos = await pedirJSON(`${API_URL}/productos`)
    if (Array.isArray(productos) && productos.length > 0) {
      localStorage.setItem(CLAVE_PRODUCTOS, JSON.stringify(productos))
      return productos
    }
    return leerLocal()
  } catch (error) {
    console.warn('No se pudo conectar a la API; usando datos locales.', error)
    return leerLocal()
  }
}

export async function agregarProducto(producto) {
  try {
    const nuevo = await pedirJSON(`${API_URL}/productos`, {
      method: 'POST',
      body: JSON.stringify(producto),
    })
    return nuevo
  } catch (error) {
    const lista = leerLocal()
    const actualizada = [...lista, producto]
    localStorage.setItem(CLAVE_PRODUCTOS, JSON.stringify(actualizada))
    return producto
  }
}

export async function eliminarProducto(id) {
  try {
    await pedirJSON(`${API_URL}/productos/${id}`, {
      method: 'DELETE',
    })
    return id
  } catch (error) {
    const lista = leerLocal().filter((item) => item.id !== id)
    localStorage.setItem(CLAVE_PRODUCTOS, JSON.stringify(lista))
    return id
  }
}

export function guardarProductos(lista) {
  localStorage.setItem(CLAVE_PRODUCTOS, JSON.stringify(lista))
}
