package com.wingedsheep.rules.replacement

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
import com.wingedsheep.sdk.scripting.EventPattern.DamageEvent

/** Replacement and prevention effects that change damage, and the order they apply in. */
class DamageReplacementTest : RulesTest({

    val creatures = Filter.Creature
    val any = DamageEvent()
    val toYou = DamageEvent(recipient = Recipient.You)
    val toIt = DamageEvent(recipient = Recipient.Self)

    /** Three damage dealt to you while you control [effects] leaves you at [life], in combat or out of it. */
    fun Section.shotFor3(words: String, vararg effects: ReplacementEffect, life: Int) {
        fact(words) {
            effects.forEach { you.controls(replacing(it)) }
            opponent.resolves(damageSpell(3), you)
            you.life shouldBe life
        }
        fact("$words, in combat") {
            effects.forEach { you.controls(replacing(it)) }
            val attacker = opponent.controls(creature(3, 3))
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            attack(attacker)
            combatDamage()
            you.life shouldBe life
        }
    }

    section("A different amount") {
        shotFor3("doubled", DoubleDamage(appliesTo = any), life = 14)
        shotFor3("halved, rounded down", HalveDamage(appliesTo = any), life = 19)
        shotFor3("more", ModifyDamageAmount(2, appliesTo = any), life = 15)
        shotFor3("less", ModifyDamageAmount(-1, appliesTo = any), life = 18)
        shotFor3("exactly an amount, when that is less", SetDamageAmount(1, appliesTo = toYou), life = 19)
        shotFor3("exactly an amount, when that is more", SetDamageAmount(5, appliesTo = toYou), life = 15)
        shotFor3("exactly an amount, from that much up", SetDamageAmount(2, appliesTo = DamageEvent(amount = AmountFilter.AtLeast(3))), life = 18)
        shotFor3("exactly an amount, but only from more", SetDamageAmount(3, appliesTo = DamageEvent(amount = AmountFilter.AtLeast(4))), life = 17)
        shotFor3("at least", SetMinimumDamage(5, appliesTo = any), life = 15)
        shotFor3("prevented", PreventDamage(appliesTo = toYou), life = 20)
        shotFor3("all but 1 prevented", PreventDamage(allBut = 1, appliesTo = toYou), life = 19)
        shotFor3("half prevented, rounded up", PreventDamage(half = true, appliesTo = toYou), life = 19)
        shotFor3("only from other amounts", PreventDamage(appliesTo = DamageEvent(amount = AmountFilter.AtLeast(4))), life = 17)
        shotFor3("only up to an amount", PreventDamage(appliesTo = DamageEvent(amount = AmountFilter.AtMost(3))), life = 20)
        shotFor3("only exactly an amount", PreventDamage(appliesTo = DamageEvent(amount = AmountFilter.Exactly(3))), life = 20)
        shotFor3("prevented, then you gain life", PreventDamage(appliesTo = toYou, onPrevented = gainLife()), life = 21)
        shotFor3("turned into something else", ReplaceDamageWith(gainLife(2), appliesTo = toYou), life = 22)
        shotFor3("not prevented after all", PreventDamage(appliesTo = toYou), DamageCantBePrevented(), life = 17)
        rule("616.1", "the affected player chooses the order") {
            you.controls(replacing(DoubleDamage(appliesTo = any)))
            you.controls(replacing(ModifyDamageAmount(-1, appliesTo = any)))
            opponent.casts(damageSpell(3), you)
            resolve()
            decision!!.playerId shouldBe you.id
            chooseOption(0)
            you.life shouldBeIn listOf(15, 16)
        }
        rule("120.3", "combat damage and noncombat damage are told apart") {
            you.controls(replacing(PreventDamage(appliesTo = DamageEvent(damageType = DamageType.NonCombat))))
            opponent.resolves(damageSpell(3), you)
            you.life shouldBe 20
            attack(you.controls(creature(2, 2)))
            combatDamage()
            opponent.life shouldBe 18
        }
        val whileEmptyHanded = DoubleDamage(restrictions = listOf(Conditions.EmptyHand), appliesTo = DamageEvent(source = Filter.Any.youControl()))
        rule("611.3a", "doubled for as long as you have no cards in hand, asked as the damage is dealt") {
            you.controls(replacing(whileEmptyHanded))
            you.resolves(damageSpell(1), opponent)
            opponent.life shouldBe 18
            opponent.resolves(damageSpell(1), you)
            you.life shouldBe 19
            you.casts(damageSpell(1), opponent)
            you.holds(land())
            resolve()
            opponent.life shouldBe 17
        }
        rule("611.3a", "its own damage doubled too, by the hand as its ability resolves and not as it triggered") {
            you.controls(enchantment {
                triggeredAbility { trigger = Triggers.a(creatures.youControl()).attacks(); effect = Effects.DealDamage(1, EffectTarget.Controller) }
                replacementEffect(whileEmptyHanded)
            })
            val card = you.holds(land())
            attack(you.controls(creature(2, 2)))
            card.putInto(Zone.LIBRARY)
            resolve()
            you.life shouldBe 18
            you.holds(land())
            combatDamage()
            opponent.life shouldBe 18
        }
        rule("614.1a", "doubled only between two chosen players", players = 3) {
            you.casts(enchantment {
                replacementEffect(EntersWithChoice(ChoiceType.PLAYER, playerPair = true))
                replacementEffect(DoubleDamage(appliesTo = DamageEvent(), betweenChosenPlayers = true))
            })
            resolveTop()
            chooseOption(0) // you and the opponent
            you.resolves(damageSpell(1), opponent)
            you.resolves(damageSpell(1), thirdPlayer)
            (opponent.life to thirdPlayer.life) shouldBe (18 to 19)
        }
        rule("109.5", "a creature you made strong against your opponents isn't against you", players = 3) {
            val (one, other) = List(2) { opponent.controls(creature(2, 2)) }
            for (creature in listOf(one, other)) you.does(creature) {
                Effects.GrantReplacementEffect(
                    DoubleDamage(appliesTo = DamageEvent(recipient = Recipient.Opponent, source = Filter.Creature.sourceItself(), damageType = DamageType.Combat), multiplier = 3),
                    it, Duration.UntilYourNextTurn, yours = true,
                )
            }
            advanceTo(Step.PRECOMBAT_MAIN, whose = opponent)
            attackEach(one to you, other to thirdPlayer)
            combatDamage()
            (you.life to thirdPlayer.life) shouldBe (18 to 14)
        }
    }

    section("An exact amount, among other changes") {
        /** [amount] damage dealt to you under [effects], applied in the order of [choices], deals [dealt]. */
        fun Game.deals(dealt: Int, amount: Int, effects: List<ReplacementEffect>, vararg choices: String) {
            effects.forEach { you.controls(replacing(it)) }
            opponent.casts(damageSpell(amount), you)
            resolve()
            for (choice in choices) {
                decision!!.playerId shouldBe you.id
                chooseOption(choice)
            }
            (decision to you.life) shouldBe (null to 20 - dealt)
        }
        val setTo2 = SetDamageAmount(2, appliesTo = any)
        val double = DoubleDamage(appliesTo = any)
        val triple = DoubleDamage(appliesTo = any, multiplier = 3)

        rule("616.1e", "is set before it is halved") { deals(1, 5, listOf(setTo2, HalveDamage(appliesTo = any)), "deal 2 damage") }
        rule("616.1e", "is set after it is halved") { deals(2, 5, listOf(setTo2, HalveDamage(appliesTo = any)), "halve") }
        rule("616.1e", "is set although it already is that much, and then reduced") {
            deals(1, 2, listOf(setTo2, ModifyDamageAmount(-1, appliesTo = any)), "deal 2 damage")
        }
        rule("616.1e", "is reduced, and then set back") {
            deals(2, 2, listOf(setTo2, ModifyDamageAmount(-1, appliesTo = any)), "modify")
        }
        rule("614.5", "is set only once by each effect") { deals(2, 1, listOf(setTo2, setTo2), "deal 2 damage") }
        rule("616.1f", "is set between two multiplications") { deals(6, 1, listOf(double, setTo2, triple), "double", "deal 2 damage") }
        rule("616.1f", "is set between two multiplications the other way around") {
            deals(4, 1, listOf(double, setTo2, triple), "multiply", "deal 2 damage")
        }
        rule("616.1f", "is set first, and then the order of the multiplications makes no difference") {
            deals(12, 1, listOf(double, setTo2, triple), "deal 2 damage")
        }
        val fourOrMoreTo3 = SetDamageAmount(3, appliesTo = DamageEvent(amount = AmountFilter.AtLeast(4)))
        rule("616.1f", "is set once a multiplication makes it enough") {
            deals(9, 2, listOf(double, fourOrMoreTo3, triple), "double", "deal 3 damage")
        }
        rule("616.1f", "is set once the other multiplication makes it enough") {
            deals(6, 2, listOf(double, fourOrMoreTo3, triple), "multiply", "deal 3 damage")
        }
        rule("120.8", "isn't set when there was none to deal") { deals(0, 0, listOf(setTo2)) }
        rule("120.8", "isn't set after all of it is prevented") {
            deals(0, 3, listOf(setTo2, PreventDamage(appliesTo = any)), "prevent 3 damage")
        }
        rule("615.12", "is set even if it can't be prevented") { deals(2, 3, listOf(setTo2, DamageCantBePrevented())) }
        rule("510.2", "is set for each creature in combat") {
            you.controls(replacing(setTo2))
            val attackers = listOf(opponent.controls(creature(3, 3)), opponent.controls(creature(1, 1)))
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            attack(*attackers.toTypedArray())
            combatDamage()
            (decision to you.life) shouldBe (null to 16)
        }
        rule("514.2", "is set by a spell for one turn, for every source and every recipient") {
            val wall = opponent.controls(creature(0, 9))
            you.casts(sorcery { effect = Effects.GrantReplacementEffect(setTo2) })
            resolve()
            opponent.resolves(damageSpell(1), you)
            you.resolves(damageSpell(5), opponent)
            you.resolves(damageSpell(4), wall)
            listOf(you.life, opponent.life, wall.damage) shouldBe listOf(18, 18, 2)
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            opponent.resolves(damageSpell(1), you)
            you.life shouldBe 17
        }
    }

    section("Somewhere else") {
        rule("614.9", "redirected to a permanent") {
            val wall = you.controls(creature(0, 8) { replacementEffect(RedirectDamage(EffectTarget.Self, toYou)) })
            opponent.resolves(damageSpell(3), you)
            listOf(you.life, wall.damage) shouldBe listOf(20, 3)
        }
        rule("614.9", "redirected from the enchanted creature to its controller, not the Aura's") {
            val giant = opponent.controls(creature(3, 3))
            you.resolves(aura {
                replacementEffect(RedirectDamage(EffectTarget.TargetController, EventPattern.DamageEvent(recipient = Recipient.EnchantedCreature)))
            }, giant)
            you.resolves(damageSpell(3), giant)
            listOf(you.life, opponent.life, giant.damage) shouldBe listOf(20, 17, 0)
        }
    }

    section("Damage to a permanent") {
        fact("costs a counter instead, one for all of it or one for each") {
            val hydra = you.controls(creature(0, 1) { replacementEffect(PreventDamageByRemovingCounter()) })
                .withCounters(CounterType.PLUS_ONE_PLUS_ONE, 3)
            val spike = you.controls(creature(0, 1) { replacementEffect(PreventDamagePerCounter(CounterType.CHARGE)) })
                .withCounters(CounterType.CHARGE, 2)
            listOf(hydra, spike).forEach { opponent.resolves(damageSpell(2), it) }
            listOf(hydra, spike).map { it.damage } shouldBe listOf(0, 0)
            listOf(hydra.counters(), spike.counters(CounterType.CHARGE)) shouldBe listOf(2, 0)
        }
        fact("a prevention rider counts incoming damage even when it exceeds the counters present") {
            val spirit = you.controls(creature(0, 4) {
                replacementEffect(PreventDamageByRemovingCounter(
                    removalAmount = CounterRemovalAmount.EqualToDamage,
                    andThen = Effects.GainLife(DynamicAmounts.wouldBeDamage())
                ))
            }).withCounters(CounterType.PLUS_ONE_PLUS_ONE, 1)
            opponent.resolves(damageSpell(3), spirit)
            listOf(spirit.counters(), spirit.damage, you.life) shouldBe listOf(0, 0, 23)
            opponent.does(spirit) { Effects.DealDamage(2, it, cantBePrevented = true) }
            listOf(spirit.damage, you.life) shouldBe listOf(2, 25)
        }
        fact("two blockers cost one counter, and a later unpreventable hit still costs another") {
            val attacker = you.controls(creature(0, 0) { replacementEffect(PreventDamageByRemovingCounter()) })
                .withCounters(CounterType.PLUS_ONE_PLUS_ONE, 2)
            val (one, two) = List(2) { opponent.controls(creature(2, 3)) }
            attack(attacker)
            block(one to attacker, two to attacker)
            combatDamage()
            (attacker.counters() to attacker.damage) shouldBe (1 to 0)
            you.does(attacker) { Effects.ModifyStats(2, 2, it) }
            opponent.does(attacker) { Effects.DealDamage(1, it, cantBePrevented = true) }
            (attacker.counters() to attacker.damage) shouldBe (0 to 1)
            opponent.resolves(damageSpell(3), attacker)
            (attacker.onBattlefield to attacker.damage) shouldBe (true to 1)
        }
        fact("heals what it was dealt before") {
            val hero = you.controls(creature(3, 3) { replacementEffect(HealOtherDamage(toIt)) })
            repeat(2) { opponent.resolves(damageSpell(2), hero) }
            hero.damage shouldBe 2
        }
        fact("leaves a planeswalker with some loyalty") {
            val walker = you.controls(planeswalker(3) { replacementEffect(LoyaltyDamageFloor(1, appliesTo = toIt)) })
            opponent.resolves(damageSpell(9), walker)
            walker.counters(CounterType.LOYALTY) shouldBe 1
        }
        rule("615.1", "is prevented if its controller wants to") {
            you.controls(replacing(PreventDamage(Amount.Fixed(2), appliesTo = EventPattern.DamageEvent(recipient = Recipient.AnyPlayer), optional = true)))
            for (prevent in listOf(true, false)) {
                opponent.casts(damageSpell(3), you)
                resolveTop()
                if (prevent) yes() else no()
            }
            you.life shouldBe 16
        }
        rule("615.1", "is prevented as long as counters last") {
            val conjurant = you.controls(creature(0, 1) {
                replacementEffect(PreventDamageByRemovingCounter(removalAmount = CounterRemovalAmount.EqualToDamage, requiresCounter = true))
            }).withCounters(CounterType.PLUS_ONE_PLUS_ONE, 3)
            opponent.resolves(damageSpell(2), conjurant)
            (conjurant.counters() to conjurant.damage) shouldBe (1 to 0)
        }
        fact("a creature it damaged can't be regenerated") {
            val shaman = you.controls(creature(2, 2))
            you.does(shaman) { Effects.GrantStaticAbility(CreaturesDamagedBySourceAreDoomed(exileInsteadOfDying = false), it) }
            val troll = opponent.controls(creature(2, 2))
            opponent.does(troll) { Effects.Regenerate(it) }
            attack(shaman)
            block(troll to shaman)
            combatDamage()
            troll.zone shouldBe Zone.GRAVEYARD
        }
        rule("122.1c", "a shield counter stays when its controller has something else prevent the damage, and goes when nothing did") {
            val shielded = opponent.controls(creature(2, 2)).withCounters(CounterType.SHIELD, 1)
            opponent.does(shielded) { Effects.PreventNextDamage(Amount.Fixed(3), it) }
            you.resolves(damageSpell(3), shielded)
            chooseOption(1)
            shielded.counters(CounterType.SHIELD) shouldBe 1
            you.resolves(damageSpell(3), shielded)
            (shielded.counters(CounterType.SHIELD) to shielded.damage) shouldBe (0 to 0)
        }
        rule("615.1", "by a shield you may use, which isn't asked about when it would prevent nothing") {
            val pieces = DynamicAmounts.battlefield(Player.You, Filter.Artifact).count()
            you.controls(replacing(PreventDamage(amount = pieces, appliesTo = EventPattern.DamageEvent(recipient = Recipient.You), optional = true)))
            opponent.resolves(damageSpell(3), you)
            (decision to you.life) shouldBe (null to 17)
            repeat(2) { you.controls(artifact()) }
            for ((answer, life) in listOf(true to 16, false to 13)) {
                opponent.resolves(damageSpell(3), you)
                if (answer) yes() else no()
                resolve()
                you.life shouldBe life
            }
        }
    }

    section("The next time a creature would be dealt damage") {
        /** "The next time damage would be dealt to [creature] this turn, destroy that creature instead", by you. */
        fun Game.marks(creature: Obj) = you.does(creature) { Effects.ReplaceNextDamage(it, Effects.Destroy(EffectTarget.TriggeringEntity)) }

        rule("614.1a", "it is destroyed instead, however little the damage") {
            val giant = opponent.controls(creature(5, 5)).also { marks(it) }
            giant.onBattlefield shouldBe true
            you.resolves(damageSpell(1), giant)
            giant.inGraveyard shouldBe true
        }
        rule("614.1a", "it is destroyed instead, in combat") {
            val attacker = you.controls(creature(1, 1))
            val giant = opponent.controls(creature(5, 5)).also { marks(it) }
            attack(attacker)
            block(giant to attacker)
            combatDamage()
            (giant.inGraveyard to attacker.inGraveyard) shouldBe (true to true)
        }
        rule("614.3", "and is dealt later damage as usual once that is used up") {
            val god = opponent.controls(creature(0, 9, Keyword.INDESTRUCTIBLE)).also { marks(it) }
            you.resolves(damageSpell(4), god)
            god.damage shouldBe 0
            you.resolves(damageSpell(3), god)
            (god.onBattlefield to god.damage) shouldBe (true to 3)
        }
        rule("701.19a", "and a regenerated creature is dealt later damage as usual") {
            val troll = opponent.controls(creature(2, 5)).also { marks(it) }
            opponent.does(troll) { Effects.Regenerate(it) }
            you.resolves(damageSpell(4), troll)
            Triple(troll.onBattlefield, troll.isTapped, troll.damage) shouldBe Triple(true, true, 0)
            you.resolves(damageSpell(3), troll)
            troll.damage shouldBe 3
        }
        rule("510.2", "all combat damage dealt to it at once is one time, and \"that much\" is all of it") {
            val god = opponent.controls(creature(0, 9, Keyword.INDESTRUCTIBLE))
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            val (one, other) = List(2) { you.controls(creature(2, 2)) }
            you.does(god) { Effects.ReplaceNextDamage(it, Effects.GainLife(DynamicAmounts.wouldBeDamage()) then gainLife(10)) }
            attack(god)
            block(one to god, other to god)
            combatDamage()
            (god.damage to you.life) shouldBe (0 to 34)
            you.resolves(damageSpell(1), god)
            (god.damage to you.life) shouldBe (1 to 34)
        }
        rule("510.4", "first-strike and regular combat damage are two times") {
            val god = you.controls(creature(0, 9, Keyword.INDESTRUCTIBLE)).also { marks(it) }
            val blockers = listOf(opponent.controls(creature(2, 2, Keyword.FIRST_STRIKE)), opponent.controls(creature(3, 3)))
            attack(god)
            block(*blockers.map { it to god }.toTypedArray())
            combatDamage()
            god.damage shouldBe 3
        }
        rule("614.1a", "a creature damaged along with it is dealt its damage") {
            val (marked, other) = List(2) { opponent.controls(creature(3, 5)) }
            marks(marked)
            you.resolves(spell(Patterns.Group.dealDamageToAll(2, Group(creatures))))
            (marked.inGraveyard to other.damage) shouldBe (true to 2)
        }
        rule("614.1a", "\"destroy its source\" needs one source to have dealt it all") {
            for (count in 1..2) {
                val god = you.controls(creature(0, 9, Keyword.INDESTRUCTIBLE))
                you.does(god) { Effects.ReplaceNextDamage(it, Effects.Destroy(EffectTarget.DamageSource)) }
                val blockers = List(count) { opponent.controls(creature(1, 5)) }
                attack(god)
                block(*blockers.map { it to god }.toTypedArray())
                combatDamage()
                god.damage shouldBe 0
                blockers.map { it.inGraveyard } shouldBe List(count) { count == 1 }
                advanceTo(Step.PRECOMBAT_MAIN, opponent)
                advanceTo(Step.PRECOMBAT_MAIN, you)
            }
        }
        rule("615.12", "damage that can't be prevented is replaced all the same") {
            you.controls(replacing(DamageCantBePrevented()))
            val god = opponent.controls(creature(0, 9, Keyword.INDESTRUCTIBLE)).also { marks(it) }
            you.does(god) { Effects.DealDamage(4, it, cantBePrevented = true) }
            god.damage shouldBe 0
        }
        rule("614.6", "nothing happens that damage being dealt would cause") {
            val counted = opponent.controls(creature(0, 5) { countsEach(Triggers.self.isDealtDamage()) })
            opponent.controls(creature(0, 1) { countsEach(Triggers.a(creatures).dealsDamage()) })
            val vampire = you.controls(creature(2, 9, Keyword.LIFELINK) { countsEach(Triggers.self.dealsDamage()) })
            marks(counted)
            attack(vampire)
            block(counted to vampire)
            combatDamage()
            counted.inGraveyard shouldBe true
            (you.life to opponent.life) shouldBe (20 to 20)
            (you.counters(CounterType.ENERGY) to opponent.counters(CounterType.ENERGY)) shouldBe (0 to 0)
        }
        rule("614.6", "it isn't exiled for having been dealt damage this way") {
            val giant = opponent.controls(creature(5, 5)).also { marks(it) }
            you.does(giant) { victim ->
                Effects.Pipeline {
                    val damaged = runStoringCollection { Effects.DealDamage(Amount.Fixed(5), victim, storeDamagedAs = it) }
                    run(Effects.ForEachInCollection(damaged, Effects.MarkExileOnDeath(EffectTarget.IterationEntity)))
                }
            }
            giant.zone shouldBe Zone.GRAVEYARD
        }
        rule("514.2", "this turn only") {
            val wall = opponent.controls(creature(0, 9)).also { marks(it) }
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            you.resolves(damageSpell(3), wall)
            (wall.onBattlefield to wall.damage) shouldBe (true to 3)
        }
        rule("400.7", "not once it has left the battlefield and come back") {
            val wall = opponent.controls(creature(0, 9)).also { marks(it) }
            opponent.does(wall) { Effects.Move(it, Zone.EXILE) then Effects.Move(it, Zone.BATTLEFIELD) }
            you.resolves(damageSpell(3), wall)
            (wall.onBattlefield to wall.damage) shouldBe (true to 3)
        }
        rule("614.5", "each of two such effects takes a time of its own, without a question") {
            val god = opponent.controls(creature(0, 9, Keyword.INDESTRUCTIBLE))
            repeat(2) { marks(god) }
            for (damage in listOf(0, 0, 2)) {
                you.resolves(damageSpell(2), god)
                (decision to god.damage) shouldBe (null to damage)
            }
        }
        rule("616.1", "its controller chooses between that and a prevention shield, and the other one waits") {
            val god = opponent.controls(creature(0, 9, Keyword.INDESTRUCTIBLE)).also { marks(it) }
            opponent.does(god) { Effects.PreventNextDamage(Amount.Fixed(2), it) }
            you.casts(damageSpell(2), god)
            resolve()
            decision!!.playerId shouldBe opponent.id
            chooseOption("destroy that creature")
            for (damage in listOf(0, 2)) {
                you.resolves(damageSpell(2), god)
                (decision to god.damage) shouldBe (null to damage)
            }
        }
        rule("616.1f", "what a prevention shield leaves of the damage is replaced") {
            val god = opponent.controls(creature(0, 9, Keyword.INDESTRUCTIBLE))
            you.does(god) { Effects.ReplaceNextDamage(it, Effects.GainLife(DynamicAmounts.wouldBeDamage())) }
            opponent.does(god) { Effects.PreventNextDamage(Amount.Fixed(2), it) }
            you.casts(damageSpell(5), god)
            resolve()
            chooseOption("prevent")
            (god.damage to you.life) shouldBe (0 to 23)
        }
        rule("614.9", "damage redirected away from it leaves the effect for the next time") {
            val giant = opponent.controls(creature(5, 5)).also { marks(it) }
            val guard = opponent.controls(creature(0, 9) {
                replacementEffect(RedirectDamage(EffectTarget.Self, DamageEvent(recipient = Recipient.Object(Filter.Creature.youControl()))))
            })
            you.casts(damageSpell(2), giant)
            resolve()
            chooseOption("redirect")
            (giant.onBattlefield to guard.damage) shouldBe (true to 2)
        }
        rule("614.3", "or the amount is another one, for each source that time") {
            val wall = opponent.controls(creature(0, 9))
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            val (one, other) = List(2) { you.controls(creature(3, 3)) }
            you.does(wall) { Effects.GrantReplacementEffect(SetDamageAmount(1, appliesTo = toIt), it, Duration.NextUse("damage would be dealt to it")) }
            attack(wall)
            block(one to wall, other to wall)
            combatDamage()
            wall.damage shouldBe 2
            you.resolves(damageSpell(3), wall)
            wall.damage shouldBe 5
        }
    }

    section("Damage a creature deals, tripled by an effect about that creature") {
        /** "Until end of turn, if that creature would deal damage, it deals triple that damage instead", about [creature]. */
        fun Game.triples(creature: Obj) = you.does(creature) {
            Effects.GrantReplacementEffect(DoubleDamage(appliesTo = DamageEvent(source = creatures.sourceItself()), multiplier = 3), it, Duration.EndOfTurn, yours = true)
        }
        fun Game.blinks(creature: Obj) = you.does(creature) { Effects.Exile(it) then Effects.Move(it, Zone.BATTLEFIELD) }
        fun Game.hits(creature: Obj) = you.does(creature, opponent) { source, victim -> Effects.DealDamage(1, victim, damageSource = source) }

        fact("isn't damage another creature deals") {
            val (it, other) = List(2) { you.controls(creature(1, 1)) }
            triples(it)
            hits(other)
            opponent.life shouldBe 19
            hits(it)
            opponent.life shouldBe 16
        }
        rule("400.7", "isn't damage it deals once it has left the battlefield and come back") {
            val it = you.controls(creature(1, 1, Keyword.HASTE)).also { triples(it) }
            blinks(it)
            hits(it)
            opponent.life shouldBe 19
            attack(it)
            combatDamage()
            opponent.life shouldBe 18
        }
        rule("113.7a", "is still damage from its ability on the stack after it has left, even if it is back") {
            val it = you.controls(creature(1, 1) {
                activatedAbility { cost = Costs.Mana("{0}"); effect = Effects.DealDamage(1, EffectTarget.PlayerRef(Player.EachOpponent)) }
            }).also { triples(it) }
            you.activates(it)
            blinks(it)
            opponent.life shouldBe 17
            you.activates(it)
            resolve()
            opponent.life shouldBe 16
        }
    }
})
