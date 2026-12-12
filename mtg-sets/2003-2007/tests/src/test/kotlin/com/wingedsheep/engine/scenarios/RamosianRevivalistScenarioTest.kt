package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.AttachedToComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/** Ramosian Revivalist — Any Rebel permanent card counts, including a Kindred Aura. */
class RamosianRevivalistScenarioTest : ScenarioTestBase() {

    private fun TestGame.activate(player: EntityId, index: Int, vararg targets: ChosenTarget) = execute(
        ActivateAbility(
            player, findPermanent("Ramosian Revivalist")!!,
            cardRegistry.getCard("Ramosian Revivalist")!!.activatedAbilities[index].id, targets.toList()
        )
    )

    init {
        test("it returns a Rebel Aura, which attaches to a creature") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Ramosian Revivalist")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Plains", 6)
                .withCardInGraveyard(1, "Bound in Silence")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.activate(game.player1Id, 0, ChosenTarget.Card(game.findCardsInGraveyard(1, "Bound in Silence").single(), game.player1Id, Zone.GRAVEYARD)).error shouldBe null
            game.resolveStack()
            game.selectTargets(listOf(game.findPermanent("Grizzly Bears")!!)).error shouldBe null
            val aura = game.findPermanent("Bound in Silence")!!
            game.state.getEntity(aura)?.get<AttachedToComponent>()?.targetId shouldBe game.findPermanent("Grizzly Bears")
        }

        test("a non-Rebel card is not a legal target") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Ramosian Revivalist")
                .withLandsOnBattlefield(1, "Plains", 6)
                .withCardInGraveyard(1, "Grizzly Bears")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.activate(game.player1Id, 0, ChosenTarget.Card(game.findCardsInGraveyard(1, "Grizzly Bears").single(), game.player1Id, Zone.GRAVEYARD)).error shouldNotBe null
        }
    }
}
