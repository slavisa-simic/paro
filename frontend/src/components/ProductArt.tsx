import {
  Baby, Beef, Candy, Cat, Coffee, CookingPot, Croissant, Droplet, Fish, GlassWater,
  Milk, Package, Snowflake, SprayCan, Wheat, Wine,
} from 'lucide-react'
import type { Product } from '@/api'

export const featured = [
  { barcode: '8600043032574', title: 'Plazma posna', size: '300 g' },
  { barcode: '8606018311750', title: 'Grand Gold Strong', size: '200 g' },
  { barcode: '8601500122135', title: 'Moja Kravica', size: 'Čokoladno mleko 1 l' },
]

function productIcon(product: Product) {
  const category = product.category.toLowerCase()
  if (/kafa|kafe|espresso/i.test(product.name)) return Coffee
  if (category.includes('bezalkohol')) return GlassWater
  if (category.includes('alkohol')) return Wine
  if (category.includes('mleko')) return Milk
  if (category.includes('slatki')) return Candy
  if (category.includes('hleb')) return Croissant
  if (category.includes('riba')) return Fish
  if (category.includes('meso')) return Beef
  if (category.includes('smrznuti')) return Snowflake
  if (/testenine|brašno|žitarice/.test(category)) return Wheat
  if (/sirće|ulja/.test(category)) return Droplet
  if (/supe|prerada/.test(category)) return CookingPot
  if (/bebe|pelene/.test(category)) return Baby
  if (category.includes('ljubimce')) return Cat
  if (/hemija|higijena/.test(category)) return SprayCan
  return Package
}

export function ProductArt({ product }: { product: Product }) {
  const index = featured.findIndex(item => item.barcode === product.barcode)
  if (index >= 0) {
    return <div aria-hidden className="product-image" style={{ backgroundPosition: index * 50 + '% center' }} />
  }
  const Icon = productIcon(product)
  return (
    <div aria-hidden className="product-symbol">
      <Icon strokeWidth={1.4} />
    </div>
  )
}
