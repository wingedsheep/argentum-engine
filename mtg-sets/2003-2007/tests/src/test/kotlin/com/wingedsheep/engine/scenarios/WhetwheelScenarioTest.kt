package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.TurnFaceUp
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Whetwheel — a noncreature artifact with morph. Face down it is a 2/2 with no abilities; turned
 * face up it is an artifact again, and its `{X}{X}` cost charges two mana per card milled.
 */
class WhetwheelScenarioTest : ScenarioTestBase() {

    init {
        test("cast face down, turned up for {3}, it is a noncreature artifact that taps at once: X=2 costs four and mills two") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Whetwheel")
                .withLandsOnBattlefield(1, "Island", 10)
                .apply { repeat(5) { withCardInLibrary(2, "Island") } }
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val wheel = game.findCardsInHand(1, "Whetwheel").single()
            val abilityId = cardRegistry.getCard("Whetwheel")!!.activatedAbilities.single().id
            fun mill(x: Int) = game.execute(
                ActivateAbility(game.player1Id, wheel, abilityId, listOf(ChosenTarget.Player(game.player2Id)), xValue = x)
            )

            game.execute(CastSpell(game.player1Id, wheel, castFaceDown = true)).error shouldBe null
            game.resolveStack()
            game.state.projectedState.isCreature(wheel) shouldBe true
            game.state.projectedState.getPower(wheel) shouldBe 2
            game.state.projectedState.hasType(wheel, "ARTIFACT") shouldBe false
            mill(0).error shouldNotBe null // face down it has no abilities

            game.execute(TurnFaceUp(game.player1Id, wheel)).error shouldBe null
            game.state.projectedState.isCreature(wheel) shouldBe false
            game.state.projectedState.hasType(wheel, "ARTIFACT") shouldBe true

            // Four Islands remain untapped: X=3 would cost six, X=2 costs exactly four.
            mill(3).error shouldNotBe null
            val libraryBefore = game.librarySize(2)
            val graveyardBefore = game.graveyardSize(2)
            mill(2).error shouldBe null
            game.resolveStack()

            game.librarySize(2) shouldBe libraryBefore - 2
            game.graveyardSize(2) shouldBe graveyardBefore + 2
        }
    }
}
