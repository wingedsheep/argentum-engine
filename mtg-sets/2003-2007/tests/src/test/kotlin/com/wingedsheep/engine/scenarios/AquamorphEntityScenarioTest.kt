package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.core.TurnFaceUp
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Aquamorph Entity (PLC #33) — "As this creature enters or is turned face up, it becomes your choice
 * of 5/1 or 1/5. Morph {2}{U}"
 */
class AquamorphEntityScenarioTest : ScenarioTestBase() {

    init {
        fun board(vararg hand: String, islands: Int = 10) = scenario().withPlayers()
            .apply { hand.forEach { withCardInHand(1, it) } }
            .withCardOnBattlefield(1, "Grizzly Bears")
            .withLandsOnBattlefield(1, "Island", islands)
            .withCardInLibrary(1, "Island").withCardInLibrary(2, "Island")
            .withActivePlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            .build()

        fun TestGame.size(id: EntityId) =
            state.projectedState.getPower(id) to state.projectedState.getToughness(id)

        fun TestGame.choose(size: String) {
            val question = getPendingDecision().shouldBeInstanceOf<ChooseOptionDecision>()
            question.playerId shouldBe player1Id
            submitDecision(OptionChosenResponse(question.id, question.options.indexOf(size))).error shouldBe null
        }

        test("cast face up, it is asked as it enters") {
            val game = board("Aquamorph Entity")
            val entity = game.findCardsInHand(1, "Aquamorph Entity").single()
            game.castSpell(1, "Aquamorph Entity").error shouldBe null
            game.resolveStack()
            game.choose("5/1")
            game.size(entity) shouldBe (5 to 1)
        }

        test("cast face down, it is asked only as its morph cost turns it face up, without using the stack") {
            val game = board("Aquamorph Entity")
            val entity = game.findCardsInHand(1, "Aquamorph Entity").single()
            game.execute(CastSpell(game.player1Id, entity, castFaceDown = true)).error shouldBe null
            game.resolveStack()
            withClue("entering face down asks nothing (CR 708.2)") { game.getPendingDecision().shouldBeNull() }
            game.size(entity) shouldBe (2 to 2)

            game.execute(TurnFaceUp(game.player1Id, entity)).error shouldBe null
            game.choose("1/5")
            game.size(entity) shouldBe (1 to 5)
            game.state.stack.isEmpty() shouldBe true
            withClue("the player who turned it up keeps priority") {
                game.state.priorityPlayerId shouldBe game.player1Id
            }
        }

        test("a creature that becomes a copy of it has the size chosen as it was turned face up") {
            val game = board("Aquamorph Entity", "Mirrorweave")
            val entity = game.findCardsInHand(1, "Aquamorph Entity").single()
            val bears = game.findPermanent("Grizzly Bears")!!
            game.execute(CastSpell(game.player1Id, entity, castFaceDown = true)).error shouldBe null
            game.resolveStack()
            game.execute(TurnFaceUp(game.player1Id, entity)).error shouldBe null
            game.choose("5/1")

            game.castSpell(1, "Mirrorweave", entity).error shouldBe null
            game.resolveStack()
            game.getPendingDecision().shouldBeNull()
            game.size(bears) shouldBe (5 to 1)
        }
    }
}
