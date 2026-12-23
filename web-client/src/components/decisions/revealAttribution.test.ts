import { describe, expect, it } from 'vitest'
import { entityId } from '@/types'
import { revealAttribution } from './revealAttribution'

const me = entityId('me')
const bob = entityId('bob')
const cara = entityId('cara')
const names: Record<string, string> = { bob: 'Bob', cara: 'Cara' }

const attribute = (
  revealer: typeof me,
  owners: readonly (typeof me)[] | undefined,
  transitionLabel: string | null = null,
  multipleRevealers = false
) =>
  revealAttribution({
    transitionLabel,
    isYourReveal: revealer === me,
    revealingPlayerId: revealer,
    multipleRevealers,
    cardOwnerIds: owners,
    cardOwnerIsYours: owners?.map((o) => o === me),
    opponentLabel: (id) => (id && names[id]) ?? 'Opponent',
  })

describe('revealAttribution', () => {
  it('keeps the plain headings when the cards are the revealing player\'s own', () => {
    expect(attribute(me, undefined)).toEqual({ heading: 'Revealed', showOwnerBadges: false })
    expect(attribute(bob, undefined)).toEqual({ heading: 'Bob Revealed', showOwnerBadges: false })
  })

  it('names the opponent whose card your spell revealed', () => {
    expect(attribute(me, [bob])).toEqual({ heading: 'Bob Revealed', showOwnerBadges: false })
  })

  it('tells you the card is yours when an opponent\'s spell revealed it', () => {
    expect(attribute(bob, [me, me])).toEqual({ heading: 'You Revealed', showOwnerBadges: false })
  })

  it('names the victim, not the caster, to a bystander', () => {
    expect(attribute(bob, [cara])).toEqual({ heading: 'Cara Revealed', showOwnerBadges: false })
  })

  it('badges each card when several players revealed', () => {
    expect(attribute(bob, [me, cara])).toEqual({ heading: 'Revealed', showOwnerBadges: true })
  })

  it('heads a zone transition with the player who moved the card and badges its owner', () => {
    const label = 'Returned to battlefield from graveyard'
    expect(attribute(bob, [me], label)).toEqual({ heading: `Bob ${label}`, showOwnerBadges: true })
    expect(attribute(bob, [me, bob], label)).toEqual({ heading: `Bob ${label}`, showOwnerBadges: true })
    expect(attribute(bob, undefined, label)).toEqual({ heading: `Bob ${label}`, showOwnerBadges: false })
  })

  it('names no one when several players each moved their own card', () => {
    const label = 'Returned to hand from graveyard'
    expect(attribute(bob, [bob, me], label, true)).toEqual({ heading: label, showOwnerBadges: true })
  })
})
