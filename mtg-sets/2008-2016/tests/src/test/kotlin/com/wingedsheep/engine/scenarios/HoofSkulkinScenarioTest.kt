package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.eve.cards.HoofSkulkin
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Hoof Skulkin (EVE #169) — {3} Artifact Creature — Scarecrow 2/2.
 *
 *   {3}: Target green creature gets +1/+1 until end of turn.
 */
class HoofSkulkinScenarioTest : ScenarioTestBase() {

    private val abilityId = HoofSkulkin.activatedAbilities.first().id

    init {
        test("pumps a green creature and refuses a non-green one") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Hoof Skulkin")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Hill Giant")
                .withLandsOnBattlefield(1, "Forest", 3)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val skulkin = game.findPermanent("Hoof Skulkin")!!
            val bears = game.findPermanent("Grizzly Bears")!!
            val giant = game.findPermanent("Hill Giant")!!
            fun pump(target: EntityId) = game.execute(
                ActivateAbility(
                    playerId = game.player1Id,
                    sourceId = skulkin,
                    abilityId = abilityId,
                    targets = listOf(ChosenTarget.Permanent(target)),
                )
            )

            withClue("Hill Giant isn't green") {
                pump(giant).error shouldNotBe null
            }

            pump(bears).error shouldBe null
            game.resolveStack()

            game.state.projectedState.getPower(bears) shouldBe 3
            game.state.projectedState.getToughness(bears) shouldBe 3
        }
    }
}
