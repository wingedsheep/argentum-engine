package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Moldgraf Monstrosity (ISD #194) — "When this creature dies, exile it, then return two creature
 * cards at random from your graveyard to the battlefield." The exile happens first, so Moldgraf
 * is never one of the two creature cards it returns.
 */
class MoldgrafMonstrosityScenarioTest : ScenarioTestBase() {
    private fun killMoldgraf(graveyard: List<String>) = scenario()
        .withPlayers("P1", "P2")
        .withCardOnBattlefield(1, "Moldgraf Monstrosity")
        .withCardInHand(1, "Sip of Hemlock")
        .withLandsOnBattlefield(1, "Swamp", 6)
        .apply { graveyard.forEach { withCardInGraveyard(1, it) } }
        .withActivePlayer(1)
        .withPriorityPlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()
        .also { game ->
            game.castSpell(1, "Sip of Hemlock", game.findPermanent("Moldgraf Monstrosity")!!).error shouldBe null
            game.resolveStack()
            if (game.state.stack.isNotEmpty()) game.resolveStack()
        }

    init {
        test("dies: Moldgraf is exiled and both creature cards return; noncreatures stay") {
            val game = killMoldgraf(listOf("Hill Giant", "Grizzly Bears", "Lightning Bolt"))

            withClue("Moldgraf is exiled before the return, so it doesn't come back") {
                game.isInExile(1, "Moldgraf Monstrosity") shouldBe true
                game.findPermanent("Moldgraf Monstrosity") shouldBe null
            }
            withClue("both creature cards return to the battlefield") {
                game.findPermanent("Hill Giant") shouldNotBe null
                game.findPermanent("Grizzly Bears") shouldNotBe null
            }
            game.isInGraveyard(1, "Lightning Bolt") shouldBe true
        }

        test("with three creature cards, exactly two return at random") {
            val creatures = listOf("Hill Giant", "Grizzly Bears", "Savannah Lions")
            val game = killMoldgraf(creatures)

            game.isInExile(1, "Moldgraf Monstrosity") shouldBe true
            withClue("two of the three creature cards return, one stays in the graveyard") {
                creatures.count { game.findPermanent(it) != null } shouldBe 2
                creatures.count { game.isInGraveyard(1, it) } shouldBe 1
            }
        }
    }
}
