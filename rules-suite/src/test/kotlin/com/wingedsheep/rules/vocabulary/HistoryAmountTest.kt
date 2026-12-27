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
import io.kotest.matchers.*
import io.kotest.matchers.collections.*
import com.wingedsheep.sdk.scripting.GameObjectFilter as Filter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter as Group
import com.wingedsheep.sdk.scripting.values.DynamicAmount as Amount
import com.wingedsheep.sdk.scripting.values.EntityNumericProperty as Its

/** Amounts that look back: at how something was paid for, what was done to it, and what it was before it left. */
class HistoryAmountTest : RulesTest({

    fun its(property: Its) = DynamicAmounts.propertyOf(EffectTarget.Self, property)
    fun CardBuilder.entering(amount: Amount) =
        triggeredAbility { trigger = Triggers.self.enters(); effect = Effects.GainLife(amount) }

    section("What was paid") {
        fact("mana, and how much of it came from Treasures") {
            you.controls(enchantment {
                triggeredAbility { trigger = Triggers.you.casts(); effect = Effects.GainLife(DynamicAmounts.manaSpentToCast(EffectTarget.TriggeringEntity)) }
            })
            you.resolves(artifact("{2}"))
            you.life shouldBe 22
            you.does(Effects.CreateTreasure())
            you.activates(you.tokens.single())
            chooseColor(Color.GREEN)
            you.resolves(artifact("{2}") { entering(DynamicAmounts.manaSpentFromSubtype(Subtype.TREASURE)) }, paying = "{1}")
            you.life shouldBe 25
        }
        rule("107.4h", "snow mana") {
            you.activates(you.controls(land("Basic Snow Land — Forest", name = "Snow-Covered Forest")))
            you.resolves(instant("{2}") { effect = Effects.GainLife(DynamicAmounts.snowManaSpent()) }, paying = "{1}")
            you.life shouldBe 21
        }
        fact("permanents sacrificed to cast it") {
            val fodder = List(2) { you.controls(creature(1, 1)) }
            you.controls(enchantment {
                triggeredAbility {
                    trigger = Triggers.you.casts()
                    effect = Effects.GainLife(DynamicAmounts.permanentsSacrificedToCast(EffectTarget.TriggeringEntity))
                }
            })
            you.casts(instant(text = { additionalCost(Costs.additional.SacrificePermanent(Filter.Creature, 2)) }) { effect = Effects.Nothing }) {
                copy(additionalCostPayment = costs(sacrificing = fodder))
            }
            resolve()
            you.life shouldBe 22
        }
        fact("counters removed from it") {
            val sage = you.controls(creature(1, 1) {
                activatedAbility {
                    cost = Costs.RemoveAllCountersFromSelf(CounterType.PLUS_ONE_PLUS_ONE)
                    effect = Effects.GainLife(DynamicAmounts.countersRemovedAsCost())
                }
            }).withCounters(CounterType.PLUS_ONE_PLUS_ONE, 3)
            repeat(2) { // the second time there's nothing left to remove, and that's fine
                you.activates(sage)
                resolve()
                you.life shouldBe 23
            }
        }
    }

    section("What was done to it") {
        rule("702.167c", "the materials it was crafted from") {
            val back = creature(1, 1, cost = "", type = "Artifact Creature — Golem") {
                entering(DynamicAmounts.craftedMaterialsTotalPower() * 100 + DynamicAmounts.craftedMaterialsTotalManaValue() * 10 + DynamicAmounts.craftedMaterialsColorCount())
            }
            val landmark = you.controls(CardDefinition.doubleFacedPermanent(artifact { craft(Filter.Creature, "{2}", count = 2) }, back))
            val materials = listOf(creature(2, 2, cost = "{G}{W}"), creature(1, 1, cost = "{G}")).map { you.hasInGraveyard(it) }
            you.activates(landmark, paying = "{2}") { copy(costPayment = costs(exiling = materials)) }
            resolve()
            you.life shouldBe 20 + 332
        }
        fact("devour X places the square of the number sacrificed for this instance") {
            val victims = List(3) { you.controls(creature(1, 1)) }
            val host = you.casts(creature(0, 0) {
                keywordAbility(KeywordAbility.Devour(multiplier = null))
                replacementEffect(EntersWithDevour(multiplier = null))
            })
            resolveTop()
            choose(*victims.toTypedArray())
            resolve()
            host.counters() shouldBe 9
        }
        rule("702.82c", "the creatures it devoured") {
            val snacks = List(2) { you.controls(creature(1, 1)) }
            you.casts(creature(1, 1) {
                keywordAbility(KeywordAbility.devour(1))
                replacementEffect(EntersWithDevour(multiplier = 1))
                entering(its(Its.DevouredCount()))
            })
            resolveTop()
            choose(*snacks.toTypedArray())
            resolve()
            you.life shouldBe 22
        }
        rule("702.122c", "the creatures that crewed it") {
            val ship = you.controls(creature(4, 4, type = "Artifact — Vehicle") {
                keywordAbility(KeywordAbility.crew(1))
                activatedAbility { cost = Costs.Free; effect = Effects.GainLife(DynamicAmounts.creaturesThatCrewedOrSaddledThisTurn()) }
            })
            val pilots = List(2) { you.controls(creature(1, 1)) }
            you.takes { CrewVehicle(it, ship.id, pilots.map { pilot -> pilot.id }) }
            you.activates(ship)
            resolve()
            you.life shouldBe 22
        }
        fact("+1/+1 counters you put on creatures you control, and no others") {
            val (mine, theirs) = listOf(you, opponent).map { it.controls(creature(1, 1)) }
            val rock = you.controls(artifact())
            for (host in listOf(mine, theirs, rock)) for (kind in listOf(CounterType.PLUS_ONE_PLUS_ONE, CounterType.CHARGE)) {
                you.does(host) { Effects.AddCounters(kind, 2, it) }
            }
            opponent.does(mine) { Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 5, it) }
            count(DynamicAmounts.plusOneCountersPutOnYourCreaturesThisTurn()) shouldBe 2
        }
        rule("702.140c", "times it mutated") {
            val host = you.controls(creature(1, 1))
            you.casts(creature(3, 3, cost = "{5}") {
                keywordAbility(KeywordAbility.mutate("{2}"))
                triggeredAbility { trigger = Triggers.self.mutates(); effect = Effects.GainLife(its(Its.TimesMutated)) }
            }, host, paying = "{2}", with = via(AlternativeCostType.MUTATE))
            resolve()
            if (decision is ChooseOptionDecision) chooseOption(0) else yes()
            resolve()
            you.life shouldBe 21
        }
        rule("701.19a", "times it regenerated this turn") {
            val troll = you.controls(creature(1, 1) {
                activatedAbility { cost = Costs.Free; effect = Effects.Regenerate(EffectTarget.Self) }
                activatedAbility { cost = Costs.Free; effect = Effects.GainLife(its(Its.RegenerationsThisTurn)) }
            })
            you.activates(troll)
            resolve()
            you.resolves(destroySpell, troll)
            you.activates(troll, index = 1)
            resolve()
            you.life shouldBe 21
        }
        rule("120.4a", "damage beyond what would have been lethal") {
            val bear = opponent.controls(creature(2, 2))
            you.does(bear) { Effects.DealDamage(5, it) then Effects.GainLife(Amount.EntityProperty(EffectTarget.ContextTarget(0), Its.ExcessMarkedDamage)) }
            you.life shouldBe 23
        }
        rule("702.154a", "the creatures it enlisted this combat") {
            val knight = you.controls(creature(2, 2) {
                staticAbility { ability = Enlist }
                activatedAbility { cost = Costs.Free; effect = Effects.GainLife(DynamicAmounts.enlistmentsThisCombat(EffectTarget.Self)) }
            })
            val helper = you.controls(creature(3, 3))
            attack(knight)
            choose(helper)
            resolve()
            you.activates(knight)
            resolve()
            you.life shouldBe 21
        }
        fact("damage already dealt to a target includes each hit this turn and no other creature's") {
            val first = opponent.controls(creature(2, 6))
            val second = opponent.controls(creature(2, 6))
            you.resolves(damageSpell(1), first)
            you.resolves(damageSpell(2), first)
            you.resolves(damageSpell(4), second)
            you.resolves(instant {
                val creature = target(TargetFilter.Creature)
                effect = Effects.GainLife(DynamicAmounts.damageDealtToThisTurn(creature))
            }, first)
            you.life shouldBe 23
        }
        fact("damage already dealt to a target still counts once regeneration has removed it") {
            val bruised = opponent.controls(creature(2, 6))
            you.resolves(damageSpell(3), bruised)
            you.does(bruised) { Effects.Regenerate(it) }
            you.resolves(destroySpell, bruised)
            bruised.damage shouldBe 0
            you.resolves(instant {
                val creature = target(TargetFilter.Creature)
                effect = Effects.GainLife(DynamicAmounts.damageDealtToThisTurn(creature))
            }, bruised)
            you.life shouldBe 23
        }
        fact("damage dealt to it by others of its name") {
            val effigy = creature(2, 5, name = "Test Effigy") {
                triggeredAbility {
                    trigger = Triggers.self.dies()
                    effect = Effects.GainLife(DynamicAmounts.lastKnownDamageDealtToSource(sourceFilter = Filter.Any.named("Test Effigy"), excludeSelf = true))
                }
            }
            val (one, other) = you.controls(effigy) to opponent.controls(effigy)
            you.resolves(damageSpell(1), one)
            attack(one)
            block(other to one)
            advanceTo(Step.POSTCOMBAT_MAIN)
            opponent.resolves(destroySpell, one)
            you.life shouldBe 22
        }
    }

    section("What it was before it left") {
        rule("608.2h", "its counters") {
            val bomb = you.controls(artifact {
                activatedAbility { cost = Costs.SacrificeSelf; effect = Effects.GainLife(DynamicAmounts.lastKnownSourceCounters(CounterType.CHARGE)) }
            }).withCounters(CounterType.CHARGE, 3)
            you.activates(bomb)
            resolve()
            you.life shouldBe 23
        }
        rule("608.2h", "the damage dealt to it this turn") {
            val effigy = you.controls(creature(0, 4) {
                triggeredAbility { trigger = Triggers.self.dies(); effect = Effects.GainLife(DynamicAmounts.lastKnownDamageDealtToSource()) }
            })
            you.resolves(damageSpell(3), effigy)
            advanceToNextTurn()
            you.resolves(damageSpell(1), effigy)
            you.resolves(damageSpell(4), effigy)
            you.life shouldBe 25
        }
    }

    section("Your game so far") {
        rule("903.4", "colors in your commander's color identity", format = Format.Commander(),
            commander = creature(2, 2, cost = "{B}{G}", type = "Legendary Creature — Bear")) {
            count(DynamicAmounts.commanderColorIdentityCount()) shouldBe 2
        }
        rule("309.7", "dungeons completed") {
            count(DynamicAmounts.dungeonsCompleted()) shouldBe 0
            completeADungeon()
            count(DynamicAmounts.dungeonsCompleted()) shouldBe 1
        }
        fact("this turn's searches, cycled cards and hardest hit") {
            you.resolves(damageSpell(3), opponent)
            you.resolves(damageSpell(2), opponent)
            count(DynamicAmounts.greatestDamageDealtThisTurn()) shouldBe 3
            val card = you.holds(creature(1, 1) { keywordAbility(KeywordAbility.cycling("{0}")) })
            you.takes { CycleCard(it, card.id) }
            count(DynamicAmounts.cardsCycledThisTurn()) shouldBe 1
            you.does(Effects.EmitLibrarySearched())
            count(DynamicAmounts.librarySearchesThisTurn()) shouldBe 1
            advanceToNextTurn()
            count(DynamicAmounts.librarySearchesThisTurn()) shouldBe 0
        }
        fact("players attacked this combat, and dealt combat damage this turn", players = 3) {
            val (one, other) = List(2) { you.controls(creature(1, 1)) }
            attackEach(one to opponent, other to thirdPlayer)
            count(DynamicAmounts.opponentsAttackedThisCombat()) shouldBe 2
            combatDamage()
            count(DynamicAmounts.playersDealtCombatDamageThisTurn(Player.EachOpponent)) shouldBe 2
        }
        rule("309.7", "different dungeons completed, and differently named doors") {
            repeat(2) { completeADungeon() }
            count(DynamicAmounts.dungeonsCompleted()) shouldBe 2
            count(DynamicAmounts.dungeonsCompleted(distinctNames = true)) shouldBe 1
        }
        fact("differently named unlocked doors") {
            val room = card("Den // Vault") {
                layout = CardLayout.SPLIT
                face("Den") { manaCost = "{1}"; typeLine = "Enchantment — Room" }
                face("Vault") { manaCost = "{2}"; typeLine = "Enchantment — Room" }
            }
            repeat(2) { you.casts(room, paying = "{1}") { copy(faceIndex = 0) }; resolve() }
            count(Amount.UnlockedDoors(Player.You, distinctNames = true)) shouldBe 1
            count(Amount.UnlockedDoors(Player.You)) shouldBe 2
        }
    }
})
