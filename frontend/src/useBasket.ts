import { useEffect, useState } from 'react'
import type { BasketItem } from './api'
import { useSession } from './user/Session'

const storageKey = 'paro.basket'

function readBasket(accountKey?: string): BasketItem[] {
  try {
    const active = accountKey ? sessionStorage.getItem(accountKey) : null
    const saved = JSON.parse(active ?? localStorage.getItem(storageKey) ?? '[]')
    if (!Array.isArray(saved)) return []
    return saved
      .filter(item => typeof item?.barcode === 'string' && /^\d{13}$/.test(item.barcode)
        && Number.isInteger(item.quantity) && item.quantity > 0)
      .map(({ barcode, quantity }) => ({ barcode, quantity }))
  } catch {
    return []
  }
}

export function useBasket() {
  const { account } = useSession()
  const accountKey = account ? storageKey + '.' + account.id : undefined
  const [items, updateItems] = useState(() => readBasket(accountKey))
  const [saved, setSaved] = useState(true)
  const [confirmationId, setConfirmationId] = useState(() => {
    if (!accountKey) return null
    try {
      return sessionStorage.getItem(accountKey + '.purchase') ?? crypto.randomUUID()
    } catch {
      return crypto.randomUUID()
    }
  })

  useEffect(() => {
    try {
      if (accountKey && confirmationId) {
        sessionStorage.setItem(accountKey, JSON.stringify(items))
        sessionStorage.setItem(accountKey + '.purchase', confirmationId)
      } else {
        localStorage.setItem(storageKey, JSON.stringify(items))
      }
      setSaved(true)
    } catch {
      setSaved(false)
    }
  }, [accountKey, items, confirmationId])

  // Ponovni pokušaj za istu korpu koristi isti broj potvrde.
  function setItems(next: BasketItem[]) {
    updateItems(next)
    if (account) setConfirmationId(crypto.randomUUID())
  }

  function quantityOf(barcode: string) {
    return items.find(item => item.barcode === barcode)?.quantity ?? 0
  }

  function setQuantity(barcode: string, quantity: number) {
    if (quantity <= 0) {
      setItems(items.filter(item => item.barcode !== barcode))
    } else if (quantityOf(barcode) === 0) {
      setItems([...items, { barcode, quantity }])
    } else {
      setItems(items.map(item => item.barcode === barcode ? { barcode, quantity } : item))
    }
  }

  return { items, saved, confirmationId, quantityOf, setQuantity, setItems }
}

export type Basket = ReturnType<typeof useBasket>
