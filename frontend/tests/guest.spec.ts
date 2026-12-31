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

test('a guest can see where to buy the demo basket', async ({ page }) => {
  await page.goto('/')
  await page.getByRole('button', { name: 'Dodaj sve u korpu' }).click()
  await page.getByRole('link', { name: 'Uporedi korpu' }).click()

  await expect(page.getByText('Ušteda 62,00 RSD')).toBeVisible()
  await page.getByText('Detalji kupovine').click()
  await expect(page.locator('details section').filter({ hasText: 'Maxi' })).toContainText('749,98 RSD')
  await expect(page.locator('details section').filter({ hasText: 'UNIVEREXPORT - L' })).toContainText('147,99 RSD')
})

test('a guest can switch to the last week of coffee prices', async ({ page }) => {
  await page.goto('/proizvodi/8606018311750')
  await page.getByRole('tab', { name: '7 dana' }).click()

  await expect(page.getByRole('tabpanel')).toContainText('od 7')
  await expect(page.getByRole('combobox', { name: 'Format za istoriju cena' })).toContainText('Maxi')
})

test('a guest can close sign-in and keep the basket', async ({ page }) => {
  await page.goto('/')
  await page.getByRole('button', { name: 'Dodaj sve u korpu' }).click()
  await page.getByRole('button', { name: 'Prijavi se' }).click()
  await page.getByRole('button', { name: 'Nastavi kao gost' }).click()

  await expect(page.getByRole('link', { name: 'Moja korpa 3' })).toBeVisible()
})
