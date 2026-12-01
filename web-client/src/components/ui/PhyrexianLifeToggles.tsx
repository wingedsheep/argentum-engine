import type { CSSProperties } from 'react'
import { ManaSymbol } from './ManaSymbols'

/**
 * One Mana | 2 Life choice per Phyrexian pip (CR 107.4f) of a cost, plus the life readout. Shared by
 * the cast-time mana picker and the mana-payment decision banner (Norn's Annex's {W/P} attack tax),
 * so both ask the question the same way. Display only: which pips may go to life, and the payment
 * itself, are the server's call.
 */
export function PhyrexianLifeToggles({
  symbols,
  lifePipIndices,
  life,
  onToggle,
  fontSize,
  pipSize = 20,
}: {
  /** The cost's symbols without braces (`['3', 'W/P']`); only the Phyrexian ones get a row. */
  symbols: readonly string[]
  lifePipIndices: readonly number[]
  life: number
  onToggle: (pipIndex: number) => void
  fontSize: number
  pipSize?: number
}) {
  const segment = (active: boolean, enabled: boolean, accent: string): CSSProperties => ({
    padding: '4px 10px',
    border: 'none',
    background: active ? accent : 'transparent',
    color: active ? '#fff' : enabled ? '#bbb' : '#555',
    fontWeight: active ? 700 : 500,
    fontSize,
    cursor: enabled && !active ? 'pointer' : 'default',
    display: 'flex',
    alignItems: 'center',
    gap: 4,
  })
  return (
    <>
      {symbols.map((symbol, pipIndex) => {
        if (!symbol.endsWith('/P')) return null
        const paidWithLife = lifePipIndices.includes(pipIndex)
        const canPayLife = paidWithLife || (lifePipIndices.length + 1) * 2 <= life
        const toggle = () => onToggle(pipIndex)
        return (
          <div key={pipIndex} style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
            <ManaSymbol symbol={symbol} size={pipSize} />
            <div
              role="radiogroup"
              aria-label={`Pay {${symbol}} with`}
              style={{ display: 'flex', borderRadius: 6, border: '1px solid #555', overflow: 'hidden' }}
            >
              <button
                type="button"
                role="radio"
                aria-checked={!paidWithLife}
                onClick={paidWithLife ? toggle : undefined}
                style={segment(!paidWithLife, true, 'rgba(37, 99, 235, 0.85)')}
              >
                <ManaSymbol symbol={symbol.slice(0, -2)} size={14} /> Mana
              </button>
              <button
                type="button"
                role="radio"
                aria-checked={paidWithLife}
                disabled={!canPayLife}
                title={canPayLife ? undefined : 'Not enough life'}
                onClick={paidWithLife ? undefined : toggle}
                style={segment(paidWithLife, canPayLife, 'rgba(185, 28, 28, 0.9)')}
              >
                ♥ 2 Life
              </button>
            </div>
          </div>
        )
      })}
      {lifePipIndices.length > 0 && (
        <span style={{ color: '#fca5a5', fontSize }}>
          Life {life} → {life - lifePipIndices.length * 2}
        </span>
      )}
    </>
  )
}
