// Two long names, the step strip and the zone piles compete for the same row.
export function compactLifeLayout(width: number) {
  return width < 900
}

/** A second row on a sideways phone would cut into the battlefield. Keep the
 * controls in the corner and fit the fan between the two bottom corners. */
export function controlLayout(width: number, height: number, observer: boolean) {
  if (observer || width >= 1024) return 'floating'
  return height < 480 && width >= 520 ? 'corner' : 'row'
}

export const CORNER_WIDTH = 218

export function fanSpacing(count: number, cardWidth: number, available: number) {
  // Keep both edge cards visible when even the minimum card width exceeds the budget.
  const normal = cardWidth * Math.max(0.5, 0.85 - count * 0.025)
  return Math.min(normal, Math.max(0, available - cardWidth) / Math.max(1, count - 1))
}
