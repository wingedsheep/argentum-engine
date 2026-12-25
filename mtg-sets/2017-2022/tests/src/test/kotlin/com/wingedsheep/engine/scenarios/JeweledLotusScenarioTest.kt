package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.identity.CommanderComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

class JeweledLotusScenarioTest : ScenarioTestBase() {
    init {
        test("mana can cast the designated commander from hand but cannot cast an ordinary creature") {
            val game = scenario()
                .withPlayers()
                .withCardOnBattlefield(1, "Jeweled Lotus")
                .withCardInHand(1, "Grizzly Bears")
                .withCardInHand(1, "Numa, Joraga Chieftain")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val lotus = game.findPermanent("Jeweled Lotus")!!
            val commander = game.findCardsInHand(1, "Numa, Joraga Chieftain").single()
            game.state = game.state.updateEntity(commander) { it.with(CommanderComponent(game.player1Id)) }
            val ability = cardRegistry.requireCard("Jeweled Lotus").script.activatedAbilities.single()
            game.execute(ActivateAbility(game.player1Id, lotus, ability.id, manaColorChoice = Color.GREEN)).error shouldBe null
            game.isInGraveyard(1, "Jeweled Lotus") shouldBe true
            game.castSpell(1, "Grizzly Bears").error shouldNotBe null
            game.castSpell(1, "Numa, Joraga Chieftain").error shouldBe null
            game.resolveStack()
            game.findPermanent("Numa, Joraga Chieftain") shouldBe commander
        }
    }
}
