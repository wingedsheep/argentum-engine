package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Wild Pair (PLC #144) — "Whenever a creature enters, if you cast it from your hand, you may search
 * your library for a creature card with the same total power and toughness, put it onto the
 * battlefield, then shuffle."
 */
class WildPairScenarioTest : ScenarioTestBase() {

    private fun TestGame.searchOptions(): List<String> {
        getPendingDecision().shouldBeInstanceOf<YesNoDecision>().prompt shouldBe
            "You may search your library for a creature card with the same total power and toughness, " +
            "put it onto the battlefield, then shuffle."
        answerYesNo(true).error shouldBe null
        val decision = getPendingDecision()
        decision.shouldBeInstanceOf<SelectCardsDecision>()
        return decision.options.map {
            state.getEntity(it)!!.get<CardComponent>()!!.name
        }.sorted()
    }

    /** Library totals: Grizzly Bears 4, Hill Giant 6, Craw Wurm 10. */
    private fun board(active: Int = 1) = scenario()
        .withPlayers("Alice", "Bob")
        .withCardOnBattlefield(1, "Wild Pair")
        .withLandsOnBattlefield(1, "Forest", 3)
        .withLandsOnBattlefield(2, "Forest", 2)
        .withLandsOnBattlefield(2, "Mountain", 1)
        .withCardInHand(1, "Grizzly Bears")
        .withCardInHand(1, "Giant Growth")
        .withCardInHand(2, "Grizzly Bears")
        .withCardInHand(2, "Lightning Bolt")
        .withCardInLibrary(1, "Grizzly Bears")
        .withCardInLibrary(1, "Hill Giant")
        .withCardInLibrary(1, "Craw Wurm")
        .withCardInLibrary(1, "Forest")
        .withCardInLibrary(2, "Forest")
        .withActivePlayer(active)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    /** Resolve the creature spell only, leaving Wild Pair's trigger on the stack. */
    private fun TestGame.resolveCreatureSpell() {
        passPriority().error shouldBe null
        passPriority().error shouldBe null
        state.stack.size shouldBe 1
    }

    init {
        test("a creature cast from hand finds one with the same total, which doesn't trigger again") {
            val game = board()
            game.castSpell(1, "Grizzly Bears").error shouldBe null
            game.resolveStack()

            game.searchOptions() shouldBe listOf("Grizzly Bears")
            game.selectCards(listOf(game.findCardsInLibrary(1, "Grizzly Bears").single())).error shouldBe null
            game.resolveStack()

            game.findAllPermanents("Grizzly Bears").size shouldBe 2
            withClue("the found creature wasn't cast") {
                game.getPendingDecision() shouldBe null
                game.state.stack.size shouldBe 0
            }
        }

        test("a pump in response changes the total searched for") {
            val game = board()
            game.castSpell(1, "Grizzly Bears").error shouldBe null
            game.resolveCreatureSpell()
            game.castSpell(1, "Giant Growth", game.findPermanent("Grizzly Bears")!!).error shouldBe null
            game.resolveStack()

            withClue("5/5 totals 10: Craw Wurm is a 6/4") {
                game.searchOptions() shouldBe listOf("Craw Wurm")
            }
        }

        test("a creature killed in response still pairs, read as it last existed") {
            val game = board()
            game.castSpell(1, "Grizzly Bears").error shouldBe null
            game.resolveCreatureSpell()
            game.passPriority().error shouldBe null
            game.castSpell(2, "Lightning Bolt", game.findPermanent("Grizzly Bears")!!).error shouldBe null
            game.resolveStack()

            game.isOnBattlefield("Grizzly Bears") shouldBe false
            game.searchOptions() shouldBe listOf("Grizzly Bears")
        }

        test("a creature an opponent casts does nothing for you") {
            val game = board(active = 2)
            game.castSpell(2, "Grizzly Bears").error shouldBe null
            game.resolveStack()

            game.isOnBattlefield("Grizzly Bears") shouldBe true
            game.getPendingDecision() shouldBe null
            game.state.stack.size shouldBe 0
        }
    }
}
