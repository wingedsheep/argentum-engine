package com.wingedsheep.sdk.scripting.predicates

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TapSymbolInCost
import com.wingedsheep.sdk.scripting.events.DamageType
import com.wingedsheep.sdk.scripting.text.TextReplaceable
import com.wingedsheep.sdk.scripting.text.TextReplacer
import com.wingedsheep.sdk.scripting.text.applyTextReplacement
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Predicates for matching game state properties (runtime characteristics).
 * These predicates check properties that can change during the game.
 *
 * StatePredicates are composed into GameObjectFilter for use in effects, targeting, and counting.
 *
 * Variants split into two groups so every evaluator can exhaustively dispatch over them:
 *  - [Entity] — properties read from the entity's current projected state (tap, combat,
 *    face-down, counters, equipment, power, morph, ETB-this-turn).
 *  - [History] — accumulated turn-history facts recorded on the entity (damage-dealt,
 *    damage-received).
 *
 * Combinators (`Or` / `And` / `Not`) live at the root so they can mix Entity and History.
 */
@Serializable
sealed interface StatePredicate : TextReplaceable<StatePredicate> {
    val description: String

    /** Predicates that read the entity's current (projected) state. */
    @Serializable
    sealed interface Entity : StatePredicate

    /** Predicates that read accumulated turn-history facts on the entity. */
    @Serializable
    sealed interface History : StatePredicate

    /**
     * The object has a mana ability, whether or not it can be activated. A permanent answers from
     * its current state; a card in another zone from its printed abilities and printed basic land
     * types ("an artifact card with a mana ability" — Moonsilver Key).
     */
    @SerialName("HasManaAbility")
    @Serializable
    data object HasManaAbility : Entity {
        override val description: String = "with a mana ability"
    }

    /**
     * The object currently has at least [atLeast] activated abilities — printed, copied, keyword
     * (cycling, crew, saddle, class levels), intrinsic basic-land mana abilities, and every ability
     * an effect, static ability or emblem grants it — whether or not any of them can be activated
     * right now, or even from this zone. Abilities a lose-all-abilities effect removed, and a face-down
     * permanent's own abilities, don't count. [excludeManaAbilities] narrows the count to "activated
     * abilities that aren't mana abilities"; [tapInCost] counts only the abilities whose cost includes
     * the {T} symbol, or only those whose cost doesn't (null = either) — "has an activated ability with
     * {T} in its cost" (Magewright's Stone). {Q} and "tap an untapped creature you control" are not {T}.
     *
     * "Has another activated ability" in an ability's own activation restriction is `atLeast = 2`:
     * the ability being activated is always one of its source's own, so a second one is "another"
     * (Tazri, Stalwart Survivor's granted mana ability — `Conditions.SourceHasAnotherActivatedAbility`).
     *
     * Neither neighbour takes this axis: [HasManaAbility] also counts triggered mana abilities and
     * answers only yes/no, and `CardPredicate.HasActivatedAbility` / `HasNonManaActivatedAbility`
     * are precomputed printed-only flags (readable without a game, as companion checks need), blind
     * to keyword, granted and removed abilities.
     */
    @SerialName("HasActivatedAbilities")
    @Serializable
    data class HasActivatedAbilities(
        val atLeast: Int = 1,
        val excludeManaAbilities: Boolean = false,
        val tapInCost: TapSymbolInCost? = null,
    ) : Entity {
        init {
            require(atLeast >= 1) { "atLeast must be positive, was $atLeast" }
        }

        override val description: String
            get() {
                val what = if (atLeast == 1) "an activated ability" else "$atLeast or more activated abilities"
                val nonMana = when {
                    !excludeManaAbilities -> ""
                    atLeast == 1 -> " that isn't a mana ability"
                    else -> " that aren't mana abilities"
                }
                val cost = if (atLeast == 1) "its cost" else "their costs"
                val tap = when (tapInCost) {
                    TapSymbolInCost.WITH -> " with {T} in $cost"
                    TapSymbolInCost.WITHOUT -> " without {T} in $cost"
                    null -> ""
                }
                return "with $what$tap$nonMana"
            }
    }

    // =============================================================================
    // Tap State (Entity)
    // =============================================================================

    @SerialName("IsTapped")
    @Serializable
    data object IsTapped : Entity {
        override val description: String = "tapped"
    }

    @SerialName("IsUntapped")
    @Serializable
    data object IsUntapped : Entity {
        override val description: String = "untapped"
    }

    // =============================================================================
    // Prepared (Entity)
    // =============================================================================

    /**
     * The permanent is prepared (Secrets of Strixhaven prepare): it has a castable copy of its
     * prepare spell in exile. Only a permanent with a prepare spell can be prepared, so this is
     * false for everything else. Negate with [Not] for "if this creature isn't prepared"
     * (Woodwork Prodigy, Paradox Shaper).
     */
    @SerialName("IsPrepared")
    @Serializable
    data object IsPrepared : Entity {
        override val description: String = "prepared"
    }

    // =============================================================================
    // Zone (Entity)
    // =============================================================================

    /**
     * The object is on the battlefield *right now*.
     *
     * Exists to cancel the last-known-information fallbacks that several Entity predicates carry.
     * [IsAttacking], for one, deliberately falls back to `EntitySnapshot.wasAttacking` once its
     * object has left the battlefield, because that is what a dies trigger asking "was it
     * attacking?" needs (Garna, Bloodfist of Keld). An ability asking whether its *own source* is
     * attacking **now** wants the opposite — an already-dead source must read as not attacking —
     * and gets it by composing `onBattlefield().attacking()`.
     */
    @SerialName("IsOnBattlefield")
    @Serializable
    data object IsOnBattlefield : Entity {
        override val description: String = "on the battlefield"
    }

    /**
     * The object is in [zone] *right now* — a zone-agnostic, current-location test. A spell is an
     * object on the stack (CR 112.1), so `InZone(Zone.STACK)` is "a spell" as a damage source
     * ("a spell you control would deal damage", Hostility): a spell stays on the stack until it has
     * finished resolving, so its damage is dealt from there. A pipeline collection re-reads it to
     * keep only the cards still where they were gathered ("…if you don't cast it, put that card
     * into your hand").
     *
     * Only true of an object that is still that object: a card that has since moved on is in its
     * new zone. For the battlefield prefer [IsOnBattlefield], which also cancels other predicates'
     * last-known fallbacks.
     */
    @SerialName("InZone")
    @Serializable
    data class InZone(val zone: com.wingedsheep.sdk.core.Zone) : Entity {
        override val description: String = when (zone) {
            com.wingedsheep.sdk.core.Zone.STACK -> "spell"
            else -> "in ${zone.displayName}"
        }
    }

    // =============================================================================
    // Combat (Entity)
    // =============================================================================

    /**
     * Attacking, and no other creature is attacking (CR 506.5 — "a creature is attacking alone if
     * it's attacking but no other creatures are").
     *
     * Belongs on the *target filter* rather than in an activation restriction: "target creature you
     * control that's attacking alone" is a targeting restriction, so CR 608.2b has to re-check it on
     * resolution and counter the ability when a second attacker showed up in response. An
     * `ActivationRestriction` is only consulted when the ability is activated.
     */
    @SerialName("IsAttackingAlone")
    @Serializable
    data object IsAttackingAlone : Entity {
        override val description: String = "attacking alone"
    }

    @SerialName("AttackingOrBlockingAlone")
    @Serializable
    data object AttackingOrBlockingAlone : Entity {
        override val description: String = "attacking or blocking alone"
    }

    @SerialName("IsAttacking")
    @Serializable
    data object IsAttacking : Entity {
        override val description: String = "attacking"
    }

    /**
     * Attacking one of *your* opponents — the player, not their planeswalkers or battles
     * (Oviya, Automech Artisan: "Each creature that's attacking one of your opponents has
     * trample"). "You" is the controller of the ability doing the asking, so this matches
     * regardless of who controls the attacker: a creature an ally controls that's attacking your
     * opponent qualifies, and a creature attacking *you* does not.
     *
     * Strictly narrower than [IsAttacking], which is also true of a creature attacking a
     * planeswalker or battle. Fails closed when there's no controller context to scope "your"
     * against.
     */
    @SerialName("IsAttackingAnOpponent")
    @Serializable
    data object IsAttackingAnOpponent : Entity {
        override val description: String = "attacking one of your opponents"
    }

    /** Unlike IsAttackingAnOpponent this includes their planeswalkers, but still excludes battles. */
    @SerialName("IsAttackingAnOpponentOrTheirPlaneswalkers")
    @Serializable
    data object IsAttackingAnOpponentOrTheirPlaneswalkers : Entity {
        override val description: String = "attacking your opponents or planeswalkers they control"
    }

    /**
     * Attacking a **battle** rather than a player or planeswalker (Rampaging Geoderm: "If it's
     * attacking a battle, put a +1/+1 counter on it instead"). Reads the attacker's declared
     * defender and asks whether that permanent is a battle in projected state (CR 310).
     *
     * No last-known fallback, for [IsAttackingAnOpponent]'s reason: the frozen snapshot records
     * only *that* the permanent was attacking, never whom.
     */
    @SerialName("IsAttackingABattle")
    @Serializable
    data object IsAttackingABattle : Entity {
        override val description: String = "attacking a battle"
    }

    /**
     * The defender-side mirror of [IsAttackingAnOpponent]: attacking *you* or a planeswalker
     * *you* control (Tomik, Wielder of Law: "if two or more of those creatures are attacking you
     * and/or planeswalkers you control"). "You" is the controller of the ability doing the asking,
     * so this matches regardless of who controls the attacker.
     *
     * Deliberately wider than the player-only scoping of
     * [com.wingedsheep.sdk.scripting.EventPattern.CreaturesAttackYouEvent]'s default: that trigger
     * implements CR 508.3b for Orim's Prayer, where an attacker pointed at your planeswalker does
     * *not* count. Cards that print "you and/or planeswalkers you control" want both, and this is
     * the predicate that says so. A creature attacking a *battle* you protect is not included —
     * "planeswalkers you control" is literal.
     *
     * No last-known fallback: like [IsAttackingAnOpponent], the frozen snapshot records only *that*
     * the permanent was attacking, never whom. Fails closed when there's no controller context to
     * scope "you" against.
     */
    /** Attacking the player, planeswalker, or battle defended by the reference's controller/team. */
    @SerialName("IsAttackingDefenderOf")
    @Serializable
    data class IsAttackingDefenderOf(
        val reference: com.wingedsheep.sdk.scripting.targets.EffectTarget.SingleEntity,
        /** Include shared-turn teammates for blocking. Disable for each attacker's own defending player. */
        val includeTeammates: Boolean = true
    ) : Entity {
        override val description: String = "attacking the defender of ${reference.description}"
    }

    /**
     * Attacking [player] themself — "target nontoken creature that's attacking **that player**"
     * (Echoing Assault, with `PlayerRef(Player.TriggeringPlayer)` bound by a per-attacked-player
     * `YouAttackEvent`). The player-only sibling of [IsAttackingDefenderOf], which also matches
     * attackers aimed at the reference's planeswalkers, battles and teammates; and the
     * reference-parameterised form of [IsAttackingEnchantedPlayer], which resolves its player from
     * the source's attachment during projection (where no trigger context exists).
     *
     * No last-known fallback, for [IsAttackingAnOpponent]'s reason. Fails closed when [player]
     * resolves to nothing.
     */
    @SerialName("IsAttackingPlayer")
    @Serializable
    data class IsAttackingPlayer(
        val player: com.wingedsheep.sdk.scripting.targets.EffectTarget,
        /** Also a planeswalker or battle they control: "attacking its owner or a permanent its owner controls" (Become the Pilot). */
        val orTheirPermanents: Boolean = false
    ) : Entity {
        override val description: String =
            "attacking ${player.description}" + if (orTheirPermanents) " or a permanent they control" else ""
    }

    @SerialName("IsAttackingYouOrYourPlaneswalkers")
    @Serializable
    data object IsAttackingYouOrYourPlaneswalkers : Entity {
        override val description: String = "attacking you or a planeswalker you control"
    }

    /**
     * Attacking the player the asking ability's *source* is attached to — "creatures attacking
     * enchanted player" (Curse of Hospitality). The attachment-scoped sibling of
     * [IsAttackingAnOpponent] and [IsAttackingYouOrYourPlaneswalkers]: those two scope the defender
     * against the ability's *controller*, and an Aura curse has to scope it against the player its
     * source enchants, who is neither the controller nor necessarily the only opponent.
     *
     * The defender must be the enchanted *player*, not a planeswalker they control or a battle they
     * protect — [com.wingedsheep.sdk.scripting.references.Player.EnchantedPlayer] only ever resolves
     * to a player, so those drop out by construction, the same way `getOpponents` makes them drop
     * out of [IsAttackingAnOpponent].
     *
     * No last-known fallback, for [IsAttackingAnOpponent]'s reason: the frozen snapshot records only
     * *that* a permanent was attacking, never whom. Fails closed when the source isn't an Aura
     * attached to a player.
     */
    @SerialName("IsAttackingEnchantedPlayer")
    @Serializable
    data object IsAttackingEnchantedPlayer : Entity {
        override val description: String = "attacking enchanted player"
    }

    @SerialName("IsBlocking")
    @Serializable
    data object IsBlocking : Entity {
        override val description: String = "blocking"
    }

    /** Attacker with blocked status, even after all its blockers leave combat */
    @SerialName("IsBlocked")
    @Serializable
    data object IsBlocked : Entity {
        override val description: String = "blocked"
    }

    /** Attacker with unblocked status after blockers are declared */
    @SerialName("IsUnblocked")
    @Serializable
    data object IsUnblocked : Entity {
        override val description: String = "unblocked"
    }

    /**
     * In the same combat band as the effect's source — i.e. the source creature itself, or a
     * creature sharing the source's band id (CR 702.22). Source-relative: resolves against the
     * source entity supplied in the evaluation context, so it only matches while that source is
     * attacking (band membership exists only during combat). Used for Camel's "this creature and
     * creatures banded with this creature".
     */
    @SerialName("InSameBandAsSource")
    @Serializable
    data object InSameBandAsSource : Entity {
        override val description: String = "in the same band as this creature"
    }

    /**
     * Creature that is blocking the effect's source — i.e. a blocker whose blocked-attacker set
     * contains the source entity supplied in the evaluation context. Source-relative; yields false
     * with no source context or outside combat. Used for "Whenever this becomes blocked, it deals N
     * damage to each creature blocking it" (Battle-Scarred Goblin).
     */
    @SerialName("IsBlockingSource")
    @Serializable
    data object IsBlockingSource : Entity {
        override val description: String = "blocking this creature"
    }

    /**
     * Creature the effect's source is blocking — an attacker in the source's blocked-attacker set,
     * read live from combat state (CR 509). The reverse direction of [IsBlockingSource].
     * Source-relative; yields false with no source context, outside combat, or once the source
     * stops blocking. "Prevent all damage that would be dealt to this creature by creatures it's
     * blocking" (Wall of Vapor, Wall of Shadows) as the source filter of a static `PreventDamage`.
     */
    @SerialName("IsBlockedBySource")
    @Serializable
    data object IsBlockedBySource : Entity {
        override val description: String = "this creature is blocking"
    }

    /**
     * Creature that is blocking the effect's source **or** being blocked by it — the live CR 509
     * pairing in either direction, read off the blocked-attacker sets rather than a snapshot.
     * Source-relative; yields false with no source context or outside combat.
     *
     * The live counterpart of [com.wingedsheep.sdk.scripting.effects.CardSource].LastKnownCombatPairedWithSource,
     * which answers the same question from a leaves-battlefield snapshot for a dies trigger. Use
     * this one while the source is still on the battlefield — "each creature blocking or blocked by
     * this creature" (Spitting Slug).
     */
    @SerialName("IsCombatPairedWithSource")
    @Serializable
    data object IsCombatPairedWithSource : Entity {
        override val description: String = "blocking or blocked by this creature"
    }

    /**
     * Blocking the entity an enclosing `ForEachInGroup` is iterating over — "creatures you control
     * blocking **that creature**" (Tidal Flats), where "that creature" is the loop's current
     * attacker rather than the effect's source. False outside such a loop.
     */
    @SerialName("IsBlockingIterationEntity")
    @Serializable
    data object IsBlockingIterationEntity : Entity {
        override val description: String = "blocking that creature"
    }

    /**
     * Blocking the creature [reference] names, read live from combat state (CR 509) — "each
     * creature blocking **it**", where "it" is a role the ability names rather than its source or a
     * loop variable: Ib Halfheart, Goblin Tactician's "whenever another Goblin you control becomes
     * blocked, sacrifice it. If you do, it deals 4 damage to each creature blocking it" reads
     * [com.wingedsheep.sdk.scripting.targets.EffectTarget.TriggeringEntity].
     *
     * Live, not remembered: once the referenced creature leaves combat its blockers stop matching.
     * To hold the group across a removal in the same resolution ("sacrifice it. If you do, … each
     * creature blocking it"), gather it into a collection *before* the removal. A reference that
     * resolves to nothing matches nothing; inert in group/projection and trigger-gating contexts.
     */
    @SerialName("IsBlockingEntity")
    @Serializable
    data class IsBlockingEntity(
        val reference: com.wingedsheep.sdk.scripting.targets.EffectTarget.SingleEntity,
        val eitherDirection: Boolean = false
    ) : Entity {
        override val description: String = if (eitherDirection) "blocking or blocked by ${reference.description}"
            else "blocking ${reference.description}"
    }

    /**
     * The candidate **is** the object [reference] names — an identity test, so negated with [Not]
     * it reads "other than it" against a role the ability names rather than its source: Torment of
     * Venom's "its controller loses 3 life unless they sacrifice **another** nonland permanent",
     * where "another" means other than the spell's target creature
     * ([com.wingedsheep.sdk.scripting.targets.EffectTarget.ContextTarget]). The source-, granter-
     * and triggering-entity roles keep their own predicates ([IsSource], [IsGrantingPermanent],
     * [IsTriggeringEntity]); this is the general form for every other reference.
     *
     * A reference that resolves to nothing matches nothing (so `Not(IsEntity(..))` excludes
     * nothing). A filter that outlives its resolution — a prevention shield, a "can't block this
     * turn" group — has the reference pinned to the object it names as the effect resolves
     * (Terrifying Presence: "prevent all combat damage that would be dealt by creatures other
     * than target creature this turn"); otherwise it is inert in group/projection and
     * trigger-gating contexts, which carry no references.
     */
    @SerialName("IsEntity")
    @Serializable
    data class IsEntity(
        val reference: com.wingedsheep.sdk.scripting.targets.EffectTarget.SingleEntity
    ) : Entity {
        override val description: String = reference.description
    }

    /**
     * A token that was *created by the effect's source permanent* — its provenance creator id (the
     * `CreatedByComponent` stamped when a `CreateTokenEffect` with `stampCreator = true` made it)
     * equals the source entity supplied in the evaluation context. Source-relative; yields false
     * for non-tokens, tokens with no recorded creator, and with no source context.
     *
     * Backs "tokens created with this creature" provenance (Tetravus: "exile any number of tokens
     * created with this creature"), which "{filter} tokens you control" cannot express when several
     * sources mint the same-named token.
     */
    @SerialName("CreatedBySource")
    @Serializable
    data object CreatedBySource : Entity {
        override val description: String = "created with this creature"
    }

    /**
     * The candidate object (a spell or permanent) is **not** currently the target of an ability on
     * the stack whose source is *another* permanent sharing the effect source's name. Source-relative:
     * reads `context.sourceId`'s name and excludes any stack ability targeting the candidate whose
     * source is a different battlefield permanent with the same name.
     *
     * Backs Goblin Artisans' self-referential targeting restriction: "counter target artifact spell
     * you control **that isn't the target of an ability from another creature named Goblin Artisans**"
     * — so two Goblin Artisans can't both lock onto the same artifact spell. Inert (always true) with
     * no source context.
     *
     * Name comparison reads the base `CardComponent.name`, not the Layer-1 projected name, so a
     * permanent that *copies* the source's name (Clone, Spy Kit) is not recognized as same-named —
     * an accepted edge for these self-referential restrictions.
     */
    @SerialName("NotTargetedByAbilityFromSameNamedSource")
    @Serializable
    data object NotTargetedByAbilityFromSameNamedSource : Entity {
        override val description: String =
            "that isn't the target of an ability from another source with the same name"
    }

    // =============================================================================
    // Summoning Sickness (Entity)
    // =============================================================================

    /**
     * Entered the battlefield this turn (has summoning sickness if creature).
     *
     * [underYourControl] narrows it to "entered the battlefield **under your control** this turn"
     * (Shaile, Dean of Radiance), as the object it is now; "you" is the effect source's controller.
     * Who controls it now doesn't matter: a creature that entered under your control and was then
     * stolen still matches, one that entered under an opponent's control and was then gained by you
     * doesn't (the card's ruling). A permanent that left and returned is a new object (CR 400.7) and
     * matches only if that later entry was under your control. It reads the per-player entry log, so
     * unlike the plain form it has no last-known answer once the permanent has left.
     */
    @SerialName("EnteredThisTurn")
    @Serializable
    data class EnteredThisTurn(
        val underYourControl: Boolean = false,
        val castByYou: Boolean = false
    ) : Entity {
        override val description: String = when {
            castByYou -> "you cast this turn"
            underYourControl -> "entered the battlefield under your control this turn"
            else -> "entered the battlefield this turn"
        }
    }

    /**
     * Entered the battlefield **since your last turn ended** (Premature Burial) — during any turn
     * after "your" most recent finished turn, this one included; "you" is the effect source's
     * controller. A player who hasn't finished a turn yet counts every entry since the game began.
     * A permanent that left and returned is a new object (CR 400.7), so only its latest entry counts.
     *
     * Closest types: [EnteredThisTurn] reads the entered-this-turn marker the next untap step
     * clears, so it can't see a creature that entered during an opponent's turn once yours has
     * begun; [AttackedLastTurn] is a combat record keyed to the permanent's controller, not to the
     * asking player's turn boundary. This one compares the permanent's entry turn with the asking
     * player's last-turn-ended record.
     */
    @SerialName("EnteredSinceYourLastTurnEnded")
    @Serializable
    data object EnteredSinceYourLastTurnEnded : Entity {
        override val description: String = "entered since your last turn ended"
    }

    /**
     * One of its activated abilities was activated this turn — loyalty, mana, crew or any other
     * (Cut Short's "planeswalker that was activated this turn"). Stays true after the ability
     * leaves the stack or the permanent loses the ability.
     */
    @SerialName("ActivatedThisTurn")
    @Serializable
    data object ActivatedThisTurn : Entity {
        override val description: String = "was activated this turn"
    }

    // =============================================================================
    // Tap History (History)
    // =============================================================================

    /**
     * This permanent has **become tapped exactly once so far this turn** — the live, state-side
     * reading of "if it's the first time that creature has become tapped this turn" (Captain
     * America, Living Legend).
     *
     * Reads the per-permanent tap counter the `tap()` atom maintains
     * (`HasBecomeTappedComponent`), so it answers *now* rather than repeating what was true when
     * some earlier event happened. That is the whole point of it: the clause it models is a printed
     * intervening "if" (CR 603.4), which is checked when the trigger event occurs **and again as the
     * ability resolves. Only a live read can make the second check mean anything** — a creature
     * untapped and tapped again in response has become tapped twice by resolution, so this predicate
     * turns false and the ability fizzles. The trigger-time half is carried separately by
     * `EventPattern.TapEvent.firstTimeEachTurn`, which reads the tap *event*; use them together, one
     * per check, and see `Conditions.TriggeringPermanentBecameTappedOnlyOnceThisTurn`.
     *
     * "Became tapped" is a transition (CR 701.26a — only untapped permanents can be tapped), so a
     * permanent that entered the battlefield tapped has become tapped zero times and does **not**
     * match; nor does one that has not been tapped at all this turn. Only a count of exactly one
     * matches. The count resets on a zone change (CR 400.7 — a new object) and expires on its own at
     * the turn boundary, with no end-of-turn cleanup to forget.
     */
    @SerialName("BecameTappedOnlyOnceThisTurn")
    @Serializable
    data object BecameTappedOnlyOnceThisTurn : History {
        override val description: String = "became tapped for the first time this turn"
    }

    // =============================================================================
    // Counter History (History)
    // =============================================================================

    /**
     * One or more counters were put on this permanent during the current turn — the filter-level
     * form of "…that you've put one or more +1/+1 counters on this turn".
     *
     * Backed by the per-permanent `ReceivedCountersThisTurnComponent`, which the counter-placement
     * paths stamp and end-of-turn cleanup clears. The facts are recorded **at placement time**, so
     * the predicate keeps matching after the counters themselves have been removed — which is what
     * the printed wording asks ("what you *put on* it", not "what is on it now"). Compose with
     * [HasCounter] when a card really does want counters still present.
     *
     * Both parameters default to the widest reading and narrow it along the two axes printed cards
     * vary:
     *  - [counterType] (e.g. `CounterType.PLUS_ONE_PLUS_ONE`) restricts it to one kind of counter, so a
     *    stun or shield counter doesn't satisfy a "+1/+1 counters" clause.
     *  - [placedByController] restricts it to counters put on by the permanent's own controller —
     *    the "**you've** put" half. Named for the controller rather than "you" because that is what
     *    the marker records (the placer is compared to the permanent's projected controller at
     *    placement time); on the "creature **you control**" filters these clauses always carry, the
     *    two readings coincide. An opponent proliferating your creature does not satisfy it.
     *
     * Used by Kid Loki ("Each creature you control that you've put one or more +1/+1 counters on
     * this turn has hexproof") at group-static scope, and — via
     * `Conditions.SourceReceivedCounterThisTurn`, which is `SourceMatches` over this predicate — by
     * Beast, Erudite Aerialist and Fractal Tender at source scope.
     */
    @SerialName("ReceivedCounterThisTurn")
    @Serializable
    data class ReceivedCounterThisTurn(
        val counterType: CounterType? = null,
        val placedByController: Boolean = false
    ) : History {
        // Rendered in the adjective slot a GameObjectFilter puts state predicates in, ahead of the
        // type word — so it reads as a bare qualifying phrase, like "was dealt damage this turn".
        // Kept as a *verb* phrase ("had … put on it …") rather than a subject-led one ("you've put
        // …") so it also reads correctly through `EntityMatches(Self, …)`, which renders a filter
        // as "if this ${filter.description}" — that is the source-scoped view this predicate backs
        // via `Conditions.SourceReceivedCounterThisTurn`.
        override val description: String = buildString {
            append("had ")
            append(counterType?.let { "one or more $it counters" } ?: "one or more counters")
            append(" put on it ")
            if (placedByController) append("by you ")
            append("this turn")
        }
    }

    // =============================================================================
    // Damage History (History)
    // =============================================================================

    /** Shares a name with a spell cast by any player during the current turn. */
    @SerialName("SharesNameWithSpellCastThisTurn")
    @Serializable
    data object SharesNameWithSpellCastThisTurn : History {
        override val description: String = "with the same name as a spell cast this turn"
    }

    /**
     * Has been dealt damage this turn. [damageType] narrows the kind: [DamageType.Any] (default) is
     * the bare "was dealt damage this turn" (Rooftop Assassin); [DamageType.NonCombat] is "if it
     * was dealt noncombat damage this turn" (Grisly Sigil); [DamageType.Combat] reads "was dealt
     * combat damage this turn". One per-turn marker on the permanent records both kinds, so every
     * window reads the same fact. Resets when the permanent changes zones (CR 400.7).
     */
    @SerialName("WasDealtDamageThisTurn")
    @Serializable
    data class WasDealtDamageThisTurn(
        val damageType: DamageType = DamageType.Any
    ) : History {
        override val description: String = buildString {
            append("was dealt ")
            if (damageType.description.isNotEmpty()) append(damageType.description).append(' ')
            append("damage this turn")
        }
    }

    /**
     * This permanent has *dealt* damage — the active voice, mirroring [WasDealtDamageThisTurn]'s
     * passive one. [thisTurnOnly] picks the window:
     *
     *  - `false` (default, the widest reading): ever, since it entered the battlefield — "as long as
     *    this creature hasn't dealt damage" (Karakyk Guardian), via `Conditions.SourceHasDealtDamage`.
     *  - `true`: during the current turn only — "target creature an opponent controls that dealt
     *    damage this turn" (Red Guardian, Super-Soldier).
     *
     * One fact, two windows, so both read the same per-permanent marker rather than a parallel
     * tracker: the engine's `HasDealtDamageComponent` records the turn number of the permanent's most
     * recent damage, which every damage-dealing path stamps. Presence answers the lifetime window;
     * comparing the stamp against the current turn answers the per-turn one. Nothing has to be
     * cleared at end of turn — a stale stamp simply stops matching once the turn number moves on —
     * and no damage path can record one window without recording the other.
     *
     * Both windows reset when the permanent changes zones (CR 400.7 — it comes back a new object with
     * no memory), which is what "that dealt damage this turn" asks for: the object in front of you
     * must be the one that dealt it.
     *
     * [combatOnly] narrows the damage *type*: `false` (default) counts combat and noncombat damage
     * alike, matching the bare "dealt damage" wording; `true` counts only combat damage, to any
     * recipient — "Ruric Thar has hexproof as long as they haven't dealt combat damage yet" (Ruric
     * Thar, Magecrusher), via `Conditions.SourceHasDealtCombatDamage`. The same marker records the
     * turn of the most recent *combat* damage beside the turn of the most recent damage of any kind,
     * so both windows work for both types.
     *
     * [recipient] narrows *what kind of object* was dealt the damage: [DamageRecipientKind.Any]
     * (default) counts every recipient; [DamageRecipientKind.Creature] only creatures — "if equipped
     * creature didn't deal combat damage to a creature this turn" (Thirsting Axe); and
     * [DamageRecipientKind.Player] only players. The marker keeps a stamp pair per recipient kind
     * beside the any-recipient one, so every combination of the three axes reads the same record. The
     * source-relative combat predicates ([DealtCombatDamageToSourceControllerThisTurn],
     * [ControllerDealtCombatDamageBySourceThisTurn]) stay separate because they scope by *which*
     * player, not by kind of recipient.
     */
    @SerialName("HasDealtDamage")
    @Serializable
    data class HasDealtDamage(
        val thisTurnOnly: Boolean = false,
        val combatOnly: Boolean = false,
        val recipient: DamageRecipientKind = DamageRecipientKind.Any
    ) : History {
        override val description: String = buildString {
            append(if (thisTurnOnly) "dealt " else "has dealt ")
            append(if (combatOnly) "combat damage" else "damage")
            when (recipient) {
                DamageRecipientKind.Any -> {}
                DamageRecipientKind.Creature -> append(" to a creature")
                DamageRecipientKind.Player -> append(" to a player")
            }
            if (thisTurnOnly) append(" this turn")
        }
    }

    /**
     * Dealt combat damage *this turn* to the player who controls the effect's source.
     * Source-relative: resolves `context.sourceId`'s controller and checks whether this
     * creature is recorded as having dealt combat damage to that player this turn. Used for
     * "...a creature that dealt combat damage to you this turn" edicts (Witch-king of Angmar).
     * Backed by a per-turn marker that records, per attacker, which players it connected with;
     * cleared at end-of-turn cleanup. Inert with no source context.
     */
    @SerialName("DealtCombatDamageToSourceControllerThisTurn")
    @Serializable
    data object DealtCombatDamageToSourceControllerThisTurn : History {
        override val description: String = "dealt combat damage to you this turn"
    }

    /**
     * Dealt damage — combat or noncombat — *this turn* to the player who controls the effect's
     * source: the any-damage sibling of [DealtCombatDamageToSourceControllerThisTurn]. "Exile target
     * creature that dealt damage to you this turn" (Reciprocate).
     *
     * Reads the candidate's own per-recipient damage memory (the turn it last dealt damage to each
     * player), so the creature must be the same object that dealt the damage — one that left the
     * battlefield and returned is a new object with no history (CR 400.7). Who controlled it when
     * it dealt the damage doesn't matter. Inert with no source context.
     */
    @SerialName("DealtDamageToSourceControllerThisTurn")
    @Serializable
    data object DealtDamageToSourceControllerThisTurn : History {
        override val description: String = "dealt damage to you this turn"
    }

    /**
     * Controlled by a player the effect's *source* dealt combat damage to this turn — the mirror of
     * [DealtCombatDamageToSourceControllerThisTurn]. Source-relative: reads the per-turn recipient
     * marker off `context.sourceId` and asks whether this permanent's controller is among the
     * players it connected with. Used for "…each nonland permanent whose controller was dealt combat
     * damage by this creature this turn" (Steel Hellkite).
     *
     * Controller is evaluated *now*, not at damage time (CR 608.2 — the ability checks the current
     * board): it doesn't matter who controlled the permanent when the damage was dealt, or whether
     * it was even on the battlefield then. Inert with no source context.
     */
    @SerialName("ControllerDealtCombatDamageBySourceThisTurn")
    @Serializable
    data object ControllerDealtCombatDamageBySourceThisTurn : History {
        override val description: String = "whose controller was dealt combat damage by this creature this turn"
    }

    /**
     * Was dealt damage this turn by the effect's *source* — the recipient-side view of the source's
     * per-turn damaged-creature record (the same record `Triggers` "a creature dealt damage by this
     * creature this turn dies" reads). Source-relative and inert with no source context.
     *
     * The record lives on the source and is dropped when the source leaves the battlefield
     * (CR 400.7), so the predicate stops matching once the source is gone — which is what Kumano's
     * "if a creature dealt damage by Kumano this turn would die, exile it instead" asks for: Kumano
     * must still be on the battlefield (or leaving simultaneously) for the replacement to apply.
     */
    @SerialName("WasDealtDamageBySourceThisTurn")
    @Serializable
    data object WasDealtDamageBySourceThisTurn : History {
        override val description: String = "dealt damage by this creature this turn"
    }

    /**
     * **Dealt** damage this turn to the effect's *source* — the active-voice mirror of
     * [WasDealtDamageBySourceThisTurn]: "each creature that dealt damage to it this turn" (Brine
     * Hag). Reads the *candidate's* own per-turn record of the creatures it damaged, so it keeps
     * matching after the source has died — which is the only time Brine Hag's dies trigger asks.
     * The record is dropped when the candidate leaves the battlefield (CR 400.7). Source-relative
     * and inert with no source context.
     *
     * Closest types: [WasDealtDamageBySourceThisTurn] is the opposite direction and reads the
     * *source's* record, deliberately dropped when the source leaves the battlefield (Kumano's
     * rulings need that), so a direction axis on it could not give this one the lifetime it needs;
     * [WasDealtDamageThisTurnBy] filters the candidate's damage *sources*, not its recipients.
     */
    @SerialName("DealtDamageToSourceThisTurn")
    @Serializable
    data object DealtDamageToSourceThisTurn : History {
        override val description: String = "that dealt damage to it this turn"
    }

    /**
     * Was dealt damage this turn by a source matching [sourceFilter], judged as that source stood
     * *when it dealt the damage* — "a creature dealt damage this turn by a source you controlled"
     * (Etching of Kumano: `GameObjectFilter.Any.youControl()`). Reads the candidate's own per-turn
     * record of the sources that damaged it, each frozen at damage time, so a source that has since
     * left the battlefield or changed control still counts as it was then. "You" in the filter is
     * the effect source's controller.
     *
     * The record holds each source's controller, whether it was a creature, an instant or a
     * sorcery, its subtypes and its name, so [sourceFilter] may use `youControl()` /
     * `opponentControls()`, `Creature`, `InstantOrSorcery` (the house reading of "a spell" that
     * deals damage), `withSubtype(...)`, `named(...)` and `or` unions of them — the same reading
     * Shelob's "dealt damage this turn by a Spider you controlled" trigger gives its source filter.
     * Anything else fails closed. Creatures and planeswalkers both keep the record, and a damage
     * trigger's recipient filter reads it as of that damage, the hit included — "is dealt excess
     * damage, if a Giant, Wizard, or spell you controlled dealt damage to it this turn" (Aegar, the
     * Freezing Flame) still matches a permanent that damage destroyed.
     *
     * Closest types: [WasDealtDamageBySourceThisTurn] names one specific source and reads that
     * source's record, which is dropped when it leaves the battlefield (its cards' rulings need
     * that); [WasDealtDamageThisTurn] has no source axis at all. Source-relative and inert with no
     * source context.
     */
    @SerialName("WasDealtDamageThisTurnBy")
    @Serializable
    data class WasDealtDamageThisTurnBy(val sourceFilter: GameObjectFilter) : History {
        override val description: String = "dealt damage this turn by a ${sourceFilter.description} source"

        override fun applyTextReplacement(replacer: TextReplacer): History {
            val newSourceFilter = sourceFilter.applyTextReplacement(replacer)
            return if (newSourceFilter !== sourceFilter) copy(sourceFilter = newSourceFilter) else this
        }
    }

    /**
     * Was on the battlefield **untapped when this turn began**, as the same object it is now — "if
     * Rasputin started the turn untapped". Read off a snapshot of untapped permanents taken at turn
     * start, before the untap step, so untapping during it doesn't count; a permanent that entered
     * this turn (or left and returned) never matches, and tapping or untapping it later in the turn
     * doesn't change the answer. A phased-out permanent is treated as though it doesn't exist
     * then, so it didn't start the turn untapped. Control changes don't matter.
     *
     * Closest types: [ControlledContinuouslySince] reads the same turn-start identity snapshot but asks
     * about control continuity, which a control change breaks and tapping doesn't; [IsTapped] is the
     * live state, which the untap step has already rewritten by the upkeep.
     */
    @SerialName("StartedTurnUntapped")
    @Serializable
    data object StartedTurnUntapped : History {
        override val description: String = "started the turn untapped"
    }

    /**
     * Controlled by its current controller without interruption from the moment [since] names — as this same object,
     * so entering, blinking or any control interruption breaks it and regaining control doesn't
     * restore it; haste doesn't matter. [ControlMark.TURN_BEGAN] is Nettling Imp's "continuously
     * controlled since the beginning of the turn"; [ControlMark.YOUR_LAST_UPKEEP] is the negation of
     * echo's "came under your control since the beginning of your last upkeep" (CR 702.30a), where
     * during its controller's upkeep "last" means the upkeep before this one.
     *
     * Closest types: [EnteredThisTurn] asks about entering, which a control change doesn't touch;
     * [StartedTurnUntapped] reads the turn-start snapshot for tap state, not control.
     */
    @SerialName("ControlledContinuouslySince")
    @Serializable
    data class ControlledContinuouslySince(val since: ControlMark) : History {
        override val description: String = when (since) {
            ControlMark.TURN_BEGAN -> "controlled continuously since the beginning of the turn"
            ControlMark.YOUR_LAST_UPKEEP -> "controlled continuously since the beginning of its controller's last upkeep"
        }
    }

    /**
     * Was declared as an attacker at least once during the current turn (set during the
     * declare-attackers step, CR 508.1). Backed by every player's
     * [com.wingedsheep.engine.state.components.combat.PlayerAttackersThisTurnComponent] (which
     * the engine already maintains for raid / "attacked this turn" tribal triggers), so it
     * does not need a separate per-entity marker. Survives leaving combat / blockers being
     * declared; cleared at end-of-turn cleanup alongside the player marker.
     */
    @SerialName("AttackedThisTurn")
    @Serializable
    data object AttackedThisTurn : History {
        override val description: String = "attacked this turn"
    }

    /** Declared as attacking you directly this turn. Attacks on battles or planeswalkers do not count. */
    @SerialName("AttackedYouThisTurn")
    @Serializable
    data object AttackedYouThisTurn : History {
        override val description: String = "attacked you this turn"
    }

    /**
     * Was declared as attacking a **battle** at least once during the current turn — "as long as
     * it attacked a battle this turn" (War Historian). The battle-scoped sibling of
     * [AttackedThisTurn], backed by the same per-turn attacker records, stamped at declaration
     * (CR 508.1) and cleared in cleanup. Stays true after the creature leaves combat, changes
     * controller, or the battle it attacked is defeated; false for a creature that left the
     * battlefield and came back, which is a new object (CR 400.7).
     */
    @SerialName("AttackedABattleThisTurn")
    @Serializable
    data object AttackedABattleThisTurn : History {
        override val description: String = "attacked a battle this turn"
    }

    /**
     * The creature **couldn't have been declared as an attacker** this turn — the "except for
     * creatures that couldn't attack" clause of Season of the Witch, which spares a creature that
     * had no choice in the matter rather than punishing it for staying home.
     *
     * The reasons a creature had no choice. Who may be declared, and by whom, is CR 508.1a:
     *
     *  - **its controller wasn't attacking this turn.** Only the active player declares attackers,
     *    so every creature an opponent controls is spared — the sweep is one-sided in practice,
     *    hitting only the creatures that skipped the turn's Declare Attackers Step. In a
     *    shared-team-turns format the whole active team counts (CR 805.10b).
     *  - **no Declare Attackers Step happened at all.** The clause above asks whose turn it is,
     *    which is not the same question: an effect that skips the combat phase (False Peace,
     *    Fatespinner) means nobody was ever offered the choice, so nobody stayed home by choice.
     *  - **summoning sickness** — it entered this turn without haste.
     *
     * And the attack *restrictions*, CR 508.1c: **defender** (CR 702.3b) or a **"can't attack"**
     * effect (Pacifism). All of these read from projected state where they can, so granted/removed
     * keywords and effects count.
     *
     * It deliberately does *not* re-run the full declare-attackers legality check — that needs a
     * chosen defending player and a `CardRestrictionsError`-style card registry, neither of which
     * exists in predicate evaluation — so a creature kept home only by a card-specific "can't
     * attack unless …" restriction is not spared, and neither is one that came under its
     * controller's control this turn without entering the battlefield. Pair with [AttackedThisTurn]
     * negated to get "didn't attack and could have".
     */
    @SerialName("CouldNotHaveAttackedThisTurn")
    @Serializable
    data object CouldNotHaveAttackedThisTurn : History {
        override val description: String = "couldn't attack"
    }

    /**
     * Was declared as an attacker during its controller's **most recent own turn** — "it attacked
     * during your last turn". Backed by `PlayerAttackersLastTurnComponent`, which the cleanup step
     * rolls over from the this-turn set on that player's own turn only, so an intervening
     * opponent's turn can't blank it.
     *
     * Distinct from [AttackedThisTurn] in both direction and lifetime: this one is false on the
     * turn the creature actually attacked and true on the next one. It is what gates the untap step
     * for Goblin Rock Sled and Tangle Kelp ("doesn't untap during your untap step if it attacked
     * during your last turn") — the untap step runs before that turn's cleanup, so the record it
     * reads is genuinely the previous turn's.
     */
    @SerialName("AttackedLastTurn")
    @Serializable
    data object AttackedLastTurn : History {
        override val description: String = "attacked during its controller's last turn"
    }

    /** Participants in a fight qualify even when they dealt no damage. */
    @SerialName("FoughtThisTurn")
    @Serializable
    data object FoughtThisTurn : History {
        override val description: String = "fought this turn"
    }

    /**
     * Was declared as an attacker at least once during the current combat (CR 508.1). Backed by the
     * per-entity `AttackedThisCombatComponent` marker, stamped at attacker-declaration time and
     * cleared when the combat phase ends. Resets between multiple combats in one turn, and survives
     * the creature being removed from combat. Pairs with [BlockedThisCombat] for Clockwork Avian's
     * end-of-combat "if this creature attacked or blocked this combat" counter shed.
     */
    @SerialName("AttackedThisCombat")
    @Serializable
    data object AttackedThisCombat : History {
        override val description: String = "attacked this combat"
    }

    /**
     * Was declared as a blocker at least once during the current combat (CR 509.1). Backed by the
     * per-entity `BlockedThisCombatComponent` marker, stamped at blocker-declaration time and cleared
     * when the combat phase ends. Survives the blocked attacker dying (which clears the live
     * `BlockingComponent`), so it still reads true at end of combat.
     */
    @SerialName("BlockedThisCombat")
    @Serializable
    data object BlockedThisCombat : History {
        override val description: String = "blocked this combat"
    }

    /**
     * Was declared as a blocker at least once **this turn** (CR 509.1). Backed by the per-entity
     * `BlockedThisTurnComponent`, stamped at blocker declaration and cleared at end of turn — so,
     * unlike [BlockedThisCombat], it survives into the postcombat main phase and across a second
     * combat in the same turn.
     *
     * Pairs with [AttackedThisTurn] for "unless it attacked or blocked this turn" (Lurker).
     */
    @SerialName("BlockedThisTurn")
    @Serializable
    data object BlockedThisTurn : History {
        override val description: String = "blocked this turn"
    }

    /**
     * This very object did any of [deeds] since *your* last upkeep, across turns and whoever controls
     * it: "attacked or blocked" (Shape of the Wiitigo), "blocked or been blocked" (Wiitigo). "You" is
     * the asking player. During your upkeep that is everything since your previous upkeep step.
     */
    @SerialName("CombatSinceYourLastUpkeep")
    @Serializable
    data class CombatSinceYourLastUpkeep(val deeds: Set<CombatDeed>) : History {
        init {
            require(deeds.isNotEmpty()) { "Name what it did in combat: an empty set matches nothing" }
        }

        override val description: String = deeds.joinToString(" or ") { it.phrase } + " since your last upkeep"
    }

    /**
     * This card is currently in a graveyard *and* was put there during the current turn,
     * from any zone — the battlefield, but equally the library (mill), the hand (discard),
     * or the stack (a countered or resolved spell). Used as a target predicate on
     * graveyard-zone filters:
     *
     *  - Abyssal Harvester (FDN): "target creature card from a graveyard that was put
     *    there this turn".
     *
     * The zone-restricted sibling is [PutIntoGraveyardFromBattlefieldThisTurn]; both read
     * the same `PutIntoGraveyardThisTurnComponent` (see that predicate's doc for the
     * component's lifecycle), this one ignoring its `fromBattlefield` flag.
     *
     * Pair with `CardPredicate.IsCreature` (or any other card-predicate constraint) to
     * express the full Abyssal Harvester filter.
     */
    @SerialName("PutIntoGraveyardThisTurn")
    @Serializable
    data object PutIntoGraveyardThisTurn : History {
        override val description: String = "put into a graveyard this turn"
    }

    /** Like [PutIntoGraveyardThisTurn] but with a library origin, including revealing cards
     * then putting them into the graveyard, which [MilledThisTurn] specifically excludes. */
    @SerialName("PutIntoGraveyardFromLibraryThisTurn")
    @Serializable
    data object PutIntoGraveyardFromLibraryThisTurn : History {
        override val description: String = "put into a graveyard from a library this turn"
    }

    /**
     * This card is currently in a graveyard *and* was put there from the battlefield
     * during the current turn. The zone-restricted sibling of [PutIntoGraveyardThisTurn].
     * Used as a target predicate on graveyard-zone filters:
     *
     *  - Samwise the Stouthearted (LTR): "target permanent card in your graveyard
     *    that was put there from the battlefield this turn"
     *  - Lobelia Sackville-Baggins (LTR): same predicate on an opponent's graveyard.
     *
     * Backed by the `PutIntoGraveyardThisTurnComponent` on the card entity, whose
     * `fromBattlefield` flag this predicate additionally requires. The component is set by
     * `ZoneTransitionService` on every arrival in a graveyard, and stripped when the card
     * leaves the graveyard so a later arrival by a different route does not carry the
     * earlier "from battlefield" claim. It carries no turn number — `BeginningPhaseManager`
     * wipes it from every entity during the untap step of each turn, which is what gives both
     * predicates their per-turn semantics.
     *
     * Pair with `CardPredicate.IsPermanent` (or any other card-predicate constraint)
     * to express the full Samwise / Lobelia filter.
     */
    @SerialName("PutIntoGraveyardFromBattlefieldThisTurn")
    @Serializable
    data object PutIntoGraveyardFromBattlefieldThisTurn : History {
        override val description: String = "put into a graveyard from the battlefield this turn"
    }

    /**
     * This card is currently in a graveyard *and* got there by being milled (CR 701.17) this
     * turn — Raul, Trouble Shooter's "cards in your graveyard that were milled this turn", Tato
     * Farmer's "target land card in a graveyard that was milled this turn". A card put there from
     * the library any other way (surveil, "put the top card into your graveyard") doesn't count.
     *
     * The mill-restricted sibling of [PutIntoGraveyardThisTurn]: same
     * `PutIntoGraveyardThisTurnComponent` and lifecycle, additionally requiring its `milled` flag.
     */
    @SerialName("MilledThisTurn")
    @Serializable
    data object MilledThisTurn : History {
        override val description: String = "milled this turn"
    }

    /** The surveil route of a library-to-graveyard move. Neither mill nor arbitrary library moves qualify. */
    @SerialName("SurveilledThisTurn")
    @Serializable
    data object SurveilledThisTurn : History {
        override val description = "you surveilled this turn"
    }

    /** Status changed this turn, independent of entry time or present face. */
    @SerialName("TurnedFaceUpThisTurn")
    @Serializable
    data object TurnedFaceUpThisTurn : History {
        override val description = "turned face up this turn"
    }

    /**
     * This card is currently in a graveyard *and* its owner discarded it this turn — Shadow of the
     * Grave's "all cards in your graveyard that you cycled or discarded this turn". Any discard
     * counts (a cycling cost, an opponent's discard effect); so does a madness card its owner
     * discarded into exile and didn't cast, which then went to the graveyard (CR 400.7k).
     * A discarded card that later left the graveyard and came back, or was cast, is a new object
     * and doesn't count (CR 400.7).
     *
     * The discard-route sibling of [MilledThisTurn], but read off the discarder's per-turn discard
     * record (the one that gates Mayhem) rather than the graveyard stamp, because the madness route
     * reaches the graveyard by a non-discard move.
     */
    @SerialName("DiscardedThisTurn")
    @Serializable
    data object DiscardedThisTurn : History {
        override val description: String = "discarded this turn"
    }

    /**
     * This card is currently in a graveyard *and* was put there during the current combat phase
     * (CR 506.1: beginning of combat through end of combat step), from any zone — Storrev,
     * Devkarin Lich's "target creature or planeswalker card in your graveyard that wasn't put
     * there this combat" (negated with [Not]). A card that arrived during an earlier combat
     * phase of the same turn doesn't count.
     *
     * The combat-scoped sibling of [PutIntoGraveyardThisTurn]: same
     * `PutIntoGraveyardThisTurnComponent` and lifecycle, additionally requiring its
     * `duringCombat` flag, which is set when the arrival happens in the combat phase and
     * cleared when that combat phase ends.
     */
    @SerialName("PutIntoGraveyardThisCombat")
    @Serializable
    data object PutIntoGraveyardThisCombat : History {
        override val description: String = "put into a graveyard this combat"
    }

    /**
     * This card is currently in a hand *and* got there by being drawn (CR 121.1) this turn —
     * Sylvan Library's "choose two cards in your hand drawn this turn". A card put into a hand any
     * other way (a bounce, a tutor, a replaced draw) doesn't count, and neither does a drawn card
     * that left the hand and came back (CR 400.7 — it is a new object).
     *
     * The hand-side sibling of [MilledThisTurn]: a per-card `DrawnThisTurnComponent` stamped by
     * every draw and pinned to the hand object it produced (any later zone change mints a new
     * object, so the stamp stops matching), and wiped from every card at the start of each turn.
     */
    @SerialName("DrawnThisTurn")
    @Serializable
    data object DrawnThisTurn : History {
        override val description: String = "drawn this turn"
    }

    /**
     * This creature was paired in a block, in the given [direction], with a creature that matched
     * [partner] at the moment of the pairing, at some point during the current turn. Used as a
     * target predicate:
     *
     *  - You Cannot Pass! (LTR): "Destroy target creature that blocked or was blocked by a
     *    legendary creature this turn." (`partner = Creature.legendary()`)
     *  - Time to Reflect (AKH): "Exile target creature that blocked or was blocked by a Zombie this
     *    turn." (`partner = Creature.withSubtype("Zombie")`)
     *
     * Backed by the turn-scoped `CombatPartnersThisTurnComponent`, which freezes each partner's
     * characteristics (types, subtypes, supertypes, colours, controller, token-ness) at block
     * declaration, so the predicate keeps matching after that partner has left the battlefield —
     * an embalmed Zombie token included — or stopped matching [partner] (You Cannot Pass!'s
     * ruling), and is cleared at end-of-turn cleanup. The filter is read against that snapshot:
     * card predicates and "you control" read as they stood then; state predicates the snapshot
     * can't answer fail closed. Distinct from the combat-only [IsBlocking]/[IsBlocked] predicates,
     * and from [BlockPairedWithEntity], which names one specific partner.
     */
    @SerialName("BlockPairedWithMatchingThisTurn")
    @Serializable
    data class BlockPairedWithMatchingThisTurn(
        val partner: GameObjectFilter,
        val direction: BlockDirection = BlockDirection.EITHER
    ) : History {
        override val description: String
            get() {
                if (direction == BlockDirection.BLOCKED_BY && partner == GameObjectFilter.Any) {
                    return "that was blocked this turn"
                }
                val noun = partner.description
                val partnerText = (if (noun.firstOrNull()?.lowercaseChar() in VOWELS) "an " else "a ") + noun
                return when (direction) {
                    BlockDirection.EITHER -> "that blocked or was blocked by $partnerText this turn"
                    BlockDirection.BLOCKED -> "that blocked $partnerText this turn"
                    BlockDirection.BLOCKED_BY -> "that was blocked by $partnerText this turn"
                }
            }

        private companion object {
            val VOWELS = setOf('a', 'e', 'i', 'o', 'u')
        }

        override fun applyTextReplacement(replacer: TextReplacer): History {
            val newPartner = partner.applyTextReplacement(replacer)
            return if (newPartner !== partner) copy(partner = newPartner) else this
        }
    }

    /**
     * This creature was paired in a block with the creature [reference] names during [window] — the
     * current turn, or only the combat in progress — in the given [direction]; the relational
     * sibling of [BlockPairedWithMatchingThisTurn]:
     *
     *  - [BlockDirection.EITHER] — "all creatures that blocked or were blocked by **it** this turn"
     *    (Gaze of the Gorgon).
     *  - [BlockDirection.BLOCKED_BY] — "all creatures that were blocked by **that creature** this
     *    turn" (Glyph of Doom), "target creature that **target Wall** blocked this turn" (Glyph of
     *    Delusion), "each creature **it** blocked this combat" (Cathedral Membrane,
     *    [BlockHistoryWindow.THIS_COMBAT]).
     *  - [BlockDirection.BLOCKED] — "creatures that blocked **it** this turn".
     *
     * Backed by block records stamped on both creatures of a blocking pair at block declaration
     * (each side recording which way the block went): a turn-scoped one cleared at end-of-turn
     * cleanup, and a combat-scoped one cleared when the combat phase ends. Either way it covers
     * blocks made before the effect existed and keeps matching after the pairing ended — the
     * referenced creature leaving the battlefield or either creature being removed from combat.
     * A reference that resolves to nothing matches nothing.
     *
     * In a delayed trigger, [EffectTarget.TriggeringEntity] names the trigger's watched entity — a
     * step-based `CreateDelayedTriggerEffect` exposes its baked `watchedTarget` that way.
     */
    @SerialName("BlockPairedWithEntity")
    @Serializable
    data class BlockPairedWithEntity(
        val reference: com.wingedsheep.sdk.scripting.targets.EffectTarget.SingleEntity,
        val direction: BlockDirection = BlockDirection.EITHER,
        val window: BlockHistoryWindow = BlockHistoryWindow.THIS_TURN
    ) : History {
        override val description: String = when (direction) {
            BlockDirection.EITHER -> "that blocked or was blocked by ${reference.description} ${window.phrase}"
            BlockDirection.BLOCKED -> "that blocked ${reference.description} ${window.phrase}"
            BlockDirection.BLOCKED_BY -> "that was blocked by ${reference.description} ${window.phrase}"
        }
    }

    // =============================================================================
    // Face-Down State (Entity)
    // =============================================================================

    /** Is face-down (morph, manifest) */
    @SerialName("IsFaceDown")
    @Serializable
    data object IsFaceDown : Entity {
        override val description: String = "face-down"
    }

    /** Is face-up (not face-down) */
    @SerialName("IsFaceUp")
    @Serializable
    data object IsFaceUp : Entity {
        override val description: String = "face-up"
    }

    // =============================================================================
    // Commander designation (Entity)
    // =============================================================================

    /**
     * Is a **commander** — any player's (CR 903.3). Being a commander is "not a characteristic of
     * the object represented by the card; rather, it is an attribute of the card itself", so it
     * survives zone changes and face-down status, and a copy of a commander (token or Clone) is
     * not one. Compose with a zone: "you control a commander" is a battlefield permanent that is a
     * commander (CR 903.3d) — `Conditions.YouControlACommander`.
     */
    @SerialName("IsCommander")
    @Serializable
    data object IsCommander : Entity {
        override val description: String = "commander"
    }

    /**
     * Is a **transformed permanent** (CR 701.27g): a nonmodal double-faced permanent on the
     * battlefield with its back face up — a Siege cast transformed, a werewolf flipped at night, a
     * saga that exiled itself back transformed. A permanent sitting on its front face is never
     * transformed, even if it was back-face-up earlier; modal double-faced permanents and melded
     * permanents never are either, whichever face is up (MOM release notes).
     *
     * This is the *state*, not the card: [CardPredicate.IsDoubleFaced] answers "is this a
     * double-faced card" in every zone, and is true of a front-face-up werewolf too.
     */
    @SerialName("IsTransformed")
    @Serializable
    data object IsTransformed : Entity {
        override val description: String = "transformed"
    }

    /** Has a morph ability (has MorphDataComponent) */
    @SerialName("HasMorphAbility")
    @Serializable
    data object HasMorphAbility : Entity {
        override val description: String = "with a morph ability"
    }

    /** The printed partnership ability, including on cards in a library. */
    @SerialName("HasDoctorsCompanion")
    @Serializable
    data object HasDoctorsCompanion : Entity {
        override val description: String = "with Doctor's companion"
    }

    /**
     * Has a **disguise** ability (CR 702.168) — the printed keyword, read off the card definition,
     * so it answers the same in every zone.
     *
     * Deliberately *not* folded into [HasMorphAbility], which asks "can this be turned face up by a
     * morph-family procedure" and therefore also answers true for a permanent that is face down for
     * some other reason. Disguise is a printed ability of a card, and Expose the Culprit's "any
     * number of face-up creatures you control **with disguise**" asks about the card's abilities
     * while it is face **up** — a moment at which no turn-up procedure exists to inspect. A cloaked
     * permanent is face down without having disguise; a card with disguise sitting in hand has it
     * without being face down. This predicate is the printed-ability half only.
     */
    @SerialName("HasDisguiseAbility")
    @Serializable
    data object HasDisguiseAbility : Entity {
        override val description: String = "with disguise"
    }

    // =============================================================================
    // Counters (Entity)
    // =============================================================================

    /**
     * Has at least [minCount] counters of the specified type. The default `1` is "with a [kind]
     * counter on it"; a larger [minCount] is the threshold form, "creatures you control with three
     * or more +1/+1 counters on them" (Runadi, Behemoth Caller) — the filter-level twin of
     * `Conditions.SourceCounterCountAtLeast`.
     */
    @SerialName("HasCounter")
    @Serializable
    data class HasCounter(val counterType: CounterType, val minCount: Int = 1) : Entity {
        init {
            require(minCount >= 1) { "HasCounter.minCount must be at least 1, was $minCount" }
        }

        override val description: String =
            if (minCount == 1) "with a ${counterType.printed} counter"
            else "with $minCount or more ${counterType.printed} counters"
    }

    /** Has a sticker on it (CR 123), of [kind] when given. Stickers aren't counters, so [HasCounter] never sees them. */
    @Serializable
    @SerialName("HasSticker")
    data class HasSticker(val kind: com.wingedsheep.sdk.model.StickerKind? = null) : Entity {
        override val description: String get() = when (kind) {
            null -> "with a sticker"
            com.wingedsheep.sdk.model.StickerKind.ART, com.wingedsheep.sdk.model.StickerKind.ABILITY ->
                "with an ${kind.label} sticker"
            else -> "with a ${kind.label} sticker"
        }
    }

    /**
     * [counterType] counters can be put on it: no "can't have counters put on it" effect, all-kinds
     * (Solemnity) or for that kind (Blightbeetle), applies. A cost that puts a counter on something
     * can only be paid with such an object (CR 614.17b). An effect needs no such filter: it simply
     * places nothing.
     */
    @SerialName("CanReceiveCounter")
    @Serializable
    data class CanReceiveCounter(val counterType: CounterType) : Entity {
        override val description: String = "that can have ${counterType.printed} counters put on it"
    }

    /** Has any counter of any type */
    @SerialName("HasAnyCounter")
    @Serializable
    data object HasAnyCounter : Entity {
        override val description: String = "with counters"
    }

    // =============================================================================
    // Relative Power (Entity)
    // =============================================================================

    /** Has the greatest power among creatures its controller controls */
    @SerialName("HasGreatestPower")
    @Serializable
    data object HasGreatestPower : Entity {
        override val description: String = "with the greatest power"
    }

    /**
     * Has the least power among *all* creatures on the battlefield (global scope, both players),
     * not just the ones its controller controls. On a tie every creature sharing the minimum
     * matches, so a downstream "choose one" selection breaks the tie (Drop of Honey: "destroy the
     * creature with the least power … if two or more are tied, you choose one").
     */
    @SerialName("HasLeastPowerAmongAllCreatures")
    @Serializable
    data object HasLeastPowerAmongAllCreatures : Entity {
        override val description: String = "with the least power"
    }

    /**
     * Has the greatest mana value among *all* creatures on the battlefield (global scope, both
     * players), not just the ones its controller controls. Ties match every creature sharing the
     * maximum — "if there's a tie for highest mana value, all of those creatures" (Favor of the
     * Mighty, 2007-10-01).
     *
     * Mana value is read off the printed mana cost, so an X in it counts as 0 (CR 202.3b) and a
     * face-down creature — which has no mana cost — counts as 0. The mirror of
     * [HasLeastPowerAmongAllCreatures] on the mana-value axis; unlike [HasLeastManaValueAmong] its
     * candidate set is fixed rather than filter-supplied, which is what lets the continuous-effect
     * projection pass evaluate it (a static ability's affected set is resolved without an
     * ability-controller context).
     */
    @SerialName("HasGreatestManaValueAmongAllCreatures")
    @Serializable
    data object HasGreatestManaValueAmongAllCreatures : Entity {
        override val description: String = "with the greatest mana value"
    }

    /**
     * Has the least mana value among battlefield permanents matching [candidates]. Ties match every
     * permanent sharing the minimum, allowing ordinary target selection to choose among them.
     */
    @SerialName("HasLeastManaValueAmong")
    @Serializable
    data class HasLeastManaValueAmong(
        val candidates: GameObjectFilter
    ) : Entity {
        override val description: String = "with the least mana value among ${candidates.description}"

        override fun applyTextReplacement(replacer: TextReplacer): Entity {
            val newCandidates = candidates.applyTextReplacement(replacer)
            return if (newCandidates !== candidates) copy(candidates = newCandidates) else this
        }
    }

    /** Has the least power among creatures its controller controls */
    @SerialName("HasLeastPower")
    @Serializable
    data object HasLeastPower : Entity {
        override val description: String = "with the least power"
    }

    /** Is its controller's Ring-bearer (CR 701.54). Used for "you control a Ring-bearer" conditions. */
    @SerialName("IsRingBearer")
    @Serializable
    data object IsRingBearer : Entity {
        override val description: String = "that's a Ring-bearer"
    }

    /**
     * Is soulbond-**paired** with another creature (CR 702.95b). Negate with [Not] for the
     * "unpaired" adjective the soulbond abilities themselves use ("another unpaired creature you
     * control") — see `GameObjectFilter.paired()` / `.unpaired()`.
     *
     * Deliberately not source-relative: this asks whether the candidate is paired *at all*, so it
     * evaluates the same way in a gather filter, a target filter, and a `Conditions.SourceMatches`
     * gate. "Paired **with the source** specifically" is a different question, answered by
     * [com.wingedsheep.sdk.scripting.filters.unified.Scope.SoulbondPair].
     */
    @SerialName("IsPaired")
    @Serializable
    data object IsPaired : Entity {
        override val description: String = "paired"
    }

    /**
     * Is soulbond-paired (CR 702.95b) with a creature matching [partner] — the relational sibling
     * of [IsPaired]: "can't attack or block unless it's paired with a creature with soulbond"
     * (Flowering Lumberknot, `partner = Creature.withKeyword(SOULBOND)`), and, with
     * `partner = Any.withStatePredicate(IsEntity(target))`, "the creature paired with
     * the target" (Joint Assault's "that creature also gets +2/+2").
     *
     * Reads the live link like [IsPaired], so a partner that has left the battlefield counts as
     * no partner at once (CR 702.95e). [partner] is matched against the projected partner with
     * the asking ability's context. Fails closed in the group/projection and trigger-gating
     * contexts that can't evaluate a nested filter.
     */
    @SerialName("IsPairedWith")
    @Serializable
    data class IsPairedWith(val partner: GameObjectFilter) : Entity {
        override val description: String = "paired with ${partner.description}"

        override fun applyTextReplacement(replacer: TextReplacer): Entity {
            val newPartner = partner.applyTextReplacement(replacer)
            return if (newPartner !== partner) copy(partner = newPartner) else this
        }
    }

    // =============================================================================
    // Equipment / Auras (Entity)
    // =============================================================================

    /** Has at least one Equipment attached */
    @SerialName("IsEquipped")
    @Serializable
    data object IsEquipped : Entity {
        override val description: String = "equipped"
    }

    /**
     * Has at least one Aura attached — the MTG adjective "enchanted" (CR 303.4: an Aura *enchants*
     * the permanent it's attached to). The Aura mirror of [IsEquipped], and deliberately narrower
     * than [IsModified]: an Equipment attached or a counter on the permanent does not make it
     * enchanted. Control of the Aura is irrelevant — an opponent's Aura still enchants your
     * creature, which is why "enchanted creatures you control" (A Tale for the Ages) scopes control
     * on the *creature* via a separate controller predicate rather than on the attachment.
     *
     * Role tokens are Auras (CR 113.2c), so this is also the Wilds of Eldraine Roles payoff
     * ("if you control an enchanted creature" — Lord Skitter's Blessing).
     */
    @SerialName("IsEnchanted")
    @Serializable
    data object IsEnchanted : Entity {
        override val description: String = "enchanted"
    }

    /**
     * Has at least one attached Aura whose *controller* satisfies [auraController] — the narrower
     * "enchanted by Auras you control" (Archon of the Wild Rose) as opposed to plain [IsEnchanted],
     * which is agnostic about who controls the Aura (CR 303.4).
     *
     * The two are genuinely different adjectives and both appear in print: A Tale for the Ages
     * buffs your creatures whoever's Aura is on them, while Archon of the Wild Rose only cares
     * about Auras *you* control. Control is read off the Aura at evaluation time, so an Aura
     * changing hands turns the predicate on or off continuously.
     *
     * "You" is the controller of the ability doing the filtering — the source's controller during
     * layer projection, the evaluation context's controller for targets and conditions.
     */
    @SerialName("IsEnchantedByAura")
    @Serializable
    data class IsEnchantedByAura(val auraController: ControllerPredicate) : Entity {
        override val description: String = when (auraController) {
            ControllerPredicate.ControlledByYou -> "enchanted by Auras you control"
            ControllerPredicate.ControlledByOpponent -> "enchanted by Auras an opponent controls"
            else -> "enchanted"
        }
    }

    /**
     * A battle whose protector (CR 310.9) satisfies [protector] — the battle's analogue of the
     * controller predicate. Battles are protected, not controlled, by the player whose side of the
     * table they defend, and a Siege is controlled by its caster but protected by an opponent, so
     * "a battle an opponent protects" can't be spelled with [ControllerPredicate] on the battle.
     *
     * The [ControllerPredicate] vocabulary is reused, evaluated against the protecting player
     * instead of the controller: `ControlledByOpponent` reads "an opponent protects",
     * `ControlledByYou` "you protect", `ControlledByTriggeringPlayer` "that player protects"
     * (Rampaging Raptor). Owner-based leaves never match. A permanent with no protector (a
     * non-battle, or a battle before the protector SBA has run) never matches.
     */
    @SerialName("IsProtectedBy")
    @Serializable
    data class IsProtectedBy(val protector: ControllerPredicate) : Entity {
        override val description: String = when (protector) {
            ControllerPredicate.ControlledByYou -> "you protect"
            ControllerPredicate.ControlledByOpponent -> "an opponent protects"
            ControllerPredicate.ControlledByTriggeringPlayer -> "that player protects"
            ControllerPredicate.ControlledByTargetPlayer -> "target player protects"
            ControllerPredicate.ControlledByTargetOpponent -> "target opponent protects"
            else -> "protected by ${protector.description.removeSuffix(" controls")}"
        }
    }

    /** Has an Equipment attached, an Aura attached, or any counter (MTG "modified" definition) */
    @SerialName("IsModified")
    @Serializable
    data object IsModified : Entity {
        override val description: String = "modified"
    }

    /**
     * Attached to a permanent whose card matches the given top-level type. Reads the
     * entity's `AttachedToComponent` and checks that the referenced permanent's card
     * has the requested [cardType] (creature, land, artifact, …). Used for "Aura
     * attached to a land" / "Aura attached to a creature" / "Equipment attached to a
     * creature you control" style filters — the attachment is state, not card
     * identity, so it lives here rather than in [CardPredicate].
     *
     * If the entity isn't attached to anything (no `AttachedToComponent`), the
     * predicate is false.
     */
    @SerialName("IsAttachedToCardType")
    @Serializable
    data class AttachedToCardType(val cardType: CardType) : Entity {
        override val description: String = "attached to a ${cardType.displayName.lowercase()}"
    }

    /**
     * Attached to a permanent that matches [filter]. Reads the entity's `AttachedToComponent` and
     * evaluates [filter] against the host using projected battlefield state — so card type, control
     * ("a creature you control"), keywords, P/T, etc. all compose. This is the general form of
     * [AttachedToCardType] (which only checks the host's top-level type): use it whenever the host
     * constraint needs a controller predicate or any card/state predicate, e.g. Stolen Uniform's
     * "if it's attached to a creature you control".
     *
     * The "you" of any controller predicate in [filter] is the controller supplied in the
     * evaluation context (the ability's controller; in group-static layer projection, the static's
     * controller — Umbra Mystic's "Auras attached to permanents you control"). False if the entity
     * isn't attached to anything.
     */
    @SerialName("IsAttachedTo")
    @Serializable
    data class AttachedTo(val filter: com.wingedsheep.sdk.scripting.GameObjectFilter) : Entity {
        override val description: String = "attached to ${filter.description}"

        override fun applyTextReplacement(replacer: TextReplacer): Entity {
            val newFilter = filter.applyTextReplacement(replacer)
            return if (newFilter !== filter) copy(filter = newFilter) else this
        }
    }

    /**
     * Has at least one permanent attached that matches [filter] — the inverse direction of
     * [AttachedTo]: the candidate is the *host*, and [filter] is evaluated against each Aura,
     * Equipment or Fortification attached to it (read from the candidate's `AttachmentsComponent`).
     * [IsEquipped] and [IsEnchanted] are the fixed-filter special cases; use this one when the
     * attachment itself needs a constraint the adjectives can't spell.
     *
     * Chains through two attachments: with [filter] = `IsAttachedToBySource`, the candidate is
     * "the permanent that the permanent this source is attached to is attached to" — Artificer's
     * Hex's "if enchanted Equipment is attached to a creature, destroy that creature" is the
     * creature matching `Creature.hasAttached(Any.attachedToBySource())`.
     *
     * The "you" of any controller predicate in [filter] is the controller supplied in the
     * evaluation context (in group-static layer projection, the static's controller). False if
     * nothing is attached to the candidate.
     */
    @SerialName("HasAttached")
    @Serializable
    data class HasAttached(val filter: com.wingedsheep.sdk.scripting.GameObjectFilter) : Entity {
        override val description: String = "with ${filter.description} attached"

        override fun applyTextReplacement(replacer: TextReplacer): Entity {
            val newFilter = filter.applyTextReplacement(replacer)
            return if (newFilter !== filter) copy(filter = newFilter) else this
        }
    }

    /**
     * The candidate's *controller* satisfies [condition] — "target creature whose controller controls
     * an Island" (Seasinger: `Conditions.YouControl(Island)`), "a creature whose controller has eight
     * or more cards in their graveyard" (Lullmage's Domination). Every "you" inside [condition] is
     * bound to the candidate's controller rather than to the ability's controller, which is the whole
     * point: the clause describes the creature's side of the table, not who is casting.
     *
     * Closest neighbours: `Conditions.EntityMatches` asks whether an *object* matches a filter (the
     * inverse direction), and the `Controlled…` [ControllerPredicate]s only name *which* player
     * controls the candidate, never a fact about that player.
     */
    @SerialName("ControllerMeets")
    @Serializable
    data class ControllerMeets(
        val condition: com.wingedsheep.sdk.scripting.conditions.Condition
    ) : Entity {
        /**
         * The condition's own text re-voiced for the candidate's controller: "if you control an
         * Island" reads "whose controller controls an Island", "your graveyard" reads "their".
         */
        override val description: String = condition.description.removePrefix("if ")
            .replace("your ", "their ").let { text ->
                when {
                    text.startsWith("you control ") -> "whose controller controls ${text.removePrefix("you control ")}"
                    text.startsWith("you have ") -> "whose controller has ${text.removePrefix("you have ")}"
                    else -> "whose controller satisfies: $text"
                }
            }

        override fun applyTextReplacement(replacer: TextReplacer): Entity {
            val newCondition = condition.applyTextReplacement(replacer)
            return if (newCondition !== condition) copy(condition = newCondition) else this
        }
    }

    // =============================================================================
    // Rooms (Entity)
    // =============================================================================

    /**
     * A Room permanent (CR 709.5) that currently has at least one locked door — i.e. at least
     * one half without its "unlocked" designation (CR 709.5c). Reads the engine's
     * `RoomComponent.lockedFaces`; false for any permanent that isn't a Room or whose doors are
     * all unlocked.
     *
     * Used as a targeting restriction for "unlock a locked door of target Room you control"
     * (Ghostly Keybearer): a fully-unlocked Room has no door left to unlock, so it isn't a legal
     * target.
     */
    @SerialName("HasLockedDoor")
    @Serializable
    data object HasLockedDoor : Entity {
        override val description: String = "with a locked door"
    }

    // =============================================================================
    // Suspect (Entity)
    // =============================================================================

    /**
     * Permanent that is currently suspected (CR 701.60a, Murders at Karlov Manor). A named
     * designation applied by `Effects.Suspect`; unlike saddled it has **no duration** — a
     * suspected permanent stays suspected until it loses the designation or changes zones.
     *
     * Projected, not component-backed: the designation rides a Layer-ability floating effect
     * (`SerializableModification.SetSuspected`) and surfaces as `ProjectedState.isSuspected`,
     * so evaluators must read the projection rather than probing for a component.
     *
     * Menace and "can't block" are separate sub-effects of the same composite, so this predicate
     * asks specifically "is it suspected", not "does it have menace" — which is what cards that
     * read the designation back need ("if it's not suspected", "target suspected creature you
     * control", "if the sacrificed creature was suspected").
     */
    @SerialName("IsSuspected")
    @Serializable
    data object IsSuspected : Entity {
        override val description: String = "suspected"
    }

    /** Has at least one goader, either by designation or by a continuous effect. */
    @SerialName("IsGoaded")
    @Serializable
    data object IsGoaded : Entity {
        override val description: String = "goaded"
    }

    // =============================================================================
    // Solved (Entity)
    // =============================================================================

    /**
     * Permanent that currently has the solved designation (CR 719.3b, Murders at Karlov Manor).
     * Set by `Effects.BecomeSolved` when a Case's "To solve" trigger resolves.
     *
     * Sticky and one-way: once a permanent becomes solved it stays solved until it leaves the
     * battlefield, and there is no "unsolve". That is why this is component-backed (the engine's
     * `SolvedComponent`) like [IsSaddled] rather than a floating layer effect like [IsSuspected] —
     * the designation is neither an ability nor part of the permanent's copiable values, so a copy
     * of a solved Case is not itself solved.
     *
     * Read by the "Solved —" abilities (CR 702.169) through `Conditions.SourceIsSolved`, which gates
     * them as a static condition, an intervening-if, or an activation restriction depending on the
     * ability's kind.
     */
    @SerialName("IsSolved")
    @Serializable
    data object IsSolved : Entity {
        override val description: String = "solved"
    }

    // =============================================================================
    // Renowned (Entity)
    // =============================================================================

    /**
     * Permanent that currently has the renowned designation (CR 702.112b, Magic Origins).
     * Set by `Effects.BecomeRenowned` when a renown trigger resolves.
     *
     * Sticky and one-way, exactly like [IsSolved]: once a permanent becomes renowned it stays
     * renowned until it leaves the battlefield, and there is no "unrenown". That is why this is
     * component-backed (the engine's `RenownedComponent`) rather than a floating layer effect like
     * [IsSuspected] — CR 702.112b says renowned is neither an ability nor part of the permanent's
     * copiable values, so a copy of a renowned creature is not itself renowned.
     *
     * Read by renown's own intervening-`if` ("if it isn't renowned", negated) and by the payoffs
     * that gate on the designation: "as long as this creature is renowned" (Goblin Glory Chaser,
     * Honored Hierarch), "if it's renowned" (Consul's Lieutenant, Enshrouding Mist).
     */
    @SerialName("IsRenowned")
    @Serializable
    data object IsRenowned : Entity {
        override val description: String = "renowned"
    }

    /** Sector is a designation of the permanent, independent of its characteristics (CR 702.158b). */
    @SerialName("InSector")
    @Serializable
    data class InSector(val sector: com.wingedsheep.sdk.core.Sector) : Entity {
        override val description: String get() = "in ${sector.label} sector"
    }

    // =============================================================================
    // Monstrous (Entity)
    // =============================================================================

    /**
     * Permanent that currently has the monstrous designation (CR 701.37b, Theros). Set by
     * `Effects.BecomeMonstrous` as the last step of `Effects.Monstrosity(n)`.
     *
     * Component-backed (the engine's `MonstrousComponent`) for the same reason as [IsRenowned]:
     * sticky until the permanent leaves the battlefield, neither an ability nor a copiable value.
     *
     * Read by monstrosity's own "if this permanent isn't monstrous" (negated) and by the payoffs
     * "as long as this creature is monstrous" (Sinuous Vermin, Domesticated Hydra, Chillerpillar).
     */
    @SerialName("IsMonstrous")
    @Serializable
    data object IsMonstrous : Entity {
        override val description: String = "monstrous"
    }

    // =============================================================================
    // Embalmed (Entity)
    // =============================================================================

    /**
     * A token that is **embalmed** — "A token is 'embalmed' if it's created by a resolving embalm
     * ability" (CR 702.128b). Stamped by a `CreateTokenCopyOfTargetEffect` with `embalmed = true`,
     * which is what [com.wingedsheep.sdk.dsl.embalmAbility] builds (printed embalm and the
     * Cursecloth Wrappings grant alike).
     *
     * Provenance, not a characteristic: it is not a copiable value, so a copy of an embalmed token
     * is not embalmed, and it stays with the token for as long as the token exists — including
     * through the token entering as a copy of something else. Read by "if this creature was
     * embalmed" (Vizier of Many Faces' copy exception, `Conditions.SourceWasEmbalmed`).
     */
    @SerialName("IsEmbalmed")
    @Serializable
    data object IsEmbalmed : Entity {
        override val description: String = "embalmed"
    }

    // =============================================================================
    // Saddle (Entity)
    // =============================================================================

    /**
     * Permanent that is currently saddled (CR 702.171b). A marker designation set by a
     * resolved Saddle ability; lasts until end of turn or until the permanent leaves the
     * battlefield. Backed by the engine's `SaddledComponent`. Read by Mount payoffs that
     * gate on "while saddled" / "as long as it's saddled".
     */
    @SerialName("IsSaddled")
    @Serializable
    data object IsSaddled : Entity {
        override val description: String = "saddled"
    }

    /**
     * Creature that crewed (CR 702.122) or saddled (CR 702.171) the effect's source permanent this
     * turn — i.e. one of the creatures tapped to pay that permanent's Crew/Saddle cost. Source-
     * relative: resolves against the source entity supplied in the evaluation context (its
     * `CrewSaddleContributorsComponent`), so it only matches creatures recorded on *that* Mount /
     * Vehicle. Yields false with no source context. Used for Mount/Vehicle payoffs that target,
     * choose, sacrifice, or return "a creature that crewed/saddled it this turn" (Giant Beaver,
     * Rambling Possum, The Gitrog, Calamity).
     */
    @SerialName("CrewedOrSaddledSourceThisTurn")
    @Serializable
    data object CrewedOrSaddledSourceThisTurn : Entity {
        override val description: String = "that crewed or saddled it this turn"
    }

    /**
     * Vehicle/Mount that was crewed (CR 702.122) or saddled (CR 702.171) *by* the effect's source
     * creature this turn — i.e. the source was one of the creatures tapped to pay this permanent's
     * Crew/Saddle cost. The mirror image of [CrewedOrSaddledSourceThisTurn]: there the source is the
     * Vehicle and the candidate is the crewer; here the source is the crewer and the candidate is
     * the Vehicle. Source-relative — resolves against the *candidate's*
     * `CrewSaddleContributorsComponent`, asking whether the source entity is recorded in it. Yields
     * false with no source context. Used for "a Vehicle crewed by this creature this turn" payoffs
     * (Balthier and Fran).
     */
    @SerialName("CrewedOrSaddledBySourceThisTurn")
    @Serializable
    data object CrewedOrSaddledBySourceThisTurn : Entity {
        override val description: String = "crewed or saddled by it this turn"
    }

    // =============================================================================
    // Zone-Specific Markers (Entity)
    // =============================================================================

    /**
     * Card in exile that was put there by the delayed triggered ability of a warp
     * keyword (CR 702.185b). Matches the `WarpExiledComponent` marker the engine
     * writes when a warped permanent leaves the battlefield at end of turn.
     *
     * Useful inside filters that span the exile zone (e.g. an additional cost that
     * lets you choose "a warped creature card you own in exile").
     */
    @SerialName("IsWarpExiled")
    @Serializable
    data object IsWarpExiled : Entity {
        override val description: String = "warped"
    }

    /**
     * A **foretold card** (CR 702.143): a card in exile that its owner exiled face down with the
     * foretell special action. Matches the `ForetoldComponent` the engine stamps on the card when
     * it is foretold and strips the moment the card leaves exile, so a foretold card that is cast
     * (or otherwise moved) is no longer foretold, and a card exiled face down by any other effect
     * never was. Compose with an exile-zone count for "each foretold card you own in exile"
     * (Alrund, God of the Cosmos; Niko Defies Destiny).
     */
    @SerialName("IsForetold")
    @Serializable
    data object IsForetold : Entity {
        override val description: String = "foretold"
    }

    /**
     * A **suspended card** (CR 702.62b): a card in the exile zone that has suspend and has a time
     * counter on it. "Has suspend" reads the engine's suspended marker — the same marker that grants
     * the countdown and cast triggers, set by the suspend special action, `Effects.Suspend`
     * (Taigam, Master Opportunist) and a spell that exiles itself with time counters — so the
     * predicate and the card's actual suspend lifecycle never disagree. A card whose last time
     * counter is gone is no longer suspended, even while it lingers in exile. Union it with a
     * battlefield clause for "target permanent or suspended card" (Clockspinning).
     */
    @SerialName("IsSuspended")
    @Serializable
    data object IsSuspended : Entity {
        override val description: String = "suspended"
    }

    /**
     * Permanent on the battlefield that was cast for its warp cost (CR 702.185).
     * Matches the `WarpedComponent` marker the engine writes when a warped spell
     * resolves — the permanent-side bookkeeping equivalent of 702.185c's "a spell
     * was warped this turn."
     *
     * Useful for effects that branch on whether a target was cast via warp — e.g.,
     * Full Bore's "if that creature was cast for its warp cost, it also gains
     * trample and haste."
     */
    @SerialName("WasCastForWarp")
    @Serializable
    data object WasCastForWarp : Entity {
        override val description: String = "cast for its warp cost"
    }

    /**
     * A spell on the stack that was cast — from [fromZone] when it is set, from anywhere when it is
     * null. Reads the `SpellOnStackComponent.castFromZone` the engine stamps when a spell is cast
     * (HAND for a normal cast; GRAVEYARD/EXILE/COMMAND/LIBRARY for flashback, plot, commander, …).
     * A copy put directly onto the stack wasn't cast (CR 707.10) and carries no cast origin, so
     * every reading is false for it; a copy that *is* cast (CR 707.12) has one. Composes with
     * [Not] for the "*wasn't* cast …" phrasings:
     *
     *  - Wash Away's "counter target spell that wasn't cast from its owner's hand" is
     *    `Not(WasCast(Zone.HAND))`. A spell can only be cast from its own owner's hand (cards in a
     *    hand are owned by that hand's player, CR 108.3), so the owner-scoped wording collapses to
     *    the zone check.
     *  - Errant, Street Artist's "copy target spell you control that wasn't cast" is
     *    `Not(WasCast())`.
     *
     *  - Containment Priest's "if a nontoken creature would enter and it wasn't cast" is
     *    `Not(WasCast())` on a battlefield-entry `RedirectZoneChange`: the entering object is still
     *    the resolving spell when it was cast, and carries no cast origin otherwise.
     *
     * [nthSpellThisTurn] narrows the cast to its position in the turn's cast order, counting every
     * player's spells (1-indexed; the storm count plus one): Second Guess's "counter target spell
     * that's the second spell cast this turn" is `WasCast(nthSpellThisTurn = 2)`. A copy that
     * wasn't cast has no position, and neither does a later copy of the Nth spell.
     *
     * Stack-only: a permanent's "was cast" history is the
     * [com.wingedsheep.sdk.scripting.conditions.WasCast] condition instead.
     */
    @SerialName("WasCast")
    @Serializable
    data class WasCast(
        val fromZone: com.wingedsheep.sdk.core.Zone? = null,
        val nthSpellThisTurn: Int? = null,
    ) : Entity {
        init {
            require(nthSpellThisTurn == null || nthSpellThisTurn >= 1) { "nthSpellThisTurn is 1-indexed" }
        }

        override val description: String = buildString {
            append(if (fromZone == null) "cast" else "cast from ${fromZone.displayName}")
            if (nthSpellThisTurn != null) append(" as the ${ordinal(nthSpellThisTurn)} spell this turn")
        }

        private fun ordinal(n: Int): String = when (n) {
            1 -> "first"; 2 -> "second"; 3 -> "third"; 4 -> "fourth"; 5 -> "fifth"
            else -> "${n}th"
        }
    }

    /**
     * A spell or ability on the stack with exactly one chosen target — the "with a single target"
     * qualifier (Hydroelectric Specimen's "target instant or sorcery spell with a single target").
     * Counts the targets that were *chosen*, not the ones still legal: per the Hydroelectric
     * Specimen ruling, a spell with several targets doesn't qualify even after all but one of them
     * have become illegal. An object with no targets never matches.
     */
    @SerialName("HasSingleTarget")
    @Serializable
    data object HasSingleTarget : Entity {
        override val description: String = "with a single target"
    }

    /** A spell or ability on the stack that has at least one target ("with one or more targets", Wyll's Reversal). */
    @SerialName("HasTargets")
    @Serializable
    data object HasTargets : Entity {
        override val description: String = "with one or more targets"
    }

    /**
     * The candidate permanent IS the effect's source permanent itself. Source-relative:
     * resolves against the source supplied in the evaluation context, and is false with no
     * source context. This is the [GameObjectFilter][com.wingedsheep.sdk.scripting.GameObjectFilter]
     * counterpart of `GroupFilter`'s `Scope.Self` — use it to scope a filter-carrying static
     * ability to the very permanent that carries it ("this permanent's …" wordings).
     *
     * Backs the granted form of
     * [PreventActivatedAbilities][com.wingedsheep.sdk.scripting.PreventActivatedAbilities]:
     * a permanent granted `PreventActivatedAbilities(GameObjectFilter.Permanent.sourceItself())`
     * has *its own* activated abilities locked (Braided Net's "Its activated abilities can't
     * be activated for as long as it remains tapped"), because the activation-legality check
     * evaluates the filter with the grant's holder as the source.
     */
    @SerialName("IsSource")
    @Serializable
    data object IsSource : Entity {
        override val description: String = "this"
    }

    /**
     * The candidate permanent is the *granting permanent* of the ability being resolved — the
     * Equipment/Aura/permanent whose static ability granted the currently-resolving activated or
     * triggered ability (read from the evaluation context's `granterId`). Source-relative to the
     * grant rather than the ability's own source: for a granted triggered ability the source is
     * the equipped creature, but the granter is the Equipment attached to it.
     *
     * Negate with [Not] for "other than [this granting permanent]" exclusions (CR 201.5a) — e.g.
     * Dire Blunderbuss's "sacrifice an artifact other than Dire Blunderbuss". False with no
     * granter context (an ungranted ability).
     */
    @SerialName("IsGrantingPermanent")
    @Serializable
    data object IsGrantingPermanent : Entity {
        override val description: String = "the granting permanent"
    }

    /**
     * The candidate is the *triggering entity* of the resolving triggered ability — the permanent
     * the trigger's event was about (read from the evaluation context's `triggeringEntityId`).
     * Negate with [Not] for "other than that permanent" target exclusions on target kinds that
     * carry a [GameObjectFilter][com.wingedsheep.sdk.scripting.GameObjectFilter] rather than a
     * `TargetFilter` — Toralf, God of Fury's "any target other than that permanent" (an
     * `AnyTarget`, whose player half no `TargetFilter` reaches). `TargetFilter`-based requirements
     * keep their own `excludeTriggeringEntity` flag. False with no trigger context.
     */
    @SerialName("IsTriggeringEntity")
    @Serializable
    data object IsTriggeringEntity : Entity {
        override val description: String = "that permanent"
    }

    /**
     * The candidate permanent is the permanent the effect's source is attached to — i.e. the
     * creature/permanent enchanted or equipped by the source (read from the source's
     * `AttachedToComponent`). Source-relative: resolves against the source supplied in the
     * evaluation context, and is false if the source isn't attached to anything or there is no
     * source context.
     *
     * Negate with [Not] for "other than enchanted/equipped creature" exclusions in edict-style
     * filters (Sporogenic Infection: "target player sacrifices a creature of their choice other
     * than enchanted creature").
     */
    @SerialName("IsAttachedToBySource")
    @Serializable
    data object IsAttachedToBySource : Entity {
        override val description: String = "that the source is attached to"
    }

    /**
     * The candidate phased out because the effect's source made it phase out, and is held out by it.
     * Source-relative; false with no source context.
     */
    @SerialName("PhasedOutBySource")
    @Serializable
    data object PhasedOutBySource : Entity {
        override val description = "phased out with this source"
    }

    /**
     * The candidate is an Aura/Equipment currently *attached to* the effect's source permanent —
     * the mirror of [IsAttachedToBySource]. Reads the candidate's `AttachedToComponent` and compares
     * its target to the source id. Source-relative; false with no source context or an unattached
     * candidate. Backs "an Equipment attached to it"-style filters where the static ability lives on
     * the *host* (Cloud, Midgar Mercenary), not on the attachment.
     */
    @SerialName("IsAttachedToSource")
    @Serializable
    data object IsAttachedToSource : Entity {
        override val description: String = "attached to this permanent"
    }

    /**
     * The candidate card is one this effect's source permanent exiled — i.e. its entity id is
     * recorded in the source's `LinkedExileComponent` (the same linkage set by
     * `RedirectZoneChange(linkToSource = true)`, `RedirectZoneChangeWith(linkToSource = true)`,
     * `MoveToZoneEffect(linkToSource = true)`, and the `FromLinkedExile` pipeline source).
     * Source-relative: resolves against the source supplied in the evaluation context, and is false
     * if the source has no linked exile or there is no source context.
     *
     * Backs "target creature card exiled with ~" reanimation abilities (The Darkness Crystal), where
     * the ability retrieves a specific card from among those its own permanent banished.
     *
     * On an emblem's ability, the source is **the object that created the emblem** — "You may play
     * cards exiled with Tibalt, Cosmic Impostor" (Tibalt's emblem) — and that keeps meaning the
     * same object after it leaves the battlefield: the cards it exiled (even by an ability that
     * resolved after it died) stay covered, and a new object made from the same card (CR 400.7) is
     * a different Tibalt whose exiles are not.
     */
    @SerialName("ExiledWithSource")
    @Serializable
    data object ExiledWithSource : Entity {
        override val description: String = "exiled with this permanent"
    }

    /** Membership in the cards carried into a reflexive trigger's targeting context. */
    @SerialName("InStoredCollection")
    @Serializable
    data class InStoredCollection(val key: String) : Entity {
        override val description: String = "among those cards"
    }

    /**
     * The candidate card is in exile and was put there by a spell or ability controlled by the asking
     * player (the evaluation context's controller) — "a card from exile … if it was exiled by an
     * ability you controlled" (Evelyn, the Covetous). Unlike [ExiledWithSource] it doesn't care
     * *which* permanent exiled the card, only whose effect it was, so the permission survives the
     * exiling permanent leaving and covers cards exiled by other sources that player controlled.
     *
     * Reads the exiling controller the engine stamps on the card as it enters exile through an
     * effect; an exile the engine can't attribute (a cost, a rules action) never matches. Not
     * "ability"-only: no card yet distinguishes a spell from an ability here, and Evelyn's filter
     * pairs this with a collection counter that only an ability places.
     */
    @SerialName("ExiledByYou")
    @Serializable
    data object ExiledByYou : Entity {
        override val description: String = "exiled by an effect you controlled"
    }

    // =============================================================================
    // Composite / Logical Combinators
    // =============================================================================

    @SerialName("StateOr")
    @Serializable
    data class Or(val predicates: List<StatePredicate>) : StatePredicate {
        override val description: String = predicates.joinToString(" or ") { it.description }

        override fun applyTextReplacement(replacer: TextReplacer): StatePredicate {
            val newPredicates = predicates.applyTextReplacement(replacer)
            return if (newPredicates !== predicates) copy(predicates = newPredicates) else this
        }
    }

    @SerialName("StateAnd")
    @Serializable
    data class And(val predicates: List<StatePredicate>) : StatePredicate {
        override val description: String = predicates.joinToString(" and ") { it.description }

        override fun applyTextReplacement(replacer: TextReplacer): StatePredicate {
            val newPredicates = predicates.applyTextReplacement(replacer)
            return if (newPredicates !== predicates) copy(predicates = newPredicates) else this
        }
    }

    @SerialName("StateNot")
    @Serializable
    data class Not(val predicate: StatePredicate) : StatePredicate {
        // An identity test negates to "other than it" — "a nonland permanent other than target
        // creature", never "a nonland permanent not target creature".
        override val description: String =
            if (predicate is IsEntity) "other than ${predicate.description}" else "not ${predicate.description}"

        override fun applyTextReplacement(replacer: TextReplacer): StatePredicate {
            val newPredicate = predicate.applyTextReplacement(replacer)
            return if (newPredicate !== predicate) copy(predicate = newPredicate) else this
        }
    }
}

/**
 * Which way a block went, read from the candidate creature's side of the pair — the axis of
 * [StatePredicate.BlockPairedWithEntity].
 */
@Serializable
enum class BlockDirection {
    /** The candidate blocked the referenced creature. */
    BLOCKED,

    /** The candidate was blocked by the referenced creature. */
    BLOCKED_BY,

    /** Either way round — the candidate blocked, or was blocked by, the referenced creature. */
    EITHER
}

/** How far back [StatePredicate.BlockPairedWithEntity] looks for the blocking pair. */
@Serializable
enum class BlockHistoryWindow(val phrase: String) {
    /** Any combat of the current turn ("this turn"). */
    THIS_TURN("this turn"),

    /**
     * Only the combat phase in progress ("this combat") — a block from an earlier combat phase of
     * the same turn doesn't count.
     */
    THIS_COMBAT("this combat")
}

/**
 * Something a creature did in combat, for [StatePredicate.CombatSinceYourLastUpkeep]. A creature put
 * onto the battlefield attacking or blocking never "attacked" or "blocked" (CR 508.4, 509.4).
 */
@Serializable
enum class CombatDeed(val phrase: String) {
    /** Declared as an attacker, whether or not it was blocked. */
    ATTACKED("attacked"),

    /** Declared as a blocker, or made to block by an effect (False Orders). */
    BLOCKED("blocked"),

    /** Became blocked while attacking, however it came to be attacking or blocked. */
    WAS_BLOCKED("was blocked")
}

/** The moment [StatePredicate.ControlledContinuouslySince] measures uninterrupted control from. */
@Serializable
enum class ControlMark {
    /** The beginning of the current turn (Nettling Imp). */
    TURN_BEGAN,

    /**
     * The beginning of its controller's last upkeep — during that player's upkeep, the one before
     * it (echo, CR 702.30a).
     */
    YOUR_LAST_UPKEEP
}

/**
 * The kind of object a permanent dealt damage to, for [StatePredicate.HasDealtDamage]'s recipient
 * axis — "dealt combat damage to a **creature** this turn" (Thirsting Axe), "has dealt combat damage
 * to a **player**". A kind, not a filter: the engine records one turn stamp per kind as the damage
 * lands, so the question stays answerable after the recipient has died or left. A creature that is
 * also a planeswalker counts as a creature.
 */
@Serializable
enum class DamageRecipientKind {
    /** Any recipient — player, creature, planeswalker or battle. */
    Any,

    /** Only creatures. */
    Creature,

    /** Only players. */
    Player
}
