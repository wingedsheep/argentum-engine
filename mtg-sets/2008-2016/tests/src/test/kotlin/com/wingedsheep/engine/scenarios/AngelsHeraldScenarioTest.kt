package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Angel's Herald — "{2}{W}, {T}, Sacrifice a green creature, a white creature, and a blue creature".
 * The three sacrifices are paid by one disjoint assignment (a three-colored creature fills a single
 * slot), and the Herald may tap and then be sacrificed itself for the white slot (2008-10-01 rulings).
 */
class AngelsHeraldScenarioTest : ScenarioTestBase() {

    private val searchAbility
        get() = cardRegistry.getCard("Angel's Herald")!!.script.activatedAbilities.single().id

    private fun TestGame.searchOffered() =
        getLegalActions(1).any { (it.action as? ActivateAbility)?.abilityId == searchAbility && it.isAffordable }

    private fun base() = scenario()
        .withPlayers("Player1", "Player2")
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .withLandsOnBattlefield(1, "Plains", 3)

    init {
        context("Angel's Herald") {

            test("one three-colored creature can't pay two of the sacrifice slots") {
                val game = base()
                    .withCardOnBattlefield(1, "Angel's Herald")
                    .withCardOnBattlefield(1, "Rhox War Monk")
                    .build()
                withClue("Herald + Rhox War Monk is only two creatures for three slots") {
                    game.searchOffered() shouldBe false
                }
                val herald = game.findPermanent("Angel's Herald")!!
                game.execute(ActivateAbility(game.player1Id, herald, searchAbility)).error shouldNotBe null
                game.isOnBattlefield("Rhox War Monk") shouldBe true
                game.isOnBattlefield("Angel's Herald") shouldBe true
            }

            test("the Herald taps and is sacrificed for its own white slot") {
                val game = base()
                    .withCardOnBattlefield(1, "Angel's Herald")
                    .withCardOnBattlefield(1, "Grizzly Bears")
                    .withCardOnBattlefield(1, "Coral Merfolk")
                    .build()
                game.searchOffered() shouldBe true
                val herald = game.findPermanent("Angel's Herald")!!

                val result = game.execute(ActivateAbility(game.player1Id, herald, searchAbility))
                withClue("activation is legal: ${result.error}") { result.error shouldBe null }
                if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay()

                withClue("every slot has exactly one candidate, so all three go without a prompt") {
                    game.isInGraveyard(1, "Angel's Herald") shouldBe true
                    game.isInGraveyard(1, "Grizzly Bears") shouldBe true
                    game.isInGraveyard(1, "Coral Merfolk") shouldBe true
                }
                game.state.stack.size shouldBe 1
            }

            test("the search puts Empyrial Archangel from the library onto the battlefield") {
                val game = base()
                    .withCardOnBattlefield(1, "Angel's Herald")
                    .withCardOnBattlefield(1, "Grizzly Bears")
                    .withCardOnBattlefield(1, "Coral Merfolk")
                    .withCardInLibrary(1, "Empyrial Archangel")
                    .build()
                val herald = game.findPermanent("Angel's Herald")!!
                game.execute(ActivateAbility(game.player1Id, herald, searchAbility)).error shouldBe null
                if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay()

                game.resolveStack()
                val decision = game.getPendingDecision()
                if (decision is SelectCardsDecision) {
                    game.selectCards(game.findCardsInLibrary(1, "Empyrial Archangel")).error shouldBe null
                }

                game.isOnBattlefield("Empyrial Archangel") shouldBe true
                game.findCardsInLibrary(1, "Empyrial Archangel") shouldBe emptyList()
            }
        }
    }
}
