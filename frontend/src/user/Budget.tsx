import { useState } from 'react'
import { useQuery, useQueryClient } from '@tanstack/react-query'
import { ChevronLeft, ChevronRight, Pencil, ReceiptText, Wallet } from 'lucide-react'
import { formatDate, Money } from '@/components/Prices'
import { LoadError, Loading } from '@/components/Status'
import { Button } from '@/components/ui/button'
import { Card } from '@/components/ui/card'
import { Dialog, DialogContent, DialogDescription, DialogTitle } from '@/components/ui/dialog'
import { AmountForm } from './AmountForm'
import { useSession } from './Session'

type Purchase = {
  purchasedOn: string
  markets: string
  itemCount: number
  estimatedAmount: number
  actualAmount: number | null
}

type MonthlyBudget = {
  month: string
  limit: number | null
  spent: number
  remaining: number | null
  purchases: Purchase[]
}

function monthLabel(month: string) {
  const date = new Date(month + '-01T00:00:00')
  return date.toLocaleDateString('sr-Latn-RS', { month: 'long', year: 'numeric' })
}

function BudgetCard({ budget }: { budget: MonthlyBudget }) {
  const { account, request } = useSession()
  const client = useQueryClient()
  const [open, setOpen] = useState(false)
  const { month, limit, spent, remaining } = budget
  const percent = limit ? Math.round(spent * 100 / limit) : 0
  const over = remaining !== null && remaining < 0

  async function save(amount: string | null) {
    await request('budget', 'PUT', { amount, month })
    await client.invalidateQueries({ queryKey: ['user', account?.id, 'budget'] })
    setOpen(false)
  }

  return (
    <Card className="border-petrol bg-petrol text-white">
      <section className="p-5 sm:p-6">
        <h2 className="text-2xl">Mesečni budžet</h2>
        <div className="mt-4 flex flex-wrap items-center gap-4 sm:gap-8">
          <div className="grid size-24 shrink-0 place-items-center rounded-full sm:size-36"
            style={{ background: 'conic-gradient(var(--color-yellow) ' + Math.min(percent, 100) + '%, var(--color-mint) 0)' }}>
            <div className="grid size-4/5 place-items-center rounded-full bg-petrol font-extrabold sm:text-2xl">
              {limit ? (percent > 999 ? '999+%' : percent + '%') : <Wallet size={40} />}
            </div>
          </div>
          <div className="min-w-44 flex-1">
            <p className="text-sm text-mint">Potrošeno</p>
            <div className="mb-1 flex flex-wrap items-baseline gap-x-2">
              <span className="text-xl sm:text-2xl"><Money value={spent} /></span>
              {limit && <span className="text-mint">od <Money value={limit} /></span>}
            </div>
            {remaining !== null ? (
              <p className={over ? 'font-bold text-yellow' : 'text-white'}>
                {over ? 'Prekoračenje' : 'Preostalo'} <Money value={Math.abs(remaining)} />
              </p>
            ) : <p>Budžet još nije postavljen.</p>}
            <Button className="mt-4 focus-visible:outline-yellow" variant="secondary" onClick={() => setOpen(true)}>
              <Pencil />{limit ? 'Izmeni budžet' : 'Postavi budžet'}
            </Button>
          </div>
        </div>
        <Dialog open={open} onOpenChange={setOpen}>
          <DialogContent>
            <DialogTitle className="pr-6 text-2xl">Mesečni budžet</DialogTitle>
            <DialogDescription className="muted my-3">Planirana potrošnja za {monthLabel(month)}</DialogDescription>
            <AmountForm label="Iznos budžeta" button="Sačuvaj budžet" initial={limit} submit={save} />
          </DialogContent>
        </Dialog>
      </section>
    </Card>
  )
}

function Purchases({ purchases }: { purchases: Purchase[] }) {
  return (
    <Card>
      <section className="p-5 sm:p-6">
        <h2 className="mb-3 text-2xl">Potvrđene kupovine</h2>
        {!purchases.length && <p className="muted">Za ovaj mesec još nema potvrđenih kupovina.</p>}
        <ul className="divide-y">
          {purchases.map((purchase, index) => (
            <li key={index} className="flex flex-wrap items-center gap-3 py-4">
              <span className="hidden size-11 place-items-center rounded-xl bg-accent sm:grid"><ReceiptText /></span>
              <div className="min-w-40 flex-1">
                <strong>{purchase.markets}</strong>
                <p className="muted mt-1 text-sm">{formatDate(purchase.purchasedOn)} · <span className="inline-block">Broj artikala · {purchase.itemCount}</span></p>
              </div>
              <div className="ml-auto text-right">
                <Money value={purchase.actualAmount ?? purchase.estimatedAmount} />
                <p className="muted text-sm">{purchase.actualAmount === null ? 'Po cenovniku' : 'Sa računa'}</p>
              </div>
            </li>
          ))}
        </ul>
      </section>
    </Card>
  )
}

export function Budget() {
  const { account, request } = useSession()
  const [month, setMonth] = useState('')
  const budget = useQuery({
    queryKey: ['user', account?.id, 'budget', month],
    queryFn: () => request<MonthlyBudget>(month ? 'budget?month=' + month : 'budget'),
  })

  if (budget.isPending) return <Loading />
  if (budget.isError) return <LoadError retry={budget.refetch} />
  const current = budget.data

  function changeMonth(offset: number) {
    const date = new Date(current.month + '-01')
    date.setUTCMonth(date.getUTCMonth() + offset)
    setMonth(date.toISOString().slice(0, 7))
  }

  return (
    <div className="grid min-w-0 gap-5">
      <div className="flex items-center justify-between gap-2">
        <Button variant="outline" aria-label="Prethodni mesec" onClick={() => changeMonth(-1)}><ChevronLeft /></Button>
        <strong className="text-lg capitalize">{monthLabel(current.month)}</strong>
        <Button variant="outline" aria-label="Sledeći mesec" onClick={() => changeMonth(1)}><ChevronRight /></Button>
      </div>
      <BudgetCard budget={current} />
      <Purchases purchases={current.purchases} />
    </div>
  )
}
