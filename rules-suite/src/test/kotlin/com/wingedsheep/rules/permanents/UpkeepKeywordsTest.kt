package com.wingedsheep.rules.permanents

import com.wingedsheep.engine.core.*
import com.wingedsheep.rules.support.*
import com.wingedsheep.sdk.core.*
import com.wingedsheep.sdk.dsl.*
import com.wingedsheep.sdk.model.*
import com.wingedsheep.sdk.scripting.*
import com.wingedsheep.sdk.scripting.conditions.*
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
import io.kotest.matchers.string.shouldContain

/** Keywords that count turns, where the permanent must be paid for or runs out, and forecast, used only in your upkeep. */
class UpkeepKeywordsTest : RulesTest({

    fun Game.myNextUpkeep() {
        advanceTo(Step.UPKEEP, opponent)
        advanceTo(Step.UPKEEP, you)
        resolve()
    }

    keyword(Keyword.VANISHING) {
        rule("702.63a", "is sacrificed when the last counter is removed") {
            val wurm = you.resolves(creature(5, 5) { keywordAbility(KeywordAbility.vanishing(2)) })
            myNextUpkeep()
            wurm.counters(CounterType.TIME) shouldBe 1
            myNextUpkeep()
            wurm.inGraveyard shouldBe true
        }
    }

    keyword(Keyword.FADING) {
        rule("702.32a", "is sacrificed when there is no counter left to remove") {
            val blastoderm = you.resolves(creature(5, 5) { keywordAbility(KeywordAbility.fading(1)) })
            blastoderm.counters(CounterType.FADE) shouldBe 1
            myNextUpkeep()
            (blastoderm.counters(CounterType.FADE) to blastoderm.onBattlefield) shouldBe (0 to true)
            myNextUpkeep()
            blastoderm.inGraveyard shouldBe true
        }
    }

    keyword(Keyword.CUMULATIVE_UPKEEP) {
        rule("702.24a", "costs one more each upkeep, or is sacrificed") {
            val halls = you.controls(enchantment { cumulativeUpkeep(ManaCost.parse("{1}")) })
            advanceTo(Step.UPKEEP, opponent)
            advanceTo(Step.UPKEEP, you)
            you.addMana("{1}")
            resolve()
            if (decision is YesNoDecision) yes() else pay()
            resolve()
            halls.onBattlefield shouldBe true
            advanceTo(Step.UPKEEP, opponent)
            advanceTo(Step.UPKEEP, you)
            you.addMana("{1}")
            resolve()
            no()
            halls.counters(CounterType.AGE) shouldBe 0
            halls.inGraveyard shouldBe true
        }

        /** The upkeep trigger resolves with [age] counters on the permanent, the new one included. */
        fun Game.upkeepWithAge(cost: String, age: Int, costText: String = cost): Obj {
            val permanent = you.controls(enchantment { cumulativeUpkeep(ManaCost.parse(cost), costText) })
            if (age > 1) permanent.withCounters(CounterType.AGE, age - 1)
            myNextUpkeep()
            return permanent
        }

        rule("107.4h", "{S} can't be paid by a nonsnow land") {
            repeat(3) { you.controls(land("Basic Land — Plains")) }
            upkeepWithAge("{S}", age = 1).inGraveyard shouldBe true
        }
        rule("702.24a", "{S} is paid by one snow source for each age counter") {
            val snow = List(3) { you.controls(land("Basic Snow Land — Plains")) }
            val plain = you.controls(land("Basic Land — Plains"))
            val permanent = upkeepWithAge("{S}", age = 3)
            yes()
            permanent.onBattlefield shouldBe true
            snow.all { it.isTapped } shouldBe true
            plain.isTapped shouldBe false
        }
        rule("702.24a", "is sacrificed with too few snow sources, and none of them is tapped") {
            val snow = List(2) { you.controls(land("Basic Snow Land — Plains")) }
            you.controls(land("Basic Land — Plains"))
            upkeepWithAge("{S}", age = 3).inGraveyard shouldBe true
            snow.none { it.isTapped } shouldBe true
        }
        rule("702.24a", "floating snow mana and a snow land pay {S}{S} together") {
            val first = you.controls(land("Basic Snow Land — Plains"))
            val permanent = you.controls(enchantment { cumulativeUpkeep(ManaCost.parse("{S}")) })
            permanent.withCounters(CounterType.AGE, 1)
            advanceTo(Step.UPKEEP, opponent)
            advanceTo(Step.UPKEEP, you)
            val second = you.controls(land("Basic Snow Land — Island"))
            you.activates(first)
            resolve()
            yes()
            permanent.onBattlefield shouldBe true
            (second.isTapped to you.floatingMana) shouldBe (true to 0)
        }
        rule("107.4h", "a snow Aura's additional mana pays for a second age counter") {
            val snow = you.controls(land("Basic Snow Land — Plains"))
            you.casts(permanent("Snow Enchantment — Aura") {
                auraTarget = TargetObject(filter = TargetFilter.Land)
                staticAbility { ability = AdditionalManaOnTap(amount = DynamicAmount.Fixed(1), anyColor = true) }
            }, snow)
            resolve()
            val permanent = upkeepWithAge("{S}", age = 2)
            yes()
            (permanent.onBattlefield to snow.isTapped) shouldBe (true to true)
        }
        rule("702.24a", "an Aura's additional mana pays for a second age counter") {
            val forest = you.controls(land("Basic Land — Forest"))
            you.casts(aura(enchants = TargetFilter.Land) {
                staticAbility { ability = AdditionalManaOnTap(color = Color.GREEN, amount = DynamicAmount.Fixed(1)) }
            }, forest)
            resolve()
            val permanent = upkeepWithAge("{G}", age = 2)
            yes()
            (permanent.onBattlefield to forest.isTapped) shouldBe (true to true)
        }
        rule("702.24a", "an Aura's additional mana of any color pays for a second age counter") {
            val forest = you.controls(land("Basic Land — Forest"))
            you.resolves(aura(enchants = TargetFilter.Land) {
                staticAbility { ability = AdditionalManaOnTap(amount = DynamicAmount.Fixed(1), anyColor = true) }
            }, forest)
            val permanent = upkeepWithAge("{G/W}", age = 2, costText = "{G} or {W}")
            yes()
            (permanent.onBattlefield to forest.isTapped) shouldBe (true to true)
        }
        rule("106.4", "mana beyond the cost stays in the pool, and is still snow") {
            you.controls(land("Snow Land") {
                activatedAbility {
                    cost = Costs.Tap
                    effect = Effects.AddMana(Color.GREEN, 2)
                    manaAbility = true
                }
            })
            val permanent = upkeepWithAge("{S}", age = 1)
            yes()
            (permanent.onBattlefield to you.floatingMana) shouldBe (true to 1)
            you.pool.snowTotal shouldBe 1
        }
        rule("702.24a", "one land that makes two mana pays for two age counters") {
            val garden = you.controls(land {
                activatedAbility {
                    cost = Costs.Tap
                    effect = Effects.AddMana(Color.GREEN, 2)
                    manaAbility = true
                }
            })
            val permanent = upkeepWithAge("{G}", age = 2)
            yes()
            (permanent.onBattlefield to garden.isTapped) shouldBe (true to true)
        }
        rule("702.24a", "a choice of two colors is made separately for each age counter") {
            val plains = you.controls(land("Basic Land — Plains"))
            val island = you.controls(land("Basic Land — Island"))
            val permanent = upkeepWithAge("{W/U}", age = 2, costText = "{W} or {U}")
            pending<YesNoDecision>().prompt shouldContain "{W} or {U} for each age counter"
            yes()
            permanent.onBattlefield shouldBe true
            (plains.isTapped to island.isTapped) shouldBe (true to true)
        }
        rule("702.24a", "a choice of two colors can't be paid with a third") {
            val plains = you.controls(land("Basic Land — Plains"))
            you.controls(land("Basic Land — Swamp"))
            upkeepWithAge("{W/U}", age = 2, costText = "{W} or {U}").inGraveyard shouldBe true
            plains.isTapped shouldBe false
        }

        val youPay = Triggers.self.keywordCostPaid(Keyword.CUMULATIVE_UPKEEP, by = Player.You)
        fun Game.timesPaid() = you.counters(CounterType.ENERGY) to opponent.counters(CounterType.ENERGY)

        rule("702.24a", "paying mana for three age counters is paying the upkeep once") {
            repeat(3) { you.controls(land("Basic Land — Forest")) }
            val permanent = you.controls(enchantment { cumulativeUpkeep(ManaCost.parse("{1}")); countsEach(youPay) })
            permanent.withCounters(CounterType.AGE, 2)
            myNextUpkeep()
            yes()
            resolve()
            (permanent.counters(CounterType.AGE) to timesPaid()) shouldBe (3 to (1 to 0))
        }
        rule("702.24a", "paying life for two age counters is paying the upkeep once") {
            val permanent = you.controls(enchantment { cumulativeUpkeepLife(life = 2); countsEach(youPay) })
            permanent.withCounters(CounterType.AGE, 1)
            myNextUpkeep()
            yes()
            resolve()
            (you.life to timesPaid()) shouldBe (16 to (1 to 0))
        }
        rule("702.24a", "a payoff reads the colors of the mana that paid it, which the payer picks") {
            val swamps = List(2) { you.controls(land("Basic Land — Swamp")) }
            val island = you.controls(land("Basic Land — Island"))
            val permanent = you.controls(enchantment {
                cumulativeUpkeep(ManaCost.parse("{1}"), rewardedColors = setOf(Color.BLACK))
                triggeredAbility {
                    trigger = youPay
                    effect = Effects.GainLife(DynamicAmounts.manaOfColorSpent(Color.BLACK, ManaPayment.KEYWORD_COST))
                }
            })
            permanent.withCounters(CounterType.AGE, 1)
            myNextUpkeep()
            yes()
            payWith(swamps[0], island)
            resolve()
            (you.life to swamps[1].isTapped) shouldBe (21 to false)
        }
        fact("auto-pay can use an unrestricted copy of a rewarded color for cumulative upkeep") {
            val land = you.controls(land {
                activatedAbility { cost = Costs.Tap; effect = Effects.AddColorlessMana(1); manaAbility = true }
                activatedAbility {
                    cost = Costs.Tap
                    effect = Effects.AddManaOfChoice(restriction = ManaRestriction.CreatureSpellsOnly)
                    manaAbility = true
                }
            })
            you.controls(static(AdditionalManaOnSourceTap(GameObjectFilter.Land.youControl())))
            you.controls(enchantment {
                cumulativeUpkeep(ManaCost.parse("{1}"), rewardedColors = setOf(Color.BLACK))
                triggeredAbility {
                    trigger = youPay
                    effect = Effects.GainLife(DynamicAmounts.manaOfColorSpent(Color.BLACK, ManaPayment.KEYWORD_COST))
                }
            })
            myNextUpkeep()
            yes()
            pay()
            resolve()
            you.life shouldBe 21
            val left = you.pool.restrictedMana.single()
            left.source?.sourceId shouldBe land.id
            left.color shouldBe Color.BLACK
            left.restriction shouldBe ManaRestriction.CreatureSpellsOnly
        }
        /** "Cumulative upkeep—Sacrifice a creature." The payer chooses which, so paying takes a second decision. */
        fun sacrificeUpkeep() = enchantment {
            cumulativeUpkeepSacrifice(GameObjectFilter.Creature, "Sacrifice a creature")
            countsEach(youPay)
        }
        rule("702.24a", "sacrificing two creatures for two age counters is paying the upkeep once") {
            val bears = List(3) { you.controls(creature(2, 2)) }
            val permanent = you.controls(sacrificeUpkeep()).withCounters(CounterType.AGE, 1)
            myNextUpkeep()
            yes()
            timesPaid() shouldBe (0 to 0)
            choose(bears[0], bears[1])
            resolve()
            (bears.count { it.onBattlefield } to timesPaid()) shouldBe (1 to (1 to 0))
        }
        rule("702.24a", "a creature that can't be sacrificed doesn't count towards affording two sacrifices") {
            val bear = you.controls(creature(2, 2))
            val safe = you.controls(creature(2, 2) { flags(AbilityFlag.CANT_BE_SACRIFICED) })
            val permanent = you.controls(sacrificeUpkeep()).withCounters(CounterType.AGE, 1)
            myNextUpkeep()
            resolve()
            listOf(bear, safe, permanent).map { it.onBattlefield } shouldBe listOf(true, true, false)
            timesPaid() shouldBe (0 to 0)
        }
        fun discardUpkeep() = enchantment {
            val age = DynamicAmounts.countersOnSelf(CounterType.AGE)
            cumulativeUpkeep(
                cost = Effects.Discard(age),
                costText = "Discard a card",
                canPay = Conditions.CompareAmounts(DynamicAmounts.cardsInYourHand(), ComparisonOperator.GTE, age),
            )
            countsEach(youPay)
        }
        rule("702.24a", "discarding two chosen cards for two age counters is paying the upkeep once") {
            val permanent = you.controls(discardUpkeep()).withCounters(CounterType.AGE, 1)
            advanceTo(Step.UPKEEP, opponent)
            you.hand.forEach { it.putInto(Zone.EXILE) }
            val cards = List(3) { you.holds(land()) }
            advanceTo(Step.UPKEEP, you)
            resolve()
            yes()
            choose(cards[0], cards[2])
            resolve()
            (cards.map { it.inGraveyard } to permanent.onBattlefield) shouldBe (listOf(true, false, true) to true)
            timesPaid() shouldBe (1 to 0)
        }
        rule("702.24a", "with too few cards to discard it is sacrificed, nothing is discarded and nothing was paid") {
            val permanent = you.controls(discardUpkeep()).withCounters(CounterType.AGE, 1)
            advanceTo(Step.UPKEEP, opponent)
            you.hand.forEach { it.putInto(Zone.EXILE) }
            val card = you.holds(land())
            advanceTo(Step.UPKEEP, you)
            resolve()
            (permanent.inGraveyard to card.zone) shouldBe (true to Zone.HAND)
            timesPaid() shouldBe (0 to 0)
        }
        rule("702.24a", "declining isn't paying, whatever the cost") {
            you.controls(land("Basic Land — Forest"))
            you.controls(creature(2, 2))
            val declined = listOf(
                you.controls(enchantment { cumulativeUpkeep(ManaCost.parse("{1}")); countsEach(youPay) }),
                you.controls(enchantment { cumulativeUpkeepLife(life = 2); countsEach(youPay) }),
                you.controls(sacrificeUpkeep()),
            )
            advanceTo(Step.UPKEEP, opponent)
            advanceTo(Step.UPKEEP, you)
            repeat(3) { resolve(); no() }
            resolve()
            (declined.count { it.inGraveyard } to timesPaid()) shouldBe (3 to (0 to 0))
        }
        rule("702.24a", "an upkeep that can't be paid wasn't paid") {
            val unaffordable = listOf(
                you.controls(enchantment { cumulativeUpkeep(ManaCost.parse("{1}")); countsEach(youPay) }),
                you.controls(enchantment { cumulativeUpkeepLife(life = 21); countsEach(youPay) }),
                you.controls(sacrificeUpkeep()),
            )
            advanceTo(Step.UPKEEP, opponent)
            advanceTo(Step.UPKEEP, you)
            resolve()
            (unaffordable.count { it.inGraveyard } to timesPaid()) shouldBe (3 to (0 to 0))
        }
        rule("702.24a", "paying another permanent's upkeep isn't paying this one's") {
            you.controls(enchantment { countsEach(youPay) })
            opponent.controls(enchantment { countsEach(youPay) })
            val other = you.controls(enchantment { cumulativeUpkeepLife(life = 1) })
            myNextUpkeep()
            yes()
            resolve()
            (other.onBattlefield to timesPaid()) shouldBe (true to (0 to 0))
        }
        rule("702.24a", "the trigger's controller pays, so nobody's \"you pay\" triggers after losing the permanent") {
            val permanent = you.controls(enchantment { cumulativeUpkeepLife(life = 1); countsEach(youPay) })
            advanceTo(Step.UPKEEP, opponent)
            advanceTo(Step.UPKEEP, you)
            opponent.does(permanent) { Effects.GainControl(it) }
            resolve()
            decision!!.playerId shouldBe you.id
            yes()
            resolve()
            (you.life to permanent.controller) shouldBe (19 to opponent)
            timesPaid() shouldBe (0 to 0)
        }
        rule("608.2h", "a payoff counting age counters uses the last ones the permanent had") {
            val two = you.hasOnTopOfLibrary(creature(2, 2, cost = "{2}"))
            you.hasOnTopOfLibrary(creature(1, 1, cost = "{1}"))
            val permanent = you.controls(enchantment {
                cumulativeUpkeepLife(life = 1)
                triggeredAbility {
                    trigger = youPay
                    effect = Effects.May(Patterns.Library.searchLibrary(
                        GameObjectFilter.Creature.manaValueEqualsDynamic(DynamicAmounts.countersOnSelf(CounterType.AGE)),
                        destination = SearchDestination.BATTLEFIELD
                    ))
                }
            }).withCounters(CounterType.AGE, 1)
            myNextUpkeep()
            yes()
            opponent.does(permanent) { Effects.Destroy(it) }
            permanent.inGraveyard shouldBe true
            resolve()
            yes()
            pending<SelectCardsDecision>().options shouldBe listOf(two.id)
            choose(two)
            two.onBattlefield shouldBe true
        }
    }

    keyword(Keyword.ECHO) {
        rule("702.30a", "is paid once, at the first upkeep, or it is sacrificed") {
            val paid = you.resolves(creature(2, 1) { echo(ManaCost.parse("{2}")) })
            advanceTo(Step.UPKEEP, opponent)
            advanceTo(Step.UPKEEP, you)
            you.addMana("{2}")
            resolve()
            if (decision is YesNoDecision) yes() else pay()
            resolve()
            you.floatingMana shouldBe 0
            val unpaid = opponent.controls(creature(2, 1) { echo(ManaCost.parse("{2}")) })
            advanceTo(Step.UPKEEP, opponent)
            resolve()
            no()
            unpaid.inGraveyard shouldBe true
            advanceTo(Step.UPKEEP, you)
            resolve()
            paid.onBattlefield shouldBe true
        }
        rule("701.21a", "can't sacrifice it once someone else controls it") {
            val goblin = you.resolves(creature(2, 1) { echo(ManaCost.parse("{2}")) })
            advanceTo(Step.UPKEEP, opponent)
            advanceTo(Step.UPKEEP, you)
            opponent.does(goblin) { Effects.GainControl(it) }
            resolve()
            (goblin.controller to goblin.onBattlefield) shouldBe (opponent to true)
        }
    }

    keyword(Keyword.FORECAST) {
        /** An instant you may cast for {0}, or forecast for {1} to gain 1 life. */
        val card = instant(text = { forecast("{1}") { effect = gainLife() } }) { effect = gainLife(10) }

        rule("702.57a", "is activated from your hand, where the card stays") {
            val inPlay = you.controls(artifact { forecast("{1}") { effect = gainLife() } })
            val forecast = you.holds(card)
            advanceTo(Step.UPKEEP, you)
            illegal { you.activates(inPlay, paying = "{1}") }
            illegal { you.activates(forecast) }
            you.activates(forecast, paying = "{1}")
            resolve()
            (you.life to forecast.zone) shouldBe (21 to Zone.HAND)
        }
        rule("702.57b", "only in the upkeep of the card's owner, and once each turn") {
            val forecast = you.holds(card)
            illegal { you.activates(forecast, paying = "{1}") }
            advanceTo(Step.UPKEEP, opponent)
            illegal { you.activates(forecast, paying = "{1}") }
            advanceTo(Step.UPKEEP, you)
            you.does(Effects.AddAdditionalUpkeepSteps(1, afterThisStep = true))
            you.activates(forecast, paying = "{1}")
            illegal { you.activates(forecast, paying = "{1}") }
            resolve()
            pass()
            pass()
            step shouldBe Step.UPKEEP
            illegal { you.activates(forecast, paying = "{1}") }
            advanceTo(Step.DRAW, you)
            illegal { you.activates(forecast, paying = "{1}") }
            advanceTo(Step.UPKEEP, opponent)
            advanceTo(Step.UPKEEP, you)
            you.activates(forecast, paying = "{1}")
        }
        rule("702.57b", "stays revealed until a step that isn't an upkeep begins") {
            val forecast = you.holds(card)
            advanceTo(Step.UPKEEP, you)
            you.does(Effects.AddAdditionalUpkeepSteps(1, afterThisStep = true))
            opponent.sees(forecast) shouldBe false
            you.activates(forecast, paying = "{1}")
            opponent.sees(forecast) shouldBe true
            resolve()
            opponent.sees(forecast) shouldBe true
            pass()
            pass()
            (step to opponent.sees(forecast)) shouldBe (Step.UPKEEP to true)
            advanceTo(Step.DRAW, you)
            opponent.sees(forecast) shouldBe false
        }
        rule("702.57b", "stays revealed even as another card of that name is played") {
            val forecast = you.holds(card)
            val other = you.holds(card)
            advanceTo(Step.UPKEEP, you)
            you.activates(forecast, paying = "{1}")
            you.casts(other)
            resolve()
            opponent.sees(forecast) shouldBe true
        }
        rule("702.57b", "ends with the card leaving your hand, and what comes back is a new object") {
            val forecast = you.holds(card)
            advanceTo(Step.UPKEEP, you)
            you.activates(forecast, paying = "{1}")
            you.does(forecast) { Effects.PutOnTopOfLibrary(it) }
            you.does(Effects.DrawCards(1))
            (forecast.zone to opponent.sees(forecast)) shouldBe (Zone.HAND to false)
            you.activates(forecast, paying = "{1}")
            opponent.sees(forecast) shouldBe true
            resolve()
            you.life shouldBe 22
        }
        fact("leaves a card the opponent already knew known afterwards") {
            val bear = you.controls(creature(1, 1) { forecast("{1}") { effect = gainLife() } })
            you.does(bear) { Effects.ReturnToHand(it) }
            advanceTo(Step.UPKEEP, you)
            you.activates(bear, paying = "{1}")
            resolve()
            advanceTo(Step.DRAW, you)
            opponent.sees(bear) shouldBe true
        }
        fact("costs something other than mana") {
            val forecast = you.holds(artifact { forecast(Costs.PayLife(2)) { effect = gainLife(5) } })
            advanceTo(Step.UPKEEP, you)
            you.activates(forecast)
            resolve()
            you.life shouldBe 23
        }
    }

    keyword(Keyword.LEVEL_UP) {
        rule("702.87a", "gains level counters at sorcery speed, and the stats of its level") {
            val escort = you.controls(creature(1, 1) {
                levelUp("{2}")
                levelStriation(1, 2, power = 2, toughness = 2)
                levelStriation(3, power = 5, toughness = 5) { keywords(Keyword.FIRST_STRIKE) }
            })
            val stats = List(3) {
                you.activates(escort, paying = "{2}")
                resolve()
                escort.stats
            }
            stats shouldBe listOf(2 to 2, 2 to 2, 5 to 5)
            (escort has Keyword.FIRST_STRIKE) shouldBe true
            advanceTo(Step.UPKEEP, opponent)
            illegal { you.activates(escort, paying = "{2}") }
        }
    }

    keyword(Keyword.READ_AHEAD) {
        rule("702.155b", "starts on the chosen chapter, skipping the ones before") {
            val saga = you.casts(permanent("Enchantment — Saga") {
                readAhead(3)
                sagaChapter(1) { effect = gainLife(1) }
                sagaChapter(2) { effect = gainLife(10) }
                sagaChapter(3) { effect = gainLife(100) }
            })
            resolve()
            chooseNumber(2)
            resolve()
            you.life shouldBe 30
            saga.counters(CounterType.LORE) shouldBe 2
        }
    }
})
