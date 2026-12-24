package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import io.kotest.matchers.shouldBe

class TarmogoyfNestScenarioTest : ScenarioTestBase() {

    init {
        test("the granted land activation makes a Tarmogoyf with its own mana cost") {
            val game = scenario().withPlayers()
                .withLandsOnBattlefield(1, "Forest", 2)
                .withCardOnBattlefield(1, "Island")
                .withCardAttachedTo(1, "Tarmogoyf Nest", "Island")
                .withCardInGraveyard(1, "Plains")
                .withCardInGraveyard(2, "Lightning Bolt")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val island = game.findPermanent("Island")!!
            val granted = cardRegistry.getCard("Tarmogoyf Nest")!!.script.staticAbilities
                .filterIsInstance<GrantActivatedAbility>().single().ability
            val ability = game.getLegalActions(1).mapNotNull { it.action as? ActivateAbility }
                .single { it.sourceId == island && it.abilityId == granted.id }
            game.execute(ability).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            val permanent = game.findPermanent("Tarmogoyf")!!
            game.state.projectedState.getPower(permanent) shouldBe 2
            game.state.projectedState.getToughness(permanent) shouldBe 3
            game.state.getEntity(permanent)!!.get<CardComponent>()!!.manaValue shouldBe 2
        }
    }
}
