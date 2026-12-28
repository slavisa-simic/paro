import { ListFilter } from 'lucide-react'
import { useSearchParams } from 'react-router-dom'
import { Button } from '@/components/ui/button'
import { Checkbox } from '@/components/ui/checkbox'
import { Sheet, SheetClose, SheetContent, SheetDescription, SheetHeader, SheetTitle, SheetTrigger } from '@/components/ui/sheet'
import type { Product } from '@/api'

export function Filters({ products, count }: { products: Product[]; count: number }) {
  const [params, setParams] = useSearchParams()
  const prices = products.flatMap(product => product.prices)
  const formats = [...new Set(prices.map(price => price.formatName))].sort()
  const categories = [...new Set(products.map(product => product.category))].sort()
  const highest = Math.ceil(Math.max(0, ...prices.map(price => price.packagePrice)))
  const max = params.get('max') ?? highest

  function apply(next: URLSearchParams) {
    next.delete('page')
    setParams(next, { replace: true })
  }

  function clear() {
    const next = new URLSearchParams(params)
    next.delete('format')
    next.delete('category')
    next.delete('max')
    apply(next)
  }

  function options(key: string, title: string, values: string[]) {
    return (
      <fieldset className="border-t py-3">
        <legend className="float-left mb-2 w-full font-extrabold">{title}</legend>
        {values.map(value => (
          <label key={value} className="clear-both flex min-h-11 cursor-pointer items-center gap-3 py-1 text-sm">
            <Checkbox
              checked={params.getAll(key).includes(value)}
              onCheckedChange={checked => {
                const next = new URLSearchParams(params)
                if (checked) next.append(key, value)
                else next.delete(key, value)
                apply(next)
              }}
            />
            <span className={key === 'category' ? 'category-name' : ''}>{value}</span>
          </label>
        ))}
      </fieldset>
    )
  }

  const fields = (
    <div className="filters">
      {options('format', 'Format prodavnice', formats)}
      {highest > 0 && (
        <label className="block border-t py-4 font-extrabold">
          Cena do {Number(max).toLocaleString('sr-Latn-RS')} RSD
          <input className="block h-10 w-full cursor-pointer accent-petrol"
            type="range" min="0" max={highest} value={max}
            onChange={event => {
              const next = new URLSearchParams(params)
              next.set('max', event.target.value)
              apply(next)
            }}
          />
        </label>
      )}
      {options('category', 'Kategorije', categories)}
    </div>
  )

  return (
    <>
      <aside className="filter-sidebar rounded-2xl border bg-white p-5">
        <div className="mb-3 flex items-center justify-between">
          <h2 className="flex items-center gap-2 text-xl"><ListFilter />Filteri</h2>
          <Button variant="link" className="px-0" onClick={clear}>Poništi</Button>
        </div>
        {fields}
      </aside>
      <Sheet>
        <SheetTrigger asChild>
          <Button variant="outline" className="filter-trigger bg-white"><ListFilter /> Filteri</Button>
        </SheetTrigger>
        <SheetContent side="left" className="gap-0 bg-white">
          <SheetHeader>
            <SheetTitle>Filteri</SheetTitle>
            <SheetDescription>Izaberi format, cenu i kategorije.</SheetDescription>
          </SheetHeader>
          <div className="overflow-y-auto px-5">{fields}</div>
          <div className="mt-auto grid gap-1 border-t p-4">
            <SheetClose asChild><Button>Prikaži rezultate ({count})</Button></SheetClose>
            <Button variant="ghost" onClick={clear}>Poništi filtere</Button>
          </div>
        </SheetContent>
      </Sheet>
    </>
  )
}
