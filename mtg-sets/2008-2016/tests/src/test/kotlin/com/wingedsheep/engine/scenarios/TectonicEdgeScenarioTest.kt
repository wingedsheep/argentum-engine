package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.wwk.cards.TectonicEdge
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Tectonic Edge: "{1}, {T}, Sacrifice this land: Destroy target nonbasic land. Activate only if
 * an opponent controls four or more lands." The restriction counts the *opponent's* lands, not
 * the activator's.
 */
class TectonicEdgeScenarioTest : ScenarioTestBase() {
    private val destroyAbilityId = TectonicEdge.activatedAbilities[1].id

    private fun setUp(opponentForests: Int, ownPlains: Int) = scenario()
        .withPlayers("Player", "Opponent")
        .withCardOnBattlefield(1, "Tectonic Edge")
        .withLandsOnBattlefield(1, "Plains", ownPlains)
        .withCardOnBattlefield(2, "Ghost Quarter")
        .withLandsOnBattlefield(2, "Forest", opponentForests)
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    init {
        test("destroys a nonbasic land when an opponent controls four lands") {
            val game = setUp(opponentForests = 3, ownPlains = 1)
            val edge = game.findPermanent("Tectonic Edge")!!
            val quarter = game.findPermanent("Ghost Quarter")!!

            game.execute(
                ActivateAbility(
                    game.player1Id, edge, destroyAbilityId,
                    targets = listOf(ChosenTarget.Permanent(quarter))
                )
            ).error shouldBe null
            game.resolveStack()

            game.isInGraveyard(1, "Tectonic Edge") shouldBe true
            game.isInGraveyard(2, "Ghost Quarter") shouldBe true
        }

        test("can't activate when the opponent controls only three lands, however many you control") {
            val game = setUp(opponentForests = 2, ownPlains = 5)
            val edge = game.findPermanent("Tectonic Edge")!!
            val quarter = game.findPermanent("Ghost Quarter")!!

            withClue("three opponent lands fail the restriction even though the activator has six") {
                game.execute(
                    ActivateAbility(
                        game.player1Id, edge, destroyAbilityId,
                        targets = listOf(ChosenTarget.Permanent(quarter))
                    )
                ).error shouldNotBe null
            }
            game.isOnBattlefield("Tectonic Edge") shouldBe true
            game.isOnBattlefield("Ghost Quarter") shouldBe true
        }
    }
}
