package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.arb.cards.DoubleNegative
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.matchers.shouldBe

/**
 * Double Negative (Alara Reborn #87) — "Counter up to two target spells."
 *
 * Two chosen spells are both countered; choosing just one counters only that one.
 */
class DoubleNegativeScenarioTest : ScenarioTestBase() {

    private fun board(): TestGame = scenario()
        .withPlayers("Caster", "Negator")
        .withCardInHand(1, "Shock")
        .withCardInHand(1, "Lightning Bolt")
        .withLandsOnBattlefield(1, "Mountain", 2)
        .withCardInHand(2, "Double Negative")
        .withLandsOnBattlefield(2, "Island", 2)
        .withLandsOnBattlefield(2, "Mountain", 1)
        .withLifeTotal(2, 20)
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    private fun TestGame.stackSpell(name: String): EntityId =
        state.stack.first { state.getEntity(it)?.get<CardComponent>()?.name == name }

    private fun TestGame.castDoubleNegative(targets: List<EntityId>) = execute(
        CastSpell(
            playerId = player2Id,
            cardId = findCardsInHand(2, "Double Negative").single(),
            targets = targets.map { ChosenTarget.Spell(it) },
        )
    )

    init {
        cardRegistry.register(DoubleNegative)

        context("Double Negative") {

            test("counters two target spells") {
                val game = board()
                game.castSpellTargetingPlayer(1, "Shock", 2).error shouldBe null
                game.castSpellTargetingPlayer(1, "Lightning Bolt", 2).error shouldBe null
                game.passPriority()

                game.castDoubleNegative(listOf(game.stackSpell("Shock"), game.stackSpell("Lightning Bolt"))).error shouldBe null
                game.resolveStack()

                game.isInGraveyard(1, "Shock") shouldBe true
                game.isInGraveyard(1, "Lightning Bolt") shouldBe true
                game.getLifeTotal(2) shouldBe 20
            }

            test("with one target it counters only that spell") {
                val game = board()
                game.castSpellTargetingPlayer(1, "Shock", 2).error shouldBe null
                game.castSpellTargetingPlayer(1, "Lightning Bolt", 2).error shouldBe null
                game.passPriority()

                game.castDoubleNegative(listOf(game.stackSpell("Shock"))).error shouldBe null
                game.resolveStack()

                game.isInGraveyard(1, "Shock") shouldBe true
                // the untargeted Lightning Bolt still resolves for 3
                game.getLifeTotal(2) shouldBe 17
            }
        }
    }
}
