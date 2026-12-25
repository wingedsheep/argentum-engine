package com.wingedsheep.rules.effects

import com.wingedsheep.engine.core.OrderedResponse
import com.wingedsheep.rules.support.*
import com.wingedsheep.sdk.core.*
import com.wingedsheep.sdk.dsl.*
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.ActivatedAbility
import com.wingedsheep.sdk.scripting.RemoveCardType
import com.wingedsheep.sdk.scripting.TransformPermanent
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.SuccessCriterion
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import io.kotest.matchers.shouldBe

class ConditionalEffectsTest : RulesTest({
    section("Life payments") {
        fact("half the current life total rounds up each time") {
            val source = you.controls(artifact {
                activatedAbility {
                    cost = Costs.PayLife(DynamicAmounts.lifeTotal(Player.You) divRoundedUp 2)
                    effect = Effects.AddCounters(CounterType.CHARGE, 1, EffectTarget.Self)
                }
            })
            for (remaining in listOf(10, 5, 2)) {
                you.activates(source)
                resolve()
                you.life shouldBe remaining
            }
        }
        fact("another fraction, rounded down") {
            you.activates(you.controls(artifact {
                activatedAbility {
                    cost = Costs.PayLife(DynamicAmounts.lifeTotal(Player.You) / 3)
                    effect = Effects.Nothing
                }
            }))
            you.life shouldBe 14
        }
    }

    section("An ability that still resolves if its target becomes illegal") {
        val trader = creature(3, 3) {
            triggeredAbility {
                trigger = Triggers.self.enters()
                resolvesWithIllegalTargets = true
                val other = target(TargetFilter.CreatureOpponentControls, optional = true)
                effect = Effects.IfYouDo(
                    Effects.ExchangeControl(EffectTarget.Self, other),
                    then = Effects.Nothing,
                    otherwise = Effects.SacrificeTarget(EffectTarget.Self),
                    successCriterion = SuccessCriterion.ControlChanged
                )
            }
        }

        rule("701.12a", "a successful exchange keeps both permanents") {
            val theirs = opponent.controls(creature(2, 2))
            val mine = you.resolves(trader)
            chooseTargets(theirs)
            resolve()
            mine.controller shouldBe opponent
            theirs.controller shouldBe you
        }

        fact("the source is sacrificed when its only target disappears") {
            val theirs = opponent.controls(creature(2, 2))
            val mine = you.resolves(trader)
            chooseTargets(theirs)
            opponent.does(theirs) { Effects.ReturnToHand(it) }
            resolve()
            mine.inGraveyard shouldBe true
        }

        rule("608.2b", "a target that is still there but illegal isn't exchanged") {
            val theirs = opponent.controls(creature(2, 2))
            val mine = you.resolves(trader)
            chooseTargets(theirs)
            opponent.does(theirs) { Effects.GrantKeyword(Keyword.HEXPROOF, it) }
            resolve()
            theirs.controller shouldBe opponent
            mine.inGraveyard shouldBe true
        }
        rule("701.21a", "a source its controller has lost isn't sacrificed") {
            val theirs = opponent.controls(creature(2, 2))
            val mine = you.resolves(trader)
            chooseTargets(theirs)
            opponent.does(mine) { Effects.GainControl(it) }
            resolve()
            mine.controller shouldBe opponent
            theirs.controller shouldBe opponent
        }
        fact("declining the exchange also sacrifices the source") {
            opponent.controls(creature(2, 2))
            val mine = you.resolves(trader)
            chooseTargets()
            resolve()
            mine.inGraveyard shouldBe true
        }
    }

    section("Effects lasting until a creature spell is cast") {
        fact("removing a land type also strips the associated basic land subtype until the duration ends") {
            val forest = you.controls(land("Land — Forest"))
            you.does(forest) {
                val untilCast = Duration.UntilCreatureSpellCast
                Effects.GrantStaticAbility(RemoveCardType("LAND"), it, untilCast, gainsAbility = false) then
                    Effects.AddCardType("ENCHANTMENT", it, untilCast)
            }
            forest.types shouldBe setOf("ENCHANTMENT")
            you.casts(creature(1, 1))
            forest.types shouldBe setOf("LAND", "Forest")
        }
        rule("205.1a", "becoming only an enchantment takes every other card type and its subtypes") {
            val golem = you.controls(creature(2, 2, type = "Artifact Creature — Golem"))
            you.does(golem) {
                val onlyEnchantment = TransformPermanent(setCardTypes = setOf("ENCHANTMENT"), filter = GroupFilter.source())
                Effects.GrantStaticAbility(onlyEnchantment, it, Duration.UntilCreatureSpellCast, gainsAbility = false)
            }
            golem.types shouldBe setOf("ENCHANTMENT")
            you.casts(creature(1, 1))
            golem.types shouldBe setOf("ARTIFACT", "CREATURE", "Golem")
        }
        fact("granted abilities of every kind end too") {
            val bear = you.controls(creature(2, 2))
            you.does(bear) {
                val gain = ActivatedAbility(cost = Costs.Free, effect = Effects.GainLife(1))
                val upkeep = TriggeredAbility.create(Triggers.you.beginningOf(Step.UPKEEP), Effects.GainLife(1))
                Effects.GrantActivatedAbility(gain, it, Duration.UntilCreatureSpellCast) then
                    Effects.GrantTriggeredAbility(upkeep, it, Duration.UntilCreatureSpellCast)
            }
            state.grantedActivatedAbilities.size to state.grantedTriggeredAbilities.size shouldBe (1 to 1)
            you.casts(creature(1, 1))
            state.grantedActivatedAbilities.size to state.grantedTriggeredAbilities.size shouldBe (0 to 0)
        }
        fact("both type changes survive cleanup and end on the next creature cast") {
            val bear = you.controls(creature(2, 2))
            you.does(bear) {
                val untilCast = Duration.UntilCreatureSpellCast
                Effects.GrantStaticAbility(RemoveCardType("CREATURE"), it, untilCast, gainsAbility = false) then
                    Effects.AddCardType("ENCHANTMENT", it, untilCast) then
                    Effects.RemoveAllAbilities(it, untilCast)
            }
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            opponent.resolves(artifact())
            bear.types shouldBe setOf("ENCHANTMENT")
            opponent.casts(creature(1, 1))
            bear.types shouldBe setOf("CREATURE", "Bear")
        }
    }

    section("A free play while a particular card stays on top") {
        val grant = Effects.Pipeline {
            val top = gather(CardSource.TopOfLibrary(1, Player.You))
            run(Effects.GrantPlayWithoutPayingCost(top, fromLibraryTop = true))
        }
        val expensive = creature(6, 6, cost = "{7}")

        fact("the permission covers exactly the revealed spell") {
            val next = you.hasOnTopOfLibrary(expensive)
            val top = you.hasOnTopOfLibrary(expensive)
            you.does(grant)
            you.canCast(top) shouldBe true
            you.resolves(top, paying = "")
            top.onBattlefield shouldBe true
            illegal { you.casts(next, paying = "") }
        }
        fact("a land can be played under the same permission") {
            val top = you.hasOnTopOfLibrary(land())
            you.does(grant)
            you.plays(top)
            top.onBattlefield shouldBe true
        }
        fact("even a shuffle with the same card on top ends the permission") {
            val top = you.hasOnTopOfLibrary(expensive)
            you.does(grant)
            you.canCast(top) shouldBe true
            you.does(Effects.ShuffleLibrary())
            illegal { you.casts(top, paying = "") }
        }
        fact("leaving the card on top while looking at it keeps the permission") {
            val top = you.hasOnTopOfLibrary(expensive)
            you.does(grant)
            you.does(Patterns.Library.scry(1))
            choose()
            while (decision != null) choose(top)
            you.library.first() shouldBe top
            you.canCast(top) shouldBe true
        }
        fact("putting the cards back in any order keeps it only for the card still on top") {
            for (stays in listOf(true, false)) {
                val below = you.hasOnTopOfLibrary(expensive)
                val top = you.hasOnTopOfLibrary(expensive)
                you.does(grant)
                you.does(Patterns.Library.lookAtTopAndReorder(2))
                val order = if (stays) listOf(top, below) else listOf(below, top)
                answer(OrderedResponse(decision!!.id, order.map { it.id }))
                you.library.take(2) shouldBe order
                you.canCast(top) shouldBe stays
            }
        }
        fact("covering and uncovering the card does not reactivate the permission") {
            val top = you.hasOnTopOfLibrary(expensive)
            you.does(grant)
            you.hasOnTopOfLibrary(land())
            you.does(Effects.DrawCards(1))
            illegal { you.casts(top, paying = "") }
        }
    }
})
