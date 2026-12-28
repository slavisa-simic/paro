import { TriangleAlert } from 'lucide-react'
import type { Price } from '@/api'

const dinars = new Intl.NumberFormat('sr-Latn-RS', {
  minimumFractionDigits: 2,
  maximumFractionDigits: 2,
})

export function Money({ value }: { value: number }) {
  return <span className="money">{dinars.format(value)} <small>RSD</small></span>
}

export function lowestPrice(prices: Price[]): Price | undefined {
  return [...prices].sort((a, b) => a.packagePrice - b.packagePrice)[0]
}

export function isCurrent(date: string) {
  const today = new Date()
  return new Date(date + 'T00:00:00').toDateString() === today.toDateString()
}

function formatDate(date: string) {
  return date.split('-').reverse().join('.') + '.'
}

export function PriceSource({ price }: { price: Price }) {
  return (
    <span className="muted text-sm">
      {price.sourceFile} · Cenovnik od {formatDate(price.priceDate)} · Preuzeto {formatDate(price.downloadedOn)}
      {!isCurrent(price.priceDate) && (
        <span className="flex items-center gap-1 font-bold text-amber-900">
          <TriangleAlert size={16} /> Cena nije iz današnjeg cenovnika.
        </span>
      )}
    </span>
  )
}
