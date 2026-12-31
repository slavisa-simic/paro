import { useMutation, useQuery } from '@tanstack/react-query'
import { Heart } from 'lucide-react'
import { Button } from '@/components/ui/button'
import { useSession } from './Session'

export function useFavorites() {
  const { account, request } = useSession()
  return useQuery({
    queryKey: ['user', account?.id, 'favorites'],
    enabled: !!account,
    queryFn: () => request<string[]>('favorites'),
  })
}

export function FavoriteButton({ barcode, name }: { barcode: string; name: string }) {
  const { account, openAuth, request } = useSession()
  const favorites = useFavorites()
  const saved = favorites.data?.includes(barcode) ?? false
  const change = useMutation({
    mutationFn: () => request('favorites/' + barcode, saved ? 'DELETE' : 'PUT'),
    onSuccess: () => favorites.refetch(),
  })

  return (
    <div className="absolute top-2 right-2">
      <Button variant="ghost" className="size-11 rounded-full bg-white/90 hover:bg-yellow" aria-pressed={saved}
        aria-label={(saved ? 'Ukloni iz omiljenih – ' : 'Dodaj u omiljene – ') + name}
        disabled={change.isPending || favorites.isFetching}
        onClick={() => account ? change.mutate() : openAuth('login')}>
        <Heart className={saved ? 'fill-petrol' : ''} />
      </Button>
      {change.isError && <p role="alert" className="absolute right-0 w-32 rounded-lg bg-white p-2 text-sm text-destructive">Pokušaj ponovo.</p>}
    </div>
  )
}
