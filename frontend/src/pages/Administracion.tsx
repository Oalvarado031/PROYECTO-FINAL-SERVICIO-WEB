import { useState, type FormEvent } from 'react'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { api, json, type Autor, type Categoria } from '../api'

export default function Administracion() {
  return (
    <section>
      <h2>Categorías y autores</h2>
      <div className="dos-columnas">
        <Catalogo<Categoria> titulo="Categorías" ruta="/categorias" clave="categorias"
          campo2={{ nombre: 'descripcion', etiqueta: 'Descripción' }} detalle={c => c.descripcion} />
        <Catalogo<Autor> titulo="Autores" ruta="/autores" clave="autores"
          campo2={{ nombre: 'nacionalidad', etiqueta: 'Nacionalidad' }} detalle={a => a.nacionalidad} />
      </div>
    </section>
  )
}

function Catalogo<T extends { id: number; nombre: string }>({ titulo, ruta, clave, campo2, detalle }: {
  titulo: string; ruta: string; clave: string; campo2: { nombre: string; etiqueta: string }; detalle: (x: T) => string | null
}) {
  const qc = useQueryClient()
  const [nombre, setNombre] = useState('')
  const [extra, setExtra] = useState('')
  const [mensaje, setMensaje] = useState('')
  const lista = useQuery({ queryKey: [clave], queryFn: () => api<T[]>(ruta) })

  const crear = useMutation({
    mutationFn: () => api(ruta, json('POST', { nombre, [campo2.nombre]: extra || null })),
    onSuccess: () => { setNombre(''); setExtra(''); setMensaje('Registrado.'); qc.invalidateQueries({ queryKey: [clave] }) },
    onError: e => setMensaje('⚠️ ' + e.message),
  })
  const eliminar = useMutation({
    mutationFn: (id: number) => api(`${ruta}/${id}`, json('DELETE')),
    onSuccess: () => { setMensaje('Eliminado.'); qc.invalidateQueries({ queryKey: [clave] }) },
    onError: e => setMensaje('⚠️ ' + e.message),
  })

  function enviar(e: FormEvent) { e.preventDefault(); setMensaje(''); crear.mutate() }

  return (
    <div className="panel">
      <h3>{titulo}</h3>
      <form className="fila-form" onSubmit={enviar}>
        <input placeholder="Nombre" value={nombre} onChange={e => setNombre(e.target.value)} />
        <input placeholder={campo2.etiqueta} value={extra} onChange={e => setExtra(e.target.value)} />
        <button className="btn" disabled={crear.isPending}>Agregar</button>
      </form>
      {mensaje && <p className="alerta info">{mensaje}</p>}
      {lista.isPending && <p className="estado">Cargando…</p>}
      {lista.isError && <p className="alerta error">{lista.error.message}</p>}
      <ul className="lista">
        {lista.data?.map(x => (
          <li key={x.id}>
            <span><strong>{x.nombre}</strong> <small>{detalle(x)}</small></span>
            <button className="btn-peligro" onClick={() => confirm(`¿Eliminar "${x.nombre}"?`) && eliminar.mutate(x.id)}>Eliminar</button>
          </li>
        ))}
      </ul>
    </div>
  )
}
