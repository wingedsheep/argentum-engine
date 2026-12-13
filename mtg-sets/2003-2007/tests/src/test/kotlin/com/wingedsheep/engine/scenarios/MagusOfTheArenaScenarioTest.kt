package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Magus of the Arena — "{3}, {T}: Tap target creature you control and target creature of an
 * opponent's choice they control. Those creatures fight each other."
 */
class MagusOfTheArenaScenarioTest : ScenarioTestBase() {

    private fun board() = scenario()
        .withPlayers("Alice", "Bob")
        .withCardOnBattlefield(1, "Magus of the Arena", summoningSickness = false)
        .withCardOnBattlefield(1, "Hill Giant")
        .withCardOnBattlefield(2, "Grizzly Bears")
        .withCardOnBattlefield(2, "Craw Wurm")
        .withLandsOnBattlefield(1, "Mountain", 3)
        .withCardInHand(2, "Lightning Bolt")
        .withLandsOnBattlefield(2, "Mountain", 1)
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    private fun TestGame.activate(): ChooseTargetsDecision {
        val ability = cardRegistry.getCard("Magus of the Arena")!!.activatedAbilities.single()
        execute(
            ActivateAbility(
                player1Id, findPermanent("Magus of the Arena")!!, ability.id,
                targets = listOf(ChosenTarget.Permanent(findPermanent("Hill Giant")!!))
            )
        ).error shouldBe null
        return getPendingDecision().shouldBeInstanceOf<ChooseTargetsDecision>()
    }

    init {
        test("the opponent answers with one of their creatures, both tap and they fight") {
            val game = board()
            val question = game.activate()
            question.playerId shouldBe game.player2Id
            question.legalTargets[0]!!.toSet() shouldBe
                setOf(game.findPermanent("Grizzly Bears")!!, game.findPermanent("Craw Wurm")!!)
            question.context.effectHint shouldBe "Alice targets Hill Giant"

            val giant = game.findPermanent("Hill Giant")!!
            game.selectTargets(listOf(game.findPermanent("Grizzly Bears")!!))
            game.resolveStack()

            game.isOnBattlefield("Grizzly Bears") shouldBe false
            game.isOnBattlefield("Hill Giant") shouldBe true
            game.state.isTapped(giant) shouldBe true
            game.state.damageOn(giant) shouldBe 2
        }

        test("with one target gone the other is still tapped, but nothing fights") {
            val game = board()
            game.activate()
            val wurm = game.findPermanent("Craw Wurm")!!
            game.selectTargets(listOf(wurm))
            game.passPriority()
            game.castSpell(2, "Lightning Bolt", game.findPermanent("Hill Giant")!!).error shouldBe null
            game.resolveStack()

            game.isOnBattlefield("Hill Giant") shouldBe false
            game.state.isTapped(wurm) shouldBe true
            game.state.damageOn(wurm) shouldBe 0
        }
    }

    private fun com.wingedsheep.engine.state.GameState.isTapped(id: com.wingedsheep.sdk.model.EntityId) =
        getEntity(id)!!.has<com.wingedsheep.engine.state.components.battlefield.TappedComponent>()

    private fun com.wingedsheep.engine.state.GameState.damageOn(id: com.wingedsheep.sdk.model.EntityId) =
        getEntity(id)!!.get<com.wingedsheep.engine.state.components.battlefield.DamageComponent>()?.amount ?: 0
}
