package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.som.cards.GoldenUrn
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Golden Urn (SOM #158, {1}, Artifact).
 *
 *   At the beginning of your upkeep, you may put a charge counter on this artifact.
 *   {T}, Sacrifice this artifact: You gain life equal to the number of charge counters on this artifact.
 */
class GoldenUrnScenarioTest : ScenarioTestBase() {
    init {
        test("may put a charge counter on it at the beginning of your upkeep") {
            var builder = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Golden Urn")
                .withActivePlayer(1)
                .inPhase(Phase.BEGINNING, Step.UNTAP)
            repeat(3) { builder = builder.withCardInLibrary(1, "Island") }
            repeat(3) { builder = builder.withCardInLibrary(2, "Island") }
            val game = builder.build()
            val urn = game.findPermanent("Golden Urn")!!

            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            withClue("the upkeep trigger asks") { (game.getPendingDecision() is YesNoDecision) shouldBe true }
            game.answerYesNo(true)
            game.resolveStack()

            game.state.getEntity(urn)!!.get<CountersComponent>()?.getCount(CounterType.CHARGE) shouldBe 1
        }

        test("sacrificing it gains life equal to the charge counters it had") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Golden Urn")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val urn = game.findPermanent("Golden Urn")!!
            game.state = game.state.updateEntity(urn) { container ->
                container.with(CountersComponent().withAdded(CounterType.CHARGE, 3))
            }

            game.execute(ActivateAbility(game.player1Id, urn, GoldenUrn.activatedAbilities.single().id))
                .error shouldBe null
            game.isInGraveyard(1, "Golden Urn") shouldBe true
            game.resolveStack()

            withClue("the count is read as the Urn last existed on the battlefield") {
                game.getLifeTotal(1) shouldBe 23
            }
        }
    }
}
