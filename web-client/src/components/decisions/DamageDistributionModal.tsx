import { useState } from 'react'
import { useGameStore } from '@/store/gameStore.ts'
import type { EntityId } from '@/types'
import { useResponsive } from '@/hooks/useResponsive.ts'
import { getCardImageUrl } from '@/utils/cardImages.ts'
import { divisionKind } from '@/utils/divisionUnit.ts'
import { getPTColor } from '../game/board/shared'

interface TargetCardInfo {
  id: EntityId
  name: string
  imageUri: string | null | undefined
  power: number | null | undefined
  toughness: number | null | undefined
  basePower: number | null | undefined
  baseToughness: number | null | undefined
  damage: number | null | undefined
  /** Set when the target is a player ("any target" divisions) — shown as a name-and-life tile. */
  lifeTotal?: number
}

/**
 * Modal for distributing damage at cast time for DividedDamageEffect spells (e.g., Forked Lightning).
 * Shows selected target cards with +/- buttons to allocate damage amounts. The same modal divides
 * counters announced at activation (Ajani, Sleeper Agent's −3) when the state carries a `unit`; the
 * lethal-damage hints are then hidden. A divided prevention shield (Remedy) reads the same way.
 *
 * This is shown AFTER target selection, BEFORE the spell is cast.
 */
export function DamageDistributionModal() {
  const damageDistributionState = useGameStore((s) => s.damageDistributionState)
  const updateDamageDistribution = useGameStore((s) => s.updateDamageDistribution)
  const interactionEpoch = useGameStore((state) => state.interactionEpoch)
  const cancelDamageDistribution = useGameStore((s) => s.cancelDamageDistribution)
  const confirmDamageDistribution = useGameStore((s) => s.confirmDamageDistribution)
  const gameState = useGameStore((s) => s.gameState)
  const hoverCard = useGameStore((s) => s.hoverCard)
  const responsive = useResponsive()
  const [minimized, setMinimized] = useState(false)

  if (!damageDistributionState) return null

  // A counter division names its unit ("+1/+1 counter"), as does damage prevention; damage is the default.
  const unit = damageDistributionState.unit
  const kind = divisionKind(unit)
  const unitLabel = (n: number) => (kind === 'counters' ? `${unit}${n === 1 ? '' : 's'}` : (unit ?? 'damage'))
  const badgeColor = { damage: '#dc2626', counters: '#16a34a', prevention: '#2563eb' }[kind]

  if (minimized) {
    return (
      <button
        onClick={() => setMinimized(false)}
        style={{
          position: 'fixed',
          bottom: 70,
          left: '50%',
          transform: 'translateX(-50%)',
          zIndex: 1000,
          padding: '8px 20px',
          fontSize: 15,
          fontWeight: 600,
          backgroundColor: '#2563eb',
          color: 'white',
          border: 'none',
          borderRadius: 8,
          cursor: 'pointer',
          whiteSpace: 'nowrap',
          pointerEvents: 'auto',
        }}
      >
        {`Return to ${{ damage: 'Damage', counters: 'Counter', prevention: 'Prevention' }[kind]} Distribution`}
      </button>
    )
  }

  const { cardName, targetIds, totalDamage, minPerTarget, distribution } = damageDistributionState
  // An activated ability (Chandra, Flameshaper's −4; Huatli, Warrior Poet's −X) is activated, not cast.
  const confirmLabel = damageDistributionState.action.type === 'ActivateAbility' ? 'Activate' : 'Cast Spell'

  // Calculate remaining amount to distribute
  const totalAllocated = Object.values(distribution).reduce((sum, val) => sum + val, 0)
  const remaining = totalDamage - totalAllocated
  const canConfirm = remaining === 0

  // Get card info for each target
  const targetCards: TargetCardInfo[] = targetIds.map((targetId): TargetCardInfo => {
    const player = gameState?.players.find((p) => p.playerId === targetId)
    if (player) {
      return {
        id: targetId,
        name: player.name,
        imageUri: null,
        power: null,
        toughness: null,
        basePower: null,
        baseToughness: null,
        damage: null,
        lifeTotal: player.life,
      }
    }
    const card = gameState?.cards[targetId]
    return {
      id: targetId,
      name: card?.name ?? 'Unknown',
      imageUri: card?.imageUri,
      power: card?.power,
      toughness: card?.toughness,
      basePower: card?.basePower,
      baseToughness: card?.baseToughness,
      damage: card?.damage,
    }
  })

  const handleIncrease = (targetId: EntityId) => {
    if (remaining <= 0) return
    const current = distribution[targetId] ?? 0
    updateDamageDistribution(targetId, current + 1)
  }

  const handleDecrease = (targetId: EntityId) => {
    const current = distribution[targetId] ?? 0
    if (current <= minPerTarget) return
    updateDamageDistribution(targetId, current - 1)
  }

  const handleMouseEnter = (cardId: EntityId, e: React.MouseEvent) => {
    hoverCard(cardId, { x: e.clientX, y: e.clientY })
  }

  const handleMouseLeave = () => {
    hoverCard(null)
  }

  const cardWidth = responsive.isMobile ? 100 : 140
  const cardHeight = Math.round(cardWidth * 1.4)

  return (
    <div
      style={{
        position: 'fixed',
        top: 0,
        left: 0,
        right: 0,
        bottom: 0,
        backgroundColor: 'rgba(0, 0, 0, 0.92)',
        display: 'flex',
        flexDirection: 'column',
        alignItems: 'center',
        justifyContent: 'center',
        gap: responsive.isMobile ? 16 : 24,
        padding: responsive.containerPadding,
        pointerEvents: 'auto',
        zIndex: 1000,
      }}
    >
      {/* Header */}
      <div style={{ textAlign: 'center' }}>
        <h2
          style={{
            color: 'white',
            margin: 0,
            fontSize: responsive.isMobile ? 20 : 28,
            fontWeight: 600,
          }}
        >
          {cardName}
        </h2>
        <p
          style={{
            color: '#aaa',
            margin: '8px 0 0',
            fontSize: responsive.fontSize.normal,
          }}
        >
          {`${kind === 'counters' ? 'Distribute' : 'Divide'} ${totalDamage} ${unitLabel(totalDamage)} among ${targetIds.length} targets`}
        </p>
      </div>

      {/* Remaining indicator */}
      <div
        style={{
          backgroundColor: remaining === 0 ? '#1a3320' : '#3d2020',
          padding: responsive.isMobile ? '8px 16px' : '12px 24px',
          borderRadius: 8,
          border: remaining === 0 ? '2px solid #4ade80' : '2px solid #f87171',
        }}
      >
        <span
          style={{
            color: 'white',
            fontSize: responsive.fontSize.large,
            fontWeight: 600,
          }}
        >
          {remaining === 0 ? (
            `All ${kind} allocated`
          ) : (
            <>
              Remaining: <span style={{ color: '#f87171' }}>{remaining}</span> {unitLabel(remaining)}
            </>
          )}
        </span>
      </div>

      {/* Target cards */}
      <div
        style={{
          display: 'flex',
          gap: responsive.isMobile ? 16 : 24,
          flexWrap: 'wrap',
          justifyContent: 'center',
          padding: responsive.isMobile ? 8 : 16,
        }}
      >
        {targetCards.map((card) => {
          const allocated = distribution[card.id] ?? 0
          const cardImageUrl = getCardImageUrl(card.name, card.imageUri)
          const toughness = card.toughness ?? 0
          const existingDamage = card.damage ?? 0
          const remainingToughness = Math.max(0, toughness - existingDamage)
          const isLethal = kind === 'damage' && allocated >= remainingToughness && remainingToughness > 0

          return (
            <div
              key={card.id}
              style={{
                display: 'flex',
                flexDirection: 'column',
                alignItems: 'center',
                gap: 8,
              }}
            >
              {/* Card image */}
              <div
                onMouseEnter={(e) => { if (card.lifeTotal == null) handleMouseEnter(card.id, e) }}
                onMouseLeave={handleMouseLeave}
                style={{
                  width: cardWidth,
                  height: cardHeight,
                  borderRadius: responsive.isMobile ? 6 : 10,
                  overflow: 'hidden',
                  border: isLethal ? '3px solid #dc2626' : '2px solid #333',
                  boxShadow: isLethal
                    ? '0 0 16px rgba(220, 38, 38, 0.6), 0 4px 12px rgba(0, 0, 0, 0.6)'
                    : '0 4px 12px rgba(0, 0, 0, 0.6)',
                  position: 'relative',
                }}
              >
                {card.lifeTotal != null ? (
                  <div
                    style={{
                      width: '100%',
                      height: '100%',
                      backgroundColor: '#1a1a2e',
                      display: 'flex',
                      flexDirection: 'column',
                      alignItems: 'center',
                      justifyContent: 'center',
                      gap: 8,
                    }}
                  >
                    <span style={{ color: '#888', fontSize: 32 }}>&#9823;</span>
                    <span style={{ color: 'white', fontSize: responsive.fontSize.normal, fontWeight: 500 }}>
                      {card.name}
                    </span>
                    <span style={{ color: '#888', fontSize: responsive.fontSize.small }}>
                      Life: {card.lifeTotal}
                    </span>
                  </div>
                ) : (
                  <img
                    src={cardImageUrl}
                    alt={card.name}
                    style={{ width: '100%', height: '100%', objectFit: 'cover' }}
                    onError={(e) => {
                      e.currentTarget.style.display = 'none'
                    }}
                  />
                )}

                {/* Damage badge */}
                {allocated > 0 && (
                  <div
                    style={{
                      position: 'absolute',
                      top: 8,
                      right: 8,
                      backgroundColor: badgeColor,
                      color: 'white',
                      width: 36,
                      height: 36,
                      borderRadius: '50%',
                      display: 'flex',
                      alignItems: 'center',
                      justifyContent: 'center',
                      fontWeight: 'bold',
                      fontSize: responsive.isMobile ? 16 : 18,
                      boxShadow: '0 2px 8px rgba(0, 0, 0, 0.5)',
                    }}
                  >
                    {allocated}
                  </div>
                )}

                {/* Lethal indicator */}
                {isLethal && (
                  <div
                    style={{
                      position: 'absolute',
                      top: 8,
                      left: 8,
                      backgroundColor: '#000',
                      color: '#dc2626',
                      padding: '2px 6px',
                      borderRadius: 4,
                      fontSize: responsive.isMobile ? 10 : 12,
                      fontWeight: 'bold',
                      textTransform: 'uppercase',
                      letterSpacing: '0.5px',
                    }}
                  >
                    Lethal
                  </div>
                )}

                {/* P/T overlay */}
                {card.power != null && card.toughness != null && (
                  <div
                    style={{
                      position: 'absolute',
                      bottom: 4,
                      right: 4,
                      padding: '2px 6px',
                      borderRadius: 4,
                      backgroundColor: 'rgba(0, 0, 0, 0.85)',
                      border: '1px solid rgba(255, 255, 255, 0.3)',
                    }}
                  >
                    <span style={{
                      color: getPTColor(card.power, card.toughness, card.basePower ?? null, card.baseToughness ?? null),
                      fontWeight: 700,
                      fontSize: responsive.isMobile ? 11 : 13,
                    }}>
                      {card.power}/
                    </span>
                    <span style={{
                      color: existingDamage > 0
                        ? '#ff4444'
                        : getPTColor(card.power, card.toughness, card.basePower ?? null, card.baseToughness ?? null),
                      fontWeight: 700,
                      fontSize: responsive.isMobile ? 11 : 13,
                    }}>
                      {existingDamage > 0 ? card.toughness - existingDamage : card.toughness}
                    </span>
                  </div>
                )}
              </div>

              {/* Card name and stats */}
              <div style={{ textAlign: 'center' }}>
                <span
                  style={{
                    color: 'white',
                    fontSize: responsive.fontSize.normal,
                    fontWeight: 500,
                    display: 'block',
                    maxWidth: cardWidth,
                    overflow: 'hidden',
                    textOverflow: 'ellipsis',
                    whiteSpace: 'nowrap',
                  }}
                >
                  {card.name}
                </span>
                {/* Damage vs Toughness indicator */}
                {kind === 'damage' && toughness > 0 && (
                  <span
                    style={{
                      color: isLethal ? '#f87171' : '#888',
                      fontSize: responsive.fontSize.small,
                      display: 'block',
                      marginTop: 2,
                    }}
                  >
                    {allocated} damage / {remainingToughness} toughness
                  </span>
                )}
              </div>

              {/* +/- controls */}
              <div
                style={{
                  display: 'flex',
                  alignItems: 'center',
                  gap: 8,
                }}
              >
                <button
                  onClick={() => handleDecrease(card.id)}
                  disabled={allocated <= minPerTarget}
                  style={{
                    width: 36,
                    height: 36,
                    borderRadius: 8,
                    border: 'none',
                    backgroundColor: allocated <= minPerTarget ? '#333' : '#dc2626',
                    color: allocated <= minPerTarget ? '#666' : 'white',
                    fontSize: 20,
                    fontWeight: 'bold',
                    cursor: allocated <= minPerTarget ? 'not-allowed' : 'pointer',
                    display: 'flex',
                    alignItems: 'center',
                    justifyContent: 'center',
                  }}
                >
                  -
                </button>

                <span
                  style={{
                    color: 'white',
                    fontSize: responsive.fontSize.large,
                    fontWeight: 600,
                    minWidth: 40,
                    textAlign: 'center',
                  }}
                >
                  {allocated}
                </span>

                <button
                  onClick={() => handleIncrease(card.id)}
                  disabled={remaining <= 0}
                  style={{
                    width: 36,
                    height: 36,
                    borderRadius: 8,
                    border: 'none',
                    backgroundColor: remaining <= 0 ? '#333' : '#16a34a',
                    color: remaining <= 0 ? '#666' : 'white',
                    fontSize: 20,
                    fontWeight: 'bold',
                    cursor: remaining <= 0 ? 'not-allowed' : 'pointer',
                    display: 'flex',
                    alignItems: 'center',
                    justifyContent: 'center',
                  }}
                >
                  +
                </button>
              </div>
            </div>
          )
        })}
      </div>

      {/* Action buttons */}
      <div style={{ display: 'flex', gap: 16, marginTop: responsive.isMobile ? 8 : 16 }}>
        <button
          onClick={() => cancelDamageDistribution(interactionEpoch)}
          style={{
            padding: responsive.isMobile ? '12px 24px' : '16px 32px',
            fontSize: responsive.fontSize.normal,
            backgroundColor: '#4b5563',
            color: 'white',
            border: 'none',
            borderRadius: 8,
            cursor: 'pointer',
            fontWeight: 500,
          }}
        >
          Cancel
        </button>
        <button
          onClick={() => setMinimized(true)}
          style={{
            padding: responsive.isMobile ? '12px 24px' : '16px 32px',
            fontSize: responsive.fontSize.normal,
            backgroundColor: 'var(--chrome-bg)',
            color: 'var(--chrome-text)',
            border: '1px solid var(--chrome-border)',
            borderRadius: 8,
            cursor: 'pointer',
            fontWeight: 600,
          }}
        >
          View Battlefield
        </button>
        <button
          onClick={() => confirmDamageDistribution(interactionEpoch)}
          disabled={!canConfirm}
          style={{
            padding: responsive.isMobile ? '12px 32px' : '16px 48px',
            fontSize: responsive.fontSize.large,
            backgroundColor: canConfirm ? '#16a34a' : '#333',
            color: canConfirm ? 'white' : '#666',
            border: 'none',
            borderRadius: 8,
            cursor: canConfirm ? 'pointer' : 'not-allowed',
            fontWeight: 600,
            transition: 'all 0.15s',
          }}
        >
          {confirmLabel}
        </button>
      </div>
    </div>
  )
}
