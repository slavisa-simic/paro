import { Search as SearchIcon } from 'lucide-react'
import { useNavigate } from 'react-router-dom'
import { Input } from '@/components/ui/input'
import { Button } from '@/components/ui/button'

export function Search({ query = '', hero = false }: { query?: string; hero?: boolean }) {
  const navigate = useNavigate()

  return (
    <form role="search" className="search" onSubmit={event => {
      event.preventDefault()
      const term = String(new FormData(event.currentTarget).get('q')).trim()
      navigate(term ? '/proizvodi?q=' + encodeURIComponent(term) : '/proizvodi')
    }}>
      <label className="flex min-w-0 flex-1 items-center gap-3">
        {hero && <SearchIcon className="shrink-0" aria-hidden />}
        <span className="sr-only">Pretraži proizvode ili brendove</span>
        <Input key={query} type="search" name="q" defaultValue={query} placeholder="Pretraži proizvode ili brendove" />
      </label>
      <Button type="submit" variant="secondary" aria-label="Pretraži">
        {hero ? 'Pretraži' : <SearchIcon />}
      </Button>
    </form>
  )
}
