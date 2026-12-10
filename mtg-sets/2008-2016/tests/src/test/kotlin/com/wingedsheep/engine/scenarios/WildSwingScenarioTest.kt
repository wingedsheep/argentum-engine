package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.engine.support.ScenarioTestBase.TestGame
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Wild Swing (SHM #108) — "Choose three target nonenchantment permanents. Destroy one of them at
 * random."
 *
 * Exactly one of the three is destroyed; enchantments can't be chosen; and the random pick draws
 * only from targets still legal on resolution, so with two of them gone the third is destroyed.
 */
class WildSwingScenarioTest : ScenarioTestBase() {

    init {
        context("Wild Swing") {

            fun board() = scenario()
                .withPlayers("Alice", "Bob")
                .withCardInHand(1, "Wild Swing")
                .withCardInHand(1, "Shock")
                .withCardInHand(1, "Shock")
                .withLandsOnBattlefield(1, "Mountain", 8)
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardOnBattlefield(2, "Llanowar Elves")
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardOnBattlefield(1, "Glorious Anthem")
                .withCardInLibrary(1, "Mountain")
                .withCardInLibrary(2, "Forest")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            fun TestGame.castWildSwing(vararg names: String) = execute(
                CastSpell(
                    player1Id,
                    findCardsInHand(1, "Wild Swing").single(),
                    names.map { ChosenTarget.Permanent(findPermanent(it)!!) }
                )
            )

            val creatures = listOf("Grizzly Bears", "Llanowar Elves", "Hill Giant")

            test("exactly one of the three targets is destroyed") {
                val game = board()

                game.castWildSwing(*creatures.toTypedArray()).error shouldBe null
                game.resolveStack()

                creatures.count { game.isInGraveyard(2, it) } shouldBe 1
                creatures.count { game.isOnBattlefield(it) } shouldBe 2
            }

            test("an enchantment can't be one of the targets") {
                val game = board()

                withClue("Glorious Anthem (an enchantment) is not a legal target") {
                    game.castWildSwing("Grizzly Bears", "Llanowar Elves", "Glorious Anthem").error shouldNotBe null
                }
            }

            test("with two targets gone by resolution, the remaining one is destroyed") {
                val game = board()

                game.castWildSwing(*creatures.toTypedArray()).error shouldBe null
                game.castSpell(1, "Shock", game.findPermanent("Grizzly Bears")!!).error shouldBe null
                game.castSpell(1, "Shock", game.findPermanent("Llanowar Elves")!!).error shouldBe null
                game.resolveStack()

                game.isInGraveyard(2, "Grizzly Bears") shouldBe true
                game.isInGraveyard(2, "Llanowar Elves") shouldBe true
                game.isInGraveyard(2, "Hill Giant") shouldBe true
            }
        }
    }
}
