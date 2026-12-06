package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Obsidian Fireheart (ZEN #140) — "{1}{R}{R}: Put a blaze counter on target land without a blaze
 * counter on it. For as long as that land has a blaze counter on it, it has 'At the beginning of
 * your upkeep, this land deals 1 damage to you.'"
 *
 * The snapshot can't see who gets burned or for how long: the granted trigger fires on the *land's
 * controller's* upkeep and hits that player (ruling), it lasts while the blaze counter does — not
 * while the Fireheart does (ruling) — and a land already carrying a blaze counter is an illegal
 * target.
 */
class ObsidianFireheartScenarioTest : ScenarioTestBase() {

    private val abilityId = cardRegistry.getCard("Obsidian Fireheart")!!.script.activatedAbilities.single().id

    private fun board() = scenario()
        .withPlayers("Alice", "Bob")
        .withCardOnBattlefield(1, "Obsidian Fireheart")
        .withLandsOnBattlefield(1, "Mountain", 3)
        .withLandsOnBattlefield(1, "Swamp", 2)
        .withLandsOnBattlefield(2, "Mountain", 1)
        .withCardInHand(1, "Doom Blade")
        .withCardInLibrary(1, "Forest")
        .withCardInLibrary(1, "Forest")
        .withCardInLibrary(2, "Forest")
        .withCardInLibrary(2, "Forest")
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    private fun TestGame.bobsMountain(): EntityId =
        findAllPermanents("Mountain").first { it in state.getBattlefield(player2Id) }

    private fun TestGame.ignite(land: EntityId) {
        val fireheart = findPermanent("Obsidian Fireheart")!!
        execute(ActivateAbility(player1Id, fireheart, abilityId, listOf(ChosenTarget.Permanent(land))))
            .error shouldBe null
        resolveStack()
    }

    private fun TestGame.blazeCounters(id: EntityId): Int =
        state.getEntity(id)?.get<CountersComponent>()?.getCount(CounterType.BLAZE) ?: 0

    /** Advance to Bob's upkeep and resolve whatever triggers there. */
    private fun TestGame.toBobsUpkeep() {
        passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
        state.activePlayerId shouldBe player2Id
        resolveStack()
    }

    init {
        test("the blazing land burns its own controller on that player's upkeep, not the Fireheart's controller") {
            val game = board()
            val mountain = game.bobsMountain()

            game.ignite(mountain)
            game.blazeCounters(mountain) shouldBe 1

            game.toBobsUpkeep()
            withClue("Bob controls the land, so it triggers on his upkeep and hits him") {
                game.getLifeTotal(2) shouldBe 19
                game.getLifeTotal(1) shouldBe 20
            }

            game.passUntilPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.state.activePlayerId shouldBe game.player1Id
            game.resolveStack()
            withClue("nothing happens on Alice's upkeep — she doesn't control the land") {
                game.getLifeTotal(1) shouldBe 20
                game.getLifeTotal(2) shouldBe 19
            }
        }

        test("a land that already has a blaze counter can't be targeted") {
            val game = board()
            val mountain = game.bobsMountain()
            game.ignite(mountain)

            val fireheart = game.findPermanent("Obsidian Fireheart")!!
            val result = game.execute(
                ActivateAbility(game.player1Id, fireheart, abilityId, listOf(ChosenTarget.Permanent(mountain)))
            )
            result.error shouldNotBe null
        }

        test("the land keeps burning after Obsidian Fireheart leaves the battlefield") {
            val game = board()
            val mountain = game.bobsMountain()
            game.ignite(mountain)

            val fireheart = game.findPermanent("Obsidian Fireheart")!!
            game.castSpell(1, "Doom Blade", fireheart).error shouldBe null
            game.resolveStack()
            game.findPermanent("Obsidian Fireheart") shouldBe null

            game.toBobsUpkeep()
            game.getLifeTotal(2) shouldBe 19
        }

        test("once the blaze counter is gone the land stops burning") {
            val game = board()
            val mountain = game.bobsMountain()
            game.ignite(mountain)

            game.state = game.state.updateEntity(mountain) { it.with(CountersComponent()) }

            game.toBobsUpkeep()
            game.getLifeTotal(2) shouldBe 20
        }
    }
}
