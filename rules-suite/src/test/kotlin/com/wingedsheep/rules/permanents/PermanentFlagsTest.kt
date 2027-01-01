package com.wingedsheep.rules.permanents

import com.wingedsheep.engine.core.*
import com.wingedsheep.engine.mechanics.combat.CombatDeclarationControl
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

/** What a permanent's text can exempt it from, or hold it to, in so many words. */
class PermanentFlagsTest : RulesTest({
    val bear = creature(2, 2)
    fun flagged(flag: AbilityFlag, power: Int = 2, toughness: Int = 2, vararg keywords: Keyword) = creature(power, toughness, *keywords) { flags(flag) }

    section("The full text of the top card of its controller's graveyard") {
        val mimic = creature(0, 1) { flags(AbilityFlag.FULL_TEXT_OF_TOP_CREATURE) }
        rule("613.1c", "it has while that is a creature card") {
            you.hasInGraveyard(creature(4, 4, Keyword.FLYING))
            val shape = you.resolves(mimic)
            shape.stats shouldBe (4 to 4)
            shape has Keyword.FLYING shouldBe true
            you.resolves(spell(gainLife()))
            shape.stats shouldBe (0 to 1)
            shape has Keyword.FLYING shouldBe false
        }
        rule("614.12", "it enters with, counters included") {
            you.hasInGraveyard(creature(0, 0) {
                replacementEffect(EntersWithCounters(CounterType.PLUS_ONE_PLUS_ONE, 2, selfOnly = true))
            })
            you.resolves(mimic).stats shouldBe (2 to 2)
        }
    }

    section("Prevent all damage that would be dealt to this permanent") {
        fact("any player can remove that ability for the turn, starting only on resolution") {
            val guard = you.controls(creature(2, 3) {
                flags(AbilityFlag.PREVENT_ALL_DAMAGE_TO_SELF)
                activatedAbility {
                    cost = Costs.Free
                    restrictions = listOf(ActivationRestriction.AnyPlayerMay)
                    effect = Effects.RemoveKeyword(AbilityFlag.PREVENT_ALL_DAMAGE_TO_SELF, EffectTarget.Self)
                }
            })
            opponent.activates(guard)
            you.casts(damageSpell(1), guard)
            resolveTop()
            guard.damage shouldBe 0
            resolve()
            you.resolves(damageSpell(1), guard)
            guard.damage shouldBe 1
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            opponent.resolves(damageSpell(1), guard)
            guard.damage shouldBe 0
        }
        fact("combat damage to it is prevented too, and it still deals its own") {
            val shielded = you.controls(flagged(AbilityFlag.PREVENT_ALL_DAMAGE_TO_SELF, 2, 1))
            val blocker = opponent.controls(creature(3, 2))
            attack(shielded)
            block(blocker to shielded)
            combatDamage()
            shielded.damage shouldBe 0
            blocker.inGraveyard shouldBe true
        }
        fact("damage that can't be prevented still gets through") {
            val shielded = you.controls(flagged(AbilityFlag.PREVENT_ALL_DAMAGE_TO_SELF))
            opponent.controls(replacing(DamageCantBePrevented()))
            opponent.resolves(damageSpell(1), shielded)
            shielded.damage shouldBe 1
        }
    }

    section("In combat") {
        rule("509.1b", "can't be blocked") {
            val attacker = you.controls(flagged(AbilityFlag.CANT_BE_BLOCKED))
            val blocker = opponent.controls(bear)
            attack(attacker)
            illegal { block(blocker to attacker) }
        }
        rule("509.1b", "can't be blocked by more than one creature") {
            val attacker = you.controls(flagged(AbilityFlag.CANT_BE_BLOCKED_BY_MORE_THAN_ONE))
            val (first, second) = List(2) { opponent.controls(bear) }
            attack(attacker)
            illegal { block(first to attacker, second to attacker) }
            block(first to attacker)
        }
        rule("508.1d", "attacks if another creature does") {
            val cyclops = you.controls(flagged(AbilityFlag.MUST_ATTACK_WITH_OTHERS))
            val other = you.controls(bear)
            illegal { attack(other) }
            attack(other, cyclops)
        }
        fact("assigns no combat damage") {
            attack(you.controls(flagged(AbilityFlag.ASSIGNS_NO_COMBAT_DAMAGE)))
            combatDamage()
            opponent.life shouldBe 20
        }
        rule("113.12", "assigning no combat damage this turn isn't an ability, so losing all abilities before or after changes nothing") {
            val (before, after) = List(2) { you.controls(bear) }
            you.does(before) { Effects.RemoveAllAbilities(it) }
            for (it in listOf(before, after)) you.does(it) { t -> Effects.GrantKeyword(AbilityFlag.ASSIGNS_NO_COMBAT_DAMAGE, t) }
            you.does(after) { Effects.RemoveAllAbilities(it) }
            attack(before, after)
            combatDamage()
            opponent.life shouldBe 20
        }
        rule("113.11", "assigning no combat damage this turn isn't an ability it could be unable to have") {
            you.controls(static(RemoveKeywordStatic(AbilityFlag.ASSIGNS_NO_COMBAT_DAMAGE.name, Group(Filter.Creature), cantHaveOrGain = true)))
            val idler = you.controls(bear)
            you.does(idler) { Effects.GrantKeyword(AbilityFlag.ASSIGNS_NO_COMBAT_DAMAGE, it) }
            attack(idler)
            combatDamage()
            opponent.life shouldBe 20
        }
        rule("113.10", "its own text saying it assigns no combat damage is lost with its abilities") {
            val dove = you.controls(flagged(AbilityFlag.ASSIGNS_NO_COMBAT_DAMAGE))
            you.does(dove) { Effects.RemoveAllAbilities(it) }
            attack(dove)
            combatDamage()
            opponent.life shouldBe 18
        }
        rule("611.2a", "assigns combat damage again once the turn it assigned none is over") {
            val idler = you.controls(bear)
            you.does(idler) { Effects.GrantKeyword(AbilityFlag.ASSIGNS_NO_COMBAT_DAMAGE, it) }
            advanceTo(Step.PRECOMBAT_MAIN, whose = opponent)
            advanceTo(Step.PRECOMBAT_MAIN, whose = you)
            attack(idler)
            combatDamage()
            opponent.life shouldBe 18
        }
        rule("510.1a", "assigns damage equal to its toughness, or to its power without the sign") {
            attack(
                you.controls(flagged(AbilityFlag.ASSIGNS_COMBAT_DAMAGE_AS_TOUGHNESS, 0, 4)),
                you.controls(flagged(AbilityFlag.ASSIGNS_COMBAT_DAMAGE_AS_ABSOLUTE_POWER, -3, 4)),
            )
            combatDamage()
            opponent.life shouldBe 13
        }
        rule("509.1a", "the attacking player chooses the blocks") {
            you.controls(flagged(AbilityFlag.ATTACKER_CHOOSES_BLOCKERS))
            opponent.controls(bear)
            attack(you.controls(bear))
            advanceTo(Step.DECLARE_BLOCKERS)
            CombatDeclarationControl.inputActorFor(state, opponent.id) shouldBe you.id
        }
        rule("704.5g", "is destroyed only by enough damage from one source") {
            val ogre = opponent.controls(flagged(AbilityFlag.LETHAL_DAMAGE_FROM_SINGLE_SOURCE, 4, 4))
            repeat(2) { you.resolves(damageSpell(3), ogre) }
            ogre.onBattlefield shouldBe true
            you.resolves(damageSpell(4), ogre)
            ogre.onBattlefield shouldBe false
        }
    }

    section("Tapped") {
        fun Game.afterYourUntapStep(flag: AbilityFlag, card: CardDefinition = flagged(flag)): Obj =
            you.controls(card, tapped = true).also { advanceTo(Step.PRECOMBAT_MAIN, whose = opponent); passToYourUntap() }
        rule("502.3", "doesn't untap during its controller's untap step") {
            val sleeper = afterYourUntapStep(AbilityFlag.DOESNT_UNTAP)
            sleeper.isTapped shouldBe true
            you.does(sleeper) { Effects.Untap(it) }
            sleeper.isTapped shouldBe false
        }
        rule("502.3", "may be left tapped by choice") {
            val sword = you.controls(flagged(AbilityFlag.MAY_NOT_UNTAP), tapped = true)
            advanceTo(Step.UPKEEP, whose = opponent)
            advanceToDecision()
            choose(sword)
            advanceTo(Step.UPKEEP, whose = you)
            sword.isTapped shouldBe true
        }
        fact("only the declaration of an attacker can tap it") {
            val guarded = you.controls(creature(2, 2) {
                flags(AbilityFlag.CANT_TAP_EXCEPT_TO_ATTACK)
                activatedAbility { cost = Costs.Tap; effect = Effects.GainLife(1) }
            })
            you.does(guarded) { Effects.Tap(it) }
            guarded.isTapped shouldBe false
            illegal { you.activates(guarded) }
            attack(guarded)
            guarded.isTapped shouldBe true
        }
        fact("can't become untapped at all") {
            val frozen = afterYourUntapStep(AbilityFlag.CANT_BECOME_UNTAPPED)
            you.does(frozen) { Effects.Untap(it) }
            frozen.isTapped shouldBe true
        }
        fact("untaps by losing a counter instead, if it has one") {
            val slowed = you.controls(flagged(AbilityFlag.REMOVE_COUNTER_TO_UNTAP), tapped = true).withCounters(CounterType.PLUS_ONE_PLUS_ONE, 1)
            advanceTo(Step.UPKEEP, whose = opponent)
            advanceTo(Step.UPKEEP, whose = you)
            (slowed.isTapped to slowed.counters()) shouldBe (false to 0)
            you.does(slowed) { Effects.Tap(it) }
            advanceTo(Step.UPKEEP, whose = opponent)
            advanceTo(Step.UPKEEP, whose = you)
            slowed.isTapped shouldBe true
        }
        rule("302.6", "uses its {T} abilities as though it had haste, but can't attack") {
            you.controls(static(GrantKeyword(AbilityFlag.MAY_ACTIVATE_ABILITIES_AS_THOUGH_HASTY.name, Group(Filter.Creature.youControl()))))
            val fresh = you.controls(creature(1, 1) { activatedAbility { cost = Costs.Tap; effect = gainLife() } }, summoningSick = true)
            illegal { attack(fresh) }
            advanceTo(Step.POSTCOMBAT_MAIN)
            you.activates(fresh)
        }
        rule("122.1d", "stays stunned, as its stun counter can't be removed") {
            val (paralysed, stunned) = listOf(flagged(AbilityFlag.CANT_REMOVE_STUN_COUNTERS), bear).map { you.controls(it, tapped = true).withCounters(CounterType.STUN, 1) }
            for (it in listOf(paralysed, stunned)) repeat(2) { _ -> you.does(it) { t -> Effects.Untap(t) } }
            listOf(paralysed, stunned).map { it.isTapped to it.counters(CounterType.STUN) } shouldBe listOf(true to 1, false to 0)
        }
    }

    section("Exchanging control of groups of permanents") {
        val exchange = Effects.Pipeline {
            val mine = gather(Filter.Creature.youControl())
            val theirs = gather(Filter.Creature.opponentControls())
            run(Effects.ExchangeControl(mine, theirs))
        }
        rule("701.12b", "all the permanents change hands") {
            val mine = List(2) { you.controls(bear) }
            val theirs = List(2) { opponent.controls(bear) }
            you.does(exchange)
            mine.forEach { it.controller shouldBe opponent }
            theirs.forEach { it.controller shouldBe you }
            driver.events.filterIsInstance<ControlChangedEvent>().map { it.permanentId } shouldContainExactlyInAnyOrder
                (mine + theirs).map { it.id }
        }
        rule("701.12a", "one permanent that can't change hands prevents the entire exchange") {
            val mine = List(2) { you.controls(bear) }
            val theirs = listOf(opponent.controls(bear), opponent.controls(flagged(AbilityFlag.CANT_GAIN_CONTROL)))
            you.does(exchange)
            mine.forEach { it.controller shouldBe you }
            theirs.forEach { it.controller shouldBe opponent }
            driver.events.filterIsInstance<ControlChangedEvent>() shouldBe emptyList()
        }
        rule("701.12b", "groups with the same controller do nothing") {
            val pool = List(2) { you.controls(bear) }
            you.does(Effects.Pipeline {
                val all = gather(Filter.Creature.youControl())
                run(Effects.ExchangeControl(all, all))
            })
            pool.forEach { it.controller shouldBe you }
            driver.events.filterIsInstance<ControlChangedEvent>() shouldBe emptyList()
        }
        rule("701.12a", "unequal selections cannot be exchanged") {
            val mine = you.controls(bear)
            val theirs = List(2) { opponent.controls(bear) }
            you.does(exchange)
            mine.controller shouldBe you
            theirs.forEach { it.controller shouldBe opponent }
            driver.events.filterIsInstance<ControlChangedEvent>() shouldBe emptyList()
        }
    }

    section("Can't") {
        rule("702.18a", "be the target of spells, though abilities may") {
            val lurker = opponent.controls(flagged(AbilityFlag.CANT_BE_TARGETED_BY_SPELLS))
            illegal { you.casts(destroySpell, lurker) }
            val gun = you.controls(artifact { activatedAbility { cost = Costs.Tap; val it = target(TargetFilter.Creature); effect = Effects.Destroy(it) } })
            you.activates(gun, lurker)
            resolve()
            lurker.onBattlefield shouldBe false
        }
        rule("303.4a", "be enchanted anew, though what enchants it stays") {
            val beast = you.controls(bear)
            val aura = you.resolves(aura(), beast)
            you.does(beast) { Effects.GrantKeyword(AbilityFlag.CANT_BE_ENCHANTED, it) }
            aura.onBattlefield shouldBe true
            illegal { you.casts(aura(), beast) }
        }
        rule("701.3b", "be equipped, although equip may target it and Auras can enchant it") {
            val host = you.controls(bear)
            val other = you.controls(flagged(AbilityFlag.CANT_BE_EQUIPPED))
            val sword = you.controls(equipment { staticAbility { ability = ModifyStats(1, 1, Filters.EquippedCreature) } })
            you.activates(sword, host)
            resolve()
            you.activates(sword, other)
            resolve()
            you.does(sword, other) { equipment, creature -> Effects.AttachTargetEquipmentToCreature(equipment, creature) }
            host.stats shouldBe (3 to 3)
            other.stats shouldBe (2 to 2)
            you.resolves(aura(), other).onBattlefield shouldBe true
        }
        rule("701.3b", "be equipped, although an Aura can move onto it") {
            val host = you.controls(bear)
            val other = you.controls(flagged(AbilityFlag.CANT_BE_EQUIPPED))
            val aura = you.resolves(aura {
                staticAbility { ability = ModifyStats(1, 1, Filters.EnchantedCreature) }
                activatedAbility { cost = Costs.Mana("{1}"); val it = target(TargetFilter.Creature); effect = Effects.AttachEquipment(it) }
            }, host)
            you.activates(aura, other, paying = "{1}")
            resolve()
            aura.onBattlefield shouldBe true
            (host.stats to other.stats) shouldBe ((2 to 2) to (3 to 3))
        }
        rule("701.3b", "be enchanted by an Aura moving onto it, which stays where it is") {
            val host = you.controls(bear)
            val other = you.controls(flagged(AbilityFlag.CANT_BE_ENCHANTED))
            val aura = you.resolves(aura {
                staticAbility { ability = ModifyStats(1, 1, Filters.EnchantedCreature) }
                activatedAbility { cost = Costs.Mana("{1}"); val it = target(TargetFilter.Creature); effect = Effects.AttachEquipment(it) }
            }, host)
            you.activates(aura, other, paying = "{1}")
            resolve()
            aura.onBattlefield shouldBe true
            (host.stats to other.stats) shouldBe ((3 to 3) to (2 to 2))
        }
        rule("301.5e", "be chosen as a host for entering Equipment, which enters unattached") {
            val host = you.controls(flagged(AbilityFlag.CANT_BE_EQUIPPED))
            val sword = you.hasInGraveyard(equipment { staticAbility { ability = ModifyStats(1, 1, Filters.EquippedCreature) } })
            you.does(sword) { Effects.PutOntoBattlefieldAttachedToChosen(it) }
            decision shouldBe null
            host.stats shouldBe (2 to 2)
            sword.onBattlefield shouldBe true
        }
        rule("704.5n", "stay equipped when it gains the restriction") {
            val host = you.controls(bear)
            val sword = you.controls(equipment { staticAbility { ability = ModifyStats(1, 1, Filters.EquippedCreature) } })
            you.activates(sword, host)
            resolve()
            host.stats shouldBe (3 to 3)
            you.does(host) { Effects.GrantKeyword(AbilityFlag.CANT_BE_EQUIPPED, it) }
            host.stats shouldBe (2 to 2)
            sword.onBattlefield shouldBe true
        }
        rule("101.2", "change control") {
            val loyal = opponent.controls(flagged(AbilityFlag.CANT_GAIN_CONTROL))
            you.does(loyal) { Effects.GainControl(it) }
            loyal.controller shouldBe opponent
            you.does(loyal) { Effects.GiveControl(it, EffectTarget.PlayerRef(Player.ActivePlayer)) }
            loyal.controller shouldBe opponent
            val kept = you.controls(flagged(AbilityFlag.CANT_GAIN_CONTROL))
            you.does(kept, opponent) { it, player -> Effects.GiveControl(it, player) }
            kept.controller shouldBe you
        }
        rule("101.2", "phase out") {
            val bound = you.controls(flagged(AbilityFlag.CANT_PHASE_OUT))
            you.does(bound) { Effects.PhaseOut(it) }
            (bound in you.battlefield) shouldBe true
        }
        rule("101.2", "transform") {
            val stuck = you.controls(CardDefinition.doubleFacedPermanent(
                frontFace = creature(1, 1) { flags(AbilityFlag.CANT_TRANSFORM) }, backFace = creature(5, 5, cost = ""),
            ))
            you.does(stuck) { Effects.Transform(it) }
            stuck.stats shouldBe (1 to 1)
        }
        rule("101.2", "get counters") {
            val pure = you.controls(flagged(AbilityFlag.CANT_RECEIVE_COUNTERS))
            you.does(pure) { Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, it) }
            pure.counters() shouldBe 0
        }
        rule("101.2", "become suspected") {
            val clean = you.controls(flagged(AbilityFlag.CANT_BECOME_SUSPECTED))
            you.does(clean) { Effects.Suspect(it) }
            clean has Keyword.MENACE shouldBe false
        }
        rule("101.2", "crew Vehicles") {
            val vehicle = you.controls(permanent("Artifact — Vehicle") { power = 3; toughness = 3; keywordAbility(KeywordAbility.crew(1)) })
            val landlubber = you.controls(flagged(AbilityFlag.CANT_CREW))
            illegal { you.takes { CrewVehicle(it, vehicle.id, listOf(landlubber.id)) } }
            you.takes { CrewVehicle(it, vehicle.id, listOf(you.controls(bear).id)) }
        }
        rule("101.2", "be sacrificed, for a cost or otherwise") {
            val idol = you.controls(flagged(AbilityFlag.CANT_BE_SACRIFICED))
            val altar = you.controls(artifact { activatedAbility { cost = Costs.Sacrifice(Filter.Creature); effect = gainLife() } })
            illegal { you.activates(altar) { copy(costPayment = costs(sacrificing = listOf(idol))) } }
            you.does(Effects.SacrificeOwn(Filter.Creature))
            idol.onBattlefield shouldBe true
        }
        rule("101.2", "be sacrificed by its controller's own triggered abilities, though a spell may") {
            val clone = you.controls(flagged(AbilityFlag.CANT_BE_SACRIFICED_BY_OWN_TRIGGERS))
            you.controls(enchantment { triggeredAbility { trigger = Triggers.you.gainsLife(); effect = Effects.SacrificeOwn(Filter.Creature) } })
            you.does(gainLife())
            resolve()
            clone.onBattlefield shouldBe true
            you.does(Effects.SacrificeOwn(Filter.Creature))
            clone.onBattlefield shouldBe false
        }
        rule("101.2", "be exiled by its controller's own triggered abilities, though an opponent's may") {
            fun banisher() = enchantment { triggeredAbility { trigger = Triggers.you.gainsLife(); val it = target(TargetFilter.Creature); effect = Effects.Exile(it) } }
            val clone = you.controls(flagged(AbilityFlag.CANT_BE_EXILED_BY_OWN_TRIGGERS))
            for ((seat, zone) in listOf(you to Zone.BATTLEFIELD, opponent to Zone.EXILE)) {
                seat.controls(banisher())
                seat.does(gainLife())
                if (decision != null) chooseTargets(clone)
                resolve()
                clone.zone shouldBe zone
            }
        }

        val shielded = flagged(AbilityFlag.CANT_BE_EXILED_BY_OWN_TRIGGERS)
        fun Game.onEntry(action: Effect) = you.resolves(enchantment {
            triggeredAbility { trigger = Triggers.self.enters(); effect = action }
        })

        fact("be chosen for exile by its controller's trigger, even when an opponent chooses", players = 3) {
            val yours = you.controls(shielded)
            val ordinary = you.controls(bear)
            val theirs = opponent.controls(shielded)
            onEntry(Effects.Pipeline {
                exile(chooseExactly(1, gather(Filter.Creature), chooser = Chooser.Opponent))
            })
            chooseOption("Player 2")
            val pick = pending<SelectCardsDecision>()
            pick.playerId shouldBe opponent.id
            pick.options shouldContainExactlyInAnyOrder listOf(ordinary.id, theirs.id)
            illegal { choose(yours) }
            choose(theirs)
            theirs.zone shouldBe Zone.EXILE
            yours.onBattlefield shouldBe true
        }
        fact("take the place of a legal choice when a trigger requires an exile") {
            val safe = you.controls(shielded)
            val other = you.controls(bear)
            onEntry(Effects.Pipeline { exile(chooseExactly(1, gather(Filter.Creature))) })
            decision shouldBe null
            safe.onBattlefield shouldBe true
            other.zone shouldBe Zone.EXILE
        }
        fact("satisfy its controller's optional exile choice, though a spell can still exile it") {
            val safe = you.controls(shielded)
            val source = onEntry(Effects.Pipeline {
                val chosen = chooseUpTo(1, gather(Filter.Creature))
                exile(chosen, linkToSource = true)
                run(Effects.If(Conditions.Not(Conditions.CollectionContainsMatch(chosen)), SacrificeSelfEffect))
            })
            decision shouldBe null
            source.inGraveyard shouldBe true
            safe.onBattlefield shouldBe true
            you.does(Effects.Pipeline { exile(chooseUpTo(1, gather(Filter.Creature))) })
            choose(safe)
            safe.zone shouldBe Zone.EXILE
        }
        fact("prevent a choice to keep it when only the remainder is exiled") {
            val safe = you.controls(shielded)
            val other = you.controls(bear)
            onEntry(Effects.Pipeline {
                val (_, rest) = chooseExactlySplit(1, gather(Filter.Creature))
                exile(rest)
            })
            choose(safe)
            other.zone shouldBe Zone.EXILE
            safe.onBattlefield shouldBe true
        }
    }

    section("Keeps") {
        rule("400.7", "its counters wherever it goes, except to a hand or library") {
            val card = you.controls(flagged(AbilityFlag.RETAIN_COUNTERS_EXCEPT_HAND_AND_LIBRARY)).withCounters(CounterType.PLUS_ONE_PLUS_ONE, 2)
            you.does(card) { Effects.Destroy(it) }
            you.does(card) { Effects.Move(it, Zone.BATTLEFIELD) }
            card.stats shouldBe (4 to 4)
            you.does(card) { Effects.ReturnToHand(it) }
            you.resolves(card)
            card.stats shouldBe (2 to 2)
        }
        rule("704.5i", "itself on the battlefield with no loyalty") {
            you.controls(static(GrantKeyword(AbilityFlag.SURVIVES_ZERO_LOYALTY.name, Group(Filter.Planeswalker.youControl()))))
            val (yours, theirs) = you.controls(planeswalker(2)) to opponent.controls(planeswalker(2))
            listOf(yours, theirs).forEach { you.resolves(damageSpell(2), it) }
            (yours.onBattlefield to theirs.onBattlefield) shouldBe (true to false)
        }
        fact("the right to be discarded for nothing") {
            val vultures = you.holds(flagged(AbilityFlag.MAY_DISCARD_SELF))
            val offered = you.legalActions.filterIsInstance<ActivateAbility>().single { it.sourceId == vultures.id }
            you.takes { offered }
            vultures.inGraveyard shouldBe true
        }
        fact("its controller drawing from the bottom of their library") {
            you.controls(flagged(AbilityFlag.DRAW_FROM_BOTTOM))
            val drawn = listOf(you, opponent).associateWith { listOf(it.library.first(), it.library.last()) }
            for (seat in listOf(you, opponent)) seat.does(Effects.DrawCards(1))
            drawn.getValue(you).map { it.zone } shouldBe listOf(Zone.LIBRARY, Zone.HAND)
            drawn.getValue(opponent).map { it.zone } shouldBe listOf(Zone.HAND, Zone.LIBRARY)
        }
    }
})

private fun Game.passToYourUntap() = advanceTo(Step.UPKEEP, whose = you)
