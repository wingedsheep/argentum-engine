package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

class VisceridDroneScenarioTest : ScenarioTestBase() {
    init {
        test("the second ability needs a snow Swamp and can destroy an artifact creature") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Viscerid Drone")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Swamp")
                .withCardOnBattlefield(1, "Snow-Covered Swamp")
                .withCardOnBattlefield(2, "Juggernaut")
                .build()
            fun activate(swamp: String) = game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Viscerid Drone")!!,
                cardRegistry.getCard("Viscerid Drone")!!.script.activatedAbilities[1].id,
                targets = listOf(ChosenTarget.Permanent(game.findPermanent("Juggernaut")!!)),
                costPayment = AdditionalCostPayment(sacrificedPermanents = listOf(
                    game.findPermanent("Grizzly Bears")!!, game.findPermanent(swamp)!!,
                )),
            ))
            activate("Swamp").error shouldNotBe null
            activate("Snow-Covered Swamp").error shouldBe null
            game.isInGraveyard(1, "Grizzly Bears") shouldBe true
            game.isInGraveyard(1, "Snow-Covered Swamp") shouldBe true
            game.resolveStack()
            game.isInGraveyard(2, "Juggernaut") shouldBe true
        }
    }
}
