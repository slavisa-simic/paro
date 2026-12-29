import { ChevronDown, ShoppingBasket, Store } from 'lucide-react'
import type { Product, Purchase, ShoppingPlan } from '@/api'
import { Money, PriceSource } from './Prices'
import { Card } from './ui/card'

type Products = Record<string, Product>

function MarketItems({ purchase, products }: { purchase: Purchase; products: Products }) {
  const firstProduct = products[purchase.items[0].barcode]
  const price = firstProduct?.prices.find(offer => offer.formatName === purchase.market)

  return (
    <section className="bg-white p-4 text-petrol sm:p-5">
      <div className="flex flex-wrap items-center justify-between gap-2">
        <h3 className="flex items-center gap-2"><Store size={19} /> {purchase.market}</h3>
        <Money value={purchase.subtotal} />
      </div>
      <ul className="mt-2 divide-y">
        {purchase.items.map(item => (
          <li key={item.barcode} className="py-3">
            <p className="font-bold wrap-anywhere">{products[item.barcode]?.name ?? item.barcode}</p>
            <div className="mt-1 flex flex-wrap justify-between gap-2">
              <span className="muted text-sm">{item.quantity} × <Money value={item.packagePrice} /></span>
              <Money value={item.total} />
            </div>
          </li>
        ))}
      </ul>
      {price && <PriceSource price={price} />}
    </section>
  )
}

export function ShoppingPlanCard({ plan, products }: { plan: ShoppingPlan; products: Products }) {
  const twoMarkets = plan.purchases.length === 2

  return (
    <Card className="overflow-hidden border-petrol bg-petrol text-white lg:order-last">
      <div className="px-5 py-5 sm:px-6" aria-live="polite">
        <h2 className="flex items-center gap-3 text-xl">
          <ShoppingBasket size={26} /> {twoMarkets ? 'Dve prodavnice' : 'Jedna prodavnica'}
        </h2>
        <p className="mt-2 text-4xl text-yellow"><Money value={plan.total} /></p>
        <p className="mt-2 font-semibold">{plan.purchases.map(purchase => purchase.market).join(' + ')}</p>
        {plan.savings !== null && plan.savings > 0 && (
          <p className="mt-1 text-mint">Ušteda <Money value={plan.savings} /> u odnosu na najpovoljniji market</p>
        )}
      </div>
      <details className="group border-t border-white/25">
        <summary className="flex min-h-14 cursor-pointer items-center justify-between px-5 font-bold hover:bg-white/10 focus-visible:outline-yellow focus-visible:-outline-offset-4 sm:px-6">
          Detalji kupovine <ChevronDown className="group-open:rotate-180" />
        </summary>
        <div className="divide-y">
          {plan.purchases.map(purchase => (
            <MarketItems key={purchase.market} purchase={purchase} products={products} />
          ))}
        </div>
      </details>
    </Card>
  )
}
