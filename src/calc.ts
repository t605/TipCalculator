// Pure calculation and validation helpers, kept separate from the UI so they can be unit-tested.

/** Accepts "321,00" or "321.00"; returns 0 for empty/invalid/negative input. */
export function parseNumber(value: string): number {
  const n = parseFloat(value.replace(',', '.'))
  return Number.isFinite(n) && n > 0 ? n : 0
}

/** Keeps only digits and one decimal separator (comma or dot). */
export function sanitizeDecimal(value: string): string {
  const cleaned = value.replace(/[^\d.,]/g, '')
  const i = cleaned.search(/[.,]/)
  if (i === -1) return cleaned
  return cleaned.slice(0, i + 1) + cleaned.slice(i + 1).replace(/[.,]/g, '')
}

export const MAX_TIP_PERCENT = 100
export const MIN_PEOPLE = 1
export const MAX_PEOPLE = 5

export const TIP_ERROR = `Tip must be from 0 to ${MAX_TIP_PERCENT}%`
export const PEOPLE_ERROR = `Number of people must be from ${MIN_PEOPLE} to ${MAX_PEOPLE}`

/** An empty tip counts as 0%. Anything above MAX_TIP_PERCENT is an error. */
export function tipError(tipPercent: string): string | null {
  return parseNumber(tipPercent) > MAX_TIP_PERCENT ? TIP_ERROR : null
}

/** An empty field counts as one person. 0 or more than MAX_PEOPLE is an error. */
export function peopleError(people: string): string | null {
  if (people.trim() === '') return null
  const n = Number(people)
  return Number.isInteger(n) && n >= MIN_PEOPLE && n <= MAX_PEOPLE ? null : PEOPLE_ERROR
}

/** Whole number of people; empty or invalid counts as 1. Call peopleError first to reject values out of range. */
export function parsePeople(value: string): number {
  const n = parseInt(value, 10)
  return Number.isFinite(n) && n >= MIN_PEOPLE ? n : MIN_PEOPLE
}

export interface TipResult {
  tipAmount: number
  total: number
  tipPerPerson: number
  totalPerPerson: number
}

/** The amounts, or null when the tip or the number of people is out of range. */
export function calculate(bill: string, tipPercent: string, people: string): TipResult | null {
  if (tipError(tipPercent) || peopleError(people)) return null
  const billValue = parseNumber(bill)
  const tipAmount = (billValue * parseNumber(tipPercent)) / 100
  const total = billValue + tipAmount
  const n = parsePeople(people)
  return { tipAmount, total, tipPerPerson: tipAmount / n, totalPerPerson: total / n }
}

/** Some people pay a slightly different share, because the even share had to be rounded. */
export interface SplitRounding {
  /** How many people pay `amount` instead of the shown share. */
  count: number
  /** What those people pay, already rounded to the currency's decimals. */
  amount: number
}

/**
 * When the shown per-person share times the number of people does not give the shown total
 * (10.00 / 3 = 3.33 each, but 3 x 3.33 = 9.99), says who pays the difference:
 * 10.00 / 3 -> 1 person pays 3.34; 20.00 / 3 -> 6.67 each, 1 person pays 6.66.
 * Works in whole minor units (cents) of the currency, so 0-decimal currencies such as HUF work too.
 * Returns null when the shares add up exactly (an even split, or one person).
 */
export function splitRounding(total: number, people: number, decimals: number): SplitRounding | null {
  if (!Number.isFinite(total) || !Number.isInteger(people) || people < 2) return null
  const unit = 10 ** decimals
  // The same rounding the screen uses (toFixed), counted in whole cents.
  const toMinor = (value: number) => Math.round(Number(value.toFixed(decimals)) * unit)
  const totalMinor = toMinor(total)
  const shareMinor = toMinor(total / people)
  const difference = totalMinor - shareMinor * people
  if (difference === 0) return null
  const step = difference > 0 ? 1 : -1
  return { count: Math.abs(difference), amount: (shareMinor + step) / unit }
}

/** The system share sheet reports "cancelled by the user" as an AbortError; that is not a failure. */
export function isShareCancel(error: unknown): boolean {
  if (typeof error !== 'object' || error === null) return false
  const { name, message } = error as { name?: unknown; message?: unknown }
  // The browser says AbortError; the Android app's share plugin says "Share canceled".
  return name === 'AbortError' || message === 'Share canceled'
}
