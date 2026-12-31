import { Link, useLocation } from 'react-router-dom'
import type { Product } from '@/api'
import type { Basket } from '@/useBasket'
import { Badge } from '@/components/ui/badge'
import { Card } from '@/components/ui/card'
import { BasketAction } from './BasketAction'
import { isCurrent, lowestPrice, Money } from './Prices'
import { ProductArt } from './ProductArt'
import { featured } from '@/demo'
import { FavoriteButton } from '@/user/FavoriteButton'
import './product.css'

export function ProductCard({ product, basket }: { product: Product; basket: Basket }) {
  const location = useLocation()
  const offer = lowestPrice(product.prices)
  const sale = offer && isCurrent(offer.priceDate) && offer.packagePrice < offer.regularPrice
  const item = featured.find(item => item.barcode === product.barcode)

  return (
    <Card className="product-card relative">
      <Link to={'/proizvodi/' + product.barcode} state={{ from: location.pathname + location.search }}>
        <div className="product-art">
          <ProductArt product={product} />
          {sale && <Badge className="sale">Na akciji</Badge>}
        </div>
        <h3>{item?.title ?? product.name}</h3>
        <p className="muted">
          {item && item.size + ' · '}<span className="inline-block">{offer?.formatName}</span>
        </p>
      </Link>
      <FavoriteButton barcode={product.barcode} name={product.name} />
      {offer ? (
        <div className="product-price">
          <div>
            {!isCurrent(offer.priceDate) && <p className="text-xs text-amber-900">Cenovnik nije od danas</p>}
            {sale && <s className="muted block"><Money value={offer.regularPrice} /></s>}
            <Money value={offer.packagePrice} />
          </div>
          <BasketAction basket={basket} barcode={product.barcode} name={product.name} />
        </div>
      ) : <p className="muted py-3">Cena nije dostupna</p>}
    </Card>
  )
}
