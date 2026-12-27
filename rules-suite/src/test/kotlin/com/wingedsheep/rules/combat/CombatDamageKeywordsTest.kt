package com.wingedsheep.rules.combat

import com.wingedsheep.rules.support.*
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.scripting.KeywordAbility
import io.kotest.matchers.shouldBe

/** Keywords that change how much combat damage is dealt, when, to whom, or as what. */
class CombatDamageKeywordsTest : RulesTest({

    keyword(Keyword.FIRST_STRIKE) {
        rule("702.7b", "a first striker kills its blocker before the blocker deals damage") {
            val knight = you.controls(creature(2, 2, Keyword.FIRST_STRIKE))
            val bear = opponent.controls(creature(2, 2))
            attack(knight)
            block(bear to knight)
            combatDamage()
            bear.inGraveyard shouldBe true
            knight.onBattlefield shouldBe true
        }
    }

    keyword(Keyword.DOUBLE_STRIKE) {
        rule("702.4b", "a double striker deals damage in both combat damage steps") {
            val knight = you.controls(creature(3, 3, Keyword.DOUBLE_STRIKE))
            attack(knight)
            combatDamage()
            opponent.life shouldBe 14
        }
    }

    keyword(Keyword.TRAMPLE_OVER_PLANESWALKERS) {
        val trampler = creature(7, 7, Keyword.TRAMPLE, Keyword.TRAMPLE_OVER_PLANESWALKERS)
        rule("702.19c", "assigns lethal to blockers and loyalty to the walker before its controller") {
            val attacker = you.controls(trampler)
            val walker = opponent.controls(planeswalker(3))
            val blocker = opponent.controls(creature(2, 2))
            attack(attacker, defender = walker)
            block(blocker to attacker)
            illegal { assign((attacker to blocker) to 2, (attacker to walker) to 2, (attacker to opponent) to 3) }
            assign((attacker to blocker) to 2, (attacker to walker) to 3, (attacker to opponent) to 2)
            combatDamage()
            opponent.life shouldBe 18
        }
        rule("702.19c", "counts what other attackers assign and lets the controller leave excess on the walker") {
            val attacker = you.controls(trampler)
            val helper = you.controls(creature(2, 2))
            val walker = opponent.controls(planeswalker(4))
            attack(attacker, helper, defender = walker)
            block()
            assign((attacker to walker) to 3, (attacker to opponent) to 4)
            combatDamage()
            opponent.life shouldBe 16
        }
        rule("702.19c", "a planeswalker blocking for itself receives one assignment toward both thresholds") {
            val attacker = you.controls(trampler)
            val walker = opponent.controls(planeswalker(4))
            opponent.does(walker) { Effects.BecomeCreature(it, 2, 2) }
            attack(attacker, defender = walker)
            block(walker to attacker)
            illegal { assign((attacker to walker) to 2, (attacker to opponent) to 5) }
            assign((attacker to walker) to 4, (attacker to opponent) to 3)
            combatDamage()
            opponent.life shouldBe 17
        }
        rule("702.19e", "a planeswalker that blocked for itself and stopped being one is only a blocker") {
            val attacker = you.controls(trampler)
            val walker = opponent.controls(planeswalker(4))
            opponent.does(walker) { Effects.BecomeCreature(it, 2, 2) }
            attack(attacker, defender = walker)
            block(walker to attacker)
            you.does(walker) { Effects.BecomeArtifact(it) then Effects.BecomeCreature(it, 2, 2) }
            assign((attacker to walker) to 2, (attacker to opponent) to 5)
            combatDamage()
            opponent.life shouldBe 15
        }
        rule("702.19c", "damage assigned to a blocking planeswalker by a different attacker counts toward loyalty") {
            val attacker = you.controls(trampler)
            val other = you.controls(creature(2, 2))
            val walker = opponent.controls(planeswalker(4))
            opponent.does(walker) { Effects.BecomeCreature(it, 2, 2) }
            attackEach(attacker to walker, other to opponent)
            block(walker to other)
            assign((attacker to walker) to 2, (attacker to opponent) to 5)
            combatDamage()
            opponent.life shouldBe 15
        }
        rule("702.19e", "can trample over a planeswalker that left combat") {
            val attacker = you.controls(trampler)
            val walker = opponent.controls(planeswalker(4))
            attack(attacker, defender = walker)
            you.does(walker) { Effects.Destroy(it) }
            combatDamage()
            opponent.life shouldBe 13
        }
    }

    keyword(Keyword.TRAMPLE) {
        rule("702.19b", "damage beyond lethal is dealt to the defending player") {
            val rhino = you.controls(creature(5, 5, Keyword.TRAMPLE))
            val bear = opponent.controls(creature(2, 2))
            attack(rhino)
            block(bear to rhino)
            assign((rhino to bear) to 2, (rhino to opponent) to 3)
            combatDamage()
            opponent.life shouldBe 17
        }
        rule("702.19b", "every blocker must be assigned lethal damage before the player is") {
            val rhino = you.controls(creature(5, 5, Keyword.TRAMPLE))
            val bear = opponent.controls(creature(2, 2))
            attack(rhino)
            block(bear to rhino)
            illegal { assign((rhino to bear) to 1, (rhino to opponent) to 4) }
        }
        rule("702.19d", "all the damage is dealt to the player if the blocker has left combat") {
            val rhino = you.controls(creature(5, 5, Keyword.TRAMPLE))
            val bear = opponent.controls(creature(2, 2))
            attack(rhino)
            block(bear to rhino)
            you.resolves(destroySpell, bear)
            combatDamage()
            opponent.life shouldBe 15
        }
    }

    keyword(Keyword.DEATHTOUCH) {
        rule("702.2b", "any damage from a deathtouch source destroys a creature") {
            val snake = you.controls(creature(1, 1, Keyword.DEATHTOUCH))
            val giant = opponent.controls(creature(5, 5))
            attack(snake)
            block(giant to snake)
            combatDamage()
            giant.inGraveyard shouldBe true
        }
    }

    keyword(Keyword.LIFELINK) {
        rule("702.15b", "damage dealt by a lifelink source gains its controller that much life") {
            val cleric = you.controls(creature(3, 3, Keyword.LIFELINK))
            attack(cleric)
            combatDamage()
            you.life shouldBe 23
            opponent.life shouldBe 17
        }
    }

    keyword(Keyword.WITHER) {
        rule("702.80a", "damage to a creature is dealt as -1/-1 counters") {
            val rat = you.controls(creature(2, 2, Keyword.WITHER))
            val giant = opponent.controls(creature(5, 5))
            attack(rat)
            block(giant to rat)
            combatDamage()
            giant.stats shouldBe (3 to 3)
            giant.damage shouldBe 0
        }
    }

    keyword(Keyword.INFECT) {
        rule("702.90b", "damage to a player is dealt as poison counters, not life loss") {
            val rat = you.controls(creature(2, 2, Keyword.INFECT))
            attack(rat)
            combatDamage()
            opponent.life shouldBe 20
            opponent.counters(CounterType.POISON) shouldBe 2
        }
        rule("702.90c", "damage to a creature is dealt as -1/-1 counters") {
            val rat = you.controls(creature(2, 2, Keyword.INFECT))
            val giant = opponent.controls(creature(5, 5))
            attack(rat)
            block(giant to rat)
            combatDamage()
            giant.stats shouldBe (3 to 3)
        }
    }

    keyword(Keyword.TOXIC) {
        rule("702.164c", "combat damage to a player also gives that player poison counters") {
            val mite = you.controls(creature(1, 1) { keywordAbility(KeywordAbility.toxic(2)) })
            attack(mite)
            combatDamage()
            opponent.life shouldBe 19
            opponent.counters(CounterType.POISON) shouldBe 2
        }
    }

    keyword(Keyword.ABSORB) {
        rule("702.64a", "prevents that much of the damage from each source") {
            val sliver = you.controls(creature(2, 2) { keywordAbility(KeywordAbility.absorb(1)) })
            you.resolves(damageSpell(2), sliver)
            sliver.damage shouldBe 1
        }
    }

    keyword(Keyword.VIGILANCE) {
        rule("702.20b", "attacking doesn't cause the creature to tap") {
            val guard = you.controls(creature(2, 2, Keyword.VIGILANCE))
            val bear = you.controls(creature(2, 2))
            attack(guard, bear)
            guard.isTapped shouldBe false
            bear.isTapped shouldBe true
        }
    }

    keyword(Keyword.HASTE) {
        rule("702.10b", "the creature can attack the turn it came under your control") {
            val goblin = you.controls(creature(2, 2, Keyword.HASTE), summoningSick = true)
            val bear = you.controls(creature(2, 2), summoningSick = true)
            illegal { attack(bear) }
            attack(goblin)
            advanceTo(Step.DECLARE_BLOCKERS)
        }
        rule("702.10c", "and pay {T} costs, for mana too") {
            for (mana in listOf(false, true)) {
                fun elf(vararg keywords: Keyword) = you.controls(creature(1, 1, *keywords) {
                    activatedAbility { cost = Costs.Tap; manaAbility = mana; effect = if (mana) Effects.AddColorlessMana(1) else gainLife() }
                }, summoningSick = true)
                illegal { you.activates(elf()) }
                you.activates(elf(Keyword.HASTE))
            }
        }
    }

    keyword(Keyword.DEFENDER) {
        rule("702.3b", "the creature can't attack") {
            val wall = you.controls(creature(2, 2, Keyword.DEFENDER))
            illegal { attack(wall) }
        }
    }
})
