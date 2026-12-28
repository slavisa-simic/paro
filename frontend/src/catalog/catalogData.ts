import type { Product } from '@/api'
import { lowestPrice } from '@/components/Prices'
import { featured } from '@/components/ProductArt'

type Page = { items: Product[]; totalPages: number }

async function getPage(query: string, page: number): Promise<Page> {
  const params = new URLSearchParams({ q: query, page: String(page), size: '100' })
  const response = await fetch('/api/products?' + params)
  if (!response.ok) throw new Error('Katalog nije učitan.')
  return response.json()
}

// Load all matches in the small demo so filters apply before pagination.
export async function getCatalog(query: string) {
  const first = await getPage(query, 0)
  const remaining = []
  for (let page = 1; page < first.totalPages; page++) {
    remaining.push(getPage(query, page))
  }
  const pages = await Promise.all(remaining)
  return first.items.concat(pages.flatMap(page => page.items))
}

function featuredOrder(product: Product) {
  const index = featured.findIndex(item => item.barcode === product.barcode)
  return index === -1 ? featured.length : index
}

export function filterCatalog(products: Product[], params: URLSearchParams) {
  const categories = params.getAll('category')
  const formats = params.getAll('format')
  const max = Number(params.get('max') ?? Infinity)
  const sort = params.get('sort')
  const matches: Product[] = []

  for (const product of products) {
    if (categories.length && !categories.includes(product.category)) continue
    const prices = formats.length
      ? product.prices.filter(price => formats.includes(price.formatName))
      : product.prices
    if (formats.length && !prices.length) continue
    if (max < Infinity && (lowestPrice(prices)?.packagePrice ?? Infinity) > max) continue
    matches.push({ ...product, prices })
  }

  if (sort === 'name') return matches
  if (sort === 'asc' || sort === 'desc') {
    return matches.sort((a, b) => {
      const first = lowestPrice(a.prices)
      const second = lowestPrice(b.prices)
      if (!first || !second) return b.prices.length - a.prices.length
      return sort === 'asc'
        ? first.packagePrice - second.packagePrice
        : second.packagePrice - first.packagePrice
    })
  }
  return matches.sort((a, b) => featuredOrder(a) - featuredOrder(b))
}
