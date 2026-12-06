package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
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
 * Pyromancer Ascension (ZEN #143).
 *
 * Proves the quest-counter trigger keys on a spell sharing a name with a card in the caster's
 * graveyard, and that the copy trigger is gated on two quest counters at cast time, offering a
 * retarget for the copy.
 */
class PyromancerAscensionScenarioTest : ScenarioTestBase() {

    private fun questCounters(game: TestGame, id: EntityId): Int =
        game.state.getEntity(id)?.get<CountersComponent>()?.getCount(CounterType.QUEST) ?: 0

    private fun setQuestCounters(game: TestGame, id: EntityId, n: Int) {
        game.state = game.state.updateEntity(id) {
            it.with(CountersComponent(mapOf(CounterType.QUEST to n)))
        }
    }

    private fun TestGame.cast(spell: String) {
        castSpellTargetingPlayer(1, spell, 2).error shouldBe null
        if (getPendingDecision() != null && getPendingDecision() !is YesNoDecision) submitManaSourcesAutoPay()
        resolveStack()
    }

    private fun board(hand: String, graveyard: String?): TestGame {
        var builder = scenario()
            .withPlayers("Player1", "Player2")
            .withCardOnBattlefield(1, "Pyromancer Ascension")
            .withCardInHand(1, hand)
            .withLandsOnBattlefield(1, "Mountain", 1)
            .withActivePlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        if (graveyard != null) builder = builder.withCardInGraveyard(1, graveyard)
        repeat(3) { builder = builder.withCardInLibrary(1, "Mountain") }
        repeat(3) { builder = builder.withCardInLibrary(2, "Mountain") }
        return builder.build()
    }

    init {
        context("Pyromancer Ascension") {
            test("casting a spell named like a card in your graveyard may add a quest counter") {
                val game = board(hand = "Shock", graveyard = "Shock")
                val ascension = game.findPermanent("Pyromancer Ascension").shouldNotBeNull()

                game.cast("Shock")
                game.getPendingDecision().shouldBeInstanceOf<YesNoDecision>()
                game.answerYesNo(true).error shouldBe null
                game.resolveStack()

                questCounters(game, ascension) shouldBe 1
                game.getLifeTotal(2) shouldBe 18
            }

            test("a spell with no same-named card in the graveyard doesn't trigger") {
                val game = board(hand = "Lightning Bolt", graveyard = "Shock")
                val ascension = game.findPermanent("Pyromancer Ascension").shouldNotBeNull()

                game.cast("Lightning Bolt")

                withClue("no quest-counter or copy prompt") {
                    game.getPendingDecision() shouldBe null
                }
                questCounters(game, ascension) shouldBe 0
                game.getLifeTotal(2) shouldBe 17
            }

            test("with two quest counters, you may copy the spell and choose new targets") {
                val game = board(hand = "Lightning Bolt", graveyard = null)
                val ascension = game.findPermanent("Pyromancer Ascension").shouldNotBeNull()
                setQuestCounters(game, ascension, 2)

                game.cast("Lightning Bolt")
                game.getPendingDecision().shouldBeInstanceOf<YesNoDecision>()
                game.answerYesNo(true).error shouldBe null
                game.getPendingDecision().shouldBeInstanceOf<ChooseTargetsDecision>()
                game.selectTargets(listOf(game.player2Id)).error shouldBe null
                game.resolveStack()

                withClue("the copy and the original both hit the opponent") {
                    game.getLifeTotal(2) shouldBe 14
                }
            }

            test("declining the copy leaves only the original") {
                val game = board(hand = "Lightning Bolt", graveyard = null)
                val ascension = game.findPermanent("Pyromancer Ascension").shouldNotBeNull()
                setQuestCounters(game, ascension, 2)

                game.cast("Lightning Bolt")
                game.answerYesNo(false).error shouldBe null
                game.resolveStack()

                game.getLifeTotal(2) shouldBe 17
            }

            test("with one quest counter, the copy ability doesn't trigger") {
                val game = board(hand = "Lightning Bolt", graveyard = null)
                val ascension = game.findPermanent("Pyromancer Ascension").shouldNotBeNull()
                setQuestCounters(game, ascension, 1)

                game.cast("Lightning Bolt")

                game.getPendingDecision() shouldBe null
                game.getLifeTotal(2) shouldBe 17
            }
        }
    }
}
