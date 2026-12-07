package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/** Vampire Aristocrat (M10) — sacrifice a creature: it gets +2/+2 until end of turn. */
class VampireAristocratScenarioTest : ScenarioTestBase() {
    init {
        test("sacrificing a creature gives it +2/+2") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Vampire Aristocrat")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withActivePlayer(1)
                .withPriorityPlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val vampire = game.findPermanent("Vampire Aristocrat")!!
            val bears = game.findPermanent("Grizzly Bears")!!
            val abilityId = cardRegistry.getCard("Vampire Aristocrat")!!.activatedAbilities.single().id

            val result = game.execute(
                ActivateAbility(
                    playerId = game.player1Id,
                    sourceId = vampire,
                    abilityId = abilityId,
                    costPayment = AdditionalCostPayment(sacrificedPermanents = listOf(bears)),
                )
            )
            withClue("activation should succeed: ${result.error}") { result.error shouldBe null }
            game.resolveStack()

            game.isInGraveyard(1, "Grizzly Bears") shouldBe true
            game.state.projectedState.getPower(vampire) shouldBe 4
            game.state.projectedState.getToughness(vampire) shouldBe 4
        }
    }
}
