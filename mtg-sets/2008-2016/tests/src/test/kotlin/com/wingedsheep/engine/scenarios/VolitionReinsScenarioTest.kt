package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Volition Reins (SOM #53) — "Enchant permanent / When this Aura enters, if enchanted permanent
 * is tapped, untap it. / You control enchanted permanent."
 *
 * The intervening-if reads the permanent the Aura has just been attached to: a tapped host is
 * untapped, an untapped host never triggers it (2011-01-01 ruling).
 */
class VolitionReinsScenarioTest : ScenarioTestBase() {

    private fun board(tapped: Boolean) = scenario()
        .withPlayers("Alice", "Bob")
        .withCardInHand(1, "Volition Reins")
        .withLandsOnBattlefield(1, "Island", 6)
        .withCardOnBattlefield(2, "Hill Giant", tapped = tapped)
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)

    init {
        context("Volition Reins") {

            test("stealing a tapped permanent untaps it") {
                val game = board(tapped = true).build()
                val giant = game.findPermanent("Hill Giant")!!

                game.castSpell(1, "Volition Reins", giant).error shouldBe null
                game.resolveStack()

                withClue("Alice controls the enchanted permanent") {
                    game.state.projectedState.getController(giant) shouldBe game.player1Id
                }
                withClue("the enters trigger untapped it") {
                    game.state.getEntity(giant)!!.has<TappedComponent>() shouldBe false
                }
            }

            test("an untapped host doesn't trigger the untap, and control still changes") {
                val game = board(tapped = false).build()
                val giant = game.findPermanent("Hill Giant")!!

                game.castSpell(1, "Volition Reins", giant).error shouldBe null
                game.resolveStack()

                game.state.stack.isEmpty() shouldBe true
                game.state.projectedState.getController(giant) shouldBe game.player1Id
                game.state.getEntity(giant)!!.has<TappedComponent>() shouldBe false
            }
        }
    }
}
