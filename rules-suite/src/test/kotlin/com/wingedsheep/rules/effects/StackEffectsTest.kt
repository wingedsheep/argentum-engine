package com.wingedsheep.rules.effects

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

/** Spells and abilities on the stack: countering, copying and retargeting them. */
class StackEffectsTest : RulesTest({

    val creatures = Filter.Creature

    /** "{0}: You gain 1 life", an ability worth countering. */
    fun fountain() = artifact { activatedAbility { cost = Costs.Free; effect = gainLife() } }

    section("Countering") {
        fact("into exile, a hand, a library or onto the battlefield") {
            fun Game.countered(effect: Effect): Obj {
                val bear = opponent.casts(creature(1, 1))
                you.resolves(instant { target(TargetFilter.SpellOnStack); this.effect = effect }, bear)
                return bear
            }
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            countered(Effects.CounterSpellToExile()).zone shouldBe Zone.EXILE
            countered(Effects.CounterSpellToHand()).zone shouldBe Zone.HAND
            countered(Effects.CounterSpellToBattlefield()).controller shouldBe you
            countered(Effects.CounterSpellToLibrary(LibraryChoicePosition.Top)) shouldBe opponent.library.first()
        }
        fact("unless its controller pays, a fixed or counted amount") {
            fun Game.taxed(effect: Effect): Obj {
                val bear = opponent.casts(creature(1, 1))
                opponent.addMana("{2}")
                you.resolves(instant { target(TargetFilter.SpellOnStack); this.effect = effect }, bear)
                return bear
            }
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            taxed(Effects.CounterUnlessPays("{2}")).also { yes(); resolve() }.onBattlefield shouldBe true
            taxed(Effects.CounterUnlessDynamicPays(Amount.Fixed(2))).also { no(); resolve() }.inGraveyard shouldBe true
        }
        rule("701.6a", "an ability, or everything there is") {
            val fountain = opponent.controls(fountain())
            opponent.activates(fountain)
            you.casts(spell(gainLife(5)))
            you.does(Effects.CounterAllOpponentStackObjects())
            resolve()
            listOf(you.life, opponent.life) shouldBe listOf(25, 20)
            opponent.activates(fountain)
            you.does(Effects.CounterAllStackObjects())
            opponent.life shouldBe 20
        }
        fact("exiled instead of countered, even if it can't be countered") {
            val spell = opponent.casts(spell(gainLife()))
            you.casts(counterSpell, spell)
            you.does(spell) { Effects.MakeSpellUncounterable(it) }
            opponent.life shouldBe 21
            val other = opponent.casts(spell(gainLife()))
            you.does(other) { Effects.ExileTargetSpell() }
            other.zone shouldBe Zone.EXILE
            val third = opponent.casts(spell(gainLife()))
            you.does(Effects.ExileSpellsOnStack(opponentsOnly = true))
            third.zone shouldBe Zone.EXILE
            opponent.life shouldBe 21
        }
        fact("returned to its owner's hand, spell or permanent") {
            val spell = opponent.casts(spell(gainLife()))
            you.does(spell) { Effects.ReturnSpellToOwnersHand() }
            spell.zone shouldBe Zone.HAND
            val other = opponent.casts(spell(gainLife()))
            you.does(other) { Effects.ReturnSpellOrPermanentToOwnersHand(it) }
            other.zone shouldBe Zone.HAND
        }
        fact("each spell and ability an opponent has there, unless they pay") {
            val spell = opponent.casts(instant { effect = gainLife() })
            opponent.activates(opponent.controls(artifact { activatedAbility { cost = Costs.Free; effect = gainLife() } }))
            you.casts(instant { effect = Effects.CounterUnlessPays("{4}", target = CounterTarget.SpellOrAbility, targetSource = CounterTargetSource.EachOnStack()) })
            resolveTop()
            stackSize shouldBe 0
            (spell.inGraveyard to opponent.life) shouldBe (true to 20)
        }
        fact("whatever triggered this, or targeted it") {
            you.controls(enchantment { triggeredAbility { trigger = Triggers.anOpponent.casts(); effect = Effects.CounterUnlessPays("{3}", targetSource = CounterTargetSource.TriggeringEntity) } })
            opponent.resolves(instant { effect = gainLife() })
            opponent.life shouldBe 20
            val keeper = you.controls(creature(1, 1) { triggeredAbility { trigger = Triggers.self.becomesTarget(); effect = Effects.CounterTargetingSource() } })
            opponent.activates(opponent.controls(artifact { activatedAbility { cost = Costs.Free; val t = target(TargetFilter.Creature); effect = Effects.Destroy(t) } }), keeper)
            resolve()
            keeper.onBattlefield shouldBe true
        }
    }

    section("Copying") {
        rule("707.10", "a copy of a spell resolves too, and isn't cast") {
            val gain = you.casts(spell(gainLife(3)))
            opponent.does(gain) { Effects.CopyTargetSpell(it) }
            listOf(you.life, opponent.life) shouldBe listOf(23, 23)
        }
        rule("707.10c", "its controller may choose new targets for a copy") {
            val (one, other) = List(2) { opponent.controls(creature(0, 9)) }
            val bolt = you.casts(damageSpell(3), one)
            you.does(bolt) { Effects.CopyTargetSpell(it) }
            chooseTargets(other)
            resolve()
            listOf(one.damage, other.damage) shouldBe listOf(3, 3)
        }
        fact("the next spell, or each one this turn") {
            you.does(Effects.CopyNextSpellCast())
            repeat(2) { you.does(gainLife()) }
            you.life shouldBe 23
            you.does(Effects.CopyEachSpellCast())
            repeat(2) { you.does(gainLife()) }
            you.life shouldBe 27
        }
        fact("each spell targeted") {
            val gain = you.casts(spell(gainLife(3)))
            you.casts(instant {
                targets(TargetFilter.SpellOnStack, count = 2, minCount = 1)
                effect = Effects.CopyEachTargetSpell()
            }, gain)
            resolve()
            you.life shouldBe 26
        }
        fact("a triggered ability") {
            you.controls(static(ModifyStats(0, 0, Group(creatures))))
            you.casts(creature(1, 1) { triggeredAbility { trigger = Triggers.self.enters(); effect = gainLife() } })
            resolveTop()
            val trigger = obj(state.stack.last())
            you.casts(instant {
                val t = target(TargetFilter.TriggeredAbilityOnStack)
                effect = Effects.CopyTargetTriggeredAbility(t)
            }, trigger)
            resolve()
            you.life shouldBe 22
        }
        fact("an activated ability") {
            you.activates(you.controls(fountain()))
            you.casts(instant {
                val t = target(TargetFilter.SpellOrAbilityOnStack)
                effect = Effects.CopyTargetSpellOrAbility(t)
            }, obj(state.stack.last()))
            resolve()
            you.life shouldBe 22
        }
        fact("for each other thing it could target") {
            val bears = List(3) { opponent.controls(creature(0, 9)) }
            you.controls(enchantment {
                triggeredAbility {
                    trigger = Triggers.you.casts(Filter.Instant)
                    effect = Effects.CopyForEachOtherPossibleTarget(creatures)
                }
            })
            you.resolves(damageSpell(2), bears[0])
            bears.map { it.damage } shouldBe listOf(2, 2, 2)
        }
        fact("a chain its victims may pass on") {
            val bear = opponent.controls(creature(1, 1))
            val chain = instant {
                val t = target(TargetFilter.Permanent)
                effect = Effects.ChainCopy(Effects.Destroy(t), t, CopyRecipient.TARGET_CONTROLLER, TargetObject(filter = TargetFilter.Permanent))
            }
            val rock = you.controls(artifact())
            you.resolves(chain, bear)
            yes()
            if (decision is ChooseTargetsDecision) chooseTargets(rock) else choose(rock)
            resolve()
            if (decision is YesNoDecision) no()
            rock.inGraveyard shouldBe true
        }
        fact("the ability that targeted something") {
            val hoplite = you.controls(creature(1, 1) {
                triggeredAbility { trigger = Triggers.self.becomesTarget(); oncePerTurn = true; effect = Effects.CopyTargetTriggeredAbility(EffectTarget.TargetingSource) }
            })
            you.controls(enchantment {
                triggeredAbility {
                    trigger = Triggers.you.gainsLife()
                    val t = target(TargetFilter.Creature)
                    effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, t)
                }
            })
            you.casts(instant { effect = gainLife() })
            resolveTop()
            if (decision != null) chooseTargets(hoplite)
            repeat(6) { if (decision != null) { if (decision is YesNoDecision) no() else choose(hoplite) } else if (stackSize > 0) resolveTop() }
            hoplite.stats shouldBe (3 to 3)
        }
    }

    section("Retargeting") {
        rule("115.7a", "changing the target of a spell with a single target") {
            val (one, other) = List(2) { opponent.controls(creature(0, 9)) }
            val bolt = you.casts(targeting(TargetFilter.Creature) { Effects.DealDamage(3, it) }, one)
            you.does(bolt) { Effects.ChangeSpellTarget() }
            choose(other)
            resolve()
            listOf(one.damage, other.damage) shouldBe listOf(0, 3)
        }
        rule("115.7a", "changing it to something in particular") {
            val bolt = opponent.casts(damageSpell(3), you)
            you.does(bolt, opponent) { spell, player -> Effects.ChangeTarget(to = player, spell = spell) }
            if (decision != null) chooseTargets(opponent)
            resolve()
            listOf(you.life, opponent.life) shouldBe listOf(20, 17)
        }
        fact("at random") {
            val bear = opponent.controls(creature(0, 9))
            you.controls(enchantment {
                triggeredAbility { trigger = Triggers.anyPlayer.casts(Filter.Instant); effect = Effects.ReselectTargetRandomly() }
            })
            you.resolves(targeting(TargetFilter.Creature) { Effects.DealDamage(3, it) }, bear)
            bear.damage shouldBe 3
        }
        fact("a keyword for a spell") {
            val bear = opponent.controls(creature(0, 9))
            val bolt = you.casts(damageSpell(3), bear)
            you.does(bolt) { Effects.GrantKeywordToSpell(Keyword.LIFELINK, it) }
            you.life shouldBe 23
        }
    }

    section("Afterwards") {
        fact("exiled as it resolves, with counters") {
            val gain = you.casts(spell(gainLife()))
            you.does(gain) { Effects.MarkSpellExileWithCounters(it, CounterType.TIME, 2) }
            gain.zone shouldBe Zone.EXILE
            gain.counters(CounterType.TIME) shouldBe 2
        }
    }

    section("Its targets, when it triggers something") {
        /** An enchantment that, when a player chooses targets, lets [retarget] change them. */
        fun meddler(retarget: () -> Effect) = enchantment {
            triggeredAbility { trigger = Triggers.you.casts(Filter.Instant); effect = retarget() }
        }
        fact("changed by you") {
            you.controls(meddler { Effects.ChangeTriggeringObjectTargets() })
            val (first, second) = List(2) { opponent.controls(creature(1, 1)) }
            you.casts(targeting(TargetFilter.Creature) { Effects.Exile(it) }, first)
            resolveTop()
            choose(second)
            resolve()
            listOf(first.zone, second.zone) shouldBe listOf(Zone.BATTLEFIELD, Zone.EXILE)
        }
        fact("changed by whoever owns a chosen card") {
            opponent.hasOnTopOfLibrary(artifact("{5}"))
            you.controls(meddler {
                Effects.Pipeline {
                    val revealed = gather(CardSource.TopOfLibrary(1, Player.Each), revealed = true)
                    run(Effects.ChangeTriggeringObjectTargets(chooserOwnerOf = filter(revealed, CollectionFilter.GreatestManaValue)))
                }
            })
            val (first, second) = List(2) { opponent.controls(creature(1, 1)) }
            you.casts(targeting(TargetFilter.Creature) { Effects.Exile(it) }, first)
            resolveTop()
            decision!!.playerId shouldBe opponent.id
            choose(second)
            resolve()
            listOf(first.zone, second.zone) shouldBe listOf(Zone.BATTLEFIELD, Zone.EXILE)
        }
    }
})
