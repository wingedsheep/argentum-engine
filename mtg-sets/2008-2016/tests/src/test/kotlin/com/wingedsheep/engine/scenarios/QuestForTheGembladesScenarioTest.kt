package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.CombatResolutionDecision
import com.wingedsheep.engine.core.DeclareBlockers
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe

/**
 * Quest for the Gemblades (ZEN #177).
 *
 * Proves the "a creature you control deals combat damage to a creature" observer fires once per
 * damage event — not for damage an opponent's creature deals, and once for each of your creatures
 * that damages the same creature (2009-10-01 ruling) — and the sacrifice payoff.
 */
class QuestForTheGembladesScenarioTest : ScenarioTestBase() {

    private fun questCounters(game: TestGame, id: EntityId): Int =
        game.state.getEntity(id)?.get<CountersComponent>()?.getCount(CounterType.QUEST) ?: 0

    /** Resolve every pending quest trigger, accepting each "may". Returns how many were offered. */
    private fun acceptAllTriggers(game: TestGame): Int {
        var offered = 0
        var guard = 0
        while ((game.state.stack.isNotEmpty() || game.state.pendingDecision != null) && guard++ < 20) {
            if (game.state.pendingDecision is CombatResolutionDecision) {
                game.submitDefaultCombatDamage().error.shouldBeNull()
            } else if (game.state.pendingDecision is YesNoDecision) {
                offered++
                game.answerYesNo(true).error.shouldBeNull()
            } else {
                game.resolveStack()
            }
        }
        return offered
    }

    init {
        test("your creature damaging a blocker adds one counter; the blocker's damage back adds none") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Quest for the Gemblades")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Giant Spider")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val quest = game.findPermanent("Quest for the Gemblades").shouldNotBeNull()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Grizzly Bears" to 2)).error.shouldBeNull()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Giant Spider" to listOf("Grizzly Bears"))).error.shouldBeNull()
            game.passUntilPhase(Phase.COMBAT, Step.COMBAT_DAMAGE)

            acceptAllTriggers(game) shouldBe 1
            questCounters(game, quest) shouldBe 1
        }

        test("two of your creatures damaging one attacker trigger it twice") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Quest for the Gemblades")
                .withCardOnBattlefield(1, "Giant Spider")
                .withCardOnBattlefield(1, "Giant Spider")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withActivePlayer(2)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val quest = game.findPermanent("Quest for the Gemblades").shouldNotBeNull()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Grizzly Bears" to 1)).error.shouldBeNull()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            val spiders = game.findPermanents("Giant Spider")
            val bears = game.findPermanent("Grizzly Bears").shouldNotBeNull()
            game.execute(
                DeclareBlockers(
                    game.player1Id,
                    spiders.associateWith { listOf(bears) },
                )
            ).error.shouldBeNull()
            game.passUntilPhase(Phase.COMBAT, Step.COMBAT_DAMAGE)

            acceptAllTriggers(game) shouldBe 2
            questCounters(game, quest) shouldBe 2
        }

        test("removing a quest counter and sacrificing it puts four +1/+1 counters on target creature") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Quest for the Gemblades")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val quest = game.findPermanent("Quest for the Gemblades").shouldNotBeNull()
            val bears = game.findPermanent("Grizzly Bears").shouldNotBeNull()
            val abilityId = cardRegistry.getCard("Quest for the Gemblades")!!.script.activatedAbilities.single().id

            withClue("no quest counter yet: the cost can't be paid") {
                game.execute(
                    ActivateAbility(game.player1Id, quest, abilityId, listOf(ChosenTarget.Permanent(bears)))
                ).error.shouldNotBeNull()
            }

            game.state = game.state.updateEntity(quest) {
                it.with(CountersComponent(mapOf(CounterType.QUEST to 1)))
            }
            game.execute(
                ActivateAbility(game.player1Id, quest, abilityId, listOf(ChosenTarget.Permanent(bears)))
            ).error.shouldBeNull()
            game.resolveStack()

            game.findPermanent("Quest for the Gemblades").shouldBeNull()
            game.isInGraveyard(1, "Quest for the Gemblades") shouldBe true
            game.state.projectedState.getPower(bears) shouldBe 6
            game.state.projectedState.getToughness(bears) shouldBe 6
        }
    }
}
