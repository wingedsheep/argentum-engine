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

/** Putting counters on things, moving them and taking them off. */
class CounterTest : RulesTest({

    val plusOne = CounterType.PLUS_ONE_PLUS_ONE
    val charge = CounterType.CHARGE
    val creatures = Filter.Creature

    section("A kind with no rules of its own, and a card milled for each") {
        val shred = CounterType.SHRED
        val shredder = creature(1, 1) {
            triggeredAbility {
                trigger = Triggers.you.beginningOf(Step.UPKEEP)
                effect = Effects.AddCounters(shred, 1, EffectTarget.Self) then Patterns.Library.mill(DynamicAmounts.countersOnSelf(shred))
            }
        }
        rule("608.2c", "counting the one just put on it, and no other kind") {
            val vandal = you.controls(shredder).withCounters(shred, 1).withCounters(charge, 3)
            advanceTo(Step.UPKEEP, you)
            val before = you.library.size
            resolve()
            (vandal.counters(shred) to before - you.library.size) shouldBe (2 to 2)
            vandal.stats shouldBe (1 to 1)
        }
        rule("608.2h", "or the ones it last had, if it left first") {
            val vandal = you.controls(shredder).withCounters(shred, 2)
            advanceTo(Step.UPKEEP, you)
            val before = you.library.size
            you.does(vandal) { Effects.Destroy(it) }
            resolve()
            (vandal.zone to before - you.library.size) shouldBe (Zone.GRAVEYARD to 2)
        }
    }

    section("Putting them on") {
        fact("a source sacrificed to pay for its own counters gets none in the graveyard") {
            val source = you.controls(creature(1, 1) {
                activatedAbility {
                    cost = Costs.SacrificeSelf
                    effect = Effects.AddDynamicCounters(CounterType.PLUS_ONE_PLUS_ONE, Amount.Fixed(2), EffectTarget.Self) then gainLife()
                }
            })
            you.activates(source)
            resolve()
            you.life shouldBe 21
            source.zone shouldBe Zone.GRAVEYARD
            source.counters() shouldBe 0
        }
        rule("701.46a", "adapt does nothing to a creature that already has a +1/+1 counter") {
            val frog = you.controls(creature(1, 1))
            you.does(frog) { Effects.Adapt(2, it) }
            frog.counters(plusOne) shouldBe 2
            you.does(frog) { Effects.Adapt(2, it) }
            frog.counters(plusOne) shouldBe 2
            you.does(frog) { Effects.AdaptAsThoughNoCounters(it) }
            repeat(2) { you.does(frog) { Effects.Adapt(2, it) } }
            frog.counters(plusOne) shouldBe 4
        }
        fact("up to a number of your choice, or up to a total") {
            val rock = you.controls(artifact())
            you.does(rock) { Effects.AddCountersUpTo(charge, 3, it) }
            chooseNumber(2)
            rock.counters(charge) shouldBe 2
            you.does(rock) { Effects.AddCountersWithLimit(charge, Amount.Fixed(5), Amount.Fixed(4), it) }
            rock.counters(charge) shouldBe 4
        }
        fact("another of a kind it has") {
            val bear = you.controls(creature(1, 1)).withCounters(plusOne, 1)
            you.does(bear) { Effects.AddCountersOfChosenKind(it) }
            if (decision != null) chooseOption(0)
            bear.counters(plusOne) shouldBe 2
        }
        fact("another of a kind you choose, when it has several") {
            val bear = you.controls(creature(1, 1)).withCounters(plusOne, 1).withCounters(charge, 1)
            you.does(bear) { Effects.AddCountersOfChosenKind(it) }
            chooseOption("charge")
            (bear.counters(plusOne) to bear.counters(charge)) shouldBe (1 to 2)
        }
        fact("twice as many") {
            val bear = you.controls(creature(1, 1)).withCounters(plusOne, 3)
            you.does(bear) { Effects.DoubleCounters(target = it) }
            bear.counters(plusOne) shouldBe 6
        }
        fact("divided among creatures") {
            val (one, other) = List(2) { you.controls(creature(1, 1)) }
            you.does(Effects.DistributeCountersAmongFiltered(3, filter = creatures))
            distribute(one to 1, other to 2)
            listOf(one, other).map { it.counters(plusOne) } shouldBe listOf(1, 2)
            you.casts(instant {
                targets(TargetFilter.Creature, count = 2)
                effect = Effects.DistributeCountersAmongTargets(3)
            }, one, other)
            resolve()
            distribute(one to 2, other to 1)
            listOf(one, other).map { it.counters(plusOne) } shouldBe listOf(3, 3)
        }
        rule("601.2d", "divided as it triggers, even among one: what there is to divide later doesn't matter") {
            repeat(3) { you.controls(land()) }
            val bear = you.controls(creature(1, 1))
            you.casts(artifact { triggeredAbility {
                trigger = Triggers.self.enters()
                targets(TargetFilter.Creature, minCount = 0, unlimited = true)
                effect = Effects.DistributeCountersAmongTargets(DynamicAmounts.landsYouControl())
            } })
            resolveTop()
            chooseTargets(bear)
            repeat(2) { you.controls(land()) }
            resolve()
            bear.counters(plusOne) shouldBe 3
        }
        rule("603.7c", "divided among creatures until the end step, when as many come off the ones still there") {
            val minusOne = CounterType.MINUS_ONE_MINUS_ONE
            val spread = Effects.DistributeCountersAmongTargets(3, minusOne, removeAtStep = Step.END)
            /** The division is announced for a trigger, and asked for as a spell that names none resolves. */
            fun attempt(spreads: (Obj, Obj) -> Unit) {
                val (stayed, returned) = List(2) { opponent.controls(creature(9, 9)) }
                stayed.withCounters(minusOne, 1)
                spreads(stayed, returned)
                resolve()
                you.does(returned) { Effects.Move(it, Zone.EXILE) then Effects.Move(it, Zone.BATTLEFIELD) }
                for (each in listOf(stayed, returned)) you.does(each) { Effects.AddCounters(minusOne, 1, it) }
                listOf(stayed, returned).map { it.counters(minusOne) } shouldBe listOf(4, 1)
                advanceTo(Step.END)
                resolve()
                listOf(stayed, returned).map { it.counters(minusOne) } shouldBe listOf(2, 1)
                advanceToNextTurn()
                advanceTo(Step.END)
                resolve()
                listOf(stayed, returned).map { it.counters(minusOne) } shouldBe listOf(2, 1)
            }
            attempt { stayed, returned ->
                val swarm = you.controls(creature(3, 3) {
                    triggeredAbility {
                        trigger = Triggers.self.dies()
                        targets(TargetFilter.Creature, count = 3, minCount = 1)
                        effect = spread
                    }
                })
                you.resolves(destroySpell, swarm)
                chooseTargets(stayed, returned)
                distribute(stayed to 2, returned to 1)
            }
            advanceTo(Step.PRECOMBAT_MAIN, you)
            attempt { stayed, returned ->
                you.resolves(instant { targets(TargetFilter.Creature, count = 2); effect = spread }, stayed, returned)
                distribute(stayed to 2, returned to 1)
            }
        }
        fact("more of them this turn") {
            val bear = you.controls(creature(1, 1))
            you.does(Effects.GrantCounterPlacementModifier())
            you.does(bear) { Effects.AddCounters(plusOne, 1, it) }
            bear.counters(plusOne) shouldBe 2
        }
        rule("701.34a", "proliferate adds one of each kind already there") {
            val bear = you.controls(creature(1, 1)).withCounters(plusOne, 1).withCounters(charge, 2)
            val bare = you.controls(creature(1, 1))
            you.does(Effects.Proliferate())
            choose(bear)
            listOf(bear.counters(plusOne), bear.counters(charge), bare.counters(plusOne)) shouldBe listOf(2, 3, 0)
        }
        rule("701.34a", "tickets are player counters and proliferate alongside energy") {
            you.does(Effects.AddCounters(CounterType.TICKET, 1, EffectTarget.Controller) then Effects.GetEnergy(2))
            you.does(Effects.Proliferate())
            choose(you)
            you.counters(CounterType.TICKET) shouldBe 2
            you.counters(CounterType.ENERGY) shouldBe 3
            opponent.counters(CounterType.TICKET) shouldBe 0
        }
        rule("122.1", "a player who can't get counters gets none") {
            you.does(opponent) { Effects.LockPlayerCounters(it) }
            opponent.does(Effects.GetEnergy(2))
            opponent.counters(CounterType.ENERGY) shouldBe 0
        }
        rule("701.47a", "amass grows an Army, or makes one") {
            you.does(Effects.Amass(2, "Orc"))
            you.creatures.single().stats shouldBe (2 to 2)
            you.does(Effects.Amass(1, "Zombie"))
            val army = you.creatures.single()
            army.stats shouldBe (3 to 3)
            army.subtypes shouldContainAll listOf("Army", "Orc", "Zombie")
        }
        rule("701.47a", "amass puts its counters on the Army you choose") {
            val armies = List(2) { you.controls(creature(1, 1, type = "Creature — Zombie Army")) }
            you.does(Effects.Amass(2, "Orc"))
            choose(armies[1])
            armies.map { it.stats } shouldBe listOf(1 to 1, 3 to 3)
            ("Orc" in armies[1].subtypes) shouldBe true
        }
        rule("107.14", "energy is paid from the counters you have") {
            you.does(Effects.GetEnergy(3))
            you.does(Effects.MayPay(cost = Effects.PayExactCounters(CounterType.ENERGY, 2), then = gainLife()))
            if (decision is YesNoDecision) yes()
            you.counters(CounterType.ENERGY) shouldBe 1
            you.life shouldBe 21
            you.does(Effects.Composite(listOf(
                Effects.PayCounters(CounterType.ENERGY, storeAmountAs = "paid"),
                Effects.GainLife(DynamicAmounts.storedNumber("paid")),
            )))
            chooseNumber(1)
            you.counters(CounterType.ENERGY) shouldBe 0
            you.life shouldBe 22
        }
        rule("122.1", "the same ones that were just put on something else") {
            val thief = you.controls(creature(1, 1) {
                triggeredAbility {
                    trigger = Triggers.a(Filter.Creature.opponentControls()).getsCounters()
                    effect = Effects.RepeatCounterPlacement(EffectTarget.Self)
                }
            })
            val bear = opponent.controls(creature(2, 2))
            opponent.does(bear) { Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 2, it) }
            (bear.stats to thief.stats) shouldBe ((4 to 4) to (3 to 3))
        }
        fact("one for each keyword among some cards") {
            you.hasInGraveyard(creature(1, 1, Keyword.FLYING, Keyword.TRAMPLE))
            you.hasInGraveyard(creature(1, 1, Keyword.FLYING))
            val bear = you.controls(creature(1, 1))
            you.does(Effects.Pipeline {
                collectForEachKeywordCounter(gather(Zone.GRAVEYARD), listOf(Keyword.FLYING, Keyword.HASTE, Keyword.TRAMPLE)) {
                    val chosen = gather(Zone.BATTLEFIELD, filter = Filter.Creature)
                    runStoringCollection { placed ->
                        Effects.AddCountersOfChosenKind(target = chosen.asTarget, kindFrom = CounterKindSource.ITERATION, storePlacementsAs = placed)
                    }
                }
            })
            listOf(Keyword.FLYING, Keyword.HASTE, Keyword.TRAMPLE).map { bear has it } shouldBe listOf(true, false, true)
        }
        fact("a kind it doesn't have yet, at random or chosen") {
            val kinds = listOf(CounterType.FLYING, CounterType.REACH)
            val giant = you.controls(creature(3, 3) {
                activatedAbility { cost = Costs.Free; effect = Effects.AddCounterOfAbsentKind(kinds = kinds, atRandom = true) }
                activatedAbility { cost = Costs.Free; effect = Effects.AddCounterOfAbsentKind(kinds = kinds + CounterType.TRAMPLE) }
            })
            repeat(3) { you.activates(giant); resolve() }
            kinds.map { giant.counters(it) } shouldBe listOf(1, 1)
            you.activates(giant, index = 1)
            resolve()
            if (decision != null) chooseOption(0)
            giant.counters(CounterType.TRAMPLE) shouldBe 1
        }
        fact("divided as you choose, up to so many in all") {
            val (one, other) = List(2) { you.controls(creature(1, 1)) }
            you.resolves(instant {
                targets(TargetFilter.Creature, count = 2, optional = true)
                effect = Effects.DistributeCountersAmongTargets(DynamicAmounts.fixed(3), upTo = true)
            }, one, other)
            distribute(one to 1, other to 1)
            listOf(one, other).map { it.counters() } shouldBe listOf(1, 1)
        }
        fact("moved, drawing a card if any did") {
            val (from, to) = List(2) { you.controls(creature(1, 1)) }
            from.withCounters(CounterType.PLUS_ONE_PLUS_ONE, 2)
            you.does(from, to) { a, b -> Effects.MoveChosenCountersToTarget(source = a, destination = b, drawCardOnMove = true) }
            while (decision is ChooseNumberDecision) chooseNumber(1)
            decision?.let { error("Unexpected $it") }
            listOf(from.counters(), to.counters(), you.hand.size) shouldBe listOf(1, 1, 1)
        }
        fact("one of a kind something else has, unless it has that kind already") {
            val donor = you.controls(creature(1, 1)).withCounters(plusOne, 3)
            val bear = you.controls(creature(1, 1))
            repeat(2) {
                you.does(bear, donor) { to, from -> Effects.AddCountersOfChosenKind(to, chooseFrom = from, onlyIfMissing = true) }
                if (decision != null) chooseOption(0)
                listOf(bear, donor).map { it.counters(plusOne) } shouldBe listOf(1, 3)
            }
        }
        fact("one of a kind it has, on each of your other creatures") {
            val donor = you.controls(creature(1, 1)).withCounters(charge, 1)
            val others = List(2) { you.controls(creature(1, 1)) }
            val (relic, theirs) = you.controls(artifact()) to opponent.controls(creature(1, 1))
            you.does(donor) { Effects.AddCountersOfChosenKind(it, chooseFrom = it, putOnOtherCreatures = true) }
            if (decision != null) chooseOption(0)
            (others + donor + relic + theirs).map { it.counters(charge) } shouldBe listOf(1, 1, 1, 0, 0)
        }
        fact("only on the ones that can have them") {
            val (bear, sealed) = you.controls(creature(1, 1)) to you.controls(creature(1, 1) { flags(AbilityFlag.CANT_RECEIVE_COUNTERS) })
            you.controls(enchantment { triggeredAbility { trigger = Triggers.a(creatures).getsCounters(CounterType.PLUS_ONE_PLUS_ONE); effect = gainLife() } })
            you.does(Effects.ForEachInGroup(Group(Filter.Creature), Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.IterationEntity)))
            (bear.counters() to sealed.counters()) shouldBe (1 to 0)
            you.life shouldBe 21
        }
        fact("entry counters apply to negative printed toughness before checking for lethal toughness") {
            val alive = you.resolves(creature(-1, -1) {
                replacementEffect(EntersWithCounters(count = 2, selfOnly = true))
            })
            val dead = you.resolves(creature(-1, -1) {
                replacementEffect(EntersWithCounters(count = 1, selfOnly = true))
            })
            (alive.zone to dead.zone) shouldBe (Zone.BATTLEFIELD to Zone.GRAVEYARD)
        }
        rule("614.12", "one more on this creature, but not on others, or as it enters itself") {
            val mowu = you.resolves(creature(1, 1) {
                replacementEffect(EntersWithCounters(count = 1, selfOnly = true))
                replacementEffect(ModifyCounterPlacement(modifier = 1, appliesTo = EventPattern.CounterPlacementEvent(counterType = CounterType.PLUS_ONE_PLUS_ONE, recipient = Recipient.Self)))
            })
            val entered = mowu.counters()
            val bear = you.controls(creature(1, 1))
            for (it in listOf(mowu, bear)) you.does(it) { target -> Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, target) }
            (mowu.counters() - entered to bear.counters()) shouldBe (2 to 1)
        }
        fact("adapting for {1} at least, when the ability costs {2} less") {
            you.controls(static(ReduceActivatedAbilityCost(filter = Group(Filter.Creature.youControl()), amount = Amount.Fixed(2), manaFloor = 1)))
            val (cheap, dear) = listOf("{2}", "{4}").map { price -> you.controls(creature(1, 1) { activatedAbility { cost = Costs.Mana(price); effect = Effects.Adapt(1) } }) }
            illegal { you.activates(cheap) }
            you.activates(cheap, paying = "{1}")
            illegal { you.activates(dear, paying = "{1}") }
            you.activates(dear, paying = "{2}")
        }
        rule("701.44a", "exploring puts none on a creature that can't have them") {
            val pure = you.controls(creature(2, 2) { countsEach(Triggers.self.getsCounters()); staticAbility { ability = CantReceiveCounters(Group.source()) } })
            val spell = you.hasOnTopOfLibrary(creature(1, 1))
            you.does(pure) { Effects.Explore(it) }
            if (decision is YesNoDecision) yes() else if (decision != null) chooseOption(0)
            resolve()
            (pure.stats to you.counters(CounterType.ENERGY)) shouldBe ((2 to 2) to 0)
            spell.onBattlefield shouldBe false
        }
        rule("101.2", "on each of several creatures but the one that can't have them, and only the others got any") {
            val (bear, pure) = you.controls(creature(1, 1)) to you.controls(creature(1, 1) { staticAbility { ability = CantReceiveCounters(Group.source()) } })
            you.controls(enchantment { countsEach(Triggers.a(Filter.Creature).getsCounters(CounterType.PLUS_ONE_PLUS_ONE)) })
            you.does(Effects.Pipeline { run(Effects.AddCountersToCollection(gather(CardSource.BattlefieldMatching(Filter.Creature)), CounterType.PLUS_ONE_PLUS_ONE)) })
            resolve()
            (listOf(bear, pure).map { it.counters() } to you.counters(CounterType.ENERGY)) shouldBe (listOf(1, 0) to 1)
        }
    }

    section("Moving and removing them") {
        fun Game.pair(): Pair<Obj, Obj> =
            you.controls(creature(1, 1)).withCounters(plusOne, 3).withCounters(charge, 1) to you.controls(creature(1, 1))

        fact("a number of them") {
            val (from, to) = pair()
            you.does(from, to) { a, b -> Effects.MoveCounters(plusOne, Amount.Fixed(2), a, b) }
            listOf(from.counters(plusOne), to.counters(plusOne)) shouldBe listOf(1, 2)
        }
        rule("608.2h", "onto another creature with the same controller, not if either has changed hands by then") {
            val move = instant {
                val (from, to) = targets(TargetFilter.Creature, count = 2, sameController = true)
                effect = Effects.If(
                    condition = Conditions.EntityMatches(to, Filter.Creature.targetPlayerControls(EffectTarget.TargetController)),
                    then = Effects.MoveCounters(plusOne, Amount.Fixed(1), from, to),
                )
            }
            for (stolen in listOf(null, 0, 1)) {
                val pair = pair().toList()
                you.casts(move, *pair.toTypedArray())
                stolen?.let { which -> opponent.does(pair[which]) { Effects.GainControl(it) } }
                resolve()
                pair.map { it.counters(plusOne) } shouldBe if (stolen == null) listOf(2, 1) else listOf(3, 0)
            }
        }
        fact("all of them") {
            val (from, to) = pair()
            you.does(from, to) { a, b -> Effects.MoveAllCounters(a, b) }
            listOf(to.counters(plusOne), to.counters(charge), from.counters(plusOne)) shouldBe listOf(3, 1, 0)
        }
        fact("one of each kind it lacks") {
            val (from, to) = pair()
            to.withCounters(plusOne, 1)
            you.does(from, to) { a, b -> Effects.MoveCountersEachKindMissing(a, b) }
            listOf(to.counters(plusOne), to.counters(charge)) shouldBe listOf(1, 1)
        }
        fact("all of one kind from everything else, as one move") {
            val eater = you.controls(creature(1, 1) { replacementEffect(ModifyCounterPlacement(modifier = 1)) })
            val donors = listOf(you, opponent).map { it.controls(creature(1, 1)).withCounters(plusOne, 2).withCounters(charge, 1) }
            you.does(eater) { Effects.MoveAllCountersOfType(plusOne, source = EffectTarget.GroupRef(Group.AllCreatures), destination = it) }
            decision shouldBe null
            eater.counters() shouldBe 5
            donors.map { it.counters() to it.counters(charge) } shouldBe listOf(0 to 1, 0 to 1)
        }
        fact("those of your choice") {
            val (from, to) = pair()
            you.does(from, to) { a, b -> Effects.MoveChosenCountersToTarget(a, b, counterType = plusOne) }
            chooseNumber(2)
            listOf(from.counters(plusOne), to.counters(plusOne)) shouldBe listOf(1, 2)
        }
        fact("onto your other creatures from the source itself") {
            val giver = you.controls(creature(1, 1) {
                activatedAbility { cost = Costs.Free; effect = Effects.DistributeCountersFromSelf() }
            }).withCounters(plusOne, 2)
            val taker = you.controls(creature(1, 1))
            you.activates(giver)
            resolve()
            distribute(taker to 2)
            listOf(giver.counters(plusOne), taker.counters(plusOne)) shouldBe listOf(0, 2)
        }
        rule("122.5", "from the source itself, never onto one that can't have them") {
            val giver = you.controls(creature(1, 1) {
                activatedAbility { cost = Costs.Free; effect = Effects.DistributeCountersFromSelf() }
            }).withCounters(plusOne, 2)
            you.controls(creature(1, 1) { flags(AbilityFlag.CANT_RECEIVE_COUNTERS) })
            you.activates(giver)
            resolve()
            decision shouldBe null
            giver.counters(plusOne) shouldBe 2
            val taker = you.controls(creature(1, 1))
            you.activates(giver)
            resolve()
            pending<DistributeDecision>().targets shouldBe listOf(taker.id)
        }
        fact("those a creature died with") {
            val heir = you.controls(creature(1, 1))
            val martyr = you.controls(creature(1, 1) {
                triggeredAbility {
                    trigger = Triggers.self.dies()
                    val other = target(TargetFilter.Creature)
                    effect = Effects.MoveAllLastKnownCounters(other)
                }
            }).withCounters(plusOne, 2)
            you.does(martyr) { Effects.Destroy(it) }
            chooseTargets(heir)
            resolve()
            heir.counters(plusOne) shouldBe 2
        }
        fact("all of them, or all of one kind") {
            val (bear, _) = pair()
            you.does(bear) { Effects.RemoveAllCountersOfType(charge, it) }
            listOf(bear.counters(plusOne), bear.counters(charge)) shouldBe listOf(3, 0)
            you.does(bear) { Effects.RemoveAllCounters(it) }
            bear.counters(plusOne) shouldBe 0
        }
        fact("any number of them") {
            val bear = you.controls(creature(1, 1)).withCounters(plusOne, 3)
            you.does(bear) { Effects.RemoveAnyNumberOfCounters(it) }
            chooseNumber(2)
            bear.counters(plusOne) shouldBe 1
        }
        fact("one limit applies across all permanents and the payoff counts only counters removed") {
            val first = you.controls(creature(1, 1)).withCounters(plusOne, 2)
            val second = opponent.controls(creature(1, 1)).withCounters(plusOne, 2)
            you.does(Effects.Composite(listOf(
                Effects.RemoveCountersFromAmong(plusOne, creatures, "removed", maxTotal = 3),
                Effects.GainLife(DynamicAmounts.storedNumber("removed")),
            )))
            pending<DistributeDecision>().totalAmount shouldBe 3
            distribute(first to 1, second to 1)
            first.counters(plusOne) shouldBe 1
            second.counters(plusOne) shouldBe 1
            you.life shouldBe 22
        }
        fact("from among your permanents, counting how many") {
            val bear = you.controls(creature(1, 1)).withCounters(plusOne, 2)
            you.does(Effects.Composite(listOf(
                Effects.RemoveCountersFromAmong(plusOne, creatures, "removed"),
                Effects.GainLife(DynamicAmounts.storedNumber("removed")),
            )))
            distribute(bear to 2)
            you.life shouldBe 22
        }
        fact("one of each kind among creatures") {
            val (bear, _) = pair()
            you.does(bear) { t -> Effects.ForEachCounterKindOn(t as EffectTarget.SingleEntity, Effects.RemoveCountersOfIteratedKind(t)) }
            listOf(bear.counters(plusOne), bear.counters(charge)) shouldBe listOf(2, 0)
        }
        fact("turned into tokens") {
            val hydra = you.controls(creature(1, 1) {
                activatedAbility {
                    cost = Costs.Free
                    effect = Effects.ConvertCountersToTokens(CreateTokenEffect(
                        count = Amount.Fixed(1), power = 1, toughness = 1, colors = setOf(Color.GREEN), creatureTypes = setOf("Snake")))
                }
            }).withCounters(plusOne, 3)
            you.activates(hydra)
            resolve()
            chooseNumber(2)
            you.tokens.size shouldBe 2
            hydra.counters(plusOne) shouldBe 1
        }
        fact("moved without asking when there is one kind and one counter, and not onto what can't have any") {
            val from = you.controls(creature(1, 1)).withCounters(CounterType.PLUS_ONE_PLUS_ONE, 1)
            val onto = you.controls(creature(1, 1))
            val sealed = you.controls(creature(1, 1, ) { flags(AbilityFlag.CANT_RECEIVE_COUNTERS) })
            you.does(from, sealed) { one, other -> Effects.MoveCounters(CounterType.PLUS_ONE_PLUS_ONE, DynamicAmounts.fixed(1), one, other) }
            (from.counters() to sealed.counters()) shouldBe (1 to 0)
            you.does(from, onto) { one, other -> Effects.MoveCounterOfAnyKind(one, other) }
            decision shouldBe null
            (from.counters() to onto.counters()) shouldBe (0 to 1)
        }
    }
})
