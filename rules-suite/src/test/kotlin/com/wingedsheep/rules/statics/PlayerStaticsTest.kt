package com.wingedsheep.rules.statics

import com.wingedsheep.engine.state.components.identity.RoomFaceId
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
import com.wingedsheep.sdk.core.TurnPart

/** Static abilities about players: what they can and can't do, their hands, libraries, turns and mana. */
class PlayerStaticsTest : RulesTest({
    section("Controller-based grants") {
        fact("a static grant checks the land count of each land's controller") {
            val protectedLands = Filter.BasicLand.controllerMeets(Conditions.Not(Conditions.ControlLandsAtLeast(4)))
            you.controls(static(GrantKeyword(Keyword.SHROUD, Group(protectedLands))))
            val mine = List(3) { you.controls(land("Basic Land — Forest")) }
            val theirs = List(4) { opponent.controls(land("Basic Land — Plains")) }
            mine.all { it.has(Keyword.SHROUD) } shouldBe true
            theirs.none { it.has(Keyword.SHROUD) } shouldBe true
            you.controls(land())
            mine.none { it.has(Keyword.SHROUD) } shouldBe true
        }
    }

    val creatures = Filter.Creature
    val bear = creature(2, 2, cost = "{2}")

    section("Winning, losing and life") {
        rule("101.2", "a player who can't lose doesn't, and one who can't win doesn't") {
            val angel = you.controls(static(GrantCantLoseGame()))
            you.does(Effects.SetLifeTotal(-3))
            state.gameOver shouldBe false
            you.does(angel) { Effects.Destroy(it) }
            state.winnerId shouldBe opponent.id
        }
        rule("104.2b", "opponents can't win") {
            you.controls(static(GrantCantWinGame()))
            opponent.does(Effects.WinGame())
            state.gameOver shouldBe false
        }
        fact("a life total that can't go down can still be set higher") {
            you.controls(static(PlayersCantLoseLife()))
            you.does(Effects.SetLifeTotal(10))
            you.life shouldBe 20
            you.does(Effects.SetLifeTotal(30))
            you.life shouldBe 30
        }
        rule("104.3b", "having no life doesn't lose, but poison still does") {
            you.controls(static(GrantCantLoseGameFromLife))
            you.does(Effects.SetLifeTotal(0))
            state.gameOver shouldBe false
            you.does(you) { Effects.AddCounters(CounterType.POISON, 10, it) }
            state.gameOver shouldBe true
        }
        rule("119.8", "you can't lose life, or pay it") {
            you.controls(static(PlayersCantLoseLife()))
            you.resolves(damageSpell(3), you)
            you.life shouldBe 20
            opponent.controls(static(PlayersCantPayLifeForCosts()))
            val greedy = opponent.controls(artifact { activatedAbility { cost = Costs.PayLife(1); effect = gainLife() } })
            illegal { opponent.activates(greedy) }
        }
        fact("players can't get counters") {
            you.controls(static(PlayersCantGetCounters()))
            you.does(Effects.GetEnergy(2))
            you.counters(CounterType.ENERGY) shouldBe 0
        }
    }

    section("Casting, playing and activating") {
        fact("some players can't cast, play lands, activate or search") {
            you.controls(static(PlayersCantCastSpells(spellFilter = creatures)))
            illegal { opponent.casts(creature(1, 1, Keyword.FLASH)) }
            you.controls(static(PlayersCantPlayLands()))
            illegal { you.plays(you.holds(land())) }
            you.controls(static(PlayersCantActivateAbilities()))
            val rock = opponent.controls(artifact { activatedAbility { cost = Costs.Free; effect = gainLife() } })
            illegal { opponent.activates(rock) }
            you.controls(static(PlayersCantSearchLibraries()))
            val watcher = you.controls(enchantment { countsEach(Triggers.anyPlayer.searchesLibrary()) })
            opponent.does(Patterns.Library.searchLibrary(Filter.Land))
            decision shouldBe null
            watcher.onBattlefield shouldBe true
            you.counters(CounterType.ENERGY) shouldBe 0
        }
        fact("abilities of some permanents can't be activated") {
            val rock = you.controls(artifact { activatedAbility { cost = Costs.Free; effect = gainLife() } })
            opponent.controls(static(PreventActivatedAbilities(Filter.Artifact)))
            illegal { you.activates(rock) }
            val cycler = you.holds(creature(1, 1) { keywordAbility(KeywordAbility.cycling("{0}")) })
            opponent.controls(static(PreventCycling))
            illegal { you.takes { CycleCard(it, cycler.id) } }
        }
        fact("one spell each turn, or none sharing a color with the last") {
            you.controls(static(CantCastSpellsSharingColorWithLastCast))
            you.casts(spell(gainLife(), "{R}"))
            illegal { you.casts(spell(gainLife(), "{R}")) }
            you.casts(spell(gainLife(), "{G}"))
            you.controls(static(RestrictSpellsCastPerTurn(2)))
            illegal { you.casts(spell(gainLife(), "{B}")) }
        }
        rule("121.2", "one card drawn each turn") {
            you.controls(static(RestrictCardsDrawnPerTurn()))
            opponent.does(Effects.DrawCards(3))
            opponent.hand.size shouldBe 1
        }
        rule("305.2", "additional land drops") {
            you.controls(static(GrantAdditionalLandDrop()))
            repeat(2) { you.plays(you.holds(land())) }
            illegal { you.plays(you.holds(land())) }
        }
        rule("305.2", "an additional land drop only while something is true") {
            you.controls(enchantment { staticAbility { condition = Conditions.YouControl(Filter.Artifact); ability = GrantAdditionalLandDrop() } })
            you.plays(you.holds(land()))
            illegal { you.plays(you.holds(land())) }
            you.controls(artifact())
            you.plays(you.holds(land()))
        }
        fact("a grant against countering follows the current controller") {
            val source = opponent.controls(static(GrantCantBeCountered(creatures.youControl())))
            opponent.does(source, you) { it, recipient -> Effects.GiveControl(it, recipient) }
            val spell = you.casts(bear)
            opponent.resolves(counterSpell, spell)
            spell.onBattlefield shouldBe true
        }
        fact("spells that can't be countered") {
            you.controls(static(GrantCantBeCountered(creatures)))
            val spell = you.casts(bear)
            opponent.resolves(counterSpell, spell)
            spell.onBattlefield shouldBe true
        }
        fact("opponents can't make you discard or sacrifice") {
            you.controls(static(OpponentsCantCauseYouTo(CompelledAction.entries.toSet())))
            val (card, creature) = you.holds(land()) to you.controls(bear)
            opponent.does(you) { Effects.Discard(1, it) }
            opponent.does(you) { Effects.Sacrifice(creatures, 1, it) }
            listOf(card.zone, creature.zone) shouldBe listOf(Zone.HAND, Zone.BATTLEFIELD)
        }
        rule("101.2", "opponents can't offer you a sacrifice, nor one that can't be sacrificed", players = 3) {
            val offer = Effects.AnyPlayerMayPay(Costs.pay.Sacrifice(creatures), consequence = gainLife())
            you.controls(static(OpponentsCantCauseYouTo(setOf(CompelledAction.SACRIFICE))))
            you.controls(bear)
            opponent.controls(creature(1, 1) { staticAbility { ability = CantBeSacrificed(Group.source()) } })
            val spare = seats[2].controls(bear)
            opponent.does(offer)
            decision!!.playerId shouldBe seats[2].id
            choose()
            decision shouldBe null
            you.does(offer)
            decision!!.playerId shouldBe you.id
            choose()
            decision!!.playerId shouldBe seats[2].id
            choose(spare)
            (spare.zone to you.life) shouldBe (Zone.GRAVEYARD to 21)
        }
        rule("101.3", "a player who can't be made to discard then \"can't\", for an effect that asks") {
            you.controls(static(OpponentsCantCauseYouTo(setOf(CompelledAction.DISCARD))))
            val discardOrGain = instant {
                val player = target(Targets.Player)
                effect = Effects.Pipeline {
                    val discarded = chooseExactly(1, from = gather(Zone.HAND, player.asPlayer), chooser = Chooser.TargetPlayer)
                    discard(discarded, player.asPlayer)
                    run(Effects.If(Conditions.Not(whenMatches(discarded)), gainLife()))
                }
            }
            val card = you.holds(land())
            opponent.resolves(discardOrGain, you)
            (card.zone to opponent.life) shouldBe (Zone.HAND to 21)
            you.resolves(discardOrGain, you)
            (card.zone to you.life) shouldBe (Zone.GRAVEYARD to 20)
        }
        fact("declining a payment in a player loop preserves the opponent who demanded the sacrifice") {
            you.controls(static(OpponentsCantCauseYouTo(setOf(CompelledAction.SACRIFICE))))
            val victim = you.controls(bear)
            opponent.does(Effects.ForEachPlayer(Player.EachOpponent, Effects.PayOrSuffer(
                cost = Costs.pay.PayLife(1),
                suffer = Effects.Sacrifice(creatures, target = EffectTarget.Controller)
            )))
            no()
            victim.onBattlefield shouldBe true
            you.life shouldBe 20
        }
        fact("unlocking a door costs less") {
            you.controls(static(ModifySpecialActionCost(SpecialActionKind.UNLOCK_DOOR, CostModification.ReduceGeneric(1))))
            val room = you.resolves(card("Shed // Cellar") {
                layout = CardLayout.SPLIT
                face("Shed") { manaCost = "{1}"; typeLine = "Enchantment — Room" }
                face("Cellar") { manaCost = "{3}"; typeLine = "Enchantment — Room" }
            }, paying = "{1}") { copy(faceIndex = 0) }
            you.takes("{2}") { UnlockRoomDoor(it, room.id, RoomFaceId("Cellar"), PaymentStrategy.FromPool) }
        }
        fact("opponents can cast spells only when they could cast a sorcery") {
            you.controls(static(PlayersCantCastSpells(Player.EachOpponent, condition = Conditions.Not(Conditions.CouldCastSorcery), conditionFromCaster = true)))
            illegal { opponent.casts(spell(gainLife())) }
            advanceTo(Step.PRECOMBAT_MAIN, whose = opponent)
            opponent.casts(spell(gainLife()))
            illegal { opponent.casts(spell(gainLife())) }
            you.casts(spell(gainLife()))
        }
        fact("only the opponent who attacked you can't cast spells", players = 3) {
            you.controls(static(PlayersCantCastSpells(Player.EachOpponent,
                condition = Conditions.PlayerAttackedPlayer(attacker = Player.Candidate, defender = Player.You))))
            advanceTo(Step.PRECOMBAT_MAIN, thirdPlayer)
            thirdPlayer.casts(instant { effect = gainLife() })
            resolve()
            attack(thirdPlayer.controls(creature(1, 1)), defender = you)
            illegal { thirdPlayer.casts(instant { effect = gainLife() }) }
            opponent.casts(instant { effect = gainLife() })
        }
        fact("opponents can cast spells from their hands only") {
            you.controls(static(PlayersCantCastSpells(Player.EachOpponent, fromZones = PlayersCantCastSpells.OUTSIDE_HAND)))
            val buried = opponent.hasInGraveyard(spell(gainLife()))
            opponent.controls(static(MayCastFromGraveyard(Filter.Any)))
            illegal { opponent.casts(buried) }
            opponent.casts(spell(gainLife()))
        }
    }

    section("Hidden and revealed") {
        rule("400.2", "a hand is hidden from opponents, unless its owner plays with it revealed") {
            val (mine, theirs) = you.holds(land()) to opponent.holds(land())
            listOf(you.sees(mine), opponent.sees(mine), you.sees(theirs)) shouldBe listOf(true, false, false)
            val telepathy = you.controls(static(OpponentsPlayWithHandsRevealed))
            listOf(opponent.sees(mine), you.sees(theirs)) shouldBe listOf(false, true)
            you.does(telepathy) { Effects.Destroy(it) }
            val self = you.controls(static(PlayWithHandRevealed))
            listOf(opponent.sees(mine), you.sees(theirs)) shouldBe listOf(true, false)
            you.does(self) { Effects.Destroy(it) }
            you.controls(static(PlayersPlayWithHandsRevealed))
            listOf(opponent.sees(mine), you.sees(theirs)) shouldBe listOf(true, true)
        }
        rule("401.2", "nobody sees the top card of a library, unless something says so") {
            val top = you.hasOnTopOfLibrary(creature(1, 1))
            you.sees(top) shouldBe false
            val mirri = you.controls(static(LookAtTopOfLibrary()))
            listOf(you.sees(top), opponent.sees(top)) shouldBe listOf(true, false)
            you.does(mirri) { Effects.Destroy(it) }
            val courser = you.controls(static(RevealTopOfLibrary))
            opponent.sees(top) shouldBe true
            you.does(courser) { Effects.Destroy(it) }
            opponent.sees(top) shouldBe false
            opponent.controls(static(PlayersRevealTopOfLibrary))
            opponent.sees(top) shouldBe true
        }
        fact("each card drawn off a public top is revealed even during a single spell") {
            you.controls(static(LookAtTopOfLibrary()))
            you.hasOnTopOfLibrary(creature(2, 2))
            you.does(Effects.DrawCards(1))
            driver.events.filterIsInstance<CardsRevealedEvent>() shouldBe emptyList()
            opponent.controls(static(PlayersRevealTopOfLibrary))
            val second = you.hasOnTopOfLibrary(land())
            val first = you.hasOnTopOfLibrary(creature(1, 1))
            you.does(Effects.DrawCards(2))
            val reveals = driver.events.filterIsInstance<CardsRevealedEvent>()
            reveals.flatMap { it.cardIds } shouldBe listOf(first.id, second.id)
            reveals.map { Triple(it.revealToSelf, it.fromZone, it.toZone) }.toSet() shouldBe setOf(Triple(false, Zone.LIBRARY, Zone.HAND))
        }
        rule("708.5", "only its controller may look at a face-down creature, unless something says so") {
            val giant = opponent.controls(creature(5, 5))
            opponent.does(giant) { Effects.TurnFaceDown(it) }
            listOf(opponent.sees(giant), you.sees(giant)) shouldBe listOf(true, false)
            you.controls(static(LookAtFaceDownCreatures))
            you.sees(giant) shouldBe true
        }
        fact("the first card drawn each turn") {
            you.controls(static(RevealFirstDrawEachTurn()))
            you.does(Effects.DrawCards(2))
            driver.events.filterIsInstance<CardRevealedFromDrawEvent>().map { it.cardEntityId } shouldBe listOf(you.hand.first().id)
        }
        fact("each card the chosen opponent draws", players = 3) {
            val trap = you.casts(enchantment {
                replacementEffect(EntersWithChoice(ChoiceType.OPPONENT))
                staticAbility { ability = RevealChosenOpponentDraws }
                countsEach(Triggers.chosenOpponent.revealsDraw(Filter.Land))
            })
            resolveTop()
            chooseOption("Player 3")
            trap.onBattlefield shouldBe true
            for (seat in listOf(opponent, thirdPlayer)) {
                seat.hasOnTopOfLibrary(land())
                seat.hasOnTopOfLibrary(artifact())
                seat.hasOnTopOfLibrary(land())
                seat.does(Effects.DrawCards(3))
            }
            driver.events.filterIsInstance<CardRevealedFromDrawEvent>().size shouldBe 3
            you.counters(CounterType.ENERGY) shouldBe 2
        }
        fact("cards from the top of the library, played") {
            you.controls(static(PlayFromTopOfLibrary))
            you.casts(you.hasOnTopOfLibrary(spell(gainLife())))
            resolve()
            you.life shouldBe 21
        }
        fact("the first card you draw each of your turns, if you like") {
            you.controls(enchantment { staticAbility { ability = RevealFirstDrawEachTurn(yourTurnsOnly = true) }; countsEach(Triggers.you.revealsFirstDraw(Filter.Land)) })
            opponent.controls(enchantment { staticAbility { ability = RevealFirstDrawEachTurn(optional = true) }; countsEach(Triggers.you.revealsFirstDraw(Filter.Land)) })
            you.does(Effects.DrawCards(2))
            you.counters(CounterType.ENERGY) shouldBe 1
            opponent.does(Effects.DrawCards(1))
            yes()
            resolve()
            opponent.counters(CounterType.ENERGY) shouldBe 1
            advanceTo(Step.UPKEEP, whose = opponent)
            you.does(Effects.DrawCards(1))
            you.counters(CounterType.ENERGY) shouldBe 1
        }
    }

    section("Hand size") {
        rule("402.2", "none, larger, smaller or set to a number") {
            repeat(9) { you.holds(land()) }
            val reliquary = you.controls(static(NoMaximumHandSize()))
            advanceTo(Step.UPKEEP, opponent)
            you.hand.size shouldBe 9
            you.does(reliquary) { Effects.Destroy(it) }
            you.controls(static(ModifyMaximumHandSize(amount = Amount.Fixed(1))))
            advanceTo(Step.CLEANUP, you)
            pending<SelectCardsDecision>().minSelections shouldBe you.hand.size - 8
        }
        rule("402.2", "set to a number") {
            repeat(5) { you.holds(land()) }
            you.controls(static(SetMaximumHandSize(amount = Amount.Fixed(2))))
            advanceTo(Step.CLEANUP)
            pending<SelectCardsDecision>().minSelections shouldBe 3
        }
    }

    section("The turn") {
        rule("614.10", "a step skipped") {
            you.controls(static(SkipStepOrPhase(TurnPart.DRAW_STEP, Player.EachOpponent)))
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            opponent.hand shouldBe emptyList()
        }
        rule("502.3", "untapping during other players' untap steps") {
            val (creature, rock) = you.controls(bear, tapped = true) to you.controls(artifact(), tapped = true)
            you.controls(static(UntapFilteredDuringOtherUntapSteps(creatures)))
            advanceTo(Step.UPKEEP, opponent)
            listOf(creature, rock).map { it.isTapped } shouldBe listOf(false, true)
            you.controls(static(UntapDuringOtherUntapSteps()))
            advanceTo(Step.UPKEEP, you)
            you.does(rock) { Effects.Tap(it) }
            advanceTo(Step.UPKEEP, opponent)
            rock.isTapped shouldBe false
        }
        rule("502.3", "untapping only those of some types, colors or subtypes then") {
            val filters = listOf(
                Filter.CreatureOrLand to listOf(true, true, true, false),
                Filter.Creature.withAnyColor(Color.GREEN, Color.BLUE) to listOf(true, false, false, false),
                Filter.Creature.withSubtype("Archer") to listOf(false, true, false, false),
            )
            val before = state
            for ((filter, untaps) in filters) {
                driver.replaceState(before)
                you.controls(static(UntapFilteredDuringOtherUntapSteps(filter)))
                val things = listOf(
                    creature(1, 1, cost = "{G}"), creature(1, 1, cost = "{R}", type = "Creature — Elf Archer"), land(), artifact(),
                ).map { you.controls(it, tapped = true) }
                advanceTo(Step.UPKEEP, opponent)
                things.map { !it.isTapped } shouldBe untaps
            }
        }
        rule("502.3", "untapping only itself then") {
            val (itself, other) = you.controls(static(UntapSelfDuringOtherUntapSteps), tapped = true) to you.controls(bear, tapped = true)
            advanceTo(Step.UPKEEP, opponent)
            listOf(itself, other).map { it.isTapped } shouldBe listOf(false, true)
        }
        rule("502.3", "only so many untap, or counters come off instead") {
            val rocks = List(2) { you.controls(artifact(), tapped = true) }
            val hulk = you.controls(land { staticAbility { ability = ReplaceUntapWithCounterRemoval(CounterType.CHARGE) } }, tapped = true)
                .withCounters(CounterType.CHARGE, 1)
            opponent.controls(static(UntapLimitPerStep(Filter.Artifact, 1)))
            advanceTo(Step.UPKEEP, opponent)
            repeat(20) { if (decision == null && !(activePlayer == you && step == Step.UPKEEP)) pass() }
            choose(rocks[0]) // the one that stays tapped
            rocks.map { it.isTapped } shouldBe listOf(true, false)
            hulk.isTapped shouldBe true
            hulk.counters(CounterType.CHARGE) shouldBe 0
        }
        fact("a permanent with several types can untap when one of them is chosen") {
            val construct = you.controls(creature(2, 2, type = "Artifact Creature — Construct"), tapped = true)
            val rock = you.controls(artifact(), tapped = true)
            advanceTo(Step.UPKEEP, opponent)
            opponent.controls(static(UntapLimitPerStep(Filter.Permanent, 0,
                exceptChosenType = listOf(CardType.ARTIFACT, CardType.CREATURE, CardType.LAND))))
            advanceToDecision()
            chooseOption("Creature")
            construct.isTapped shouldBe false
            rock.isTapped shouldBe true
        }
        fact("no type is asked for when nothing is tapped, and the question names its source") {
            val lock = opponent.controls(static(UntapLimitPerStep(Filter.Permanent, 0,
                exceptChosenType = listOf(CardType.ARTIFACT, CardType.CREATURE, CardType.LAND))))
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            advanceTo(Step.PRECOMBAT_MAIN, you)
            you.controls(artifact(), tapped = true)
            advanceTo(Step.UPKEEP, opponent)
            advanceToDecision()
            decision!!.context.sourceId shouldBe lock.id
        }
        fact("an untap type choice applies before numeric caps") {
            val rocks = List(2) { you.controls(artifact(), tapped = true) }
            val field = you.controls(land(), tapped = true)
            opponent.controls(static(UntapLimitPerStep(Filter.Permanent, 0, players = Player.EachOpponent,
                exceptChosenType = listOf(CardType.ARTIFACT, CardType.CREATURE, CardType.LAND))))
            opponent.controls(static(UntapLimitPerStep(Filter.Artifact, 1)))
            advanceTo(Step.UPKEEP, opponent)
            repeat(20) { if (decision == null && !(activePlayer == you && step == Step.UPKEEP)) pass() }
            chooseOption("Artifact")
            choose(rocks[0])
            rocks.map { it.isTapped } shouldBe listOf(true, false)
            field.isTapped shouldBe true
        }
        fact("drawing during other draw steps") {
            you.controls(static(DrawDuringOtherDrawSteps()))
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            you.hand.size shouldBe 1
        }
    }

    section("Mana") {
        fun Game.forest() = you.controls(land("Basic Land — Forest"))
        fact("more of it") {
            you.controls(static(AdditionalManaOnSourceTap(Filter.Land, Color.RED)))
            you.activates(forest())
            listOf(you.pool.green, you.pool.red) shouldBe listOf(1, 1)
            you.controls(static(MultiplyManaOnSourceTap(Filter.Land, 2)))
            you.activates(forest())
            you.pool.green shouldBe 3
        }
        fact("from an enchanted land, extra or in another color") {
            val one = forest()
            you.resolves(aura(enchants = TargetFilter.Land) { staticAbility { ability = AdditionalManaOnTap(Color.BLUE, Amount.Fixed(1)) } }, one)
            you.activates(one)
            listOf(you.pool.green, you.pool.blue) shouldBe listOf(1, 1)
            val other = forest()
            you.resolves(aura(enchants = TargetFilter.Land) { staticAbility { ability = OverrideEnchantedLandManaColor(Color.WHITE) } }, other)
            you.activates(other)
            listOf(you.pool.green, you.pool.white) shouldBe listOf(1, 1)
        }
        fact("one mana of the chosen color replaces a land's entire output") {
            you.does(Effects.GrantStaticAbility(
                ReplaceLandManaColor(Filter.Land.youControl(), singleMana = true),
                EffectTarget.Controller, gainsAbility = false,
            ))
            val double = you.controls(land { activatedAbility {
                cost = Costs.Tap
                manaAbility = true
                effect = Effects.AddMana(Color.RED, 2)
            } })
            you.canCast(you.holds(creature(1, 1, cost = "{U}"))) shouldBe true
            you.canCast(you.holds(creature(1, 1, cost = "{U}{U}"))) shouldBe false
            you.activates(double)
            chooseColor(Color.GREEN)
            you.floatingMana shouldBe 1
            you.pool.green shouldBe 1
        }
        fact("a single replacement mana replaces the whole event, even for the same color") {
            opponent.controls(static(ReplaceLandManaColor(Filter.Land, ManaSymbol.B, singleMana = true)))
            val double = you.controls(land { activatedAbility {
                cost = Costs.Tap
                manaAbility = true
                effect = Effects.AddMana(Color.BLACK, 2)
            } })
            val mixed = you.controls(land { activatedAbility {
                cost = Costs.Tap
                manaAbility = true
                effect = Effects.AddMana(Color.RED) then Effects.AddMana(Color.GREEN)
            } })
            you.activates(double)
            you.pool.black shouldBe 1
            you.activates(mixed)
            you.pool.black shouldBe 2
            you.floatingMana shouldBe 2
        }
        fact("a single replacement mana caps an amount that reads the chosen color") {
            opponent.controls(static(ReplaceLandManaColor(Filter.Land, ManaSymbol.B, singleMana = true)))
            you.controls(creature(1, 1, cost = "{G}{G}{G}"))
            val shrine = you.controls(land { activatedAbility {
                cost = Costs.Tap
                manaAbility = true
                effect = Effects.AddManaOfChoice(ManaColorSet.AnyColor, Amount.DevotionTo(emptyList(), ofChosenColor = true))
            } })
            you.canCast(you.holds(creature(1, 1, cost = "{B}"))) shouldBe true
            you.canCast(you.holds(creature(1, 1, cost = "{B}{B}"))) shouldBe false
            you.activates(shrine)
            if (decision != null) chooseColor(Color.GREEN)
            listOf(you.pool.black, you.floatingMana) shouldBe listOf(1, 1)
        }
        fact("of another color, or less of it") {
            val tower = you.controls(land { activatedAbility { cost = Costs.Tap; manaAbility = true; effect = Effects.AddColorlessMana(3) } })
            val damping = opponent.controls(static(DampLandManaProduction))
            you.activates(tower)
            you.floatingMana shouldBe 1
            you.does(damping) { Effects.Destroy(it) }
            you.controls(static(ReplaceLandManaColor(Filter.Land, ManaSymbol.B)))
            you.activates(forest())
            you.pool.black shouldBe 1
        }
        rule("106.12", "less of it from a creature that is a land, but only when it is tapped for it") {
            val elf = you.controls(creature(1, 1) {
                activatedAbility { cost = Costs.Tap; manaAbility = true; effect = Effects.AddMana(Color.GREEN, 2) }
                activatedAbility { cost = Costs.PayLife(1); manaAbility = true; effect = Effects.AddMana(Color.GREEN, 2) }
            })
            you.controls(static(DampLandManaProduction))
            you.controls(static(GrantCardType("LAND", Group(creatures))))
            you.activates(elf)
            listOf(you.pool.green, you.pool.colorless) shouldBe listOf(0, 1)
            you.activates(elf, index = 1)
            listOf(you.pool.green, you.pool.colorless) shouldBe listOf(2, 1)
        }
        fact("kept from step to step, one color or all, or turned into another") {
            val omnath = you.controls(static(RetainUnspentColoredMana(Color.GREEN)))
            you.addMana("{G}{R}")
            opponent.addMana("{G}")
            advanceTo(Step.BEGIN_COMBAT)
            listOf(you.pool.green, you.pool.red, opponent.pool.green) shouldBe listOf(1, 0, 0)
            you.does(omnath) { Effects.Destroy(it) }
            val ozai = you.controls(static(ConvertEmptyingMana(Color.RED)))
            advanceTo(Step.POSTCOMBAT_MAIN)
            listOf(you.pool.green, you.pool.red) shouldBe listOf(0, 1)
            you.does(ozai) { Effects.Destroy(it) }
            you.controls(static(PreventManaPoolEmptying))
            advanceTo(Step.END)
            you.floatingMana shouldBe 1
        }
        fact("spent as though it were something else") {
            you.controls(static(SpendAnyManaTypeForSpells(creatures)))
            you.resolves(creature(1, 1, cost = "{G}"), paying = "{R}")
            illegal { you.casts(spell(gainLife(), "{G}"), paying = "{R}") }
            you.controls(static(SpendManaAsColor(Color.RED, Color.GREEN)))
            you.resolves(spell(gainLife(), "{G}"), paying = "{R}")
            val rock = you.controls(artifact { activatedAbility { cost = Costs.Mana("{B}"); effect = gainLife() } })
            you.controls(static(SpendAnyManaTypeForActivatedAbilities(Group(Filter.Artifact))))
            you.activates(rock, paying = "{W}")
        }
        rule("107.4f", "or not at all: 2 life for a colored symbol") {
            you.controls(static(PayLifeForColoredMana(Color.BLACK)))
            you.casts(spell(Effects.DrawCards(1), "{1}{B}"), paying = "{1}") {
                copy(paymentStrategy = PaymentStrategy.Explicit(emptyList(), phyrexianLifePayments = listOf(Color.BLACK)))
            }
            you.life shouldBe 18
        }
        rule("112.2", "give keywords to the spells you cast, not to those cast from a card you own") {
            val bolt = opponent.hasInExile(damageSpell(3))
            listOf(you, opponent).forEach { it.controls(static(GrantKeywordToOwnSpells(Keyword.LIFELINK, Filter.InstantOrSorcery))) }
            you.does(bolt) { Effects.Pipeline { run(Effects.GrantMayPlayFromExile(gather(CardSource.ChosenTargets))) } }
            you.resolves(bolt, opponent, paying = "")
            (you.life to opponent.life) shouldBe (23 to 17)
        }
        rule("609.4b", "spend mana as any color only on someone else's spell or a borrowed permanent") {
            you.controls(static(SpendManaAsColor(null, null, unownedOnly = true)))
            val rock = artifact("{G}") {
                activatedAbility { cost = Costs.Mana("{U}"); effect = gainLife() }
                activatedAbility { cost = Costs.Mana("{C}"); effect = gainLife() }
            }
            val borrowed = opponent.hasInExile(rock)
            you.does(borrowed) {
                Effects.Pipeline { run(Effects.GrantMayPlayFromExile(gather(CardSource.ChosenTargets))) }
            }
            you.resolves(borrowed, paying = "{C}")
            you.activates(borrowed, paying = "{R}")
            resolve()
            you.life shouldBe 21
            illegal { you.activates(borrowed, index = 1, paying = "{R}") }
            illegal { you.casts(rock, paying = "{R}") }
            val own = you.controls(rock)
            illegal { you.activates(own, paying = "{R}") }
        }
        fact("mana abilities that cost life") {
            val forest = you.controls(land("Basic Land — Forest"))
            opponent.controls(static(ManaAbilitiesCostAdditionalLife(1, Group(Filter.Land))))
            you.activates(forest)
            you.life shouldBe 19
        }
        fact("devotion") {
            you.controls(creature(1, 1, cost = "{B}{B}"))
            you.controls(static(ModifyDevotion(1)))
            count(DynamicAmounts.devotionTo(Color.BLACK)) shouldBe 3
        }
        fact("extra mana for the land's controller, whoever's enchantment it is") {
            opponent.controls(static(AdditionalManaOnSourceTap(Filter.Land, Color.RED, recipient = BonusManaRecipient.PERMANENT_CONTROLLER)))
            you.activates(forest())
            listOf(you.pool.green, you.pool.red, opponent.floatingMana) shouldBe listOf(1, 1, 0)
        }
    }

    section("Luck") {
        rule("705.1", "the coin always lands your way") {
            you.controls(static(WinCoinFlips()))
            repeat(5) { you.does(Effects.FlipCoin(wonEffect = gainLife())) }
            you.life shouldBe 25
        }
        rule("705.3", "the first coin you flip each turn comes up heads") {
            you.controls(static(WinCoinFlips(firstFlipEachTurn = true)))
            you.does(Effects.FlipCoin(wonEffect = gainLife(), lostEffect = Effects.LoseLife(1, EffectTarget.Controller)))
            you.life shouldBe 21
        }
    }
})
