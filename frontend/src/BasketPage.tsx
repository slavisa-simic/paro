import { useQueries } from '@tanstack/react-query'
import { Plus, ShoppingBasket, Trash2 } from 'lucide-react'
import { Link } from 'react-router-dom'
import { getProduct, useComparison, type Product } from './api'
import type { Basket } from './useBasket'
import { BasketAction } from './components/BasketAction'
import { ComparisonPanel } from './components/ComparisonPanel'
import { Money } from './components/Prices'
import { ProductArt } from './components/ProductArt'
import { ShoppingPlanCard } from './components/ShoppingPlanCard'
import { LoadError } from './components/Status'
import { Button } from './components/ui/button'
import { Card } from './components/ui/card'
import { SaveBasketButton } from './user/SavedBaskets'
import { ConfirmPurchase } from './user/ConfirmPurchase'

function EmptyBasket() {
  return (
    <div className="flex flex-col items-center gap-6 py-12 text-center">
      <img className="w-60" src="/empty-bag.svg" alt="" />
      <h1>Korpa je prazna</h1>
      <Button asChild variant="secondary" className="action">
        <Link to="/proizvodi">Pogledaj proizvode</Link>
      </Button>
    </div>
  )
}

export function BasketPage({ basket }: { basket: Basket }) {
  const { items } = basket
  const comparison = useComparison(items)
  const products = useQueries({
    queries: items.map(({ barcode }) => ({
      queryKey: ['product', barcode],
      queryFn: () => getProduct(barcode),
    })),
  })

  if (items.length === 0) return <EmptyBasket />

  const plan = comparison.isError ? null : comparison.data?.bestPlan
  const byBarcode: Record<string, Product> = {}
  for (const { data } of products) {
    if (data) byBarcode[data.barcode] = data
  }
  const offers: Record<string, { market: string; packagePrice: number }> = {}
  for (const purchase of plan?.purchases ?? []) {
    for (const item of purchase.items) {
      offers[item.barcode] = { market: purchase.market, packagePrice: item.packagePrice }
    }
  }

  return (
    <div className="py-7">
      <div className="mb-5 flex flex-wrap items-center justify-between gap-2">
        <h1 className="flex items-center gap-3"><ShoppingBasket size={38} /> Moja korpa</h1>
        <Link className="back-link" to="/proizvodi"><Plus size={20} /> Dodaj proizvode</Link>
      </div>
      <div className="grid items-start gap-6 lg:grid-cols-[3fr_2fr]">
        <section className="min-w-0">
          <Card>
            <ul className="divide-y px-4 sm:px-6">
              {items.map(({ barcode }, index) => {
                const product = products[index].data
                const name = product?.name ?? barcode
                const offer = offers[barcode]
                return (
                  <li key={barcode} className="flex flex-wrap items-center gap-2 py-4 sm:gap-4">
                    <Link to={'/proizvodi/' + barcode} state={{ from: '/korpa' }}
                      className="flex min-w-48 flex-1 items-center gap-3 wrap-anywhere hover:underline">
                      {product && (
                        <div className="relative size-16 shrink-0 sm:size-24"><ProductArt product={product} /></div>
                      )}
                      <div>
                        <h3 className="sm:text-lg">{name}</h3>
                        {offer && (
                          <>
                            <p className="muted mt-1 text-sm">{offer.market}</p>
                            <p className="mt-1">
                              <Money value={offer.packagePrice} /> <span className="muted text-sm">po pakovanju</span>
                            </p>
                          </>
                        )}
                        {product === null && <p className="muted">Proizvod nije u katalogu</p>}
                      </div>
                    </Link>
                    <div className="ml-auto flex items-center gap-2">
                      <BasketAction basket={basket} barcode={barcode} name={name} />
                      <Button variant="ghost" className="size-11 hover:text-destructive"
                        aria-label={'Ukloni – ' + name} onClick={() => basket.setQuantity(barcode, 0)}>
                        <Trash2 />
                      </Button>
                    </div>
                  </li>
                )
              })}
            </ul>
            {products.some(query => query.isError) && (
              <LoadError retry={() => products.forEach(query => query.refetch())} />
            )}
          </Card>
          {plan && (
            <div className="mt-4 hidden flex-wrap items-center justify-between gap-2 rounded-2xl border bg-white p-5 lg:flex">
              <strong className="text-lg">Ukupno za korpu</strong>
              <p className="text-2xl"><Money value={plan.total} /></p>
            </div>
          )}
        </section>
        <div className="flex min-w-0 flex-col gap-4">
          {plan && <ShoppingPlanCard plan={plan} products={byBarcode} />}
          <ComparisonPanel items={items} comparison={comparison.data} products={byBarcode}
            error={comparison.isError} retry={comparison.refetch} />
          <div className="grid gap-3 lg:order-last">
            <SaveBasketButton items={items} />
            {plan && <ConfirmPurchase basket={basket} estimate={plan.total} />}
          </div>
        </div>
      </div>
    </div>
  )
}
