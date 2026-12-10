package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Cemetery Puca — "Whenever a creature dies, you may pay {1}. If you do, this creature becomes a
 * copy of that creature, except it has this ability."
 *
 * Pins the last-known read of a creature that has already died (and its copy effects, per the
 * 2008-05-01 ruling: a dead Clone copying Centaur Courser makes the Puca a Centaur Courser, not a
 * 0/0 Clone), the retained ability copying again on the next death, and declining the payment.
 */
class CemeteryPucaScenarioTest : ScenarioTestBase() {

    init {
        context("Cemetery Puca") {

            fun TestGame.nameOf(id: EntityId) = state.getEntity(id)!!.get<CardComponent>()!!.name

            fun TestGame.boltAndPay(target: EntityId, pay: Boolean) {
                castSpell(1, "Lightning Bolt", target).error shouldBe null
                resolveStack()
                withClue("Cemetery Puca's trigger offers the may-pay {1}") {
                    hasPendingDecision() shouldBe true
                }
                answerYesNo(pay)
                if (pay) submitManaSourcesAutoPay()
                resolveStack()
            }

            test("paying {1} copies the dead creature, and the retained ability copies again") {
                val game = scenario()
                    .withPlayers("Player", "Opponent")
                    .withCardOnBattlefield(1, "Cemetery Puca")
                    .withCardOnBattlefield(2, "Savannah Lions")
                    .withCardOnBattlefield(2, "Centaur Courser")
                    .withCardsInHand(1, "Lightning Bolt", 2)
                    .withLandsOnBattlefield(1, "Mountain", 4)
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val puca = game.findPermanent("Cemetery Puca")!!
                game.boltAndPay(game.findPermanent("Savannah Lions")!!, pay = true)

                withClue("Cemetery Puca became a copy of the Savannah Lions that died") {
                    game.nameOf(puca) shouldBe "Savannah Lions"
                    game.state.projectedState.getPower(puca) shouldBe 1
                    game.state.projectedState.getToughness(puca) shouldBe 1
                }

                game.boltAndPay(game.findPermanent("Centaur Courser")!!, pay = true)

                withClue("the retained ability overwrote the copy with Centaur Courser") {
                    game.nameOf(puca) shouldBe "Centaur Courser"
                    game.state.projectedState.getPower(puca) shouldBe 3
                    game.state.projectedState.getToughness(puca) shouldBe 3
                }
            }

            test("declining the payment leaves Cemetery Puca as it is") {
                val game = scenario()
                    .withPlayers("Player", "Opponent")
                    .withCardOnBattlefield(1, "Cemetery Puca")
                    .withCardOnBattlefield(2, "Savannah Lions")
                    .withCardInHand(1, "Lightning Bolt")
                    .withLandsOnBattlefield(1, "Mountain", 2)
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val puca = game.findPermanent("Cemetery Puca")!!
                game.boltAndPay(game.findPermanent("Savannah Lions")!!, pay = false)

                game.nameOf(puca) shouldBe "Cemetery Puca"
                game.state.projectedState.getPower(puca) shouldBe 1
                game.state.projectedState.getToughness(puca) shouldBe 2
            }

            test("a dead Clone is copied as the creature it was copying") {
                val game = scenario()
                    .withPlayers("Player", "Opponent")
                    .withCardOnBattlefield(1, "Cemetery Puca")
                    .withCardOnBattlefield(2, "Centaur Courser")
                    .withCardInHand(1, "Clone")
                    .withCardInHand(1, "Lightning Bolt")
                    .withLandsOnBattlefield(1, "Island", 4)
                    .withLandsOnBattlefield(1, "Mountain", 5)
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val puca = game.findPermanent("Cemetery Puca")!!
                val courser = game.findPermanent("Centaur Courser")!!
                game.castSpell(1, "Clone").error shouldBe null
                game.resolveStack()
                game.selectCards(listOf(courser)).error shouldBe null
                val clone = game.findPermanents("Centaur Courser").single { it != courser }

                game.boltAndPay(clone, pay = true)

                withClue("Cemetery Puca copied the Clone's copy effect: a 3/3 Centaur Courser, not a 0/0 Clone") {
                    game.state.getBattlefield().contains(puca) shouldBe true
                    game.nameOf(puca) shouldBe "Centaur Courser"
                    game.state.projectedState.getPower(puca) shouldBe 3
                    game.state.projectedState.getToughness(puca) shouldBe 3
                }
            }
        }
    }
}
