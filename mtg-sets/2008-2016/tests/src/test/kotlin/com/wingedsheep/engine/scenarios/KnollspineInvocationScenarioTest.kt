package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.shm.cards.KnollspineInvocation
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Knollspine Invocation (SHM #99): "{X}, Discard a card with mana value X: This enchantment deals
 * X damage to any target."
 *
 * The {X} mana fixes X; only a card of exactly that mana value may be discarded.
 */
class KnollspineInvocationScenarioTest : ScenarioTestBase() {
    private val abilityId = KnollspineInvocation.activatedAbilities.single().id

    init {
        test("X = 2 discards a two-drop and deals 2 damage") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Knollspine Invocation")
                .withLandsOnBattlefield(1, "Mountain", 2)
                .withCardInHand(1, "Grizzly Bears")
                .withCardInHand(1, "Lightning Bolt")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val invocation = game.findPermanent("Knollspine Invocation")!!
            val bears = game.findCardsInHand(1, "Grizzly Bears").single()
            val bolt = game.findCardsInHand(1, "Lightning Bolt").single()

            game.execute(
                ActivateAbility(
                    playerId = game.player1Id,
                    sourceId = invocation,
                    abilityId = abilityId,
                    targets = listOf(ChosenTarget.Player(game.player2Id)),
                    xValue = 2,
                )
            ).error shouldBe null

            val discard = game.getPendingDecision()
            discard.shouldBeInstanceOf<SelectCardsDecision>()
            discard.options.contains(bears) shouldBe true
            discard.options.contains(bolt) shouldBe false
            game.selectCards(listOf(bears)).error shouldBe null
            game.resolveStack()

            game.isInGraveyard(1, "Grizzly Bears") shouldBe true
            game.isInHand(1, "Lightning Bolt") shouldBe true
            game.getLifeTotal(2) shouldBe 18
        }
    }
}
