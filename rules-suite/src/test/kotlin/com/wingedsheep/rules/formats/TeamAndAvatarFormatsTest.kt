package com.wingedsheep.rules.formats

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
import com.wingedsheep.sdk.core.Format

/** Playing in teams, and with a vanguard-like avatar. */
class TeamAndAvatarFormatsTest : RulesTest({

    section("Two-Headed Giant") {
        rule("810.4", "a team has 30 life between them", players = 4, format = Format.TwoHeadedGiant()) {
            val ally = seats[1]
            val enemy = seats[2]
            listOf(you.life, ally.life) shouldBe listOf(30, 30)
            enemy.resolves(damageSpell(3), ally)
            listOf(you.life, ally.life, enemy.life) shouldBe listOf(27, 27, 30)
        }
        rule("810.8a", "and wins or loses together", players = 4, format = Format.TwoHeadedGiant()) {
            you.resolves(damageSpell(30), seats[3])
            seats.map { it.hasLost } shouldBe listOf(false, false, true, true)
        }
        rule("805.8", "and skips a draw step together", players = 4, format = Format.TwoHeadedGiant()) {
            val enemies = listOf(seats[2], seats[3])
            you.does(seats[3]) { Effects.SkipNextStepOrPhase(TurnPart.DRAW_STEP, it) }
            for (drawn in listOf(0, 1)) {
                advanceTo(Step.PRECOMBAT_MAIN, seats[2])
                enemies.map { it.hand.size } shouldBe listOf(drawn, drawn)
                advanceTo(Step.PRECOMBAT_MAIN, you)
            }
        }
        rule("810.1", "and a teammate isn't an opponent", players = 4, format = Format.TwoHeadedGiant()) {
            you.controls(enchantment { countsEach(Triggers.a().controlChanges(ControlChangeDirection.LOST, toOpponent = true)) })
            for ((taker, counted) in listOf(seats[1] to 0, seats[2] to 1)) {
                val bear = you.controls(creature(2, 2))
                taker.does(bear) { Effects.GainControl(it) }
                resolve()
                bear.controller shouldBe taker
                you.counters(CounterType.ENERGY) shouldBe counted
            }
        }
        rule("805.4d", "each player's upkeep gives each teammate their own choice, while each upkeep happens once",
            players = 4, format = Format.TwoHeadedGiant()) {
            val first = seats[2]
            val second = seats[3]
            second.hasInGraveyard(land())
            val permanent = you.controls(artifact(), tapped = true)
            first.controls(enchantment { countsEach(Triggers.anyPlayer.beginningOf(Step.UPKEEP)) })
            you.controls(enchantment {
                triggeredAbility {
                    trigger = Triggers.anyPlayer.beginningOf(Step.UPKEEP)
                    effect = Effects.Pipeline {
                        val chosen = chooseExactly(
                            DynamicAmounts.cardsInYourGraveyard(Player.TriggeringPlayer),
                            from = gather(Group.AllPermanents),
                            chooser = Chooser.TriggeringPlayer,
                        )
                        run(Effects.TapCollection(chosen, tap = false))
                    }
                }
            })
            advanceTo(Step.UPKEEP, first)
            stackSize shouldBe 3
            resolve()
            pending<SelectCardsDecision>().playerId shouldBe second.id
            choose(permanent)
            resolve()
            permanent.isTapped shouldBe false
            first.counters(CounterType.ENERGY) shouldBe 1
            stackSize shouldBe 0
        }
        rule("805.4d", "an intervening if is checked for each active opponent separately",
            players = 4, format = Format.TwoHeadedGiant()) {
            val watcher = enchantment {
                triggeredAbility {
                    trigger = Triggers.anOpponent.beginningOf(Step.UPKEEP)
                    interveningIf = Conditions.CompareAmounts(
                        DynamicAmounts.cardsInYourGraveyard(Player.TriggeringPlayer), ComparisonOperator.GT, 0
                    )
                    effect = Effects.GetEnergy(1)
                }
            }
            you.controls(watcher)
            seats[2].controls(watcher)
            seats[3].hasInGraveyard(land())
            advanceTo(Step.UPKEEP, seats[2])
            resolve()
            you.counters(CounterType.ENERGY) shouldBe 1
            seats[2].counters(CounterType.ENERGY) shouldBe 0
        }
        fact("a block restriction compares with the controller of each attacker on a shared turn",
            players = 4, format = Format.TwoHeadedGiant()) {
            val enemy = seats[2]
            val blocker = enemy.controls(creature(2, 2) {
                staticAbility {
                    ability = CantBlockUnless(Conditions.CompareAmounts(
                        DynamicAmounts.battlefield(Player.You, Filter.Creature).count(),
                        ComparisonOperator.GT,
                        DynamicAmounts.battlefield(Player.ControllerOfIterationEntity, Filter.Creature).count()
                    ))
                }
            })
            enemy.controls(creature(1, 1))
            val mine = you.controls(creature(1, 1))
            you.controls(creature(1, 1))
            val ally = seats[1].controls(creature(1, 1))
            attack(mine, ally, defender = enemy)
            illegal { block(blocker to mine) }
            block(blocker to ally)
            combatDamage()
            ally.inGraveyard shouldBe true
            enemy.life shouldBe 29
        }
        fact("a player may choose either member of the active team", players = 4, format = Format.TwoHeadedGiant()) {
            val defender = seats[2]
            val wall = defender.controls(creature(0, 4) {
                triggeredAbility {
                    trigger = Triggers.self.isDealtDamage()
                    val damage = DynamicAmounts.triggerDamageAmount()
                    effect = Effects.Pipeline {
                        run(Effects.GainLife(damage))
                        val active = filter(Player.Each, Conditions.IsYourTurn)
                        val player = chooseExactly(1, active, useTargetingUI = true)
                        run(Effects.LoseLife(damage, EffectTarget.PlayerRef(player.asPlayers)))
                    }
                }
            })
            you.resolves(damageSpell(2), wall)
            val choice = pending<SelectCardsDecision>()
            choice.playerId shouldBe defender.id
            choice.options.toSet() shouldBe setOf(you.id, seats[1].id)
            choose(seats[1])
            resolve()
            (you.life to defender.life) shouldBe (28 to 32)
        }
        rule("805.10b", "one head's attack doesn't bring along the creatures of the other, when each opponent attacks together",
            players = 4, format = Format.TwoHeadedGiant()) {
            val ally = seats[1]
            val enemy = seats[2]
            enemy.controls(enchantment {
                staticAbility {
                    ability = MustAttack(Group(Filter.Creature.opponentControls()), joins = JoinAttackOf.MemberWithSameController)
                }
            })
            val (mine, another) = List(2) { you.controls(creature(2, 2)) }
            val theirs = ally.controls(creature(2, 2))
            illegal { attack(mine, defender = enemy) }
            illegal { attack(mine, theirs, defender = enemy) }
            legal { attack(theirs, defender = enemy) }
            attack(mine, another, defender = enemy)
        }
        rule("810.8d", "at 15 poison counters", players = 4, format = Format.TwoHeadedGiant()) {
            val enemy = seats[2]
            you.does(enemy) { Effects.AddCounters(CounterType.POISON, 14, it) }
            enemy.hasLost shouldBe false
            you.does(seats[3]) { Effects.AddCounters(CounterType.POISON, 1, it) }
            enemy.hasLost shouldBe true
        }
    }

    section("Team vs. Team") {
        rule("808.1", "teammates keep their own life, and can't attack each other", players = 4, format = Format.TeamVsTeam()) {
            val ally = seats[1]
            seats[2].resolves(damageSpell(3), ally)
            listOf(you.life, ally.life) shouldBe listOf(20, 17)
            val bear = you.controls(creature(2, 2))
            illegal { attack(bear, defender = ally) }
            attack(bear, defender = seats[2])
        }
        fact("each opponent's upkeep is not a teammate's", players = 4, format = Format.TeamVsTeam()) {
            you.controls(enchantment { countsEach(Triggers.anOpponent.beginningOf(Step.UPKEEP)) })
            repeat(4) { advanceToNextTurn() }
            resolve()
            you.counters(CounterType.ENERGY) shouldBe 2
        }
    }

    section("Momir Basic") {
        val avatar = card("Random Avatar") {
            typeLine = "Vanguard"
            activatedAbility {
                cost = Costs.Mana("{X}")
                activateFromZone = Zone.COMMAND
                effect = Effects.CreateRandomCreatureTokenWithManaValue(DynamicAmounts.xValue())
            }
        }
        val pool = listOf(creature(2, 2, cost = "{2}", name = "Pool Bear"), creature(5, 5, cost = "{5}", name = "Pool Giant"))
        fact("a random creature of the mana value you paid", format = Format.MomirBasic(avatarCardName = avatar.name, eligibleCreatureNames = pool.map { it.name }), alsoExisting = pool + avatar) {
            you.life shouldBe 24
            you.activates(obj(state.getZone(you.id, Zone.COMMAND).single()), x = 2, paying = "{2}")
            resolve()
            you.tokens.map { it.name } shouldBe listOf("Pool Bear")
        }
        val picky = creature(3, 3, cost = "{3}", name = "Pool Picky") { replacementEffect(EntersWithChoice(ChoiceType.COLOR)) }
        val paired = listOf(picky, creature(3, 3, cost = "{3}", name = "Pool Plain"))
        fact("twice, when you create twice as many tokens", format = Format.MomirBasic(avatarCardName = avatar.name, eligibleCreatureNames = paired.map { it.name }), alsoExisting = paired + avatar) {
            you.controls(replacing(MultiplyTokenCreation()))
            repeat(3) {
                you.activates(obj(state.getZone(you.id, Zone.COMMAND).single()), x = 3, paying = "{3}")
                resolve()
                while (decision != null) chooseColor(Color.RED)
                resolve()
                you.tokens.takeLast(2).map { it.name }.distinct().size shouldBe 1
                advanceToNextTurn(); advanceToNextTurn()
            }
            you.tokens.size shouldBe 6
        }
    }
})
