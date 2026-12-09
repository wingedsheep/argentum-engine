package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.eve.cards.PatrolSignaler
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Patrol Signaler (EVE #12) — {1}{W} Creature — Kithkin Soldier 1/1.
 *
 *   {1}{W}, {Q}: Create a 1/1 white Kithkin Soldier creature token.
 */
class PatrolSignalerScenarioTest : ScenarioTestBase() {

    private val abilityId = PatrolSignaler.activatedAbilities.first().id

    init {
        test("untapping it creates a 1/1 Kithkin Soldier; it can't pay {Q} while untapped") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Patrol Signaler")
                .withLandsOnBattlefield(1, "Plains", 4)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val signaler = game.findPermanent("Patrol Signaler")!!
            fun activate() = game.execute(
                ActivateAbility(playerId = game.player1Id, sourceId = signaler, abilityId = abilityId)
            )

            withClue("{Q} can't be paid while the Signaler is untapped") {
                activate().error shouldNotBe null
            }

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Patrol Signaler" to 2)).error shouldBe null
            game.state.getEntity(signaler)?.has<TappedComponent>() shouldBe true

            activate().error shouldBe null
            game.resolveStack()

            game.state.getEntity(signaler)?.has<TappedComponent>() shouldBe false
            val tokens = game.findPermanents("Kithkin Soldier Token")
            withClue("one 1/1 Kithkin Soldier token") {
                tokens.size shouldBe 1
                game.state.projectedState.getPower(tokens.single()) shouldBe 1
                game.state.projectedState.getToughness(tokens.single()) shouldBe 1
            }
        }
    }
}
