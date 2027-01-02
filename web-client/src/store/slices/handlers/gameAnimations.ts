/**
 * What an update's events put on screen besides the new state itself: dice, coins, drawn cards,
 * floating numbers, cards on their way out of play. Players, spectators and replays all go through
 * here, so whoever watches a game sees what the players saw.
 */
import type { CardFlippedOntoBattlefieldEvent, ClientEvent, ClientGameState, EntityId, TurnChangedEvent } from '@/types'
import { ZoneType } from '@/types'
import { prefersReducedMotion } from '@/components/game/board/battlefieldLayout'
import { FIGHT_IMPACT_MS, captureFights } from '@/components/animations/zoneMoves/fights'
import { STRIKE_IMPACT_MS, captureStrikes, combatHits } from '@/components/animations/zoneMoves/strikes'
import { SURGE_MS, breaches, captureSurges } from '@/components/animations/zoneMoves/trample'
import { captureWounds, poisoned } from '@/components/animations/zoneMoves/deathtouch'
import { captureFlips } from '@/components/animations/zoneMoves/flips'
import { changedCounters } from '@/components/animations/zoneMoves/counterPops'
import type { TurnChange } from '@/components/animations/zoneMoves/turnBanner'
import { SECRET_OUT_MS, tableRevealOf, type TableReveal } from '@/components/votes/tableReveal'
import { captureCrowns } from '@/components/animations/zoneMoves/crowns'
import { libraryMoves } from '@/components/animations/zoneMoves/libraryMoves'
import { captureArrivals } from '@/components/animations/zoneMoves/arrivals'
import { changedSides } from '@/components/animations/zoneMoves/handovers'
import { capturePowerUps } from '@/components/animations/zoneMoves/powerUps'
import { sideColor } from '@/styles/seatColors'
import { battlefieldChanged, entrances, planZoneMoves } from '@/components/animations/zoneMoves/planZoneMoves'
import { captureBoard, captureLeavingCards, playBoardChanges } from '@/components/animations/zoneMoves/playZoneMoves'
import type {
  CoinFlip, DamageAnimation, DiceRoll, DrawAnimation, FlipShow, GameStore, RevealAnimation, TargetReselectedAnimation,
} from '../types'
import { coinFlipFrom } from './coinFlip'
import { diceRollFrom } from './diceRoll'

/** Who the animations are for. */
export interface Viewer {
  /** The seat at the bottom of the screen; what it does comes from that side. */
  readonly seat: EntityId | null
  /** Someone outside the game: that seat is not theirs, so nothing may call it "you". */
  readonly watching: boolean
}

interface GameAnimations {
  readonly draws: readonly DrawAnimation[]
  readonly damage: readonly DamageAnimation[]
  readonly reveals: readonly RevealAnimation[]
  readonly targetsReselected: readonly TargetReselectedAnimation[]
  readonly coinFlip: CoinFlip | null
  readonly diceRoll: DiceRoll | null
  readonly flipShow: FlipShow | null
  readonly tableReveal: TableReveal | null
}

/** [previous] and [next] are the states around [events]; [inFlight] is the viewer's own dexterity flip, still in the air. */
export function animationsFrom(
  events: readonly ClientEvent[],
  previous: ClientGameState | null,
  next: ClientGameState,
  viewer: Viewer,
  inFlight: FlipShow | null,
): GameAnimations {
  const newDrawAnimations: DrawAnimation[] = []
  const newDamageAnimations: DamageAnimation[] = []
  const newRevealAnimations: RevealAnimation[] = []
  const newTargetReselectedAnimations: TargetReselectedAnimation[] = []
  const onBattlefield = new Set<EntityId>(
    next.zones.filter((z) => z.zoneId.zoneType === ZoneType.BATTLEFIELD).flatMap((z) => z.cardIds)
  )

  // Process card draw events for animations
  const cardDrawnEvents = events.filter((e) => e.type === 'cardDrawn') as {
    type: 'cardDrawn'
    playerId: EntityId
    cardId: EntityId | null
    cardName: string | null
  }[]

  cardDrawnEvents.forEach((event, index) => {
    const isOpponent = event.playerId !== viewer.seat
    const card = event.cardId ? next.cards[event.cardId] : undefined
    newDrawAnimations.push({
      id: `draw-${event.cardId ?? event.playerId}-${Date.now()}-${index}`,
      cardId: event.cardId,
      cardName: event.cardName,
      imageUri: card?.imageUri ?? null,
      playerId: event.playerId,
      isOpponent,
      startTime: Date.now() + index * 100,
    })
  })

  // Process life changed events for animations
  const lifeChangedEvents = events.filter(
    (e) => e.type === 'lifeChanged' && (e as { change: number }).change !== 0
  ) as {
    type: 'lifeChanged'
    playerId: EntityId
    change: number
  }[]

  const playerLifeChanges = new Map<EntityId, { damage: number; lifeGain: number }>()
  lifeChangedEvents.forEach((event) => {
    const current = playerLifeChanges.get(event.playerId) ?? { damage: 0, lifeGain: 0 }
    if (event.change < 0) {
      current.damage += Math.abs(event.change)
    } else {
      current.lifeGain += event.change
    }
    playerLifeChanges.set(event.playerId, current)
  })

  // A life total that moves before the secret is out would give it away.
  const tableReveal = tableRevealOf(events)
  const secretOut = tableReveal?.kind === 'secret' && !prefersReducedMotion() ? SECRET_OUT_MS : 0

  // A blow's numbers come up as it lands.
  const blow = events.some((e) => e.type === 'creaturesFought') ? FIGHT_IMPACT_MS : combatHits(events).size > 0 ? STRIKE_IMPACT_MS : 0
  const impact = Math.max(secretOut, blow > 0 && !prefersReducedMotion() ? blow : 0)

  // Trample damage arrives by way of the blocker, and its number with it.
  const trampled = new Map<EntityId, number>()
  for (const { targetId, amount } of breaches(events, previous)) trampled.set(targetId, (trampled.get(targetId) ?? 0) + amount)
  const landing = (targetId: EntityId, amount: number) => {
    const through = trampled.get(targetId)
    if (!through) return { afterMs: impact }
    return { afterMs: impact + (prefersReducedMotion() ? 0 : SURGE_MS), trampled: Math.min(through, amount) }
  }

  let animIndex = 0
  playerLifeChanges.forEach((changes, targetPlayerId) => {
    if (changes.damage > 0) {
      newDamageAnimations.push({
        id: `life-${targetPlayerId}-${Date.now()}-damage`,
        targetId: targetPlayerId,
        targetIsPlayer: true,
        amount: changes.damage,
        isLifeGain: false,
        startTime: Date.now() + animIndex * 50,
        ...landing(targetPlayerId, changes.damage),
      })
      animIndex++
    }
    if (changes.lifeGain > 0) {
      newDamageAnimations.push({
        id: `life-${targetPlayerId}-${Date.now()}-gain`,
        targetId: targetPlayerId,
        targetIsPlayer: true,
        amount: changes.lifeGain,
        isLifeGain: true,
        startTime: Date.now() + animIndex * 50,
        afterMs: impact,
      })
      animIndex++
    }
  })

  // Damage dealt to a permanent — creature, planeswalker, battle. The player half of `damageDealt`
  // is deliberately skipped: `lifeChanged` above already covers it, and it covers it more
  // truthfully, since damage can be prevented or redirected on its way to becoming life loss.
  // Without this a blocked creature's only feedback is its toughness quietly recolouring, so a
  // trade in a crowded combat is easy to miss entirely.
  const permanentDamageEvents = events.filter(
    (e) => e.type === 'damageDealt' &&
      !(e as { targetIsPlayer: boolean }).targetIsPlayer &&
      (e as { amount: number }).amount > 0
  ) as {
    type: 'damageDealt'
    targetId: EntityId
    amount: number
  }[]

  // One permanent can be dealt damage several times in a single update — an attacker blocked by
  // two creatures takes one event per blocker. Sum them into a single number: "-5" reads as the
  // trade it is, where three floaters stacked on one card just read as noise.
  const permanentDamage = new Map<EntityId, number>()
  permanentDamageEvents.forEach((event) => {
    permanentDamage.set(event.targetId, (permanentDamage.get(event.targetId) ?? 0) + event.amount)
  })

  permanentDamage.forEach((amount, targetId) => {
    // Only permanents that survived the damage get a number, and it's not a compromise for the
    // sake of anchoring it: a creature that died already announced itself by leaving the board,
    // which is a far louder signal than any floater. The number is for the case with no other
    // feedback — damage marked on something that's still standing. Skipping the dead ones also
    // means no floater can outlive the card it belongs to and end up labelling a stranger.
    if (!onBattlefield.has(targetId)) return
    newDamageAnimations.push({
      id: `damage-${targetId}-${Date.now()}`,
      targetId,
      targetIsPlayer: false,
      amount,
      isLifeGain: false,
      // Combat damage is dealt simultaneously (CR 510.2), so these don't stagger the way the
      // per-player life floaters do — the whole exchange lands on one beat.
      startTime: Date.now(),
      ...landing(targetId, amount),
    })
  })

  // Process morph face-up events for reveal animations
  const turnedFaceUpEvents = events.filter((e) => e.type === 'turnedFaceUp') as {
    type: 'turnedFaceUp'
    cardId: EntityId
    cardName: string
    controllerId: EntityId
  }[]

  turnedFaceUpEvents.forEach((event, index) => {
    const isOpponent = event.controllerId !== viewer.seat
    const card = next.cards[event.cardId]
    newRevealAnimations.push({
      id: `reveal-${event.cardId}-${Date.now()}-${index}`,
      cardName: event.cardName,
      imageUri: card?.imageUri ?? null,
      isOpponent,
      startTime: Date.now() + index * 200,
    })
  })

  const coinFlip = coinFlipFrom(events, viewer)
  const diceRoll = diceRollFrom(events, viewer)

  // A dexterity flip (Chaos Orb): join the thrower's own in-flight show, or start the replay on
  // every other client. The event carries the table as it lay, since the board it changed is gone.
  const flipEvent = events.find((e) => e.type === 'cardFlippedOntoBattlefield') as
    | CardFlippedOntoBattlefieldEvent
    | undefined
  let newFlipShow: FlipShow | null = null
  if (flipEvent) {
    const result = {
      landing: flipEvent.landing,
      turnedOver: flipEvent.turnedOver,
      touched: flipEvent.touched,
      affected: flipEvent.affected,
    }
    newFlipShow =
      inFlight && inFlight.isYours && inFlight.result === null && inFlight.flipperId === flipEvent.playerId
        ? { ...inFlight, table: flipEvent.table, result }
        : {
            id: `flip-${flipEvent.playerId}-${Date.now()}`,
            table: flipEvent.table,
            sourceName: flipEvent.sourceName,
            sourceImageUri: flipEvent.sourceImageUri,
            flipperId: flipEvent.playerId,
            isYours: flipEvent.playerId === viewer.seat,
            watching: viewer.watching,
            aim: null,
            result,
            startedAt: Date.now(),
          }
  }

  // Process target reselection events for animations
  const targetReselectedEvents = events.filter((e) => e.type === 'targetReselected') as {
    type: 'targetReselected'
    spellOrAbilityName: string
    oldTargetName: string
    newTargetName: string
    sourceName: string
  }[]

  targetReselectedEvents.forEach((event, index) => {
    newTargetReselectedAnimations.push({
      id: `reselect-${Date.now()}-${index}`,
      spellOrAbilityName: event.spellOrAbilityName,
      oldTargetName: event.oldTargetName,
      newTargetName: event.newTargetName,
      sourceName: event.sourceName,
      startTime: Date.now() + index * 200,
    })
  })

  return {
    draws: newDrawAnimations,
    damage: newDamageAnimations,
    reveals: newRevealAnimations,
    targetsReselected: newTargetReselectedAnimations,
    coinFlip,
    diceRoll,
    flipShow: newFlipShow,
    tableReveal,
  }
}

/**
 * The store fields that start [animations]. They are committed together with the state, in one
 * write: each separate write re-runs every subscriber's selector across the whole board.
 *
 * Without [decorative], only what has to be read is kept, such as where a Chaos Orb landed.
 */
export function queueAnimations(
  state: GameStore,
  animations: GameAnimations,
  decorative: boolean,
): Partial<GameStore> {
  const { draws, damage, reveals, targetsReselected, coinFlip, diceRoll, flipShow, tableReveal } = animations
  return {
    ...(decorative && draws.length > 0 ? { drawAnimations: [...state.drawAnimations, ...draws] } : {}),
    ...(decorative && damage.length > 0 ? { damageAnimations: [...state.damageAnimations, ...damage] } : {}),
    ...(decorative && reveals.length > 0 ? { revealAnimations: [...state.revealAnimations, ...reveals] } : {}),
    ...(decorative && coinFlip ? { coinFlips: [...state.coinFlips, coinFlip] } : {}),
    ...(decorative && diceRoll ? { diceRolls: [...state.diceRolls, diceRoll] } : {}),
    ...(flipShow ? { flipShow } : {}),
    ...(tableReveal && (decorative || tableReveal.kind === 'secret') ? { tableReveal } : {}),
    ...(targetsReselected.length > 0
      ? { targetReselectedAnimations: [...state.targetReselectedAnimations, ...targetsReselected] }
      : {}),
  }
}

/** The turn that begins with [events], as this viewer would call it. */
function turnChange(events: readonly ClientEvent[], state: ClientGameState, viewer: EntityId | null): TurnChange | null {
  const began = events.filter((e): e is TurnChangedEvent => e.type === 'turnChanged').at(-1)
  if (!began) return null
  const owner = state.players.find((p) => p.playerId === began.activePlayerId)
  if (!owner) return null
  const extra = began.extraTurn === true
  const whose = owner.playerId === viewer && began.isYourTurn !== null ? 'Your' : `${owner.name}’s`
  return { text: `${whose} ${extra ? 'extra turn' : 'turn'}`, color: sideColor(state.players, owner.playerId, viewer).bright, extra }
}

/** Fetch the other side of a card as it enters, so that it is there when the card turns over. */
function preloadBackFaces(previous: ClientGameState | null, next: ClientGameState) {
  for (const zone of next.zones) {
    if (zone.zoneId.zoneType !== ZoneType.BATTLEFIELD) continue
    for (const id of zone.cardIds) {
      const url = next.cards[id]?.backFaceImageUri
      if (url && previous?.cards[id]?.backFaceImageUri !== url) new Image().src = url
    }
  }
}

/**
 * Copies the cards that are about to leave the board or the stack while they are still drawn. Call
 * it before the new state is committed, and the function it returns right after.
 */
export function prepareCardMoves(
  events: readonly ClientEvent[],
  previous: ClientGameState | null,
  next: ClientGameState,
  { seat: viewer, watching }: Viewer,
): () => void {
  preloadBackFaces(previous, next)
  const handovers = events.length === 0 ? [] : changedSides(previous, next).map((cardId) => ({
    cardId, color: sideColor(next.players, next.cards[cardId]!.controllerId, viewer).bright,
  }))
  const entering = entrances(previous, next, watching ? null : viewer)
  const powerUps = capturePowerUps(events, previous, next)
  // What a station gains is told by its own label.
  const stationed = new Set(powerUps.awakenings.filter((a) => a.use === 'STATION').map((a) => a.cardId))
  const found = breaches(events, previous)
  const changes = {
    powerUps,
    leaving: captureLeavingCards(planZoneMoves(events, previous, next).filter((m) => m.to !== 'battlefield' || entering.has(m.cardId))),
    entering,
    arrivals: captureArrivals(events, previous, next, entering),
    fights: captureFights(events, next),
    strikes: captureStrikes(events, found),
    surges: captureSurges(found),
    wounds: captureWounds(poisoned(events, previous)),
    flips: captureFlips(events, previous, next),
    handovers,
    turn: turnChange(events, next, viewer),
    libraries: libraryMoves(events, next, viewer),
    crowns: events.length > 0 ? captureCrowns(previous, next) : [],
    // A new game or an undo changes counters too, without anything having happened to them.
    counters: events.length > 0 ? changedCounters(previous, next).filter((c) => c.kind !== 'CHARGE' || !stationed.has(c.holder)) : [],
    board: events.length > 0 && (handovers.length > 0 || battlefieldChanged(previous, next)) ? captureBoard() : null,
  }
  return () => playBoardChanges(changes)
}

/**
 * The transient animation queues, emptied together. Every one of these layers sits far above the
 * result overlay in the stacking order (they're meant to clear modals), so once the game is over
 * they keep floating numbers and reveals on top of the Victory/Defeat card — narrating an exchange
 * whose outcome the player has already been told. Cleared rather than merely hidden: a layer that
 * stops rendering never runs its own completion callback, so the entries would outlive the game.
 */
export const CLEARED_ANIMATIONS = {
  drawAnimations: [],
  damageAnimations: [],
  revealAnimations: [],
  coinFlips: [],
  diceRolls: [],
  flipShow: null,
  tableReveal: null,
  targetReselectedAnimations: [],
} as const
