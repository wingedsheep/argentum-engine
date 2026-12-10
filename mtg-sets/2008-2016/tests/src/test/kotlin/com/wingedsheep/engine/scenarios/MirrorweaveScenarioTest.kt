package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Mirrorweave — "Each other creature becomes a copy of target nonlegendary creature until end of
 * turn."
 *
 * Pins that every other creature (both players') becomes a copy while the target keeps its own
 * identity, that a noncopy pump already on an affected creature keeps applying (Giant Growth ruling:
 * a 5/5 Grizzly Bears), that the copies revert as the turn ends, and the nonlegendary target filter.
 */
class MirrorweaveScenarioTest : ScenarioTestBase() {

    init {
        context("Mirrorweave") {

            fun TestGame.nameOf(id: EntityId) = state.getEntity(id)!!.get<CardComponent>()!!.name

            test("each other creature becomes a copy until end of turn, keeping noncopy effects") {
                val game = scenario()
                    .withPlayers("Player", "Opponent")
                    .withCardOnBattlefield(1, "Grizzly Bears")
                    .withCardOnBattlefield(1, "Hill Giant")
                    .withCardOnBattlefield(2, "Centaur Courser")
                    .withCardInHand(1, "Giant Growth")
                    .withCardInHand(1, "Mirrorweave")
                    .withLandsOnBattlefield(1, "Forest", 1)
                    .withLandsOnBattlefield(1, "Plains", 4)
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val bears = game.findPermanent("Grizzly Bears")!!
                val giant = game.findPermanent("Hill Giant")!!
                val courser = game.findPermanent("Centaur Courser")!!

                game.castSpell(1, "Giant Growth", giant).error shouldBe null
                game.resolveStack()
                game.castSpell(1, "Mirrorweave", bears).error shouldBe null
                game.resolveStack()

                withClue("the target keeps its own identity") {
                    game.nameOf(bears) shouldBe "Grizzly Bears"
                }
                withClue("the opponent's creature becomes a copy too") {
                    game.nameOf(courser) shouldBe "Grizzly Bears"
                    game.state.projectedState.getPower(courser) shouldBe 2
                    game.state.projectedState.getToughness(courser) shouldBe 2
                }
                withClue("Giant Growth keeps applying over the copy: a 5/5 Grizzly Bears") {
                    game.nameOf(giant) shouldBe "Grizzly Bears"
                    game.state.projectedState.getPower(giant) shouldBe 5
                    game.state.projectedState.getToughness(giant) shouldBe 5
                }

                game.passUntilPhase(Phase.ENDING, Step.END)
                game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)

                withClue("as the turn ends the copies revert") {
                    game.nameOf(giant) shouldBe "Hill Giant"
                    game.state.projectedState.getPower(giant) shouldBe 3
                    game.nameOf(courser) shouldBe "Centaur Courser"
                    game.state.projectedState.getPower(courser) shouldBe 3
                }
            }

            test("a legendary creature can't be targeted") {
                val game = scenario()
                    .withPlayers("Player", "Opponent")
                    .withCardOnBattlefield(1, "Isamaru, Hound of Konda")
                    .withCardOnBattlefield(2, "Grizzly Bears")
                    .withCardInHand(1, "Mirrorweave")
                    .withLandsOnBattlefield(1, "Plains", 4)
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val isamaru = game.findPermanent("Isamaru, Hound of Konda")!!
                game.castSpell(1, "Mirrorweave", isamaru).error shouldNotBe null
                game.nameOf(game.findPermanent("Grizzly Bears")!!) shouldBe "Grizzly Bears"
            }
        }
    }
}
