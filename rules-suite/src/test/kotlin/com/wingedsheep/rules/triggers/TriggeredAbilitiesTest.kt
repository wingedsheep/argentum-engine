package com.wingedsheep.rules.triggers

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

/** What a triggered ability does once it has triggered: how often, whose it is, what it asks as it goes on the stack. */
class TriggeredAbilitiesTest : RulesTest({
    val creatures = Filter.Creature
    val bear = creature(2, 2)
    val entering = Triggers.a(Filter.Artifact.youControl()).enters()

    /** You control "whenever an artifact you control enters, ...". */
    fun Game.wheneverAnArtifactEnters(ability: TriggeredAbilityBuilder.() -> Unit): Obj =
        you.controls(enchantment { triggeredAbility { trigger = entering; ability() } })

    section("How often") {
        fact("once each turn") {
            wheneverAnArtifactEnters { oncePerTurn = true; effect = gainLife() }
            repeat(2) { you.resolves(artifact()) }
            you.life shouldBe 21
            advanceTo(Step.PRECOMBAT_MAIN, whose = opponent)
            advanceTo(Step.PRECOMBAT_MAIN, whose = you)
            you.resolves(artifact())
            you.life shouldBe 22
        }
        fact("twice each turn") {
            wheneverAnArtifactEnters { triggersPerTurn = 2; effect = gainLife() }
            repeat(3) { you.resolves(artifact()) }
            you.life shouldBe 22
        }
        rule("603.2h", "\"do this only once each turn\" lets a declined one try again") {
            wheneverAnArtifactEnters { effectOncePerTurn = true; effect = Effects.May(gainLife()) }
            you.resolves(artifact())
            no()
            you.resolves(artifact())
            yes()
            you.resolves(artifact())
            (you.life to decision) shouldBe (21 to null)
        }
        rule("603.2h", "each controller can take the action once, even if control changes back") {
            val source = wheneverAnArtifactEnters { effectOncePerTurn = true; effect = Effects.May(gainLife()) }
            you.resolves(artifact())
            yes()
            opponent.does(source) { Effects.GainControl(it) }
            opponent.does(Effects.CreateTreasure(1))
            pending<YesNoDecision>().playerId shouldBe opponent.id
            yes()
            you.does(source) { Effects.GainControl(it) }
            you.resolves(artifact())
            decision shouldBe null
            (you.life to opponent.life) shouldBe (21 to 21)
        }
        rule("400.7", "a pending trigger spends the old permanent's action after a blink") {
            val source = wheneverAnArtifactEnters { effectOncePerTurn = true; effect = Effects.May(gainLife()) }
            you.casts(artifact())
            resolveTop()
            you.does(source) { Effects.Exile(it) then Effects.Move(it, Zone.BATTLEFIELD) }
            source.onBattlefield shouldBe true
            yes()
            you.resolves(artifact())
            yes()
            you.life shouldBe 22
        }
        fact("only once, ever") {
            wheneverAnArtifactEnters { triggersOnce = true; effect = gainLife() }
            you.resolves(artifact())
            advanceTo(Step.PRECOMBAT_MAIN, whose = opponent)
            advanceTo(Step.PRECOMBAT_MAIN, whose = you)
            you.resolves(artifact())
            you.life shouldBe 21
        }
        rule("603.8", "a state trigger chooses its targets before the sacrifice on resolution") {
            val source = you.controls(enchantment {
                stateTriggeredAbility {
                    condition = Conditions.YouControl(Filter.Artifact)
                    targets(TargetFilter.Creature, count = 2, optional = true)
                    effect = Effects.IfYouDo(
                        Effects.SacrificeTarget(EffectTarget.Self),
                        Effects.Pipeline { destroy(gather(CardSource.ChosenTargets)) },
                        successCriterion = SuccessCriterion.PermanentsSacrificed
                    )
                }
            })
            val first = opponent.controls(bear)
            val second = opponent.controls(bear)
            you.casts(artifact())
            resolveTop()
            chooseTargets(first, second)
            source.onBattlefield shouldBe true
            resolve()
            listOf(first, second, source).map { it.zone } shouldBe List(3) { Zone.GRAVEYARD }
        }
        rule("603.8", "a state trigger goes off as soon as the state is true, and again only once it has left the stack") {
            val fish = you.controls(creature(3, 3) {
                stateTriggeredAbility { condition = Conditions.YouControl(Filter.Artifact); effect = gainLife() then Effects.SacrificeTarget(EffectTarget.Self) }
            })
            val treasure = instant { effect = Effects.CreateTreasure(1) }
            you.casts(treasure)
            resolveTop()
            stackSize shouldBe 1
            you.resolves(treasure)
            (you.life to fish.inGraveyard) shouldBe (21 to true)
        }
        rule("603.2d", "an additional time for one creature, as long as something is true") {
            val herald = you.controls(artifact { activatedAbility {
                cost = Costs.Tap
                val creature = target(TargetFilter.CreatureYouControl)
                effect = Effects.GrantStaticAbility(AdditionalSourceTriggers(sourceFilter = Filter.Any.sourceItself(), excludeSelf = false), creature, Duration.WhileSourceTapped("Herald"), gainsAbility = false)
            } })
            val bear = you.controls(creature(1, 1) { triggeredAbility { trigger = Triggers.you.gainsLife(); effect = Effects.GetEnergy(1) } })
            you.activates(herald, bear)
            resolve()
            you.does(gainLife())
            you.counters(CounterType.ENERGY) shouldBe 2
            you.does(herald) { Effects.Untap(it) }
            you.does(gainLife())
            you.counters(CounterType.ENERGY) shouldBe 3
            you.does(herald) { Effects.Tap(it) }
            you.does(gainLife())
            you.counters(CounterType.ENERGY) shouldBe 4
        }
        fact("a state trigger tracks each qualifying permanent separately until its trigger resolves") {
            val first = you.controls(bear).withCounters(CounterType.FUSE, 4)
            val second = opponent.controls(bear).withCounters(CounterType.FUSE, 5)
            val third = you.controls(bear).withCounters(CounterType.FUSE, 3)
            you.controls(enchantment {
                stateTriggeredAbility {
                    condition = Conditions.EntityMatches(
                        EffectTarget.TriggeringEntity, Filter.Creature.withCounter(CounterType.FUSE, atLeast = 4)
                    )
                    effect = Effects.RemoveAllCountersOfType(CounterType.FUSE, EffectTarget.TriggeringEntity) then
                        Effects.GainLife(1, EffectTarget.ControllerOfTriggeringEntity)
                }
            })
            you.resolves(spell(Effects.Nothing))
            first.counters(CounterType.FUSE) shouldBe 0
            second.counters(CounterType.FUSE) shouldBe 0
            third.counters(CounterType.FUSE) shouldBe 3
            you.life shouldBe 21
            opponent.life shouldBe 21
        }
        rule("603.8", "again after each time it resolves, for as long as its state is still true, but one at a time") {
            you.controls(enchantment { stateTriggeredAbility { condition = Conditions.LifeAtMost(22); effect = gainLife() } })
            you.casts(spell(Effects.Nothing))
            stackSize shouldBe 2
            repeat(2) {
                resolveTop()
                stackSize shouldBe 2
            }
            resolve()
            you.life shouldBe 23
        }
        rule("603.8", "a creature controlled by someone other than its owner, for whoever that is; if it has moved on, nothing, but then for them", players = 3) {
            fun bomb() = you.controls(creature(4, 1) {
                stateTriggeredAbility {
                    condition = Conditions.SourceMatches(Filter.Any.youDontOwn())
                    effect = Effects.IfYouDo(
                        Effects.SacrificeTarget(EffectTarget.Self), Effects.DealDamage(7, EffectTarget.Controller),
                        successCriterion = SuccessCriterion.PermanentsSacrificed
                    )
                }
            })
            fun gives(bomb: Obj, to: Seat) {
                you.casts(instant { effect = Effects.GiveControl(target(TargetFilter.Permanent), target(Targets.Player)) }, bomb, to)
                resolveTop()
            }
            val first = bomb()
            gives(first, opponent)
            stackSize shouldBe 1
            resolve()
            (first.zone to seats.map { it.life }) shouldBe (Zone.GRAVEYARD to listOf(20, 13, 20))
            val second = bomb()
            gives(second, opponent)
            gives(second, thirdPlayer)
            resolve()
            (second.zone to seats.map { it.life }) shouldBe (Zone.GRAVEYARD to listOf(20, 13, 13))
            val third = bomb()
            gives(third, opponent)
            gives(third, you)
            resolve()
            (third.controller to seats.map { it.life }) shouldBe (you to listOf(20, 13, 13))
        }
        rule("603.10a", "leaving the battlefield looks back at what left together, being put into a graveyard from anywhere doesn't") {
            fun both(watching: TriggerSpec) {
                you.controls(creature(1, 1) { countsEach(watching) })
                you.controls(creature(1, 1))
                you.does(Effects.DestroyAll(Filter.Creature))
            }
            both(Triggers.another(Filter.Creature).dies())
            you.counters(CounterType.ENERGY) shouldBe 1
            both(Triggers.another(Filter.Creature).changesZone(to = Zone.GRAVEYARD))
            you.counters(CounterType.ENERGY) shouldBe 1
        }
    }

    section("Whether") {
        rule("603.5", "\"you may\" is decided as it resolves, with something else for declining") {
            wheneverAnArtifactEnters { optional = true; effect = gainLife(); elseEffect = gainLife(5) }
            you.resolves(artifact())
            no()
            you.life shouldBe 25
            you.resolves(artifact())
            yes()
            you.life shouldBe 26
        }
        fact("a restriction on when it triggers isn't asked again as it resolves") {
            wheneverAnArtifactEnters { triggerRestriction = Conditions.YouControl(creatures); effect = gainLife() }
            you.resolves(artifact())
            you.life shouldBe 20
            val beast = you.controls(bear)
            you.casts(artifact())
            resolveTop()
            opponent.resolves(destroySpell, beast)
            you.life shouldBe 21
        }
        fact("asked as it triggers rather than as it resolves") {
            you.controls(enchantment { triggeredAbility { trigger = Triggers.a(Filter.Artifact).enters(); effect = Effects.May(gainLife(), inlineOnTrigger = true) } })
            you.casts(artifact())
            advanceToDecision()
            yes()
            resolve()
            you.life shouldBe 21
        }
        fact("a chance to respond to your own trigger is flagged for whoever would skip it") {
            val resonator = you.controls(artifact {
                activatedAbility {
                    cost = Costs.Free
                    val ability = target(TargetFilter.TriggeredAbilityOnStack.youControl())
                    effect = Effects.CopyTargetTriggeredAbility(ability)
                    holdPriority = true
                }
            })
            you.controls(enchantment { triggeredAbility { trigger = Triggers.a(Filter.Artifact).enters(); effect = gainLife() } })
            you.casts(artifact())
            resolveTop()
            driver.legalActions(you.id).single { (it.action as? ActivateAbility)?.sourceId == resonator.id }.holdPriority shouldBe true
        }
    }

    section("Characteristics of the triggering permanent") {
        rule("608.2h", "a triggering land keeps its last subtype for a check after it leaves") {
            you.controls(enchantment { triggeredAbility {
                trigger = Triggers.a(Filter.Land).enters()
                effect = Effects.If(
                    Conditions.EntityMatches(EffectTarget.TriggeringEntity, Filter.Land.withSubtype("Desert")),
                    gainLife()
                )
            } })
            val land = you.holds(land())
            you.plays(land)
            you.does(land) { Effects.AddSubtype("Desert", it) then Effects.Destroy(it) }
            land.inGraveyard shouldBe true
            you.life shouldBe 21
        }
        rule("608.2h", "a triggering permanent keeps its granted keyword even if it returns without it") {
            wheneverAnArtifactEnters {
                effect = Effects.If(
                    Conditions.EntityMatches(EffectTarget.TriggeringEntity, Filter.Any.withKeyword(Keyword.FLYING)),
                    gainLife()
                )
            }
            val vehicle = you.casts(artifact())
            resolveTop()
            you.does(vehicle) {
                Effects.AddCounters(CounterType.FLYING, 1, it) then
                    Effects.Exile(it) then Effects.Move(it, Zone.BATTLEFIELD)
            }
            vehicle.onBattlefield shouldBe true
            vehicle.counters(CounterType.FLYING) shouldBe 0
            you.life shouldBe 21
        }
    }

    section("Where the triggering permanent is now") {
        fact("a card that died is found in the graveyard") {
            you.controls(enchantment { triggeredAbility {
                trigger = Triggers.a(creatures).dies()
                effect = Effects.If(
                    Conditions.EntityMatches(EffectTarget.TriggeringEntity, Filter.Any.currentlyIn(Zone.GRAVEYARD)),
                    gainLife()
                )
            } })
            you.does(you.controls(bear)) { Effects.Destroy(it) }
            you.life shouldBe 21
        }
        fact("a permanent destroyed in response is no longer on the battlefield") {
            wheneverAnArtifactEnters {
                effect = Effects.If(
                    Conditions.EntityMatches(EffectTarget.TriggeringEntity, Filter.Any.untapped().onBattlefield()),
                    then = gainLife(), otherwise = gainLife(5)
                )
            }
            val relic = you.casts(artifact())
            resolveTop()
            you.does(relic) { Effects.Destroy(it) }
            relic.inGraveyard shouldBe true
            you.life shouldBe 25
        }
    }

    section("Whose") {
        fact("the ability belongs to the controller of what set it off") {
            you.controls(enchantment {
                triggeredAbility { trigger = Triggers.a(Filter.Artifact).enters(); controlledByTriggeringEntityController = true; effect = gainLife() }
            })
            opponent.casts(instant { effect = Effects.CreateTreasure(1) })
            resolve()
            (you.life to opponent.life) shouldBe (20 to 21)
        }
        for (declared in listOf("together", "one by one")) for (last in listOf("Aura", "creature")) rule("603.10a", "a creature's is yours though the Aura that gave you control of it is destroyed with it, declared $declared, the $last last") {
            val stolen = opponent.controls(creature(2, 2) { triggeredAbility { trigger = Triggers.self.dies(); effect = gainLife() } })
            val charm = you.resolves(aura { staticAbility { ability = ControlEnchantedPermanent } }, stolen)
            stolen.controller shouldBe you
            val pair = listOf(charm, stolen).let { if (last == "Aura") it.reversed() else it }
            you.resolves(instant {
                effect = if (declared == "together") {
                    targets(TargetFilter.Permanent, count = 2)
                    Effects.Pipeline { destroy(gather(CardSource.ChosenTargets)) }
                } else Effects.Destroy(target(TargetFilter.Permanent)) then Effects.Destroy(target(TargetFilter.Permanent))
            }, *pair.toTypedArray())
            pair.all { it.inGraveyard } shouldBe true
            (you.life to opponent.life) shouldBe (21 to 20)
        }
        rule("603.10a", "a creature's is yours if you controlled it last, though its owner orders it into a library") {
            val stolen = opponent.controls(creature(2, 2) { triggeredAbility { trigger = Triggers.self.leaves(); effect = gainLife() } })
            val other = opponent.controls(creature(1, 1))
            you.resolves(aura { staticAbility { ability = ControlEnchantedPermanent } }, stolen)
            stolen.controller shouldBe you
            you.does(Effects.ForEachPlayer(Player.Each, Effects.Pipeline {
                toLibraryBottom(gather(CardSource.BattlefieldMatching(Filter.Creature.ownedByYou())), order = CardOrder.OwnerChooses)
            }))
            decision?.playerId shouldBe opponent.id
            choose(stolen, other)
            resolve()
            opponent.library.takeLast(2) shouldBe listOf(stolen, other)
            (you.life to opponent.life) shouldBe (21 to 20)
        }
        rule("603.3b", "a player puts their own simultaneous triggers on the stack in the order they like") {
            driver.replaceState(state.withManualTriggerOrdering(you.id, true))
            wheneverAnArtifactEnters { effect = Effects.SetLifeTotal(10) }
            wheneverAnArtifactEnters { effect = gainLife(5) }
            fun lifeAfter(vararg order: Int): Int {
                you.casts(artifact())
                resolveTop()
                answer(TriggerOrderResponse(pending<OrderTriggersDecision>().id, order.toList()))
                resolve()
                return you.life
            }
            setOf(lifeAfter(0, 1), lifeAfter(1, 0)) shouldBe setOf(10, 15)
        }
    }

    section("Targets") {
        rule("702.124j", "partner with lets the target search their own library for the named card") {
            val friend = creature(1, 1, name = "Friend")
            val theirs = opponent.hasOnTopOfLibrary(friend)
            val mine = you.hasOnTopOfLibrary(friend)
            you.resolves(creature(1, 1) { partnerWith("Friend") })
            chooseTargets(opponent)
            resolve()
            pending<YesNoDecision>().playerId shouldBe opponent.id
            yes()
            pending<SelectCardsDecision>().playerId shouldBe opponent.id
            choose(theirs)
            resolve()
            theirs.zone shouldBe Zone.HAND
            mine.zone shouldBe Zone.LIBRARY
        }
        rule("603.3d", "are chosen as it goes on the stack") {
            val target = opponent.controls(bear)
            wheneverAnArtifactEnters { val it = target(TargetFilter.Creature); effect = Effects.Destroy(it) }
            you.casts(artifact())
            resolveTop()
            if (decision != null) chooseTargets(target)
            stackSize shouldBe 1
            opponent.does(target) { Effects.GrantKeyword(Keyword.INDESTRUCTIBLE, it) }
            target.onBattlefield shouldBe true
        }
        rule("603.3d", "with none legal it is removed from the stack") {
            wheneverAnArtifactEnters { val it = target(TargetFilter.Creature); effect = Effects.Destroy(it) then gainLife() }
            you.resolves(artifact())
            (you.life to stackSize) shouldBe (20 to 0)
        }
        rule("601.2c", "\"up to one\" may be none") {
            wheneverAnArtifactEnters { val it = target(TargetFilter.Creature, optional = true); effect = Effects.Destroy(it) then gainLife() }
            opponent.controls(bear)
            you.resolves(artifact())
            chooseTargets()
            resolve()
            (you.life to opponent.creatures.size) shouldBe (21 to 1)
        }
        rule("601.2d", "damage is divided as it goes on the stack") {
            val (first, second) = List(2) { opponent.controls(creature(1, 4)) }
            wheneverAnArtifactEnters {
                targets(TargetFilter.Creature, minCount = 1, unlimited = true)
                effect = Effects.DividedDamage(total = 3, minTargets = 1, maxTargets = 3)
            }
            you.casts(artifact())
            resolveTop()
            chooseTargets(first, second)
            distribute(first to 1, second to 2)
            stackSize shouldBe 1
            resolve()
            (first.damage to second.damage) shouldBe (1 to 2)
        }
        /** An artifact of yours has entered, and damage equal to the lands you control is about to be divided among creatures. */
        fun Game.dividing(lands: Int) {
            repeat(lands) { you.controls(land()) }
            wheneverAnArtifactEnters {
                val total = DynamicAmounts.landsYouControl()
                targets(TargetFilter.Creature, minCount = 0, unlimited = true, dynamicMaxCount = total)
                effect = Effects.DividedDamage(minTargets = 0, dynamicTotal = total)
            }
            you.casts(artifact())
            resolveTop()
        }
        rule("601.2d", "damage is divided among no more targets than there is damage, whatever there is later") {
            val (a, b, c) = List(3) { opponent.controls(creature(1, 9)) }
            dividing(lands = 2)
            illegal { chooseTargets(a, b, c) }
            chooseTargets(a, b)
            illegal { distribute(a to 2, b to 0) }
            distribute(a to 1, b to 1)
            repeat(4) { you.controls(land()) }
            resolve()
            listOf(a, b, c).map { it.damage } shouldBe listOf(1, 1, 0)
        }
        rule("601.2c", "no target for a division of nothing, though there is something to divide later") {
            val wall = opponent.controls(creature(1, 9))
            dividing(lands = 0)
            if (decision != null) {
                illegal { chooseTargets(wall) }
                chooseTargets()
            }
            repeat(3) { you.controls(land()) }
            resolve()
            wall.damage shouldBe 0
        }
        rule("608.2b", "a share isn't dealt to the others when its target is gone") {
            val (a, b) = List(2) { opponent.controls(creature(1, 9)) }
            dividing(lands = 3)
            chooseTargets(a, b)
            distribute(a to 1, b to 2)
            you.casts(destroySpell, b)
            resolve()
            (a.damage to b.inGraveyard) shouldBe (1 to true)
        }
        rule("113.7a", "damage is divided by the power its source had when it died") {
            val (a, b) = List(2) { opponent.controls(creature(1, 9)) }
            val giant = you.controls(creature(3, 1) { triggeredAbility {
                trigger = Triggers.self.dies()
                targets(TargetFilter.Creature, count = 2, minCount = 0)
                effect = Effects.DividedDamage(dynamicTotal = DynamicAmounts.sourcePower())
            } })
            you.casts(destroySpell, giant)
            resolveTop()
            chooseTargets(a, b)
            pending<DistributeDecision>().totalAmount shouldBe 3
            distribute(a to 1, b to 2)
            resolve()
            (a.damage to b.damage) shouldBe (1 to 2)
        }
        rule("601.2d", "damage divided among some of its targets is only asked for those") {
            wheneverAnArtifactEnters {
                val tapped = target(TargetFilter.Creature)
                val damaged = targets(AnyTarget(count = 2, minCount = 0))
                effect = Effects.Tap(tapped) then Effects.DividedDamage(total = 3, among = damaged)
            }
            for (hit in 0..2) {
                val (tapped, a, b) = List(3) { opponent.controls(creature(1, 9)) }
                you.casts(artifact())
                resolveTop()
                chooseTargetsEach(listOf(tapped), listOf(a, b).take(hit))
                if (hit == 2) distribute(a to 1, b to 2)
                decision shouldBe null
                resolve()
                tapped.isTapped shouldBe true
                listOf(tapped, a, b).map { it.damage } shouldBe listOf(listOf(0, 0, 0), listOf(0, 3, 0), listOf(0, 1, 2))[hit]
            }
        }
        rule("601.2c", "an opponent chooses theirs") {
            val yours = you.controls(creature(1, 4))
            wheneverAnArtifactEnters { val it = target(Targets.AnyChosenByOpponent); effect = Effects.DealDamage(1, it) }
            you.casts(artifact())
            resolveTop()
            decision!!.playerId shouldBe opponent.id
            chooseTargets(yours)
            resolve()
            yours.damage shouldBe 1
        }
        fact("one for each player") {
            val (first, second) = you.controls(bear) to opponent.controls(bear)
            wheneverAnArtifactEnters {
                val (yours, theirs) = target(TargetFilter.Creature.youControl()) to target(TargetFilter.Creature.opponentControls())
                effect = Effects.Destroy(yours) then Effects.Destroy(theirs)
            }
            you.resolves(artifact())
            chooseTargetsEach(listOf(first), listOf(second))
            resolve()
            battlefield.count { it.isCreature } shouldBe 0
        }
        fact("\"another target\" isn't the creature itself") {
            you.controls(creature(2, 2) {
                triggeredAbility { trigger = Triggers.self.enters(); val it = target(TargetFilter.OtherCreatureYouControl); effect = Effects.Destroy(it) }
            }).let { priest -> you.does(priest) { Effects.ReturnToHand(it) }; you.casts(priest); resolve(); decision shouldBe null; priest.onBattlefield shouldBe true }
        }
        fact("one picked at random is never asked for") {
            repeat(2) { opponent.controls(creature(2, 2)) }
            you.resolves(creature(3, 3) {
                triggeredAbility { trigger = Triggers.self.enters(); val it = target(TargetFilter.CreatureOpponentControls, chooser = TargetChooser.Random); effect = Effects.Destroy(it) }
            })
            decision shouldBe null
            opponent.creatures.size shouldBe 1
        }
        rule("608.2b", "gone by the time it resolves, so nothing happens at all") {
            val bear = opponent.controls(creature(2, 2))
            you.casts(creature(1, 1) { triggeredAbility { trigger = Triggers.self.enters(); val it = target(TargetFilter.CreatureOpponentControls); effect = Effects.Tap(it) then gainLife() } })
            resolveTop()
            if (decision is ChooseTargetsDecision) chooseTargets(bear)
            opponent.does(bear) { Effects.Destroy(it) }
            resolve()
            you.life shouldBe 20
        }
    }

    section("Modes") {
        fun TriggeredAbilityBuilder.either(count: Int = 1, fewest: Int = count) {
            effect = ModalEffect(
                modes = listOf(
                    mode("Gain") { effect = gainLife() },
                    mode("Destroy") { effect = Effects.Destroy(target(TargetFilter.Creature)) },
                    mode("Energy") { effect = Effects.GetEnergy(1) },
                ),
                chooseCount = count, minChooseCount = fewest,
            )
        }
        rule("700.2b", "are chosen as it goes on the stack, then their targets") {
            val target = opponent.controls(bear)
            wheneverAnArtifactEnters { either() }
            you.casts(artifact())
            resolveTop()
            chooseOption("Destroy")
            if (decision != null) chooseTargets(target)
            (stackSize to target.onBattlefield) shouldBe (1 to true)
            resolve()
            target.inGraveyard shouldBe true
        }
        rule("700.2b", "one without a legal target can't be chosen") {
            wheneverAnArtifactEnters { either() }
            you.resolves(artifact())
            pending<ChooseOptionDecision>().options.any { "Destroy" in it } shouldBe false
            chooseOption("Gain")
            resolve()
            you.life shouldBe 21
        }
        rule("700.2d", "two different ones, done in printed order") {
            val target = opponent.controls(bear)
            wheneverAnArtifactEnters { either(2) }
            you.casts(artifact())
            resolveTop()
            chooseOption("Energy")
            chooseOption("Destroy")
            if (decision != null) chooseTargets(target)
            resolve()
            Triple(you.life, target.inGraveyard, you.counters(CounterType.ENERGY)) shouldBe Triple(20, true, 1)
        }
        rule("700.2", "\"one or more\" may stop after the first") {
            wheneverAnArtifactEnters { either(3, 1) }
            you.casts(artifact())
            resolveTop()
            chooseOption("Gain")
            chooseOption(pending<ChooseOptionDecision>().options.lastIndex)
            resolve()
            (you.life to you.counters(CounterType.ENERGY)) shouldBe (21 to 0)
        }
        fact("one or more, each for a different player, or none", players = 3) {
            fun lich(none: Boolean) = creature(1, 1) {
                triggeredAbility {
                    trigger = Triggers.self.dies()
                    effect = ModalEffect(
                        listOf(
                            mode("1") { val it = target(Targets.Opponent); effect = Effects.LoseLife(1, it) },
                            mode("10") { val it = target(Targets.Opponent); effect = Effects.LoseLife(10, it) },
                        ),
                        chooseCount = 2, minChooseCount = 1, mayChooseNone = none, eachModeTargetsDifferent = true,
                    )
                }
            }
            you.resolves(destroySpell, you.controls(lich(none = false)))
            chooseOption("1")
            chooseOption("10")
            chooseTargets(opponent)
            resolve()
            listOf(opponent.life, thirdPlayer.life) shouldBe listOf(19, 10)
            you.resolves(destroySpell, you.controls(lich(none = true)))
            chooseOption("Don't choose a mode")
            stackSize shouldBe 0
        }
        fact("at random, or not one chosen before") {
            fun modes(vararg gains: Int) = gains.map { Mode.noTarget(gainLife(it), "Gain $it") }.toTypedArray()
            you.resolves(artifact { triggeredAbility { trigger = Triggers.self.enters(); effect = ModalEffect.chooseOneAtRandom(*modes(1, 1)) } })
            you.life shouldBe 21
            val bowls = you.controls(artifact { activatedAbility { cost = Costs.Free; effect = ModalEffect.chooseOneNotYetChosen(*modes(1, 10)) } })
            for (total in listOf(22, 32)) {
                you.activates(bowls)
                if (decision is ChooseModeDecision) chooseMode(0) else if (decision is ChooseOptionDecision) chooseOption(0)
                resolve()
                if (decision is ChooseOptionDecision) chooseOption(0)
                you.life shouldBe total
            }
            illegal { you.activates(bowls) }
            you.controls(enchantment { triggeredAbility { trigger = Triggers.you.discards(); effect = ModalEffect.chooseOneNotYetChosenThisTurn(*modes(1, 10)) } })
            you.does(Effects.DrawCards(3))
            for (total in listOf(33, 43, 43)) {
                you.does(Effects.Pipeline { discard(chooseExactly(1, from = gather(Zone.HAND), chooser = Chooser.Controller)) })
                if (decision is SelectCardsDecision) choose(you.hand.first())
                if (decision is ChooseModeDecision) chooseMode(0) else if (decision is ChooseOptionDecision) chooseOption(0)
                resolve()
                if (decision is ChooseOptionDecision) chooseOption(0)
                you.life shouldBe total
            }
        }
    }
})
