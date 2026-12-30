import type { ReactNode } from 'react'
import { ResponsiveContainer } from 'recharts'
import { cn } from '@/lib/utils'

export function ChartContainer({ children, className }: { children: ReactNode; className?: string }) {
  return (
    <div data-slot="chart" className={cn('h-56 w-full min-w-0 text-xs', className)}>
      <ResponsiveContainer initialDimension={{ width: 320, height: 224 }}>{children}</ResponsiveContainer>
    </div>
  )
}
