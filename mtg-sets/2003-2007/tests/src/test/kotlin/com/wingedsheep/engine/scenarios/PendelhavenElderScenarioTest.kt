package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.tsp.cards.PendelhavenElder
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Pendelhaven Elder (TSP #209) — "{T}: Each 1/1 creature you control gets +1/+2 until end of turn."
 */
class PendelhavenElderScenarioTest : ScenarioTestBase() {

    private val pumpAbility = PendelhavenElder.activatedAbilities.single().id

    init {
        fun board() = scenario().withPlayers("Player1", "Player2")
            .withCardOnBattlefield(1, "Pendelhaven Elder")
            .withCardOnBattlefield(1, "Llanowar Elves")
            .withCardOnBattlefield(1, "Grizzly Bears")
            .withActivePlayer(1).inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)

        fun TestGame.statsOf(id: EntityId) =
            state.projectedState.getPower(id) to state.projectedState.getToughness(id)

        fun TestGame.statsOf(name: String) = statsOf(findPermanent(name)!!)

        fun TestGame.addCounter(name: String, type: CounterType) {
            state = state.updateEntity(findPermanent(name)!!) { it.with(CountersComponent(mapOf(type to 1))) }
        }

        fun TestGame.activate() = execute(
            ActivateAbility(
                playerId = player1Id,
                sourceId = findPermanent("Pendelhaven Elder")!!,
                abilityId = pumpAbility,
            )
        ).error shouldBe null

        test("each 1/1 you control, the Elder included, gets +1/+2 until end of turn") {
            val game = board()
                .withCardOnBattlefield(2, "Raging Goblin")
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(2, "Forest")
                .build()

            game.activate()
            game.resolveStack()

            game.statsOf("Pendelhaven Elder") shouldBe (2 to 3)
            game.statsOf("Llanowar Elves") shouldBe (2 to 3)
            withClue("a 2/2 is not a 1/1") { game.statsOf("Grizzly Bears") shouldBe (2 to 2) }
            withClue("an opponent's 1/1 is unaffected") { game.statsOf("Raging Goblin") shouldBe (1 to 1) }

            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.statsOf("Pendelhaven Elder") shouldBe (1 to 1)
            game.statsOf("Llanowar Elves") shouldBe (1 to 1)
        }

        test("actual power and toughness count, not base") {
            val game = board().build()
            game.addCounter("Llanowar Elves", CounterType.PLUS_ONE_PLUS_ONE)
            game.addCounter("Grizzly Bears", CounterType.MINUS_ONE_MINUS_ONE)

            game.activate()
            game.resolveStack()

            withClue("the Elves are 2/2") { game.statsOf("Llanowar Elves") shouldBe (2 to 2) }
            withClue("the Bears were 1/1") { game.statsOf("Grizzly Bears") shouldBe (2 to 3) }
        }

        test("both power and toughness must be 1") {
            val game = board()
                .withCardOnBattlefield(1, "Goblin Piker")
                .withCardOnBattlefield(1, "Devoted Hero")
                .build()

            game.activate()
            game.resolveStack()

            game.statsOf("Goblin Piker") shouldBe (2 to 1)
            game.statsOf("Devoted Hero") shouldBe (1 to 2)
        }

        test("the affected creatures are determined on resolution") {
            val game = board()
                .withLandsOnBattlefield(1, "Forest", 1)
                .withCardInHand(1, "Giant Growth")
                .build()

            game.activate()
            game.castSpell(1, "Giant Growth", game.findPermanent("Llanowar Elves")!!).error shouldBe null
            game.resolveStack()

            withClue("4/4 by the time the ability resolves") { game.statsOf("Llanowar Elves") shouldBe (4 to 4) }
            game.statsOf("Pendelhaven Elder") shouldBe (2 to 3)
        }

        test("a creature that arrives or becomes 1/1 after resolution gets nothing") {
            val game = board()
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withCardInHand(1, "Raging Goblin")
                .build()

            game.activate()
            game.resolveStack()

            game.castSpell(1, "Raging Goblin").error shouldBe null
            game.resolveStack()
            game.addCounter("Grizzly Bears", CounterType.MINUS_ONE_MINUS_ONE)

            game.statsOf("Raging Goblin") shouldBe (1 to 1)
            game.statsOf("Grizzly Bears") shouldBe (1 to 1)
            withClue("already pumped creatures keep the bonus") { game.statsOf("Llanowar Elves") shouldBe (2 to 3) }
        }
    }
}
