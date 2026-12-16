package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.assertions.withClue
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.shouldBe

/**
 * Linessa, Zephyr Mage (FUT #51).
 *
 * Grandeur — Discard another card named Linessa, Zephyr Mage: Target player returns a creature they
 * control to its owner's hand, then repeats this process for an artifact, an enchantment, and a land.
 *
 * The targeted player makes every choice, one permanent at a time and in order — so an artifact
 * creature returned as the creature is gone before the artifact step looks for an artifact.
 */
class LinessaZephyrMageScenarioTest : ScenarioTestBase() {

    private val grandeurId = cardRegistry.getCard("Linessa, Zephyr Mage")!!.activatedAbilities[1].id

    init {
        context("Linessa, Zephyr Mage — Grandeur") {

            test("target player returns a creature, artifact, enchantment and land in sequence, choosing each") {
                val game = scenario()
                    .withPlayers("Player", "Opponent")
                    .withCardOnBattlefield(1, "Linessa, Zephyr Mage", summoningSickness = false)
                    .withCardInHand(1, "Linessa, Zephyr Mage")
                    .withCardOnBattlefield(1, "Grizzly Bears")
                    .withCardOnBattlefield(2, "Grizzly Bears")
                    .withCardOnBattlefield(2, "Ornithopter")
                    .withCardOnBattlefield(2, "Millstone")
                    .withCardOnBattlefield(2, "Glorious Anthem")
                    .withLandsOnBattlefield(2, "Island", 2)
                    .withCardInLibrary(1, "Island")
                    .withCardInLibrary(2, "Island")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val linessa = game.findPermanent("Linessa, Zephyr Mage")!!
                val linessaInHand = game.state.getHand(game.player1Id).first { id ->
                    game.state.getEntity(id)?.get<CardComponent>()?.name == "Linessa, Zephyr Mage"
                }
                val ornithopter = game.findPermanent("Ornithopter")!!

                val result = game.execute(
                    ActivateAbility(
                        playerId = game.player1Id,
                        sourceId = linessa,
                        abilityId = grandeurId,
                        targets = listOf(ChosenTarget.Player(game.player2Id)),
                        costPayment = AdditionalCostPayment(discardedCards = listOf(linessaInHand)),
                    )
                )
                withClue("Grandeur activation should succeed: ${result.error}") { result.error shouldBe null }
                game.resolveStack()

                // Return the artifact creature (Ornithopter) as the creature, then whatever else is asked.
                val askedPlayers = mutableListOf<EntityId>()
                val millstone = game.findPermanent("Millstone")!!
                var guard = 0
                while (game.hasPendingDecision() && guard++ < 8) {
                    val d = game.getPendingDecision() as SelectCardsDecision
                    askedPlayers += d.playerId
                    if (millstone in d.options) {
                        withClue("the artifact step no longer offers the artifact creature returned as the creature") {
                            (ornithopter in d.options) shouldBe false
                        }
                    }
                    val pick = if (ornithopter in d.options) ornithopter else d.options.first()
                    game.selectCards(listOf(pick))
                }

                withClue("only the targeted player makes the choices") {
                    askedPlayers.all { it == game.player2Id }.shouldBeTrue()
                }
                game.isInGraveyard(1, "Linessa, Zephyr Mage").shouldBeTrue()
                game.isOnBattlefield("Linessa, Zephyr Mage").shouldBeTrue()

                withClue("the artifact creature counted only as the creature; the artifact step took Millstone") {
                    game.isInHand(2, "Ornithopter").shouldBeTrue()
                    game.isInHand(2, "Millstone").shouldBeTrue()
                    game.findAllPermanents("Grizzly Bears").size shouldBe 2
                }
                withClue("the enchantment and exactly one land were returned") {
                    game.isInHand(2, "Glorious Anthem").shouldBeTrue()
                    game.findAllPermanents("Island").size shouldBe 1
                }
            }
        }
    }
}
