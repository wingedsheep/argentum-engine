package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.brc.cards.ScavengedBrawler
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class ScavengedBrawlerScenarioTest : ScenarioTestBase() {
    init {
        test("the graveyard ability adds four distinct keyword counters and four power") {
            val game = scenario().withPlayers()
                .withCardInGraveyard(1, "Scavenged Brawler")
                .withLandsOnBattlefield(1, "Island", 5)
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val card = game.findCardsInGraveyard(1, "Scavenged Brawler").single()
            val bears = game.findPermanent("Grizzly Bears")!!
            val target = ChosenTarget.Permanent(bears)
            game.execute(ActivateAbility(game.player1Id, card, ScavengedBrawler.activatedAbilities.single().id, listOf(target))).error shouldBe null
            game.resolveStack()
            game.isInExile(1, "Scavenged Brawler") shouldBe true
            game.state.projectedState.getPower(bears) shouldBe 6
            for (keyword in listOf(Keyword.FLYING, Keyword.VIGILANCE, Keyword.TRAMPLE, Keyword.LIFELINK)) {
                game.state.projectedState.hasKeyword(bears, keyword) shouldBe true
            }
        }
    }
}
