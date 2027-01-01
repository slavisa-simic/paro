import { Heart, House, Info, LayoutGrid, ShoppingBasket, TriangleAlert, UserRound } from 'lucide-react'
import { Link, NavLink } from 'react-router-dom'
import { usePriceListUpdates } from '@/api'
import { Sheet, SheetContent, SheetDescription, SheetHeader, SheetTitle, SheetTrigger } from '@/components/ui/sheet'
import { sources } from '@/demo'
import { CheckStatus, formatDate } from './Prices'
import { LoadError, Loading } from './Status'
import { Button } from './ui/button'
import { useSession } from '@/user/Session'

export function Header({ count }: { count: number }) {
  const lists = usePriceListUpdates()
  const { account, openAuth } = useSession()
  const failed = lists.data?.some(list => list.failed)
  return (
    <header className="bg-white">
      <div className="page topbar">
        <Link to="/" className="brand"><img src="/paro.svg" alt="" />Paro</Link>
        <nav aria-label="Glavna navigacija" className={account ? 'signed-in' : ''}>
          <NavLink to="/"><House />Početna</NavLink>
          <NavLink to="/proizvodi"><LayoutGrid />Proizvodi</NavLink>
          <NavLink to="/korpa">
            <ShoppingBasket />Moja korpa <span aria-live="polite">{count}</span>
          </NavLink>
          {account && <NavLink to="/liste"><Heart />Moje liste</NavLink>}
          {account && <NavLink to="/profil"><UserRound />Profil</NavLink>}
        </nav>
        <Sheet onOpenChange={open => { if (open) void lists.refetch() }}>
          <SheetTrigger className="demo-info" aria-label="Demo · O cenama">
            {failed ? <TriangleAlert size={19} /> : <Info size={19} />} Demo <span>· O cenama</span>
          </SheetTrigger>
          <SheetContent className="w-[90%] overflow-y-auto p-6 sm:max-w-md">
            <SheetHeader className="p-0 pt-6">
              <SheetTitle className="text-2xl">O cenama</SheetTitle>
              <SheetDescription className="text-base">
                Paro prati demo izbor proizvoda iz cenovnika sa Portala otvorenih podataka Republike Srbije.
              </SheetDescription>
            </SheetHeader>
            {lists.isPending && <Loading />}
            {lists.isError && <LoadError retry={lists.refetch} />}
            {lists.data?.map(list => {
              const slug = sources.find(([format]) => format === list.formatName)?.[1]
              return (
                <section key={list.formatName} className="border-t pt-4 text-sm leading-6 wrap-anywhere">
                  <h3 className="mb-1 text-lg">
                    {slug ? <a className="underline" href={'https://data.gov.rs/sr/datasets/' + slug + '/'}>
                      {list.formatName}
                    </a> : list.formatName}
                  </h3>
                  {list.priceDate && list.downloadedOn ? (
                    <>
                      <p>{list.sourceFile}</p>
                      <p>Cenovnik od {formatDate(list.priceDate)} · Preuzeto {formatDate(list.downloadedOn)}</p>
                      <p>Cene za {list.priceCount} od {list.productCount} proizvoda</p>
                      {list.priceCount < list.productCount && (
                        <p className="font-bold text-amber-900">Bez cene · {list.productCount - list.priceCount}</p>
                      )}
                      {list.stale && <p className="font-bold text-amber-900">Cenovnik nije od danas.</p>}
                    </>
                  ) : <p>Cenovnik nije dostupan.</p>}
                  <CheckStatus list={list} />
                </section>
              )
            })}
            {lists.data?.length === 0 && <p>Još nema cenovnika.</p>}
            <p>Cena pakovanja može da se razlikuje po prodavnici. Ne znamo da li je proizvod na stanju.</p>
            <p>{account ? 'Sačuvane korpe možeš da otvoriš u odeljku „Moje liste“.' : 'Korpa gosta se čuva samo u ovom pregledaču.'}</p>
          </SheetContent>
        </Sheet>
        {!account && (
          <div className="flex items-center gap-2">
            <Button className="px-2" variant="ghost" onClick={() => openAuth('login')}>
              <UserRound /> Prijavi se
            </Button>
            <Button className="hidden lg:inline-flex" onClick={() => openAuth('register')}>Registruj se</Button>
          </div>
        )}
      </div>
    </header>
  )
}
