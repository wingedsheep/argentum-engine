import { renderToStaticMarkup } from 'react-dom/server'
import { expect, it } from 'vitest'
import { createMakePickMessage } from '@/types/messages'
import { DraftTableControls } from './DraftTableControls'

it('renders the server choices and the log with no pack visible', () => {
  const table = {
    revision: 4,
    entries: ['Bea drafted Regicide.'],
    faceUp: ['Ada • Deal Broker'],
    notes: ['Bea • Regicide • green'],
    prompt: 'Choose a color',
    actions: ['BLUE', 'BLACK', 'GREEN'],
  }
  const html = renderToStaticMarkup(<DraftTableControls table={table} hasPack={false} onChoose={() => {}} />)
  expect(html).toContain('Choose a color')
  expect(html).toContain('Bea drafted Regicide.')
  expect(html).toContain('Ada • Deal Broker')
  expect(html).toContain('Bea • Regicide • green')
  expect(html).toContain('Blue')
  expect(html).not.toContain('White')
})

it('preserves the zero action and revision while keeping normal picks unchanged', () => {
  expect(createMakePickMessage([], 0, 0)).toEqual({ type: 'makePick', cardNames: [], draftAction: 0, revision: 0 })
  expect(createMakePickMessage(['Owl'])).toEqual({ type: 'makePick', cardNames: ['Owl'] })
})
