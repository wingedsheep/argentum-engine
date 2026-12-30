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

/** Effects that let a player play cards from exile or a graveyard, or make spells out of cards. */
class PlayPermissionTest : RulesTest({

    section("Outside the game") {
        rule("400.11a", "command-zone activation grants only basic lands and respects the land allowance") {
            val source = you.holds(artifact {
                activatedAbility {
                    activateFromZone = Zone.COMMAND
                    cost = Costs.ExileFromHand()
                    effect = Effects.Pipeline {
                        val basics = gather(Zone.SIDEBOARD, Player.You, Filter.BasicLand)
                        run(Effects.GrantMayPlayFromExile(basics, MayPlayExpiry.EndOfTurn))
                    }
                }
            }).also { it.putInto(Zone.COMMAND) }
            val basic = you.holds(land("Basic Land — Forest")).also { it.putInto(Zone.SIDEBOARD) }
            val second = you.holds(land("Basic Land — Mountain")).also { it.putInto(Zone.SIDEBOARD) }
            val nonbasic = you.holds(land()).also { it.putInto(Zone.SIDEBOARD) }
            val payment = you.holds(artifact())
            you.holds(creature(1, 1))
            illegal { you.plays(basic) }
            you.legalActions.filterIsInstance<ActivateAbility>().any { it.sourceId == source.id } shouldBe true
            you.activates(source)
            choose(payment)
            payment.zone shouldBe Zone.EXILE
            resolve()
            illegal { you.plays(nonbasic) }
            you.legalActions.filterIsInstance<PlayLand>().map { it.cardId }.toSet() shouldBe setOf(basic.id, second.id)
            you.plays(basic)
            basic.onBattlefield shouldBe true
            illegal { you.plays(second) }
            advanceTo(Step.PRECOMBAT_MAIN, whose = opponent)
            advanceTo(Step.PRECOMBAT_MAIN, whose = you)
            illegal { you.plays(second) }
        }
    }

    /** An artifact that exiles your top card and lets you play it until [expiry]. */
    fun impulse(expiry: MayPlayExpiry) = artifact {
        activatedAbility {
            cost = Costs.Free
            effect = Effects.Pipeline { impulse(1, expiry) }
        }
    }

    /** Has you exile a free artifact from the top of your library, playable until [expiry]. */
    fun Game.exiledUntil(expiry: MayPlayExpiry): Pair<Obj, Obj> {
        val card = you.hasOnTopOfLibrary(artifact("{0}"))
        val source = you.controls(impulse(expiry))
        you.activates(source)
        resolve()
        card.zone shouldBe Zone.EXILE
        you.canCast(card) shouldBe true
        return card to source
    }

    section("For how long an exiled card may be played") {
        rule("611.2a", "until end of turn") {
            val (card) = exiledUntil(MayPlayExpiry.EndOfTurn)
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            advanceTo(Step.PRECOMBAT_MAIN, you)
            you.canCast(card) shouldBe false
        }
        rule("611.2a", "for as long as it remains exiled") {
            val (card, source) = exiledUntil(MayPlayExpiry.Permanent)
            you.does(source) { Effects.Destroy(it) }
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            advanceTo(Step.PRECOMBAT_MAIN, you)
            you.casts(card)
            resolve()
            card.onBattlefield shouldBe true
        }
        rule("611.2a", "during your next turn excludes the intervening turns") {
            val card = you.hasOnTopOfLibrary(spell(gainLife()))
            you.activates(you.controls(impulse(MayPlayExpiry.DuringYourNextTurn)))
            resolve()
            card.zone shouldBe Zone.EXILE
            you.canCast(card) shouldBe false
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            you.canCast(card) shouldBe false
            advanceTo(Step.PRECOMBAT_MAIN, you)
            you.canCast(card) shouldBe true
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            you.canCast(card) shouldBe false
        }
        rule("611.2a", "until the end of your next turn") {
            val (card) = exiledUntil(MayPlayExpiry.UntilEndOfNextTurn)
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            advanceTo(Step.PRECOMBAT_MAIN, you)
            you.canCast(card) shouldBe true
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            advanceTo(Step.PRECOMBAT_MAIN, you)
            you.canCast(card) shouldBe false
        }
        rule("611.2b", "for as long as you control the permanent that exiled it") {
            val (card, source) = exiledUntil(MayPlayExpiry.WhileYouControlSource())
            you.does(source, opponent) { it, player -> Effects.GiveControl(it, player) }
            you.canCast(card) shouldBe false
        }
        rule("611.2b", "for as long as that permanent remains on the battlefield, whoever controls it") {
            val (card, source) = exiledUntil(MayPlayExpiry.WhileSourceOnBattlefield())
            you.does(source, opponent) { it, player -> Effects.GiveControl(it, player) }
            you.canCast(card) shouldBe true
            you.does(source) { Effects.Destroy(it) }
            you.canCast(card) shouldBe false
        }
        fact("until that permanent exiles another") {
            val (card, source) = exiledUntil(MayPlayExpiry.UntilSourceExilesAnother)
            you.activates(source)
            resolve()
            you.canCast(card) shouldBe false
        }
        fact("until your next end step, even this turn's") {
            val card = you.hasInExile(instant { effect = gainLife() })
            you.does(card) { Effects.Pipeline { run(Effects.GrantMayPlayFromExile(gather(CardSource.ChosenTargets), expiry = MayPlayExpiry.UntilNextEndStep)) } }
            you.canCast(card) shouldBe true
            advanceTo(Step.UPKEEP, opponent)
            opponent.does(gainLife())
            you.canCast(card) shouldBe false
        }
    }

    section("Which exiled card may be played") {
        for (leaves in listOf(false, true)) {
            rule("607.2a", "only the one chosen among those this artifact exiled" + if (leaves) ", though it left in response" else "") {
                val vessel = you.controls(artifact {
                    activatedAbility { cost = Costs.Free; effect = Effects.Pipeline { exile(gather(Zone.HAND), linkToSource = true) } }
                    activatedAbility {
                        cost = Costs.Free
                        effect = Effects.Pipeline { run(Effects.GrantMayPlayFromExile(chooseExactly(1, gather(CardSource.FromLinkedExile())))) }
                    }
                })
                val (one, two) = List(2) { you.holds(artifact()) }
                val stray = you.hasInExile(artifact())
                you.activates(vessel)
                resolve()
                you.activates(vessel, index = 1)
                if (leaves) you.does(vessel) { Effects.Destroy(it) } else resolve()
                vessel.onBattlefield shouldBe !leaves
                pending<SelectCardsDecision>().options.toSet() shouldBe setOf(one.id, two.id)
                choose(two)
                listOf(one, two, stray).map(you::canCast) shouldBe listOf(false, true, false)
                you.resolves(two)
                two.onBattlefield shouldBe true
            }
        }
    }

    section("At what price") {
        /** Exiles [card] from your graveyard, playable this turn, then does [also] to it. */
        fun Game.exiled(card: CardDefinition, also: PipelineBuilder.(CollectionSlot) -> Unit): Obj {
            val held = you.hasInGraveyard(card)
            you.does(held) {
                Effects.Pipeline {
                    val found = gather(CardSource.ChosenTargets)
                    exile(found)
                    run(Effects.GrantMayPlayFromExile(found))
                    also(found)
                }
            }
            return held
        }
        fact("without paying its mana cost") {
            val card = exiled(artifact("{5}")) { run(Effects.GrantPlayWithoutPayingCost(it)) }
            you.casts(card, paying = "")
            resolve()
            card.onBattlefield shouldBe true
        }
        fact("for some other cost") {
            val card = exiled(artifact("{5}")) {
                run(Effects.GrantPlayWithoutPayingCost(it))
                run(Effects.GrantPlayWithAdditionalCost(it, Costs.additional.PayLife(3)))
            }
            you.casts(card, paying = "")
            resolve()
            (you.life to card.onBattlefield) shouldBe (17 to true)
        }
        fact("for more, unless it targets the right thing") {
            val bolt = exiled(targeting(TargetFilter.Creature, "{1}") { Effects.Destroy(it) }) {
                run(Effects.GrantPlayWithCostIncrease(it, 2, unlessTargets = Filter.Creature.youControl()))
            }
            val (mine, theirs) = you.controls(creature(1, 1)) to opponent.controls(creature(1, 1))
            illegal { you.casts(bolt, theirs, paying = "{1}") }
            you.casts(bolt, mine, paying = "{1}")
        }
        fact("a targeted card, free, then exiled again") {
            val spell = you.hasInGraveyard(instant("{4}") { effect = gainLife() })
            you.does(spell) { Effects.GrantFreeCastTargetFromExile(it, insteadOfGraveyard = AfterResolveDestination.EXILE) }
            you.casts(spell, paying = "")
            resolve()
            (you.life to spell.zone) shouldBe (21 to Zone.EXILE)
        }
        rule("701.61a", "creatures from your graveyard, if you also forage") {
            val bear = you.hasInGraveyard(creature(1, 1, cost = "{1}"))
            you.does(Effects.GrantCastCreaturesFromGraveyardWithForage())
            illegal { you.casts(bear, paying = "{1}") }
            val food = List(3) { you.hasInGraveyard(land()) }
            you.casts(bear, paying = "{1}") { copy(additionalCostPayment = costs(exiling = food)) }
            resolve()
            bear.onBattlefield shouldBe true
        }
        rule("702.170c", "a card plotted by an effect must wait until a later turn") {
            val card = you.hasOnTopOfLibrary(artifact("{5}"))
            you.does(Effects.Pipeline {
                val top = gather(CardSource.TopOfLibrary(1))
                exile(top)
                run(Effects.MakePlotted(top))
            })
            you.canCast(card) shouldBe false
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            advanceTo(Step.PRECOMBAT_MAIN, you)
            you.casts(card, paying = "")
            resolve()
            card.onBattlefield shouldBe true
        }
        rule("702.170d", "the owner may cast a card plotted by another player’s effect") {
            val card = opponent.hasOnTopOfLibrary(artifact("{5}"))
            you.does(Effects.Pipeline {
                val top = gather(CardSource.TopOfLibrary(1, Player.EachOpponent))
                exile(top)
                run(Effects.MakePlotted(top, ownerControls = true))
            })
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            opponent.casts(card, paying = "")
            resolve()
            card.onBattlefield shouldBe true
        }
        rule("702.62a", "suspended with time counters") {
            val card = you.hasInExile(artifact("{5}"))
            you.does(card) { Effects.Suspend(it, 1) }
            card.counters(CounterType.TIME) shouldBe 1
            advanceToDecision()
            yes()
            resolve()
            card.onBattlefield shouldBe true
        }
        fact("life instead of mana for your next spell") {
            you.does(Effects.GrantNextSpellAlternativeCost(Costs.additional.PayLifeEqualToManaValueOfSpell))
            you.resolves(artifact("{3}"), paying = "", with = via(AlternativeCostType.GRANTED))
            you.life shouldBe 17
            illegal { you.casts(artifact("{3}"), paying = "", with = via(AlternativeCostType.GRANTED)) }
        }
        fact("by waterbending its mana value") {
            val card = you.hasInExile(instant("{U}{U}") { effect = gainLife() })
            you.does(card) { Effects.Pipeline { run(Effects.WaterbendCastFromExile(gather(CardSource.ChosenTargets))) } }
            val helpers = List(2) { you.controls(artifact()) }
            you.casts(card, paying = "") { copy(alternativePayment = AlternativePaymentChoice(tapForGenericPermanents = helpers.map { it.id }.toSet())) }
            resolve()
            you.life shouldBe 21
        }
        fact("without paying its mana cost, as part of the permission") {
            val card = you.hasInExile(artifact("{5}"))
            you.does(card) { Effects.Pipeline { run(Effects.GrantMayPlayFromExile(gather(CardSource.ChosenTargets), nonLandOnly = true, withoutPayingManaCost = true)) } }
            illegal { you.casts(card, paying = "{5}") }
            you.resolves(card, paying = "", with = { copy(useWithoutPayingManaCost = true) }).onBattlefield shouldBe true
        }
        rule("702.125a", "with undaunted, for {1} less for each opponent", players = 3) {
            val card = you.hasInExile(artifact("{5}"))
            you.does(card) { Effects.Pipeline { run(Effects.GrantMayPlayFromExile(gather(CardSource.ChosenTargets), grantsUndaunted = true)) } }
            illegal { you.casts(card, paying = "{2}") }
            you.resolves(card, paying = "{3}").onBattlefield shouldBe true
        }
    }

    section("As the effect resolves") {
        /** Does [act] with everything in your graveyard that isn't a land. */
        fun Game.withGraveyard(act: PipelineBuilder.(CollectionSlot) -> Unit) =
            you.does(Effects.Pipeline { act(gather(Zone.GRAVEYARD, filter = Filter.Nonland)) })

        rule("608.2g", "one spell cast free") {
            val spell = you.hasInGraveyard(instant("{4}") { effect = gainLife() })
            withGraveyard { run(Effects.CastFromCollectionWithoutPayingCost(it)) }
            resolve()
            (you.life to spell.zone) shouldBe (21 to Zone.GRAVEYARD)
        }
        for (type in listOf(CardType.INSTANT, CardType.SORCERY)) {
            fact("a destination restricted to $type applies only to a spell of that type") {
                val spell = you.hasInGraveyard(artifact("{4}") {
                    modalBack("Echo") {
                        manaCost = "{1}"
                        typeLine = "Instant"
                        spell { effect = gainLife() }
                    }
                })
                withGraveyard { run(Effects.CastFromCollectionWithoutPayingCost(
                    it, insteadOfGraveyard = AfterResolveDestination.EXILE, redirectSpellTypes = setOf(type)
                )) }
                chooseOption("Echo")
                resolve()
                you.life shouldBe 21
                spell.zone shouldBe (if (type == CardType.INSTANT) Zone.EXILE else Zone.GRAVEYARD)
            }
        }
        rule("608.2g", "any number of spells cast free") {
            val spells = List(3) { you.hasInGraveyard(instant("{4}") { effect = gainLife() }) }
            withGraveyard { castSpellsForFree(it, insteadOfGraveyard = AfterResolveDestination.EXILE) }
            for (spell in spells.take(2)) choose(spell)
            if (decision != null) choose()
            resolve()
            (you.life to spells.count { it.zone == Zone.EXILE }) shouldBe (22 to 2)
        }
        rule("707.13", "copy by name from outside the game, paying for the spell") {
            val model = creature(4, 3, cost = "{G}")
            register(model)
            you.addMana("{G}")
            you.does(Effects.Pipeline {
                val copy = copyCardNamed(chooseUnusedCardName(listOf(model.name)))
                run(Effects.CastFromCollection(copy))
            })
            chooseOption(model.name)
            if (decision is SelectManaSourcesDecision) pay()
            resolve()
            you.floatingMana shouldBe 0
            you.tokens.single().stats shouldBe (4 to 3)
            you.zone(Zone.SIDEBOARD).size shouldBe 0
        }
        rule("400.7", "even a declined copy uses up its name, only for that object") {
            val names = List(2) { artifact().also { register(it) }.name }
            val source = you.controls(artifact {
                activatedAbility {
                    cost = Costs.Free
                    effect = Effects.Pipeline {
                        val copy = copyCardNamed(chooseUnusedCardName(names))
                        ifNotEmpty(copy) { run(Effects.May(Effects.CastFromCollection(copy))) }
                    }
                }
            })
            fun decline(namesLeft: List<String>) {
                you.activates(source)
                resolve()
                pending<ChooseOptionDecision>().options shouldBe namesLeft
                chooseOption(0)
                no()
                resolve()
                you.zone(Zone.SIDEBOARD).size shouldBe 0
            }
            decline(names)
            decline(names.drop(1))
            you.activates(source)
            resolve()
            decision shouldBe null
            stackSize shouldBe 0
            you.does(source) { Effects.Move(it, Zone.HAND) }
            you.resolves(source)
            decline(names)
        }
        rule("707.12", "a copy of a card, or of several") {
            val spell = you.hasInGraveyard(instant("{4}") { effect = gainLife() })
            you.does(spell) { Effects.Pipeline { run(Effects.CastFromCollectionWithoutPayingCost(copyCard(it))) } }
            resolve()
            withGraveyard { castSpellsForFree(copyCards(filter(it, Filter.Any.manaValueAtLeast(4)))) }
            if (decision != null) choose((decision as SelectCardsDecision).options.first().let(::obj))
            resolve()
            (you.life to spell.zone) shouldBe (22 to Zone.GRAVEYARD)
        }
        rule("707.12", "cast a copy from another player's hand without taking the original") {
            val original = opponent.holds(instant("{4}") { effect = gainLife() })
            you.does(Effects.Pipeline {
                val hand = gather(Zone.HAND, Player.EachOpponent)
                castOneForFree(copyCards(hand))
            })
            val copy = opponent.hand.single { it.id != original.id }
            choose(copy)
            resolve()
            you.life shouldBe 21
            opponent.hand.single().id shouldBe original.id
            copy.zone shouldBe null
        }
        rule("707.10a", "declining the copy leaves only the original in its hand") {
            val original = opponent.holds(instant("{4}") { effect = gainLife() })
            you.does(Effects.Pipeline {
                val hand = gather(Zone.HAND, Player.EachOpponent)
                castOneForFree(copyCards(hand))
            })
            choose()
            resolve()
            you.life shouldBe 20
            opponent.hand.single().id shouldBe original.id
            you.hand.size shouldBe 0
        }
        fact("a card another player is made to play, with mana from only some sources") {
            val spell = opponent.holds(instant("{G}") { effect = gainLife() })
            val forest = opponent.controls(land("Basic Land — Forest", name = "Forest"))
            you.does(opponent) { them ->
                Effects.Pipeline {
                    run(Effects.ControlPlayerDuringResolution(them))
                    val hand = gather(CardSource.FromZone(Zone.HAND, Player.TargetPlayer))
                    val played = runStoringCollection {
                        Effects.WithManaSpendingObligations(
                            Effects.WithManaAbilitySources(Effects.ForcePlay(hand, them, CollectionSlot(it)), Filter.Land.youControl(), them),
                            them,
                        )
                    }
                    ifNotEmpty(played) { run(gainLife(5)) }
                }
            }
            answer(PlayCardResponse(decision!!.id, CastSpell(opponent.id, spell.id)))
            resolve()
            listOf(opponent.life, you.life) shouldBe listOf(21, 25)
            forest.isTapped shouldBe true
        }
        fact("for its mana cost, less an amount") {
            val spell = you.hasInGraveyard(instant("{5}") { effect = gainLife() })
            you.addMana("{1}")
            withGraveyard { run(Effects.CastFromCollection(it, costReduction = 4)) }
            if (decision is SelectManaSourcesDecision) pay()
            resolve()
            (you.life to you.floatingMana) shouldBe (21 to 0)
        }
        fact("for its mana cost, with mana of any type, or lands among them") {
            val spell = you.hasInGraveyard(instant("{G}") { effect = gainLife() })
            you.addMana("{R}")
            withGraveyard { run(Effects.CastFromCollection(it, withAnyManaType = true)) }
            if (decision is SelectManaSourcesDecision) pay()
            resolve()
            (you.life to you.floatingMana) shouldBe (21 to 0)
            you.addMana("{G}{G}")
            val more = List(2) { you.hasInGraveyard(instant("{G}") { effect = gainLife() }) }
            you.does(Effects.Pipeline { run(Effects.CastAnyNumberFromCollection(gather(Zone.GRAVEYARD, filter = Filter.Instant))) })
            for (each in more) { if (decision is SelectCardsDecision) choose(each); if (decision is SelectManaSourcesDecision) pay() }
            if (decision is SelectCardsDecision) choose()
            resolve()
            you.life shouldBe 23
        }
        fact("lands too, a copy that has to be cast, or a creature face down") {
            val (land, spell) = you.hasInGraveyard(land()) to you.hasInGraveyard(instant("{4}") { effect = gainLife() })
            you.does(Effects.Pipeline { castOneForFree(gather(Zone.GRAVEYARD, filter = Filter.Instant), required = true) })
            resolve()
            (you.life to spell.zone) shouldBe (21 to Zone.GRAVEYARD)
            val bear = you.holds(creature(5, 5, cost = "{5}"))
            you.does(Effects.Pipeline { run(Effects.CastFaceDownFromCollection(gather(Zone.HAND, filter = Filter.Creature), turnsFaceUpInstead = true)) })
            resolve()
            (bear.zone to bear.stats) shouldBe (Zone.BATTLEFIELD to (2 to 2))
            you.does(Effects.Pipeline { run(Effects.PlayAnyNumberFromCollectionWithoutPayingCost(gather(Zone.GRAVEYARD, filter = Filter.Land))) })
            choose(land)
            land.onBattlefield shouldBe true
        }
    }

    section("Under which conditions") {
        /** Exiles [cards] from their owners' graveyards, then has [grant] say who may play them, and how. */
        fun Game.exiling(vararg cards: Obj, grant: PipelineBuilder.(CollectionSlot) -> Unit) {
            you.does(Effects.Pipeline {
                val found = gather(CardSource.FromMultipleZones(listOf(Zone.GRAVEYARD), Player.Each, Filter.Any))
                exile(found)
                grant(found)
            })
            cards.all { it.zone == Zone.EXILE } shouldBe true
        }
        fact("spells but not lands") {
            val (rock, soil) = you.hasInGraveyard(artifact()) to you.hasInGraveyard(land())
            exiling(rock, soil) { run(Effects.GrantMayPlayFromExile(it, nonLandOnly = true)) }
            you.casts(rock)
            resolve()
            illegal { you.plays(soil) }
        }
        fact("only one of them, a land or a spell") {
            val (soil, rock) = you.hasInGraveyard(land()) to you.hasInGraveyard(artifact())
            exiling(soil, rock) { run(Effects.GrantMayPlayFromExile(it, maxPlays = 1)) }
            legal { you.casts(rock) }
            you.plays(soil)
            illegal { you.casts(rock) }
        }
        fact("one of each card type") {
            val (one, two) = List(2) { you.hasInGraveyard(artifact()) }
            val aura = you.hasInGraveyard(enchantment())
            exiling(one, two, aura) { run(Effects.GrantMayPlayFromExile(it, nonLandOnly = true, onePerCardType = true)) }
            you.resolves(one)
            you.canCast(two) shouldBe false
            you.resolves(aura)
        }
        fact("by their owners, free") {
            val theirs = opponent.hasInGraveyard(instant("{4}") { effect = gainLife() })
            exiling(theirs) {
                run(Effects.GrantMayPlayFromExile(it, ownerControls = true))
                run(Effects.GrantPlayWithoutPayingCost(it, ownerControls = true))
            }
            you.canCast(theirs) shouldBe false
            opponent.resolves(theirs, paying = "")
            opponent.life shouldBe 21
        }
        fact("as though they had flash") {
            val bear = you.hasInGraveyard(creature(1, 1))
            exiling(bear) { run(Effects.GrantMayPlayFromExile(it, asThoughFlash = true)) }
            advanceTo(Step.BEGIN_COMBAT)
            you.casts(bear)
        }
        /** A spell costing [cost] is castable with [works] but not with [fails]. */
        fun Section.payable(words: String, cost: String, works: String, fails: String, grant: (CollectionSlot) -> Effect) = rule("609.4b", words) {
            val card = opponent.hasInGraveyard(instant(cost) { effect = gainLife() })
            exiling(card) { run(grant(it)) }
            illegal { you.casts(card, paying = fails) }
            you.casts(card, paying = works)
        }
        payable("mana of any color, but only colored", "{G}", "{R}", "") { Effects.GrantMayPlayFromExile(it, withAnyManaColor = true) }
        payable("mana of any type", "{G}", "{C}", "") { Effects.GrantMayPlayFromExile(it, withAnyManaType = true) }
        payable("colorless mana as any color", "{G}", "{C}", "{R}") { Effects.GrantMayPlayFromExile(it, spendAsAnyColor = ManaSpentAsAnyColor.COLORLESS) }
        rule("609.4b", "snow mana as any color") {
            you.controls(static(MayPlayCardsFromExile(Filter.Nonland, spendAsAnyColor = ManaSpentAsAnyColor.SNOW)))
            val card = you.hasInExile(instant("{G}") { effect = gainLife() })
            you.controls(land("Basic Snow Land — Mountain"))
            you.controls(land("Basic Land — Island"))
            illegal { you.casts(card, paying = "{R}") }
            you.casts(card, paying = "") { copy(paymentStrategy = PaymentStrategy.AutoPay) }
        }
        fact("a land played this way enters tapped, a spell doesn't") {
            val cards = listOf(land(), artifact("{0}")).map { you.hasOnTopOfLibrary(it) }
            you.does(Effects.Pipeline { val top = gather(CardSource.TopOfLibrary(2)); exile(top); run(Effects.GrantMayPlayFromExile(top, entersTapped = Filter.Land)) })
            you.plays(cards[0])
            you.resolves(cards[1])
            cards.map { it.isTapped } shouldBe listOf(true, false)
        }
    }

    section("Where the spell goes afterwards") {
        fun marking(rider: ExiledSpellRider) = enchantment {
            triggeredAbility {
                trigger = Triggers.you.casts(Filter.Instant)
                effect = Effects.MarkSpellExileOnResolve(rider)
            }
        }
        fact("exiled and plotted") {
            you.controls(marking(ExiledSpellRider.BECOMES_PLOTTED))
            val spell = you.resolves(instant("{2}") { effect = gainLife() })
            spell.zone shouldBe Zone.EXILE
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            advanceTo(Step.PRECOMBAT_MAIN, you)
            you.casts(spell, paying = "")
        }
        fact("exiled, and back in hand at end of turn") {
            you.controls(marking(ExiledSpellRider.RETURN_TO_HAND_AT_NEXT_END_STEP))
            val spell = you.resolves(instant("{2}") { effect = gainLife() })
            spell.zone shouldBe Zone.EXILE
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            spell.zone shouldBe Zone.HAND
        }
        fact("on the bottom of the library") {
            val spell = you.hasInGraveyard(instant { effect = gainLife() })
            you.does(spell) { Effects.Pipeline { run(Effects.CastFromCollection(gather(CardSource.ChosenTargets), insteadOfGraveyard = AfterResolveDestination.BOTTOM_OF_LIBRARY)) } }
            resolve()
            you.library.last() shouldBe spell
        }
        rule("607.2a", "to exile with the permanent that watched it, whoever cast it") {
            val rod = you.controls(artifact {
                triggeredAbility { trigger = Triggers.anyPlayer.casts(Filter.Instant); effect = Effects.MarkSpellExileOnResolve(ExiledSpellRider.LINK_TO_SOURCE) }
                activatedAbility { cost = Costs.Free; effect = Effects.Pipeline { toHand(gather(CardSource.FromLinkedExile())) } }
            })
            val spell = opponent.resolves(spell(gainLife()))
            (opponent.life to spell.zone) shouldBe (21 to Zone.EXILE)
            val unrelated = opponent.hasInExile(artifact())
            you.activates(rod)
            resolve()
            (spell.zone to unrelated.zone) shouldBe (Zone.HAND to Zone.EXILE)
        }
    }

    section("Something new to do") {
        fact("an action anyone may take while the permission lasts") {
            you.does(Effects.GrantPlayerAction(
                Costs.pay.PayLife(1), Effects.AddColorlessMana(1), PlayerActionTiming.ManaAbility, "Pay 1 life to add {C}",
            ))
            repeat(2) { you.takes { you.legalActions.filterIsInstance<TakePlayerAction>().single() } }
            (you.life to you.floatingMana) shouldBe (18 to 2)
        }
        fact("an action that uses the stack, at instant speed") {
            you.does(Effects.GrantPlayerAction(Costs.pay.Mana("{1}"), gainLife(), PlayerActionTiming.Instant, "Pay {1}: gain 1 life"))
            advanceTo(Step.BEGIN_COMBAT)
            you.takes(paying = "{1}") { you.legalActions.filterIsInstance<TakePlayerAction>().single() }
            resolve()
            you.life shouldBe 21
        }
        fact("tapping lands you don't control for mana") {
            val forest = opponent.controls(land("Basic Land — Forest", name = "Forest"))
            you.does(Effects.TapForManaPermanentsYouDontControl())
            you.activates(forest)
            (forest.isTapped to you.floatingMana) shouldBe (true to 1)
        }
        rule("514.2", "this turn, or for good") {
            for (duration in listOf(Duration.EndOfTurn, Duration.Permanent))
                you.does(Effects.GrantPlayerAction(Costs.pay.PayLife(1), gainLife(3), PlayerActionTiming.Instant, "Pay 1 life", duration = duration))
            val actions = you.legalActions.filterIsInstance<TakePlayerAction>()
            advanceTo(Step.PRECOMBAT_MAIN, whose = opponent)
            illegal { you.takes { actions.first() } }
            you.takes { actions.last() }
            resolve()
            (actions.size to you.life) shouldBe (2 to 22)
        }
    }
})
