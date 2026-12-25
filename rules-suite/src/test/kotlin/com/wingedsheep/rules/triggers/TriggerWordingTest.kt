package com.wingedsheep.rules.triggers

import com.wingedsheep.engine.core.*
import com.wingedsheep.rules.support.*
import com.wingedsheep.sdk.core.*
import com.wingedsheep.sdk.dsl.*
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.model.*
import com.wingedsheep.sdk.scripting.*
import com.wingedsheep.sdk.scripting.GameObjectFilter as Filter
import com.wingedsheep.sdk.scripting.conditions.*
import com.wingedsheep.sdk.scripting.costs.*
import com.wingedsheep.sdk.scripting.effects.*
import com.wingedsheep.sdk.scripting.events.*
import com.wingedsheep.sdk.scripting.filters.unified.*
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter as Group
import com.wingedsheep.sdk.scripting.references.*
import com.wingedsheep.sdk.scripting.targets.*
import com.wingedsheep.sdk.scripting.values.*
import com.wingedsheep.sdk.scripting.values.DynamicAmount as Amount
import io.kotest.matchers.*
import io.kotest.matchers.collections.*

/** The last few words of a trigger that make it narrower or wider, each next to an event it leaves out. */
class TriggerWordingTest : RulesTest({
    val creatures = Filter.Creature
    val mine = creatures.youControl()
    val bear = creature(2, 2)
    fun Game.yourAttack(vararg attackers: Obj, defender: Aim = opponent) = attack(*attackers, defender = defender)
    fun Game.theyAttackYou(vararg attackers: Obj, defender: Aim = you) {
        advanceTo(Step.PRECOMBAT_MAIN, whose = opponent)
        attack(*attackers, defender = defender)
    }
    fun doing(cost: AbilityCost = Costs.Free, text: ActivatedAbilityBuilder.() -> Unit = { effect = Effects.Nothing }) =
        artifact { activatedAbility { this.cost = cost; text() } }
    val rock = doing(Costs.Tap) { manaAbility = true; effect = Effects.AddColorlessMana(1) }

    section("Activating") {
        fires("an ability, mana abilities too", Triggers.you.activatesAbility(includeManaAbilities = true), times = 2) {
            you.activates(you.controls(rock)); you.activates(you.controls(doing()))
        }
        fires("an exhaust ability, but not one for mana", Triggers.you.activatesAbility(onceOnlyKind = OnceOnlyAbilityKind.EXHAUST, excludeManaAbilities = true)) {
            you.activates(you.controls(doing { isExhaust = true; effect = Effects.Nothing }))
            you.activates(you.controls(doing { isExhaust = true; manaAbility = true; effect = Effects.AddColorlessMana(1) }))
        }
        fires("a boast ability", Triggers.you.activatesAbility(onceOnlyKind = OnceOnlyAbilityKind.BOAST)) {
            val raider = you.controls(creature(1, 1) { activatedAbility { isBoast = true; cost = Costs.Free; effect = Effects.Nothing } })
            yourAttack(raider)
            you.activates(raider)
        }
        fires("a power-up ability", Triggers.you.activatesAbility(onceOnlyKind = OnceOnlyAbilityKind.POWER_UP)) {
            you.activates(you.controls(creature(1, 1) { activatedAbility { isPowerUp = true; cost = Costs.Free; effect = Effects.Nothing } }))
        }
        fires("a loyalty ability", Triggers.you.activatesAbility(loyalty = true)) {
            you.activates(you.controls(planeswalker(2) { loyaltyAbility(1) { effect = Effects.Nothing } }))
            you.activates(you.controls(doing()))
        }
        fires("an ability with {T} in its cost", Triggers.you.activatesAbility(tapInCost = TapSymbolInCost.WITH)) {
            you.activates(you.controls(doing(Costs.Tap))); you.activates(you.controls(doing()))
        }
        fires("or without", Triggers.you.activatesAbility(tapInCost = TapSymbolInCost.WITHOUT)) {
            you.activates(you.controls(doing(Costs.Tap))); you.activates(you.controls(doing()))
        }
    }

    section("Only the first") {
        fires("time each turn a Vehicle is crewed", Triggers.a().becomesCrewed(firstTimeEachTurn = true), theirs = 1) {
            val vehicle = you.controls(permanent("Artifact — Vehicle") { power = 3; toughness = 3; keywordAbility(KeywordAbility.crew(1)) })
            repeat(2) { val driver = you.controls(bear); you.takes { CrewVehicle(it, vehicle.id, listOf(driver.id)) }; resolve() }
        }
        fires("time each turn a Mount is saddled", Triggers.a().becomesSaddled(firstTimeEachTurn = true), theirs = 1) {
            val mount = you.controls(creature(3, 3) { keywordAbility(KeywordAbility.saddle(1)) })
            repeat(2) { val rider = you.controls(bear); you.takes { SaddleMount(it, mount.id, listOf(rider.id)) }; resolve() }
        }
        fires("time each turn cards go to your graveyard", Triggers.oneOrMore(Filter.Land).putIntoYourGraveyard(firstTimeEachTurn = true)) {
            repeat(2) { you.does(Patterns.Library.mill(2)) }
        }
        fires("time each turn you discard", Triggers.you.discards(batch = true, firstTimeEachTurn = true)) {
            repeat(2) { you.holds(bear); you.does(Patterns.Hand.discardHand()) }
        }
        fires("time each turn you investigate", Triggers.you.investigates(firstTimeEachTurn = true)) {
            repeat(2) { you.does(Effects.Investigate()) }
        }
        fires("time each turn it becomes tapped", Triggers.a(mine).becomesTapped(firstTimeEachTurn = true)) {
            val it = you.controls(bear)
            repeat(2) { _ -> you.does(it) { t -> Effects.Tap(t) then Effects.Untap(t) } }
        }
        itself("one each combat that blocks it", Triggers.self.becomesBlocked(by = creatures, oncePerCombat = true)) {
            yourAttack(it)
            block(opponent.controls(bear) to it, opponent.controls(bear) to it)
        }
        itself("or every creature it blocks or is blocked by", Triggers.self.blocksOrBecomesBlocked(creatures), times = 2) {
            yourAttack(it)
            block(opponent.controls(bear) to it, opponent.controls(bear) to it)
        }
    }

    section("Another, not itself") {
        fun others(words: String, trigger: TriggerSpec, event: Game.(Obj, Obj) -> Unit) = fact("others $words, but not it alone") {
            val watcher = you.controls(creature(2, 2) { countsEach(trigger) })
            event(watcher, you.controls(bear))
            resolve()
            you.counters(CounterType.ENERGY) shouldBe 1
        }
        others("die", Triggers.oneOrMoreOther(creatures).die()) { watcher, other ->
            you.does(other) { Effects.Destroy(it) }; you.does(watcher) { Effects.Destroy(it) }
        }
        others("leave without dying", Triggers.oneOrMoreOther(creatures).leaveWithoutDying()) { watcher, other ->
            you.does(other) { Effects.ReturnToHand(it) }; you.does(watcher) { Effects.ReturnToHand(it) }
        }
        fact("others enter, but not it alone") {
            val watcher = creature(2, 2) { countsEach(Triggers.oneOrMoreOther(creatures).enter()) }
            you.resolves(watcher)
            you.counters(CounterType.ENERGY) shouldBe 0
            you.resolves(bear)
            you.counters(CounterType.ENERGY) shouldBe 1
        }
    }

    section("Being targeted") {
        fun targeted(words: String, trigger: TriggerSpec, times: Int, event: Game.(Obj) -> Unit) = fires(words, trigger, times) { event(you.controls(bear)) }
        targeted("by you, with a spell", Triggers.a(mine).becomesTarget(byYou = true, spellsOnly = true), 1) { it ->
            val gun = artifact { activatedAbility { cost = Costs.Free; val t = target(TargetFilter.Creature); effect = Effects.Tap(t) } }
            you.does(it) { t -> Effects.Tap(t) }
            opponent.does(it) { t -> Effects.Tap(t) }
            you.activates(you.controls(gun), it)
        }
        fires("as a spell on the stack too", Triggers.a(mine).becomesTarget(byOpponent = true, includeSpellTargets = true)) {
            opponent.resolves(counterSpell, you.casts(bear))
        }
        fires("you yourself", Triggers.you.becomesTarget(byOpponent = true)) {
            opponent.resolves(damageSpell(1), you)
            opponent.resolves(damageSpell(1), you.controls(bear))
        }
        fires("by a backup ability", Triggers.a(mine).becomesTarget(ofBackupAbility = true)) {
            val target = you.controls(bear)
            you.casts(creature(1, 1) {
                triggeredAbility {
                    isBackup = true
                    trigger = Triggers.self.enters()
                    effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, target(TargetFilter.Creature))
                }
            })
            resolveTop()
            if (decision != null) chooseTargets(target)
            resolve()
            you.does(target) { Effects.Tap(it) }
        }
    }

    section("In combat") {
        fires("one or more creatures block", Triggers.oneOrMore(creatures).block(), theirs = 1) {
            val (first, second) = List(2) { you.controls(bear) }
            yourAttack(first, second)
            block(opponent.controls(bear) to first, opponent.controls(bear) to second)
        }
        fires("they deal combat damage together", Triggers.a(mine).dealsCombatDamage(Recipient.AnyPlayer, batch = true)) {
            yourAttack(you.controls(bear), you.controls(bear))
            combatDamage()
        }
        fires("creatures deal combat damage to you or a planeswalker of yours", Triggers.oneOrMore(creatures).dealCombatDamageToYou(orPlaneswalkersYouControl = true)) {
            theyAttackYou(opponent.controls(bear), defender = you.controls(planeswalker(5)))
            combatDamage()
        }
        fires("creatures of each player who hit you", Triggers.oneOrMore(creatures).dealCombatDamageToYou(perSourceController = true)) {
            theyAttackYou(opponent.controls(bear), opponent.controls(bear))
            combatDamage()
        }
        fires("creatures attack you and aren't blocked", Triggers.you.isAttacked(unblocked = true)) {
            val (first, second) = List(2) { opponent.controls(bear) }
            theyAttackYou(first, second)
            block(you.controls(bear) to first)
        }
        fires("a player or their planeswalker is attacked", Triggers.anyPlayer.attacksAPlayer(attacked = Player.EachOpponent, includePlaneswalkers = true)) {
            yourAttack(you.controls(bear), defender = opponent.controls(planeswalker(5)))
        }
        rule("509.1h", "each player's own unblocked attackers, once, when that player has declared blockers", players = 3) {
            val watching = enchantment { triggeredAbility { trigger = Triggers.you.isAttacked(unblocked = true); effect = gainLife() } }
            opponent.controls(watching)
            thirdPlayer.controls(watching)
            val (first, second, third) = List(3) { you.controls(bear) }
            attackEach(first to opponent, second to opponent, third to thirdPlayer)
            val (guard, wall) = listOf(opponent, thirdPlayer).map { it.controls(creature(0, 9)) }
            advanceTo(Step.DECLARE_BLOCKERS)
            submit(DeclareBlockers(opponent.id, mapOf(guard.id to listOf(first.id))))
            submit(DeclareBlockers(thirdPlayer.id, mapOf(wall.id to listOf(third.id))))
            resolve()
            (opponent.life to thirdPlayer.life) shouldBe (21 to 20)
        }
        fires("a creature of yours is blocked, once by however many", Triggers.a(mine).becomesBlocked()) {
            val (one, two) = List(2) { you.controls(bear) }
            val walls = List(3) { opponent.controls(creature(0, 9)) }
            attack(one, two)
            block(walls[0] to one, walls[1] to one)
        }
    }

    section("How it left, or came") {
        fires("put into a graveyard, unless sacrificed", Triggers.a(mine).leaves(to = Zone.GRAVEYARD, excludeSacrifice = true)) {
            you.does(you.controls(bear)) { Effects.Destroy(it) }
            you.controls(bear)
            you.does(Effects.SacrificeOwn(creatures))
        }
        fires("tokens are exiled too", Triggers.oneOrMore(mine).putIntoExile(setOf(Zone.BATTLEFIELD), includeTokens = true)) {
            you.does(Effects.CreateToken(1, 1, creatureTypes = setOf("Goblin")))
            you.does(you.tokens.single()) { Effects.Exile(it) }
        }
        fires("you exploit a nontoken creature", Triggers.you.exploits(nontoken = true)) {
            you.does(Effects.CreateToken(1, 1, creatureTypes = setOf("Goblin")))
            for (fodder in listOf(you.tokens.single(), you.controls(bear))) {
                you.resolves(creature(1, 1) { exploit() })
                if (decision is YesNoDecision) yes()
                choose(fodder)
                resolve()
            }
        }
        fires("you clash and win", Triggers.you.clashes(andWins = true), theirs = 1) {
            you.hasOnTopOfLibrary(artifact("{5}"))
            you.does(Patterns.Mechanic.clash())
            while (decision != null) if (decision is YesNoDecision) no() else choose()
            repeat(2) { opponent.hasOnTopOfLibrary(artifact("{6}")) }
            you.does(Patterns.Mechanic.clash())
            while (decision != null) if (decision is YesNoDecision) no() else choose()
        }
        fires("you choose a Ring-bearer", Triggers.you.isTemptedByTheRing(bearerChosen = true)) {
            you.does(Effects.TheRingTemptsYou())
            you.controls(bear)
            you.does(Effects.TheRingTemptsYou())
            if (decision != null) choose(you.creatures.single())
        }
        fires("you give a player counters, not just a permanent", Triggers.a().getsCounters(CounterType.POISON, by = Player.You, orPlayer = true)) {
            you.does(Effects.AddCounters(CounterType.POISON, 2, EffectTarget.PlayerRef(Player.EachOpponent))); opponent.counters(CounterType.POISON) shouldBe 2
        }
        fires("counters are removed, each one", Triggers.a().losesCounters(CounterType.CHARGE, perCounter = true), times = 2, theirs = 2) {
            you.does(you.controls(artifact()).withCounters(CounterType.CHARGE, 3)) { Effects.RemoveCounters(CounterType.CHARGE, 2, it) }
        }
        fun turncoat(back: Boolean) = CardDefinition.doubleFacedPermanent(
            frontFace = creature(1, 1) { countsEach(Triggers.self.transforms(intoBackFace = back)) },
            backFace = creature(2, 2, cost = "") { countsEach(Triggers.self.transforms(intoBackFace = back)) },
        )
        for (back in listOf(true, false)) fact("it transforms into its ${if (back) "back" else "front"} face") {
            val it = you.controls(turncoat(back))
            you.does(it) { t -> Effects.Transform(t) }
            you.counters(CounterType.ENERGY) shouldBe (if (back) 1 else 0)
            you.does(it) { t -> Effects.Transform(t) }
            you.counters(CounterType.ENERGY) shouldBe 1
        }
        fact("an opponent takes control of it") {
            val thing = you.controls(creature(2, 2) { countsEach(Triggers.self.controlChanges(ControlChangeDirection.LOST, toOpponent = true)) })
            opponent.does(thing) { Effects.GainControl(it) }
            resolve()
            (you.counters(CounterType.ENERGY) + opponent.counters(CounterType.ENERGY)) shouldBe 1
        }
    }
})
private typealias Aim = com.wingedsheep.rules.support.Target
