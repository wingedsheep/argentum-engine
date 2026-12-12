package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.matchers.shouldBe

/** Soultether Golem — Vanishing 1, kept alive by a stream of creatures. */
class SoultetherGolemScenarioTest : ScenarioTestBase() {

    private fun ScenarioBuilder.withCardsInLibraries(n: Int): ScenarioBuilder {
        repeat(n) { withCardInLibrary(1, "Island").withCardInLibrary(2, "Island") }
        return this
    }

    private fun TestGame.timeCounters(id: EntityId) =
        state.getEntity(id)?.get<CountersComponent>()?.getCount(CounterType.TIME) ?: 0

    /** Player 1's next upkeep, with its triggers resolved as far as the first decision. */
    private fun TestGame.nextOwnUpkeep() {
        do {
            passUntilPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
        } while (state.activePlayerId != player1Id)
        resolveStack()
    }

    init {
        test("left alone, it is sacrificed at your next upkeep") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Soultether Golem")
                .withLandsOnBattlefield(1, "Island", 2)
                .withCardsInLibraries(6)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.castSpell(1, "Soultether Golem").error shouldBe null
            game.resolveStack()
            game.timeCounters(game.findPermanent("Soultether Golem")!!) shouldBe 1
            game.nextOwnUpkeep()
            game.isInGraveyard(1, "Soultether Golem") shouldBe true
        }

        test("each creature you add buys it a turn") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Soultether Golem")
                .withCardInHand(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Forest", 4)
                .withCardsInLibraries(6)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.castSpell(1, "Soultether Golem").error shouldBe null
            game.resolveStack()
            val golem = game.findPermanent("Soultether Golem")!!
            game.castSpell(1, "Grizzly Bears").error shouldBe null
            game.resolveStack()
            game.timeCounters(golem) shouldBe 2
            game.nextOwnUpkeep()
            game.timeCounters(golem) shouldBe 1
            game.isOnBattlefield("Soultether Golem") shouldBe true
        }
    }
}
