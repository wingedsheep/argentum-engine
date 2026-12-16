package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.identity.TokenComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.fut.cards.Sparkspitter
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Sparkspitter (FUT #109) — {2}{R} Creature — Elemental Spellshaper, 1/3.
 *
 *   {R}, {T}, Discard a card: Create a 3/1 red Elemental creature token named Spark Elemental. It has
 *   trample, haste, and "At the beginning of the end step, sacrifice this token."
 *
 * Proves the token is minted with its own end-step sacrifice trigger (a triggered ability carried by
 * the token, not a delayed trigger from Sparkspitter) and that haste lets it attack the turn it's made.
 */
class SparkspitterScenarioTest : ScenarioTestBase() {

    private val abilityId = Sparkspitter.activatedAbilities.first().id

    private fun TestGame.makeSparkElemental() {
        val spitter = findPermanent("Sparkspitter")!!
        val fodder = findCardsInHand(1, "Grizzly Bears").single()
        val result = execute(
            ActivateAbility(
                playerId = player1Id,
                sourceId = spitter,
                abilityId = abilityId,
                costPayment = AdditionalCostPayment(discardedCards = listOf(fodder)),
            )
        )
        withClue("activation: ${result.error}") { result.error shouldBe null }
        resolveStack()
    }

    private fun setUp(): TestGame = scenario()
        .withPlayers("Player1", "Player2")
        .withCardOnBattlefield(1, "Sparkspitter")
        .withLandsOnBattlefield(1, "Mountain", 1)
        .withCardInHand(1, "Grizzly Bears")
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    init {
        test("{R}, {T}, discard a card creates a 3/1 red trample haste Elemental token named Spark Elemental") {
            val game = setUp()
            game.makeSparkElemental()

            game.isInGraveyard(1, "Grizzly Bears") shouldBe true
            game.handSize(1) shouldBe 0

            val token = game.findPermanent("Spark Elemental")
            withClue("Spark Elemental token should be on the battlefield") { token shouldNotBe null }
            game.state.getEntity(token!!)!!.has<TokenComponent>() shouldBe true

            val projected = game.state.projectedState
            projected.getPower(token) shouldBe 3
            projected.getToughness(token) shouldBe 1
            projected.getColors(token) shouldBe setOf("RED")
            projected.hasSubtype(token, "Elemental") shouldBe true
            projected.hasKeyword(token, Keyword.TRAMPLE) shouldBe true
            projected.hasKeyword(token, Keyword.HASTE) shouldBe true
        }

        test("the token attacks the turn it's made and is sacrificed at the beginning of the end step") {
            val game = setUp()
            game.makeSparkElemental()

            game.advanceToPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            val attack = game.declareAttackers(mapOf("Spark Elemental" to 2))
            withClue("haste lets the fresh token attack: ${attack.error}") { attack.error shouldBe null }

            game.passUntilPhase(Phase.ENDING, Step.END)
            game.getLifeTotal(2) shouldBe 17

            game.resolveStack()
            withClue("the token sacrifices itself at the beginning of the end step") {
                game.findPermanents("Spark Elemental").shouldBeEmpty()
            }
            game.findPermanent("Sparkspitter") shouldNotBe null
        }
    }
}
