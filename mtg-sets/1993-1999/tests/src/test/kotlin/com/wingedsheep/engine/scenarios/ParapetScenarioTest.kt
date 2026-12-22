package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class ParapetScenarioTest : ScenarioTestBase() {
    private fun board() = scenario().withPlayers()
        .withCardInHand(1, "Parapet")
        .withCardOnBattlefield(1, "Grizzly Bears")
        .withLandsOnBattlefield(1, "Plains", 2)
        .withCardInLibrary(2, "Forest")

    init {
        test("the spell's flash permission schedules a sacrifice on the stack at cleanup") {
            val game = board().inPhase(Phase.ENDING, Step.END).build()
            val cast = game.getLegalActions(1).map { it.action }.filterIsInstance<CastSpell>().single()
            cast.useFlashSacrifice shouldBe true
            game.execute(cast.copy(faceIndex = 0)).error?.isNotBlank() shouldBe true
            game.execute(cast.copy(useFlashSacrifice = false)).error?.isNotBlank() shouldBe true
            game.execute(cast).error shouldBe null
            game.resolveStack()
            val bears = game.findPermanent("Grizzly Bears")!!
            game.state.projectedState.getToughness(bears) shouldBe 3

            game.passUntilPhase(Phase.ENDING, Step.CLEANUP)
            game.state.stack.size shouldBe 1
            game.isOnBattlefield("Parapet") shouldBe true
            game.resolveStack()
            game.isInGraveyard(1, "Parapet") shouldBe true
            game.state.projectedState.getToughness(bears) shouldBe 2
        }

        test("a main phase cast on an empty stack stays in play") {
            val game = board().build()
            game.castSpell(1, "Parapet").error shouldBe null
            game.resolveStack()
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.isOnBattlefield("Parapet") shouldBe true
        }

        test("a separate flash grant lets the player keep the enchantment") {
            val game = board().withCardOnBattlefield(1, "Vedalken Orrery")
                .inPhase(Phase.ENDING, Step.END).build()
            val casts = game.getLegalActions(1).map { it.action }.filterIsInstance<CastSpell>()
            casts.map { it.useFlashSacrifice }.toSet() shouldBe setOf(false, true)
            game.execute(casts.single { it.useFlashSacrifice == false }).error shouldBe null
            game.resolveStack()
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.isOnBattlefield("Parapet") shouldBe true
        }
    }
}
