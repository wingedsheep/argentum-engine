package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.identity.TokenComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.fut.cards.SkirkRidgeExhumer
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Skirk Ridge Exhumer (FUT #77) — {1}{B} Creature — Zombie Spellshaper, 1/1.
 *
 *   {B}, {T}, Discard a card: Create a 1/1 black Zombie Goblin creature token named Festering
 *   Goblin. It has "When this token dies, target creature gets -1/-1 until end of turn."
 *
 * Proves the token carries its own death trigger: killing it shrinks the chosen creature.
 */
class SkirkRidgeExhumerScenarioTest : ScenarioTestBase() {

    private val abilityId = SkirkRidgeExhumer.activatedAbilities.first().id

    private fun setUp(): TestGame = scenario()
        .withPlayers("Player1", "Player2")
        .withCardOnBattlefield(1, "Skirk Ridge Exhumer")
        .withLandsOnBattlefield(1, "Swamp", 1)
        .withLandsOnBattlefield(1, "Mountain", 1)
        .withCardInHand(1, "Grizzly Bears")
        .withCardInHand(1, "Shock")
        .withCardOnBattlefield(2, "Savannah Lions")
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    private fun TestGame.makeFesteringGoblin() {
        val exhumer = findPermanent("Skirk Ridge Exhumer")!!
        val fodder = findCardsInHand(1, "Grizzly Bears").single()
        val result = execute(
            ActivateAbility(
                playerId = player1Id,
                sourceId = exhumer,
                abilityId = abilityId,
                costPayment = AdditionalCostPayment(discardedCards = listOf(fodder)),
            )
        )
        withClue("activation: ${result.error}") { result.error shouldBe null }
        resolveStack()
    }

    init {
        test("{B}, {T}, discard a card creates a 1/1 black Zombie Goblin token named Festering Goblin") {
            val game = setUp()
            game.makeFesteringGoblin()

            game.isInGraveyard(1, "Grizzly Bears") shouldBe true

            val goblin = game.findPermanent("Festering Goblin")
            withClue("Festering Goblin token should be on the battlefield") { goblin shouldNotBe null }
            game.state.getEntity(goblin!!)!!.has<TokenComponent>() shouldBe true

            val projected = game.state.projectedState
            projected.getPower(goblin) shouldBe 1
            projected.getToughness(goblin) shouldBe 1
            projected.getColors(goblin) shouldBe setOf("BLACK")
            projected.hasSubtype(goblin, "Zombie") shouldBe true
            projected.hasSubtype(goblin, "Goblin") shouldBe true
        }

        test("when the token dies, target creature gets -1/-1 until end of turn") {
            val game = setUp()
            game.makeFesteringGoblin()

            game.castSpell(1, "Shock", game.findPermanent("Festering Goblin")!!).error shouldBe null
            game.resolveStack()
            withClue("the token died") { game.findPermanent("Festering Goblin") shouldBe null }

            game.selectTargets(listOf(game.findPermanent("Savannah Lions")!!)).error shouldBe null
            game.resolveStack()

            withClue("Savannah Lions (2/1) gets -1/-1 and dies") {
                game.isOnBattlefield("Savannah Lions") shouldBe false
                game.isInGraveyard(2, "Savannah Lions") shouldBe true
            }
        }
    }
}
