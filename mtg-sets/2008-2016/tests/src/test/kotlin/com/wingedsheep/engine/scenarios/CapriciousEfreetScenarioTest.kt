package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.TargetsResponse
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.ints.shouldBeGreaterThan
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Capricious Efreet (M10) — "At the beginning of your upkeep, choose target nonland permanent you
 * control and up to two target nonland permanents you don't control. Destroy one of them at random."
 *
 * The pick is the engine's seeded RNG, so the tests assert invariants across seeds: exactly one
 * target dies, different seeds pick different victims, and (2009-10-01 ruling) a target that
 * became illegal before resolution is left out of the random draw.
 */
class CapriciousEfreetScenarioTest : ScenarioTestBase() {

    private fun upkeepTrigger(seed: Long, opponentCreatures: List<String>, withShock: Boolean = false): TestGame {
        val builder = scenario()
            .withPlayers("P1", "P2")
            .withCardOnBattlefield(1, "Capricious Efreet")
            .withCardOnBattlefield(1, "Hill Giant")
            .withCardInLibrary(1, "Island")
            .withCardInLibrary(2, "Island")
            .withRngSeed(seed)
            .withActivePlayer(2)
            .withPriorityPlayer(2)
            .inPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
        opponentCreatures.forEach { builder.withCardOnBattlefield(2, it) }
        if (withShock) {
            builder.withCardInHand(1, "Shock").withLandsOnBattlefield(1, "Mountain", 1)
        }
        val game = builder.build()
        game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
        return game
    }

    private fun TestGame.chooseTargets(yours: EntityId, theirs: List<EntityId>) {
        val decision = getPendingDecision().shouldBeInstanceOf<ChooseTargetsDecision>()
        submitDecision(TargetsResponse(decision.id, mapOf(0 to listOf(yours), 1 to theirs))).error shouldBe null
    }

    init {
        test("only your nonland permanents fill the first slot, only theirs the second") {
            val game = upkeepTrigger(1L, listOf("Grizzly Bears", "Craw Wurm"))
            val decision = game.getPendingDecision().shouldBeInstanceOf<ChooseTargetsDecision>()
            decision.legalTargets[0]!! shouldContainExactlyInAnyOrder listOf(
                game.findPermanent("Capricious Efreet")!!, game.findPermanent("Hill Giant")!!
            )
            decision.legalTargets[1]!! shouldContainExactlyInAnyOrder listOf(
                game.findPermanent("Grizzly Bears")!!, game.findPermanent("Craw Wurm")!!
            )
        }

        test("exactly one of the three targets is destroyed, chosen at random") {
            val names = listOf("Hill Giant", "Grizzly Bears", "Craw Wurm")
            val victims = mutableSetOf<String>()
            for (seed in 1L..16L) {
                val game = upkeepTrigger(seed, listOf("Grizzly Bears", "Craw Wurm"))
                game.chooseTargets(
                    game.findPermanent("Hill Giant")!!,
                    listOf(game.findPermanent("Grizzly Bears")!!, game.findPermanent("Craw Wurm")!!)
                )
                game.resolveStack()
                val dead = names.filter { game.findPermanent(it) == null }
                withClue("seed $seed: exactly one target destroyed") { dead.size shouldBe 1 }
                withClue("seed $seed: the Efreet itself wasn't targeted and survives") {
                    game.isOnBattlefield("Capricious Efreet") shouldBe true
                }
                victims += dead.single()
            }
            withClue("different seeds destroy different targets") { victims.size shouldBeGreaterThan 1 }
        }

        test("with no opponent targets, the lone target you control is destroyed") {
            val game = upkeepTrigger(3L, listOf("Grizzly Bears"))
            game.chooseTargets(game.findPermanent("Capricious Efreet")!!, emptyList())
            game.resolveStack()
            game.isOnBattlefield("Capricious Efreet") shouldBe false
            game.isOnBattlefield("Grizzly Bears") shouldBe true
            game.isOnBattlefield("Hill Giant") shouldBe true
        }

        test("a target that became illegal is left out of the random choice") {
            for (seed in 1L..8L) {
                val game = upkeepTrigger(seed, listOf("Grizzly Bears"), withShock = true)
                game.chooseTargets(game.findPermanent("Hill Giant")!!, listOf(game.findPermanent("Grizzly Bears")!!))
                game.castSpell(1, "Shock", game.findPermanent("Grizzly Bears")!!).error shouldBe null
                game.resolveStack()
                withClue("seed $seed: Shock killed the Bears") { game.isOnBattlefield("Grizzly Bears") shouldBe false }
                withClue("seed $seed: the only remaining legal target is destroyed") {
                    game.isOnBattlefield("Hill Giant") shouldBe false
                }
            }
        }
    }
}
