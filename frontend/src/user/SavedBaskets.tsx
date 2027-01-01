import { useState, type FormEvent } from 'react'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { ArrowRight, Bookmark, Check, ShoppingBasket, Trash2 } from 'lucide-react'
import { Link, useNavigate } from 'react-router-dom'
import { useProduct, type BasketItem } from '@/api'
import { ProductArt } from '@/components/ProductArt'
import type { Basket } from '@/useBasket'
import { LoadError, Loading } from '@/components/Status'
import { Button } from '@/components/ui/button'
import { Dialog, DialogClose, DialogContent, DialogDescription, DialogTitle } from '@/components/ui/dialog'
import { Input } from '@/components/ui/input'
import { Label } from '@/components/ui/label'
import { useSession } from './Session'

type SavedBasket = { id: number; name: string; items: BasketItem[] }

function useSavedBaskets() {
  const { account, request } = useSession()
  return useQuery({
    queryKey: ['user', account?.id, 'lists'],
    enabled: !!account,
    queryFn: () => request<SavedBasket[]>('lists'),
  })
}

export function SaveBasketButton({ items }: { items: BasketItem[] }) {
  const { account, openAuth, request } = useSession()
  const [open, setOpen] = useState(false)
  const [selected, setSelected] = useState('')
  const lists = useSavedBaskets()
  const save = useMutation({
    mutationFn: (name: string) => request<SavedBasket>(selected ? 'lists/' + selected : 'lists',
      selected ? 'PUT' : 'POST', { name, items }),
    onSuccess: () => lists.refetch(),
  })

  function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    save.mutate(String(new FormData(event.currentTarget).get('name')).trim())
  }

  return (
    <>
      <Button variant="secondary" className="min-h-12 w-full text-base" onClick={() => {
        if (!account) return openAuth('login')
        save.reset()
        setSelected('')
        setOpen(true)
      }}><Bookmark /> Sačuvaj korpu</Button>
      <Dialog open={open} onOpenChange={setOpen}>
        <DialogContent>
          <DialogTitle className="pr-7 text-2xl">Sačuvaj korpu</DialogTitle>
          <DialogDescription className="muted my-3">
            Čuvamo artikle i količine. Cene ćemo proveriti kada ponovo otvoriš korpu.
          </DialogDescription>
          {save.isSuccess ? (
            <div className="grid gap-4">
              <p className="flex items-center gap-2 rounded-xl bg-mint p-3 font-bold"><Check /> Korpa je sačuvana.</p>
              <Button asChild><Link to="/liste">Moje liste <ArrowRight /></Link></Button>
            </div>
          ) : (
            <form onSubmit={submit} className="grid gap-4">
              {!!lists.data?.length && <div>
                <Label htmlFor="target">Sačuvaj kao</Label>
                <select className="h-12 w-full rounded-lg border px-3" id="target" value={selected}
                  onChange={event => setSelected(event.target.value)}>
                  <option value="">Nova korpa</option>
                  {lists.data.map(list => <option key={list.id} value={list.id}>{list.name}</option>)}
                </select>
              </div>}
              <div>
                <Label htmlFor="basket-name">Naziv korpe</Label>
                <Input key={selected} className="h-12" name="name" id="basket-name" required maxLength={80}
                  defaultValue={lists.data?.find(list => String(list.id) === selected)?.name} placeholder="Nedeljna kupovina" />
              </div>
              {save.isError && <p role="alert" className="text-destructive">Korpa nije sačuvana. Proveri naziv i artikle.</p>}
              <Button variant="secondary" disabled={save.isPending}>{selected ? 'Zameni sačuvanu korpu' : 'Sačuvaj'}</Button>
            </form>
          )}
        </DialogContent>
      </Dialog>
    </>
  )
}

function BasketPreview({ barcode }: { barcode: string }) {
  const { data } = useProduct(barcode)
  if (!data) return null
  return (
    <div className="relative size-20 shrink-0 mix-blend-multiply sm:size-24 lg:size-32">
      <ProductArt product={data} />
    </div>
  )
}

export function SavedBaskets({ basket }: { basket: Basket }) {
  const { request } = useSession()
  const lists = useSavedBaskets()
  const client = useQueryClient()
  const navigate = useNavigate()
  const [selected, setSelected] = useState<SavedBasket | null>(null)
  const [deleting, setDeleting] = useState(false)
  const remove = useMutation({
    mutationFn: (id: number) => request('lists/' + id, 'DELETE'),
    onSuccess: () => { setSelected(null); return lists.refetch() },
  })

  function restore(list: SavedBasket) {
    // Lista čuva količine. Ponudu i izvore cena tražimo ponovo pri otvaranju.
    client.removeQueries({ queryKey: ['comparison', list.items] })
    client.invalidateQueries({ queryKey: ['product'], refetchType: 'none' })
    basket.setItems(list.items)
    navigate('/korpa')
  }

  if (lists.isPending) return <Loading />
  if (lists.isError) return <LoadError retry={lists.refetch} />
  if (!lists.data.length) return <p className="muted">U korpi izaberi „Sačuvaj korpu“ da bi se pojavila ovde.</p>

  return (
    <>
      <ul className="grid gap-4 md:grid-cols-2">
        {lists.data.map(list => (
          <li key={list.id} className="flex min-w-0 items-start rounded-2xl border odd:bg-yellow/20 even:bg-mint/60">
            <button className="flex min-w-0 flex-1 items-center gap-2 self-stretch rounded-2xl py-5 pl-5 text-left hover:underline" onClick={() => {
              if (!basket.items.length) return restore(list)
              setSelected(list)
              setDeleting(false)
            }}>
              <ShoppingBasket className="hidden shrink-0 self-start lg:block" size={28} />
              <span className="min-w-0 flex-1 wrap-anywhere">
                <strong className="text-lg lg:text-2xl">{list.name}</strong>
                <span className="mt-1 block text-sm">Broj artikala · {list.items.length}</span>
                <ArrowRight className="mt-4" size={24} />
              </span>
              <BasketPreview barcode={list.items[0].barcode} />
            </button>
            <Button variant="ghost" className="m-1 size-11 hover:text-destructive" aria-label={'Obriši korpu – ' + list.name}
              onClick={() => { remove.reset(); setSelected(list); setDeleting(true) }}><Trash2 /></Button>
          </li>
        ))}
      </ul>
      <Dialog open={!!selected} onOpenChange={() => setSelected(null)}>
        {selected && <DialogContent>
          <DialogTitle className="pr-6 text-2xl wrap-anywhere">{selected.name}</DialogTitle>
          <DialogDescription className="muted my-4">
            {deleting ? 'Obrisati sačuvanu korpu?' : 'Otvaranjem ove korpe zamenićeš artikle u trenutnoj korpi.'}
          </DialogDescription>
          {deleting && remove.isError && <p role="alert">Brisanje nije uspelo. Pokušaj ponovo.</p>}
          <div className="flex flex-wrap justify-end gap-2">
            <DialogClose asChild><Button variant="ghost">Otkaži</Button></DialogClose>
            {deleting
              ? <Button variant="destructive" disabled={remove.isPending} onClick={() => remove.mutate(selected.id)}>Obriši</Button>
              : <Button variant="secondary" onClick={() => restore(selected)}>Otvori korpu</Button>}
          </div>
        </DialogContent>}
      </Dialog>
    </>
  )
}
