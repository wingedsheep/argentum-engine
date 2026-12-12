package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.PlayLand
import com.wingedsheep.engine.core.TurnFaceUp
import com.wingedsheep.engine.state.components.battlefield.SummoningSicknessComponent
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/** Zoetic Cavern — A land that can be cast face down as a creature, on top of the turn's land play. */
class ZoeticCavernScenarioTest : ScenarioTestBase() {

    private fun TestGame.cavernOffers(card: com.wingedsheep.sdk.model.EntityId) = getLegalActions(1)
        .filter { (it.action as? CastSpell)?.cardId == card || (it.action as? PlayLand)?.cardId == card }
        .map { it.actionType }

    init {
        test("cast face down it is a 2/2 that makes no mana; turned up it is a land that taps for {C}") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Zoetic Cavern")
                .withCardInHand(1, "Forest")
                .withLandsOnBattlefield(1, "Forest", 5)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val cavern = game.findCardsInHand(1, "Zoetic Cavern").single()
            val manaAbility = cardRegistry.getCard("Zoetic Cavern")!!.activatedAbilities.single().id
            fun tapForMana() = game.execute(ActivateAbility(game.player1Id, cavern, manaAbility))

            game.execute(CastSpell(game.player1Id, cavern, castFaceDown = true)).error shouldBe null
            game.resolveStack()
            game.state.projectedState.isCreature(cavern) shouldBe true
            game.state.projectedState.getPower(cavern) shouldBe 2
            game.state.projectedState.hasType(cavern, "LAND") shouldBe false
            tapForMana().error shouldNotBe null

            // The face-down cast didn't use the turn's land play.
            game.execute(PlayLand(game.player1Id, game.findCardsInHand(1, "Forest").single())).error shouldBe null

            game.execute(TurnFaceUp(game.player1Id, cavern)).error shouldBe null
            game.state.projectedState.isCreature(cavern) shouldBe false
            game.state.projectedState.hasType(cavern, "LAND") shouldBe true
            tapForMana().error shouldBe null
            game.state.getEntity(game.player1Id)?.get<ManaPoolComponent>()?.colorless shouldBe 1
        }

        test("from hand it is played or cast face down, never cast face up, even under a cost tax") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Zoetic Cavern")
                .withCardOnBattlefield(2, "Thorn of Amethyst")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val cavern = game.findCardsInHand(1, "Zoetic Cavern").single()
            game.cavernOffers(cavern) shouldContainExactlyInAnyOrder listOf("PlayLand", "CastFaceDown")
        }

        test("a face-up cast is refused even when its empty cost could be paid") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Zoetic Cavern")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val cavern = game.findCardsInHand(1, "Zoetic Cavern").single()
            game.execute(CastSpell(game.player1Id, cavern)).error shouldBe "A land can't be cast"
        }

        test("face down and able to tap, it still can't help pay to turn itself up") {
            fun turnUpWithForests(forests: Int): Pair<TestGame, String?> {
                val game = scenario().withPlayers()
                    .withCardInHand(1, "Zoetic Cavern")
                    .withLandsOnBattlefield(1, "Forest", 3 + forests)
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()
                val cavern = game.findCardsInHand(1, "Zoetic Cavern").single()
                game.execute(CastSpell(game.player1Id, cavern, castFaceDown = true)).error shouldBe null
                game.resolveStack()
                game.state = game.state.updateEntity(cavern) { it.without<SummoningSicknessComponent>() }
                return game to game.execute(TurnFaceUp(game.player1Id, cavern)).error
            }
            turnUpWithForests(1).second shouldNotBe null
            turnUpWithForests(2).second shouldBe null
        }
    }
}
