package com.wingedsheep.rules.game

import com.wingedsheep.engine.core.*
import com.wingedsheep.rules.support.*
import com.wingedsheep.rules.support.Target as Aim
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
import com.wingedsheep.sdk.core.Format
import com.wingedsheep.sdk.scripting.GameObjectFilter as Filter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter as Group
import com.wingedsheep.sdk.scripting.values.DynamicAmount as Amount

/**
 * An ability resolves after its source has left (CR 113.7a). Whatever it would do to that source, it can't reach the
 * new object the card has become (CR 400.7), and the rest of the ability still happens.
 */
class GoneByThenTest : RulesTest({

    val self = EffectTarget.Self
    val forever = Duration.Permanent
    val one = Amount.Fixed(1)
    val plusOne = CounterType.PLUS_ONE_PLUS_ONE

    val effects: Map<String, Effect> = mapOf(
        "+1/+1" to Effects.ModifyStats(1, 1, self, forever),
        "a base size" to Effects.SetBasePowerAndToughness(4, 4, self, forever),
        "switched size" to Effects.SwitchPowerToughness(self, forever),
        "a keyword" to Effects.GrantKeyword(Keyword.FLYING, self, forever),
        "a static ability" to Effects.GrantStaticAbility(CantBlock(Group.source()), self, forever),
        "a card type" to Effects.AddCardType("ARTIFACT", self),
        "a creature type" to Effects.AddCreatureType("Elf"),
        "a color" to Effects.ChangeColor(self, setOf(Color.RED), forever),
        "no abilities" to Effects.RemoveAllAbilities(self, forever),
        "becoming a creature" to Effects.BecomeCreature(self, one, one),
        "becoming an artifact" to Effects.BecomeArtifact(self),
        "becoming a land creature" to Effects.AnimateLand(self, duration = forever),
        "saddled" to Effects.BecomeSaddled(),
        "solved" to Effects.BecomeSolved(),
        "renowned" to Effects.BecomeRenowned(),
        "monstrous" to Effects.BecomeMonstrous(),
        "suspected" to Effects.Suspect(self),
        "transformed" to Effects.Transform(),
        "phased out" to Effects.PhaseOut(),
        "tapped" to Effects.Tap(self),
        "untapped" to Effects.Untap(self),
        "sacrificed" to Effects.SacrificeTarget(self),
        "destroyed" to Effects.Destroy(self),
        "regenerated" to Effects.Regenerate(self),
        "more loyalty activations" to Effects.AllowLoyaltyActivationsThisTurn(),
        "a counter" to Effects.AddCounters(plusOne, 1, self),
        "twice the counters" to Effects.DoubleCounters(target = self),
        "adapt" to Effects.Adapt(1),
        "adapt as though without counters" to Effects.AdaptAsThoughNoCounters(self),
        "endure" to Effects.Endure(0),
        "another player's control" to Effects.GainControl(self),
    )

    /** What the game knows of a permanent that sacrificed itself for an ability that does [effect]. */
    fun Game.after(effect: Effect): Pair<Obj, List<Any?>> {
        val martyr = you.controls(creature(2, 3) { activatedAbility { cost = Costs.SacrificeSelf; this.effect = effect then gainLife() } })
        val effects = state.floatingEffects.size
        you.activates(martyr)
        resolve()
        return martyr to listOf(state.getEntity(martyr.id)!!.all().map { it::class.simpleName }.toSet(), state.floatingEffects.size - effects)
    }

    section("Its own source") {
        for (sacrificeSource in listOf(true, false)) {
            fact("exile until the end step only moves a source still on the battlefield (sacrifice source = $sacrificeSource)") {
                val spirit = you.controls(creature(4, 4) {
                    activatedAbility {
                        cost = Costs.Sacrifice(Filter.Creature)
                        effect = Effects.If(Conditions.SourceInZone(Zone.BATTLEFIELD), Patterns.Exile.exileUntilEndStep(self))
                    }
                })
                val victim = if (sacrificeSource) spirit else you.controls(creature(2, 2))
                you.activates(spirit) { copy(costPayment = costs(sacrificing = listOf(victim))) }
                resolve()
                spirit.zone shouldBe (if (sacrificeSource) Zone.GRAVEYARD else Zone.EXILE)
                advanceTo(Step.END)
                resolve()
                victim.zone shouldBe Zone.GRAVEYARD
                spirit.zone shouldBe (if (sacrificeSource) Zone.GRAVEYARD else Zone.BATTLEFIELD)
            }
        }
        for ((what, effect) in effects) rule("400.7", what) {
            val before = battlefield
            val (_, untouched) = after(Effects.Nothing)
            val (martyr, left) = after(effect)
            left shouldBe untouched
            (you.life to martyr.zone) shouldBe (22 to Zone.GRAVEYARD)
            battlefield shouldBe before
            you.does(martyr) { Effects.Move(it, Zone.BATTLEFIELD) }
            martyr.stats shouldBe (2 to 3)
            listOf(martyr.isTapped, martyr has Keyword.FLYING, martyr.counters() > 0, "ARTIFACT" in martyr.types) shouldBe List(4) { false }
        }
    }

    section("Its own source, after a choice") {
        val payoffs = listOf("a keyword", "a counter").associateWith(effects::getValue)
        val pay = Effects.PayMana("{1}")

        /** An ability with [effect] and "you gain 1 life", put on the stack by a permanent that is then destroyed. */
        fun Game.outlives(source: Obj, vararg targets: Aim) {
            you.controls(land("Basic Land — Forest"))
            you.activates(source, *targets)
            you.casts(destroySpell, source)
            resolve()
        }

        /** Does [payoff] to the source once [answer] is given, and everything else the ability says. */
        fun Section.after(asking: String, ability: (Effect) -> Effect, answer: Game.() -> Unit) {
            for ((what, payoff) in payoffs) rule("609.3", "$what, after $asking") {
                val source = you.controls(creature(2, 3) { activatedAbility { cost = Costs.Free; effect = ability(payoff) then gainLife() } })
                outlives(source)
                answer()
                listOf(decision, stackSize, source.zone, you.life) shouldBe listOf(null, 0, Zone.GRAVEYARD, 21)
            }
        }
        after("a yes", { Effects.May(it) }) { yes() }
        after("a payment from lands", { Effects.MayPay(pay, it) }) { yes(); pay() }
        after("a payment from mana already there", { Effects.MayPay(pay, it) }) { you.addMana("{1}"); yes() }
        after("a payment declined", { Effects.MayPay(pay, gainLife(5), otherwise = it) }) { no() }
        after("waterbending declined", { Effects.UnlessYouWaterbend(1, otherwise = it) }) { declineToPay() }
        after("paying {X}", { Effects.MayPayX(it) }) { yes(); chooseNumber(1) }
        after("paying {X} declined", { Effects.MayPayX(gainLife(5)).copy(otherwise = it) }) { no() }
        after("a bid of no life won", { Effects.OpenLifeBid(it, openingBid = 0) }) { no() }
        after("paying life", { Effects.MayPayAnyAmountOfLife(it) }) { chooseNumber(1); you.life++ } // the life paid
        after("a mode", { ModalEffect(listOf(Mode(it, description = "Payoff"), Mode(gainLife(0), description = "Nothing")), chooseCount = 2) }) {
            chooseOption("Payoff")
            chooseOption("Nothing")
        }
        /** A process repeated until its [payoff] can't be carried out, in its third pass, which keeps what the first two collected. */
        fun Section.repeated(words: String, goesOn: Condition, pass: PipelineBuilder.() -> CollectionSlot, answer: Game.() -> Unit = {}) {
            for ((what, payoff) in payoffs) rule("609.3", "$what, $words") {
                val source = you.controls(creature(2, 3) {
                    activatedAbility {
                        cost = Costs.Free
                        effect = Effects.Pipeline {
                            val (collected) = repeatCollecting(RepeatCondition.WhileCondition(Conditions.CardsInHandAtLeast(1))) {
                                listOf(runCollecting({ Effects.If(goesOn, it, otherwise = payoff) }, pass))
                            }
                            run(Effects.GainLife(collected.count))
                        } then gainLife()
                    }
                })
                val cards = List(3) { you.holds(land()) }
                outlives(source)
                answer()
                listOf(decision, stackSize, you.life, cards.count { it.zone == Zone.HAND }) shouldBe listOf(null, 0, 23, 1)
            }
        }
        repeated("in a loop that has paused", Conditions.CardsInHandAtLeast(2), {
            chooseExactly(1, gather(Zone.HAND)).also { exile(it) }
        }) { repeat(2) { choose(you.hand.first()) } }
        repeated("in a loop that hasn't", Conditions.CardsInHandAtLeast(2), {
            chooseRandom(1, gather(Zone.HAND)).also { exile(it) }
        })
        for ((what, payoff) in payoffs) {
            rule("609.3", "$what, after an action that asks: \"if you do\"") {
                val food = List(2) { you.controls(artifact()) }
                val source = you.controls(creature(2, 3) {
                    activatedAbility {
                        cost = Costs.Free
                        effect = Effects.IfYouDo(
                            Effects.Sacrifice(Filter.Artifact, target = EffectTarget.Controller), payoff,
                            successCriterion = SuccessCriterion.PermanentsSacrificed
                        ) then gainLife()
                    }
                })
                outlives(source)
                choose(food[0])
                listOf(decision, stackSize, you.life) shouldBe listOf(null, 0, 21)
                food.map { it.onBattlefield } shouldBe listOf(false, true)
            }
            rule("609.3", "$what, after an opponent pays: \"if they do\"") {
                val source = you.controls(creature(2, 3) {
                    activatedAbility {
                        cost = Costs.Free
                        target(TargetFilter.SpellOnStack)
                        effect = Effects.CounterUnlessPays("{1}", onPaid = payoff) then gainLife()
                    }
                })
                val spell = opponent.casts(spell(gainLife()))
                opponent.controls(land("Basic Land — Forest"))
                outlives(source, spell)
                yes()
                pay()
                resolve()
                listOf(decision, stackSize, you.life, opponent.life) shouldBe listOf(null, 0, 21, 21)
            }
        }
    }

    section("One of its two targets") {
        val pairs: Map<String, (EffectTarget, EffectTarget) -> Effect> = mapOf(
            "a fight" to { a, b -> Effects.Fight(a, b) },
            "counters moved" to { a, b -> Effects.MoveCounters(plusOne, one, a, b) },
            "all counters moved" to { a, b -> Effects.MoveAllCounters(a, b) },
            "chosen counters moved" to { a, b -> Effects.MoveChosenCountersToTarget(a, b) },
        )
        for ((what, effect) in pairs) for (gone in 0..1) rule("608.2b", "$what, with the ${listOf("first", "second")[gone]} gone") {
            val both = List(2) { you.controls(creature(3, 3)).withCounters(plusOne, 1) }
            you.casts(instant { this.effect = effect(target(TargetFilter.Creature), target(TargetFilter.Creature)) then gainLife() }, *both.toTypedArray())
            you.casts(destroySpell, both[gone])
            resolve()
            val left = both[1 - gone]
            listOf(you.life, left.damage, left.counters()) shouldBe listOf(21, 0, 1)
        }
    }
})
