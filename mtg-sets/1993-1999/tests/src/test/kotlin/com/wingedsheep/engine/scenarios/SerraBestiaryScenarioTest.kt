package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.legalactions.LegalActionEnumerator
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class SerraBestiaryScenarioTest : ScenarioTestBase() {
    init {
        test("the restriction reaches mana abilities but only on the enchanted creature") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Birds of Paradise")
                .withCardOnBattlefield(1, "Llanowar Elves")
                .withCardAttachedTo(2, "Serra Bestiary", "Birds of Paradise")
                .build()
            val sources = LegalActionEnumerator.create(cardRegistry).enumerate(game.state, game.player1Id)
                .mapNotNull { (it.action as? ActivateAbility)?.sourceId }
            (game.findPermanent("Birds of Paradise")!! in sources) shouldBe false
            (game.findPermanent("Llanowar Elves")!! in sources) shouldBe true
        }

        test("the controller of the aura must pay even on an opponent's creature") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Plains", 2)
                .withCardAttachedTo(2, "Serra Bestiary", "Grizzly Bears")
                .build()
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            game.isInGraveyard(2, "Serra Bestiary") shouldBe true
            game.isOnBattlefield("Grizzly Bears") shouldBe true
        }
    }
}
