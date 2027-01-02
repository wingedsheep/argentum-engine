import { EntityId } from './entities'
import { DayNight } from './enums'
import type { FlipLanding, FlipTable } from './messages'

/**
 * Client-facing game events.
 * Matches backend ClientEvent.kt
 *
 * These are simplified versions of internal GameActionEvents for
 * driving animations and displaying game log.
 */
export type ClientEvent =
  | CreatureEnlistedEvent
  | AttackCancelledEvent
  | LifeChangedEvent
  | SpeedChangedEvent
  | DayNightChangedEvent
  | MonarchChangedEvent
  | InitiativeTakenEvent
  | VenturedIntoDungeonEvent
  | DungeonCompletedEvent
  | DamageDealtEvent
  | StatsModifiedEvent
  | CardDrawnEvent
  | CardDiscardedEvent
  | PermanentEnteredEvent
  | PermanentLeftEvent
  | CreatureAttackedEvent
  | CreatureBlockedEvent
  | CreatureDiedEvent
  | SpellCastEvent
  | SpellResolvedEvent
  | SpellCounteredEvent
  | AbilityTriggeredEvent
  | AbilityActivatedEvent
  | AbilityResolvedEvent
  | AbilityAutoAnsweredEvent
  | TriggersOrderedAutomaticallyEvent
  | PermanentTappedEvent
  | PermanentUntappedEvent
  | CounterAddedEvent
  | CounterRemovedEvent
  | ManaAddedEvent
  | PlayerLostEvent
  | GameEndedEvent
  | HandLookedAtEvent
  | HandRevealedEvent
  | CardsRevealedEvent
  | TurnedFaceUpEvent
  | MutatedEvent
  | TransformedEvent
  | DieRolledEvent
  | VariantDeckEvent
  | ClashRevealedEvent
  | ClashEndedEvent
  | CoinFlippedEvent
  | CardFlippedOntoBattlefieldEvent
  | TurnChangedEvent
  | GameRestartedEvent
  | SubgameStartedEvent
  | SubgameEndedEvent
  | ControlChangedEvent
  | OwnershipChangedEvent
  | CardCycledEvent
  | LibraryShuffledEvent
  | LibraryLookedEvent
  | SecretChoicesRevealedEvent
  | OptionDrawnAtRandomEvent
  | AbilityFizzledEvent
  | PermanentsSacrificedEvent
  | TargetReselectedEvent
  | RandomTargetChosenEvent
  | CardsChosenAtRandomEvent
  | CreaturesFoughtEvent
  | CreatureLentPowerEvent
  | PermanentCrewedEvent
  | PermanentSaddledEvent
  | VoteCastEvent
  | VotingFinishedEvent
  | DecisionMadeEvent

// ============================================================================
// Life/Damage Events
// ============================================================================

export interface LifeChangedEvent {
  readonly type: 'lifeChanged'
  readonly playerId: EntityId
  readonly oldLife: number
  readonly newLife: number
  readonly change: number
  readonly description: string
}

/**
 * A player's speed went up (Aetherdrift, CR 702.179) — "Start your engines!" starting it at 1
 * (`oldSpeed` 0) or the inherent speed trigger raising it. `reachedMaxSpeed` fires at most once per
 * player per game, since speed only rises and stops at 4.
 */
export interface SpeedChangedEvent {
  readonly type: 'speedChanged'
  readonly playerId: EntityId
  readonly oldSpeed: number
  readonly newSpeed: number
  readonly isYours?: boolean
  readonly reachedMaxSpeed: boolean
  readonly description: string
}

/**
 * The game's day/night designation changed (Innistrad, CR 731). `oldDesignation` is null when the game
 * leaves the neither state it starts in; a non-null → non-null change is a day↔night flip (CR 731.1a).
 */
export interface DayNightChangedEvent {
  readonly type: 'dayNightChanged'
  readonly oldDesignation: DayNight | null
  readonly newDesignation: DayNight
  readonly sourceName: string
  readonly description: string
}

/**
 * The monarch changed hands (CR 725). `newMonarchId` is null only when the monarch left the game and
 * nobody still in it could take the title (CR 725.4). The crown itself is the player's active-effect badge.
 */
export interface MonarchChangedEvent {
  readonly type: 'monarchChanged'
  readonly previousMonarchId: EntityId | null
  readonly newMonarchId: EntityId | null
  readonly sourceName: string
  readonly isYours?: boolean
  readonly description: string
}

/**
 * A player took the initiative (CR 726) — from an effect, by combat damage, or by inheritance when
 * the holder left. `previousHolderId === newHolderId` when they took it again (CR 726.5).
 */
export interface InitiativeTakenEvent {
  readonly type: 'initiativeTaken'
  readonly previousHolderId: EntityId | null
  readonly newHolderId: EntityId
  readonly sourceName: string
  readonly playerName?: string | null
  readonly previousHolderName?: string | null
  readonly isYours?: boolean
  readonly description: string
}

/** A player ventured into the dungeon and moved their marker into `roomName` (CR 701.49). */
export interface VenturedIntoDungeonEvent {
  readonly type: 'venturedIntoDungeon'
  readonly playerId: EntityId
  readonly dungeonName: string
  readonly roomName: string
  readonly enteredDungeon: boolean
  readonly playerName?: string | null
  readonly isYours?: boolean
  readonly description: string
}

/** A player completed a dungeon (CR 309.7). */
export interface DungeonCompletedEvent {
  readonly type: 'dungeonCompleted'
  readonly playerId: EntityId
  readonly dungeonName: string
  readonly completedCount: number
  readonly playerName?: string | null
  readonly isYours?: boolean
  readonly description: string
}

export interface DamageDealtEvent {
  readonly type: 'damageDealt'
  readonly sourceId: EntityId | null
  readonly sourceName: string | null
  readonly targetId: EntityId
  readonly targetName: string
  readonly amount: number
  readonly targetIsPlayer: boolean
  readonly isCombatDamage: boolean
  /** The source had deathtouch as it dealt this damage. Absent in older replays. */
  readonly deathtouch?: boolean
  /** Combat damage from a source with trample. Absent in older replays. */
  readonly trample?: boolean
  readonly description: string
}

export interface StatsModifiedEvent {
  readonly type: 'statsModified'
  readonly targetId: EntityId
  readonly targetName: string
  readonly powerChange: number
  readonly toughnessChange: number
  readonly sourceName: string
  readonly description: string
}

// ============================================================================
// Card Movement Events
// ============================================================================

export interface CardDrawnEvent {
  readonly type: 'cardDrawn'
  readonly playerId: EntityId
  readonly cardId: EntityId | null // Null unless the viewer drew it
  readonly cardName: string | null // Null if hidden from viewing player
  readonly description: string
}

export interface CardDiscardedEvent {
  readonly type: 'cardDiscarded'
  readonly playerId: EntityId
  readonly cardId: EntityId | null
  readonly cardName: string
  readonly description: string
}

export interface PermanentEnteredEvent {
  readonly type: 'permanentEntered'
  readonly cardId: EntityId
  readonly cardName: string
  readonly controllerId: EntityId
  readonly enteredTapped: boolean
  readonly copyOf?: string
  readonly description: string
}

export interface PermanentLeftEvent {
  readonly type: 'permanentLeft'
  readonly cardId: EntityId | null // Null for a move between hidden zones the viewer can't follow
  readonly cardName: string
  readonly destination: 'graveyard' | 'exile' | 'hand' | 'library'
  readonly description: string
}

// ============================================================================
// Combat Events
// ============================================================================

export interface CreatureAttackedEvent {
  readonly type: 'creatureAttacked'
  readonly creatureId: EntityId
  readonly creatureName: string
  readonly attackingPlayerId: EntityId
  readonly defendingPlayerId: EntityId
  readonly description: string
}

export interface CreatureBlockedEvent {
  readonly type: 'creatureBlocked'
  readonly blockerId: EntityId
  readonly blockerName: string
  readonly attackerId: EntityId
  readonly attackerName: string
  readonly description: string
}

export interface CreatureDiedEvent {
  readonly type: 'creatureDied'
  readonly creatureId: EntityId
  readonly creatureName: string
  readonly description: string
}

// ============================================================================
// Spell/Ability Events
// ============================================================================

export interface SpellCastEvent {
  readonly type: 'spellCast'
  readonly spellId: EntityId
  readonly spellName: string
  readonly casterId: EntityId
  /**
   * How the spell was cast — "disturb, from graveyard", "from command zone" — or absent for an
   * ordinary cast from hand. Already folded into {@link description}; present separately so the
   * log could style it without re-deriving it.
   */
  readonly castProvenance?: string
  readonly description: string
}

export interface SpellResolvedEvent {
  readonly type: 'spellResolved'
  readonly spellId: EntityId
  readonly spellName: string
  readonly description: string
}

export interface SpellCounteredEvent {
  readonly type: 'spellCountered'
  readonly spellId: EntityId
  readonly spellName: string
  readonly description: string
}

export interface AbilityTriggeredEvent {
  readonly type: 'abilityTriggered'
  readonly sourceId: EntityId
  readonly sourceName: string
  readonly abilityDescription: string
  readonly description: string
}

export interface AbilityActivatedEvent {
  readonly type: 'abilityActivated'
  readonly sourceId: EntityId
  readonly sourceName: string
  readonly abilityDescription: string
  readonly description: string
}

/**
 * A triggered or activated ability finished resolving (the ability-side `spellResolved`).
 * `abilityId` is the stack object that just left; `abilityDescription` is empty for an activated
 * ability. Delivered per update only — the server keeps it out of the persistent game log.
 */
export interface AbilityResolvedEvent {
  readonly type: 'abilityResolved'
  readonly sourceId: EntityId
  readonly sourceName: string
  readonly abilityDescription: string
  readonly abilityId?: EntityId
  readonly controllerId?: EntityId
  readonly isYours?: boolean
  readonly description: string
}

/** A "you may" may-question was auto-resolved from the viewer's persistent yield (backlog §C). */
export interface AbilityAutoAnsweredEvent {
  readonly type: 'abilityAutoAnswered'
  readonly sourceId: EntityId
  readonly sourceName: string
  readonly answer: boolean
  readonly description: string
}

/**
 * Automatic ordering put [count] of the viewer's simultaneous triggers on the stack in an order
 * they could have chosen (CR 603.3b). Sent only to that player.
 */
export interface TriggersOrderedAutomaticallyEvent {
  readonly type: 'triggersOrderedAutomatically'
  readonly count: number
  readonly description: string
}

// ============================================================================
// State Change Events
// ============================================================================

export interface PermanentTappedEvent {
  readonly type: 'permanentTapped'
  readonly permanentId: EntityId
  readonly permanentName: string
  readonly description: string
}

export interface PermanentUntappedEvent {
  readonly type: 'permanentUntapped'
  readonly permanentId: EntityId
  readonly permanentName: string
  readonly description: string
}

export interface CounterAddedEvent {
  readonly type: 'counterAdded'
  readonly permanentId: EntityId
  readonly permanentName: string
  readonly counterType: string
  readonly count: number
  readonly description: string
}

export interface CounterRemovedEvent {
  readonly type: 'counterRemoved'
  readonly permanentId: EntityId
  readonly permanentName: string
  readonly counterType: string
  readonly count: number
  readonly description: string
}

// ============================================================================
// Mana Events
// ============================================================================

export interface ManaAddedEvent {
  readonly type: 'manaAdded'
  readonly playerId: EntityId
  readonly manaString: string // e.g., "{G}{G}" or "{R}"
  readonly description: string
}

// ============================================================================
// Game State Events
// ============================================================================

export interface PlayerLostEvent {
  readonly type: 'playerLost'
  readonly playerId: EntityId
  readonly reason: string
  readonly description: string
}

export interface GameEndedEvent {
  readonly type: 'gameEnded'
  readonly winnerId: EntityId | null
  readonly description: string
}

// ============================================================================
// Information Events
// ============================================================================

export interface HandLookedAtEvent {
  readonly type: 'handLookedAt'
  readonly viewingPlayerId: EntityId
  readonly targetPlayerId: EntityId
  readonly cardIds: readonly EntityId[]
  readonly description: string
}

export interface HandRevealedEvent {
  readonly type: 'handRevealed'
  readonly revealingPlayerId: EntityId
  readonly cardIds: readonly EntityId[]
  readonly description: string
}

export interface CardsRevealedEvent {
  readonly type: 'cardsRevealed'
  readonly revealingPlayerId: EntityId
  readonly cardIds: readonly EntityId[]
  readonly cardNames: readonly string[]
  readonly imageUris: readonly (string | null)[]
  readonly source: string | null
  /** Owner of each revealed card (parallel to cardIds); set when any card isn't the revealing player's own. */
  readonly cardOwnerIds?: readonly EntityId[]
  /** Set when the reveal represents a zone transition (e.g., GRAVEYARD → HAND). */
  readonly fromZone?: string | null
  readonly toZone?: string | null
  /** What a search going card by card turned up; absent when the cards were revealed all at once. */
  readonly soughtIds?: readonly EntityId[] | null
  readonly description: string
}

// ============================================================================
// Transform Events
// ============================================================================

export interface TransformedEvent {
  readonly type: 'transformed'
  readonly cardId: EntityId
  readonly newFaceName: string
  readonly intoBackFace: boolean
  readonly controllerId: EntityId
  readonly isYours: boolean | null
  readonly description: string
}

// ============================================================================
// Dexterity flip (Chaos Orb)
// ============================================================================

/** A card was flipped onto the battlefield; carries the table so every client can replay it. */
export interface CardFlippedOntoBattlefieldEvent {
  readonly type: 'cardFlippedOntoBattlefield'
  readonly playerId: EntityId
  readonly sourceId: EntityId | null
  readonly sourceName: string
  readonly sourceImageUri: string | null
  readonly table: FlipTable
  readonly landing: FlipLanding
  readonly turnedOver: boolean
  /** Every permanent the landed card overlaps. */
  readonly touched: readonly EntityId[]
  /** The touched permanents the flip counts (destroyed, for Chaos Orb). */
  readonly affected: readonly EntityId[]
  readonly isYours: boolean | null
  readonly description: string
}

// ============================================================================
// Coin Flip Events
// ============================================================================

/** Both cards of a clash are face up and scored; top-or-bottom choices follow. */
export interface ClashRevealedEvent {
  readonly type: 'clashRevealed'
  /** The player who started the clash first. Card fields are null when that library was empty. */
  readonly sides: readonly [ClashRevealedSide, ClashRevealedSide]
  /** Null on a tie. */
  readonly winnerId: EntityId | null
  readonly sourceName: string
  readonly description: string
}

export interface ClashRevealedSide {
  readonly playerId: EntityId
  readonly cardId: EntityId | null
  readonly cardName: string | null
  readonly imageUri: string | null
  readonly manaValue: number | null
}

/** One player's half of a clash is over; sent once per clashing player. */
export interface ClashEndedEvent {
  readonly type: 'clashEnded'
  readonly playerId: EntityId
  readonly won: boolean
  readonly putOnBottom: boolean
  readonly description: string
}

export interface CoinFlippedEvent {
  readonly type: 'coinFlipped'
  readonly playerId: EntityId
  readonly heads: boolean
  /** Whether the flipper won; null when nobody wins or loses this flip (heads/tails only, or ignored). */
  readonly won: boolean | null
  readonly sourceId: EntityId
  readonly sourceName: string
  /**
   * True when a "flip N coins and ignore all but one" replacement (Krark's Thumb) discarded this
   * flip. The coin really was flipped, so it is still shown, but its result decided nothing.
   */
  readonly ignored?: boolean
  readonly description: string
}

// ============================================================================
// Morph Events
// ============================================================================

/** A mutating creature spell merged with a creature — over (`onTop`) or under it. */
export interface MutatedEvent {
  readonly type: 'mutated'
  readonly cardId: EntityId
  readonly mutatingCardId: EntityId
  readonly mutatingCardName: string
  readonly targetName: string
  readonly controllerId: EntityId
  readonly onTop: boolean
  readonly description: string
}

export interface TurnedFaceUpEvent {
  readonly type: 'turnedFaceUp'
  readonly cardId: EntityId
  readonly cardName: string
  readonly controllerId: EntityId
  readonly description: string
}

// ============================================================================
// Turn Events
// ============================================================================

export interface TurnChangedEvent {
  readonly type: 'turnChanged'
  readonly turnNumber: number
  readonly activePlayerId: EntityId
  readonly isYourTurn: boolean | null
  readonly extraTurn?: boolean
  readonly description: string
}

export interface GameRestartedEvent {
  readonly type: 'gameRestarted'
  readonly startingPlayerId: EntityId
  readonly isYourTurn: boolean | null
  readonly description: string
}

/** A Magic subgame began (Shahrazad, CR 729); the state now shows it. */
export interface SubgameStartedEvent {
  readonly type: 'subgameStarted'
  readonly startingPlayerId: EntityId
  /** 1 for a subgame of the main game, 2 for one within it (CR 729.6). */
  readonly depth: number
  readonly sourceName?: string | null
  readonly isYourTurn: boolean | null
  readonly description: string
}

/** A Magic subgame ended (CR 729.5) and its main game resumed. */
export interface SubgameEndedEvent {
  readonly type: 'subgameEnded'
  /** Empty for a draw. */
  readonly winnerIds: readonly EntityId[]
  readonly nonWinnerIds: readonly EntityId[]
  readonly depth: number
  readonly sourceName?: string | null
  readonly youWon: boolean | null
  readonly description: string
}

// ============================================================================
// Control Events
// ============================================================================

export interface ControlChangedEvent {
  readonly type: 'controlChanged'
  readonly permanentName: string
  readonly newControllerId: EntityId
  readonly isYours: boolean | null
  readonly description: string
}

/**
 * A card permanently changed owner — an ante effect such as Darkpact or Bronze Tablet (CR 407).
 * Unlike [ControlChangedEvent] this outlives the game; `description` reads "You now own …".
 */
export interface OwnershipChangedEvent {
  readonly type: 'ownershipChanged'
  readonly cardName: string
  readonly newOwnerId: EntityId
  readonly isYours?: boolean | null
  readonly description: string
}

// ============================================================================
// Cycling Events
// ============================================================================

export interface CardCycledEvent {
  readonly type: 'cardCycled'
  readonly playerId: EntityId
  readonly cardName: string
  readonly isYours: boolean | null
  readonly description: string
}

// ============================================================================
// Library Events
// ============================================================================

/** A player scried or surveilled: how many cards went where. */
export interface LibraryLookedEvent {
  readonly type: 'libraryLooked'
  readonly playerId: EntityId
  readonly top: number
  readonly bottom?: number
  readonly graveyard?: number
  readonly sourceName: string
  readonly description: string
}

export interface LibraryShuffledEvent {
  readonly type: 'libraryShuffled'
  readonly playerId: EntityId
  readonly isYours: boolean | null
  readonly description: string
}

// ============================================================================
// Fizzle Events
// ============================================================================

export interface AbilityFizzledEvent {
  readonly type: 'abilityFizzled'
  readonly abilityDescription: string
  readonly reason: string
  readonly description: string
}

// ============================================================================
// Sacrifice Events
// ============================================================================

export interface PermanentsSacrificedEvent {
  readonly type: 'permanentsSacrificed'
  readonly playerId: EntityId
  readonly permanentNames: readonly string[]
  readonly isYours: boolean | null
  readonly description: string
}

// ============================================================================
// Target Reselection Events
// ============================================================================

export interface TargetReselectedEvent {
  readonly type: 'targetReselected'
  readonly spellOrAbilityId: EntityId
  readonly spellOrAbilityName: string
  readonly oldTargetId: EntityId | null
  readonly oldTargetName: string
  readonly newTargetId: EntityId | null
  readonly newTargetName: string
  readonly sourceName: string
  readonly description: string
}

/** The game picked `chosenId` at random out of `candidateIds` (which includes it). */
export interface RandomTargetChosenEvent {
  readonly type: 'randomTargetChosen'
  readonly controllerId: EntityId
  /** What the choice was made for: a permanent, or a spell or ability on the stack. */
  readonly sourceId: EntityId | null
  readonly sourceName: string
  readonly candidateIds: readonly EntityId[]
  readonly chosenId: EntityId
  readonly chosenName: string
  readonly description: string
}

/** Two creatures fought; the damage they dealt comes as its own events. */
export interface CreaturesFoughtEvent {
  readonly type: 'creaturesFought'
  readonly creatureId: EntityId
  /** The same creature when it fought itself. */
  readonly opponentId: EntityId
  readonly controllerId: EntityId
  readonly description: string
}

/** What a creature can be tapped for, as a share of its power. */
export type PowerUse = 'CREW' | 'SADDLE' | 'STATION'

/** A creature was tapped to crew, saddle or station a permanent; one event for each of them. */
export interface CreatureLentPowerEvent {
  readonly type: 'creatureLentPower'
  readonly creatureId: EntityId
  readonly creatureName: string
  readonly permanentId: EntityId
  readonly permanentName: string
  readonly controllerId: EntityId
  readonly use: PowerUse
  /** What the creature counts for, which needn't be its power. */
  readonly power: number
  readonly description: string
}

/** A crew ability resolved: the permanent is a creature until end of turn. */
export interface PermanentCrewedEvent {
  readonly type: 'permanentCrewed'
  readonly permanentId: EntityId
  readonly permanentName: string
  readonly description: string
}

/** A saddle ability resolved. */
export interface PermanentSaddledEvent {
  readonly type: 'permanentSaddled'
  readonly permanentId: EntityId
  readonly permanentName: string
  readonly description: string
}

/** A player voted, openly or as secret votes are revealed. */
export interface VoteCastEvent {
  readonly type: 'voteCast'
  readonly playerId: EntityId
  readonly choice: string
  /** The whole ballot when it offers words; empty when it offers objects. */
  readonly choices: readonly string[]
  /** The object voted for, when the ballot offers objects. */
  readonly candidateId: EntityId | null
  /** Who votes after this, in order, once per vote. */
  readonly stillToVote: readonly EntityId[]
  readonly sourceName: string | null
  readonly description: string
}

export interface VotingFinishedEvent {
  readonly type: 'votingFinished'
  readonly description: string
}

/** What the players had chosen in secret, turned over together. `answer` is null for whoever abstained. */
export interface SecretChoicesRevealedEvent {
  readonly type: 'secretChoicesRevealed'
  readonly sourceName: string | null
  readonly choices: readonly { readonly playerId: EntityId; readonly answer: string | null; readonly entityId?: EntityId | null }[]
  readonly description: string
}

/** The game drew `chosen` at random out of `options`: a number, a mode, a kind of counter. */
export interface OptionDrawnAtRandomEvent {
  readonly type: 'optionDrawnAtRandom'
  readonly sourceName: string | null
  readonly options: readonly string[]
  readonly chosen: string
  readonly description: string
}

/** The game picked `chosen` at random out of the cards of a hand, graveyard or other zone. */
export interface CardsChosenAtRandomEvent {
  readonly type: 'cardsChosenAtRandom'
  /** Whose cards they are, or who discards them. */
  readonly playerId: EntityId
  readonly zone: string | null
  readonly sourceId: EntityId | null
  readonly sourceName: string | null
  /** What it could have been; empty when this viewer can't see those cards. */
  readonly candidateIds: readonly EntityId[]
  /** All null for a card this viewer may not know. */
  readonly chosen: readonly { readonly cardId: EntityId | null; readonly name: string | null; readonly imageUri: string | null }[]
  readonly discarding: boolean
  readonly description: string
}

// ============================================================================
// Decision Events
// ============================================================================

export interface DecisionMadeEvent {
  readonly type: 'decisionMade'
  readonly playerId: EntityId
  readonly isYours: boolean | null
  readonly description: string
}

// ============================================================================
// Type Guards
// ============================================================================

export function isLifeChangedEvent(event: ClientEvent): event is LifeChangedEvent {
  return event.type === 'lifeChanged'
}

export function isSpeedChangedEvent(event: ClientEvent): event is SpeedChangedEvent {
  return event.type === 'speedChanged'
}

export function isDamageDealtEvent(event: ClientEvent): event is DamageDealtEvent {
  return event.type === 'damageDealt'
}

export function isStatsModifiedEvent(event: ClientEvent): event is StatsModifiedEvent {
  return event.type === 'statsModified'
}

export function isCardDrawnEvent(event: ClientEvent): event is CardDrawnEvent {
  return event.type === 'cardDrawn'
}

export function isPermanentEnteredEvent(event: ClientEvent): event is PermanentEnteredEvent {
  return event.type === 'permanentEntered'
}

export function isCreatureDiedEvent(event: ClientEvent): event is CreatureDiedEvent {
  return event.type === 'creatureDied'
}

export function isSpellCastEvent(event: ClientEvent): event is SpellCastEvent {
  return event.type === 'spellCast'
}

export function isPermanentTappedEvent(event: ClientEvent): event is PermanentTappedEvent {
  return event.type === 'permanentTapped'
}

export function isPermanentUntappedEvent(event: ClientEvent): event is PermanentUntappedEvent {
  return event.type === 'permanentUntapped'
}

export function isHandLookedAtEvent(event: ClientEvent): event is HandLookedAtEvent {
  return event.type === 'handLookedAt'
}

/** An attacker paid one enlist cost. Selection uses the existing battlefield decision UI. */
export interface CreatureEnlistedEvent {
  readonly type: 'creatureEnlisted'
  readonly attackerId: string
  readonly enlistedId: string
  readonly description: string
}

export interface AttackCancelledEvent {
  readonly type: 'attackCancelled'
  readonly playerId: string
  readonly description: string
}

export interface VariantDeckEvent {
  readonly type: 'variantDeck'
  readonly playerId: EntityId
  readonly cardId: EntityId | null
  readonly description: string
}

/** Public numerical dice, fully resolved by the server. */
export interface DieRolledEvent {
  readonly type: 'dieRolled'
  readonly playerId: EntityId
  readonly sides: number
  readonly result: number
  readonly sourceId: EntityId | null
  readonly sourceName: string
  readonly isYours?: boolean
  /** True when a "roll that many dice plus one and ignore the lowest" replacement (Pixie Guide) discarded this roll. */
  readonly ignored?: boolean
  /** The face that came up; differs from `result` when the instruction modifies the roll ("subtract X"). */
  readonly natural?: number
  readonly description: string
}
