import { Fragment } from 'react'
import { ManaSymbol } from './ManaSymbols'

/** Why X can't go higher, or which lands count toward it: "Only {B} mana can pay for X". */
export function XManaNote({ colors, style }: { colors: readonly string[] | undefined; style?: React.CSSProperties }) {
  if (!colors || colors.length === 0) return null
  return (
    <div style={{ color: '#ccc', fontSize: 14, textAlign: 'center', ...style }}>
      Only{' '}
      {colors.map((color, i) => (
        <Fragment key={color}>
          {i > 0 && ' or '}
          <ManaSymbol symbol={color} size={16} />
        </Fragment>
      ))}{' '}
      mana can pay for X
    </div>
  )
}
