package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class ForgersFoundryScenarioTest : ScenarioTestBase() {
    init {
        test("Foundry mana links the resolving spell in exile") {
            val game = scenario()
                .withPlayers("Alice", "Bob")
                .withCardOnBattlefield(1, "Forger's Foundry")
                .withCardInHand(1, "Opt")
                .withCardInLibrary(1, "Island")
                .withCardInLibrary(1, "Island")
                .withCardInLibrary(1, "Island")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val source = game.findPermanent("Forger's Foundry")!!
            val ability = cardRegistry.requireCard("Forger's Foundry").activatedAbilities[0]
            game.execute(ActivateAbility(game.player1Id, source, ability.id)).error shouldBe null
            game.resolveStack()

            game.castSpell(1, "Opt").error shouldBe null
            game.resolveStack()
            game.answerYesNo(true).error shouldBe null
            game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
            game.isInExile(1, "Opt") shouldBe true
            game.isInGraveyard(1, "Opt") shouldBe false
        }
    }
}
