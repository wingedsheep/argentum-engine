package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Springjack Pasture (EVE #179) — Land.
 *
 *   {T}: Add {C}.
 *   {4}, {T}: Create a 0/1 white Goat creature token.
 *   {T}, Sacrifice X Goats: Add X mana of any one color. You gain X life.
 *
 * Proves the third ability: the Goats chosen for the cost set X for both the mana and the life,
 * any Goat you control qualifies (not just the Pasture's tokens), non-Goats can't be sacrificed,
 * X = 0 is a legal do-nothing activation, and the whole thing is a mana ability that never touches
 * the stack.
 */
class SpringjackPastureScenarioTest : ScenarioTestBase() {

    private fun TestGame.pastureAbility(index: Int) =
        cardRegistry.requireCard("Springjack Pasture").script.activatedAbilities[index].id

    private fun TestGame.sacrificeGoats(goats: List<EntityId>, color: Color) = execute(
        ActivateAbility(
            player1Id, findPermanent("Springjack Pasture")!!, pastureAbility(2),
            costPayment = AdditionalCostPayment(variableCostPermanents = goats),
            manaColorChoice = color,
        )
    )

    private fun TestGame.pool(color: Color): Int =
        state.getEntity(player1Id)?.get<ManaPoolComponent>()?.getAmount(color) ?: 0

    private fun board() = scenario()
        .withPlayers("Player1", "Player2")
        .withCardOnBattlefield(1, "Springjack Pasture")
        .withCardOnBattlefield(1, "Mountain Goat")
        .withCardOnBattlefield(1, "Mountain Goat")
        .withCardOnBattlefield(1, "Grizzly Bears")
        .withLandsOnBattlefield(1, "Plains", 4)
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    init {
        test("sacrificing two Goats adds two mana of the chosen color and gains 2 life, off the stack") {
            val game = board()
            val goats = game.findPermanents("Mountain Goat")
            goats.size shouldBe 2

            val result = game.sacrificeGoats(goats, Color.GREEN)
            withClue("${result.error}") { result.error shouldBe null }

            game.state.stack.isEmpty() shouldBe true
            game.pool(Color.GREEN) shouldBe 2
            game.getLifeTotal(1) shouldBe 22
            game.findPermanents("Mountain Goat").size shouldBe 0
            game.isInGraveyard(1, "Mountain Goat") shouldBe true
            game.findPermanent("Grizzly Bears") shouldNotBe null
            game.state.getEntity(game.findPermanent("Springjack Pasture")!!)
                ?.get<TappedComponent>() shouldNotBe null
        }

        test("X is however many Goats were chosen") {
            val game = board()
            val oneGoat = game.findPermanents("Mountain Goat").take(1)

            game.sacrificeGoats(oneGoat, Color.RED).error shouldBe null

            game.pool(Color.RED) shouldBe 1
            game.getLifeTotal(1) shouldBe 21
            game.findPermanents("Mountain Goat").size shouldBe 1
        }

        test("sacrificing no Goats produces no mana and no life but still taps the Pasture") {
            val game = board()

            game.sacrificeGoats(emptyList(), Color.WHITE).error shouldBe null

            game.pool(Color.WHITE) shouldBe 0
            game.getLifeTotal(1) shouldBe 20
            game.findPermanents("Mountain Goat").size shouldBe 2
            game.state.getEntity(game.findPermanent("Springjack Pasture")!!)
                ?.get<TappedComponent>() shouldNotBe null
        }

        test("a creature that isn't a Goat can't be sacrificed to the cost") {
            val game = board()

            game.sacrificeGoats(listOf(game.findPermanent("Grizzly Bears")!!), Color.GREEN)
                .error shouldNotBe null

            game.findPermanent("Grizzly Bears") shouldNotBe null
            game.getLifeTotal(1) shouldBe 20
        }

        test("{4}, {T} creates a 0/1 white Goat token") {
            val game = board()

            game.execute(
                ActivateAbility(game.player1Id, game.findPermanent("Springjack Pasture")!!, game.pastureAbility(1))
            ).error shouldBe null
            game.resolveStack()

            val token = game.findPermanents("Goat Token").single()
            game.state.projectedState.getPower(token) shouldBe 0
            game.state.projectedState.getToughness(token) shouldBe 1
            game.state.projectedState.hasColor(token, Color.WHITE) shouldBe true
        }
    }
}
