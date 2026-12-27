package com.wingedsheep.rules.combat

import com.wingedsheep.rules.support.*
import com.wingedsheep.sdk.core.*
import com.wingedsheep.sdk.dsl.*
import com.wingedsheep.sdk.scripting.*
import com.wingedsheep.sdk.scripting.filters.unified.*
import com.wingedsheep.sdk.scripting.predicates.StatePredicate
import io.kotest.matchers.shouldBe

/** Where two combat keywords meet. A keyword on its own is tested in its home, never here. */
class CombatCombinationsTest : RulesTest({

    section("Trample") {
        rule("702.2c", "with deathtouch, 1 damage to each blocker is lethal and the rest tramples over") {
            val wurm = you.controls(creature(6, 6, Keyword.TRAMPLE, Keyword.DEATHTOUCH))
            val walls = List(2) { opponent.controls(creature(0, 8)) }
            attack(wurm)
            block(walls[0] to wurm, walls[1] to wurm)
            assign((wurm to walls[0]) to 1, (wurm to walls[1]) to 1, (wurm to opponent) to 4)
            combatDamage()
            walls.map { it.inGraveyard } shouldBe listOf(true, true)
            opponent.life shouldBe 16
        }
        rule("702.19b", "with deathtouch, an indestructible blocker still needs only 1 damage and survives") {
            val wurm = you.controls(creature(6, 6, Keyword.TRAMPLE, Keyword.DEATHTOUCH))
            val god = opponent.controls(creature(0, 8, Keyword.INDESTRUCTIBLE))
            attack(wurm)
            block(god to wurm)
            assign((wurm to god) to 1, (wurm to opponent) to 5)
            combatDamage()
            god.onBattlefield shouldBe true
            opponent.life shouldBe 15
        }
        rule("702.19b", "an indestructible blocker must be assigned full lethal damage") {
            val rhino = you.controls(creature(5, 5, Keyword.TRAMPLE))
            val god = opponent.controls(creature(0, 4, Keyword.INDESTRUCTIBLE))
            attack(rhino)
            block(god to rhino)
            illegal { assign((rhino to god) to 1, (rhino to opponent) to 4) }
        }
        rule("702.19f", "none is left over for a planeswalker that is gone, or for its controller") {
            val rhino = you.controls(creature(5, 5, Keyword.TRAMPLE))
            val walker = opponent.controls(planeswalker(3))
            val wall = opponent.controls(creature(0, 9))
            attack(rhino, defender = walker)
            block(wall to rhino)
            you.does(walker) { Effects.Destroy(it) }
            combatDamage()
            (wall.damage to opponent.life) shouldBe (5 to 20)
        }
        rule("702.19b", "damage already marked on the blocker counts towards lethal") {
            val rhino = you.controls(creature(5, 5, Keyword.TRAMPLE))
            val wall = opponent.controls(creature(0, 4))
            attack(rhino)
            block(wall to rhino)
            you.resolves(damageSpell(3), wall)
            assign((rhino to wall) to 1, (rhino to opponent) to 4)
            combatDamage()
            opponent.life shouldBe 16
        }
        rule("702.19b", "protection prevents the damage to the blocker, not what tramples over") {
            val rhino = you.controls(creature(5, 5, Keyword.TRAMPLE, cost = "{R}"))
            val monk = opponent.controls(creature(2, 2) {
                keywordAbility(KeywordAbility.protectionFrom(Color.RED))
            })
            attack(rhino)
            block(monk to rhino)
            assign((rhino to monk) to 2, (rhino to opponent) to 3)
            combatDamage()
            monk.onBattlefield shouldBe true
            opponent.life shouldBe 17
        }
        rule("702.19a", "does nothing for a blocker") {
            val bear = you.controls(creature(1, 1))
            val rhino = opponent.controls(creature(5, 5, Keyword.TRAMPLE))
            attack(bear)
            block(rhino to bear)
            combatDamage()
            you.life shouldBe 20
        }
        rule("702.19b", "with infect, the excess becomes poison") {
            val beast = you.controls(creature(5, 5, Keyword.TRAMPLE, Keyword.INFECT))
            val bear = opponent.controls(creature(2, 2))
            attack(beast)
            block(bear to beast)
            assign((beast to bear) to 2, (beast to opponent) to 3)
            combatDamage()
            opponent.life shouldBe 20
            opponent.counters(CounterType.POISON) shouldBe 3
        }
    }

    section("First strike and double strike") {
        rule("702.4b", "double strike with trample assigns everything to the player once the blocker is dead") {
            val hydra = you.controls(creature(3, 3, Keyword.DOUBLE_STRIKE, Keyword.TRAMPLE))
            val bear = opponent.controls(creature(2, 2))
            attack(hydra)
            block(bear to hydra)
            assign((hydra to bear) to 2, (hydra to opponent) to 1)
            combatDamage()
            opponent.life shouldBe 16
        }
        rule("702.4b", "double strike with trample still has to deal with the blockers that survived the first strike") {
            val hydra = you.controls(creature(3, 3, Keyword.DOUBLE_STRIKE, Keyword.TRAMPLE))
            val (bear, wall) = opponent.controls(creature(2, 2)) to opponent.controls(creature(0, 5))
            attack(hydra)
            block(bear to hydra, wall to hydra)
            assign((hydra to bear) to 2, (hydra to wall) to 1)
            combatDamage()
            (wall.damage to opponent.life) shouldBe (4 to 20)
        }
        rule("702.4b", "double strike without trample deals nothing more after killing its blocker") {
            val knight = you.controls(creature(3, 3, Keyword.DOUBLE_STRIKE))
            val bear = opponent.controls(creature(2, 2))
            attack(knight)
            block(bear to knight)
            combatDamage()
            opponent.life shouldBe 20
        }
        rule("702.7b", "first strike with deathtouch kills any blocker before it strikes back") {
            val snake = you.controls(creature(1, 1, Keyword.FIRST_STRIKE, Keyword.DEATHTOUCH))
            val giant = opponent.controls(creature(9, 9))
            attack(snake)
            block(giant to snake)
            combatDamage()
            giant.inGraveyard shouldBe true
            snake.onBattlefield shouldBe true
        }
        rule("702.7b", "first strikers on both sides deal their damage at the same time") {
            val mine = you.controls(creature(2, 2, Keyword.FIRST_STRIKE))
            val theirs = opponent.controls(creature(2, 2, Keyword.DOUBLE_STRIKE))
            attack(mine)
            block(theirs to mine)
            combatDamage()
            (mine.inGraveyard to theirs.inGraveyard) shouldBe (true to true)
        }
        rule("702.15b", "double strike with lifelink gains life in each damage step") {
            val angel = you.controls(creature(2, 2, Keyword.DOUBLE_STRIKE, Keyword.LIFELINK))
            attack(angel)
            combatDamage()
            you.life shouldBe 24
        }
        rule("702.7c", "a creature that loses first strike after dealing first-strike damage doesn't deal damage again") {
            val knight = you.controls(creature(2, 2, Keyword.FIRST_STRIKE))
            attack(knight)
            advanceTo(Step.FIRST_STRIKE_COMBAT_DAMAGE)
            opponent.life shouldBe 18
            opponent.resolves(targeting(TargetFilter.Creature) { Effects.RemoveKeyword(Keyword.FIRST_STRIKE, it) }, knight)
            combatDamage()
            opponent.life shouldBe 18
        }
        rule("702.4c", "a creature that loses double strike after dealing first-strike damage doesn't deal damage again") {
            val dragon = you.controls(creature(3, 3) {
                staticAbility { condition = Conditions.EmptyHand; ability = GrantKeyword(Keyword.DOUBLE_STRIKE, GroupFilter.source()) }
            })
            attack(dragon)
            advanceTo(Step.FIRST_STRIKE_COMBAT_DAMAGE)
            opponent.life shouldBe 17
            you.holds(land())
            combatDamage()
            opponent.life shouldBe 17
        }
        rule("702.2b", "deathtouch still kills when its damage is dealt as -1/-1 counters") {
            for (form in listOf(Keyword.WITHER, Keyword.INFECT)) {
                val wall = opponent.controls(creature(0, 9))
                val snake = you.controls(creature(1, 9, form, Keyword.DEATHTOUCH))
                you.does(snake, wall) { one, other -> Effects.Fight(one, other) }
                wall.inGraveyard shouldBe true
            }
            val snake = you.controls(creature(1, 9, Keyword.WITHER, Keyword.DEATHTOUCH))
            val wall = opponent.controls(creature(0, 9))
            attack(snake)
            block(wall to snake)
            combatDamage()
            wall.inGraveyard shouldBe true
        }
        rule("702.80a", "wither shrinks the blocker before it deals regular damage") {
            val rat = you.controls(creature(2, 2, Keyword.FIRST_STRIKE, Keyword.WITHER))
            val giant = opponent.controls(creature(3, 5))
            attack(rat)
            block(giant to rat)
            combatDamage()
            giant.stats shouldBe (1 to 3)
            rat.damage shouldBe 1
        }
        rule("701.19a", "a blocker that regenerates from first-strike damage has left combat, and strikes nobody") {
            val knight = you.controls(creature(2, 2, Keyword.FIRST_STRIKE))
            val troll = opponent.controls(creature(2, 2))
            attack(knight)
            block(troll to knight)
            opponent.does(troll) { Effects.Regenerate(it) }
            combatDamage()
            (troll.onBattlefield to knight.damage) shouldBe (true to 0)
        }
        rule("702.7b", "a blocker whose attacker died to first strikes is still blocking, and can't be told to block again") {
            val bear = you.controls(creature(2, 2))
            val knight = opponent.controls(creature(2, 2, Keyword.FIRST_STRIKE))
            attack(bear)
            block(knight to bear)
            advanceTo(Step.FIRST_STRIKE_COMBAT_DAMAGE)
            (bear.inGraveyard to matching(StatePredicate.IsBlocking)) shouldBe (true to setOf(knight))
        }
    }

    section("Lifelink") {
        rule("702.15b", "gains life from infect damage, even though no life was lost") {
            val phyrexian = you.controls(creature(3, 3, Keyword.LIFELINK, Keyword.INFECT))
            attack(phyrexian)
            combatDamage()
            you.life shouldBe 23
            opponent.life shouldBe 20
        }
        rule("510.2", "the life arrives with the damage, in time to save its controller") {
            you.life = 2
            val vampire = you.controls(creature(3, 3, Keyword.LIFELINK))
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            val bears = List(2) { opponent.controls(creature(3, 3)) }
            attack(*bears.toTypedArray())
            block(vampire to bears[0])
            combatDamage()
            you.life shouldBe 2
        }
    }

    section("Deathtouch") {
        rule("702.12b", "doesn't destroy an indestructible creature") {
            val snake = you.controls(creature(1, 1, Keyword.DEATHTOUCH))
            val god = opponent.controls(creature(0, 4, Keyword.INDESTRUCTIBLE))
            attack(snake)
            block(god to snake)
            combatDamage()
            god.onBattlefield shouldBe true
        }
        rule("702.2b", "does nothing if the damage is prevented") {
            val snake = you.controls(creature(1, 1, Keyword.DEATHTOUCH, cost = "{B}"))
            val monk = opponent.controls(creature(0, 4) {
                keywordAbility(KeywordAbility.protectionFrom(Color.BLACK))
            })
            attack(snake)
            block(monk to snake)
            combatDamage()
            monk.onBattlefield shouldBe true
        }
        rule("702.2b", "counts when the creature deals noncombat damage by fighting") {
            val snake = you.controls(creature(1, 1, Keyword.DEATHTOUCH))
            val giant = opponent.controls(creature(5, 5))
            you.resolves(instant {
                val (mine, theirs) = targets(TargetFilter.Creature, count = 2)
                effect = Effects.Fight(mine, theirs)
            }, snake, giant)
            giant.inGraveyard shouldBe true
        }
        rule("701.14b", "doesn't matter in a fight with something that has stopped being a creature") {
            for (first in listOf(true, false)) {
                val (snake, wall) = you.controls(creature(1, 1, Keyword.DEATHTOUCH)) to opponent.controls(creature(3, 9))
                you.casts(instant { val a = target(TargetFilter.Permanent); val b = target(TargetFilter.Permanent); effect = Effects.Fight(a, b) }, snake, wall)
                opponent.does(if (first) snake else wall) { Effects.BecomeArtifact(it, loseAllAbilities = false) }
                resolve()
                listOf(snake, wall).map { it.onBattlefield to it.damage } shouldBe List(2) { true to 0 }
            }
        }
    }

    section("Evasion") {
        rule("509.1b", "a creature with flying and menace needs two blockers that can each block a flyer") {
            val dragon = you.controls(creature(4, 4, Keyword.FLYING, Keyword.MENACE))
            val spider = opponent.controls(creature(2, 2, Keyword.REACH))
            val bear = opponent.controls(creature(2, 2))
            val bird = opponent.controls(creature(1, 1, Keyword.FLYING))
            attack(dragon)
            illegal { block(spider to dragon, bear to dragon) }
            block(spider to dragon, bird to dragon)
        }
        rule("506.4a", "gaining flying after blocks doesn't undo the block") {
            val bear = you.controls(creature(2, 2))
            val guard = opponent.controls(creature(2, 2))
            attack(bear)
            block(guard to bear)
            you.resolves(targeting(TargetFilter.Creature) { Effects.GrantKeyword(Keyword.FLYING, it) }, bear)
            combatDamage()
            opponent.life shouldBe 20
        }
    }

    section("Restrictions") {
        rule("702.20b", "vigilance keeps an attacker home as an untapped blocker") {
            val guard = you.controls(creature(2, 2, Keyword.VIGILANCE))
            attack(guard)
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            val raider = opponent.controls(creature(2, 2))
            attack(raider)
            block(guard to raider)
        }
        rule("702.3b", "a defender with haste still can't attack unless an effect says so") {
            val wall = you.controls(creature(3, 3, Keyword.DEFENDER, Keyword.HASTE))
            illegal { attack(wall) }
            you.resolves(targeting(TargetFilter.Creature) { Effects.CanAttackDespiteDefenderThisTurn(it) }, wall)
            attack(wall)
        }
    }
})
