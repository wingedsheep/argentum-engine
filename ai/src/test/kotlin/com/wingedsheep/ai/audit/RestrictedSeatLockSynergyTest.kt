package com.wingedsheep.ai.audit

import com.wingedsheep.ai.engine.knowledge.SynergyAxes
import com.wingedsheep.mtg.sets.MtgSetCatalog
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.PlayersCantPlayLands
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe

/**
 * A prohibition read from the restricted player's seat (`conditionFromCaster`) counts *their*
 * board: in Ward of Bones's "each opponent who controls more creatures than you", the condition's
 * `Player.You` is the opponent. Neither the creature-count reward walk nor the permanent-count
 * asks may read it as our own deck wanting creatures, artifacts or enchantments.
 */
class RestrictedSeatLockSynergyTest : FunSpec({

    test("Ward of Bones rewards nothing and asks for nothing") {
        val ward = MtgSetCatalog.all.flatMap { it.cards }.first { it.name == "Ward of Bones" }
        val profile = SynergyAxes.of(ward)
        profile.rewards.shouldBeEmpty()
        profile.asks.shouldBeEmpty()
    }

    test("the same count on the controller's seat is still read as ours") {
        val creatures = DynamicAmounts.battlefield(Player.You, GameObjectFilter.Creature).count()
        fun lock(name: String, fromCaster: Boolean) = card(name) {
            manaCost = "{3}"
            typeLine = "Artifact"
            staticAbility {
                ability = PlayersCantPlayLands(
                    Player.EachOpponent,
                    condition = Conditions.CompareAmounts(creatures, ComparisonOperator.GTE, 3),
                    conditionFromCaster = fromCaster,
                )
            }
        }
        SynergyAxes.of(lock("Own Seat Lock Probe", fromCaster = false)).rewards.isNotEmpty() shouldBe true
        SynergyAxes.of(lock("Their Seat Lock Probe", fromCaster = true)).rewards.shouldBeEmpty()
    }
})
