import { House, Info, LayoutGrid, ShoppingBasket } from 'lucide-react'
import { Link, NavLink } from 'react-router-dom'
import { Sheet, SheetContent, SheetDescription, SheetHeader, SheetTitle, SheetTrigger } from '@/components/ui/sheet'

const sources = [
  ['Gomex doo', '68f76ce9f9a700f329626af1'],
  ['Maxi', '68f203a18b8ba3a1d826fa77'],
  ['UNIVEREXPORT - L', 'cenovnici-proizvoda-prema-pravilniku-o-uslovima-sadrzaju-i-nacinu-objavljivanja-cenovnika-univerexport-export-import-doo-1-'],
]

export function Header({ count }: { count: number }) {
  return (
    <header className="bg-white">
      <div className="page topbar">
        <Link to="/" className="brand"><img src="/paro.svg" alt="" />Paro</Link>
        <nav aria-label="Glavna navigacija">
          <NavLink to="/"><House />Početna</NavLink>
          <NavLink to="/proizvodi"><LayoutGrid />Proizvodi</NavLink>
          <NavLink to="/korpa">
            <ShoppingBasket />Moja korpa <span aria-live="polite">{count}</span>
          </NavLink>
        </nav>
        <Sheet>
          <SheetTrigger className="demo-info"><Info size={19} /> Demo <span>· O cenama</span></SheetTrigger>
          <SheetContent className="overflow-y-auto p-6">
            <SheetHeader className="p-0 pt-6">
              <SheetTitle className="text-2xl">O cenama</SheetTitle>
              <SheetDescription className="text-base">
                Paro koristi demo izvod sa Portala otvorenih podataka Republike Srbije.
                Cenovnici za 31.12.2026. preuzeti su 31.12.2026. i sačuvani u fajlu izvod.csv.
              </SheetDescription>
            </SheetHeader>
            <h3>Izvori po formatu</h3>
            {sources.map(([format, slug]) => (
              <a key={format} className="font-bold underline" href={'https://data.gov.rs/sr/datasets/' + slug + '/'}>
                {format}
              </a>
            ))}
            <p>Cena pakovanja može da se razlikuje po prodavnici. Ne znamo da li je proizvod na stanju.</p>
            <p>Korpa gosta se čuva samo u ovom pregledaču.</p>
          </SheetContent>
        </Sheet>
      </div>
    </header>
  )
}
