package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.identity.TokenComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.fut.cards.Cloudseeder
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Cloudseeder (FUT #33) — {1}{U} Creature — Faerie Spellshaper, 1/1.
 *
 *   Flying
 *   {U}, {T}, Discard a card: Create a 1/1 blue Faerie creature token named Cloud Sprite. It has
 *   flying and "This token can block only creatures with flying."
 *
 * The ability is activated on the opponent's turn (before attackers), so the Cloud Sprite token is
 * on the battlefield to block — proving its block restriction rides on the token.
 */
class CloudseederScenarioTest : ScenarioTestBase() {

    private val abilityId = Cloudseeder.activatedAbilities.first().id

    private fun TestGame.makeCloudSprite() {
        val seeder = findPermanent("Cloudseeder")!!
        val fodder = findCardsInHand(1, "Grizzly Bears").single()
        val result = execute(
            ActivateAbility(
                playerId = player1Id,
                sourceId = seeder,
                abilityId = abilityId,
                costPayment = AdditionalCostPayment(discardedCards = listOf(fodder)),
            )
        )
        withClue("activation: ${result.error}") { result.error shouldBe null }
        resolveStack()
    }

    private fun setUp(attacker: String): TestGame = scenario()
        .withPlayers("Player1", "Player2")
        .withCardOnBattlefield(1, "Cloudseeder")
        .withLandsOnBattlefield(1, "Island", 1)
        .withCardInHand(1, "Grizzly Bears")
        .withCardOnBattlefield(2, attacker)
        .withActivePlayer(2)
        .withPriorityPlayer(1)
        .inPhase(Phase.COMBAT, Step.BEGIN_COMBAT)
        .build()

    init {
        test("{U}, {T}, discard a card creates a 1/1 blue flying Faerie token named Cloud Sprite") {
            val game = setUp("Hill Giant")
            game.makeCloudSprite()

            game.isInGraveyard(1, "Grizzly Bears") shouldBe true
            game.handSize(1) shouldBe 0

            val sprite = game.findPermanent("Cloud Sprite")
            withClue("Cloud Sprite token should be on the battlefield") { sprite shouldNotBe null }
            game.state.getEntity(sprite!!)!!.has<TokenComponent>() shouldBe true

            val projected = game.state.projectedState
            projected.getPower(sprite) shouldBe 1
            projected.getToughness(sprite) shouldBe 1
            projected.getColors(sprite) shouldBe setOf("BLUE")
            projected.hasSubtype(sprite, "Faerie") shouldBe true
            projected.hasKeyword(sprite, Keyword.FLYING) shouldBe true
        }

        test("the Cloud Sprite token can block a flying attacker") {
            val game = setUp("Birds of Paradise")
            game.makeCloudSprite()

            game.advanceToPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Birds of Paradise" to 1)).error shouldBe null

            game.advanceToPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            val result = game.declareBlockers(mapOf("Cloud Sprite" to listOf("Birds of Paradise")))
            withClue("blocking a flier is legal: ${result.error}") { result.error shouldBe null }
        }

        test("the Cloud Sprite token cannot block a non-flying attacker") {
            val game = setUp("Hill Giant")
            game.makeCloudSprite()

            game.advanceToPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Hill Giant" to 1)).error shouldBe null

            game.advanceToPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            val result = game.declareBlockers(mapOf("Cloud Sprite" to listOf("Hill Giant")))
            withClue("blocking a non-flier is illegal: ${result.error}") { result.error shouldNotBe null }
        }
    }
}
