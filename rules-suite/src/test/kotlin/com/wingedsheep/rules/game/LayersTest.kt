package com.wingedsheep.rules.game

import com.wingedsheep.engine.core.*
import com.wingedsheep.rules.support.*
import com.wingedsheep.sdk.core.*
import com.wingedsheep.sdk.dsl.*
import com.wingedsheep.sdk.model.*
import com.wingedsheep.sdk.scripting.*
import com.wingedsheep.sdk.scripting.costs.*
import com.wingedsheep.sdk.scripting.conditions.*
import com.wingedsheep.sdk.scripting.effects.*
import com.wingedsheep.sdk.scripting.events.*
import com.wingedsheep.sdk.scripting.filters.unified.*
import com.wingedsheep.sdk.scripting.references.*
import com.wingedsheep.sdk.scripting.targets.*
import com.wingedsheep.sdk.scripting.values.*
import com.wingedsheep.sdk.dsl.Targets
import io.kotest.matchers.*
import io.kotest.matchers.collections.*
import com.wingedsheep.sdk.scripting.GameObjectFilter as Filter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter as Group
import com.wingedsheep.sdk.scripting.values.DynamicAmount as Amount

/** The order in which continuous effects apply. Each effect on its own is tested in `statics/`. */
class LayersTest : RulesTest({

    fun lord(types: Filter, power: Int = 1) = enchantment { staticAbility { ability = ModifyStats(power, power, Group(types)) } }
    fun base(p: Int, t: Int) = targeting(TargetFilter.Creature) { Effects.SetBasePowerAndToughness(p, t, it) }

    section("Between layers") {
        rule("613.1", "a type gained anywhere counts for an effect that asks for it") {
            val land = you.controls(land())
            you.controls(lord(Filter.Creature))
            you.does(land) { Effects.BecomeCreature(it, 2, 2) }
            land.stats shouldBe (3 to 3)
        }
        rule("613.1b", "so does a change of controller") {
            val bear = opponent.controls(creature(2, 2))
            you.controls(lord(Filter.Creature.youControl()))
            you.does(bear) { Effects.GainControl(it) }
            bear.stats shouldBe (3 to 3)
        }
        rule("613.6", "an effect that starts to apply in one layer keeps applying after its ability is gone") {
            val bear = you.controls(creature(2, 2, Keyword.FLYING))
            you.controls(static(LoseAllAbilities(Group(Filter.Creature))))
            you.controls(static(GrantKeyword(Keyword.TRAMPLE, Group(Filter.Creature))))
            ((bear has Keyword.FLYING) to (bear has Keyword.TRAMPLE)) shouldBe (false to true)
        }
    }

    section("Power and toughness") {
        rule("613.4", "set, then changed, then switched, in whatever order they came") {
            val bear = you.controls(creature(2, 2)).withCounters(CounterType.PLUS_ONE_PLUS_ONE, 1)
            you.does(bear) { Effects.SwitchPowerToughness(it) }
            you.does(bear) { Effects.ModifyStats(3, 0, it) }
            you.resolves(base(1, 5), bear)
            bear.stats shouldBe (6 to 5)
        }
        rule("613.7a", "of two effects that set it, the later wins") {
            val bear = you.controls(creature(2, 2))
            you.resolves(base(0, 1), bear)
            you.resolves(base(4, 4), bear)
            bear.stats shouldBe (4 to 4)
        }
        rule("613.4c", "every copy of a lord adds its own bonus") {
            val bear = you.controls(creature(2, 2))
            repeat(2) { you.controls(lord(Filter.Creature)) }
            bear.stats shouldBe (4 to 4)
        }
    }

    section("Abilities") {
        rule("613.7a", "of a gain and a loss, the later wins") {
            val bear = you.controls(creature(2, 2))
            val (flying, nothing) = static(GrantKeyword(Keyword.FLYING, Group(Filter.Creature))) to static(LoseAllAbilities(Group(Filter.Creature)))
            you.controls(flying)
            you.controls(nothing)
            (bear has Keyword.FLYING) shouldBe false
            you.controls(flying)
            (bear has Keyword.FLYING) shouldBe true
        }
        // What the ability is, given to a group or by an Aura, and what shows that a creature has it.
        fun dies() = TriggeredAbility.create(Triggers.self.dies(), gainLife())
        fun hurt() = TriggeredAbility.create(Triggers.self.isDealtDamage(), gainLife())
        val ward = WardCost.Mana("{2}")
        val abilities = listOf<Triple<String, List<() -> StaticAbility>, Game.(Obj) -> Unit>>(
            Triple("a dies trigger", listOf({ GrantTriggeredAbility(dies()) }, { GrantTriggeredAbility(dies(), Group(Filter.Creature)) })) { you.does(it) { bear -> Effects.Destroy(bear) } },
            Triple("a damage trigger", listOf({ GrantTriggeredAbility(hurt()) }, { GrantTriggeredAbility(hurt(), Group(Filter.Creature)) })) { you.resolves(damageSpell(1), it) },
            Triple("an activated ability", listOf(
                { GrantActivatedAbility(grantedActivatedAbility { cost = Costs.Free; effect = gainLife() }) },
                { GrantActivatedAbility(grantedActivatedAbility { cost = Costs.Free; effect = gainLife() }, Group(Filter.Creature)) },
            )) {
                if (runCatching { you.activates(it) }.isSuccess) resolve()
            },
            Triple("ward", listOf({ GrantWard(ward) }, { GrantWard(ward, Group(Filter.Creature)) })) {
                opponent.casts(damageSpell(1), it)
                resolve()
                if (it.damage == 0) you.does(gainLife())
            },
        )
        for ((what, given, use) in abilities) rule("613.7a", "$what, gained by an Aura or by every creature, is lost to a later loss and kept after an earlier one") {
            for ((all, gives) in given.withIndex()) {
                fun lifeAfter(vararg order: String): Int {
                    val bear = you.controls(creature(2, 9))
                    val sources = mutableListOf<Obj>()
                    for (step in order) when {
                        step == "loss" -> you.does(bear) { Effects.RemoveAllAbilities(it) }
                        all == 1 -> sources += you.controls(enchantment { staticAbility { ability = gives() } })
                        else -> sources += you.casts(aura { staticAbility { ability = gives() } }, bear).also { resolve() }
                    }
                    val before = you.life
                    use(bear)
                    val gained = you.life - before
                    (sources + bear).filter { it.zone == Zone.BATTLEFIELD }.forEach { you.does(it) { gone -> Effects.Exile(gone) } }
                    return gained
                }
                lifeAfter("gain") shouldBe 1
                lifeAfter("gain", "loss") shouldBe 0
                lifeAfter("loss", "gain") shouldBe 1
                lifeAfter("loss", "gain", "loss") shouldBe 0
            }
        }
    }

    section("Dependency") {
        rule("613.8b", "within one layer too, before timestamps are asked") {
            val swamp = you.controls(land("Basic Land — Swamp", name = "Swamp"))
            you.controls(static(SetLandTypesForGroup(Group(Filter.Land.withSubtype("Forest")), setOf("Island"))))
            you.controls(static(SetLandTypesForGroup(Group(Filter.Land), setOf("Forest"))))
            swamp.subtypes shouldBe setOf("Island")
        }
        rule("613.8a", "an effect waits for one that changes what it applies to, however old it is") {
            val swamp = you.controls(land("Basic Land — Swamp", name = "Swamp"))
            you.controls(static(GrantKeyword(Keyword.INDESTRUCTIBLE, Group(Filter.Land.withSubtype("Forest")))))
            you.controls(static(SetLandTypesForGroup(Group(Filter.Land), setOf("Forest"))))
            (swamp has Keyword.INDESTRUCTIBLE) shouldBe true
        }
        rule("613.7a", "a card in a graveyard gives nothing once it has lost its abilities there") {
            val bear = you.controls(creature(2, 2))
            you.hasInGraveyard(creature(2, 2) { staticAbility { activeZones = setOf(Zone.GRAVEYARD); ability = GrantKeyword(Keyword.HASTE, Group(Filter.Creature)) } })
            (bear has Keyword.HASTE) shouldBe true
            you.controls(static(LoseAllAbilities.cardsInGraveyards()))
            (bear has Keyword.HASTE) shouldBe false
        }
        rule("613.8a", "one that asks for a keyword, or for no abilities, waits for one that gives a keyword") {
            val bear = you.controls(creature(2, 2))
            you.controls(static(GrantKeyword(Keyword.TRAMPLE, Group(Filter.Creature.withKeyword(Keyword.FLYING)))))
            you.controls(static(GrantKeyword(Keyword.HASTE, Group(Filters.CreatureWithNoAbilities))))
            (bear has Keyword.HASTE) shouldBe true
            you.controls(static(GrantKeyword(Keyword.FLYING, Group(Filter.Creature))))
            listOf(Keyword.FLYING, Keyword.TRAMPLE, Keyword.HASTE).map { bear has it } shouldBe listOf(true, true, false)
        }
        rule("613.8b", "effects that wait for each other apply in the order they came") {
            val lands = listOf("Forest", "Island").map { you.controls(land("Basic Land — $it", name = it)) }
            for ((from, to) in listOf("Forest" to "Island", "Island" to "Forest"))
                you.controls(static(SetLandTypesForGroup(Group(Filter.Land.withSubtype(from)), setOf(to))))
            lands.map { it.subtypes } shouldBe List(2) { setOf("Forest") }
        }
    }
})
