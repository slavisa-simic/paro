import { useState } from 'react'
import { CalendarX2 } from 'lucide-react'
import { Area, AreaChart, CartesianGrid, Tooltip, XAxis, YAxis } from 'recharts'
import { usePriceHistory, type Price } from '@/api'
import { formatDate, Money } from '@/components/Prices'
import { LoadError, Loading } from '@/components/Status'
import { Card } from '@/components/ui/card'
import { ChartContainer } from '@/components/ui/chart'
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from '@/components/ui/select'
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs'
import { sources } from '@/demo'

const periods = [7, 30, 90]

// Svaki dan dobija mesto na osi. Bez merenja linija se prekida.
function calendar(from: string, days: number, prices: Price[]) {
  const date = new Date(from)
  const rows = []
  for (let i = 0; i < days; i++) {
    const day = date.toISOString().slice(0, 10)
    const price = prices.find(item => item.priceDate === day)
    rows.push({ date: day, amount: price?.packagePrice ?? null, price })
    date.setUTCDate(date.getUTCDate() + 1)
  }
  return rows
}

function HistoryChart({ barcode, days, format }: { barcode: string; days: number; format: string }) {
  const history = usePriceHistory(barcode, days)
  if (history.isPending) return <Loading />
  if (history.isError) return <LoadError retry={history.refetch} />

  const { from, to, prices } = history.data
  const measurements = prices.filter(price => price.formatName === format)
  const latest = measurements.at(-1)
  const rows = calendar(from, days, measurements)

  return (
    <>
      <div className="my-4 flex flex-wrap items-center justify-between gap-2 text-sm">
        <p className="muted">
          {formatDate(from)} – {formatDate(to)}
          <span className="block font-bold text-petrol">Dani sa cenom · {measurements.length} od {days}</span>
        </p>
        {latest && (
          <p className="flex flex-col items-end gap-1 sm:flex-row sm:items-center sm:gap-2">
            <span><span className="sr-only">Poslednja cena od </span>{formatDate(latest.priceDate)}</span>
            <span className="rounded-lg bg-yellow px-3 py-1.5 text-base"><Money value={latest.packagePrice} /></span>
          </p>
        )}
      </div>
      {!latest ? (
        <p className="muted flex flex-col items-center gap-3 py-10 text-center" role="status">
          <CalendarX2 size={32} /> Nema zabeleženih cena u ovom periodu za {format}.
        </p>
      ) : (
        <>
          <ChartContainer>
            <AreaChart data={rows} margin={{ top: 10, right: 22, left: 0, bottom: 0 }}
              aria-label={'Cena pakovanja u dinarima za ' + format}>
              <defs>
                <linearGradient id="priceFill" x1="0" y1="0" x2="0" y2="1">
                  <stop offset="0%" stopColor="var(--color-mint)" />
                  <stop offset="100%" stopColor="var(--color-mint)" stopOpacity={0.15} />
                </linearGradient>
              </defs>
              <CartesianGrid vertical={false} stroke="var(--color-border)" />
              <XAxis dataKey="date" tickFormatter={day => formatDate(day).slice(0, 6)}
                axisLine={false} tickLine={false} tickMargin={10} minTickGap={22} interval="preserveStartEnd" />
              <YAxis width="auto" axisLine={false} tickLine={false} tickCount={5}
                domain={['auto', 'auto']} tickFormatter={amount => amount.toLocaleString('sr-Latn-RS')} />
              <Tooltip labelFormatter={day => formatDate(String(day))}
                formatter={amount => [<Money value={Number(amount)} />, 'Pakovanje']} />
              <Area type="linear" dataKey="amount" connectNulls={false} isAnimationActive={false}
                stroke="var(--color-price-line)" strokeWidth={3} fill="url(#priceFill)"
                dot={measurements.length > 12
                  ? { r: 1.5, strokeWidth: 1, fill: 'var(--color-price-line)' }
                  : { r: 4, strokeWidth: 2, fill: 'var(--color-yellow)' }} />
            </AreaChart>
          </ChartContainer>
          {measurements.length < days && (
            <p className="muted my-2 text-sm">Prazna mesta označavaju dane bez zabeležene cene.</p>
          )}
          <details className="mt-3 border-t text-sm">
            <summary className="cursor-pointer py-3 font-extrabold">Cene po danima</summary>
            <ul className="max-h-72 divide-y overflow-y-auto" tabIndex={0} aria-label={'Cene za ' + format}>
              {[...rows].reverse().map(row => (
                <li key={row.date} className="flex flex-wrap items-center justify-between gap-x-4 py-2 pr-2">
                  {formatDate(row.date)}
                  {row.price ? (
                    <>
                      <Money value={row.price.packagePrice} />
                      <span className="muted w-full wrap-anywhere">
                        {row.price.sourceFile} · Preuzeto {formatDate(row.price.downloadedOn)}
                      </span>
                    </>
                  ) : <span className="muted">Nema merenja</span>}
                </li>
              ))}
            </ul>
          </details>
        </>
      )}
    </>
  )
}

export default function PriceHistory({ barcode, offers }: { barcode: string; offers: Price[] }) {
  const formats = new Set([...sources.map(([name]) => name), ...offers.map(price => price.formatName)])
  const [format, setFormat] = useState(offers[0]?.formatName ?? sources[0][0])

  return (
    <Card className="mt-7">
      <Tabs defaultValue="30" className="min-w-0 p-4 sm:p-6">
        <div className="flex flex-wrap items-center gap-3">
          <h2 className="mr-auto text-2xl">Istorija cena</h2>
          <Select value={format} onValueChange={setFormat}>
            <SelectTrigger className="min-h-11 w-full sm:w-56" aria-label="Format za istoriju cena">
              <SelectValue />
            </SelectTrigger>
            <SelectContent>
              {[...formats].map(name => <SelectItem key={name} value={name}>{name}</SelectItem>)}
            </SelectContent>
          </Select>
          <TabsList className="w-full sm:w-fit" aria-label="Period">
            {periods.map(days => (
              <TabsTrigger key={days} value={String(days)}>{days} dana</TabsTrigger>
            ))}
          </TabsList>
        </div>
        {periods.map(days => (
          <TabsContent key={days} value={String(days)}>
            <HistoryChart barcode={barcode} days={days} format={format} />
          </TabsContent>
        ))}
      </Tabs>
    </Card>
  )
}
