package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe

/**
 * Stormfront Riders (PLC) — the enters trigger returns two creatures you control (chosen on
 * resolution, the Riders included), and the last ability makes a Soldier for each creature returned
 * to *your* hand: one you own, whoever controlled it, tokens and the Riders themselves included.
 */
class StormfrontRidersScenarioTest : ScenarioTestBase() {

    private val soldier = "Soldier Token"

    private fun castingRiders() = scenario()
        .withPlayers("Player1", "Player2")
        .withCardInHand(1, "Stormfront Riders")
        .withLandsOnBattlefield(1, "Plains", 5)
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)

    /** Riders already in play, with [bounceSpell] in hand and the Islands to cast it. */
    private fun ridersInPlay(bounceSpell: String) = scenario()
        .withPlayers("Player1", "Player2")
        .withCardOnBattlefield(1, "Stormfront Riders")
        .withCardInHand(1, bounceSpell)
        .withLandsOnBattlefield(1, "Island", 5)
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)

    init {
        context("enters trigger") {
            test("returning two other creatures makes two Soldiers") {
                val game = castingRiders()
                    .withCardOnBattlefield(1, "Grizzly Bears")
                    .withCardOnBattlefield(1, "Hill Giant")
                    .withCardOnBattlefield(2, "Elvish Warrior")
                    .build()

                game.castSpell(1, "Stormfront Riders").error shouldBe null
                game.resolveStack()

                val decision = game.getPendingDecision() as SelectCardsDecision
                val others = listOf("Grizzly Bears", "Hill Giant").map { game.findPermanent(it)!! }
                decision.options shouldContainExactlyInAnyOrder
                    others + game.findPermanent("Stormfront Riders")!!
                decision.minSelections shouldBe 2
                decision.maxSelections shouldBe 2
                game.selectCards(others).error shouldBe null
                game.resolveStack()

                game.isInHand(1, "Grizzly Bears") shouldBe true
                game.isInHand(1, "Hill Giant") shouldBe true
                game.isOnBattlefield("Stormfront Riders") shouldBe true
                game.findPermanents(soldier).size shouldBe 2
            }

            test("the Riders returned together with another creature see both returns") {
                val game = castingRiders()
                    .withCardOnBattlefield(1, "Grizzly Bears")
                    .withCardOnBattlefield(1, "Hill Giant")
                    .build()

                game.castSpell(1, "Stormfront Riders").error shouldBe null
                game.resolveStack()
                game.selectCards(
                    listOf("Stormfront Riders", "Grizzly Bears").map { game.findPermanent(it)!! }
                ).error shouldBe null
                game.resolveStack()

                game.isInHand(1, "Stormfront Riders") shouldBe true
                game.isInHand(1, "Grizzly Bears") shouldBe true
                game.isOnBattlefield("Hill Giant") shouldBe true
                game.findPermanents(soldier).size shouldBe 2
            }

            test("alone, the Riders return themselves and make one Soldier") {
                val game = castingRiders().build()

                game.castSpell(1, "Stormfront Riders").error shouldBe null
                game.resolveStack()

                game.hasPendingDecision() shouldBe false
                game.isInHand(1, "Stormfront Riders") shouldBe true
                game.findPermanents(soldier).size shouldBe 1
            }
        }

        context("returned to your hand") {
            test("a creature you own but an opponent controls counts") {
                val game = ridersInPlay("Unsummon")
                    .withCardOnBattlefield(1, "Grizzly Bears")
                    .withCardAttachedTo(2, "Control Magic", "Grizzly Bears")
                    .build()
                val bears = game.findPermanent("Grizzly Bears")!!
                game.state.projectedState.getController(bears) shouldBe game.player2Id

                game.castSpell(1, "Unsummon", bears).error shouldBe null
                game.resolveStack()

                game.isInHand(1, "Grizzly Bears") shouldBe true
                val soldiers = game.findPermanents(soldier)
                soldiers.size shouldBe 1
                game.state.projectedState.getController(soldiers.single()) shouldBe game.player1Id
            }

            test("a creature you control but an opponent owns doesn't count") {
                val game = ridersInPlay("Unsummon")
                    .withCardOnBattlefield(2, "Grizzly Bears")
                    .withCardAttachedTo(1, "Control Magic", "Grizzly Bears")
                    .build()
                val bears = game.findPermanent("Grizzly Bears")!!
                game.state.projectedState.getController(bears) shouldBe game.player1Id

                game.castSpell(1, "Unsummon", bears).error shouldBe null
                game.resolveStack()

                game.isInHand(2, "Grizzly Bears") shouldBe true
                game.findPermanents(soldier).size shouldBe 0
            }

            test("a token you own counts, though it then ceases to exist") {
                val game = ridersInPlay("Unsummon")
                    .withCardOnBattlefield(1, "Grizzly Bears", isToken = true)
                    .build()

                game.castSpell(1, "Unsummon", game.findPermanent("Grizzly Bears")!!).error shouldBe null
                game.resolveStack()

                game.isOnBattlefield("Grizzly Bears") shouldBe false
                game.isInHand(1, "Grizzly Bears") shouldBe false
                game.findPermanents(soldier).size shouldBe 1
            }

            test("a noncreature permanent doesn't count") {
                val game = ridersInPlay("Boomerang")
                    .withCardOnBattlefield(1, "Plains")
                    .build()

                game.castSpell(1, "Boomerang", game.findPermanent("Plains")!!).error shouldBe null
                game.resolveStack()

                game.isInHand(1, "Plains") shouldBe true
                game.findPermanents(soldier).size shouldBe 0
            }

            test("a mass return counts the Riders and your creatures, not the opponent's") {
                val game = ridersInPlay("Evacuation")
                    .withCardOnBattlefield(1, "Grizzly Bears")
                    .withCardOnBattlefield(2, "Hill Giant")
                    .build()

                game.castSpell(1, "Evacuation").error shouldBe null
                game.resolveStack()

                game.isInHand(1, "Stormfront Riders") shouldBe true
                game.isInHand(1, "Grizzly Bears") shouldBe true
                game.isInHand(2, "Hill Giant") shouldBe true
                game.findPermanents(soldier).size shouldBe 2
            }
        }
    }
}
