// Cliente HTTP centralizado: añade el token JWT y traduce los errores de la API.
export type Rol = 'ADMIN' | 'LECTOR'
export interface Usuario { id: number; username: string; nombreCompleto: string; email: string; rol: Rol }
export interface Sesion { token: string; usuario: Usuario }
export interface Categoria { id: number; nombre: string; descripcion: string | null }
export interface Autor { id: number; nombre: string; nacionalidad: string | null }
export interface Libro {
  id: number; titulo: string; isbn: string; anioPublicacion: number | null
  stockTotal: number; stockDisponible: number; categoria: Categoria; autores: Autor[]
}
export interface Prestamo {
  id: number; libroId: number; libroTitulo: string; usuarioId: number; username: string; nombreUsuario: string
  fechaPrestamo: string; fechaLimite: string; fechaDevolucion: string | null; estado: 'ACTIVO' | 'DEVUELTO'; vencido: boolean
}
export interface Pagina<T> { contenido: T[]; pagina: number; tamanio: number; totalElementos: number; totalPaginas: number; ultima: boolean }

export class ApiError extends Error {
  constructor(public status: number, message: string, public campos?: Record<string, string>) { super(message) }
}

const BASE = '/api/v1'
const CLAVE = 'biblioteca.sesion'

export const sesionStore = {
  leer(): Sesion | null {
    const s = localStorage.getItem(CLAVE)
    return s ? (JSON.parse(s) as Sesion) : null
  },
  guardar(s: Sesion) { localStorage.setItem(CLAVE, JSON.stringify(s)) },
  borrar() { localStorage.removeItem(CLAVE) },
}

let alExpirar: () => void = () => {}
export function onSesionExpirada(fn: () => void) { alExpirar = fn }

export async function api<T>(ruta: string, opciones: RequestInit = {}): Promise<T> {
  const sesion = sesionStore.leer()
  const headers: Record<string, string> = { 'Content-Type': 'application/json' }
  if (sesion) headers.Authorization = `Bearer ${sesion.token}`
  let res: Response
  try {
    res = await fetch(BASE + ruta, { ...opciones, headers: { ...headers, ...(opciones.headers as object) } })
  } catch {
    throw new ApiError(0, 'No se pudo conectar con el servidor')
  }
  if (res.status === 401 && sesion) { alExpirar(); throw new ApiError(401, 'La sesión expiró, inicie sesión de nuevo') }
  if (res.status === 204) return undefined as T
  const cuerpo = await res.json().catch(() => null)
  if (!res.ok) {
    const msg = cuerpo?.mensaje ?? (res.status === 403 ? 'No tiene permisos para esta operación' : `Error ${res.status}`)
    throw new ApiError(res.status, msg, cuerpo?.campos ?? undefined)
  }
  return cuerpo as T
}

export const json = (metodo: string, datos?: unknown): RequestInit => ({ method: metodo, body: datos ? JSON.stringify(datos) : undefined })
