package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.dom.cards.SorcerersWand
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import io.kotest.matchers.shouldBe

class SorcerersWandScenarioTest : ScenarioTestBase() {
    init {
        val granted = SorcerersWand.staticAbilities.filterIsInstance<GrantActivatedAbility>().single().ability
        for ((creature, damage) in listOf("Grizzly Bears" to 1, "Prodigal Sorcerer" to 2)) {
            test("the granted ability checks $creature for the Wizard subtype") {
                val game = scenario()
                    .withPlayers("Alice", "Bob")
                    .withCardOnBattlefield(1, creature, summoningSickness = false)
                    .withCardAttachedTo(1, "Sorcerer's Wand", creature)
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val source = game.findPermanent(creature)!!
                val targets = listOf(ChosenTarget.Player(game.player2Id))
                game.execute(ActivateAbility(game.player1Id, source, granted.id, targets)).error shouldBe null
                game.resolveStack()
                game.getLifeTotal(2) shouldBe 20 - damage
            }
        }
    }
}
