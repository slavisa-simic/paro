import { TriangleAlert } from 'lucide-react'
import { usePriceLists, type Price, type PriceListStatus } from '@/api'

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

const belgradeDate = new Intl.DateTimeFormat('sv-SE', { timeZone: 'Europe/Belgrade' })

export function isCurrent(date: string) {
  return date === belgradeDate.format(new Date())
}

export function formatDate(date: string) {
  return date.split('-').reverse().join('.') + '.'
}

export function CheckStatus({ list }: { list: PriceListStatus }) {
  return (
    <span className="block">
      {list.lastSuccessfulCheck
        ? 'Poslednja uspešna provera · ' + formatDate(list.lastSuccessfulCheck)
        : 'Još nema uspešne automatske provere.'}
      {list.failed && list.lastCheckedOn && (
        <span className="block font-bold text-destructive">
          Provera nije uspela {formatDate(list.lastCheckedOn)}
        </span>
      )}
    </span>
  )
}

export function PriceSource({ price }: { price: Price }) {
  const lists = usePriceLists()
  const list = lists.data?.find(item => item.formatName === price.formatName)
  return (
    <span className="muted block text-sm wrap-anywhere">
      {price.sourceFile} · Cenovnik od {formatDate(price.priceDate)} · Preuzeto {formatDate(price.downloadedOn)}
      {list?.lastCheckedOn && <CheckStatus list={list} />}
      {!isCurrent(price.priceDate) && (
        <span className="flex items-center gap-1 font-bold text-amber-900">
          <TriangleAlert size={16} /> Cena nije iz današnjeg cenovnika.
        </span>
      )}
    </span>
  )
}
