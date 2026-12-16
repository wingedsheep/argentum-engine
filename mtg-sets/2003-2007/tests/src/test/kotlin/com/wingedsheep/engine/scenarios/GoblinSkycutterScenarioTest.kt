package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.DamageComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe

/**
 * Goblin Skycutter — Sacrifice: 2 damage to target creature with flying; that creature loses flying
 * until end of turn.
 */
class GoblinSkycutterScenarioTest : ScenarioTestBase() {
    init {
        test("only fliers are legal; the flier takes 2 and loses flying") {
            val game = scenario()
                .withPlayers("First", "Second")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .withCardOnBattlefield(1, "Goblin Skycutter")
                .withCardOnBattlefield(2, "Air Elemental")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardInLibrary(1, "Mountain")
                .withCardInLibrary(2, "Island")
                .build()

            val skycutter = game.findPermanent("Goblin Skycutter")!!
            val ability = cardRegistry.getCard("Goblin Skycutter")!!.activatedAbilities.single().id
            val elemental = game.findPermanent("Air Elemental")!!
            val bears = game.findPermanent("Grizzly Bears")!!

            game.execute(
                ActivateAbility(game.player1Id, skycutter, ability, targets = listOf(ChosenTarget.Permanent(bears)))
            ).error.shouldNotBeNull()

            game.execute(
                ActivateAbility(game.player1Id, skycutter, ability, targets = listOf(ChosenTarget.Permanent(elemental)))
            ).error shouldBe null
            game.resolveStack()

            game.isInGraveyard(1, "Goblin Skycutter") shouldBe true
            game.isOnBattlefield("Air Elemental") shouldBe true
            game.state.getEntity(elemental)?.get<DamageComponent>()?.amount shouldBe 2
            game.state.projectedState.hasKeyword(elemental, Keyword.FLYING) shouldBe false
        }
    }
}
