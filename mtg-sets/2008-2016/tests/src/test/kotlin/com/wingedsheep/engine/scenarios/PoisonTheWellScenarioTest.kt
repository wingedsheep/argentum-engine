package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Poison the Well — {2}{B/R}{B/R} Sorcery (Shadowmoor #193)
 *
 * "Destroy target land. Poison the Well deals 2 damage to that land's controller."
 *
 * Pins the hybrid cost (castable off Swamps alone) and that the damage doesn't depend on the land
 * actually being destroyed — an indestructible land survives but its controller still takes 2.
 */
class PoisonTheWellScenarioTest : ScenarioTestBase() {

    init {
        context("Poison the Well") {

            test("castable with only black mana; destroys the land and deals 2 to its controller") {
                var builder = scenario()
                    .withPlayers("Player", "Opponent")
                    .withCardInHand(1, "Poison the Well")
                    .withLandsOnBattlefield(1, "Swamp", 4)
                    .withLandsOnBattlefield(2, "Forest", 1)
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                repeat(3) { builder = builder.withCardInLibrary(1, "Swamp") }
                repeat(3) { builder = builder.withCardInLibrary(2, "Forest") }
                val game = builder.build()

                val forest = game.findPermanent("Forest")!!
                val cast = game.castSpell(1, "Poison the Well", forest)
                withClue("Casting Poison the Well with Swamps should succeed: ${cast.error}") {
                    cast.error shouldBe null
                }
                game.resolveStack()

                withClue("Forest should be destroyed") {
                    game.isOnBattlefield("Forest") shouldBe false
                    game.isInGraveyard(2, "Forest") shouldBe true
                }
                withClue("The land's controller takes 2") {
                    game.getLifeTotal(2) shouldBe 18
                    game.getLifeTotal(1) shouldBe 20
                }
            }

            test("an indestructible land survives, but its controller still takes 2") {
                var builder = scenario()
                    .withPlayers("Player", "Opponent")
                    .withCardInHand(1, "Poison the Well")
                    .withLandsOnBattlefield(1, "Mountain", 4)
                    .withCardOnBattlefield(2, "Darksteel Citadel")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                repeat(3) { builder = builder.withCardInLibrary(1, "Mountain") }
                repeat(3) { builder = builder.withCardInLibrary(2, "Mountain") }
                val game = builder.build()

                val citadel = game.findPermanent("Darksteel Citadel")!!
                val cast = game.castSpell(1, "Poison the Well", citadel)
                withClue("Casting Poison the Well should succeed: ${cast.error}") {
                    cast.error shouldBe null
                }
                game.resolveStack()

                withClue("Darksteel Citadel is indestructible and stays") {
                    game.isOnBattlefield("Darksteel Citadel") shouldBe true
                }
                withClue("Damage is still dealt to its controller") {
                    game.getLifeTotal(2) shouldBe 18
                }
            }
        }
    }
}
