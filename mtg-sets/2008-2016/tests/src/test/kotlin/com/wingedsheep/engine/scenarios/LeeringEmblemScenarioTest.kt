package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.eve.cards.LeeringEmblem
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Leering Emblem (EVE #171) — {2} Artifact — Equipment.
 *
 *   Whenever you cast a spell, equipped creature gets +2/+2 until end of turn.
 *   Equip {2}
 */
class LeeringEmblemScenarioTest : ScenarioTestBase() {

    init {
        test("each spell its controller casts gives the equipped creature +2/+2") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Leering Emblem")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardsInHand(1, "Llanowar Elves", 2)
                .withLandsOnBattlefield(1, "Forest", 4)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val emblem = game.findPermanent("Leering Emblem")!!
            val bears = game.findPermanent("Grizzly Bears")!!
            val equip = LeeringEmblem.activatedAbilities.single { it.isEquipAbility }

            game.execute(
                ActivateAbility(
                    playerId = game.player1Id,
                    sourceId = emblem,
                    abilityId = equip.id,
                    targets = listOf(ChosenTarget.Permanent(bears)),
                )
            ).error shouldBe null
            game.resolveStack()
            withClue("equipping alone grants nothing") {
                game.state.projectedState.getPower(bears) shouldBe 2
            }

            game.castSpell(1, "Llanowar Elves").error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(bears) shouldBe 4
            game.state.projectedState.getToughness(bears) shouldBe 4

            game.castSpell(1, "Llanowar Elves").error shouldBe null
            game.resolveStack()
            withClue("the bonuses stack") {
                game.state.projectedState.getPower(bears) shouldBe 6
                game.state.projectedState.getToughness(bears) shouldBe 6
            }
        }

        test("an opponent's spell doesn't trigger it") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardAttachedTo(1, "Leering Emblem", "Grizzly Bears")
                .withCardInHand(2, "Llanowar Elves")
                .withLandsOnBattlefield(2, "Forest", 1)
                .withActivePlayer(2)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(2, "Llanowar Elves").error shouldBe null
            game.resolveStack()

            game.state.projectedState.getPower(game.findPermanent("Grizzly Bears")!!) shouldBe 2
        }
    }
}
