import { useQueries } from '@tanstack/react-query'
import { Bookmark, Heart } from 'lucide-react'
import { Link, Navigate } from 'react-router-dom'
import { getProduct } from '@/api'
import { ProductCard } from '@/components/ProductCard'
import { LoadError, Loading } from '@/components/Status'
import { Card } from '@/components/ui/card'
import type { Basket } from '@/useBasket'
import { useFavorites } from './FavoriteButton'
import { SavedBaskets } from './SavedBaskets'
import { useSession } from './Session'

function FavoriteProducts({ basket }: { basket: Basket }) {
  const favorites = useFavorites()
  const products = useQueries({
    queries: (favorites.data ?? []).map(barcode => ({
      queryKey: ['product', barcode],
      queryFn: () => getProduct(barcode),
    })),
  })

  if (favorites.isPending) return <Loading />
  if (favorites.isError) return <LoadError retry={favorites.refetch} />
  if (!products.length) return (
    <p className="muted">Izaberi srce uz proizvod u <Link to="/proizvodi" className="font-bold underline">katalogu</Link>.</p>
  )
  return (
    <div className="products favorite-products">
      {products.map(({ data, isPending, refetch }, index) => (
        <div key={favorites.data[index]} className="grid min-w-0">
          {isPending ? <Loading /> : data ? <ProductCard product={data} basket={basket} /> : <LoadError retry={refetch} />}
        </div>
      ))}
    </div>
  )
}

export function ListsPage({ basket }: { basket: Basket }) {
  const { account } = useSession()
  if (!account) return <Navigate to="/" replace />
  return (
    <div className="py-7">
      <h1 className="mb-6">Moje liste</h1>
      <section>
        <h2 className="mb-4 flex items-center gap-2 text-2xl"><Heart /> Omiljeni proizvodi</h2>
        <FavoriteProducts basket={basket} />
      </section>
      <Card className="mt-6">
        <section className="p-5 sm:p-6">
          <h2 className="mb-4 flex items-center gap-2 text-2xl"><Bookmark /> Sačuvane korpe</h2>
          <SavedBaskets basket={basket} />
        </section>
      </Card>
    </div>
  )
}
