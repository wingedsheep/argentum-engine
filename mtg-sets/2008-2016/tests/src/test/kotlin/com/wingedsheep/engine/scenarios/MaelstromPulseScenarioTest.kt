package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.engine.state.components.identity.RoomComponent
import com.wingedsheep.engine.state.components.identity.RoomFace
import com.wingedsheep.engine.state.components.identity.RoomFaceId
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/** Maelstrom Pulse — "Destroy target nonland permanent and all other permanents with the same name as that permanent." */
class MaelstromPulseScenarioTest : ScenarioTestBase() {
    private fun board(vararg theirs: String): TestGame {
        val builder = scenario().withPlayers("Caster", "Opponent")
            .withCardInHand(1, "Maelstrom Pulse")
            .withLandsOnBattlefield(1, "Swamp", 2)
            .withLandsOnBattlefield(1, "Forest", 1)
            .withCardOnBattlefield(1, "Savannah Lions")
            .withCardInLibrary(1, "Swamp").withCardInLibrary(2, "Swamp")
        theirs.forEach { builder.withCardOnBattlefield(2, it) }
        return builder.withActivePlayer(1).inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN).build()
    }

    init {
        test("destroys the target and every copy of it, whoever controls them") {
            val game = board("Savannah Lions", "Savannah Lions", "Grizzly Bears")
            game.castSpell(1, "Maelstrom Pulse", game.findPermanents("Savannah Lions").last()).error shouldBe null
            game.resolveStack()

            game.isOnBattlefield("Savannah Lions") shouldBe false
            game.isOnBattlefield("Grizzly Bears") shouldBe true
        }

        test("destroys a nameless face-down target, and no other face-down creature") {
            val game = board("Grizzly Bears", "Grizzly Bears")
            val (target, other) = game.findPermanents("Grizzly Bears")
            listOf(target, other).forEach { id -> game.state = game.state.updateEntity(id) { it.with(FaceDownComponent) } }

            game.castSpell(1, "Maelstrom Pulse", target).error shouldBe null
            game.resolveStack()

            game.isInGraveyard(2, "Grizzly Bears") shouldBe true
            (other in game.state.getBattlefield()) shouldBe true
            (target in game.state.getBattlefield()) shouldBe false
            game.isOnBattlefield("Savannah Lions") shouldBe true
        }

        test("destroys a Room with both doors locked, which has no name") {
            val room = "Unholy Annex // Ritual Chamber"
            val game = board(room, "Savannah Lions")
            val target = game.findPermanent(room)!!
            val faces = listOf("Unholy Annex", "Ritual Chamber")
                .map { RoomFace(RoomFaceId(it), it, ManaCost.ZERO) }
            game.state = game.state.updateEntity(target) { it.with(RoomComponent(faces, emptySet())) }

            game.castSpell(1, "Maelstrom Pulse", target).error shouldBe null
            game.resolveStack()

            game.isInGraveyard(2, room) shouldBe true
            game.isOnBattlefield("Savannah Lions") shouldBe true
        }
    }
}
