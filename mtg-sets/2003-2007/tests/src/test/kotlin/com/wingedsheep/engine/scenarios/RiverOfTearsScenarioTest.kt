package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.PlayLand
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.fut.cards.RiverOfTears
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/**
 * River of Tears (FUT #179) — Land.
 *   {T}: Add {U}. If you played a land this turn, add {B} instead.
 *
 * Pins the colour switch: {U} before this turn's land play, {B} after it — and that the ability stays
 * a mana ability (the mana lands in the pool without anything going on the stack).
 */
class RiverOfTearsScenarioTest : ScenarioTestBase() {

    private val tap = RiverOfTears.activatedAbilities.single().id

    init {
        fun board() = scenario().withPlayers("Player1", "Player2")
            .withCardOnBattlefield(1, "River of Tears")
            .withCardInHand(1, "Swamp")
            .withCardInLibrary(1, "Swamp")
            .withCardInLibrary(2, "Swamp")
            .withActivePlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            .build()

        fun TestGame.pool(): ManaPoolComponent =
            state.getEntity(player1Id)?.get<ManaPoolComponent>() ?: ManaPoolComponent()

        fun TestGame.tapRiver() =
            execute(ActivateAbility(player1Id, findPermanent("River of Tears")!!, tap))

        test("adds {U} when you haven't played a land this turn") {
            val game = board()
            game.tapRiver().error shouldBe null
            game.state.stack.isEmpty() shouldBe true
            game.pool().blue shouldBe 1
            game.pool().black shouldBe 0
        }

        test("adds {B} instead once you've played a land this turn") {
            val game = board()
            game.execute(PlayLand(game.player1Id, game.findCardsInHand(1, "Swamp").single())).error shouldBe null
            game.tapRiver().error shouldBe null
            game.state.stack.isEmpty() shouldBe true
            game.pool().black shouldBe 1
            game.pool().blue shouldBe 0
        }
    }
}
