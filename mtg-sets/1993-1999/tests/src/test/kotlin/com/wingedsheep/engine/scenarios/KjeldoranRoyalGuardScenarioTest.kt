package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.DamageComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Kjeldoran Royal Guard — {3}{W}{W} 2/5 Creature — Human Soldier.
 *  - {T}: All combat damage that would be dealt to you by unblocked creatures this turn is dealt to
 *    this creature instead.
 *
 * Pinned: activated before blockers it catches the attacker that ends up unblocked and leaves the
 * blocked one alone; noncombat damage to you is not redirected.
 */
class KjeldoranRoyalGuardScenarioTest : ScenarioTestBase() {

    private val abilityId by lazy { cardRegistry.getCard("Kjeldoran Royal Guard")!!.activatedAbilities[0].id }

    private fun attackAndActivate(): TestGame {
        val game = scenario()
            .withPlayers("Attacker", "Defender")
            .withCardOnBattlefield(1, "Centaur Courser", summoningSickness = false)
            .withCardOnBattlefield(1, "Savannah Lions", summoningSickness = false)
            .withCardInHand(1, "Shock")
            .withLandsOnBattlefield(1, "Mountain", 1)
            .withCardOnBattlefield(2, "Kjeldoran Royal Guard")
            .withCardOnBattlefield(2, "Grizzly Bears")
            .withLifeTotal(2, 20)
            .withActivePlayer(1)
            .inPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            .build()
        game.declareAttackers(mapOf("Centaur Courser" to 2, "Savannah Lions" to 2)).error shouldBe null
        game.passPriority() // the defender gets priority in declare attackers, before blocks
        game.execute(
            ActivateAbility(game.player2Id, game.findPermanent("Kjeldoran Royal Guard")!!, abilityId)
        ).error shouldBe null
        game.resolveStack()
        return game
    }

    init {
        context("Kjeldoran Royal Guard") {
            test("an unblocked attacker's combat damage goes to the Guard; a blocked one's doesn't") {
                val game = attackAndActivate()
                game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
                game.declareBlockers(mapOf("Grizzly Bears" to listOf("Savannah Lions"))).error shouldBe null
                game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)

                val guard = game.findPermanent("Kjeldoran Royal Guard")!!
                withClue("the unblocked Courser's 3 went to the Guard") {
                    game.state.getEntity(guard)?.get<DamageComponent>()?.amount shouldBe 3
                }
                withClue("nothing reached the defender") { game.getLifeTotal(2) shouldBe 20 }
                withClue("the blocked Lions dealt their damage to the blocking Bears") {
                    game.state.getEntity(game.findPermanent("Grizzly Bears")!!)?.get<DamageComponent>()?.amount shouldBe 1
                }
            }

            test("noncombat damage to you is not redirected") {
                val game = attackAndActivate()
                game.castSpellTargetingPlayer(1, "Shock", 2).error shouldBe null
                game.resolveStack()

                withClue("Shock's 2 hits the defender") { game.getLifeTotal(2) shouldBe 18 }
                val guard = game.findPermanent("Kjeldoran Royal Guard")!!
                game.state.getEntity(guard)?.get<DamageComponent>()?.amount shouldBe null
            }
        }
    }
}
