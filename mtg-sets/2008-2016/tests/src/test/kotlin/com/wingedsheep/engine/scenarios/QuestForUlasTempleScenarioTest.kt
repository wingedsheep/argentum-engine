package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Quest for Ula's Temple (WWK #35).
 *
 * Proves the upkeep look: a creature card on top may be revealed for a quest counter and stays on
 * top either way, a non-creature is shown but can't be revealed; and the end-step intervening "if" (three quest
 * counters) gating a Kraken/Leviathan/Octopus/Serpent put from hand.
 */
class QuestForUlasTempleScenarioTest : ScenarioTestBase() {

    private fun questCounters(game: TestGame, id: EntityId): Int =
        game.state.getEntity(id)?.get<CountersComponent>()?.getCount(CounterType.QUEST) ?: 0

    private fun setQuestCounters(game: TestGame, id: EntityId, n: Int) {
        game.state = game.state.updateEntity(id) {
            it.with(CountersComponent(mapOf(CounterType.QUEST to n)))
        }
    }

    private fun topOfLibrary(game: TestGame): EntityId =
        game.state.getZone(ZoneKey(game.player1Id, Zone.LIBRARY)).first()

    /** Player2 is mid-turn; passing reaches Player1's upkeep with [top] on top of their library. */
    private fun upkeepGame(top: String): TestGame {
        var builder = scenario()
            .withPlayers("Player1", "Player2")
            .withCardOnBattlefield(1, "Quest for Ula's Temple")
            .withCardInLibrary(1, top)
            .withActivePlayer(2)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        repeat(3) { builder = builder.withCardInLibrary(1, "Island") }
        repeat(3) { builder = builder.withCardInLibrary(2, "Island") }
        val game = builder.build()
        game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
        game.resolveStack()
        return game
    }

    init {
        context("Quest for Ula's Temple") {
            test("revealing a creature card on top adds a quest counter and leaves the card on top") {
                val game = upkeepGame("Sea Serpent")
                val quest = game.findPermanent("Quest for Ula's Temple").shouldNotBeNull()
                val serpent = topOfLibrary(game)

                game.state.pendingDecision.shouldBeInstanceOf<YesNoDecision>()
                game.answerYesNo(true).error shouldBe null
                val select = game.state.pendingDecision
                select.shouldBeInstanceOf<SelectCardsDecision>()
                select.options shouldBe listOf(serpent)
                game.selectCards(listOf(serpent)).error shouldBe null
                game.resolveStack()

                questCounters(game, quest) shouldBe 1
                withClue("the revealed card stays on top of the library") {
                    topOfLibrary(game) shouldBe serpent
                }
            }

            test("keeping the creature hidden adds no counter") {
                val game = upkeepGame("Sea Serpent")
                val quest = game.findPermanent("Quest for Ula's Temple").shouldNotBeNull()
                val serpent = topOfLibrary(game)

                game.answerYesNo(true).error shouldBe null
                game.state.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>()
                game.selectCards(emptyList()).error shouldBe null
                game.resolveStack()

                questCounters(game, quest) shouldBe 0
                topOfLibrary(game) shouldBe serpent
            }

            test("a non-creature card on top is shown but can't be revealed, and adds no counter") {
                val game = upkeepGame("Island")
                val quest = game.findPermanent("Quest for Ula's Temple").shouldNotBeNull()

                game.answerYesNo(true).error shouldBe null
                game.resolveStack()

                val look = game.state.pendingDecision
                look.shouldBeInstanceOf<SelectCardsDecision>()
                withClue("the looked-at Island is shown but nothing is selectable") {
                    look.options.size shouldBe 0
                }
                game.selectCards(emptyList()).error shouldBe null
                game.resolveStack()

                questCounters(game, quest) shouldBe 0
            }

            test("with three quest counters, a Serpent may be put from hand onto the battlefield at end step") {
                var builder = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardOnBattlefield(1, "Quest for Ula's Temple")
                    .withCardInHand(1, "Sea Serpent")
                    .withCardInHand(1, "Grizzly Bears")
                    // Sea Serpent is sacrificed while its controller has no Islands.
                    .withLandsOnBattlefield(1, "Island", 1)
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                repeat(3) { builder = builder.withCardInLibrary(1, "Island") }
                repeat(3) { builder = builder.withCardInLibrary(2, "Island") }
                val game = builder.build()
                setQuestCounters(game, game.findPermanent("Quest for Ula's Temple")!!, 3)

                game.passUntilPhase(Phase.ENDING, Step.END)
                game.resolveStack()

                val select = game.state.pendingDecision
                select.shouldBeInstanceOf<SelectCardsDecision>()
                withClue("only the Serpent qualifies, not Grizzly Bears") {
                    select.options.size shouldBe 1
                }
                game.selectCards(select.options).error shouldBe null
                game.resolveStack()

                game.isOnBattlefield("Sea Serpent") shouldBe true
                game.isInHand(1, "Grizzly Bears") shouldBe true
            }

            test("with fewer than three quest counters, the end-step ability doesn't trigger") {
                var builder = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardOnBattlefield(1, "Quest for Ula's Temple")
                    .withCardInHand(1, "Sea Serpent")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                repeat(3) { builder = builder.withCardInLibrary(1, "Island") }
                repeat(3) { builder = builder.withCardInLibrary(2, "Island") }
                val game = builder.build()
                setQuestCounters(game, game.findPermanent("Quest for Ula's Temple")!!, 2)

                game.passUntilPhase(Phase.ENDING, Step.END)
                game.resolveStack()

                game.hasPendingDecision() shouldBe false
                game.isInHand(1, "Sea Serpent") shouldBe true
            }
        }
    }
}
