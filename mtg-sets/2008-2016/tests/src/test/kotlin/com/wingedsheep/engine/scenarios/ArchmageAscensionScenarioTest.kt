package com.wingedsheep.engine.scenarios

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
 * Archmage Ascension (ZEN #42).
 *
 * Proves the draw replacement is gated on the enchantment's own quest counters (read through the
 * replacement's `restrictions`, with this permanent as the source), is offered per individual draw
 * with a declined draw falling through to a normal draw, and that the end-step quest trigger keys
 * on two or more cards drawn this turn.
 */
class ArchmageAscensionScenarioTest : ScenarioTestBase() {

    private fun questCounters(game: TestGame, id: EntityId): Int =
        game.state.getEntity(id)?.get<CountersComponent>()?.getCount(CounterType.QUEST) ?: 0

    private fun setQuestCounters(game: TestGame, id: EntityId, n: Int) {
        game.state = game.state.updateEntity(id) {
            it.with(CountersComponent(mapOf(CounterType.QUEST to n)))
        }
    }

    /** Library is seeded top-down in call order. Counsel of the Soratami draws two. */
    private fun board(counters: Int): TestGame {
        val game = scenario()
            .withPlayers("Alice", "Bob")
            .withCardOnBattlefield(1, "Archmage Ascension")
            .withCardInHand(1, "Counsel of the Soratami")
            .withLandsOnBattlefield(1, "Island", 3)
            .withCardInLibrary(1, "Forest")
            .withCardInLibrary(1, "Mountain")
            .withCardInLibrary(1, "Hill Giant")
            .withCardInLibrary(1, "Plains")
            .withCardInLibrary(2, "Swamp")
            .withActivePlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            .build()
        setQuestCounters(game, game.findPermanent("Archmage Ascension").shouldNotBeNull(), counters)
        return game
    }

    init {
        context("Archmage Ascension") {
            test("with six quest counters each draw may be replaced by a search") {
                val game = board(counters = 6)

                game.castSpell(1, "Counsel of the Soratami").error shouldBe null
                game.resolveStack()

                // First draw: replace it and search out Hill Giant.
                game.getPendingDecision().shouldBeInstanceOf<YesNoDecision>()
                game.answerYesNo(true).error shouldBe null
                game.selectCards(game.findCardsInLibrary(1, "Hill Giant")).error shouldBe null

                withClue("the searched card goes to hand") {
                    game.isInHand(1, "Hill Giant") shouldBe true
                }

                // Second draw: decline — it is a normal draw of the (shuffled) top card.
                game.getPendingDecision().shouldBeInstanceOf<YesNoDecision>()
                game.answerYesNo(false).error shouldBe null
                game.resolveStack()

                game.handSize(1) shouldBe 2
                game.librarySize(1) shouldBe 2
            }

            test("with five quest counters draws are not replaced") {
                val game = board(counters = 5)

                game.castSpell(1, "Counsel of the Soratami").error shouldBe null
                game.resolveStack()

                withClue("no replacement prompt below six counters") {
                    game.getPendingDecision() shouldBe null
                }
                game.isInHand(1, "Forest") shouldBe true
                game.isInHand(1, "Mountain") shouldBe true
            }

            test("drawing two cards this turn lets you add a quest counter at the end step") {
                val game = board(counters = 0)
                val ascension = game.findPermanent("Archmage Ascension").shouldNotBeNull()

                game.castSpell(1, "Counsel of the Soratami").error shouldBe null
                game.resolveStack()

                game.passUntilPhase(Phase.ENDING, Step.END)
                game.resolveStack()
                game.getPendingDecision().shouldBeInstanceOf<YesNoDecision>()
                game.answerYesNo(true).error shouldBe null
                game.resolveStack()

                questCounters(game, ascension) shouldBe 1
            }

            test("drawing fewer than two cards this turn does not trigger") {
                val game = board(counters = 0)
                val ascension = game.findPermanent("Archmage Ascension").shouldNotBeNull()

                game.passUntilPhase(Phase.ENDING, Step.END)
                game.resolveStack()

                withClue("no quest-counter prompt") {
                    game.getPendingDecision() shouldBe null
                }
                questCounters(game, ascension) shouldBe 0
            }
        }
    }
}
