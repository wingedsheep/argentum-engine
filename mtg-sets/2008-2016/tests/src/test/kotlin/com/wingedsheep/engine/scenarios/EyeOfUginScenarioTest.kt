package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.wwk.cards.EyeOfUgin
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Eye of Ugin — Legendary Land. "Colorless Eldrazi spells you cast cost {2} less to cast.
 * {7}, {T}: Search your library for a colorless creature card, reveal it, put it into your hand,
 * then shuffle."
 *
 * Changeling makes a card every creature type in every zone (CR 702.73a), so a colorless
 * Changeling spell is a colorless Eldrazi spell (Eye of Ugin ruling, 2013-04-15).
 */
class EyeOfUginScenarioTest : ScenarioTestBase() {
    private fun setUp(hand: String, plains: Int) = scenario()
        .withPlayers("Player", "Opponent")
        .withCardOnBattlefield(1, "Eye of Ugin")
        .withCardInHand(1, hand)
        .withLandsOnBattlefield(1, "Plains", plains)
        .withActivePlayer(1)
        .withPriorityPlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    init {
        test("a colorless Eldrazi spell costs {2} less") {
            val game = setUp("Ulamog's Crusher", plains = 6)
            game.castSpell(1, "Ulamog's Crusher").error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Ulamog's Crusher") shouldBe true
        }

        test("the reduction is exactly {2}: five lands don't cast an {8} Eldrazi") {
            val game = setUp("Ulamog's Crusher", plains = 5)
            game.castSpell(1, "Ulamog's Crusher").error shouldNotBe null
            game.isInHand(1, "Ulamog's Crusher") shouldBe true
        }

        test("a colorless Changeling spell is an Eldrazi and is reduced") {
            // Universal Automaton {1}: the {2} reduction takes its whole generic cost.
            val game = setUp("Universal Automaton", plains = 0)
            game.castSpell(1, "Universal Automaton").error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Universal Automaton") shouldBe true
        }

        test("a coloured Changeling spell is not reduced") {
            // Avian Changeling {2}{W} is an Eldrazi but not colorless.
            val game = setUp("Avian Changeling", plains = 2)
            withClue("two lands can't pay {2}{W} without a reduction") {
                game.castSpell(1, "Avian Changeling").error shouldNotBe null
            }
            game.isInHand(1, "Avian Changeling") shouldBe true
        }

        test("{7}, {T}: finds only a colorless creature card") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Eye of Ugin")
                .withLandsOnBattlefield(1, "Plains", 7)
                .withCardInLibrary(1, "Ulamog's Crusher")
                .withCardInLibrary(1, "Grizzly Bears")
                .withActivePlayer(1)
                .withPriorityPlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val eye = game.findPermanent("Eye of Ugin")!!
            val crusher = game.findCardsInLibrary(1, "Ulamog's Crusher").single()

            game.execute(
                ActivateAbility(game.player1Id, eye, EyeOfUgin.activatedAbilities[0].id)
            ).error shouldBe null
            game.resolveStack()

            val decision = game.getPendingDecision() as? SelectCardsDecision
                ?: error("expected a search selection, got ${game.getPendingDecision()}")
            withClue("only the colorless creature is findable") {
                decision.options shouldContainExactly listOf(crusher)
            }
            game.selectCards(listOf(crusher)).error shouldBe null
            game.resolveStack()

            game.isInHand(1, "Ulamog's Crusher") shouldBe true
            game.findCardsInLibrary(1, "Grizzly Bears").size shouldBe 1
        }
    }
}
