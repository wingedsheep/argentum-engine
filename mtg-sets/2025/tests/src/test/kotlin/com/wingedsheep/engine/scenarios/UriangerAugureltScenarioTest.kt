package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class UriangerAugureltScenarioTest : ScenarioTestBase() {
    init {
        test("The linked face-down card costs two less after Play Arcanum resolves") {
            val game = scenario()
                .withPlayers("Alice", "Bob")
                .withCardOnBattlefield(1, "Urianger Augurelt")
                .withLandsOnBattlefield(1, "Island", 1)
                .withCardInLibrary(1, "Wind Drake")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val source = game.findPermanent("Urianger Augurelt")!!
            val abilities = cardRegistry.requireCard("Urianger Augurelt").activatedAbilities
            game.execute(ActivateAbility(game.player1Id, source, abilities[0].id)).error shouldBe null
            game.resolveStack()
            val drake = game.findCardsInLibrary(1, "Wind Drake").single()
            game.selectCards(listOf(drake)).error shouldBe null
            game.resolveStack()
            game.isInExile(1, "Wind Drake") shouldBe true
            game.state = game.state.updateEntity(source) { it.without<TappedComponent>() }
            game.execute(ActivateAbility(game.player1Id, source, abilities[1].id)).error shouldBe null
            game.resolveStack()
            game.castSpellFromExile(1, "Wind Drake").error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Wind Drake") shouldBe true
            game.getLifeTotal(1) shouldBe 22
        }
    }
}
