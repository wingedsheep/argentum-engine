package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.engine.state.components.battlefield.CastChoicesComponent
import com.wingedsheep.engine.state.components.battlefield.ChoiceValue
import com.wingedsheep.sdk.scripting.ChoiceSlot
import io.kotest.matchers.shouldBe

class CallToArmsScenarioTest : ScenarioTestBase() {
    init {
        test("a strict lead among the chosen opponent’s nontoken permanents ends on a tie") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Call to Arms")
                .withCardOnBattlefield(1, "Glory Seeker")
                .withCardOnBattlefield(2, "Mons's Goblin Raiders")
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardOnBattlefield(2, "Savannah Lions", isToken = true)
                .withCardOnBattlefield(2, "War Mammoth", isToken = true)
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withCardInHand(1, "Lightning Bolt")
                .build()

            game.state = game.state.updateEntity(game.findPermanent("Call to Arms")!!) {
                it.with(
                    CastChoicesComponent(chosen = mapOf(
                        ChoiceSlot.COLOR to ChoiceValue.ColorChoice(Color.RED),
                        ChoiceSlot.OPPONENT to ChoiceValue.EntityChoice(game.player2Id)
                    ))
                )
            }
            val seeker = game.findPermanent("Glory Seeker")!!
            game.state.projectedState.getPower(seeker) shouldBe 3
            game.castSpell(1, "Lightning Bolt", game.findPermanent("Hill Giant")!!).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Call to Arms") shouldBe true
            game.state.projectedState.getPower(seeker) shouldBe 2
        }
    }
}
