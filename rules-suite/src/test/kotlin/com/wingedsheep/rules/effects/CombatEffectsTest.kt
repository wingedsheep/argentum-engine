package com.wingedsheep.rules.effects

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

/** One-shot effects on combat: who may or must attack and block, and combats rearranged while they happen. */
class CombatEffectsTest : RulesTest({

    val creatures = Filter.Creature
    val bear = creature(2, 2)

    section("Can't and must") {
        fact("can't attack") {
            val one = you.controls(bear)
            you.does(one) { Effects.CantAttack(it) }
            illegal { attack(one) }
            val other = you.controls(bear)
            you.does(Effects.CantAttackGroup(Group(creatures)))
            illegal { attack(other) }
        }
        fact("a restriction fixes X but checks mana value when attackers and blockers are declared") {
            val two = creature(2, 2, Keyword.HASTE, cost = "{2}")
            val changing = you.controls(two)
            val source = you.controls(artifact {
                activatedAbility {
                    cost = Costs.Mana("{X}")
                    val group = Group(creatures.manaValueEqualsDynamic(DynamicAmounts.xValue()))
                    effect = Effects.CantAttackGroup(group) then Effects.CantBlockGroup(group)
                }
            })
            you.activates(source, x = 2, paying = "{X}")
            resolve()
            val lateAttacker = you.controls(two)
            val lateBlocker = opponent.controls(two)
            you.does(changing, you.controls(bear)) { copy, model ->
                Effects.EachPermanentBecomesCopyOfTarget(model, affected = copy)
            }
            illegal { attack(lateAttacker) }
            attack(changing)
            illegal { block(lateBlocker to changing) }
        }
        fact("creatures not chosen can't attack, on that player's next turn") {
            val mine = you.controls(bear)
            val (chosen, other) = List(2) { opponent.controls(bear) }
            you.resolves(instant {
                val player = target(Targets.Opponent)
                effect = Effects.Pipeline {
                    val picked = chooseAnyNumber(gather(creatures, player = player.asPlayer))
                    run(Effects.CantAttackGroup(Group(creatures), Duration.DuringAffectedPlayersNextTurn, except = picked, duringTurnOf = player))
                }
            }, opponent)
            choose(chosen)
            attack(mine)
            advanceTo(Step.PRECOMBAT_MAIN, whose = opponent)
            illegal { attack(chosen, other) }
            attack(chosen)
        }
        fact("can't block, at all or one attacker") {
            val (attacker, second) = List(2) { you.controls(bear) }
            val (one, other) = List(2) { opponent.controls(bear) }
            you.does(one) { Effects.CantBlock(it) }
            you.does(other, attacker) { blocker, a -> Effects.CantBlock(blocker, attacker = a) }
            attack(attacker, second)
            illegal { block(one to attacker) }
            illegal { block(other to attacker) }
            block(other to second)
        }
        rule("400.7", "can't block one attacker, until it is a new object") {
            val attacker = you.controls(creature(2, 2, Keyword.HASTE))
            val blocker = opponent.controls(bear)
            you.does(blocker, attacker) { it, a -> Effects.CantBlock(it, attacker = a) }
            you.does(attacker) { Effects.Move(it, Zone.EXILE) then Effects.Move(it, Zone.BATTLEFIELD) }
            attack(attacker)
            block(blocker to attacker)
        }
        fact("all of them can't block, or can't be blocked") {
            val blocker = opponent.controls(bear)
            val attacker = you.controls(bear)
            you.does(Effects.CantBeBlockedGroup(Group(creatures.youControl())))
            attack(attacker)
            illegal { block(blocker to attacker) }
            advanceToNextTurn()
            opponent.does(Effects.CantBlockGroup(Group(creatures)))
            attack(blocker)
            illegal { block(attacker to blocker) }
        }
        fact("can be blocked only by some") {
            val attacker = you.controls(bear)
            val (red, green) = opponent.controls(creature(1, 1, cost = "{R}")) to opponent.controls(creature(1, 1, cost = "{G}"))
            you.does(attacker) { Effects.GrantCantBeBlockedExceptBy(it, creatures.withColor(Color.RED)) }
            attack(attacker)
            illegal { block(green to attacker) }
            block(red to attacker)
        }
        fact("can be blocked only by a color, or not by the chosen color") {
            val (attacker, second) = List(2) { you.controls(bear) }
            val (red, green) = opponent.controls(creature(1, 9, cost = "{R}")) to opponent.controls(creature(1, 1, cost = "{G}"))
            you.does(second) { Effects.ChooseColorThen(Effects.GrantCantBeBlockedByChosenColor(it)) }
            chooseColor(Color.RED)
            attack(attacker, second)
            illegal { block(red to second) }
            block(red to attacker, green to second)
            advanceToNextTurn()
            opponent.does(Effects.GrantCantBeBlockedExceptByColor(Group(creatures.youControl()), Color.BLUE))
            attack(red)
            illegal { block(attacker to red) }
        }
        rule("508.1d", "must attack if able") {
            you.controls(bear)
            you.does(Effects.MustAttackGroup(Group(creatures)))
            advanceTo(Step.DECLARE_ATTACKERS)
            illegal { attack() }
        }
        rule("508.1d", "a taunted player's creatures attack during that player's next turn") {
            opponent.controls(bear)
            you.does(opponent) { Effects.Taunt(it) }
            advanceTo(Step.BEGIN_COMBAT, opponent)
            illegal { attack() }
        }
        rule("509.1c", "must block if able, and must be blocked") {
            val attacker = you.controls(bear)
            opponent.controls(bear)
            you.does(attacker) { Effects.MustBeBlocked(it) }
            attack(attacker)
            illegal { block() }
        }
        rule("509.1c", "a requirement for this combat expires before an extra combat") {
            val guard = you.controls(creature(1, 4, Keyword.VIGILANCE))
            val wall = opponent.controls(creature(1, 4))
            attack(guard)
            you.does(guard) { Effects.MustBeBlocked(it, allCreatures = false, duration = Duration.EndOfCombat) }
            you.does(Effects.AddCombatPhaseAfter(ExtraPhaseAnchor.ThisPhase))
            illegal { block() }
            block(wall to guard)
            advanceTo(Step.END_COMBAT)
            pass()
            pass()
            attack(guard)
            block()
            combatDamage()
            opponent.life shouldBe 19
        }
        rule("509.1c", "a creature, or every creature, blocks if able") {
            val attacker = you.controls(bear)
            val blocker = opponent.controls(bear)
            you.does(blocker) { Effects.MarkMustBlockThisTurn(it) }
            attack(attacker)
            illegal { block() }
            block(blocker to attacker)
        }
        rule("509.1c", "every creature blocks if able, or one blocks one attacker") {
            val (attacker, second) = List(2) { you.controls(bear) }
            val blocker = opponent.controls(bear)
            you.does(blocker, attacker) { b, a -> Effects.ForceBlock(b, a) }
            you.does(Effects.MustBlockGroup(Group(creatures)))
            attack(attacker, second)
            illegal { block() }
            illegal { block(blocker to second) }
            block(blocker to attacker)
        }
        fact("a lone blocker must satisfy either of two competing block requirements") {
            val (one, other) = List(2) { you.controls(bear) }
            val blocker = opponent.controls(bear)
            for (attacker in listOf(one, other)) {
                you.does(blocker, attacker) { b, a -> Effects.ForceBlock(b, a) }
            }
            attack(one, other)
            illegal { block() }
            legal { block(blocker to one) }
            block(blocker to other)
        }
        fact("no more than some number of blockers") {
            val (one, two) = List(2) { you.controls(bear) }
            val (a, b) = List(2) { opponent.controls(bear) }
            you.does(Effects.BlockerCountLimitThisCombat(1))
            attack(one, two)
            illegal { block(a to one, b to two) }
            block(a to one)
        }
        fact("attacking doesn't cause them to tap") {
            val attacker = you.controls(bear)
            you.does(Effects.AttacksWithoutTappingGroup(Group(creatures), Duration.EndOfTurn))
            attack(attacker)
            attacker.isTapped shouldBe false
        }
        fact("a tax on attacking or blocking for each creature of a type") {
            val attacker = you.controls(bear)
            opponent.controls(creature(1, 1, type = "Creature — Rat"))
            you.does(attacker) { Effects.GrantAttackBlockTaxPerCreatureType(it, "Rat", "{1}") }
            attack(attacker)
            declineToPay()
            combatDamage()
            opponent.life shouldBe 20
        }
        rule("508.1d", "attack a certain player this combat", players = 3) {
            val brute = you.controls(creature(2, 2))
            advanceTo(Step.BEGIN_COMBAT)
            you.does(brute, thirdPlayer) { it, player -> Effects.MarkMustAttackThisCombat(it, player) }
            illegal { attack(brute, defender = opponent) }
            attack(brute, defender = thirdPlayer)
        }
    }

    section("While it happens") {
        rule("509.1h", "an effect can make an attacker blocked, with no creature blocking it") {
            val attacker = you.controls(bear)
            attack(attacker)
            block()
            you.does(attacker) { Effects.BecomeBlocked(it) }
            combatDamage()
            opponent.life shouldBe 20
        }
        rule("506.4", "a creature removed from combat deals no combat damage") {
            val attacker = you.controls(bear)
            attack(attacker)
            you.does(attacker) { Effects.RemoveFromCombat(it) }
            combatDamage()
            opponent.life shouldBe 20
        }
        fact("a creature put onto the block") {
            val attacker = you.controls(bear)
            val late = opponent.controls(creature(1, 4))
            attack(attacker)
            block()
            you.does(late, attacker) { b, a -> Effects.BecomeBlocking(b, a) }
            combatDamage()
            late.damage shouldBe 2
            opponent.life shouldBe 20
        }
        fact("a creature can block any number of attackers, this turn only") {
            val attackers = List(2) { you.controls(creature(1, 9)) }
            val wall = opponent.controls(creature(0, 9))
            val both = attackers.map { wall to it }.toTypedArray()
            attack(*attackers.toTypedArray())
            opponent.does(wall) { Effects.GrantStaticAbility(CanBlockAnyNumber(), it, Duration.EndOfTurn, gainsAbility = false) }
            block(*both)
            combatDamage()
            (wall.damage to opponent.life) shouldBe (2 to 20)
            advanceTo(Step.PRECOMBAT_MAIN, you)
            attack(*attackers.toTypedArray())
            illegal { block(*both) }
        }
        fact("two blockers swap what they block") {
            val (small, big) = you.controls(creature(1, 1)) to you.controls(creature(5, 5))
            val (x, y) = List(2) { opponent.controls(creature(0, 9)) }
            attack(small, big)
            block(x to small, y to big)
            you.casts(instant {
                targets(TargetFilter.Creature, count = 2)
                effect = Effects.SwapBlockingAssignments()
            }, x, y)
            resolve()
            combatDamage()
            listOf(x.damage, y.damage) shouldBe listOf(5, 1)
        }
        fact("a keyword for whatever a creature blocked") {
            val attacker = you.controls(bear)
            val blocker = opponent.controls(bear)
            attack(attacker)
            block(blocker to attacker)
            you.does(blocker) { Effects.GrantKeywordToAttackersBlockedBy(Keyword.FIRST_STRIKE, it) }
            (attacker has Keyword.FIRST_STRIKE) shouldBe true
        }
        fact("you choose how creatures block this turn") {
            val attacker = you.controls(bear)
            val blocker = opponent.controls(creature(0, 1))
            you.does(Effects.ChooseBlockersThisTurn())
            attack(attacker)
            advanceTo(Step.DECLARE_BLOCKERS)
            com.wingedsheep.engine.mechanics.combat.CombatDeclarationControl.inputActorFor(state, opponent.id) shouldBe you.id
            submit(DeclareBlockers(opponent.id, mapOf(blocker.id to listOf(attacker.id))))
            combatDamage()
            blocker.inGraveyard shouldBe true
        }
        fact("blockers are dealt into piles at random") {
            val attacker = you.controls(bear)
            val wall = opponent.controls(creature(0, 5))
            you.does(Effects.RandomizedBlockerPiles())
            attack(attacker)
            block()
            answer(PilesSplitResponse(pending<SplitPilesDecision>().id, listOf(listOf(wall.id))))
            combatDamage()
            wall.damage shouldBe 2
            you.does(Effects.GainLife(DynamicAmounts.guessesOrPilesThisTurn()))
            you.life shouldBe 21 // the spell caused piles
        }
        rule("702.171b", "becoming saddled, and becoming crewed") {
            val mount = you.controls(creature(1, 1, type = "Creature — Mount"))
            you.does(mount) { Effects.BecomeSaddled(it) }
            matching(com.wingedsheep.sdk.scripting.predicates.StatePredicate.IsSaddled) shouldBe setOf(mount)
        }
        rule("508.7a", "an attacker turned on another player", players = 3) {
            val bear = you.controls(creature(2, 2))
            attack(bear, defender = opponent)
            you.does(bear) { Effects.ReselectAttackDefender(it) }
            chooseTargets(thirdPlayer)
            combatDamage()
            (opponent.life to thirdPlayer.life) shouldBe (20 to 18)
        }
    }

    section("Two banks of a river") {
        rule("509.1b", "blocked only by creatures of one pile, or by fliers") {
            val attacker = you.controls(creature(2, 2))
            val (left, right) = List(2) { opponent.controls(creature(1, 1)) }
            val flier = opponent.controls(creature(1, 1, Keyword.FLYING))
            you.does(attacker) {
                Effects.Pipeline {
                    val pile = chooseExactly(1, gather(Filter.Creature.opponentControls().withoutKeyword(Keyword.FLYING)))
                    run(Effects.GrantCantBeBlockedExceptByCollection(it, pile, Filter.Creature.withKeyword(Keyword.FLYING), Duration.EndOfTurn))
                }
            }
            choose(left)
            advanceTo(Step.DECLARE_ATTACKERS)
            attack(attacker)
            advanceTo(Step.DECLARE_BLOCKERS)
            illegal { block(right to attacker) }
            block(left to attacker, flier to attacker)
        }
    }
})
