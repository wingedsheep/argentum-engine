package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.AlternativeCostType
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.state.components.identity.CommanderComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Zone
import io.kotest.matchers.shouldBe

class VisionsOfGloryScenarioTest : ScenarioTestBase() {
    init {
        test("flashback uses the greatest commander value across zones") {
            val game = scenario().withPlayers()
                .withCardInGraveyard(1, "Visions of Glory")
                .withCardInCommandZone(1, "Hill Giant")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Plains", 6)
                .build()
            val commander = game.state.getZone(ZoneKey(game.player1Id, Zone.COMMAND)).single()
            val partner = game.findPermanent("Grizzly Bears")!!
            game.state = game.state.updateEntity(commander) { it.with(CommanderComponent(game.player1Id)) }
                .updateEntity(partner) { it.with(CommanderComponent(game.player1Id)) }
            game.execute(CastSpell(
                playerId = game.player1Id,
                cardId = game.findCardsInGraveyard(1, "Visions of Glory").single(),
                useAlternativeCost = true,
                alternativeCostType = AlternativeCostType.FLASHBACK
            )).error shouldBe null
            game.resolveStack()
            game.isInExile(1, "Visions of Glory") shouldBe true
            game.state.getBattlefield().count { game.state.projectedState.hasSubtype(it, "Human") } shouldBe 1
        }
    }
}
