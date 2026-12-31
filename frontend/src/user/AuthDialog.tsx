import { useState, type FormEvent } from 'react'
import { Eye, EyeOff, LockKeyhole, Mail, UserRound } from 'lucide-react'
import { Button } from '@/components/ui/button'
import { Dialog, DialogContent, DialogDescription, DialogTitle } from '@/components/ui/dialog'
import { Input } from '@/components/ui/input'
import { Label } from '@/components/ui/label'

type Props = {
  mode: 'login' | 'register'
  changeMode: (mode: 'login' | 'register' | null) => void
  signIn: (email: string, password: string, name?: string) => Promise<void>
}

export function AuthDialog({ mode, changeMode, signIn }: Props) {
  const register = mode === 'register'
  const [visible, setVisible] = useState(false)
  const [pending, setPending] = useState(false)
  const [error, setError] = useState('')

  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    const fields = new FormData(event.currentTarget)
    const password = String(fields.get('password'))
    if (register && password !== fields.get('repeat')) {
      setError('Lozinke se ne podudaraju.')
      return
    }
    if (register && new TextEncoder().encode(password).length > 72) {
      setError('Lozinka je predugačka. Koristi najviše 72 bajta.')
      return
    }
    setPending(true)
    setError('')
    try {
      await signIn(String(fields.get('email')).trim(), password, register ? String(fields.get('name')) : undefined)
    } catch (err) {
      setError(err instanceof TypeError ? 'Server nije dostupan.' : (err as Error).message)
    } finally {
      setPending(false)
    }
  }

  return (
    <Dialog open onOpenChange={() => changeMode(null)}>
      <DialogContent>
        <div className="brand mb-5 justify-center"><img src="/paro.svg" alt="" />Paro</div>
        <DialogTitle className="text-center text-3xl">{register ? 'Registruj se' : 'Prijavi se'}</DialogTitle>
        <DialogDescription className="muted mt-2 text-center text-sm">
          Sačuvaj svoje korpe i omiljene proizvode.
        </DialogDescription>
        <form className="mt-5 grid gap-4" onSubmit={submit}>
          {register && <div>
            <Label htmlFor="name">Ime</Label>
            <div className="relative">
              <UserRound className="absolute top-3.5 left-3" size={19} />
              <Input className="h-12 pl-10" id="name" name="name" required maxLength={80} autoComplete="name" />
            </div>
          </div>}
          <div>
            <Label htmlFor="email">Email</Label>
            <div className="relative">
              <Mail className="absolute top-3.5 left-3" size={19} />
              <Input className="h-12 pl-10" id="email" name="email" type="email" autoComplete="username" required maxLength={254} />
            </div>
          </div>
          <div>
            <Label htmlFor="password">Lozinka</Label>
            <div className="relative">
              <LockKeyhole className="absolute top-3.5 left-3" size={19} />
              <Input id="password" name="password" className="h-12 px-10" type={visible ? 'text' : 'password'}
                required minLength={8} autoComplete={register ? 'new-password' : 'current-password'} />
              <button className="absolute top-0 right-0 grid h-12 w-11 place-items-center" type="button"
                aria-label={visible ? 'Sakrij lozinku' : 'Prikaži lozinku'} onClick={() => setVisible(!visible)}>
                {visible ? <EyeOff size={19} /> : <Eye size={19} />}
              </button>
            </div>
            {register && <p className="muted mt-1 text-sm">Najmanje 8 znakova.</p>}
          </div>
          {register && <div>
            <Label htmlFor="repeat">Ponovi lozinku</Label>
            <Input id="repeat" className="h-12" type="password" name="repeat" autoComplete="new-password" required />
          </div>}
          {error && <p role="alert" className="text-sm font-bold text-destructive">{error}</p>}
          <Button variant="secondary" className="action" disabled={pending}>{register ? 'Napravi nalog' : 'Prijavi se'}</Button>
        </form>
        <p className="mt-2 text-center text-sm">
          {register ? 'Imaš nalog?' : 'Nemaš nalog?'}{' '}
          <Button variant="link" className="px-0 underline decoration-yellow decoration-2" disabled={pending}
            onClick={() => { setError(''); setVisible(false); changeMode(register ? 'login' : 'register') }}>
            {register ? 'Prijavi se' : 'Registruj se'}
          </Button>
        </p>
        <Button variant="ghost" className="w-full" onClick={() => changeMode(null)}>Nastavi kao gost</Button>
      </DialogContent>
    </Dialog>
  )
}
