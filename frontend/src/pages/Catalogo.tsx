import { useState, type FormEvent } from 'react'
import { keepPreviousData, useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { api, json, type Autor, type Categoria, type Libro, type Pagina } from '../api'

const vacio = { titulo: '', isbn: '', anioPublicacion: '', stockTotal: '1', categoriaId: '', autoresIds: [] as number[] }

export default function Catalogo({ esAdmin }: { esAdmin: boolean }) {
  const qc = useQueryClient()
  const [titulo, setTitulo] = useState('')
  const [categoriaId, setCategoriaId] = useState('')
  const [soloDisponibles, setSoloDisponibles] = useState(false)
  const [pagina, setPagina] = useState(0)
  const [editando, setEditando] = useState<Libro | null>(null)
  const [formAbierto, setFormAbierto] = useState(false)
  const [mensaje, setMensaje] = useState('')

  const params = new URLSearchParams({ pagina: String(pagina), tamanio: '6', soloDisponibles: String(soloDisponibles) })
  if (titulo.trim()) params.set('titulo', titulo.trim())
  if (categoriaId) params.set('categoriaId', categoriaId)

  const libros = useQuery({
    queryKey: ['libros', params.toString()],
    queryFn: () => api<Pagina<Libro>>(`/libros?${params}`),
    placeholderData: keepPreviousData,
  })
  const categorias = useQuery({ queryKey: ['categorias'], queryFn: () => api<Categoria[]>('/categorias') })

  const prestar = useMutation({
    mutationFn: (libroId: number) => api('/prestamos', json('POST', { libroId })),
    onSuccess: () => {
      setMensaje('✅ Préstamo registrado. Fecha límite: 14 días.')
      qc.invalidateQueries({ queryKey: ['libros'] })
      qc.invalidateQueries({ queryKey: ['prestamos'] })
    },
    onError: e => setMensaje('⚠️ ' + e.message),
  })
  const eliminar = useMutation({
    mutationFn: (id: number) => api(`/libros/${id}`, json('DELETE')),
    onSuccess: () => { setMensaje('Libro eliminado.'); qc.invalidateQueries({ queryKey: ['libros'] }) },
    onError: e => setMensaje('⚠️ ' + e.message),
  })

  return (
    <section>
      <div className="encabezado">
        <h2>Catálogo de libros</h2>
        {esAdmin && <button className="btn" onClick={() => { setEditando(null); setFormAbierto(true) }}>+ Nuevo libro</button>}
      </div>

      <div className="filtros">
        <input placeholder="Buscar por título…" value={titulo} onChange={e => { setTitulo(e.target.value); setPagina(0) }} />
        <select value={categoriaId} onChange={e => { setCategoriaId(e.target.value); setPagina(0) }}>
          <option value="">Todas las categorías</option>
          {categorias.data?.map(c => <option key={c.id} value={c.id}>{c.nombre}</option>)}
        </select>
        <label className="check"><input type="checkbox" checked={soloDisponibles} onChange={e => { setSoloDisponibles(e.target.checked); setPagina(0) }} /> Solo disponibles</label>
      </div>

      {mensaje && <p className="alerta info" onClick={() => setMensaje('')}>{mensaje}</p>}
      {formAbierto && <FormLibro libro={editando} onCerrar={() => setFormAbierto(false)} onGuardado={m => { setMensaje(m); setFormAbierto(false) }} />}

      {libros.isPending && <p className="estado">Cargando libros…</p>}
      {libros.isError && <div className="alerta error">{libros.error.message} <button className="btn-sec" onClick={() => libros.refetch()}>Reintentar</button></div>}
      {libros.data && libros.data.contenido.length === 0 && <p className="estado">No hay libros que coincidan con la búsqueda.</p>}

      <div className="grid">
        {libros.data?.contenido.map(l => (
          <article key={l.id} className="card">
            <span className="chip">{l.categoria.nombre}</span>
            <h3>{l.titulo}</h3>
            <p className="autores">{l.autores.map(a => a.nombre).join(', ')}</p>
            <p className="meta">ISBN {l.isbn}{l.anioPublicacion ? ` · ${l.anioPublicacion}` : ''}</p>
            <p className={l.stockDisponible > 0 ? 'stock ok' : 'stock agotado'}>
              {l.stockDisponible > 0 ? `${l.stockDisponible} de ${l.stockTotal} disponibles` : 'Sin ejemplares disponibles'}
            </p>
            <div className="acciones">
              {!esAdmin && <button className="btn" disabled={l.stockDisponible === 0 || prestar.isPending} onClick={() => prestar.mutate(l.id)}>Solicitar préstamo</button>}
              {esAdmin && <>
                <button className="btn-sec" onClick={() => { setEditando(l); setFormAbierto(true) }}>Editar</button>
                <button className="btn-peligro" onClick={() => confirm(`¿Eliminar "${l.titulo}"?`) && eliminar.mutate(l.id)}>Eliminar</button>
              </>}
            </div>
          </article>
        ))}
      </div>

      {libros.data && libros.data.totalPaginas > 1 && (
        <div className="paginacion">
          <button className="btn-sec" disabled={pagina === 0} onClick={() => setPagina(p => p - 1)}>← Anterior</button>
          <span>Página {libros.data.pagina + 1} de {libros.data.totalPaginas} · {libros.data.totalElementos} libros</span>
          <button className="btn-sec" disabled={libros.data.ultima} onClick={() => setPagina(p => p + 1)}>Siguiente →</button>
        </div>
      )}
    </section>
  )
}

function FormLibro({ libro, onCerrar, onGuardado }: { libro: Libro | null; onCerrar: () => void; onGuardado: (m: string) => void }) {
  const qc = useQueryClient()
  const categorias = useQuery({ queryKey: ['categorias'], queryFn: () => api<Categoria[]>('/categorias') })
  const autores = useQuery({ queryKey: ['autores'], queryFn: () => api<Autor[]>('/autores') })
  const [f, setF] = useState(libro ? {
    titulo: libro.titulo, isbn: libro.isbn, anioPublicacion: libro.anioPublicacion?.toString() ?? '',
    stockTotal: String(libro.stockTotal), categoriaId: String(libro.categoria.id), autoresIds: libro.autores.map(a => a.id),
  } : vacio)

  const guardar = useMutation({
    mutationFn: () => {
      const datos = {
        titulo: f.titulo, isbn: f.isbn, anioPublicacion: f.anioPublicacion ? Number(f.anioPublicacion) : null,
        stockTotal: f.stockTotal === '' ? null : Number(f.stockTotal), categoriaId: f.categoriaId ? Number(f.categoriaId) : null, autoresIds: f.autoresIds,
      }
      return libro ? api(`/libros/${libro.id}`, json('PUT', datos)) : api('/libros', json('POST', datos))
    },
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['libros'] }); onGuardado(libro ? 'Libro actualizado.' : 'Libro registrado.') },
  })
  const campos = (guardar.error as { campos?: Record<string, string> } | null)?.campos ?? {}
  const err = (k: string) => campos[k] && <span className="err-campo">{campos[k]}</span>

  function enviar(e: FormEvent) { e.preventDefault(); guardar.mutate() }

  return (
    <form className="panel" onSubmit={enviar}>
      <h3>{libro ? 'Editar libro' : 'Nuevo libro'}</h3>
      <div className="form-grid">
        <label>Título<input value={f.titulo} onChange={e => setF({ ...f, titulo: e.target.value })} />{err('titulo')}</label>
        <label>ISBN<input value={f.isbn} onChange={e => setF({ ...f, isbn: e.target.value })} />{err('isbn')}</label>
        <label>Año<input type="number" value={f.anioPublicacion} onChange={e => setF({ ...f, anioPublicacion: e.target.value })} />{err('anioPublicacion')}</label>
        <label>Ejemplares<input type="number" value={f.stockTotal} onChange={e => setF({ ...f, stockTotal: e.target.value })} />{err('stockTotal')}</label>
        <label>Categoría
          <select value={f.categoriaId} onChange={e => setF({ ...f, categoriaId: e.target.value })}>
            <option value="">Seleccione…</option>
            {categorias.data?.map(c => <option key={c.id} value={c.id}>{c.nombre}</option>)}
          </select>{err('categoriaId')}
        </label>
        <label>Autores (Ctrl/Cmd para varios)
          <select multiple value={f.autoresIds.map(String)} onChange={e => setF({ ...f, autoresIds: Array.from(e.target.selectedOptions, o => Number(o.value)) })}>
            {autores.data?.map(a => <option key={a.id} value={a.id}>{a.nombre}</option>)}
          </select>{err('autoresIds')}
        </label>
      </div>
      {guardar.error && Object.keys(campos).length === 0 && <p className="alerta error">{guardar.error.message}</p>}
      <div className="acciones">
        <button className="btn" disabled={guardar.isPending}>{guardar.isPending ? 'Guardando…' : 'Guardar'}</button>
        <button type="button" className="btn-sec" onClick={onCerrar}>Cancelar</button>
      </div>
    </form>
  )
}
