import { useEffect, useRef } from 'react'
import { useQuery, useQueryClient } from '@tanstack/react-query'

export type Price = {
  formatName: string
  regularPrice: number
  packagePrice: number
  priceDate: string
  downloadedOn: string
  sourceFile: string
}

export type PriceListStatus = {
  formatName: string
  priceDate: string | null
  downloadedOn: string | null
  sourceFile: string | null
  priceCount: number
  productCount: number
  lastCheckId: number | null
  lastCheckedOn: string | null
  lastSuccessfulCheck: string | null
  failed: boolean
  stale: boolean
}

export function usePriceLists(refetchInterval: number | false = false) {
  return useQuery<PriceListStatus[]>({
    queryKey: ['price-lists'],
    refetchInterval,
    refetchOnWindowFocus: true,
    queryFn: async () => {
      const response = await fetch('/api/price-lists')
      if (!response.ok) throw new Error('Provere cenovnika nisu dostupne.')
      return response.json()
    },
  })
}

// Samo zaglavlje pokreće periodičnu proveru, bez obzira na broj kartica proizvoda.
export function usePriceListUpdates() {
  const lists = usePriceLists(60_000)
  const client = useQueryClient()
  const previous = useRef<string | undefined>(undefined)
  const checks = lists.data?.map(list => list.lastCheckId).join(',')

  useEffect(() => {
    if (checks === undefined) return
    if (previous.current !== undefined && previous.current !== checks) {
      for (const key of ['featured', 'catalog', 'product', 'history', 'comparison']) {
        void client.invalidateQueries({ queryKey: [key] })
      }
    }
    previous.current = checks
  }, [checks, client])

  return lists
}

export type Product = {
  barcode: string
  name: string
  brand: string
  category: string
  image: {
    url: string
    source: string
    sourceUrl: string | null
  } | null
  prices: Price[]
}

export type BasketItem = { barcode: string; quantity: number }

export type Purchase = {
  market: string
  subtotal: number
  items: (BasketItem & { packagePrice: number; total: number })[]
}

export type ShoppingPlan = {
  total: number
  savings: number | null
  purchases: Purchase[]
}

export type Comparison = {
  cheapestMarket: string | null
  bestPlan: ShoppingPlan | null
  results: {
    market: string
    total: number | null
    missingBarcodes: string[]
  }[]
}

export async function getProduct(barcode: string): Promise<Product | null> {
  const response = await fetch('/api/products/' + encodeURIComponent(barcode))
  if (response.status === 404) return null
  if (!response.ok) throw new Error('Proizvod nije učitan.')
  return response.json()
}

export function useProduct(barcode: string) {
  return useQuery({
    queryKey: ['product', barcode],
    queryFn: () => getProduct(barcode),
  })
}

type History = { from: string; to: string; prices: Price[] }

export function usePriceHistory(barcode: string, days: number) {
  return useQuery<History>({
    queryKey: ['history', barcode, days],
    queryFn: async () => {
      const response = await fetch('/api/products/' + encodeURIComponent(barcode) + '/history?days=' + days)
      if (!response.ok) throw new Error('Istorija cena nije dostupna.')
      return response.json()
    },
  })
}

export function useComparison(items: BasketItem[]) {
  return useQuery<Comparison>({
    queryKey: ['comparison', items],
    enabled: items.length > 0,
    queryFn: async () => {
      const response = await fetch('/api/baskets/compare', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ items }),
      })
      if (!response.ok) throw new Error('Poređenje nije dostupno.')
      return response.json()
    },
  })
}
