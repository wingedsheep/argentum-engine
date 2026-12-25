package com.wingedsheep.ai.engine.evaluation

import com.wingedsheep.ai.engine.knowledge.EffectWalker
import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.handlers.effects.DamageUtils
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.GrantsCantLoseGameFromLifeComponent
import com.wingedsheep.engine.state.components.identity.functioningCardDefinition
import com.wingedsheep.sdk.core.Format
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.conditions.Compare
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.effects.ForceSacrificeEffect
import com.wingedsheep.sdk.scripting.effects.GainLifeEffect
import com.wingedsheep.sdk.scripting.effects.LoseGameEffect
import com.wingedsheep.sdk.scripting.effects.MoveCollectionEffect
import com.wingedsheep.sdk.scripting.effects.MoveType
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.values.DynamicAmount

/**
 * How much damage this turn still kills a player whom 0 life doesn't, read off the board. The shields
 * that say so each turn damage into another way to lose, and a block decided without playing combat
 * out (a forecast of the opponent's blocks, a playout, the first of two teammates to choose) has only
 * this to go by. With simulation on, [LifeDifferential.expendableLife] and the engine answer instead.
 */
internal object ShieldedDamage {

    /**
     * The damage that loses [playerId] the game: their life total without a shield, else the least
     * that any of these takes, or [LifeDifferential.LIFE_BEYOND_DAMAGE] when none applies:
     * - poison, while damage is dealt to them as though its source had infect (Phyrexian Unlife);
     * - a life total that loses once it is high enough, with life lost coming back as more (Transcendence);
     * - permanents to sacrifice, or cards to discard, one for each damage (Lich, Marina Vendrell's Grimoire).
     */
    fun toKill(state: GameState, playerId: EntityId, cardRegistry: CardRegistry?): Int {
        val life = LifeDifferential.expendableLife(state, playerId)
        if (life != LifeDifferential.LIFE_BEYOND_DAMAGE || cardRegistry == null) return life
        val predicates = PredicateEvaluator(cardRegistry)
        val poisons = DamageUtils.playerDealtDamageAsThoughInfect(state, playerId, predicates)
        val limits = mutableListOf(life)
        if (poisons) {
            limits += ((state.format as? Format.TwoHeadedGiant)?.poisonThreshold ?: 10) - state.teamPoison(playerId)
        }
        for (id in state.getBattlefield()) {
            if (state.getEntity(id)?.has<GrantsCantLoseGameFromLifeComponent>() != true) continue
            if (state.projectedState.getController(id) != playerId) continue
            val script = state.functioningCardDefinition(id, cardRegistry)?.script ?: continue
            // Damage dealt as poison costs no life, so nothing triggers on losing it.
            val perDamage = script.triggeredAbilities.filter { it.isDealtDamage() || (!poisons && it.losesLife()) }
            for (ability in perDamage) {
                val leaves = EffectWalker.leaves(ability.effect)
                if (leaves.none(::losesTheGame)) continue
                leaves.firstNotNullOfOrNull { it as? ForceSacrificeEffect }?.let { sacrifice ->
                    val fodder = state.getBattlefield().filter {
                        state.projectedState.getController(it) == playerId && predicates.matches(
                            state, state.projectedState, it, sacrifice.filter, PredicateContext(playerId, sourceId = id),
                        )
                    }
                    // A shield that has to go too no longer keeps them in the game.
                    limits += fodder.size + if (id in fodder) 0 else 1
                }
                if (leaves.any { it is MoveCollectionEffect && it.moveType == MoveType.Discard }) {
                    limits += state.getHand(playerId).size
                }
            }
            val gainedPerLost = perDamage.filter { it.losesLife() }.sumOf { gainPerLifeLost(it.effect) }
            if (gainedPerLost > 1) {
                script.stateTriggeredAbilities.filter { EffectWalker.leaves(it.effect).any(::losesTheGame) }
                    .mapNotNull { losingLifeTotal(it.condition as? Compare) }
                    .minOrNull()
                    ?.let { ceiling ->
                        val net = gainedPerLost - 1
                        limits += (ceiling - state.lifeTotal(playerId) + net - 1).floorDiv(net)
                    }
            }
        }
        return limits.min().coerceAtLeast(1)
    }

    private fun TriggeredAbility.isDealtDamage() =
        (trigger as? EventPattern.DealsDamageEvent)?.recipient == Recipient.You

    private fun TriggeredAbility.losesLife() =
        (trigger as? EventPattern.LifeLossEvent)?.player == Player.You

    private fun losesTheGame(leaf: Effect) = leaf is LoseGameEffect &&
        (leaf.target == EffectTarget.Controller || leaf.target == EffectTarget.PlayerRef(Player.You))

    /** N of "you gain N life for each 1 life you lost", or 0. */
    private fun gainPerLifeLost(effect: Effect): Int = EffectWalker.leaves(effect).sumOf { leaf ->
        val amount = (leaf as? GainLifeEffect)?.amount
        if (amount is DynamicAmount.Multiply && amount.amount is DynamicAmount.ContextProperty) amount.multiplier else 0
    }

    /** N of "when you have N or more life", or null. */
    private fun losingLifeTotal(condition: Compare?): Int? = condition
        ?.takeIf { it.left == DynamicAmount.LifeTotal(Player.You) && it.operator == ComparisonOperator.GTE }
        ?.let { (it.right as? DynamicAmount.Fixed)?.amount }
}
