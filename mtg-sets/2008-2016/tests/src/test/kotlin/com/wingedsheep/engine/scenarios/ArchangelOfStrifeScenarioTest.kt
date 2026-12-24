package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

class ArchangelOfStrifeScenarioTest : ScenarioTestBase() {
    init {
        test("each player chooses before entry and the bonus follows control changes") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Archangel of Strife")
                .withCardInHand(1, "Act of Treason")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Plains", 7)
                .withLandsOnBattlefield(1, "Mountain", 3)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.castSpell(1, "Archangel of Strife").error shouldBe null
            game.resolveStack()
            val war = game.getPendingDecision().shouldBeInstanceOf<ChooseOptionDecision>()
            war.playerId shouldBe game.player1Id
            game.submitDecision(OptionChosenResponse(war.id, war.options.indexOf("War"))).error shouldBe null
            val peace = game.getPendingDecision().shouldBeInstanceOf<ChooseOptionDecision>()
            peace.playerId shouldBe game.player2Id
            peace.prompt.contains("War") shouldBe true
            game.submitDecision(OptionChosenResponse(peace.id, peace.options.indexOf("Peace"))).error shouldBe null

            val angel = game.findPermanent("Archangel of Strife")!!
            val bear = game.findPermanent("Grizzly Bears")!!
            game.state.projectedState.getPower(angel) shouldBe 9
            game.state.projectedState.getToughness(angel) shouldBe 6
            game.state.projectedState.getPower(bear) shouldBe 2
            game.state.projectedState.getToughness(bear) shouldBe 5
            game.castSpell(1, "Act of Treason", bear).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(bear) shouldBe 5
            game.state.projectedState.getToughness(bear) shouldBe 2
        }

        test("reanimation begins with the active player even when the other player controls the entrant") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Twilight's Call")
                .withCardInGraveyard(2, "Archangel of Strife")
                .withLandsOnBattlefield(1, "Swamp", 6)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.castSpell(1, "Twilight's Call").error shouldBe null
            game.resolveStack()
            val pick = game.getPendingDecision()
            if (pick is SelectCardsDecision) game.selectCards(pick.options).error shouldBe null
            val first = game.getPendingDecision().shouldBeInstanceOf<ChooseOptionDecision>()
            first.playerId shouldBe game.player1Id
            game.submitDecision(OptionChosenResponse(first.id, 0)).error shouldBe null
            val second = game.getPendingDecision().shouldBeInstanceOf<ChooseOptionDecision>()
            second.playerId shouldBe game.player2Id
            game.submitDecision(OptionChosenResponse(second.id, 1)).error shouldBe null
            val angel = game.findPermanent("Archangel of Strife")!!
            game.state.projectedState.getToughness(angel) shouldBe 9
        }
    }
}
