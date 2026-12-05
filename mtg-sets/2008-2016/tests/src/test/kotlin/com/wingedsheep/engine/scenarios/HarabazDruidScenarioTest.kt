package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Harabaz Druid (WWK #105) — {1}{G} Creature — Human Druid Ally, 0/1.
 *
 *   {T}: Add X mana of any one color, where X is the number of Allies you control.
 *
 * Proves: X counts the Druid itself plus your other Allies (not non-Allies, not the opponent's
 * Allies), and all X mana is of the single chosen color.
 */
class HarabazDruidScenarioTest : ScenarioTestBase() {

    private fun TestGame.tapForMana(color: Color) {
        val druid = findPermanent("Harabaz Druid")!!
        val abilityId = cardRegistry.requireCard("Harabaz Druid").script.activatedAbilities[0].id
        execute(ActivateAbility(player1Id, druid, abilityId, manaColorChoice = color)).error shouldBe null
    }

    private fun TestGame.pool(color: Color): Int =
        state.getEntity(player1Id)?.get<ManaPoolComponent>()?.getAmount(color) ?: 0

    init {
        test("adds one mana per Ally you control, all of the chosen color") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardOnBattlefield(1, "Harabaz Druid")
                .withCardOnBattlefield(1, "Sea Gate Loremaster")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hagra Diabolist")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.tapForMana(Color.BLUE)

            withClue("the Druid and Sea Gate Loremaster are your Allies; Bears and the opponent's Ally don't count") {
                game.pool(Color.BLUE) shouldBe 2
            }
            game.pool(Color.GREEN) shouldBe 0
        }

        test("alone, it counts itself for one mana") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardOnBattlefield(1, "Harabaz Druid")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.tapForMana(Color.GREEN)

            game.pool(Color.GREEN) shouldBe 1
        }
    }
}
