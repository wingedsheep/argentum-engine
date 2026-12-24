package com.wingedsheep.rules.designations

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

/** Cards that ask who the monarch is, or last for as long as somebody is. */
class MonarchCardsTest : RulesTest({
    fun Game.hits(attacker: Obj, defender: Seat) {
        if (activePlayer != attacker.controller) advanceTo(Step.PRECOMBAT_MAIN, attacker.controller)
        advanceTo(Step.DECLARE_ATTACKERS)
        attack(attacker, defender = defender)
        combatDamage()
        resolve()
    }

    section("The monarch controls enchanted creature") {
        fact("whoever that is at the time") {
            val bear = opponent.controls(creature(2, 2))
            you.resolves(aura { staticAbility { ability = DesignationControlsEnchantedPermanent(PlayerDesignation.MONARCH) } }, bear)
            bear.controller shouldBe opponent
            you.does(Effects.BecomeMonarch())
            bear.controller shouldBe you
            opponent.does(Effects.BecomeMonarch())
            bear.controller shouldBe opponent
        }
    }

    section("For as long as they're the monarch") {
        rule("611.2b", "ends for good when somebody else takes the title") {
            val bear = opponent.controls(creature(2, 2))
            you.does(Effects.BecomeMonarch())
            you.does(bear) { Effects.GainControl(it, Duration.WhilePlayerHasDesignation(Player.You, PlayerDesignation.MONARCH)) }
            bear.controller shouldBe you
            opponent.does(Effects.BecomeMonarch())
            bear.controller shouldBe opponent
            you.does(Effects.BecomeMonarch())
            bear.controller shouldBe opponent
        }
        rule("611.2b", "never starts when they aren't") {
            val bear = opponent.controls(creature(2, 2))
            you.does(bear) { Effects.GainControl(it, Duration.WhilePlayerHasDesignation(Player.You, PlayerDesignation.MONARCH)) }
            bear.controller shouldBe opponent
        }
        fact("the initiative is a title of the same kind") {
            val bear = opponent.controls(creature(2, 2))
            val plains = you.hasOnTopOfLibrary(land("Basic Land — Plains"))
            you.does(Effects.TakeTheInitiative())
            choose(plains)
            you.does(bear) { Effects.GainControl(it, Duration.WhilePlayerHasDesignation(Player.You, PlayerDesignation.INITIATIVE)) }
            bear.controller shouldBe you
        }
    }

    section("Until an opponent becomes the monarch") {
        val jail = { bear: Obj -> { game: Game -> game.you.does(bear) { Effects.MoveUntilOpponentBecomesMonarch(it, Zone.EXILE) } } }

        rule("610.3", "the card comes back at once, not off the stack") {
            val bear = opponent.controls(creature(2, 2))
            jail(bear)(this)
            you.does(Effects.BecomeMonarch())
            bear.zone shouldBe Zone.EXILE
            opponent.casts(spell(Effects.BecomeMonarch()))
            resolveTop()
            (bear.zone to bear.controller) shouldBe (Zone.BATTLEFIELD to opponent)
        }
        rule("610.3", "also when the title changes hands in combat") {
            val bear = opponent.controls(creature(2, 2))
            val thief = opponent.controls(creature(1, 1))
            jail(bear)(this)
            you.does(Effects.BecomeMonarch())
            hits(thief, you)
            bear.zone shouldBe Zone.BATTLEFIELD
        }
    }

    section("Other references to the title") {
        fact("creatures the monarch controls") {
            val yours = you.controls(creature(1, 1))
            opponent.controls(creature(1, 1))
            you.does(Effects.BecomeMonarch())
            matching(Filter.Creature.withControllerPredicate(ControllerPredicate.ControlledByDesignationHolder(PlayerDesignation.MONARCH))) shouldBe setOf(yours)
        }
        fact("attacking the monarch", players = 3) {
            val scout = you.controls(creature(1, 1) { countsEach(Triggers.self.attacks(setOf(AttackPredicate.DefenderHasDesignation(PlayerDesignation.MONARCH)))) })
            val other = you.controls(creature(1, 1) { countsEach(Triggers.self.attacks(setOf(AttackPredicate.DefenderHasDesignation(PlayerDesignation.MONARCH)))) })
            opponent.does(Effects.BecomeMonarch())
            advanceTo(Step.DECLARE_ATTACKERS)
            attackEach(scout to opponent, other to thirdPlayer)
            resolve()
            you.counters(CounterType.ENERGY) shouldBe 1
        }
    }
})
