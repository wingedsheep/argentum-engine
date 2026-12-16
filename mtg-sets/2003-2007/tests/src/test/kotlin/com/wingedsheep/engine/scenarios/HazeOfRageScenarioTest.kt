package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.ChoiceSlot
import io.kotest.matchers.shouldBe

/**
 * Haze of Rage (FUT #100) — {1}{R} Sorcery. Buyback {2}. Creatures you control get +1/+0 until
 * end of turn. Storm.
 *
 * Each storm copy is its own +1/+0, only the cast card is bought back (copies aren't cards), and
 * each pump touches only the creatures you control as it resolves — a creature cast afterwards
 * gets nothing (2021-03-19 ruling).
 */
class HazeOfRageScenarioTest : ScenarioTestBase() {

    init {
        test("bought back after one spell: storm doubles the pump, the card returns to hand, latecomers get nothing") {
            val game = scenario()
                .withPlayers("Caster", "Opponent")
                .withCardInHand(1, "Lightning Bolt")
                .withCardInHand(1, "Haze of Rage")
                .withCardInHand(1, "Raging Goblin")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Savannah Lions")
                .withLandsOnBattlefield(1, "Mountain", 6)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val bears = game.findPermanent("Grizzly Bears")!!
            val lions = game.findPermanent("Savannah Lions")!!
            val lionsPower = game.state.projectedState.getPower(lions)

            // One spell before Haze → storm makes one copy.
            game.castSpellTargetingPlayer(1, "Lightning Bolt", 2).error shouldBe null
            game.resolveStack()

            // {1}{R} + buyback {2}.
            game.execute(
                CastSpell(
                    playerId = game.player1Id,
                    cardId = game.findCardsInHand(1, "Haze of Rage").first(),
                    declaredCostSlot = ChoiceSlot.BOUGHT_BACK,
                )
            ).error shouldBe null
            game.resolveStack()

            // Original + one copy: +2/+0 on your creature, nothing on the opponent's.
            game.state.projectedState.getPower(bears) shouldBe 4
            game.state.projectedState.getToughness(bears) shouldBe 2
            game.state.projectedState.getPower(lions) shouldBe lionsPower

            // Only the cast card comes back — the copy leaves nothing behind.
            game.findCardsInHand(1, "Haze of Rage").size shouldBe 1
            game.isInGraveyard(1, "Haze of Rage") shouldBe false

            // A creature that arrives after the pumps resolved isn't affected.
            game.castSpell(1, "Raging Goblin").error shouldBe null
            game.resolveStack()
            val goblin = game.findPermanent("Raging Goblin")!!
            game.state.projectedState.getPower(goblin) shouldBe 1
        }

        test("first spell of the turn without buyback: a single +1/+0 and the card goes to the graveyard") {
            val game = scenario()
                .withPlayers("Caster", "Opponent")
                .withCardInHand(1, "Haze of Rage")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Mountain", 2)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val bears = game.findPermanent("Grizzly Bears")!!

            game.castSpell(1, "Haze of Rage").error shouldBe null
            game.resolveStack()

            game.state.projectedState.getPower(bears) shouldBe 3
            game.isInGraveyard(1, "Haze of Rage") shouldBe true
            game.isInHand(1, "Haze of Rage") shouldBe false
        }
    }
}
