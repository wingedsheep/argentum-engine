package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe

/**
 * Mercy Killing (SHM #231, {2}{G/W} Instant).
 *
 *   Target creature's controller sacrifices it, then creates X 1/1 green and white Elf Warrior
 *   creature tokens, where X is that creature's power.
 *
 * Pins the two last-known-information reads: X is the power the creature had on the battlefield
 * (an until-end-of-turn pump counts, though the card in the graveyard is back to base power), and
 * the tokens go to the sacrificing controller rather than to the caster.
 */
class MercyKillingScenarioTest : ScenarioTestBase() {

    init {
        test("an opponent's pumped creature: X is its power on the battlefield and the tokens are theirs") {
            val game = scenario()
                .withPlayers("Caster", "Opponent")
                .withCardInHand(1, "Giant Growth")
                .withCardInHand(1, "Mercy Killing")
                .withCardOnBattlefield(2, "Hill Giant")
                .withLandsOnBattlefield(1, "Forest", 4)
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(2, "Forest")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val giant = game.findPermanent("Hill Giant")!!
            game.castSpell(1, "Giant Growth", giant).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(giant) shouldBe 6

            game.castSpell(1, "Mercy Killing", giant).error shouldBe null
            game.resolveStack()

            game.isInGraveyard(2, "Hill Giant") shouldBe true
            val tokens = game.findPermanents("Elf Warrior Token")
            withClue("six tokens for the Giant's pumped power of 6, not its base 3") {
                tokens shouldHaveSize 6
            }
            val projected = game.state.projectedState
            tokens.forEach { token ->
                withClue("the tokens go to the player who sacrificed, not the caster") {
                    projected.getController(token) shouldBe game.player2Id
                }
                projected.getPower(token) shouldBe 1
                projected.getToughness(token) shouldBe 1
                projected.getColors(token) shouldBe setOf(Color.GREEN.name, Color.WHITE.name)
                projected.getSubtypes(token) shouldBe setOf("Elf", "Warrior")
            }
        }

        test("on your own creature the tokens are yours") {
            val game = scenario()
                .withPlayers("Caster", "Opponent")
                .withCardInHand(1, "Mercy Killing")
                .withCardOnBattlefield(1, "Hill Giant")
                .withLandsOnBattlefield(1, "Plains", 3)
                .withCardInLibrary(1, "Plains")
                .withCardInLibrary(2, "Plains")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Mercy Killing", game.findPermanent("Hill Giant")!!).error shouldBe null
            game.resolveStack()

            game.isInGraveyard(1, "Hill Giant") shouldBe true
            val tokens = game.findPermanents("Elf Warrior Token")
            tokens shouldHaveSize 3
            tokens.forEach { game.state.projectedState.getController(it) shouldBe game.player1Id }
        }

        test("a 0-power creature is sacrificed for no tokens") {
            val game = scenario()
                .withPlayers("Caster", "Opponent")
                .withCardInHand(1, "Mercy Killing")
                .withCardOnBattlefield(2, "Ornithopter")
                .withLandsOnBattlefield(1, "Forest", 3)
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(2, "Forest")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Mercy Killing", game.findPermanent("Ornithopter")!!).error shouldBe null
            game.resolveStack()

            game.isInGraveyard(2, "Ornithopter") shouldBe true
            game.findPermanents("Elf Warrior Token") shouldHaveSize 0
        }
    }
}
