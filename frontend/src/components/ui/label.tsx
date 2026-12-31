import type { ComponentProps } from 'react'
import { Label as Primitive } from 'radix-ui'
import { cn } from '@/lib/utils'

export function Label({ className, ...props }: ComponentProps<typeof Primitive.Root>) {
  return <Primitive.Root data-slot="label" className={cn('mb-1.5 block text-sm font-bold', className)} {...props} />
}
