import { useEffect, useState } from 'react'
import type { BasketItem } from './api'

const storageKey = 'paro.basket'

function readBasket(): BasketItem[] {
  try {
    const saved = JSON.parse(localStorage.getItem(storageKey) ?? '[]')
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
  const [items, setItems] = useState(readBasket)
  const [saved, setSaved] = useState(true)

  useEffect(() => {
    try {
      localStorage.setItem(storageKey, JSON.stringify(items))
      setSaved(true)
    } catch {
      setSaved(false)
    }
  }, [items])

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

  return { items, saved, quantityOf, setQuantity, setItems }
}

export type Basket = ReturnType<typeof useBasket>
