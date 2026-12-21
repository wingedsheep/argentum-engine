package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.TurnFaceUp
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/**
 * Fortune Thief — damage that would reduce your life total to less than 1 reduces it to 1 instead.
 * Morph {R}{R}. Damage only (not life loss), and only while it's face up.
 */
class FortuneThiefScenarioTest : ScenarioTestBase() {
    init {
        test("lethal damage leaves its controller at 1 life") {
            val game = scenario()
                .withPlayers("First", "Second")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .withCardOnBattlefield(1, "Fortune Thief")
                .withCardInHand(1, "Lightning Bolt")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withLifeTotal(1, 3)
                .withCardInLibrary(1, "Mountain")
                .withCardInLibrary(2, "Mountain")
                .build()

            game.castSpellTargetingPlayer(1, "Lightning Bolt", 1).error shouldBe null
            game.resolveStack()

            game.state.gameOver shouldBe false
            game.getLifeTotal(1) shouldBe 1
        }

        test("losing life rather than taking damage goes below 1 as normal") {
            val game = scenario()
                .withPlayers("First", "Second")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .withCardOnBattlefield(1, "Fortune Thief")
                .withCardInHand(1, "Sign in Blood")
                .withLandsOnBattlefield(1, "Swamp", 2)
                .withLifeTotal(1, 2)
                .withCardInLibrary(1, "Swamp")
                .withCardInLibrary(1, "Swamp")
                .withCardInLibrary(1, "Swamp")
                .withCardInLibrary(2, "Swamp")
                .build()

            game.castSpellTargetingPlayer(1, "Sign in Blood", 1).error shouldBe null
            game.resolveStack()

            game.state.gameOver shouldBe true
            game.state.winnerId shouldBe game.player2Id
        }

        test("face down it has no ability, so lethal damage kills") {
            val game = scenario()
                .withPlayers("First", "Second")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .withCardInHand(1, "Fortune Thief")
                .withCardInHand(1, "Lightning Bolt")
                .withLandsOnBattlefield(1, "Mountain", 4)
                .withLifeTotal(1, 3)
                .withCardInLibrary(1, "Mountain")
                .withCardInLibrary(2, "Mountain")
                .build()

            val thief = game.findCardsInHand(1, "Fortune Thief").single()
            game.execute(CastSpell(game.player1Id, thief, castFaceDown = true)).error shouldBe null
            game.resolveStack()

            game.castSpellTargetingPlayer(1, "Lightning Bolt", 1).error shouldBe null
            game.resolveStack()

            game.state.gameOver shouldBe true
            game.state.winnerId shouldBe game.player2Id
        }

        test("turned face up for its morph cost, it protects again") {
            val game = scenario()
                .withPlayers("First", "Second")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .withCardInHand(1, "Fortune Thief")
                .withCardInHand(1, "Lightning Bolt")
                .withLandsOnBattlefield(1, "Mountain", 6)
                .withLifeTotal(1, 3)
                .withCardInLibrary(1, "Mountain")
                .withCardInLibrary(2, "Mountain")
                .build()

            val thief = game.findCardsInHand(1, "Fortune Thief").single()
            game.execute(CastSpell(game.player1Id, thief, castFaceDown = true)).error shouldBe null
            game.resolveStack()
            game.execute(TurnFaceUp(game.player1Id, thief)).error shouldBe null

            game.castSpellTargetingPlayer(1, "Lightning Bolt", 1).error shouldBe null
            game.resolveStack()

            game.state.gameOver shouldBe false
            game.getLifeTotal(1) shouldBe 1
        }
    }
}
