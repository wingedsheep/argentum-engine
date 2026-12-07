package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.scripting.CardsInZonesCantBeTargeted
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.predicates.StatePredicate
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import io.kotest.matchers.shouldBe

/**
 * "Target creature can't be the target of spells or abilities your opponents control this turn"
 * (Vines of Vastwood) is a lock the caster holds, pinned to the spell's target. It shields that
 * creature like a one-turn hexproof, so the slot is aimed at a creature of the caster's — read
 * from the lock itself, not only from the kicked pump beside it.
 */
class PinnedTargetLockReadingAiTest : ScenarioTestBase() {

    private fun lockOnly(sourceController: Player) = card("Test Pinned Lock $sourceController") {
        manaCost = "{G}"
        typeLine = "Instant"
        spell {
            val t = target(TargetFilter.Creature)
            effect = Effects.GrantStaticAbility(
                CardsInZonesCantBeTargeted(
                    zones = setOf(Zone.BATTLEFIELD),
                    filter = GameObjectFilter.Any.withStatePredicate(StatePredicate.IsEntity(t)),
                    sourceController = sourceController
                ),
                EffectTarget.Controller
            )
        }
    }

    init {
        test("a lock pinned to the target, against opponents, shields that creature") {
            TargetPolarityAnalyzer.forSpell(lockOnly(Player.EachOpponent)) shouldBe listOf(TargetPolarity.BENEFICIAL)
        }

        test("Vines of Vastwood aims at a creature of its caster's") {
            TargetPolarityAnalyzer.forSpell(cardRegistry.getCard("Vines of Vastwood")!!) shouldBe
                listOf(TargetPolarity.BENEFICIAL)
        }

        test("a lock that binds everyone, its caster included, is not read as a shield") {
            TargetPolarityAnalyzer.forSpell(lockOnly(Player.Each)) shouldBe listOf(TargetPolarity.UNKNOWN)
        }
    }
}
