package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/** Sever the Bloodline — "Exile target creature and all other creatures with the same name as that creature." */
class SeverTheBloodlineScenarioTest : ScenarioTestBase() {
    private fun board(vararg theirs: String): TestGame {
        val builder = scenario().withPlayers("Caster", "Opponent")
            .withCardInHand(1, "Sever the Bloodline")
            .withLandsOnBattlefield(1, "Swamp", 4)
            .withCardOnBattlefield(1, "Savannah Lions")
            .withCardInLibrary(1, "Swamp").withCardInLibrary(2, "Swamp")
        theirs.forEach { builder.withCardOnBattlefield(2, it) }
        return builder.withActivePlayer(1).inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN).build()
    }

    init {
        test("exiles the target and every copy of it, whoever controls them") {
            val game = board("Savannah Lions", "Savannah Lions", "Grizzly Bears")
            game.castSpell(1, "Sever the Bloodline", game.findPermanents("Savannah Lions").last()).error shouldBe null
            game.resolveStack()

            game.isOnBattlefield("Savannah Lions") shouldBe false
            game.isOnBattlefield("Grizzly Bears") shouldBe true
        }

        test("exiles a nameless face-down target, and no other face-down creature") {
            val game = board("Grizzly Bears", "Grizzly Bears")
            val (target, other) = game.findPermanents("Grizzly Bears")
            listOf(target, other).forEach { id -> game.state = game.state.updateEntity(id) { it.with(FaceDownComponent) } }

            game.castSpell(1, "Sever the Bloodline", target).error shouldBe null
            game.resolveStack()

            game.isInExile(2, "Grizzly Bears") shouldBe true
            (other in game.state.getBattlefield()) shouldBe true
            (target in game.state.getBattlefield()) shouldBe false
            game.isOnBattlefield("Savannah Lions") shouldBe true
        }
    }
}
