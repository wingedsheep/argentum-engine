package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.ody.cards.Puppeteer
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Scenario tests for Puppeteer (Odyssey #97).
 *
 * Oracle: "{U}, {T}: You may tap or untap target creature."
 */
class PuppeteerScenarioTest : ScenarioTestBase() {

    private val abilityId = Puppeteer.activatedAbilities.first().id

    init {
        context("Puppeteer — {U}, {T}: you may tap or untap target creature") {

            fun setup(): TestGame = scenario()
                .withPlayers("Player1", "Player2")
                .withCardOnBattlefield(1, "Puppeteer")
                .withLandsOnBattlefield(1, "Island", 1)
                .withCardOnBattlefield(1, "Hill Giant", tapped = true)
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            test("taps an opponent's untapped creature") {
                val game = setup()
                val bears = game.findPermanent("Grizzly Bears")!!

                game.activate(bears).error shouldBe null
                game.autoPayIfAsked()
                withClue("Puppeteer tapped as part of the cost") {
                    game.isTapped(game.findPermanent("Puppeteer")!!) shouldBe true
                }
                game.resolveStack()
                game.chooseMode(0)

                game.isTapped(bears) shouldBe true
            }

            test("untaps one of its controller's tapped creatures") {
                val game = setup()
                val giant = game.findPermanent("Hill Giant")!!

                game.activate(giant).error shouldBe null
                game.autoPayIfAsked()
                game.resolveStack()
                game.chooseMode(1)

                game.isTapped(giant) shouldBe false
            }

            test("declining the may leaves the target as it was") {
                val game = setup()
                val bears = game.findPermanent("Grizzly Bears")!!

                game.activate(bears).error shouldBe null
                game.autoPayIfAsked()
                game.resolveStack()
                game.getPendingDecision().shouldBeInstanceOf<YesNoDecision>()
                game.answerYesNo(false)

                game.isTapped(bears) shouldBe false
                game.getPendingDecision() shouldBe null
            }
        }
    }

    private fun TestGame.isTapped(id: EntityId): Boolean = state.getEntity(id)!!.has<TappedComponent>()

    private fun TestGame.chooseMode(index: Int) {
        getPendingDecision().shouldBeInstanceOf<YesNoDecision>()
        answerYesNo(true)
        val choice = getPendingDecision() as ChooseOptionDecision
        submitDecision(OptionChosenResponse(choice.id, index)).error shouldBe null
    }

    private fun TestGame.activate(target: EntityId) = execute(
        ActivateAbility(
            playerId = player1Id,
            sourceId = findPermanent("Puppeteer")!!,
            abilityId = abilityId,
            targets = listOf(ChosenTarget.Permanent(target))
        )
    )

    private fun TestGame.autoPayIfAsked() {
        while (getPendingDecision() is SelectManaSourcesDecision) {
            submitManaSourcesAutoPay()
        }
    }
}
