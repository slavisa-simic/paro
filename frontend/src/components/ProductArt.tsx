import { useState } from 'react'
import {
  Baby, Beef, Candy, Cat, Coffee, CookingPot, Croissant, Droplet, Fish, GlassWater,
  Milk, Package, Snowflake, SprayCan, Wheat, Wine,
} from 'lucide-react'
import type { Product } from '@/api'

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
  const [failedUrl, setFailedUrl] = useState('')
  const image = product.image
  if (image && image.url !== failedUrl) {
    return (
      <img className="product-image" src={image.url} alt="" loading="lazy"
        onError={() => setFailedUrl(image.url)} />
    )
  }
  const Icon = productIcon(product)
  return (
    <div aria-hidden className="product-symbol">
      <Icon strokeWidth={1.4} />
    </div>
  )
}
