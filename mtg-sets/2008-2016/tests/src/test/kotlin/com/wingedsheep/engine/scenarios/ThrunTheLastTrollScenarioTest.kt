package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Keyword
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Thrun, the Last Troll (MBS #92) — {2}{G}{G} Legendary Creature — Troll Shaman, 4/4.
 *
 * "This spell can't be countered. Hexproof. {1}{G}: Regenerate Thrun."
 */
class ThrunTheLastTrollScenarioTest : ScenarioTestBase() {
    init {
        val regenId = cardRegistry.getCard("Thrun, the Last Troll")!!.script.activatedAbilities.single().id

        test("regenerating it lets it survive Murder") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Thrun, the Last Troll")
                .withCardInHand(1, "Murder")
                .withLandsOnBattlefield(1, "Swamp", 5)
                .withLandsOnBattlefield(1, "Forest", 2)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val creature = game.findPermanent("Thrun, the Last Troll")!!

            val regen = game.execute(ActivateAbility(game.player1Id, creature, regenId))
            withClue("regenerate should activate: ${regen.error}") { regen.error shouldBe null }
            game.resolveStack()

            val murder = game.castSpell(1, "Murder", creature)
            withClue("Murder should cast: ${murder.error}") { murder.error shouldBe null }
            game.resolveStack()

            withClue("the shield replaces the destruction") { game.isOnBattlefield("Thrun, the Last Troll") shouldBe true }
        }

        test("has hexproof, so an opponent can't target it") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Thrun, the Last Troll")
                .withCardInHand(2, "Murder")
                .withLandsOnBattlefield(2, "Swamp", 3)
                .withActivePlayer(2)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val thrun = game.findPermanent("Thrun, the Last Troll")!!
            game.state.projectedState.hasKeyword(thrun, Keyword.HEXPROOF) shouldBe true
            withClue("hexproof rejects the opponent's target") {
                (game.castSpell(2, "Murder", thrun).error != null) shouldBe true
            }
        }

    }
}
