package com.wingedsheep.sdk.scripting.references

import com.wingedsheep.sdk.scripting.targets.EffectTarget
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Seating around the table. Left is turn order. The numeric note leaves zero for no choice. */
@Serializable
enum class SeatDirection(val label: String, val note: Int) {
    LEFT("Left", 1), RIGHT("Right", 2);

    val opposite: SeatDirection get() = if (this == LEFT) RIGHT else LEFT
}

/**
 * Unified player reference type.
 *
 * Used for:
 * - Effect targets: "target player", "each opponent"
 * - Zone scoping: "your graveyard", "opponent's hand"
 * - Counting: "creatures you control"
 */
@Serializable
sealed interface Player {
    val description: String

    // =============================================================================
    // Static Player References
    // =============================================================================

    /**
     * The next active player on one side of [from], optionally passing over teammates.
     * [EachStartingWithYou] enumerates the whole table and [AnOpponent] knows neither
     * a seat nor a direction. This names just one player relative to any single seat.
     */
    @SerialName("Neighbor")
    @Serializable
    data class Neighbor(
        val direction: SeatDirection,
        val from: Player = You,
        val opponentsOnly: Boolean = false,
    ) : Player {
        init { require(!from.isPlural) }
        override val description: String =
            "the nearest " + (if (opponentsOnly) "opponent" else "player") +
                " to ${from.possessive} ${direction.label.lowercase()}"
    }

    /** The controller of the ability/effect */
    @SerialName("You")
    @Serializable
    data object You : Player {
        override val description: String = "you"
    }

    /**
     * A genuinely non-targeted "an opponent" — used only where the printed text has a
     * single opponent act without targeting them (a chooser: "an opponent chooses a
     * creature type", "choose ... an opponent"). As an as-enters chooser the
     * controller picks which opponent. An effect takes the first opponent in turn order, so "an
     * opponent gains control of …" runs `Effects.ChooseOpponent()` and names [ChosenOpponent].
     *
     * Do NOT use this for:
     * - "target opponent" → [TargetOpponent]
     * - "each opponent" / "your opponents" / "an opponent controls" (exists/aggregation) → [EachOpponent]
     * - "defending player" / combat-damage-to-a-player triggers → [DefendingPlayer]
     * - "that player" in a per-opponent trigger ("at the beginning of each opponent's
     *   upkeep, that player ...") → [TriggeringPlayer]
     */
    @SerialName("AnOpponent")
    @Serializable
    data object AnOpponent : Player {
        override val description: String = "an opponent"
    }

    /**
     * The defending player, per CR 802.2a: one specific player, determined per attacking
     * creature — never "the opponent" via turn order. The triggering attacker's defender in an
     * attack trigger (CR 508.5: "whenever a creature you control attacks" names that creature's
     * defender), else the player the ability's source is attacking. Resolves through the attack
     * assignment (a creature attacking a planeswalker
     * defends against that planeswalker's controller); for "deals combat damage to a
     * player" triggers whose source has left combat before resolution, the damaged player
     * is read from the trigger context as last-known information.
     */
    @SerialName("DefendingPlayer")
    @Serializable
    data object DefendingPlayer : Player {
        override val description: String = "defending player"
    }

    /**
     * All defending players in the current combat, in APNAP order, including those with
     * no attackers assigned and before attackers are declared. Includes all opponents
     * regardless of attack-left/right limits, respecting shared team turns. Outside combat resolves to nobody. This is a list-only reference;
     * a single-player slot must not collapse it to one defender.
     */
    @SerialName("EachDefendingPlayer")
    @Serializable
    data object EachDefendingPlayer : Player {
        override val description: String = "each defending player"
    }

    /**
     * Every player **being attacked** in the current combat, in APNAP order: each player with at
     * least one attacking creature attacking that player directly. Narrower than
     * [EachDefendingPlayer] — the rules tell "a player being attacked" apart from one who only
     * controls a planeswalker or protects a battle that's being attacked (CR 802.4), so neither of
     * those makes its player "being attacked", and an opponent no creature attacks isn't either.
     * Read live: a player stops being attacked once the last creature attacking them leaves combat.
     * Outside combat, or before attackers are declared, this names nobody.
     *
     * "If one or more players being attacked are poisoned" (Norn's Decree) is
     * `GreatestAmongPlayers(EachAttackedPlayer, PlayerCounterCount(POISON, You)) >= 1`. List-only
     * like [EachDefendingPlayer]: the single-player resolver returns null for it.
     */
    @SerialName("EachAttackedPlayer")
    @Serializable
    data object EachAttackedPlayer : Player {
        override val description: String = "each player being attacked"
    }

    /** All opponents */
    @SerialName("EachOpponent")
    @Serializable
    data object EachOpponent : Player {
        override val description: String = "each opponent"
    }

    /**
     * Every player other than you, in turn order — "each other player" (Grave Pact).
     *
     * Not [EachOpponent]: CR 102.3 makes a player's opponents everyone *not on their team*, so in a
     * team game (Two-Headed Giant, CR 810) "each opponent" skips your teammate while "each other
     * player" includes them. Outside team play the two name the same players. Not [Each] either,
     * which includes you. Like [EachOpponent] this is a plural reference — it fans out in effect and
     * counting slots (`PlayerRef`, `ForEachPlayer`, player-scoped amounts) and has no single-player
     * resolution.
     */
    @SerialName("EachOtherPlayer")
    @Serializable
    data object EachOtherPlayer : Player {
        override val description: String = "each other player"
    }

    /**
     * Each of your teammates still in the game, in turn order — "each of your teammates" (Imperial
     * Mask). Never includes you, and names nobody when you have no teammates, so every two-player and
     * free-for-all game makes it empty.
     *
     * The closest neighbours don't take the axis: [EachOtherPlayer] is your teammates *and* your
     * opponents, and [EachOpponent] is never a teammate (CR 102.3). Like both, a
     * plural reference: it fans out in effect, loop and counting slots and has no single-player
     * resolution.
     */
    @SerialName("EachTeammate")
    @Serializable
    data object EachTeammate : Player {
        override val description: String = "each of your teammates"
    }

    /** All players */
    @SerialName("Each")
    @Serializable
    data object Each : Player {
        override val description: String = "each player"
    }

    /**
     * The active player — the player whose turn it is (CR 102.1), read when the effect resolves.
     * Since only the active player declares attackers (CR 508.1), this is also "that attacking
     * player" on an attack trigger that binds someone else as the triggering player: Breena, the
     * Demagogue's per-attacked-player trigger binds the *attacked* player as `TriggeringPlayer`,
     * so "that attacking player draws a card" is `PlayerRef(ActivePlayer)`. Under shared team turns
     * (CR 805.10a) every player on the active team attacks, and this names only the active player.
     *
     * The closest neighbours don't take the axis: [ActivePlayerFirst] is every player, ordered;
     * [TriggeringPlayer] is the one player the trigger event names, which on these triggers is
     * the defender.
     */
    @SerialName("ActivePlayer")
    @Serializable
    data object ActivePlayer : Player {
        override val description: String = "the active player"
    }

    /** All players in APNAP order (active player first, then turn order) */
    @SerialName("ActivePlayerFirst")
    @Serializable
    data object ActivePlayerFirst : Player {
        override val description: String = "each player"
    }

    /**
     * All players in turn order **starting with you** (the ability's controller), then each other
     * player in turn order from the one after you — "Starting with you, each player …" (Eureka).
     *
     * The closest neighbours don't take the axis: [Each] carries no order, and [ActivePlayerFirst]
     * starts with the *active* player, which is a different player when the spell or ability
     * resolves on another player's turn. Inside a per-player loop the iterated player is rebound to
     * `Player.You`, so the rotation is anchored to the controller at the moment the loop starts.
     */
    @SerialName("EachStartingWithYou")
    @Serializable
    data object EachStartingWithYou : Player {
        override val description: String = "each player, starting with you"
    }

    /**
     * All players in turn order **starting with the next opponent** after you (the ability's
     * controller) and ending with you — "Starting with the next opponent in turn order, each player
     * …" (Sadistic Shell Game). The rotation [EachStartingWithYou] gives, moved on to the first
     * opponent after you, so you act after every opponent; in a team game a teammate seated before
     * that opponent acts after you. Like its sibling, anchored to the controller when the loop starts.
     */
    @SerialName("EachStartingWithNextOpponent")
    @Serializable
    data object EachStartingWithNextOpponent : Player {
        override val description: String = "each player, starting with the next opponent in turn order"
    }

    /** Any player (for matching/filtering) */
    @SerialName("Any")
    @Serializable
    data object Any : Player {
        override val description: String = "a player"
    }

    // =============================================================================
    // Target-Bound Player References
    // =============================================================================

    /** A targeted player (resolved at effect execution) */
    @SerialName("TargetPlayer")
    @Serializable
    data object TargetPlayer : Player {
        override val description: String = "target player"
    }

    /**
     * **Every** player among the spell or ability's chosen targets — "those players" after
     * "choose any number of target players" (Officious Interrogation). The plural sibling of
     * [TargetPlayer], which resolves to a single targeted player and so silently reads only the
     * first when a spell targets several.
     *
     * Counting primitives sum over the resolved list, which is what makes "the total number of
     * creatures those players control" one [DynamicAmount] instead of a per-target loop. A target
     * that has become illegal by resolution is already gone from the context's target list, so it
     * contributes nothing — exactly what Officious Interrogation's 2024-02-02 ruling requires.
     */
    @SerialName("EachTargetedPlayer")
    @Serializable
    data object EachTargetedPlayer : Player {
        override val description: String = "those players"
    }

    /** A targeted opponent (resolved at effect execution) */
    @SerialName("TargetOpponent")
    @Serializable
    data object TargetOpponent : Player {
        override val description: String = "target opponent"
    }

    /** A player from the context (for multi-target spells) */
    @SerialName("ContextPlayer")
    @Serializable
    data class ContextPlayer(val index: Int) : Player {
        override val description: String = "that player"
    }

    /**
     * The player chosen for the target declared as [name] — the player-typed reading of a named
     * target handle ([com.wingedsheep.sdk.scripting.targets.EffectTarget.BoundVariable]). Card
     * code reaches it as `handle.asPlayer` rather than constructing it, so a "cards in that
     * player's hand" slot names the target it reads instead of counting positions:
     * `CardSource.FromZone(Zone.HAND, opponent.asPlayer)`.
     *
     * Shares `BoundVariable`'s serial name on purpose: the JSON says "the target named *name*"
     * the same way whether the slot is typed as an entity or as a player.
     */
    @SerialName("BoundVariable")
    @Serializable
    data class BoundVariable(val name: String) : Player {
        /**
         * The player requirement's own words ("target player", "target opponent"), so a step over
         * this handle reads "exile all cards from target player's graveyard" rather than "that
         * player's graveyard" with no player named before it. Display only, exactly like
         * [com.wingedsheep.sdk.scripting.targets.EffectTarget.BoundVariable.requirementDescription]:
         * not part of equality or serialization. Only a *player* requirement is carried — a
         * handle on an object read as a player keeps "that player".
         */
        @kotlinx.serialization.Transient
        var requirementDescription: String? = null
            private set

        constructor(name: String, requirementDescription: String?) : this(name) {
            this.requirementDescription =
                requirementDescription?.takeIf { it.endsWith(" player") || it.endsWith(" opponent") }
        }

        override val description: String get() = requirementDescription ?: "that player"
    }

    /**
     * "Those players" — every player recorded in the pipeline collection [collection] (written by
     * [com.wingedsheep.sdk.scripting.effects.StorePlayerEffect]), iterated in APNAP order (CR 101.4)
     * and skipping anyone who has left the game. A plural reference: it is read by
     * `ForEachPlayer(Player.InCollection(...), …)`, not by single-player slots. An empty or missing
     * collection means nobody — never every player.
     */
    @SerialName("InCollection")
    @Serializable
    data class InCollection(val collection: String) : Player {
        override val description: String = "those players"
    }

    /**
     * The player currently being considered as a target (CR 115). Bound by the engine's
     * target enumerator/validator to each candidate player in turn while evaluating a
     * [com.wingedsheep.sdk.scripting.targets.TargetPlayer.restriction] /
     * [com.wingedsheep.sdk.scripting.targets.TargetOpponent.restriction]. It only resolves
     * inside that restriction-evaluation context (where `EffectContext.candidatePlayerId`
     * is set) — at effect-execution time there is no candidate, so it resolves to nothing.
     * In the condition of a `PlayersCantCastSpells` it is the player who would cast the spell.
     * Reach it through the `Conditions.candidate*` facade rather than constructing it by hand.
     *
     * Inside an object filter's dynamic cap (`manaValueAtMostDynamic`, `powerAtMostDynamic`, …)
     * the candidate is an object, and this is **that object's controller** — "target spell with
     * mana value less than or equal to the number of cards in its controller's graveyard" (Drown in
     * the Loch) is `manaValueAtMostDynamic(DynamicAmounts.cardsInYourGraveyard(Player.Candidate))`,
     * measured per candidate: a spell's caster, a permanent's controller.
     */
    @SerialName("Candidate")
    @Serializable
    data object Candidate : Player {
        override val description: String = "that player"
    }

    /** The player from the trigger context (e.g., player dealt combat damage) */
    @SerialName("TriggeringPlayer")
    @Serializable
    data object TriggeringPlayer : Player {
        override val description: String = "that player"
    }

    // =============================================================================
    // Relational Player References
    // =============================================================================

    /**
     * The opponent locked into the source's [com.wingedsheep.sdk.scripting.ChoiceSlot.OPPONENT]
     * slot (set by an `EntersWithChoice(ChoiceType.OPPONENT, …)` replacement effect).
     * Resolves to that stored player entity id; null if no opponent has been chosen on
     * the source.
     *
     * Used by cards like Jihad ("White creatures get +2/+1 as long as the chosen player
     * controls a nontoken permanent of the chosen color") — `Exists(Player.ChosenOpponent,
     * Zone.BATTLEFIELD, …)` reads the chosen opponent from the source's
     * [com.wingedsheep.engine.state.components.battlefield.CastChoicesComponent].
     */
    @SerialName("ChosenOpponent")
    @Serializable
    data object ChosenOpponent : Player {
        override val description: String = "the chosen player"
    }

    /**
     * The player — any player, the source's controller included — locked into the source's
     * [com.wingedsheep.sdk.scripting.ChoiceSlot.PLAYER] slot, written as the permanent entered by
     * an `EntersWithChoice(ChoiceType.PLAYER)` replacement (Stuffy Doll), or by
     * the effect that put it there (`PutOntoBattlefieldAsNonAuraEffect.chosenPlayer`): Takklemaggot's
     * "that player" is whoever chose not to give it a new host, possibly its own controller.
     * Null when no player was recorded.
     *
     * [ChosenOpponent] is the opponent-only sibling over the `OPPONENT` slot; it can't carry this
     * because the recorded player needn't be an opponent.
     */
    @SerialName("ChosenPlayer")
    @Serializable
    data object ChosenPlayer : Player {
        override val description: String = "that player"
    }

    /**
     * The player targeted by the ability linked to this one (CR 607.1) — the one printed beside it
     * that sets [com.wingedsheep.sdk.scripting.TriggeredAbility.linksTargetedPlayer]. "When this
     * creature leaves the battlefield, **that player** gains 6 life" (Laquatus's Champion) names
     * whoever its enters ability targeted, whether that ability resolved, was countered or is still
     * on the stack; if its target was changed, the new one. Only the source's own stay on the
     * battlefield counts (CR 400.7). Nobody when the linked ability never targeted anyone.
     *
     * A linked ability that was copied may have targeted several players; then this is each of them,
     * once, in APNAP order. An effect that takes only one player needs a `ForEachPlayer` around it.
     *
     * [ChosenPlayer] is chosen as the permanent enters and is forgotten when it leaves;
     * [TargetPlayer] is the resolving ability's own target.
     */
    @SerialName("TargetedByLinkedAbility")
    @Serializable
    data object TargetedByLinkedAbility : Player {
        override val description: String = "that player"
    }

    /**
     * The player enchanted by the source Aura — read from the source's
     * [com.wingedsheep.engine.state.components.battlefield.AttachedToComponent] target id when it
     * is a player. Used by "enchant player" Auras (Grievous Wound) for both the payoff target
     * ("they lose half their life") and the [com.wingedsheep.sdk.scripting.PreventLifeGain] scope
     * ("enchanted player can't gain life"). Resolves to nothing when the source isn't an Aura
     * attached to a player.
     */
    @SerialName("EnchantedPlayer")
    @Serializable
    data object EnchantedPlayer : Player {
        override val description: String = "enchanted player"
    }

    /**
     * The controller of [entity] — by default the effect's first chosen target. An attachment's
     * host is `ControllerOf("enchanted artifact", EffectTarget.EnchantedPermanent)`: "deals 2 damage
     * to enchanted artifact's controller" (Gremlin Infestation), read as that object last existed
     * once it has left the battlefield (CR 608.2h).
     *
     * The loop, triggering-object and affected-permanent controllers keep their own references
     * ([ControllerOfIterationEntity], [ControllerOfTriggeringEntity], [ControllerOfAffectedEntity]):
     * each resolves through a different ladder (a departed-this-way capture, a stack object's
     * caster, the projection being built).
     */
    @SerialName("ControllerOf")
    @Serializable
    data class ControllerOf(
        val targetDescription: String,
        val entity: EffectTarget.SingleEntity = EffectTarget.ContextTarget(0),
    ) : Player {
        override val description: String = "its controller"
    }

    /**
     * Controller of the entity the enclosing `ForEachInGroup` is currently iterating over — "for
     * each attacking red creature, … unless **its controller** pays {2}{R}" (Heroism, Tidal Flats).
     *
     * Distinct from [ControllerOfSource], which stays the enchantment's controller inside such a
     * loop, and from [ControllerOf], which reads the effect's first *chosen target*. A
     * `CantAttackUnless` condition binds the creature being checked, so there it is the player
     * attacking with it (Angelic Arbiter). A `CantBlockUnless` condition binds the attacker to be
     * blocked, so there it is the attacking player (Mogg Toady). Null outside a
     * ForEach-over-entities or those checks.
     */
    @SerialName("ControllerOfIterationEntity")
    @Serializable
    data object ControllerOfIterationEntity : Player {
        override val description: String = "its controller"
    }

    /**
     * Controller of the permanent a continuous effect is currently modifying — "enchanted creature
     * gets -X/-0, where X is the number of cards in **its controller's** graveyard" (Disturbing
     * Conversion). Pairs with [com.wingedsheep.sdk.scripting.targets.EffectTarget.AffectedEntity]:
     * the layer projector re-evaluates the amount per affected permanent, and this reads that
     * permanent's (projected) controller rather than the effect source's.
     *
     * Distinct from [You] / [ControllerOfSource], which stay the Aura's controller, and from
     * [ControllerOf], which reads a chosen target the projector has no copy of. Null outside a
     * per-affected-entity evaluation.
     */
    @SerialName("ControllerOfAffectedEntity")
    @Serializable
    data object ControllerOfAffectedEntity : Player {
        override val description: String = "its controller"
    }

    /**
     * The **owner** of [entity] — by default the effect's first chosen target ("Return target
     * permanent to its owner's hand. Then that player discards a card"). Distinct from the
     * controller references exactly when ownership and control diverge: a stolen permanent, or a
     * spell cast from another player's graveyard. The named readings:
     *
     * - [OwnerOfSource] — the ability's own source, which it names without targeting it: "[This
     *   creature]'s owner shuffles it into their library and draws three cards" (Gandalf,
     *   Wandering Wizard).
     * - [OwnerOfTriggeringEntity] — the object that triggered the ability: "return a creature card
     *   from its owner's graveyard" off a watched-creature delayed trigger (Reincarnation).
     * - [OwnerOfIterationEntity] — the object an enclosing ForEach is visiting (Kefka, Dancing Mad).
     * - `OwnerOf("enchanted creature", EffectTarget.EnchantedCreature)` — an attachment's host:
     *   "enchanted creature deals 1 damage to its owner" (Enslave).
     *
     * A card keeps its owner across zones; a token that has ceased to exist answers through its
     * last-known information (CR 608.2h).
     */
    @SerialName("OwnerOf")
    @Serializable
    data class OwnerOf(
        val targetDescription: String,
        val entity: EffectTarget.SingleEntity = EffectTarget.ContextTarget(0),
    ) : Player {
        override val description: String
            get() = if (entity == EffectTarget.TriggeringEntity) "$targetDescription's owner" else "its owner"
    }

    /**
     * The controller of the effect's **source** — read off the source permanent rather than off
     * the resolution context's `controllerId`.
     *
     * Ordinarily that is the same player [You] names, and [You] stays the right reference. This
     * one exists for the case where the context's controller has been **rebound to some other
     * player**, which is exactly what the per-player loops do:
     * [com.wingedsheep.sdk.scripting.values.DynamicAmount.CountPlayersWith] and
     * `ForEach`-over-players evaluate their inner condition once per candidate with
     * `controllerId` set to that candidate, so `You` inside the loop means "the player being
     * tested". A comparison against the ability's *own* controller then has no reference left to
     * reach for — the shape of "for each opponent who has more cards in hand **than you**"
     * (Wojek Investigator), which is `CountPlayersWith(EachOpponent, Compare(DynamicAmounts.count(You, HAND),
     * GT, DynamicAmounts.count(ControllerOfSource, HAND)))`.
     *
     * Outside such a loop, prefer [You]. Note the pairing with [OwnerOfSource]: that one reads the
     * source's *owner* (right when control and ownership diverge and the card says "its owner").
     * Inside a loop over players this is the controller of the resolving spell or ability, even if
     * its source has changed controllers since; elsewhere it reads the source's controller.
     */
    @SerialName("ControllerOfSource")
    @Serializable
    data object ControllerOfSource : Player {
        override val description: String = "you"
    }

    /**
     * The distinct owners of the cards currently in the effect source's *linked-exile pile*
     * (the source's [com.wingedsheep.engine.state.components.battlefield.LinkedExileComponent],
     * populated by [com.wingedsheep.sdk.dsl.Effects.ExileLinkedToSource]). Resolves to one entry
     * per distinct owner of a still-exiled linked card — never falling back to "all players" —
     * and to nothing when the pile is empty.
     *
     * Reach it through [com.wingedsheep.sdk.dsl.Effects.ForEachPlayer] on a leaves-the-battlefield
     * trigger to make "the exiled card's owner does X" act on the right player(s). Per the
     * Unidentified Hovership ruling (CR 701.62 manifest dread; DSK 37), when more than one card was
     * exiled, *each player who owns one or more of them* acts once — hence distinct owners, not
     * once per card. It is intentionally a list (per-player loop) reference, not a single-player one.
     */
    @SerialName("OwnersOfLinkedExile")
    @Serializable
    data object OwnersOfLinkedExile : Player {
        override val description: String = "the exiled card's owner"
    }

    /**
     * The controller of the **triggering entity** — the player half of
     * [com.wingedsheep.sdk.scripting.targets.EffectTarget.ControllerOfTriggeringEntity], for the
     * places that take a [Player] reference rather than an `EffectTarget`.
     *
     * The zone pipelines are exactly those places: `CardSource.TopOfLibrary` and
     * `CardDestination.ToZone` are keyed by [Player], so "that source's controller **mills** that
     * many cards" (Belltower Sphinx) and "**that player** exiles the top card" have no way to name
     * the triggering object's controller without this. [TriggeringPlayer] is not that player: it
     * reads the trigger context's *player* slot (the player who was dealt damage, who cast the
     * spell), which is null whenever the thing that triggered the ability was an object.
     *
     * Resolution walks the same ladder as the `EffectTarget` form — projected controller, then
     * `ControllerComponent`, then last-known controller, then owner (CR 608.2h) — so a source that
     * has already left the stack or battlefield by the time the trigger resolves (a burn spell that
     * damaged the creature, then finished resolving) still names the right player.
     */
    @SerialName("ControllerOfTriggeringEntity")
    @Serializable
    data object ControllerOfTriggeringEntity : Player {
        override val description: String = "that source's controller"
    }

    /**
     * The controller of the spell or ability that **caused** the triggering event — the other end
     * of a trigger whose subject is acted on by a spell or ability:
     *
     * - "Whenever enchanted creature becomes the target of a spell or ability, **that spell or
     *   ability's controller** gains control of that creature" (Fractured Loyalty). The trigger
     *   context carries the targeting stack object; resolution reads its controller while it is
     *   still on the stack, then its last-known controller and finally its owner (CR 608.2h) if it
     *   was countered in response.
     * - "When a spell or ability an opponent controls causes you to discard this card, **that
     *   player** loses 5 life" (Psychic Purge). The discard event stamps the causing controller
     *   itself, so a resolved sorcery or a vanished ability still names them.
     *
     * [TriggeringPlayer] cannot name this player: it reads the context's *player* slot — the
     * targeted player (null for a targeted object), the player who discarded. Null when the
     * triggering event had no spell or ability cause (a cost, the cleanup-step discard).
     */
    @SerialName("ControllerOfCause")
    @Serializable
    data object ControllerOfCause : Player {
        override val description: String = "that spell or ability's controller"
    }

    /**
     * The controller of the **granting permanent** — the player half of
     * [com.wingedsheep.sdk.scripting.targets.EffectTarget.GrantingSource]: the Aura, Equipment or
     * other permanent whose static ability granted the currently-resolving ability.
     *
     * [You] / [ControllerOfSource] cannot name this player: a granted ability's source is the
     * permanent it was granted *to*, so both read the bearer's controller — who activated it. The
     * granter's controller is a different person whenever an Aura sits on an opponent's creature:
     * Hold for Ransom's *"{7}: Hold for Ransom's controller sacrifices it and draws a card"* is
     * activated by the enchanted creature's controller, but the draw goes to the Aura's.
     *
     * Resolution walks the usual controller ladder — projected controller, then last-known
     * controller, then owner (CR 608.2h) — so the granter having been sacrificed by an earlier step
     * of the same ability, or having left in response, still names the player who controlled it.
     * Null outside a granted ability.
     */
    @SerialName("ControllerOfGrantingSource")
    @Serializable
    data object ControllerOfGrantingSource : Player {
        override val description: String = "the granting permanent's controller"
    }

    /** A list-only reference needs a player loop when each player receives a separate effect. */
    val isPlural: Boolean
        get() = when (this) {
            Each, EachOpponent, EachOtherPlayer, EachDefendingPlayer, EachAttackedPlayer,
            EachTargetedPlayer, ActivePlayerFirst, EachStartingWithYou, EachStartingWithNextOpponent,
            OwnersOfLinkedExile, is InCollection -> true
            else -> false
        }

    // =============================================================================
    // Possessive Forms (for descriptions)
    // =============================================================================

    /** Get possessive form for zone descriptions like "your hand", "opponent's graveyard" */
    val possessive: String
        get() = when (this) {
            You -> "your"
            AnOpponent -> "an opponent's"
            DefendingPlayer -> "defending player's"
            EachDefendingPlayer -> "each defending player's"
            EachAttackedPlayer -> "each attacked player's"
            TargetOpponent -> "target opponent's"
            TargetPlayer -> "target player's"
            ControllerOfIterationEntity -> "its controller's"
            ControllerOfAffectedEntity -> "its controller's"
            EachTargetedPlayer -> "those players'"
            is InCollection -> "those players'"
            Each -> "each player's"
            ActivePlayer -> "the active player's"
            ActivePlayerFirst -> "each player's"
            EachStartingWithYou -> "each player's"
            EachStartingWithNextOpponent -> "each player's"
            EachOpponent -> "each opponent's"
            EachOtherPlayer -> "each other player's"
            EachTeammate -> "each of your teammates'"
            Any -> "a player's"
            is ContextPlayer -> "that player's"
            is BoundVariable, is Neighbor -> "$description's"
            Candidate -> "that player's"
            TriggeringPlayer -> "that player's"
            ChosenOpponent -> "the chosen player's"
            ChosenPlayer, TargetedByLinkedAbility -> "that player's"
            EnchantedPlayer -> "enchanted player's"
            is ControllerOf -> "its controller's"
            is OwnerOf -> "$description's"
            // Names the same player [You] does; the difference is only where it reads from.
            ControllerOfSource -> "your"
            OwnersOfLinkedExile -> "the exiled card's owner's"
            ControllerOfCause -> "that spell or ability's controller's"
            ControllerOfTriggeringEntity -> "that source's controller's"
            ControllerOfGrantingSource -> "the granting permanent's controller's"
        }

    companion object {
        /** The owner of the effect's source — see [OwnerOf]. */
        val OwnerOfSource: OwnerOf get() = OwnerOf("this", EffectTarget.Self)

        /** The owner of the object that triggered the ability — see [OwnerOf]. */
        val OwnerOfTriggeringEntity: OwnerOf get() = OwnerOf("that creature", EffectTarget.TriggeringEntity)

        /** The owner of the object an enclosing ForEach is visiting — see [OwnerOf]. */
        val OwnerOfIterationEntity: OwnerOf get() = OwnerOf("it", EffectTarget.IterationEntity)
    }
}
