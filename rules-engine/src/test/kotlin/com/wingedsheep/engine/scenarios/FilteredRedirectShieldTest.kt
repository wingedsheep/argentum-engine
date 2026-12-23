package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.handlers.effects.combat.RedirectNextDamageExecutor
import com.wingedsheep.engine.state.components.battlefield.DamageComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.RedirectNextDamageEffect
import com.wingedsheep.sdk.scripting.effects.RedirectScope
import com.wingedsheep.sdk.scripting.events.DamageType
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * `RedirectNextDamageEffect.sourceFilter` and `.damageType` — a redirection shield that applies only
 * to some of the damage bound for its protected recipient: damage from a *class* of sources judged
 * when the damage would be dealt (Kjeldoran Royal Guard's "by unblocked creatures"), and only one
 * kind of damage (its "combat damage"). Exercised through the real combat and spell damage paths.
 */
class FilteredRedirectShieldTest : ScenarioTestBase() {
    init {
        /** Player 2's turn: Hill Giant (3/3) and Savannah Lions (1/1) to attack with, Lightning Bolt in hand. */
        fun board(step: Step = Step.PRECOMBAT_MAIN) = scenario().withPlayers("Defender", "Attacker")
            .withCardOnBattlefield(1, "Grizzly Bears")
            .withCardOnBattlefield(1, "Centaur Courser")
            .withCardOnBattlefield(2, "Hill Giant", summoningSickness = false)
            .withCardOnBattlefield(2, "Savannah Lions", summoningSickness = false)
            .withCardInHand(2, "Lightning Bolt")
            .withLandsOnBattlefield(2, "Mountain", 1)
            .withActivePlayer(2)
            .inPhase(step.phase, step).build()

        /** Player 1 installs "damage to you … is dealt to Grizzly Bears instead" with the given axes. */
        fun TestGame.install(sourceFilter: GameObjectFilter?, damageType: DamageType) {
            val effect = RedirectNextDamageEffect(
                protectedTargets = listOf(EffectTarget.Controller), redirectTo = EffectTarget.Self,
                scope = RedirectScope.CONTINUOUS, sourceFilter = sourceFilter, damageType = damageType
            )
            val result = RedirectNextDamageExecutor(PredicateEvaluator(cardRegistry).amounts).execute(
                state, effect, EffectContext(sourceId = findPermanent("Grizzly Bears"), controllerId = player1Id)
            )
            result.error shouldBe null
            state = result.state
        }

        fun TestGame.attackWithBoth() {
            declareAttackers(mapOf("Hill Giant" to 1, "Savannah Lions" to 1)).error shouldBe null
        }

        test("only the unblocked attacker's combat damage is redirected, judged at damage time") {
            val game = board(Step.DECLARE_ATTACKERS)
            // Installed before blockers exist: "unblocked" is read when the damage would be dealt.
            game.install(GameObjectFilter.Creature.unblocked(), DamageType.Combat)
            game.attackWithBoth()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Centaur Courser" to listOf("Savannah Lions"))).error shouldBe null
            game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)

            withClue("the unblocked Giant's 3 went to the Bears instead of the defender") {
                game.getLifeTotal(1) shouldBe 20
                game.isInGraveyard(1, "Grizzly Bears") shouldBe true
            }
            withClue("the blocked Lions dealt their damage to the blocking Courser, not to the Bears") {
                game.state.getEntity(game.findPermanent("Centaur Courser")!!)?.get<DamageComponent>()?.amount shouldBe 1
            }
        }

        test("a combat-only shield leaves noncombat damage to the protected player alone") {
            val game = board()
            game.install(GameObjectFilter.Creature.unblocked(), DamageType.Combat)
            game.castSpellTargetingPlayer(2, "Lightning Bolt", 1).error shouldBe null
            game.resolveStack()

            game.getLifeTotal(1) shouldBe 17
            game.state.getEntity(game.findPermanent("Grizzly Bears")!!)?.get<DamageComponent>()?.amount shouldBe null
        }

        test("a noncombat-only shield redirects a spell's damage") {
            val game = board()
            game.install(sourceFilter = null, damageType = DamageType.NonCombat)
            game.castSpellTargetingPlayer(2, "Lightning Bolt", 1).error shouldBe null
            game.resolveStack()
            withClue("Bolt's 3 went to the Bears") {
                game.getLifeTotal(1) shouldBe 20
                game.isInGraveyard(1, "Grizzly Bears") shouldBe true
            }
        }

        test("without a damage type, a source filter alone keys the shield: a non-matching source's damage is untouched") {
            val game = board()
            game.install(GameObjectFilter.Creature.unblocked(), DamageType.Any)
            game.castSpellTargetingPlayer(2, "Lightning Bolt", 1).error shouldBe null
            game.resolveStack()
            withClue("Lightning Bolt is not an unblocked creature") { game.getLifeTotal(1) shouldBe 17 }
        }
    }
}
