package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.ChooseNumberDecision
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Magus of the Candelabra — {G} Creature — Human Wizard 1/2 (Time Spiral #203).
 *
 * "{X}, {T}: Untap X target lands."
 */
class MagusOfTheCandelabraScenarioTest : ScenarioTestBase() {

    private fun TestGame.isTapped(id: EntityId): Boolean = state.getEntity(id)?.has<TappedComponent>() == true

    private fun TestGame.magus(): EntityId = findPermanent("Magus of the Candelabra")!!

    private fun TestGame.magusOffer() =
        getLegalActions(1).first { (it.action as? ActivateAbility)?.sourceId == magus() }

    private fun TestGame.activate(x: Int, lands: List<EntityId>) = execute(
        (magusOffer().action as ActivateAbility).copy(
            targets = lands.map { ChosenTarget.Permanent(it) },
            xValue = x,
        )
    )

    private fun game(myForests: Int, theirTappedIslands: Int = 0) = scenario()
        .withPlayers("Player1", "Player2")
        .withCardOnBattlefield(1, "Magus of the Candelabra")
        .withLandsOnBattlefield(1, "Forest", myForests)
        .apply { repeat(theirTappedIslands) { withCardOnBattlefield(2, "Island", tapped = true) } }
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    init {
        test("the lands auto-tapped to pay X can be the lands it untaps") {
            val game = game(myForests = 2)
            val forests = game.findAllPermanents("Forest")

            val result = game.activate(2, forests)
            withClue("untapped lands are legal targets: ${result.error}") { result.error shouldBe null }
            withClue("both Forests and the Magus are tapped for the cost") {
                forests.all { game.isTapped(it) } shouldBe true
                game.isTapped(game.magus()) shouldBe true
            }

            game.resolveStack()
            forests.none { game.isTapped(it) } shouldBe true
            withClue("the Magus isn't a land and stays tapped") { game.isTapped(game.magus()) shouldBe true }
        }

        test("any player's lands can be targeted, and only the targets untap") {
            val game = game(myForests = 2, theirTappedIslands = 2)
            val forests = game.findAllPermanents("Forest")
            val islands = game.findAllPermanents("Island")

            game.activate(2, listOf(forests[0], islands[0])).error shouldBe null
            game.resolveStack()

            game.isTapped(forests[0]) shouldBe false
            game.isTapped(islands[0]) shouldBe false
            game.isTapped(forests[1]) shouldBe true
            game.isTapped(islands[1]) shouldBe true
        }

        test("X is exactly the number of targets, and is bounded by the mana available") {
            val game = game(myForests = 2, theirTappedIslands = 3)
            val islands = game.findAllPermanents("Island")

            game.magusOffer().maxAffordableX shouldBe 2
            game.activate(2, islands.take(1)).error.shouldNotBeNull() shouldContain "Not enough targets"
            game.activate(2, emptyList()).error.shouldNotBeNull() shouldContain "Not enough targets"
            game.activate(1, islands.take(2)).error shouldNotBe null
            game.activate(3, islands).error shouldNotBe null
            withClue("a rejected activation pays nothing") { game.isTapped(game.magus()) shouldBe false }
        }

        test("with no X announced, the targets chosen fix it") {
            val game = game(myForests = 2, theirTappedIslands = 3)
            val islands = game.findAllPermanents("Island")
            fun unannounced(lands: List<EntityId>) = game.execute(
                (game.magusOffer().action as ActivateAbility).copy(targets = lands.map { ChosenTarget.Permanent(it) })
            )

            withClue("three targets would cost more than there is") { unannounced(islands).error shouldNotBe null }
            game.isTapped(game.magus()) shouldBe false

            unannounced(islands.take(2)).error shouldBe null
            val question = game.getPendingDecision().shouldBeInstanceOf<ChooseNumberDecision>()
            question.minValue shouldBe 2
            question.maxValue shouldBe 2
            game.chooseNumber(2)
            game.resolveStack()
            islands.count { !game.isTapped(it) } shouldBe 2
            game.findAllPermanents("Forest").all { game.isTapped(it) } shouldBe true
        }

        test("only lands can be targeted") {
            val game = game(myForests = 1)
            game.activate(1, listOf(game.magus())).error shouldNotBe null
        }

        test("X = 0 is legal with no lands on the battlefield") {
            val game = game(myForests = 0)

            game.activate(0, emptyList()).error shouldBe null
            game.isTapped(game.magus()) shouldBe true
            game.resolveStack()
            game.state.stack.isEmpty() shouldBe true
        }
    }
}
