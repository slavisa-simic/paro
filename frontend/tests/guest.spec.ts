import { test, expect } from '@playwright/test'

test('a guest can find coffee and compare the basket after a reload', async ({ page }) => {
  await page.goto('/')
  await page.getByRole('searchbox').fill('kafa')
  await page.getByRole('button', { name: 'Pretraži' }).click()
  await page.getByRole('link', { name: /Grand Gold Strong/ }).click()
  await page.getByRole('button', { name: /Dodaj u korpu/ }).click()
  await page.getByRole('link', { name: /Moja korpa/ }).click()
  await page.reload()

  const bestOffer = page.locator('.best')
  await expect(bestOffer).toContainText('Maxi')
  await expect(bestOffer).toContainText('429,99 RSD')
})
