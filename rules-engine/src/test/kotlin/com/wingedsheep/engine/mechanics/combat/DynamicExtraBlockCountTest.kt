package com.wingedsheep.engine.mechanics.combat

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.scripting.CanBlockAdditionalForCreatureGroup
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Engine coverage for `CanBlockAdditionalForCreatureGroup.dynamicCount` — "can block an
 * additional creature each combat for each Equipment attached to this creature".
 *
 * The count is evaluated at projection time, so it follows the creature's live attachments
 * (and only the kind it names: an Aura adds nothing), and a fixed-count instance on the same
 * creature still stacks with it.
 */
class DynamicExtraBlockCountTest : ScenarioTestBase() {

    private val legion = card("Test Shield Wall") {
        manaCost = "{3}{W}"
        typeLine = "Creature — Soldier"
        power = 2
        toughness = 4
        staticAbility {
            ability = CanBlockAdditionalForCreatureGroup(
                filter = GroupFilter.source(),
                dynamicCount = DynamicAmounts.equipmentAttachedToSelf()
            )
        }
    }

    private val doubleWall = card("Test Double Wall") {
        manaCost = "{3}{W}"
        typeLine = "Creature — Soldier"
        power = 2
        toughness = 4
        staticAbility {
            ability = CanBlockAdditionalForCreatureGroup(
                filter = GroupFilter.source(),
                dynamicCount = DynamicAmounts.equipmentAttachedToSelf()
            )
        }
        staticAbility {
            ability = CanBlockAdditionalForCreatureGroup(count = 1, filter = GroupFilter.source())
        }
    }

    private val buckler = card("Test Buckler") {
        manaCost = "{1}"
        typeLine = "Artifact — Equipment"
    }

    private val greaves = card("Test Greaves") {
        manaCost = "{1}"
        typeLine = "Artifact — Equipment"
    }

    private val ward = card("Test Ward Aura") {
        manaCost = "{W}"
        typeLine = "Enchantment — Aura"
    }

    init {
        cardRegistry.register(listOf(legion, doubleWall, buckler, greaves, ward))

        test("no Equipment attached grants no additional block") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Test Shield Wall")
                .build()
            game.state.projectedState.getAdditionalBlockCount(game.findPermanent("Test Shield Wall")!!) shouldBe 0
        }

        test("each attached Equipment adds one block; an Aura adds none") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Test Shield Wall")
                .withCardAttachedTo(1, "Test Buckler", "Test Shield Wall")
                .withCardAttachedTo(1, "Test Greaves", "Test Shield Wall")
                .withCardAttachedTo(1, "Test Ward Aura", "Test Shield Wall")
                .build()
            withClue("two Equipment, one Aura") {
                game.state.projectedState.getAdditionalBlockCount(game.findPermanent("Test Shield Wall")!!) shouldBe 2
            }
        }

        test("a fixed extra block stacks with the dynamic one") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Test Double Wall")
                .withCardAttachedTo(1, "Test Buckler", "Test Double Wall")
                .build()
            game.state.projectedState.getAdditionalBlockCount(game.findPermanent("Test Double Wall")!!) shouldBe 2
        }
    }
}
