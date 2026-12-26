package com.wingedsheep.rules.permanents

import com.wingedsheep.engine.core.*
import com.wingedsheep.rules.support.*
import com.wingedsheep.sdk.core.*
import com.wingedsheep.sdk.dsl.*
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.model.*
import com.wingedsheep.sdk.scripting.*
import com.wingedsheep.sdk.scripting.GameObjectFilter as Filter
import com.wingedsheep.sdk.scripting.conditions.*
import com.wingedsheep.sdk.scripting.costs.*
import com.wingedsheep.sdk.scripting.effects.*
import com.wingedsheep.sdk.scripting.events.*
import com.wingedsheep.sdk.scripting.filters.unified.*
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter as Group
import com.wingedsheep.sdk.scripting.references.*
import com.wingedsheep.sdk.scripting.targets.*
import com.wingedsheep.sdk.scripting.values.*
import com.wingedsheep.sdk.scripting.values.DynamicAmount as Amount
import io.kotest.matchers.*
import io.kotest.matchers.collections.*

/** Where two keywords or rules about permanents and spells meet. Each on its own is tested in its home. */
class PermanentCombinationsTest : RulesTest({

    section("Persist and undying") {
        rule("702.79a", "together they return a creature again and again, as each new counter cancels the other's ban") {
            you.controls(creature(2, 2, Keyword.PERSIST, Keyword.UNDYING))
            repeat(4) {
                you.casts(destroySpell, you.creatures.single())
                while (decision != null || stackSize > 0) if (decision != null) driver.autoResolveDecision() else resolveTop()
            }
            you.creatures.size shouldBe 1
        }
        rule("704.5q", "a +1/+1 counter lets a persist creature return again") {
            you.controls(creature(2, 2, Keyword.PERSIST))
            you.resolves(destroySpell, you.creatures.single())
            you.creatures.single().stats shouldBe (1 to 1)
            you.does(you.creatures.single()) { Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, it) }
            you.resolves(destroySpell, you.creatures.single())
            you.creatures.single().stats shouldBe (1 to 1)
        }
        rule("111.8", "a token doesn't return") {
            you.does(Effects.CreateToken(1, 1, creatureTypes = setOf("Elf"), keywords = setOf(Keyword.UNDYING)))
            you.resolves(destroySpell, you.tokens.single())
            you.creatures shouldBe emptyList()
        }
    }

    section("Indestructible") {
        rule("702.12b", "is no help against sacrifice, exile or toughness 0") {
            val (sacrificed, exiled) = List(2) { opponent.controls(creature(3, 3, Keyword.INDESTRUCTIBLE)) }
            you.resolves(destroySpell, sacrificed)
            sacrificed.onBattlefield shouldBe true
            you.does(exiled) { Effects.Move(it, Zone.EXILE) }
            opponent.resolves(instant { effect = Effects.SacrificeTarget(EffectTarget.ContextTarget(0)); target(TargetFilter.Creature) }, sacrificed)
            opponent.creatures shouldBe emptyList()
        }
        rule("122.1c", "nor is a shield counter against exile") {
            val troll = opponent.controls(creature(2, 2)).withCounters(CounterType.SHIELD, 1)
            you.does(troll) { Effects.Move(it, Zone.EXILE) }
            troll.zone shouldBe Zone.EXILE
        }
    }

    section("Hexproof, shroud, ward and protection") {
        rule("702.11b", "stop targeting, not effects that don't target") {
            repeat(2) { opponent.controls(creature(1, 1, if (it == 0) Keyword.HEXPROOF else Keyword.SHROUD)) }
            illegal { you.casts(destroySpell, opponent.creatures[0]) }
            illegal { you.casts(destroySpell, opponent.creatures[1]) }
            you.resolves(spell(Effects.DestroyAll(Filter.Creature)))
            opponent.creatures shouldBe emptyList()
        }
        rule("702.21a", "ward asks for payment, but can't counter a spell that can't be countered") {
            val turtle = opponent.controls(creature(1, 1) { keywordAbility(KeywordAbility.Ward(WardCost.Mana("{2}"))) })
            you.casts(card("Sure Kill") {
                manaCost = "{0}"; typeLine = "Instant"; cantBeCountered = true
                spell { val t = target(TargetFilter.Creature); effect = Effects.Destroy(t) }
            }, turtle)
            resolveTop()
            if (decision != null) declineToPay()
            resolve()
            turtle.inGraveyard shouldBe true
        }
        rule("702.16c", "protection removes an Aura of that color, but not a board wipe's reach") {
            val bear = opponent.controls(creature(2, 2))
            val curse = you.resolves(aura("{R}") { }, bear, paying = "{R}")
            opponent.resolves(instant { val t = target(TargetFilter.Creature); effect = Effects.GrantProtectionFromColor(Color.RED, t) }, bear)
            curse.inGraveyard shouldBe true
            you.resolves(spell(Effects.DestroyAll(Filter.Creature), "{R}"), paying = "{R}")
            bear.inGraveyard shouldBe true
        }
        for (type in listOf(CardType.INSTANT, CardType.SORCERY)) {
            fact("protection from ${type.displayName} spells leaves a cycling trigger free to target and deal damage") {
                advanceTo(Step.PRECOMBAT_MAIN, you)
                val warded = you.controls(creature(1, 5))
                val other = you.controls(creature(1, 5))
                val burn = instant(type = type.displayName) {
                    val t = target(TargetFilter.Creature)
                    effect = Effects.DealDamage(1, t)
                }
                you.casts(burn, warded)
                you.does(warded) { Effects.GrantProtectionFromCardType(type, it, spellsOnly = true) }
                resolve()
                warded.damage shouldBe 0
                illegal { you.casts(burn, warded) }
                you.resolves(instant(type = type.displayName) {
                    effect = Patterns.Group.dealDamageToAll(1, Group.AllCreatures)
                })
                (warded.damage to other.damage) shouldBe (0 to 1)
                val cycler = you.holds(instant(type = type.displayName, text = {
                    keywordAbility(KeywordAbility.cycling("{0}"))
                    triggeredAbility {
                        trigger = Triggers.self.isCycled()
                        val t = target(TargetFilter.Creature)
                        effect = Effects.DealDamage(2, t)
                    }
                }) { effect = gainLife() })
                you.takes { CycleCard(it, cycler.id) }
                choose(warded)
                resolve()
                warded.damage shouldBe 2
            }
        }
        rule("702.16e", "protection from a kind of spell prevents damage from one that doesn't target") {
            val (monk, sage) = listOf(ProtectionScope.Spells, ProtectionScope.ColoredSpells).map { you.controls(creature(2, 2) { keywordAbility(KeywordAbility.Protection(it)) }) }
            fun quake(cost: String) = opponent.resolves(spell(Patterns.Group.dealDamageToAll(1, Group.AllCreatures), cost))
            quake("{R}")
            (monk.damage to sage.damage) shouldBe (0 to 0)
            quake("{1}")
            (monk.damage to sage.damage) shouldBe (0 to 1)
        }
    }

    section("Copies") {
        rule("702.40a", "copies made by storm aren't cast, so they aren't counted and trigger nothing") {
            you.controls(enchantment { triggeredAbility { trigger = Triggers.you.casts(); effect = gainLife(100) } })
            you.resolves(instant { effect = Effects.Composite(emptyList()) })
            you.resolves(instant(text = { keywords(Keyword.STORM) }) { effect = gainLife() })
            you.life shouldBe 222
        }
        rule("707.2", "a copy of a creature has none of its counters, but its enters abilities work") {
            val bear = you.controls(creature(2, 2) { triggeredAbility { trigger = Triggers.self.enters(); effect = gainLife() } }).withCounters(CounterType.PLUS_ONE_PLUS_ONE, 2)
            you.does(bear) { Effects.CreateTokenCopyOfTarget(it) }
            resolve()
            (you.tokens.single().stats to you.life) shouldBe ((2 to 2) to 21)
        }
        rule("704.5j", "the legend rule, except for one that an effect exempts for now") {
            val legend = creature(2, 2, type = "Legendary Creature — Elf")
            val first = you.controls(legend)
            you.does(first) { Effects.GrantStaticAbility(LegendRuleDoesNotApplyTo(Filter.Creature.youControl()), it, Duration.EndOfTurn) }
            val twins = listOf(first, you.resolves(legend))
            twins.all { it.onBattlefield } shouldBe true
            decision shouldBe null
            advanceToDecision()
            choose(twins[0])
            twins.map { it.onBattlefield } shouldBe listOf(true, false)
        }
    }

    section("Changing what a creature is") {
        rule("702.73a", "changeling makes it every creature type in every zone") {
            val shifter = you.hasInGraveyard(creature(1, 1, Keyword.CHANGELING))
            matching(Filter.Creature.withSubtype("Goblin")) shouldContain shifter
        }
        rule("708.2", "a face-down creature has no abilities, so it doesn't trigger when it dies face down") {
            val ghost = you.casts(creature(3, 3, cost = "{5}") {
                keywordAbility(KeywordAbility.morph("{1}"))
                triggeredAbility { trigger = Triggers.self.dies(); effect = gainLife() }
            }, paying = "{3}") { copy(castFaceDown = true) }
            resolve()
            you.resolves(destroySpell, ghost)
            (ghost.inGraveyard to you.life) shouldBe (true to 20)
        }
        rule("708.2", "nor does what is printed on it change how it fights") {
            fun hidden(text: CardBuilder.() -> Unit) = creature(3, 3, cost = "{5}") { keywordAbility(KeywordAbility.morph("{1}")); text() }
            val snake = you.casts(hidden { keywordAbility(KeywordAbility.toxic(2)) }, paying = "{3}") { copy(castFaceDown = true) }
            resolve()
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            val recluse = opponent.casts(hidden { staticAbility { ability = CantBlockUnless(Conditions.YouControl(Filter.Artifact)) } }, paying = "{3}") { copy(castFaceDown = true) }
            resolve()
            advanceTo(Step.PRECOMBAT_MAIN, you)
            attack(snake)
            combatDamage()
            opponent.counters(CounterType.POISON) shouldBe 0
            advanceToNextTurn(); advanceToNextTurn()
            attack(snake)
            block(recluse to snake)
        }
        rule("701.14b", "a creature that has stopped being one doesn't fight, or deal damage in a fight") {
            val beast = you.controls(artifact())
            you.does(beast) { Effects.BecomeCreature(it, 3, 3) }
            val bear = opponent.controls(creature(2, 2))
            you.casts(instant {
                val (mine, theirs) = targets(TargetFilter.Permanent, count = 2)
                effect = Effects.Fight(mine, theirs)
            }, beast, bear)
            opponent.does(beast) { Effects.BecomeArtifact(it) }
            resolve()
            (bear.onBattlefield to bear.damage) shouldBe (true to 0)
        }
    }
})
