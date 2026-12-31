import { useState } from 'react'
import { Heart, LogOut, UserRound } from 'lucide-react'
import { Link, Navigate, useNavigate } from 'react-router-dom'
import { Button } from '@/components/ui/button'
import { useSession } from './Session'

export function Profile() {
  const { account, logout } = useSession()
  const navigate = useNavigate()
  const [error, setError] = useState(false)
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
    <div className="py-7">
      <h1>Moj profil</h1>
      <div className="my-6 flex flex-wrap items-center gap-4">
        <span className="grid size-16 place-items-center rounded-full bg-mint"><UserRound size={34} /></span>
        <div className="min-w-0 flex-1 wrap-anywhere">
          <h2 className="text-2xl">{account.name}</h2>
          <p className="muted text-sm">{account.email}</p>
        </div>
        <Button variant="outline" onClick={signOut}><LogOut /> Odjavi se</Button>
      </div>
      {error && <p role="alert">Odjava nije uspela. Pokušaj ponovo.</p>}
      <Link to="/liste" className="back-link"><Heart /> Moje liste</Link>
    </div>
  )
}
