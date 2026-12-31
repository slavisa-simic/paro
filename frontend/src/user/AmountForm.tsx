import { useState, type FormEvent } from 'react'
import { Button } from '@/components/ui/button'
import { Input } from '@/components/ui/input'
import { Label } from '@/components/ui/label'

type Props = {
  label: string
  button: string
  initial?: number | null
  optional?: boolean
  submit: (amount: string | null) => Promise<void>
}

export function AmountForm({ label, button, initial, optional, submit }: Props) {
  const [error, setError] = useState('')
  const [pending, setPending] = useState(false)

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    const amount = String(new FormData(event.currentTarget).get('amount')).trim().replace(',', '.')
    if ((!amount && !optional) || (amount && (!/^\d{1,12}(\.\d{1,2})?$/.test(amount) || Number(amount) <= 0))) {
      setError('Unesi pozitivan iznos sa najviše dve decimale, na primer 950,50.')
      return
    }
    setPending(true)
    setError('')
    try {
      await submit(amount || null)
    } catch (err) {
      setError(err instanceof TypeError ? 'Server nije dostupan. Pokušaj ponovo.' : (err as Error).message)
    } finally {
      setPending(false)
    }
  }

  return (
    <form onSubmit={handleSubmit}>
      <Label htmlFor="amount">{label}</Label>
      <div className="relative">
        <Input className="h-12 pr-14" id="amount" name="amount" inputMode="decimal" placeholder="0,00"
          required={!optional} defaultValue={initial?.toFixed(2).replace('.', ',')} />
        <span className="muted absolute top-3 right-4 font-bold">RSD</span>
      </div>
      {error && <p role="alert" className="mt-2 text-sm font-bold text-destructive">{error}</p>}
      <Button disabled={pending} variant="secondary" className="mt-5 min-h-12 w-full text-base">{button}</Button>
    </form>
  )
}
