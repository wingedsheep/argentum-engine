package com.wingedsheep.rules.triggers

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
import com.wingedsheep.sdk.scripting.events.Recipient

/** What sets off combat and damage triggers, and how many times. */
class CombatTriggersTest : RulesTest({

    val creatures = Filter.Creature
    val mine = creatures.youControl()
    fun bear(vararg keywords: Keyword) = creature(2, 2, *keywords)

    section("Attached damage triggers") {
        fact("self-damage fires each of the host's source and recipient triggers once") {
            val host = you.controls(creature(2, 2) {
                activatedAbility {
                    cost = Costs.Free
                    effect = Effects.DealDamage(1, EffectTarget.Self)
                }
            })
            you.resolves(aura {
                countsEach(Triggers.attached.dealsDamage())
                countsEach(Triggers.attached.isDealtDamage())
            }, host)
            you.activates(host)
            resolve()
            you.counters(CounterType.ENERGY) shouldBe 2
        }
    }

    section("Attacking") {
        for (equip in listOf(true, false)) {
            rule("608.2c", "a later optional target uses the attacker's power after the optional attachment (equip = $equip)") {
                val leader = you.controls(creature(2, 2) {
                    triggeredAbility {
                        trigger = Triggers.self.attacks()
                        val gear = target(TargetFilter(Filter.Artifact.withSubtype("Equipment")), optional = true)
                        val ally = target(TargetFilter.OtherCreature.attacking(), optional = true)
                        effect = Effects.AttachTargetEquipmentToCreature(gear, EffectTarget.Self) then
                            Effects.ModifyStats(DynamicAmounts.sourcePower(), DynamicAmounts.fixed(0), ally)
                    }
                })
                val ally = you.controls(bear())
                val gear = opponent.controls(equipment { staticAbility { ability = ModifyStats(3, 0) } })
                attack(leader, ally)
                chooseTargetsEach(if (equip) listOf(gear) else emptyList(), listOf(ally))
                resolve()
                leader.stats shouldBe ((if (equip) 5 else 2) to 2)
                ally.stats shouldBe ((if (equip) 7 else 4) to 2)
            }
        }
        fires("each creature you attack with", Triggers.a(mine).attacks(), times = 2) { attack(you.controls(bear()), you.controls(bear())) }
        fires("you attack, once however many attack", Triggers.you.attacks()) { attack(you.controls(bear()), you.controls(bear())) }
        fires("creatures attack your opponents, together", TriggerSpec(EventPattern.CreaturesAttackYourOpponentEvent()), players = 3, theirs = 1) {
            attackEach(you.controls(bear()) to opponent, you.controls(bear()) to opponent, you.controls(bear()) to thirdPlayer)
        }
        fact("you are attacked") {
            opponent.controls(enchantment { countsEach(Triggers.you.isAttacked()) })
            attack(you.controls(bear()), you.controls(bear()))
            resolve()
            opponent.counters(CounterType.ENERGY) shouldBe 1
        }
        itself("it attacks alone, or first this turn, or a player", Triggers.self.attacks(setOf(AttackPredicate.Alone, AttackPredicate.FirstTimeEachTurn, AttackPredicate.DefenderIsPlayer))) { attack(it) }
        itself("not when it attacks with others", Triggers.self.attacks(setOf(AttackPredicate.Alone)), times = 0) { attack(it, you.controls(bear())) }
        itself("it attacks with others, of enough power", Triggers.self.attacks(setOf(AttackPredicate.AttackerCountAtLeast(2), AttackPredicate.AttackersTotalPowerAtLeast(4)))) {
            attack(it, you.controls(bear()))
        }
        itself("it trains", Triggers.self.trains(), text = { training() }) { attack(it, you.controls(creature(4, 4))) }
        itself("it enlists", Triggers.self.enlists(), text = { staticAbility { ability = Enlist } }) {
            val helper = you.controls(bear())
            attack(it)
            choose(helper)
        }
        itself("it is exerted as it attacks", Triggers.self.exertedAsItAttacks(), text = { staticAbility { ability = ExertAsItAttacks() } }) {
            attack(it)
            if (decision is YesNoDecision) yes() else choose(it)
        }
        rule("607.2h", "not when it's exerted for something else") {
            val trainee = you.controls(creature(2, 2) {
                staticAbility { ability = ExertAsItAttacks() }
                countsEach(Triggers.self.exertedAsItAttacks())
                activatedAbility { cost = Costs.Exert; effect = gainLife() }
            })
            you.activates(trainee)
            resolve()
            you.counters(CounterType.ENERGY) shouldBe 0
        }
        rule("603.4", "the enchanted creature, if its power is small enough, as it attacks and still as this resolves") {
            for ((power, pumped) in listOf(2 to false, 2 to true, 3 to false)) {
                advanceTo(Step.PRECOMBAT_MAIN, you)
                val attacker = you.controls(creature(power, 9))
                you.resolves(aura {
                    triggeredAbility {
                        trigger = Triggers.attached.attacks()
                        interveningIf = Conditions.EntityMatches(EffectTarget.TriggeringEntity, Filter.Any.powerAtMost(2))
                        effect = Effects.GrantKeyword(AbilityFlag.CANT_BE_BLOCKED, EffectTarget.TriggeringEntity)
                    }
                }, attacker)
                attack(attacker)
                stackSize shouldBe if (power > 2) 0 else 1
                if (pumped) you.does(attacker) { Effects.ModifyStats(1, 0, it) }
                resolve()
                val blocker = opponent.controls(creature(0, 9))
                if (power > 2 || pumped) block(blocker to attacker) else illegal { block(blocker to attacker) }
                advanceTo(Step.PRECOMBAT_MAIN, opponent)
            }
        }
        fact("alone against a player, or a battle", players = 3) {
            you.controls(enchantment { countsEach(Triggers.a(Filter.Creature.youControl()).attacks(setOf(AttackPredicate.AloneAgainstPlayer))) })
            attackEach(you.controls(bear()) to opponent, you.controls(bear()) to thirdPlayer, you.controls(bear()) to thirdPlayer)
            resolve()
            you.counters(CounterType.ENERGY) shouldBe 1
        }
        itself("a battle", Triggers.self.attacks(setOf(AttackPredicate.DefenderIsBattle))) {
            val siege = you.casts(permanent("Battle — Siege") { startingDefense = 3 })
            resolveTop()
            if (decision != null) chooseOption(0)
            attackEach(it to siege)
        }
        fact("you, or a planeswalker of yours, are attacked") {
            val walker = you.controls(planeswalker(5))
            you.controls(enchantment {
                countsEach(Triggers.you.isAttacked(defenders = AttackedDefenders.EACH_PLANESWALKER_YOU_CONTROL))
                triggeredAbility { trigger = Triggers.you.isAttacked(defenders = AttackedDefenders.YOU_AND_PLANESWALKERS_YOU_CONTROL); effect = gainLife(10) }
            })
            val (one, other) = List(2) { opponent.controls(creature(1, 1)) }
            advanceTo(Step.DECLARE_ATTACKERS, opponent)
            attackEach(one to walker, other to you)
            resolve()
            (you.counters(CounterType.ENERGY) to you.life) shouldBe (1 to 30)
        }
    }

    section("Blocking") {
        rule("509.3b", "a blocker triggers once for each matching attacker it blocks") {
            you.controls(enchantment {
                triggeredAbility {
                    trigger = Triggers.a(creatures.opponentControls()).blocks(creatures.powerAtLeast(2))
                    effect = Effects.ModifyStats(1, 1, EffectTarget.TriggeringEntity)
                }
            })
            val wall = opponent.controls(creature(0, 5) { staticAbility { ability = CanBlockAnyNumber() } })
            val first = you.controls(bear())
            val second = you.controls(bear())
            val small = you.controls(creature(1, 1))
            attack(first, second, small)
            block(wall to first, wall to small, wall to second)
            resolve()
            wall.stats shouldBe (2 to 7)
        }
        itself("it blocks", Triggers.self.blocks()) { bear ->
            opponent.controls(creature(1, 1)).let { attacker ->
                advanceTo(Step.PRECOMBAT_MAIN, opponent)
                attack(attacker)
                block(bear to attacker)
            }
        }
        itself("it becomes blocked, once however many block", Triggers.self.becomesBlocked()) {
            attack(it)
            block(opponent.controls(bear()) to it, opponent.controls(bear()) to it)
        }
        fact("a delayed trigger remembers the chosen color and fires for each matching blocker") {
            val attacker = you.controls(creature(3, 3) {
                activatedAbility {
                    cost = Costs.Free
                    effect = Effects.ChooseColorThen(Effects.CreateDelayedTrigger(
                        trigger = Triggers.self.becomesBlocked(by = Filter.Creature.withChosenColor()),
                        watchedTarget = EffectTarget.Self,
                        effect = Effects.Destroy(EffectTarget.TriggeringEntity)
                    ))
                }
            })
            val first = opponent.controls(creature(1, 1, cost = "{R}"))
            val second = opponent.controls(creature(1, 1, cost = "{R}"))
            val other = opponent.controls(creature(1, 1, cost = "{G}"))
            you.activates(attacker)
            resolve()
            chooseColor(Color.RED)
            attack(attacker)
            block(first to attacker, second to attacker, other to attacker)
            resolve()
            listOf(first, second, other).map { it.zone } shouldBe listOf(Zone.GRAVEYARD, Zone.GRAVEYARD, Zone.BATTLEFIELD)
        }

        itself("it becomes blocked by a creature, for each", Triggers.self.becomesBlocked(by = creatures), times = 2) {
            attack(it)
            block(opponent.controls(bear()) to it, opponent.controls(bear()) to it)
        }
        itself("it blocks or becomes blocked", Triggers.self.blocksOrBecomesBlocked()) {
            attack(it)
            block(opponent.controls(bear()) to it)
        }
        fires("a creature you control blocks or becomes blocked by one with less power",
            Triggers.a(creatures.youControl()).blocksOrBecomesBlocked(by = creatures.powerLessThanEntity(EffectTarget.TriggeringEntity)), theirs = 0) {
            val attacker = you.controls(creature(3, 3))
            attack(attacker)
            block(opponent.controls(bear()) to attacker)
        }
        itself("it attacks and isn't blocked", Triggers.self.attacksAndIsntBlocked()) {
            attack(it)
            block()
        }
        itself("not if it is", Triggers.self.attacksAndIsntBlocked(), times = 0) {
            attack(it)
            block(opponent.controls(bear()) to it)
        }
    }

    section("Damage") {
        itself("it deals damage, combat or not", Triggers.self.dealsDamage(), times = 2, text = {
            activatedAbility { cost = Costs.Free; val any = target(Targets.Any); effect = Effects.DealDamage(1, any) }
        }) {
            you.activates(it, opponent)
            attack(it)
            combatDamage()
        }
        for ((words, text) in listOf<Pair<String, CardBuilder.() -> Unit>>(
            "as a cost" to {
                activatedAbility { cost = Costs.SacrificeSelf; val any = target(Targets.Any); effect = Effects.DealDamage(1, any) }
            },
            "by the same effect" to {
                activatedAbility {
                    cost = Costs.Free
                    val any = target(Targets.Any)
                    effect = Effects.SacrificeTarget(EffectTarget.Self) then Effects.DealDamage(1, any)
                }
            },
        )) itself("not damage it deals after being sacrificed $words", Triggers.self.dealsDamage(), times = 0, text = text) {
            you.activates(it, opponent)
            resolve()
            opponent.life shouldBe 19
        }
        fact("a trampler losing its last counter triggers once for all damage it dealt before dying") {
            val attacker = you.controls(creature(2, 0, Keyword.TRAMPLE) {
                replacementEffect(PreventDamageByRemovingCounter())
                triggeredAbility {
                    trigger = Triggers.self.dealsDamage()
                    effect = Effects.GainLife(DynamicAmounts.triggerDamageAmount())
                }
            }).withCounters(CounterType.PLUS_ONE_PLUS_ONE, 1)
            val blocker = opponent.controls(creature(1, 1))
            attack(attacker)
            block(blocker to attacker)
            assign((attacker to blocker) to 1, (attacker to opponent) to 2)
            listOf(attacker.zone, blocker.zone) shouldBe listOf(Zone.GRAVEYARD, Zone.GRAVEYARD)
            (you.life to opponent.life) shouldBe (20 to 18)
            stackSize shouldBe 1
            resolve()
            you.life shouldBe 23
        }
        rule("603.2", "an opponent is dealt 3 or more damage by one source, not by several together", players = 3) {
            you.controls(enchantment {
                triggeredAbility {
                    trigger = Triggers.a().dealsDamage(Recipient.Opponent)
                    triggerRestriction = Conditions.CompareAmounts(DynamicAmounts.triggerDamageAmount(), ComparisonOperator.GTE, 3)
                    effect = Effects.DrawCards(1, EffectTarget.PlayerRef(Player.TriggeringPlayer))
                }
            })
            val before = seats.map { it.hand.size }
            fun drawn() = seats.map { it.hand.size }.zip(before, Int::minus)
            attackEach(you.controls(bear()) to opponent, you.controls(bear()) to opponent, you.controls(creature(3, 3)) to thirdPlayer)
            combatDamage()
            drawn() shouldBe listOf(0, 0, 1)
            you.resolves(damageSpell(2), opponent)
            you.resolves(damageSpell(3), you)
            drawn() shouldBe listOf(0, 0, 1)
            you.does(Effects.DealDamage(3, EffectTarget.PlayerRef(Player.EachOpponent)))
            drawn() shouldBe listOf(0, 1, 2)
        }
        fires("creatures deal combat damage to a player, together", Triggers.oneOrMore(mine).dealCombatDamageToAPlayer()) {
            attack(you.controls(bear()), you.controls(bear()))
            combatDamage()
        }
        for ((to, recipient, times) in listOf(
            Triple("a player, once for each player", Recipient.AnyPlayer, 2),
            Triple("your opponents, once however many", Recipient.Opponent, 1),
        )) {
            rule("603.2c", "one or more creatures deal damage to $to", players = 3) {
                you.controls(enchantment { countsEach(Triggers.a(mine).dealsDamage(recipient, batch = true)) })
                attackEach(you.controls(bear()) to opponent, you.controls(bear()) to opponent, you.controls(bear()) to thirdPlayer)
                combatDamage()
                resolve()
                you.counters(CounterType.ENERGY) shouldBe times
            }
        }
        fact("creatures deal combat damage to you, together") {
            opponent.controls(enchantment { countsEach(Triggers.oneOrMore(creatures).dealCombatDamageToYou()) })
            attack(you.controls(bear()), you.controls(bear()))
            combatDamage()
            opponent.counters(CounterType.ENERGY) shouldBe 1
        }
        fires("opponents are dealt combat damage", TriggerSpec(EventPattern.OpponentsDealtCombatDamageEvent), players = 3, theirs = 1) {
            attackEach(you.controls(bear()) to opponent, you.controls(bear()) to thirdPlayer)
            combatDamage()
        }
        itself("it is dealt damage", Triggers.self.isDealtDamage(), times = 1) { opponent.resolves(damageSpell(1), it) }
        rule("510.2", "it is dealt damage by several at once: the sum counts, and still does if it died") {
            val poppet = you.controls(creature(3, 4) {
                triggeredAbility { trigger = Triggers.self.isDealtDamage(); effect = Effects.Discard(DynamicAmounts.triggerDamageAmount()) }
            })
            val cards = List(4) { you.holds(land()) }
            val pair = List(2) { opponent.controls(creature(1, 5)) }
            attack(poppet)
            block(*pair.map { it to poppet }.toTypedArray())
            advanceTo(Step.COMBAT_DAMAGE)
            if (decision != null) assign((poppet to pair[0]) to 3)
            resolve()
            choose(cards[0], cards[1])
            (decision to you.hand.size) shouldBe (null to 2)
            opponent.resolves(damageSpell(9), poppet)
            listOf(poppet.inGraveyard, decision, you.hand.size) shouldBe listOf(true, null, 0)
        }
        rule("603.4", "the damaged player discards that many, if your hand is empty as it deals the damage and as this resolves") {
            fun emptyHanded(yes: Boolean) {
                you.hand.forEach { it.putInto(Zone.LIBRARY) }
                if (!yes) you.holds(land())
            }
            val poppet = you.controls(creature(2, 2) {
                triggeredAbility {
                    trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
                    interveningIf = Conditions.EmptyHand
                    effect = Effects.Discard(DynamicAmounts.triggerDamageAmount(), EffectTarget.PlayerRef(Player.TriggeringPlayer))
                }
            })
            for ((asDealt, asItResolves) in listOf(false to true, true to false, true to true)) {
                advanceTo(Step.PRECOMBAT_MAIN, you)
                while (opponent.hand.size < 3) opponent.holds(land())
                val before = opponent.hand
                attack(poppet)
                emptyHanded(asDealt)
                advanceTo(Step.COMBAT_DAMAGE)
                stackSize shouldBe if (asDealt) 1 else 0
                emptyHanded(asItResolves)
                resolve()
                val discards = asDealt && asItResolves
                if (discards) {
                    seat(decision!!.playerId) shouldBe opponent
                    choose(before[0], before[1])
                }
                (decision to opponent.hand) shouldBe (null to if (discards) before.drop(2) else before)
                advanceTo(Step.PRECOMBAT_MAIN, opponent)
            }
        }
        fact("an Aura can put a counter on the creature that dealt the damage") {
            val attacker = you.controls(creature(2, 2))
            val blocker = opponent.controls(creature(1, 1))
            you.resolves(aura {
                triggeredAbility {
                    trigger = Triggers.attached.damagedCreatureDies()
                    effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.DamageSource)
                }
            }, attacker)
            attack(attacker)
            block(blocker to attacker)
            combatDamage()
            attacker.counters(CounterType.PLUS_ONE_PLUS_ONE) shouldBe 1
        }
        rule("400.7", "but not on that creature's card once it has died too") {
            val attacker = you.controls(creature(2, 2))
            val blocker = opponent.controls(creature(2, 2))
            you.resolves(aura {
                triggeredAbility {
                    trigger = Triggers.attached.damagedCreatureDies()
                    effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.DamageSource)
                }
            }, attacker)
            attack(attacker)
            block(blocker to attacker)
            combatDamage()
            (attacker.inGraveyard to attacker.counters()) shouldBe (true to 0)
        }
        itself("it deals damage to a creature or opponent, each kind of recipient",
            Triggers.self.dealsDamage(Recipient.AnyOf(listOf(Recipient.AnyCreature, Recipient.Opponent))), times = 2) {
            you.does(it) { by -> Effects.DealDamage(1, EffectTarget.PlayerRef(Player.EachOpponent), damageSource = by) }
            you.does(it, opponent.controls(creature(0, 5))) { by, to -> Effects.DealDamage(1, to, damageSource = by) }
        }
        rule("120.3f", "the enchanted creature deals the same damage to each other opponent and still has lifelink", players = 4) {
            you.controls(creature(1, 1) {
                triggeredAbility { trigger = Triggers.you.gainsLife(); effect = Effects.GetEnergy(1) }
            })
            val attacker = you.controls(bear(Keyword.LIFELINK))
            you.resolves(aura {
                triggeredAbility {
                    trigger = Triggers.attached.dealsCombatDamage(Recipient.Opponent)
                    effect = Effects.ForEachPlayer(Player.EachOpponent, Effects.DealDamage(
                        DynamicAmounts.conditional(Conditions.TriggeringPlayerIs(Player.You),
                            DynamicAmounts.fixed(0), DynamicAmounts.triggerDamageAmount()),
                        EffectTarget.Controller, EffectTarget.DamageSource
                    ))
                }
            }, attacker)
            attackEach(attacker to thirdPlayer)
            combatDamage()
            seats.map { it.life } shouldBe listOf(26, 18, 18, 18)
            you.counters(CounterType.ENERGY) shouldBe 2 // once for combat, once for the simultaneous damage to both other opponents
        }
        rule("508.5", "an Aura checks the defending player of the enchanted attacker", players = 3) {
            val attacker = you.controls(bear())
            you.resolves(aura {
                triggeredAbility {
                    trigger = Triggers.attached.dealsCombatDamage(Recipient.Player(Player.DefendingPlayer))
                    effect = Effects.LoseLife(1, EffectTarget.PlayerRef(Player.TriggeringPlayer))
                }
            }, attacker)
            attackEach(attacker to thirdPlayer)
            combatDamage()
            (opponent.life to thirdPlayer.life) shouldBe (20 to 17)
        }
        rule("508.5", "even when that attacker was a token the same combat damage destroyed") {
            you.does(Effects.CreateToken(3, 3, creatureTypes = setOf("Beast"), keywords = setOf(Keyword.TRAMPLE)))
            val token = you.tokens.single()
            you.resolves(aura {
                triggeredAbility {
                    trigger = Triggers.attached.dealsCombatDamage(Recipient.Player(Player.DefendingPlayer))
                    effect = gainLife(5)
                }
            }, token)
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            advanceTo(Step.PRECOMBAT_MAIN, you)
            val blocker = opponent.controls(creature(3, 1))
            attack(token)
            block(blocker to token)
            combatDamage()
            opponent.life shouldBe 18
            you.life shouldBe 25
        }
        fact("the other creature is destroyed, never the one that hurt itself") {
            val fangs = aura { triggeredAbility {
                trigger = Triggers.attached.dealsDamage(Recipient.AnyCreature)
                effect = Effects.If(
                    Conditions.EntityMatches(EffectTarget.TriggeringEntity, creatures.otherThan(EffectTarget.DamageSource)),
                    then = Effects.Destroy(EffectTarget.TriggeringEntity)
                )
            } }
            val snake = you.controls(creature(1, 5))
            val giant = opponent.controls(creature(5, 5))
            you.resolves(fangs, snake)
            you.does(snake) { Effects.DealDamage(1, it, damageSource = it) }
            snake.onBattlefield shouldBe true
            you.does(snake, giant) { by, to -> Effects.DealDamage(1, to, damageSource = by) }
            (snake.onBattlefield to giant.inGraveyard) shouldBe (true to true)
        }
        itself("a creature it damaged this turn dies", Triggers.self.damagedCreatureDies()) {
            val blocker = opponent.controls(creature(0, 5))
            attack(it)
            block(blocker to it)
            combatDamage()
            you.does(blocker) { Effects.Destroy(it) }
        }
        itself("its spell damages its only target", Triggers.self.isDealtDamage(damageType = DamageType.NonCombat)) { opponent.resolves(damageSpell(1), it) }
        itself("damage to it is prevented by a counter", Triggers.self.losesCounters(byDamagePrevention = true), text = {
            replacementEffect(PreventDamageByRemovingCounter())
        }) { opponent.resolves(damageSpell(1), it.withCounters(CounterType.PLUS_ONE_PLUS_ONE, 1)) }
        fires("another player is dealt damage", Triggers.a(mine).dealsCombatDamage(to = Recipient.AnotherPlayer)) {
            attack(you.controls(bear()))
            combatDamage()
        }
        val firstTime = Triggers.a(Filter.Creature).dealsDamage(
            Recipient.AnyPlayer, requires = setOf(DamagePredicate.SourcesFirstToPlayersThisTurn)
        )
        val pinger = creature(1, 1) {
            activatedAbility {
                cost = Costs.Free
                effect = Effects.ForEachPlayer(Player.EachOpponent, Effects.DealDamage(1, EffectTarget.Controller))
            }
        }
        fires("a creature damages players for the first time each turn", firstTime, times = 3, players = 3, theirs = 3) {
            val two = List(2) { you.controls(pinger) }
            two.forEach { creature -> repeat(2) { you.activates(creature); resolve() } }
            advanceToNextTurn()
            you.activates(two[0])
        }
        fact("damage dealt before the ability was there counts as the first time") {
            val creature = you.controls(pinger)
            you.activates(creature)
            resolve()
            you.controls(enchantment { countsEach(firstTime) })
            you.activates(creature)
            resolve()
            you.counters(CounterType.ENERGY) shouldBe 0
        }
        fires("a source's only target is dealt damage", Triggers.a().dealsDamage(requires = setOf(DamagePredicate.SourceSoleTargetIsRecipient)), theirs = 1) {
            you.resolves(damageSpell(1), opponent)
        }
        rule("607.2d", "to one of two chosen players, against the other", players = 3) {
            you.casts(enchantment {
                replacementEffect(EntersWithChoice(ChoiceType.PLAYER, playerPair = true))
                triggeredAbility {
                    trigger = Triggers.a().dealsDamage(Recipient.AnyPlayer, requires = setOf(DamagePredicate.RecipientInChosenPair))
                    effect = Effects.ForEachPlayer(CollectionSlot.TriggerCaptured.asPlayers, Effects.LoseLife(DynamicAmounts.triggerDamageAmount(), EffectTarget.Controller))
                }
            })
            resolveTop()
            chooseOption(0) // you and the opponent
            you.resolves(damageSpell(3), opponent)
            you.resolves(damageSpell(1), thirdPlayer)
            seats.map { it.life } shouldBe listOf(17, 17, 19)
        }
    }

    section("Turning up in combat") {
        itself("it enters attacking", Triggers.self.entersAttacking(), times = 0) { attack(it) }
        fires("creatures fight", Triggers.a(mine).fights(), theirs = 1) {
            you.does(you.controls(bear()), opponent.controls(creature(1, 1))) { a, b -> Effects.Fight(a, b) }
        }
        val batch = Triggers.or(Triggers.a(mine).fights(batch = true), Triggers.a(mine).oneOrMoreBecomeBlocked())
        fires("two defenders declaring blocks make one set of attackers become blocked", batch, players = 3) {
            val first = you.controls(bear())
            val second = you.controls(bear())
            val firstBlocker = opponent.controls(bear())
            val secondBlocker = thirdPlayer.controls(bear())
            attackEach(first to opponent, second to thirdPlayer)
            block(firstBlocker to first)
            block(secondBlocker to second)
        }
        fires("one or more creatures fight counts both sides together", batch) {
            you.does(you.controls(bear()), you.controls(bear())) { a, b -> Effects.Fight(a, b) }
        }
        fires("each controller observes one fight even if theirs fights second", batch, theirs = 1) {
            you.does(you.controls(bear()), opponent.controls(bear())) { a, b -> Effects.Fight(a, b) }
        }
        itself("it fights, not others", Triggers.self.fights()) {
            you.does(you.controls(bear()), opponent.controls(creature(1, 1))) { a, b -> Effects.Fight(a, b) }
            you.does(it, opponent.controls(creature(1, 1))) { a, b -> Effects.Fight(a, b) }
        }
        itself("it becomes monstrous", Triggers.self.becomesMonstrous()) { you.does(it) { Effects.BecomeMonstrous(it) } }
        itself("it becomes renowned", Triggers.self.becomesRenowned()) { you.does(it) { Effects.BecomeRenowned(it) } }
    }
})
