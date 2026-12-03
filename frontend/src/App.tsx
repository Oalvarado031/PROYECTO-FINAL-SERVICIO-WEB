import { useEffect, useState } from 'react'
import { useQueryClient } from '@tanstack/react-query'
import { onSesionExpirada, sesionStore, type Sesion } from './api'
import Login from './pages/Login'
import Catalogo from './pages/Catalogo'
import Prestamos from './pages/Prestamos'
import Administracion from './pages/Administracion'

type Vista = 'catalogo' | 'prestamos' | 'admin'

export default function App() {
  const [sesion, setSesion] = useState<Sesion | null>(sesionStore.leer())
  const [vista, setVista] = useState<Vista>('catalogo')
  const qc = useQueryClient()

  function salir() {
    sesionStore.borrar()
    qc.clear()
    setSesion(null)
    setVista('catalogo')
  }

  useEffect(() => { onSesionExpirada(salir) })

  if (!sesion) return <Login onLogin={s => { sesionStore.guardar(s); setSesion(s) }} />

  const esAdmin = sesion.usuario.rol === 'ADMIN'
  const menu: { id: Vista; texto: string }[] = [
    { id: 'catalogo', texto: '📚 Catálogo' },
    { id: 'prestamos', texto: esAdmin ? '🔄 Préstamos' : '🔄 Mis préstamos' },
    ...(esAdmin ? [{ id: 'admin' as Vista, texto: '⚙️ Categorías y autores' }] : []),
  ]

  return (
    <div className="layout">
      <aside className="sidebar">
        <div className="marca">
          <span className="marca-logo">UAM</span>
          <strong>BIBLIOTECA</strong>
          <small>Servicios Web · SIS0421</small>
        </div>
        <nav className="menu">
          {menu.map(m => (
            <button key={m.id} className={vista === m.id ? 'activo' : ''} onClick={() => setVista(m.id)}>{m.texto}</button>
          ))}
        </nav>
      </aside>
      <div className="contenido">
        <header className="topbar">
          <span>{sesion.usuario.nombreCompleto} <span className="badge">{sesion.usuario.rol}</span></span>
          <button className="btn-sec" onClick={salir}>Cerrar sesión</button>
        </header>
        <main className="pagina">
          {vista === 'catalogo' && <Catalogo esAdmin={esAdmin} />}
          {vista === 'prestamos' && <Prestamos esAdmin={esAdmin} />}
          {vista === 'admin' && esAdmin && <Administracion />}
        </main>
      </div>
    </div>
  )
}
