package com.wingedsheep.rules.combat

import com.wingedsheep.engine.core.Concede
import com.wingedsheep.engine.core.CombatResolutionDecision
import com.wingedsheep.engine.core.DeclareAttackers
import com.wingedsheep.engine.core.DeclareBlockers
import com.wingedsheep.rules.support.*
import com.wingedsheep.sdk.core.*
import com.wingedsheep.sdk.dsl.*
import com.wingedsheep.sdk.scripting.*
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.*
import com.wingedsheep.sdk.scripting.predicates.StatePredicate
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import io.kotest.matchers.shouldBe

/** The combat phase itself: declaring, restrictions and requirements, and assigning damage. */
class CombatRulesTest : RulesTest({

    section("Declaring attackers") {
        rule("508.1", "only in the declare attackers step") {
            val bear = you.controls(creature(2, 2))
            illegal { submit(DeclareAttackers(you.id, mapOf(bear.id to opponent.id))) }
        }
        rule("508.8", "without attackers, the step still has priority, and blocks and damage are skipped") {
            advanceTo(Step.DECLARE_ATTACKERS)
            pass()
            step shouldBe Step.DECLARE_ATTACKERS
            pass()
            step shouldBe Step.END_COMBAT
        }
        rule("508.1a", "tapped and summoning-sick creatures can't attack") {
            illegal { attack(you.controls(creature(2, 2), tapped = true)) }
            illegal { attack(you.controls(creature(2, 2), summoningSick = true)) }
        }
        rule("508.1d", "a creature that must attack can't stay home") {
            you.controls(creature(2, 2) { staticAbility { ability = MustAttack() } })
            illegal { attack() }
        }
        rule("508.1d", "a goaded creature must attack somebody other than the player who goaded it", players = 3) {
            val brute = you.controls(creature(2, 2))
            advanceTo(Step.PRECOMBAT_MAIN, thirdPlayer)
            thirdPlayer.resolves(targeting(TargetFilter.Creature) { Effects.Goad(it) }, brute)
            advanceTo(Step.PRECOMBAT_MAIN, you)
            illegal { attack(brute, defender = thirdPlayer) }
            attack(brute, defender = opponent)
        }
        rule("508.1h", "an attack tax must be paid for each attacker") {
            val bears = List(2) { you.controls(creature(2, 2)) }
            opponent.controls(static(AttackTax(DynamicAmounts.fixed(2))))
            attack(*bears.toTypedArray())
            payMana("{4}")
            you.floatingMana shouldBe 0
        }
    }

    section("Declaring blockers") {
        rule("509.1a", "a tapped creature can't block") {
            val bear = you.controls(creature(2, 2))
            val guard = opponent.controls(creature(2, 2), tapped = true)
            attack(bear)
            illegal { block(guard to bear) }
        }
        rule("509.1a", "a creature blocks only one attacker") {
            val bears = List(2) { you.controls(creature(2, 2)) }
            val guard = opponent.controls(creature(2, 2))
            attack(*bears.toTypedArray())
            illegal { block(guard to bears[0], guard to bears[1]) }
        }
        rule("509.1b", "an effect can let a creature block an additional attacker") {
            val bears = List(2) { you.controls(creature(2, 2)) }
            val guard = opponent.controls(creature(0, 5) {
                staticAbility { ability = CanBlockAdditionalForCreatureGroup(1, GroupFilter.source()) }
            })
            attack(*bears.toTypedArray())
            block(guard to bears[0], guard to bears[1])
            combatDamage()
            guard.damage shouldBe 4
        }
        rule("509.1c", "a creature that must be blocked can't be ignored by a creature able to block it") {
            val lure = you.controls(creature(1, 1) { staticAbility { ability = MustBeBlocked() } })
            val bear = opponent.controls(creature(2, 2))
            attack(lure)
            illegal { block() }
            legal { block(bear to lure) }
            opponent.does(lure) { Effects.RemoveAllAbilities(it) }
            block()
        }
        rule("802.4b", "each defending player blocks only what attacks them, in turn, before anybody gets priority", players = 3) {
            val (one, two) = List(2) { you.controls(creature(2, 2)) }
            val (guard, wall) = opponent.controls(creature(0, 3)) to thirdPlayer.controls(creature(0, 3))
            attackEach(one to opponent, two to thirdPlayer)
            advanceTo(Step.DECLARE_BLOCKERS)
            illegal { block(guard to two) }
            submit(DeclareBlockers(opponent.id, mapOf(guard.id to listOf(one.id))))
            state.priorityPlayerId shouldBe thirdPlayer.id
            illegal { pass() }
            submit(DeclareBlockers(thirdPlayer.id, mapOf(wall.id to listOf(two.id))))
            state.priorityPlayerId shouldBe you.id
            combatDamage()
            listOf(guard.damage, wall.damage, opponent.life, thirdPlayer.life) shouldBe listOf(2, 2, 20, 20)
        }
        rule("509.1b", "a restriction beats a requirement") {
            val lure = you.controls(creature(1, 1, Keyword.FLYING) { staticAbility { ability = MustBeBlocked() } })
            opponent.controls(creature(2, 2))
            attack(lure)
            block()
            combatDamage()
            opponent.life shouldBe 19
        }
        rule("509.1a", "only the player under attack blocks", players = 3) {
            val bear = you.controls(creature(2, 2))
            val (guard, bystander) = opponent.controls(creature(2, 2)) to thirdPlayer.controls(creature(2, 2))
            attack(bear, defender = opponent)
            advanceTo(Step.DECLARE_BLOCKERS)
            illegal { submit(DeclareBlockers(thirdPlayer.id, mapOf(bystander.id to listOf(bear.id)))) }
            illegal { submit(DeclareBlockers(opponent.id, mapOf(bystander.id to listOf(bear.id)))) }
            block(guard to bear)
        }
    }

    section("Combat damage") {
        rule("510.2", "damage is dealt simultaneously, so equal creatures trade") {
            val mine = you.controls(creature(2, 2))
            val theirs = opponent.controls(creature(2, 2))
            attack(mine)
            block(theirs to mine)
            combatDamage()
            (mine.inGraveyard to theirs.inGraveyard) shouldBe (true to true)
        }
        rule("510.1c", "the attacker divides its damage among its blockers as its controller chooses") {
            val giant = you.controls(creature(4, 4))
            val first = opponent.controls(creature(0, 3))
            val second = opponent.controls(creature(0, 3))
            attack(giant)
            block(first to giant, second to giant)
            assign((giant to first) to 1, (giant to second) to 3)
            combatDamage()
            first.damage shouldBe 1
            second.inGraveyard shouldBe true
        }
        rule("510.1c", "but it assigns all of it") {
            val giant = you.controls(creature(4, 4))
            val (first, second) = List(2) { opponent.controls(creature(0, 3)) }
            attack(giant)
            block(first to giant, second to giant)
            advanceToDecision()
            illegal { assign((giant to first) to 1, (giant to second) to 1) }
            illegal { assign((giant to first) to 0) }
            assign((giant to first) to 4)
            combatDamage()
            listOf(first.inGraveyard, second.onBattlefield, second.damage == 0) shouldBe listOf(true, true, true)
        }
        rule("510.1c", "and so does one with a single blocker, beside a trampler with the same one") {
            val (ogre, rhino) = you.controls(creature(3, 3)) to you.controls(creature(4, 4, Keyword.TRAMPLE))
            val wall = opponent.controls(creature(0, 5) { staticAbility { ability = CanBlockAnyNumber() } })
            attack(ogre, rhino)
            block(wall to ogre, wall to rhino)
            advanceToDecision()
            illegal { assign((ogre to wall) to 0, (rhino to wall) to 4) }
            illegal { assign((ogre to wall) to 3, (rhino to wall) to 2) }
            assign((ogre to wall) to 3, (rhino to wall) to 2, (rhino to opponent) to 2)
            combatDamage()
            (wall.inGraveyard to opponent.life) shouldBe (true to 18)
        }
        rule("510.1d", "as does a creature blocking more than one") {
            val (one, other) = List(2) { you.controls(creature(0, 9)) }
            val wall = opponent.controls(creature(5, 5) { staticAbility { ability = CanBlockAnyNumber() } })
            attack(one, other)
            block(wall to one, wall to other)
            advanceToDecision()
            illegal { assign((wall to one) to 1, (wall to other) to 1) }
            assign((wall to one) to 1, (wall to other) to 4)
            combatDamage()
            (one.damage to other.damage) shouldBe (1 to 4)
        }
        rule("510.1c", "nobody is asked about a creature with a single blocker, whoever divides the trampler's beside it") {
            val (ogre, rhino) = you.controls(creature(3, 3)) to you.controls(creature(4, 4, Keyword.TRAMPLE))
            val wall = opponent.controls(creature(0, 9) { staticAbility { ability = CanBlockAnyNumber() } })
            val bander = opponent.controls(creature(0, 9, Keyword.BANDING))
            attack(ogre, rhino)
            block(wall to ogre, wall to rhino, bander to rhino)
            advanceToDecision()
            pending<CombatResolutionDecision>().playerId shouldBe opponent.id
            assign((rhino to bander) to 4)
            decision shouldBe null
            combatDamage()
            (wall.damage to bander.damage) shouldBe (3 to 4)
        }
        rule("506.4c", "a trampler whose planeswalker is gone assigns all of it to its blockers") {
            val rhino = you.controls(creature(7, 7, Keyword.TRAMPLE))
            val walker = opponent.controls(planeswalker(5))
            val walls = List(2) { opponent.controls(creature(0, 2)) }
            attack(rhino, defender = walker)
            block(walls[0] to rhino, walls[1] to rhino)
            you.resolves(destroySpell, walker)
            advanceToDecision()
            pending<CombatResolutionDecision>().edges.map { it.targetId to it.amount } shouldBe
                listOf(walls[0].id to 2, walls[1].id to 5)
            assign((rhino to walls[0]) to 6, (rhino to walls[1]) to 1)
            combatDamage()
            (walls.map { it.onBattlefield } to opponent.life) shouldBe (listOf(false, true) to 20)
        }
        rule("510.1c", "a blocked creature deals no damage once its blocker is gone") {
            val giant = you.controls(creature(4, 4))
            val chump = opponent.controls(creature(1, 1))
            attack(giant)
            block(chump to giant)
            you.resolves(destroySpell, chump)
            combatDamage()
            opponent.life shouldBe 20
        }
        rule("510.1b", "an unblocked creature damages the planeswalker it attacks, not the player") {
            val bear = you.controls(creature(2, 2))
            val walker = opponent.controls(planeswalker(5))
            attack(bear, defender = walker)
            combatDamage()
            walker.counters(CounterType.LOYALTY) shouldBe 3
            opponent.life shouldBe 20
            advanceToNextTurn(); advanceTo(Step.PRECOMBAT_MAIN, whose = you)
            attack(bear, you.controls(creature(1, 1)), defender = walker)
            combatDamage()
            (walker.onBattlefield to opponent.life) shouldBe (false to 20)
        }
        rule("510.1a", "an effect can make a creature assign damage equal to its toughness") {
            you.controls(static(AssignDamageEqualToToughness(GroupFilter.AllCreaturesYouControl)))
            val wall = you.controls(creature(1, 5))
            attack(wall)
            combatDamage()
            opponent.life shouldBe 15
        }
        rule("510.2", "unqualified damage to you triggers once for simultaneous hits") {
            opponent.controls(enchantment { countsEach(Triggers.you.isDealtDamage()) })
            attack(you.controls(creature(2, 2)), you.controls(creature(3, 3)))
            combatDamage()
            opponent.counters(CounterType.ENERGY) shouldBe 1
        }
        rule("603.2c", "damage to you by a creature triggers once per creature") {
            opponent.controls(enchantment { countsEach(Triggers.you.isDealtDamage(by = GameObjectFilter.Creature)) })
            attack(you.controls(creature(2, 2)), you.controls(creature(3, 3)))
            combatDamage()
            opponent.counters(CounterType.ENERGY) shouldBe 2
        }
        rule("510.2", "all of it at once: being dealt damage by two creatures triggers once") {
            val ogre = you.controls(creature(3, 9) { countsEach(Triggers.self.isDealtDamage()) })
            val pair = List(2) { opponent.controls(creature(0, 5)) } + opponent.controls(creature(2, 2)) + opponent.controls(creature(1, 1))
            attack(ogre)
            block(*pair.map { it to ogre }.toTypedArray())
            advanceTo(Step.COMBAT_DAMAGE)
            if (decision != null) assign((ogre to pair[0]) to 3)
            combatDamage()
            you.counters(CounterType.ENERGY) shouldBe 1
        }
        rule("510.1c", "two tramplers blocked by one creature share its lethal damage, and it divides its own between them") {
            val (one, other) = List(2) { you.controls(creature(8, 4, Keyword.TRAMPLE)) }
            val wall = opponent.controls(creature(5, 6) { staticAbility { ability = CanBlockAnyNumber() } })
            attack(one, other)
            block(wall to one, wall to other)
            assign((one to wall) to 6, (one to opponent) to 2, (other to wall) to 0, (other to opponent) to 8)
            assign((wall to one) to 1, (wall to other) to 4)
            combatDamage()
            (opponent.life to wall.inGraveyard) shouldBe (10 to true)
            (one.damage to other.inGraveyard) shouldBe (1 to true)
        }
        fun Game.wall(power: Int, toughness: Int, vararg keywords: Keyword) =
            opponent.controls(creature(power, toughness, *keywords) { staticAbility { ability = CanBlockAnyNumber() } })
        fun Game.asked() = pending<CombatResolutionDecision>().playerId
        rule("702.22j", "the defending player divides freely what a trampler beside it would count as lethal, so goes first") {
            val (trampler, beside) = you.controls(creature(5, 5, Keyword.TRAMPLE)) to you.controls(creature(3, 3))
            val (shared, bander) = wall(0, 3) to opponent.controls(creature(2, 5, Keyword.BANDING))
            attack(trampler, beside)
            block(shared to trampler, shared to beside, bander to beside)
            advanceToDecision()
            asked() shouldBe opponent.id
            assign((beside to bander) to 3)
            asked() shouldBe you.id
            illegal { assign((trampler to opponent) to 5) }
            assign((trampler to shared) to 3, (trampler to opponent) to 2)
            combatDamage()
            listOf(bander.damage, shared.inGraveyard, opponent.life) shouldBe listOf(3, true, 18)
        }
        rule("702.19b", "a trampler counts what the defending player assigned to the same creature") {
            val (trampler, beside) = you.controls(creature(5, 5, Keyword.TRAMPLE)) to you.controls(creature(3, 3))
            val (shared, bander) = wall(0, 3) to opponent.controls(creature(2, 5, Keyword.BANDING))
            attack(trampler, beside)
            block(shared to trampler, shared to beside, bander to beside)
            assign((beside to shared) to 3)
            assign((trampler to opponent) to 5)
            combatDamage()
            listOf(bander.damage, shared.inGraveyard, opponent.life) shouldBe listOf(0, true, 15)
        }
        rule("702.22j", "a trampler the defending player divides for waits for the active player the same way") {
            val (trampler, beside) = you.controls(creature(5, 5, Keyword.TRAMPLE)) to you.controls(creature(3, 3))
            val shared = wall(0, 3)
            val (bander, other) = opponent.controls(creature(0, 1, Keyword.BANDING)) to opponent.controls(creature(0, 5))
            attack(trampler, beside)
            block(shared to trampler, shared to beside, bander to trampler, other to beside)
            advanceToDecision()
            asked() shouldBe you.id
            assign((beside to other) to 3)
            asked() shouldBe opponent.id
            illegal { assign((trampler to bander) to 1, (trampler to opponent) to 4) }
            assign((trampler to bander) to 5)
            combatDamage()
            listOf(shared.damage, other.damage, bander.inGraveyard, opponent.life) shouldBe listOf(0, 3, true, 20)
        }
        rule("702.19b", "of two tramplers over one creature with different players dividing, the first counts only its own") {
            val (yours, theirs) = List(2) { you.controls(creature(5, 5, Keyword.TRAMPLE)) }
            val (shared, bander) = wall(0, 3) to opponent.controls(creature(0, 9, Keyword.BANDING))
            attack(yours, theirs)
            block(shared to yours, shared to theirs, bander to theirs)
            advanceToDecision()
            asked() shouldBe you.id
            illegal { assign((yours to opponent) to 5) }
            assign((yours to shared) to 3, (yours to opponent) to 2)
            assign((theirs to bander) to 5)
            combatDamage()
            listOf(shared.inGraveyard, bander.damage, opponent.life) shouldBe listOf(true, 5, 18)
        }
        rule("702.22k", "nor does a blocker's damage the active player divides hold anybody back") {
            val (trampler, beside) = you.controls(creature(5, 5, Keyword.TRAMPLE)) to you.controls(creature(3, 9, Keyword.BANDING))
            val (shared, bander) = wall(4, 3) to opponent.controls(creature(0, 5, Keyword.BANDING))
            attack(trampler, beside)
            block(shared to trampler, shared to beside, bander to beside)
            assign((beside to bander) to 3)
            asked() shouldBe you.id
            assign((shared to beside) to 4, (trampler to shared) to 3, (trampler to opponent) to 2)
            combatDamage()
            listOf(trampler.damage, beside.damage, bander.damage, opponent.life) shouldBe listOf(0, 4, 3, 18)
        }
        rule("702.22j", "the defending player's blockers are divided along with the attackers it divides for") {
            val (trampler, beside) = you.controls(creature(5, 5, Keyword.TRAMPLE)) to you.controls(creature(3, 9))
            val (shared, bander) = wall(4, 3) to opponent.controls(creature(0, 5, Keyword.BANDING))
            attack(trampler, beside)
            block(shared to trampler, shared to beside, bander to beside)
            assign((beside to bander) to 3, (shared to trampler) to 1, (shared to beside) to 3)
            asked() shouldBe you.id
            assign((trampler to shared) to 3, (trampler to opponent) to 2)
            combatDamage()
            listOf(trampler.damage, beside.damage, bander.damage, opponent.life) shouldBe listOf(1, 3, 3, 18)
        }
        rule("702.19b", "of three players dividing, a trampler counts what one assigned and not what another has yet to", players = 3) {
            val (over, contested, across) = List(3) { you.controls(creature(5, 5, Keyword.TRAMPLE)) }
            val beside = you.controls(creature(3, 3))
            val (shared, farShared) = wall(0, 3) to thirdPlayer.controls(creature(0, 3) { staticAbility { ability = CanBlockAnyNumber() } })
            val (bander, farBander) = listOf(opponent, thirdPlayer).map { it.controls(creature(0, 9, Keyword.BANDING)) }
            attackEach(over to opponent, contested to opponent, across to thirdPlayer, beside to thirdPlayer)
            block(shared to over, shared to contested, bander to contested)
            block(farShared to across, farShared to beside, farBander to beside)
            advanceToDecision()
            asked() shouldBe thirdPlayer.id
            pending<CombatResolutionDecision>().undecidedSourceIds shouldBe setOf(over.id, contested.id, across.id)
            assign((beside to farShared) to 3)
            asked() shouldBe you.id
            pending<CombatResolutionDecision>().undecidedSourceIds shouldBe setOf(contested.id)
            illegal { assign((over to opponent) to 5, (across to thirdPlayer) to 5) }
            assign((over to shared) to 3, (over to opponent) to 2, (across to thirdPlayer) to 5)
            asked() shouldBe opponent.id
            pending<CombatResolutionDecision>().undecidedSourceIds shouldBe emptySet()
            assign((contested to bander) to 5)
            combatDamage()
            listOf(opponent.life, thirdPlayer.life, bander.damage, shared.inGraveyard, farShared.inGraveyard) shouldBe listOf(18, 15, 5, true, true)
        }
    }

    section("Lethal damage from several attackers") {
        fun Game.wall(toughness: Int, vararg keywords: Keyword) =
            opponent.controls(creature(0, toughness, *keywords) { staticAbility { ability = CanBlockAnyNumber() } })
        rule("702.2c", "a trampler counts another attacker's deathtouch damage to the same blocker as lethal") {
            val (trampler, snake) = you.controls(creature(5, 5, Keyword.TRAMPLE)) to you.controls(creature(1, 1, Keyword.DEATHTOUCH))
            val shared = wall(3)
            attack(trampler, snake)
            block(shared to trampler, shared to snake)
            assign((trampler to opponent) to 5)
            combatDamage()
            (shared.inGraveyard to opponent.life) shouldBe (true to 15)
        }
        rule("702.2c", "but only where that attacker assigns some") {
            val (trampler, snake) = you.controls(creature(5, 5, Keyword.TRAMPLE)) to you.controls(creature(1, 1, Keyword.DEATHTOUCH))
            val (shared, other) = wall(3) to wall(3)
            attack(trampler, snake)
            block(shared to trampler, shared to snake, other to snake)
            advanceToDecision()
            illegal { assign((snake to other) to 1, (trampler to opponent) to 5) }
            assign((snake to shared) to 1, (trampler to opponent) to 5)
            combatDamage()
            listOf(shared.inGraveyard, other.inGraveyard, opponent.life) shouldBe listOf(true, false, 15)
        }
        rule("702.19b", "each of the trampler's other blockers still needs its own") {
            val (trampler, snake) = you.controls(creature(5, 5, Keyword.TRAMPLE)) to you.controls(creature(1, 1, Keyword.DEATHTOUCH))
            val (shared, other) = wall(3) to wall(3)
            attack(trampler, snake)
            block(shared to trampler, shared to snake, other to trampler)
            advanceToDecision()
            illegal { assign((trampler to other) to 2, (trampler to opponent) to 3) }
            assign((trampler to other) to 3, (trampler to opponent) to 2)
            combatDamage()
            listOf(shared.inGraveyard, other.inGraveyard, opponent.life) shouldBe listOf(true, true, 18)
        }
        rule("702.2c", "a deathtouch trampler doesn't make another attacker's ordinary damage lethal") {
            val (trampler, beside) = you.controls(creature(5, 5, Keyword.TRAMPLE, Keyword.DEATHTOUCH)) to you.controls(creature(1, 1))
            val shared = wall(3)
            attack(trampler, beside)
            block(shared to trampler, shared to beside)
            advanceToDecision()
            illegal { assign((trampler to opponent) to 5) }
            assign((trampler to shared) to 1, (trampler to opponent) to 4)
            combatDamage()
            (shared.inGraveyard to opponent.life) shouldBe (true to 16)
        }
        rule("702.19b", "deathtouch damage that will be prevented counts all the same") {
            val (trampler, snake) = you.controls(creature(5, 5, Keyword.TRAMPLE)) to
                you.controls(creature(1, 1, Keyword.DEATHTOUCH, cost = "{G}"))
            val shared = opponent.controls(creature(0, 3) {
                staticAbility { ability = CanBlockAnyNumber() }
                keywordAbility(KeywordAbility.protectionFrom(Color.GREEN))
            })
            attack(trampler, snake)
            block(shared to trampler, shared to snake)
            assign((trampler to opponent) to 5)
            combatDamage()
            (shared.damage to opponent.life) shouldBe (0 to 15)
        }
        rule("702.19b", "a blocker that survived lethal damage in the first-strike step needs no more") {
            val trampler = you.controls(creature(3, 3, Keyword.TRAMPLE, Keyword.DOUBLE_STRIKE))
            val guard = wall(3, Keyword.INDESTRUCTIBLE)
            attack(trampler)
            block(guard to trampler)
            assign((trampler to guard) to 3)
            assign((trampler to opponent) to 3)
            combatDamage()
            (guard.damage to opponent.life) shouldBe (3 to 17)
        }
    }

    section("What combat damage sets off") {
        rule("603.10", "a creature that dies in combat was still there for what that damage did") {
            val watcher = you.controls(creature(2, 2) {
                countsEach(Triggers.you.gainsLife())
                countsEach(Triggers.a(GameObjectFilter.Creature).dealsCombatDamage(Recipient.AnyPlayer))
            })
            val linker = you.controls(creature(2, 2, Keyword.LIFELINK))
            val wall = opponent.controls(creature(3, 3))
            attack(watcher, linker)
            block(wall to watcher)
            combatDamage()
            (watcher.inGraveyard to you.counters(CounterType.ENERGY)) shouldBe (true to 2)
        }
        rule("704.3", "a player dealt lethal combat damage loses before anything it set off resolves") {
            you.controls(enchantment {
                triggeredAbility {
                    trigger = Triggers.a(GameObjectFilter.Creature).dealsCombatDamage(Recipient.AnyPlayer)
                    effect = Effects.GainLife(5, EffectTarget.PlayerRef(Player.EachOpponent))
                }
            })
            attack(you.controls(creature(20, 20)))
            block()
            repeat(2) { pass() }
            (state.gameOver to state.winnerId) shouldBe (true to you.id)
            state.priorityPlayerId shouldBe null
        }
    }

    section("Leaving combat") {
        rule("506.4", "a creature that changes controllers is removed from combat") {
            val giant = you.controls(creature(4, 4))
            attack(giant)
            opponent.resolves(targeting(TargetFilter.Creature) { Effects.GainControl(it) }, giant)
            combatDamage()
            (you.life to opponent.life) shouldBe (20 to 20)
        }
        rule("509.1h", "an attacker stays blocked when its last blocker leaves, until it leaves combat itself") {
            val giant = you.controls(creature(4, 4))
            val chump = opponent.controls(creature(1, 1))
            attack(giant)
            block(chump to giant)
            you.does(chump) { Effects.Destroy(it) }
            matching(StatePredicate.IsBlocked) shouldBe setOf(giant)
            you.does(giant) { Effects.RemoveFromCombat(it) }
            matching(StatePredicate.IsBlocked) shouldBe emptySet()
        }
        rule("509.1h", "an attacker stays blocked when its blocker leaves the game with its owner", players = 3) {
            val giant = you.controls(creature(4, 4))
            val chump = thirdPlayer.controls(creature(1, 1))
            opponent.does(chump) { Effects.GainControl(it) }
            attack(giant, defender = opponent)
            block(chump to giant)
            driver.submit(Concede(thirdPlayer.id)).error shouldBe null
            chump.onBattlefield shouldBe false
            combatDamage()
            opponent.life shouldBe 20
        }
        rule("506.4b", "tapping a blocker doesn't stop its damage") {
            val bear = you.controls(creature(2, 2))
            val guard = opponent.controls(creature(2, 2))
            attack(bear)
            block(guard to bear)
            you.resolves(targeting(TargetFilter.Creature) { Effects.Tap(it) }, guard)
            combatDamage()
            bear.inGraveyard shouldBe true
        }
    }

    section("Additional combat phases") {
        rule("500.8", "a creature with vigilance can attack in both") {
            val guard = you.controls(creature(2, 2, Keyword.VIGILANCE))
            attack(guard)
            you.resolves(spell(Effects.AddCombatPhaseAfter(com.wingedsheep.sdk.scripting.effects.ExtraPhaseAnchor.ThisPhase)))
            advanceTo(Step.END_COMBAT)
            pass(); pass()
            attack(guard)
            combatDamage()
            opponent.life shouldBe 16
        }
        rule("500.8", "one added too late in the turn doesn't wait for the next") {
            you.controls(enchantment { countsEach(Triggers.anyPlayer.beginningOf(Step.BEGIN_COMBAT)) })
            advanceTo(Step.END, whose = you)
            you.does(Effects.AddCombatPhase)
            advanceTo(Step.PRECOMBAT_MAIN, whose = opponent)
            val before = you.counters(CounterType.ENERGY)
            advanceTo(Step.END, whose = opponent)
            you.counters(CounterType.ENERGY) - before shouldBe 1
        }
    }
})
