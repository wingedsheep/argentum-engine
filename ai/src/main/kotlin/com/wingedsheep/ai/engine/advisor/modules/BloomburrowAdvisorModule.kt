package com.wingedsheep.ai.engine.advisor.modules

import com.wingedsheep.ai.engine.advisor.*
import com.wingedsheep.ai.engine.evaluation.BoardPresence
import com.wingedsheep.ai.engine.scoreOrRankLast
import com.wingedsheep.engine.core.*
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.ai.engine.anyOpponent
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.mechanics.layers.ProjectedState
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId

/**
 * AI advisors for Bloomburrow (BLB) cards.
 *
 * Organized by archetype rather than individual cards — many cards share
 * the same strategic pattern (e.g., all combat tricks should be held for combat).
 */
class BloomburrowAdvisorModule : CardAdvisorModule {
    override fun register(registry: CardAdvisorRegistry) {
        registry.register(CombatTrickAdvisor)
        registry.register(FlashAuraAdvisor)
        registry.register(InstantRemovalAdvisor)
        registry.register(CounterspellAdvisor)
        registry.register(SpellgyreAdvisor)
        registry.register(BoardWipeAdvisor)
        registry.register(ProtectionAdvisor)
        registry.register(GraveyardRetrievalAdvisor)
        registry.register(BiteSpellAdvisor)
        registry.register(FlashCreatureAdvisor)
        registry.register(ModalRemovalAdvisor)
    }
}

// ═════════════════════════════════════════════════════════════════════════════
// Shared Utilities
// ═════════════════════════════════════════════════════════════════════════════

/** True when the game is in a combat step where tricks are most effective. */
private fun isCombatStep(state: GameState): Boolean =
    state.step.phase == Phase.COMBAT && state.step != Step.END_COMBAT

/** True when it's the AI's own main phase. */
private fun isOwnMainPhase(state: GameState, playerId: EntityId): Boolean =
    state.isActiveTurnFor(playerId) && state.step.isMainPhase

/** True when it's the opponent's turn. */
private fun isOpponentsTurn(state: GameState, playerId: EntityId): Boolean =
    !state.isActiveTurnFor(playerId)

/** Sum of creature board value for a player. */
private fun creatureBoardValue(state: GameState, projected: ProjectedState, playerId: EntityId): Double {
    return projected.getBattlefieldControlledBy(playerId).sumOf { entityId ->
        val card = state.getEntity(entityId)?.get<CardComponent>() ?: return@sumOf 0.0
        if (projected.isCreature(entityId)) {
            BoardPresence.permanentValue(state, projected, entityId, card)
        } else 0.0
    }
}

/** Get player's hand size. */
private fun handSize(state: GameState, playerId: EntityId): Int =
    state.getZone(playerId, Zone.HAND).size

// ═════════════════════════════════════════════════════════════════════════════
// Combat Tricks — hold for combat, don't waste on main phase
// ═════════════════════════════════════════════════════════════════════════════

/**
 * Covers all instant-speed pump spells. The generic AI often casts these during
 * main phase because the 1-ply simulation sees "bigger creature = better board."
 * In practice these should almost always be held for combat.
 */
object CombatTrickAdvisor : CardAdvisor {
    override val cardNames = setOf(
        // Pure pump / protection instants
        "Shore Up",
        "High Stride",
        "Overprotect",
        "Mabel's Mettle",
        "Scales of Shale",
        "Might of the Meek",
        "Rabbit Response",
        "Crumb and Get It",
        "Valley Rally",
    )

    override fun evaluateCast(context: CastContext): Double? {
        val state = context.state
        val playerId = context.playerId

        // During combat: let default simulation decide (it works well here)
        if (isCombatStep(state)) return null

        // Something on the stack (opponent's removal, combat trick, etc.):
        // let simulation decide freely — it will correctly evaluate whether
        // hexproof/indestructible/toughness buff saves our creature
        if (state.stack.isNotEmpty()) return null

        // Opponent's turn, empty stack: small penalty — hold for combat or
        // a response to removal rather than casting proactively
        if (isOpponentsTurn(state, playerId)) {
            return context.defaultScore - 1.0
        }

        // Own main phase, empty stack: heavily penalize — hold for combat
        if (isOwnMainPhase(state, playerId)) {
            return context.passScore - 1.0
        }

        return null
    }
}

// ═════════════════════════════════════════════════════════════════════════════
// Flash Auras — prefer combat but fine to cast proactively (they cantrip)
// ═════════════════════════════════════════════════════════════════════════════

/**
 * Flash auras that draw a card on ETB (e.g., Feather of Flight).
 *
 * Unlike pure combat tricks, these are card-neutral and give permanent buffs.
 * Combat timing is still ideal (surprise blocker with flying), but casting
 * during main phase is acceptable — the card draw and permanent evasion
 * are valuable enough to justify proactive use.
 */
object FlashAuraAdvisor : CardAdvisor {
    override val cardNames = setOf(
        "Feather of Flight",
    )

    override fun evaluateCast(context: CastContext): Double? {
        val state = context.state
        val playerId = context.playerId

        // During combat: ideal — surprise flying blocker or save a creature
        if (isCombatStep(state)) return context.defaultScore + 1.0

        // Something on the stack (opponent's removal): let simulation decide
        // freely — the aura might save our creature
        if (state.stack.isNotEmpty()) return null

        // Opponent's turn outside combat: decent timing
        if (isOpponentsTurn(state, playerId)) return null

        // Own main phase: light penalty — prefer combat timing but don't
        // block it. The card draw makes it card-neutral, and flying is
        // a permanent upgrade worth deploying.
        if (isOwnMainPhase(state, playerId)) {
            return context.defaultScore - 0.5
        }

        return null
    }
}

// ═════════════════════════════════════════════════════════════════════════════
// Instant Removal — prefer combat or opponent's turn, bonus during combat
// ═════════════════════════════════════════════════════════════════════════════

/**
 * Instant-speed removal should ideally be used during combat or the opponent's
 * turn, but shouldn't be hoarded forever. Give a bonus during combat (the ideal
 * timing) and a moderate penalty during own main phase.
 */
object InstantRemovalAdvisor : CardAdvisor {
    override val cardNames = setOf(
        "Sonar Strike",
        "Repel Calamity",
        "Take Out the Trash",
        "Early Winter",
        "Conduct Electricity",
        "Dire Downdraft",
        "Feed the Cycle",
        "Savor",
    )

    override fun evaluateCast(context: CastContext): Double? {
        val state = context.state
        val playerId = context.playerId

        // During combat: ideal timing — bonus to push past the pass threshold.
        // Killing an attacker prevents combat damage; killing a blocker lets ours through.
        if (isCombatStep(state)) {
            return context.defaultScore + 1.5
        }

        // Opponent's turn outside combat: good timing (they can't rebuild).
        // Let simulation decide freely.
        if (isOpponentsTurn(state, playerId)) return null

        // Own main phase: light penalty — prefer holding for combat,
        // but don't block it when the target is high-value
        // (e.g., killing a tapped 5/5 is still worth it).
        if (isOwnMainPhase(state, playerId)) {
            return context.defaultScore - 1.0
        }

        return null
    }
}

// ═════════════════════════════════════════════════════════════════════════════
// Modal removal/utility — lighter hold than pure removal
// ═════════════════════════════════════════════════════════════════════════════

/**
 * Instants with both removal and non-removal modes (e.g., Pawpatch Formation:
 * destroy flyer / destroy enchantment / draw + Food).
 *
 * Holding for opponent's turn is ideal when removal targets exist, but the
 * non-removal mode is a fine main-phase play. Use a lighter penalty than
 * pure InstantRemovalAdvisor (-1.5 vs -3.0) so the AI doesn't over-hold
 * when it could just draw a card.
 */
object ModalRemovalAdvisor : CardAdvisor {
    override val cardNames = setOf(
        "Pawpatch Formation",
    )

    override fun evaluateCast(context: CastContext): Double? {
        val state = context.state
        val playerId = context.playerId

        // During combat or opponent's turn: let simulation decide
        if (isCombatStep(state) || isOpponentsTurn(state, playerId)) return null

        // Own main phase: light penalty — holding is better if removal targets
        // appear, but the non-removal mode is fine to cast now
        if (isOwnMainPhase(state, playerId)) {
            return context.defaultScore - 1.5
        }

        return null
    }
}

// ═════════════════════════════════════════════════════════════════════════════
// Counterspells — hold for opponent's turn
// ═════════════════════════════════════════════════════════════════════════════

/**
 * Pure counterspells (no alternate mode). Must be held for opponent's spells.
 */
object CounterspellAdvisor : CardAdvisor {
    override val cardNames = setOf(
        "Dazzling Denial",
        "Long River's Pull",
    )

    override fun evaluateCast(context: CastContext): Double? {
        val state = context.state
        val playerId = context.playerId

        // Opponent's turn with something on the stack: let simulation decide
        if (isOpponentsTurn(state, playerId) && state.stack.isNotEmpty()) return null

        // Own turn: heavily penalize — hold it
        if (state.isActiveTurnFor(playerId)) {
            return context.passScore - 2.0
        }

        // Opponent's turn but nothing to counter: still hold it
        if (state.stack.isEmpty()) {
            return context.passScore - 1.0
        }

        return null
    }
}

/**
 * Spellgyre: modal — counter spell OR surveil 2 + draw 2.
 *
 * Unlike pure counterspells, the draw mode is a fine play on your own turn
 * when you're low on cards. But generally hold for the counter option.
 */
object SpellgyreAdvisor : CardAdvisor {
    override val cardNames = setOf("Spellgyre")

    override fun evaluateCast(context: CastContext): Double? {
        val state = context.state
        val playerId = context.playerId

        // Opponent's turn with something on the stack: always allow (might counter)
        if (isOpponentsTurn(state, playerId) && state.stack.isNotEmpty()) return null

        // Own main phase: only allow when very low on cards (0-1 in hand)
        // and ahead on board — otherwise hold the counter
        if (isOwnMainPhase(state, playerId)) {
            val myHand = handSize(state, playerId)
            if (myHand <= 1) {
                return context.defaultScore - 2.0  // still penalized but not blocked
            }
            return context.passScore - 2.0  // block it — hold the counter
        }

        // Opponent's turn, nothing on stack: hold it
        if (isOpponentsTurn(state, playerId) && state.stack.isEmpty()) {
            return context.passScore - 1.0
        }

        return null
    }
}

// ═════════════════════════════════════════════════════════════════════════════
// Board Wipes — only cast when behind on board, consider hand for rebuilding
// ═════════════════════════════════════════════════════════════════════════════

/**
 * Board wipes destroy our own creatures too. Worthwhile when:
 * - Opponent's board is significantly better than ours, OR
 * - We have cards in hand to rebuild and opponent doesn't
 */
object BoardWipeAdvisor : CardAdvisor {
    override val cardNames = setOf(
        "Starfall Invocation",
        "Wildfire Howl",
    )

    override fun evaluateCast(context: CastContext): Double? {
        val state = context.state
        val playerId = context.playerId
        val opponentId = state.anyOpponent(playerId) ?: return null
        val projected = context.projected

        val myBoardValue = creatureBoardValue(state, projected, playerId)
        val oppBoardValue = creatureBoardValue(state, projected, opponentId)

        val myHand = handSize(state, playerId)
        val oppHand = handSize(state, opponentId)

        // Hand advantage: having cards to rebuild while opponent is empty
        // shifts the calculus — wiping at parity is fine if we can rebuild
        val handEdge = (myHand - oppHand).coerceIn(-3, 3) * 1.0

        // Ahead on board and no hand advantage: don't wipe
        if (oppBoardValue <= myBoardValue * 1.2 && handEdge <= 0) {
            return context.passScore - 2.0
        }

        // Behind on board: bonus scales with deficit + hand edge
        val deficit = oppBoardValue - myBoardValue
        return context.defaultScore + deficit * 0.3 + handEdge
    }
}

// ═════════════════════════════════════════════════════════════════════════════
// Board Protection — hold for the opponent's turn
// ═════════════════════════════════════════════════════════════════════════════

/**
 * Protection for the whole board (Dawn's Truce). Reactive, so held for the opponent's turn.
 */
object ProtectionAdvisor : CardAdvisor {
    override val cardNames = setOf(
        "Dawn's Truce",
    )

    override fun evaluateCast(context: CastContext): Double? {
        val state = context.state
        val playerId = context.playerId

        if (isOpponentsTurn(state, playerId)) return null

        if (isOwnMainPhase(state, playerId)) {
            return context.passScore - 2.0
        }

        return null
    }
}

// ═════════════════════════════════════════════════════════════════════════════
// Graveyard Retrieval — always return creatures when possible
// ═════════════════════════════════════════════════════════════════════════════

/**
 * Cards that return creatures from graveyard to hand (Hazel's Nocturne, etc.).
 *
 * The generic AI sometimes chooses 0 targets on "up to N" graveyard retrieval
 * because the 1-ply simulation doesn't fully value cards in hand. Getting
 * creatures back is almost always correct — override to select the maximum.
 */
object GraveyardRetrievalAdvisor : CardAdvisor {
    override val cardNames = setOf(
        "Hazel's Nocturne",
    )

    override fun respondToDecision(context: AdvisorDecisionContext): DecisionResponse? {
        val decision = context.decision as? ChooseTargetsDecision ?: return null
        if (decision.targetRequirements.size != 1) return null

        val req = decision.targetRequirements.first()
        val targets = decision.legalTargets[req.index] ?: return null
        if (targets.isEmpty()) return null

        // Select up to maxTargets creatures, preferring higher mana value
        val state = context.state
        val ranked = targets.sortedByDescending { entityId ->
            val card = state.getEntity(entityId)?.get<CardComponent>()
            card?.manaValue ?: 0
        }

        val count = req.maxTargets.coerceAtMost(ranked.size)
        return TargetsResponse(decision.id, mapOf(req.index to ranked.take(count)))
    }
}

// ═════════════════════════════════════════════════════════════════════════════
// Flash Creatures — prefer casting on opponent's turn after attackers declared
// ═════════════════════════════════════════════════════════════════════════════

/**
 * Flash creatures with big bodies (e.g., Galewind Moose 6/6 flash vigilance reach).
 *
 * The generic AI casts these during its own main phase because it sees
 * "big creature = good board." But flash creatures are far more valuable
 * when cast after the opponent declares attackers — they can block
 * immediately and the opponent can't play around them.
 */
object FlashCreatureAdvisor : CardAdvisor {
    override val cardNames = setOf(
        "Galewind Moose",
    )

    override fun evaluateCast(context: CastContext): Double? {
        val state = context.state
        val playerId = context.playerId

        // Opponent's declare attackers or later combat step: ideal timing — ambush block
        if (isOpponentsTurn(state, playerId) && isCombatStep(state)) {
            return context.defaultScore + 3.0
        }

        // Opponent's turn outside combat: still good (they can't remove it before attacking)
        if (isOpponentsTurn(state, playerId)) return null

        // Own main phase: penalize — hold for opponent's combat
        if (isOwnMainPhase(state, playerId)) {
            return context.defaultScore - 4.0
        }

        return null
    }
}

// ═════════════════════════════════════════════════════════════════════════════
// Bite / Fight spells — joint target simulation
// ═════════════════════════════════════════════════════════════════════════════

/**
 * Bite and fight spells — cards where your creature deals damage to (or fights)
 * an opponent's creature. The two targets are coupled — damage depends on the
 * attacking creature's power — but the generic AI picks each target independently.
 *
 * This advisor does joint simulation: try combinations of (my creature, their creature)
 * and pick the pair that produces the best board state. This lets the AI understand
 * that pumping the 4/4 to deal 5 damage kills the opponent's 5/5, or that the 6/6
 * should fight the 5/5 rather than the 1/1.
 *
 * Covers: Rabid Gnaw (bite + pump), Polliwallop (bite × 2), Longstalk Brawl (fight),
 * Hunter's Talent (bite on ETB).
 */
object BiteSpellAdvisor : CardAdvisor {
    override val cardNames = setOf(
        "Rabid Gnaw",
        "Polliwallop",
        "Longstalk Brawl",
        "Hunter's Talent",
    )

    override fun evaluateCast(context: CastContext): Double? {
        val state = context.state
        val playerId = context.playerId

        // During combat: bite/fight spells are devastating — our creature
        // survives and theirs dies. Give a strong bonus.
        if (isCombatStep(state)) {
            return context.defaultScore + 1.5
        }

        // Opponent's turn outside combat: good timing — let simulation decide.
        if (isOpponentsTurn(state, playerId)) return null

        // Own main phase: light penalty — prefer holding for combat timing
        // but don't hoard forever. Bite spells are efficient removal (we
        // keep our creature) so the penalty is lighter than pure removal.
        if (isOwnMainPhase(state, playerId)) {
            return context.defaultScore - 0.5
        }

        return null
    }

    override fun respondToDecision(context: AdvisorDecisionContext): DecisionResponse? {
        val decision = context.decision as? ChooseTargetsDecision ?: return null
        if (decision.targetRequirements.size != 2) return null

        val req0 = decision.targetRequirements[0]
        val req1 = decision.targetRequirements[1]
        val myCreatures = decision.legalTargets[req0.index] ?: return null
        val theirCreatures = decision.legalTargets[req1.index] ?: return null

        if (myCreatures.isEmpty() || theirCreatures.isEmpty()) return null

        // Cap combinations to avoid explosion (6 * 6 = 36 simulations max)
        val myCandidates = myCreatures.take(6)
        val theirCandidates = theirCreatures.take(6)

        var bestScore = Double.NEGATIVE_INFINITY
        var bestMine: EntityId = myCandidates.first()
        var bestTheirs: EntityId = theirCandidates.first()

        for (mine in myCandidates) {
            for (theirs in theirCandidates) {
                val response = TargetsResponse(
                    decision.id,
                    mapOf(req0.index to listOf(mine), req1.index to listOf(theirs))
                )
                val result = context.simulator.simulateDecision(context.state, response)
                val score = result.scoreOrRankLast {
                    context.evaluator.evaluate(it, it.projectedState, context.playerId)
                }
                if (score > bestScore) {
                    bestScore = score
                    bestMine = mine
                    bestTheirs = theirs
                }
            }
        }

        return TargetsResponse(
            decision.id,
            mapOf(req0.index to listOf(bestMine), req1.index to listOf(bestTheirs))
        )
    }
}
