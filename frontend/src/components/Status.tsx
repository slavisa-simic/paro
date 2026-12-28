import { CircleAlert, LoaderCircle, RefreshCw } from 'lucide-react'
import { Button } from '@/components/ui/button'

export function Loading() {
  return (
    <p role="status" className="flex items-center justify-center gap-2 py-12">
      <LoaderCircle className="motion-safe:animate-spin" /> Učitavanje…
    </p>
  )
}

export function LoadError({ retry }: { retry: () => void }) {
  return (
    <div role="alert" className="flex flex-col items-center gap-3 py-10 text-center">
      <CircleAlert size={32} />
      <strong>Ne možemo da učitamo podatke sa servera.</strong>
      <Button onClick={retry}><RefreshCw /> Pokušaj ponovo</Button>
    </div>
  )
}
