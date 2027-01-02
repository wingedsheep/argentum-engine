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
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import com.wingedsheep.sdk.scripting.GameObjectFilter as Filter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter as Group
import com.wingedsheep.sdk.scripting.values.DynamicAmount as Amount

/** Effects that ask a player, or several, or a coin. */
class ChoiceEffectsTest : RulesTest({

    section("Each player reveals") {
        rule("701.20a", "count the revealed cards before each player draws", players = 3) {
            val revealed = listOf(
                you.hasOnTopOfLibrary(artifact()),
                opponent.hasOnTopOfLibrary(land()),
                thirdPlayer.hasOnTopOfLibrary(creature(1, 1))
            )
            you.does(Effects.Pipeline {
                val top = collectFrom(Player.Each) { gather(CardSource.TopOfLibrary(1), revealed = true) }
                run(Effects.GainLife(filter(top, Filter.Nonland).count))
                run(Effects.DrawCards(1, EffectTarget.PlayerRef(Player.Each)))
            })
            you.life shouldBe 22
            seats.zip(revealed).forEach { (player, card) -> player.hand shouldContain card }
        }
    }

    section("Coins") {
        rule("705.2", "a batch of called flips triggers once per win and stores the total") {
            you.controls(static(WinCoinFlips()))
            you.controls(creature(1, 1) {
                triggeredAbility {
                    trigger = Triggers.you.flipsCoin(won = true)
                    effect = Effects.GainLife(1)
                }
            })
            you.resolves(instant {
                effect = Effects.FlipCoins(DynamicAmounts.fixed(3), "wins", hasWinner = true) then
                    Effects.GainLife(DynamicAmounts.storedNumber("wins"))
            })
            resolve()
            you.life shouldBe 26
        }
        rule("705.2", "flipping several, counting the wins") {
            you.controls(static(WinCoinFlips()))
            you.does(Effects.FlipCoins(3, storeHeadsAs = "heads") then Effects.GainLife(DynamicAmounts.storedNumber("heads")))
            you.life shouldBe 23
        }
        rule("705.2", "flipping until you lose or stop") {
            you.controls(static(WinCoinFlips()))
            you.does(Effects.FlipCoinsUntilLoss(storeWinsAs = "wins") then Effects.GainLife(DynamicAmounts.storedNumber("wins")))
            yes()
            no()
            you.life shouldBe 22
        }
        fact("a number chosen before the flips bounds the run and remains available to the payoff") {
            you.controls(static(WinCoinFlips()))
            val limit = DynamicAmounts.xValue()
            val wins = DynamicAmounts.storedNumber("wins")
            you.does(Effects.ChooseNumberThen(
                then = Effects.FlipCoinsUntilLoss(mayStop = false, maxFlips = limit) then
                    Effects.If(Conditions.CompareAmounts(wins, ComparisonOperator.EQ, limit), Effects.GainLife(wins * 2))
            ))
            chooseNumber(3)
            driver.events.filterIsInstance<CoinFlipEvent>().size shouldBe 3
            you.life shouldBe 26
            decision shouldBe null
        }
        fact("a bounded run of forced wins may exceed the open-ended backstop") {
            you.controls(static(WinCoinFlips()))
            val count = GameLimits.MAX_COIN_FLIPS_PER_EFFECT + 1
            you.does(Effects.FlipCoinsUntilLoss(mayStop = false, maxFlips = Amount.Fixed(count)) then
                Effects.GainLife(DynamicAmounts.storedNumber("wins")))
            you.life shouldBe 20 + count
        }
        fact("zero flips publish zero wins without a flip or a choice") {
            you.does(Effects.FlipCoinsUntilLoss(maxFlips = Amount.Fixed(0)) then
                Effects.GainLife(DynamicAmounts.storedNumber("wins")))
            driver.events.filterIsInstance<CoinFlipEvent>().size shouldBe 0
            decision shouldBe null
            you.life shouldBe 20
        }
        fact("an optional run remembers its limit after continuing") {
            you.controls(static(WinCoinFlips()))
            you.does(Effects.FlipCoinsUntilLoss(maxFlips = Amount.Fixed(2)) then
                Effects.GainLife(DynamicAmounts.storedNumber("wins")))
            yes()
            decision shouldBe null
            you.life shouldBe 22
        }
        rule("705.2", "flipping two at once") {
            you.controls(static(WinCoinFlips()))
            val heads = DynamicAmounts.storedNumber("heads")
            you.does(Effects.Composite(listOf(
                Effects.FlipCoins(2),
                Effects.If(Conditions.CompareAmounts(heads, ComparisonOperator.EQ, 2), then = gainLife(1)),
                Effects.If(Conditions.CompareAmounts(heads, ComparisonOperator.EQ, 0), then = gainLife(5)),
            )))
            you.life shouldBe 21
        }
        rule("705.2", "heads counters the target spell, tails copies it") {
            val odds = targeting(TargetFilter.InstantOrSorcerySpellOnStack) {
                Effects.FlipCoinHeadsOrTails(headsEffect = Effects.CounterSpell(), tailsEffect = Effects.CopyTargetSpell(it))
            }
            val seen = mutableSetOf<Boolean>()
            while (seen.size < 2) {
                for (seat in seats) seat.life = 20
                you.resolves(odds, opponent.casts(damageSpell(1), you))
                val heads = driver.events.filterIsInstance<CoinFlipEvent>().last().heads
                if (!heads) chooseTargets(opponent)
                resolve()
                (you.life to opponent.life) shouldBe if (heads) (20 to 20) else (19 to 19)
                seen += heads
            }
        }
        fact("until you lose, like it or not") {
            you.does(Effects.FlipCoinsUntilLoss(storeWinsAs = "wins", mayStop = false) then Effects.GainLife(DynamicAmounts.storedNumber("wins")))
            decision shouldBe null
        }
    }

    section("Votes, contests and secrets") {
        fact("the owner of a returned permanent chooses their own discard") {
            you.controls(enchantment {
                triggeredAbility {
                    trigger = Triggers.a(Filter.Permanent).leaves(to = Zone.HAND)
                    val owner = Player.OwnerOf("that permanent", EffectTarget.TriggeringEntity)
                    effect = Effects.Discard(1, EffectTarget.PlayerRef(owner))
                }
            })
            val returned = opponent.controls(creature(2, 2))
            val other = opponent.holds(land())
            you.does(returned) { Effects.ReturnToHand(it) }
            resolve()
            decision!!.playerId shouldBe opponent.id
            choose(other)
            other.inGraveyard shouldBe true
            returned.zone shouldBe Zone.HAND
        }
        rule("701.38a", "each player votes in turn order, starting with you", players = 3) {
            val held = you.hand.size
            you.does(Effects.Pipeline {
                val (life, cards) = vote("life", "cards")
                run(Effects.GainLife(life.amount))
                run(Effects.DrawCards(cards.amount))
            })
            for (voter in listOf(you to "life", opponent to "cards", thirdPlayer to "life")) {
                decision!!.playerId shouldBe voter.first.id
                chooseOption(voter.second)
            }
            (you.life to you.hand.size) shouldBe (22 to held + 1)
        }
        fact("each player exiles their top card, and the greatest mana value wins") {
            you.hasOnTopOfLibrary(artifact("{3}"))
            opponent.hasOnTopOfLibrary(artifact("{1}"))
            you.does(Effects.ExileTopCardContest("winner") then Effects.DrawCards(1, EffectTarget.PipelineTarget("winner")))
            listOf(you.hand.size, opponent.hand.size) shouldBe listOf(1, 0)
        }
        fact("numbers chosen secretly and revealed together") {
            you.does(Effects.SecretNumbers(highestEffect = Effects.LoseLife(Amount.XValue, EffectTarget.Controller)))
            chooseNumber(3)
            driver.events.filterIsInstance<SecretChoicesRevealedEvent>() shouldBe emptyList()
            chooseNumber(5)
            listOf(you.life, opponent.life) shouldBe listOf(20, 15)
            driver.events.filterIsInstance<SecretChoicesRevealedEvent>().single().choices.map { it.playerId to it.answer } shouldBe
                listOf(you.id to "3", opponent.id to "5")
        }
        for (other in listOf(3, 5)) fact("each number applies before halving all tied minima, bids 3 and $other") {
            you.does(Effects.SecretNumbers(
                minValue = 1,
                eachEffect = Effects.LoseLife(Amount.XValue, EffectTarget.Controller),
                lowestEffect = Effects.LoseHalfLife()
            ))
            chooseNumber(3)
            you.life shouldBe 20
            chooseNumber(other)
            you.life shouldBe 8
            opponent.life shouldBe if (other == 3) 8 else 15
        }
        fact("objects chosen secretly, and the most chosen one suffers") {
            val (bear, other) = List(2) { opponent.controls(creature(1, 1)) }
            you.does(Effects.Pipeline {
                val creatures = gather(Filter.Creature)
                destroy(runStoringCollection { Effects.SecretEntities(from = creatures, storeChosen = it) })
            })
            choose(bear)
            choose(bear)
            (bear.onBattlefield to other.onBattlefield) shouldBe (false to true)
        }
        fact("an opponent guesses whether something is true") {
            you.holds(land())
            you.does(
                Effects.PlayerGuessesCondition(Conditions.CardsInHandAtLeast(1), "Holding a card?", storeGuessedRightAs = "right") then
                    Effects.GainLife(DynamicAmounts.storedNumber("right"))
            )
            decision!!.playerId shouldBe opponent.id
            yes()
            you.life shouldBe 21
        }
        fact("an opponent guesses what your top card is") {
            you.hasOnTopOfLibrary(land())
            you.does(Effects.OpponentGuessesTopCardKind(onGuessedRight = gainLife(5), onGuessedWrong = gainLife(1)))
            chooseOption("Nonland")
            decision!!.playerId shouldBe opponent.id
            chooseOption("Nonland")
            you.life shouldBe 21
            you.does(Effects.GainLife(DynamicAmounts.guessesOrPilesThisTurn()))
            you.life shouldBe 22
        }
        for (bid in listOf(0, 4)) fact("the opening bidder chooses $bid and wins when nobody raises") {
            you.does(Effects.OpenLifeBid(
                onWin = Effects.GainLife(1), participant = Player.Each, openingBid = null, anyWinner = true
            ))
            decision!!.playerId shouldBe you.id
            chooseNumber(bid)
            decision!!.playerId shouldBe opponent.id
            no()
            resolve()
            you.life shouldBe 21 - bid
        }
        fact("life bid for something, by everyone, whoever wins") {
            val creature = you.controls(creature(2, 2))
            you.does(creature) { Effects.OpenLifeBid(onWin = Effects.GainControl(it), participant = Player.Each, openingBid = 0, anyWinner = true) }
            yes()
            chooseNumber(2)
            no()
            resolve()
            (creature.controller to opponent.life) shouldBe (opponent to 18)
        }
        fact("secret votes are revealed only once everyone has voted, and every one of them counts") {
            val (bear, other) = List(2) { opponent.controls(creature(1, 1)) }
            you.does(Effects.Pipeline {
                val ballots = secretVote(gather(Filter.Creature))
                run(Effects.AddCountersToCollection(ballots, CounterType.CHARGE))
            })
            choose(bear)
            driver.events.filterIsInstance<VoteCastEvent>() shouldBe emptyList()
            choose(bear)
            driver.events.filterIsInstance<VoteCastEvent>().size shouldBe 2
            listOf(bear, other).map { it.counters(CounterType.CHARGE) } shouldBe listOf(2, 0)
        }
        fact("a secret vote for a player, but not for yourself", players = 3) {
            you.does(Effects.Pipeline {
                val ballots = secretVote(collectFrom(Player.Each) { storePlayer() }, excludeVoter = true)
                forEachPlayer(Player.Each) { run(Effects.LoseLife(DynamicAmounts.tallyIn(ballots), EffectTarget.Controller)) }
            })
            repeat(3) {
                pending<ChooseOptionDecision>().options.size shouldBe 2
                chooseOption(0)
            }
            seats.map { it.life } shouldBe listOf(18, 19, 20)
        }
        fact("a secret vote between two words") {
            you.does(Effects.Pipeline {
                val (life, pain) = secretVote("life", "pain")
                run(Effects.GainLife(life.count))
                run(Effects.LoseLife(pain.count * 5, EffectTarget.Controller))
            })
            chooseOption("life")
            chooseOption("pain")
            you.life shouldBe 16
        }
        rule("701.38b", "a public ballot can identify the owner of a permanent to choose") {
            val first = opponent.controls(artifact())
            val second = opponent.controls(artifact())
            val yours = you.controls(artifact())
            you.does(Effects.Pipeline {
                val (life, control) = recordVotes("life", "control")
                run(Effects.GainLife(life.count))
                run(Effects.ForEachInCollection(control, Effects.Pipeline {
                    val owned = gather(Filter.Permanent.ownedBy(EffectTarget.IterationEntity))
                    val pick = chooseExactly(1, owned)
                    run(Effects.GainControl(pick.asTarget(0)))
                }))
            })
            chooseOption("life")
            chooseOption("control")
            decision!!.playerId shouldBe you.id
            choose(second)
            listOf(first.controller, second.controller, yours.controller) shouldBe listOf(opponent, you, you)
            you.life shouldBe 21
        }
        rule("701.38d", "mandatory extra ballots precede any optional vote, preserving repeated voters") {
            you.controls(creature(1, 1) { flags(AbilityFlag.ADDITIONAL_VOTE, AbilityFlag.MAY_VOTE_AGAIN) })
            you.does(Effects.Pipeline {
                val (life, pain) = recordVotes("life", "pain")
                run(Effects.GainLife(life.count))
                run(Effects.LoseLife(pain.count, EffectTarget.Controller))
            })
            repeat(2) {
                decision!!.playerId shouldBe you.id
                pending<ChooseOptionDecision>().options.size shouldBe 2
                chooseOption("life")
            }
            chooseOption(2)
            decision!!.playerId shouldBe opponent.id
            chooseOption("pain")
            (decision to you.life) shouldBe (null to 21)
        }
        rule("701.38a", "choosing how another player votes leaves them as the voter") {
            you.does(Effects.GrantStaticAbility(
                com.wingedsheep.sdk.scripting.GrantKeyword(AbilityFlag.CONTROL_VOTES.name, Group.source()),
                EffectTarget.Controller
            ))
            opponent.does(Effects.Pipeline {
                val (life, pain) = recordVotes("life", "pain")
                run(Effects.LoseLife(1, EffectTarget.PlayerRef(life.asPlayers)))
                run(Effects.LoseLife(3, EffectTarget.PlayerRef(pain.asPlayers)))
            })
            decision!!.playerId shouldBe you.id
            chooseOption("life")
            decision!!.playerId shouldBe you.id
            chooseOption("pain")
            (you.life to opponent.life) shouldBe (17 to 19)
        }
        rule("701.38d", "the voter still decides whether to vote again when another player chooses the result") {
            opponent.controls(creature(1, 1) { flags(AbilityFlag.MAY_VOTE_AGAIN) })
            you.does(Effects.GrantStaticAbility(
                com.wingedsheep.sdk.scripting.GrantKeyword(AbilityFlag.CONTROL_VOTES.name, Group.source()),
                EffectTarget.Controller
            ))
            for (accept in listOf(true, false)) {
                val before = you.life
                opponent.does(Effects.Pipeline {
                    val (life, pain) = vote("life", "pain")
                    run(Effects.GainLife(life.amount))
                    run(Effects.LoseLife(pain.amount, EffectTarget.PlayerRef(Player.EachOpponent)))
                })
                chooseOption("pain")
                pending<YesNoDecision>().playerId shouldBe opponent.id
                if (accept) {
                    yes()
                    pending<ChooseOptionDecision>().options.size shouldBe 2
                    decision!!.playerId shouldBe you.id
                    chooseOption("pain")
                } else no()
                decision!!.playerId shouldBe you.id
                chooseOption("life")
                decision shouldBe null
                you.life shouldBe before - (if (accept) 2 else 1)
            }
        }
        rule("701.38d", "voting both with and against another player counts that opponent once per group") {
            you.controls(enchantment {
                triggeredAbility {
                    trigger = Triggers.votingFinished()
                    val same = CollectionSlot(IterationSpace.VOTED_TOGETHER)
                    val different = CollectionSlot(IterationSpace.VOTED_DIFFERENTLY)
                    effect = Effects.GainLife(same.count) then Effects.LoseLife(2, EffectTarget.PlayerRef(different.asPlayers))
                }
            })
            repeat(2) { opponent.controls(creature(1, 1) { flags(AbilityFlag.ADDITIONAL_VOTE) }) }
            you.does(Effects.Pipeline { vote("first", "second") })
            chooseOption("first")
            chooseOption("first")
            repeat(2) { chooseOption("second") }
            resolve()
            (you.life to opponent.life) shouldBe (21 to 18)
        }
        rule("603.10", "a permanent removed by the vote still saw the players finish voting") {
            val keeper = opponent.controls(creature(2, 1) {
                triggeredAbility {
                    trigger = Triggers.votingFinished()
                    effect = Effects.GainLife(3)
                }
            })
            you.does(Effects.Pipeline { exile(vote(gather(Filter.Creature))) })
            repeat(2) { choose(keeper) }
            resolve()
            keeper.zone shouldBe Zone.EXILE
            (you.life to opponent.life) shouldBe (20 to 23)
        }
        rule("701.38d", "a player who may vote an additional time does so right after their first vote, or passes") {
            you.controls(creature(1, 1) { flags(AbilityFlag.MAY_VOTE_AGAIN) })
            fun vote() = you.does(Effects.Pipeline {
                val (life, pain) = vote("life", "pain")
                run(Effects.GainLife(life.amount))
                run(Effects.LoseLife(pain.amount, EffectTarget.Controller))
            })
            vote()
            chooseOption("life")
            decision!!.playerId shouldBe you.id
            chooseOption("life")
            decision!!.playerId shouldBe opponent.id
            chooseOption("pain")
            (decision to you.life) shouldBe (null to 21)
            vote()
            chooseOption("life")
            chooseOption(2)
            chooseOption("pain")
            (decision to you.life) shouldBe (null to 21)
        }
        rule("708.5", "a vote among permanents doesn't tell anyone what a face-down one is") {
            val spy = opponent.controls(creature(5, 5, name = "Hidden Dragon"))
            opponent.controls(creature(1, 1, name = "Open Bear"))
            you.does(spy) { Effects.TurnFaceDown(it) }
            you.sees(spy) shouldBe false
            you.does(Effects.Pipeline { destroy(vote(gather(Filter.Creature))) })
            repeat(2) {
                val ballot = pending<SelectCardsDecision>()
                (ballot.cardInfo to ballot.prompt.contains("Hidden Dragon")) shouldBe (null to false)
                choose(spy)
            }
            driver.events.filterIsInstance<VoteCastEvent>().count { "Hidden Dragon" in it.choice } shouldBe 0
            spy.inGraveyard shouldBe true
        }
        fact("a word chosen secretly by each opponent", players = 3) {
            you.does(Effects.Pipeline {
                val (silent, snitches) = opponentsSecretlyChoose("Silence", "Snitch")
                run(Effects.LoseLife(1, EffectTarget.PlayerRef(silent.asPlayers)))
                run(Effects.LoseLife(5, EffectTarget.PlayerRef(snitches.asPlayers)))
            })
            for ((player, word) in listOf(opponent to "Silence", thirdPlayer to "Snitch")) {
                decision!!.playerId shouldBe player.id
                chooseOption(word)
            }
            seats.map { it.life } shouldBe listOf(20, 19, 15)
        }
        fact("a creature of your own and another one, each chosen secretly") {
            val yours = List(2) { you.controls(creature(1, 1)) }
            val theirs = List(2) { opponent.controls(creature(1, 1)) }
            you.does(Effects.Pipeline { destroy(secretlyChooseControlledAndOther(gather(Filter.Creature))) })
            for ((own, other) in listOf(yours to theirs, theirs to yours)) {
                illegal { choose() }
                illegal { choose(other[0]) }
                choose(own[0])
                choose(other[0])
            }
            (yours + theirs).map { it.onBattlefield } shouldBe listOf(false, true, false, true)
        }
        fact("only another one, from a player without any") {
            val theirs = List(2) { opponent.controls(creature(1, 1)) }
            you.does(Effects.Pipeline { destroy(secretlyChooseControlledAndOther(gather(Filter.Creature))) })
            choose(theirs[0]) // you have none of your own
            choose(theirs[1]) // they choose their own, and there is no other
            decision shouldBe null
            theirs.map { it.onBattlefield } shouldBe listOf(false, false)
        }
        fact("an opponent guesses a number you chose, and you can't choose that one again") {
            val trap = you.controls(enchantment {
                activatedAbility {
                    cost = Costs.Free
                    effect = Effects.ChooseOpponent() then Effects.SecretNumbers(
                        minValue = 1, maxValue = Amount.Fixed(3),
                        participants = listOf(Player.You, Player.ChosenOpponent),
                        guessUnusedNumber = true,
                        matchedEffect = Effects.SacrificeTarget(EffectTarget.Self),
                        unmatchedEffect = Effects.LoseLife(DynamicAmounts.xValue(), EffectTarget.PlayerRef(Player.ChosenOpponent)),
                    )
                }
            })
            fun play(mine: String, guess: Int) {
                you.activates(trap)
                resolve()
                chooseOption(mine)
                decision!!.playerId shouldBe opponent.id
                chooseNumber(guess)
            }
            play("2", guess = 3)
            (trap.onBattlefield to opponent.life) shouldBe (true to 17)
            you.activates(trap)
            resolve()
            pending<ChooseOptionDecision>().options shouldBe listOf("1", "3")
            chooseOption("1")
            chooseNumber(1)
            (trap.onBattlefield to opponent.life) shouldBe (false to 17)
            you.does(Effects.GainLife(DynamicAmounts.guessesOrPilesThisTurn()))
            you.life shouldBe 22 // each activation caused a guess
        }
        fact("nothing once every number was used") {
            val trap = you.controls(enchantment {
                activatedAbility {
                    cost = Costs.Free
                    effect = Effects.ChooseOpponent() then Effects.SecretNumbers(
                        minValue = 1, maxValue = Amount.Fixed(1), participants = listOf(Player.You, Player.ChosenOpponent),
                        guessUnusedNumber = true, matchedEffect = gainLife(),
                    )
                }
            })
            you.activates(trap)
            resolve()
            chooseOption("1")
            chooseNumber(1)
            you.life shouldBe 21
            you.activates(trap)
            resolve()
            (decision to you.life) shouldBe (null to 21)
        }
        val villainy = Effects.VillainousChoice(
            listOf(EffectChoice("Lose 1 life", Effects.LoseLife(1, EffectTarget.PlayerRef(Player.EachOpponent))),
                EffectChoice("Lose 5 life", Effects.LoseLife(5, EffectTarget.PlayerRef(Player.EachOpponent)))),
            player = EffectTarget.PlayerRef(Player.AnOpponent),
        )
        rule("701.55a", "each opponent completes their villainous choice, even when the controller makes a nested selection", players = 3) {
            val card = you.holds(creature(1, 1))
            val theirs = opponent.holds(creature(1, 1))
            you.does(Effects.ForEachPlayer(Player.EachOpponent, Effects.VillainousChoice(listOf(
                EffectChoice("Discard", Effects.Discard()),
                EffectChoice("Let the caster deploy", Effects.ForEachPlayer(
                    Player.ControllerOfSource, Patterns.Hand.putFromHand(Filter.Creature)
                )),
            ))))
            decision!!.playerId shouldBe opponent.id
            chooseOption("deploy")
            decision!!.playerId shouldBe you.id
            choose(card)
            card.controller shouldBe you
            theirs.zone shouldBe Zone.HAND
            decision!!.playerId shouldBe thirdPlayer.id
            chooseOption("Discard")
            decision shouldBe null
        }
        rule("701.55a", "the player facing a villainous choice makes it") {
            you.does(villainy)
            decision!!.playerId shouldBe opponent.id
            chooseOption("Lose 1 life")
            (decision to opponent.life) shouldBe (null to 19)
        }
        rule("701.55a", "and faces it an additional time if a card says so, but not for an ordinary choice") {
            you.controls(creature(1, 1) { flags(AbilityFlag.ADDITIONAL_VILLAINOUS_CHOICE) })
            you.does(villainy)
            chooseOption("Lose 1 life")
            decision!!.playerId shouldBe opponent.id
            chooseOption("Lose 5 life")
            (decision to opponent.life) shouldBe (null to 14)
            you.does(Effects.ChooseAction(villainy.let { (it as ChooseActionEffect).choices }, EffectTarget.PlayerRef(Player.AnOpponent)))
            chooseOption("Lose 1 life")
            (decision to opponent.life) shouldBe (null to 13)
        }
    }

    section("Choosing something") {
        fact("the caster labels everyone before friends and foes act, regardless of team") {
            you.resolves(instant {
                effect = Effects.Pipeline {
                    val (friends, foes) = chooseFriendsAndFoes()
                    forEachPlayer(friends) { run(Effects.GainLife(2)) }
                    forEachPlayer(foes) { run(Effects.LoseLife(1, EffectTarget.Controller)) }
                }
            })
            chooseOption(1)
            listOf(you.life, opponent.life) shouldBe listOf(20, 20)
            chooseOption(0)
            listOf(you.life, opponent.life) shouldBe listOf(19, 22)
        }
        fact("a creature type") {
            val (elf, orc) = listOf("Elf", "Orc").map { opponent.controls(creature(1, 1, type = "Creature — $it")) }
            you.does(Effects.Pipeline {
                val type = chooseOption(OptionType.CREATURE_TYPE)
                run(Effects.DestroyAll(Filter.Creature.withoutSubtypeFromVariable(type)))
            })
            chooseOption("Elf")
            (elf.onBattlefield to orc.onBattlefield) shouldBe (true to false)
        }
        fact("a creature type each") {
            val tribes = listOf("Elf", "Orc", "Bear").map { opponent.controls(creature(1, 1, type = "Creature — $it")) }
            you.does(Effects.Pipeline {
                val types = eachPlayerChoosesCreatureType()
                destroy(filter(gather(Filter.Creature), Filter.Any.withoutSubtypeInStoredList(types)))
            })
            chooseOption("Elf")
            chooseOption("Orc")
            tribes.map { it.onBattlefield } shouldBe listOf(true, true, false)
        }
        fact("a creature type, and the top card goes to hand if it is one") {
            val elf = you.hasOnTopOfLibrary(creature(1, 1, type = "Creature — Elf"))
            you.does(Patterns.CreatureType.chooseCreatureTypeRevealTop())
            chooseOption("Elf")
            elf.zone shouldBe Zone.HAND
        }
        fact("a number, used right away") {
            val creatures = List(3) { opponent.controls(creature(it + 1, 1)) }
            you.does(Effects.ChooseNumberThen(Effects.DestroyAll(Filter.Creature.powerAtLeastX())))
            chooseNumber(2)
            creatures.map { it.onBattlefield } shouldBe listOf(true, false, false)
        }
        fact("a number the permanent remembers, or one noted for it") {
            fun remembering(note: Effect, slot: ChoiceSlot) = artifact {
                activatedAbility { cost = Costs.Free; effect = note }
                activatedAbility { cost = Costs.Free; effect = Effects.GainLife(Amount.CastChoice(slot)) }
            }
            val shifter = you.controls(remembering(Effects.ChooseNumberForSource(), ChoiceSlot.CHOSEN_NUMBER))
            you.activates(shifter)
            resolve()
            chooseNumber(4)
            you.activates(shifter, index = 1)
            resolve()
            you.life shouldBe 24
            val ledger = you.controls(remembering(Effects.NoteNumberForSource(DynamicAmounts.lifeTotal(Player.You)), ChoiceSlot.NOTED_NUMBER))
            you.activates(ledger)
            resolve()
            you.activates(ledger, index = 1)
            resolve()
            you.life shouldBe 48
        }
        fact("a permanent leaving the battlefield remembers how much life its controller lost on entry") {
            val noted = DynamicAmounts.castChoice(ChoiceSlot.NOTED_NUMBER)
            val source = you.resolves(creature(1, 1) {
                triggeredAbility {
                    trigger = Triggers.self.enters()
                    val amount = DynamicAmounts.lifeTotal(Player.You) - 1
                    effect = Effects.LoseLife(amount, EffectTarget.Controller, storeLostAs = "lost") then
                        Effects.NoteNumberForSource(noted + DynamicAmounts.storedNumber("lost"))
                }
                triggeredAbility {
                    trigger = Triggers.self.leaves()
                    effect = Effects.GainLife(noted)
                }
            })
            you.life shouldBe 1
            you.does(source) { Effects.Destroy(it) }
            you.life shouldBe 20
        }
        fact("the departing permanent keeps its note even when the card immediately comes back without it") {
            val ledger = you.controls(artifact {
                activatedAbility {
                    cost = Costs.Free
                    effect = Effects.NoteNumberForSource(DynamicAmounts.fixed(7))
                }
                triggeredAbility {
                    trigger = Triggers.self.leaves()
                    effect = Effects.GainLife(DynamicAmounts.castChoice(ChoiceSlot.NOTED_NUMBER))
                }
            })
            you.activates(ledger)
            resolve()
            you.does(ledger) {
                Effects.Pipeline {
                    val exiled = moveTracked(gather(CardSource.ChosenTargets), CardDestination.ToZone(Zone.EXILE))
                    move(exiled, CardDestination.ToZone(Zone.BATTLEFIELD))
                }
            }
            ledger.onBattlefield shouldBe true
            you.life shouldBe 27
            you.does(ledger) { Effects.Destroy(it) }
            you.life shouldBe 27
        }
        fact("a card type or a color the permanent remembers") {
            val badge = you.controls(artifact {
                activatedAbility { cost = Costs.Free; effect = Effects.ChooseCardTypeForSource() }
                activatedAbility { cost = Costs.Free; effect = Effects.ChooseColorForTarget(EffectTarget.Self) }
                staticAbility { ability = GrantChosenColor(Group(Filter.Creature.youControl())) }
            })
            val bear = you.controls(creature(1, 1))
            you.activates(badge, index = 1)
            resolve()
            chooseColor(Color.RED)
            bear.colors shouldBe setOf("RED")
            you.activates(badge)
            resolve()
            chooseOption("Artifact")
        }
        fact("a creature type to watch for") {
            you.does(Effects.NoteCreatureType("noted") then Effects.CreateDelayedTrigger(
                trigger = Triggers.you.casts(Filter.Creature.withSubtypeFromVariable("noted")),
                expiry = DelayedTriggerExpiry.EndOfTurn,
                effect = gainLife(),
            ))
            chooseOption("Elf")
            you.resolves(creature(1, 1, type = "Creature — Orc"))
            you.resolves(creature(1, 1, type = "Creature — Elf"))
            you.life shouldBe 21
        }
        rule("115.10a", "an object chosen as the effect resolves, not targeted") {
            val sage = opponent.controls(creature(1, 1, Keyword.HEXPROOF))
            you.does(Effects.Pipeline {
                destroy(selectTarget(TargetObject(filter = TargetFilter.Creature), nonTargeting = true))
            })
            if (decision != null) choose(sage)
            sage.inGraveyard shouldBe true
        }
        for (shield in listOf(Keyword.HEXPROOF, Keyword.SHROUD)) rule("115.10a", "a creature its own controller picks to take the damage instead, ${shield.name.lowercase()} or not") {
            val sage = opponent.controls(creature(1, 9, shield))
            you.controls(creature(1, 9))
            fun gambit() = you.casts(instant {
                val victim = target(Targets.PlayerOrPlaneswalker)
                effect = Effects.Pipeline {
                    val chosen = chooseUpTo(1, from = gather(Filter.Creature, player = Player.ControllerOf("the target", victim)),
                        chooser = Chooser.ControllerOfSelection, useTargetingUI = true)
                    ifNotEmpty(chosen) { run(Effects.DealDamage(3, chosen.asTarget)) } orElse { run(Effects.DealDamage(3, victim)) }
                }
            }, opponent)
            gambit()
            resolve()
            decision!!.playerId shouldBe opponent.id
            choose(sage)
            resolve()
            (sage.damage to opponent.life) shouldBe (3 to 20)
            gambit()
            resolve()
            choose()
            resolve()
            (sage.damage to opponent.life) shouldBe (3 to 17)
        }
        fact("a spell cast earlier in the turn, and how much damage it did") {
            opponent.life = 20
            you.resolves(sorcery { val t = target(Targets.Any); effect = Effects.DealDamage(4, t) }, opponent)
            opponent.does(you) { Effects.ChooseSpellCastThisTurn(it, Filter.Sorcery, storeDamageDealtAs = "dealt") then
                Effects.GainLife(DynamicAmounts.storedNumber("dealt")) }
            opponent.life shouldBe 20
        }
        rule("700.2", "modes bought from a budget") {
            you.does(Effects.BudgetModal(3, listOf(BudgetMode(1, gainLife(1)), BudgetMode(2, gainLife(10)))))
            val pick = pending<BudgetModalDecision>()
            illegal { answer(BudgetModalResponse(pick.id, listOf(1, 1))) }
            answer(BudgetModalResponse(pick.id, listOf(0, 1)))
            you.life shouldBe 31
        }
        rule("607.2d", "colors, and something for each") {
            you.casts(artifact {
                replacementEffect(EntersWithChoice(ChoiceType.COLOR, colorCount = 2))
                activatedAbility { cost = Costs.Free; effect = Effects.ForEachChosenColor(effect = gainLife()) }
            }).let { tablet ->
                resolveTop()
                chooseColors(Color.RED, Color.GREEN)
                you.activates(tablet)
                resolve()
            }
            you.life shouldBe 22
        }
        rule("608.2h", "a color, which an ability still knows once its source was sacrificed to pay for it") {
            val (enchanted, bear) = List(2) { you.controls(creature(2, 2)) }
            val shield = you.casts(aura {
                replacementEffect(EntersWithChoice(ChoiceType.COLOR))
                activatedAbility {
                    cost = Costs.SacrificeSelf
                    val protected = target(TargetFilter.Creature)
                    effect = Effects.ForEachChosenColor(effect = Effects.GrantProtectionFromChosenColor(protected))
                }
            }, enchanted)
            resolveTop()
            chooseColor(Color.RED)
            you.activates(shield, bear)
            shield.zone shouldBe Zone.GRAVEYARD
            resolve()
            illegal { opponent.casts(damageSpell(0, "{R}"), bear) }
            opponent.casts(damageSpell(0, "{B}"), bear)
            opponent.casts(damageSpell(0, "{R}"), enchanted)
        }
        fact("a number or an opponent at random", players = 3) {
            you.does(Effects.ChooseNumberThen(then = gainLife(), minValue = 1, maxValue = 3, random = true))
            (decision to you.life) shouldBe (null to 21)
            val ruhan = you.controls(creature(4, 4) { activatedAbility { cost = Costs.Free; effect = Effects.ChooseOpponent(random = true) then Effects.LoseLife(1, EffectTarget.PlayerRef(Player.ChosenOpponent)) } })
            you.activates(ruhan)
            resolve()
            (opponent.life + thirdPlayer.life) shouldBe 39
        }
        fact("a card type, for the cards revealed from a hand or the top of a library") {
            listOf(creature(1, 1), permanent("Artifact Creature — Golem") { power = 1; toughness = 1 }, artifact()).forEach { opponent.holds(it) }
            you.resolves(instant {
                val them = target(Targets.Opponent)
                effect = Effects.Pipeline {
                    val type = chooseOption(OptionType.CARD_TYPE)
                    val hand = gather(CardSource.FromZone(Zone.HAND, them.asPlayer), revealed = true)
                    run(Effects.GainLife(filter(hand, Filter.Any.ofChosenCardTypeFromVariable(type)).count))
                }
            }, opponent)
            chooseOption("Creature")
            resolve()
            you.life shouldBe 22
            val (below, land, relic) = listOf(artifact(), land(), artifact()).map { you.hasOnTopOfLibrary(it) }
            you.does(Effects.Pipeline {
                val type = chooseOption(OptionType.CARD_TYPE)
                run(Patterns.Library.revealTopPutAllMatchingToHand(
                    count = 2, filter = Filter.Any.ofChosenCardTypeFromVariable(type),
                    restDestination = CardDestination.ToZone(Zone.GRAVEYARD), restOrder = CardOrder.Preserve,
                ))
            })
            chooseOption("Artifact")
            resolve()
            listOf(relic, land, below).map { it.zone } shouldBe listOf(Zone.HAND, Zone.GRAVEYARD, Zone.LIBRARY)
        }
        fact("a card type, a card name, or a land type") {
            val (relic, bear) = you.controls(artifact()) to you.controls(creature(2, 2))
            you.does(Effects.Pipeline {
                val type = chooseOption(OptionType.CARD_TYPE)
                run(Effects.Sacrifice(Filter.Permanent.ofChosenCardTypeFromVariable(type), 1, EffectTarget.PlayerRef(Player.Each)))
            })
            chooseOption("Artifact")
            resolve()
            listOf(relic, bear).map { it.onBattlefield } shouldBe listOf(false, true)
            val card = you.hasOnTopOfLibrary(artifact())
            you.does(Effects.Pipeline {
                val name = chooseCardName(prompt = "Name")
                run(Patterns.Library.mill(1))
                run(Effects.If(Conditions.CollectionContainsMatch(Patterns.Library.milled, Filter.Any.namedFromVariable(name)), gainLife()))
            })
            chooseOption(card.name!!)
            you.life shouldBe 21
            val land = you.controls(land())
            you.does(land) { target ->
                Effects.Pipeline { run(Effects.SetLandType(target = target, fromChosen = chooseOption(OptionType.BASIC_LAND_TYPE), duration = Duration.EndOfTurn)) }
            }
            chooseOption("Island")
            land.subtypes shouldBe setOf("Island")
        }
        fact("up to three card names, each remembered beside the others") {
            val slots = listOf(ChoiceSlot.CARD_NAME, ChoiceSlot.SECOND_CARD_NAME, ChoiceSlot.THIRD_CARD_NAME)
            val creatures = List(4) { creature(1, 1, name = "Target $it") }
            creatures.forEach { opponent.controls(it) }
            val moon = you.controls(enchantment {
                slots.forEach { slot -> activatedAbility { cost = Costs.Free; effect = Effects.Pipeline {
                    val name = chooseCardName(pool = CardNamePool.CREATURE, sourceSlot = slot)
                    run(Effects.DestroyAll(Filter.Creature.namedFromVariable(name)))
                } } }
                activatedAbility {
                    cost = Costs.Free
                    effect = Effects.DestroyAll(slots.map { Filter.Creature.namedFromChosenComponent(it) }.reduce { all, one -> all or one })
                }
            })
            repeat(3) {
                you.activates(moon, index = it)
                resolve()
                chooseOption("Target $it")
            }
            opponent.creatures.map { it.name } shouldBe listOf("Target 3")
            val named = creatures.map { opponent.controls(it) }
            you.activates(moon, index = 3)
            resolve()
            named.map { it.onBattlefield } shouldBe listOf(false, false, false, true)
        }
        rule("702.167c", "a card type shared by the materials something was crafted from") {
            val front = artifact { craft(anything, "{6}", minCount = 2, maxCount = 2, sharedCardType = true) }
            val back = artifact("") {
                replacementEffect(OnEnterRun(Effects.ChooseCardTypeForSource(sharedByCraftMaterials = true)))
                activatedAbility { cost = Costs.Free; effect = Effects.GrantNextSpellFreeCast(Filter.Any.ofChosenCardTypeComponent()) }
            }
            val eye = you.controls(CardDefinition.doubleFacedPermanent(front, back))
            val golems = List(2) { you.hasInGraveyard(creature(1, 1, type = "Artifact Creature — Golem")) }
            val (bear, aura) = you.hasInGraveyard(creature(1, 1)) to you.hasInGraveyard(enchantment())
            illegal { you.activates(eye, paying = "{6}") { copy(costPayment = costs(exiling = listOf(bear, aura))) } }
            legal { you.activates(eye, paying = "{6}") { copy(costPayment = costs(exiling = listOf(bear, golems[0]))) } }
            illegal { you.activates(eye, paying = "{6}") { copy(costPayment = costs(exiling = golems + bear)) } }
            you.activates(eye, paying = "{6}") { copy(costPayment = costs(exiling = golems)) }
            resolve()
            pending<ChooseOptionDecision>().options.toSet() shouldBe setOf("Artifact", "Creature")
            chooseOption("Creature")
            you.activates(eye)
            resolve()
            illegal { you.casts(artifact("{3}"), paying = "") { copy(useWithoutPayingManaCost = true) } }
            you.casts(creature(1, 1, cost = "{3}"), paying = "") { copy(useWithoutPayingManaCost = true) }
        }
        rule("608.2d", "not something impossible: nothing is asked when only one is left") {
            val tithe = ChooseActionEffect(listOf(
                EffectChoice("Sacrifice two lands", Effects.SacrificeOwn(Filter.Land, 2), FeasibilityCheck.ControlsPermanentMatching(Filter.Land, 2)),
                EffectChoice("Lose 3 life", Effects.LoseLife(3, EffectTarget.Controller)),
            ))
            you.controls(land())
            you.does(tithe)
            (decision to you.life) shouldBe (null to 17)
            you.controls(land())
            you.does(tithe)
            chooseOption(0)
            resolve()
            you.battlefield shouldBe emptyList()
        }
        rule("608.2d", "and an optional choice doesn't name one either") {
            val printed = "You may sacrifice an artifact or discard a card. If you do, you gain 1 life."
            fun offer(text: String? = printed) = Effects.May(ChooseActionEffect(listOf(
                EffectChoice("Sacrifice an artifact", Effects.SacrificeOwn(Filter.Artifact) then gainLife(),
                    FeasibilityCheck.ControlsPermanentMatching(Filter.Artifact)),
                EffectChoice("Discard a card", Patterns.Hand.discardCards(1) then gainLife(), FeasibilityCheck.HasCardsInZone(Zone.HAND)),
            )), descriptionOverride = text)
            fun asked() = pending<YesNoDecision>().prompt.also { no() }
            you.holds(land())
            you.does(offer())
            asked() shouldBe "You may discard a card. If you do, you gain 1 life."
            you.does(offer(text = null))
            asked() shouldContain "Discard a card"
            you.does(offer(text = null))
            asked() shouldNotContain "Sacrifice an artifact"
            you.controls(artifact())
            you.does(offer())
            asked() shouldBe printed
        }
    }

    section("Paying as it resolves") {
        rule("702.26b", "a phased-out blocker cannot be returned to hand to pay for its trigger") {
            val attacker = you.controls(creature(2, 2))
            val blocker = opponent.controls(creature(1, 1) {
                triggeredAbility {
                    trigger = Triggers.self.blocks(Filter.Creature)
                    effect = Effects.May(
                        Effects.ReturnToHand(EffectTarget.Self) then gainLife(),
                        sourceRequiredZone = Zone.BATTLEFIELD,
                    )
                }
            })
            attack(attacker)
            block(blocker to attacker)
            stackSize shouldBe 1
            you.does(blocker) { Effects.PhaseOut(it) }
            decision shouldBe null
            stackSize shouldBe 0
            opponent.life shouldBe 20
        }
        fact("anyone may pay to stop it, in turn order") {
            val beast = you.controls(creature(5, 5) {
                activatedAbility {
                    cost = Costs.Free
                    effect = Effects.AnyPlayerMayPay(Costs.pay.PayLife(3), SacrificeSelfEffect)
                }
            })
            you.activates(beast)
            resolve()
            no()
            decision!!.playerId shouldBe opponent.id
            yes()
            opponent.life shouldBe 17
            beast.inGraveyard shouldBe true
        }
        rule("101.4", "any player may exile a card, each asked in turn order, and one who does stops its combat damage for good", players = 3) {
            val rat = opponent.controls(creature(2, 9) {
                triggeredAbility {
                    trigger = Triggers.self.blocks()
                    effect = Effects.ForEachPlayer(Player.ActivePlayerFirst, Effects.May(Effects.IfYouDo(
                        action = Effects.Pipeline { exile(chooseExactly(1, from = gather(Zone.GRAVEYARD), name = "toExile")) },
                        then = Effects.GrantKeyword(AbilityFlag.ASSIGNS_NO_COMBAT_DAMAGE, EffectTarget.Self),
                        successCriterion = SuccessCriterion.CollectionNonEmpty("toExile", min = 1),
                    )))
                }
            })
            val cards = seats.map { seat -> List(2) { seat.hasInGraveyard(land()) } }
            val attacker = you.controls(creature(1, 9))
            attack(attacker)
            block(rat to attacker)
            resolve()
            decision!!.playerId shouldBe you.id
            no()
            decision!!.playerId shouldBe opponent.id
            no()
            decision!!.playerId shouldBe thirdPlayer.id
            yes()
            choose(cards[2][0])
            resolve()
            decision shouldBe null
            seats.map { it.exile } shouldBe listOf(emptyList(), emptyList(), listOf(cards[2][0]))
            you.does(rat) { Effects.RemoveAllAbilities(it) }
            combatDamage()
            (attacker.damage to rat.damage) shouldBe (0 to 1)
        }
        fact("a mana cost as often as you like") {
            you.addMana("{R}{R}")
            you.does(Effects.PayRepeatedly("{R}") then Effects.GainLife(DynamicAmounts.timesPaid()))
            chooseNumber(2)
            (you.life to you.floatingMana) shouldBe (22 to 0)
        }
        fact("any amount of life as it enters") {
            val race = you.resolves(creature(1, 1) {
                replacementEffect(OnEnterRun(Effects.PayAnyAmountOfLifeAsEnters(Amount.Fixed(5))))
                dynamicStats(DynamicAmounts.propertyOf(EffectTarget.Self, EntityNumericProperty.ValueChosenAsEntered))
            })
            chooseNumber(4)
            you.life shouldBe 16
            race.stats shouldBe (4 to 4)
        }
        fact("a card revealed from hand as it enters, or it enters tapped") {
            val dale = land { replacementEffect(OnEnterRun(Effects.MayRevealCardFromHand(Filter.Creature, otherwise = Effects.EnterTapped()))) }
            val first = you.holds(dale)
            you.plays(first)
            first.isTapped shouldBe true
            val bear = you.holds(creature(1, 1))
            for (reveals in listOf(true, false)) {
                advanceTo(Step.PRECOMBAT_MAIN, opponent)
                advanceTo(Step.PRECOMBAT_MAIN, you)
                val next = you.holds(dale)
                you.plays(next)
                if (reveals) choose(bear) else choose()
                next.isTapped shouldBe !reveals
            }
        }
        rule("701.4a", "something beheld as it resolves") {
            val dragon = you.controls(creature(1, 1, type = "Creature — Dragon"))
            you.does(Effects.Behold(Filter.Any.withSubtype("Dragon"), ifBeheld = gainLife(), otherwise = gainLife(5)))
            if (decision is YesNoDecision) yes()
            if (decision != null) choose(dragon)
            you.life shouldBe 21
        }
        rule("701.59a", "evidence for any amount") {
            val cards = listOf(3, 4).map { you.hasInGraveyard(artifact("{$it}")) }
            you.does(Effects.CollectEvidenceChosenAmount("evidence") then Effects.GainLife(DynamicAmounts.storedNumber("evidence")))
            chooseNumber(7)
            if (decision != null) choose(*cards.toTypedArray())
            you.life shouldBe 27
            you.exile.size shouldBe 2
        }
        fact("any amount of life") {
            you.does(Effects.MayPayAnyAmountOfLife(Effects.DrawCards(DynamicAmounts.xValue())))
            if (decision is YesNoDecision) yes()
            chooseNumber(3)
            (you.life to you.hand.size) shouldBe (17 to 3)
        }
        fact("one of several prices, offering only what can be paid") {
            you.addMana("{G}")
            you.does(Effects.ChooseAction(listOf("{G}", "{W}").map {
                EffectChoice("Pay $it", Effects.PayMana(it) then gainLife(), feasibilityCheck = FeasibilityCheck.CanPayMana(ManaCost.parse(it)))
            } + EffectChoice("Don't", Effects.Nothing)))
            pending<ChooseOptionDecision>().options shouldBe listOf("Pay {G}", "Don't")
            chooseOption(0)
            resolve()
            (you.life to you.floatingMana) shouldBe (21 to 0)
        }
        rule("608.2d", "but not with what you can't do: no such card in hand, or too few in the graveyard") {
            you.holds(land())
            you.does(Effects.ReflexiveTrigger(Patterns.Hand.discardCards(1, filter = Filter.Creature), optional = true) { effect = gainLife() })
            // The question itself would tell an opponent what is in your hand, so it is still asked.
            pending<YesNoDecision>().yesAvailable shouldBe false
            no()
            resolve()
            val buried = List(3) { you.hasInGraveyard(land()) }
            fun exiling() = Effects.May(Effects.IfYouDo(
                Effects.Pipeline { exile(chooseExactly(count = 4, from = gather(Zone.GRAVEYARD, filter = Filter.Land), prompt = "Exile four", name = "four")) },
                then = gainLife(), successCriterion = SuccessCriterion.CollectionNonEmpty("four", min = 4)))
            you.does(exiling())
            (decision to buried.count { it.inGraveyard }) shouldBe (null to 3)
            you.life shouldBe 20
        }
    }
})
