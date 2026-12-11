package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Citanul Flute (USG #289) — {5} Artifact.
 *
 * "{X}, {T}: Search your library for a creature card with mana value X or less, reveal it, put it
 *  into your hand, then shuffle."
 *
 * The X announced on activation bounds the search: with X=2, Grizzly Bears (mana value 2) is
 * offered and Centaur Courser (mana value 3) is not; a noncreature card is never offered.
 */
class CitanulFluteScenarioTest : ScenarioTestBase() {

    init {
        context("Citanul Flute") {

            test("X=2 finds a mana value 2 creature but not a mana value 3 one") {
                val game = scenario()
                    .withPlayers("Player", "Opponent")
                    .withCardOnBattlefield(1, "Citanul Flute")
                    .withLandsOnBattlefield(1, "Forest", 2)
                    .withCardInLibrary(1, "Grizzly Bears")
                    .withCardInLibrary(1, "Centaur Courser")
                    .withCardInLibrary(1, "Forest")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val flute = game.findPermanent("Citanul Flute")!!
                val abilityId = cardRegistry.getCard("Citanul Flute")!!.script.activatedAbilities[0].id
                val result = game.execute(
                    ActivateAbility(
                        playerId = game.player1Id,
                        sourceId = flute,
                        abilityId = abilityId,
                        xValue = 2
                    )
                )
                withClue("Activation succeeds: ${result.error}") { result.error shouldBe null }
                game.resolveStack()

                val decision = game.state.pendingDecision
                decision.shouldNotBeNull()
                decision.shouldBeInstanceOf<SelectCardsDecision>()
                val offered = decision.options.mapNotNull { game.state.getEntity(it)?.get<CardComponent>()?.name }
                withClue("Only creature cards with mana value 2 or less are offered") {
                    offered shouldContain "Grizzly Bears"
                    offered shouldNotContain "Centaur Courser"
                    offered shouldNotContain "Forest"
                }

                val bears = decision.options.first { game.state.getEntity(it)?.get<CardComponent>()?.name == "Grizzly Bears" }
                game.selectCards(listOf(bears))
                game.resolveStack()

                game.isInHand(1, "Grizzly Bears") shouldBe true
                game.isInHand(1, "Centaur Courser") shouldBe false
            }
        }
    }
}
