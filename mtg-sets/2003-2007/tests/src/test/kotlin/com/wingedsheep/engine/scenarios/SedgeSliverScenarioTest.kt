package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Sedge Sliver (TSP #177).
 *
 * "All Sliver creatures have "This creature gets +1/+1 as long as you control a Swamp."
 *  All Slivers have "{B}: Regenerate this permanent.""
 *
 * Under test: the pump reads each Sliver's own controller's Swamps; a creature Hivestone makes a
 * Sliver has it (the grant's holders are read after Layer 4); and any Sliver can regenerate itself.
 */
class SedgeSliverScenarioTest : ScenarioTestBase() {

    private val regenerate by lazy {
        cardRegistry.getCard("Sedge Sliver")!!.staticAbilities.filterIsInstance<GrantActivatedAbility>().single().ability.id
    }

    private fun board() = scenario()
        .withPlayers("Player1", "Player2")
        .withCardOnBattlefield(1, "Sedge Sliver")
        .withCardInLibrary(1, "Swamp")
        .withCardInLibrary(2, "Swamp")
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)

    init {
        test("Slivers get +1/+1 only while their own controller controls a Swamp") {
            val game = board()
                .withCardOnBattlefield(1, "Swamp")
                .withCardOnBattlefield(2, "Metallic Sliver")
                .build()
            val projected = game.state.projectedState
            val sedge = game.findPermanent("Sedge Sliver")!!
            val metallic = game.findPermanent("Metallic Sliver")!!
            projected.getPower(sedge) shouldBe 3
            projected.getToughness(sedge) shouldBe 3
            withClue("the opponent's Sliver has the ability, but its 'you' controls no Swamp") {
                projected.getPower(metallic) shouldBe 1
            }
        }

        test("without a Swamp there's no bonus; an opponent's Sliver gets it from their own Swamp") {
            val game = board()
                .withCardOnBattlefield(2, "Metallic Sliver")
                .withCardOnBattlefield(2, "Swamp")
                .build()
            val projected = game.state.projectedState
            projected.getPower(game.findPermanent("Sedge Sliver")!!) shouldBe 2
            projected.getPower(game.findPermanent("Metallic Sliver")!!) shouldBe 2
            projected.getToughness(game.findPermanent("Metallic Sliver")!!) shouldBe 2
        }

        test("a creature Hivestone makes a Sliver gets the bonus") {
            val game = board()
                .withCardOnBattlefield(1, "Swamp")
                .withCardOnBattlefield(1, "Hivestone")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .build()
            val bears = game.findPermanent("Grizzly Bears")!!
            game.state.projectedState.getPower(bears) shouldBe 3
            game.state.projectedState.getToughness(bears) shouldBe 3
        }

        test("a Sliver regenerates for {B}") {
            val game = board()
                .withLandsOnBattlefield(1, "Swamp", 3)
                .withCardOnBattlefield(1, "Metallic Sliver")
                .withCardInHand(1, "Doom Blade")
                .build()
            val metallic = game.findPermanent("Metallic Sliver")!!
            game.execute(ActivateAbility(game.player1Id, metallic, regenerate)).error shouldBe null
            game.resolveStack()

            game.castSpell(1, "Doom Blade", metallic).error shouldBe null
            game.resolveStack()

            withClue("regenerated: still on the battlefield, tapped") {
                game.findPermanent("Metallic Sliver") shouldBe metallic
                game.state.getEntity(metallic)!!.has<TappedComponent>() shouldBe true
            }
        }
    }
}
