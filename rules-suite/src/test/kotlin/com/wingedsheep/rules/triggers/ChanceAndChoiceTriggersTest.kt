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
import com.wingedsheep.sdk.scripting.predicates.*
import com.wingedsheep.sdk.scripting.references.*
import com.wingedsheep.sdk.scripting.targets.*
import com.wingedsheep.sdk.scripting.values.*
import com.wingedsheep.sdk.dsl.Targets
import io.kotest.matchers.*
import io.kotest.matchers.collections.*
import com.wingedsheep.sdk.scripting.GameObjectFilter as Filter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter as Group
import com.wingedsheep.sdk.scripting.values.DynamicAmount as Amount

/** Triggers that watch coins, random choices, votes, teamwork and damage happening an additional time. */
class ChanceAndChoiceTriggersTest : RulesTest({
    section("Attractions") {
        fun attraction(lights: Set<Int> = (1..6).toSet()) = permanent("Artifact — Attraction") {
            metadata {
                collectorNumber = "1a"
                attractionFaces = mapOf(
                    "1a" to AttractionFace(lights, "first"),
                    "1b" to AttractionFace(setOf(7), "second")
                )
            }
            triggeredAbility {
                trigger = Triggers.you.visitsThisAttraction()
                effect = Effects.GainLife(DynamicAmounts.attractionsVisitedThisTurn())
            }
        }
        rule("701.51", "open from the supplementary deck, not the library, and do nothing when empty") {
            val card = attraction()
            register(card)
            val library = you.library.size
            driver.replaceState(state.copy(attractionDecks = mapOf(you.id to listOf(CardEntry(card.name)))))
            you.controls(enchantment { countsEach(Triggers.you.opensAttraction()) })
            you.does(Effects.OpenAttraction() then Effects.OpenAttraction())
            resolve()
            you.counters(CounterType.ENERGY) shouldBe 1
            you.library.size shouldBe library
            val opened = you.battlefield.single { it.name == card.name }
            you.does(opened) { Effects.Destroy(it) }
            you.zone(Zone.COMMAND).map { it.id } shouldContain opened.id
            you.graveyard.map { it.id } shouldNotContain opened.id
            state.attractionDecks[you.id] shouldBe emptyList()
        }
        rule("718.6", "only the physical Attraction goes to the junkyard after a copy effect") {
            val normal = you.controls(artifact {})
            val ride = you.controls(attraction())
            you.does(ride) {
                Effects.EachPermanentBecomesCopyOfTarget(it, affected = EffectTarget.SpecificEntity(normal.id))
            }
            you.does(normal) { Effects.Destroy(it) }
            normal.inGraveyard shouldBe true

            val other = you.controls(artifact {})
            you.does(other) {
                Effects.EachPermanentBecomesCopyOfTarget(it, affected = EffectTarget.SpecificEntity(ride.id))
            }
            you.does(ride) { Effects.Destroy(it) }
            you.zone(Zone.COMMAND).map { it.id } shouldContain ride.id
        }
        rule("701.52", "an ordinary roll never visits, a visit roll uses each printing's lights and counts all matches") {
            val card = attraction()
            register(card)
            val deck = listOf(CardEntry(card.name), CardEntry(card.name, PrintingRef("UNF", "1b")))
            driver.replaceState(state.copy(attractionDecks = mapOf(you.id to deck)))
            you.does(Effects.OpenAttraction() then Effects.OpenAttraction() then Effects.RollDice())
            resolve()
            you.life shouldBe 20
            you.does(Effects.RollToVisit())
            resolve()
            you.life shouldBe 21
            you.does(Effects.RollToVisit())
            resolve()
            you.life shouldBe 22
            advanceToNextTurn()
            state.attractionsVisitedThisTurn shouldBe emptyMap()
        }
        fact("an Attraction visited again counts once, but one that left and returned is a new one") {
            val ride = you.controls(attraction())
            fun visit() {
                you.does(Effects.RollToVisit())
                resolve()
            }
            visit()
            you.life shouldBe 21
            visit()
            you.life shouldBe 22
            you.does(ride) { Effects.Exile(it) }
            you.does(ride) { Effects.Move(it, Zone.BATTLEFIELD, fromZone = Zone.EXILE) }
            visit()
            you.life shouldBe 24
        }
        fact("a delayed ability watches only the selected Attraction and repeats across visits") {
            val first = you.controls(attraction())
            you.controls(attraction())
            you.does(first) {
                Effects.CreateDelayedTrigger(
                    trigger = Triggers.you.visitsThisAttraction(),
                    watchedTarget = it, expiry = DelayedTriggerExpiry.Never, effect = Effects.GainLife(10)
                )
            }
            you.does(Effects.RollToVisit())
            resolve()
            you.life shouldBe 34
            you.does(Effects.RollToVisit())
            resolve()
            you.life shouldBe 48
            you.does(first) { Effects.Destroy(it) }
            you.does(Effects.RollToVisit())
            resolve()
            you.life shouldBe 50
        }
        rule("603.7c", "a repeatable visit trigger loses track of a card that leaves and reenters exile") {
            val ride = you.controls(attraction())
            val spell = you.holds(creature(1, 1))
            you.does(ride) { watched ->
                Effects.Pipeline {
                    val exiled = moveTracked(gather(Zone.HAND), CardDestination.ToZone(Zone.EXILE))
                    run(Effects.CreateDelayedTrigger(
                        trigger = Triggers.you.visitsThisAttraction(),
                        watchedTarget = watched, expiry = DelayedTriggerExpiry.Never, carry = listOf(exiled),
                        effect = Effects.If(Conditions.CollectionContainsMatch(exiled), Effects.GainLife(10))
                    ))
                }
            }
            spell.zone shouldBe Zone.EXILE
            you.does(Effects.RollToVisit())
            resolve()
            you.life shouldBe 31
            you.does(spell) { Effects.Move(it, Zone.GRAVEYARD) }
            you.does(spell) { Effects.Exile(it) }
            spell.zone shouldBe Zone.EXILE
            you.does(Effects.RollToVisit())
            resolve()
            you.life shouldBe 32
        }
        fact("one mandatory target plus up to one more for each visit, all different") {
            val spell = instant {
                targets(TargetFilter.Creature, minCount = 1, unlimited = true, dynamicMaxCount = DynamicAmounts.attractionsVisitedThisTurn() + 1)
                effect = Effects.Pipeline { destroy(gather(CardSource.ChosenTargets)) }
            }
            val a = opponent.controls(creature(1, 1))
            val b = opponent.controls(creature(1, 1))
            illegal { you.casts(spell) }
            illegal { you.casts(spell, a, b) }
            you.controls(attraction())
            you.does(Effects.RollToVisit())
            resolve()
            illegal { you.casts(spell, a, a) }
            you.resolves(spell, a, b)
            a.inGraveyard shouldBe true
            b.inGraveyard shouldBe true
        }
        fact("only rolling to visit and actually claiming a prize fire their respective triggers") {
            you.controls(enchantment { countsEach(Triggers.you.rollsToVisit()) })
            you.controls(enchantment { countsEach(Triggers.you.claimsPrize()) })
            you.does(Effects.RollDice())
            resolve()
            you.counters(CounterType.ENERGY) shouldBe 0
            you.does(Effects.RollToVisit())
            resolve()
            you.counters(CounterType.ENERGY) shouldBe 1
            you.does(Effects.ClaimPrize())
            resolve()
            you.counters(CounterType.ENERGY) shouldBe 2
        }
        fact("a roll can end an effect immediately, without waiting for a trigger") {
            val bear = you.controls(creature(2, 2))
            you.does(bear) { Effects.GrantKeyword(Keyword.FLYING, it, Duration.EndOfTurnOrDieResult(1)) }
            bear.has(Keyword.FLYING) shouldBe true
            opponent.does(Effects.RollDice(sides = 1))
            bear.has(Keyword.FLYING) shouldBe false
        }
        fact("only a qualifying visit roll returns phased objects, retaining their history with that permanent") {
            val ride = you.controls(artifact {
                activatedAbility {
                    cost = Costs.Mana("{0}")
                    effect = Effects.PhaseOut(target(TargetFilter.Creature.notPhasedOutBySource()), untilVisitRollAtMost = 6)
                }
            })
            val bear = opponent.controls(creature(2, 2))
            val bound = opponent.controls(creature(1, 1) { flags(AbilityFlag.CANT_PHASE_OUT) })
            you.activates(ride, bound)
            resolve()
            state.phasingHistory shouldBe emptyList()
            you.activates(ride, bear)
            resolve()
            opponent.battlefield.map { it.id } shouldNotContain bear.id
            you.does(Effects.RollDice())
            opponent.does(Effects.RollToVisit())
            opponent.battlefield.map { it.id } shouldNotContain bear.id
            you.does(Effects.RollToVisit())
            opponent.battlefield.map { it.id } shouldContain bear.id
            state.phasingHistory.any { it.first.entityId == ride.id && it.second.entityId == bear.id } shouldBe true
            illegal { you.activates(ride, bear) }
        }
        rule("702.26c", "a visit roll that ends phasing doesn't get past an effect that stops permanents phasing in") {
            val ride = you.controls(artifact {
                activatedAbility {
                    cost = Costs.Free
                    effect = Effects.PhaseOut(target(TargetFilter.Creature), untilVisitRollAtMost = 6)
                }
            })
            val bear = opponent.controls(creature(2, 2))
            val stopper = you.controls(static(CantPhaseIn))
            you.activates(ride, bear)
            resolve()
            you.does(Effects.RollToVisit())
            opponent.battlefield.map { it.id } shouldNotContain bear.id
            you.does(stopper) { Effects.Destroy(it) }
            opponent.battlefield.map { it.id } shouldNotContain bear.id
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            opponent.battlefield.map { it.id } shouldContain bear.id
        }
        rule("505.5", "the controller rolls before precombat main priority even if three Attractions share their lights") {
            repeat(3) { you.controls(attraction()) }
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            you.life shouldBe 20
            advanceTo(Step.PRECOMBAT_MAIN, you)
            resolve()
            state.attractionsVisitedThisTurn.getValue(you.id).size shouldBe 3
            you.life shouldBe 29
            driver.events.filterIsInstance<DieRolledEvent>().count { it.visitedAttractions != null } shouldBe 1
        }
    }

    section("Stored rolls and die modifiers") {
        rule("706.2", "odd and even rolls use modified results, including zero and values beyond the die") {
            fun count(value: Int) {
                you.does(Effects.RollDice(
                    sides = 1, modifier = Amount.Fixed(value - 1),
                    parityCounts = mapOf("even" to Parity.EVEN, "odd" to Parity.ODD)
                ) then Effects.GainLife(DynamicAmounts.storedNumber("even")) then
                    Effects.LoseLife(DynamicAmounts.storedNumber("odd"), EffectTarget.Controller))
            }
            count(0)
            you.life shouldBe 21
            count(7)
            you.life shouldBe 20
            count(-3)
            you.life shouldBe 19
        }
        fact("a reflexive trigger binds its target maximum to the adjusted result after a pause") {
            you.controls(static(ModifyDieRoll(DieAdjustment.SHIFT, Costs.PayLife(1), onceEachTurn = true)))
            val bodies = List(3) { opponent.controls(creature(1, 1)) }
            you.resolves(instant {
                effect = Effects.ReflexiveTrigger(
                    action = Effects.RollDice(sides = 1, storeTotalAs = "roll"), optional = false
                ) {
                    val chosen = targets(
                        TargetFilter.Creature, optional = true, dynamicMaxCount = DynamicAmounts.storedNumber("roll")
                    )
                    effect = Effects.ForEachTargetOf(chosen, Effects.DealDamage(1, EffectTarget.IterationEntity))
                }
            })
            chooseOption("#1 (1) +1")
            resolve()
            val targeting = pending<ChooseTargetsDecision>().targetRequirements.single()
            targeting.minTargets shouldBe 0
            targeting.maxTargets shouldBe 2
            chooseTargets(bodies[0], bodies[1])
            resolve()
            bodies.map { it.inGraveyard } shouldBe listOf(true, true, false)
        }
        fact("a loyalty effect chooses without targeting, deals damage, then removes counters") {
            val walker = you.controls(planeswalker(1) {
                loyaltyAbility(0) {
                    effect = Effects.Pipeline {
                        val recipient = selectTarget(Targets.CreatureOrPlayer, nonTargeting = true)
                        run(Effects.DealDamage(DynamicAmounts.countersOnSelf(CounterType.LOYALTY), recipient.asTarget))
                        run(Effects.RemoveCounters(CounterType.LOYALTY, 2, EffectTarget.Self))
                    }
                }
            })
            val creature = opponent.controls(creature(1, 1) { keywords(Keyword.HEXPROOF) })
            you.activates(walker)
            decision shouldBe null
            resolve()
            pending<ChooseTargetsDecision>().legalTargets.getValue(0).toSet() shouldBe setOf(you.id, opponent.id, creature.id)
            chooseTargets(creature)
            resolve()
            creature.inGraveyard shouldBe true
            walker.inGraveyard shouldBe true
        }
        fact("a modifier can pause a roll for X during payment, before the ability resolves") {
            you.controls(static(ModifyDieRoll(DieAdjustment.SHIFT, Costs.PayLife(1), onceEachTurn = true)))
            val source = you.controls(artifact {
                activatedAbility {
                    cost = Costs.Tap
                    rollForX = 8
                    effect = Effects.GainLife(DynamicAmounts.xValue())
                }
            })
            you.activates(source)
            chooseOption("+1")
            you.life shouldBe 19
            val roll = driver.events.filterIsInstance<DieRolledEvent>().single()
            roll.result shouldBe roll.natural + 1
            resolve()
            you.life shouldBe 19 + roll.result
        }
        fact("the final adjusted total determines as-enters counters") {
            you.controls(static(ModifyDieRoll(DieAdjustment.SHIFT, Costs.PayLife(1), onceEachTurn = true)))
            val body = you.casts(creature(0, 0, cost = "{X}") {
                replacementEffect(EntersWithDynamicCounters(count = DynamicAmounts.xValue(), rollSides = 1))
            }, x = 2)
            resolve()
            chooseOption("#1 (1) +1")
            resolve()
            body.counters() shouldBe 3
            body.stats shouldBe (3 to 3)
        }
        fact("a declined reveal can be offered again and a qualifying reveal creates a separate trigger") {
            val land = you.hasOnTopOfLibrary(land())
            you.controls(enchantment {
                triggeredAbility {
                    trigger = Triggers.you.rollsDie()
                    effectOncePerTurn = true
                    effect = Effects.May(Effects.Pipeline {
                        val top = gather(CardSource.TopOfLibrary(1))
                        val show = Effects.Pipeline { reveal(top, fromZone = Zone.LIBRARY) }
                        run(Effects.If(
                            Conditions.All(
                                Conditions.CompareAmounts(top.count, ComparisonOperator.GTE, 1),
                                Conditions.CompareAmounts(DynamicAmounts.manaValueOf(top), ComparisonOperator.LT, DynamicAmounts.triggerDieResult())
                            ),
                            Effects.ReflexiveTrigger(action = show, optional = false) {
                                effect = Effects.If(
                                    Conditions.CollectionContainsMatch(top, Filter.Any.currentlyIn(Zone.LIBRARY)),
                                    Effects.May(Effects.Pipeline {
                                        exile(top)
                                        run(Effects.GrantMayPlayFromExile(from = top))
                                    }, prompt = "Exile the revealed card to play it this turn?")
                                )
                            },
                            otherwise = show
                        ))
                    }, prompt = "Reveal the top card of your library?")
                }
            })
            you.does(Effects.RollDice(sides = 1))
            resolve()
            no()
            you.does(Effects.RollDice(sides = 1))
            resolve()
            yes()
            stackSize shouldBe 1
            resolve()
            yes()
            resolve()
            you.zone(Zone.EXILE).map { it.id } shouldContain land.id
            you.plays(land)
            you.does(Effects.RollDice(sides = 1))
            resolve()
            decision shouldBe null
        }
        rule("706.6", "the player who granted an extra die chooses a result to ignore just once") {
            you.does(opponent) { roller ->
                Effects.GrantStaticAbility(RollAdditionalDice(nextRollChosenByGrantor = true), roller, gainsAbility = false)
            }
            opponent.does(Effects.RollDice(sides = 8, storeTotalAs = "total") then
                Effects.GainLife(DynamicAmounts.storedNumber("total")))
            decision?.playerId shouldBe you.id
            chooseOption(1)
            resolve()
            val dice = driver.events.filterIsInstance<DieRolledEvent>()
            dice.map { it.ignored } shouldBe listOf(false, true)
            opponent.life shouldBe 20 + dice.first().result
            opponent.does(Effects.RollDice())
            decision shouldBe null
        }
        rule("706.6", "the roller chooses between tied lowest rolls before storing the remaining results in order") {
            driver.replaceState(state.copy(rng = GameRng.seeded(88))) // 1, 5, 1
            you.does(Effects.RollDice(
                count = Amount.Fixed(3), ignoreLowest = 1, storeResultsAs = listOf("first", "second")
            ) then Effects.GainLife(DynamicAmounts.storedNumber("first")))
            (decision as ChooseOptionDecision).options shouldBe listOf("Ignore #1 (1)", "Ignore #3 (1)")
            chooseOption("#3")
            resolve()
            you.life shouldBe 21
            state.dieResultsThisTurn[you.id] shouldBe listOf(1, 5)
        }
        rule("706.6", "but isn't asked when it makes no difference which tied roll is ignored") {
            you.does(Effects.RollDice(count = Amount.Fixed(3), sides = 1, ignoreLowest = 2))
            decision shouldBe null
            driver.events.filterIsInstance<DieRolledEvent>().count { it.ignored } shouldBe 2
            state.dieResultsThisTurn[you.id] shouldBe listOf(1)
        }
        rule("616.1", "the roller can let the grantor choose before ignoring the lowest extra die") {
            you.controls(static(RollAdditionalDice()))
            opponent.does(you) { roller ->
                Effects.GrantStaticAbility(RollAdditionalDice(nextRollChosenByGrantor = true), roller, gainsAbility = false)
            }
            you.does(Effects.RollDice(sides = 1))
            decision?.playerId shouldBe you.id
            chooseOption("chooses a roll to ignore")
            decision?.playerId shouldBe opponent.id
            (decision as ChooseOptionDecision).options.size shouldBe 3
            chooseOption("#2")
            resolve()
            driver.events.filterIsInstance<DieRolledEvent>().map { it.ignored } shouldBe listOf(false, true, true)
        }
        fact("a face-down creature can gain a roll modifier by exchanging text, without revealing its identity") {
            val hidden = you.controls(creature(1, 1))
            you.does(hidden) { Effects.TurnFaceDown(it) }
            val donor = opponent.controls(creature(2, 2) {
                staticAbility { ability = ModifyDieRoll(DieAdjustment.SHIFT) }
            })
            you.does(hidden, donor) { a, b -> Effects.ExchangeTextBoxes(a, b) }
            you.does(Effects.RollDice(sides = 1))
            (decision as ChooseOptionDecision).options[1].startsWith("Face-down permanent") shouldBe true
            chooseOption("+1")
            resolve()
            state.dieResultsThisTurn[you.id] shouldBe listOf(2)
            opponent.does(Effects.RollDice(sides = 1))
            decision shouldBe null
        }
        rule("706.2b", "reroll any subset for one payment before adjusting a kept die") {
            you.controls(static(ModifyDieRoll(DieAdjustment.REROLL, Costs.Mana("{1}"), onceEachTurn = true)))
            you.controls(static(ModifyDieRoll(DieAdjustment.SHIFT, Costs.PayLife(1), onceEachTurn = true)))
            you.addMana("{2}")
            you.does(Effects.RollDice(Amount.Fixed(3), sides = 1, storeTotalAs = "sum") then
                Effects.GainLife(DynamicAmounts.storedNumber("sum")))
            chooseOption("Reroll #1")
            chooseOption("Reroll #3")
            chooseOption("Pay and reroll")
            chooseOption("#2 (1) +1")
            resolve()
            you.life shouldBe 23
            you.floatingMana shouldBe 1
            state.dieResultsThisTurn[you.id] shouldBe listOf(1, 2, 1)
            you.does(Effects.RollDice(sides = 1) then Effects.GainLife(DynamicAmounts.diceRolledThisTurn(result = 2)))
            decision shouldBe null
            you.life shouldBe 24
        }
        rule("706.2", "a paid adjustment can go below one and uses each modifier only once per die") {
            val permanent = you.controls(creature(1, 1) {
                staticAbility { ability = ModifyDieRoll(DieAdjustment.SHIFT, Costs.RemoveCounterFromSelf(CounterType.PLUS_ONE_PLUS_ONE)) }
            }).withCounters(CounterType.PLUS_ONE_PLUS_ONE, 2)
            you.does(Effects.RollDice(sides = 1))
            chooseOption("−1")
            resolve()
            decision shouldBe null
            state.dieResultsThisTurn[you.id] shouldBe listOf(0)
            permanent.counters() shouldBe 1
        }
        rule("706.2", "exchange with the base power only after the two independent entry rolls") {
            val body = you.resolves(creature(0, 0) {
                dynamicStats(DynamicAmounts.fixed(0))
                replacementEffect(OnEnterRun(Effects.Pipeline {
                    val first = rollDiceResult()
                    val second = rollDiceResult()
                    run(Effects.SetBasePowerAndToughness(first.amount, second.amount, EffectTarget.Self, Duration.Permanent))
                }))
                staticAbility { ability = ModifyDieRoll(DieAdjustment.EXCHANGE, sides = 6) }
            })
            decision shouldBe null
            val rolls = state.dieResultsThisTurn.getValue(you.id)
            body.stats shouldBe (rolls.first() to rolls.last())
            you.does(Effects.RollDice(modifier = Amount.Fixed(7), storeTotalAs = "exchanged") then
                Effects.GainLife(DynamicAmounts.storedNumber("exchanged")))
            chooseOption("base power")
            resolve()
            you.life shouldBe 20 + rolls.first()
            body.power shouldBe driver.events.filterIsInstance<DieRolledEvent>().last().natural + 7
            body.toughness shouldBe rolls.last()
        }
        rule("706.8b", "a stored die keeps its kind and rerolling replaces only the selected result") {
            val body = you.resolves(creature(1, 1) {
                triggeredAbility {
                    trigger = Triggers.self.enters()
                    effect = Effects.RollDice(Amount.Fixed(3), sides = 1, storeOnSource = true)
                }
                val bonus = DynamicAmounts.mostMatchingStoredDice()
                staticAbility { ability = GrantDynamicStats(Filters.Self, bonus, bonus) }
                activatedAbility { cost = Costs.Tap; effect = Effects.RerollStoredDice() }
            })
            body.stats shouldBe (4 to 4)
            driver.removeSummoningSickness(body.id)
            you.activates(body)
            resolve()
            chooseOption("Select #2")
            chooseOption("Reroll selected")
            resolve()
            driver.events.filterIsInstance<DieRolledEvent>().map { it.sides } shouldBe listOf(1, 1, 1, 1)
            body.stats shouldBe (4 to 4)
        }
        fact("entry excludes both named origins while allowing entry from the stack") {
            val card = creature(1, 1) {
                triggeredAbility {
                    trigger = Triggers.self.enters(excludeFrom = setOf(Zone.GRAVEYARD, Zone.EXILE))
                    effect = gainLife()
                }
            }
            you.resolves(card)
            for (permanent in listOf(you.hasInGraveyard(card), you.hasInExile(card))) {
                you.does(permanent) { Effects.PutOntoBattlefield(it) }
            }
            you.life shouldBe 21
            you.battlefield.size shouldBe 3
        }
    }

    section("Chance") {
        rule("705.1", "each win in a sequence by any player triggers separately", players = 4, format = Format.TwoHeadedGiant()) {
            you.controls(enchantment { countsEach(Triggers.anyPlayer.flipsCoin(won = true)) })
            for (flipper in seats) {
                flipper.controls(static(WinCoinFlips()))
                flipper.does(Effects.FlipCoinsUntilLoss(mayStop = false, maxFlips = Amount.Fixed(2)))
                resolve()
            }
            you.counters(CounterType.ENERGY) shouldBe 8
        }
        fires("whenever you flip a coin", Triggers.you.flipsCoin()) { you.does(Effects.FlipCoin()) }
        fires("once for a coin, won or lost", Triggers.or(Triggers.you.flipsCoin(won = true), Triggers.you.flipsCoin(won = false))) {
            you.does(Effects.FlipCoin())
        }
        fires("whenever you flip a coin, though it only came up heads or tails", Triggers.you.flipsCoin()) { you.does(Effects.FlipCoinHeadsOrTails()) }
        rule("705.2", "nobody wins or loses a coin that only came up heads or tails") {
            for (won in listOf(true, false)) you.controls(enchantment { countsEach(Triggers.you.flipsCoin(won = won)) })
            you.does(Effects.FlipCoinHeadsOrTails(headsEffect = gainLife(), tailsEffect = gainLife()))
            resolve()
            (you.life to you.counters(CounterType.ENERGY)) shouldBe (21 to 0)
        }
        fires("whenever you choose at random", Triggers.you.makesRandomChoice()) {
            repeat(2) { you.holds(land()) }
            you.does(Effects.Pipeline { discard(chooseRandom(1, gather(Zone.HAND))) })
        }
        fact("the game tells which cards it picked from, and which") {
            val hand = List(3) { you.holds(land()).id }
            you.does(Effects.Pipeline { discard(chooseRandom(2, gather(Zone.HAND))) })
            val pick = driver.events.filterIsInstance<CardsChosenAtRandomEvent>().single()
            pick.candidateIds shouldContainExactlyInAnyOrder hand
            pick.chosenIds shouldContainExactlyInAnyOrder hand.filter { it in driver.state.getZone(you.id, Zone.GRAVEYARD) }
            (pick.zone to pick.discarding) shouldBe (Zone.HAND to true)
        }
        fires("whenever you discard at random to cast a spell", Triggers.you.makesRandomChoice(), times = 2) {
            repeat(3) { you.holds(land()) }
            fun paying(cost: AdditionalCost) = instant(text = { additionalCost(cost) }) { effect = gainLife() }
            you.resolves(paying(Costs.additional.DiscardCards(random = true)))
            you.resolves(paying(Costs.additional.DiscardVariableCards(random = true)), x = 2)
            you.resolves(paying(Costs.additional.DiscardVariableCards(random = true)), x = 0)
        }
        fact("only kept dice advance the roller's ordinal across instructions") {
            you.controls(enchantment { countsEach(Triggers.you.rollsDie(ordinalThisTurn = 3)) })
            opponent.does(Effects.RollDice())
            you.does(Effects.RollDice(Amount.Fixed(3), ignoreLowest = 1))
            if (decision is ChooseOptionDecision) chooseOption(0)
            resolve()
            you.counters(CounterType.ENERGY) shouldBe 0
            you.does(Effects.RollDice(Amount.Fixed(2)) then Effects.GainLife(DynamicAmounts.diceRolledThisTurn()))
            resolve()
            you.counters(CounterType.ENERGY) shouldBe 1
            you.life shouldBe 24
        }
        fact("distinct results count repeated kept numbers just once") {
            you.does(Effects.RollDice(Amount.Fixed(6), sides = 3, ignoreLowest = 2, storeDistinctAs = "distinct") then
                Effects.GainLife(DynamicAmounts.storedNumber("distinct")))
            repeat(2) { if (decision is ChooseOptionDecision) chooseOption(0) }
            val kept = driver.events.filterIsInstance<DieRolledEvent>().filterNot { it.ignored }
            you.life shouldBe 20 + kept.map { it.result }.distinct().size
        }
        fact("whenever a die shows its highest number, whatever is added to it") {
            you.controls(enchantment { countsEach(Triggers.you.rollsDie(highestNatural = true)) })
            you.does(Effects.RollDice(Amount.Fixed(20), sides = 2, modifier = Amount.Fixed(1)))
            resolve()
            you.counters(CounterType.ENERGY) shouldBe driver.events.filterIsInstance<DieRolledEvent>().count { it.natural == 2 }
        }
    }

    section("Votes") {
        fires("whenever players finish voting", Triggers.votingFinished(), theirs = 1) {
            you.does(Effects.Pipeline { vote("Yes", "No") })
            repeat(2) { chooseOption("Yes") }
        }
    }

    section("An additional time") {
        rule("603.2d", "for combat damage your creatures deal to a player") {
            val bear = you.controls(creature(2, 2) { countsEach(Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)) })
            you.controls(static(AdditionalDamageTriggers(Filter.Creature.youControl(), Recipient.AnyPlayer, DamageType.Combat)))
            advanceTo(Step.DECLARE_ATTACKERS)
            attack(bear)
            combatDamage()
            you.counters(CounterType.ENERGY) shouldBe 2
        }
        rule("603.2d", "but not for noncombat damage, nor while it has lost its abilities") {
            val bear = you.controls(creature(2, 2) { countsEach(Triggers.self.dealsDamage(Recipient.AnyPlayer)) })
            val doubler = you.controls(static(AdditionalDamageTriggers(Filter.Creature.youControl(), Recipient.AnyPlayer, DamageType.Combat)))
            you.does(bear) { Effects.DealDamage(1, EffectTarget.PlayerRef(Player.EachOpponent), damageSource = it) }
            you.counters(CounterType.ENERGY) shouldBe 1
            you.does(doubler) { Effects.RemoveAllAbilities(it) }
            attack(bear)
            combatDamage()
            you.counters(CounterType.ENERGY) shouldBe 2
        }
        rule("603.2d", "nor for damage from other creatures") {
            val theirs = opponent.controls(creature(2, 2))
            you.controls(enchantment { countsEach(Triggers.a(Filter.Creature).dealsCombatDamage(Recipient.AnyPlayer)) })
            you.controls(static(AdditionalDamageTriggers(Filter.Creature.youControl(), Recipient.AnyPlayer, DamageType.Combat)))
            advanceTo(Step.PRECOMBAT_MAIN, whose = opponent)
            attack(theirs)
            combatDamage()
            you.counters(CounterType.ENERGY) shouldBe 1
        }
        rule("603.2d", "for damage dealt to your creatures, but not to theirs") {
            val yours = you.controls(creature(2, 5) { countsEach(Triggers.self.isDealtDamage()) })
            val theirs = opponent.controls(creature(2, 5) { countsEach(Triggers.self.isDealtDamage()) })
            you.controls(static(AdditionalDamageTriggers(recipient = Recipient.CreatureYouControl)))
            you.does(yours, theirs) { mine, other -> Effects.Fight(mine, other) }
            (you.counters(CounterType.ENERGY) to opponent.counters(CounterType.ENERGY)) shouldBe (2 to 1)
        }
    }
})
