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

/** Effects that ask a player, or several, or a coin. */
class ChoiceEffectsTest : RulesTest({

    section("Coins") {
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
        rule("705.2", "flipping two at once") {
            you.controls(static(WinCoinFlips()))
            you.does(Effects.FlipTwoCoins(bothHeadsEffect = gainLife(1), bothTailsEffect = gainLife(5)))
            you.life shouldBe 21
        }
        fact("until you lose, like it or not") {
            you.does(Effects.FlipCoinsUntilLoss(storeWinsAs = "wins", mayStop = false) then Effects.GainLife(DynamicAmounts.storedNumber("wins")))
            decision shouldBe null
        }
    }

    section("Votes, contests and secrets") {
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
            chooseNumber(5)
            listOf(you.life, opponent.life) shouldBe listOf(20, 15)
        }
        fact("objects chosen secretly, and the most chosen one suffers") {
            val (bear, other) = List(2) { opponent.controls(creature(1, 1)) }
            you.does(Effects.Pipeline {
                val creatures = gather(Filter.Creature)
                destroy(runStoringCollection { Effects.SecretEntities(from = creatures, storeMostChosen = it) })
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
    }

    section("Choosing something") {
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
        fact("a number or an opponent at random", players = 3) {
            you.does(Effects.ChooseNumberThen(then = gainLife(), minValue = 1, maxValue = 3, random = true))
            (decision to you.life) shouldBe (null to 21)
            val ruhan = you.controls(creature(4, 4) { activatedAbility { cost = Costs.Free; effect = Effects.ChooseOpponent(random = true) then Effects.LoseLife(1, EffectTarget.PlayerRef(Player.ChosenOpponent)) } })
            you.activates(ruhan)
            resolve()
            (opponent.life + thirdPlayer.life) shouldBe 39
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
    }

    section("Paying as it resolves") {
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
    }
})
