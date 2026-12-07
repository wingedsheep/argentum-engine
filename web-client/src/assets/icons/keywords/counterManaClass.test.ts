import { readFileSync } from 'node:fs'
import { createRequire } from 'node:module'
import { describe, expect, it } from 'vitest'
import { counterManaClass } from './index'

// Every counter badge renders `<i className="ms ms-${counterManaClass[type]}">`. A suffix that
// mana-font doesn't define renders nothing at all — the stun badge showed a bare number for a
// long time because it pointed at a non-existent `ms-counter-bolt`. Check each one is real.
const manaCss = readFileSync(createRequire(import.meta.url).resolve('mana-font/css/mana.css'), 'utf8')
const definedClasses = new Set([...manaCss.matchAll(/\.ms-([a-z0-9-]+)/g)].map((m) => m[1]))

describe('counterManaClass', () => {
  it.each(Object.entries(counterManaClass))('%s maps to a mana-font class (%s)', (_type, cls) => {
    expect(definedClasses.has(cls)).toBe(true)
  })
})
