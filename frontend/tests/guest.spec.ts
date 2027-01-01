import { test, expect } from '@playwright/test'
import type { Comparison } from '../src/api'

function money(value: number) {
  return value.toLocaleString('sr-Latn-RS', { minimumFractionDigits: 2, maximumFractionDigits: 2 }) + ' RSD'
}

test('a guest can find coffee and compare the basket after a reload', async ({ page }) => {
  await page.goto('/')
  await page.getByRole('searchbox').fill('kafa')
  await page.getByRole('button', { name: 'Pretraži' }).click()
  await page.getByRole('link', { name: /Grand Gold Strong/ }).click()
  await page.getByRole('button', { name: /Dodaj u korpu/ }).click()
  await page.getByRole('link', { name: /Moja korpa/ }).click()
  await expect(page.locator('.best')).toBeVisible()
  const response = page.waitForResponse('**/api/baskets/compare')
  await page.reload()

  const comparison: Comparison = await (await response).json()
  const cheapest = comparison.results.find(result => result.market === comparison.cheapestMarket)
  if (!cheapest || cheapest.total === null) throw new Error('Nema cene za kafu.')
  const bestOffer = page.locator('.best')
  await expect(bestOffer).toContainText(cheapest.market)
  await expect(bestOffer).toContainText(money(cheapest.total))
  await expect(bestOffer).toContainText('Poznate cene · 1 od 1')
})

test('a guest can see where to buy the demo basket', async ({ page }) => {
  const response = page.waitForResponse('**/api/baskets/compare')
  await page.goto('/')
  const { bestPlan }: Comparison = await (await response).json()
  if (!bestPlan) throw new Error('Nema plana za primer korpe.')
  await page.getByRole('button', { name: 'Dodaj sve u korpu' }).click()
  await page.getByRole('link', { name: 'Uporedi korpu' }).click()

  const plan = page.locator('[data-slot="card"]').filter({ hasText: 'Detalji kupovine' })
  await expect(plan).toContainText(money(bestPlan.total))
  if (bestPlan.savings && bestPlan.savings > 0) {
    await expect(plan).toContainText('Ušteda ' + money(bestPlan.savings))
  } else {
    await expect(plan).not.toContainText('Ušteda')
  }
  await page.getByText('Detalji kupovine').click()
  const markets = page.locator('details section')
  await expect(markets).toHaveCount(bestPlan.purchases.length)
  for (const purchase of bestPlan.purchases) {
    await expect(markets.filter({ hasText: purchase.market })).toContainText(money(purchase.subtotal))
  }
})

test('a guest can switch to the last week of coffee prices', async ({ page }) => {
  await page.goto('/proizvodi/8606018311750')
  await page.getByRole('tab', { name: '7 dana' }).click()
  const format = page.getByRole('combobox', { name: 'Format za istoriju cena' })
  await format.click()
  await page.getByRole('option', { name: 'Maxi' }).click()

  await expect(page.getByRole('tabpanel')).toContainText('od 7')
  await expect(format).toContainText('Maxi')
})

test('a guest can close sign-in and keep the basket', async ({ page }) => {
  await page.goto('/')
  await page.getByRole('button', { name: 'Dodaj sve u korpu' }).click()
  await page.getByRole('button', { name: 'Prijavi se' }).click()
  await page.getByRole('button', { name: 'Nastavi kao gost' }).click()

  await expect(page.getByRole('link', { name: 'Moja korpa 3' })).toBeVisible()
})
