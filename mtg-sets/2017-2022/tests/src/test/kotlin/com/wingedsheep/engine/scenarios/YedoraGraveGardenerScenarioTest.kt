package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.mechanics.mana.IntrinsicManaAbilities
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class YedoraGraveGardenerScenarioTest : ScenarioTestBase() {
    init {
        test("a dead nontoken returns with the characteristics of a Forest") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Yedora, Grave Gardener")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardInHand(1, "Lightning Bolt")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .build()
            val dead = game.findPermanent("Grizzly Bears")!!
            game.castSpell(1, "Lightning Bolt", dead).error shouldBe null
            game.resolveStack()
            game.answerYesNo(true).error shouldBe null
            game.resolveStack()
            game.state.getEntity(dead)!!.has<FaceDownComponent>() shouldBe true
            game.state.projectedState.isCreature(dead) shouldBe false
            game.state.projectedState.hasType(dead, "LAND") shouldBe true
            game.state.projectedState.getSubtypes(dead).contains("Forest") shouldBe true
            game.state.projectedState.getPower(dead) shouldBe null
            val mana = IntrinsicManaAbilities.forEntity(game.state, game.state.projectedState, dead).single()
            game.execute(ActivateAbility(game.player1Id, dead, mana.id)).error shouldBe null
            game.state.getEntity(dead)!!.has<TappedComponent>() shouldBe true
        }
    }
}
