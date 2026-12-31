import { useState } from 'react'
import { useQueryClient } from '@tanstack/react-query'
import { ReceiptText } from 'lucide-react'
import { useNavigate } from 'react-router-dom'
import { Money } from '@/components/Prices'
import { Button } from '@/components/ui/button'
import { Dialog, DialogContent, DialogDescription, DialogTitle } from '@/components/ui/dialog'
import type { Basket } from '@/useBasket'
import { AmountForm } from './AmountForm'
import { useSession } from './Session'

export function ConfirmPurchase({ basket, estimate }: { basket: Basket; estimate: number }) {
  const { account, request } = useSession()
  const [open, setOpen] = useState(false)
  const client = useQueryClient()
  const navigate = useNavigate()
  if (!account) return null

  async function confirm(actualAmount: string | null) {
    await request('purchases', 'POST', {
      confirmationId: basket.confirmationId, items: basket.items, actualAmount,
    })
    client.invalidateQueries({ queryKey: ['user', account?.id, 'budget'] })
    basket.setItems([])
    navigate('/profil', { state: { confirmed: true } })
  }

  return (
    <>
      <Button className="min-h-12 w-full text-base" onClick={() => setOpen(true)}>
        <ReceiptText /> Potvrdi kupovinu
      </Button>
      <Dialog open={open} onOpenChange={setOpen}>
        <DialogContent>
          <DialogTitle className="pr-6 text-2xl">Potvrdi kupovinu</DialogTitle>
          <DialogDescription className="muted my-3">
            Potvrda beleži potrošnju za ovaj mesec i prazni trenutnu korpu. Ako ne uneseš iznos sa računa, server će ponovo izračunati zbir po cenovniku.
          </DialogDescription>
          <p className="mb-5 flex flex-wrap justify-between gap-2 rounded-xl bg-mint p-3">
            Po cenovniku <Money value={estimate} />
          </p>
          <AmountForm label="Iznos sa računa (opciono)" button="Evidentiraj kupovinu" optional submit={confirm} />
        </DialogContent>
      </Dialog>
    </>
  )
}
