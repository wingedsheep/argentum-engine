package com.wingedsheep.rules.costs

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
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.values.DynamicAmount as Amount

/** "Unless you pay": each kind of cost an effect can ask for as it resolves, from its controller or from anyone. */
class UnlessPaidTest : RulesTest({

    /**
     * [cost], paid by what [pays] does after [ready] has set up what it needs. Paying it means its price is [gone];
     * declining it, or having nothing to pay it with, means losing 5 life.
     */
    class Price(val name: String, val cost: PayCost, val decline: Game.() -> Unit = { choose() }, val ready: Seat.() -> Obj, val pays: Game.(Obj) -> Unit = { choose(it) }, val gone: Game.(Obj) -> Boolean)

    section("Paying a spell's mana cost") {
        val offer = enchantment {
            triggeredAbility {
                trigger = Triggers.anyPlayer.casts()
                effect = Effects.AnyPlayerMayPayManaCostOf(
                    spell = EffectTarget.TriggeringEntity,
                    except = Player.TriggeringPlayer,
                    consequence = Effects.CounterTriggeringSpell()
                )
            }
        }
        fact("each noncaster gets an offer in turn order, including the ability controller", players = 3) {
            you.controls(offer)
            you.addMana("{2}{R}")
            opponent.addMana("{2}{R}")
            thirdPlayer.addMana("{2}{R}")
            opponent.resolves(instant("{X}{R}") { effect = Effects.GainLife(3) }, x = 2)
            pending<YesNoDecision>().playerId shouldBe you.id
            pending<YesNoDecision>().prompt.startsWith("Pay {2}{R} to counter ") shouldBe true
            no()
            pending<YesNoDecision>().playerId shouldBe thirdPlayer.id
            yes()
            resolve()
            opponent.life shouldBe 20
            opponent.floatingMana shouldBe 3
            thirdPlayer.floatingMana shouldBe 0
        }
        fact("the wrong color cannot pay even when the mana value matches") {
            you.controls(offer)
            opponent.addMana("{U}")
            you.addMana("{R}")
            you.resolves(instant("{R}") { effect = Effects.GainLife(3) })
            decision shouldBe null
            you.life shouldBe 23
        }
        fact("a printed zero can be paid and the first acceptance ends the offers", players = 3) {
            you.controls(offer)
            you.does(Effects.GainLife(3))
            pending<YesNoDecision>().playerId shouldBe opponent.id
            yes()
            decision shouldBe null
            resolve()
            you.life shouldBe 20
        }
    }

    section("Mana choices") {
        fact("unless any player pays X uses the announced amount for every payer") {
            val spell = sorcery("{X}") {
                effect = Effects.UnlessAnyPlayerPays(Costs.pay.Mana("{X}"), Effects.GainLife(3))
            }
            you.addMana("{2}")
            opponent.addMana("{1}")
            you.resolves(spell, x = 2)
            no()
            decision shouldBe null
            you.life shouldBe 23
        }

        fact("unless an opponent pays lets each of them, told what they would prevent", players = 3) {
            opponent.addMana("{1}")
            thirdPlayer.addMana("{1}")
            you.does(Effects.UnlessAnyPlayerPays(
                Costs.pay.Mana("{1}"), Effects.GainLife(3), Player.EachOpponent, consequenceDescription = "they gain 3 life"
            ))
            decision!!.playerId shouldBe opponent.id
            pending<YesNoDecision>().prompt shouldBe "Pay {1} or they gain 3 life?"
            no()
            decision!!.playerId shouldBe thirdPlayer.id
            yes()
            you.life shouldBe 20
        }

        fact("a color chosen before an opponent declines to pay survives the prompt") {
            opponent.addMana("{1}")
            you.does(Effects.ChooseColorThen(
                Effects.UnlessAnyPlayerPays(Costs.pay.Mana("{1}"), Effects.AddAnyColorMana())
            ))
            chooseColor(Color.BLUE)
            no()
            decision shouldBe null
            you.pool.blue shouldBe 1
        }

        fact("a chosen color also survives a payment that isn't mana") {
            opponent.controls(land())
            you.does(Effects.ChooseColorThen(
                Effects.PayOrSuffer(Costs.pay.Sacrifice(Filter.Land), Effects.AddAnyColorMana(), EffectTarget.PlayerRef(Player.AnOpponent))
            ))
            chooseColor(Color.BLUE)
            choose()
            you.pool.blue shouldBe 1
        }

        fact("the offer is still made once the token that made it is gone") {
            opponent.addMana("{1}")
            you.does(Effects.CreateToken(1, 1, creatureTypes = setOf("Wizard")))
            val token = you.tokens.single()
            you.resolves(aura {
                staticAbility {
                    ability = GrantActivatedAbility(ActivatedAbility(
                        cost = Costs.Free, effect = Effects.UnlessAnyPlayerPays(Costs.pay.Mana("{1}"), Effects.GainLife(3))
                    ), Group.attachedCreature())
                }
            }, token)
            you.activates(token)
            opponent.casts(damageSpell(1), token)
            resolveTop()
            you.tokens shouldBe emptyList()
            resolve()
            no()
            you.life shouldBe 23
        }
    }

    val prices = listOf(
        Price("a sacrificed land", Costs.pay.Sacrifice(Filter.Land), ready = { controls(land()) }) { it.inGraveyard },
        Price("another tapped creature", Costs.pay.TapAnother(Filter.Creature), ready = { controls(creature(1, 1)) }) { it.isTapped },
        Price("a permanent returned to hand", Costs.pay.ReturnToHand(Filter.Artifact), ready = { controls(artifact()) }) { it.zone == Zone.HAND },
        Price("a discarded card", Costs.pay.Discard(Filter.Creature), ready = { holds(creature(1, 1)) }) { it.inGraveyard },
        Price("a card discarded at random", Costs.pay.Discard(random = true), decline = { no() }, ready = { holds(land()) }, pays = { yes() }) { it.inGraveyard },
        Price("the whole hand", Costs.pay.DiscardHand, decline = { no() }, ready = { holds(land()); holds(land()) }, pays = { yes() }) { it.inGraveyard && you.hand.isEmpty() },
        Price("a card exiled from the graveyard", Costs.pay.Exile(Filter.Creature, Zone.GRAVEYARD), ready = { hasInGraveyard(creature(1, 1)) }) { it.zone == Zone.EXILE },
        Price("counters put on a creature", Costs.pay.PutCountersOnPermanent(CounterType.MINUS_ONE_MINUS_ONE, 1, Filter.Creature), ready = { controls(creature(2, 2)) }) { it.counters(CounterType.MINUS_ONE_MINUS_ONE) == 1 },
        Price("a counter removed from a permanent", Costs.pay.RemoveCounters(1, CounterType.CHARGE, Filter.Artifact), ready = { controls(artifact()).withCounters(CounterType.CHARGE, 1) }) { it.counters(CounterType.CHARGE) == 0 },
        Price("milled cards", Costs.pay.Atom(CostAtom.Mill(2)), decline = { no() }, ready = { hasOnTopOfLibrary(land()) }, pays = { yes() }) { it.inGraveyard },
        Price("mana", Costs.pay.Mana("{2}"), decline = { no() }, ready = { controls(land()).also { addMana("{2}") } }, pays = { yes() }) { you.floatingMana == 0 },
    )

    section("Unless its controller pays") {
        for (price in prices) with(price) {
            fact(name) {
                val source = you.controls(creature(3, 3) { activatedAbility { this.cost = Costs.Free; effect = Effects.PayOrSuffer(price.cost, suffer = Effects.LoseLife(5, EffectTarget.Controller)) } })
                val paid = you.ready()
                you.activates(source)
                resolve()
                decline()
                you.life shouldBe 15
                gone(paid) shouldBe false
                you.activates(source)
                resolve()
                pays(paid)
                resolve()
                (gone(paid) to you.life) shouldBe (true to 15)
            }
        }
        fact("a token's controller can still discard for its trigger after the token dies") {
            val card = you.holds(land())
            you.resolves(instant {
                val upkeep = grantedTriggeredAbility {
                    trigger = Triggers.you.beginningOf(Step.UPKEEP)
                    effect = Effects.PayOrSuffer(Costs.pay.Discard(), suffer = Effects.LoseLife(5, EffectTarget.Controller))
                }
                effect = Effects.CreateToken(1, 1, creatureTypes = setOf("Elf"), triggeredAbilities = listOf(upkeep))
            })
            val token = you.tokens.single()
            advanceTo(Step.UPKEEP, you)
            you.does(token) { Effects.Destroy(it) }
            state.getEntity(token.id) shouldBe null
            decision!!.playerId shouldBe you.id
            choose(card)
            resolve()
            card.inGraveyard shouldBe true
            you.life shouldBe 20
        }
        for (pay in listOf(true, false)) {
            fact("an opponent can ${if (pay) "pay" else "decline"} a token's exile cost after it disappears") {
                val card = opponent.hasInGraveyard(land())
                you.resolves(instant {
                    val combat = grantedTriggeredAbility {
                        trigger = Triggers.anOpponent.beginningOf(Step.BEGIN_COMBAT)
                        effect = Effects.PayOrSuffer(
                            cost = Costs.pay.Exile(zone = Zone.GRAVEYARD),
                            player = EffectTarget.PlayerRef(Player.TriggeringPlayer),
                            suffer = gainLife(2),
                        )
                    }
                    effect = Effects.CreateToken(1, 1, creatureTypes = setOf("Elf"), triggeredAbilities = listOf(combat))
                })
                val token = you.tokens.single()
                advanceTo(Step.BEGIN_COMBAT, opponent)
                you.does(token) { Effects.Destroy(it) }
                state.getEntity(token.id) shouldBe null
                decision!!.playerId shouldBe opponent.id
                if (pay) choose(card) else choose()
                resolve()
                card.zone shouldBe if (pay) Zone.EXILE else Zone.GRAVEYARD
                holds(Conditions.CardsLeftGraveyardThisTurn(1), by = opponent) shouldBe pay
                holds(Conditions.CardsPutIntoExileThisTurn()) shouldBe pay
                you.life shouldBe if (pay) 20 else 22
                opponent.life shouldBe 20
            }
        }
        rule("119.4", "life, unless there is too little to pay") {
            val source = you.controls(artifact { activatedAbility { cost = Costs.Free; effect = Effects.PayOrSuffer(Costs.pay.PayLife(12), suffer = Effects.LoseLife(5, EffectTarget.Controller)) } })
            fun again() { you.activates(source); resolve() }
            again(); no()
            you.life shouldBe 15
            again(); yes()
            you.life shouldBe 3
            you.does(gainLife(5))
            again()
            (decision to you.life) shouldBe (null to 3)
        }
        rule("118.3", "two discarded cards, not one, whether that is all there is or all that is chosen") {
            val source = you.controls(artifact { activatedAbility { cost = Costs.Free; effect = Effects.PayOrSuffer(Costs.pay.Discard(count = 2), suffer = Effects.LoseLife(5, EffectTarget.Controller)) } })
            fun again() { you.activates(source); resolve() }
            val cards = mutableListOf(you.holds(land()))
            again()
            (decision to you.life) shouldBe (null to 15)
            repeat(2) { cards += you.holds(land()) }
            again()
            choose(cards[0])
            (you.hand.size to you.life) shouldBe (3 to 10)
            again()
            choose(cards[0], cards[2])
            (you.hand to you.life) shouldBe (listOf(cards[1]) to 10)
        }
        for (price in prices.filterNot { it.name in setOf("milled cards", "mana", "the whole hand") }) fact("${price.name}, and there is none") {
            you.does(Effects.PayOrSuffer(price.cost, suffer = Effects.LoseLife(5, EffectTarget.Controller)))
            decision shouldBe null
            you.life shouldBe 15
        }
        fact("one price or another, or neither") {
            val curse = Effects.PayOrSuffer(cost = Costs.pay.Choice(listOf(Costs.pay.PayLife(1), Costs.pay.PayLife(3))), suffer = Effects.LoseLife(9, EffectTarget.Controller))
            you.does(curse)
            chooseOption(1)
            yes()
            you.life shouldBe 17
            you.does(curse)
            chooseOption(2)
            you.life shouldBe 8
        }
    }

    section("Unless the player whose upkeep it is pays") {
        for (pays in listOf(true, false)) fact(if (pays) "and they do" else "and they lose the enchanted creature") {
            val bear = opponent.controls(creature(2, 2))
            you.resolves(aura {
                triggeredAbility {
                    trigger = Triggers.attached.beginningOf(Step.UPKEEP)
                    effect = Effects.PayOrSuffer(
                        Costs.pay.PayLife(2), player = EffectTarget.PlayerRef(Player.TriggeringPlayer),
                        suffer = Effects.SacrificeTarget(EffectTarget.TriggeringEntity, sacrificedByItsController = true)
                    )
                }
            }, bear)
            advanceTo(Step.UPKEEP, whose = opponent)
            resolve()
            decision!!.playerId shouldBe opponent.id
            if (pays) yes() else no()
            resolve()
            listOf(you.life, opponent.life) shouldBe listOf(20, if (pays) 18 else 20)
            bear.inGraveyard shouldBe !pays
        }
    }

    section("Unless each controller pays") {
        rule("101.4", "for each of their creatures, choosing in turn order before anything is sacrificed") {
            val mine = List(2) { you.controls(creature(1, 1)) }
            val rock = you.controls(artifact())
            val theirs = opponent.controls(creature(1, 1))
            opponent.addMana("{1}")
            you.casts(sorcery("{0}") {
                effect = Effects.Pipeline {
                    val chosen = collectFrom(Player.ActivePlayerFirst) {
                        val unpaid = collectFrom(Group.AllCreaturesYouControl) {
                            runCollecting({ declined ->
                                Effects.MayPay(ManaCost.parse("{1}"), then = Effects.Nothing, otherwise = declined, subject = EffectTarget.IterationEntity)
                            }) { storeEntity() }
                        }
                        chooseExactly(unpaid.count, gather(CardSource.ControlledPermanents(Player.You, Filter.Permanent, forSacrifice = true)))
                    }
                    sacrifice(chosen)
                }
            })
            you.addMana("{2}")
            resolve()
            yes()
            no()
            choose(rock)
            rock.onBattlefield shouldBe true
            seat(decision!!.playerId) shouldBe opponent
            no()
            resolve()
            (mine.all { it.onBattlefield } to you.floatingMana) shouldBe (true to 1)
            (rock.inGraveyard to theirs.inGraveyard) shouldBe (true to true)
        }
    }

    // Every player sees whether a question is pending, and a card in hand might make mana (one that is exiled from
    // there for {R}). So a player who can't pay is asked as long as they hold any card, and can only refuse.
    section("With no mana to be seen, asked as long as a card in hand might make some") {
        val one = ManaCost.parse("{1}")
        /** Whether you are asked when [effect] wants mana you don't have. If so, refusing must be the only answer. */
        fun Game.asked(effect: Effect): Boolean {
            you.does(effect)
            when (val question = decision ?: return false) {
                is YesNoDecision -> { question.yesAvailable shouldBe false; illegal { yes() }; no() }
                is SelectManaSourcesDecision -> { question.payAvailable shouldBe false; illegal { pay() }; declineToPay() }
                is ChooseOptionDecision -> { question.options.size shouldBe 1; chooseOption(0) }
                is SelectCardsDecision -> { question.maxSelections shouldBe 0; choose() }
                else -> throw AssertionError("Unexpected $question")
            }
            resolve()
            decision shouldBe null
            return true
        }
        val payments = mapOf(
            "you may pay" to Effects.MayPay(one, gainLife()),
            "you may pay a computed amount" to Effects.MayPay(Effects.PayDynamicMana(Amount.Fixed(1)), gainLife()),
            "you may pay {X}{R}" to Effects.MayPayX(gainLife(), additionalManaCost = ManaCost.parse("{R}")),
            "you may pay, and when you do" to Effects.ReflexiveTrigger(Effects.PayMana("{1}"), optional = true) { effect = gainLife() },
            "unless you pay" to Effects.PayOrSuffer(Costs.pay.Mana("{1}"), Effects.LoseLife(1, EffectTarget.Controller)),
            "unless you pay one of two costs" to Effects.PayOrSuffer(
                Costs.pay.Choice(listOf(Costs.pay.Mana("{1}"), Costs.pay.Sacrifice(Filter.Artifact))), Effects.LoseLife(1, EffectTarget.Controller)
            ),
            "unless you waterbend" to Effects.UnlessYouWaterbend(1, otherwise = Effects.LoseLife(1, EffectTarget.Controller)),
            "as many as you can pay for" to Effects.Pipeline {
                chooseAnyNumber(gather(Filter.Creature), restrictions = listOf(SelectionRestriction.MaxAffordablePayment(manaPerSelected = 1)))
            },
        )
        for ((words, effect) in payments) fact(words) {
            opponent.controls(creature(1, 1))
            asked(effect) shouldBe false
            you.holds(creature(1, 1))
            asked(effect) shouldBe true
            you.life shouldBe if (words.startsWith("unless")) 18 else 20
        }
        fact("the number for {X}, which can only be 0") {
            val offer = Effects.MayPayX(Effects.GainLife(DynamicAmounts.xValue()))
            you.does(offer)
            yes()
            decision shouldBe null
            you.holds(creature(1, 1))
            you.does(offer)
            yes()
            pending<ChooseNumberDecision>().maxValue shouldBe 0
            chooseNumber(0)
            decision shouldBe null
        }
        for ((words, source) in listOf("one spell" to CounterTargetSource.Chosen, "every spell" to CounterTargetSource.EachOnStack())) {
            fact("$words countered unless its controller pays") {
                fun tax() {
                    val spell = opponent.casts(instant { effect = gainLife() })
                    if (source == CounterTargetSource.Chosen) you.casts(targeting(TargetFilter.SpellOnStack) { Effects.CounterUnlessPays("{1}") }, spell)
                    else you.casts(instant { effect = Effects.CounterUnlessPays("{1}", targetSource = source) })
                    resolveTop()
                }
                tax()
                decision shouldBe null
                opponent.holds(creature(1, 1))
                tax()
                pending<YesNoDecision>().yesAvailable shouldBe false
                no()
                stackSize shouldBe 0
                opponent.life shouldBe 20
            }
        }
        fact("ward") {
            val warded = you.controls(creature(2, 2) { keywordAbility(KeywordAbility.Ward(WardCost.Mana("{1}"))) })
            opponent.casts(damageSpell(2), warded)
            resolve()
            opponent.holds(creature(1, 1))
            opponent.casts(damageSpell(2), warded)
            resolve()
            pending<SelectManaSourcesDecision>().payAvailable shouldBe false
            declineToPay()
            resolve()
            warded.onBattlefield shouldBe true
        }
    }

    section("Unless anyone pays") {
        rule("101.4", "with nothing but their word: opponents are asked in turn order until one agrees, and all over again each time", players = 3) {
            val before = you.hand.size
            you.does(Effects.Repeat(Amount.Fixed(3), Effects.AnyPlayerMayChoose(
                prompt = "Have them draw a card?", consequence = Effects.DrawCards(1), otherwise = gainLife(), eligiblePlayers = Player.EachOpponent
            )))
            fun answers(seat: Seat, agrees: Boolean) {
                seat(decision!!.playerId) shouldBe seat
                if (agrees) yes() else no()
            }
            answers(opponent, true)
            answers(opponent, false)
            answers(thirdPlayer, true)
            answers(opponent, false)
            answers(thirdPlayer, false)
            decision shouldBe null
            (you.hand.size - before to you.life) shouldBe (2 to 21)
        }
        for (price in prices.take(2)) with(price) {
            fact("$name, asking the next player when one declines") {
                val source = you.controls(creature(3, 3) { activatedAbility { this.cost = Costs.Free; effect = Effects.AnyPlayerMayPay(price.cost, consequence = SacrificeSelfEffect, otherwise = gainLife()) } })
                val (mine, theirs) = you.ready() to opponent.ready()
                you.activates(source)
                resolve()
                if (decision != null) decline()
                if (decision != null) decline()
                resolve()
                (gone(mine) || gone(theirs)) shouldBe false
                you.life shouldBe 21
                you.activates(source)
                resolve()
                decline()
                pays(theirs)
                resolve()
                (gone(mine) to gone(theirs)) shouldBe (false to true)
                source.inGraveyard shouldBe true
            }
        }
    }
})
