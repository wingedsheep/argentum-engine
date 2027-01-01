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

        // "This creature is black, gets +1/+1 and has [parts]": one effect, begun in layer 5.
        fun black(vararg parts: StaticAbility, group: Group = Group.source()) =
            CompositeStaticAbility(listOf(SetColors(setOf(Color.BLACK), group), ModifyStats(1, 1, group), *parts))
        fun holder(ability: () -> StaticAbility) = creature(2, 2) { staticAbility { this.ability = ability() } }
        fun own(ability: ActivatedAbility) = GrantStaticAbility(GrantActivatedAbility(ability, Group.source()), Group.source())
        fun Game.isOffered(bear: Obj) = you.legalActions.any { it is ActivateAbility && it.sourceId == bear.id }
        fun loss() = static(LoseAllAbilities(Group(Filter.Creature)))
        val others = Group(Filter.Creature, excludeSelf = true)
        val parts = listOf<Triple<String, () -> StaticAbility, Game.(Obj) -> Boolean>>(
            Triple("a keyword", { GrantKeyword(Keyword.FLYING, Group.source()) }) { it has Keyword.FLYING },
            Triple("protection", { GrantProtection(Color.RED, Group.source()) }) { state.projectedState.hasKeyword(it.id, "PROTECTION_FROM_RED") },
            Triple("an activated ability", { own(grantedActivatedAbility { cost = Costs.Free; effect = gainLife() }) }) { isOffered(it) },
            Triple("a mana ability", { own(grantedActivatedAbility { cost = Costs.Free; manaAbility = true; effect = Effects.AddMana(Color.GREEN) }) }) { isOffered(it) },
            Triple("another static ability", { GrantStaticAbility(NoMaximumHandSize(), Group.source()) }) {
                state.projectedState.getStaticAbilities(it.id).any { held -> held is NoMaximumHandSize }
            },
        )
        for ((what, part, isThere) in parts) rule("613.7a", "$what in an effect begun before layer 6 is lost to a later loss and kept after an earlier one") {
            fun check(bear: Obj, kept: Boolean) =
                Triple(bear.colors, bear.stats, isThere(bear)) shouldBe Triple(setOf("BLACK"), 3 to 3, kept)
            val older = you.controls(holder { black(part()) })
            check(older, true)
            you.controls(loss())
            check(older, false)
            check(you.controls(holder { black(part()) }), true)
        }
        rule("613.7a", "such an effect has its permanent's timestamp, not that of the moment its condition came true") {
            val bear = you.controls(creature(2, 2) {
                staticAbility { condition = Conditions.CardsInGraveyardAtLeast(9); ability = black(GrantKeyword(Keyword.FLYING, Group.source())) }
            })
            you.does(bear) { Effects.RemoveAllAbilities(it) }
            bear.stats shouldBe (2 to 2)
            repeat(9) { you.hasInGraveyard(land()) }
            Triple(bear.colors, bear.stats, bear has Keyword.FLYING) shouldBe Triple(setOf("BLACK"), 3 to 3, false)
        }
        rule("613.8a", "an effect begun in layer 6 waits for the loss of its ability instead, and never applies") {
            you.controls(loss())
            val bear = you.controls(holder { CompositeStaticAbility(listOf(ModifyStats(1, 1, Group.source()), GrantKeyword(Keyword.FLYING, Group.source()))) })
            (bear.stats to (bear has Keyword.FLYING)) shouldBe ((2 to 2) to false)
        }
        rule("613.6", "one begun earlier goes on for other permanents too, and each keeps what no later loss takes from it") {
            fun flies(vararg order: String): Boolean {
                val bear = you.controls(creature(2, 2))
                val made = mutableListOf(bear)
                for (step in order) when (step) {
                    "lord" -> made += you.controls(holder { black(GrantKeyword(Keyword.FLYING, others), group = others) })
                    "lord loses" -> you.does(made.last()) { Effects.RemoveAllAbilities(it) }
                    "bear loses" -> you.does(bear) { Effects.RemoveAllAbilities(it) }
                    else -> made += you.controls(loss())
                }
                (bear.colors to bear.stats) shouldBe (setOf("BLACK") to (3 to 3))
                return (bear has Keyword.FLYING).also { made.forEach { you.does(it) { gone -> Effects.Exile(gone) } } }
            }
            flies("lord", "lord loses") shouldBe true
            flies("bear loses", "lord", "lord loses") shouldBe true
            flies("lord", "bear loses", "lord loses") shouldBe false
            flies("lord", "all lose") shouldBe false
            flies("all lose", "lord") shouldBe true
        }
        rule("613.6", "so does the effect of a static ability one begun earlier grants") {
            fun bonus(group: Group) = GrantStaticAbility(ModifyStats(1, 1, Group.source()), group)
            fun self() = you.controls(holder { black(bonus(Group.source())) })
            val older = self()
            older.stats shouldBe (4 to 4)
            val loss = you.controls(loss())
            (older.stats to self().stats) shouldBe ((3 to 3) to (4 to 4))
            you.does(loss) { Effects.Exile(it) }

            val slivers = Group(Filter.Creature.withSubtype("Sliver"), excludeSelf = true)
            fun stats(vararg order: String, bearType: String = "Creature — Sliver"): Pair<Int?, Int?> {
                val bear = you.controls(creature(2, 2, type = bearType))
                val made = mutableListOf(bear)
                for (step in order) when (step) {
                    "lord" -> made += you.controls(holder { black(bonus(slivers), group = slivers) })
                    "lord loses" -> you.does(made.last()) { Effects.RemoveAllAbilities(it) }
                    "bear loses" -> you.does(bear) { Effects.RemoveAllAbilities(it) }
                    "all are Slivers" -> made.add(0, you.controls(static(GrantSubtype("Sliver", Group(Filter.Creature)))))
                    else -> made += you.controls(loss())
                }
                bear.colors shouldBe setOf("BLACK")
                return bear.stats.also { made.forEach { you.does(it) { gone -> Effects.Exile(gone) } } }
            }
            stats("lord", "lord loses") shouldBe (4 to 4)
            stats("bear loses", "lord", "lord loses") shouldBe (4 to 4)
            stats("lord", "bear loses", "lord loses") shouldBe (3 to 3)
            stats("lord", "all lose") shouldBe (3 to 3)
            stats("all lose", "lord") shouldBe (4 to 4)
            stats("all are Slivers", "lord", "lord loses", bearType = "Creature — Bear") shouldBe (4 to 4)
        }
        rule("613.7a", "and such a static ability's own grant is lost to a later loss, whoever else that loss reaches") {
            fun type(name: String) = Group(Filter.Creature.withSubtype(name))
            you.controls(creature(2, 2, type = "Creature — Sliver"))
            val wall = you.controls(creature(2, 2, type = "Creature — Wall"))
            val sliver = type("Sliver")
            you.controls(holder { black(GrantStaticAbility(GrantKeyword(Keyword.FLYING, type("Wall")), sliver), group = sliver) })
            wall has Keyword.FLYING shouldBe true
            you.controls(static(LoseAllAbilities(Group(Filter.Creature.notSubtype(Subtype("Sliver"))))))
            wall has Keyword.FLYING shouldBe false
        }
        rule("613.6", "\"loses all abilities and has flying\" in one effect leaves the flying") {
            val bear = you.controls(creature(2, 2, Keyword.TRAMPLE) {
                staticAbility { ability = black(GrantKeyword(Keyword.FLYING, Group.source()), LoseAllAbilities(Group.source())) }
            })
            listOf(Keyword.FLYING, Keyword.TRAMPLE).map { bear has it } shouldBe listOf(true, false)
        }
        rule("613.7", "\"loses all abilities and has a static ability\" in one effect leaves that ability working") {
            val bear = you.controls(creature(2, 2, Keyword.TRAMPLE))
            you.controls(static(CompositeStaticAbility(listOf(
                LoseAllAbilities(Group(Filter.Creature)), GrantStaticAbility(ModifyStats(1, 1, Group.source()), Group(Filter.Creature))
            ))))
            (bear.stats to (bear has Keyword.TRAMPLE)) shouldBe ((3 to 3) to false)
        }
        rule("613.7", "two that take each other's ability both go on, in the order they came") {
            val keywords = listOf(Keyword.FLYING, Keyword.TRAMPLE)
            val bear = you.controls(creature(2, 2))
            val (older, newer) = keywords.map { you.controls(holder { black(LoseAllAbilities(others), GrantKeyword(it, others), group = others) }) }
            listOf(bear, older, newer).map { one -> keywords.filter { one has it } } shouldBe
                listOf(listOf(Keyword.TRAMPLE), listOf(Keyword.TRAMPLE), listOf(Keyword.FLYING))
            listOf(bear, older, newer).map { it.stats } shouldBe listOf(4 to 4, 3 to 3, 3 to 3)
        }
        rule("613.7", "a loss that is part of one keeps its place after its source loses the ability") {
            val walls = Group(Filter.Creature.withSubtype("Wall"))
            val wall = you.controls(creature(2, 2, type = "Creature — Wall"))
            val source = you.controls(holder { black(LoseAllAbilities(walls), group = walls) })
            you.controls(static(GrantKeyword(Keyword.FLYING, walls)))
            you.does(source) { Effects.RemoveAllAbilities(it) }
            (wall.colors to (wall has Keyword.FLYING)) shouldBe (setOf("BLACK") to true)
        }
        rule("613.6", "one that chose its objects by their abilities keeps them, and doesn't wait for changes to those abilities") {
            val flyer = you.controls(creature(2, 2, Keyword.FLYING))
            val bear = you.controls(creature(2, 2))
            for ((group, keyword) in listOf(Group(Filter.Creature.withKeyword(Keyword.FLYING)) to Keyword.VIGILANCE, Group(Filters.CreatureWithNoAbilities) to Keyword.HASTE))
                you.controls(static(black(GrantKeyword(keyword, group), group = group)))
            fun check(vigilance: Boolean, haste: Boolean) {
                ((flyer has Keyword.VIGILANCE) to (bear has Keyword.HASTE)) shouldBe (vigilance to haste)
                listOf(flyer, bear).map { it.colors to it.stats } shouldBe List(2) { setOf("BLACK") to (3 to 3) }
            }
            check(vigilance = true, haste = true)
            you.controls(static(GrantKeyword(Keyword.REACH, Group(Filter.Creature))))
            you.does(flyer) { Effects.RemoveKeyword(Keyword.FLYING, it) }
            check(vigilance = true, haste = true)
            you.controls(loss())
            check(vigilance = false, haste = false)
        }
        rule("613.8a", "so another effect that asks for creatures with no abilities waits for it") {
            val bear = you.controls(creature(2, 2))
            val plain = Group(Filters.CreatureWithNoAbilities)
            you.controls(static(GrantKeyword(Keyword.TRAMPLE, plain)))
            you.controls(static(black(GrantKeyword(Keyword.HASTE, plain), group = plain)))
            listOf(Keyword.HASTE, Keyword.TRAMPLE).map { bear has it } shouldBe listOf(true, false)
        }
        rule("613.6", "each part of an effect applies to its own objects") {
            val yours = Group.AllCreaturesYouControl
            val elk = you.controls(creature(2, 2, type = "Creature — Elk"))
            val theirs = opponent.controls(creature(2, 2))
            val lieutenant = you.controls(holder { CompositeStaticAbility(listOf(ModifyStats(2, 2, Group.source()), GrantKeyword(Keyword.VIGILANCE, yours))) })
            listOf(lieutenant, elk, theirs).map { it.stats to (it has Keyword.VIGILANCE) } shouldBe
                listOf((4 to 4) to true, (2 to 2) to true, (2 to 2) to false)
            you.does(lieutenant) { Effects.Exile(it) }

            val source = you.controls(holder {
                CompositeStaticAbility(listOf(
                    GrantSubtype("Goblin", Group.source()), GrantSubtype("Wall", Group(Filter.Creature.withSubtype("Elk"))),
                    SetColors(setOf(Color.BLACK), yours), ModifyStats(1, 1, others)
                ))
            })
            fun check() {
                listOf(source, elk, theirs).map { one -> listOf("Goblin", "Wall").filter { state.projectedState.hasSubtype(one.id, it) } } shouldBe
                    listOf(listOf("Goblin"), listOf("Wall"), emptyList())
                listOf(source, elk, theirs).map { ("BLACK" in it.colors) to it.stats } shouldBe
                    listOf(true to (2 to 2), true to (3 to 3), false to (3 to 3))
            }
            check()
            you.does(source) { Effects.RemoveAllAbilities(it) }
            check()
        }
        rule("613.8a", "and a part that asks for an ability in layer 6 waits for the effects that give it") {
            val flyers = Group(Filter.Creature.withKeyword(Keyword.FLYING))
            val bear = you.controls(creature(2, 2))
            you.controls(holder { CompositeStaticAbility(listOf(SetColors(setOf(Color.BLACK), Group.source()), GrantKeyword(Keyword.HASTE, flyers))) })
            bear has Keyword.HASTE shouldBe false
            you.controls(static(GrantKeyword(Keyword.FLYING, Group(Filter.Creature))))
            bear has Keyword.HASTE shouldBe true
        }
        rule("305.7", "no part applies once its land has lost the ability to a new land type") {
            val bear = you.controls(creature(2, 2))
            you.controls(land {
                staticAbility {
                    ability = CompositeStaticAbility(listOf(GrantSubtype("Wall", Group(Filter.Creature)), ModifyStats(1, 1, Group.AllCreaturesYouControl)))
                }
            })
            fun seen() = state.projectedState.hasSubtype(bear.id, "Wall") to bear.stats
            seen() shouldBe (true to (3 to 3))
            you.controls(static(SetLandTypesForGroup(Group(Filter.Land), setOf("Mountain"))))
            seen() shouldBe (false to (2 to 2))
        }
        rule("613.7a", "the order holds on a board where layer 4 moved who has a granted ability") {
            val bear = you.controls(holder { black(GrantKeyword(Keyword.FLYING, Group.source())) })
            you.controls(static(GrantStaticAbility(ModifyStats(1, 1, Group.source()), Group(Filter.Creature.withSubtype("Sliver")))))
            you.controls(static(GrantSubtype("Sliver", Group(Filter.Creature))))
            bear.stats shouldBe (4 to 4)
            you.does(bear) { Effects.RemoveAllAbilities(it) }
            Triple(bear.colors, bear.stats, bear has Keyword.FLYING) shouldBe Triple(setOf("BLACK"), 3 to 3, false)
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
        val sizedByItself = SetBasePowerToughnessDynamicStatic(Amount.Fixed(5), Amount.Fixed(5))
        fun allTwoTwo() = static(SetBasePowerToughnessStatic(2, 2, Group(Filter.Creature)))
        rule("613.4a", "what a creature says about its own size comes first, even if it entered last") {
            you.controls(allTwoTwo())
            you.controls(creature(1, 1) { staticAbility { ability = sizedByItself } }).stats shouldBe (2 to 2)
            you.does(Effects.CreateToken(1, 1, creatureTypes = setOf("Elemental"), staticAbilities = listOf(sizedByItself)))
            you.tokens.single().stats shouldBe (2 to 2)
        }
        rule("604.3a", "an ability that is conditional, granted or about other creatures says nothing about its own size") {
            you.controls(allTwoTwo())
            you.controls(creature(1, 1) {
                staticAbility { ability = sizedByItself; condition = Conditions.YouControl(Filter.Creature) }
            }).stats shouldBe (5 to 5)
            val bear = you.controls(creature(1, 1, name = "Bear"))
            bear.stats shouldBe (2 to 2)
            you.controls(static(GrantStaticAbility(sizedByItself, Group(Filter.Creature.named("Bear")))))
            bear.stats shouldBe (5 to 5)
            val other = you.controls(creature(1, 1, name = "Elk"))
            you.controls(static(SetBasePowerToughnessDynamicStatic(Amount.Fixed(4), Amount.Fixed(4), Group(Filter.Creature.named("Elk")))))
            other.stats shouldBe (4 to 4)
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
        rule("613.7c", "a keyword counter gives its keyword as of when the latest of its kind was put on") {
            val bear = you.controls(creature(2, 2))
            fun flies(vararg order: Effect): Boolean {
                order.forEach { you.does(it) }
                return bear has Keyword.FLYING
            }
            val all = Filter.Creature
            val counter = Effects.ForEachInGroup(Group(all)) { Effects.AddCounters(CounterType.FLYING, 1, it) }
            val loss = Effects.ForEachInGroup(Group(all)) { Effects.RemoveAllAbilities(it) }
            val noFlying = Effects.ForEachInGroup(Group(all)) { Effects.RemoveKeyword(Keyword.FLYING, it) }
            flies(counter) shouldBe true
            flies(loss) shouldBe false
            flies(counter) shouldBe true
            flies(noFlying) shouldBe false
            flies(loss then counter) shouldBe true
            flies(Effects.ForEachInGroup(Group(all)) {
                Effects.AddCounters(CounterType.CHARGE, 1, it) then Effects.RemoveAllCountersOfType(CounterType.CHARGE, it)
            }) shouldBe true
            flies(counter then loss) shouldBe false
        }
        rule("613.7c", "so an older exalted counter is lost along with the other abilities, and a newer one counts for itself") {
            val bear = you.controls(creature(2, 2, Keyword.EXALTED)).withCounters(CounterType.EXALTED, 2)
            you.does(bear) { Effects.RemoveAllAbilities(it, Duration.Permanent) }
            attack(bear); resolve()
            bear.stats shouldBe (2 to 2)
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            advanceTo(Step.PRECOMBAT_MAIN, you)
            bear.withCounters(CounterType.EXALTED, 1)
            attack(bear); resolve()
            bear.stats shouldBe (5 to 5)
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
        rule("613.8a", "animation of noncreature artifacts waits for artifact type removal") {
            val equipment = you.controls(permanent("Artifact — Equipment", cost = "{2}"))
            val artifacts = Group(Filter.Artifact.notCreature())
            you.controls(static(CompositeStaticAbility(listOf(
                GrantCardType("CREATURE", artifacts),
                SetBasePowerToughnessStatic(2, 2, artifacts)
            ))))
            equipment.types shouldBe setOf("ARTIFACT", "Equipment", "CREATURE")
            you.does(equipment) {
                Effects.ChangeColor(it, setOf(Color.BLUE)) then
                    Effects.GrantStaticAbility(RemoveCardType("ARTIFACT"), it, gainsAbility = false)
            }
            equipment.types shouldBe emptySet<String>()
            equipment.colors shouldBe setOf("BLUE")
            advanceToNextTurn()
            equipment.types shouldBe setOf("ARTIFACT", "Equipment", "CREATURE")
        }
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
        fact("a spell counts an extra name only while the graveyard card retains its printed ability") {
            you.hasInGraveyard(creature(1, 1, Keyword.HASTE, name = "Companion"))
            opponent.hasInGraveyard(creature(1, 1, name = "Original"))
            val count = Effects.Pipeline {
                val cards = gather(Zone.GRAVEYARD, Player.Each, Filter.Any.namedInGraveyard("Original", "Companion"))
                run(Effects.GainLife(cards.count))
            }
            you.does(count)
            you.life shouldBe 22
            you.controls(static(LoseAllAbilities.cardsInGraveyards()))
            you.does(count)
            you.life shouldBe 23
        }
        rule("613.7a", "a card in a graveyard gives nothing once it has lost its abilities there") {
            val bear = you.controls(creature(2, 2))
            you.hasInGraveyard(creature(2, 2) { staticAbility { activeZones = setOf(Zone.GRAVEYARD); ability = GrantKeyword(Keyword.HASTE, Group(Filter.Creature)) } })
            (bear has Keyword.HASTE) shouldBe true
            you.controls(static(LoseAllAbilities.cardsInGraveyards()))
            (bear has Keyword.HASTE) shouldBe false
        }
        rule("613.7d", "a card that gives a keyword from the graveyard does so as of when it got there") {
            val bear = you.controls(creature(2, 2))
            val giver = creature(2, 2) { staticAbility { activeZones = setOf(Zone.GRAVEYARD); ability = GrantKeyword(Keyword.HASTE, Group(Filter.Creature)) } }
            you.hasInGraveyard(giver)
            (bear has Keyword.HASTE) shouldBe true
            you.does(bear) { Effects.RemoveAllAbilities(it) }
            (bear has Keyword.HASTE) shouldBe false
            you.hasInGraveyard(giver)
            (bear has Keyword.HASTE) shouldBe true
        }
        rule("613.8a", "\"you control enchanted creature\" waits for whatever decides who you are") {
            val bear = you.controls(creature(2, 2))
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            val aura = opponent.resolves(aura { staticAbility { ability = ControlEnchantedPermanent } }, bear)
            bear.controller shouldBe opponent
            advanceTo(Step.PRECOMBAT_MAIN, you)
            you.does(aura) { Effects.GainControl(it) }
            listOf(aura, bear).map { it.controller } shouldBe listOf(you, you)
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
