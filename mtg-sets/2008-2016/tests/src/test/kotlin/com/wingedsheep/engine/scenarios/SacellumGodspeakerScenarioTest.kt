package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Sacellum Godspeaker (ALA #146) — {2}{G} Creature — Elf Druid, 2/2.
 *
 *   {T}: Reveal any number of creature cards with power 5 or greater from your hand. Add {G} for
 *   each card revealed this way.
 *
 * Proves: the mana ability pauses for the reveal choice, offers only creature cards with power 5 or
 * greater, adds one {G} per card revealed, and the revealed cards stay in hand. Revealing nothing
 * still taps the Godspeaker and adds no mana.
 */
class SacellumGodspeakerScenarioTest : ScenarioTestBase() {

    private fun TestGame.activate() {
        val godspeaker = findPermanent("Sacellum Godspeaker")!!
        val abilityId = cardRegistry.requireCard("Sacellum Godspeaker").script.activatedAbilities[0].id
        execute(ActivateAbility(player1Id, godspeaker, abilityId)).error shouldBe null
    }

    private fun TestGame.green(): Int =
        state.getEntity(player1Id)?.get<ManaPoolComponent>()?.getAmount(Color.GREEN) ?: 0

    private fun board() = scenario()
        .withPlayers("Player1", "Player2")
        .withCardOnBattlefield(1, "Sacellum Godspeaker")
        .withCardsInHand(1, "Craw Wurm", 2)
        .withCardInHand(1, "Grizzly Bears")
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    init {
        test("adds {G} for each power-5-or-greater creature card revealed; they stay in hand") {
            val game = board()
            val wurms = game.findCardsInHand(1, "Craw Wurm")

            game.activate()

            val decision = game.getPendingDecision().shouldBeInstanceOf<SelectCardsDecision>()
            withClue("only the 6/4 Craw Wurms qualify, not the 2/2 Grizzly Bears") {
                decision.options shouldContainExactlyInAnyOrder wurms
            }
            game.selectCards(wurms).error shouldBe null

            game.green() shouldBe 2
            game.findCardsInHand(1, "Craw Wurm") shouldContainExactlyInAnyOrder wurms
            game.findCardsInHand(1, "Grizzly Bears").size shouldBe 1
        }

        test("revealing nothing taps the Godspeaker and adds no mana") {
            val game = board()

            game.activate()
            game.skipSelection().error shouldBe null

            game.green() shouldBe 0
            game.state.getEntity(game.findPermanent("Sacellum Godspeaker")!!)
                ?.has<TappedComponent>() shouldBe true
        }
    }
}
