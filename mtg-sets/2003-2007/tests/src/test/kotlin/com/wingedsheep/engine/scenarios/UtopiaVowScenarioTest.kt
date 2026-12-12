package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.plc.cards.UtopiaVow
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Utopia Vow (PLC #142): the enchanted creature can't attack or block, and taps for mana of any color
 * for its own controller.
 */
class UtopiaVowScenarioTest : ScenarioTestBase() {

    private fun board(active: Int): TestGame = scenario()
        .withPlayers("Player1", "Player2")
        .withCardOnBattlefield(2, "Hill Giant")
        .withCardAttachedTo(1, "Utopia Vow", "Hill Giant")
        .withCardOnBattlefield(1, "Grizzly Bears")
        .withActivePlayer(active)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    private val manaAbility =
        UtopiaVow.staticAbilities.filterIsInstance<GrantActivatedAbility>().single().ability.id

    init {
        test("the enchanted creature can't attack") {
            val game = board(active = 2)
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Hill Giant" to 1)).error shouldNotBe null
        }

        test("the enchanted creature can't block") {
            val game = board(active = 1)
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Hill Giant" to listOf("Grizzly Bears"))).error shouldNotBe null
        }

        test("its controller, not the Aura's, taps it for mana of any color") {
            val game = board(active = 2)
            val giant = game.findPermanent("Hill Giant")!!

            game.execute(ActivateAbility(game.player1Id, giant, manaAbility, manaColorChoice = Color.BLUE))
                .error shouldNotBe null
            game.execute(ActivateAbility(game.player2Id, giant, manaAbility, manaColorChoice = Color.BLUE))
                .error shouldBe null

            withClue("a mana ability: no stack") { game.state.stack.isEmpty() shouldBe true }
            game.state.getEntity(giant)!!.has<TappedComponent>() shouldBe true
            game.state.getEntity(game.player2Id)!!.get<ManaPoolComponent>()!!.blue shouldBe 1
        }
    }
}
