package com.wingedsheep.rules.casting

import com.wingedsheep.engine.core.*
import com.wingedsheep.engine.core.AlternativeCostType.*
import com.wingedsheep.rules.support.*
import com.wingedsheep.sdk.core.*
import com.wingedsheep.sdk.dsl.*
import com.wingedsheep.sdk.model.*
import com.wingedsheep.sdk.scripting.*
import com.wingedsheep.sdk.scripting.filters.unified.*
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import io.kotest.matchers.shouldBe

/** Keywords that set a card aside in exile to be cast later, or cast it from there. */
class ExileCastingTest : RulesTest({

    keyword(Keyword.FORETELL) {
        rule("702.143a", "exiles the card face down for {2}, to be cast for its foretell cost on a later turn") {
            val saga = you.holds(sorcery("{5}", text = { keywordAbility(KeywordAbility.foretell("{1}")) }) { effect = gainLife() })
            you.takes("{2}") { ForetellCard(it, saga.id, PaymentStrategy.FromPool) }
            saga.zone shouldBe Zone.EXILE
            illegal { you.casts(saga, paying = "{1}") }
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            advanceTo(Step.PRECOMBAT_MAIN, you)
            you.casts(saga, paying = "{1}")
            resolve()
            you.life shouldBe 21
        }
    }

    keyword(Keyword.PLOT) {
        rule("702.170d", "may be cast for free on a later turn, at sorcery speed") {
            val bandit = you.holds(creature(3, 3, cost = "{5}") { keywordAbility(KeywordAbility.plot("{1}")) })
            you.takes("{1}") { PlotCard(it, bandit.id, PaymentStrategy.FromPool) }
            illegal { you.casts(bandit, paying = "{0}") }
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            illegal { you.casts(bandit, paying = "{0}") }
            advanceTo(Step.PRECOMBAT_MAIN, you)
            you.casts(bandit, paying = "{0}")
            resolve()
            bandit.onBattlefield shouldBe true
        }
        rule("400.7", "having been plotted doesn't make a later cast from the library free") {
            val bandit = you.holds(creature(3, 3, cost = "{5}") { keywordAbility(KeywordAbility.plot("{1}")) })
            you.takes("{1}") { PlotCard(it, bandit.id, PaymentStrategy.FromPool) }
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            advanceTo(Step.PRECOMBAT_MAIN, you)
            you.resolves(bandit, paying = "{0}")
            you.does(bandit) { Effects.PutOnTopOfLibrary(it) }
            you.controls(static(PlayFromTopWithAlternativeCost(
                withoutPayingManaCost = true,
                additionalCost = Costs.additional.PayLifeEqualToManaValueOfSpell,
            )))
            you.casts(bandit, paying = "{0}")
            you.life shouldBe 15
        }
    }

    keyword(Keyword.SUSPEND) {
        rule("702.62a", "is cast free when its last time counter is removed, and a creature has haste") {
            val rift = you.holds(creature(4, 4, cost = "{5}") { keywordAbility(KeywordAbility.suspend("{1}", 1)) })
            you.takes("{1}") { SuspendCardFromHand(it, rift.id, PaymentStrategy.FromPool) }
            rift.counters(CounterType.TIME) shouldBe 1
            advanceTo(Step.UPKEEP, opponent)
            advanceTo(Step.UPKEEP, you)
            resolve()
            if (decision is YesNoDecision) yes()
            resolve()
            rift.onBattlefield shouldBe true
            attack(rift)
        }
        rule("107.3d", "X is chosen as it is suspended, and is its number of time counters") {
            val chronicler = you.holds(creature(1, 1, cost = "{6}") {
                keywordAbility(KeywordAbility.Suspend(ManaCost.parse("{X}{W}"), timeCounters = null, minimumXValue = 1))
            })
            repeat(4) { you.controls(land("Basic Land — Plains")) }
            you.takes { SuspendCardFromHand(it, chronicler.id, PaymentStrategy.AutoPay) }
            chooseNumber(2)
            chronicler.counters(CounterType.TIME) shouldBe 2
            you.battlefield.count { it.isTapped } shouldBe 3
        }
    }

    section("Exiled with time counters") {
        rule("702.62b", "by its own text, a spell with suspend is suspended") {
            val spell = you.resolves(sorcery("{5}", text = { keywordAbility(KeywordAbility.suspend("{1}", 4)) }) { effect = gainLife(); selfExile(timeCounters = 1) })
            (spell.zone to spell.counters(CounterType.TIME)) shouldBe (Zone.EXILE to 1)
            advanceTo(Step.UPKEEP, opponent)
            advanceTo(Step.UPKEEP, you)
            resolve()
            if (decision is YesNoDecision) yes()
            resolve()
            you.life shouldBe 22
        }
    }

    keyword(Keyword.REBOUND) {
        rule("702.88a", "is exiled as it resolves and cast free at your next upkeep") {
            val spell = you.resolves(sorcery("{5}", text = { keywords(Keyword.REBOUND) }) { effect = gainLife() })
            spell.zone shouldBe Zone.EXILE
            advanceTo(Step.UPKEEP, opponent)
            advanceTo(Step.UPKEEP, you)
            resolve()
            yes()
            resolve()
            you.life shouldBe 22
            spell.inGraveyard shouldBe true
        }
        rule("702.88a", "does nothing if the spell was countered") {
            val spell = you.casts(sorcery("{0}", text = { keywords(Keyword.REBOUND) }) { effect = gainLife() })
            opponent.resolves(counterSpell, spell)
            spell.inGraveyard shouldBe true
        }
    }

    keyword(Keyword.CIPHER) {
        rule("702.99a", "encodes on a creature, whose combat damage to a player casts a copy") {
            val rogue = you.controls(creature(1, 1))
            val code = you.resolves(sorcery("{5}", text = { keywords(Keyword.CIPHER) }) { effect = gainLife() })
            choose(rogue)
            code.zone shouldBe Zone.EXILE
            attack(rogue)
            advanceTo(Step.COMBAT_DAMAGE)
            resolve()
            yes()
            resolve()
            you.life shouldBe 22
        }
    }

    keyword(Keyword.HIDEAWAY) {
        rule("702.75a", "exiles one of the top N cards face down for its own ability to play") {
            val prize = you.hasOnTopOfLibrary(spellCard)
            val nook = you.holds(artifact {
                keywordAbility(KeywordAbility.hideaway(4))
                triggeredAbility {
                    trigger = Triggers.self.enters()
                    effect = Effects.Pipeline {
                        val top = gather(com.wingedsheep.sdk.scripting.effects.CardSource.TopOfLibrary(DynamicAmounts.fixed(4)))
                        val (hidden, rest) = chooseExactlySplit(1, from = top)
                        exile(hidden, faceDown = com.wingedsheep.sdk.scripting.effects.FaceDownMode.HIDDEN, linkToSource = true)
                        toLibraryBottom(rest, order = com.wingedsheep.sdk.scripting.effects.CardOrder.Random)
                    }
                }
                activatedAbility {
                    cost = Costs.Tap
                    effect = Effects.Pipeline {
                        val hidden = gather(com.wingedsheep.sdk.scripting.effects.CardSource.FromLinkedExile())
                        run(Effects.PlayFromCollectionWithoutPayingCost(hidden))
                    }
                }
            })
            you.casts(nook)
            resolve()
            choose(prize)
            prize.zone shouldBe Zone.EXILE
            you.activates(nook)
            resolve()
            if (decision is YesNoDecision) yes()
            resolve()
            you.life shouldBe 21
        }
    }

    keyword(Keyword.CASCADE) {
        rule("702.85a", "exiles until a cheaper nonland card, which is cast free before the spell resolves") {
            val hit = you.hasOnTopOfLibrary(instant("{2}") { effect = gainLife() })
            val tooBig = you.hasOnTopOfLibrary(instant("{3}") { effect = gainLife(10) })
            val elf = you.casts(creature(3, 3, Keyword.CASCADE, cost = "{3}") {
                triggeredAbility { trigger = Triggers.self.isCast(); effect = Effects.Cascade }
            })
            resolveTop()
            yes()
            you.life shouldBe 20
            resolveTop()
            you.life shouldBe 21
            elf.zone shouldBe Zone.STACK
            hit.inGraveyard shouldBe true
            tooBig.zone shouldBe Zone.LIBRARY
        }
        rule("702.85c", "each instance triggers separately") {
            repeat(2) { you.hasOnTopOfLibrary(instant("{1}") { effect = gainLife() }) }
            you.casts(creature(3, 3, Keyword.CASCADE, cost = "{3}") {
                repeat(2) { triggeredAbility { trigger = Triggers.self.isCast(); effect = Effects.Cascade } }
            })
            repeat(2) {
                resolve()
                yes()
            }
            resolve()
            you.life shouldBe 22
        }
    }

    keyword("Discover") {
        rule("701.57a", "casts the card found, or puts it into your hand") {
            val hit = you.hasOnTopOfLibrary(instant("{3}") { effect = gainLife() })
            you.resolves(spell(Effects.Discover(3)))
            no()
            hit.zone shouldBe Zone.HAND
        }
    }

    keyword(Keyword.PARADIGM) {
        rule("702.192a", "is exiled, and a copy may be cast free at each of your precombat main phases") {
            val lesson = you.resolves(sorcery("{5}") { effect = gainLife(); paradigm() })
            lesson.zone shouldBe Zone.EXILE
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            repeat(2) { turn ->
                advanceTo(Step.PRECOMBAT_MAIN, you)
                resolve()
                yes()
                resolve()
                you.life shouldBe 22 + turn
                advanceTo(Step.PRECOMBAT_MAIN, opponent)
            }
        }
    }

    keyword(Keyword.PREPARED) {
        rule("723.3a", "offers its spell for as long as it is prepared, once") {
            val student = you.resolves(creature(2, 2, Keyword.PREPARED, cost = "{1}") {
                prepare("Prepared Spell") {
                    manaCost = "{2}"
                    typeLine = "Sorcery"
                    spell { effect = gainLife() }
                }
            })
            val copy = you.exile.single()
            you.casts(copy, paying = "{2}") { copy(faceIndex = 0) }
            resolve()
            you.life shouldBe 21
            student.onBattlefield shouldBe true
            you.exile shouldBe emptyList()
        }
    }
}) {
    companion object {
        private val spellCard = sorcery("{5}") { effect = gainLife() }
    }
}
