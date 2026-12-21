package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.AlternativeCostType
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.assertions.withClue
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Conflagrate (TSP #151, {X}{X}{R}, Sorcery).
 *
 *   Conflagrate deals X damage divided as you choose among any number of targets.
 *   Flashback—{R}{R}, Discard X cards.
 *
 * From hand X is paid twice over in mana; by flashback no mana goes to X — the discard is what
 * announces it, and the payment must discard exactly X cards.
 */
class ConflagrateScenarioTest : ScenarioTestBase() {

    init {
        context("Conflagrate") {

            test("cast from hand for X = 3, the damage is divided between a creature and a player") {
                val game = scenario()
                    .withPlayers("Player", "Opponent")
                    .withCardInHand(1, "Conflagrate")
                    .withLandsOnBattlefield(1, "Mountain", 7)
                    .withCardOnBattlefield(2, "Grizzly Bears")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val conflagrate = game.findCardsInHand(1, "Conflagrate").single()
                val bears = game.findPermanent("Grizzly Bears")!!
                val opponent = game.player2Id

                val cast = game.execute(
                    CastSpell(
                        game.player1Id, conflagrate,
                        targets = listOf(ChosenTarget.Permanent(bears), ChosenTarget.Player(opponent)),
                        xValue = 3,
                        damageDistribution = mapOf(bears to 2, opponent to 1),
                    )
                )
                withClue("{X}{X}{R} with X = 3 costs seven mana: ${cast.error}") { cast.error shouldBe null }
                game.resolveStack()

                game.isOnBattlefield("Grizzly Bears") shouldBe false
                game.getLifeTotal(2) shouldBe 19
                game.isInGraveyard(1, "Conflagrate") shouldBe true
            }

            test("flashback for {R}{R} and two discarded cards deals X = 2, then exiles itself") {
                val game = scenario()
                    .withPlayers("Player", "Opponent")
                    .withCardInGraveyard(1, "Conflagrate")
                    .withCardsInHand(1, "Grizzly Bears", 2)
                    .withLandsOnBattlefield(1, "Mountain", 2)
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val conflagrate = game.findCardsInGraveyard(1, "Conflagrate").single()
                val discards = game.findCardsInHand(1, "Grizzly Bears")
                val opponent = game.player2Id

                val offer = game.getLegalActions(1)
                    .firstOrNull { (it.action as? CastSpell)?.cardId == conflagrate }
                    .shouldNotBeNull()
                withClue("the flashback offer asks for X, sized by the cards that could be discarded") {
                    offer.hasXCost shouldBe true
                    offer.maxAffordableX shouldBe 2
                    val info = offer.additionalCostInfo.shouldNotBeNull()
                    info.costType shouldBe "DiscardCard"
                    info.countIsX shouldBe true
                }

                val cast = game.execute(
                    CastSpell(
                        game.player1Id, conflagrate,
                        targets = listOf(ChosenTarget.Player(opponent)),
                        xValue = 2,
                        damageDistribution = mapOf(opponent to 2),
                        additionalCostPayment = AdditionalCostPayment(discardedCards = discards),
                        useAlternativeCost = true,
                        alternativeCostType = AlternativeCostType.FLASHBACK,
                    )
                )
                withClue("two Mountains pay {R}{R}; no mana is owed for X: ${cast.error}") { cast.error shouldBe null }
                game.handSize(1) shouldBe 0
                game.findCardsInGraveyard(1, "Grizzly Bears").size shouldBe 2

                game.resolveStack()

                game.getLifeTotal(2) shouldBe 18
                withClue("a flashback spell is exiled as it leaves the stack") {
                    game.isInExile(1, "Conflagrate") shouldBe true
                }
            }

            test("flashback must discard exactly X cards") {
                val game = scenario()
                    .withPlayers("Player", "Opponent")
                    .withCardInGraveyard(1, "Conflagrate")
                    .withCardsInHand(1, "Grizzly Bears", 2)
                    .withLandsOnBattlefield(1, "Mountain", 2)
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val conflagrate = game.findCardsInGraveyard(1, "Conflagrate").single()
                val oneDiscard = game.findCardsInHand(1, "Grizzly Bears").take(1)
                val opponent = game.player2Id

                val cast = game.execute(
                    CastSpell(
                        game.player1Id, conflagrate,
                        targets = listOf(ChosenTarget.Player(opponent)),
                        xValue = 2,
                        damageDistribution = mapOf(opponent to 2),
                        additionalCostPayment = AdditionalCostPayment(discardedCards = oneDiscard),
                        useAlternativeCost = true,
                        alternativeCostType = AlternativeCostType.FLASHBACK,
                    )
                )
                cast.error shouldNotBe null
                game.isInGraveyard(1, "Conflagrate") shouldBe true
                game.handSize(1) shouldBe 2
                game.getLifeTotal(2) shouldBe 20
            }

            test("the X the discards set also caps the targets: one discard can't split among two") {
                val game = scenario()
                    .withPlayers("Player", "Opponent")
                    .withCardInGraveyard(1, "Conflagrate")
                    .withCardsInHand(1, "Grizzly Bears", 1)
                    .withCardOnBattlefield(2, "Llanowar Elves")
                    .withLandsOnBattlefield(1, "Mountain", 2)
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val conflagrate = game.findCardsInGraveyard(1, "Conflagrate").single()
                val discard = game.findCardsInHand(1, "Grizzly Bears")
                val opponent = game.player2Id
                val elves = game.findPermanent("Llanowar Elves")!!

                val cast = game.execute(
                    CastSpell(
                        game.player1Id, conflagrate,
                        targets = listOf(ChosenTarget.Player(opponent), ChosenTarget.Permanent(elves)),
                        xValue = 1,
                        damageDistribution = mapOf(opponent to 1, elves to 0),
                        additionalCostPayment = AdditionalCostPayment(discardedCards = discard),
                        useAlternativeCost = true,
                        alternativeCostType = AlternativeCostType.FLASHBACK,
                    )
                )
                cast.error shouldNotBe null
                game.isInGraveyard(1, "Conflagrate") shouldBe true
                game.handSize(1) shouldBe 1
            }
        }
    }
}
