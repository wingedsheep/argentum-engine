package com.wingedsheep.sdk.scripting.values

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.ManaType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.DEFAULT_SELF_NOUN
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.conditions.Condition
import com.wingedsheep.sdk.scripting.costs.CardMeasure
import com.wingedsheep.sdk.scripting.text.TextReplaceable
import com.wingedsheep.sdk.scripting.text.TextReplacer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import com.wingedsheep.sdk.dsl.station
import com.wingedsheep.sdk.scripting.text.replaceColorWords

// Note: Player, Zone, and GameObjectFilter are in the same package (com.wingedsheep.sdk.scripting)

/**
 * Trackable per-player statistics — mostly current-turn counters reset at each turn boundary, plus a few
 * that look back to the previous turn or to the player's own last turn (`*_LAST_TURN`, `*_SINCE_YOUR_LAST_TURN`).
 *
 * Used by [DynamicAmount.TurnTracking] to read turn-tracking counters from player components.
 */
@Serializable
enum class TurnTracker {
    DICE_ROLLED,
    ATTRACTIONS_VISITED,
    /** Count of all creatures (including tokens) that died under a player's control this turn. */
    CREATURES_DIED,
    /**
     * Count of nontoken creatures that died under a player's control this turn (last-known
     * controller, like [CREATURES_DIED]). "Put into your graveyard" counts by owner instead — that is
     * [DynamicAmount.CreaturesDiedThisTurnMatching] over `Creature.nontoken().ownedByYou()`.
     */
    NONTOKEN_CREATURES_DIED,
    /**
     * Count of creatures (including tokens) that left the battlefield under a player's control this
     * turn — regardless of destination (death, exile, bounce, …). Distinct from [CREATURES_DIED]
     * (only battlefield→graveyard). Powers "for each creature that left the battlefield under your
     * control this turn" (Kutzil's Flanker).
     */
    CREATURES_LEFT_BATTLEFIELD,
    /** Count of creatures exiled from opponents' control this turn. */
    OPPONENT_CREATURES_EXILED,
    /** Count of opponents who lost life this turn. */
    OPPONENTS_WHO_LOST_LIFE,
    /** Total damage received by the player this turn. */
    DAMAGE_RECEIVED,
    /**
     * Total **noncombat** damage dealt to the player this turn, from any source — the noncombat
     * slice of [DAMAGE_RECEIVED]; prevented damage doesn't count, and life gained never nets
     * against it. The amount-carrying counterpart of the [DEALT_NONCOMBAT_DAMAGE] indicator. Over
     * `Player.EachOpponent` it sums every opponent, including ones who have since lost the game:
     * "the total amount of noncombat damage dealt to your opponents this turn" (Chandra's
     * Incinerator).
     */
    NONCOMBAT_DAMAGE_RECEIVED,
    /** Total damage dealt to the player this turn by artifact sources (Reverse Polarity). */
    DAMAGE_RECEIVED_FROM_ARTIFACTS,
    /**
     * Total damage the ability's own source has dealt to the player this turn, combat and
     * noncombat alike — "if it has dealt 10 or more damage to that player this turn" (Vessel of
     * the All-Consuming). A permanent that left the battlefield and returned is a new object and
     * starts from zero (CR 400.7).
     */
    DAMAGE_RECEIVED_FROM_SOURCE,
    /** Total amount of life the player has gained this turn. */
    LIFE_GAINED,
    /**
     * Indicator (0 or 1) that the player has lost life at least once this turn. Backed by the
     * `LifeLostThisTurnComponent` marker; use `Compare(TurnTracking(player, LIFE_LOST), GTE,
     * Fixed(1))` for boolean checks and [LIFE_LOST_AMOUNT] when you need how much was lost.
     */
    LIFE_LOST,
    /**
     * Total amount of life the player has lost this turn — damage taken, life-loss effects and
     * life paid as a cost all count. The amount-carrying counterpart of [LIFE_LOST] and the mirror
     * of [LIFE_GAINED]; life gained never nets against it (Rowan, Scion of War: gaining 3 and
     * losing 3 in a turn leaves the amount lost at 3).
     */
    LIFE_LOST_AMOUNT,
    /**
     * [LIFE_LOST] one turn back: whether the player lost life during the previous turn, whoever's
     * turn that was. Snapshotted at the turn boundary, before the this-turn marker is cleared.
     * Powers "if an opponent lost life last turn" (Feast on the Fallen).
     */
    LIFE_LOST_LAST_TURN,
    /** Indicator (0 or 1) that the player declared at least one attacker this turn. */
    PLAYER_ATTACKED,
    /** Distinct opponents directly attacked by declared creatures this turn, across all combats. */
    OPPONENTS_ATTACKED,
    OPPONENTS_ATTACKED_THIS_COMBAT,
    /**
     * Creatures the player declared as attackers in the **current combat** (CR 508.1) — the
     * per-combat sibling of [PLAYER_ATTACKED]. A creature counts once it is declared and keeps
     * counting after it leaves the battlefield or is removed from combat; a creature put onto the
     * battlefield attacking was never declared and never counts. Resets when the combat phase ends,
     * so a second combat in the turn starts from zero. "If ~ and at least two other creatures
     * attacked this combat" (Kytheon, Hero of Akros) is a [Player.Each] count of at least 3 beside
     * `StatePredicate.AttackedThisCombat` on the source.
     */
    CREATURES_ATTACKED_THIS_COMBAT,
    /** Indicator (0 or 1) that the player was dealt combat damage this turn. */
    DEALT_COMBAT_DAMAGE,
    /**
     * Indicator (0 or 1) that the player was dealt noncombat damage this turn — any source, any
     * amount above zero after prevention. Powers "as long as an opponent was dealt noncombat damage
     * this turn" (Whiplash Wordsmith, Grim Repriser).
     */
    DEALT_NONCOMBAT_DAMAGE,
    /**
     * [DEALT_NONCOMBAT_DAMAGE] one turn back: whether the player was dealt noncombat damage during
     * the previous turn, whoever's turn that was. Rolled over at the turn boundary. Powers "if an
     * opponent was dealt noncombat damage last turn" (Command the Stage).
     */
    DEALT_NONCOMBAT_DAMAGE_LAST_TURN,
    /**
     * Indicator (0 or 1) that a creature or planeswalker the player controlled was dealt excess
     * damage this turn (CR 120.4a) — combat or noncombat, from any source. Keyed on the
     * recipient's controller as the damage was dealt, so it stays set after the recipient dies to
     * that damage or changes controller. Battles don't count. Powers "if a creature or
     * planeswalker an opponent controlled was dealt excess damage this turn" (Rith, Liberated
     * Primeval) — reach for it via `Conditions.OpponentPermanentWasDealtExcessDamageThisTurn`.
     */
    PERMANENT_DEALT_EXCESS_DAMAGE,
    /**
     * Indicator (0 or 1) that the player has been dealt combat damage since their own last turn
     * ended — every other player's turn in between, plus their current turn so far. Cleared when
     * the player's own turn ends, so it survives the turn boundaries a "this turn" tracker resets
     * at. Powers "if you haven't been dealt combat damage since your last turn" (Marchesa,
     * Resolute Monarch).
     */
    DEALT_COMBAT_DAMAGE_SINCE_YOUR_LAST_TURN,
    /**
     * Spells the player cast during **their own** last turn (countered or not — casting is what
     * counts). "Their last turn" can lie several turns back in multiplayer; spells cast during other
     * players' turns never count, and a player who hasn't finished a turn reads 0. Snapshotted when
     * the player's turn ends. Arboria's "that player cast a spell … during their last turn".
     */
    SPELLS_CAST_DURING_THEIR_LAST_TURN,
    /**
     * Nontoken permanents the player **put** onto the battlefield during their own last turn —
     * resolving their permanent spell, playing a land, or an effect of a spell or ability they
     * controlled — whoever's control it entered under, and whether or not it stayed (Arboria
     * rulings). Same snapshot and scope as [SPELLS_CAST_DURING_THEIR_LAST_TURN].
     */
    NONTOKEN_PERMANENTS_PUT_DURING_THEIR_LAST_TURN,
    /** Indicator (0 or 1) that the player put one or more counters on a creature this turn. */
    COUNTERS_PUT_ON_CREATURE,
    /** Number of land cards the player played this turn (derived from `LandDropsComponent`). */
    LANDS_PLAYED,
    /** Activations of land mana abilities with a tap cost, including automatic payments. */
    LANDS_TAPPED_FOR_MANA,
    /**
     * Number of lands that entered the battlefield under the player's control this turn.
     * Unlike [LANDS_PLAYED] this counts *any* land ETB — land drops, Lander-token search,
     * Cultivate-style "put a land onto the battlefield" effects, opponent's
     * gift-a-land effects, etc. — so it matches "a land entered the battlefield under your
     * control this turn" wording (Bioengineered Future).
     */
    LANDS_ENTERED_UNDER_CONTROL,
    /**
     * Number of **nonland** permanents that entered the battlefield under the player's control
     * this turn — the complement of [LANDS_ENTERED_UNDER_CONTROL] over the same per-player entry
     * log. Tokens count (they're permanents); a permanent that is both a land and a creature does
     * not (it's a land). Entries are counted per *entry event*, so a permanent that leaves and
     * re-enters counts twice (CR 400.7 — it's a new object each time), and an entry stays counted
     * even after the permanent leaves the battlefield or changes controller.
     *
     * `Compare(TurnTracking(You, NONLAND_PERMANENTS_ENTERED), GTE, Fixed(2))` is the **Celebration**
     * ability word (Wilds of Eldraine, CR 207.2c — flavor only, no keyword): "two or more nonland
     * permanents entered the battlefield under your control this turn". Reach for it via
     * `Conditions.Celebration`.
     */
    NONLAND_PERMANENTS_ENTERED,
    /**
     * The number of creatures that entered the battlefield under the player's control this turn —
     * the creature-typed slice of the same per-player entry log behind [NONLAND_PERMANENTS_ENTERED]
     * (an entry counts if it was a creature at the moment it entered). Entries are counted per entry
     * event (a creature that leaves and re-enters counts twice, CR 400.7) and stay counted after the
     * creature later leaves. `Compare(TurnTracking(You, CREATURES_ENTERED_UNDER_CONTROL), GTE,
     * Fixed(2))` backs "two or more creatures entered the battlefield under your control this turn"
     * (Spider-UK). Reach for the threshold form via `Conditions.CreaturesEnteredThisTurn`.
     */
    CREATURES_ENTERED_UNDER_CONTROL,
    /**
     * The number of **nontoken** creatures that entered the battlefield under the player's control
     * this turn — the nontoken slice of [CREATURES_ENTERED_UNDER_CONTROL] over the same per-player
     * entry log, with the same per-entry counting (a creature that entered and later left still
     * counts). Backs "the number of nontoken creatures you had enter the battlefield under your
     * control this turn" (Gyome, Master Chef).
     */
    NONTOKEN_CREATURES_ENTERED_UNDER_CONTROL,
    /**
     * The number of tokens the player created this turn — the token slice of the same per-player
     * entry log behind [NONLAND_PERMANENTS_ENTERED]. The player who creates a token is its owner and
     * it enters under that player's control (CR 111.2), so "you created a token" is exactly "a token
     * entered the battlefield under your control"; a token that later changes controller stays
     * counted for its creator, and one gained by a control change is never counted. Tokens can't
     * re-enter (CR 111.7, 111.8), so each entry is one creation. A copy of a permanent spell becomes a
     * token as it resolves (CR 707.10f, 608.3f) but wasn't created, so it isn't counted. Backs "activate only
     * if you created a token this turn" (Idol of Oblivion) — reach for it via
     * `Conditions.CreatedTokenThisTurn` — and `DynamicAmounts.tokensCreatedThisTurn` (Thalisse).
     */
    TOKENS_CREATED,
    CARDS_CYCLED,
    /**
     * Indicator (0 or 1) that the player scried or surveilled this turn — "if you've scried or
     * surveilled this turn" (Surveillance Phantasm, Desperate Futurescribe, Proctor of Potential).
     * Recorded by the same executors that emit the scry / surveil events, so it is set exactly when
     * a "whenever you scry or surveil" trigger would fire: a scry 0 or surveil 0 is no event at all
     * (CR 701.22b / 701.25c) and never marks it, while a scry into an empty library still does.
     */
    SCRIED_OR_SURVEILED,
    /**
     * Indicator (0 or 1) that the player surveilled this turn — the surveil-only half of
     * [SCRIED_OR_SURVEILED] ("if you've surveilled this turn", Darkblade Agent). Marked by the same
     * executor that emits the surveil event, so a surveil 0 (CR 701.25c) never sets it and a surveil
     * into an empty library still does; a scry never does.
     */
    SURVEILED,
    /** Total cards that left the player's graveyard this turn (Bonecache Overseer). */
    CARDS_LEFT_GRAVEYARD,
    CREATURE_CARDS_LEFT_GRAVEYARD,
    /**
     * Number of permanents (tokens included) put into the player's hand from the battlefield this
     * turn — bounced by any effect, keyed on the card's owner, whose hand it goes to. Turn history:
     * the card leaving the hand again doesn't undo the count. Powers "if a permanent was put into
     * your hand from the battlefield this turn" (Barrin, Tolarian Archmage) — reach for it via
     * `Conditions.PermanentPutIntoYourHandFromBattlefieldThisTurn`.
     */
    PERMANENTS_PUT_INTO_HAND_FROM_BATTLEFIELD,
    /**
     * Number of times the player descended this turn (CR 700.11) — count of nontoken
     * permanent cards put into the player's graveyard from any zone. Backs the descend
     * gate and the descend N / fathomless descent ability words.
     */
    DESCENDED,
    /**
     * Number of creature cards put into the player's graveyard from any zone this turn — the
     * creature-typed sibling of [DESCENDED], keyed on the card's owner and excluding tokens
     * (a token isn't a card, CR 111.6). Backed by
     * `CreatureCardsPutIntoGraveyardThisTurnComponent`, cleared at end of turn.
     *
     * Turn history, not a graveyard scan: the card need not still be there, so reanimating it
     * later in the turn doesn't clear the count. Reach for the threshold form via
     * `Conditions.CreatureCardPutIntoYourGraveyardThisTurn` — Murders at Karlov Manor's "if a
     * creature card was put into your graveyard from anywhere this turn" (Macabre Reconstruction).
     */
    CREATURE_CARDS_PUT_INTO_GRAVEYARD,
    /**
     * Number of cards put into the player's graveyard **from their library** this turn — mill,
     * surveil, and any other library → graveyard move, keyed on the card's owner. Backed by
     * `CardsPutIntoGraveyardByOriginThisTurnComponent`, cleared at end of turn. Turn history:
     * a card that later leaves the graveyard still counts. Cruel Calculations draws this many.
     */
    CARDS_PUT_INTO_GRAVEYARD_FROM_LIBRARY,
    /**
     * Number of cards put into the player's graveyard **from their hand** this turn — discarded,
     * or put there by any other effect (a hand → graveyard move), keyed on the card's owner. The
     * hand sibling of [CARDS_PUT_INTO_GRAVEYARD_FROM_LIBRARY], backed by the same
     * `CardsPutIntoGraveyardByOriginThisTurnComponent`. A discard replaced to elsewhere (madness
     * exiles it) doesn't count. Welcome the Dead sums the two: "from your hand or library".
     */
    CARDS_PUT_INTO_GRAVEYARD_FROM_HAND,
    /** Counts cards by origin, including spells from the stack and cards from exile. */
    CARDS_PUT_INTO_GRAVEYARD_NOT_FROM_BATTLEFIELD,
    /**
     * Number of cards put into the player's graveyard **from anywhere** this turn — every zone
     * (battlefield, stack, hand, library, exile, command), keyed on the card's owner, tokens excluded
     * (a token isn't a card, CR 111.6). A card that arrives twice counts twice. Backed by
     * `CardsPutIntoGraveyardThisTurnComponent`, cleared at end of turn. Turn history: a card that
     * later leaves the graveyard still counts. Fraying Sanity mills this many.
     */
    CARDS_PUT_INTO_GRAVEYARD,
    /**
     * Number of cards the player has drawn this turn (CR 120). Backed by
     * `CardsDrawnThisTurnComponent`, reset to 0 for every player at the start of each turn.
     * Powers "equal to the number of cards you've drawn this turn" (Duelist of the Mind).
     */
    CARDS_DRAWN,
    CARDS_DRAWN_LAST_TURN,
    /**
     * Number of cards the player has discarded this turn (CR 701.8). Backed by
     * `CardsDiscardedThisTurnComponent`, reset to an empty list for every player at the start of
     * each turn. Every discard site (cost, effect, cycling, CR 514.1 hand-size cleanup) records
     * into it. Powers "draw a card for each card you've discarded this turn" (Green Goblin,
     * Revenant) and, in threshold form, the Mayhem gate (CR 702.187 — via
     * `Conditions.YouDiscardedThisCardThisTurn`, a per-card membership check on the same component).
     */
    CARDS_DISCARDED,
    /**
     * Number of cards put into exile this turn, keyed on each card's owner. Summed across every
     * player (via `Player.Each`) it gives the game-wide count of cards put into exile this turn.
     * Backed by `CardsPutIntoExileThisTurnComponent`, reset to 0 for every player at the start of
     * each turn. Tokens are excluded — a token briefly placed in exile isn't a card. Powers
     * "if one or more cards were put into exile this turn" (Ennis, Debate Moderator).
     */
    CARDS_PUT_INTO_EXILE,
    /**
     * Total noncombat damage red sources this player controlled have dealt this turn
     * (controller-scoped). Backed by `RedNoncombatDamageDealtThisTurnComponent`, reset to 0 for
     * every player at end of turn. Powers Temple of Power's transform gate ("red sources you
     * controlled dealt 4 or more noncombat damage this turn", back of Ojer Axonil, Deepest Might).
     */
    RED_NONCOMBAT_DAMAGE_DEALT,
    /**
     * Number of distinct sources the player controlled that dealt damage this turn — Case of the
     * Burning Masks's "three or more sources you controlled dealt damage this turn". Backed by
     * `DamageSourcesThisTurnComponent`, recorded on the source's controller *at the time it dealt
     * the damage* and cleared at end of turn.
     *
     * Counts objects, not damage events: a permanent that deals damage several times in a turn is
     * one source, and one that left the battlefield and returned is two (CR 400.7). Abilities are
     * not sources — the source of an activated or triggered ability is the object it came from — so
     * a creature that pings twice with its own ability still counts once.
     */
    DAMAGE_SOURCES,
    /**
     * Creatures the player controlled that dealt combat damage to a player this turn (Indulge //
     * Excess), credited like [DAMAGE_SOURCES] to whoever controlled each one as it dealt the damage.
     */
    CREATURES_DEALT_COMBAT_DAMAGE_TO_PLAYER,
    /** Largest amount dealt at once by a single source to a single recipient this turn. */
    GREATEST_DAMAGE_DEALT,
    /**
     * Number of *distinct* elemental bending keyword actions ([com.wingedsheep.sdk.core.BendType]:
     * waterbend, earthbend, firebend, airbend) the player has performed this turn — 0 through 4.
     * Backed by `BendsThisTurnComponent`, reset to empty for every player at the start of each
     * turn. `Compare(TurnTracking(You, DISTINCT_BENDS), GTE, Fixed(4))` powers "if you've done all
     * four this turn" (Avatar Aang, CR 701.65–701.67 / 702.189).
     */
    DISTINCT_BENDS,
    /**
     * Count of artifacts (including tokens) put into a graveyard from the battlefield under the
     * player's control this turn — the artifact-typed sibling of [CREATURES_DIED], recorded by the
     * same `ZoneTransitionService` battlefield→graveyard hook and credited to the *last-known
     * controller*, so a stolen artifact that is then destroyed counts for the thief.
     *
     * Read it with [Player.Each] for the **game-wide** total: "the number of artifacts that were
     * put into graveyards from the battlefield this turn" (Anzrag's Rampage) is
     * `TurnTracking(Player.Each, ARTIFACTS_DIED)`, which sums every player's tally. Every artifact
     * that hits a graveyard from the battlefield had exactly one controller, so the sum is the
     * game-wide count with no double-counting. There is deliberately no separate game-scoped
     * tracker: [Player.Each] already spans the table, and a second component would be a second
     * thing to keep in sync.
     *
     * Type is read off the *last-known* projected type line, so an artifact animated into a
     * creature still counts as an artifact, and a permanent that was only an artifact through a
     * continuous effect counts while that effect applied.
     */
    ARTIFACTS_DIED,
    /**
     * Count of permanents of **every** type — lands, enchantments, planeswalkers, battles and
     * tokens included — put into a graveyard from the battlefield under the player's control this
     * turn. The type-agnostic sibling of [CREATURES_DIED] and [ARTIFACTS_DIED], recorded by the
     * same `ZoneTransitionService` battlefield→graveyard hook and credited to the last-known
     * controller. Tokens count even though they cease to exist in the graveyard (CR 704.5d), which
     * is why this is a player tally and not a scan of the graveyards.
     *
     * Read it with [Player.Each] for the game-wide "if a permanent was put into a graveyard from
     * the battlefield this turn" (Ashen Reaper). Distinct from `PermanentLeftBattlefieldThisTurn`
     * (any destination).
     */
    PERMANENTS_PUT_INTO_GRAVEYARD_FROM_BATTLEFIELD,
    /**
     * How many cards the player had in hand **at the beginning of this turn** — a snapshot taken
     * in the turn's untap step, before any draw, not a running count. Backed by
     * `CardsInHandAtTurnStartComponent`, rewritten for every player at each turn start.
     *
     * The one tracker in this enum that does not accumulate, and that is the point: an upkeep
     * ability asking "did you have no cards in hand at the beginning of this turn" cannot use a
     * live hand count, because by the upkeep the answer has already been changed by the very
     * things the card is measuring. `Compare(TurnTracking(You, CARDS_IN_HAND_AT_TURN_START), GTE,
     * Fixed(1))` powers Mindstorm Crown.
     */
    CARDS_IN_HAND_AT_TURN_START,
    /**
     * How many untapped lands the player controlled **at the beginning of this turn** — the
     * board-side sibling of [CARDS_IN_HAND_AT_TURN_START], snapshotted in the same untap-step pass
     * *before* the active player's permanents untap or phase in, and backed by
     * `UntappedLandsAtTurnStartComponent`. Lands are read off projected state (type and
     * controller), and phased-out permanents don't count because they aren't controlled then.
     *
     * Only a snapshot can answer it: by the upkeep, the active player's lands have untapped.
     * Because it is recorded for every player whether or not anything is watching, a permanent
     * that enters later in the turn still knows the count. `TurnTracking(TriggeringPlayer,
     * UNTAPPED_LANDS_AT_TURN_START)` powers Power Surge.
     */
    UNTAPPED_LANDS_AT_TURN_START,
    /**
     * Number of loyalty abilities (CR 606) the player has activated this turn. Backed by
     * `LoyaltyAbilitiesActivatedThisTurnComponent`, reset to 0 for every player at the start of
     * each turn and counted at activation time (CR 602.2), so an ability that was later countered —
     * or whose planeswalker has since left the battlefield — still counts.
     * `Compare(TurnTracking(You, LOYALTY_ABILITIES_ACTIVATED), GTE, Fixed(1))` is "if you've
     * activated a loyalty ability this turn" (Kiora of Salt and Sand) — reach for it via
     * `Conditions.YouActivatedLoyaltyAbilityThisTurn`.
     */
    LOYALTY_ABILITIES_ACTIVATED,
    GRAVEYARD_ABILITIES_ACTIVATED,
    /**
     * Number of dilemmas the player has faced this turn — one per time they chose one or more modes
     * for a spell or ability (casting a modal spell, activating a modal ability, putting a modal
     * triggered ability on the stack, or a mode choice made while an ability resolves), however many
     * modes that choice took. Backed by `DilemmasFacedThisTurnComponent`, reset to 0 for every
     * player at the start of each turn. "For each dilemma you've faced this turn" (Captain Benjamin
     * Sisko); `Conditions.YouFacedADilemmaThisTurn` is the "if you faced a dilemma this turn" gate
     * (The Caretaker). The matching trigger is `Triggers.you.facesADilemma()`.
     */
    DILEMMAS_FACED,
    /**
     * How many energy counters ({E}) the player has paid or lost this turn — every energy counter
     * removed from the player, whether paid as a cost or removed by an effect. Gaining energy never
     * nets against it. Backed by `PlayerCountersRemovedThisTurnComponent`, recorded at the settle
     * boundary from every `CountersRemovedEvent` on the player and cleared at end of turn.
     * `Compare(TurnTracking(You, ENERGY_PAID_OR_LOST), GTE, Fixed(4))` is "if you've paid or lost
     * four or more {E} this turn" (Izzet Generatorium) — reach for it via
     * `Conditions.YouPaidOrLostEnergyThisTurn`.
     */
    ENERGY_PAID_OR_LOST,
    /**
     * How many +1/+1 counters the player has put on creatures they controlled this turn — counted
     * per counter, not per placement, with counters a creature entered with included (CR 122.6a:
     * its controller puts them there). Turn history: the counters leaving, or the creature dying or
     * changing control afterwards, doesn't undo the count. Backed by
     * `PlusOneCountersPutOnYourCreaturesThisTurnComponent`, recorded at the settle boundary from
     * every `CountersAddedEvent` and cleared at end of turn. Powers "create a 1/1 green Insect
     * creature token for each +1/+1 counter you've put on creatures under your control this turn"
     * (Iridescent Hornbeetle) — reach for it via `DynamicAmounts.plusOneCountersPutOnYourCreaturesThisTurn()`.
     */
    PLUS_ONE_COUNTERS_PUT_ON_YOUR_CREATURES,
    /**
     * How many times the player searched their own library this turn (CR 701.23) — once per
     * search, whether or not a card was found (CR 701.23b). A search of another player's library
     * doesn't count, and a search the player was forbidden to make (Shadow of Doubt) is no search
     * at all. Backed by `LibrariesSearchedThisTurnComponent`, recorded as the search's
     * `LibrarySearchedEvent` is emitted and cleared at end of turn.
     * `Compare(TurnTracking(EachOpponent, LIBRARY_SEARCHES), GTE, Fixed(1))` is "if an opponent
     * searched their library this turn" (Archive Trap) — reach for it via
     * `Conditions.SearchedTheirLibraryThisTurn(Player.EachOpponent)`.
     */
    LIBRARY_SEARCHES;

    fun descriptionFor(player: Player): String = when (this) {
        DICE_ROLLED -> "dice rolled by ${player.description} this turn"
        ATTRACTIONS_VISITED -> "Attractions visited by ${player.description} this turn"
        CREATURES_DIED -> "the number of creatures that died under ${player.possessive} control this turn"
        NONTOKEN_CREATURES_DIED -> "the number of nontoken creatures that died under ${player.possessive} control this turn"
        CREATURES_LEFT_BATTLEFIELD -> "the number of creatures that left the battlefield under ${player.possessive} control this turn"
        OPPONENT_CREATURES_EXILED -> "the number of creatures that were exiled under your opponents' control this turn"
        OPPONENTS_WHO_LOST_LIFE -> "the number of opponents who lost life this turn"
        DAMAGE_RECEIVED -> "the damage already dealt to that player this turn"
        NONCOMBAT_DAMAGE_RECEIVED -> "the total amount of noncombat damage dealt to ${player.description} this turn"
        DAMAGE_RECEIVED_FROM_ARTIFACTS -> "the damage dealt to ${player.description} so far this turn by artifacts"
        DAMAGE_RECEIVED_FROM_SOURCE -> "the damage this has dealt to ${player.description} this turn"
        LIFE_GAINED -> "the amount of life ${player.description} gained this turn"
        LIFE_LOST -> "whether ${player.description} lost life this turn"
        LIFE_LOST_AMOUNT -> "the amount of life ${player.description} lost this turn"
        LIFE_LOST_LAST_TURN -> "whether ${player.description} lost life last turn"
        PLAYER_ATTACKED -> "whether ${player.description} attacked this turn"
        OPPONENTS_ATTACKED_THIS_COMBAT -> "the number of opponents ${player.description} attacked this combat"
        OPPONENTS_ATTACKED -> "the number of opponents ${player.description} attacked this turn"
        CREATURES_ATTACKED_THIS_COMBAT -> "the number of creatures ${player.description} attacked with this combat"
        DEALT_COMBAT_DAMAGE -> "whether ${player.description} were dealt combat damage this turn"
        DEALT_NONCOMBAT_DAMAGE -> "whether ${player.description} were dealt noncombat damage this turn"
        DEALT_NONCOMBAT_DAMAGE_LAST_TURN -> "whether ${player.description} were dealt noncombat damage last turn"
        PERMANENT_DEALT_EXCESS_DAMAGE ->
            "whether a creature or planeswalker under ${player.possessive} control was dealt excess damage this turn"
        DEALT_COMBAT_DAMAGE_SINCE_YOUR_LAST_TURN ->
            "whether ${player.description} were dealt combat damage since their last turn"
        SPELLS_CAST_DURING_THEIR_LAST_TURN ->
            "the number of spells ${player.description} cast during ${player.possessive} last turn"
        NONTOKEN_PERMANENTS_PUT_DURING_THEIR_LAST_TURN ->
            "the number of nontoken permanents ${player.description} put onto the battlefield during ${player.possessive} last turn"
        COUNTERS_PUT_ON_CREATURE -> "whether ${player.description} put a counter on a creature this turn"
        LANDS_PLAYED -> "the number of lands ${player.description} played this turn"
        LANDS_TAPPED_FOR_MANA -> "the number of times ${player.description} tapped a land for mana this turn"
        LANDS_ENTERED_UNDER_CONTROL -> "the number of lands that entered the battlefield under ${player.possessive} control this turn"
        NONLAND_PERMANENTS_ENTERED -> "the number of nonland permanents that entered the battlefield under ${player.possessive} control this turn"
        CREATURES_ENTERED_UNDER_CONTROL -> "the number of creatures that entered the battlefield under ${player.possessive} control this turn"
        NONTOKEN_CREATURES_ENTERED_UNDER_CONTROL -> "the number of nontoken creatures that entered the battlefield under ${player.possessive} control this turn"
        CARDS_CYCLED -> "the number of cards ${player.description} cycled this turn"
        TOKENS_CREATED -> "the number of tokens ${player.description} created this turn"
        SCRIED_OR_SURVEILED -> "whether ${player.description} scried or surveilled this turn"
        SURVEILED -> "whether ${player.description} surveilled this turn"
        CREATURE_CARDS_LEFT_GRAVEYARD -> "the number of creature cards that left ${player.possessive} graveyard this turn"
        CARDS_LEFT_GRAVEYARD -> "the number of cards that left ${player.possessive} graveyard this turn"
        PERMANENTS_PUT_INTO_HAND_FROM_BATTLEFIELD ->
            "the number of permanents put into ${player.possessive} hand from the battlefield this turn"
        DESCENDED -> "the number of times ${player.description} descended this turn"
        CREATURE_CARDS_PUT_INTO_GRAVEYARD ->
            "the number of creature cards put into ${player.possessive} graveyard this turn"
        CARDS_PUT_INTO_GRAVEYARD_FROM_LIBRARY ->
            "the number of cards that were put into ${player.possessive} graveyard from their library this turn"
        CARDS_PUT_INTO_GRAVEYARD_NOT_FROM_BATTLEFIELD ->
            "the number of cards put into ${player.possessive} graveyard from anywhere other than the battlefield this turn"
        CARDS_PUT_INTO_GRAVEYARD_FROM_HAND ->
            "the number of cards that were put into ${player.possessive} graveyard from their hand this turn"
        CARDS_PUT_INTO_GRAVEYARD ->
            "the number of cards put into ${player.possessive} graveyard from anywhere this turn"
        CARDS_DRAWN_LAST_TURN -> "the number of cards ${player.description} drew last turn"
        CARDS_DRAWN -> "the number of cards ${player.description} have drawn this turn"
        CARDS_DISCARDED -> "the number of cards ${player.description} have discarded this turn"
        CARDS_PUT_INTO_EXILE -> "the number of cards put into exile this turn"
        RED_NONCOMBAT_DAMAGE_DEALT -> "the noncombat damage red sources ${player.description} controlled dealt this turn"
        GREATEST_DAMAGE_DEALT -> "the greatest amount of damage dealt to a permanent or player this turn"
        CREATURES_DEALT_COMBAT_DAMAGE_TO_PLAYER ->
            "the number of creatures ${player.description} controlled that dealt combat damage to a player this turn"
        DAMAGE_SOURCES -> "the number of sources ${player.description} controlled that dealt damage this turn"
        DISTINCT_BENDS -> "the number of different ways ${player.description} bent this turn"
        ARTIFACTS_DIED -> if (player == Player.Each) {
            "the number of artifacts that were put into graveyards from the battlefield this turn"
        } else {
            "the number of artifacts put into graveyards from the battlefield under " +
                "${player.possessive} control this turn"
        }
        PERMANENTS_PUT_INTO_GRAVEYARD_FROM_BATTLEFIELD -> if (player == Player.Each) {
            "the number of permanents that were put into graveyards from the battlefield this turn"
        } else {
            "the number of permanents put into graveyards from the battlefield under " +
                "${player.possessive} control this turn"
        }
        CARDS_IN_HAND_AT_TURN_START ->
            "the number of cards ${player.description} had in hand at the beginning of this turn"
        UNTAPPED_LANDS_AT_TURN_START ->
            "the number of untapped lands ${player.description} controlled at the beginning of this turn"
        ENERGY_PAID_OR_LOST -> "the amount of {E} ${player.description} paid or lost this turn"
        PLUS_ONE_COUNTERS_PUT_ON_YOUR_CREATURES ->
            "the number of +1/+1 counters ${player.description} put on creatures under " +
                "${player.possessive} control this turn"
        GRAVEYARD_ABILITIES_ACTIVATED ->
            "the number of abilities of cards in graveyards ${player.description} activated this turn"
        LOYALTY_ABILITIES_ACTIVATED ->
            "the number of loyalty abilities ${player.description} activated this turn"
        DILEMMAS_FACED -> "the number of dilemmas ${player.description} faced this turn"
        LIBRARY_SEARCHES -> "the number of times ${player.description} searched ${if (player == Player.You) "your" else "their"} library this turn"
    }
}

/**
 * Keys for [DynamicAmount.ContextProperty] — values that an effect reads from its
 * resolution context (trigger payload, additional-cost values, target list, linked-exile
 * pile attached to the source) rather than from any fixed entity property.
 *
 * Each key carries its own oracle-text [description] used in card text generation.
 */
@Serializable
enum class ContextPropertyKey(val description: String) {
    /** The final result of the individual die roll that caused this trigger. */
    TRIGGER_DIE_RESULT("the die roll's result"),
    MOST_MATCHING_STORED_DICE("the greatest number of stored results with the same value"),
    /**
     * The highest final result among the dice of the roll that caused a one-or-more-dice trigger
     * (`DieRolledEvent(batch = true)`) — "if any of those results was 10 or higher" compares it.
     */
    TRIGGER_HIGHEST_DIE_RESULT("the highest result among those dice"),
    /** The amount of damage in the current trigger payload (Tephraderm, Wall of Hope, …). */
    TRIGGER_DAMAGE_AMOUNT("the damage dealt"),
    /**
     * The damage recipient creature's toughness at the instant the triggering damage was dealt
     * (last-known information — the creature may have died from the same damage). Read by payoffs
     * keyed on "damage equal to that creature's toughness" (Taii Wakeen, Perfect Shot). `null`/0
     * when the recipient was not a creature.
     */
    TRIGGER_RECIPIENT_TOUGHNESS("that creature's toughness"),
    /**
     * The amount of damage prevented by a prevention shield's `onPrevented` reaction context
     * (New Way Forward, Deflecting Palm) — "that much" / "that many". Shares the trigger-amount
     * slot in [com.wingedsheep.engine.handlers.EffectContext].
     */
    PREVENTED_DAMAGE_AMOUNT("the prevented damage"),
    /**
     * The damage a prevention effect's rider was applied to — the amount that *would* have been
     * dealt as it reached that prevention, before any of it was prevented. Differs from
     * [PREVENTED_DAMAGE_AMOUNT] only when the damage can't be prevented (CR 615.12: the rider still
     * runs, having prevented 0) or the prevention is partial. Gloom Surgeon: "prevent that damage and
     * exile that many cards" still exiles for damage that can't be prevented, per its ruling. Inside a
     * [com.wingedsheep.sdk.scripting.ReplaceDamageWith] rest it is the damage replaced instead of dealt
     * (Dralnu, Lich Lord's "sacrifice that many permanents instead").
     */
    WOULD_BE_DAMAGE_AMOUNT("the damage that would be dealt"),
    /** The amount of life gained in the current trigger payload (False Cure, Lich's Mastery). */
    TRIGGER_LIFE_GAINED("the life gained"),
    /** The amount of life lost in the current trigger payload (Lich's Mastery). */
    TRIGGER_LIFE_LOST("the life lost"),
    /** Number of cards exiled as an additional cost (Chill Haunting). */
    ADDITIONAL_COST_EXILED_COUNT("the number of cards exiled"),
    /**
     * Number of permanents tapped to pay the resolving spell's additional cost or the resolving
     * ability's activation cost — "deals damage … equal to three times the number of creatures
     * tapped this way" (Burn at the Stake, after `Costs.additional.TapPermanentsVariable()`).
     *
     * The counting reader of the same recorded tap list `EffectTarget.TappedAsCost(index)` names
     * one permanent of and `CardSource.TappedAsCost` gathers. Fixed when the cost is paid
     * (CR 601.2h), so a creature tapped this way that later untaps or leaves still counts. 0 when
     * nothing was tapped as a cost; convoke taps are not costs of this kind.
     */
    TAPPED_AS_COST_COUNT("the number of permanents tapped this way"),
    /**
     * Combined mana value (CR 202.3) of the cards discarded to pay the resolving spell's additional
     * cost or the resolving ability's activation cost — "deals damage equal to the total mana value
     * of the discarded cards" (Nahiri's Wrath, after `Costs.additional.DiscardVariableCards()`).
     *
     * The summing reader of the same recorded discard that `EffectTarget.DiscardedAsCost(index)`
     * names one card of. Each card counts **wherever the discard put it and wherever it is now** —
     * a madness card in exile, or one that has since left the graveyard, still adds its mana value
     * (Nahiri's Wrath ruling, 2016-07-13) — and a card with `{X}` in its cost counts X as 0
     * (CR 202.3e). Fixed at cast, so a copy of the spell reads the original's discards (CR 707.10).
     * 0 when nothing was discarded.
     */
    DISCARDED_AS_COST_TOTAL_MANA_VALUE("the total mana value of the discarded cards"),
    /** Number of (still-legal) targets in the current effect context. */
    TARGET_COUNT("the number of targets"),
    TRIGGERING_SPELL_TARGET_COUNT("the number of targets of that spell"),
    TRIGGERING_SPELL_PERMANENT_OR_PLAYER_TARGET_COUNT("the number of permanents and players that spell targets"),
    /**
     * Combined mana value of the objects the current spell or ability targets — Urgent Necropsy's
     * "collect evidence X, where X is the total mana value of the permanents this spell targets".
     *
     * The summing sibling of [TARGET_COUNT], and read from the same target list. Player targets
     * have no mana value and contribute nothing, so a mixed "target creature and target player"
     * requirement measures only the objects.
     *
     * **Also readable while a spell is being cast**, which is the shape it exists for: an
     * additional cost priced off the targets is determined at CR 601.2f, *after* the targets are
     * announced at 601.2c and before the cost is paid at 601.2h, so a cost carrying this key reads
     * the targets the caster just chose (`CastSpell.targets`) rather than a resolution context. In
     * any context that has no targets at all it reads 0 — which for collect evidence is a real
     * threshold, not a failure: collecting evidence 0 exiles nothing and is legal.
     */
    TARGETS_TOTAL_MANA_VALUE("the total mana value of the permanents this spell targets"),
    /** Number of +1/+1 counters on the source as it last existed on the battlefield (Hooded Hydra). */
    LAST_KNOWN_PLUS_ONE_COUNTER_COUNT("the number of +1/+1 counters on it"),
    /**
     * Number of counters placed in the triggering [CountersPlacedEvent] payload —
     * used by abilities like Simic Ascendancy: "Whenever one or more +1/+1 counters
     * are put on a creature you control, put **that many** growth counters on this
     * enchantment."
     */
    TRIGGER_COUNTERS_PLACED_AMOUNT("that many"),
    /**
     * Number of counters removed in the triggering [CountersRemovedEvent] payload — the removal
     * mirror of [TRIGGER_COUNTERS_PLACED_AMOUNT], used by Magma Pummeler's "When one or more
     * counters are removed from this creature this way, it deals **that much** damage to any
     * target."
     *
     * Reads the same trigger-count slot as the placement key (the engine's `TriggerContext` fills
     * `counterCount` from either event), and exists as its own name because a card that removes
     * counters should not have to spell its amount "counters placed".
     */
    TRIGGER_COUNTERS_REMOVED_AMOUNT("that much"),
    /** Total counters of any kind on the source as it last existed on the battlefield (Shadow Urchin). */
    LAST_KNOWN_TOTAL_COUNTER_COUNT("the number of counters on it"),
    /** Total cards exiled and linked to the source permanent (Veteran Survivor). */
    LINKED_EXILE_CARD_COUNT("the number of cards exiled with this creature"),
    /** Total power of the cards exiled with the source: "the exiled card's power" is the sum when several are (CR 607.3). */
    LINKED_EXILE_TOTAL_POWER("the exiled card's power"),
    MAX_NOTED_EXILE_MANA_VALUE("the greatest mana value noted for this permanent this turn"),
    /** Distinct card types among cards exiled and linked to the source permanent (Keen-Eyed Curator). */
    LINKED_EXILE_DISTINCT_CARD_TYPE_COUNT("the number of card types among cards exiled with this creature"),
    /**
     * Number of times a mode was chosen for the modal spell that fired this trigger.
     * Counts mode selections, not distinct modes (Spree-style cards may pick the same
     * mode several times — see Riku of Many Paths: "X is the number of times you chose
     * a mode for that spell, not the number of distinct modes").
     */
    MODES_CHOSEN_ON_TRIGGERING_SPELL("the number of times you chose a mode for that spell"),
    /**
     * The number of times the spell that fired this trigger was kicked — "equal to the number of
     * times that spell was kicked" (Rumbling Aftershocks): its multikicker count (CR 702.33c), the
     * number of kicker costs paid for "kicker [A] and/or [B]" (CR 702.33d), 1 for a spell kicked
     * once. Frozen from the cast as the trigger fires, so it still reads the count if the spell has
     * left the stack by the time the trigger resolves. `0` for an unkicked spell or a trigger not
     * driven by a spell cast.
     */
    TIMES_TRIGGERING_SPELL_WAS_KICKED("the number of times that spell was kicked"),
    /**
     * Total mana spent to cast the spell that fired this trigger. Distinct from
     * [DynamicAmount.TotalManaSpent], which reads the *current resolving object's* own cast —
     * this reads the **triggering** spell's cast (a "Whenever you cast an instant or sorcery
     * spell, …, where X is the amount of mana spent to cast that spell" payoff that lives on a
     * separate permanent). Populated from `SpellCastEvent.totalManaSpent`. `0` when the trigger
     * was not driven by a spell cast. Used by Aberrant Manawurm and Expressive Firedancer.
     */
    MANA_SPENT_ON_TRIGGERING_SPELL("the amount of mana spent to cast that spell"),
    /**
     * Number of distinct *colors* of mana spent to cast the spell that fired this trigger (0–5).
     * Distinct from [DynamicAmount.DistinctColorsManaSpent], which reads the *current resolving
     * object's* own cast (Converge) — this reads the **triggering** spell's payment (a "Whenever
     * you cast an instant or sorcery spell, … for each color of mana spent to cast that spell"
     * payoff living on a separate permanent). Colorless is not a color (CR 105.1) and never
     * contributes. Populated from `SpellCastEvent.distinctColorsSpent`; `0` when the trigger was
     * not driven by a spell cast. Used by Magmablood Archaic.
     */
    COLORS_SPENT_ON_TRIGGERING_SPELL("the number of colors of mana spent to cast that spell"),
    /**
     * Mana value (CR 202.3) of the spell that fired this trigger. Distinct from
     * [MANA_SPENT_ON_TRIGGERING_SPELL] (mana actually paid) — this reads the spell's printed
     * mana value, unaffected by cost reductions / alternative costs. Populated from
     * `SpellCastEvent.manaValue`; `0` when the trigger was not driven by a spell cast. Used by
     * Kellan, the Kid — "a permanent spell with equal or lesser mana value."
     */
    TRIGGERING_SPELL_MANA_VALUE("the mana value of that spell"),
    GUESSES_OR_PILES_THIS_TURN("the number of spells and abilities that caused guesses or piles this turn"),
    /**
     * The value chosen for `{X}` on the spell that fired this trigger (CR 601.2b). Distinct from
     * [MANA_SPENT_ON_TRIGGERING_SPELL] (total mana paid) and [TRIGGERING_SPELL_MANA_VALUE] (printed
     * mana value, which counts each {X} as 0): this reads the actual X the caster announced. `0`
     * when the trigger was not driven by a spell cast or the spell had no {X}. Populated from
     * `SpellCastEvent.xValue`. Pair with `SpellCastPredicate.HasXInCost`. Used by Geometer's
     * Arthropod — "look at the top X cards of your library."
     */
    X_VALUE_OF_TRIGGERING_SPELL("X"),
    /**
     * Number of cards actually looked at by the scry that fired this trigger. Equals the
     * scry N parameter unless the library held fewer cards. Read by "Whenever you scry,
     * ... for each card looked at" payoffs (Celeborn the Wise, Elrond Master of Healing).
     */
    TRIGGER_SCRY_COUNT("the number of cards looked at"),
    /**
     * Cards chosen for the bottom during the triggering scry. Captured at the choice,
     * independent of subsequent library changes. Zero for a non-scry trigger.
     * Pair with a greater-than-zero trigger restriction for "one or more" (The Temporal Anchor).
     */
    TRIGGER_SCRY_BOTTOM_COUNT("the number of cards chosen for the bottom while scrying"),
    /**
     * Damage in excess of lethal dealt to the creature target in the trigger payload
     * (CR 120.4a). Set from `DamageDealtEvent.excessAmount`; non-zero only when the trigger
     * is a `DealsDamageEvent(requireExcess = true)`. Used by Fall of Cair Andros — "amass
     * Orcs X, where X is the excess damage."
     */
    TRIGGER_EXCESS_DAMAGE_AMOUNT("the excess damage"),
    /**
     * The value N of the discover that fired this trigger (CR 701.57) — the mana-value threshold
     * used, not the number of cards exiled. Read by "Whenever you discover, discover again for the
     * same value" payoffs (Curator of Sun's Creation). `0` when the trigger was not driven by a
     * discover.
     */
    TRIGGER_DISCOVER_VALUE("the same value"),
    /**
     * The total **last-known power** of the creatures that died in the batch that fired this
     * trigger (CR 603.2c / 603.10). Summed from each dying creature's power the instant it left
     * the battlefield — the graveyard card's printed power would drop counters and buffs, so the
     * value is captured at detection time. Read by "one or more creatures you control die"
     * batch payoffs keyed on "the total power of those creatures" (The Skullspore Nexus).
     * `0` when the trigger was not a creatures-died batch.
     */
    DIED_BATCH_TOTAL_POWER("the total power of those creatures"),
    TRIGGERING_ATTACKERS_TOTAL_POWER("the total power of those attackers"),
    TRIGGERING_ATTACKERS_GREATEST_POWER("the greatest power among those attackers"),
    /** Last-known power of the largest permanent actually sacrificed during this resolution. */
    GREATEST_POWER_SACRIFICED_THIS_WAY("the greatest power among permanents sacrificed this way"),
    /**
     * Number of cards discarded in the batch that fired this trigger (CR 603.2c). Read by
     * "Whenever you discard one or more cards, ... that much / that many" payoffs (Magmakin
     * Artillerist). Populated from `CardsDiscardedEvent.cardIds.size`, so a single discard
     * event of three cards reports `3` while three sequential one-card discards fire three
     * separate triggers reporting `1`. `0` when the trigger was not a discard.
     */
    TRIGGER_DISCARD_COUNT("that much"),
    /**
     * The amount of mana the mana ability that fired this trigger produced — "equal to the amount
     * of mana this creature produced" (Tyvar the Bellicose), off
     * [com.wingedsheep.sdk.scripting.EventPattern.ManaAbilityResolved]. `0` for any other trigger.
     */
    TRIGGER_MANA_PRODUCED("the amount of mana produced"),
}

/**
 * Sources for dynamic values in effects.
 */
@Serializable
sealed interface DynamicAmount : TextReplaceable<DynamicAmount> {
    val description: String

    companion object {
        /**
         * Pluralize the last word of a filter description for use in counting phrases.
         * Examples: "creature" → "creatures", "land" → "lands", "sorcery" → "sorceries",
         * "Wolf" → "Wolves", "Leech" → "Leeches"
         *
         * Creature types drive most of these, and Magic has plenty that a bare "+s" gets wrong:
         * Wolf/Elf/Dwarf take -ves, and the sibilant endings (Leech, Fish, Sphinx) take -es.
         * Irregular plurals (Ox → Oxen) aren't worth a lookup table — they read acceptably as
         * "Oxes" and cost more in maintenance than they return.
         */
        internal fun pluralize(filterDesc: String): String {
            if (filterDesc.isEmpty()) return "cards"
            val words = filterDesc.split(" ")
            val lastWord = words.last()
            val lower = lastWord.lowercase()
            val plural = when {
                lower.endsWith("s") -> lastWord
                // Wolf → Wolves, Knife → Knives. "Dwarf" is the one Magic spells "Dwarves".
                lower.endsWith("f") -> lastWord.dropLast(1) + "ves"
                lower.endsWith("fe") -> lastWord.dropLast(2) + "ves"
                // Sibilants need the extra syllable: Leech → Leeches, Sphinx → Sphinxes.
                lower.endsWith("ch") || lower.endsWith("sh") ||
                    lower.endsWith("x") || lower.endsWith("z") -> lastWord + "es"
                lower.endsWith("y") && !lower.endsWith("ey") -> lastWord.dropLast(1) + "ies"
                else -> lastWord + "s"
            }
            return (words.dropLast(1) + plural).joinToString(" ")
        }
    }

    /**
     * Life total of a specific player.
     *
     * Examples:
     * ```kotlin
     * LifeTotal(Player.You)       // your life total
     * LifeTotal(Player.TargetOpponent)  // target opponent's life total
     * ```
     */
    @SerialName("LifeTotal")
    @Serializable
    data class LifeTotal(val player: Player) : DynamicAmount {
        override val description: String = "${player.possessive} life total"
    }

    /**
     * A player's **speed** (Aetherdrift, CR 702.179) — the 0–4 designation that
     * "Start your engines!" begins and the inherent speed trigger raises.
     *
     * A player who has no speed reads as 0 (CR 702.179f), so this is always a plain number and
     * needs no "has speed" guard at the use site.
     *
     * Examples:
     * ```kotlin
     * Speed(Player.You)  // "your speed" — Point the Way's X, The Speed Demon's X
     * ```
     * Comparisons build the max-speed gate: `Compare(Speed(Player.You), EQ, Fixed(Speed.MAX))`,
     * exposed as [com.wingedsheep.sdk.dsl.Conditions.YouHaveMaxSpeed].
     */
    @SerialName("Speed")
    @Serializable
    data class Speed(val player: Player = Player.You) : DynamicAmount {
        override val description: String = "${player.possessive} speed"
    }

    /**
     * How many dungeons [player] has completed this game (CR 309.7 — a player completes a dungeon
     * as it is removed from the game). Completing the same dungeon twice counts twice.
     *
     * [dungeon] narrows the count to completions of one dungeon, by name ("if you've completed
     * Tomb of Annihilation"); `null` counts them all. "You've completed a dungeon" is
     * `Compare(DungeonsCompleted(You), GTE, Fixed(1))`, exposed as
     * [com.wingedsheep.sdk.dsl.Conditions.YouCompletedADungeon].
     *
     * [distinctNames] counts each dungeon name once however often it was completed — "for each
     * differently named dungeon you've completed" (Ellywick Tumblestrum's emblem); the same spelling
     * as [UnlockedDoors.distinctNames].
     */
    @SerialName("DungeonsCompleted")
    @Serializable
    data class DungeonsCompleted(
        val player: Player = Player.You,
        val dungeon: String? = null,
        val distinctNames: Boolean = false
    ) : DynamicAmount {
        override val description: String = run {
            val verb = if (player == Player.You) "have" else "has"
            when {
                dungeon != null -> "the number of times ${player.description} $verb completed $dungeon"
                distinctNames ->
                    "the number of differently named dungeons ${player.description} $verb completed"
                else -> "the number of dungeons ${player.description} $verb completed"
            }
        }
    }

    /**
     * How many counters of [counterType] a player currently has — the player-scoped sibling of
     * [EntityProperty]'s [com.wingedsheep.sdk.scripting.values.EntityNumericProperty.CounterCount]
     * (which reads one object named by an `EffectTarget.SingleEntity`; player roles are not
     * among those). Counters placed directly on a player rather than a
     * permanent (CR 122.1) — poison ([com.wingedsheep.sdk.core.CounterType.POISON]), energy
     * ([com.wingedsheep.sdk.core.CounterType.ENERGY], CR 107.14), and rad counters all live here.
     * A multi-player [player] scope sums across those players; for "an opponent has N or more" test
     * each player separately with [GreatestAmongPlayers] (`Conditions.Corrupted`).
     *
     * A `null` [counterType] counts every kind at once — "each counter among players" — including
     * kinds no card names (the type is open, so a fixed list of known kinds would miss some). It
     * mirrors [AggregateBattlefield]'s [CardNumericProperty.COUNTERS] sum on the permanent side.
     *
     * Examples:
     * ```kotlin
     * PlayerCounterCount(CounterType.ENERGY, Player.You)  // "your energy counters" — Longtusk Cub
     * PlayerCounterCount(null, Player.Each)  // every counter on every player — Lumbering Megasloth
     * ```
     */
    @SerialName("PlayerCounterCount")
    @Serializable
    data class PlayerCounterCount(val counterType: CounterType?, val player: Player = Player.You) : DynamicAmount {
        override val description: String =
            if (counterType == null) "the number of counters ${player.description} ${if (player == Player.You) "have" else "has"}"
            else "${player.possessive} ${counterType.printed} counters"
    }

    /**
     * How many times a player has cycled a card this game — every cycling activation, typecycling
     * included (CR 702.29f), counted when the card is discarded to pay the cost. [cardName] narrows
     * the count to cards with that exact name: "if you've cycled a card named Yidaro, Wandering
     * Monster four or more times this game" counts every physical copy, not just this object.
     * `null` counts every card cycled. A multi-player [player] scope sums across those players.
     */
    @SerialName("CardsCycledThisGame")
    @Serializable
    data class CardsCycledThisGame(val player: Player = Player.You, val cardName: String? = null) : DynamicAmount {
        override val description: String =
            if (cardName == null) "the number of times ${player.description} cycled a card this game"
            else "the number of times ${player.description} cycled a card named $cardName this game"
    }

    /**
     * The starting life total of a player (e.g., 20 in standard, 40 in commander).
     * Used for conditions like "life total ≤ half your starting life total".
     */
    @SerialName("StartingLifeTotal")
    @Serializable
    data class StartingLifeTotal(val player: Player) : DynamicAmount {
        override val description: String = "${player.possessive} starting life total"
    }

    /**
     * A count or a yes/no result (1 or 0) from the player's draft (CR 905.2b).
     * StartingDeckSize counts the final deck. VariableReference reads one resolution, not
     * persistent notes shared across all copies, including those controlled by a new player.
     */
    @SerialName("DraftCount")
    @Serializable
    data class DraftCount(val ability: com.wingedsheep.sdk.model.DraftAbility) : DynamicAmount {
        override val description: String = "the number you noted during the draft"
    }

    /** Number of cards the player began the game with, including designated commanders. */
    @SerialName("StartingDeckSize")
    @Serializable
    data class StartingDeckSize(val player: Player) : DynamicAmount {
        override val description: String = "${player.possessive} starting deck size"
    }

    /**
     * The amount of unspent mana currently in a player's mana pool. With [manaType] null it is the
     * whole pool (all colours plus colorless plus any restricted-mana entries — the pool's
     * `total`): "as long as you have six or more unspent mana" (Ozai, the Phoenix King). With a
     * [manaType] it counts only mana of that type (CR 106.1b), restricted entries of that type
     * included: "gets +1/+1 for each unspent green mana you have" (Omnath, Locus of Mana);
     * [ManaType.COLORLESS] is the colorless share, which Doubling Cube's "each type of unspent
     * mana" counts on its own.
     */
    @SerialName("UnspentMana")
    @Serializable
    data class UnspentMana(val player: Player, val manaType: ManaType? = null) : DynamicAmount {
        override val description: String =
            if (manaType == null) "${player.possessive} unspent mana"
            else "${player.possessive} unspent ${manaType.displayName.lowercase()} mana"
    }

    /**
     * Fixed amount (for consistency in the type system).
     */
    @SerialName("Fixed")
    @Serializable
    data class Fixed(val amount: Int) : DynamicAmount {
        override val description: String = "$amount"
    }

    /**
     * A value pulled from the current resolution context — trigger payload, additional-cost
     * accumulator, target list, or a linked-exile pile attached to the source permanent.
     *
     * The key uniquely identifies which contextual quantity to read; the evaluator dispatches
     * on the key. Replaces the per-context one-off cases (TriggerDamageAmount,
     * TriggerLifeGainAmount, TriggerLifeLossAmount, AdditionalCostExiledCount,
     * AdditionalCostBlightAmount, TargetCount, LastKnownCounterCount,
     * LastKnownTotalCounterCount, CardsInLinkedExile, CardTypesInLinkedExile).
     *
     * Examples:
     * ```kotlin
     * ContextProperty(ContextPropertyKey.TRIGGER_DAMAGE_AMOUNT)         // Tephraderm
     * ContextProperty(ContextPropertyKey.LAST_KNOWN_PLUS_ONE_COUNTER_COUNT) // Hooded Hydra
     * ```
     */
    @SerialName("ContextProperty")
    @Serializable
    data class ContextProperty(val key: ContextPropertyKey) : DynamicAmount {
        override val description: String = key.description
    }

    // =========================================================================
    // X Value and Variable References
    // =========================================================================

    /**
     * The X value of the spell (from mana cost).
     * Used for X spells like Fireball.
     */
    @SerialName("XValue")
    @Serializable
    data object XValue : DynamicAmount {
        override val description: String = "X"
    }

    /**
     * The number of counters matching [counterType] the *source* of the current ability had as it
     * last existed on the battlefield (CR 113.7a / 608.2h last-known information). Counters cease
     * to exist on a zone change (CR 122.2), so the count comes from whichever snapshot the
     * resolution context carries:
     *
     *  - the **cost-payment** snapshot, when an activated ability's cost exiles or sacrifices its
     *    own source — Lost Isle Calling: "{4}{U}{U}, Exile this enchantment: Draw a card for each
     *    verse counter on this enchantment. If it had seven or more verse counters on it, take an
     *    extra turn after this one." Both the draw amount and the seven-or-more test read
     *    `LastKnownSourceCounters(CounterType.VERSE)`.
     *  - the **leaves-the-battlefield trigger** snapshot, for a dies/leaves ability reading the
     *    counters its source had as it died — Nine-Lives Familiar: "When this creature dies, if it
     *    had a revival counter on it, return it … with one fewer revival counter on it."
     *
     * The parameterized sibling of [ContextPropertyKey.LAST_KNOWN_PLUS_ONE_COUNTER_COUNT] (fixed to
     * +1/+1) and [ContextPropertyKey.LAST_KNOWN_TOTAL_COUNTER_COUNT] (sums every kind): naming one
     * kind means an unrelated +1/+1 counter can't satisfy "if it had a revival counter on it".
     * Evaluates to `0` when neither snapshot is present; a permanent still on the battlefield
     * should be read with [com.wingedsheep.sdk.dsl.DynamicAmounts.countersOnSelf] instead.
     */
    @SerialName("LastKnownSourceCounters")
    @Serializable
    data class LastKnownSourceCounters(
        val counterType: CounterType?
    ) : DynamicAmount {
        override val description: String =
            "the number of ${counterType?.printed ?: ""} counters on it".replace("  ", " ")
    }

    /**
     * The total damage dealt to the ability's source this turn, read as last-known information —
     * "where X is the amount of damage dealt to it this turn" (Tangled Colony).
     *
     * Backed by the per-turn, per-source damage record the engine keeps on every permanent that is
     * dealt damage (captured onto the `ZoneChangeEvent` when the permanent leaves the battlefield),
     * so it reads correctly from a dies/leaves trigger where the entity itself is already gone. The
     * per-player split is what
     * [com.wingedsheep.sdk.scripting.effects.EachPlayerDrawsForDamageDealtToSourceEffect]
     * (Grothama, All-Devouring) uses instead.
     *
     * Evaluates to `0` when no snapshot is present — including for a source still on the
     * battlefield, since the tally is only captured on the way out.
     *
     * [sourceFilter] narrows the sum to damage from sources matching it, each judged as it stood
     * when it dealt the damage (the same frozen record and reading as
     * [com.wingedsheep.sdk.scripting.predicates.StatePredicate.WasDealtDamageThisTurnBy]: controller,
     * creature-ness, instant/sorcery-ness, subtypes and name). [excludeSelf] drops damage the source dealt to
     * itself — the "other" of "damage dealt to this creature this turn by other sources named
     * Blazing Effigy". With neither set it is the plain total (Tangled Colony).
     */
    @SerialName("LastKnownDamageDealtToSource")
    @Serializable
    data class LastKnownDamageDealtToSource(
        val sourceFilter: GameObjectFilter? = null,
        val excludeSelf: Boolean = false
    ) : DynamicAmount {
        override val description: String = buildString {
            append("the amount of damage dealt to it this turn")
            if (sourceFilter != null || excludeSelf) {
                append(" by ")
                if (excludeSelf) append("other ")
                append("sources")
                sourceFilter?.let { append(" ").append(it.description) }
            }
        }

        override fun applyTextReplacement(replacer: TextReplacer): DynamicAmount {
            val newSourceFilter = sourceFilter?.applyTextReplacement(replacer)
            return if (newSourceFilter === sourceFilter) this
            else copy(sourceFilter = newSourceFilter)
        }
    }

    /**
     * The value of `{X}` this object was cast with, read off the *current object* regardless of
     * what zone it is in.
     *
     * Contrast [XValue], which resolves from the transient resolution context
     * (`EffectContext.xValue`) and is therefore only populated while the spell itself is
     * resolving. [CastX] is the durable, object-scoped reading: it survives onto the permanent
     * after the spell resolves, so a "when you cast this spell" trigger, an enters-the-battlefield
     * trigger, the enters-with-counters replacement, and a later activated ability all read the
     * *same* X — the immutable-ECS analogue of mtgish's `ValueX` / `Trigger_ValueXOfThatSpell`.
     *
     * It is backed by a durable component that rides the spell's stable entity onto the
     * battlefield; a card that changes zones becomes a new object (CR 400.7) and stops carrying
     * it, but the value is preserved as last-known information for dies/leaves triggers. A copy of
     * a *permanent* (Clone) does not inherit it (X is not a copiable value, CR 707.2), while a copy
     * of a *spell* on the stack does (it copies the value of X).
     *
     * Example — Hydroid Krasis "enters with X +1/+1 counters" and "when you cast this spell, draw
     * half X cards" both read `DynamicAmount.CastX`.
     */
    @SerialName("CastX")
    @Serializable
    data object CastX : DynamicAmount {
        override val description: String = "X"
    }

    /**
     * A *numeric* value locked in for a [com.wingedsheep.sdk.scripting.ChoiceSlot] as this object
     * was cast, read off the *current object* regardless of zone — the sibling of [CastX] for the
     * other cast-choice slots that carry a number.
     *
     * Currently the only numeric slot is [com.wingedsheep.sdk.scripting.ChoiceSlot.BLIGHT_AMOUNT]
     * (the X declared for a `blight X` additional cost, e.g. Soul Immolation). It reads the durable
     * [com.wingedsheep.sdk.scripting.ChoiceSlot] value off the cast-choices bag, falling back to the
     * resolution context so a spell that never becomes a permanent (an instant/sorcery) still
     * resolves it from the value paid at cast.
     *
     * An entity-list slot reads as its size: `CastChoice(ChoiceSlot.CONVOKED_CREATURES)` is "the
     * number of creatures that convoked it" (CR 702.51c), counting every creature that tapped for
     * convoke even if it has since left the battlefield.
     *
     * The non-numeric slots (color, creature type, mode) are read by conditions
     * ([com.wingedsheep.sdk.scripting.conditions.CastChoiceMade] /
     * [com.wingedsheep.sdk.scripting.conditions.CastChoiceIs]) or consumed directly by effects
     * (e.g. token creation), not by [DynamicAmount].
     */
    @SerialName("CastChoice")
    @Serializable
    data class CastChoice(val slot: com.wingedsheep.sdk.scripting.ChoiceSlot) : DynamicAmount {
        override val description: String = "X"
    }

    /**
     * A number frozen *as this spell was cast* (CR 601.2i) under [captureName] by the spell's
     * `captureAtCast(name, amount)` declaration ([com.wingedsheep.sdk.scripting.CastTimeCapture]),
     * read back at resolution off the spell on the stack. "For each modified creature you controlled
     * as you cast this spell" (Lethal Exploit) counts the cast-time board, not the resolution-time
     * one. Reads 0 when nothing was captured under [captureName] (e.g. the object isn't a cast spell).
     *
     * Distinct from [CastChoice]: that reads a number the player *chose* as they cast; this reads a
     * number the *game state* held as they cast.
     */
    @SerialName("CapturedAtCast")
    @Serializable
    data class CapturedAtCast(val captureName: String) : DynamicAmount {
        override val description: String = "the number counted as this spell was cast"
    }

    /**
     * The total amount of mana paid from the pool to cast the current spell.
     *
     * Sums every per-color and colorless bucket recorded on the spell's stack object.
     * For `{X}` spells the X portion is already included (the mana solver routes those
     * payments through the same buckets), so this is **not** the same as [XValue]:
     *  - `XValue` is the chosen value of X (e.g. 3 for Blaze cast with X=3).
     *  - `TotalManaSpent` is the full mana paid (e.g. 4 for `{X}{R}` Blaze with X=3).
     *
     * Used for effects like Memory Deluge: "where X is the amount of mana spent to cast this spell."
     * A permanent's own abilities read it too, off the payment recorded when it resolved — Toph,
     * Greatest Earthbender's "When Toph enters, earthbend X, where X is the amount of mana spent to
     * cast her". `0` for a permanent that entered without being cast.
     */
    @SerialName("TotalManaSpent")
    @Serializable
    data object TotalManaSpent : DynamicAmount {
        override val description: String = "the total mana spent to cast this spell"
    }

    /**
     * The amount of mana of a specific [color] that was spent on the `{X}` portion of the
     * current spell or activated ability.
     *
     * Distinct from [TotalManaSpent] (which sums every color across the whole cost): this
     * counts only mana paid toward the variable `{X}` symbols, broken down by color. Used
     * by cards whose payoff scales with how much of a color was spent on X — e.g. Soul Burn
     * ("You gain life equal to the amount of {B} spent on X"). Typically paired with an
     * `xManaRestriction` on the spell/ability so the X portion can only be paid with the
     * relevant colors.
     */
    @SerialName("ManaSpentOnX")
    @Serializable
    data class ManaSpentOnX(val color: Color) : DynamicAmount {
        override val description: String = "the amount of {${color.symbol}} spent on X"
    }

    /**
     * The number of mana units produced by a source with [subtype] that were spent to cast the
     * current spell — e.g. Bat Colony's "create a 1/1 black Bat with flying for each mana from a
     * Cave spent to cast it" is `ManaSpentFromSubtype(Subtype.CAVE)`.
     *
     * Evaluated against the source entity's recorded payment (via `ManaSpentReader`), so it resolves
     * correctly whether read while the spell is still on the stack or as the permanent enters and its
     * enters-the-battlefield ability resolves. A permanent put onto the battlefield without being
     * cast spent no mana, so this is 0 for it. The subtype is snapshotted at production, so a
     * Treasure sacrificed for its own mana still counts. `payment = ACTIVATION` instead reads the
     * independently saved payment of the resolving activated ability, never the source’s cast record.
     */
    @SerialName("ManaSpentFromSubtype")
    @Serializable
    data class ManaSpentFromSubtype(
        val subtype: com.wingedsheep.sdk.core.Subtype,
        val payment: ManaPayment = ManaPayment.CAST,
    ) : DynamicAmount {
        override val description: String = "the amount of mana from a ${subtype.value} spent ${payment.describe(cast = "to cast this")}"

        override fun applyTextReplacement(replacer: TextReplacer): DynamicAmount {
            val newSubtype = replacer.replaceSubtype(subtype)
            return if (newSubtype != subtype) copy(subtype = newSubtype) else this
        }
    }

    /**
     * The amount of mana of [color] spent to cast the current spell — across the *whole* cost,
     * generic and `{X}` included (the mana solver folds those into the same per-color buckets).
     * The Brothers' War "for each {U}{U} spent to cast it" is this divided by two, rounded down:
     * `manaOfColorSpent(Color.BLUE, fixedColor = true) / 2` (Bladecoil Serpent, Clay Champion).
     *
     * Neither neighbour takes the axis: [ManaSpentOnX] reads only the `{X}` portion (and from the
     * resolution context, so it also covers activated abilities), and [SnowManaSpent] /
     * [ManaSpentFromSubtype] count mana by its *source*, not its color. Like them it reads the
     * source entity's recorded payment (a cast trigger's own snapshot first), so it resolves while
     * the spell is on the stack, as the permanent enters, and in its enters trigger; a permanent put
     * onto the battlefield without being cast spent no mana, so this is 0 for it.
     *
     * [payment] reads another recorded payment instead: "for each {B} or {R} spent this way" on a
     * "whenever this creature's cumulative upkeep is paid" trigger (Balduvian Fallen) is
     * [ManaPayment.KEYWORD_COST], once per color.
     *
     * [color] is a word a text change reaches ("three white mana was spent", Ardenvale Paladin) unless
     * [fixedColor]: set it when the card prints the mana symbol ("for each {U}{U} spent") or names no
     * color ("three mana of the same color", asked once per color by Henge Walker) (CR 612.2).
     */
    @SerialName("ManaOfColorSpent")
    @Serializable
    data class ManaOfColorSpent(
        val color: Color,
        val payment: ManaPayment = ManaPayment.CAST,
        val fixedColor: Boolean = false,
    ) : DynamicAmount {
        override val description: String = (if (fixedColor) "the amount of {${color.symbol}}"
            else "the amount of ${color.displayName.lowercase()} mana") + " spent ${payment.describe(cast = "to cast this")}"

        override fun applyTextReplacement(replacer: TextReplacer): DynamicAmount {
            val newColor = if (fixedColor) color else replacer.replaceColor(color)
            return if (newColor != color) copy(color = newColor) else this
        }
    }

    /**
     * The amount of mana from snow sources spent to cast the current spell — the "{S} spent" of
     * CR 107.4h, which counts snow mana spent on *any* part of the cost, not only on `{S}` pips.
     * Berg Strider's "if {S} was spent to cast this spell" is `Compare(SnowManaSpent, GTE, 1)`;
     * "for each {S} spent" reads it directly.
     *
     * Like [ManaSpentFromSubtype] it reads the source entity's recorded payment, so it resolves
     * while the spell is on the stack and as the permanent's enters ability resolves; a permanent
     * put onto the battlefield without being cast spent no mana, so this is 0 for it.
     */
    @SerialName("SnowManaSpent")
    @Serializable
    data object SnowManaSpent : DynamicAmount {
        override val description: String = "the amount of {S} spent to cast this"
    }

    /**
     * The number of distinct *colors* of mana spent to cast the source spell (0–5).
     *
     * Backs the **Converge** ability word — "Converge — … for each color of mana spent to
     * cast it" — and the classic **Sunburst** counter rule. Counts how many of the five
     * colored buckets (W/U/B/R/G) recorded on the spell's stack object are non-zero; colorless
     * is not a color (CR 105.1) and never contributes. As with [TotalManaSpent], mana spent on
     * the `{X}` portion is already folded into those buckets, so it counts here too.
     *
     * Evaluated against the source entity's recorded payment, so it resolves correctly whether
     * read while the spell is still on the stack or as the permanent enters (the dominant use:
     * feeding `ReplacementEffect.EntersWithDynamicCounters`). A permanent put onto the
     * battlefield without being cast spent no mana, so this is 0 for it.
     *
     * `payment = ACTIVATION` instead reads the independently saved payment of the resolving
     * activated ability, never the source's cast record — Paragon of Modernity's "if exactly three
     * colors of mana were spent to activate this ability". A triggered ability recorded no
     * payment, so it reads 0 there.
     */
    @SerialName("DistinctColorsManaSpent")
    @Serializable
    data class DistinctColorsManaSpent(
        val payment: ManaPayment = ManaPayment.CAST,
    ) : DynamicAmount {
        override val description: String = "the number of colors of mana spent ${payment.describe(cast = "to cast this spell")}"
    }

    /**
     * A player's **devotion** to one or more colors (CR 700.5): the number of mana symbols of
     * [colors] among the mana costs of permanents that [player] controls. A single-element list
     * is devotion to one color ("your devotion to red"); several colors give devotion to that
     * combination ("your devotion to white and black"), where a symbol that is any of the listed
     * colors is counted once.
     *
     * Every kind of mana symbol that carries a color contributes: a plain colored symbol, both
     * halves of a two-color hybrid ({W/U} adds to both white and blue devotion), a monocolored
     * "twobrid" ({2/B} is a black symbol), and a Phyrexian symbol ({B/P} is a black symbol).
     * Generic, colorless ({C}), and {X} symbols never contribute. Face-down permanents have no
     * mana cost and contribute 0 (CR 711.4). Reads the controller via projected state so
     * control-changing effects are honored.
     *
     * Used by "draw cards equal to your devotion to red" / "gain life equal to your devotion to
     * white" payoffs (Clive, Ifrit's Dominant).
     *
     * [ofChosenColor] adds the color chosen earlier in the same resolution (`EffectContext.chosenColor`
     * — set by a wrapping `ChooseColorThenEffect`, or by [com.wingedsheep.sdk.scripting.effects.AddManaOfChoiceEffect]
     * while it sizes the mana of the color just picked) to [colors]: "Choose a color. Add an amount of
     * mana of that color equal to your devotion to that color" (Nykthos, Shrine to Nyx; Nyx Lotus) is
     * `AddManaOfChoiceEffect(AnyColor, DevotionTo(emptyList(), ofChosenColor = true))`. With no color
     * chosen in context it contributes nothing; the mana auto-payer sizes such an ability once per color. Same reading of the context color as `ManaColorSet.ExceptChosenColor`.
     */
    @SerialName("DevotionTo")
    @Serializable
    data class DevotionTo(
        val colors: List<Color>,
        val player: Player = Player.You,
        val ofChosenColor: Boolean = false,
    ) : DynamicAmount {
        override val description: String = buildString {
            append(if (player == Player.You) "your" else player.possessive)
            append(" devotion to ")
            val names = colors.map { it.displayName.lowercase() } + listOfNotNull("that color".takeIf { ofChosenColor })
            append(names.joinToString(" and "))
        }

        override fun applyTextReplacement(replacer: TextReplacer): DynamicAmount {
            val newColors = colors.replaceColorWords(replacer)
            return if (newColors != colors) copy(colors = newColors) else this
        }
    }

    /**
     * The number of colors (0–5) in [player]'s commanders' color identity — the union of the color
     * identities of all their commanders, so a Partner / Background pair counts both (CR 903.4).
     * War Room's "pay life equal to the number of colors in your commanders' color identity" is
     * `Costs.PayLife(DynamicAmounts.commanderColorIdentityCount())`. A colorless commander counts 0.
     *
     * With no commander the quality is undefined (CR 903.4f): it reads 0 as an effect amount
     * ("that part of the ability won't do anything"), and a *cost* priced from it is unpayable —
     * War Room's draw can't be activated at all.
     *
     * Not [EntityNumericProperty.ColorCount] (one object's current colors) nor an
     * `AggregateBattlefield` distinct-colors count (colors among permanents): a commander's color
     * identity is fixed before the game begins (CR 903.4a) and read from its card, wherever it is.
     */
    @SerialName("CommanderColorIdentityCount")
    @Serializable
    data class CommanderColorIdentityCount(val player: Player = Player.You) : DynamicAmount {
        override val description: String =
            "the number of colors in ${player.possessive} commanders' color identity"
    }

    /** A commander remains designated in every zone (CR 903.3). Neither the command zone
     * nor a battlefield maximum includes all of a player's commanders. */
    @SerialName("CommanderMaxManaValue")
    @Serializable
    data class CommanderMaxManaValue(val player: Player = Player.You) : DynamicAmount {
        override val description: String = "the greatest mana value among ${player.possessive} commanders"
    }

    /**
     * The sum of all of [player]'s command-zone casts across their commanders. Neither
     * CommanderColorIdentityCount (a pregame characteristic) nor a turn-limited spell
     * tally reads the per-card history used for commander tax.
     */
    @Serializable
    @SerialName("CommanderCastCount")
    data class CommanderCastCount(
        val player: Player = Player.You,
        val commander: EffectTarget.SingleEntity? = null,
    ) : DynamicAmount {
        override val description: String = if (commander == null)
            "the number of times ${player.description} cast a commander from the command zone this game"
        else "the number of times ${commander.description} has been cast from the command zone this game"
    }

    /**
     * Reference to a stored variable by name.
     * Used for effects that need to reference a previously computed/stored value.
     * Example: Scapeshift stores "sacrificedCount" and SearchLibrary reads it.
     */
    @SerialName("VariableReference")
    @Serializable
    data class VariableReference(val variableName: String) : DynamicAmount {
        // Pipeline keys are generated names, never card text: render the value in words.
        override val description: String =
            if (variableName.endsWith("_count")) "the number of those cards" else "that much"
    }

    /**
     * Mana value of a card stored in a named collection.
     * Reads the first card from the stored collection and returns its mana value.
     * Used for effects like Erratic Explosion: "damage equal to that card's mana value".
     */
    @SerialName("StoredCardManaValue")
    @Serializable
    data class StoredCardManaValue(val collectionName: String) : DynamicAmount {
        override val description: String = "the mana value of that card"
    }

    /**
     * Number of *distinct* entities across several named pipeline collections.
     *
     * Each listed collection is unioned and de-duplicated by entity id, then the size of the
     * union is returned. Use this for "did you affect N *different* objects" payoffs where the
     * same object may have been selected in more than one pipeline step — e.g. Call the Spirit
     * Dragons puts a +1/+1 counter on a Dragon you control of each color (one selection per
     * color) and wins if five *different* Dragons received counters, even though a multicolored
     * Dragon could have been chosen for two colors.
     */
    @SerialName("DistinctEntitiesInCollections")
    @Serializable
    data class DistinctEntitiesInCollections(val collections: List<String>) : DynamicAmount {
        override val description: String = "the number of distinct selected permanents"
    }

    /**
     * Number of distinct *card types* among the cards in the named pipeline collections (the
     * union of every collection, de-duplicated by card type). An artifact creature contributes
     * both "artifact" and "creature". Cards are read by entity id, so the value is correct even
     * after the collection has been moved to another zone — e.g. after being discarded into a
     * graveyard.
     *
     * Used for "draw a card for each card type among cards discarded this way" (Kefka, Court Mage):
     * multiple players each discard into a separate collection and the payoff counts distinct card
     * types across all of them. This is the collection-scoped sibling of
     * [ContextPropertyKey.LINKED_EXILE_DISTINCT_CARD_TYPE_COUNT] (which reads linked-exile cards)
     * and of [SpellsCastThisTurn] with `countDistinctCardTypes = true` (which reads cast history).
     */
    @SerialName("DistinctCardTypesInCollections")
    @Serializable
    data class DistinctCardTypesInCollections(val collections: List<String>) : DynamicAmount {
        override val description: String = "the number of card types among those cards"
    }

    /**
     * Number of distinct *names* among the cards in the named pipeline collections (the union of
     * every collection, de-duplicated by card name). Cards are read by entity id, so the value
     * stays correct after the collection moved zones.
     *
     * "If you reveal three cards with different names" (Signal the Clans) is
     * `Compare(DistinctNamesInCollections(found), GTE, 3)`: fewer than three cards found, or two
     * sharing a name, both leave the count below three.
     *
     * Siblings: [DistinctEntitiesInCollections] de-duplicates by entity id (two copies of one card
     * count twice) and [DistinctCardTypesInCollections] by card type (one card can count several
     * times) — neither key is a name, and a card contributes exactly one name.
     */
    @SerialName("DistinctNamesInCollections")
    @Serializable
    data class DistinctNamesInCollections(val collections: List<String>) : DynamicAmount {
        override val description: String = "the number of different names among those cards"
    }

    /**
     * How many times [player] is recorded in the pipeline collection [collectionName] — the read
     * side of a tally kept by [com.wingedsheep.sdk.scripting.effects.StorePlayerEffect] with `times`
     * set, which appends a player once per unit ("for each 1 life they paid this way"). Inside a
     * per-player loop the default [Player.You] is the iterated player, so the pipeline verb
     * `forEachPlayer(Each) { run(CreateToken(count = tallyIn(paid))) }` gives every player their own
     * count (Plague of Vermin). The loop must keep the tally readable — `forEachPlayer { }` names
     * every pre-loop collection in `IterationSpace.Players.readsCollections`; a bare `ForEachPlayer`
     * wipes them, and the count reads 0. 0 when the collection is missing or never names the player.
     *
     * Siblings: `VariableReference("<name>_count")` is the collection's whole size, whoever it names,
     * and [DistinctEntitiesInCollections] collapses the duplicates a tally is made of.
     */
    @SerialName("TallyInCollection")
    @Serializable
    data class TallyInCollection(
        val collectionName: String,
        val player: Player = Player.You
    ) : DynamicAmount {
        override val description: String = "the number of times ${player.description} was noted"
    }

    /**
     * Sum of a per-card [measure] over *every* card in a named pipeline collection — by default
     * their mana values (CR 202.3).
     *
     * Unlike [StoredCardManaValue] (which reads only the first card), this totals [measure] over
     * all cards stored under [collectionName]. Cards are read by entity id, so the value is
     * correct even after the collection has been moved to another zone (e.g. milled into the
     * graveyard). Used for "you mill X cards… that player loses life equal to the total mana value
     * of those cards" (Palantír of Orthanc), and with [CardMeasure.ColoredManaSymbols] for chroma
     * over a chosen pile — "you gain 2 life for each green mana symbol in those cards' mana costs"
     * (Phosphorescent Feast), "for each blue mana symbol in the mana costs of the revealed cards"
     * (Sanity Grinding).
     *
     * The measure is the same per-card rule every other [CardMeasure] reader uses, so it sums;
     * [CardMeasure.DistinctCardTypes] summed is a per-card total, not the union — "card types among
     * them" is [DistinctCardTypesInCollections].
     */
    @SerialName("SumOfCollection")
    @Serializable
    data class SumOfCollection(
        val collectionName: String,
        val measure: CardMeasure = CardMeasure.ManaValue,
    ) : DynamicAmount {
        override val description: String = when (measure) {
            CardMeasure.ManaValue -> "the total mana value of the $collectionName cards"
            CardMeasure.Power -> "the total power of the $collectionName cards"
            CardMeasure.Toughness -> "the total toughness of the $collectionName cards"
            is CardMeasure.ColoredManaSymbols ->
                "the number of ${measure.unitLabel} in the mana costs of the $collectionName cards"
            CardMeasure.DistinctCardTypes ->
                "the sum of each $collectionName card's number of card types"
        }

        override fun applyTextReplacement(replacer: TextReplacer): DynamicAmount {
            val newMeasure = measure.applyTextReplacement(replacer)
            return if (newMeasure !== measure) copy(measure = newMeasure) else this
        }
    }

    // =========================================================================
    // Math Operations - Composable arithmetic on DynamicAmounts
    // =========================================================================

    /**
     * Add two dynamic amounts.
     * Example: Add(Fixed(2), CreaturesYouControl) = "2 + creatures you control"
     */
    @SerialName("Add")
    @Serializable
    data class Add(val left: DynamicAmount, val right: DynamicAmount) : DynamicAmount {
        override val description: String = "(${left.description} + ${right.description})"
        override fun applyTextReplacement(replacer: TextReplacer): DynamicAmount {
            val newLeft = left.applyTextReplacement(replacer)
            val newRight = right.applyTextReplacement(replacer)
            return if (newLeft !== left || newRight !== right) copy(left = newLeft, right = newRight) else this
        }
    }

    /**
     * Subtract one dynamic amount from another.
     */
    @SerialName("Subtract")
    @Serializable
    data class Subtract(val left: DynamicAmount, val right: DynamicAmount) : DynamicAmount {
        override val description: String = "(${left.description} - ${right.description})"
        override fun applyTextReplacement(replacer: TextReplacer): DynamicAmount {
            val newLeft = left.applyTextReplacement(replacer)
            val newRight = right.applyTextReplacement(replacer)
            return if (newLeft !== left || newRight !== right) copy(left = newLeft, right = newRight) else this
        }
    }

    /**
     * Multiply a dynamic amount by a fixed multiplier.
     * Example: Multiply(AggregateBattlefield(Player.EachOpponent, GameObjectFilter.Creature.attacking()), 3)
     */
    @SerialName("Multiply")
    @Serializable
    data class Multiply(val amount: DynamicAmount, val multiplier: Int) : DynamicAmount {
        override val description: String = "$multiplier × ${amount.description}"
        override fun applyTextReplacement(replacer: TextReplacer): DynamicAmount {
            val newAmount = amount.applyTextReplacement(replacer)
            return if (newAmount !== amount) copy(amount = newAmount) else this
        }
    }

    /**
     * Raise a fixed [base] to the power of a dynamic [exponent] (`base^exponent`).
     * Example: `Power(base = 2, exponent = CastX)` — "draws 2ˣ cards" (Mathemagics).
     * A non-positive exponent yields `base^0 = 1` (since `2⁰ = 1`).
     */
    @SerialName("Power")
    @Serializable
    data class Power(val base: Int, val exponent: DynamicAmount) : DynamicAmount {
        override val description: String = "$base^${exponent.description}"
        override fun applyTextReplacement(replacer: TextReplacer): DynamicAmount {
            val newExponent = exponent.applyTextReplacement(replacer)
            return if (newExponent !== exponent) copy(exponent = newExponent) else this
        }
    }

    /**
     * Maximum of two amounts.
     */
    @SerialName("Max")
    @Serializable
    data class Max(val left: DynamicAmount, val right: DynamicAmount) : DynamicAmount {
        override val description: String = when {
            left is Fixed && left.amount == 0 -> "${right.description} (if positive)"
            right is Fixed && right.amount == 0 -> "${left.description} (if positive)"
            else -> "max(${left.description}, ${right.description})"
        }
        override fun applyTextReplacement(replacer: TextReplacer): DynamicAmount {
            val newLeft = left.applyTextReplacement(replacer)
            val newRight = right.applyTextReplacement(replacer)
            return if (newLeft !== left || newRight !== right) copy(left = newLeft, right = newRight) else this
        }
    }

    /**
     * Minimum of two amounts.
     */
    @SerialName("Min")
    @Serializable
    data class Min(val left: DynamicAmount, val right: DynamicAmount) : DynamicAmount {
        override val description: String = "min(${left.description}, ${right.description})"
        override fun applyTextReplacement(replacer: TextReplacer): DynamicAmount {
            val newLeft = left.applyTextReplacement(replacer)
            val newRight = right.applyTextReplacement(replacer)
            return if (newLeft !== left || newRight !== right) copy(left = newLeft, right = newRight) else this
        }
    }

    /**
     * Conditional amount: evaluates to one of two amounts based on a condition.
     * Example: "2 if enchanted creature is a Wizard, otherwise 1"
     */
    @SerialName("Conditional")
    @Serializable
    data class Conditional(
        val condition: Condition,
        val ifTrue: DynamicAmount,
        val ifFalse: DynamicAmount
    ) : DynamicAmount {
        override val description: String = "${ifTrue.description} ${condition.description}, otherwise ${ifFalse.description}"
        override fun applyTextReplacement(replacer: TextReplacer): DynamicAmount {
            val newCondition = condition.applyTextReplacement(replacer)
            val newIfTrue = ifTrue.applyTextReplacement(replacer)
            val newIfFalse = ifFalse.applyTextReplacement(replacer)
            return if (newCondition !== condition || newIfTrue !== ifTrue || newIfFalse !== ifFalse)
                copy(condition = newCondition, ifTrue = newIfTrue, ifFalse = newIfFalse) else this
        }
    }

    /**
     * How many players are in [scope] — "for each opponent", "for each other player", "the number
     * of players in the game". Counts only players still in the game (CR 800.4a: a player who
     * leaves is no longer a player), so a pod that shrinks mid-game reports the live number.
     *
     * The unconditional sibling of [CountPlayersWith]; reach for that one when the count is
     * qualified ("each opponent **who has one or fewer cards in hand**"). Its main use is as a
     * [com.wingedsheep.sdk.scripting.targets.TargetObject.dynamicMaxCount]: paired with
     * `optional = true` and `differentControllers = true` it spells "for each other player, ... up
     * to one target creature that player controls" (Kaya, Spirits' Justice), where the scope names
     * how many players may be hit and the other two flags cap it at one each.
     *
     * [Player.EachOpponent] (the default) counts your opponents; [Player.EachOtherPlayer] counts every
     * other player, teammates included (the two differ only in team games, CR 102.3); [Player.Each]
     * counts the whole table including you.
     */
    @SerialName("PlayerCount")
    @Serializable
    data class PlayerCount(val scope: Player = Player.EachOpponent, val lost: Boolean = false) : DynamicAmount {
        override val description: String = if (lost) "the number of players who lost the game" else when (scope) {
            Player.EachOpponent -> "the number of opponents"
            Player.Each -> "the number of players"
            Player.EachOtherPlayer -> "the number of other players"
            Player.EachTeammate -> "the number of your teammates"
            else -> "the number of ${scope.description}"
        }
    }

    /**
     * Count of players in [scope] for whom [condition] evaluates to true.
     *
     * The condition is evaluated with the context's controllerId rebound to each candidate
     * player in turn, so `Player.You` inside the condition refers to the player being tested.
     * Used for effects like "draw an additional card for each opponent who has one or fewer
     * cards in hand" (Bandit's Talent, level 3).
     */
    @SerialName("CountPlayersWith")
    @Serializable
    data class CountPlayersWith(
        val scope: Player,
        val condition: Condition
    ) : DynamicAmount {
        override val description: String = "the number of ${scope.description} for whom ${condition.description}"
        override fun applyTextReplacement(replacer: TextReplacer): DynamicAmount {
            val newCondition = condition.applyTextReplacement(replacer)
            return if (newCondition !== condition) copy(condition = newCondition) else this
        }
    }

    // =========================================================================
    // Zone-based Counting — generic counting primitives
    // =========================================================================

    /** Count matching cards above or below a current object in its graveyard. */
    @Serializable
    @SerialName("GraveyardRelativeCount")
    data class GraveyardRelativeCount(
        val entity: EffectTarget.SingleEntity,
        val above: Boolean,
        val filter: GameObjectFilter = GameObjectFilter.Any,
    ) : DynamicAmount, ReadsGraveyardOrder {
        override val description: String = "the number of ${pluralize(filter.description)} ${if (above) "above" else "below"} ${entity.description} in its graveyard"
        override fun applyTextReplacement(replacer: TextReplacer): DynamicAmount {
            val replaced = filter.applyTextReplacement(replacer)
            return if (replaced !== filter) copy(filter = replaced) else this
        }
    }

    /** Common inputs for counting or measuring objects. The battlefield uses projected control. */
    @Serializable
    sealed interface Aggregate : DynamicAmount {
        val player: Player
        val filter: GameObjectFilter
        val aggregation: Aggregation
        val property: CardNumericProperty?
        val measure: CardMeasure?
    }

    /**
     * The number of unlocked doors among Rooms controlled by [player] (CR 709.5). A Room
     * permanent contributes one per unlocked door face, so a Room with both doors unlocked
     * counts as two.
     *
     * With [distinctNames] = true, counts the distinct printed names among those unlocked
     * door faces instead of the raw total — the "different names among unlocked doors" shape
     * (Promising Stairs). This reads per-face door state, which no entity-level aggregate
     * ([AggregateBattlefield]) can see, since a single Room entity carries two faces.
     *
     * Feeds the standard [Compare] machinery: pair with `ComparisonOperator.GTE` for
     * "two or more unlocked doors" gating (Rampaging Soulrager) or a [WinGameEffect]-gated
     * "eight or more different names" (Promising Stairs), and use it directly as a count
     * (Misty Salon's X/X token).
     */
    @SerialName("UnlockedDoors")
    @Serializable
    data class UnlockedDoors(
        val player: Player = Player.You,
        val distinctNames: Boolean = false,
    ) : DynamicAmount {
        override val description: String = buildString {
            append("the number of ")
            append(if (distinctNames) "different names among unlocked doors of Rooms " else "unlocked doors among Rooms ")
            append(if (player == Player.You) "you control" else "${player.description} controls")
        }
    }

    /**
     * Generic battlefield aggregation primitive.
     * Queries permanents on the battlefield, filters them, optionally maps to a numeric
     * property, and applies an aggregation function.
     *
     * This unifies counting, max, min, and sum operations over battlefield entities:
     *
     * ```kotlin
     * // Count creatures you control
     * AggregateBattlefield(Player.You, GameObjectFilter.Creature)
     *
     * // Greatest mana value among permanents you control (Rush of Knowledge)
     * AggregateBattlefield(Player.You, aggregation = Aggregation.MAX, property = CardNumericProperty.MANA_VALUE)
     *
     * // Greatest power among creatures you control
     * AggregateBattlefield(Player.You, GameObjectFilter.Creature, Aggregation.MAX, CardNumericProperty.POWER)
     * ```
     *
     * Prefer using the fluent DSL via [DynamicAmounts.battlefield] rather than constructing directly.
     *
     * @param player Whose permanents to query
     * @param filter Filter for which permanents to include
     * @param aggregation How to aggregate (COUNT, MAX, MIN, SUM)
     * @param property Which numeric property to aggregate (ignored for COUNT)
     * @param counterType When set together with [Aggregation.SUM] (or MAX/MIN), the value aggregated
     *   per matched permanent is the count of this kind of counter on it, rather than [property].
     *   This expresses "the total number of <kind> counters among <filter> you control" — e.g. Tom
     *   Bombadil's "four or more lore counters among Sagas you control". Takes precedence over
     *   [property] when both are present.
     * @param excludeTriggeringEntity Leave the trigger's *triggering entity* out of the tally — the
     *   "other" of "Whenever a Forest you control enters, if you control at least five other
     *   Forests" (Roiling Canopy), where "other" is relative to the permanent that entered rather
     *   than to the ability's source. Distinct from [excludeSelf] because the two differ whenever
     *   the source isn't the thing that triggered it. Counting the whole group against one more
     *   is not equivalent: it breaks once the entering permanent leaves (or stops matching) before
     *   the intervening "if" is rechecked on resolution. Has no effect outside a trigger context.
     * @param measure A printed per-permanent measure that takes its own parameters, which the
     *   [CardNumericProperty] enum can't carry — the battlefield twin of [AggregateZone.measure].
     *   **Chroma over permanents** — "the number of green mana symbols in the mana costs of
     *   permanents you control" (Primalcrux) — is `SUM` over [CardMeasure.ColoredManaSymbols].
     *   A face-down permanent has no mana cost and weighs 0. Unlike [DevotionTo] it never adds a
     *   devotion bonus (Altar of the Pantheon raises devotion, not chroma). When set it replaces
     *   [property] for `SUM` / `MAX` / `MIN` ([counterType] still wins); other aggregations ignore it.
     */
    @SerialName("AggregateBattlefield")
    @Serializable
    data class AggregateBattlefield(
        override val player: Player,
        override val filter: GameObjectFilter = GameObjectFilter.Companion.Any,
        override val aggregation: Aggregation = Aggregation.COUNT,
        override val property: CardNumericProperty? = null,
        val excludeSelf: Boolean = false,
        val counterType: CounterType? = null,
        val excludeTriggeringEntity: Boolean = false,
        override val measure: CardMeasure? = null,
        /** Limit the aggregation to selected permanents, before a move changes their characteristics. */
        val withinCollection: String? = null
    ) : Aggregate {
        override fun applyTextReplacement(replacer: TextReplacer): DynamicAmount {
            val newFilter = filter.applyTextReplacement(replacer)
            val newMeasure = measure?.applyTextReplacement(replacer)
            return if (newFilter !== filter || newMeasure !== measure)
                copy(filter = newFilter, measure = newMeasure) else this
        }
        override val description: String = buildString {
            when (aggregation) {
                Aggregation.COUNT -> {
                    append("the number of ")
                    if (excludeSelf || excludeTriggeringEntity) append("other ")
                    append(pluralize(filter.description))
                }
                Aggregation.MAX -> {
                    append("the greatest ${measure?.unitLabel ?: property?.description ?: "value"} among ")
                    if (excludeSelf || excludeTriggeringEntity) append("other ")
                    append(pluralize(filter.description))
                }
                Aggregation.MIN -> {
                    append("the least ${measure?.unitLabel ?: property?.description ?: "value"} among ")
                    if (excludeSelf || excludeTriggeringEntity) append("other ")
                    append(pluralize(filter.description))
                }
                Aggregation.SUM -> if (counterType == null && measure is CardMeasure.ColoredManaSymbols) {
                    append("the number of ${measure.unitLabel} in the mana costs of ")
                    if (excludeSelf || excludeTriggeringEntity) append("other ")
                    // A bare Any filter on the battlefield is "permanents", chroma's printed noun.
                    val noun = pluralize(filter.description)
                    append(if (filter == GameObjectFilter.Companion.Any) noun.replaceFirst("cards", "permanents") else noun)
                } else {
                    val what = counterType?.let { "${it.printed} counters" }
                        ?: measure?.unitLabel ?: (property?.description ?: "value")
                    append("the total $what ")
                    append(if (counterType != null) "among " else "of ")
                    if (excludeSelf || excludeTriggeringEntity) append("other ")
                    append(pluralize(filter.description))
                }
                Aggregation.DISTINCT_TYPES -> {
                    append("the number of card types among ")
                    if (excludeSelf || excludeTriggeringEntity) append("other ")
                    append(pluralize(filter.description))
                }
                Aggregation.DISTINCT_PERMANENT_TYPES -> {
                    append("the number of permanent types among ")
                    if (excludeSelf || excludeTriggeringEntity) append("other ")
                    append(pluralize(filter.description))
                }
                Aggregation.DISTINCT_COLORS -> {
                    append("the number of colors among ")
                    if (excludeSelf || excludeTriggeringEntity) append("other ")
                    append(pluralize(filter.description))
                }
                Aggregation.DISTINCT_COLOR_PAIRS -> {
                    append("the number of different color pairs among ")
                    if (excludeSelf || excludeTriggeringEntity) append("other ")
                    append(pluralize(filter.description))
                }
                Aggregation.DISTINCT_NAMES -> {
                    append("the number of differently named ")
                    if (excludeSelf || excludeTriggeringEntity) append("other ")
                    append(pluralize(filter.description))
                }
                Aggregation.DISTINCT_BASIC_LAND_SUBTYPES -> {
                    append("the number of basic land types among ")
                    if (excludeSelf || excludeTriggeringEntity) append("other ")
                    append(pluralize(filter.description))
                }
                Aggregation.DISTINCT_PLANESWALKER_SUBTYPES -> {
                    append("the number of planeswalker types among ")
                    if (excludeSelf || excludeTriggeringEntity) append("other ")
                    append(pluralize(filter.description))
                }
                Aggregation.DISTINCT_CREATURE_TYPES -> {
                    append("the number of creature types among ")
                    if (excludeSelf || excludeTriggeringEntity) append("other ")
                    append(pluralize(filter.description))
                }
                Aggregation.DISTINCT_COUNTER_TYPES -> {
                    append("the number of different kinds of counters among ")
                    if (excludeSelf || excludeTriggeringEntity) append("other ")
                    append(pluralize(filter.description))
                }
                Aggregation.DISTINCT_VALUES -> {
                    append("the number of different ${property?.description ?: "value"} among ")
                    if (excludeSelf || excludeTriggeringEntity) append("other ")
                    append(pluralize(filter.description))
                }
                Aggregation.DISTINCT_MANA_COSTS -> {
                    append("the number of different mana costs among ")
                    if (excludeSelf || excludeTriggeringEntity) append("other ")
                    append(pluralize(filter.description))
                }
                Aggregation.LARGEST_SAME_NAME_GROUP -> {
                    append("the greatest number of ")
                    if (excludeSelf || excludeTriggeringEntity) append("other ")
                    append("same-named ")
                    append(pluralize(filter.description))
                }
            }
            append(" ")
            when (player) {
                Player.You -> append("you control")
                Player.TargetOpponent -> append("${player.description} controls")
                Player.Each -> append("on the battlefield")
                else -> append("${player.description} controls")
            }
        }
    }

    /**
     * The largest value [inner] takes when measured **once per player** in [players] — Oracle's
     * "the greatest number of X a player controls / an opponent controls / has".
     *
     * ### Why this is a wrapper and not another [Aggregation]
     *
     * [AggregateBattlefield] and [AggregateZone] already aggregate, but they aggregate *over
     * permanents*: `resolveUnifiedPlayerIds` fans the player reference out and then flattens every
     * player's permanents into one list, so `AggregateBattlefield(Player.Each, Creature)` is the
     * table's **total** creature count and there is no per-player boundary left to take a maximum
     * across. The missing axis is a second, outer aggregation keyed on the player — which is a
     * different shape from an inner one, not another `Aggregation` constant.
     *
     * Making it a wrapper over an arbitrary [DynamicAmount] rather than a fourth field on
     * `AggregateBattlefield` also keeps it usable for the sibling wordings the same sentence takes
     * in other zones and off the battlefield entirely: "the greatest number of cards an opponent
     * has drawn this turn" (Thought Sponge) is this around a [TurnTracking], and "the greatest
     * number of artifacts an opponent controls" (Cavern-Hoard Dragon) is this around an
     * `AggregateBattlefield` with a different filter.
     *
     * ### The inner amount is evaluated *as* each player
     *
     * Each iteration rebinds the resolution context's controller to the player being measured, so
     * [Player.You] inside [inner] means that player — the same rebinding
     * [com.wingedsheep.sdk.dsl.Effects.ForEachPlayer] does. Write [inner] from that player's point
     * of view (`GameObjectFilter.Creature` counted for `Player.You`), never with an outward
     * reference such as `Player.AnOpponent`, which would measure the same set every iteration.
     *
     * An empty [players] set evaluates to 0, which is the right floor for every counting wording:
     * "the greatest number of creatures a player controls" with no players left is not a card
     * state that arises, and 0 keeps a caller such as
     * [com.wingedsheep.sdk.scripting.EntersWithDynamicCounters] total.
     *
     * @param players Which players to measure, one at a time. [Player.Each] for "a player",
     *   [Player.EachOpponent] for "an opponent".
     * @param inner The per-player amount, written from the measured player's own perspective.
     */
    @SerialName("GreatestAmongPlayers")
    @Serializable
    data class GreatestAmongPlayers(
        val players: Player = Player.Each,
        val inner: DynamicAmount,
    ) : DynamicAmount {
        override val description: String =
            "the greatest ${inner.description} among ${
                when (players) {
                    Player.EachOpponent -> "your opponents"
                    Player.EachAttackedPlayer -> "the players being attacked"
                    else -> "all players"
                }
            }"

        override fun applyTextReplacement(replacer: TextReplacer): DynamicAmount {
            val newInner = inner.applyTextReplacement(replacer)
            return if (newInner !== inner) copy(inner = newInner) else this
        }
    }

    /**
     * The smallest value [inner] takes when measured **once per player** in [players] — Oracle's
     * "the number of lands controlled by the player who controls the fewest" (Balance). The
     * minimum twin of [GreatestAmongPlayers], with the same per-player rebinding: [Player.You]
     * inside [inner] is the player being measured, so write [inner] from that player's side.
     *
     * An empty [players] set evaluates to 0.
     *
     * @param players Which players to measure, one at a time. [Player.Each] for "a player".
     * @param inner The per-player amount, written from the measured player's own perspective.
     */
    @SerialName("LeastAmongPlayers")
    @Serializable
    data class LeastAmongPlayers(
        val players: Player = Player.Each,
        val inner: DynamicAmount,
    ) : DynamicAmount {
        override val description: String =
            "the least ${inner.description} among ${
                if (players == Player.EachOpponent) "your opponents" else "all players"
            }"

        override fun applyTextReplacement(replacer: TextReplacer): DynamicAmount {
            val newInner = inner.applyTextReplacement(replacer)
            return if (newInner !== inner) copy(inner = newInner) else this
        }
    }

    /**
     * Generic zone aggregation primitive.
     * Queries cards in a player's zone, filters them, optionally maps to a numeric
     * property, and applies an aggregation function.
     *
     * This is the zone-generic equivalent of [AggregateBattlefield], for non-battlefield zones
     * like graveyard, hand, library, and exile.
     *
     * ```kotlin
     * // Greatest mana value among cards in your graveyard (Wick's Patrol)
     * AggregateZone(Player.You, Zone.GRAVEYARD, aggregation = Aggregation.MAX, property = CardNumericProperty.MANA_VALUE)
     *
     * // Count creature cards in your graveyard
     * AggregateZone(Player.You, Zone.GRAVEYARD, GameObjectFilter.Creature)
     * ```
     *
     * Prefer using the fluent DSL via [DynamicAmounts.zone] rather than constructing directly.
     *
     * @param player Whose zone to query
     * @param zone Which zone to query (should not be BATTLEFIELD — use AggregateBattlefield for that)
     * @param filter Filter for which cards to include
     * @param aggregation How to aggregate (COUNT, MAX, MIN, SUM)
     * @param property Which numeric property to aggregate (ignored for COUNT)
     * @param measure A printed per-card measure that takes its own parameters, which the
     *   [CardNumericProperty] enum can't carry — "the number of black mana symbols in the mana
     *   costs of cards in your graveyard" (Umbra Stalker's chroma) is `SUM` over
     *   [CardMeasure.ColoredManaSymbols]. Read off each card's printed characteristics by the same
     *   rule the graveyard-total costs use, so a hybrid or Phyrexian pip counts for its colour(s).
     *   When set it replaces [property] for `SUM` / `MAX` / `MIN`; the other aggregations ignore it.
     */
    @SerialName("AggregateZone")
    @Serializable
    data class AggregateZone(
        override val player: Player,
        val zone: Zone,
        override val filter: GameObjectFilter = GameObjectFilter.Companion.Any,
        override val aggregation: Aggregation = Aggregation.COUNT,
        override val property: CardNumericProperty? = null,
        override val measure: CardMeasure? = null
    ) : Aggregate {
        init {
            require(zone != Zone.BATTLEFIELD) { "Use AggregateBattlefield for battlefield objects" }
        }

        override fun applyTextReplacement(replacer: TextReplacer): DynamicAmount {
            val newFilter = filter.applyTextReplacement(replacer)
            val newMeasure = measure?.applyTextReplacement(replacer)
            return if (newFilter !== filter || newMeasure !== measure)
                copy(filter = newFilter, measure = newMeasure) else this
        }
        override val description: String = buildString {
            when (aggregation) {
                Aggregation.COUNT -> {
                    append("the number of ")
                    append(pluralize(filter.description))
                }
                Aggregation.MAX -> {
                    append("the greatest ${property?.description ?: "value"} among ")
                    append(pluralize(filter.description))
                }
                Aggregation.MIN -> {
                    append("the least ${property?.description ?: "value"} among ")
                    append(pluralize(filter.description))
                }
                Aggregation.SUM -> if (measure is CardMeasure.ColoredManaSymbols) {
                    append("the number of ${measure.unitLabel} in the mana costs of ")
                    append(pluralize(filter.description))
                } else if (measure != null) {
                    append("the total ${measure.unitLabel} of ")
                    append(pluralize(filter.description))
                } else {
                    append("the total ${property?.description ?: "value"} of ")
                    append(pluralize(filter.description))
                }
                Aggregation.DISTINCT_TYPES -> {
                    append("the number of card types among ")
                    append(pluralize(filter.description))
                }
                Aggregation.DISTINCT_PERMANENT_TYPES -> {
                    append("the number of permanent types among ")
                    append(pluralize(filter.description))
                }
                Aggregation.DISTINCT_COLORS -> {
                    append("the number of colors among ")
                    append(pluralize(filter.description))
                }
                Aggregation.DISTINCT_COLOR_PAIRS -> {
                    append("the number of different color pairs among ")
                    append(pluralize(filter.description))
                }
                Aggregation.DISTINCT_NAMES -> {
                    append("the number of differently named ")
                    append(pluralize(filter.description))
                }
                Aggregation.DISTINCT_BASIC_LAND_SUBTYPES -> {
                    append("the number of basic land types among ")
                    append(pluralize(filter.description))
                }
                Aggregation.DISTINCT_PLANESWALKER_SUBTYPES -> {
                    append("the number of planeswalker types among ")
                    append(pluralize(filter.description))
                }
                Aggregation.DISTINCT_CREATURE_TYPES -> {
                    append("the number of creature types among ")
                    append(pluralize(filter.description))
                }
                Aggregation.DISTINCT_COUNTER_TYPES -> {
                    append("the number of different kinds of counters among ")
                    append(pluralize(filter.description))
                }
                Aggregation.DISTINCT_VALUES -> {
                    append("the number of different ${property?.description ?: "value"} among ")
                    append(pluralize(filter.description))
                }
                Aggregation.DISTINCT_MANA_COSTS -> {
                    append("the number of different mana costs among ")
                    append(pluralize(filter.description))
                }
                Aggregation.LARGEST_SAME_NAME_GROUP -> {
                    append("the greatest number of same-named ")
                    append(pluralize(filter.description))
                }
            }
            append(" in ")
            append(player.possessive)
            append(" ")
            append(zone.noun)
        }
    }

    // =========================================================================
    // Entity Property — unified access to any entity's numeric property
    // =========================================================================

    /**
     * Read a numeric property from a referenced entity.
     * This is the unified replacement for TargetPower, TargetManaValue, CountersOnTarget,
     * SourcePower, SacrificedPermanentPower, CountersOnSelf, etc.
     *
     * Examples:
     * ```kotlin
     * EntityProperty(EffectTarget.Self, EntityNumericProperty.Power)        // SourcePower
     * EntityProperty(EffectTarget.ContextTarget(0), EntityNumericProperty.ManaValue) // TargetManaValue
     * EntityProperty(EffectTarget.SacrificedAsCost(), EntityNumericProperty.Power)  // SacrificedPermanentPower
     * EntityProperty(EffectTarget.Self, EntityNumericProperty.CounterCount(CounterType.PLUS_ONE_PLUS_ONE)) // CountersOnSelf
     * ```
     */
    @SerialName("EntityProperty")
    @Serializable
    data class EntityProperty(
        val entity: EffectTarget.SingleEntity,
        val numericProperty: EntityNumericProperty
    ) : DynamicAmount {
        override val description: String = when (numericProperty) {
            // Any permanent can carry counters, so its own aren't "on this creature".
            is EntityNumericProperty.CounterCount, EntityNumericProperty.CounterKindCount ->
                "${numericProperty.description} on " +
                    if (entity == EffectTarget.Self) DEFAULT_SELF_NOUN else entity.description
            else -> "${entity.description}'s ${numericProperty.description}"
        }

        override fun applyTextReplacement(replacer: TextReplacer): DynamicAmount {
            val newNumericProperty = numericProperty.applyTextReplacement(replacer)
            return if (newNumericProperty !== numericProperty) copy(numericProperty = newNumericProperty) else this
        }
    }

    // =========================================================================
    // Station (CR 702.184)
    // =========================================================================

    /**
     * The number of charge counters a Station ability puts on its permanent: the power of the
     * creature tapped to pay the station cost (CR 702.184a — "equal to the tapped creature's
     * power").
     *
     * This is *not* a plain `EntityProperty(TappedAsCost(0), Power)` because Station carries a
     * rules twist that read does not: CR 702.184c lets a static ability change *which*
     * characteristic is counted. Tapestry Warden ("Each creature you control with toughness
     * greater than its power stations permanents using its toughness rather than its power")
     * substitutes toughness for power. Modelling the station amount as its own node keeps that
     * substitution scoped to station abilities — an unrelated "tap a creature: do X equal to its
     * power" ability that uses `EntityProperty(TappedAsCost(0), Power)` is left untouched.
     *
     * Like the generic tapped-as-cost read, it resolves with last-known information: if the tapped
     * creature has left the battlefield between cost payment and resolution it uses the snapshot
     * captured at cost-pay time (CR 113.7a). Reads the first creature tapped for the cost.
     *
     * Emitted by the `station()` card-DSL helper; do not hand-author.
     */
    @SerialName("StationCharge")
    @Serializable
    data object StationCharge : DynamicAmount {
        override val description: String = "the tapped creature's power"
    }

    // =========================================================================
    // Division
    // =========================================================================

    /**
     * Divide one dynamic amount by another, with configurable rounding.
     * Used for "lose half your life, rounded up" (Divide(LifeTotal, Fixed(2), roundUp=true)).
     */
    @SerialName("Divide")
    @Serializable
    data class Divide(
        val numerator: DynamicAmount,
        val denominator: DynamicAmount,
        val roundUp: Boolean = true
    ) : DynamicAmount {
        // "half that much (rounded down)" reads as the printed halving; other divisors stay symbolic.
        override val description: String =
            if (denominator == Fixed(2)) "half ${numerator.description} (rounded ${if (roundUp) "up" else "down"})"
            else "${numerator.description} / ${denominator.description}"
        override fun applyTextReplacement(replacer: TextReplacer): DynamicAmount {
            val newNumerator = numerator.applyTextReplacement(replacer)
            val newDenominator = denominator.applyTextReplacement(replacer)
            return if (newNumerator !== numerator || newDenominator !== denominator)
                copy(numerator = newNumerator, denominator = newDenominator) else this
        }
    }

    /**
     * Reads a per-player turn-tracking counter.
     *
     * Unifies CreaturesDiedThisTurn, NonTokenCreaturesDiedThisTurn, OpponentCreaturesExiledThisTurn,
     * OpponentsWhoLostLifeThisTurn, and DamageDealtToTargetPlayerThisTurn into a single parameterized variant.
     *
     * @param player Which player(s) to read the counter from. Use [Player.ContextPlayer] with a target
     *   index when the player comes from a targeting context (e.g., "damage dealt to target player").
     * @param tracker Which turn-tracking stat to read
     */
    @SerialName("TurnTracking")
    @Serializable
    data class TurnTracking(
        val player: Player,
        val tracker: TurnTracker,
        /** Match the final result, regardless of the die's number of sides. */
        val dieResult: Int? = null
    ) : DynamicAmount {
        init { require(dieResult == null || tracker == TurnTracker.DICE_ROLLED) }
        override val description: String = tracker.descriptionFor(player) +
            (dieResult?.let { " with result $it" } ?: "")
    }

    /**
     * Counts the spells a player has cast this turn, optionally filtered and optionally
     * excluding the currently-resolving spell itself.
     *
     * Reads the per-player `spellsCastThisTurnByPlayer` history (a list of [CastSpellRecord]
     * snapshots taken at cast time), so it counts spells regardless of where they are now —
     * the spell that triggered an ability is already recorded and counts unless [excludeSelf].
     *
     * - [filter] narrows to a spell characteristic captured at cast time (type, color, mana
     *   value). Face-down (Morph/Disguise) casts never match a non-empty filter. With
     *   [GameObjectFilter.Any] every cast counts.
     * - [excludeSelf] drops the resolving spell's own record (matched by its stack entity id
     *   against the evaluation context's source), for "the number of *other* spells you've
     *   cast this turn". It only has an effect when the source is itself the resolving spell.
     *
     * ```kotlin
     * // Thunder Salvo: "2 plus the number of other spells you've cast this turn"
     * DynamicAmount.Add(DynamicAmount.Fixed(2),
     *     DynamicAmount.SpellsCastThisTurn(Player.You, excludeSelf = true))
     *
     * // Magebane Lizard: "the number of noncreature spells they've cast this turn"
     * DynamicAmount.SpellsCastThisTurn(Player.TriggeringPlayer, GameObjectFilter.Noncreature)
     * ```
     *
     * @param player Whose cast history to count (summed when the ref resolves to several players)
     * @param filter Spell characteristics to match (default [GameObjectFilter.Any])
     * @param excludeSelf Exclude the resolving spell's own cast record (default false)
     * @param fromZone Restrict to spells cast from this zone, independently of [filter] (default any zone)
     * @param countDistinctCardTypes When true, instead of counting matching spells, count the
     *   *distinct card types* among them (April O'Neil, Hacktivist: "for each card type among
     *   spells you've cast this turn"). An artifact creature spell contributes both Artifact and
     *   Creature. Card types are unioned across every player resolved by [player].
     * @param beforeTriggeringSpell Count only the casts recorded *before* the triggering spell's own
     *   cast record — the "each other spell you've cast **before it** this turn" clause that Storm
     *   (CR 702.40a) and Thousand-Year Storm share. The triggering spell itself, and anything cast in
     *   response to the trigger while it waits on the stack, are both excluded, so the count is the
     *   spell's position in the turn's cast history rather than a resolution-time total. Unlike
     *   [excludeSelf] (which keys off the resolving *source*, so it is inert for a permanent's
     *   triggered ability) this keys off the triggering entity. A player whose history
     *   holds no record for the triggering spell contributes nothing.
     * @param aggregation What to work out from the matching spells, as on [AggregateZone]: their number
     *   ([Aggregation.COUNT]), or the total, greatest or least [property] among them (0 for no spells).
     *   Card types have [countDistinctCardTypes] instead.
     * @param property What a non-count [aggregation] reads. A cast record keeps only the mana value.
     */
    @SerialName("SpellsCastThisTurn")
    @Serializable
    data class SpellsCastThisTurn(
        val player: Player = Player.You,
        val filter: GameObjectFilter = GameObjectFilter.Any,
        val excludeSelf: Boolean = false,
        val fromZone: Zone? = null,
        val countDistinctCardTypes: Boolean = false,
        val beforeTriggeringSpell: Boolean = false,
        val aggregation: Aggregation = Aggregation.COUNT,
        val property: CardNumericProperty? = null
    ) : DynamicAmount {
        init {
            require(aggregation in setOf(Aggregation.COUNT, Aggregation.SUM, Aggregation.MAX, Aggregation.MIN)) {
                "SpellsCastThisTurn supports COUNT, SUM, MAX and MIN, not $aggregation"
            }
            if (aggregation == Aggregation.COUNT) require(property == null) { "A count reads no property" }
            else {
                require(property == CardNumericProperty.MANA_VALUE) { "Cast records keep only the mana value, not $property" }
                require(!countDistinctCardTypes) { "countDistinctCardTypes is a count of its own; leave aggregation at COUNT" }
            }
        }

        override fun applyTextReplacement(replacer: TextReplacer): DynamicAmount {
            val newFilter = filter.applyTextReplacement(replacer)
            return if (newFilter !== filter) copy(filter = newFilter) else this
        }
        override val description: String = buildString {
            append(when (aggregation) {
                Aggregation.MAX -> "the greatest ${property?.description} among "
                Aggregation.MIN -> "the least ${property?.description} among "
                Aggregation.SUM -> "the total ${property?.description} of "
                else -> "the number of "
            })
            if (countDistinctCardTypes) {
                append("card types among ")
                if (excludeSelf || beforeTriggeringSpell) append("other ")
                if (filter != GameObjectFilter.Any) append("${filter.description} ")
                append("spells")
            } else {
                if (excludeSelf || beforeTriggeringSpell) append("other ")
                if (filter == GameObjectFilter.Any) append("spells")
                else append("${filter.description} spells")
            }
            append(" ")
            when (player) {
                Player.You -> append("you've cast")
                else -> append("${player.description} has cast")
            }
            if (fromZone != null) append(" from ${fromZone.name.lowercase()}")
            if (beforeTriggeringSpell) append(" before it")
            append(" this turn")
        }
    }

    /**
     * How many distinct sources matching [sourceFilter] dealt damage to [player] this turn, each
     * judged as it stood **when it dealt the damage**. With [combatOnly] only combat damage counts —
     * "a player who was dealt combat damage by three or more Pirates this turn" (Admiral Beckett
     * Brass, read through `StatePredicate.ControllerMeets` so "you" is the target's controller), "if
     * an opponent was dealt combat damage by a legendary creature this turn" (Blitzball); without it
     * combat and noncombat damage both count — "if you've been dealt damage by two or more creatures
     * this turn" (Inferno Trap).
     *
     * A source that has since left the battlefield or stopped matching still counts as it was; one
     * that dealt combat damage more than once (double strike) counts once. The damage-time record
     * holds the source's controller, creature-ness, card types, legendary-ness, subtypes and name, so
     * [sourceFilter] may use `youControl()` / `opponentControls()`, `Creature`, `legendary()`,
     * `withSubtype(...)`, `named(...)`, `sourceItself()` and `or` unions of them; anything else fails closed. "You" in
     * the filter is the evaluating context's controller. Summed when [player] resolves to several
     * players.
     *
     * Closest types: [TurnTracking] reads fixed per-player counters with no source axis (its
     * `DEALT_COMBAT_DAMAGE` indicator is "by any source"); `StatePredicate.WasDealtDamageThisTurnBy`
     * reads the same frozen source record, but on a damaged *permanent*, and only asks "any".
     */
    @SerialName("DamageSourcesThisTurn")
    @Serializable
    data class DamageSourcesThisTurn(
        val player: Player = Player.You,
        val sourceFilter: GameObjectFilter = GameObjectFilter.Creature,
        val combatOnly: Boolean = false,
    ) : DynamicAmount {
        override fun applyTextReplacement(replacer: TextReplacer): DynamicAmount {
            val newFilter = sourceFilter.applyTextReplacement(replacer)
            return if (newFilter !== sourceFilter) copy(sourceFilter = newFilter) else this
        }
        override val description: String =
            "the number of ${sourceFilter.description}s that dealt ${if (combatOnly) "combat " else ""}damage to ${player.description} this turn"
    }

    /**
     * How many permanents matching [filter] [player] sacrificed this turn, each judged as it stood
     * **when it was sacrificed** — "if you sacrificed three or more Clues this turn" (Briarbridge
     * Patrol). Turn history, not a board scan: a sacrificed token that has ceased to exist still
     * counts, and a permanent that matched only through a continuous effect (an animated land's
     * Creature type, a granted subtype) counts as it was. "You" in the filter is the evaluating
     * context's controller. Summed when [player] resolves to several players.
     *
     * Unfiltered (the default) it is "the number of permanents you sacrificed this turn" (Sawblade
     * Skinripper); `Artifact`, `withSubtype(FOOD)` and `nontoken()` filters read "if you've sacrificed
     * an artifact / a Food / a nontoken permanent this turn".
     *
     * Closest types: [TurnTracking] reads fixed per-player counters with no filter axis (a filter field
     * would mean something for one tracker only — this type subsumed its four sacrifice trackers);
     * [DamageSourcesThisTurn] is the same "frozen per-turn record, counted by filter" shape over
     * a different event.
     */
    @SerialName("PermanentsSacrificedThisTurn")
    @Serializable
    data class PermanentsSacrificedThisTurn(
        val player: Player = Player.You,
        val filter: GameObjectFilter = GameObjectFilter.Any,
        /** Union of card types across the matching permanents in their last-known state. */
        val countDistinctCardTypes: Boolean = false,
    ) : DynamicAmount {
        override fun applyTextReplacement(replacer: TextReplacer): DynamicAmount {
            val newFilter = filter.applyTextReplacement(replacer)
            return if (newFilter !== filter) copy(filter = newFilter) else this
        }
        override val description: String = buildString {
            append("the number of ")
            if (countDistinctCardTypes) append("card types among ")
            append(filter.pluralPermanentDescription)
            append(" ${player.description} sacrificed this turn")
        }
    }

    /**
     * How many spells [player] cast during the immediately preceding turn — every spell they cast
     * during that turn, whoever's turn it was (an instant an opponent cast on your turn counts for
     * that opponent). Reads the per-player snapshot `TurnManager.startTurn` takes before the
     * current-turn counters reset; a multi-player scope sums those players.
     *
     * The original Innistrad werewolves read it both ways: "if no spells were cast last turn" is the
     * table-wide total, `Compare(SpellsCastLastTurn(Player.Each), EQ, 0)`; "if a player cast two or
     * more spells last turn" is a single player's count, so it is
     * `GreatestAmongPlayers(Player.Each, SpellsCastLastTurn(Player.You))` `GTE 2` — one spell each
     * from two players does not transform the back face.
     *
     * Neighbours: [TurnTracking] with `SPELLS_CAST_DURING_THEIR_LAST_TURN` counts a player's spells
     * during *their own* last turn (Arboria) rather than the previous game turn; [SpellsCastThisTurn]
     * keeps a filterable cast history that is cleared at the turn boundary, which this count outlives.
     */
    @SerialName("SpellsCastLastTurn")
    @Serializable
    data class SpellsCastLastTurn(val player: Player = Player.Each) : DynamicAmount {
        override val description: String = when (player) {
            Player.Each -> "the number of spells cast last turn"
            else -> "the number of spells ${player.description} cast last turn"
        }
    }

    /**
     * How many spells a player has cast this game — every cast counts, from any zone, whether the
     * spell resolved or was countered; a copy that wasn't cast doesn't (CR 707.10). A spell counts
     * once it has become cast, so a cost or availability gate judged while it is being cast still
     * reads the count from before it: `Compare(SpellsCastThisGame(), EQ, 0)` on a
     * `SelfAlternativeCost` is "if this spell is the first spell you've cast this game" (Once Upon a
     * Time). [cardName] narrows the count to spells with that exact name — "you've cast another
     * spell named Approach of the Second Sun this game" is `GTE 2` read while that spell resolves,
     * since it counts itself; a face-down cast has no name and never matches. `null` counts every
     * spell. A multi-player [player] scope sums across those players.
     *
     * Neighbours: [SpellsCastThisTurn] carries a per-turn cast *history* (filters, zones, card types)
     * that is cleared each turn, so a game-long scope would mean keeping every record forever for a
     * count nothing filters yet; [CardsCycledThisGame] is the same game-long, per-player shape over a
     * different action.
     */
    @SerialName("SpellsCastThisGame")
    @Serializable
    data class SpellsCastThisGame(val player: Player = Player.You, val cardName: String? = null) : DynamicAmount {
        override val description: String = run {
            val spells = if (cardName == null) "spells" else "spells named $cardName"
            if (player == Player.You) "the number of $spells you've cast this game"
            else "the number of $spells ${player.description} has cast this game"
        }
    }

    /**
     * How many extra turns a player has *begun* this game — counted when such a turn actually
     * starts, so an extra turn that was created but never began (prevented by Ugin's Nexus, or the
     * game ended first) doesn't count. `Compare(ExtraTurnsBegunThisGame(), EQ, 0)` is "if you
     * haven't begun an extra turn this game" (H.M.S. Bounty, Unlikely Timeship). A multi-player
     * [player] scope sums across those players.
     *
     * Neighbours: [SpellsCastThisGame] and [CardsCycledThisGame] are the same game-long, per-player
     * count over different actions; [TurnTracking] holds only per-turn trackers that are cleared at
     * every turn boundary, so a game-long count can't be one of its values.
     */
    @SerialName("ExtraTurnsBegunThisGame")
    @Serializable
    data class ExtraTurnsBegunThisGame(val player: Player = Player.You) : DynamicAmount {
        override val description: String =
            if (player == Player.You) "the number of extra turns you've begun this game"
            else "the number of extra turns ${player.description} has begun this game"
    }

    /**
     * Total printed power of the cards exiled to craft the source permanent (CR 702.167c).
     *
     * Reads the source's
     * `com.wingedsheep.engine.state.components.battlefield.CraftedFromExiledComponent` —
     * attached on battlefield entry by
     * [com.wingedsheep.sdk.scripting.effects.ReturnSelfFromExileTransformedEffect] when the
     * Craft activated ability resolves — and sums the printed power of those exiled cards.
     * Used by the Mastercraft Raptor back face of Saheeli's Lattice.
     *
     * Evaluates to zero when the source was not crafted (no component) — the back face has
     * no other way of legitimately existing, but a benign zero keeps the projector total order.
     */
    @SerialName("CraftedMaterialsTotalPower")
    @Serializable
    data object CraftedMaterialsTotalPower : DynamicAmount {
        override val description: String = "the total power of the exiled cards used to craft it"
    }

    /**
     * Total mana value of the cards exiled to craft the source permanent.
     *
     * The mana-value sibling of [CraftedMaterialsTotalPower] — same
     * `CraftedFromExiledComponent` read, summing printed mana value instead of power. Exact-one
     * crafts read it as the single material's mana value (Jadeheart Attendant: "you gain life
     * equal to the mana value of the exiled card used to craft it"). Zero when not crafted.
     */
    @SerialName("CraftedMaterialsTotalManaValue")
    @Serializable
    data object CraftedMaterialsTotalManaValue : DynamicAmount {
        override val description: String = "the total mana value of the exiled cards used to craft it"
    }

    /**
     * Number of colors (0–5) among the cards exiled to craft the source permanent.
     *
     * The color-counting sibling of [CraftedMaterialsTotalPower] — same
     * `CraftedFromExiledComponent` read, counting distinct printed colors across all exiled
     * materials (Sunbird Effigy's P/T CDA and its "add one mana of each of those colors"
     * mana ability). Zero when not crafted or all materials are colorless.
     */
    @SerialName("CraftedMaterialsColorCount")
    @Serializable
    data object CraftedMaterialsColorCount : DynamicAmount {
        override val description: String = "the number of colors among the exiled cards used to craft it"
    }

    /**
     * Number of distinct creatures that crewed (CR 702.122) or saddled (CR 702.171) the source
     * permanent this turn.
     *
     * Source-relative: reads the source's
     * `com.wingedsheep.engine.state.components.battlefield.CrewSaddleContributorsComponent` and
     * returns the size of the recorded set. The set retains contributors that have since left the
     * battlefield, so this counts every creature that crewed/saddled it this turn even if some are
     * no longer present as the ability resolves (per the Luxurious Locomotive ruling). A plain
     * battlefield-filter count ([AggregateBattlefield] over [CrewedOrSaddledSourceThisTurn]) cannot express that,
     * which is why this reads the record directly. Evaluates to zero with no source / no component.
     *
     * Used by "for each creature that crewed it this turn" (Luxurious Locomotive).
     */
    @SerialName("CreaturesThatCrewedOrSaddledThisTurn")
    @Serializable
    data object CreaturesThatCrewedOrSaddledThisTurn : DynamicAmount {
        override val description: String = "the number of creatures that crewed or saddled it this turn"
    }

    /**
     * The number of permanents matching [filter] that entered the battlefield under [player]'s
     * control this turn — the filter-shaped sibling of [SubtypeEnteredUnderControlThisTurn] over the
     * same per-player entry log. "If three or more artifacts entered the battlefield under your
     * control this turn" (Malcator, Purity Overseer) is `Artifact` with [Player.You]; "if an opponent
     * had a green creature enter the battlefield under their control this turn" (Permafrost Trap) is
     * `Creature.withColor(GREEN)` with [Player.EachOpponent], compared `>= 1`.
     *
     * [filter] is matched against the permanent's characteristics **as it entered** (projected
     * types, subtypes, colours, P/T, mana value, name, token status — last-known information frozen
     * on the entry record), not as it is now: an entry stays counted after the permanent leaves,
     * changes controller or loses the matching characteristic, and a permanent that leaves and
     * re-enters counts twice (CR 400.7). Controller predicates in [filter] are redundant — [player]
     * already names whose log is read. Keywords and counters aren't frozen at entry, so a keyword or
     * counter predicate never matches.
     *
     * Backed by `PermanentsEnteredUnderControlThisTurnComponent`.
     */
    @SerialName("PermanentsEnteredUnderControlThisTurn")
    @Serializable
    data class PermanentsEnteredUnderControlThisTurn(
        val player: Player,
        val filter: GameObjectFilter,
        val excludeSource: Boolean = false
    ) : DynamicAmount {
        override fun applyTextReplacement(replacer: TextReplacer): DynamicAmount {
            val new = filter.applyTextReplacement(replacer)
            return if (new === filter) this else copy(filter = new)
        }
        override val description: String =
            "the number of ${if (excludeSource) "other " else ""}${filter.description} permanents that entered the battlefield under " +
                "${player.possessive} control this turn"
    }

    /**
     * The number of [cardType] permanents that entered the battlefield under [player]'s control
     * **last turn** — the immediately preceding turn, whoever's it was — the last-turn sibling of
     * [PermanentsEnteredUnderControlThisTurn] over the same entry log, with the same counting rules:
     * the type is judged as the permanent entered (a bestow Aura that later becomes a creature never
     * counts), and what has happened to it since doesn't matter. [excludeSource] drops the source's
     * own current object — "another creature" (Ephara, God of the Polis: "if you had another
     * creature enter the battlefield under your control last turn").
     *
     * Backed by `PermanentsEnteredUnderControlLastTurnComponent`, rolled over at cleanup.
     */
    @SerialName("CardTypeEnteredUnderControlLastTurn")
    @Serializable
    data class CardTypeEnteredUnderControlLastTurn(
        val player: Player,
        val cardType: com.wingedsheep.sdk.core.CardType,
        val excludeSource: Boolean = false
    ) : DynamicAmount {
        override val description: String =
            "the number of ${if (excludeSource) "other " else ""}${cardType.name.lowercase()}s that " +
                "entered the battlefield under ${player.possessive} control last turn"
    }

    /**
     * The number of permanents with **any** of [subtypes] that entered the battlefield under
     * [player]'s control this turn (counting even those that have since left or changed type —
     * the entry event is what's tracked). When [excludeTriggeringEntity] is true, the permanent
     * whose entry triggered the ability is not counted, giving "each *other* [subtype]" wording
     * (Geralf, the Fleshwright). Simultaneous entries each see the others (2024-04-12 ruling).
     * When [excludeSource] is true, the ability's own source is not counted, giving "if *another*
     * [subtype] entered" on a non-ETB trigger (Éowyn, Shieldmaiden's beginning-of-combat check):
     * only the source's current object is dropped — an earlier entry of the same card, before it
     * left and returned, was a different object (CR 400.7) and still counts.
     *
     * [subtypes] is a set with any-of semantics rather than a single subtype so the printed
     * "Mounts and/or Vehicles" wording (Cloudspire Coordinator) counts each qualifying entry
     * exactly **once** — summing two single-subtype amounts would double-count a permanent that is
     * both. A one-element set is the ordinary single-tribe case.
     *
     * Backed by `PermanentsEnteredUnderControlThisTurnComponent`; the triggering entity is read
     * from the resolution context's triggering-entity id.
     */
    @SerialName("SubtypeEnteredUnderControlThisTurn")
    @Serializable
    data class SubtypeEnteredUnderControlThisTurn(
        val player: Player,
        val subtypes: Set<com.wingedsheep.sdk.core.Subtype>,
        val excludeTriggeringEntity: Boolean = false,
        val excludeSource: Boolean = false
    ) : DynamicAmount {
        override fun applyTextReplacement(replacer: TextReplacer): DynamicAmount {
            val new = subtypes.map { replacer.replaceSubtype(it) }.toSet()
            return if (new == subtypes) this else copy(subtypes = new)
        }
        override val description: String = buildString {
            append("the number of ")
            if (excludeTriggeringEntity || excludeSource) append("other ")
            append(subtypes.joinToString(" and/or ") { "${it.value}s" })
            append(" that entered the battlefield under ")
            append(player.possessive)
            append(" control this turn")
        }
    }

    /**
     * The number of creatures matching [filter] that died (were put into a graveyard from the
     * battlefield) this turn while under [player]'s control. Defaults to [Player.Each] — the
     * game-wide count: "for each Zubera that died this turn" (the Champions of Kamigawa Zubera
     * cycle, `Creature.withSubtype("Zubera")`), and "for each creature put into your graveyard from
     * the battlefield this turn" (Fresh Meat, `Creature.ownedByYou()`) — a graveyard is its card's
     * owner's (CR 404.2), so "your graveyard" is an owner filter over every seat's deaths, not
     * [Player.You], which would credit the last-known controller.
     *
     * A turn-history count over the same per-death record as the
     * [com.wingedsheep.sdk.scripting.conditions.CreatureDiedThisTurnMatching] condition
     * (`CreatureDeathsThisTurnComponent`, one entry per death holding the creature's last-known
     * characteristics, token status, controller and owner), matched the same way. A dies trigger's
     * own source is already recorded when the trigger resolves, so "for each Zubera that died this
     * turn" counts the Zubera itself, and a creature that was a Zubera only through a continuous
     * effect counts too.
     */
    @SerialName("CreaturesDiedThisTurnMatching")
    @Serializable
    data class CreaturesDiedThisTurnMatching(
        val filter: GameObjectFilter,
        val player: Player = Player.Each,
        val sum: CardNumericProperty? = null,
    ) : DynamicAmount {
        init {
            require(sum == null || sum == CardNumericProperty.POWER || sum == CardNumericProperty.TOUGHNESS)
        }
        override fun applyTextReplacement(replacer: TextReplacer): DynamicAmount {
            val new = filter.applyTextReplacement(replacer)
            return if (new === filter) this else copy(filter = new)
        }
        override val description: String = buildString {
            if (sum == null) append("the number of times ${filter.indefiniteArticle} ${filter.description} died this turn")
            else append("the total ${sum.name.lowercase()} of ${filter.description} creatures that died this turn")
            if (player != Player.Each) append(" under ${player.possessive} control")
        }
    }

    /**
     * Number of permanents sacrificed by the current resolving effect ("this way"). Reads the
     * effect context's `sacrificedPermanents` snapshot list, populated when an edict (e.g. "each
     * opponent sacrifices a creature") resolves earlier in the same composite. Used by "Create a
     * Food token for each creature sacrificed this way" (Voracious Fell Beast).
     */
    @SerialName("PermanentsSacrificedThisWay")
    @Serializable
    data object PermanentsSacrificedThisWay : DynamicAmount {
        override val description: String = "the number of permanents sacrificed this way"
    }

    /**
     * The number of counters the resolving activated ability's costs removed — "the number of aim
     * counters removed this way" (Hankyu), "the number of +1/+1 counters removed this way" (Molten
     * Hydra). Summed off the cost's own counter-removal events as the ability is activated, so it is
     * the number that actually came off, not the permanent's count at resolution (which a
     * "remove all" cost has just set to zero). Zero for a spell, a triggered ability, or an
     * activation whose costs removed no counters.
     */
    @SerialName("CountersRemovedAsCost")
    @Serializable
    data object CountersRemovedAsCost : DynamicAmount {
        override val description: String = "the number of counters removed this way"
    }

    /**
     * Total power of the permanents sacrificed by the current resolving effect ("their total
     * power"). The sibling of [PermanentsSacrificedThisWay] over the same
     * `EffectContext.sacrificedPermanents` snapshot list, summing each snapshot's power instead of
     * counting the entries.
     *
     * The snapshots are last-known information taken as each permanent was sacrificed (Rule
     * 608.2h), which is what "their total power" has to mean — the permanents are already in the
     * graveyard by the time a later sibling effect reads them. Kylox, Visionary Inventor's ruling
     * of 2024-02-02 says so explicitly: "Use the power of the sacrificed creatures as they last
     * existed on the battlefield to determine the value of X."
     *
     * Negative power counts as written; the sum is floored at 0 by the effects that consume it
     * (you can't exile a negative number of cards), not here.
     */
    @SerialName("TotalPowerSacrificedThisWay")
    @Serializable
    data object TotalPowerSacrificedThisWay : DynamicAmount {
        override val description: String = "their total power"
    }

    /**
     * The number of creatures in [player]'s **party** (CR 700.8): up to one each of a Cleric, a
     * Rogue, a Warrior and a Wizard they control — 0 to 4. "Full party" is this amount at 4
     * (CR 700.8c), spelled `Conditions.FullParty()`.
     *
     * Computed automatically, never declared (CR 700.8a). A creature with several of the four types
     * fills only one slot, assigned so the party is as large as possible (CR 700.8b): a Cleric
     * Wizard plus a Wizard is a party of two; a Changeling fills whichever slot is still empty.
     * Reads projected subtypes, so type-changing effects are honored.
     *
     * Closest types: [LargestSharedCreatureTypeCount] tallies each tribe separately and lets one
     * creature feed several tribes, and [AggregateBattlefield] over a subtype filter counts creatures, not slots —
     * neither can express the one-creature-per-slot matching party needs.
     */
    @SerialName("PartySize")
    @Serializable
    data class PartySize(
        val player: Player = Player.You
    ) : DynamicAmount {
        override val description: String =
            "the number of creatures in ${player.possessive} party"
    }

    /**
     * The size of the largest creature-type tribe among the creatures [player] controls — i.e.
     * "the greatest number of creatures you control that have a creature type in common."
     *
     * For every creature type present, count how many of the player's creatures have that type,
     * then take the maximum. A creature with several creature types counts toward each of its
     * tribes (a Bird Soldier contributes to both the Bird tally and the Soldier tally), and a
     * Changeling counts toward every tribe (it has all creature types). Evaluated against
     * projected state so type-changing effects are honored. Zero when the player controls no
     * creatures with a creature type.
     *
     * Used by White Lotus Tile — "{T}: Add X mana of any one color, where X is the greatest number
     * of creatures you control that have a creature type in common."
     */
    @SerialName("LargestSharedCreatureTypeCount")
    @Serializable
    data class LargestSharedCreatureTypeCount(
        val player: Player = Player.You
    ) : DynamicAmount {
        override val description: String =
            "the greatest number of creatures ${if (player == Player.You) "you control" else "${player.description} controls"} that have a creature type in common"
    }

}

/** Which independently recorded cost supplies a mana provenance amount. */
@Serializable
enum class ManaPayment {
    CAST,
    ACTIVATION,

    /**
     * "Spent this way" on a `keywordCostPaid` trigger: the payment that triggered it. Only a
     * cumulative upkeep paid in mana records one; anywhere else this reads 0.
     */
    KEYWORD_COST;

    /** Completes "mana spent …". */
    internal fun describe(cast: String): String = when (this) {
        CAST -> cast
        ACTIVATION -> "to activate this ability"
        KEYWORD_COST -> "this way"
    }
}
