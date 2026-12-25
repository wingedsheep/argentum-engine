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
import com.wingedsheep.sdk.scripting.references.*
import com.wingedsheep.sdk.scripting.targets.*
import com.wingedsheep.sdk.scripting.values.*
import com.wingedsheep.sdk.dsl.Targets
import io.kotest.matchers.*
import io.kotest.matchers.collections.*
import com.wingedsheep.sdk.scripting.GameObjectFilter as Filter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter as Group
import com.wingedsheep.sdk.scripting.values.DynamicAmount as Amount

/** Things a player can be or have, and what the game itself then does for them. */
class PlayerDesignationsTest : RulesTest({
    /** [attacker] deals its combat damage to [defender], unblocked, on its controller's turn. */
    fun Game.hits(attacker: Obj, defender: Seat) {
        if (activePlayer != attacker.controller) advanceTo(Step.PRECOMBAT_MAIN, attacker.controller)
        advanceTo(Step.DECLARE_ATTACKERS)
        attack(attacker, defender = defender)
        combatDamage()
        resolve()
    }

    section("The monarch") {
        fun Seat.isMonarch() = game.holds(PlayerHasDesignation(Player.You, PlayerDesignation.MONARCH), by = this)

        rule("726.2", "draws a card at the beginning of their end step") {
            you.does(Effects.BecomeMonarch())
            advanceTo(Step.END)
            resolve()
            you.hand.size shouldBe 1
        }
        rule("726.2", "loses the title to whoever hits them with a creature") {
            val bear = opponent.controls(creature(2, 2))
            you.does(Effects.BecomeMonarch())
            hits(bear, you)
            listOf(you, opponent).map { it.isMonarch() } shouldBe listOf(false, true)
        }
        fact("can be made impossible to win back this turn") {
            you.does(opponent) { Effects.BecomeMonarch(it, barredUntilEndOfTurn = EffectTarget.Controller) }
            you.does(Effects.BecomeMonarch())
            opponent.isMonarch() shouldBe true
            advanceToNextTurn()
            you.does(Effects.BecomeMonarch())
            you.isMonarch() shouldBe true
        }
        rule("726.4", "leaves it to the active player on leaving the game", players = 3) {
            opponent.does(Effects.BecomeMonarch())
            opponent.does(Effects.LoseGame(EffectTarget.Controller))
            you.isMonarch() shouldBe true
        }
        fact("is still the monarch as every creature of one attack deals its damage") {
            you.does(Effects.BecomeMonarch())
            you.controls(enchantment { triggeredAbility {
                trigger = Triggers.a(Filter.Creature).dealsCombatDamage(Recipient.You, batch = true)
                triggerRestriction = Conditions.YouAreTheMonarch
                effect = Effects.AddCountersToCollection(CollectionSlot.TriggerCaptured, CounterType.STUN)
            } })
            val bears = List(2) { opponent.controls(creature(1, 1)) }
            advanceTo(Step.PRECOMBAT_MAIN, whose = opponent)
            attack(*bears.toTypedArray())
            combatDamage()
            opponent.isMonarch() shouldBe true
            bears.map { it.counters(CounterType.STUN) } shouldBe listOf(1, 1)
        }
    }

    section("The initiative") {
        fun Seat.hasIt() = game.holds(Conditions.YouHaveTheInitiative, by = this)

        rule("727.2", "takes you into the Undercity, and a room further each upkeep, to its end") {
            val bear = you.controls(creature(2, 2))
            val plains = you.hasOnTopOfLibrary(land("Basic Land — Plains"))
            you.does(Effects.TakeTheInitiative())
            choose(plains)
            (you.hasIt() to plains.zone) shouldBe (true to Zone.HAND)
            fun nextRoom(name: String?) {
                advanceTo(Step.PRECOMBAT_MAIN)
                advanceTo(Step.UPKEEP, whose = you)
                resolve()
                if (name != null) chooseOption(name)
            }
            nextRoom("Forge")
            chooseTargets(bear)
            resolve()
            bear.stats shouldBe (4 to 4)
            nextRoom("Trap!")
            chooseTargets(opponent)
            resolve()
            opponent.life shouldBe 15
            nextRoom(null) // the Archives: draw a card
            you.hand.size shouldBe 4
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            val giant = you.hasOnTopOfLibrary(creature(5, 5))
            nextRoom(null)
            (giant.stats to (giant has Keyword.HEXPROOF)) shouldBe ((8 to 8) to true)
        }
        rule("727.2", "goes to whoever hits you with a creature") {
            val bear = opponent.controls(creature(2, 2))
            you.does(Effects.TakeTheInitiative())
            if (decision != null) choose()
            opponent.does(Effects.Composite(emptyList()))
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            advanceTo(Step.DECLARE_ATTACKERS)
            attack(bear)
            advanceToDecision()
            choose()
            listOf(you, opponent).map { it.hasIt() } shouldBe listOf(false, true)
        }
    }

    section("The Ring") {
        rule("701.54c", "makes its bearer legendary and hard to block, and more each time it tempts you") {
            val (frodo, bear) = you.controls(creature(1, 1)) to opponent.controls(creature(2, 2))
            val small = opponent.controls(creature(1, 5))
            fun tempted(times: Int) = repeat(times) {
                you.does(Effects.TheRingTemptsYou())
                if (decision != null) choose(frodo)
            }
            tempted(4)
            ("LEGENDARY" in frodo.types) shouldBe true
            you.holds(land())
            advanceTo(Step.DECLARE_ATTACKERS)
            attack(frodo)
            resolve()
            you.hand.size shouldBe 2
            choose(you.hand.first())
            resolve()
            advanceTo(Step.DECLARE_BLOCKERS)
            illegal { block(bear to frodo) }
            block(small to frodo)
            advanceTo(Step.POSTCOMBAT_MAIN)
            small.onBattlefield shouldBe false
        }
        rule("701.54c", "tempting you four times costs each opponent 3 life when its bearer connects") {
            val frodo = you.controls(creature(1, 1))
            repeat(4) { you.does(Effects.TheRingTemptsYou()); if (decision != null) choose(frodo) }
            advanceTo(Step.DECLARE_ATTACKERS)
            attack(frodo)
            resolve()
            if (decision != null) choose((decision as SelectCardsDecision).options.map(::obj).first())
            combatDamage()
            resolve()
            opponent.life shouldBe 16
        }
    }
})
