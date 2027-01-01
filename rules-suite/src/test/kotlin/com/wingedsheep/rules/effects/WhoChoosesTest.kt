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

/** Which player makes a choice, and who gets to see what is chosen from. */
class WhoChoosesTest : RulesTest({
    val bear = creature(2, 2)
    fun Game.asked() = seat(decision!!.playerId)

    /** Of three cards on top of your library, [chooser] picks one; [knowing] sets the ability up so that this is your opponent. */
    fun choosingOne(chooser: Chooser): Effect = Effects.Pipeline {
        val card = chooseExactly(1, gather(CardSource.TopOfLibrary(3, Player.You)), chooser = chooser, alwaysPrompt = true)
        exile(card)
    }

    section("A card, by") {
        fun Game.opponentPicks() {
            asked() shouldBe opponent
            choose(you.library.first())
            resolve()
            you.exile.size shouldBe 1
        }
        fact("an opponent chosen for it", players = 3) {
            you.does(Effects.ChooseOpponent() then choosingOne(Chooser.ChosenOpponent))
            chooseOption("Player 2")
            opponentPicks()
        }
        fact("an opponent chosen to get the creature that exiles itself first", players = 3) {
            val demon = you.controls(creature(5, 5) {
                activatedAbility {
                    cost = Costs.Free
                    effect = Effects.ChooseOpponent() then
                        Effects.Move(EffectTarget.Self, Zone.EXILE) then
                        Effects.Move(
                            EffectTarget.Self, Zone.BATTLEFIELD,
                            controllerOverride = EffectTarget.PlayerRef(Player.ChosenOpponent)
                        )
                }
            })
            you.activates(demon)
            resolve()
            chooseOption("$thirdPlayer")
            demon.controller shouldBe thirdPlayer
        }
        fact("the controller of the target") {
            you.does(opponent.controls(bear)) { choosingOne(Chooser.ControllerOfTarget) }
            opponentPicks()
        }
        rule("701.9b", "a target opponent, from the hand you revealed") {
            val cards = List(2) { you.holds(land()) }
            you.does(opponent) {
                Effects.Pipeline {
                    run(Effects.RevealHand(EffectTarget.Controller))
                    discard(chooseExactly(1, gather(Zone.HAND), chooser = Chooser.TargetPlayer))
                }
            }
            asked() shouldBe opponent
            pending<SelectCardsDecision>().options shouldContainExactlyInAnyOrder cards.map { it.id }
            choose(cards[1])
            cards.map { it.zone } shouldBe listOf(Zone.HAND, Zone.GRAVEYARD)
        }
        rule("701.9b", "you, from the hand a target opponent revealed, who then discards it") {
            val cards = List(2) { opponent.holds(land()) }
            you.holds(land())
            you.controls(enchantment { countsEach(Triggers.anOpponent.discards()) })
            you.resolves(instant {
                val player = target(Targets.Opponent)
                effect = Effects.Pipeline {
                    run(Effects.RevealHand(player))
                    discard(chooseExactly(1, gather(Zone.HAND, player.asPlayer)), player.asPlayer)
                }
            }, opponent)
            asked() shouldBe you
            pending<SelectCardsDecision>().options shouldContainExactlyInAnyOrder cards.map { it.id }
            choose(cards[1])
            resolve()
            cards.map { it.zone } shouldBe listOf(Zone.HAND, Zone.GRAVEYARD)
            you.counters(CounterType.ENERGY) shouldBe 1
        }
        fact("the defending player") {
            attack(you.controls(creature(2, 2) { triggeredAbility { trigger = Triggers.self.attacks(); effect = choosingOne(Chooser.DefendingPlayer) } }))
            resolve()
            opponentPicks()
        }
        fact("the player who set it off") {
            you.controls(enchantment { triggeredAbility { trigger = Triggers.anyPlayer.casts(); effect = choosingOne(Chooser.TriggeringPlayer) } })
            opponent.casts(spell(Effects.Nothing))
            resolve()
            opponentPicks()
        }
        fact("the controller of the permanent that set it off") {
            you.controls(enchantment { triggeredAbility { trigger = Triggers.a(Filter.Creature).dies(); effect = choosingOne(Chooser.ControllerOfTriggeringEntity) } })
            you.does(opponent.controls(bear)) { Effects.Destroy(it) }
            opponentPicks()
        }
        fact("the controller of what it is chosen from") {
            val (first, second) = List(2) { opponent.controls(bear) }
            you.does(Effects.Pipeline {
                sacrifice(chooseExactly(1, gather(Filter.Creature), chooser = Chooser.ControllerOfSelection, alwaysPrompt = true))
            })
            asked() shouldBe opponent
            choose(second)
            resolve()
            opponent.creatures shouldBe listOf(first)
        }
        fact("one player chooses for each seat before control passes to each left neighbor", players = 3) {
            val mine = List(2) { you.controls(bear) }
            val theirs = List(2) { opponent.controls(bear) }
            thirdPlayer.controls(land())
            you.does(Effects.Pipeline {
                val chosen = collectFrom(Player.EachStartingWithYou) {
                    chooseExactly(
                        1, gather(Filter.NonlandPermanent, player = Player.You),
                        chooser = Chooser.SourceController, useTargetingUI = true
                    )
                }
                val recipient = Player.Neighbor(SeatDirection.LEFT, from = Player.ControllerOfIterationEntity)
                run(Effects.ForEachInCollection(
                    chosen, Effects.GiveControl(EffectTarget.IterationEntity, EffectTarget.PlayerRef(recipient))
                ))
            })
            asked() shouldBe you
            choose(mine.first())
            mine.first().controller shouldBe you
            asked() shouldBe you
            choose(theirs.last())
            resolve()
            mine.map { it.controller } shouldBe listOf(opponent, you)
            theirs.map { it.controller } shouldBe listOf(opponent, thirdPlayer)
        }
        fact("the ability's controller, though each player is looked at in turn") {
            val dead = seats.map { seat -> List(2) { seat.hasInGraveyard(bear) } }
            you.does(Effects.ForEachPlayer(Player.Each, Effects.Pipeline {
                exile(chooseExactly(1, gather(CardSource.FromZone(Zone.GRAVEYARD, Player.You, Filter.Creature)), chooser = Chooser.SourceController, alwaysPrompt = true))
            }))
            for (cards in dead) { asked() shouldBe you; choose(cards[1]) }
            resolve()
            seats.map { it.exile.size } shouldBe listOf(1, 1)
        }
    }

    section("A target, by") {
        fun pinger(chooser: TargetChooser, trigger: TriggerSpec) = enchantment {
            triggeredAbility { this.trigger = trigger; val it = target(TargetFilter.Creature, chooser = chooser); effect = Effects.Destroy(it) }
        }
        fun Game.opponentAims(at: Obj) {
            resolve()
            asked() shouldBe opponent
            chooseTargets(at)
            resolve()
            at.onBattlefield shouldBe false
        }
        rule("603.3d", "the defender chooses a legal target of the attacker's ability", players = 3) {
            val walker = thirdPlayer.controls(planeswalker(4))
            val warded = you.controls(creature(2, 2, Keyword.HEXPROOF))
            val attacker = you.controls(creature(2, 2) {
                triggeredAbility {
                    trigger = Triggers.self.attacks()
                    val chosen = target(TargetFilter.Creature, chooser = TargetChooser.DefendingPlayer)
                    effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, chosen)
                }
            })
            attack(attacker, defender = walker)
            asked() shouldBe thirdPlayer
            chooseTargets(warded)
            resolve()
            warded.stats shouldBe (3 to 3)
        }
        rule("603.3d", "the player who set it off") {
            val bears = List(2) { you.controls(bear) }
            you.controls(pinger(TargetChooser.TriggeringPlayer, Triggers.anyPlayer.gainsLife()))
            opponent.does(gainLife())
            opponentAims(bears[1])
        }
        rule("603.3d", "the controller of the permanent that set it off") {
            you.controls(pinger(TargetChooser.ControllerOfTriggeringEntity, Triggers.a(Filter.Creature).becomesTapped()))
            val bears = List(2) { opponent.controls(bear) }
            opponent.does(bears[0]) { Effects.Tap(it) }
            opponentAims(bears[1])
        }
        rule("601.2c", "an opponent, of a creature they control") {
            val (mine, theirs) = you.controls(creature(4, 4)) to List(2) { opponent.controls(bear) }
            val arena = you.controls(artifact { activatedAbility {
                cost = Costs.Free
                val yours = target(TargetFilter.CreatureYouControl)
                val chosen = target(TargetFilter.CreatureOpponentControls, chooser = TargetChooser.ControllingOpponent)
                effect = Effects.Fight(yours, chosen)
            } })
            you.activates(arena, mine)
            asked() shouldBe opponent
            chooseTargets(theirs[1])
            resolve()
            theirs[1].onBattlefield shouldBe false
        }
        rule("602.3", "the opponent who controls the first target chooses the second", players = 3) {
            val first = thirdPlayer.controls(bear)
            val second = opponent.controls(bear)
            val source = you.controls(artifact { activatedAbility {
                cost = Costs.Free
                target(TargetFilter.CreatureOpponentControls)
                val chosen = target(TargetFilter.Creature, chooser = TargetChooser.OpponentControllingFirstTarget)
                effect = Effects.Destroy(chosen)
            } })
            you.activates(source, first)
            asked() shouldBe thirdPlayer
            chooseTargets(second)
            resolve()
            second.onBattlefield shouldBe false
            first.onBattlefield shouldBe true
        }
        fact("chance") {
            val gun = you.controls(artifact { activatedAbility { cost = Costs.Free; effect = Effects.DealDamage(2, target(AnyTarget(chooser = TargetChooser.Random))) } })
            val creatures = listOf(you.controls(creature(1, 9)), opponent.controls(creature(1, 9)))
            you.activates(gun)
            decision shouldBe null
            // The event names everything that could have been picked, so a client can show the draw.
            val draw = driver.events.filterIsInstance<RandomTargetChosenEvent>().first()
            draw.sourceId shouldBe gun.id
            draw.candidateIds shouldContainExactlyInAnyOrder seats.map { it.id } + creatures.map { it.id }
            (draw.chosenId in draw.candidateIds) shouldBe true
            resolve()
            val hurt = seats.sumOf { 20 - it.life } + seats.flatMap { it.creatures }.sumOf { it.damage }
            hurt shouldBe 2
        }
        fact("chance, as it resolves, and not as a target") {
            val gem = you.controls(artifact())
            you.does(Effects.Pipeline {
                val player = selectTarget(TargetPlayer(), nonTargeting = true, atRandom = true)
                run(Effects.GiveControl(gather(CardSource.BattlefieldMatching(Filter.Artifact)).asTarget, player.asTarget))
            })
            decision shouldBe null
            driver.events.filterIsInstance<RandomTargetChosenEvent>().single().candidateIds shouldContainExactlyInAnyOrder seats.map { it.id }
            gem.onBattlefield shouldBe true
        }
        rule("601.2c", "as part of a trigger's effect, a creature with hexproof can't be it") {
            opponent.controls(creature(2, 2, Keyword.HEXPROOF))
            val soft = opponent.controls(bear)
            you.does(Effects.Pipeline { run(Effects.Destroy(selectTarget(TargetObject(filter = TargetFilter.Creature)).asTarget)) })
            if (decision != null) chooseTargets(soft)
            resolve()
            opponent.creatures.size shouldBe 1
            soft.onBattlefield shouldBe false
        }
        rule("608.2d", "nobody, when there is none to choose, and the rest still happens") {
            you.does(Effects.Pipeline {
                run(Effects.Destroy(selectTarget(TargetObject(filter = TargetFilter.Creature)).asTarget))
                run(gainLife())
            })
            (decision to you.life) shouldBe (null to 21)
        }
    }

    section("The order cards go in") {
        rule("401.4", "their owner's, on the bottom of a library") {
            val (first, second) = List(2) { opponent.controls(bear) }
            you.does(Effects.ForEachPlayer(Player.Each, Effects.Pipeline {
                toLibraryBottom(gather(CardSource.BattlefieldMatching(Filter.Creature.ownedByYou())), order = CardOrder.OwnerChooses)
            }))
            asked() shouldBe opponent
            choose(second, first)
            resolve()
            opponent.library.takeLast(2) shouldBe listOf(second, first)
        }
        fact("yours, on top") {
            val cards = you.library.take(3)
            you.does(Patterns.Library.lookAtTopAndReorder(3))
            choose(*cards.reversed().toTypedArray())
            resolve()
            you.library.take(3) shouldBe cards.reversed()
        }
    }

    section("Who sees them") {
        fact("no one, face down in exile, or whoever exiled them") {
            val hidden = you.hasOnTopOfLibrary(bear)
            you.does(Effects.Pipeline { exile(gather(CardSource.TopOfLibrary(1), lookAudience = LookAudience.None), faceDown = FaceDownMode.HIDDEN) })
            (you.sees(hidden) to opponent.sees(hidden)) shouldBe (false to false)
            val known = you.hasOnTopOfLibrary(bear)
            you.does(Effects.Pipeline {
                move(gather(CardSource.TopOfLibrary(1)), CardDestination.ToZone(Zone.EXILE), faceDown = FaceDownMode.HIDDEN, lookableInExile = true)
            })
            (you.sees(known) to opponent.sees(known)) shouldBe (true to false)
        }
        fact("everyone, once turned face up") {
            val hidden = you.hasOnTopOfLibrary(bear)
            val box = you.controls(artifact {
                activatedAbility { cost = Costs.Free; effect = Effects.Pipeline { exile(gather(CardSource.TopOfLibrary(1)), faceDown = FaceDownMode.HIDDEN, linkToSource = true) } }
                activatedAbility { cost = Costs.Free; effect = Effects.Pipeline { turnFaceUp(gather(CardSource.FromLinkedExile())) } }
            })
            you.activates(box); resolve()
            opponent.sees(hidden) shouldBe false
            you.activates(box, index = 1); resolve()
            opponent.sees(hidden) shouldBe true
        }
        fact("every face-down creature a player controls") {
            val hidden = opponent.hasOnTopOfLibrary(creature(5, 5))
            opponent.does(Patterns.Library.lookAtTopAndKeep(count = 1, keepCount = 1, keepDestination = CardDestination.ToZone(Zone.BATTLEFIELD),
                restDestination = CardDestination.ToZone(Zone.LIBRARY, placement = ZonePlacement.Bottom), keepFaceDown = FaceDownMode.CLOAK))
            if (decision != null) choose(hidden)
            (hidden.stats to you.sees(hidden)) shouldBe ((2 to 2) to false)
            you.does(opponent) { Effects.LookAtFaceDown(it, FaceDownLookScope.ALL_CONTROLLED_BY_TARGET_PLAYER) }
            you.sees(hidden) shouldBe true
        }
    }
})
