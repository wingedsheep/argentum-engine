import { useEffect, useRef } from 'react'
import { useGameStore } from '@/store/gameStore.ts'
import { selectGameState } from '@/store/selectors.ts'
import { totalAllocated } from '@/store/slices/ui/distributionSlice.ts'
import { ZoneType, type EntityId } from '@/types'
import { getCardImageUrl } from '@/utils/cardImages.ts'
import { handleImageError, useResponsiveContext } from './shared'

const VIOLET = '#a89aef'

/**
 * The counter-removal choices that aren't on the battlefield: suspended cards in exile for "remove a
 * time counter from a permanent you control or suspended card you own" (Rift Elemental).
 *
 * Permanents carry their own +/- strip on the card (`GameCard`). An exiled card is only ever the top
 * of a pile, so its steppers live here, in the counter panel, where the board stays visible.
 */
export function ExiledCounterRows() {
  const dist = useGameStore((state) => state.counterDistributionState)
  const cards = useGameStore((state) => selectGameState(state)?.cards)
  const increment = useGameStore((state) => state.incrementCounterRemoval)
  const decrement = useGameStore((state) => state.decrementCounterRemoval)
  const hoverCard = useGameStore((state) => state.hoverCard)
  const responsive = useResponsiveContext()
  // Rows that unmount under the cursor get no mouseleave: clear the preview, but only our own.
  const previewed = useRef<EntityId | null>(null)
  useEffect(() => () => {
    const store = useGameStore.getState()
    if (previewed.current && store.hoveredCardId === previewed.current) store.hoverCard(null)
  }, [])

  const exiled = dist?.creatures.filter((c) => cards?.[c.entityId]?.zone?.zoneType === ZoneType.EXILE) ?? []
  if (!dist || exiled.length === 0) return null

  const full = dist.requiredTotal != null && totalAllocated(dist.distribution) >= dist.requiredTotal
  const thumbWidth = responsive.isMobile ? 26 : 32
  const buttonSize = responsive.isMobile ? 26 : 24

  return (
    <div
      data-testid="exiled-counter-rows"
      style={{
        display: 'flex',
        flexDirection: 'column',
        gap: 6,
        maxHeight: '40vh',
        overflowY: 'auto',
        // Room for the picked thumbnail's ring, which the scroll container would clip.
        padding: 2,
        margin: '-2px -2px 8px',
      }}
    >
      <span style={{ color: VIOLET, fontSize: 10, fontWeight: 700, letterSpacing: '0.05em', textTransform: 'uppercase' }}>
        In exile
      </span>
      {exiled.flatMap((card) =>
        Object.entries(card.availableCountersByType ?? {}).map(([type, available]) => {
          const taken = dist.distribution[card.entityId]?.[type] ?? 0
          const left = available - taken
          const canAdd = left > 0 && !full
          return (
            <div
              key={`${card.entityId}:${type}`}
              style={{ display: 'flex', alignItems: 'center', gap: 8 }}
            >
              <img
                src={getCardImageUrl(card.name, card.imageUri, 'small')}
                alt=""
                onError={(e) => handleImageError(e, card.name, 'small')}
                // Only the thumbnail previews, anchored at its left edge: the preview opens to the
                // left of the panel there, instead of over the steppers.
                onMouseEnter={(e) => {
                  const box = e.currentTarget.getBoundingClientRect()
                  previewed.current = card.entityId
                  hoverCard(card.entityId, { x: box.left, y: box.top })
                }}
                onMouseLeave={() => {
                  previewed.current = null
                  hoverCard(null)
                }}
                style={{
                  width: thumbWidth,
                  height: Math.round(thumbWidth * 1.4),
                  objectFit: 'cover',
                  borderRadius: 3,
                  flexShrink: 0,
                  boxShadow: taken > 0 ? '0 0 0 2px #eab308' : '0 0 0 1px #6a5fc9',
                }}
              />
              <div style={{ flex: 1, minWidth: 0 }}>
                <div
                  style={{
                    color: '#e5e7eb',
                    fontSize: 12,
                    fontWeight: 600,
                    overflow: 'hidden',
                    textOverflow: 'ellipsis',
                    whiteSpace: 'nowrap',
                  }}
                >
                  {card.name}
                </div>
                <div style={{ color: taken > 0 ? '#fbbf24' : VIOLET, fontSize: 11 }}>
                  {left} {type} {left === 1 ? 'counter' : 'counters'}{taken > 0 ? ' left' : ''}
                </div>
              </div>
              <StepButton
                label={`Keep a ${type} counter on ${card.name}`}
                symbol="−"
                size={buttonSize}
                color="#dc2626"
                enabled={taken > 0}
                onClick={() => decrement(card.entityId, type)}
              />
              <StepButton
                label={`Remove a ${type} counter from ${card.name}`}
                symbol="+"
                size={buttonSize}
                color="#16a34a"
                enabled={canAdd}
                onClick={() => increment(card.entityId, type)}
              />
            </div>
          )
        }),
      )}
    </div>
  )
}

function StepButton({
  label,
  symbol,
  size,
  color,
  enabled,
  onClick,
}: {
  label: string
  symbol: string
  size: number
  color: string
  enabled: boolean
  onClick: () => void
}) {
  return (
    <button
      aria-label={label}
      disabled={!enabled}
      onClick={onClick}
      style={{
        width: size,
        height: size,
        flexShrink: 0,
        padding: 0,
        border: 'none',
        borderRadius: 4,
        backgroundColor: enabled ? color : '#333',
        color: enabled ? 'white' : '#666',
        fontSize: 16,
        fontWeight: 'bold',
        lineHeight: 1,
        cursor: enabled ? 'pointer' : 'not-allowed',
      }}
    >
      {symbol}
    </button>
  )
}
