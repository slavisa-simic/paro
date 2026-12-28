import { ArrowRight } from 'lucide-react'
import { useQuery } from '@tanstack/react-query'
import { Link } from 'react-router-dom'
import { getProduct, useComparison } from './api'
import type { Basket } from './useBasket'
import { ComparisonPanel } from './components/ComparisonPanel'
import { featured } from './components/ProductArt'
import { ProductCard } from './components/ProductCard'
import { Search } from './components/Search'
import { Loading, LoadError } from './components/Status'
import './home.css'

function Hero() {
  return (
    <section className="hero">
      <img className="hero-bag" src="/paro-bag.webp" alt="" fetchPriority="high" />
      <h1>Prati cene. <span>Biraj <span className="underlined">bolje.
        <svg viewBox="0 0 180 22" aria-hidden="true">
          <path fill="currentColor" d="M1 20Q20 8 75 3Q114 0 98 10Q128 6 179 17Q133 12 89 15Q77 15 90 8Q44 10 1 22Z" />
        </svg>
      </span></span></h1>
      <Search hero />
      <div className="shortcuts">
        Brza pretraga
        {['Kafa', 'Mleko', 'Maslac'].map(term => (
          <Link key={term} to={'/proizvodi?q=' + term}>{term}</Link>
        ))}
      </div>
    </section>
  )
}

export function Home({ basket }: { basket: Basket }) {
  const products = useQuery({
    queryKey: ['featured'],
    queryFn: () => Promise.all(featured.map(item => getProduct(item.barcode))),
  })

  const example = basket.items.length === 0
  const selected = products.data?.filter(product => product !== null) ?? []
  const items = example
    ? selected.map(product => ({ barcode: product.barcode, quantity: 1 }))
    : basket.items
  const comparison = useComparison(items)

  return (
    <>
      <Hero />
      <div className="home-content">
        <section>
          <div className="mb-4 flex items-center justify-between gap-2">
            <h2>Izdvojeni proizvodi</h2>
            <Link className="back-link" to="/proizvodi">Svi proizvodi <ArrowRight size={19} /></Link>
          </div>
          {products.isPending && <Loading />}
          {products.isError && <LoadError retry={products.refetch} />}
          {products.isSuccess && !selected.length && <p>Trenutno nema izdvojenih proizvoda.</p>}
          <div className="products">
            {selected.map(product => (
              <ProductCard key={product.barcode} product={product} basket={basket} />
            ))}
          </div>
        </section>
        {items.length > 0 && (
          <ComparisonPanel
            home items={items} comparison={comparison.data} error={comparison.isError}
            retry={comparison.refetch} addExample={example ? () => basket.setItems(items) : undefined}
          />
        )}
      </div>
    </>
  )
}
