import { useState, type FormEvent } from 'react'
import { useMutation } from '@tanstack/react-query'
import { api, json, type Sesion, type Usuario } from '../api'

export default function Login({ onLogin }: { onLogin: (s: Sesion) => void }) {
  const [modo, setModo] = useState<'login' | 'registro'>('login')
  const [form, setForm] = useState({ username: '', password: '', nombreCompleto: '', email: '' })
  const [aviso, setAviso] = useState('')

  const login = useMutation({
    mutationFn: () => api<{ token: string; usuario: Usuario }>('/auth/login', json('POST', { username: form.username, password: form.password })),
    onSuccess: r => onLogin({ token: r.token, usuario: r.usuario }),
  })
  const registro = useMutation({
    mutationFn: () => api<Usuario>('/auth/registro', json('POST', form)),
    onSuccess: () => { setModo('login'); setAviso('Cuenta creada. Ya puede iniciar sesión.') },
  })
  const activa = modo === 'login' ? login : registro
  const campos = (activa.error as { campos?: Record<string, string> } | null)?.campos

  function enviar(e: FormEvent) {
    e.preventDefault()
    setAviso('')
    activa.mutate()
  }
  const set = (k: keyof typeof form) => (e: React.ChangeEvent<HTMLInputElement>) => setForm({ ...form, [k]: e.target.value })

  return (
    <div className="login-fondo">
      <form className="login-card" onSubmit={enviar}>
        <div className="login-marca"><span className="marca-logo">UAM</span><h1>Biblioteca</h1></div>
        <p className="sub">{modo === 'login' ? 'Inicie sesión para continuar' : 'Registro de lector'}</p>
        <label>Usuario<input value={form.username} onChange={set('username')} autoComplete="username" autoFocus /></label>
        {campos?.username && <span className="err-campo">{campos.username}</span>}
        <label>Contraseña<input type="password" value={form.password} onChange={set('password')} autoComplete={modo === 'login' ? 'current-password' : 'new-password'} /></label>
        {campos?.password && <span className="err-campo">{campos.password}</span>}
        {modo === 'registro' && <>
          <label>Nombre completo<input value={form.nombreCompleto} onChange={set('nombreCompleto')} autoComplete="name" /></label>
          {campos?.nombreCompleto && <span className="err-campo">{campos.nombreCompleto}</span>}
          <label>Correo<input type="email" value={form.email} onChange={set('email')} autoComplete="email" /></label>
          {campos?.email && <span className="err-campo">{campos.email}</span>}
        </>}
        {activa.error && !campos && <p className="alerta error">{activa.error.message}</p>}
        {aviso && <p className="alerta ok">{aviso}</p>}
        <button className="btn" disabled={activa.isPending}>{activa.isPending ? 'Procesando…' : modo === 'login' ? 'Ingresar' : 'Crear cuenta'}</button>
        <button type="button" className="link" onClick={() => { setModo(modo === 'login' ? 'registro' : 'login'); login.reset(); registro.reset() }}>
          {modo === 'login' ? '¿No tiene cuenta? Regístrese' : 'Ya tengo cuenta'}
        </button>
      </form>
    </div>
  )
}
