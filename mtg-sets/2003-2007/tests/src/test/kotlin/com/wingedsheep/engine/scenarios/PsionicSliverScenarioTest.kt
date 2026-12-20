package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.ExecutionResult
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Psionic Sliver (TSP #72).
 *
 * "All Sliver creatures have "{T}: This creature deals 2 damage to any target and 3 damage to itself.""
 *
 * Under test: the Sliver that is tapped deals the damage, whoever controls it; both halves are one
 * damage event (a Sliver with Essence Sliver's "that much life" trigger sees 5 at once); and a
 * non-Sliver has no such ability.
 */
class PsionicSliverScenarioTest : ScenarioTestBase() {

    private val pulse by lazy {
        cardRegistry.getCard("Psionic Sliver")!!.staticAbilities.filterIsInstance<GrantActivatedAbility>().single().ability.id
    }

    private fun board(active: Int = 1, vararg more: Pair<Int, String>): TestGame {
        val builder = scenario()
            .withPlayers("Player1", "Player2")
            .withCardOnBattlefield(1, "Psionic Sliver")
            .withCardInLibrary(1, "Island")
            .withCardInLibrary(2, "Island")
            .withActivePlayer(active)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        more.forEach { (player, name) -> builder.withCardOnBattlefield(player, name) }
        return builder.build()
    }

    private fun TestGame.pulse(player: EntityId, source: String, target: ChosenTarget): ExecutionResult =
        execute(ActivateAbility(player, findPermanent(source)!!, pulse, targets = listOf(target)))

    init {
        test("it deals 2 to the target and 3 to itself") {
            val game = board()
            game.pulse(game.player1Id, "Psionic Sliver", ChosenTarget.Player(game.player2Id)).error shouldBe null
            game.resolveStack()
            game.getLifeTotal(2) shouldBe 18
            withClue("a 2/2 doesn't survive it") { game.isInGraveyard(1, "Psionic Sliver") shouldBe true }
        }

        test("an opponent's Sliver can use it, and damages itself") {
            val game = board(active = 2, 2 to "Metallic Sliver")
            game.pulse(game.player2Id, "Metallic Sliver", ChosenTarget.Permanent(game.findPermanent("Psionic Sliver")!!)).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Psionic Sliver") shouldBe true
            game.isInGraveyard(2, "Metallic Sliver") shouldBe true
        }

        test("a Sliver that leaves before the ability resolves still deals 2 to the target") {
            val game = board(more = arrayOf(1 to "Metallic Sliver"))
            val metallic = ChosenTarget.Permanent(game.findPermanent("Metallic Sliver")!!)
            game.pulse(game.player1Id, "Metallic Sliver", ChosenTarget.Player(game.player2Id)).error shouldBe null
            game.pulse(game.player1Id, "Psionic Sliver", metallic).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Metallic Sliver") shouldBe true
            game.getLifeTotal(2) shouldBe 18
        }

        test("both halves are one damage event") {
            val game = board(more = arrayOf(1 to "Essence Sliver"))
            game.pulse(game.player1Id, "Psionic Sliver", ChosenTarget.Player(game.player2Id)).error shouldBe null
            // The ability resolves; Essence Sliver's one trigger waits with the whole 5.
            game.passPriority()
            game.passPriority()
            withClue("one Essence Sliver trigger") { game.state.stack.size shouldBe 1 }
            game.resolveStack()
            game.getLifeTotal(1) shouldBe 25
        }

        test("a creature that isn't a Sliver can't use it") {
            val game = board(more = arrayOf(1 to "Grizzly Bears"))
            game.pulse(game.player1Id, "Grizzly Bears", ChosenTarget.Player(game.player2Id)).error shouldNotBe null
        }
    }
}
