package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.core.TurnFaceUp
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Vesuvan Shapeshifter (TSP #90) — "As this creature enters or is turned face up, you may choose
 * another creature on the battlefield. If you do, until this creature is turned face down, it
 * becomes a copy of that creature, except it has 'At the beginning of your upkeep, you may turn this
 * creature face down.' Morph {1}{U}"
 */
class VesuvanShapeshifterScenarioTest : ScenarioTestBase() {

    init {
        fun board() = scenario().withPlayers()
            .withCardInHand(1, "Vesuvan Shapeshifter")
            .withCardOnBattlefield(2, "Grizzly Bears")
            .withCardOnBattlefield(2, "Defender of the Order")
            .withLandsOnBattlefield(1, "Island", 10)
            .withCardInLibrary(1, "Island").withCardInLibrary(2, "Island")
            .withActivePlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            .build()

        fun TestGame.name(id: EntityId) = state.getEntity(id)!!.get<CardComponent>()!!.name
        fun TestGame.faceDown(id: EntityId) = state.getEntity(id)!!.has<FaceDownComponent>()
        fun TestGame.size(id: EntityId) =
            state.projectedState.getPower(id) to state.projectedState.getToughness(id)

        fun TestGame.copy(name: String) {
            val question = getPendingDecision().shouldBeInstanceOf<SelectCardsDecision>()
            val choice = findPermanent(name)!!
            question.options shouldContain choice
            submitDecision(com.wingedsheep.engine.core.CardsSelectedResponse(question.id, listOf(choice))).error shouldBe null
        }

        test("cast face up, it enters as a copy; at upkeep it may turn face down and then turn up as a new copy") {
            val game = board()
            val shifter = game.findCardsInHand(1, "Vesuvan Shapeshifter").single()
            game.castSpell(1, "Vesuvan Shapeshifter").error shouldBe null
            game.resolveStack()
            game.copy("Grizzly Bears")
            game.name(shifter) shouldBe "Grizzly Bears"
            game.size(shifter) shouldBe (2 to 2)

            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.passUntilPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.state.activePlayerId shouldBe game.player1Id
            game.resolveStack()
            game.getPendingDecision().shouldBeInstanceOf<YesNoDecision>()
            game.answerYesNo(true)
            game.faceDown(shifter) shouldBe true
            withClue("the copy ended: face down, it is the Shapeshifter") {
                game.name(shifter) shouldBe "Vesuvan Shapeshifter"
            }

            game.execute(TurnFaceUp(game.player1Id, shifter)).error shouldBe null
            game.copy("Defender of the Order")
            game.name(shifter) shouldBe "Defender of the Order"
            withClue("turned face up as Defender of the Order, its turned-face-up trigger fires") {
                game.resolveStack()
                game.size(shifter) shouldBe (2 to 6)
            }
        }

        test("cast face down, it chooses nothing until turned face up, and copies without entering") {
            val game = board()
            val shifter = game.findCardsInHand(1, "Vesuvan Shapeshifter").single()
            game.execute(CastSpell(game.player1Id, shifter, castFaceDown = true)).error shouldBe null
            game.resolveStack()
            game.getPendingDecision().shouldBeNull()
            game.size(shifter) shouldBe (2 to 2)

            game.execute(TurnFaceUp(game.player1Id, shifter)).error shouldBe null
            game.copy("Grizzly Bears")
            game.name(shifter) shouldBe "Grizzly Bears"
            game.state.getBattlefield() shouldContain shifter
            withClue("the player who turned it up keeps priority") {
                game.state.priorityPlayerId shouldBe game.player1Id
            }
        }
    }
}
