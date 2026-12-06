package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AbilityId
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import io.kotest.assertions.withClue
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Enclave Cryptologist (ROE #66) — {U} 0/1, Level up {1}{U}.
 * LEVEL 1-2 — 0/1, "{T}: Draw a card, then discard a card."
 * LEVEL 3+ — 0/1, "{T}: Draw a card."
 *
 * The hand starts with one Mountain and the library holds only Islands, so the discard prompt is a real
 * choice and discarding the drawn Island proves the draw happened before the discard.
 */
class EnclaveCryptologistScenarioTest : ScenarioTestBase() {
    init {
        val granted = cardRegistry.getCard("Enclave Cryptologist")!!.script.staticAbilities
            .filterIsInstance<ConditionalStaticAbility>()
            .map { it.ability }
            .filterIsInstance<GrantActivatedAbility>()
        val lootId = granted[0].ability.id
        val drawId = granted[1].ability.id

        fun board() = scenario()
            .withPlayers("Player", "Opponent")
            .withCardOnBattlefield(1, "Enclave Cryptologist")
            .withCardInHand(1, "Mountain")
            .withCardInLibrary(1, "Island")
            .withCardInLibrary(1, "Island")
            .withCardInLibrary(1, "Island")
            .withActivePlayer(1)
            .withPriorityPlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            .build()

        fun TestGame.addLevels(id: EntityId, n: Int) {
            state = state.updateEntity(id) { c ->
                val existing = c.get<CountersComponent>() ?: CountersComponent()
                c.with(existing.withAdded(CounterType.LEVEL, n))
            }
        }

        fun TestGame.activate(id: EntityId, abilityId: AbilityId) =
            execute(ActivateAbility(player1Id, id, abilityId))

        test("level 0: neither tap ability is available") {
            val game = board()
            val cryptologist = game.findPermanent("Enclave Cryptologist").shouldNotBeNull()
            game.activate(cryptologist, lootId).error.shouldNotBeNull()
            game.activate(cryptologist, drawId).error.shouldNotBeNull()
        }

        test("level 1: taps to draw a card, then discard a card") {
            val game = board()
            val cryptologist = game.findPermanent("Enclave Cryptologist").shouldNotBeNull()
            game.addLevels(cryptologist, 1)

            // The level 3+ ability isn't available yet.
            game.activate(cryptologist, drawId).error.shouldNotBeNull()

            val result = game.activate(cryptologist, lootId)
            withClue("activate: ${result.error}") { result.error shouldBe null }
            game.resolveStack()

            game.state.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>()
            game.handSize(1) shouldBe 2
            val drawn = game.findCardsInHand(1, "Island").single()
            game.selectCards(listOf(drawn)).error shouldBe null

            game.handSize(1) shouldBe 1
            game.isInHand(1, "Mountain") shouldBe true
            game.findCardsInGraveyard(1, "Island").size shouldBe 1
        }

        test("level 3: taps to draw a card with no discard; the loot ability is gone") {
            val game = board()
            val cryptologist = game.findPermanent("Enclave Cryptologist").shouldNotBeNull()
            game.addLevels(cryptologist, 3)

            game.activate(cryptologist, lootId).error.shouldNotBeNull()

            val result = game.activate(cryptologist, drawId)
            withClue("activate: ${result.error}") { result.error shouldBe null }
            game.resolveStack()

            game.state.pendingDecision shouldBe null
            game.handSize(1) shouldBe 2
            game.findCardsInHand(1, "Island").size shouldBe 1
            game.findCardsInGraveyard(1, "Island").size shouldBe 0
        }
    }
}
