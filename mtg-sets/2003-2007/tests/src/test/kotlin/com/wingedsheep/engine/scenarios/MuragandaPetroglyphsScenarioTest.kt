package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/** Muraganda Petroglyphs — Creatures with no abilities get +2/+2. */
class MuragandaPetroglyphsScenarioTest : ScenarioTestBase() {
    init {
        fun board(vararg mine: String) = scenario()
            .withPlayers("First", "Second")
            .withCardOnBattlefield(1, "Muraganda Petroglyphs")
            .apply { mine.forEach { withCardOnBattlefield(1, it) } }
            .withActivePlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)

        fun TestGame.stats(name: String) = findPermanent(name)!!.let {
            state.projectedState.getPower(it) to state.projectedState.getToughness(it)
        }

        test("pumps every creature with no abilities, whoever controls it, and no other") {
            val game = board("Grizzly Bears", "Storm Crow", "Embereth Shieldbreaker")
                .withCardOnBattlefield(2, "Hill Giant")
                .build()
            game.stats("Grizzly Bears") shouldBe (4 to 4)
            game.stats("Hill Giant") shouldBe (5 to 5)
            game.stats("Storm Crow") shouldBe (1 to 2)
            // An adventurer's Adventure isn't an ability of the creature.
            game.stats("Embereth Shieldbreaker") shouldBe (4 to 3)
        }

        test("a basic land that becomes a creature still has its mana ability") {
            val game = board("Living Plane", "Forest", "Dryad Arbor").build()
            game.stats("Forest") shouldBe (1 to 1)
            game.stats("Dryad Arbor") shouldBe (1 to 1)
        }

        test("Turn to Frog leaves a creature with no abilities, so the Frog is 3/3") {
            val game = board("Storm Crow")
                .withCardInHand(1, "Turn to Frog")
                .withLandsOnBattlefield(1, "Island", 2)
                .build()
            game.castSpell(1, "Turn to Frog", game.findPermanent("Storm Crow")!!)
            game.resolveStack()
            game.stats("Storm Crow") shouldBe (3 to 3)
        }

        test("a Sliver lord's granted flying turns the bonus off for the creature that has it") {
            val game = board("Metallic Sliver").build()
            game.stats("Metallic Sliver") shouldBe (3 to 3)
            val withLord = board("Metallic Sliver", "Galerider Sliver").build()
            withLord.stats("Metallic Sliver") shouldBe (1 to 1)
        }

        test("detaining a creature gives it no ability, so it keeps the bonus") {
            val game = board()
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardInHand(1, "Azorius Arrester")
                .withLandsOnBattlefield(1, "Plains", 2)
                .build()
            game.castSpell(1, "Azorius Arrester")
            game.resolveStack()
            game.selectTargets(listOf(game.findPermanent("Hill Giant")!!))
            game.resolveStack()
            game.stats("Hill Giant") shouldBe (5 to 5)
            game.getClientState(1).cards.getValue(game.findPermanent("Hill Giant")!!)
                .activeEffects.filter { it.icon == "granted-ability" }.map { it.name } shouldBe listOf("Ongoing Effect")
        }
    }
}
