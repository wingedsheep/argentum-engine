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
import com.wingedsheep.sdk.scripting.predicates.*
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
        rule("121.2c", "only the caster and the chosen opponent draw, starting with the active opponent", players = 3) {
            val sharedDraw = instant {
                val other = target(Targets.Opponent)
                effect = Effects.ForEachPlayer(Player.ActivePlayerFirst, Effects.If(
                    condition = Conditions.Any(
                        Conditions.PlayerIs(Player.You, Player.ControllerOfSource),
                        Conditions.PlayerIs(Player.You, other.asPlayer),
                    ),
                    then = Effects.DrawCards(2)
                ))
            }
            val before = driver.events.size
            opponent.resolves(sharedDraw, you)
            driver.events.drop(before).filterIsInstance<CardsDrawnEvent>().map { it.playerId to it.count } shouldBe
                listOf(you.id to 2, opponent.id to 2)
        }
        rule("102.3", "each teammate", players = 4, format = Format.TwoHeadedGiant()) {
            val hands = seats.map { it.hand.size }
            you.does(Effects.ForEachPlayer(Player.EachTeammate, Effects.DrawCards(1)))
            seats.map { it.hand.size }.zip(hands) { now, before -> now - before } shouldBe listOf(0, 1, 0, 0)
        }
        rule("102.3", "your team controls", players = 4, format = Format.TwoHeadedGiant()) {
            val creatures = seats.map { it.controls(creature(1, 1)) }
            you.controls(creature(1, 1) {
                staticAbility { ability = GrantKeyword(Keyword.FLYING, Group(Filter.Creature.yourTeamControls())) }
            })
            creatures.map { it has Keyword.FLYING } shouldBe listOf(true, true, false, false)
        }
        fact("the player on either side, and the nearest opponent on that side", players = 3) {
            fun hit(player: Player) = you.does(Effects.LoseLife(1, EffectTarget.PlayerRef(player)))
            hit(Player.Neighbor(SeatDirection.LEFT))
            (opponent.life to thirdPlayer.life) shouldBe (19 to 20)
            hit(Player.Neighbor(SeatDirection.RIGHT, opponentsOnly = true))
            (opponent.life to thirdPlayer.life) shouldBe (19 to 19)
        }
    }

    section("A neighbor's permanents") {
        fact("can be the only legal targets, and the only ones gathered", players = 3) {
            val left = EffectTarget.PlayerRef(Player.Neighbor(SeatDirection.LEFT))
            val theirs = Filter.Creature.targetPlayerControls(left)
            val (mine, next, last) = seats.map { it.controls(creature(2, 2)) }
            val tapper = targeting(TargetFilter(theirs)) { Effects.Tap(it) }
            illegal { you.casts(tapper, last) }
            illegal { you.casts(tapper, mine) }
            you.resolves(tapper, next)
            you.does(Effects.Pipeline {
                run(Effects.ForEachInCollection(gather(theirs), Effects.Destroy(EffectTarget.IterationEntity)))
            })
            listOf(mine, next, last).map { it.onBattlefield } shouldBe listOf(true, false, true)
        }
    }

    section("The player an attacker attacked") {
        fact("is remembered by an observer's trigger after the attacking token is gone", players = 3) {
            you.controls(enchantment {
                triggeredAbility {
                    trigger = Triggers.a(Filter.Creature.youControl()).attacks()
                    effect = Effects.ForEachPlayer(
                        Player.EachOpponent,
                        Effects.If(Conditions.Not(Conditions.PlayerIs(Player.You, Player.DefendingPlayer)), gainLife())
                    )
                }
            })
            you.does(Effects.CreateToken(2, 2, creatureTypes = setOf("Bear"), keywords = setOf(Keyword.HASTE)))
            val token = you.battlefield.last()
            attack(token, defender = opponent)
            you.resolves(targeting(TargetFilter.Creature) { Effects.Destroy(it) }, token)
            resolve()
            seats.map { it.life } shouldBe listOf(20, 20, 21)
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
        rule("608.2c", "each player targeted, for an effect that takes their cards or hits them all", players = 3) {
            val cards = seats.map { it.hasInGraveyard(creature(1, 1)) }
            val exile = instant {
                target(TargetPlayer(unlimited = true))
                effect = Effects.Pipeline { move(gather(Zone.GRAVEYARD, Player.EachTargetedPlayer), CardDestination.ToZone(Zone.EXILE)) } then
                    Effects.LoseLife(1, EffectTarget.PlayerRef(Player.EachTargetedPlayer))
            }
            you.resolves(exile)
            cards.map { it.zone } shouldBe List(3) { Zone.GRAVEYARD }
            you.resolves(exile, opponent, thirdPlayer)
            cards.map { it.zone } shouldBe listOf(Zone.GRAVEYARD, Zone.EXILE, Zone.EXILE)
            seats.map { it.life } shouldBe listOf(20, 19, 19)
        }
        fact("each player targeted exiles from the top of their library", players = 3) {
            val tops = seats.map { it.hasOnTopOfLibrary(creature(1, 1, cost = "{5}")) }
            val exile = instant {
                target(TargetPlayer(unlimited = true))
                effect = Effects.ExileLibraryUntilManaValue(Player.EachTargetedPlayer, threshold = 5, storeAs = "exiled")
            }
            you.resolves(exile)
            you.resolves(exile, opponent, thirdPlayer)
            tops.map { it.zone } shouldBe listOf(Zone.LIBRARY, Zone.EXILE, Zone.EXILE)
        }
        rule("108.3", "the controller and the owner of a target", players = 3) {
            val stolen = opponent.controls(creature(1, 1))
            you.does(stolen, thirdPlayer) { it, player -> Effects.GiveControl(it, player) }
            you.does(stolen) { gain(Player.ControllerOf("target creature")) }
            you.does(stolen) { gain(Player.OwnerOf("target creature")) }
            gained() shouldBe listOf(thirdPlayer, opponent)
        }
        rule("608.2h", "as many as the target's controller has, whoever owns it", players = 3) {
            val stolen = opponent.controls(creature(0, 9))
            you.does(stolen, thirdPlayer) { it, player -> Effects.GiveControl(it, player) }
            for ((player, count) in listOf(you to 4, opponent to 1, thirdPlayer to 2)) repeat(count) { player.controls(land()) }
            thirdPlayer.controls(land("Basic Land — Forest"))
            you.does(stolen) {
                Effects.DealDamage(DynamicAmounts.count(Player.ControllerOf("target creature"), Zone.BATTLEFIELD, Filter.NonbasicLand), it)
            }
            stolen.damage shouldBe 2
        }
        rule("608.2b", "a player target must still differ from the departed token's last controller", players = 3) {
            you.controls(enchantment {
                triggeredAbility {
                    trigger = Triggers.a(Filter.Permanent.token()).enters()
                    val recipient = target(TargetPlayer(
                        restriction = Conditions.Not(Conditions.candidateIs(Player.ControllerOfTriggeringEntity))
                    ))
                    effect = Effects.GainLife(2, recipient)
                }
            })
            you.casts(instant { effect = Effects.CreateToken(2, 2, creatureTypes = setOf("Bear")) })
            resolveTop()
            pending<ChooseTargetsDecision>().legalTargets[0]!!.toSet() shouldBe setOf(opponent.id, thirdPlayer.id)
            chooseTargets(opponent)
            val token = you.battlefield.last()
            opponent.casts(targeting(TargetFilter.Creature) { Effects.GainControl(it) then Effects.Destroy(it) }, token)
            resolveTop()
            token.onBattlefield shouldBe false
            resolve()
            opponent.life shouldBe 20
        }
        val takings: Map<String, (EffectTarget) -> Effect> = mapOf(
            "milling" to { Patterns.Library.mill(3, it) },
            "discarding" to { Effects.Discard(1, it) },
            "scrying" to { Patterns.Library.scry(1, it) },
        )
        for ((what, effect) in takings) {
            fact("$what is for nobody when no player was chosen") {
                val card = you.holds(land())
                you.controls(enchantment { countsEach(Triggers.you.scries()) })
                val libraries = seats.map { it.library }
                you.resolves(instant { this.effect = effect(target(Targets.Player, optional = true)) })
                (decision to you.hand) shouldBe (null to listOf(card))
                seats.map { it.library } shouldBe libraries
                you.counters(CounterType.ENERGY) shouldBe 0
            }
            rule("608.2b", "$what is for nobody when the player became an illegal target") {
                val bear = opponent.controls(creature(2, 2))
                val card = you.holds(land())
                val libraries = seats.map { it.library }
                you.casts(instant {
                    val (creature, player) = target(TargetFilter.Creature) to target(Targets.Opponent)
                    this.effect = Effects.Destroy(creature) then effect(player)
                }, bear, opponent)
                opponent.controls(static(GrantHexproofToController))
                resolve()
                bear.inGraveyard shouldBe true
                (decision to you.hand) shouldBe (null to listOf(card))
                seats.map { it.library } shouldBe libraries
            }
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

    section("Players worked out along the way") {
        fact("every one of them, whether that is none, one or several", players = 4) {
            val punish = Effects.Pipeline {
                val some = collectFrom(Player.Each) { storePlayer(onlyIf = Conditions.YouControl(Filter.Artifact)) }
                run(Effects.LoseLife(1, EffectTarget.PlayerRef(some.asPlayers)))
                run(Effects.DrawCards(1, EffectTarget.PlayerRef(some.asPlayers)))
            }
            fun hit(): List<Pair<Int, Int>> {
                val before = seats.map { it.life to it.hand.size }
                you.does(punish)
                return seats.zip(before) { seat, (life, hand) -> seat.life - life to seat.hand.size - hand }
            }
            hit() shouldBe List(4) { 0 to 0 }
            seats[1].controls(artifact())
            hit() shouldBe listOf(0 to 0, -1 to 1, 0 to 0, 0 to 0)
            seats[3].controls(artifact())
            hit() shouldBe listOf(0 to 0, -1 to 1, 0 to 0, -1 to 1)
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

    section("Targeted by a linked ability") {
        val thatPlayer = EffectTarget.PlayerRef(Player.TargetedByLinkedAbility)

        fun TriggeredAbilityBuilder.enters(life: Int) {
            trigger = Triggers.self.enters()
            linksTargetedPlayer = true
            effect = Effects.LoseLife(life, target(Targets.Player))
        }

        /** Enters: target player loses [life] life. Leaves: that player gains it, or [leaves]. */
        fun scourge(life: Int = 3, leaves: Effect = Effects.GainLife(life, thatPlayer)) = creature(1, 1) {
            triggeredAbility { enters(life) }
            triggeredAbility { trigger = Triggers.self.leaves(); effect = leaves }
        }

        /** You cast [card] and puts its enters trigger on the stack, targeting [target]. */
        fun Game.entersTargeting(target: Seat, card: CardDefinition = scourge()): Obj {
            val creature = you.casts(card)
            resolveTop()
            chooseTargets(target)
            return creature
        }
        fun Game.lives() = seats.map { it.life }
        val blink = targeting(TargetFilter.Creature) { Effects.Move(it, Zone.EXILE) then Effects.Move(it, Zone.BATTLEFIELD) }
        val theAbility = TargetFilter.TriggeredAbilityOnStack

        rule("607.1", "whoever the first ability targeted, however the source leaves") {
            for (target in seats) for (leave in listOf<(EffectTarget) -> Effect>({ Effects.Destroy(it) }, { Effects.Exile(it) }, { Effects.ReturnToHand(it) })) {
                val creature = entersTargeting(target)
                resolve()
                target.life shouldBe 17
                you.does(creature, leave)
                resolve()
                lives() shouldBe listOf(20, 20)
            }
        }
        rule("607.1", "nobody when the first ability never targeted anyone") {
            you.does(you.controls(scourge())) { Effects.Destroy(it) }
            resolve()
            lives() shouldBe listOf(20, 20)
        }
        fact("the player who is its target while it is still on the stack") {
            val creature = entersTargeting(opponent)
            you.casts(targeting(TargetFilter.Creature) { Effects.Destroy(it) }, creature)
            resolveTop()
            resolveTop()
            lives() shouldBe listOf(20, 23)
            resolve()
            lives() shouldBe listOf(20, 20)
        }
        fact("the player it targeted, even if it was countered") {
            val creature = entersTargeting(opponent)
            you.casts(instant { target(theAbility); effect = Effects.CounterAbility() }, obj(state.stack.last()))
            resolve()
            lives() shouldBe listOf(20, 20)
            you.does(creature) { Effects.Destroy(it) }
            resolve()
            lives() shouldBe listOf(20, 23)
        }
        rule("608.2b", "the player it targeted, even if they were an illegal target by then") {
            val creature = entersTargeting(opponent)
            opponent.controls(static(GrantHexproofToController))
            resolve()
            you.does(creature) { Effects.Destroy(it) }
            resolve()
            lives() shouldBe listOf(20, 23)
        }
        rule("115.7a", "its new target when the target was changed") {
            val creature = entersTargeting(you)
            you.casts(instant {
                val ability = target(theAbility)
                effect = Effects.ChangeTarget(to = target(Targets.Player), spell = ability)
            }, obj(state.stack.last()), opponent)
            resolveTop()
            if (decision != null) chooseTargets(opponent)
            resolve()
            lives() shouldBe listOf(20, 17)
            you.does(creature) { Effects.Destroy(it) }
            resolve()
            lives() shouldBe listOf(20, 20)
        }
        rule("400.7", "the target from that stay on the battlefield, not from another") {
            val creature = entersTargeting(opponent)
            resolve()
            you.casts(blink, creature)
            resolveTop()
            chooseTargets(you)
            resolve()
            lives() shouldBe listOf(17, 20)
            you.casts(blink, creature)
            resolveTop()
            chooseTargets(opponent)
            resolve()
            lives() shouldBe listOf(20, 17)
        }
        rule("607.3", "each player targeted, once, when the ability was copied", players = 3) {
            val creature = entersTargeting(opponent)
            for (target in listOf(thirdPlayer, opponent)) {
                you.casts(instant { effect = Effects.CopyTargetTriggeredAbility(target(theAbility)) }, obj(state.stack.last()))
                resolveTop()
                chooseTargets(target)
            }
            resolve()
            lives() shouldBe listOf(20, 14, 17)
            you.does(creature) { Effects.Destroy(it) }
            resolve()
            lives() shouldBe listOf(20, 17, 20)
        }
        rule("707.2", "for a copy of the card too") {
            val original = you.controls(scourge())
            val copy = you.casts(creature(0, 0) { replacementEffect(EntersAsCopy()) })
            resolveTop()
            choose(original)
            chooseTargets(opponent)
            resolve()
            you.does(copy) { Effects.Destroy(it) }
            resolve()
            lives() shouldBe listOf(20, 20)
        }
        rule("607.1", "not the target of another card's ability it had before becoming a copy") {
            val other = opponent.controls(scourge(life = 5))
            val creature = entersTargeting(opponent)
            resolve()
            you.does(creature, other) { it, model -> Effects.EachPermanentBecomesCopyOfTarget(model, affected = it) }
            you.does(creature) { Effects.Destroy(it) }
            resolve()
            lives() shouldBe listOf(20, 17)
        }
        rule("607.5", "of a pair granted together") {
            you.controls(enchantment {
                staticAbility { ability = GrantTriggeredAbility(grantedTriggeredAbility { enters(3) }, Group(Filter.Creature)) }
                // A capped grant is an ability of its own per granter, still from the same card.
                staticAbility {
                    ability = GrantTriggeredAbility(grantedTriggeredAbility {
                        trigger = Triggers.self.leaves()
                        oncePerTurn = true
                        effect = Effects.GainLife(3, thatPlayer)
                    }, Group(Filter.Creature))
                }
            })
            val bear = entersTargeting(opponent, creature(1, 1))
            resolve()
            lives() shouldBe listOf(20, 17)
            you.does(bear) { Effects.Destroy(it) }
            resolve()
            lives() shouldBe listOf(20, 20)
        }
        rule("800.4a", "nobody once they have left the game", players = 3) {
            val creature = entersTargeting(thirdPlayer)
            resolve()
            thirdPlayer.does(Effects.LoseGame(EffectTarget.Controller))
            val life = thirdPlayer.life
            you.does(creature) { Effects.Destroy(it) }
            resolve()
            (you.life to opponent.life) shouldBe (20 to 20)
            thirdPlayer.life shouldBe life
        }
        fact("in a loop, a count, a gather and a filter") {
            fun leaving(effect: Effect) {
                val creature = entersTargeting(opponent, scourge(leaves = effect))
                resolve()
                you.does(creature) { Effects.Destroy(it) }
                resolve()
            }
            leaving(gain(Player.TargetedByLinkedAbility))
            lives() shouldBe listOf(20, 18)

            val (theirs, _) = List(2) { opponent.controls(creature(1, 1)) }
            val yours = you.controls(creature(1, 1))
            leaving(Effects.GainLife(DynamicAmounts.battlefield(Player.TargetedByLinkedAbility, Filter.Creature).count()))
            you.life shouldBe 22
            leaving(Effects.DestroyAll(Filter.Creature.copy(controllerPredicate = ControllerPredicate.ControlledByReferencedPlayer(thatPlayer))))
            theirs.onBattlefield to yours.onBattlefield shouldBe (false to true)

            val (mine, held) = you.holds(creature(1, 1)) to opponent.holds(creature(1, 1))
            leaving(Effects.Pipeline { exile(gather(CardSource.FromZone(Zone.HAND, Player.TargetedByLinkedAbility))) })
            mine.zone to held.zone shouldBe (Zone.HAND to Zone.EXILE)
        }
    }
})
