import { renderToStaticMarkup } from 'react-dom/server'
import { expect, it } from 'vitest'
import type { DraftSelections, SealedCardInfo } from '@/types'
import { createKeepHandMessage, createMulliganMessage } from '@/types/messages'
import { useDraftSelections } from './DraftSelections'

const card = (name: string, fields: Partial<SealedCardInfo> = {}): SealedCardInfo => ({
  name, typeLine: 'Conspiracy', rarity: 'COMMON', manaCost: null, imageUri: null, ...fields,
})

function choices(pool: SealedCardInfo[], deck: Record<string, number>, initial: DraftSelections) {
  let result: ReturnType<typeof useDraftSelections> | undefined
  function Editor() {
    result = useDraftSelections(pool, deck, initial)
    return result.control
  }
  const html = renderToStaticMarkup(<Editor />)
  if (!result) throw new Error('Editor did not render')
  return { ...result, html }
}

it('restores private choices per copy and applies only selected deck reductions', () => {
  const agenda = card('Immediate Action', { conspiracy: { hiddenNames: 1 } })
  const smaller = card('Advantageous Proclamation', { conspiracy: { deckReduction: 5 } })
  const conspiracies = [
    { card: agenda.name, names: ['First'] },
    { card: agenda.name, names: ['Second'] },
    { card: smaller.name, names: [] },
  ]
  const restored = choices([agenda, agenda, smaller, smaller], {}, { conspiracies })
  expect(restored.reduction).toBe(5)
  expect(restored.selections?.conspiracies).toEqual(conspiracies)
  expect(restored.html).toContain('value="Second"')
})

it('checks the number of available pregame exiles again after sideboarding', () => {
  const chimera = card('Volatile Chimera', {
    draftAbility: 'VOLATILE_CHIMERA', typeLine: 'Creature — Elemental', pregameExile: ['VOLATILE_CHIMERA'],
  })
  const bear = card('Grizzly Bears', { typeLine: 'Creature — Bear', pregameExile: ['VOLATILE_CHIMERA'] })
  const pool = [chimera, bear, bear, bear]
  const exiled = { VOLATILE_CHIMERA: Array<string>(3).fill(bear.name) }
  const first = choices(pool, { [chimera.name]: 1 }, { exiled })
  expect(first.selections?.exiled).toEqual(exiled)
  expect(first.error).toBeUndefined()
  const second = choices(pool, { [chimera.name]: 1, [bear.name]: 1 }, { exiled })
  expect(second.error).toMatch(/at least three/)
})

it('spells an agenda name the way the deck does, whatever case it was typed in', () => {
  const agenda = card('Immediate Action', { conspiracy: { hiddenNames: 1 } })
  const typed = choices([agenda], { 'Grizzly Bears': 2 }, { conspiracies: [{ card: agenda.name, names: [' grizzly bears'] }] })
  expect(typed.selections?.conspiracies?.[0]?.names).toEqual(['Grizzly Bears'])
})

it('offers the numbers the card lists', () => {
  const ploy = card('Emissary\'s Ploy', { conspiracy: { numberChoices: [1, 2, 3] } })
  const chosen = choices([ploy], {}, { conspiracies: [{ card: ploy.name, names: [], number: 2 }] })
  expect(chosen.selections?.conspiracies).toEqual([{ card: ploy.name, names: [], number: 2 }])
  expect(chosen.html).toContain('<option selected="">2</option>')
})

it('specifies the chosen Backup Plan hand only for the relevant actions', () => {
  expect(createKeepHandMessage()).toEqual({ type: 'keepHand' })
  expect(createKeepHandMessage(2)).toEqual({ type: 'keepHand', handIndex: 2 })
  expect(createMulliganMessage(true, 1)).toEqual({ type: 'exileAndRedraw', handIndex: 1 })
  expect(createMulliganMessage()).toEqual({ type: 'mulligan' })
})
