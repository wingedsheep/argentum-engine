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

/** Life totals, hands, libraries, and winning and losing. */
class PlayerEffectsTest : RulesTest({

    section("Life") {
        fact("set, lost and drained") {
            you.does(Effects.SetLifeTotal(12))
            you.life shouldBe 12
            you.does(Effects.DrainLife(3))
            listOf(you.life, opponent.life) shouldBe listOf(15, 17)
        }
        rule("701.12c", "exchanged") {
            opponent.life = 7
            you.does(opponent) { Effects.ExchangeLifeTotals(it) }
            listOf(you.life, opponent.life) shouldBe listOf(7, 20)
        }
        fact("redistributed") {
            opponent.life = 5
            you.does(Effects.RedistributeLifeTotals())
            decision!!.playerId shouldBe you.id
        }
        rule("119.7", "a player who can't gain life doesn't") {
            you.does(opponent) { Effects.LockLifeGain(it) }
            opponent.does(gainLife(3))
            opponent.life shouldBe 20
        }
        rule("119.8", "a player who can't lose life doesn't, even to damage") {
            you.does(you) { Effects.LockLifeLoss(it) }
            you.resolves(damageSpell(3), you)
            you.life shouldBe 20
        }
        fact("paid while resolving, fixed or counted") {
            you.does(Effects.MayPay(cost = Effects.PayLife(2), then = Effects.DrawCards(1)))
            if (decision is YesNoDecision) yes()
            listOf(you.life, you.hand.size) shouldBe listOf(18, 1)
            you.does(Effects.MayPay(cost = Effects.PayDynamicLife(Amount.Fixed(3)), then = Effects.DrawCards(1)))
            if (decision is YesNoDecision) yes()
            listOf(you.life, you.hand.size) shouldBe listOf(15, 2)
        }
        fact("gained by the owner of a target") {
            val bear = opponent.controls(creature(1, 1))
            you.does(bear) { Effects.Composite(listOf(Effects.Exile(it), Effects.GainLife(4, EffectTarget.PlayerRef(Player.OwnerOf("target creature"))))) }
            opponent.life shouldBe 24
        }
        fact("bid") {
            you.does(Effects.OpenLifeBid(Effects.DrawCards(1)))
            decision!!.playerId shouldBe opponent.id
            no()
            resolve()
            listOf(you.life, you.hand.size) shouldBe listOf(19, 1)
        }
        fact("as much as each player paid, or as all of them did together") {
            fun together(effect: Effect) {
                you.addMana("{2}")
                opponent.addMana("{1}")
                you.does(effect)
                for (mana in listOf(2, 1)) {
                    if (decision is YesNoDecision) yes()
                    chooseNumber(mana)
                }
                resolve()
            }
            together(Effects.EachPlayerMayPayX(then = Effects.GainLife(DynamicAmounts.xValue()), prompt = "Pay?"))
            (you.life to opponent.life) shouldBe (22 to 21)
            together(Patterns.Mechanic.joinForces { total -> run(Effects.GainLife(total)) })
            (you.life to opponent.life) shouldBe (25 to 21)
        }
        fact("gained for a paid {X}, one land making two mana for X = 2") {
            val garden = you.controls(land {
                activatedAbility { cost = Costs.Tap; effect = Effects.AddMana(Color.GREEN, 2); manaAbility = true }
            })
            you.does(Effects.MayPayX(then = Effects.GainLife(DynamicAmounts.xValue())))
            yes()
            chooseNumber(2)
            listOf(you.life, you.floatingMana) shouldBe listOf(22, 0)
            garden.isTapped shouldBe true
        }
        fact("gained for a paid {X}, an Aura's additional mana included") {
            val forest = you.controls(land("Basic Land — Forest"))
            you.resolves(aura(enchants = TargetFilter.Land) {
                staticAbility { ability = AdditionalManaOnTap(color = Color.GREEN, amount = Amount.Fixed(1)) }
            }, forest)
            you.does(Effects.MayPayX(then = Effects.GainLife(DynamicAmounts.xValue())))
            yes()
            chooseNumber(2)
            listOf(you.life, you.floatingMana) shouldBe listOf(22, 0)
        }
        rule("106.4", "for a paid {X}, mana made beyond X stays in the pool") {
            you.controls(land {
                activatedAbility { cost = Costs.Tap; effect = Effects.AddMana(Color.GREEN, 2); manaAbility = true }
            })
            you.does(Effects.MayPayX(then = Effects.GainLife(DynamicAmounts.xValue())))
            yes()
            chooseNumber(1)
            listOf(you.life, you.floatingMana) shouldBe listOf(21, 1)
        }
        fact("exchanged with a creature's toughness") {
            val tree = you.controls(creature(0, 13) { activatedAbility { cost = Costs.Tap; effect = Effects.ExchangeLifeAndStat(stat = CreatureStat.TOUGHNESS) } })
            you.activates(tree)
            resolve()
            (you.life to tree.toughness) shouldBe (13 to 20)
        }
        fact("exchanged with a player, drawing for what you lost") {
            opponent.life = 17
            you.does(opponent) { Effects.ExchangeLifeTotals(target = it, drawEqualToLifeLost = true) }
            listOf(you.life, opponent.life, you.hand.size) shouldBe listOf(17, 20, 3)
        }
        fact("drained from each opponent by its own amount", players = 3) {
            opponent.does(Effects.LoseLife(2, EffectTarget.Controller))
            you.does(Effects.DrainLife(amount = DynamicAmounts.lifeLostThisTurn(), amountPerLoser = true))
            listOf(you.life, opponent.life, thirdPlayer.life) shouldBe listOf(22, 16, 20)
        }
    }

    section("Cards") {
        rule("701.22a", "scry looks at the top cards and may put them on the bottom") {
            val top = you.hasOnTopOfLibrary(creature(1, 1))
            you.does(Effects.Scry(1))
            choose(top)
            if (decision != null) choose()
            you.library.last() shouldBe top
        }
        fact("the table learns how many cards a scry or surveil moved, not which") {
            val (kept, gone) = you.hasOnTopOfLibrary(creature(1, 1)) to you.hasOnTopOfLibrary(creature(1, 1))
            you.does(Effects.Surveil(2))
            choose(gone)
            if (decision != null) choose()
            val surveil = driver.events.filterIsInstance<SurveiledEvent>().last()
            (surveil.count to surveil.graveyardCount) shouldBe (2 to 1)
            you.library.first() shouldBe kept
        }
        rule("701.25a", "surveil may put them into the graveyard") {
            val top = you.hasOnTopOfLibrary(creature(1, 1))
            you.does(Effects.Surveil(1))
            choose(top)
            if (decision != null) choose()
            top.inGraveyard shouldBe true
        }
        rule("701.50a", "connive draws, discards, and grows for a nonland discarded") {
            val spy = you.controls(creature(1, 1))
            val spell = you.holds(creature(1, 1))
            you.does(spy) { Effects.Connive(it) }
            choose(spell)
            spy.counters() shouldBe 1
        }
        rule("701.48a", "learn may discard a card to draw one") {
            val card = you.holds(land())
            you.does(Patterns.Mechanic.learn())
            choose(card)
            card.inGraveyard shouldBe true
            you.hand.size shouldBe 1
        }
        rule("121.3", "a player may choose to draw from an empty library") {
            you.does(Patterns.Library.mill(you.library.size))
            you.does(Effects.DrawUpTo(3))
            chooseNumber(1)
            state.winnerId shouldBe opponent.id
        }
        fact("draw up to some number") {
            you.does(Effects.DrawUpTo(3))
            chooseNumber(2)
            you.hand.size shouldBe 2
        }
        fact("each player discards or loses life") {
            val card = opponent.holds(creature(1, 1))
            you.does(Effects.EachPlayerDiscardsOrLosesLife(3))
            if (decision is SelectCardsDecision) choose(card)
            card.inGraveyard shouldBe true
            listOf(you.life, opponent.life) shouldBe listOf(17, 20)
        }
        rule("101.4", "each player chooses what to discard in turn order, and then it all goes at once", players = 3) {
            for (player in listOf(you, opponent)) while (player.hand.size < 3) player.holds(land())
            val (mine, theirs) = you.hand to opponent.hand
            thirdPlayer.holds(land())
            you.does(Effects.EachPlayerDiscards(2))
            for ((player, cards) in listOf(you to mine, opponent to theirs)) {
                seat(decision!!.playerId) shouldBe player
                seats.map { it.hand.size } shouldBe listOf(3, 3, 1)
                choose(cards[0], cards[2])
            }
            decision shouldBe null
            seats.map { it.hand } shouldBe listOf(listOf(mine[1]), listOf(theirs[1]), emptyList())
        }
        rule("121.2c", "every hand is shuffled away first, then the active player draws all of theirs") {
            repeat(2) { you.holds(land()) }
            opponent.holds(land())
            val before = driver.events.size
            you.does(Patterns.Hand.wheelEffect())
            val order = driver.events.drop(before).mapNotNull {
                when (it) {
                    is LibraryShuffledEvent -> "shuffle"
                    is CardsDrawnEvent -> it.playerId to it.count
                    else -> null
                }
            }
            order shouldBe listOf("shuffle", "shuffle", you.id to 2, opponent.id to 1)
        }
        fact("looked at, revealed and shuffled") {
            val card = opponent.holds(creature(1, 1))
            you.does(opponent) { Effects.LookAtHand(it) }
            you.does(opponent) { Effects.RevealHand(it) }
            you.does(card.owner) { Effects.ShuffleLibrary(it) }
            card.zone shouldBe Zone.HAND
        }
        fact("exiled from any of several zones") {
            val (inHand, inPlay) = opponent.holds(land()) to opponent.controls(creature(1, 1))
            you.does(opponent) { Effects.ForceExileMultiZone(Amount.Fixed(1), it) }
            choose(inPlay)
            listOf(inHand.zone, inPlay.zone) shouldBe listOf(Zone.HAND, Zone.EXILE)
        }
        rule("614.11", "the next draw is replaced with something else") {
            you.does(Effects.ReplaceNextDraw(gainLife(2)))
            you.does(Effects.DrawCards(2))
            listOf(you.hand.size, you.life) shouldBe listOf(1, 22)
            you.does(opponent) { Effects.ReplaceNextDraw(gainLife(2), player = it) }
            you.does(Effects.DrawCards(1))
            you.life shouldBe 22
            opponent.does(Effects.DrawCards(1))
            (you.life to opponent.hand.size) shouldBe (24 to 0)
        }
        rule("402.2", "a maximum hand size can shrink or go away") {
            repeat(9) { you.holds(land()) }
            you.does(Effects.RemoveMaximumHandSize())
            advanceTo(Step.UPKEEP, opponent)
            you.hand.size shouldBe 9
            repeat(3) { opponent.holds(land()) }
            you.does(opponent) { Effects.ReduceMaximumHandSize(6, it) }
            advanceTo(Step.CLEANUP)
            choose(*opponent.hand.drop(1).toTypedArray())
            opponent.hand.size shouldBe 1
        }
        rule("701.59a", "collecting evidence exiles cards of enough total mana value") {
            val cards = List(2) { you.hasInGraveyard(creature(1, 1, cost = "{3}")) }
            you.does(Effects.MayPay(cost = Effects.CollectEvidence(6), then = gainLife()))
            if (decision is YesNoDecision) yes()
            if (decision != null) choose(*cards.toTypedArray())
            you.exile.toSet() shouldBe cards.toSet()
            you.life shouldBe 21
        }
        fact("a graveyard reordered") {
            val (a, b) = you.hasInGraveyard(land()) to you.hasInGraveyard(creature(1, 1))
            you.does(Effects.ReorderGraveyard())
            if (decision != null) choose(*you.graveyard.reversed().toTypedArray())
            you.graveyard shouldContainAll listOf(a, b)
        }
        fact("a player can't search libraries") {
            you.does(opponent) { Effects.CantSearchLibraries(it) }
            opponent.does(Patterns.Library.searchLibrary(Filter.Land))
            decision shouldBe null
            opponent.hand shouldBe emptyList()
        }
        fact("second from the top of the library, or on the bottom") {
            val (one, other) = List(2) { opponent.controls(artifact()) }
            you.does(one) { Effects.PutSecondFromTopOrBottomOfLibrary(it) }
            decision!!.playerId shouldBe opponent.id
            chooseOption(0)
            you.does(other) { Effects.PutSecondFromTopOrBottomOfLibrary(it) }
            chooseOption(1)
            (opponent.library.indexOf(one) to opponent.library.last()) shouldBe (1 to other)
        }
        rule("701.22a", "scry or surveil as many as something counts") {
            repeat(2) { you.controls(artifact()) }
            val cards = List(3) { you.hasOnTopOfLibrary(land()) }
            you.does(Effects.Scry(DynamicAmounts.battlefield(Player.You, Filter.Artifact).count()))
            choose(cards[2])
            if (decision != null) choose(cards[1])
            you.library.last() shouldBe cards[2]
            you.does(Effects.Pipeline { toHand(runStoringCollection { Patterns.Library.surveil(1, storeGraveyardAs = it) }) })
            choose(cards[1])
            cards[1].zone shouldBe Zone.HAND
        }
        rule("701.44a", "exploring with an empty library puts on a counter and reveals nothing") {
            you.does(Patterns.Library.mill(you.library.size))
            val scout = you.controls(creature(1, 1) { triggeredAbility { trigger = Triggers.self.explores(); effect = gainLife() } })
            you.does(scout) { Effects.Explore(it) }
            (scout.counters() to you.life) shouldBe (1 to 21)
        }
        fact("no cards, or no dice: nothing is asked and nothing happens") {
            you.controls(enchantment { triggeredAbility { trigger = Triggers.you.rollsDice(); effect = gainLife() } })
            you.holds(land())
            you.does(Effects.Discard(Amount.Fixed(0)) then Effects.RollDice(Amount.Fixed(0)))
            (decision to you.life) shouldBe (null to 20)
        }
    }

    section("Winning and losing") {
        rule("104.2b", "an effect can win the game") {
            you.does(Effects.WinGame())
            opponent.hasLost shouldBe true
            state.winnerId shouldBe you.id
        }
        rule("104.3e", "an effect can lose the game") {
            you.does(opponent) { Effects.LoseGame(it) }
            state.winnerId shouldBe you.id
        }
        rule("104.4c", "an effect can draw the game") {
            you.does(Effects.GameIsDraw())
            state.gameOver shouldBe true
            state.winnerId shouldBe null
        }
        rule("728.1", "an effect can restart the game") {
            you.life = 3
            you.controls(creature(1, 1))
            you.does(Effects.RestartGame())
            battlefield shouldBe emptyList()
            listOf(you.life, opponent.life) shouldBe listOf(20, 20)
        }
        rule("730.1", "an effect can start a subgame with the libraries as decks") {
            you.controls(creature(1, 1))
            you.does(Effects.PlaySubgame())
            you.battlefield shouldBe emptyList()
        }
        fun Game.withAttractionDeck(): String {
            val ride = permanent("Artifact — Attraction") {
                metadata { collectorNumber = "1"; attractionFaces = mapOf("1" to AttractionFace(setOf(6), "ride")) }
            }
            register(ride)
            driver.replaceState(state.copy(
                attractionDecks = mapOf(you.id to List(3) { CardEntry(ride.name) }), stickerSheets = mapOf(you.id to listOf(1, 2, 3)),
            ))
            you.does(Effects.OpenAttraction())
            state.attractionDecks.getValue(you.id).size shouldBe 2
            return ride.name
        }
        rule("728.2", "Attractions return to their own deck when the game restarts, and sticker sheets stay available") {
            val ride = withAttractionDeck()
            you.does(Effects.RestartGame())
            state.attractionDecks.getValue(you.id).map { it.name } shouldBe List(3) { ride }
            (you.library + you.hand).none { it.name == ride } shouldBe true
            state.stickerSheets.getValue(you.id) shouldBe listOf(1, 2, 3)
        }
        rule("730.2a", "a subgame borrows the Attraction deck but not the Attractions in play, and gives it back") {
            val ride = withAttractionDeck()
            you.does(Effects.PlaySubgame())
            state.attractionDecks.getValue(you.id).size shouldBe 2
            you.battlefield shouldBe emptyList()
            advanceTo(Step.PRECOMBAT_MAIN)
            activePlayer.does(Effects.OpenAttraction())
            opponent.does(Effects.LoseLife(20, EffectTarget.Controller))
            you.battlefield.count { it.name == ride } shouldBe 1
            state.attractionDecks.getValue(you.id).size shouldBe 2
            (you.library + you.graveyard).none { it.name == ride } shouldBe true
            state.stickerSheets.getValue(you.id) shouldBe listOf(1, 2, 3)
        }
        rule("730.3", "a subgame is lost by whoever has too few cards to start it, which costs them only what the effect says") {
            opponent.does(Patterns.Library.mill(35))
            you.does(Effects.PlaySubgame { losers -> Effects.ForEachPlayer(losers.asPlayers, Effects.LoseHalfLife(roundUp = true)) })
            listOf(you.life, opponent.life) shouldBe listOf(20, 10)
            opponent.library.size shouldBe 5
        }
        rule("728.5", "cards left out of the restart wait for it in exile, and are then put onto the battlefield") {
            val karn = you.controls(artifact {
                activatedAbility { cost = Costs.Free; val it = target(TargetFilter.Permanent); effect = Effects.ExileLinkedToSource(it) }
                activatedAbility {
                    cost = Costs.Free
                    effect = Effects.Pipeline {
                        val kept = gather(CardSource.FromLinkedExile())
                        run(Effects.RestartGame(exempt = kept, afterRestart = Effects.Pipeline { move(kept, CardDestination.ToZone(Zone.BATTLEFIELD, Player.You)) }))
                    }
                }
            })
            val stolen = opponent.controls(creature(3, 3, name = "Stolen"))
            you.activates(karn, stolen)
            resolve()
            you.activates(karn, index = 1)
            resolve()
            you.creatures.map { it.name } shouldBe listOf("Stolen")
            attack(you.creatures.single())
        }
        rule("702.16j", "a player with protection from everything can't be targeted or dealt damage") {
            you.does(Effects.GrantPlayerProtection())
            illegal { opponent.casts(damageSpell(1), you) }
        }
    }

    section("Things a player keeps") {
        rule("702.131b", "the city's blessing, for the rest of the game") {
            you.does(Effects.GainCitysBlessing())
            you.does(Effects.If(Conditions.YouHaveCitysBlessing, gainLife()))
            opponent.does(Effects.If(Conditions.YouHaveCitysBlessing, gainLife()))
            listOf(you.life, opponent.life) shouldBe listOf(21, 20)
        }
        rule("114.4", "an emblem that makes creatures better") {
            val hero = you.controls(planeswalker(7) {
                loyaltyAbility(-7) {
                    effect = Effects.CreatePermanentEmblem(Group(Filter.Creature.youControl()), 2, 2, listOf(Keyword.FLYING.name), emblemDescription = "Creatures you control get +2/+2 and have flying.")
                }
            })
            you.activates(hero)
            resolve()
            hero.inGraveyard shouldBe true
            val bear = you.controls(creature(1, 1))
            (bear.stats to (bear has Keyword.FLYING)) shouldBe ((3 to 3) to true)
        }
        rule("114.4", "an emblem with any other ability") {
            fun Game.emblem(
                statics: List<StaticAbility> = emptyList(), replacements: List<ReplacementEffect> = emptyList(),
                granted: List<ActivatedAbility> = emptyList(),
            ) = you.does(Effects.CreatePermanentEmblem(
                Group(Filter.Creature.youControl()), ownedStaticAbilities = statics, ownedReplacementEffects = replacements,
                grantedActivatedAbilities = granted, emblemDescription = "An emblem",
            ))
            val yours = Group(Filter.Creature.youControl())
            val bear = you.controls(creature(2, 2))
            emblem(statics = listOf(GrantDynamicStats(yours, DynamicAmounts.cardsInYourGraveyard(), Amount.Fixed(1))))
            bear.stats shouldBe (2 + you.graveyard.size to 3)
            emblem(statics = listOf(GrantWard(WardCost.Mana("{2}"), yours)))
            opponent.resolves(destroySpell, bear)
            bear.onBattlefield shouldBe true
            emblem(replacements = listOf(ModifyLifeGain(multiplier = 2)))
            you.does(gainLife(3))
            you.life shouldBe 26
        }
        rule("114.4", "an emblem's own activated ability, for its owner only") {
            val ping = ActivatedAbility(AbilityId("ping"), cost = Costs.Free, effect = gainLife(), descriptionOverride = "Gain 1 life")
            you.does(Effects.CreatePermanentEmblem(ownedActivatedAbilities = listOf(ping), emblemDescription = "An emblem"))
            val activation = you.legalActions.filterIsInstance<ActivateAbility>().single()
            illegal { opponent.takes { activation.copy(playerId = it) } }
            you.takes { activation }
            resolve()
            you.life shouldBe 21
        }
        fact("libraries exiled down to a total mana value") {
            val cards = listOf(4, 3, 2).map { opponent.hasOnTopOfLibrary(artifact("{$it}")) }.reversed()
            you.does(Effects.Pipeline {
                run(Effects.GrantMayPlayFromExile(runStoringCollection {
                    Effects.ExileLibraryUntilManaValue(Player.EachOpponent, threshold = 5, storeAs = it)
                }))
            })
            cards.map { it.zone } shouldBe listOf(Zone.EXILE, Zone.EXILE, Zone.LIBRARY)
        }
        fact("a number stored before it changes") {
            repeat(3) { you.hasInGraveyard(land()) }
            you.does(
                Effects.StoreNumber("before", DynamicAmounts.cardsInYourGraveyard()) then
                    Effects.ExileOpponentsGraveyards() then
                    Patterns.Library.shuffleGraveyardIntoLibrary(EffectTarget.Controller) then
                    Effects.GainLife(DynamicAmounts.storedNumber("before"))
            )
            you.life shouldBe 23
        }
        fact("a player remembered, so the right one is rewarded") {
            you.does(Effects.Pipeline {
                val me = storePlayer()
                forEachPlayer(Player.Each) { run(Effects.If(Conditions.PlayerIs(Player.You, me.asPlayers), gainLife())) }
            })
            listOf(you.life, opponent.life) shouldBe listOf(21, 20)
        }
        rule("702.16k", "protection from another player, for them or something of theirs") {
            val bear = you.controls(creature(2, 2))
            you.does(opponent) { Effects.GrantProtectionFromPlayer(it) }
            illegal { opponent.casts(damageSpell(1), you) }
            opponent.casts(damageSpell(1), bear)
            resolve()
            you.does(opponent, bear) { player, it -> Effects.GrantProtectionFromPlayer(player, it) }
            illegal { opponent.casts(damageSpell(1), bear) }
        }
        rule("114.4", "an emblem that lends a targeted ability") {
            you.resolves(instant { effect = Effects.CreatePermanentEmblem(
                groupFilter = Group(Filter.Land.youControl()), emblemDescription = "An emblem",
                grantedActivatedAbilities = listOf(grantedActivatedAbility { cost = Costs.Tap; val it = target(Targets.Any); effect = Effects.DealDamage(1, it) }),
            ) })
            you.activates(you.controls(land()), opponent)
            resolve()
            opponent.life shouldBe 19
        }
    }
})
