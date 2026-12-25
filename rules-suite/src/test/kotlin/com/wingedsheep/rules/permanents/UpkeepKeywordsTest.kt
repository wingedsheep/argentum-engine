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
