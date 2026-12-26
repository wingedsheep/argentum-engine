package com.wingedsheep.rules.vocabulary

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

/** Which players "that player", "each other player", "its controller" and so on are. */
class PlayerReferenceTest : RulesTest({

    /** Every player [player] names, in order, each gains 1 life. */
    fun gain(player: Player) = Effects.ForEachPlayer(player, gainLife())

    /** The players who gained life, in the order they did. */
    fun Game.gained() = driver.events.filterIsInstance<LifeChangedEvent>().map { seat(it.playerId) }

    section("Whose turn, and in what order") {
        fun Section.order(words: String, player: Player, vararg expected: Int) = rule("101.4", words, players = 3) {
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            you.does(gain(player))
            gained() shouldBe expected.map { seats[it] }
        }
        order("the active player", Player.ActivePlayer, 1)
        order("all, the active player first", Player.ActivePlayerFirst, 1, 2, 0)
        order("all, starting with you", Player.EachStartingWithYou, 0, 1, 2)
        order("all, starting with the next opponent", Player.EachStartingWithNextOpponent, 1, 2, 0)
        order("each other player", Player.EachOtherPlayer, 1, 2)
        rule("102.3", "each teammate", players = 4, format = Format.TwoHeadedGiant()) {
            val hands = seats.map { it.hand.size }
            you.does(Effects.ForEachPlayer(Player.EachTeammate, Effects.DrawCards(1)))
            seats.map { it.hand.size }.zip(hands) { now, before -> now - before } shouldBe listOf(0, 1, 0, 0)
        }
        fact("the player on either side, and the nearest opponent on that side", players = 3) {
            fun hit(player: Player) = you.does(Effects.LoseLife(1, EffectTarget.PlayerRef(player)))
            hit(Player.Neighbor(SeatDirection.LEFT))
            (opponent.life to thirdPlayer.life) shouldBe (19 to 20)
            hit(Player.Neighbor(SeatDirection.RIGHT, opponentsOnly = true))
            (opponent.life to thirdPlayer.life) shouldBe (19 to 19)
        }
    }

    section("Targeted") {
        fact("target player or opponent", players = 3) {
            you.resolves(instant { target(Targets.Player); effect = gain(Player.TargetPlayer) }, thirdPlayer)
            you.resolves(instant { target(Targets.Opponent); effect = gain(Player.TargetOpponent) }, opponent)
            gained() shouldBe listOf(thirdPlayer, opponent)
        }
        fact("each player targeted, or one of them", players = 3) {
            fun both(player: Player) = instant { target(TargetPlayer(count = 2)); effect = gain(player) }
            you.resolves(both(Player.EachTargetedPlayer), opponent, thirdPlayer)
            you.resolves(both(Player.ContextPlayer(1)), opponent, thirdPlayer)
            gained() shouldBe listOf(opponent, thirdPlayer, thirdPlayer)
        }
        rule("108.3", "the controller and the owner of a target", players = 3) {
            val stolen = opponent.controls(creature(1, 1))
            you.does(stolen, thirdPlayer) { it, player -> Effects.GiveControl(it, player) }
            you.does(stolen) { gain(Player.ControllerOf("target creature")) }
            you.does(stolen) { gain(Player.OwnerOf("target creature")) }
            gained() shouldBe listOf(thirdPlayer, opponent)
        }
        fact("only a player who fits the description") {
            val attacker = you.controls(creature(1, 1))
            val spell = instant {
                target(TargetPlayer(restriction = PlayerAttackedWithCreaturesThisTurn(Player.Candidate, Filter.Creature, atLeast = 1)))
                effect = gain(Player.TargetPlayer)
            }
            illegal { you.casts(spell, you) }
            attack(attacker)
            illegal { you.casts(spell, opponent) }
            you.resolves(spell, you)
            gained() shouldBe listOf(you)
        }
    }

    section("In combat") {
        fun Section.combat(words: String, cr: String, player: Player, vararg expected: Int) = rule(cr, words, players = 3) {
            you.controls(enchantment { triggeredAbility { trigger = Triggers.you.attacks(); effect = gain(player) } })
            attack(you.controls(creature(1, 1)), defender = opponent)
            resolve()
            gained() shouldBe expected.map { seats[it] }
        }
        combat("each defending player, attacked or not", "506.2", Player.EachDefendingPlayer, 1, 2)
        combat("each player being attacked", "506.2", Player.EachAttackedPlayer, 1)
        rule("805.10e", "each attacker has its own defending player even on shared team turns",
            players = 4, format = Format.TwoHeadedGiant()) {
            val first = seats[2]
            val second = seats[3]
            first.controls(land())
            repeat(2) { second.controls(land()) }
            val walker = second.controls(planeswalker(5))
            val direct = you.controls(creature(1, 1))
            val indirect = you.controls(creature(1, 1))
            val ward = second.controls(static(GrantDynamicStats(
                Group(Filter.Creature.attackingDefenderOf(EffectTarget.Self, includeTeammates = false)),
                Amount.Fixed(0), Amount.Fixed(1),
            )))
            attackEach(direct to first, indirect to walker)
            // Either teammate may block both attackers. Only the second player defends the walker.
            matching(Filter.Creature.attackingDefenderOf(EffectTarget.Self), ward, by = second) shouldBe setOf(direct, indirect)
            you.does(Effects.Pipeline {
                forEachPlayer(Player.EachDefendingPlayer) {
                    val defender = storePlayer()
                    val lands = DynamicAmounts.battlefield(Player.You, Filter.Land.nonbasic()).count()
                    run(Effects.ForEachInGroup(
                        Group(Filter.Creature.attackingDefenderOf(defender.asTarget, includeTeammates = false)),
                        Effects.ModifyStats(lands, Amount.Fixed(0), EffectTarget.IterationEntity)
                    ))
                }
            })
            direct.stats shouldBe (2 to 1)
            indirect.stats shouldBe (3 to 2)
        }
        rule("508.5", "a blocked attacker's defending player is remembered after it leaves", players = 3) {
            val attacker = you.controls(creature(1, 1))
            val blocker = opponent.controls(creature(1, 2))
            val defended = opponent.controls(land())
            val unrelated = thirdPlayer.controls(land())
            you.resolves(aura {
                triggeredAbility {
                    trigger = Triggers.attached.becomesBlocked()
                    effect = Effects.ForEachInGroup(
                        Group(Filter.Land.targetPlayerControls(EffectTarget.PlayerRef(Player.DefendingPlayer))),
                        Effects.Tap(EffectTarget.IterationEntity)
                    )
                }
            }, attacker)
            attack(attacker, defender = opponent)
            block(blocker to attacker)
            stackSize shouldBe 1
            you.does(attacker) { Effects.Destroy(it) }
            defended.isTapped shouldBe true
            unrelated.isTapped shouldBe false
        }
    }

    section("Of something else") {
        fact("the controller of what caused the trigger") {
            you.controls(enchantment {
                triggeredAbility { trigger = Triggers.a(Filter.Creature).dies(); effect = gain(Player.ControllerOfTriggeringEntity) }
            })
            you.does(opponent.controls(creature(1, 1))) { Effects.Destroy(it) }
            gained() shouldBe listOf(opponent)
        }
        fact("the controller of the spell or ability that did it") {
            you.holds(land {
                triggeredAbility {
                    trigger = Triggers.self.isDiscarded(cause = ZoneChangeCause.DiscardedByOpponentEffect)
                    effect = gain(Player.ControllerOfCause)
                }
            })
            legal {
                you.does(you) { Effects.Discard(1, it) }
                you.life shouldBe 20 // not when you do it yourself
            }
            opponent.does(you) { Effects.Discard(1, it) }
            gained() shouldBe listOf(opponent)
        }
        fact("the controller of the permanent that granted the ability") {
            you.controls(static(GrantActivatedAbility(ActivatedAbility(AbilityId("granted"), Costs.Free, gain(Player.ControllerOfGrantingSource)), Group(Filter.Creature))))
            opponent.activates(opponent.controls(creature(1, 1)))
            resolve()
            gained() shouldBe listOf(you)
        }
        fact("the controller of each of several permanents") {
            val pair = listOf(you, opponent).map { it.controls(artifact()) }
            you.does(Effects.Pipeline {
                run(Effects.ForEachInCollection(gather(Filter.Artifact), Effects.GainLife(1, EffectTarget.PlayerRef(Player.ControllerOfIterationEntity))))
            })
            pair.size shouldBe 2
            gained().toSet() shouldBe setOf(you, opponent)
        }
        rule("611.3a", "the controller of each permanent a static ability affects") {
            you.controls(static(GrantDynamicStats(
                Group(Filter.Creature), DynamicAmounts.creatureCardsInYourGraveyard(Player.ControllerOfAffectedEntity), Amount.Fixed(0),
            )))
            opponent.hasInGraveyard(creature(1, 1))
            (you.controls(creature(1, 1)).power to opponent.controls(creature(1, 1)).power) shouldBe (1 to 2)
        }
        fact("the owners of the cards exiled with it") {
            val vault = you.controls(artifact {
                activatedAbility {
                    cost = Costs.Free
                    effect = Effects.Pipeline { exile(gather(Filter.Creature), linkToSource = true) }
                }
                activatedAbility { cost = Costs.Free; effect = gain(Player.OwnersOfLinkedExile) }
            })
            repeat(2) { opponent.controls(creature(1, 1)) }
            you.activates(vault)
            resolve()
            you.activates(vault, index = 1)
            resolve()
            gained() shouldBe listOf(opponent)
        }
        rule("607.2d", "the player chosen as it entered") {
            val doll = you.casts(artifact {
                replacementEffect(EntersWithChoice(ChoiceType.PLAYER))
                activatedAbility { cost = Costs.Free; effect = gain(Player.ChosenPlayer) }
            })
            resolveTop()
            chooseOption(1)
            you.activates(doll)
            resolve()
            gained() shouldBe listOf(opponent)
        }
    }
})
