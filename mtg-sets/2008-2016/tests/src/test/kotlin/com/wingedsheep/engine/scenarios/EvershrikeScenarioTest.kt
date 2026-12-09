package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.components.battlefield.AttachedToComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Evershrike (EVE #88) — "{X}{W/B}{W/B}: Return this card from your graveyard to the battlefield.
 * You may put an Aura card with mana value X or less from your hand onto the battlefield attached
 * to it. If you don't, exile this creature."
 *
 * Pins the activation's X capping the Aura offered, the Aura landing on the returned Evershrike
 * (and the +2/+2 per Aura reading it), and the "if you don't" exile on a decline and on X = 0.
 */
class EvershrikeScenarioTest : ScenarioTestBase() {

    private fun abilityId() = cardRegistry.getCard("Evershrike")!!.activatedAbilities.first().id

    private fun base(lands: Int) = scenario()
        .withPlayers("P1", "P2")
        .withCardInGraveyard(1, "Evershrike")
        .withLandsOnBattlefield(1, "Plains", lands)
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)

    private fun TestGame.activate(x: Int) {
        val shrike = findCardsInGraveyard(1, "Evershrike").single()
        execute(ActivateAbility(player1Id, shrike, abilityId(), xValue = x)).error shouldBe null
        resolveStack()
    }

    init {
        test("X = 1 offers only Auras of mana value 1 or less, and the chosen one enters attached") {
            val game = base(lands = 3)
                .withCardInHand(1, "Holy Strength") // {W}, +1/+2
                .withCardInHand(1, "Pacifism") // {1}{W}, mana value 2
                .build()

            game.activate(x = 1)

            val decision = game.getPendingDecision().shouldBeInstanceOf<SelectCardsDecision>()
            val holyStrength = game.findCardsInHand(1, "Holy Strength").single()
            withClue("Pacifism's mana value 2 exceeds X = 1") {
                decision.options shouldContainExactlyInAnyOrder listOf(holyStrength)
            }
            game.selectCards(listOf(holyStrength)).error shouldBe null
            game.resolveStack()

            val shrike = game.findPermanent("Evershrike")!!
            withClue("Holy Strength is on the battlefield, attached to the returned Evershrike") {
                game.state.getEntity(holyStrength)?.get<AttachedToComponent>()?.targetId shouldBe shrike
                game.isInHand(1, "Pacifism") shouldBe true
            }
            withClue("2/2 + 2/2 for the Aura + Holy Strength's +1/+2 = 5/6") {
                game.state.projectedState.getPower(shrike) shouldBe 5
                game.state.projectedState.getToughness(shrike) shouldBe 6
            }
        }

        test("declining to put an Aura exiles Evershrike") {
            val game = base(lands = 3)
                .withCardInHand(1, "Holy Strength")
                .build()

            game.activate(x = 1)
            game.getPendingDecision().shouldBeInstanceOf<SelectCardsDecision>()
            game.skipSelection().error shouldBe null
            game.resolveStack()

            game.isOnBattlefield("Evershrike") shouldBe false
            game.isInExile(1, "Evershrike") shouldBe true
            game.isInHand(1, "Holy Strength") shouldBe true
        }

        test("X = 0 returns Evershrike and then exiles it") {
            val game = base(lands = 2)
                .withCardInHand(1, "Holy Strength")
                .build()

            game.activate(x = 0)
            if (game.hasPendingDecision()) game.skipSelection().error shouldBe null
            game.resolveStack()

            game.isOnBattlefield("Evershrike") shouldBe false
            game.isInExile(1, "Evershrike") shouldBe true
            game.isInHand(1, "Holy Strength") shouldBe true
        }
    }
}
