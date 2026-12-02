package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/** Scenario tests for Ruthless Invasion (NPH #93) — {3}{R/P} Sorcery. */
class RuthlessInvasionScenarioTest : ScenarioTestBase() {

    private fun board(mountains: Int = 4): TestGame = scenario()
        .withPlayers("Player1", "Player2")
        .withCardInHand(1, "Ruthless Invasion")
        .withLandsOnBattlefield(1, "Mountain", mountains)
        .withCardOnBattlefield(1, "Hill Giant")
        .withCardOnBattlefield(2, "Grizzly Bears")
        .withCardOnBattlefield(2, "Memnite")
        .withCardInHand(2, "Ambush Viper")
        .withCardInHand(2, "Argent Mutation")
        .withLandsOnBattlefield(2, "Forest", 2)
        .withLandsOnBattlefield(2, "Island", 3)
        .withCardInLibrary(1, "Mountain")
        .withCardInLibrary(2, "Mountain")
        .withCardInLibrary(2, "Mountain")
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    private fun TestGame.invade() {
        castSpell(1, "Ruthless Invasion").error shouldBe null
        resolveStack()
    }

    private fun TestGame.attackWithGiant() {
        passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
        declareAttackers(mapOf("Hill Giant" to 2)).error shouldBe null
        passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
    }

    init {
        context("Ruthless Invasion") {
            test("a nonartifact creature can't block; an artifact creature can") {
                val game = board()
                game.invade()
                game.getLifeTotal(1) shouldBe 20
                game.attackWithGiant()

                game.declareBlockers(mapOf("Grizzly Bears" to listOf("Hill Giant"))).error shouldNotBe null
                game.declareBlockers(mapOf("Memnite" to listOf("Hill Giant"))).error shouldBe null
            }

            test("three mana and 2 life pay for it") {
                val game = board(mountains = 3)
                game.invade()

                game.getLifeTotal(1) shouldBe 18
                game.state.projectedState.cantBlock(game.findPermanent("Grizzly Bears")!!) shouldBe true
            }

            test("a nonartifact creature that enters after it resolves can't block either") {
                val game = board()
                game.invade()
                game.passPriority().error shouldBe null
                game.castSpell(2, "Ambush Viper").error shouldBe null
                game.resolveStack()
                game.isOnBattlefield("Ambush Viper") shouldBe true
                game.attackWithGiant()

                game.declareBlockers(mapOf("Ambush Viper" to listOf("Hill Giant"))).error shouldNotBe null
            }

            test("a creature that becomes an artifact after it resolves can block") {
                val game = board()
                val bears = game.findPermanent("Grizzly Bears")!!
                game.invade()
                game.state.projectedState.cantBlock(bears) shouldBe true
                game.passPriority().error shouldBe null
                game.castSpell(2, "Argent Mutation", bears).error shouldBe null
                game.resolveStack()
                game.state.projectedState.cantBlock(bears) shouldBe false
                game.attackWithGiant()

                game.declareBlockers(mapOf("Grizzly Bears" to listOf("Hill Giant"))).error shouldBe null
            }

            test("it covers your own creatures and ends with the turn") {
                val game = board()
                val giant = game.findPermanent("Hill Giant")!!
                game.invade()
                game.state.projectedState.cantBlock(giant) shouldBe true

                game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
                game.state.projectedState.cantBlock(giant) shouldBe false
            }
        }
    }
}
