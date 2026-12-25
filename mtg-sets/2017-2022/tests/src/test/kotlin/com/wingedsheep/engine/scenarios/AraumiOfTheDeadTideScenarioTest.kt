package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.matchers.shouldBe

class AraumiOfTheDeadTideScenarioTest : ScenarioTestBase() {
    init {
        test("paying one graveyard card grants encore for the target’s own mana cost") {
            val game = scenario()
                .withPlayers()
                .withCardOnBattlefield(1, "Araumi of the Dead Tide")
                .withCardInGraveyard(1, "Grizzly Bears")
                .withCardInGraveyard(1, "Plains")
                .withLandsOnBattlefield(1, "Forest", 2)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val source = game.findPermanent("Araumi of the Dead Tide")!!
            val bear = game.findCardsInGraveyard(1, "Grizzly Bears").single()
            val plains = game.findCardsInGraveyard(1, "Plains").single()
            val ability = cardRegistry.requireCard("Araumi of the Dead Tide").script.activatedAbilities.single()
            game.execute(ActivateAbility(
                game.player1Id, source, ability.id,
                targets = listOf(ChosenTarget.Card(bear, game.player1Id, Zone.GRAVEYARD)),
                costPayment = AdditionalCostPayment(exiledCards = listOf(plains)),
            )).error shouldBe null
            game.resolveStack()
            game.state.getExile(game.player1Id) shouldBe listOf(plains)
            val grant = game.state.grantedActivatedAbilities.single { it.entityId == bear }
            game.execute(ActivateAbility(game.player1Id, bear, grant.ability.id)).error shouldBe null
            game.resolveStack()
            game.state.getExile(game.player1Id).contains(bear) shouldBe true
            val copy = game.findPermanent("Grizzly Bears")!!
            game.state.projectedState.hasKeyword(copy, Keyword.HASTE) shouldBe true
        }
    }
}
