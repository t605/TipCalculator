import { test, expect } from '@playwright/test'

// LinkedIn feedback (2026-12-21): 10.00 split between 3 people shows 3.33 each,
// and 3 x 3.33 = 9.99, so one cent goes missing. The app keeps 3.33 as the share
// and shows a note under "Total per person" saying who pays the difference.

test('10.00 split between 3 shows 3.33 each and the rounding note', async ({ page }) => {
  await page.goto('./')

  await page.getByTestId('bill-input').fill('10')
  await page.getByTestId('split-toggle').click()
  await page.getByTestId('people-input').fill('3')

  await expect(page.getByTestId('total-per-person')).toHaveText('3.33')
  await expect(page.getByTestId('split-rounding-note')).toBeVisible()
  await expect(page.getByTestId('split-rounding-note')).toHaveText('Rounded: 1 person pays 3.34 USD')
})

test('20.00 split between 3 shows 6.67 each and 1 person pays 6.66', async ({ page }) => {
  await page.goto('./')

  await page.getByTestId('bill-input').fill('20')
  await page.getByTestId('split-toggle').click()
  await page.getByTestId('people-input').fill('3')

  await expect(page.getByTestId('total-per-person')).toHaveText('6.67')
  await expect(page.getByTestId('split-rounding-note')).toHaveText('Rounded: 1 person pays 6.66 USD')
})

test('10.00 split between 2 shows 5.00 each and no rounding note', async ({ page }) => {
  await page.goto('./')

  await page.getByTestId('bill-input').fill('10')
  await page.getByTestId('split-toggle').click()
  await page.getByTestId('people-input').fill('2')

  await expect(page.getByTestId('total-per-person')).toHaveText('5.00')
  await expect(page.getByTestId('split-rounding-note')).toBeHidden()
})
