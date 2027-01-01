import { createContext, useContext, useState, type ReactNode } from 'react'
import { useQuery, useQueryClient } from '@tanstack/react-query'
import { Loading } from '@/components/Status'
import { AuthDialog } from './AuthDialog'

type Account = { id: number; name: string; email: string }
type Session = { account: Account | null; csrfToken: string }
type AuthMode = 'login' | 'register'
type SessionActions = {
  account: Account | null
  openAuth: (mode: AuthMode) => void
  logout: () => Promise<void>
  request: <T>(path: string, method?: string, data?: unknown) => Promise<T>
}

const SessionContext = createContext<SessionActions | null>(null)

export function useSession() {
  const session = useContext(SessionContext)
  if (!session) throw new Error('Nedostaje SessionProvider.')
  return session
}

async function getSession(): Promise<Session> {
  const response = await fetch('/api/auth/session')
  if (!response.ok) throw new Error('Sesija nije dostupna.')
  return response.json()
}

export function SessionProvider({ children }: { children: ReactNode }) {
  const [mode, setMode] = useState<AuthMode | null>(null)
  const client = useQueryClient()
  const session = useQuery({ queryKey: ['session'], queryFn: getSession, refetchOnWindowFocus: 'always' })
  const account = session.data?.account ?? null

  async function refreshSession() {
    client.removeQueries({ queryKey: ['user'] })
    // Prethodni nalog ne sme ostati na ekranu ako provera nove sesije ne uspe.
    await client.resetQueries({ queryKey: ['session'] })
  }

  async function request<T>(path: string, method = 'GET', data?: unknown): Promise<T> {
    const headers = new Headers()
    if (method !== 'GET') {
      const current = session.data ?? await getSession()
      headers.set('X-CSRF-TOKEN', current.csrfToken)
    }
    const form = data instanceof URLSearchParams
    if (data && !form) headers.set('Content-Type', 'application/json')
    const response = await fetch('/api/' + path, {
      method, headers, body: form ? data : JSON.stringify(data),
    })
    if (response.status === 401 && path === 'auth/login') throw new Error('Pogrešan email ili lozinka.')
    if (response.status === 401 || response.status === 403) {
      await refreshSession()
      throw new Error('Sesija se promenila. Pokušaj ponovo.')
    }
    if (response.status === 409) throw new Error('Nalog sa ovom email adresom već postoji.')
    if (response.status === 422) throw new Error('Korpa više nema kompletnu ponudu. Osveži poređenje.')
    if (response.status === 400) throw new Error('Proveri unete podatke i pokušaj ponovo.')
    if (!response.ok) throw new Error('Zahtev nije uspeo. Pokušaj ponovo.')
    const body = await response.text()
    return (body ? JSON.parse(body) : undefined) as T
  }

  async function signIn(email: string, password: string, name?: string) {
    if (name !== undefined) await request('auth/register', 'POST', { name, email, password })
    await request('auth/login', 'POST', new URLSearchParams({ email, password }))
    await refreshSession()
    setMode(null)
  }

  async function logout() {
    await request('auth/logout', 'POST')
    try {
      sessionStorage.removeItem('paro.basket.' + account?.id)
      sessionStorage.removeItem('paro.basket.' + account?.id + '.purchase')
    } catch {
      // Pregledač može da blokira skladište.
    }
    await refreshSession()
  }

  if (session.isPending) return <Loading />
  return (
    <SessionContext.Provider key={account?.id ?? 'guest'} value={{ account, openAuth: setMode, logout, request }}>
      {children}
      {mode && <AuthDialog mode={mode} changeMode={setMode} signIn={signIn} />}
    </SessionContext.Provider>
  )
}
