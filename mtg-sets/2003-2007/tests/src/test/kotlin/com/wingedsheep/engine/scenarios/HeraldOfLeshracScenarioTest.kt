package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class HeraldOfLeshracScenarioTest : ScenarioTestBase() {
    init {
        /** The upkeep trigger has resolved up to its first decision, with a second age counter just added. */
        fun upkeep(theirForests: Int) = scenario().withPlayers()
            .withCardOnBattlefield(1, "Herald of Leshrac")
            .withCardInHand(1, "Murder")
            .withLandsOnBattlefield(1, "Swamp", 3)
            .withLandsOnBattlefield(2, "Forest", theirForests)
            .withCardOnBattlefield(2, "Island")
            .withCardInLibrary(1, "Plains").withCardInLibrary(2, "Plains")
            .withActivePlayer(2)
            .inPhase(Phase.ENDING, Step.END)
            .build().apply {
                val herald = findPermanent("Herald of Leshrac")!!
                state = state
                    .updateEntity(herald) { it.with(CountersComponent().withAdded(CounterType.AGE, 1)) }
                    // Borrowed by some other means than the Herald.
                    .updateEntity(findPermanent("Island")!!) { it.with(ControllerComponent(player1Id)) }
                passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
                resolveStack()
            }

        test("two age counters take two lands; when it leaves, every borrowed land goes back to its owner") {
            val game = upkeep(theirForests = 3)
            val herald = game.findPermanent("Herald of Leshrac")!!
            val forests = game.findAllPermanents("Forest")
            val borrowed = forests.take(2) + game.findPermanent("Island")!!
            game.answerYesNo(true).error shouldBe null
            game.selectCards(forests.take(2)).error shouldBe null

            fun controllers() = borrowed.map { game.state.projectedState.getController(it) }.distinct()
            controllers() shouldBe listOf(game.player1Id)
            game.state.projectedState.getController(forests[2]) shouldBe game.player2Id
            game.state.projectedState.getPower(herald) shouldBe 5
            game.state.projectedState.getToughness(herald) shouldBe 7

            game.castSpell(1, "Murder", herald).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Herald of Leshrac") shouldBe true
            controllers() shouldBe listOf(game.player2Id)
        }

        test("with fewer lands to take than age counters it is sacrificed, and takes none") {
            val game = upkeep(theirForests = 1)
            game.resolveStack()
            game.isInGraveyard(1, "Herald of Leshrac") shouldBe true
            game.state.projectedState.getController(game.findPermanent("Forest")!!) shouldBe game.player2Id
        }
    }
}
