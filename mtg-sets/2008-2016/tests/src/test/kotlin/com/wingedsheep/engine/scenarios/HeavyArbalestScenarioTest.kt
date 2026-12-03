package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.som.cards.HeavyArbalest
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Heavy Arbalest (SOM #164, {3}, Artifact — Equipment).
 *
 *   Equipped creature doesn't untap during its controller's untap step.
 *   Equipped creature has "{T}: This creature deals 2 damage to any target."
 *   Equip {4}
 */
class HeavyArbalestScenarioTest : ScenarioTestBase() {

    private val grantedId =
        HeavyArbalest.staticAbilities.filterIsInstance<GrantActivatedAbility>().single().ability.id

    private fun TestGame.isTapped(name: String): Boolean =
        state.getEntity(findPermanent(name)!!)?.has<TappedComponent>() == true

    init {
        test("the equipped creature taps to deal 2 damage, then stays tapped through its controller's untap step") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardAttachedTo(1, "Heavy Arbalest", "Grizzly Bears")
                .withCardOnBattlefield(1, "Savannah Lions", tapped = true)
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(2, "Forest")
                .withCardInLibrary(2, "Forest")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val bears = game.findPermanent("Grizzly Bears")!!
            game.execute(
                ActivateAbility(game.player1Id, bears, grantedId, targets = listOf(ChosenTarget.Player(game.player2Id)))
            ).error shouldBe null
            game.resolveStack()

            game.getLifeTotal(2) shouldBe 18
            game.isTapped("Grizzly Bears") shouldBe true
            game.isTapped("Heavy Arbalest") shouldBe false

            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.state.activePlayerId shouldBe game.player2Id
            game.passUntilPhase(Phase.ENDING, Step.END)
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.state.activePlayerId shouldBe game.player1Id

            withClue("an unequipped creature untaps normally") { game.isTapped("Savannah Lions") shouldBe false }
            withClue("the equipped creature doesn't untap") { game.isTapped("Grizzly Bears") shouldBe true }
        }
    }
}
