package com.wingedsheep.engine.triggers

import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedTriggeredAbility
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * "All Slivers have '<triggered ability>'" — a triggered ability a permanent grants a group. Whether
 * a permanent has it is decided by the battlefield when the event happened, not by the battlefield
 * after it: a leaves-the-battlefield ability looks back to before the event (CR 603.10a), and any
 * other event in the same batch happened while the granter was still there. So a lord that dies
 * alongside the creatures it watches, or after the damage it granted a trigger for, still granted
 * the ability — for the permanents that stay (its grants lent back for those events) and for those
 * that leave with it (their lord grants frozen on their exit snapshot). Vampiric Sliver's
 * 2006-09-25 ruling is the printed case.
 */
class GroupGrantLookBackTest : FunSpec({

    // "All Sliver creatures have 'Whenever another creature dies, you gain 1 life.'"
    val lord = card("Look-Back Hivelord") {
        manaCost = "{0}"
        typeLine = "Creature — Sliver"
        power = 1
        toughness = 1
        staticAbility {
            ability = GrantTriggeredAbility(
                ability = grantedTriggeredAbility {
                    trigger = Triggers.another(GameObjectFilter.Creature).dies()
                    effect = Effects.GainLife(1)
                },
                filter = GroupFilter(GameObjectFilter.Creature.withSubtype(Subtype.SLIVER)),
            )
        }
    }

    // "All Sliver creatures have 'Whenever this creature is dealt damage, you gain 1 life.'"
    val damageLord = card("Look-Back Painlord") {
        manaCost = "{0}"
        typeLine = "Creature — Sliver"
        power = 1
        toughness = 1
        staticAbility {
            ability = GrantTriggeredAbility(
                ability = grantedTriggeredAbility {
                    trigger = Triggers.self.isDealtDamage()
                    effect = Effects.GainLife(1)
                },
                filter = GroupFilter(GameObjectFilter.Creature.withSubtype(Subtype.SLIVER)),
            )
        }
    }

    val hive = card("Look-Back Hive") {
        manaCost = "{0}"
        typeLine = "Creature — Sliver"
        power = 4
        toughness = 4
    }

    val bear = card("Look-Back Cub") {
        manaCost = "{0}"
        typeLine = "Creature — Bear"
        power = 2
        toughness = 2
    }

    // One instruction: 2 damage to each creature, so the 1/1 lord and the 2/2 die together.
    val sweep = card("Look-Back Sweep") {
        manaCost = "{0}"
        typeLine = "Sorcery"
        spell {
            effect = Effects.ForEachInGroup(GroupFilter(GameObjectFilter.Creature), Effects.DealDamage(2, EffectTarget.IterationEntity))
        }
    }

    // Two instructions: the first target is destroyed, then the second — two separate events.
    val twoKills = card("Look-Back Double Kill") {
        manaCost = "{0}"
        typeLine = "Sorcery"
        spell {
            val first = target(TargetFilter(GameObjectFilter.Creature))
            val second = target(TargetFilter(GameObjectFilter.Creature))
            effect = Effects.Composite(listOf(Effects.Destroy(first), Effects.Destroy(second)))
        }
    }

    fun GameTestDriver.cast(name: String, targets: List<EntityId> = emptyList()) {
        castSpell(player1, putCardInHand(player1, name), targets).error shouldBe null
        var guard = 0
        while (state.stack.isNotEmpty() && guard++ < 20) bothPass()
    }

    fun setup(vararg creatures: String): Pair<GameTestDriver, List<EntityId>> {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(lord, damageLord, hive, bear, sweep, twoKills))
        driver.initMirrorMatch(deck = Deck.of("Plains" to 40))
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return driver to creatures.map { driver.putCreatureOnBattlefield(driver.player1, it) }
    }

    test("a lord dying with another creature still granted its dies trigger — to the Sliver that stays and to itself") {
        val (driver, _) = setup("Look-Back Hivelord", "Look-Back Hive", "Look-Back Cub")
        driver.cast("Look-Back Sweep")
        withClue("the lord and the Cub died, the Hive survived") {
            driver.findPermanent(driver.player1, "Look-Back Hivelord") shouldBe null
            driver.findPermanent(driver.player1, "Look-Back Cub") shouldBe null
            (driver.findPermanent(driver.player1, "Look-Back Hive") != null) shouldBe true
        }
        withClue("Hive sees the lord and the Cub die (2), the lord sees the Cub die (1)") {
            driver.getLifeTotal(driver.player1) shouldBe 23
        }
    }

    test("a lord destroyed by an earlier instruction no longer grants the ability for a later death") {
        val (driver, ids) = setup("Look-Back Hivelord", "Look-Back Hive", "Look-Back Cub")
        val (lordId, _, cubId) = ids
        driver.cast("Look-Back Double Kill", listOf(lordId, cubId))
        withClue("only the lord's own death, which the Hive sees while the lord is still granting it") {
            driver.getLifeTotal(driver.player1) shouldBe 21
        }
    }

    test("a lord destroyed by a later instruction still granted the ability when the earlier death happened") {
        val (driver, ids) = setup("Look-Back Hivelord", "Look-Back Hive", "Look-Back Cub")
        val (lordId, _, cubId) = ids
        driver.cast("Look-Back Double Kill", listOf(cubId, lordId))
        withClue("the Hive and the lord see the Cub die (2), the Hive sees the lord die (1)") {
            driver.getLifeTotal(driver.player1) shouldBe 23
        }
    }

    test("damage dealt in the same instruction that kills the lord triggers the ability it granted") {
        val (driver, _) = setup("Look-Back Painlord", "Look-Back Hive")
        driver.cast("Look-Back Sweep")
        withClue("the lord died to the sweep") {
            driver.findPermanent(driver.player1, "Look-Back Painlord") shouldBe null
        }
        withClue("the Hive and the lord were both dealt damage while the lord granted the ability") {
            driver.getLifeTotal(driver.player1) shouldBe 22
        }
    }
})
