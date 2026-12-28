import { useQuery } from '@tanstack/react-query'
import { ChevronLeft, ChevronRight, SearchX } from 'lucide-react'
import { Link, useSearchParams } from 'react-router-dom'
import { Button } from '@/components/ui/button'
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from '@/components/ui/select'
import { ProductCard } from '@/components/ProductCard'
import { Search } from '@/components/Search'
import { LoadError, Loading } from '@/components/Status'
import type { Basket } from '@/useBasket'
import { filterCatalog, getCatalog } from './catalogData'
import { Filters } from './Filters'
import './catalog.css'

const pageSize = 12

export default function Catalog({ basket }: { basket: Basket }) {
  const [params, setParams] = useSearchParams()
  const query = params.get('q') ?? ''
  const products = useQuery({
    queryKey: ['catalog', query],
    queryFn: () => getCatalog(query),
  })
  const matches = filterCatalog(products.data ?? [], params)
  const pages = Math.ceil(matches.length / pageSize)
  const page = Math.max(1, Math.min(Number(params.get('page')) || 1, pages))
  const start = (page - 1) * pageSize

  function goToPage(number: number) {
    const next = new URLSearchParams(params)
    next.set('page', String(number))
    setParams(next)
    window.scrollTo(0, 0)
  }

  return (
    <div className="catalog">
      <h1>Proizvodi</h1>
      <Search query={query} />
      <Select value={params.get('sort') ?? 'featured'} onValueChange={sort => {
        const next = new URLSearchParams(params)
        next.set('sort', sort)
        next.delete('page')
        setParams(next)
      }}>
        <SelectTrigger aria-label="Sortiranje proizvoda" className="h-12 w-full rounded-xl bg-white font-bold">
          <SelectValue />
        </SelectTrigger>
        <SelectContent>
          <SelectItem value="featured">Izdvojeni prvo</SelectItem>
          <SelectItem value="asc">Najniža cena</SelectItem>
          <SelectItem value="desc">Najviša cena</SelectItem>
          <SelectItem value="name">Naziv od A do Ž</SelectItem>
        </SelectContent>
      </Select>
      {products.data && <Filters products={products.data} count={matches.length} />}
      <section className="results">
        {products.isPending && <Loading />}
        {products.isError && <LoadError retry={products.refetch} />}
        {products.isSuccess && !matches.length && (
          <div className="flex flex-col items-center gap-4 py-14 text-center">
            <SearchX size={42} />
            <h2>Nema rezultata</h2>
            <p>Probaj drugi naziv ili ukloni filtere.</p>
            <Button asChild><Link to="/proizvodi">Svi proizvodi</Link></Button>
          </div>
        )}
        <div className="products">
          {matches.slice(start, start + pageSize).map(product => (
            <ProductCard key={product.barcode} product={product} basket={basket} />
          ))}
        </div>
        {pages > 1 && (
          <div className="mt-6 flex items-center justify-center gap-4">
            <Button aria-label="Prethodna stranica" disabled={page === 1} onClick={() => goToPage(page - 1)}>
              <ChevronLeft />
            </Button>
            <span>Stranica {page} od {pages}</span>
            <Button aria-label="Sledeća stranica" disabled={page === pages} onClick={() => goToPage(page + 1)}>
              <ChevronRight />
            </Button>
          </div>
        )}
      </section>
    </div>
  )
}
