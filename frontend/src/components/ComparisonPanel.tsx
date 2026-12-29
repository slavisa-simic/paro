import { ArrowRight, Check, ShoppingBasket, Tag } from 'lucide-react'
import { Link } from 'react-router-dom'
import type { BasketItem, Comparison, Product } from '@/api'
import { Button } from '@/components/ui/button'
import { Card } from '@/components/ui/card'
import { Money } from './Prices'
import { Loading, LoadError } from './Status'

type Props = {
  items: BasketItem[]
  comparison?: Comparison
  error: boolean
  retry: () => void
  products?: Record<string, Product>
  home?: boolean
  addExample?: () => void
}

export function ComparisonPanel({ items, comparison, error, retry, products, home, addExample }: Props) {
  const plan = comparison?.bestPlan
  const results = [...(comparison?.results ?? [])].sort((a, b) =>
    (a.total ?? Infinity) - (b.total ?? Infinity)
  )

  return (
    <Card className="comparison">
      {home ? (
        <div className="flex items-center gap-3 border-b pb-4">
          <ShoppingBasket size={44} strokeWidth={1.8} />
          <div>
            <h2>{addExample ? 'Primer korpe' : 'Moja korpa'}</h2>
            <p className="muted">Broj artikala · {items.length}</p>
          </div>
        </div>
      ) : (
        <h2 className="flex items-center gap-2"><Tag /> Poređenje cena</h2>
      )}
      {error ? <LoadError retry={retry} /> : !comparison ? <Loading /> : (
        <div aria-live="polite" className="grow">
          {home && <h3 className="mb-3">Ukupno po marketu</h3>}
          {results.map(result => {
            const best = result.market === comparison.cheapestMarket
            return (
              <div key={result.market} className={best ? 'offer best' : 'offer'}>
                <div className="flex flex-wrap items-center justify-between gap-x-3 gap-y-1">
                  <span className="flex items-center gap-2">
                    {best && <Check className="winner" aria-label="Najpovoljnije u jednoj prodavnici" />}
                    {result.market}
                  </span>
                  {result.total !== null ? <Money value={result.total} /> : <span>Nepotpuna korpa</span>}
                </div>
                {(!home || result.total === null) && (
                  <p className="mt-1 text-sm font-medium">
                    Poznate cene · {items.length - result.missingBarcodes.length} od {items.length}
                  </p>
                )}
                {result.missingBarcodes.length > 0 && (
                  <p className="text-sm font-medium wrap-anywhere">
                    Nedostaje cena za {result.missingBarcodes.map(code => products?.[code]?.name ?? code).join(', ')}
                  </p>
                )}
              </div>
            )
          })}
          {home && plan?.purchases.length === 2 && (
            <div className="mt-3 px-2.5">
              <div className="flex flex-wrap items-center justify-between gap-1">
                <strong>Dve prodavnice</strong>
                <Money value={plan.total} />
              </div>
              {plan.savings !== null && (
                <p className="muted mt-1 text-sm">Ušteda <Money value={plan.savings} /></p>
              )}
            </div>
          )}
          {!plan ? (
            <p className="mt-4">Nema svih cena za kupovinu u jednoj ili dve prodavnice.</p>
          ) : !comparison.cheapestMarket && (
            <p className="mt-4">Sve cene su poznate tek kada se kombinuju dve prodavnice.</p>
          )}
        </div>
      )}
      {home && (addExample ? (
        <Button className="action" disabled={!comparison || error} onClick={addExample}>
          Dodaj sve u korpu <ArrowRight />
        </Button>
      ) : (
        <Button className="action" asChild><Link to="/korpa">Uporedi korpu <ArrowRight /></Link></Button>
      ))}
    </Card>
  )
}
