// The wire format reserves -1 for unlimited. An omitted value follows table size.
export const UNLIMITED_MULLIGANS = -1
export const MAX_FINITE_MULLIGANS = 2_147_483_647

export function isFreeMulliganCount(value: unknown): value is number {
  return typeof value === 'number' && Number.isInteger(value) &&
    value >= UNLIMITED_MULLIGANS && value <= MAX_FINITE_MULLIGANS
}

export function freeMulliganLabel(count: number): string {
  if (count === UNLIMITED_MULLIGANS) return 'Unlimited free mulligans'
  return `${count} free mulligan${count === 1 ? '' : 's'}`
}
