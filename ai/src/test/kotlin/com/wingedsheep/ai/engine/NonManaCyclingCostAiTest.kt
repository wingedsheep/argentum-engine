package com.wingedsheep.ai.engine

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.CycleCard
import com.wingedsheep.engine.core.GameAction
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * "Cycling—Sacrifice a land" (Edge of Autumn) and "Cycling—Pay 2 life" (Street Wraith): the AI names the
 * land it gives up, spends a spare land on a spell that would do nothing, and doesn't cycle itself to death.
 */
class NonManaCyclingCostAiTest : ScenarioTestBase() {

    private fun TestGame.choice(): GameAction = AIPlayer.create(cardRegistry, player1Id, AiProfile.LIVE).chooseAction(state)

    private fun board(hand: String, forests: Int, life: Int = 20) = scenario().withPlayers()
        .withCardInHand(1, hand)
        .withCardInHand(1, "Vulshok Berserker")
        .withLandsOnBattlefield(1, "Forest", forests)
        .withLifeTotal(1, life)
        .apply { repeat(6) { withCardInLibrary(1, "Grizzly Bears").withCardInLibrary(1, "Forest").withCardInLibrary(2, "Grizzly Bears") } }
        .withActivePlayer(1)
        .inPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)

    init {
        test("flooded, it cycles the dead Edge of Autumn, sacrificing a Forest and not its creature land") {
            val game = board("Edge of Autumn", forests = 7).withCardOnBattlefield(1, "Treetop Village", tapped = true).build()
            val action = game.choice().shouldBeInstanceOf<CycleCard>()
            val land = action.costPayment!!.sacrificedPermanents.single()
            game.state.getEntity(land)?.get<CardComponent>()?.name shouldBe "Forest"
            game.execute(action).error shouldBe null
        }

        test("short on lands, it casts Edge of Autumn for the land instead of eating one") {
            board("Edge of Autumn", forests = 2).build().choice().shouldBeInstanceOf<CastSpell>()
        }

        test("on five lands it neither casts it for nothing nor gives up a land it still wants") {
            val choice = board("Edge of Autumn", forests = 5).build().choice()
            (choice is CastSpell || choice is CycleCard) shouldBe false
        }

        test("it cycles a stranded Street Wraith, but not for its last 2 life") {
            board("Street Wraith", forests = 0).build().choice().shouldBeInstanceOf<CycleCard>()
            (board("Street Wraith", forests = 0, life = 2).build().choice() is CycleCard) shouldBe false
        }
    }
}
