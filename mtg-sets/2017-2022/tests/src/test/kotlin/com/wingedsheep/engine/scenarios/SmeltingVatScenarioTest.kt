package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.brc.cards.SmeltingVat
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.matchers.shouldBe

class SmeltingVatScenarioTest : ScenarioTestBase() {
    init {
        test("the sacrificed artifact pays for a pair of smaller artifacts") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Smelting Vat")
                .withCardOnBattlefield(1, "Mind Stone")
                .withLandsOnBattlefield(1, "Island", 1)
                .withCardInLibrary(1, "Sol Ring")
                .withCardInLibrary(1, "Bonesplitter")
                .withCardInLibrary(1, "Grizzly Bears")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val vat = game.findPermanent("Smelting Vat")!!
            val stone = game.findPermanent("Mind Stone")!!
            val cards = game.findCardsInLibrary(1, "Sol Ring") + game.findCardsInLibrary(1, "Bonesplitter")
            val payment = AdditionalCostPayment(sacrificedPermanents = listOf(stone))
            game.execute(ActivateAbility(game.player1Id, vat, SmeltingVat.activatedAbilities.single().id, costPayment = payment)).error shouldBe null
            game.resolveStack()
            game.selectCards(cards).error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Sol Ring") shouldBe true
            game.isOnBattlefield("Bonesplitter") shouldBe true
            game.librarySize(1) shouldBe 1
        }
    }
}
