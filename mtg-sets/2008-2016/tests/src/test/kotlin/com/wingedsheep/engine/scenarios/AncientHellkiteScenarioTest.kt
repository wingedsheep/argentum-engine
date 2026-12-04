package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.DamageComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe

/**
 * Ancient Hellkite (M11 #122) — {4}{R}{R}{R} Creature — Dragon, 6/6.
 *
 *   Flying
 *   {R}: This creature deals 1 damage to target creature defending player controls.
 *   Activate only if this creature is attacking.
 *
 * The target filter reads "defending player" off the Hellkite's own combat during an *activated*
 * ability (not an attack trigger), so the test proves it both rejects your own creatures and
 * only opens up once the Hellkite is attacking.
 */
class AncientHellkiteScenarioTest : ScenarioTestBase() {

    private fun TestGame.damageOn(id: EntityId): Int = state.getEntity(id)?.get<DamageComponent>()?.amount ?: 0

    private fun hellkiteGame(): TestGame = scenario()
        .withPlayers("Player1", "Player2")
        .withCardOnBattlefield(1, "Ancient Hellkite", summoningSickness = false)
        .withCardOnBattlefield(1, "Hill Giant")
        .withCardOnBattlefield(2, "Grizzly Bears")
        .withLandsOnBattlefield(1, "Mountain", 3)
        .withCardInLibrary(1, "Mountain")
        .withCardInLibrary(2, "Mountain")
        .withActivePlayer(1)
        .withPriorityPlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    init {
        context("Ancient Hellkite") {
            test("can't activate while it isn't attacking") {
                val game = hellkiteGame()
                val hellkite = game.findPermanent("Ancient Hellkite")!!
                val bears = game.findPermanent("Grizzly Bears")!!
                val abilityId = cardRegistry.getCard("Ancient Hellkite")!!.activatedAbilities.single().id

                val result = game.execute(
                    ActivateAbility(game.player1Id, hellkite, abilityId, targets = listOf(ChosenTarget.Permanent(bears)))
                )
                result.error.shouldNotBeNull()
                game.damageOn(bears) shouldBe 0
            }

            test("while attacking, pings a creature the defending player controls, once per {R}") {
                val game = hellkiteGame()
                val hellkite = game.findPermanent("Ancient Hellkite")!!
                val bears = game.findPermanent("Grizzly Bears")!!
                val abilityId = cardRegistry.getCard("Ancient Hellkite")!!.activatedAbilities.single().id

                game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                game.declareAttackers(mapOf("Ancient Hellkite" to 2)).error shouldBe null

                val first = game.execute(
                    ActivateAbility(game.player1Id, hellkite, abilityId, targets = listOf(ChosenTarget.Permanent(bears)))
                )
                withClue("activation while attacking should succeed: ${first.error}") { first.error shouldBe null }
                game.resolveStack()
                game.damageOn(bears) shouldBe 1

                val second = game.execute(
                    ActivateAbility(game.player1Id, hellkite, abilityId, targets = listOf(ChosenTarget.Permanent(bears)))
                )
                withClue("second activation should succeed: ${second.error}") { second.error shouldBe null }
                game.resolveStack()
                withClue("two damage kills the 2/2 Bears") { game.isInGraveyard(2, "Grizzly Bears") shouldBe true }
            }

            test("can't target a creature its own controller controls") {
                val game = hellkiteGame()
                val hellkite = game.findPermanent("Ancient Hellkite")!!
                val giant = game.findPermanent("Hill Giant")!!
                val abilityId = cardRegistry.getCard("Ancient Hellkite")!!.activatedAbilities.single().id

                game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                game.declareAttackers(mapOf("Ancient Hellkite" to 2)).error shouldBe null

                val result = game.execute(
                    ActivateAbility(game.player1Id, hellkite, abilityId, targets = listOf(ChosenTarget.Permanent(giant)))
                )
                result.error.shouldNotBeNull()
                game.damageOn(giant) shouldBe 0
            }
        }
    }
}
