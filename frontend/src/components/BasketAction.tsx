import { Minus, Plus, ShoppingCart } from 'lucide-react'
import { Button } from '@/components/ui/button'
import type { Basket } from '@/useBasket'

type Props = {
  basket: Basket
  barcode: string
  name: string
  large?: boolean
}

export function BasketAction({ basket, barcode, name, large }: Props) {
  const quantity = basket.quantityOf(barcode)

  if (!quantity) {
    return (
      <Button
        className={large ? 'action w-full' : 'size-11'}
        variant={large ? 'secondary' : 'default'}
        aria-label={'Dodaj u korpu – ' + name}
        onClick={() => basket.setQuantity(barcode, 1)}
      >
        {large ? <><ShoppingCart /> Dodaj u korpu</> : <Plus className="size-6" />}
      </Button>
    )
  }

  return (
    <div className="inline-flex items-center justify-between rounded-xl border bg-white">
      <Button variant="ghost" className="size-11" aria-label={'Smanji količinu – ' + name}
        onClick={() => basket.setQuantity(barcode, quantity - 1)}>
        <Minus />
      </Button>
      <output aria-label={'Količina – ' + name} className="min-w-7 text-center font-extrabold">{quantity}</output>
      <Button variant="ghost" className="size-11" aria-label={'Povećaj količinu – ' + name}
        onClick={() => basket.setQuantity(barcode, quantity + 1)}>
        <Plus />
      </Button>
    </div>
  )
}
