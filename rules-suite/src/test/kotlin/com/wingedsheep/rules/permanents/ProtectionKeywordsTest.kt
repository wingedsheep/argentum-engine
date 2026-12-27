package com.wingedsheep.rules.permanents

import com.wingedsheep.engine.core.*
import com.wingedsheep.rules.support.*
import com.wingedsheep.sdk.core.*
import com.wingedsheep.sdk.dsl.*
import com.wingedsheep.sdk.model.*
import com.wingedsheep.sdk.scripting.*
import com.wingedsheep.sdk.scripting.costs.*
import com.wingedsheep.sdk.scripting.effects.*
import com.wingedsheep.sdk.scripting.events.*
import com.wingedsheep.sdk.scripting.filters.unified.*
import com.wingedsheep.sdk.scripting.references.*
import com.wingedsheep.sdk.scripting.targets.*
import com.wingedsheep.sdk.scripting.values.*
import com.wingedsheep.sdk.dsl.Targets
import io.kotest.matchers.*
import io.kotest.matchers.collections.*

/** Keywords that decide what may happen to a permanent. */
class ProtectionKeywordsTest : RulesTest({

    keyword(Keyword.HEXPROOF) {
        rule("702.11b", "can't be the target of an opponent's spells, but can be of yours") {
            val bear = you.controls(creature(2, 2, Keyword.HEXPROOF))
            illegal { opponent.casts(destroySpell, bear) }
            you.resolves(destroySpell, bear)
            bear.inGraveyard shouldBe true
        }
        rule("702.11d", "hexproof from a quality stops only sources with that quality") {
            val bear = you.controls(creature(2, 2) { keywordAbility(KeywordAbility.hexproofFrom(Color.RED)) })
            illegal { opponent.casts(damageSpell(1, "{R}"), bear) }
            opponent.resolves(damageSpell(1, "{B}"), bear)
            bear.damage shouldBe 1
        }
        rule("702.11d", "hexproof from everything but a color") {
            val bear = you.controls(creature(2, 2) { keywordAbility(KeywordAbility.hexproofFromNon(Color.GREEN)) })
            for (cost in listOf("{R}", "{0}")) illegal { opponent.casts(damageSpell(1, cost), bear) }
            opponent.resolves(damageSpell(1, "{G}{W}"), bear)
            bear.damage shouldBe 1
        }
        fact("given to a creature, whole or from a quality") {
            val (safe, warded) = List(2) { you.controls(creature(2, 2)) }
            you.does(safe) { Effects.GrantHexproof(it) }
            you.does(warded) { Effects.GrantHexproofFrom(ProtectionScope.Colors(setOf(Color.RED)), it) }
            illegal { opponent.casts(damageSpell(1, "{B}"), safe) }
            illegal { opponent.casts(damageSpell(1, "{R}"), warded) }
            opponent.resolves(damageSpell(1, "{B}"), warded)
            warded.damage shouldBe 1
        }
        fact("from multicolored") {
            val monk = you.controls(creature(2, 2) { staticAbility { ability = GrantHexproofFromToGroup(ProtectionScope.Multicolored, GroupFilter.source()) } })
            illegal { opponent.casts(damageSpell(1, "{R}{G}"), monk) }
            opponent.casts(damageSpell(1, "{R}"), monk)
        }
        fact("a player with hexproof from a quality") {
            you.does(Effects.GrantHexproofFrom(ProtectionScope.Colors(setOf(Color.RED))))
            illegal { opponent.casts(damageSpell(1, "{R}"), you) }
            opponent.resolves(damageSpell(1, "{B}"), you)
            you.life shouldBe 19
        }
        rule("702.11c", "a player with hexproof can't be targeted by opponents") {
            you.resolves(spell(Effects.GrantHexproof()))
            illegal { opponent.casts(damageSpell(1), you) }
            you.resolves(damageSpell(1), you)
            you.life shouldBe 19
        }
        rule("702.11c", "nor as \"target opponent\", or \"target opponent or planeswalker\"") {
            you.does(Effects.GrantHexproof())
            for (kind in listOf(Targets.Opponent, TargetOpponentOrPlaneswalker())) {
                illegal { opponent.casts(instant { effect = Effects.LoseLife(1, target(kind)) }, you) }
            }
        }
    }

    keyword(Keyword.SHROUD) {
        rule("702.18a", "can't be the target of anyone's spells or abilities") {
            val bear = you.controls(creature(2, 2, Keyword.SHROUD))
            illegal { opponent.casts(destroySpell, bear) }
            illegal { you.casts(destroySpell, bear) }
        }
        rule("702.18a", "a player with shroud can't be targeted, by anyone") {
            you.does(Effects.GrantShroud())
            illegal { opponent.casts(damageSpell(1), you) }
            illegal { you.casts(damageSpell(1), you) }
            for (kind in listOf(Targets.Opponent, TargetOpponentOrPlaneswalker())) {
                illegal { opponent.casts(instant { effect = Effects.LoseLife(1, target(kind)) }, you) }
            }
        }
    }

    keyword(Keyword.WARD) {
        rule("702.21a", "counters an opponent's spell unless they pay") {
            val bear = you.controls(creature(2, 2) { keywordAbility(KeywordAbility.Ward(WardCost.Mana("{2}"))) })
            opponent.resolves(destroySpell, bear) // with no mana there is nothing to ask
            bear.onBattlefield shouldBe true
            opponent.addMana("{2}")
            opponent.resolves(destroySpell, bear)
            pay()
            resolve()
            bear.inGraveyard shouldBe true
        }
        rule("702.21a", "does not trigger for its controller's own spells") {
            val bear = you.controls(creature(2, 2) { keywordAbility(KeywordAbility.Ward(WardCost.Mana("{2}"))) })
            you.resolves(destroySpell, bear)
            bear.inGraveyard shouldBe true
        }
    }

    keyword(Keyword.PROTECTION) {
        fun knight() = creature(2, 2) { keywordAbility(KeywordAbility.protectionFrom(Color.RED)) }
        rule("702.16b", "can't be targeted by sources of the quality, whoever controls them") {
            val knight = you.controls(knight())
            illegal { you.casts(damageSpell(1, "{R}"), knight) }
            you.resolves(damageSpell(1, "{B}"), knight)
            knight.damage shouldBe 1
        }
        rule("702.16c", "drops an Aura of the quality") {
            val pacifism = you.resolves(aura("{R}"), opponent.controls(creature(2, 2)))
            pacifism.onBattlefield shouldBe true
            val host = opponent.creatures.single()
            opponent.resolves(targeting(TargetFilter.Creature) { Effects.GrantProtectionFromColor(Color.RED, it) }, host)
            pacifism.inGraveyard shouldBe true
        }
        rule("702.16e", "prevents all damage from sources of the quality") {
            val knight = you.controls(knight())
            you.resolves(spell(Patterns.Group.dealDamageToAll(5, GroupFilter.AllCreatures), "{R}"))
            knight.onBattlefield shouldBe true
        }
        rule("702.16e", "protection from instants prevents untargeted damage from an instant") {
            val guard = you.controls(creature(2, 4) {
                keywordAbility(KeywordAbility.Protection(ProtectionScope.CardType("Instant")))
            })
            val all = Patterns.Group.dealDamageToAll(2, GroupFilter.AllCreatures)
            you.resolves(instant { effect = all })
            guard.damage shouldBe 0
            you.resolves(sorcery { effect = all })
            guard.damage shouldBe 2
        }
        rule("702.16f", "can't be blocked by creatures of the quality") {
            val knight = you.controls(knight())
            val goblin = opponent.controls(creature(1, 1, cost = "{R}"))
            val bear = opponent.controls(creature(1, 1, cost = "{G}"))
            attack(knight)
            illegal { block(goblin to knight) }
            block(bear to knight)
        }
        rule("702.16g", "losing protection from one color leaves protection from another") {
            val knight = you.controls(creature(2, 2) {
                keywordAbility(KeywordAbility.protectionFrom(Color.BLACK))
                keywordAbility(KeywordAbility.protectionFrom(Color.RED))
            })
            you.does(knight) { Effects.RemoveProtectionFromColor(Color.BLACK, it) }
            illegal { opponent.casts(damageSpell(1, "{R}"), knight) }
            opponent.resolves(damageSpell(1, "{B}"), knight)
            knight.damage shouldBe 1
        }
        val everything = mapOf<String, CardBuilder.() -> Unit>(
            "printed" to { keywordAbility(KeywordAbility.Protection(ProtectionScope.Everything)) },
            "granted" to { staticAbility { ability = GrantProtectionFromToGroup(ProtectionScope.Everything, GroupFilter.source()) } },
        )
        for ((how, protection) in everything) {
            rule("702.16j", "protection from everything, $how, stops targeting, damage, attaching and blocking") {
                val avatar = you.controls(creature(2, 2, text = protection))
                for (cost in listOf("{0}", "{B}", "{R}{G}")) {
                    illegal { opponent.casts(damageSpell(1, cost), avatar) }
                    illegal { you.casts(aura(cost), avatar) }
                    opponent.resolves(spell(Patterns.Group.dealDamageToAll(5, GroupFilter.AllCreatures), cost))
                }
                avatar.damage shouldBe 0
                val colorless = opponent.controls(creature(1, 1))
                val black = opponent.controls(creature(1, 1, cost = "{B}"))
                attack(avatar)
                illegal { block(colorless to avatar) }
                illegal { block(black to avatar) }
            }
            rule("702.16j", "losing protection from a color leaves protection from everything, $how") {
                val avatar = you.controls(creature(2, 2, text = protection))
                // Nothing can target it, so the effect reaches it as part of a group.
                you.does(Effects.ForEachInGroup(GroupFilter.AllCreatures) { Effects.RemoveProtectionFromColor(Color.BLACK, it) })
                illegal { opponent.casts(damageSpell(1, "{B}"), avatar) }
                opponent.resolves(spell(Patterns.Group.dealDamageToAll(5, GroupFilter.AllCreatures), "{B}"))
                avatar.damage shouldBe 0
            }
        }
        rule("704.5n", "protection from everything drops what is already attached") {
            val bear = you.controls(creature(2, 2))
            val aura = you.resolves(aura(), bear)
            val sword = you.controls(equipment { staticAbility { ability = ModifyStats(1, 1, GroupFilter.attachedCreature()) } })
            you.activates(sword, bear)
            resolve()
            bear.stats shouldBe (3 to 3)
            you.does(bear) { Effects.GrantStaticAbility(GrantProtectionFromToGroup(ProtectionScope.Everything, GroupFilter.source()), it) }
            aura.inGraveyard shouldBe true
            sword.onBattlefield shouldBe true
            bear.stats shouldBe (2 to 2)
        }
        val monocolored = mapOf<String, CardBuilder.() -> Unit>(
            "printed" to { keywordAbility(KeywordAbility.Protection(ProtectionScope.Monocolored)) },
            "granted" to { staticAbility { ability = GrantProtectionFromToGroup(ProtectionScope.Monocolored, GroupFilter.source()) } },
        )
        for ((how, protection) in monocolored) {
            rule("702.16b", "protection from monocolored, $how, stops targeting by sources of exactly one color") {
                val guardian = you.controls(creature(2, 9, text = protection))
                for (cost in listOf("{R}", "{2}{U}{U}")) {
                    illegal { opponent.casts(damageSpell(1, cost), guardian) }
                    illegal { you.casts(aura(cost), guardian) }
                }
                for (cost in listOf("{0}", "{R}{G}")) opponent.resolves(damageSpell(1, cost), guardian)
                guardian.damage shouldBe 2
            }
            rule("702.16e", "protection from monocolored, $how, prevents damage from sources of exactly one color") {
                val guardian = you.controls(creature(2, 9, text = protection))
                fun sweep(cost: String) = opponent.resolves(spell(Patterns.Group.dealDamageToAll(1, GroupFilter.AllCreatures), cost))
                sweep("{B}")
                guardian.damage shouldBe 0
                sweep("{0}")
                sweep("{B}{G}")
                guardian.damage shouldBe 2
            }
            rule("702.16f", "protection from monocolored, $how, stops blocks by creatures of exactly one color") {
                val guardian = you.controls(creature(2, 9, text = protection))
                val black = opponent.controls(creature(1, 1, cost = "{B}"))
                val colorless = opponent.controls(creature(1, 1))
                val gold = opponent.controls(creature(1, 1, cost = "{B}{G}"))
                attack(guardian)
                illegal { block(black to guardian) }
                block(colorless to guardian, gold to guardian)
            }
        }
        rule("704.5m", "protection from monocolored drops Auras of exactly one color, and Equipment comes off") {
            val bear = you.controls(creature(2, 2))
            val costs = listOf("{0}", "{W}", "{W}{U}")
            val auras = costs.map { you.resolves(aura(it), bear) }
            val swords = costs.map { cost ->
                you.controls(permanent("Artifact — Equipment", cost) {
                    equipAbility("{0}")
                    staticAbility { ability = ModifyStats(1, 0, GroupFilter.attachedCreature()) }
                }).also { you.activates(it, bear); resolve() }
            }
            bear.stats shouldBe (5 to 2)
            you.does(bear) { Effects.GrantStaticAbility(GrantProtectionFromToGroup(ProtectionScope.Monocolored, GroupFilter.source()), it) }
            auras.map { it.onBattlefield } shouldBe listOf(true, false, true)
            swords.map { it.onBattlefield } shouldBe listOf(true, true, true)
            bear.stats shouldBe (4 to 2)
            illegal { you.activates(swords[1], bear) }
        }
        rule("105.2a", "protection from monocolored reads the colors a source has now, not the ones it was printed with") {
            val guardian = you.controls(creature(2, 2) { keywordAbility(KeywordAbility.Protection(ProtectionScope.Monocolored)) })
            val turnedGold = opponent.controls(creature(1, 1, cost = "{R}"))
            val turnedRed = opponent.controls(creature(1, 1))
            you.does(turnedGold) { Effects.ChangeColor(it, setOf(Color.RED, Color.GREEN)) }
            you.does(turnedRed) { Effects.ChangeColor(it, setOf(Color.RED)) }
            attack(guardian)
            illegal { block(turnedRed to guardian) }
            block(turnedGold to guardian)
        }
        rule("702.16m", "every instance of protection from the color is lost, printed or granted") {
            val knight = you.controls(knight())
            you.does(knight) { Effects.GrantProtectionFromColor(Color.RED, it) }
            you.resolves(aura { staticAbility { ability = GrantProtection(Color.RED) } }, knight)
            you.does(knight) { Effects.RemoveProtectionFromColor(Color.RED, it) }
            opponent.resolves(damageSpell(1, "{R}"), knight)
            knight.damage shouldBe 1
        }
        rule("613.7", "protection granted after it was lost applies") {
            val knight = you.controls(knight())
            you.does(knight) { Effects.RemoveProtectionFromColor(Color.RED, it) }
            opponent.casts(damageSpell(1, "{R}"), knight)
            you.does(knight) { Effects.GrantProtectionFromColor(Color.RED, it) }
            illegal { opponent.casts(damageSpell(1, "{R}"), knight) }
            resolve()
            knight.damage shouldBe 0
        }
        rule("702.16c", "an Aura put on while protection was lost falls off when it returns at end of turn") {
            val knight = you.controls(knight())
            you.does(knight) { Effects.RemoveProtectionFromColor(Color.RED, it) }
            val aura = you.resolves(aura("{R}"), knight)
            advanceTo(Step.END)
            aura.onBattlefield shouldBe true
            advanceToNextTurn()
            aura.inGraveyard shouldBe true
            illegal { opponent.casts(damageSpell(1, "{R}"), knight) }
        }
    }

    keyword(Keyword.PROTECTION_FROM_EACH_OPPONENT) {
        rule("702.16k", "can't be targeted or damaged by anything opponents control") {
            val fable = you.controls(creature(2, 2, Keyword.PROTECTION_FROM_EACH_OPPONENT))
            illegal { opponent.casts(destroySpell, fable) }
            opponent.resolves(spell(Patterns.Group.dealDamageToAll(5, GroupFilter.AllCreatures)))
            fable.onBattlefield shouldBe true
            you.resolves(destroySpell, fable)
            fable.inGraveyard shouldBe true
        }
    }

    keyword(Keyword.PROTECTION_FROM_CHOSEN_PLAYER) {
        rule("702.16k", "can't be targeted, damaged or blocked by anything that player controls", players = 3) {
            val nemesis = you.casts(creature(3, 1, Keyword.PROTECTION_FROM_CHOSEN_PLAYER) { replacementEffect(EntersWithChoice(ChoiceType.PLAYER)) })
            resolveTop()
            chooseOption(1)
            illegal { opponent.casts(destroySpell, nemesis) }
            opponent.resolves(spell(Patterns.Group.dealDamageToAll(5, GroupFilter.AllCreatures)))
            nemesis.onBattlefield shouldBe true
            thirdPlayer.resolves(destroySpell, nemesis)
            nemesis.inGraveyard shouldBe true
        }
    }

    keyword(Keyword.INDESTRUCTIBLE) {
        rule("702.12b", "survives destruction and lethal damage") {
            val god = you.controls(creature(2, 2, Keyword.INDESTRUCTIBLE))
            opponent.resolves(destroySpell, god)
            opponent.resolves(damageSpell(5), god)
            god.onBattlefield shouldBe true
        }
    }

    keyword(Keyword.UMBRA_ARMOR) {
        rule("702.89a", "is destroyed in place of the permanent it enchants, whose damage is removed") {
            val bear = you.controls(creature(2, 2))
            val umbra = you.resolves(aura { keywords(Keyword.UMBRA_ARMOR) }, bear)
            opponent.resolves(damageSpell(3), bear)
            umbra.inGraveyard shouldBe true
            bear.onBattlefield shouldBe true
            bear.damage shouldBe 0
        }
        /** Destroys all [these], and gains 1 life for each one destroyed this way. */
        fun wrath(these: GameObjectFilter) = Effects.Pipeline {
            val destroyed = runStoringCollection { Effects.DestroyAll(these, storeDestroyedAs = it) }
            run(Effects.GainLife(destroyed.count))
        }
        rule("702.89a", "destroyed together with the permanent it saves, is destroyed this way, whichever comes first") {
            val hosts = listOf(you, opponent).map { it.controls(creature(2, 2)) }
            // Crossed, so one of the two Auras comes before its host on the battlefield.
            val yours = you.resolves(aura { keywords(Keyword.UMBRA_ARMOR) }, hosts[1])
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            val umbras = listOf(yours, opponent.resolves(aura { keywords(Keyword.UMBRA_ARMOR) }, hosts[0]))
            you.does(wrath(GameObjectFilter.Permanent))
            hosts.map { it.onBattlefield } shouldBe listOf(true, true)
            umbras.map { it.inGraveyard } shouldBe listOf(true, true)
            you.life shouldBe 22
        }
        rule("702.89a", "is not destroyed this way unless it was to be destroyed, and was") {
            val bear = you.controls(creature(2, 2))
            val umbra = you.resolves(aura { keywords(Keyword.UMBRA_ARMOR) }, bear)
            you.does(wrath(GameObjectFilter.Creature))
            umbra.inGraveyard shouldBe true
            you.life shouldBe 20
            val lasting = you.resolves(aura { keywords(Keyword.UMBRA_ARMOR, Keyword.INDESTRUCTIBLE) }, bear)
            you.does(wrath(GameObjectFilter.Permanent))
            listOf(bear, lasting).map { it.onBattlefield } shouldBe listOf(true, true)
            you.life shouldBe 20
        }
        /** Its controller's enchantments have indestructible. */
        val lord = creature(1, 1) { staticAbility { ability = GrantKeyword(Keyword.INDESTRUCTIBLE, GroupFilter(GameObjectFilter.Enchantment.youControl())) } }
        rule("702.12b", "stays, when what made it indestructible is destroyed with the permanent it saves") {
            // One lord comes before the enchanted creature on the battlefield, the other after it.
            val early = you.controls(lord)
            val hosts = listOf(you, opponent).map { it.controls(creature(2, 2)) }
            val late = opponent.controls(lord)
            val yours = you.resolves(aura { keywords(Keyword.UMBRA_ARMOR) }, hosts[0])
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            val theirs = opponent.resolves(aura { keywords(Keyword.UMBRA_ARMOR) }, hosts[1])
            you.does(wrath(GameObjectFilter.Creature))
            (hosts + yours + theirs).map { it.onBattlefield } shouldBe List(4) { true }
            listOf(early, late).map { it.inGraveyard } shouldBe listOf(true, true)
        }
        rule("704.3", "stays, when what made it indestructible dies of the same damage") {
            val lord = you.controls(lord)
            val bear = you.controls(creature(2, 2))
            val umbra = you.resolves(aura { keywords(Keyword.UMBRA_ARMOR) }, bear)
            you.does(Effects.ForEachInGroup(GroupFilter(GameObjectFilter.Creature)) { Effects.DealDamage(2, it) })
            listOf(lord, bear, umbra).map { it.onBattlefield } shouldBe listOf(false, true, true)
            bear.damage shouldBe 0
        }
        rule("702.89a", "saves another such Aura, and is the one destroyed this way") {
            val bear = you.controls(creature(2, 2))
            val white = you.resolves(aura("{W}") { keywords(Keyword.UMBRA_ARMOR) }, bear)
            val outer = you.resolves(aura(enchants = TargetFilter.Enchantment) { keywords(Keyword.UMBRA_ARMOR) }, white)
            you.does(wrath(GameObjectFilter.Permanent.notColor(Color.WHITE)))
            listOf(bear, white, outer).map { it.onBattlefield } shouldBe listOf(true, true, false)
            you.life shouldBe 21
        }
    }

    keyword(Keyword.PHASING) {
        rule("702.26a", "phases out in its controller's untap step, and in again at the next") {
            val ghost = you.controls(creature(2, 2, Keyword.PHASING))
            advanceTo(Step.UPKEEP, opponent)
            you.creatures shouldBe listOf(ghost)
            advanceTo(Step.UPKEEP, you)
            you.creatures shouldBe emptyList()
            advanceTo(Step.UPKEEP, opponent)
            advanceTo(Step.UPKEEP, you)
            you.creatures shouldBe listOf(ghost)
        }
        rule("702.26g", "takes what is attached to it along, and keeps its counters") {
            val ghost = you.controls(creature(2, 2)).withCounters(CounterType.PLUS_ONE_PLUS_ONE, 1)
            val aura = you.resolves(aura { staticAbility { ability = ModifyStats(1, 1, GroupFilter.attachedCreature()) } }, ghost)
            you.resolves(targeting(TargetFilter.Creature) { Effects.PhaseOut(it) }, ghost)
            you.battlefield shouldBe emptyList()
            advanceTo(Step.UPKEEP, opponent)
            advanceTo(Step.UPKEEP, you)
            you.battlefield.toSet() shouldBe setOf(ghost, aura)
            ghost.stats shouldBe (4 to 4)
        }
    }

    keyword(Keyword.CHANGELING) {
        rule("702.73a", "is every creature type, in every zone") {
            val shapeshifter = you.controls(creature(1, 1, Keyword.CHANGELING, type = "Creature — Shapeshifter"))
            you.controls(static(ModifyStats(1, 1, GroupFilter(GameObjectFilter.Creature.withSubtype(Subtype.ELF)))))
            you.controls(static(ModifyStats(1, 1, GroupFilter(GameObjectFilter.Creature.withSubtype(Subtype.GOBLIN)))))
            shapeshifter.stats shouldBe (3 to 3)
            val inGrave = you.hasInGraveyard(creature(1, 1, Keyword.CHANGELING, type = "Creature — Shapeshifter"))
            val zombie = TargetFilter(GameObjectFilter.Creature.withSubtype(Subtype.ZOMBIE), zone = Zone.GRAVEYARD)
            you.resolves(targeting(zombie) { Effects.ReturnToHand(it) }, inGrave)
            inGrave.zone shouldBe Zone.HAND
        }
    }

    keyword(Keyword.DEVOID) {
        rule("702.114a", "is colorless despite its mana cost") {
            val drone = you.controls(creature(2, 2, Keyword.DEVOID, cost = "{1}{U}"))
            drone.colors shouldBe emptySet()
        }
    }
})
