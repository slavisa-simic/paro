import { ArrowLeft, Check } from 'lucide-react'
import { lazy, Suspense } from 'react'
import { Link, useLocation, useParams } from 'react-router-dom'
import { usePriceLists, useProduct } from '@/api'
import { BasketAction } from '@/components/BasketAction'
import { Money, PriceSource } from '@/components/Prices'
import { ProductArt } from '@/components/ProductArt'
import { LoadError, Loading } from '@/components/Status'
import { Card } from '@/components/ui/card'
import { sources } from '@/demo'
import type { Basket } from '@/useBasket'
import { FavoriteButton } from '@/user/FavoriteButton'

const PriceHistory = lazy(() => import('./PriceHistory'))

export function ProductDetails({ basket }: { basket: Basket }) {
  const { barcode = '' } = useParams()
  const { state } = useLocation()
  const back = state?.from ?? '/proizvodi'
  const { data: product, isPending, isError, refetch } = useProduct(barcode)
  const lists = usePriceLists()

  if (isPending) return <Loading />
  if (isError) return <LoadError retry={refetch} />
  if (!product) return (
    <div className="py-16 text-center">
      <h1>Proizvod nije pronađen</h1>
      <Link className="back-link" to="/proizvodi">Pogledaj proizvode</Link>
    </div>
  )

  const offers = [...product.prices].sort((a, b) => a.packagePrice - b.packagePrice)
  const best = offers[0]
  const available = offers.map(offer => offer.formatName)
  const formats = lists.data?.map(list => list.formatName) ?? sources.map(([name]) => name)
  const missing = formats.filter(format => !available.includes(format))

  return (
    <div className="py-5">
      <Link className="back-link mb-4" to={back}>
        <ArrowLeft size={20} /> {back === '/' ? 'Početna' : back === '/korpa' ? 'Moja korpa' : back === '/liste' ? 'Moje liste' : 'Proizvodi'}
      </Link>
      <div className="grid items-start gap-7 lg:grid-cols-[2fr_3fr] lg:gap-12">
        <figure className="mx-auto w-full max-w-56 sm:max-w-80 lg:max-w-xl">
          <div className="product-photo relative aspect-square bg-mint p-3">
            <ProductArt product={product} />
            <FavoriteButton barcode={barcode} name={product.name} />
          </div>
          {product.image && (
            <figcaption className="muted mt-3 text-center text-sm">
              Fotografija · {product.image.sourceUrl
                ? <a className="underline" href={product.image.sourceUrl}>{product.image.source}</a>
                : product.image.source}
              {product.image.source.startsWith('Open ') && (
                <> · <a className="underline" href="https://creativecommons.org/licenses/by-sa/3.0/">CC BY-SA</a> · WebP</>
              )}
            </figcaption>
          )}
        </figure>
        <section className="min-w-0">
          <p className="muted mb-2">{product.category}</p>
          <h1 className="wrap-anywhere">{product.name}</h1>
          <p className="muted mt-2">Barkod · {barcode}</p>
          <div className="my-6 flex flex-wrap items-center justify-between gap-4">
            {best ? (
              <>
                <div>
                  <p className="muted text-sm">Najniža cena pakovanja</p>
                  <p className="text-3xl lg:text-4xl"><Money value={best.packagePrice} /></p>
                </div>
                <div className="w-full sm:w-auto">
                  <BasketAction large basket={basket} barcode={barcode} name={product.name} />
                </div>
              </>
            ) : <strong>Cena nije dostupna</strong>}
          </div>
          <Card>
            <div className="p-4 sm:p-6">
              <h2 className="mb-4 text-2xl">Poređenje cena</h2>
              {offers.map(offer => (
                <div key={offer.formatName} className={offer === best ? 'offer best' : 'offer'}>
                  <div className="flex flex-wrap items-center justify-between gap-2 text-lg">
                    <span className="flex items-center gap-2">
                      {offer === best && <Check className="winner" aria-label="Najniža cena" />}
                      {offer.formatName}
                    </span>
                    <Money value={offer.packagePrice} />
                  </div>
                  <div className="mt-2 font-medium"><PriceSource price={offer} /></div>
                </div>
              ))}
              {missing.map(format => (
                <p key={format} className="offer">{format} · Cena nije dostupna</p>
              ))}
            </div>
          </Card>
        </section>
      </div>
      <Suspense fallback={<Loading />}>
        <PriceHistory key={barcode} barcode={barcode} formats={[...available, ...missing]} />
      </Suspense>
    </div>
  )
}
