/** The server's unit for a divided prevention shield (Angel of Salvation, Remedy). */
export const PREVENTION_UNIT = 'damage prevention'

export type DivisionKind = 'damage' | 'counters' | 'prevention'

/** What a division divides, read off the server's unit: absent is damage, a counter names itself. */
export function divisionKind(unit: string | null | undefined): DivisionKind {
  if (!unit) return 'damage'
  return unit === PREVENTION_UNIT ? 'prevention' : 'counters'
}

/** Highlight of a target the player divides something among on the board. */
export interface DistributeAccent {
  readonly border: string
  readonly glow: string
  readonly idleBorder: string
  readonly idleGlow: string
  readonly badge: string
  readonly badgeShadow: string
}

const DEALT_ACCENT: DistributeAccent = {
  border: '#ff6b35',
  glow: '0 0 16px rgba(255, 107, 53, 0.7), 0 0 32px rgba(255, 107, 53, 0.4)',
  idleBorder: '#ff8c42',
  idleGlow: '0 0 12px rgba(255, 140, 66, 0.5), 0 0 24px rgba(255, 140, 66, 0.3)',
  badge: '#dc2626',
  badgeShadow: '0 2px 8px rgba(220, 38, 38, 0.6)',
}

const PREVENTION_ACCENT: DistributeAccent = {
  border: '#3b82f6',
  glow: '0 0 16px rgba(59, 130, 246, 0.7), 0 0 32px rgba(59, 130, 246, 0.4)',
  idleBorder: '#60a5fa',
  idleGlow: '0 0 12px rgba(96, 165, 250, 0.5), 0 0 24px rgba(96, 165, 250, 0.3)',
  badge: '#2563eb',
  badgeShadow: '0 2px 8px rgba(37, 99, 235, 0.6)',
}

/** Blue for prevention shields, so a share never looks like damage to its target; orange and red otherwise. */
export function distributeAccent(preventsDamage: boolean): DistributeAccent {
  return preventsDamage ? PREVENTION_ACCENT : DEALT_ACCENT
}
