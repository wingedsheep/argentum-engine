package com.wingedsheep.rules.effects

import com.wingedsheep.rules.support.*
import com.wingedsheep.sdk.core.*
import com.wingedsheep.sdk.dsl.*
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.costs.CostAtom
import com.wingedsheep.sdk.scripting.RemoveCardType
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import io.kotest.matchers.shouldBe

class ConditionalEffectsTest : RulesTest({
    section("Life payments") {
        fact("half the current life total rounds up each time") {
            val source = you.controls(artifact {
                activatedAbility {
                    cost = Costs.PayLife(CostAtom.PayLife.HALF_LIFE_ROUNDED_UP)
                    effect = Effects.AddCounters(CounterType.CHARGE, 1, EffectTarget.Self)
                }
            })
            for (remaining in listOf(10, 5, 2)) {
                you.activates(source)
                resolve()
                you.life shouldBe remaining
            }
        }
    }

    section("An exchange with a sacrifice on failure") {
        val trader = creature(3, 3) {
            triggeredAbility {
                trigger = Triggers.self.enters()
                val other = target(TargetFilter.CreatureOpponentControls, optional = true)
                effect = Effects.ExchangeControl(EffectTarget.Self, other, sacrificeSourceOnFailure = true)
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
        fact("covering and uncovering the card does not reactivate the permission") {
            val top = you.hasOnTopOfLibrary(expensive)
            you.does(grant)
            you.hasOnTopOfLibrary(land())
            you.does(Effects.DrawCards(1))
            illegal { you.casts(top, paying = "") }
        }
    }
})
