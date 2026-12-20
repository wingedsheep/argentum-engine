package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Word of Seizing — split second; untap target permanent and gain control of it until end of turn.
 * It gains haste until end of turn.
 */
class WordOfSeizingScenarioTest : ScenarioTestBase() {

    private fun build(permanent: String) = scenario()
        .withPlayers("Caster", "Opponent")
        .withCardInHand(1, "Word of Seizing")
        .withLandsOnBattlefield(1, "Mountain", 5)
        .withCardOnBattlefield(2, permanent, tapped = true)
        .withCardInHand(2, "Naturalize")
        .withLandsOnBattlefield(2, "Forest", 2)
        .withCardInLibrary(1, "Mountain")
        .withCardInLibrary(2, "Forest")
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    init {
        test("a stolen tapped creature untaps, attacks this turn, then goes back") {
            val game = build("Hill Giant")
            val giant = game.findPermanent("Hill Giant")!!
            val lifeBefore = game.getLifeTotal(2)
            game.castSpell(1, "Word of Seizing", giant).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getController(giant) shouldBe game.player1Id
            game.state.getEntity(giant)!!.has<TappedComponent>() shouldBe false

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Hill Giant" to 2)).error shouldBe null
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.getLifeTotal(2) shouldBe lifeBefore - 3
            game.state.projectedState.getController(giant) shouldBe game.player2Id
        }

        test("steals a noncreature permanent, and split second stops a response") {
            val game = build("Icy Manipulator")
            val icy = game.findPermanent("Icy Manipulator")!!
            game.castSpell(1, "Word of Seizing", icy).error shouldBe null
            game.passPriority()
            game.castSpell(2, "Naturalize", icy).error shouldNotBe null
            game.resolveStack()
            game.state.projectedState.getController(icy) shouldBe game.player1Id
            game.state.getEntity(icy)!!.has<TappedComponent>() shouldBe false
        }
    }
}
