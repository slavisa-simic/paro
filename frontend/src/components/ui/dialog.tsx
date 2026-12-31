import type { ComponentProps } from 'react'
import { Dialog as Primitive } from 'radix-ui'
import { X } from 'lucide-react'
import { cn } from '@/lib/utils'

export const Dialog = Primitive.Root
export const DialogTitle = Primitive.Title
export const DialogDescription = Primitive.Description
export const DialogClose = Primitive.Close

export function DialogContent({ className, children, ...props }: ComponentProps<typeof Primitive.Content>) {
  return (
    <Primitive.Portal>
      <Primitive.Overlay className="fixed inset-0 z-40 bg-petrol/55" />
      <Primitive.Content data-slot="dialog-content" className={cn(
        'fixed top-1/2 left-1/2 z-50 max-h-[92dvh] w-[calc(100%-2rem)] max-w-md -translate-1/2 overflow-auto rounded-2xl bg-white p-6 shadow-xl sm:p-8',
        className
      )} {...props}>
        {children}
        <DialogClose className="absolute top-2 right-2 grid size-11 place-items-center rounded-lg hover:bg-muted" aria-label="Zatvori">
          <X size={21} />
        </DialogClose>
      </Primitive.Content>
    </Primitive.Portal>
  )
}
