import { lazy, Suspense, useEffect } from 'react'
import { Link, Route, Routes, useLocation } from 'react-router-dom'
import { Header } from './components/Header'
import { Home } from './Home'
import { BasketPage } from './BasketPage'
import { Loading } from './components/Status'
import { ProductDetails } from './catalog/ProductDetails'
import { useBasket } from './useBasket'
import { Profile } from './user/Profile'
import { ListsPage } from './user/ListsPage'
import './layout.css'

const Catalog = lazy(() => import('./catalog/Catalog'))

export function App() {
  const basket = useBasket()
  const location = useLocation()
  const count = basket.items.reduce((sum, item) => sum + item.quantity, 0)

  useEffect(() => {
    window.scrollTo(0, 0)
  }, [location.pathname])

  return (
    <>
      <Header count={count} />
      <main className="page">
        {!basket.saved && <p role="alert">Pregledač ne može da sačuva korpu za sledeću posetu.</p>}
        <Routes>
          <Route path="/" element={<Home basket={basket} />} />
          <Route path="/proizvodi" element={
            <Suspense fallback={<Loading />}>
              <Catalog basket={basket} />
            </Suspense>
          } />
          <Route path="/proizvodi/:barcode" element={<ProductDetails basket={basket} />} />
          <Route path="/korpa" element={<BasketPage basket={basket} />} />
          <Route path="/profil" element={<Profile />} />
          <Route path="/liste" element={<ListsPage basket={basket} />} />
          <Route path="*" element={
            <div className="py-16 text-center">
              <h1>Stranica nije pronađena</h1>
              <Link className="back-link" to="/">Nazad na početnu</Link>
            </div>
          } />
        </Routes>
      </main>
      <footer className="page muted mt-9 border-t py-6 text-sm leading-6">
        <strong>Demo · Portal otvorenih podataka Republike Srbije</strong>
        <p>Datume cenovnika, preuzimanja i provere pogledaj u odeljku „O cenama“.</p>
        <p>Cene su po pakovanju i važe za navedeni format. Izgled pakovanja može da se razlikuje. Stanje zaliha nije poznato.</p>
        <p>Fotografije iz baza Open Food Facts i srodnih projekata · <a className="underline" href="https://creativecommons.org/licenses/by-sa/3.0/">CC BY-SA</a>. Izvor je naveden na stranici proizvoda.</p>
      </footer>
    </>
  )
}
