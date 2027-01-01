package com.wingedsheep.rules.costs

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

/** Everything an activated ability can cost: what is paid, and that it can't be activated without it. */
class ActivationCostsTest : RulesTest({

    val creatures = Filter.Creature
    val plusOne = CounterType.PLUS_ONE_PLUS_ONE

    /** "[cost]: You gain 1 life." */
    fun CardBuilder.gainsLifeFor(cost: AbilityCost, from: Zone = Zone.BATTLEFIELD) =
        activatedAbility { this.cost = cost; activateFromZone = from; effect = gainLife() }

    fun engine(cost: AbilityCost) = artifact { gainsLifeFor(cost) }

    fun Game.gained(life: Int = 1) {
        resolve()
        you.life shouldBe 20 + life
    }

    section("Its own state") {
        rule("107.6", "{Q} untaps it, so it must be tapped") {
            val knight = you.controls(creature(1, 1) { gainsLifeFor(Costs.Untap) })
            illegal { you.activates(knight) }
            you.resolves(targeting(TargetFilter.Creature) { Effects.Tap(it) }, knight)
            you.activates(knight)
            knight.isTapped shouldBe false
            gained()
        }
        rule("302.6", "{T} and {Q} costs wait out summoning sickness, other costs don't") {
            val fresh = you.controls(creature(1, 1) { gainsLifeFor(Costs.Tap); gainsLifeFor(Costs.PayLife(1)) }, summoningSick = true)
            illegal { you.activates(fresh) }
            you.activates(fresh, index = 1)
            resolve()
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            illegal { you.activates(fresh) }
            advanceTo(Step.UPKEEP, you)
            you.activates(fresh)
        }
        rule("701.43a", "exert: it doesn't untap during your next untap step") {
            val glory = you.controls(creature(1, 1) { gainsLifeFor(Costs.Composite(Costs.Tap, Costs.Exert)) })
            you.activates(glory)
            gained()
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            advanceTo(Step.PRECOMBAT_MAIN, you)
            glory.isTapped shouldBe true
        }
        fact("sacrificing it, returning it, or putting it into your library") {
            val martyr = you.controls(engine(Costs.SacrificeSelf))
            you.activates(martyr)
            martyr.inGraveyard shouldBe true
            gained(1)
            val boomerang = you.controls(engine(Costs.ReturnSelfToHand))
            you.activates(boomerang)
            boomerang.zone shouldBe Zone.HAND
            gained(2)
            val recycled = you.hasInGraveyard(artifact { gainsLifeFor(Costs.PutSelfOnBottomOfLibrary, from = Zone.GRAVEYARD) })
            you.activates(recycled)
            you.library.last() shouldBe recycled
            illegal { you.activates(recycled) }
            gained(3)
        }
        fact("discarding or revealing it from hand") {
            val dredger = you.holds(artifact { gainsLifeFor(Costs.DiscardSelf, from = Zone.HAND) })
            you.activates(dredger)
            dredger.inGraveyard shouldBe true
            gained(1)
            val shown = you.holds(artifact { gainsLifeFor(Costs.RevealSelf, from = Zone.HAND) })
            you.activates(shown)
            shown.zone shouldBe Zone.HAND
            gained(2)
        }
        fact("its counters") {
            val battery = you.controls(engine(Costs.RemoveCounterFromSelf(CounterType.CHARGE))).withCounters(CounterType.CHARGE, 2)
            you.activates(battery)
            battery.counters(CounterType.CHARGE) shouldBe 1
            val drained = you.controls(engine(Costs.RemoveAllCountersFromSelf(CounterType.CHARGE))).withCounters(CounterType.CHARGE, 3)
            you.activates(drained)
            drained.counters(CounterType.CHARGE) shouldBe 0
            you.activates(drained) // of none at all, all can be removed
            val tome = you.controls(engine(Costs.PutCounterOnSelf(CounterType.CHARGE)))
            you.activates(tome)
            tome.counters(CounterType.CHARGE) shouldBe 1
            gained(4)
        }
        fact("its own mana value") {
            val rock = you.controls(artifact("{3}") { gainsLifeFor(AbilityCost.OwnManaValue) })
            illegal { you.activates(rock, paying = "{2}") }
            you.activates(rock, paying = "{3}")
            gained()
        }
        fact("any number of its counters, none included, but not more than it has") {
            val battery = you.controls(artifact {
                activatedAbility { cost = Costs.RemoveXCounters(counterType = CounterType.CHARGE, self = true); effect = Effects.GainLife(DynamicAmounts.xValue() + 1) }
            }).withCounters(CounterType.CHARGE, 2)
            illegal { you.activates(battery) { copy(xValue = 3) } }
            you.activates(battery) { copy(xValue = 0) }
            gained(1)
            you.activates(battery) { copy(xValue = 2) }
            gained(4)
            battery.counters(CounterType.CHARGE) shouldBe 0
        }
        rule("708.2a", "nothing that is printed on it, while it is face down") {
            val spy = you.controls(creature(2, 2) { keywordAbility(KeywordAbility.morph("{5}")); gainsLifeFor(Costs.Free) })
            legal { you.activates(spy) }
            you.does(spy) { Effects.TurnFaceDown(it) }
            illegal { you.activates(spy) }
        }
        rule("613.7", "an ability it was given goes with the rest when it loses all abilities, and comes back after") {
            val bear = you.controls(creature(1, 1))
            you.does(bear) { Effects.GrantActivatedAbility(grantedActivatedAbility { cost = Costs.Free; effect = gainLife() }, it, Duration.Permanent) }
            you.activates(bear)
            gained()
            you.does(bear) { Effects.RemoveAllAbilities(it) }
            illegal { you.activates(bear) }
            advanceToNextTurn()
            you.activates(bear)
            gained(2)
        }
        rule("702.26d", "nothing on its battlefield side once it has phased out, not even being sacrificed") {
            val efreet = you.controls(creature(2, 1) { activatedAbility { cost = Costs.Free; effect = Effects.SacrificeTarget(EffectTarget.Self) } })
            you.activates(efreet)
            opponent.does(efreet) { Effects.PhaseOut(it) }
            resolve()
            advanceToNextTurn(); advanceToNextTurn()
            efreet.onBattlefield shouldBe true
        }
        rule("107.3a", "none of its counters, for mana, when it has none to give") {
            val battery = you.controls(artifact { activatedAbility {
                cost = Costs.Composite(Costs.Tap, Costs.RemoveXCounters(counterType = CounterType.CHARGE, self = true))
                manaAbility = true
                effect = Effects.AddMana(Color.WHITE, DynamicAmounts.xValue() + 1)
            } })
            you.activates(battery) { copy(xValue = 0) }
            you.pool.white shouldBe 1
        }
    }

    section("Life, mana and the library") {
        rule("119.4", "life can be paid only while you have that much") {
            val greed = you.controls(engine(Costs.PayLife(19)))
            you.activates(greed)
            you.life shouldBe 1
            illegal { you.activates(greed) }
        }
        fact("X life, where X is chosen with the ability") {
            you.controls(artifact {
                activatedAbility { cost = Costs.Composite(Costs.Mana("{X}"), Costs.PayXLife); effect = gainLife() }
            }).let { you.activates(it, x = 2, paying = "{X}") }
            you.life shouldBe 18
        }
        fact("milling, and exiling from the top of the library") {
            val mill = you.controls(engine(Costs.Mill(2)))
            you.activates(mill)
            you.graveyard.size shouldBe 2
            you.activates(you.controls(engine(Costs.ExileTopOfLibrary(3))))
            you.exile.size shouldBe 3
        }
        fact("its own mana cost") {
            val copycat = you.controls(artifact("{2}{R}") { gainsLifeFor(AbilityCost.OwnManaCost) })
            you.activates(copycat, paying = "{2}{R}")
            gained()
        }
        fact("energy") {
            val reactor = you.controls(engine(Costs.PayPlayerCounters(CounterType.ENERGY, 2)))
            illegal { you.activates(reactor) }
            you.resolves(spell(Effects.GetEnergy(3)))
            you.activates(reactor)
            you.counters(CounterType.ENERGY) shouldBe 1
        }
        rule("107.4f", "a Phyrexian symbol is mana or 2 life, if you may pay it") {
            val souleater = you.controls(engine(Costs.Mana("{W/P}")))
            you.activates(souleater, paying = "{W}")
            gained()
            you.activates(souleater)
            gained(1 - 2 + 1)
        }
        rule("107.4f", "a Phyrexian symbol with life, but only a symbol it has and life there is") {
            val siphon = you.controls(artifact { gainsLifeFor(Costs.Mana("{1}{R/P}")) })
            val island = you.controls(land("Basic Land — Island"))
            fun paying(vararg colors: Color): ActivateAbility.() -> ActivateAbility =
                { copy(paymentStrategy = PaymentStrategy.Explicit(listOf(island.id), phyrexianLifePayments = colors.toList())) }
            illegal { you.activates(siphon, with = paying(Color.BLUE)) }
            you.does(Effects.LoseLife(19, EffectTarget.Controller))
            illegal { you.activates(siphon, with = paying(Color.RED)) }
            you.does(gainLife(9))
            you.activates(siphon, with = paying(Color.RED))
            (you.life to island.isTapped) shouldBe (8 to true)
        }
    }

    section("Cards from hand and graveyard") {
        fact("discarding a card, or the whole hand") {
            val cards = List(3) { you.holds(land()) }
            you.activates(you.controls(engine(Costs.Discard()))) { copy(costPayment = costs(discarding = cards.take(1))) }
            cards[0].inGraveyard shouldBe true
            you.activates(you.controls(engine(Costs.DiscardHand)))
            you.hand shouldBe emptyList()
            gained(2)
        }
        fact("discarding the last card drawn this turn") {
            you.holds(land())
            you.resolves(spell(Effects.DrawCards(1)))
            val drawn = you.hand.last()
            you.activates(you.controls(engine(Costs.DiscardLastDrawnThisTurn)))
            drawn.inGraveyard shouldBe true
        }
        fact("discarding X cards") {
            val cards = List(3) { you.holds(land()) }
            you.activates(you.controls(engine(Costs.DiscardX())), x = 2) { copy(costPayment = costs(discarding = cards.take(2))) }
            you.hand shouldBe cards.drop(2)
        }
        fact("revealing a card, or putting it on top of the library") {
            val card = you.holds(creature(1, 1))
            you.activates(you.controls(engine(Costs.RevealFromHand(filter = creatures)))) { copy(costPayment = costs(revealing = listOf(card))) }
            card.zone shouldBe Zone.HAND
            you.activates(you.controls(engine(Costs.PutFromHandOnTopOfLibrary()))) { copy(costPayment = costs(puttingOnLibrary = listOf(card))) }
            you.library.first() shouldBe card
        }
        rule("602.1b", "\"activate only if\" is asked as the ability is activated, and not again as it resolves") {
            val source = you.controls(artifact {
                activatedAbility {
                    cost = Costs.Free
                    restrictions = listOf(ActivationRestriction.OnlyIfCondition(Conditions.EmptyHand))
                    effect = gainLife()
                }
            })
            you.holds(land())
            illegal { you.activates(source) }
            you.does(Effects.Discard(1))
            you.activates(source)
            you.holds(land())
            resolve()
            you.life shouldBe 21
        }
        fact("threshold is checked before paying, and the payer privately orders the cards before the ability resolves") {
            val source = you.controls(creature(1, 1) {
                activatedAbility {
                    cost = Costs.PutFromGraveyardOnBottomOfLibrary(3)
                    restrictions = listOf(
                        ActivationRestriction.OncePerTurn,
                        ActivationRestriction.OnlyIfCondition(Conditions.CardsInGraveyardAtLeast(7))
                    )
                    effect = Effects.ModifyStats(1, 1, EffectTarget.Self)
                }
            })
            val (a, b, c) = List(3) { you.hasInGraveyard(creature(it + 1, 1)) }
            repeat(3) { you.hasInGraveyard(land()) }
            val theirs = opponent.hasInGraveyard(land())
            illegal { you.activates(source) }
            val extra = you.hasInGraveyard(land())
            val before = you.library
            you.activates(source)
            pending<SelectCardsDecision>().options.toSet() shouldBe you.graveyard.map { it.id }.toSet()
            illegal { choose(a, b, theirs) }
            choose(a, b, c)
            pending<OrderObjectsDecision>().objects shouldContainExactlyInAnyOrder listOf(a.id, b.id, c.id)
            illegal { choose(a, b, extra) }
            you.graveyard.size shouldBe 7
            choose(c, a, b)
            you.library shouldBe before + listOf(c, a, b)
            you.graveyard.size shouldBe 4
            you.sees(c) shouldBe true
            opponent.sees(c) shouldBe false
            source.stats shouldBe (1 to 1)
            resolve()
            source.stats shouldBe (2 to 2)
            repeat(3) { you.hasInGraveyard(land()) }
            illegal { you.activates(source) }
            advanceToNextTurn()
            source.stats shouldBe (1 to 1)
            you.activates(source) { copy(costPayment = costs(puttingOnLibrary = you.graveyard.take(3))) }
            you.graveyard.size shouldBe 4
        }
        rule("608.2b", "exiling the very card the ability targets is legal, and then the ability does nothing") {
            val surgeon = you.controls(artifact { activatedAbility {
                cost = Costs.ExileFromGraveyard(2)
                val card = target(TargetFilter.CreatureInYourGraveyard)
                effect = Effects.ReturnToHand(card) then gainLife()
            } })
            val (kept, other, corpse) = List(3) { you.hasInGraveyard(creature(1, 1)) }
            you.activates(surgeon, corpse) { copy(costPayment = costs(exiling = listOf(corpse, other))) }
            stackSize shouldBe 1
            resolve()
            (you.life to corpse.zone) shouldBe (20 to Zone.EXILE)
            you.hand shouldBe emptyList()
            repeat(2) { you.hasInGraveyard(land()) }
            you.activates(surgeon, kept) { copy(costPayment = costs(exiling = you.graveyard.filter { it != kept })) }
            gained()
            kept.zone shouldBe Zone.HAND
        }
        fact("a filtered library cost needs enough matching cards and still asks for order when all must move") {
            val source = you.controls(engine(Costs.PutFromGraveyardOnBottomOfLibrary(2, creatures)))
            val other = you.hasInGraveyard(land())
            val a = you.hasInGraveyard(creature(1, 1))
            illegal { you.activates(source) }
            val b = you.hasInGraveyard(creature(2, 2))
            illegal { you.activates(source) { copy(costPayment = costs(puttingOnLibrary = listOf(a, other))) } }
            illegal { you.activates(source) { copy(costPayment = costs(puttingOnLibrary = listOf(a, a))) } }
            you.activates(source)
            pending<OrderObjectsDecision>().objects shouldContainExactlyInAnyOrder listOf(a.id, b.id)
            choose(b, a)
            you.library.takeLast(2) shouldBe listOf(b, a)
            you.graveyard shouldBe listOf(other)
            gained()
        }
        fact("the first card in draw order goes on top when paying from hand") {
            val a = you.holds(land())
            val b = you.holds(creature(1, 1))
            you.activates(you.controls(engine(Costs.PutFromHandOnTopOfLibrary(2))))
            choose(b, a)
            you.library.take(2) shouldBe listOf(b, a)
            gained()
        }
        fact("an optional library payment can be declined or paid in the chosen order") {
            val cost = Costs.pay.Atom(CostAtom.PutOnLibrary(2, zone = Zone.GRAVEYARD, placement = ZonePlacement.Bottom))
            val spy = you.casts(creature(4, 4, cost = "{6}") {
                keywordAbility(KeywordAbility.Morph(cost))
            }, paying = "{3}") { copy(castFaceDown = true) }
            resolve()
            val a = you.hasInGraveyard(land())
            val b = you.hasInGraveyard(creature(1, 1))
            you.takes { TurnFaceUp(it, spy.id) }
            choose()
            spy.stats shouldBe (2 to 2)
            you.takes { TurnFaceUp(it, spy.id) }
            choose(a, b)
            choose(b, a)
            you.library.takeLast(2) shouldBe listOf(b, a)
            spy.stats shouldBe (4 to 4)
        }
        fact("exiling X cards from your graveyard") {
            val cards = List(3) { you.hasInGraveyard(creature(1, 1)) }
            you.activates(you.controls(engine(Costs.ExileXFromGraveyard())), x = 2) { copy(costPayment = costs(exiling = cards.take(2))) }
            you.graveyard shouldBe cards.drop(2)
        }
        fact("exiling cards of enough total mana value") {
            val cards = List(2) { you.hasInGraveyard(creature(1, 1, cost = "{2}")) }
            val clerk = you.controls(engine(Costs.ExileFromGraveyardForTotal(4, CardMeasure.ManaValue)))
            illegal { you.activates(clerk) { copy(costPayment = costs(exiling = cards.take(1))) } }
            you.activates(clerk) { copy(costPayment = costs(exiling = cards)) }
            you.exile.toSet() shouldBe cards.toSet()
        }
        fact("exiling a creature card and paying its mana cost") {
            val corpse = you.hasInGraveyard(creature(1, 1, cost = "{1}{B}"))
            you.activates(you.controls(engine(Costs.ExileAndPayItsManaCost(creatures))), paying = "{1}{B}") {
                copy(costPayment = costs(exiling = listOf(corpse)))
            }
            corpse.zone shouldBe Zone.EXILE
        }
        rule("701.61a", "foraging: three cards from your graveyard, or a Food") {
            val squirrel = you.controls(engine(Costs.Forage()))
            illegal { you.activates(squirrel) }
            you.legalActions.any { it is ActivateAbility } shouldBe false
            val cards = List(3) { you.hasInGraveyard(land()) }
            you.activates(squirrel) { copy(costPayment = costs(exiling = cards)) }
            you.exile.size shouldBe 3
            val food = you.does(Effects.CreateFood(1)).let { you.tokens.single() }
            repeat(3) { you.hasInGraveyard(land()) }
            you.activates(squirrel) { copy(costPayment = costs(sacrificing = listOf(food))) }
            (food.onBattlefield to you.exile.size) shouldBe (false to 3)
        }
        fact("exiling the top card of your graveyard") {
            val (bottom, top) = List(2) { you.hasInGraveyard(land()) }
            you.activates(you.controls(engine(Costs.ExileTopOfGraveyard())))
            gained()
            (bottom.zone to top.zone) shouldBe (Zone.GRAVEYARD to Zone.EXILE)
        }
        fact("exiling cards that together have enough card types, or colored mana symbols") {
            val (bear, relic, hedron) = listOf(creature(1, 1, cost = "{B}{B}"), artifact(), creature(1, 1, type = "Artifact Creature — Golem")).map { you.hasInGraveyard(it) }
            fun total(measure: CardMeasure, atLeast: Int) =
                you.controls(engine(AbilityCost.Atom(CostAtom.ExileFromGraveyardForTotal(minTotal = atLeast, measure = measure))))
            val symbols = total(CardMeasure.ColoredManaSymbols(listOf(Color.BLACK)), 2)
            illegal { you.activates(symbols) { copy(costPayment = costs(exiling = listOf(relic, hedron))) } }
            val types = total(CardMeasure.DistinctCardTypes, 2)
            illegal { you.activates(types) { copy(costPayment = costs(exiling = listOf(relic))) } }
            you.activates(types) { copy(costPayment = costs(exiling = listOf(hedron))) }
            gained()
            you.activates(symbols) { copy(costPayment = costs(exiling = listOf(bear))) }
            gained(2)
        }
    }

    section("Other permanents") {
        for (position in listOf("first", "last")) {
            fact("a watcher sacrificed $position sees both other creatures sacrificed for the same cost die") {
                val watcher = you.controls(creature(2, 3, cost = "{W}{B}") {
                    gainsLifeFor(Costs.SacrificeMultiple(3, creatures.withColor(Color.WHITE)))
                    triggeredAbility {
                        trigger = Triggers.another(creatures.withColor(Color.BLACK).youControl()).dies()
                        effect = Effects.CreateToken(1, 1, creatureTypes = setOf("Spirit"))
                    }
                })
                val others = List(2) { you.controls(creature(2, 2, cost = "{W}{B}")) }
                val chosen = if (position == "first") listOf(watcher) + others else others + watcher
                you.activates(watcher) { copy(costPayment = costs(sacrificing = chosen)) }
                gained()
                you.tokens.size shouldBe 2
            }
        }
        fact("tapping creatures, even summoning sick ones") {
            val crew = List(3) { you.controls(creature(1, 1), summoningSick = true) }
            you.activates(you.controls(engine(Costs.TapPermanents(2)))) { copy(costPayment = costs(tapping = crew.take(2))) }
            crew.map { it.isTapped } shouldBe listOf(true, true, false)
        }
        fact("tapping itself and a creature, for mana: itself is no such creature") {
            val dryad = you.controls(creature(1, 1) {
                activatedAbility {
                    cost = Costs.Composite(Costs.Tap, Costs.TapPermanents(1))
                    manaAbility = true
                    effect = Effects.AddMana(Color.GREEN, 1)
                }
            })
            fun offer() = driver.legalActions(you.id).single { (it.action as? ActivateAbility)?.sourceId == dryad.id }
                .let { it.affordable to it.additionalCostInfo?.validTapTargets }
            offer() shouldBe (false to emptyList())
            val bear = you.controls(creature(2, 2))
            offer() shouldBe (true to listOf(bear.id))
        }
        fact("tapping creatures, for a card in your hand or graveyard") {
            val crew = List(3) { you.controls(creature(1, 1), summoningSick = true) }
            val blue = Costs.TapPermanents(2, creatures.withColor(Color.BLUE))
            val cards = listOf(
                you.holds(artifact { gainsLifeFor(blue, from = Zone.HAND) }),
                you.hasInGraveyard(artifact { gainsLifeFor(Costs.Composite(Costs.Mana("{1}"), blue), from = Zone.GRAVEYARD) })
            )
            fun candidates() = cards.map { card ->
                driver.legalActions(you.id).singleOrNull { (it.action as? ActivateAbility)?.sourceId == card.id }
                    ?.additionalCostInfo?.let { it.tapCount to it.validTapTargets.size }
            }
            you.addMana("{1}")
            you.does(crew[0]) { Effects.ChangeColor(it, setOf(Color.BLUE)) }
            candidates() shouldBe listOf(null, null)
            you.does(crew[1]) { Effects.ChangeColor(it, setOf(Color.BLUE)) }
            candidates() shouldBe listOf(2 to 2, 2 to 2)
            illegal { you.activates(cards[0]) { copy(costPayment = costs(tapping = crew.drop(1))) } }
            you.activates(cards[0]) { copy(costPayment = costs(tapping = crew.take(2))) }
            (crew.map { it.isTapped } to cards[0].zone) shouldBe (listOf(true, true, false) to Zone.HAND)
            gained(1)
            candidates() shouldBe listOf(null, null)
            crew.forEach { you.does(it) { Effects.Untap(it) } }
            you.activates(cards[1]) { copy(costPayment = costs(tapping = crew.take(2))) }
            gained(2)
        }
        rule("118.3", "and nothing you don't have, for a card outside the battlefield either") {
            val unpayable = listOf(
                Costs.PayLife(21), Costs.Mill(1000), Costs.ExileTopOfLibrary(1000), Costs.CollectEvidence(50),
                Costs.RevealFromHand(count = 9), Costs.RemoveCounters(1), Costs.ReturnToHand(creatures),
                Costs.Tap, Costs.SacrificeSelf,
            )
            val cards = unpayable.map { you.hasInGraveyard(artifact { gainsLifeFor(it, from = Zone.GRAVEYARD) }) }
            you.hasInGraveyard(artifact { gainsLifeFor(Costs.PayLife(1), from = Zone.GRAVEYARD) })
            you.legalActions.filterIsInstance<ActivateAbility>().map { it.sourceId }.filter { it in cards.map(Obj::id) } shouldBe emptyList()
            you.legalActions.count { it is ActivateAbility } shouldBe 1
        }
        fact("tapping X creatures") {
            val crew = List(3) { you.controls(creature(1, 1)) }
            you.activates(you.controls(engine(Costs.TapXPermanents())), x = 2) { copy(costPayment = costs(tapping = crew.take(2))) }
            crew.count { it.isTapped } shouldBe 2
        }
        fact("counters on your creatures") {
            val bear = you.controls(creature(3, 3))
            you.activates(you.controls(engine(Costs.Blight(2)))) { copy(costPayment = costs(blighting = listOf(bear))) }
            bear.counters(CounterType.MINUS_ONE_MINUS_ONE) shouldBe 2
        }
        fact("tapping or unattaching from the equipped or enchanted creature") {
            val bear = you.controls(creature(1, 1))
            val leash = you.resolves(aura { gainsLifeFor(Costs.TapAttachedCreature) }, bear)
            you.activates(leash)
            bear.isTapped shouldBe true
            gained(1)
            val sword = you.controls(equipment { gainsLifeFor(Costs.Unattach) })
            illegal { you.activates(sword, index = 1) }
            you.activates(sword, bear)
            resolve()
            you.activates(sword, index = 1)
            matching(com.wingedsheep.sdk.scripting.predicates.StatePredicate.IsEquipped) shouldBe emptySet()
            gained(2)
        }
        fact("the enchanted permanent's mana cost") {
            val bear = you.controls(creature(1, 1, cost = "{1}{G}"))
            val net = you.resolves(aura { gainsLifeFor(AbilityCost.AttachedPermanentManaCost) }, bear)
            you.activates(net, paying = "{1}{G}")
            gained()
        }
        fact("the permanent that granted the ability") {
            fun Game.granting(cost: AbilityCost): Pair<Obj, Obj> {
                val bear = you.controls(creature(1, 1))
                val sword = you.controls(equipment {
                    staticAbility {
                        ability = GrantActivatedAbility(
                            grantedActivatedAbility { this.cost = cost; effect = gainLife() }, GroupFilter.attachedCreature())
                    }
                })
                you.activates(sword, bear)
                resolve()
                return bear to sword
            }
            granting(Costs.SacrificeGrantingPermanent).let { (bear, sword) -> you.activates(bear); resolve(); sword.inGraveyard shouldBe true }
            granting(Costs.ExileGrantingPermanent).let { (bear, sword) -> you.activates(bear); resolve(); sword.zone shouldBe Zone.EXILE }
            granting(Costs.TapGrantingPermanent).let { (bear, sword) -> you.activates(bear); sword.isTapped shouldBe true }
            gained(3)
        }
        rule("607.2d", "sacrificing a creature of the chosen type") {
            val (elf, orc) = listOf("Elf", "Orc").map { you.controls(creature(1, 1, type = "Creature — $it")) }
            val cannon = you.casts(artifact {
                replacementEffect(EntersWithChoice(ChoiceType.CREATURE_TYPE))
                gainsLifeFor(Costs.SacrificeChosenCreatureType)
            })
            resolveTop()
            chooseOption("Elf")
            illegal { you.activates(cannon) { copy(costPayment = costs(sacrificing = listOf(orc))) } }
            you.activates(cannon) { copy(costPayment = costs(sacrificing = listOf(elf))) }
            gained()
        }
        fact("revealing the creature type you noted") {
            val killer = you.controls(artifact {
                activatedAbility { cost = Costs.Free; effect = Effects.SecretlyChooseCreatureType(listOf("Elf", "Orc")) }
                gainsLifeFor(Costs.RevealNotedCreatureType)
            })
            illegal { you.activates(killer, index = 1) }
            you.activates(killer)
            resolve()
            chooseOption("Elf")
            you.activates(killer, index = 1)
            gained()
        }
        fact("exiling a spell of yours, which then doesn't resolve") {
            val elemental = you.controls(engine(Costs.ExileSpellYouControl(filter = Filter.InstantOrSorcery)))
            val spell = you.casts(spell(gainLife(7)))
            val theirs = opponent.casts(spell(Effects.Nothing))
            illegal { you.activates(elemental) { copy(costPayment = costs(exiling = listOf(theirs))) } }
            you.activates(elemental) { copy(costPayment = costs(exiling = listOf(spell))) }
            gained()
            spell.zone shouldBe Zone.EXILE
        }
        fact("tapping others with enough power among them") {
            val troll = you.controls(creature(9, 9) { gainsLifeFor(Costs.TapPermanentsVariable(filter = creatures, minCount = 1, excludeSelf = true, xMeasure = VariableCostMeasure.TOTAL_POWER, minMeasure = 5)) })
            val (two, three) = you.controls(creature(2, 2)) to you.controls(creature(3, 3))
            illegal { you.activates(troll) { copy(costPayment = costs(choosing = listOf(two))) } }
            illegal { you.activates(troll) { copy(costPayment = costs(choosing = listOf(troll))) } }
            you.activates(troll) { copy(costPayment = costs(choosing = listOf(two, three))) }
            gained()
        }
        fact("a counter of one of two kinds, and no other") {
            val storm = you.controls(engine(Costs.RemoveCounters(allowedTypes = setOf(CounterType.PLUS_ONE_PLUS_ONE, CounterType.CHARGE))))
            fun paying(from: Obj, type: CounterType): ActivateAbility.() -> ActivateAbility = { copy(costPayment = AdditionalCostPayment(distributedCounterRemovals = listOf(DistributedCounterRemoval(from.id, type.name, 1)))) }
            val holder = you.controls(artifact()).withCounters(CounterType.CHARGE, 1).withCounters(CounterType.TIME, 1)
            illegal { you.activates(storm, with = paying(holder, CounterType.TIME)) }
            you.activates(storm, with = paying(holder, CounterType.CHARGE))
            gained()
            holder.counters(CounterType.CHARGE) shouldBe 0
        }
        rule("101.2", "an artifact sacrificed, but no artifact creature when creatures can't be sacrificed for it") {
            opponent.controls(static(CantBeSacrificed(GroupFilter(creatures), CantBeSacrificed.Scope.CASTING_AND_ACTIVATION_COSTS)))
            val outlet = you.controls(enchantment { gainsLifeFor(Costs.Sacrifice(Filter.Artifact)) })
            val golem = you.controls(creature(1, 1, type = "Artifact Creature — Golem"))
            illegal { you.activates(outlet) { copy(costPayment = costs(sacrificing = listOf(golem))) } }
            val rock = you.controls(artifact())
            illegal { you.activates(outlet) { copy(costPayment = costs(sacrificing = listOf(golem))) } }
            you.activates(outlet) { copy(costPayment = costs(sacrificing = listOf(rock))) }
            gained()
        }
        rule("602.2b", "an artifact sacrificed that leaves a target worth less than it") {
            val welder = you.controls(creature(3, 3) { activatedAbility {
                cost = Costs.SacrificePermanents(Filter.Artifact, maxCount = 1, xMeasure = VariableCostMeasure.TOTAL_MANA_VALUE)
                val it = target(TargetFilter(Filter.Artifact.ownedByYou().manaValueLessThanX(), zone = Zone.GRAVEYARD))
                effect = Effects.PutOntoBattlefieldFromGraveyard(it)
            } })
            val (two, four) = you.controls(artifact("{2}")) to you.hasInGraveyard(artifact("{3}"))
            illegal { you.activates(welder, four) { copy(costPayment = costs(choosing = listOf(two))) } }
            you.legalActions.none { it is ActivateAbility && it.sourceId == welder.id } shouldBe true
            val five = you.controls(artifact("{5}"))
            you.activates(welder, four) { copy(costPayment = costs(choosing = listOf(five))) }
            resolve()
            (four.zone to five.zone) shouldBe (Zone.BATTLEFIELD to Zone.GRAVEYARD)
        }
        rule("118.3", "a time counter of your own, on the battlefield or suspended, and of nobody else") {
            val elemental = you.controls(creature(1, 1) { gainsLifeFor(Costs.RemoveCounters(counterType = CounterType.TIME, exileFilter = Filter.Any.suspended())) })
            fun from(it: Obj): ActivateAbility.() -> ActivateAbility = { copy(costPayment = AdditionalCostPayment(distributedCounterRemovals = listOf(DistributedCounterRemoval(it.id, CounterType.TIME.name, 1)))) }
            val (mine, theirs) = listOf(you, opponent).map { it.controls(artifact()).withCounters(CounterType.TIME, 2) }
            val exiled = you.hasInExile(creature(1, 1)).withCounters(CounterType.TIME, 2)
            listOf(theirs, exiled).forEach { illegal { you.activates(elemental, with = from(it)) } }
            you.activates(elemental, with = from(mine))
            gained()
        }
    }

    section("What was exiled with it, or is attached to it") {
        val bear = creature(2, 2)
        /** Exiles other creatures that would die, and puts one it exiled into its owner's graveyard for 1 life. */
        val maw = creature(4, 5) {
            replacementEffect(RedirectZoneChange(
                Zone.EXILE, EventPattern.ZoneChangeEvent(creatures.notSourceItself(), from = Zone.BATTLEFIELD, to = Zone.GRAVEYARD), selfOnly = false, linkToSource = true,
            ))
            gainsLifeFor(Costs.PutFromExileIntoGraveyard(filter = Filter.Any.exiledWithSource()))
        }
        fun Game.feed(maw: Obj, card: Obj) = you.activates(maw) { copy(costPayment = costs(exiling = listOf(card))) }

        rule("607.2b", "a card it exiled, once, and none that something else did") {
            val stray = opponent.hasInExile(bear)
            val eater = you.controls(maw)
            val eaten = opponent.controls(bear)
            illegal { feed(eater, stray) }
            you.resolves(destroySpell, eaten)
            eaten.zone shouldBe Zone.EXILE
            val another = you.controls(maw)
            illegal { feed(another, eaten) }
            illegal { feed(eater, stray) }
            feed(eater, eaten)
            eaten.inGraveyard shouldBe true
            illegal { feed(eater, eaten) }
            gained()
        }
        fact("a card it exiled, asked for when there are several, whoever owns them") {
            val eater = you.controls(maw)
            val (mine, theirs) = you.controls(bear) to opponent.controls(bear)
            for (each in listOf(mine, theirs)) you.resolves(destroySpell, each)
            you.activates(eater)
            pending<SelectCardsDecision>().options.toSet() shouldBe setOf(mine.id, theirs.id)
            choose(mine)
            (mine.zone to theirs.zone) shouldBe (Zone.GRAVEYARD to Zone.EXILE)
            gained()
        }
        rule("111.7", "no token it exiled") {
            val eater = you.controls(maw)
            you.does(Effects.CreateToken(1, 1, creatureTypes = setOf("Bear")))
            you.resolves(destroySpell, you.tokens.single())
            illegal { you.activates(eater) }
        }
        rule("400.7", "none it exiled before it left and came back") {
            val eater = you.controls(maw)
            val eaten = opponent.controls(bear)
            you.resolves(destroySpell, eaten)
            you.does(eater) { Effects.Exile(it) then Effects.PutOntoBattlefieldUnderYourControl(it) }
            eater.onBattlefield shouldBe true
            illegal { feed(eater, eaten) }
        }
        rule("400.7", "a card that is exiled instead of going to the graveyard, but not a second time") {
            val eater = you.controls(maw)
            val eaten = opponent.controls(bear)
            you.resolves(destroySpell, eaten)
            you.controls(replacing(RedirectZoneChange(Zone.EXILE, EventPattern.ZoneChangeEvent(Filter.Any.ownedByOpponent(), to = Zone.GRAVEYARD), selfOnly = false)))
            feed(eater, eaten)
            eaten.zone shouldBe Zone.EXILE
            illegal { feed(eater, eaten) }
            gained()
        }
        rule("406.3", "a card it exiled face down, which everyone sees in the graveyard") {
            val (card, stray) = List(2) { opponent.hasInGraveyard(bear) }
            val vault = you.controls(artifact {
                activatedAbility {
                    cost = Costs.Free
                    val it = target(TargetFilter.CardInGraveyard)
                    effect = Effects.Pipeline { exile(gather(CardSource.Entity(it)), faceDown = FaceDownMode.HIDDEN, linkToSource = true) }
                }
                gainsLifeFor(Costs.PutFromExileIntoGraveyard(filter = Filter.Any.exiledWithSource()))
            })
            you.resolves(instant {
                val it = target(TargetFilter.CardInGraveyard)
                effect = Effects.Pipeline { exile(gather(CardSource.Entity(it)), faceDown = FaceDownMode.HIDDEN) }
            }, stray)
            illegal { you.activates(vault, index = 1) }
            you.activates(vault, card)
            resolve()
            opponent.sees(card) shouldBe false
            illegal { you.activates(vault, index = 1) { copy(costPayment = costs(exiling = listOf(stray))) } }
            you.activates(vault, index = 1) { copy(costPayment = costs(exiling = listOf(card))) }
            (card.zone to opponent.sees(card)) shouldBe (Zone.GRAVEYARD to true)
            gained()
        }
        for ((words, cost, pay) in listOf<Triple<String, AbilityCost, (Obj) -> AdditionalCostPayment>>(
            Triple("tapping", Costs.TapPermanents(1, Filter.Artifact.attachedToSource())) { costs(tapping = listOf(it)) },
            Triple("returning", Costs.ReturnToHand(Filter.Artifact.attachedToSource())) { costs(returning = listOf(it)) },
        )) fact("$words an artifact attached to it, and no other") {
            val bearer = you.controls(creature(1, 1) { gainsLifeFor(cost) })
            val (worn, loose) = List(2) { you.controls(equipment()) }
            illegal { you.activates(bearer) { copy(costPayment = pay(worn)) } }
            you.activates(worn, bearer)
            resolve()
            illegal { you.activates(bearer) { copy(costPayment = pay(loose)) } }
            you.activates(bearer) { copy(costPayment = pay(worn)) }
            (worn.isTapped || worn.zone == Zone.HAND) shouldBe true
            gained()
        }
    }

    section("When, how often and by whom") {
        fun limited(vararg limits: ActivationRestriction) = artifact {
            activatedAbility { cost = Costs.Free; restrictions = limits.toList(); effect = gainLife() }
        }
        fact("once, or twice, each turn") {
            val once = you.controls(limited(ActivationRestriction.OncePerTurn))
            you.activates(once)
            illegal { you.activates(once) }
            val twice = you.controls(limited(ActivationRestriction.MaxPerTurn(2)))
            repeat(2) { you.activates(twice) }
            illegal { you.activates(twice) }
            advanceToNextTurn()
            you.activates(once)
        }
        fact("only during your turn, a phase or a step") {
            val yours = you.controls(limited(ActivationRestriction.OnlyDuringYourTurn))
            val upkeep = you.controls(limited(ActivationRestriction.All(
                ActivationRestriction.OnlyDuringYourTurn, ActivationRestriction.DuringStep(Step.UPKEEP))))
            val combat = you.controls(limited(ActivationRestriction.DuringPhase(Phase.COMBAT)))
            val early = you.controls(limited(ActivationRestriction.BeforeStep(Step.DECLARE_ATTACKERS)))
            you.activates(yours)
            you.activates(early)
            illegal { you.activates(upkeep) }
            illegal { you.activates(combat) }
            attack(you.controls(creature(1, 1)))
            you.activates(combat)
            illegal { you.activates(early) }
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            illegal { you.activates(yours) }
            advanceTo(Step.UPKEEP, you)
            you.activates(upkeep)
        }
        fact("by any player") {
            opponent.activates(you.controls(limited(ActivationRestriction.AnyPlayerMay)))
            resolve()
            opponent.life shouldBe 21
        }
        fact("any player pays mana and sacrifices their own land to activate") {
            val source = opponent.controls(artifact {
                activatedAbility {
                    cost = Costs.Composite(Costs.Mana("{1}"), Costs.Sacrifice(Filter.Land))
                    restrictions = listOf(ActivationRestriction.AnyPlayerMay)
                    effect = gainLife()
                }
            })
            val theirs = opponent.controls(land())
            you.addMana("{1}")
            fun offered() = you.legalActions.any { it is ActivateAbility && it.sourceId == source.id }
            offered() shouldBe false
            val mine = you.controls(land())
            offered() shouldBe true
            you.activates(source) { copy(costPayment = costs(sacrificing = listOf(mine))) }
            resolve()
            mine.inGraveyard shouldBe true
            theirs.inGraveyard shouldBe false
            you.life shouldBe 21
        }
        fact("any player pays with their own cards or permanents, whatever the cost asks for") {
            fun shared(vararg costs: com.wingedsheep.sdk.scripting.AbilityCost) = opponent.controls(artifact {
                activatedAbility {
                    cost = if (costs.size == 1) costs.single() else Costs.Composite(*costs)
                    restrictions = listOf(ActivationRestriction.AnyPlayerMay)
                    effect = gainLife()
                }
            })
            fun offered(source: Obj) = you.legalActions.any { it is ActivateAbility && it.sourceId == source.id }
            opponent.holds(land())
            opponent.controls(creature(1, 1))
            val (discard, tap) = shared(Costs.Mana("{1}"), Costs.Discard()) to shared(Costs.TapPermanents(1, Filter.Creature))
            you.addMana("{1}")
            listOf(discard, tap).map(::offered) shouldBe listOf(false, false)
            val (card, creature) = you.holds(land()) to you.controls(creature(1, 1))
            listOf(discard, tap).map(::offered) shouldBe listOf(true, true)
            you.activates(discard) { copy(costPayment = costs(discarding = listOf(card))) }
            you.activates(tap) { copy(costPayment = costs(tapping = listOf(creature))) }
            resolve()
            listOf(you.life, you.floatingMana) shouldBe listOf(22, 0)
            (card.inGraveyard to creature.isTapped) shouldBe (true to true)
        }
        fact("a shared mana ability spends the source's counters for the active player before their end step") {
            val source = opponent.controls(artifact {
                activatedAbility {
                    cost = Costs.RemoveCounterFromSelf(CounterType.CHARGE)
                    manaAbility = true
                    effect = Effects.AddColorlessMana(1)
                    restrictions = listOf(
                        ActivationRestriction.AnyPlayerMay,
                        ActivationRestriction.OnlyDuringYourTurn,
                        ActivationRestriction.BeforeStep(Step.END)
                    )
                }
                activatedAbility { cost = Costs.Tap; manaAbility = true; effect = Effects.AddMana(Color.RED, 1) }
            }).withCounters(CounterType.CHARGE, 2)
            you.legalActions.filterIsInstance<ActivateAbility>().count { it.sourceId == source.id } shouldBe 1
            you.activates(source)
            (you.pool.colorless to opponent.floatingMana) shouldBe (1 to 0)
            source.counters(CounterType.CHARGE) shouldBe 1
            illegal { opponent.activates(source) }
            advanceTo(Step.END, you)
            illegal { you.activates(source) }
            advanceTo(Step.UPKEEP, opponent)
            opponent.activates(source)
            opponent.pool.colorless shouldBe 1
            source.counters(CounterType.CHARGE) shouldBe 0
            illegal { opponent.activates(source) }
        }
        fact("by any player, for their own life") {
            val dungeon = you.controls(artifact {
                activatedAbility { cost = Costs.PayLife(5); restrictions = listOf(ActivationRestriction.AnyPlayerMay); effect = Effects.Destroy(EffectTarget.Self) }
            })
            opponent.activates(dungeon)
            resolve()
            (opponent.life to dungeon.inGraveyard) shouldBe (15 to true)
        }
        fact("only if you have controlled it since your most recent turn") {
            val fresh = you.resolves(limited(ActivationRestriction.ControlledSinceYourMostRecentTurn))
            illegal { you.activates(fresh) }
            advanceTo(Step.UPKEEP, opponent)
            advanceTo(Step.PRECOMBAT_MAIN, you)
            you.activates(fresh)
        }
        fact("revealing the player you secretly chose") {
            val leonin = you.controls(artifact {
                activatedAbility { cost = Costs.Free; effect = Effects.ChooseOpponent(secret = true) }
                gainsLifeFor(Costs.RevealChosenOpponent)
            })
            illegal { you.activates(leonin, index = 1) }
            you.activates(leonin)
            resolve()
            you.activates(leonin, index = 1)
            gained()
        }
    }

    section("Loyalty") {
        rule("606.3", "one loyalty ability per planeswalker each turn, at sorcery speed") {
            val jace = you.controls(planeswalker(3) {
                loyaltyAbility(+1) { effect = gainLife() }
                loyaltyAbilityX { effect = Effects.GainLife(DynamicAmounts.xValue()) }
            })
            you.activates(jace)
            jace.counters(CounterType.LOYALTY) shouldBe 4
            resolve()
            illegal { you.activates(jace, index = 1, x = 1) }
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            illegal { you.activates(jace) }
            advanceTo(Step.PRECOMBAT_MAIN, you)
            you.activates(jace, index = 1, x = 3)
            jace.counters(CounterType.LOYALTY) shouldBe 1
            gained(4)
        }
    }
})
