import { expect, it } from 'vitest'
import { actionMenuLayout } from './actionMenuLayout'

it.each([[568, 320], [667, 375], [844, 390], [915, 412], [932, 430]])(
  'keeps single actions beside the preview at %i × %i even without View card',
  (width, height) => {
    for (const rows of [1, 2, 3, 8]) expect(actionMenuLayout(width, height, rows)).toBe('beside')
  },
)

it('returns to a stacked preview on rotation and keeps long phone lists compact', () => {
  expect(actionMenuLayout(390, 844, 2)).toBe('above')
  expect(actionMenuLayout(390, 844, 4)).toBe('compact')
  expect(actionMenuLayout(768, 1024, 2)).toBe('above')
  expect(actionMenuLayout(1440, 900, 4)).toBe('beside')
})
