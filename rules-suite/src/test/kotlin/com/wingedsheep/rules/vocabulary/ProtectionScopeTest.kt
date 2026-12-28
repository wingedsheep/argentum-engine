package com.wingedsheep.rules.vocabulary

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
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.*
import io.kotest.matchers.collections.*
import com.wingedsheep.sdk.scripting.GameObjectFilter as Filter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter as Group
import com.wingedsheep.sdk.scripting.values.DynamicAmount as Amount

/** Everything a permanent can have protection from, beyond a color, and what it can't be targeted by. */
class ProtectionScopeTest : RulesTest({

    /** A creature with "{0}: Destroy target creature." */
    fun mage(cost: String = "{0}", type: String = "Creature — Wizard") = creature(1, 1, cost = cost, type = type) {
        activatedAbility { this.cost = Costs.Free; val t = target(TargetFilter.Creature); effect = Effects.Destroy(t) }
    }

    /** A permanent with protection from [scope] survives [yes] trying to destroy it; [no] can. */
    fun Section.from(words: String, scope: ProtectionScope, yes: CardDefinition, no: CardDefinition, setup: Game.() -> Unit = {}) = rule("702.16b", words) {
        setup()
        val knight = opponent.controls(creature(1, 1) { keywordAbility(KeywordAbility.Protection(scope)) })
        illegal { shoots(yes, knight) }
        shoots(no, knight)
        knight.onBattlefield shouldBe false
    }

    section("Protection from") {
        fact("an ability kind or the spells of a card type is nothing a player can have") {
            listOf(ProtectionScope.ActivatedAbilities, ProtectionScope.TriggeredAbilities, ProtectionScope.CardType("INSTANT", spellsOnly = true)).forEach {
                shouldThrow<IllegalArgumentException> { GrantProtectionToController(it) }
                shouldThrow<IllegalArgumentException> { Effects.GrantPlayerProtection(scope = it) }
            }
        }
        fun kill(cost: String) = targeting(TargetFilter.Creature, cost) { Effects.Destroy(it) }
        from("several colors", ProtectionScope.Colors(setOf(Color.RED, Color.BLUE)), kill("{U}"), kill("{G}"))
        from("multicolored", ProtectionScope.Multicolored, kill("{U}{G}"), kill("{U}"))
        from("colored spells", ProtectionScope.ColoredSpells, kill("{U}"), mage("{U}"))
        from("a card type", ProtectionScope.CardType("Creature"), mage(), kill("{0}"))
        from("creatures with two or more creature types", ProtectionScope.MultipleCreatureTypes,
            mage(type = "Creature — Elf Wizard"), mage())
        rule("702.16b", "noncreature permanents exclude spells and creatures") {
            val knight = opponent.controls(creature(1, 1) {
                keywordAbility(KeywordAbility.Protection(ProtectionScope.NoncreaturePermanents))
            })
            val device = you.controls(artifact {
                activatedAbility { cost = Costs.Free; effect = Effects.Destroy(target(TargetFilter.Creature)) }
            })
            illegal { you.activates(device, knight) }
            shoots(mage(), knight)
            knight.onBattlefield shouldBe false
        }
        from("a creature type", ProtectionScope.Subtype("Wizard"), mage(), mage(type = "Creature — Elf"))
        from("creatures without a subtype", ProtectionScope.Subtype("Spirit", "Creature", negated = true),
            mage(), mage(type = "Creature — Spirit"))
        rule("702.16b", "a dies trigger keeps the counters of its departed source when choosing targets") {
            val warded = opponent.controls(creature(1, 1) {
                keywordAbility(KeywordAbility.Protection(ProtectionScope.WithCounter(CounterType.CORRUPTION)))
            })
            val marked = you.controls(creature(1, 1) {
                triggeredAbility {
                    trigger = Triggers.self.dies()
                    val t = target(TargetFilter.Creature)
                    effect = Effects.Destroy(t)
                }
            }).withCounters(CounterType.CORRUPTION, 1)
            you.resolves(destroySpell, marked)
            stackSize shouldBe 0
            decision shouldBe null
            warded.onBattlefield shouldBe true
        }
        rule("608.2b", "rechecking targets sees counters gained before the ability source left") {
            val warded = opponent.controls(creature(1, 1) {
                keywordAbility(KeywordAbility.Protection(ProtectionScope.WithCounter(CounterType.CORRUPTION)))
            })
            val source = you.controls(mage())
            you.activates(source, warded)
            you.does(source) { Effects.AddCounters(CounterType.CORRUPTION, 1, it) }
            you.resolves(destroySpell, source)
            resolve()
            warded.onBattlefield shouldBe true
        }
        rule("702.16b", "the source of an ability has the specified counter") {
            val warded = opponent.controls(creature(1, 1) {
                keywordAbility(KeywordAbility.Protection(ProtectionScope.WithCounter(CounterType.CORRUPTION)))
            })
            val marked = you.controls(mage()).withCounters(CounterType.CORRUPTION, 1)
            illegal { you.activates(marked, warded) }
            val other = you.controls(mage()).withCounters(CounterType.PLUS_ONE_PLUS_ONE, 1)
            you.activates(other, warded)
            resolve()
            warded.onBattlefield shouldBe false
        }
        from("a supertype", ProtectionScope.Supertype("Legendary"), mage(type = "Legendary Creature — Wizard"), mage())
        from("mana values of a size", ProtectionScope.ManaValue(ComparisonOperator.GTE, 3), kill("{3}"), kill("{2}"))
        from("mana values of a parity", ProtectionScope.ManaValueParity(Parity.ODD), kill("{3}"), kill("{2}"))
        from("mana values of the other parity", ProtectionScope.ManaValueParity(Parity.EVEN), kill("{2}"), kill("{3}"))
        rule("702.16c", "Auras of that quality, which fall off") {
            val auras = listOf(
                ProtectionScope.Multicolored to ("{U}{G}" to "{U}"),
                ProtectionScope.ManaValue(ComparisonOperator.GTE, 3) to ("{3}" to "{2}"),
                ProtectionScope.ManaValueParity(Parity.ODD) to ("{3}" to "{2}"),
            )
            for ((scope, costs) in auras) {
                val bear = opponent.controls(creature(1, 1))
                val worn = costs.toList().map { you.resolves(aura(it), bear, paying = it) }
                you.does(bear) { Effects.GrantStaticAbility(GrantProtectionFromToGroup(scope, Group.source()), it) }
                worn.map { it.onBattlefield } shouldBe listOf(false, true)
            }
        }
        rule("702.16b", "permanents cast this turn") {
            val old = you.controls(mage())
            val new = you.resolves(mage())
            val eldrazi = opponent.controls(creature(1, 1) { keywordAbility(KeywordAbility.Protection(ProtectionScope.PermanentsCastThisTurn)) })
            illegal { you.activates(new, eldrazi) }
            you.activates(old, eldrazi)
        }
        rule("702.16b", "Ring-bearers") {
            val bearer = you.controls(mage())
            you.does(Effects.TheRingTemptsYou())
            if (decision != null) choose(bearer)
            val nazgul = opponent.controls(creature(1, 1) { keywordAbility(KeywordAbility.Protection(ProtectionScope.RingBearers)) })
            illegal { you.activates(bearer, nazgul) }
            you.activates(you.controls(mage()), nazgul)
        }
        rule("708.2", "mana values, of which a face-down creature has none, whatever its card costs") {
            val hidden = you.casts(creature(3, 3, cost = "{5}", text = { keywordAbility(KeywordAbility.morph("{5}")) }), paying = "{3}") { copy(castFaceDown = true) }
            resolve()
            val knight = opponent.controls(creature(1, 9) { keywordAbility(KeywordAbility.Protection(ProtectionScope.ManaValue(ComparisonOperator.GTE, 3))) })
            you.does(hidden, knight) { from, to -> Effects.DealDamage(Amount.Fixed(2), to, damageSource = from) }
            knight.damage shouldBe 2
        }
    }

    section("Protection from what was chosen as it entered") {
        /** As an artifact of yours enters you choose a [type], answering with [answer]; your creatures have protection from [scope]. */
        fun Section.chosen(
            words: String, type: ChoiceType, scope: ProtectionScope, yes: CardDefinition, no: CardDefinition, answer: Game.() -> Unit,
        ) = rule("607.2d", words) {
            you.casts(artifact {
                replacementEffect(EntersWithChoice(
                    type, modeOptions = listOf("Artifact", "Creature").map { com.wingedsheep.sdk.scripting.ModeOption(it, it) }, cardNamePool = CardNamePool.ANY,
                ))
                staticAbility { ability = GrantProtectionFromToGroup(scope, Group(Filter.Creature.youControl())) }
            })
            resolveTop()
            answer()
            val knight = you.controls(creature(1, 1))
            illegal { shoots(yes, knight, by = opponent) }
            shoots(no, knight, by = opponent)
            knight.onBattlefield shouldBe false
        }
        chosen("a card type", ChoiceType.MODE, ProtectionScope.ChosenCardType(ChoiceSlot.MODE), mage(), destroySpell) { chooseOption("Creature") }
        chosen("a creature type", ChoiceType.CREATURE_TYPE, ProtectionScope.ChosenSubtype(), mage(), mage(type = "Creature — Elf")) { chooseOption("Wizard") }
    }

    section("A player with protection") {
        rule("607.2d", "from the chosen card name") {
            val (named, other) = damageSpell(1) to damageSpell(1)
            opponent.holds(named)
            you.casts(artifact {
                replacementEffect(EntersWithChoice(ChoiceType.CARD_NAME, cardNamePool = CardNamePool.ANY))
                staticAbility { ability = GrantProtectionToController(ProtectionScope.ChosenCardName()) }
            })
            resolveTop()
            chooseOption(named.name)
            illegal { opponent.casts(named, you) }
            opponent.resolves(other, you)
            you.life shouldBe 19
        }
    }

    section("The X of a spell") {
        rule("202.3e", "counts towards the mana value protection asks for") {
            val spirit = opponent.controls(creature(2, 9) { keywordAbility(KeywordAbility.Protection(ProtectionScope.ManaValueParity(Parity.EVEN))) })
            val blaze = instant("{X}") { val any = target(Targets.Any); effect = Effects.DealDamage(DynamicAmounts.xValue(), any) }
            illegal { you.casts(blaze, spirit, x = 2) }
            you.resolves(blaze, spirit, x = 3)
            spirit.damage shouldBe 3
        }
    }
    section("Hexproof from") {
        rule("702.11d", "monocolored sources") {
            val sphinx = opponent.controls(creature(1, 1) { keywordAbility(KeywordAbility.Hexproof(ProtectionScope.Monocolored)) })
            illegal { you.casts(targeting(TargetFilter.Creature, "{U}") { Effects.Tap(it) }, sphinx) }
            you.casts(targeting(TargetFilter.Creature, "{U}{G}") { Effects.Tap(it) }, sphinx)
        }
        rule("702.11d", "activated and triggered abilities") {
            val drake = opponent.controls(creature(1, 1) {
                keywordAbility(KeywordAbility.Hexproof(ProtectionScope.ActivatedAbilities))
                keywordAbility(KeywordAbility.Hexproof(ProtectionScope.TriggeredAbilities))
            })
            val engine = you.controls(artifact {
                activatedAbility { cost = Costs.Free; val t = target(TargetFilter.Creature); effect = Effects.Tap(t) }
                triggeredAbility { trigger = Triggers.you.gainsLife(); val t = target(TargetFilter.Creature); effect = Effects.Tap(t) }
            })
            illegal { you.activates(engine, drake) }
            you.does(gainLife())
            decision shouldBe null
            stackSize shouldBe 0
            you.does(drake) { Effects.Tap(it) }
            drake.isTapped shouldBe true
        }
        fact("what isn't a color, or can target only one creature type") {
            fun shielded(by: UntargetableBy) = opponent.controls(creature(1, 1, type = "Creature — Wall") { staticAbility { ability = CantBeTargetedBy(by) } })
            val revenge = shielded(UntargetableBy.SourcesOfColor(ProtectionScope.NonColor(Color.GREEN)))
            illegal { you.casts(targeting(TargetFilter.Creature, "{R}") { Effects.Tap(it) }, revenge) }
            you.casts(targeting(TargetFilter.Creature, "{G}") { Effects.Tap(it) }, revenge)
            val shadow = shielded(UntargetableBy.TargetingOnly(Subtype("Wall")))
            illegal { you.casts(targeting(TargetFilter.Creature.withSubtype("Wall")) { Effects.Tap(it) }, shadow) }
            you.casts(targeting(TargetFilter.Creature) { Effects.Tap(it) }, shadow)
        }
        fact("spells, but not abilities") {
            val foliage = opponent.controls(creature(1, 1) { staticAbility { ability = CantBeTargetedBy(UntargetableBy.Spells) } })
            illegal { you.casts(destroySpell, foliage) }
            you.activates(you.controls(mage()), foliage)
        }
    }
})

/** [by] tries to destroy [target] with [weapon]: an instant, or a creature's ability. */
private fun Game.shoots(weapon: CardDefinition, target: Obj, by: Seat = you) {
    if (weapon.isCreature) by.activates(by.controls(weapon), target) else by.casts(weapon, target)
    resolve()
}
