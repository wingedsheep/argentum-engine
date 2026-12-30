package com.wingedsheep.ai.engine.evaluation

import com.wingedsheep.engine.mechanics.AbsorbInstances
import com.wingedsheep.engine.mechanics.durations.GrantDurationGate
import com.wingedsheep.engine.mechanics.layers.containsKeyword
import com.wingedsheep.engine.mechanics.targeting.UntargetableByRules
import com.wingedsheep.engine.mechanics.layers.ProjectedState
import com.wingedsheep.ai.engine.OpponentAggregate
import com.wingedsheep.ai.engine.PlaneswalkerThreat
import com.wingedsheep.ai.engine.ableToAttack
import com.wingedsheep.ai.engine.isOpponentTo
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.CardIntent
import com.wingedsheep.ai.engine.knowledge.EffectWalker
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.ai.engine.knowledge.IntentCatalog
import com.wingedsheep.ai.engine.knowledge.VehicleBody
import com.wingedsheep.ai.engine.knowledge.SelfAnimation
import com.wingedsheep.ai.engine.lifePoolsOf
import com.wingedsheep.ai.engine.sidesFor
import com.wingedsheep.engine.state.ComponentContainer
import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.GrantsCantLoseGameFromLifeComponent
import com.wingedsheep.engine.state.components.battlefield.chosenSubtype
import com.wingedsheep.engine.state.permissions.MayPlayPermission
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.DamageComponent
import com.wingedsheep.engine.state.components.battlefield.SummoningSicknessComponent
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.combat.AttackingComponent
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.player.LandDropsComponent
import com.wingedsheep.engine.state.components.player.PlayerTurnsTakenComponent
import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.CardsInZonesCantBeTargeted
import com.wingedsheep.sdk.scripting.StaticAbility
import com.wingedsheep.sdk.scripting.predicates.StatePredicate
import com.wingedsheep.sdk.scripting.effects.DealDamageEffect
import com.wingedsheep.sdk.scripting.effects.DrawCardsEffect
import com.wingedsheep.sdk.scripting.effects.LoseLifeEffect
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import com.wingedsheep.sdk.scripting.conditions.IsYourTurn
import com.wingedsheep.sdk.scripting.conditions.PlayerAttackedWithCreaturesThisTurn

// ═════════════════════════════════════════════════════════════════════════════
// Life Differential
// ═════════════════════════════════════════════════════════════════════════════

/**
 * Non-linear life differential. Being at 3 life is exponentially worse
 * than being at 13 — each point near death is worth much more.
 *
 * Life is a resource, not a threat — an opponent sitting on 40 does not attack you — so the fold
 * over a pod is [OpponentAggregate.FIELD]: how the AI is doing against the table, not against its
 * scariest neighbour. Sides are valued per life *pool*, so a Two-Headed Giant team's shared 30
 * counts once (CR 810.4).
 */
object LifeDifferential : BoardFeature {
    override fun score(state: GameState, projected: ProjectedState, playerId: EntityId): Double {
        val sides = state.sidesFor(playerId) ?: return 0.0
        val mine = sideLifeValue(state, sides.mine)
        return sides.against(OpponentAggregate.FIELD) { opponent ->
            mine - sideLifeValue(state, opponent)
        }
    }

    private fun sideLifeValue(state: GameState, side: List<EntityId>): Double {
        // "You don't lose the game for having 0 or less life" (Transcendence): 0 life is then no
        // loss, only the bottom of the scale, so blocking to stay above it is worth no creature.
        // Asked per pool: in Team vs. Team a player's shield doesn't cover their teammate.
        fun value(life: Int, owner: EntityId) = if (life <= 0 && survivesAtZeroLife(state, owner)) 0.0 else lifeValue(life)
        if (state.delayedTriggers.isEmpty()) {
            return side.map { state.teamLifeOwnerOf(it) }.distinct().sumOf { value(state.lifeTotal(it), it) }
        }
        // A waiting step-based burn or drain is life already spent: the step will come. Pricing it
        // here is what makes paying to stop one (CR 116.2c — Quenchable Fire's {U}) read as worth
        // the mana, and what credits the caster with the second half of the spell.
        // One value per pool (CR 810.4): a shared Two-Headed Giant total owes every teammate's debt.
        return side.groupBy { state.teamLifeOwnerOf(it) }.entries.sumOf { (owner, members) ->
            value(state.lifeTotal(owner) - members.sumOf { pendingDelayedLifeLoss(state, it) }, owner)
        }
    }

    /**
     * Whether a permanent unconditionally keeps [playerId] in the game at 0 or less life: one of
     * their own or, where a team wins and loses together (CR 810.8a), a teammate's.
     */
    internal fun survivesAtZeroLife(state: GameState, playerId: EntityId): Boolean {
        val covering = if (state.format.playersWinLoseAsTeam) state.teamOf(playerId) else listOf(playerId)
        return state.getBattlefield().any { id ->
            val shield = state.getEntity(id)?.get<GrantsCantLoseGameFromLifeComponent>()
            shield != null && shield.condition == null && state.projectedState.getController(id) in covering &&
                !state.projectedState.hasLostAllAbilities(id)
        }
    }

    /**
     * The life [playerId] has to lose before the life total itself loses them the game: all of it,
     * or [LIFE_BEYOND_DAMAGE] while 0 or less life doesn't. What else such a shield does with damage
     * is not in this number: Phyrexian Unlife turns it into poison, Lich into sacrifices, and
     * Transcendence loses at 20 life. A caller that must not die to those has to simulate, or
     * ask [ShieldedDamage].
     */
    internal fun expendableLife(state: GameState, playerId: EntityId): Int =
        if (survivesAtZeroLife(state, playerId)) LIFE_BEYOND_DAMAGE else state.lifeTotal(playerId)

    /** More life than any combat takes. */
    internal const val LIFE_BEYOND_DAMAGE = 1_000_000

    /**
     * Public so a consumer that wants to price *anticipated* life loss can charge it at exactly
     * the rate the evaluator charges life already, instead of inventing a second constant.
     * [com.wingedsheep.ai.engine.CombatAdvisor]'s crack-back estimate is the caller.
     */
    fun lifeValue(life: Int): Double = when {
        life <= 0 -> -100.0
        life <= 3 -> life * 3.0
        life <= 7 -> 9.0 + (life - 3) * 2.0
        life <= 15 -> 17.0 + (life - 7) * 1.0
        else -> 25.0 + (life - 15) * 0.5
    }
}

// ═════════════════════════════════════════════════════════════════════════════
// Library Clock
// ═════════════════════════════════════════════════════════════════════════════

private fun hasRepeatableMill(
    state: GameState, projected: ProjectedState, entityId: EntityId, intents: IntentCatalog,
): Boolean {
    if (!intents.isEnabled || projected.hasLostAllAbilities(entityId)) return false
    val entity = state.getEntity(entityId) ?: return false
    if (entity.has<FaceDownComponent>()) return false
    val card = entity.get<CardComponent>() ?: return false
    return intents.forPermanent(entity, card.name, entrySpent = true).any {
        it.repeatable && IntentTag.MILL in it.tags
    }
}

/**
 * How close each library is to running out — [com.wingedsheep.ai.engine.AiProfile.libraryClock].
 *
 * Drawing from an empty library loses the game (CR 704.5b), but only at the next draw, so a leaf
 * that has just exiled or milled its own library looks like any other board: game a7fc150e (Momir
 * Basic) played a land with Territorial Bruntar out, its landfall trigger exiled all 48 basics, and
 * the AI decked out at 20 life. A library is a clock of about one card a turn, so this prices it
 * the way [LifeDifferential] prices life: nothing until the last few cards, then steeply — an
 * empty library is most of the way to a loss. Symmetric, in life units, folded over the field like
 * life: milling ourselves out is bad, milling an opponent out is good.
 *
 * The tactical penalty is zero from [SAFE_CARDS] up. [Bound] also prices gradual depletion
 * while a live opposing repeatable mill engine threatens that library; games without such a
 * threat retain the original draw and search evaluation.
 */
object LibraryClock : BoardFeature {
    override fun score(state: GameState, projected: ProjectedState, playerId: EntityId): Double =
        score(state, projected, playerId, IntentCatalog.NONE)

    class Bound(private val intents: IntentCatalog) : BoardFeature {
        override fun score(state: GameState, projected: ProjectedState, playerId: EntityId): Double =
            LibraryClock.score(state, projected, playerId, intents)
    }

    private fun score(state: GameState, projected: ProjectedState, playerId: EntityId, intents: IntentCatalog): Double {
        val sides = state.sidesFor(playerId) ?: return 0.0
        val ourMill = hasMillEngine(state, projected, sides.mine, intents)
        return sides.against(OpponentAggregate.FIELD) { opponent ->
            sideValue(state, sides.mine, hasMillEngine(state, projected, opponent, intents)) -
                sideValue(state, opponent, ourMill)
        }
    }

    private fun hasMillEngine(state: GameState, projected: ProjectedState, side: List<EntityId>, intents: IntentCatalog): Boolean =
        intents.isEnabled && state.getBattlefield().any { id ->
            if (projected.getController(id) !in side) return@any false
            hasRepeatableMill(state, projected, id, intents)
        }

    private fun sideValue(state: GameState, side: List<EntityId>, threatened: Boolean): Double =
        side.sumOf {
            val size = state.getLibrary(it).size
            libraryValue(size) + if (threatened) depletionValue(size) else 0.0
        }

    /** Small, smooth progress toward decking, only while the opposing side has a mill engine. */
    fun depletionValue(cards: Int): Double = -6.0 / (1.0 + cards.coerceAtLeast(0) / 8.0)

    /**
     * Cards left from which the library scores nothing. Three draws is three turns of game still
     * to play; scenario positions routinely hold libraries of four to six cards, and a search or a
     * cycle out of one is not the misplay this term exists for.
     */
    const val SAFE_CARDS = 3

    /** An empty library: one draw from a loss — most of [LifeDifferential]'s −100 for dead. */
    private const val EMPTY_LIBRARY = -60.0

    /** Each card left keeps this fraction of the penalty of one fewer: −60, −15, −3.75, then 0. */
    private const val DECAY = 0.25

    /** What a library of [cards] is worth to its owner, in life units; 0 from [SAFE_CARDS] up. */
    fun libraryValue(cards: Int): Double =
        if (cards >= SAFE_CARDS) 0.0 else EMPTY_LIBRARY * Math.pow(DECAY, cards.coerceAtLeast(0).toDouble())
}

// ═════════════════════════════════════════════════════════════════════════════
// Board Presence
// ═════════════════════════════════════════════════════════════════════════════

/**
 * The two corrections to `BoardPresence.creatureValue` that
 * [com.wingedsheep.ai.engine.AiProfile.PRODUCTION_RACECLOCK]'s KDoc itemized as the reason its
 * arena win was a trade rather than a straight gain. Both were masked while the race clock's
 * `99.0` no-attacker sentinel was out of scale, and both surfaced the moment it stopped being.
 *
 * One carrier rather than two boolean parameters because they travel the same path
 * ([BoardPresence.score] → `permanentValue` → `creatureValue`) and every intermediate signature
 * would otherwise grow twice. They stay two independent fields, each with its own
 * [com.wingedsheep.ai.engine.AiProfile] flag and its own attribution column, so either can be
 * backed out alone.
 *
 * **Only the evaluator passes one of these.** The other `permanentValue` callers — `TargetSelection`'s
 * heuristic rank, `CombatMath`, `DecisionResponder`, `RemovalPatience`'s fair-trade bar — keep
 * [LEGACY] on purpose, the same seam every profile flag here sits behind. `RemovalPatience` is the
 * one worth naming: its `FAIR_TRADE_VALUE_PER_MANA` is calibrated against *vanilla* creatures, which
 * neither correction touches, so moving it would change the bar's meaning rather than its inputs.
 */
data class CreatureValuation(
    /**
     * Stop discounting a creature for damage marked on it.
     *
     * Marked damage wears off at cleanup (CR 514.2), so a 3/3 with one damage on it is a 3/3 next
     * turn — exactly the case the end-of-turn subtraction in `creatureValue` exists
     * to avoid, arrived at from the other direction. The old `0.5 + 0.5 × healthFraction` made
     * *pinging* the opponent's 3/3 look like 0.7 of board progress, which is `activate-04`: one
     * damage at a creature it cannot kill, bought with the Sorcerer's whole turn.
     *
     * Off, one point of damage on a 3/3 costs it a sixth of its value; on, it costs nothing. There
     * is a real case in between — a creature already damaged *is* cheaper to finish off — but it is
     * a fact about a line, not about a leaf, and a one-ply evaluator that prices it ends up paying
     * for the first half of a two-card plan it will not remember to complete.
     */
    val markedDamageFadesAtCleanup: Boolean = false,
    /**
     * Price a projected "can't attack" the way DEFENDER is already priced — as the loss of the
     * power — instead of as a flat ×0.85.
     *
     * The two spellings of the same restriction disagreed by a factor of four. A Pacifism'd Craw
     * Wurm kept 0.85 of a 6/4 (and 0.72 once the can't-block multiplier landed too), so at 5.5 it
     * still outranked an untouched Hill Giant at 4.2 and drew the Murder — `removal-03`. A 6/4 with
     * DEFENDER printed on it, which can do exactly as much, scored 2.8.
     *
     * The multiplicative form is wrong in shape and not merely in size: it scales toughness down as
     * well, so it takes *more* value off a creature that can still block than off one that cannot,
     * and it lands hardest on the big creatures where the restriction is worth the most. Subtracting
     * the power leaves the body — a pacified 6/4 still walls a 3/3 — which is the thing the AI
     * actually gets to keep using.
     */
    val cantAttackCostsPower: Boolean = false,
    /**
     * Read an "until end of turn" P/T change only on a creature in a fight that has not dealt its
     * damage yet — everywhere else, read the stats it will have after cleanup.
     *
     * `BoardPresence` took the modification off its base stats already, but its power-scaled
     * keyword bonuses and the whole of `ThreatAssessment` read it whole, so a pump bought for
     * nothing scored as board progress. See [ExpiringStats] for the production game and for why
     * the simulation, not this term, covers the uses that matter (a pump in response to burn,
     * firebreathing once blockers are declared). Off is the historical reading.
     */
    val expiringStatsNeedAFight: Boolean = false,
    /**
     * Price a planeswalker continuously in its loyalty, net of the attack it faces before its
     * controller acts again ([PlaneswalkerThreat.boardValue] / [PlaneswalkerThreat.expectedDamage]),
     * instead of `max(4.0, prior + 0.8 × loyalty)`.
     *
     * Not a creature correction — it rides this carrier because it travels exactly the same
     * evaluator-only path to `permanentValue`. The flat floor hid every loyalty change below it,
     * so a walker about to die looked as healthy as a fresh one: nothing told the AI to spend its
     * loyalty first, to keep a blocker home for it, or that a −1 left it dead to the next attack.
     * [com.wingedsheep.ai.engine.AiProfile.defendPlaneswalkers] sets it.
     */
    val walkersFaceTheNextAttack: Boolean = false,
    /**
     * Read a planeswalker's loyalty abilities off the battlefield it stands on — its printed ones
     * plus any another permanent grants it (`GrantActivatedAbility`, the FRA "Way of the X" cards)
     * — when [walkersFaceTheNextAttack] asks whether it can only spend loyalty
     * ([com.wingedsheep.ai.engine.knowledge.IntentCatalog.loyaltyIsOnlyFuel]). A Jace token under
     * Way of the Pyromancer has a +1 and is priced as the engine it now is.
     * [com.wingedsheep.ai.engine.AiProfile.spendFuelWalkers] sets it.
     */
    val grantedLoyaltyAbilities: Boolean = false,
    /**
     * Under [walkersFaceTheNextAttack], price a planeswalker as the engine it is
     * ([PlaneswalkerThreat.engineBoardValue]): its abilities read where it stands (granted ones
     * included), an engine worth at least [PlaneswalkerThreat.ENGINE_VALUE] beyond its loyalty, its
     * ultimate a threat that grows as it climbs, and a minus-only walker's counters worth the share
     * of a card each one buys. [com.wingedsheep.ai.engine.AiProfile.walkersPricedAsEngines] sets it.
     */
    val walkersAsEngines: Boolean = false,
    /**
     * Price an attached Aura that sits on the wrong side of the table for its controller — a curse
     * on their own permanent, a gift on an opponent's — at [BoardPresence.MISAIMED_AURA_VALUE]
     * instead of its intent prior. [com.wingedsheep.ai.engine.AiProfile.misaimedAurasAreNoAsset]
     * sets it.
     */
    val misaimedAurasAreNoAsset: Boolean = false,
    /**
     * Price power and toughness by what they do against the table instead of linearly
     * ([StatRelevance]): diminishing returns past a knee, so a 1000/1000 is not worth fifty 20/20s,
     * and bonuses for the fights its size decides — the share of opposing creatures its power kills
     * and its toughness survives, and toughness out of reach of the damage removal the opponent has
     * shown. [com.wingedsheep.ai.engine.AiProfile.LIVE] ships it.
     */
    val statsReadTheBoard: Boolean = false,
    /**
     * Price the growth a creature's recurring +1/+1-counter triggers will still add
     * ([GrowthPotential]): an Ouroboroid is worth the counters its next three combats put on its
     * controller's team, not only its 1/3 body. Reads nothing without card knowledge
     * ([com.wingedsheep.ai.engine.knowledge.IntentCatalog.NONE]).
     * [com.wingedsheep.ai.engine.AiProfile.LIVE] ships it.
     */
    val growthPotential: Boolean = false,
    /**
     * Price a noncreature permanent by what it does from here on: its own "when this enters"
     * triggers have already resolved and are left out of its prior
     * ([com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer.analyzeInPlay]).
     *
     * The 2026-11-02 user report: Ajani's Anguish ("When this enchantment enters, it deals X damage
     * to any target. Creatures you control have trample.") cast for X=1 the first turn it could. On
     * the battlefield it kept a removal spell's prior, so the leaf scored the cast as a permanent
     * worth a removal spell plus one damage — counting the trigger twice, once in the simulation
     * and once in the board value. [com.wingedsheep.ai.engine.AiProfile.LIVE] ships it; pinned by
     * `XSpellPatienceTest`.
     */
    val entryTriggersAreSpent: Boolean = false,
    /**
     * Under [statsReadTheBoard], pay a creature's fight bonuses only when it beats — or outlasts —
     * the **whole** opposing board, rather than the share of it ([StatContext.wholeBoard]).
     *
     * The share made the evaluation non-monotone in our own creatures: every opposing creature that
     * beats our Savannah Lions counted it in its share, so the Lions raised all of them. At 11 life
     * with Alpine Grizzly and the Lions facing Grizzly Bears, Pensive Minotaur and two Hill Giants,
     * the board scored 1.1 *higher* with the Lions dead, and `LIVE` sent it in alone to be eaten
     * (`CombatTradePropertyTest`). [com.wingedsheep.ai.engine.AiProfile.LIVE] ships it.
     */
    val thresholdsWholeBoard: Boolean = false,
) {
    companion object {
        /** Neither correction: what every number published before 2026-08-10 was measured on. */
        val LEGACY = CreatureValuation()
    }
}

/**
 * Total effective board value. Creatures are scored by combat stats + keywords.
 * Non-creature permanents get type-appropriate values. Enchantments and artifacts
 * that aren't auras get a flat bonus (they're doing something even without P/T).
 *
 * A board is a threat, so a pod folds with [OpponentAggregate.THREAT] — the runaway leader
 * dominates. A team's board is the sum of its members' (CR 810: teammates attack and block as one
 * side, so their permanents defend each other).
 */
object BoardPresence : BoardFeature {
    /** Extra value carried by a creature with a recurring opponent-mill ability. */
    const val MILL_ENGINE_VALUE = 0.75

    /**
     * Score with no card knowledge — the pre-Phase-6 behaviour, and what every caller that has no
     * [IntentCatalog] to hand still gets.
     */
    override fun score(state: GameState, projected: ProjectedState, playerId: EntityId): Double =
        score(state, projected, playerId, IntentCatalog.NONE)

    /**
     * Score with [intents] supplying a per-card prior for non-creature permanents.
     *
     * `EvaluationWeights.toEvaluator(intents)` binds this into the evaluator; on
     * [IntentCatalog.NONE] it is exactly [score].
     */
    fun score(
        state: GameState,
        projected: ProjectedState,
        playerId: EntityId,
        intents: IntentCatalog,
        sequenceLandsByUsableMana: Boolean = false,
        creatureValuation: CreatureValuation = CreatureValuation.LEGACY,
        pendingLandDropIsMana: Boolean = false,
        handAtRoot: Set<EntityId>? = null,
        modalLandRoot: ModalLandRoot? = null,
        shownReach: Map<EntityId, Int>? = null,
    ): Double {
        val sides = state.sidesFor(playerId) ?: return 0.0
        val mine = boardValue(state, projected, sides.mine, intents, creatureValuation, shownReach) +
            if (sequenceLandsByUsableMana) {
                landSequencing(state, projected, playerId, intents, pendingLandDropIsMana, handAtRoot, modalLandRoot)
            } else {
                0.0
            }
        return sides.against(OpponentAggregate.THREAT) { opponent ->
            mine - boardValue(state, projected, opponent, intents, creatureValuation, shownReach)
        }
    }

    /**
     * [score] with its profile switches bound — the feature `EvaluationWeights.toEvaluator` puts in
     * the composite. It exists as a class rather than a lambda for [rootedAt]: the land-sequencing
     * refund needs the decision root's hand (`handAtRoot`), and only a feature that knows its own
     * parameters can hand back a copy carrying it.
     */
    class Bound(
        private val intents: IntentCatalog,
        private val sequenceLandsByUsableMana: Boolean,
        private val creatureValuation: CreatureValuation,
        private val pendingLandDropIsMana: Boolean,
        private val surplusAwareLands: Boolean = false,
        private val handAtRoot: Set<EntityId>? = null,
        private val modalLandRoot: ModalLandRoot? = null,
        private val shownReach: Map<EntityId, Int>? = null,
    ) : BoardFeature {
        override fun score(state: GameState, projected: ProjectedState, playerId: EntityId): Double =
            score(
                state, projected, playerId, intents, sequenceLandsByUsableMana, creatureValuation,
                pendingLandDropIsMana, handAtRoot, modalLandRoot, shownReach,
            )

        override fun rootedAt(root: GameState, playerId: EntityId): BoardFeature =
            if (!sequenceLandsByUsableMana && !creatureValuation.statsReadTheBoard) this
            else Bound(
                intents, sequenceLandsByUsableMana, creatureValuation, pendingLandDropIsMana, surplusAwareLands,
                handAtRoot = if (sequenceLandsByUsableMana) root.getZone(playerId, Zone.HAND).toSet() else null,
                modalLandRoot = if (sequenceLandsByUsableMana && surplusAwareLands) ModalLandRoot.of(root, playerId, intents) else null,
                // Read once at the root, never at the leaf — see [StatRelevance] for why.
                shownReach = if (creatureValuation.statsReadTheBoard) StatContext.shownReachAt(root, intents) else null,
            )
    }

    private fun boardValue(
        state: GameState,
        projected: ProjectedState,
        side: List<EntityId>,
        intents: IntentCatalog,
        creatureValuation: CreatureValuation,
        shownReach: Map<EntityId, Int>? = null,
    ): Double {
        var total = 0.0
        for (playerId in side) {
            // One read of the opposing board per player, not one per creature.
            val statContext = if (creatureValuation.statsReadTheBoard) {
                StatContext.facing(state, projected, playerId, shownReach, creatureValuation.thresholdsWholeBoard)
            } else {
                null
            }
            for (entityId in projected.getBattlefieldControlledBy(playerId)) {
                val card = state.getEntity(entityId)?.get<CardComponent>() ?: continue
                total += permanentValue(state, projected, entityId, card, intents, creatureValuation, statContext)
            }
        }
        return total
    }

    /**
     * The part of a land's worth [permanentValue] cannot see: not *whether* it is tapped, but
     * whether being tapped is costing anything **this turn**.
     *
     * [permanentValue] prices an untapped land [LAND_UNTAPPED] and a tapped one [LAND_TAPPED], flat,
     * always. That constant is the only thing in the evaluator that tells one land drop from
     * another, and it is right for the wrong reason: a tapped land is not worth less because it is
     * tapped — it untaps next turn — it is worth less when the mana it is not producing is mana you
     * would have spent. Two corrections follow, and they are the same idea seen from each end:
     *
     *  1. **Refund the charge when the mana was idle.** If nothing in hand becomes castable by
     *     untapping those lands, they cost their controller nothing this turn and are worth a full
     *     land each. This is what makes "play the tapland on the turn you have nothing to cast" fall
     *     out — and, deliberately, also stops charging the AI for lands it tapped to *cast* something,
     *     which was a standing tax on spending mana at all.
     *  2. **Charge the debt while it is still in hand.** A land that always enters tapped
     *     ([CardIntent.entersTapped]) owes a turn of mana whenever it is finally played. Holding it
     *     is therefore slightly worse than holding a basic, which is what breaks the tie in 1's
     *     favour: on a turn where both drops are free, get the tapland out of your hand.
     *
     * [TAPLAND_IN_HAND] is deliberately far below [IDLE_MANA_REFUND]: tidying your hand must never
     * outrank mana you can spend right now. `BoardPresenceLandSequencingTest` pins that ordering.
     *
     * **Own seat only, never a side or an opponent.** Both halves read *hand contents* — mana values
     * and which lands enter tapped — and the AI is only entitled to its own. Reading a teammate's or
     * an opponent's would be exactly the hidden-information cheat Phase 8's determinizer exists to
     * remove, bought for a tenth of a point.
     *
     * Two approximations, both deliberate. Castability is mana *value* against a land count, not a
     * real `ManaSolver` run — colours, alternative costs and timing are ignored, because this term
     * only has to rank two land drops against each other and a solver call per evaluated state is
     * not affordable. And the untap check counts lands, the same thing [Tempo] counts, not every
     * permanent that could make mana.
     *
     * **The land drop still to come is mana too** ([pendingLandDropIsMana]). Without it the window
     * "castable once the tapped lands untap" is read off the battlefield alone, so it slides up by
     * one the moment a land is played: tapped out on four lands with only 5-drops in hand, the four
     * tapped lands are refunded as idle; play the fifth land and the 5-drops fall into the window,
     * the refund (4 × [IDLE_MANA_REFUND]) vanishes, and the land drop scores *below* passing. On our
     * own turn, with a land drop left and a land in hand, that land counts as one more untapped
     * land — so playing an untapped land leaves the window exactly where it was and is worth its
     * full [LAND_UNTAPPED], while a tapland still pays for the mana it withholds.
     *
     * **A card the line itself put into hand never closes the window** ([handAtRoot]). The window is
     * a question about the lands — would their mana have been spent — so it is asked of the hand the
     * decision started from. Asked of the leaf's hand instead, any draw or tutor while tapped out
     * pays for itself twice: the card it fetches lands in the window, the refund (up to
     * tapped × [IDLE_MANA_REFUND]) vanishes, and on four tapped lands that outweighs the card. That
     * is how Goblin Matron declined its own search for a two-drop (2026-10-11 logs, game 3 turn 9).
     * The comparisons the term exists for are untouched: a land drop or a spell leaves the root's
     * other hand cards where they were, and those are exactly the ones still counted. `null` — no
     * root known, a leaf scored on its own — counts the whole hand, as before.
     */
    private fun landSequencing(
        state: GameState,
        projected: ProjectedState,
        playerId: EntityId,
        intents: IntentCatalog,
        pendingLandDropIsMana: Boolean,
        handAtRoot: Set<EntityId>? = null,
        modalLandRoot: ModalLandRoot? = null,
    ): Double {
        // Projection on the battlefield, base state in hand: an animated Mishra's Factory is still a
        // land and a Dryad Arbor is one from the moment it arrives, and only the projection knows.
        // A card in hand has no continuous effects on it, so its printed type line is the answer.
        val lands = projected.getBattlefieldControlledBy(playerId)
            .filter { projected.hasType(it, "LAND") }
        val untapped = lands.count { state.getEntity(it)?.has<TappedComponent>() != true }
        val tapped = lands.size - untapped

        val hand = state.getZone(playerId, Zone.HAND)
            .mapNotNull { state.getEntity(it)?.get<CardComponent>() }

        val pending = if (
            pendingLandDropIsMana &&
            state.activePlayerId == playerId &&
            state.getEntity(playerId)?.get<LandDropsComponent>()?.canPlayLand == true &&
            hand.any { it.isLand }
        ) 1 else 0

        val window = (untapped + pending + 1)..(lands.size + pending)
        val windowManaValues = state.getZone(playerId, Zone.HAND)
            .filter { handAtRoot == null || it in handAtRoot }
            .mapNotNull { state.getEntity(it)?.get<CardComponent>() }
            .filter { !it.isLand }
            .flatMap { card -> intents.handCasts(card).map { it.manaValue } } +
            // A spell the line played away as its land face still asks the question. Throwing it
            // away did not make the mana idle — it removed what the mana was for, which the hand
            // count already charges. Without this, playing Pinnacle Monk as a seventh land while
            // tapped out refunded every tapped land (2026-10-12 logs, game 3 turn 13).
            modalLandRoot?.let { root -> root.playedAsLands(projected, playerId).map { root.frontManaValues.getValue(it) } }
                .orEmpty()

        var score = 0.0
        if (tapped > 0 && windowManaValues.none { it in window }) {
            score += tapped * IDLE_MANA_REFUND
        }
        score -= TAPLAND_IN_HAND * hand.count {
            it.isLand && intents.forName(it.name)?.entersTapped == true
        }
        return score
    }

    internal fun permanentValue(
        state: GameState,
        projected: ProjectedState,
        entityId: EntityId,
        card: CardComponent,
        intents: IntentCatalog = IntentCatalog.NONE,
        creatureValuation: CreatureValuation = CreatureValuation.LEGACY,
        /** The opposing board, under [CreatureValuation.statsReadTheBoard]; read here when not supplied. */
        statContext: StatContext? = null,
    ): Double {
        val container = state.getEntity(entityId) ?: return 0.0

        if (projected.isCreature(entityId)) {
            val context = statContext ?: if (creatureValuation.statsReadTheBoard) {
                projected.getController(entityId)?.let {
                    StatContext.facing(state, projected, it, null, creatureValuation.thresholdsWholeBoard)
                }
            } else {
                null
            }
            val growth = if (creatureValuation.growthPotential) {
                intents.growth?.value(state, projected, entityId, card.name) ?: 0.0
            } else {
                0.0
            }
            val millEngine = hasRepeatableMill(state, projected, entityId, intents)
            val millValue = if (millEngine) MILL_ENGINE_VALUE else 0.0
            val abilityValue = if (intents.isEnabled && !container.has<FaceDownComponent>() &&
                !projected.hasLostAllAbilities(entityId)) {
                ((intents.forPermanent(container, card.name, entrySpent = true).maxOfOrNull { it.staticPriorValue }
                    ?: CardIntent.UNKNOWN.staticPriorValue) - CardIntent.UNKNOWN.staticPriorValue)
                    .coerceAtLeast(0.0)
            } else 0.0
            // [creatureBodyValue] already pays for one exalted instance through the keyword.
            val extraExalted = (exaltedInstances(projected, entityId, container, card) - 1).coerceAtLeast(0)
            val extraAbsorb = (AbsorbInstances.total(state, projected, entityId) - 1).coerceAtLeast(0)
            val blocksAnyNumber = intents.isEnabled && !container.has<FaceDownComponent>() &&
                !projected.hasLostAllAbilities(entityId) && intents.blocksAnyNumber(card.name)
            return (creatureValue(state, projected, entityId, container, creatureValuation, context, blocksAnyNumber) + growth + millValue + abilityValue +
                extraExalted * EXALTED_INSTANCE_VALUE + extraAbsorb * ABSORB_POINT_VALUE)
                .coerceAtLeast(0.1)
        }

        // Exalted pays off on any permanent type (Cathedral of War, Angelic Benediction): each
        // instance is a +1/+1 for a lone attacker every turn, on top of what the permanent is.
        return nonCreatureValue(state, projected, entityId, container, card, intents, creatureValuation) +
            exaltedInstances(projected, entityId, container, card) * EXALTED_INSTANCE_VALUE
    }

    /**
     * How many exalted triggers [entityId] carries (CR 702.83b — each instance triggers separately),
     * counted the way the engine counts them: the printed keyword unless all abilities are lost,
     * plus one per exalted counter, and one when the keyword is only granted by a static.
     */
    internal fun exaltedInstances(
        projected: ProjectedState,
        entityId: EntityId,
        container: ComponentContainer,
        card: CardComponent,
    ): Int {
        if (!projected.hasKeyword(entityId, Keyword.EXALTED)) return 0
        val counters = container.get<CountersComponent>()?.getCount(CounterType.EXALTED) ?: 0
        val printed = if (Keyword.EXALTED in card.baseKeywords && !projected.hasLostAllAbilities(entityId)) 1 else 0
        return maxOf(printed + counters, 1)
    }

    /**
     * One exalted instance: +1/+1 until end of turn to a creature that attacks alone, every turn —
     * a little under vigilance's 0.8, about provoke's worth.
     */
    internal const val EXALTED_INSTANCE_VALUE = 0.5

    /**
     * One point of absorb: every hit on the creature, combat and burn alike, is 1 smaller, so it
     * outlasts a point of toughness (0.4).
     */
    internal const val ABSORB_POINT_VALUE = 0.7

    /** The projected spelling of every scoped protection — `PROTECTION_FROM_BLACK`, `PROTECTION_FROM_MANAVALUE_GTE_3`. */
    internal const val PROTECTION_FROM_PREFIX = "PROTECTION_FROM_"

    private fun nonCreatureValue(
        state: GameState,
        projected: ProjectedState,
        entityId: EntityId,
        container: ComponentContainer,
        card: CardComponent,
        intents: IntentCatalog,
        creatureValuation: CreatureValuation,
    ): Double {
        if (card.isLand) {
            return if (container.has<TappedComponent>()) LAND_TAPPED else LAND_UNTAPPED
        }

        // What the structural analyzer makes of the card, if this agent has card knowledge on.
        // Phase 6: `intent` is a *floor*, never a ceiling. The shape-based values below are read
        // off live game state (this Aura is attached to something, this O-Ring is holding a card)
        // and know things a static prior cannot; the prior knows what the card *does*. Taking the
        // max keeps both, and guarantees no permanent is ever valued lower than it was before
        // Phase 6 — so a position the AI played correctly on the old numbers still scores at least
        // as well.
        val prior = priorValue(state, projected, entityId, container, card, intents, creatureValuation.entryTriggersAreSpent)

        // Planeswalkers: the flat 4.0 priced a fresh Jace and a Jace at 1 loyalty identically.
        // Loyalty is both the walker's life total and its remaining activations, so it is the one
        // number that has to be in here; the intent prior carries what its abilities *do*.
        if (card.isPlaneswalker) {
            val loyalty = container.get<CountersComponent>()?.getCount(CounterType.LOYALTY) ?: 0
            if (creatureValuation.walkersFaceTheNextAttack) {
                // Continuous in loyalty, net of the attack it faces before its controller acts
                // again — see [PlaneswalkerThreat.boardValue].
                if (creatureValuation.walkersAsEngines) {
                    val shape = PlaneswalkerThreat.shape(state, entityId, null, engines = intents)
                    return PlaneswalkerThreat.valueFacingNextAttack(state, projected, entityId, intents) { damage ->
                        PlaneswalkerThreat.engineBoardValue(shape, prior, loyalty, damage)
                    }
                }
                val fuelOnly = if (creatureValuation.grantedLoyaltyAbilities) intents.loyaltyIsOnlyFuel(state, entityId)
                else intents.loyaltyIsOnlyFuel(card.name)
                return PlaneswalkerThreat.valueFacingNextAttack(state, projected, entityId, intents) { damage ->
                    PlaneswalkerThreat.boardValue(!fuelOnly, prior, loyalty, damage)
                }
            }
            return maxOf(4.0, prior + loyalty * LOYALTY_VALUE)
        }

        // Auras/equipment attached to something are valuable
        container.get<com.wingedsheep.engine.state.components.battlefield.AttachedToComponent>()?.let { attached ->
            if (creatureValuation.misaimedAurasAreNoAsset && isMisaimedAura(state, projected, entityId, attached.targetId, card, intents)) return MISAIMED_AURA_VALUE
            return maxOf(1.5, prior)
        }

        // Enchantments/artifacts exiling something (O-Ring effects) are valuable
        if (container.has<com.wingedsheep.engine.state.components.battlefield.LinkedExileComponent>()) {
            return maxOf(2.5, prior)
        }

        // General non-creature permanents. Without card knowledge this is a flat 0.5 regardless of
        // text — a signet, an Oblivion Ring and a Bitterblossom scoring the same number is the
        // blindness Phase 6 exists to remove. An uncrewed Vehicle is worth a share of the creature
        // it becomes ([VehicleBody]) plus what its abilities add over an unreadable permanent — the
        // same body-plus-ability sum a creature gets.
        val controller = projected.getController(entityId)
        val vehicle = if (controller == null || card.baseStats == null) null else vehicleBodyValue(
            projected, entityId, card, intents, controller,
            crew = VehicleBody.crewInForce(projected.getKeywords(entityId), intents.definition(card.name)?.let(VehicleBody::printedCrew)),
            keywords = projected.getKeywords(entityId),
            alternativeCrewReady = alternativeCrewReady(state, projected, entityId, container, card, intents, controller),
        )
        if (vehicle != null) return maxOf(0.5, vehicle + abilityOverBaseline(prior))
        // A permanent that animates itself under a condition (Rusted Relic, Warden of the Wall) and
        // isn't a creature right now: a share of the creature it becomes ([SelfAnimation]). Once
        // the condition holds the projection makes it a creature, priced above.
        val animated = if (!intents.isEnabled || container.has<FaceDownComponent>() || projected.hasLostAllAbilities(entityId)) null
        else intents.definition(card.name)?.let(SelfAnimation::body)
        if (animated != null) {
            val body = animated.share * creatureBodyValue(
                animated.power, animated.toughness, emptySet(), diminishingReturns = true,
            ).coerceAtLeast(0.0)
            return maxOf(0.5, body + abilityOverBaseline(prior))
        }
        return maxOf(0.5, prior)
    }

    /**
     * Whether the Aura [auraId] sits on the wrong side of the table for its controller: a curse
     * (Stay Hidden, Stay Silent's tap-and-lock) on a permanent of their own side, or a gift on an
     * opponent's. Its intent prior prices what it does to the *right* host — a lock on our own
     * creature is not "repeatable removal", and scoring it as such made casting one on our own
     * Spyglass Siren look like a 4-point gain when the only opposing creature had ward.
     *
     * False for an Aura whose reading turns on its host or cannot be read
     * ([IntentCatalog.auraHostPolarity]), and whenever a controller is unknown.
     */
    private fun isMisaimedAura(
        state: GameState,
        projected: ProjectedState,
        auraId: EntityId,
        hostId: EntityId,
        card: CardComponent,
        intents: IntentCatalog,
    ): Boolean {
        if (!intents.isEnabled || !card.isAura) return false
        val polarity = intents.auraHostPolarity(card.name)
        if (polarity != TargetPolarity.HARMFUL && polarity != TargetPolarity.BENEFICIAL) return false
        val controller = projected.getController(auraId) ?: return false
        val hostController = projected.getController(hostId) ?: return false
        val sameSide = hostController == controller || hostController in state.teamOf(controller)
        return if (polarity == TargetPolarity.HARMFUL) sameSide else state.isOpponentTo(hostController, controller)
    }

    /** An Aura doing its work on the wrong side of the table ([isMisaimedAura]) is no asset. */
    internal const val MISAIMED_AURA_VALUE = 0.1

    /**
     * Whether [controller] could crew the Vehicle [vehicleId] through its alternative crew cost right
     * now — Heart of Kiran beside a planeswalker with loyalty. Off once the Vehicle is face down or
     * has lost its abilities, the way the engine's crew action is.
     */
    private fun alternativeCrewReady(
        state: GameState,
        projected: ProjectedState,
        vehicleId: EntityId,
        container: com.wingedsheep.engine.state.ComponentContainer,
        card: CardComponent,
        intents: IntentCatalog,
        controller: EntityId,
    ): Boolean {
        if (container.has<FaceDownComponent>() || projected.hasLostAllAbilities(vehicleId)) return false
        val costs = intents.definition(card.name)?.let(VehicleBody::alternativeCrewCosts).orEmpty()
        if (costs.isEmpty()) return false
        return projected.getBattlefieldControlledBy(controller).any { payerId ->
            val payer = state.getEntity(payerId) ?: return@any false
            val definition = payer.get<CardComponent>()?.let { intents.definition(it.name) } ?: return@any false
            val counters = payer.get<CountersComponent>()
            VehicleBody.canPay(costs, definition) { counters?.getCount(it) ?: 0 }
        }
    }

    /** What a prior adds over an unreadable permanent's — the ability half of a body-plus-ability sum. */
    private fun abilityOverBaseline(prior: Double): Double =
        (prior - CardIntent.UNKNOWN.staticPriorValue).coerceAtLeast(0.0)

    /**
     * What an uncrewed Vehicle's printed body is worth to [controller] — [VehicleBody.share] of
     * [creatureBodyValue], the share set by how much of crew [crew] the controller's other
     * creatures could tap — or null when it is not a Vehicle (no crew, or no printed P/T) or the
     * catalog is off. The crew power is an upper bound: every creature the controller has, tapped
     * or not, and each Vehicle counts the whole pool as if it were the only one to crew.
     */
    private fun vehicleBodyValue(
        projected: ProjectedState,
        vehicleId: EntityId?,
        card: CardComponent,
        intents: IntentCatalog,
        controller: EntityId,
        crew: Int?,
        keywords: Set<String>,
        /** The controller can pay the Vehicle's alternative crew cost ([VehicleBody.alternativeCrewCosts]). */
        alternativeCrewReady: Boolean = false,
    ): Double? {
        if (crew == null || !intents.isEnabled) return null
        val power = card.baseStats?.basePower ?: return null
        val toughness = card.baseStats?.baseToughness ?: return null
        val crewPower = if (alternativeCrewReady) crew else projected.getBattlefieldControlledBy(controller).sumOf {
            if (it != vehicleId && projected.isCreature(it)) (projected.getPower(it) ?: 0).coerceAtLeast(0) else 0
        }
        return VehicleBody.share(crew, crewPower) *
            creatureBodyValue(power, toughness, keywords, diminishingReturns = true).coerceAtLeast(0.0)
    }

    /**
     * The prior for the permanent [entityId] *as it currently stands* — which is not the same
     * question as what its card can do.
     *
     * [IntentCatalog.forPermanent] answers with one [CardIntent] per reading in force: one for an
     * ordinary permanent, one per **unlocked** door for a Room (CR 709.5). Reading a Room as a
     * whole card would price it the same however many doors are open, which is exactly why the AI
     * would cast a half and then never pay to unlock the other — a special action that moves no
     * evaluated number can never beat passing.
     *
     * The readings combine as a baseline plus what each one adds *over* it, rather than a plain
     * sum. `UNKNOWN.staticPriorValue` is the value of a permanent the analyzer cannot read, and a
     * Room with two blank halves is still one unreadable permanent, not two — summing raw would
     * make it outrank every other unreadable permanent for no reason at all.
     */
    private fun priorValue(
        state: GameState,
        projected: ProjectedState,
        entityId: EntityId,
        container: ComponentContainer,
        card: CardComponent,
        intents: IntentCatalog,
        entrySpent: Boolean,
    ): Double {
        val inForce = intents.forPermanent(container, card.name, entrySpent)
        if (inForce.isEmpty()) return 0.0
        val unreadable = CardIntent.UNKNOWN.staticPriorValue
        return unreadable + inForce.sumOf {
            (intentValue(state, projected, entityId, it, intents) - unreadable).coerceAtLeast(0.0)
        }
    }

    /**
     * A permanent's [CardIntent] prior, plus the one board-dependent term that is cheap to read.
     *
     * An anthem is the case where a static prior is genuinely not enough: "creatures you control
     * get +1/+1" behind an empty board and the same card behind five creatures are different cards.
     * The creatures' own [creatureValue] already contains the pumped stats, so this counts only
     * what killing the anthem would *take back* — a quarter point per point of P+T handed out,
     * which is a little over half the rate [creatureValue] itself pays for toughness.
     */
    private fun intentValue(
        state: GameState,
        projected: ProjectedState,
        entityId: EntityId,
        intent: CardIntent,
        intents: IntentCatalog,
    ): Double {
        if (intent.anthemBonus <= 0) return intent.staticPriorValue
        val controller = projected.getController(entityId) ?: return intent.staticPriorValue
        return intentValue(intent, anthemReach(state, projected, controller, entityId, intent, intents))
    }

    /**
     * How many creatures [intent]'s anthem pumps for [controller]: those its
     * [CardIntent.anthemFilter] matches ("each creature you control with a level counter on it",
     * "other Merfolk you control"), not simply every creature they have. [sourceId] is the anthem
     * itself, or null while it is still a spell — an "other" lord does not pump itself either way.
     *
     * Falls back to every creature [controller] has when there is no filter to read, no
     * predicate evaluator to read it with (a catalog without a registry), or a chosen-type filter
     * on a spell that has not chosen its type yet.
     */
    private fun anthemReach(
        state: GameState,
        projected: ProjectedState,
        controller: EntityId,
        sourceId: EntityId?,
        intent: CardIntent,
        intents: IntentCatalog,
    ): Int {
        val creatures = projected.getBattlefieldControlledBy(controller).filter { projected.isCreature(it) }
        val group = intent.anthemFilter ?: return creatures.size
        val predicates = intents.predicates ?: return creatures.size
        // A chosen-type lord (Vanquisher's Banner) names its tribe on entry, so the filter alone
        // matches every creature. On the battlefield the choice is read off the source, as the
        // engine's layer resolver does — no choice yet pumps nothing. A spell has not chosen yet,
        // so it keeps the every-creature reading.
        val chosenType = if (group.chosenSubtypeKey != null) {
            sourceId ?: return creatures.size
            state.getEntity(sourceId)?.chosenSubtype() ?: return 0
        } else {
            null
        }
        val context = PredicateContext(controllerId = controller, sourceId = sourceId)
        return creatures.count { id ->
            !(group.excludeSelf && id == sourceId) &&
                (chosenType == null || projected.getSubtypes(id).any { it.equals(chosenType, ignoreCase = true) }) &&
                predicates.matches(state, projected, id, group.baseFilter, context)
        }
    }

    /**
     * The same prior for a permanent that is not on the battlefield yet, where the creature count
     * has to be supplied rather than read off the permanent's own controller.
     *
     * [spellValue] is the caller: an anthem *spell* is worth what it will pump, and that is the
     * caster's board, counted before it resolves.
     */
    private fun intentValue(intent: CardIntent, pumpedCreatures: Int): Double =
        intent.staticPriorValue + ANTHEM_VALUE_PER_STAT * intent.anthemBonus * pumpedCreatures

    /**
     * What a spell on the stack would be worth on the battlefield if it resolved, or **null** when
     * that question does not apply — the spell is an instant or a sorcery, or it is a permanent this
     * agent cannot read.
     *
     * A null is not "worth nothing", it is "not answerable this way", and the difference is the
     * whole reason [com.wingedsheep.ai.engine.knowledge.CounterPatience] can exist: an instant's or
     * a sorcery's worth *is* what it does to the board, which the leaf score already simulates, so
     * there is nothing for a prior to add. A permanent spell is the opposite case — the leaf sees it
     * only as one card leaving their hand, and what it will be once it lands is exactly the thing
     * the counterspell is trading for.
     *
     * The valuation is [permanentValue]'s, minus the parts that need a battlefield: no counters, no
     * summoning sickness, no marked damage, no attachment, and printed P/T and keywords rather than
     * projected ones. What is deliberately *kept* is the anthem term, because "creatures you control
     * get +1/+1" cast into an empty board and the same card cast into ten creatures are different
     * cards, and countering the second one is the whole point.
     *
     * @param casterId whose board the spell would join — the anthem term's creature count.
     */
    internal fun spellValue(
        state: GameState,
        projected: ProjectedState,
        card: CardComponent,
        casterId: EntityId,
        intents: IntentCatalog,
    ): Double? {
        // Lands are played, not cast; a land "spell" is a face the AI should not be pricing here.
        if (!card.isPermanent || card.isLand) return null

        if (card.isCreature) {
            val power = card.baseStats?.basePower ?: return null
            val toughness = card.baseStats?.baseToughness ?: return null
            // Printed flags ride along, as projection carries them on the battlefield ("can't be blocked").
            val keywords = card.baseKeywords.mapTo(mutableSetOf()) { it.name } + card.baseFlags.map { it.name }
            return creatureBodyValue(power, toughness, keywords).coerceAtLeast(0.1)
        }

        val intent = intents.forName(card.name) ?: return null
        val pumped = if (intent.anthemBonus > 0) anthemReach(state, projected, casterId, null, intent, intents) else 0
        // One card, one reading — [priorValue]'s "baseline plus what each reading adds over it"
        // collapses to a max when there is a single intent, and a Room is not castable as one spell.
        val prior = maxOf(CardIntent.UNKNOWN.staticPriorValue, intentValue(intent, pumped))

        // The same floors [permanentValue] applies, in the same order. A planeswalker's loyalty is
        // its card's starting loyalty, which the stack object does not carry, so it gets the flat
        // floor rather than the loyalty-scaled one; an Aura is priced as attached because resolving
        // is what attaches it.
        if (card.isPlaneswalker) return maxOf(4.0, prior)
        if (card.isAura) return maxOf(1.5, prior)
        val vehicle = vehicleBodyValue(
            projected, null, card, intents, casterId,
            crew = intents.definition(card.name)?.let(VehicleBody::printedCrew),
            keywords = card.baseKeywords.mapTo(mutableSetOf()) { it.name } + card.baseFlags.map { it.name },
        )
        if (vehicle != null) return maxOf(0.5, vehicle + abilityOverBaseline(prior))
        return maxOf(0.5, prior)
    }

    /** Board value of one point of P/T an anthem hands to one creature. */
    private const val ANTHEM_VALUE_PER_STAT = 0.25

    /**
     * Board value of a permanent's lock on targeting *itself* — "this creature can't be the target
     * of black or red spells your opponents control" (Fiendslayer Paladin): a slice of hexproof that
     * shuts out some of the opponent's removal, priced like a single colour's
     * [UntargetableByRules.COLOR_SOURCE_KEYWORDS].
     */
    internal const val SELF_TARGET_LOCK_VALUE = 0.3

    /**
     * Whether [static] is a [CardsInZonesCantBeTargeted] lock over the battlefield that covers only
     * the permanent holding it ([StatePredicate.IsSource]) — part of that creature's body, like
     * hexproof, rather than a rule about the board (Tomik's lands, Display of Dominance).
     */
    fun isSelfTargetLock(static: StaticAbility): Boolean =
        static is CardsInZonesCantBeTargeted && Zone.BATTLEFIELD in static.zones &&
            static.filter.anyOf.isEmpty() && StatePredicate.IsSource in static.filter.statePredicates

    /** Board value of one loyalty counter. Only reached with card knowledge on. */
    internal const val LOYALTY_VALUE = 0.8

    /**
     * What a creature's **body** is worth — the half of [creatureValue] that reads only stats and
     * keywords, and so is the same question whether the creature is on the battlefield or still a
     * spell on the stack ([spellValue] is the other caller).
     *
     * The keyword bonuses scale with [power] rather than [settledPower] deliberately: a Giant Growth
     * on a flier really is buying evasive damage right now, even though the stats it buys are gone
     * at cleanup — when the flier is in a fight to deal it in, which is the reading
     * [CreatureValuation.expiringStatsNeedAFight] gives `creatureValue`'s caller. Off the battlefield there are no temporary modifications, so the two coincide and
     * the defaults are the printed numbers.
     */
    internal fun creatureBodyValue(
        power: Int,
        toughness: Int,
        keywords: Set<String>,
        /** [power] and [toughness] with "until end of turn" modifications taken back off. */
        settledPower: Int = power,
        settledToughness: Int = toughness,
        /**
         * The opposing board, under [CreatureValuation.statsReadTheBoard]: stats are softened past
         * their knees and the fight thresholds they cross are paid ([StatRelevance]). Null is the
         * historical linear reading.
         */
        statContext: StatContext? = null,
        /** Soften stats past their knees even with no board to read — the vacuum card reading. */
        diminishingReturns: Boolean = statContext != null,
    ): Double {
        val p: Double
        val sp: Double
        val st: Double
        if (diminishingReturns) {
            p = StatRelevance.softPower(power)
            sp = StatRelevance.softPower(settledPower)
            st = StatRelevance.softToughness(settledToughness)
        } else {
            p = power.toDouble()
            sp = settledPower.toDouble()
            st = settledToughness.toDouble()
        }
        return statBodyValue(p, sp, st, keywords) +
            (statContext?.let { StatRelevance.thresholdBonus(settledPower, settledToughness, keywords, it) } ?: 0.0)
    }

    private fun statBodyValue(power: Double, settledPower: Double, settledToughness: Double, keywords: Set<String>): Double {
        // Base: power matters more than toughness for winning
        var value = settledPower * 1.0 + settledToughness * 0.4

        // ── Evasion (the most important combat keyword category) ──
        // "Can't be blocked" is evasion no blocker answers, so it is worth at least flying — and it
        // subsumes flying, so an unblockable flier is paid for evasion once.
        if (AbilityFlag.CANT_BE_BLOCKED.name in keywords) value += 1.5 + power * 0.3
        else if (Keyword.FLYING.name in keywords) value += 1.5 + power * 0.3
        if (Keyword.MENACE.name in keywords) value += 0.8
        if (Keyword.FEAR.name in keywords) value += 0.8
        if (Keyword.INTIMIDATE.name in keywords) value += 0.8
        if (Keyword.SHADOW.name in keywords) value += 1.0
        // Skulk evades only bigger blockers, so it is worth most on a small body.
        if (Keyword.SKULK.name in keywords) value += (0.9 - power * 0.15).coerceAtLeast(0.2)
        // Landwalk — contextual but often evasion
        if (Keyword.SWAMPWALK.name in keywords) value += 0.6
        if (Keyword.FORESTWALK.name in keywords) value += 0.6
        if (Keyword.ISLANDWALK.name in keywords) value += 0.6
        if (Keyword.MOUNTAINWALK.name in keywords) value += 0.6

        // ── Combat modifiers ──
        if (Keyword.TRAMPLE.name in keywords) value += 0.5 + power * 0.2
        if (Keyword.DEATHTOUCH.name in keywords) value += 2.0  // trades with anything
        if (Keyword.FIRST_STRIKE.name in keywords) value += 1.0 + power * 0.2
        if (Keyword.DOUBLE_STRIKE.name in keywords) value += 2.0 + power * 0.5
        if (Keyword.LIFELINK.name in keywords) value += 0.5 + power * 0.3
        if (Keyword.VIGILANCE.name in keywords) value += 0.8  // attacks without cost
        if (Keyword.PROVOKE.name in keywords) value += 0.5
        // Flanking: every blocker without it gets -1/-1 (CR 702.25a), so blocks on it trade down.
        if (Keyword.FLANKING.name in keywords) value += 0.5
        // Exalted: one instance's +1/+1 to a lone attacker each turn ([permanentValue] adds the rest).
        if (Keyword.EXALTED.name in keywords) value += EXALTED_INSTANCE_VALUE
        // Afflict: every block costs the defender life (CR 702.130a), a tax on blocking it.
        if (Keyword.AFFLICT.name in keywords) value += 0.6
        // Ingest: every hit exiles the damaged player's top card (CR 702.115a) — a little mill,
        // and the fuel a processor spends.
        if (Keyword.INGEST.name in keywords) value += 0.3

        // ── Survivability ──
        // Absorb: a point off every hit ([permanentValue] adds the points past the first).
        if (keywords.containsKeyword(Keyword.ABSORB)) value += ABSORB_POINT_VALUE
        if (Keyword.INDESTRUCTIBLE.name in keywords) value += 3.0
        if (Keyword.HEXPROOF.name in keywords) value += 1.5
        if (Keyword.SHROUD.name in keywords) value += 1.2
        // Protection projects as its scoped `PROTECTION_FROM_<quality>` keyword (white, mana value
        // 3 or greater, Goblins …), never the bare PROTECTION the client badge shows.
        if (Keyword.PROTECTION.name in keywords || keywords.any { it.startsWith(PROTECTION_FROM_PREFIX) }) value += 1.0
        // "Can't be the target of non<color> spells or abilities from non<color> sources" (Gaea's
        // Revenge): shroud against every colour but one, colorless included; "… of <color> spells
        // …" (Rebel Informer) shuts out a single colour's removal.
        if (keywords.any { it in UntargetableByRules.NON_COLOR_SOURCE_KEYWORDS }) value += 1.2
        else if (keywords.any { it in UntargetableByRules.COLOR_SOURCE_KEYWORDS }) value += 0.3

        // ── Drawbacks ──
        if (Keyword.DEFENDER.name in keywords) value -= power * 0.8 // can't attack, power mostly wasted

        return value
    }

    private fun creatureValue(
        state: GameState,
        projected: ProjectedState,
        entityId: EntityId,
        container: ComponentContainer,
        valuation: CreatureValuation = CreatureValuation.LEGACY,
        statContext: StatContext? = null,
        /** "Can block any number of creatures" — read off the card script, see [IntentCatalog.blocksAnyNumber]. */
        blocksAnyNumber: Boolean = false,
    ): Double {
        val power = projected.getPower(entityId) ?: 0
        val toughness = projected.getToughness(entityId) ?: 0
        val keywords = projected.getKeywords(entityId)

        // Discount temporary P/T modifications. "Until end of turn" effects expire
        // at cleanup — evaluate using the permanent stats so killing a 2/2 with -2/-2
        // scores better than merely shrinking a 2/3 (which recovers next turn).
        val tempMod = ExpiringStats.temporaryModification(state, entityId)
        val settledPower = (power - tempMod.first).coerceAtLeast(0)
        val settledToughness = (toughness - tempMod.second).coerceAtLeast(0)

        // The keyword bonuses scale with the power this creature will actually hit with. Under
        // [CreatureValuation.expiringStatsNeedAFight] that is the pumped power only while it is in
        // a fight still ahead — a pumped flier at home deals no evasive damage before cleanup.
        val strikingPower = if (valuation.expiringStatsNeedAFight && !ExpiringStats.inFightStillAhead(state, entityId)) {
            settledPower
        } else {
            power
        }

        // Everything that is a property of the card's own body — stats, keywords, DEFENDER — is
        // [creatureBodyValue]; everything below is a property of this permanent in this position.
        var value = creatureBodyValue(strikingPower, toughness, keywords, settledPower, settledToughness, statContext)
        if (projected.getStaticAbilities(entityId).any(::isSelfTargetLock)) value += SELF_TARGET_LOCK_VALUE

        if (!projected.cantBlock(entityId)) {
            // "Can block any number of creatures" (Palace Guard) is the capped extra block.
            value += extraBlockingValue(if (blocksAnyNumber) ANY_NUMBER_EXTRA_BLOCKS else projected.getAdditionalBlockCount(entityId))
        }


        // ── Drawbacks ──
        // "Can't attack" hung on the creature by a Pacifism takes away the same thing DEFENDER
        // does: the power. [CreatureValuation.cantAttackCostsPower] is what makes the two spellings
        // agree — see its KDoc for why the flat multiplier they used to disagree over is the wrong
        // shape. DEFENDER itself is already paid inside [creatureBodyValue]; this is the other
        // spelling, and the guard is what keeps it from being charged twice.
        if (valuation.cantAttackCostsPower &&
            projected.cantAttack(entityId) &&
            Keyword.DEFENDER.name !in keywords
        ) {
            val wasted = if (statContext != null) StatRelevance.softPower(power) else power.toDouble()
            value -= wasted * 0.8 // can't attack, power mostly wasted
        }

        // ── Combat restrictions (Pacifism, "can't block this turn", etc.) ──
        // A creature that can't block has lost its defensive value; one that can't attack can't
        // pressure. Pricing these keeps the AI from stacking redundant "target creature can't
        // block / can't attack" effects on a creature already under that restriction: hitting a
        // fresh target strictly lowers the opponent's board value, re-hitting a restricted one
        // does not. (DEFENDER's can't-attack is already priced just above — don't double-count.)
        if (projected.cantBlock(entityId)) value *= 0.85
        if (!valuation.cantAttackCostsPower &&
            projected.cantAttack(entityId) &&
            Keyword.DEFENDER.name !in keywords
        ) {
            value *= 0.85
        }

        // ── Speed ──
        if ((Keyword.HASTE.name in keywords || projected.canAttackAsThoughHasty(entityId)) &&
            container.has<SummoningSicknessComponent>()) {
            value += 0.5 // haste is most valuable the turn it enters
        }

        // +1/+1 counters represent permanent investment
        val counters = container.get<CountersComponent>()
        val plusCounters = counters?.getCount(CounterType.PLUS_ONE_PLUS_ONE) ?: 0
        value += plusCounters * 0.5

        // Summoning sickness reduces immediate threat
        if (container.has<SummoningSicknessComponent>() && Keyword.HASTE.name !in keywords &&
            !projected.canAttackAsThoughHasty(entityId)) {
            value *= 0.85
        }

        // Tapped creatures can't block, but tapping is temporary — light discount
        if (container.has<TappedComponent>()) {
            value *= 0.9
        }

        // Damaged creatures are closer to dying — but only until cleanup, which is why
        // [CreatureValuation.markedDamageFadesAtCleanup] switches this off.
        val damage = container.get<DamageComponent>()?.amount ?: 0
        if (!valuation.markedDamageFadesAtCleanup && damage > 0 && toughness > 0) {
            val healthFraction = (toughness - damage).toDouble() / toughness
            value *= (0.5 + 0.5 * healthFraction) // half value at 1 toughness remaining
        }

        return value.coerceAtLeast(0.1)
    }

    internal fun extraBlockingValue(count: Int): Double = count.coerceIn(0, ANY_NUMBER_EXTRA_BLOCKS) * 0.4

    /** The extra blocks "can block any number of creatures" is priced as — [extraBlockingValue]'s cap. */
    const val ANY_NUMBER_EXTRA_BLOCKS = 3

    /** What a land is worth on the battlefield. Historical constants; [landSequencing] refines them. */
    internal const val LAND_UNTAPPED = 0.6
    private const val LAND_TAPPED = 0.3

    /** Exactly the charge [permanentValue] applied, so an idle tapped land nets out to a full land. */
    private const val IDLE_MANA_REFUND = LAND_UNTAPPED - LAND_TAPPED

    /**
     * What holding a land that always enters tapped costs, versus holding one that does not.
     *
     * Small on purpose, and its size is the whole design: it has to break a tie between two land
     * drops that are otherwise identical, and it must never come near [IDLE_MANA_REFUND], or the AI
     * would start dumping taplands on turns where the untapped mana was live — which is the mistake
     * this term exists to stop, in the opposite direction.
     */
    private const val TAPLAND_IN_HAND = 0.1
}

/**
 * What a decision root knew about the modal double-faced cards in its player's hand whose front face
 * is a spell — the cards a line can play as a land and so throw the spell away. Read by
 * [CardAdvantage]'s modal-face charge and [BoardPresence]'s land-sequencing window under
 * `AiProfile.surplusAwareLands`. Own seat only: it reads hand contents.
 *
 * @property frontManaValues each such card's front-face mana value, by entity.
 * @property holdsALand whether the root hand also held a real land card.
 * @property waived the card was the only land on offer and its controller is behind on lands — fewer
 *   in play than both the turns it has taken and the costliest spell in hand.
 */
class ModalLandRoot(
    val frontManaValues: Map<EntityId, Int>,
    val holdsALand: Boolean,
    val waived: Boolean,
) {
    /** The cards of [frontManaValues] that the line put onto [playerId]'s battlefield as a land. */
    fun playedAsLands(projected: ProjectedState, playerId: EntityId): List<EntityId> {
        if (frontManaValues.isEmpty()) return emptyList()
        val battlefield = projected.getBattlefieldControlledBy(playerId).toSet()
        return frontManaValues.keys.filter { it in battlefield && projected.hasType(it, "LAND") }
    }

    companion object {
        private val NONE = ModalLandRoot(emptyMap(), holdsALand = false, waived = false)

        fun of(root: GameState, playerId: EntityId, intents: IntentCatalog = IntentCatalog.NONE): ModalLandRoot {
            val hand = root.getZone(playerId, Zone.HAND)
                .mapNotNull { id -> root.getEntity(id)?.get<CardComponent>()?.let { id to it } }
            // Off the battlefield a modal DFC shows its front face (CR 712.8a), so a double-faced
            // card in hand that is not a land is one whose land face, if it has one, is the back.
            val fronts = hand.filter { (_, card) -> card.isDoubleFaced && !card.isLand }
                .associate { (id, card) -> id to card.manaValue }
            if (fronts.isEmpty()) return NONE
            val holdsALand = hand.any { (_, card) -> card.isLand }
            val curveTop = hand.filter { (_, card) -> !card.isLand }.maxOfOrNull { intents.asCast(it.second).manaValue } ?: 0
            val turnsTaken = root.getEntity(playerId)?.get<PlayerTurnsTakenComponent>()?.count ?: 0
            val projected = root.projectedState
            val landsInPlay = projected.getBattlefieldControlledBy(playerId).count { projected.hasType(it, "LAND") }
            val behind = landsInPlay < minOf(turnsTaken, curveTop)
            return ModalLandRoot(fronts, holdsALand, waived = !holdsALand && behind)
        }
    }
}

// ═════════════════════════════════════════════════════════════════════════════
// Card Advantage
// ═════════════════════════════════════════════════════════════════════════════

/**
 * Cards in hand with non-linear scaling. Empty hand (topdeck mode) is heavily
 * penalized. Excess cards have diminishing returns since you'll discard at cleanup.
 *
 * A resource, so a pod folds with [OpponentAggregate.FIELD]. Hands are per player even in a team
 * format (CR 810 pools life and poison, not cards), so a side's value is the sum over its members
 * — two teammates in topdeck mode really is twice the disaster.
 */
object CardAdvantage : BoardFeature {
    /** The historical empty-hand value. See [EvaluationWeights.topdeckPenalty] for why it moves. */
    const val LEGACY_TOPDECK_PENALTY = -3.0

    override fun score(state: GameState, projected: ProjectedState, playerId: EntityId): Double =
        score(state, projected, playerId, LEGACY_TOPDECK_PENALTY)

    fun score(
        state: GameState,
        projected: ProjectedState,
        playerId: EntityId,
        topdeckPenalty: Double,
        landDropIsNotCardLoss: Boolean = false,
        priceLandsInHandAsMana: Boolean = false,
        surplusAwareLands: Boolean = false,
        modalLandRoot: ModalLandRoot? = null,
        surplusLandsReadTheHand: Boolean = false,
        intents: IntentCatalog = IntentCatalog.NONE,
    ): Double {
        val sides = state.sidesFor(playerId) ?: return 0.0
        // The earmark model only: the mana model already prices a flood on its own schedule.
        val surplus = surplusAwareLands && landDropIsNotCardLoss && !priceLandsInHandAsMana
        // Own seat only: the hand's mana needs are read off its contents (see [landDropsTheHandNeeds]).
        val readsHandOf = playerId.takeIf { surplus && surplusLandsReadTheHand }
        val mine = sideHandValue(
            state, projected, sides.mine, topdeckPenalty, landDropIsNotCardLoss, priceLandsInHandAsMana, surplus,
            readsHandOf, intents,
        ) - if (surplus && modalLandRoot != null) {
            modalFaceCharge(state, projected, playerId, topdeckPenalty, modalLandRoot, intents.takeIf { readsHandOf != null })
        } else {
            0.0
        }
        return sides.against(OpponentAggregate.FIELD) { opponent ->
            mine - sideHandValue(
                state, projected, opponent, topdeckPenalty, landDropIsNotCardLoss, priceLandsInHandAsMana,
                surplus, readsHandOf = null, intents,
            )
        }
    }

    /**
     * [score] with its profile switches bound — the feature `EvaluationWeights.toEvaluator` puts in
     * the composite. A class rather than a lambda for [rootedAt], for the same reason as
     * [BoardPresence.Bound]: the modal-face charge asks what a line cost, so it has to know which
     * spells were in hand where the line started.
     */
    class Bound(
        private val topdeckPenalty: Double,
        private val landDropIsNotCardLoss: Boolean,
        private val priceLandsInHandAsMana: Boolean,
        private val surplusAwareLands: Boolean,
        private val modalLandRoot: ModalLandRoot? = null,
        private val surplusLandsReadTheHand: Boolean = false,
        private val intents: IntentCatalog = IntentCatalog.NONE,
    ) : BoardFeature {
        override fun score(state: GameState, projected: ProjectedState, playerId: EntityId): Double =
            score(
                state, projected, playerId, topdeckPenalty, landDropIsNotCardLoss, priceLandsInHandAsMana,
                surplusAwareLands, modalLandRoot, surplusLandsReadTheHand, intents,
            )

        override fun rootedAt(root: GameState, playerId: EntityId): BoardFeature =
            if (!surplusAwareLands) this
            else Bound(
                topdeckPenalty, landDropIsNotCardLoss, priceLandsInHandAsMana, surplusAwareLands,
                ModalLandRoot.of(root, playerId, intents), surplusLandsReadTheHand, intents,
            )
    }

    /**
     * What playing a modal double-faced card as its land face cost, on top of what the hand count
     * already moved: the spell's hand value, net.
     *
     * [heldCardCount] earmarks the land drop with a land in hand, and a modal DFC whose front is a
     * spell is not a land there. So with a real land in hand the earmark sits on that land, and
     * playing the modal card instead comes out exactly as card-neutral as playing the basic — the
     * spell it threw away was invisible. 2026-10-12 AI-vs-AI logs (`live`), game 3 turn 1: Drowner
     * of Truth played as its land face with Forest, Mountain and Shattered Landscape in hand.
     *
     * The intended total is one spell's worth (the marginal of [cardValue] at the leaf's count),
     * waived — zero — when the card was the only land on offer and its controller is behind on
     * lands, because that is the spot the land face is printed for. The hand count gets there on
     * its own in one case and overshoots in another, so this charges the difference:
     *  - another land was in hand: the count moved nothing, so charge the spell;
     *  - the only land, waived: the count already charged the spell as a lost card, so refund it;
     *  - the only land, not waived: the count already charged it, so add nothing.
     */
    private fun modalFaceCharge(
        state: GameState,
        projected: ProjectedState,
        playerId: EntityId,
        topdeckPenalty: Double,
        root: ModalLandRoot,
        readsHandWith: IntentCatalog?,
    ): Double {
        val played = root.playedAsLands(projected, playerId).size
        if (played == 0) return 0.0
        val sign = when {
            root.holdsALand -> 1.0
            root.waived -> -1.0
            else -> return 0.0
        }
        val held = heldCardCount(
            state, playerId, landDropIsNotCardLoss = true, surplusAwareLands = true,
            readsHandWith = readsHandWith, projected = projected,
        )
        return sign * (cardValue(held + played, topdeckPenalty) - cardValue(held, topdeckPenalty))
    }

    private fun sideHandValue(
        state: GameState,
        projected: ProjectedState,
        side: List<EntityId>,
        topdeckPenalty: Double,
        landDropIsNotCardLoss: Boolean,
        priceLandsInHandAsMana: Boolean,
        surplusAwareLands: Boolean,
        readsHandOf: EntityId?,
        intents: IntentCatalog,
    ): Double =
        side.sumOf {
            handValue(
                state, projected, it, topdeckPenalty, landDropIsNotCardLoss, priceLandsInHandAsMana,
                surplusAwareLands, readsHandWith = intents.takeIf { _ -> it == readsHandOf },
            )
        }

    /**
     * What one player's hand is worth.
     *
     * Two models, and [priceLandsInHandAsMana] picks between them. Off, the historical one:
     * [cardValue] over a count, with [heldCardCount]'s earmark subtracting one land per land drop.
     * On, the curve prices **business** and lands are priced separately and lower — see
     * [priceLandsInHandAsMana]'s own KDoc on `AiProfile` for why that is the better shape.
     *
     * On, [landDropIsNotCardLoss] is not consulted at all. The earmark exists only to force the land
     * drop to be card-neutral, and under this model it does not need forcing: a land is simply worth
     * less in hand than on the battlefield, so playing it is positive by construction. Two mechanisms
     * for one fact would be one too many, and the newer one subsumes the older.
     */
    private fun handValue(
        state: GameState,
        projected: ProjectedState,
        playerId: EntityId,
        topdeckPenalty: Double,
        landDropIsNotCardLoss: Boolean,
        priceLandsInHandAsMana: Boolean,
        surplusAwareLands: Boolean = false,
        /** Non-null to read what the hand's cards cost — see [landDropsTheHandNeeds]. */
        readsHandWith: IntentCatalog? = null,
    ): Double {
        if (!priceLandsInHandAsMana) {
            val held = heldCardCount(state, playerId, landDropIsNotCardLoss, surplusAwareLands, readsHandWith, projected)
            return cardValue(held, topdeckPenalty)
        }
        val hand = state.getZone(playerId, Zone.HAND)
        val fromExile = playableFromExile(state, playerId)
        val lands = (hand + fromExile).count { state.getEntity(it)?.get<CardComponent>()?.isLand == true }
        return cardValue(hand.size + fromExile.size - lands + pendingDelayedDraws(state, playerId), topdeckPenalty) +
            landsInHandValue(landsInPlay(state, projected, playerId), lands)
    }

    /**
     * What the lands in a hand are worth, given how much mana their controller already has.
     *
     * A land is not worth a fixed amount: **it is worth a lot when you are short of mana and almost
     * nothing when you are already rich.** The second land of the game makes every card in your hand
     * castable a turn sooner; the eleventh is a card you would happily pitch. That is the same shape
     * [Tempo] already prices on the battlefield side (2.0 a land through the third, 1.2 through the
     * sixth, 0.4 after), so this schedule is that curve read one zone earlier rather than a new
     * guess.
     *
     * Each land in hand is priced at the count it would actually arrive at — the first at today's
     * land count, the second as if the first had been played, and so on. That is what makes a hand of
     * seven lands on turn one score as the flood it is instead of seven times the first one's value,
     * without needing a second rule about hand contents.
     */
    private fun landsInHandValue(landsInPlay: Int, landsInHand: Int): Double =
        (0 until landsInHand).sumOf { landInHandValue(landsInPlay + it) }

    /**
     * What one more land is worth to a player who already has [landsAvailable] of them.
     *
     * Bounded, at every rung, by numbers already in the evaluator rather than chosen freely — which
     * is what makes a schedule defensible where a single constant was not:
     *
     *  - **Always below what the same land is worth on the battlefield**, so playing it is a gain at
     *    every stage and never needs [landDropIsNotCardLoss] to force it. A land drop pays
     *    `BoardPresence` 0.6 × 1.5 = 0.9 plus a [Tempo] marginal of 0.6 × the numbers above:
     *    **+2.1 early, +1.62 mid, +1.14 once mana-rich**, against 0.9 / 0.5 / 0.2 here.
     *  - **Below a real card's marginal on [cardValue]**, whose working band is 0.8–1.5, so even the
     *    top rung never lets a land pass for business.
     *
     * Deliberately *not* zero at any rung, which is what the earmark made the next land drop. A land
     * in hand is a card: it is a guaranteed drop next turn, and an opponent choosing what to strip
     * would take it — a Duress that costs its victim nothing is not a model anyone would defend.
     */
    private fun landInHandValue(landsAvailable: Int): Double = when {
        landsAvailable <= 2 -> 0.9 // still hitting drops; the next land is most of the game
        landsAvailable <= 5 -> 0.5 // curve filled out, more mana still buys turns
        else -> 0.2 // mana-rich: a card you would pitch, but not one worth nothing
    }

    /** Projected, per the battlefield-filter rule: an animated Mishra's Factory is still a land. */
    private fun landsInPlay(state: GameState, projected: ProjectedState, playerId: EntityId): Int =
        projected.getBattlefieldControlledBy(playerId).count { projected.hasType(it, "LAND") }

    /** The top rung, exposed for the test that pins the schedule against [Tempo]'s own curve. */
    internal fun landInHandValueAt(landsAvailable: Int): Double = landInHandValue(landsAvailable)

    /**
     * How many cards in [playerId]'s hand are *cards* rather than mana waiting to be tapped.
     *
     * With [landDropIsNotCardLoss] off this is the hand size, which is what every published number
     * before 2026-08-07 was measured on.
     *
     * On, it holds back one land per unused land drop. Playing a land does not spend a card — it
     * relocates one, from a zone this feature prices to the battlefield that [Tempo] and
     * [BoardPresence] price. Charging the move as card loss made it a strict debit: the land drop
     * paid 1.5–3.0 here to buy 2.1 there, and at the empty-hand cliff it did not cover the
     * difference, which is why the AI would sit on its last land for the rest of the game
     * (`sequencing-02`). Holding the drop back on *both* sides of the count makes the move exactly
     * card-neutral, so [Tempo] and [BoardPresence] decide it alone.
     *
     * `LandDropsComponent.remaining` rather than the enumerator's `canPlayLand`, which also demands
     * main phase / empty stack / your turn. Land drops reset for every player at cleanup, so
     * `remaining` reads 1 for whoever is not the active player too — the earmark is symmetric and
     * survives a turn boundary instead of flickering on and off within one. It also misses the
     * `GrantAdditionalLandDrop` statics that `LandDropUtils.getAdditionalLandDrops` adds on top —
     * readable from projection alone, but deliberately not wired in here: under an Exploration the
     * second drop is still charged as card loss, which is the old behaviour rather than a new error.
     *
     * ## Known limitation: the earmarked land is priced at zero, and it is not worth zero
     *
     * Subtracting it outright buys land-drop neutrality at the wrong end. The transition really is
     * neutral — that is the fix, and it works — but both sides of it are priced as the *empty-hand
     * disaster* rather than as "a resource in hand". So at `concave-hand-2`'s `-2.0`, a hand of one
     * Forest with the drop unused scores `-2.0`, exactly what an empty hand scores and 3.0 below a
     * hand holding one Grizzly Bears; `[Forest, Bears]` scores the same as `[Bears]` alone.
     *
     * A land in hand is a card and has value. The sharpest statement of that: an opponent handed the
     * choice of what to strip would happily take it, and this feature prices that Duress at **zero**.
     * The same zero is what made every card *drawn* inside a simulation free when the library was all
     * basic lands — see `PuzzleRunner.stockLibraries` for the day that cost.
     *
     * Only **one** land is affected (`minOf(lands, drops)`), so a hand full of lands is still counted;
     * this is not "lands are worthless", it is "the next land drop is worthless while it is still in
     * hand". Fixing it means restoring neutrality at the land's *realized* value rather than at zero,
     * and that is a new flag with its own attribution column and arena run — not an edit to a term
     * that has already shipped and been measured.
     *
     * ## [surplusAwareLands]: a flood is not a full hand
     *
     * The opposite end of the same count. Past the earmarked land every land was a whole card, so
     * three lands in hand scored like three spells and a land returned to hand was a card gained even
     * when two others were already queued for the next drops. With the flag on, a land past the drops
     * of this turn and the next [LOOKAHEAD_LAND_DROPS] ([surplusLands]) counts [SURPLUS_LAND_CARD] of
     * a card. A land drop stays exactly card-neutral: it spends one drop and one land, so the surplus
     * count does not move.
     */
    private fun heldCardCount(
        state: GameState,
        playerId: EntityId,
        landDropIsNotCardLoss: Boolean,
        surplusAwareLands: Boolean = false,
        /** Non-null to read what the hand's cards cost — see [landDropsTheHandNeeds]. */
        readsHandWith: IntentCatalog? = null,
        projected: ProjectedState? = null,
    ): Double {
        val hand = state.getZone(playerId, Zone.HAND)
        val held = hand.size + playableFromExile(state, playerId).size + pendingDelayedDraws(state, playerId)
        if (!landDropIsNotCardLoss) return held.toDouble()
        val drops = state.getEntity(playerId)?.get<LandDropsComponent>()?.remaining ?: 0
        val lands = hand.count { state.getEntity(it)?.get<CardComponent>()?.isLand == true }
        val earmarked = if (drops <= 0) 0 else minOf(lands, drops)
        if (!surplusAwareLands) return (held - earmarked).toDouble()
        val lookahead = if (readsHandWith != null && projected != null) {
            landDropsTheHandNeeds(state, projected, playerId, hand, earmarked, readsHandWith)
        } else {
            LOOKAHEAD_LAND_DROPS
        }
        return held - earmarked - surplusLands(lands, drops, lookahead) * (1.0 - SURPLUS_LAND_CARD)
    }

    /**
     * Cards [playerId] may play from exile through a permission that outlasts this turn — the cards
     * an impulse draw ("exile the top two cards of your library; until the end of your next turn,
     * you may play those cards") or a theft ("you may cast it for as long as you control this
     * creature") hands them. Counted as held, beside the hand: a card you can play next turn is a
     * card, wherever it waits. Without this every such spell read as a card spent for nothing.
     * A permission behind a [MayPlayPermission.condition] is not counted unless our own turn opens
     * it ([opensOnOwnTurn]): whether another gate will be honored is a question about a later board.
     */
    private fun playableFromExile(state: GameState, playerId: EntityId): List<EntityId> {
        if (state.mayPlayPermissions.isEmpty()) return emptyList()
        return state.mayPlayPermissions.asSequence()
            .filter { it.controllerId == playerId && opensOnOwnTurn(state, it) && outlastsThisTurn(state, it) }
            .flatMap { it.cardIds }
            .filter { state.logicalZone(it)?.zoneType == Zone.EXILE }
            .distinct()
            .toList()
    }

    /**
     * Whether nothing but the holder's own turn stands between them and [permission]'s cards: no gate,
     * "during your turn", or "during any turn you attacked with this creature" (Goblin Researcher)
     * while that creature is still the object on the battlefield — once it is gone no later turn can
     * open the window, so losing it costs the card too.
     */
    private fun opensOnOwnTurn(state: GameState, permission: MayPlayPermission): Boolean =
        when (val gate = permission.condition) {
            null, IsYourTurn -> true
            is PlayerAttackedWithCreaturesThisTurn ->
                gate.player == Player.You && gate.atLeast == 1 &&
                    StatePredicate.IsSource in gate.filter.statePredicates &&
                    permission.sourceId in state.getBattlefield() &&
                    permission.sourceObject?.let(state::isCurrentObject) != false
            else -> false
        }

    /**
     * Whether a play permission is still open after this turn's cleanup — "until the end of your
     * next turn", "for as long as it remains exiled", "for as long as you control this creature".
     * A window that closes this turn is left to the search: casting the card is a legal action the
     * line can take now, and a card it can't get to before cleanup is not a card held.
     */
    private fun outlastsThisTurn(state: GameState, permission: MayPlayPermission): Boolean =
        permission.permanent || (permission.expiresAfterTurn ?: return false) > state.turnNumber

    /**
     * Cards [playerId] is already owed by a pending step-based delayed trigger it controls — "draw a
     * card at the beginning of the next turn's upkeep" (Mishra's Bauble, Arcane Denial). The draw
     * usually lands past the search horizon, so without this a line that schedules it reads as a
     * card spent for nothing. Counted as held: the step will come. An event-based one ("whenever you
     * cast a creature spell this turn, draw") may never fire, so it is not counted.
     */
    private fun pendingDelayedDraws(state: GameState, playerId: EntityId): Int =
        state.delayedTriggers.sumOf { delayed ->
            if (delayed.controllerId != playerId || delayed.fireAtStep == null) 0
            else EffectWalker.payoffLeaves(delayed.effect).sumOf { leaf ->
                val count = (leaf as? DrawCardsEffect)?.takeIf { it.target == EffectTarget.Controller }?.count
                (count as? DynamicAmount.Fixed)?.amount ?: 0
            }
        }

    /**
     * How many turns of land drops after this one the hand still wants a land for —
     * [AiProfile.surplusLandsReadTheHand]. The lookahead [surplusLands] counts a land in hand
     * against, shrunk from "the next [LOOKAHEAD_LAND_DROPS] drops, always" to the drops something
     * is waiting on.
     *
     * The same reach `CardSelectionValue.landShort` reads: the lands in play plus the one this
     * turn's drop puts there ([earmarked]), against the costliest spell still in hand. A land is
     * wanted while that reach falls short of the spell, or of [DEVELOPED_MANA] — a hand of cheap
     * spells still draws into the deck's top end, so the lands up to a developed board are never
     * surplus. The next turn's drop always counts, whatever the hand holds: a land queued for it is
     * a guaranteed play, and a card.
     *
     * Before, every land within the next two drops was a whole card, so with three lands in play,
     * Swamp and Mountain in hand and Apex Witchstalker as the only spell, landcycling the 6/4 for a
     * third land read as a card-neutral swap (2026-10-31 AI-vs-humans review, `b1a69afb` turn 7).
     *
     * **Own seat only**: this reads the mana values of the cards in a hand, and the AI is entitled
     * to its own — see [BoardPresence]'s idle-mana refund for the same rule.
     */
    private fun landDropsTheHandNeeds(
        state: GameState,
        projected: ProjectedState,
        playerId: EntityId,
        hand: List<EntityId>,
        earmarked: Int,
        intents: IntentCatalog,
    ): Int {
        val topEnd = hand.maxOfOrNull { id ->
            state.getEntity(id)?.get<CardComponent>()?.takeIf { !it.isLand }?.let(intents::asCast)?.manaValue ?: 0
        } ?: 0
        val reach = landsInPlay(state, projected, playerId) + earmarked
        return (maxOf(topEnd, DEVELOPED_MANA) - reach).coerceIn(1, LOOKAHEAD_LAND_DROPS)
    }

    /**
     * The land count a hand of cheap spells still wants before a land in hand stops being a card:
     * a Limited curve tops out around four, and [Tempo] prices the lands up to there at its steepest
     * rates (2.0 a land through the third, 1.2 for the fourth).
     */
    private const val DEVELOPED_MANA = 4

    /**
     * How many of [playerId]'s lands in hand no land drop in sight reaches: more than the drops left
     * this turn plus [lookahead] turns' worth after it.
     *
     * One land a turn is the cap, so a land past it is not mana the next turn or two can use — it
     * waits behind the others. Under `AiProfile.surplusAwareLands` the hand counts such a land as
     * [SURPLUS_LAND_CARD] of a card rather than a whole one ([LOOKAHEAD_LAND_DROPS]), and
     * `DecisionResponder` uses the one-turn reading to tell a free bounce of its own land from one
     * that costs a land drop.
     */
    fun surplusLands(state: GameState, playerId: EntityId, lookahead: Int = LOOKAHEAD_LAND_DROPS): Int {
        val drops = state.getEntity(playerId)?.get<LandDropsComponent>()?.remaining ?: 0
        val lands = state.getZone(playerId, Zone.HAND)
            .count { state.getEntity(it)?.get<CardComponent>()?.isLand == true }
        return surplusLands(lands, drops, lookahead)
    }

    private fun surplusLands(landsInHand: Int, dropsLeft: Int, lookahead: Int = LOOKAHEAD_LAND_DROPS): Int =
        (landsInHand - maxOf(dropsLeft, 0) - lookahead).coerceAtLeast(0)

    /** Turns of land drops after this one that a land in hand still counts for: "the next turn or two". */
    const val LOOKAHEAD_LAND_DROPS = 2

    /**
     * What a surplus land in hand is worth, as a fraction of a card. Near zero rather than zero: a
     * flood still has uses (discard fodder, a replacement for a destroyed land), but it is not a card
     * that does anything this game is likely to see.
     */
    const val SURPLUS_LAND_CARD = 0.1

    /**
     * The hand curve over a fractional count — piecewise linear, and equal to the historical integer
     * curve at every whole number, so a profile without `surplusAwareLands` scores exactly as before.
     * Below one card it runs straight from the empty-hand value to the first card's.
     */
    private fun cardValue(count: Double, topdeckPenalty: Double): Double = when {
        count <= 0.0 -> topdeckPenalty
        count <= 1.0 -> topdeckPenalty + count * (1.0 - topdeckPenalty)
        count <= 3.0 -> 1.0 + (count - 1) * 1.5
        count <= 7.0 -> 4.0 + (count - 3) * 0.8
        else -> 7.2 + (count - 7) * 0.2 // past 7 cards, you're discarding anyway
    }

    private fun cardValue(count: Int, topdeckPenalty: Double): Double = cardValue(count.toDouble(), topdeckPenalty)
}

// ═════════════════════════════════════════════════════════════════════════════
// Threat Assessment
// ═════════════════════════════════════════════════════════════════════════════

/**
 * Measures how close the opponent is to killing you with creatures on board.
 * A negative score means they have enough power to threaten lethal.
 *
 * This is distinct from LifeDifferential — it measures *potential* damage, not
 * actual life totals. An opponent at 5 life with 15 power on board is more
 * dangerous than one at 5 life with 1 power.
 *
 * The whole race calculation runs once per opposing side and folds with
 * [OpponentAggregate.THREAT]: this is the feature that is *about* who is going to kill whom, so the
 * matchup the AI is losing has to dominate. A side's clock is the sum of its members' power
 * (CR 805.10 — teammates attack together) and its life is the *lowest* pool on that side, since a
 * team dies when any of its pools does.
 */
object ThreatAssessment : BoardFeature {
    /**
     * The scale the race is measured on: what a full turn of urgency — a clock that kills next
     * turn — is worth before the 2.0 / 1.5 slope.
     *
     * The historical race term is linear in **turns**: `(theirClock − ourClock) × 2.0` when we are
     * faster and `× 1.5` when we are not, with a side that has no attacker handed the sentinel
     * `99.0` turns. Two things are wrong with that and they are the same thing.
     *
     * The sentinel goes into the subtraction, so an empty board facing one 2/2 scores
     * `(99 − 10) × 1.5` — **−160 once weighted**, on a scale where a point of life is worth 1.0 and
     * that 2/2 is worth 3.6 of board presence. And even without the sentinel, a turn is a turn: the
     * difference between dying on turn 10 and turn 20 counts for as much as the difference between
     * dying next turn and the turn after. It is not worth as much. A lot happens in ten turns, and
     * almost nothing the evaluator can see reaches that far.
     *
     * So [discountedRaceClock] scores the race in **urgency** — `power / life`, the share of a life
     * total removed per turn — rather than in turns. Urgency is `1 / turns`, so it discounts a
     * distant clock exactly the way distance should: a 1-turn clock is 1.0, three turns 0.33, ten
     * turns 0.1, and no creatures at all is **0.0** with no sentinel and no special case. It also
     * makes the term linear in *power*, which the turns form got backwards — going 2 power → 4 was
     * worth 7.5 there and 4 → 8 only 3.75, though each adds the same damage.
     *
     * Urgency is capped at 1.0 — nothing kills you more than dead this turn — so the whole term
     * lands inside +8/−6 raw at this scale, alongside the +8/−10 lethal bonuses below it rather
     * than fifteen times them.
     *
     * **4.0 is measured, not derived.** Near a symmetric clock of `T` turns the urgency form is the
     * turns form divided by `T²`, so the value that would reproduce the old term at a typical
     * 3-turn race is ~10 — and 10 is *too strong*, because the old term was double-counting: it
     * charges for life that [LifeDifferential] already prices at 1.0 a point and for power that
     * `BoardPresence` already prices. Swept on the 83-puzzle suite against `production`:
     *
     * | scale | 0 | 2 | 4 | 6 | 10 | 15 | 20 | unbounded (today) |
     * |---|---|---|---|---|---|---|---|---|
     * | passes | 69 | 70 | **71** | 70 | 68 | 68 | 69 | 71 |
     *
     * A real optimum rather than an edge: 0 is the control that deletes the term, and losing two
     * puzzles to it is what says the race is worth scoring at all.
     */
    const val RACE_URGENCY_SCALE = 4.0

    /**
     * How much of [life] a side removes per turn, in `[0, 1]`. `0.0` for a side with no attacker —
     * which is the whole point: the no-clock case needs no sentinel. See [RACE_URGENCY_SCALE].
     */
    private fun urgency(life: Int, power: Int): Double =
        if (power <= 0 || life <= 0) 0.0 else minOf(power.toDouble() / life, 1.0)

    /**
     * What a race lead of [lead] urgency is worth, unweighted: the [RACE_URGENCY_SCALE] with the
     * same 2.0 / 1.5 slopes [score] applies. Public so a consumer pricing one side of the race on
     * its own — `CombatAdvisor`'s follow-up under `AiProfile.attacksReadTheRace` — uses this scale
     * rather than a second one.
     */
    fun raceLeadValue(lead: Double): Double = lead * RACE_URGENCY_SCALE * if (lead > 0) 2.0 else 1.5

    /** Score with the historical turns-linear race and its `99.0` sentinel. */
    override fun score(state: GameState, projected: ProjectedState, playerId: EntityId): Double =
        score(state, projected, playerId, discountedRaceClock = false)

    /** The pre-[com.wingedsheep.ai.engine.AiProfile.evasionAfterAttacking] signature. */
    fun score(
        state: GameState,
        projected: ProjectedState,
        playerId: EntityId,
        discountedRaceClock: Boolean,
    ): Double = score(state, projected, playerId, discountedRaceClock, evasionAfterAttacking = false)

    /** The pre-[CreatureValuation.expiringStatsNeedAFight] signature. */
    fun score(
        state: GameState,
        projected: ProjectedState,
        playerId: EntityId,
        discountedRaceClock: Boolean,
        evasionAfterAttacking: Boolean,
    ): Double = score(
        state, projected, playerId, discountedRaceClock, evasionAfterAttacking, expiringStatsNeedAFight = false,
    )

    /**
     * @param discountedRaceClock score the race in urgency rather than in turns, so a distant clock
     *   is discounted and an absent one is zero. `EvaluationWeights.toEvaluator` binds this from
     *   [com.wingedsheep.ai.engine.AiProfile.discountedRaceClock]; see [RACE_URGENCY_SCALE].
     * @param evasionAfterAttacking keep tapped attackers in evasive power and stop counting a
     *   can't-block flier as air cover; see
     *   [com.wingedsheep.ai.engine.AiProfile.evasionAfterAttacking].
     * @param expiringStatsNeedAFight read an until-end-of-turn P/T change only on a creature in a
     *   fight still ahead; see [CreatureValuation.expiringStatsNeedAFight]. Every term here is about
     *   the *next* combat, and for a creature not already in this one, that combat comes after
     *   cleanup has taken the bonus away.
     */
    fun score(
        state: GameState,
        projected: ProjectedState,
        playerId: EntityId,
        discountedRaceClock: Boolean,
        evasionAfterAttacking: Boolean,
        expiringStatsNeedAFight: Boolean,
    ): Double {
        val fight = expiringStatsNeedAFight
        val sides = state.sidesFor(playerId) ?: return 0.0

        val myLife = sideLife(state, sides.mine)

        // Calculate attack potential (power of untapped, non-sick creatures)
        val myAttackPower = attackPotential(state, projected, sides.mine, fight)

        // Calculate defense capability (total toughness of untapped creatures that can block)
        val myDefense = defensePotential(state, projected, sides.mine, fight)

        return sides.against(OpponentAggregate.THREAT) { opponent ->
            val theirLife = sideLife(state, opponent)
            // Attack-left and attack-right decide who the next combat can be between. A seat that may
            // not attack us has no clock on us. Our clock on a seat we may not attack stays, as the
            // measure of what our power is worth against an opponent still to beat; only the claims
            // about the coming combat (lethal on board, evasive damage) need a legal attack.
            val theirAttackers = state.ableToAttack(opponent, sides.mine)
            val ourAttackers = state.ableToAttack(sides.mine, opponent)
            val theirAttackPower = attackPotential(state, projected, theirAttackers, fight)
            val theirDefense = defensePotential(state, projected, opponent, fight)

            // Score: positive if we're the faster clock
            var score = 0.0

            // Being closer to killing them is good.
            if (discountedRaceClock) {
                // Urgency, not turns — see [RACE_URGENCY_SCALE]. Same slopes, same sign, and the
                // no-clock sentinel simply does not exist on this path.
                val lead = urgency(theirLife, myAttackPower) - urgency(myLife, theirAttackPower)
                score += raceLeadValue(lead)
            } else {
                // How many turns until opponent kills us (if we can't block)
                val turnsUntilDead =
                    if (theirAttackPower > 0) myLife.toDouble() / theirAttackPower else 99.0
                val turnsUntilWeKill =
                    if (myAttackPower > 0) theirLife.toDouble() / myAttackPower else 99.0
                if (turnsUntilWeKill < turnsUntilDead) {
                    score += (turnsUntilDead - turnsUntilWeKill) * 2.0
                } else {
                    score -= (turnsUntilWeKill - turnsUntilDead) * 1.5
                }
            }

            // Lethal on board next turn is very valuable
            if (ourAttackers.isNotEmpty() && hasLethalOnBoard(myAttackPower, theirLife, theirDefense)) score += 8.0
            if (hasLethalOnBoard(theirAttackPower, myLife, myDefense)) score -= 10.0

            // Evasive damage (flying power they can't block)
            val theirEvasivePower = evasivePower(state, projected, theirAttackers, sides.mine, evasionAfterAttacking, fight)
            val myEvasivePower = evasivePower(state, projected, ourAttackers, opponent, evasionAfterAttacking, fight)
            score += (myEvasivePower - theirEvasivePower) * 0.5

            score
        }
    }

    /**
     * Whether an attacking side with [attackPower] kills a defending side at [life] behind
     * [defense] **this coming combat** — power enough to finish it, and more than the defender can
     * put in the way.
     *
     * Extracted so the two lethal bonuses in [score] and [lethalOnBoardAgainst] are the same claim
     * rather than the same expression written three times.
     */
    private fun hasLethalOnBoard(attackPower: Int, life: Int, defense: Int): Boolean =
        attackPower >= life && attackPower > defense

    /**
     * Whether some opposing side that may attack [playerId] can kill them with the board exactly as
     * it stands.
     *
     * The same claim [score]'s `−10.0` term makes, exposed because one consumer needs it as a
     * **veto** rather than as a number: [com.wingedsheep.ai.engine.knowledge.RemovalPatience] must
     * never talk the AI into holding a removal spell on a turn where doing nothing loses the game,
     * and "the board score will outvote the discount" is an argument about magnitudes rather than a
     * guarantee. This makes it one.
     *
     * Folded as "any opposing side", not [OpponentAggregate.THREAT]: in a pod, one player having
     * lethal on us is lethal on us however the other matchups are going.
     */
    fun lethalOnBoardAgainst(state: GameState, projected: ProjectedState, playerId: EntityId): Boolean {
        val sides = state.sidesFor(playerId) ?: return false
        val myLife = sideLife(state, sides.mine)
        val myDefense = defensePotential(state, projected, sides.mine)
        return sides.opponents.any { opponent ->
            hasLethalOnBoard(attackPotential(state, projected, state.ableToAttack(opponent, sides.mine)), myLife, myDefense)
        }
    }

    /** A side dies when its weakest life pool does, so the clock runs against the minimum. */
    private fun sideLife(state: GameState, side: List<EntityId>): Int =
        state.lifePoolsOf(side).minOrNull() ?: 20

    private fun attackPotential(
        state: GameState,
        projected: ProjectedState,
        side: List<EntityId>,
        needAFight: Boolean = false,
    ): Int {
        // Don't filter by TappedComponent — tapped creatures untap on the next
        // turn and can attack again. Filtering them out massively penalizes the
        // post-combat state (where our creatures are tapped from attacking),
        // making the AI think attacking reduced its clock to zero.
        return side.sumOf { playerId ->
            projected.getBattlefieldControlledBy(playerId)
                .filter { entityId ->
                    projected.isCreature(entityId) &&
                        !projected.cantAttack(entityId) &&
                        (state.getEntity(entityId)?.has<SummoningSicknessComponent>() != true ||
                            projected.hasKeyword(entityId, Keyword.HASTE) || projected.canAttackAsThoughHasty(entityId))
                }
                .sumOf { ExpiringStats.power(state, projected, it, needAFight) }
        }
    }

    private fun defensePotential(
        state: GameState,
        projected: ProjectedState,
        side: List<EntityId>,
        needAFight: Boolean = false,
    ): Int {
        return side.sumOf { playerId ->
            projected.getBattlefieldControlledBy(playerId)
                .filter { entityId ->
                    projected.isCreature(entityId) &&
                        !projected.cantBlock(entityId) &&
                        state.getEntity(entityId)?.has<TappedComponent>() != true
                }
                .sumOf { ExpiringStats.toughness(state, projected, it, needAFight) }
        }
    }

    /**
     * Power of creatures with flying/evasion that the defending side can't block.
     *
     * The defenders' fliers are counted only while untapped — a tapped one cannot block — but the
     * attackers' were too, which is the mistake [attackPotential] documents avoiding: the state an
     * attack plan is scored on is the post-combat one, where every flier that just attacked is
     * tapped, so attacking with an unblockable flier erased its own evasive power from the score.
     *
     * The same post-combat state exposes a second miscount: a flier that *can't block* (Aesthir
     * Glider) was counted as the defenders' air cover while it stood untapped at home, so sending it
     * in looked like it opened the skies to the opponent's fliers. It never covered them.
     *
     * [afterAttacking] fixes both; off, the historical reading.
     */
    private fun evasivePower(
        state: GameState,
        projected: ProjectedState,
        attackers: List<EntityId>,
        defenders: List<EntityId>,
        afterAttacking: Boolean,
        needAFight: Boolean = false,
    ): Int {
        val defenderHasFlyers = defenders.any { defenderId ->
            projected.getBattlefieldControlledBy(defenderId).any { entityId ->
                projected.isCreature(entityId) &&
                    state.getEntity(entityId)?.has<TappedComponent>() != true &&
                    !(afterAttacking && projected.cantBlock(entityId)) &&
                    (Keyword.FLYING.name in projected.getKeywords(entityId) ||
                        Keyword.REACH.name in projected.getKeywords(entityId))
            }
        }

        if (defenderHasFlyers) return 0 // they can block flyers

        return attackers.sumOf { attackerId ->
            projected.getBattlefieldControlledBy(attackerId)
                .filter { entityId ->
                    projected.isCreature(entityId) &&
                        Keyword.FLYING.name in projected.getKeywords(entityId) &&
                        (afterAttacking || state.getEntity(entityId)?.has<TappedComponent>() != true) &&
                        (state.getEntity(entityId)?.has<SummoningSicknessComponent>() != true ||
                            projected.hasKeyword(entityId, Keyword.HASTE) || projected.canAttackAsThoughHasty(entityId))
                }
                .sumOf { ExpiringStats.power(state, projected, it, needAFight) }
        }
    }
}

// ═════════════════════════════════════════════════════════════════════════════
// Tempo
// ═════════════════════════════════════════════════════════════════════════════

/**
 * Measures mana development and efficiency. Having more available mana means
 * casting bigger spells and holding up responses. Counts lands (not mana pool)
 * since land count is the durable measure of mana development.
 *
 * A resource, so a pod folds with [OpponentAggregate.FIELD]. Mana is *not* pooled by team — CR 810
 * shares life and poison, never mana — so a side's value is the sum of its members' own land
 * curves, evaluated one player at a time.
 */
object Tempo : BoardFeature {
    override fun score(state: GameState, projected: ProjectedState, playerId: EntityId): Double {
        val sides = state.sidesFor(playerId) ?: return 0.0

        // Each land ahead is worth about 1.5 points (mana advantage = tempo)
        // But the first few lands matter more than later ones
        val mine = sideLandValue(state, projected, sides.mine)
        return sides.against(OpponentAggregate.FIELD) { opponent ->
            mine - sideLandValue(state, projected, opponent)
        }
    }

    private fun sideLandValue(state: GameState, projected: ProjectedState, side: List<EntityId>): Double =
        side.sumOf { landValue(countLands(state, projected, it)) }

    private fun countLands(state: GameState, projected: ProjectedState, playerId: EntityId): Int {
        return projected.getBattlefieldControlledBy(playerId).count { entityId ->
            val card = state.getEntity(entityId)?.get<CardComponent>()
            card?.isLand == true
        }
    }

    /**
     * Exposed so `CardAdvantageLandDropTest` can pin `CardAdvantage`'s land-in-hand schedule against
     * this curve directly, rather than against remembered copies of these numbers.
     */
    internal fun landValueAt(count: Int): Double = landValue(count)

    private fun landValue(count: Int): Double = when {
        count <= 0 -> -5.0  // no mana is terrible
        count <= 3 -> count * 2.0  // early mana is critical
        count <= 6 -> 6.0 + (count - 3) * 1.2  // mid-game mana
        else -> 9.6 + (count - 6) * 0.4  // diminishing returns for excess mana
    }
}

// ═════════════════════════════════════════════════════════════════════════════
// One-shot mana
// ═════════════════════════════════════════════════════════════════════════════

/**
 * Mana banked in a permanent that **sacrifices itself to make it** — Treasure, Gold, a Banana, an
 * Eldrazi Spawn, Lotus Petal. [com.wingedsheep.ai.engine.AiProfile.oneShotManaIsMana].
 *
 * [Tempo] counts lands and nothing else, and [BoardPresence] prices a non-land, non-creature
 * permanent by its intent prior — which reads a Treasure's mana ability as `RAMP`, the tag of a mana
 * rock, worth a flat 0.7 board points however many lands stand beside it and whatever the hand
 * holds. Without card knowledge, or with no definition registered for the token, it is the flat 0.5
 * of an unreadable permanent. Either way nothing scored a Treasure as *mana*: a 2026-10-31 review
 * (#4116) found a choose-N mode that makes Treasure moving the score by nothing worth having, and
 * Gala Greeters' "create a tapped Treasure" lost to "gain 2 life" at 20 life with a four-drop in
 * hand one land short.
 *
 * Two parts, on [Tempo]'s scale (and [Tempo]'s weight), so they are measured in land drops:
 *
 *  - **One mana, once.** Each source is worth [ONE_SHOT_SHARE] of the next land drop on its
 *    controller's land curve — the same marginal [Tempo] would pay for that land, capped at
 *    [MARGINAL_CAP] so a Treasure beside no lands is not priced as the first land. A land makes
 *    that mana every turn; a Treasure makes it once, so it is meaningfully less, and it shrinks as
 *    the land count climbs exactly as a land drop does.
 *  - **It closes a gap.** When a nonland spell in the controller's own hand costs more than the
 *    lands (plus a land drop still in hand) can make, but no more than those lands plus every
 *    one-shot source, the sources are the mana that casts it a turn early — worth one more
 *    [ONE_SHOT_SHARE] of the marginal land, once. Mana value against a land count, the same
 *    approximation [BoardPresence]'s land sequencing makes, and for the same reason: no solver run
 *    per evaluated state. **Own seat only**: it reads the hand.
 *
 * Read off the printed abilities of the permanent's definition and off abilities granted to it
 * (a `CreateTokenEffect` token's abilities are grants), so a token with no registered definition
 * still counts when its ability was granted. A permanent that has lost its mana
 * ability, and a land (which [Tempo] already counts), are not sources. Creatures are: an Eldrazi Spawn's 0/1 body
 * is priced by [BoardPresence], the mana it banks is priced here.
 *
 * Clue, Food and Blood are not here. They also sacrifice themselves for a resource, but the
 * resource is a card or life — priced by [CardAdvantage]'s and [LifeDifferential]'s curves, net of
 * an activation cost in mana — and a term that put all three on one scale would be guessing an
 * exchange rate between currencies the evaluator already prices separately.
 */
class OneShotMana(private val intents: IntentCatalog) : BoardFeature {

    /** Whether the definition [id] prints a sacrifice-self mana ability. Definitions never change. */
    private val printed = java.util.concurrent.ConcurrentHashMap<String, Boolean>()

    override fun score(state: GameState, projected: ProjectedState, playerId: EntityId): Double {
        val sides = state.sidesFor(playerId) ?: return 0.0
        val granted = state.grantedActivatedAbilities
            .filter { isOneShotMana(it.ability) && !GrantDurationGate.activatedGrantLost(projected, it) }
            .mapTo(HashSet()) { it.entityId }
        val mine = sideValue(state, projected, sides.mine, playerId, granted)
        return sides.against(OpponentAggregate.FIELD) { opponent ->
            mine - sideValue(state, projected, opponent, null, granted)
        }
    }

    private fun sideValue(
        state: GameState,
        projected: ProjectedState,
        side: List<EntityId>,
        ownSeat: EntityId?,
        granted: Set<EntityId>,
    ): Double = side.sumOf { player ->
        val battlefield = projected.getBattlefieldControlledBy(player)
        val lands = battlefield.count { projected.hasType(it, "LAND") }
        val sources = battlefield.count { isSource(state, projected, it, granted) }
        if (sources == 0) 0.0
        else value(lands, sources) + if (player == ownSeat) gapValue(state, player, lands, sources) else 0.0
    }

    private fun isSource(state: GameState, projected: ProjectedState, id: EntityId, granted: Set<EntityId>): Boolean {
        if (projected.hasType(id, "LAND")) return false
        // A permanent turned into a Treasure lost its own abilities but has the one it was given.
        if (id in granted) return true
        if (projected.hasLostAllAbilities(id)) return false
        val card = state.getEntity(id)?.get<CardComponent>() ?: return false
        return printed.getOrPut(card.cardDefinitionId) {
            intents.definition(card.cardDefinitionId)?.script?.activatedAbilities
                ?.any(::isOneShotMana) == true
        }
    }

    private fun gapValue(state: GameState, player: EntityId, lands: Int, sources: Int): Double {
        val hand = state.getZone(player, Zone.HAND).mapNotNull { state.getEntity(it)?.get<CardComponent>() }
        val reach = lands + if (hand.any { it.isLand }) 1 else 0
        val closes = hand.any { card ->
            !card.isLand && intents.handCasts(card).let { casts ->
                casts.all { it.manaValue > reach } && casts.any { it.manaValue <= reach + sources }
            }
        }
        return if (closes) ONE_SHOT_SHARE * marginal(lands) else 0.0
    }

    companion object {
        /** A Treasure is this share of a land drop: the land's mana every turn against once. */
        const val ONE_SHOT_SHARE = 0.5

        /**
         * The steepest land drop a source is priced against. [Tempo]'s curve charges seven points
         * for the first land (no mana is "terrible"), which is the price of having no land, not
         * of a mana you would spend once.
         */
        private const val MARGINAL_CAP = 2.0

        /** [sources] one-shot mana sources beside [lands] lands, before any hand is read. */
        fun value(lands: Int, sources: Int): Double =
            (0 until sources).sumOf { ONE_SHOT_SHARE * marginal(lands + it) }

        private fun marginal(lands: Int): Double =
            (Tempo.landValueAt(lands + 1) - Tempo.landValueAt(lands)).coerceAtMost(MARGINAL_CAP)

        /** A mana ability that sacrifices its own source: one mana, once. */
        fun isOneShotMana(ability: com.wingedsheep.sdk.scripting.ActivatedAbility): Boolean =
            ability.isManaAbility && sacrificesSelf(ability.cost)

        private fun sacrificesSelf(cost: com.wingedsheep.sdk.scripting.AbilityCost): Boolean = when (cost) {
            com.wingedsheep.sdk.scripting.AbilityCost.SacrificeSelf -> true
            is com.wingedsheep.sdk.scripting.AbilityCost.Composite -> cost.costs.any(::sacrificesSelf)
            else -> false
        }
    }
}

/**
 * Life [playerId] is already owed to a waiting step-based delayed trigger — "it deals an additional
 * 3 damage to that player at the beginning of your next upkeep" (Quenchable Fire), "that player
 * loses 1 life at the beginning of their next draw step" (Nafs Asp). Fixed amounts only, aimed at
 * the player by a baked id or as the player the trigger fires for. An event-based one may never fire,
 * so it is not counted.
 */
internal fun pendingDelayedLifeLoss(state: GameState, playerId: EntityId): Int =
    state.delayedTriggers.sumOf { delayed ->
        if (delayed.fireAtStep == null) return@sumOf 0
        fun aimsAtPlayer(target: EffectTarget): Boolean = when (target) {
            is EffectTarget.SpecificEntity -> target.entityId == playerId
            EffectTarget.PlayerRef(Player.TriggeringPlayer) -> delayed.fireOnPlayerId == playerId
            else -> false
        }
        EffectWalker.payoffLeaves(delayed.effect).sumOf { leaf ->
            when (leaf) {
                is DealDamageEffect -> if (aimsAtPlayer(leaf.target)) (leaf.amount as? DynamicAmount.Fixed)?.amount ?: 0 else 0
                is LoseLifeEffect -> if (aimsAtPlayer(leaf.target)) (leaf.amount as? DynamicAmount.Fixed)?.amount ?: 0 else 0
                else -> 0
            }
        }
    }
