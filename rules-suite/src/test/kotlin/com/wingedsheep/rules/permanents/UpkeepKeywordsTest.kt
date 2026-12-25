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
import io.kotest.matchers.string.shouldContain

/** Keywords that count turns: the permanent must be paid for, or runs out. */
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
