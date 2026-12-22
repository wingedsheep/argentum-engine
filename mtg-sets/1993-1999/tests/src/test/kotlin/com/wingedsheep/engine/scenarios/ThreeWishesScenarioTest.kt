package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class ThreeWishesScenarioTest : ScenarioTestBase() {
    init {
        test("only unplayed cards go to the graveyard and the permission ends before upkeep priority") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Three Wishes")
                .withLandsOnBattlefield(1, "Island", 3)
                .withCardInLibrary(1, "Ornithopter")
                .withCardInLibrary(1, "Island")
                .withCardInLibrary(1, "Counterspell")
                .withCardInLibrary(1, "Swamp")
                .withCardInLibrary(2, "Forest")
                .build()
            game.castSpell(1, "Three Wishes").error shouldBe null
            game.resolveStack()
            val cards = game.state.getExile(game.player1Id)
            cards.size shouldBe 3
            cards.all { game.state.getEntity(it)!!.has<FaceDownComponent>() } shouldBe true
            game.castSpellFromExile(1, "Ornithopter").error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Ornithopter") shouldBe true

            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.state.mayPlayPermissions.isNotEmpty() shouldBe true
            game.passUntilPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.state.mayPlayPermissions.isEmpty() shouldBe true
            game.isInExile(1, "Counterspell") shouldBe true
            game.resolveStack()
            game.isInGraveyard(1, "Counterspell") shouldBe true
            game.isInGraveyard(1, "Island") shouldBe true
            game.isOnBattlefield("Ornithopter") shouldBe true
        }
    }
}
