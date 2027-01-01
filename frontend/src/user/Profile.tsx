import { useEffect, useState } from 'react'
import { Check, Heart, LogOut, UserRound, Wallet } from 'lucide-react'
import { Link, Navigate, useLocation, useNavigate } from 'react-router-dom'
import { Button } from '@/components/ui/button'
import { Card } from '@/components/ui/card'
import { useSession } from './Session'
import { Budget } from './Budget'

export function Profile() {
  const { account, logout } = useSession()
  const navigate = useNavigate()
  const { state, pathname } = useLocation()
  const [error, setError] = useState(false)

  useEffect(() => {
    if (!state?.confirmed) return
    const timer = window.setTimeout(() => navigate(pathname, { replace: true }), 4000)
    return () => window.clearTimeout(timer)
  }, [navigate, pathname, state])
  if (!account) return <Navigate to="/" replace />

  async function signOut() {
    try {
      await logout()
      navigate('/', { replace: true })
    } catch {
      setError(true)
    }
  }

  return (
    <div className="mx-auto max-w-6xl py-7">
      <h1 className="mb-6 flex items-center gap-3"><UserRound size={36} />Moj profil</h1>
      {state?.confirmed && <p role="status" className="mb-5 flex items-center gap-2 rounded-xl bg-mint p-4 font-bold">
        <Check /> Kupovina je evidentirana.
      </p>}
      <div className="grid items-start gap-6 lg:grid-cols-[300px_1fr]">
        <Card>
          <div className="flex items-center gap-3 p-5">
            <span className="grid size-14 shrink-0 place-items-center rounded-full bg-mint"><UserRound size={30} /></span>
            <div className="min-w-0 wrap-anywhere">
              <h2 className="text-xl">{account.name}</h2>
              <p className="muted mt-1 text-sm">{account.email}</p>
            </div>
          </div>
          <div className="flex flex-wrap gap-2 border-t p-3 lg:flex-col">
            <span className="hidden items-center gap-3 rounded-xl bg-yellow/30 px-4 py-3 font-bold lg:flex"><Wallet size={20} /> Budžet</span>
            <Button asChild variant="ghost" className="justify-start"><Link to="/liste"><Heart /> Moje liste</Link></Button>
            <Button variant="ghost" className="justify-start" onClick={signOut}><LogOut /> Odjavi se</Button>
            {error && <p role="alert">Odjava nije uspela. Pokušaj ponovo.</p>}
          </div>
        </Card>
        <Budget />
      </div>
    </div>
  )
}
