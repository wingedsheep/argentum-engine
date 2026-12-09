package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.eve.cards.DuergarMineCaptain
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Duergar Mine-Captain (EVE #138) — {2}{R/W} Creature — Dwarf Soldier 2/1.
 *
 *   {1}{R/W}, {Q}: Attacking creatures get +1/+0 until end of turn. ({Q} is the untap symbol.)
 */
class DuergarMineCaptainScenarioTest : ScenarioTestBase() {

    private val abilityId = DuergarMineCaptain.activatedAbilities.first().id

    init {
        test("once tapped by attacking, it untaps to give attacking creatures +1/+0") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Duergar Mine-Captain")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Hill Giant")
                .withLandsOnBattlefield(1, "Mountain", 2)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val captain = game.findPermanent("Duergar Mine-Captain")!!
            val bears = game.findPermanent("Grizzly Bears")!!
            val giant = game.findPermanent("Hill Giant")!!
            fun activate() = game.execute(ActivateAbility(game.player1Id, captain, abilityId))

            withClue("{Q} can't be paid while the Mine-Captain is untapped") {
                activate().error shouldNotBe null
            }

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Duergar Mine-Captain" to 2, "Grizzly Bears" to 2)).error shouldBe null
            game.state.getEntity(captain)?.has<TappedComponent>() shouldBe true

            activate().error shouldBe null
            game.resolveStack()

            game.state.getEntity(captain)?.has<TappedComponent>() shouldBe false
            game.state.projectedState.getPower(captain) shouldBe 3
            game.state.projectedState.getPower(bears) shouldBe 3
            game.state.projectedState.getToughness(bears) shouldBe 2
            withClue("Hill Giant isn't attacking") {
                game.state.projectedState.getPower(giant) shouldBe 3
            }
        }
    }
}
