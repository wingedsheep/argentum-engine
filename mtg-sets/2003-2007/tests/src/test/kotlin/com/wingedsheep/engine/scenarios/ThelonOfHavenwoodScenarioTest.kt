package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.ExecutionResult
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Thelon of Havenwood — each Fungus creature gets +1/+1 for each spore counter on it.
 * {B}{G}, Exile a Fungus card from a graveyard: Put a spore counter on each Fungus on the battlefield.
 */
class ThelonOfHavenwoodScenarioTest : ScenarioTestBase() {

    private val fungusShrine = card("Test Fungus Shrine") {
        manaCost = "{1}{G}"
        colorIdentity = "G"
        typeLine = "Kindred Enchantment — Fungus"
    }

    private fun TestGame.addSpores(id: EntityId, amount: Int) {
        state = state.updateEntity(id) { c ->
            c.with((c.get<CountersComponent>() ?: CountersComponent()).withAdded(CounterType.SPORE, amount))
        }
    }

    private fun TestGame.spores(id: EntityId): Int =
        state.getEntity(id)?.get<CountersComponent>()?.getCount(CounterType.SPORE) ?: 0

    private fun TestGame.stats(id: EntityId): Pair<Int?, Int?> =
        state.projectedState.getPower(id) to state.projectedState.getToughness(id)

    private fun TestGame.activateThelon(exiled: EntityId): ExecutionResult = execute(
        ActivateAbility(
            player1Id,
            findPermanent("Thelon of Havenwood")!!,
            cardRegistry.getCard("Thelon of Havenwood")!!.script.activatedAbilities.single().id,
            costPayment = AdditionalCostPayment(exiledCards = listOf(exiled)),
        )
    )

    init {
        cardRegistry.register(fungusShrine)

        test("each Fungus creature is sized by its own spore counters, whoever controls it") {
            val game = scenario()
                .withPlayers("First", "Second")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .withCardOnBattlefield(1, "Thelon of Havenwood")
                .withCardOnBattlefield(1, "Thallid Germinator")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Sporesower Thallid")
                .withCardOnBattlefield(2, "Fungusaur")
                .build()

            val germinator = game.findPermanent("Thallid Germinator")!!
            val bears = game.findPermanent("Grizzly Bears")!!
            val sporesower = game.findPermanent("Sporesower Thallid")!!
            game.addSpores(germinator, 1)
            game.addSpores(bears, 2)
            game.addSpores(sporesower, 3)

            game.stats(germinator) shouldBe (3 to 3)
            game.stats(sporesower) shouldBe (7 to 7)
            withClue("a Fungus without spore counters keeps its printed size") {
                game.stats(game.findPermanent("Fungusaur")!!) shouldBe (2 to 2)
            }
            withClue("spore counters on a non-Fungus do nothing") {
                game.stats(bears) shouldBe (2 to 2)
            }
        }

        test("an opponent's Fungus card pays, and every Fungus permanent gets a counter") {
            val game = scenario()
                .withPlayers("First", "Second")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .withCardOnBattlefield(1, "Thelon of Havenwood")
                .withLandsOnBattlefield(1, "Swamp", 1)
                .withLandsOnBattlefield(1, "Forest", 1)
                .withCardOnBattlefield(1, "Test Fungus Shrine")
                .withCardOnBattlefield(1, "Thallid Germinator")
                .withCardOnBattlefield(2, "Sporesower Thallid")
                .withCardInGraveyard(2, "Deathspore Thallid")
                .build()

            val result = game.activateThelon(game.findCardsInGraveyard(2, "Deathspore Thallid").single())
            withClue("activation should succeed: ${result.error}") { result.error shouldBe null }
            withClue("the exile is a cost, paid to its owner's exile") {
                game.isInExile(2, "Deathspore Thallid") shouldBe true
            }
            game.resolveStack()

            game.spores(game.findPermanent("Test Fungus Shrine")!!) shouldBe 1
            game.spores(game.findPermanent("Thallid Germinator")!!) shouldBe 1
            game.spores(game.findPermanent("Sporesower Thallid")!!) shouldBe 1
            game.spores(game.findPermanent("Thelon of Havenwood")!!) shouldBe 0
            game.stats(game.findPermanent("Sporesower Thallid")!!) shouldBe (5 to 5)
        }

        test("a non-Fungus card can't pay the exile cost") {
            val game = scenario()
                .withPlayers("First", "Second")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .withCardOnBattlefield(1, "Thelon of Havenwood")
                .withLandsOnBattlefield(1, "Swamp", 1)
                .withLandsOnBattlefield(1, "Forest", 1)
                .withCardInGraveyard(1, "Grizzly Bears")
                .build()

            game.activateThelon(game.findCardsInGraveyard(1, "Grizzly Bears").single()).error shouldNotBe null
            game.isInGraveyard(1, "Grizzly Bears") shouldBe true
        }

        test("damage already marked on a Fungus becomes lethal when Thelon leaves") {
            val game = scenario()
                .withPlayers("First", "Second")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .withCardOnBattlefield(1, "Thelon of Havenwood")
                .withCardOnBattlefield(1, "Thallid Germinator")
                .withLandsOnBattlefield(1, "Mountain", 2)
                .withCardInHand(1, "Lightning Bolt")
                .withCardInHand(1, "Lightning Bolt")
                .build()

            val germinator = game.findPermanent("Thallid Germinator")!!
            game.addSpores(germinator, 2)

            game.castSpell(1, "Lightning Bolt", germinator).error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Thallid Germinator") shouldBe true

            game.castSpell(1, "Lightning Bolt", game.findPermanent("Thelon of Havenwood")!!).error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Thelon of Havenwood") shouldBe false
            game.isOnBattlefield("Thallid Germinator") shouldBe false
        }
    }
}
