package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Arbalest Elite (M12 #5) — {2}{W}{W} Creature — Human Archer 2/3.
 *
 *   {2}{W}, {T}: This creature deals 3 damage to target attacking or blocking creature.
 *   This creature doesn't untap during your next untap step.
 */
class ArbalestEliteScenarioTest : ScenarioTestBase() {

    private val abilityId =
        cardRegistry.getCard("Arbalest Elite")!!.activatedAbilities.first().id

    init {
        context("Arbalest Elite") {

            test("shoots an attacker and stays tapped through its controller's next untap step") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardOnBattlefield(1, "Arbalest Elite")
                    .withLandsOnBattlefield(1, "Plains", 3)
                    .withCardOnBattlefield(2, "Grizzly Bears")
                    .withActivePlayer(2)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val elite = game.findPermanent("Arbalest Elite")!!
                val bears = game.findPermanent("Grizzly Bears")!!

                game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                game.declareAttackers(mapOf("Grizzly Bears" to 1)).error shouldBe null
                // The attacking player passes, handing priority to the Elite's controller.
                game.passPriority()

                val shot = game.execute(
                    ActivateAbility(
                        playerId = game.player1Id,
                        sourceId = elite,
                        abilityId = abilityId,
                        targets = listOf(ChosenTarget.Permanent(bears)),
                    )
                )
                withClue("activation should succeed: ${shot.error}") { shot.error shouldBe null }
                if (game.hasPendingDecision()) game.submitManaSourcesAutoPay()
                game.resolveStack()

                game.isInGraveyard(2, "Grizzly Bears") shouldBe true
                game.state.getEntity(elite)?.has<TappedComponent>() shouldBe true

                game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
                withClue("it is now the Elite controller's turn") { game.state.activePlayerId shouldBe game.player1Id }
                withClue("the Elite skipped its untap step") {
                    game.state.getEntity(elite)?.has<TappedComponent>() shouldBe true
                }
            }

            test("cannot target a creature that is not attacking or blocking") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardOnBattlefield(1, "Arbalest Elite")
                    .withLandsOnBattlefield(1, "Plains", 3)
                    .withCardOnBattlefield(2, "Grizzly Bears")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val result = game.execute(
                    ActivateAbility(
                        playerId = game.player1Id,
                        sourceId = game.findPermanent("Arbalest Elite")!!,
                        abilityId = abilityId,
                        targets = listOf(ChosenTarget.Permanent(game.findPermanent("Grizzly Bears")!!)),
                    )
                )
                result.error shouldNotBe null
            }
        }
    }
}
