package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.EntityId
import io.kotest.matchers.shouldBe

/**
 * Tuktuk Scrapper (WWK #94) — {3}{R} 2/2 Creature — Goblin Artificer Ally.
 *
 *   Whenever this creature or another Ally you control enters, you may destroy target artifact. If
 *   that artifact is put into a graveyard this way, this creature deals damage to that artifact's
 *   controller equal to the number of Allies you control.
 *
 * Pins that the damage counts the Scrapper controller's Allies (not the artifact controller's —
 * the opponent here controls more), that an indestructible artifact causes no damage (2013-07-01
 * ruling), and that declining the "may" destroys nothing.
 */
class TuktukScrapperScenarioTest : ScenarioTestBase() {

    init {
        cardRegistry.register(card("Test Ally") {
            manaCost = "{1}"
            typeLine = "Creature — Human Ally"
            power = 1
            toughness = 1
        })

        fun TestGame.castAndResolve(target: EntityId, accept: Boolean) {
            castSpell(1, "Tuktuk Scrapper").error shouldBe null
            var safety = 0
            while ((state.stack.isNotEmpty() || state.pendingDecision != null) && safety++ < 30) {
                when (state.pendingDecision) {
                    is ChooseTargetsDecision -> selectTargets(listOf(target)).error shouldBe null
                    is YesNoDecision -> answerYesNo(accept).error shouldBe null
                    null -> passPriority()
                    else -> error("unexpected decision ${state.pendingDecision!!::class.simpleName}")
                }
            }
        }

        fun board(artifact: String) = scenario()
            .withPlayers("Player", "Opponent")
            .withCardInHand(1, "Tuktuk Scrapper")
            .withLandsOnBattlefield(1, "Mountain", 4)
            .withCardOnBattlefield(1, "Test Ally")
            .withCardOnBattlefield(2, "Test Ally")
            .withCardOnBattlefield(2, "Test Ally")
            .withCardOnBattlefield(2, "Test Ally")
            .withCardOnBattlefield(2, artifact)
            .withCardInLibrary(1, "Mountain")
            .withCardInLibrary(2, "Island")
            .withActivePlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            .build()

        test("destroying the artifact deals damage equal to the Allies you control to its controller") {
            val game = board("Ornithopter")
            game.castAndResolve(game.findPermanent("Ornithopter")!!, accept = true)

            game.isInGraveyard(2, "Ornithopter") shouldBe true
            // Tuktuk Scrapper + one Test Ally = 2; the opponent's three Allies don't count.
            game.getLifeTotal(2) shouldBe 18
            game.getLifeTotal(1) shouldBe 20
        }

        test("an indestructible artifact isn't put into a graveyard, so no damage is dealt") {
            val game = board("Darksteel Ingot")
            val ingot = game.findPermanent("Darksteel Ingot")!!
            game.castAndResolve(ingot, accept = true)

            game.findPermanent("Darksteel Ingot") shouldBe ingot
            game.getLifeTotal(2) shouldBe 20
        }

        test("declining the may leaves the artifact and deals no damage") {
            val game = board("Ornithopter")
            val ornithopter = game.findPermanent("Ornithopter")!!
            game.castAndResolve(ornithopter, accept = false)

            game.findPermanent("Ornithopter") shouldBe ornithopter
            game.getLifeTotal(2) shouldBe 20
        }
    }
}
