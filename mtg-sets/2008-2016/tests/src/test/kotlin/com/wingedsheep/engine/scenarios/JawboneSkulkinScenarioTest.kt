package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.eve.cards.JawboneSkulkin
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Jawbone Skulkin (EVE #170) — {1} Artifact Creature — Scarecrow 1/1.
 *
 *   {2}: Target red creature gains haste until end of turn.
 */
class JawboneSkulkinScenarioTest : ScenarioTestBase() {

    private val abilityId = JawboneSkulkin.activatedAbilities.first().id

    init {
        test("gives a summoning-sick red creature haste so it can attack") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Jawbone Skulkin")
                .withCardOnBattlefield(1, "Hill Giant", summoningSickness = true)
                .withCardOnBattlefield(1, "Grizzly Bears", summoningSickness = true)
                .withLandsOnBattlefield(1, "Mountain", 2)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val skulkin = game.findPermanent("Jawbone Skulkin")!!
            val giant = game.findPermanent("Hill Giant")!!
            val bears = game.findPermanent("Grizzly Bears")!!
            fun hasten(target: EntityId) = game.execute(
                ActivateAbility(
                    playerId = game.player1Id,
                    sourceId = skulkin,
                    abilityId = abilityId,
                    targets = listOf(ChosenTarget.Permanent(target)),
                )
            )

            withClue("Grizzly Bears isn't red") {
                hasten(bears).error shouldNotBe null
            }

            hasten(giant).error shouldBe null
            game.resolveStack()
            game.state.projectedState.hasKeyword(giant, Keyword.HASTE) shouldBe true

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Hill Giant" to 2)).error shouldBe null
        }
    }
}
