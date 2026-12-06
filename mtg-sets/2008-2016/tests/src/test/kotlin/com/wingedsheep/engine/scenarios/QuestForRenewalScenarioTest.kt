package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Quest for Renewal (WWK #110).
 *
 * Proves the tap trigger's optional quest counter, and that the conditional "untap all creatures
 * you control during each other player's untap step" acts only at four or more counters — and
 * untaps creatures, never lands.
 */
class QuestForRenewalScenarioTest : ScenarioTestBase() {

    private fun questCounters(game: TestGame, id: EntityId): Int =
        game.state.getEntity(id)?.get<CountersComponent>()?.getCount(CounterType.QUEST) ?: 0

    private fun tapped(game: TestGame, id: EntityId): Boolean =
        game.state.getEntity(id)?.has<TappedComponent>() == true

    /** Player1 is mid-turn with a tapped Grizzly Bears and Forest; returns after Player2's untap step. */
    private fun opponentUntapGame(counters: Int): TestGame {
        val game = scenario()
            .withPlayers("Player1", "Player2")
            .withCardOnBattlefield(1, "Quest for Renewal")
            .withCardOnBattlefield(1, "Grizzly Bears", tapped = true)
            .withCardOnBattlefield(1, "Forest", tapped = true)
            .withCardInLibrary(1, "Forest")
            .withCardInLibrary(2, "Forest")
            .withActivePlayer(1)
            .inPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
            .build()
        val quest = game.findPermanent("Quest for Renewal").shouldNotBeNull()
        game.state = game.state.updateEntity(quest) {
            it.with(CountersComponent(mapOf(CounterType.QUEST to counters)))
        }
        game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
        game.state.activePlayerId shouldBe game.player2Id
        return game
    }

    init {
        context("Quest for Renewal") {
            test("a creature you control becoming tapped may add a quest counter") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardOnBattlefield(1, "Quest for Renewal")
                    .withCardOnBattlefield(1, "Grizzly Bears")
                    .withCardInLibrary(1, "Forest")
                    .withCardInLibrary(2, "Forest")
                    .withActivePlayer(1)
                    .inPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                    .build()
                val quest = game.findPermanent("Quest for Renewal").shouldNotBeNull()

                game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
                game.resolveStack()
                game.state.pendingDecision.shouldBeInstanceOf<YesNoDecision>()
                game.answerYesNo(true).error shouldBe null
                game.resolveStack()

                questCounters(game, quest) shouldBe 1
            }

            test("with four quest counters, creatures you control untap during the opponent's untap step") {
                val game = opponentUntapGame(counters = 4)
                val bears = game.findPermanent("Grizzly Bears").shouldNotBeNull()
                val forest = game.findPermanent("Forest").shouldNotBeNull()

                withClue("the tapped creature untaps in Player2's untap step") { tapped(game, bears) shouldBe false }
                withClue("only creatures untap — the land stays tapped") { tapped(game, forest) shouldBe true }
            }

            test("with three quest counters nothing untaps during the opponent's untap step") {
                val game = opponentUntapGame(counters = 3)
                val bears = game.findPermanent("Grizzly Bears").shouldNotBeNull()

                tapped(game, bears) shouldBe true
            }
        }
    }
}
