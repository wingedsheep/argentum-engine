package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.state.components.battlefield.AttachedToComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import io.kotest.matchers.shouldBe

class HakimLoreweaverScenarioTest : ScenarioTestBase() {
    init {
        fun upkeepBoard(aura: String) = scenario().withPlayers()
            .withCardOnBattlefield(1, "Hakim, Loreweaver")
            .withCardInGraveyard(1, aura)
            .withLandsOnBattlefield(1, "Island", 2)
            .withActivePlayer(1)
            .inPhase(Phase.BEGINNING, Step.UPKEEP)
            .build()

        fun returnAura(game: TestGame, aura: String) {
            val card = game.findCardsInGraveyard(1, aura).single()
            game.execute(
                ActivateAbility(
                    playerId = game.player1Id,
                    sourceId = game.findPermanent("Hakim, Loreweaver")!!,
                    abilityId = cardRegistry.getCard("Hakim, Loreweaver")!!.script.activatedAbilities[0].id,
                    targets = listOf(ChosenTarget.Card(card, game.player1Id, Zone.GRAVEYARD))
                )
            ).error shouldBe null
            game.resolveStack()
        }

        test("returns an Aura from the graveyard attached to Hakim without asking for a host") {
            val game = upkeepBoard("Holy Strength")
            returnAura(game, "Holy Strength")
            game.state.pendingDecision shouldBe null
            val hakim = game.findPermanent("Hakim, Loreweaver")!!
            val aura = game.findPermanent("Holy Strength")!!
            game.state.getEntity(aura)!!.get<AttachedToComponent>()!!.targetId shouldBe hakim
            game.state.projectedState.getPower(hakim) shouldBe 3
        }

        test("an Aura that can't legally enchant Hakim stays in the graveyard") {
            val game = upkeepBoard("Wild Growth")
            returnAura(game, "Wild Growth")
            game.isInGraveyard(1, "Wild Growth") shouldBe true
            game.state.getZone(ZoneKey(game.player1Id, Zone.BATTLEFIELD)).size shouldBe 3
        }
    }
}
