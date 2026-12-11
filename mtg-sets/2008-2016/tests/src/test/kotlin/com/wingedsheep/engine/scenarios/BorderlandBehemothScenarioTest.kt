package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import io.kotest.matchers.shouldBe

/**
 * Borderland Behemoth (MOR #87) — {5}{R}{R} Creature — Giant Warrior 4/4.
 *
 *   Trample
 *   This creature gets +4/+4 for each other Giant you control.
 *
 * Pins that the bonus counts only *other* Giants *you* control (the Behemoth itself, an
 * opponent's Giant and a non-Giant don't count), that a changeling counts as a Giant, and that
 * the bonus is continuous — it shrinks when a Giant leaves.
 */
class BorderlandBehemothScenarioTest : ScenarioTestBase() {

    private val kill = card("Behemoth Test Kill") {
        manaCost = "{R}"
        typeLine = "Instant"
        spell {
            val creature = target(TargetFilter.Creature)
            effect = Effects.Destroy(creature)
        }
    }

    init {
        cardRegistry.register(kill)

        fun TestGame.behemothPT(): Pair<Int, Int> {
            val id = findPermanent("Borderland Behemoth")!!
            return state.projectedState.getPower(id)!! to state.projectedState.getToughness(id)!!
        }

        test("alone it is a 4/4; an opponent's Giant and your non-Giants don't count") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Borderland Behemoth")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Stonehewer Giant")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.behemothPT() shouldBe (4 to 4)
        }

        test("gets +4/+4 for each other Giant you control, changelings included") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Borderland Behemoth")
                .withCardOnBattlefield(1, "Stonehewer Giant")
                .withCardOnBattlefield(1, "Changeling Sentinel")
                .withCardOnBattlefield(2, "Stonehewer Giant")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.behemothPT() shouldBe (12 to 12)
        }

        test("the bonus shrinks when another Giant leaves the battlefield") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Borderland Behemoth")
                .withCardOnBattlefield(1, "Stonehewer Giant")
                .withCardOnBattlefield(1, "Stonehewer Giant")
                .withCardInHand(1, "Behemoth Test Kill")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.behemothPT() shouldBe (12 to 12)

            val giant = game.findAllPermanents("Stonehewer Giant").first()
            game.castSpell(1, "Behemoth Test Kill", giant).error shouldBe null
            game.resolveStack()

            game.findAllPermanents("Stonehewer Giant").size shouldBe 1
            game.behemothPT() shouldBe (8 to 8)
        }
    }
}
