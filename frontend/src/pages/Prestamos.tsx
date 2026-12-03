import { useState } from 'react'
import { keepPreviousData, useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { api, json, type Pagina, type Prestamo } from '../api'

export default function Prestamos({ esAdmin }: { esAdmin: boolean }) {
  const qc = useQueryClient()
  const [estado, setEstado] = useState('')
  const [pagina, setPagina] = useState(0)
  const [mensaje, setMensaje] = useState('')

  const params = new URLSearchParams({ pagina: String(pagina), tamanio: '10' })
  if (estado) params.set('estado', estado)
  const ruta = esAdmin ? `/prestamos?${params}` : `/prestamos/mios?${params}`

  const prestamos = useQuery({ queryKey: ['prestamos', ruta], queryFn: () => api<Pagina<Prestamo>>(ruta), placeholderData: keepPreviousData })

  const devolver = useMutation({
    mutationFn: (id: number) => api(`/prestamos/${id}/devolucion`, json('PUT')),
    onSuccess: () => {
      setMensaje('Devolución registrada.')
      qc.invalidateQueries({ queryKey: ['prestamos'] })
      qc.invalidateQueries({ queryKey: ['libros'] })
    },
    onError: e => setMensaje('⚠️ ' + e.message),
  })

  const activos = prestamos.data?.contenido.filter(p => p.estado === 'ACTIVO').length ?? 0

  return (
    <section>
      <div className="encabezado">
        <h2>{esAdmin ? 'Préstamos' : 'Mis préstamos'}</h2>
        <select value={estado} onChange={e => { setEstado(e.target.value); setPagina(0) }}>
          <option value="">Todos</option>
          <option value="ACTIVO">Activos</option>
          <option value="DEVUELTO">Devueltos</option>
        </select>
      </div>
      {!esAdmin && <p className="estado">Puede tener hasta 3 préstamos activos. Activos en esta página: {activos}</p>}
      {mensaje && <p className="alerta info" onClick={() => setMensaje('')}>{mensaje}</p>}
      {prestamos.isPending && <p className="estado">Cargando préstamos…</p>}
      {prestamos.isError && <div className="alerta error">{prestamos.error.message} <button className="btn-sec" onClick={() => prestamos.refetch()}>Reintentar</button></div>}
      {prestamos.data && prestamos.data.contenido.length === 0 && <p className="estado">No hay préstamos registrados.</p>}
      {prestamos.data && prestamos.data.contenido.length > 0 && (
        <table className="tabla">
          <thead>
            <tr><th>#</th><th>Libro</th>{esAdmin && <th>Usuario</th>}<th>Préstamo</th><th>Límite</th><th>Estado</th><th></th></tr>
          </thead>
          <tbody>
            {prestamos.data.contenido.map(p => (
              <tr key={p.id}>
                <td>{p.id}</td>
                <td>{p.libroTitulo}</td>
                {esAdmin && <td>{p.nombreUsuario} <small>({p.username})</small></td>}
                <td>{p.fechaPrestamo}</td>
                <td>{p.fechaLimite}</td>
                <td>
                  <span className={`estado-chip ${p.vencido ? 'vencido' : p.estado.toLowerCase()}`}>
                    {p.vencido ? 'VENCIDO' : p.estado}
                  </span>
                  {p.fechaDevolucion && <small> {p.fechaDevolucion}</small>}
                </td>
                <td>{p.estado === 'ACTIVO' && <button className="btn-sec" disabled={devolver.isPending} onClick={() => devolver.mutate(p.id)}>Devolver</button>}</td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
      {prestamos.data && prestamos.data.totalPaginas > 1 && (
        <div className="paginacion">
          <button className="btn-sec" disabled={pagina === 0} onClick={() => setPagina(p => p - 1)}>← Anterior</button>
          <span>Página {prestamos.data.pagina + 1} de {prestamos.data.totalPaginas}</span>
          <button className="btn-sec" disabled={prestamos.data.ultima} onClick={() => setPagina(p => p + 1)}>Siguiente →</button>
        </div>
      )}
    </section>
  )
}
