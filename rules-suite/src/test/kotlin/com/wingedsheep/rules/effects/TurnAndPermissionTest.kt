package com.wingedsheep.rules.effects

import com.wingedsheep.engine.core.*
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.engine.mechanics.combat.CombatDeclarationControl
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

/** Extra, skipped and stolen turns, phases and steps, and what a player may or may not do for a while. */
class TurnAndPermissionTest : RulesTest({

    val creatures = Filter.Creature

    /** The steps gone through from here to the next turn. */
    fun Game.stepsLeft(): List<Step> {
        val whose = activePlayer
        val seen = mutableListOf(step)
        while (true) {
            if (state.pendingDecision == null && stackSize > 0) resolve()
            pass()
            if (activePlayer != whose) return seen
            if (seen.last() != step) seen += step
        }
    }

    section("More of the turn") {
        rule("500.9", "additional upkeep and end steps") {
            you.does(Effects.AddAdditionalUpkeepSteps(1))
            stepsLeft().count { it == Step.UPKEEP } shouldBe 1
            you.controls(enchantment {
                triggeredAbility { trigger = Triggers.anyPlayer.beginningOf(Step.END); effect = gainLife() }
            })
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            advanceTo(Step.END)
            you.does(Effects.AddAdditionalEndSteps(1))
            advanceTo(Step.UPKEEP)
            you.life shouldBe 22
        }
        rule("500.8", "several additional phases, the newest first") {
            advanceTo(Step.POSTCOMBAT_MAIN)
            you.does(Effects.AddMainPhase)
            repeat(2) { you.does(Effects.AddCombatPhase) }
            stepsLeft().filter { it == Step.BEGIN_COMBAT || it == Step.POSTCOMBAT_MAIN } shouldBe
                listOf(Step.POSTCOMBAT_MAIN, Step.BEGIN_COMBAT, Step.BEGIN_COMBAT, Step.POSTCOMBAT_MAIN)
        }
        rule("500.8", "an extra combat anchored to the first combat waits for it, then the anchor expires") {
            val extra = Effects.AddCombatPhaseAfter(ExtraPhaseAnchor.FirstCombat, Effects.GainLife(3))
            you.does(extra)
            advanceTo(Step.BEGIN_COMBAT)
            resolve()
            you.life shouldBe 20
            advanceTo(Step.END_COMBAT)
            advanceTo(Step.BEGIN_COMBAT)
            resolve()
            you.life shouldBe 23
            you.does(extra)
            stepsLeft().count { it == Step.BEGIN_COMBAT } shouldBe 1
        }
        rule("500.8", "an additional main phase after combat") {
            you.does(Effects.AddMainPhaseAfter(ExtraPhaseAnchor.MainPhaseOfTurn(1)))
            stepsLeft().count { it == Step.POSTCOMBAT_MAIN } shouldBe 2
        }
        rule("500.8", "an additional beginning phase") {
            val land = you.controls(land("Basic Land — Forest"), tapped = true)
            you.does(AddBeginningPhaseEffect)
            advanceTo(Step.DRAW)
            activePlayer shouldBe you
            land.isTapped shouldBe false
        }
        fact("the turn order reversed", players = 3) {
            you.does(Effects.ReverseTurnOrder)
            advanceToNextTurn()
            activePlayer shouldBe thirdPlayer
            advanceToNextTurn()
            activePlayer shouldBe opponent
        }
    }

    section("Less of it") {
        rule("725.1", "ending the turn exiles the stack and skips to cleanup") {
            val bear = you.controls(creature(2, 2))
            you.does(bear) { Effects.ModifyStats(2, 2, it) }
            val waiting = you.casts(spell(gainLife()))
            you.resolves(spell(Effects.EndTheTurn))
            waiting.zone shouldBe Zone.EXILE
            you.life shouldBe 20
            bear.stats shouldBe (2 to 2)
        }
        rule("614.10", "skipping a step, a combat phase or a whole turn") {
            you.does(opponent) { Effects.SkipCombatPhases(it) }
            you.does(opponent) { Effects.SkipNextStepOrPhase(TurnPart.DRAW_STEP, it) }
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            opponent.hand shouldBe emptyList()
            stepsLeft() shouldNotContain Step.DECLARE_ATTACKERS
            advanceTo(Step.PRECOMBAT_MAIN, you)
            you.does(opponent) { Effects.SkipNextTurn(it) }
            advanceTo(Step.END)
            advanceTo(Step.UPKEEP)
            activePlayer shouldBe you
        }
        fact("permanents that don't untap") {
            val bear = opponent.controls(creature(1, 1), tapped = true)
            you.does(opponent) { Effects.SkipUntap(it) }
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            bear.isTapped shouldBe true
        }
        rule("724.1", "controlling another player's next turn") {
            you.does(opponent) { Effects.HijackNextTurn(it) }
            val bear = opponent.controls(creature(1, 1))
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            CombatDeclarationControl.inputActorFor(state, opponent.id) shouldBe you.id
            advanceTo(Step.BEGIN_COMBAT)
            bear.onBattlefield shouldBe true
        }
        rule("725.2", "the combat phase ended, with everything on the stack exiled") {
            val bear = you.controls(creature(2, 2))
            attack(bear)
            val bolt = opponent.casts(damageSpell(1), you)
            you.casts(instant { effect = Effects.EndCombatPhase })
            resolveTop()
            step shouldBe Step.POSTCOMBAT_MAIN
            bolt.zone shouldBe Zone.EXILE
            (you.life to opponent.life) shouldBe (20 to 20)
        }
        rule("614.10a", "the next draw step, then the one after that") {
            repeat(2) { you.does(opponent) { Effects.SkipNextStepOrPhase(TurnPart.DRAW_STEP, it) } }
            val drawn = List(3) {
                advanceTo(Step.PRECOMBAT_MAIN, opponent)
                opponent.hand.size.also { advanceToNextTurn() }
            }
            drawn shouldBe listOf(0, 0, 1)
        }
        rule("614.10a", "the next combat phase, then the one after that") {
            repeat(2) { you.does(you) { Effects.SkipNextStepOrPhase(TurnPart.COMBAT_PHASE, it) } }
            repeat(2) { you.does(Effects.AddCombatPhase) }
            val bear = you.controls(creature(2, 2))
            advanceTo(Step.DECLARE_ATTACKERS)
            attack(bear)
            combatDamage()
            opponent.life shouldBe 18
            advanceToNextTurn()
            activePlayer shouldBe opponent
        }
        rule("614.10", "skipping only the next combat this turn leaves a second combat intact") {
            you.does(Effects.AddCombatPhaseWithBeginningTrigger(gainLife()))
            opponent.does(you) { Effects.SkipNextStepOrPhaseThisTurn(TurnPart.COMBAT_PHASE, it) }
            stepsLeft().count { it == Step.BEGIN_COMBAT } shouldBe 1
            you.life shouldBe 20
        }
        rule("614.10", "a pending skip this turn leaves the current combat and later turns intact") {
            advanceTo(Step.BEGIN_COMBAT)
            opponent.does(you) { Effects.SkipNextStepOrPhaseThisTurn(TurnPart.COMBAT_PHASE, it) }
            you.does(opponent) { Effects.SkipNextStepOrPhaseThisTurn(TurnPart.COMBAT_PHASE, it) }
            stepsLeft() shouldContain Step.DECLARE_ATTACKERS
            stepsLeft() shouldContain Step.BEGIN_COMBAT
            stepsLeft() shouldContain Step.BEGIN_COMBAT
        }
        rule("614.10a", "two skips this turn leave only the third combat") {
            repeat(2) { you.does(Effects.AddCombatPhase) }
            repeat(2) { you.does(Effects.SkipNextStepOrPhaseThisTurn(TurnPart.COMBAT_PHASE)) }
            stepsLeft().count { it == Step.BEGIN_COMBAT } shouldBe 1
        }
        rule("614.10", "an added combat phase that is skipped does nothing at its beginning") {
            you.does(Effects.AddCombatPhaseWithBeginningTrigger(gainLife()))
            you.does(you) { Effects.SkipCombatPhases(it) }
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            you.life shouldBe 20
        }
    }

    section("What a player can't do") {
        fact("cast some or all spells, or cast them from elsewhere") {
            val bear = you.holds(creature(1, 1))
            val memory = you.hasInGraveyard(instant(text = { keywordAbility(KeywordAbility.flashback("{0}")) }) { effect = gainLife() })
            you.canCast(memory) shouldBe true
            you.does(you) { Effects.CantCastSpellsFromNonHandZones(it) }
            you.canCast(memory) shouldBe false
            you.does(you) { Effects.CantCastSpells(it, spellFilter = creatures) }
            illegal { you.casts(bear) }
            you.casts(spell(gainLife()))
        }
        rule("305.2", "play lands") {
            val (one, two) = List(2) { you.holds(land()) }
            you.does(Effects.PlayAdditionalLands(1))
            you.plays(one)
            you.plays(two)
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            val theirs = opponent.holds(land())
            opponent.does(Effects.CantPlayLandsThisTurn())
            illegal { opponent.plays(theirs) }
            advanceTo(Step.PRECOMBAT_MAIN, you)
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            opponent.plays(theirs)
        }
        fact("a chosen name stops land plays and casts for everyone until your next turn") {
            val named = land()
            val ours = you.holds(named)
            val theirs = opponent.holds(named)
            val other = you.holds(land())
            val bear = you.holds(creature(1, 1))
            fun prohibit(card: Obj) {
                you.does(Effects.Pipeline {
                    val name = chooseCardName(prompt = "Name a card")
                    run(Effects.CantPlayCards(
                        EffectTarget.PlayerRef(Player.Each), Duration.UntilYourNextTurn, Filter.Any.namedFromVariable(name)
                    ))
                })
                chooseOption(card.name!!)
            }
            prohibit(ours)
            prohibit(bear)
            illegal { you.casts(bear) }
            illegal { you.plays(ours) }
            you.legalActions.filterIsInstance<PlayLand>().map { it.cardId } shouldBe listOf(other.id)
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            illegal { opponent.plays(theirs) }
            opponent.plays(opponent.holds(land()))
            advanceTo(Step.PRECOMBAT_MAIN, you)
            you.plays(ours)
            you.casts(bear)
        }
        fact("a face-up play from hidden exile is checked by its proposed name") {
            val land = you.hasInExile(land())
            val spell = you.hasInExile(sorcery { effect = gainLife() })
            for (card in listOf(land, spell)) {
                you.does(card) { Effects.Pipeline { run(Effects.GrantMayPlayFromExile(gather(CardSource.ChosenTargets))) } }
                driver.addComponent(card.id, FaceDownComponent)
            }
            you.canCast(spell) shouldBe true
            you.legalActions.filterIsInstance<PlayLand>().map { it.cardId } shouldBe listOf(land.id)
            for (card in listOf(land, spell)) {
                you.does(Effects.CantPlayCards(EffectTarget.Controller, filter = Filter.Any.named(card.name!!)))
            }
            you.canCast(spell) shouldBe false
            you.legalActions.filterIsInstance<PlayLand>().size shouldBe 0
            illegal { you.casts(spell) }
            illegal { you.plays(land) }
        }
        fact("a name prohibition checks only the land face being played") {
            val pathway = you.holds(CardDefinition.modalDoubleFacedLand(land(name = "North"), land(name = "South")))
            you.does(Effects.CantPlayCards(EffectTarget.Controller, filter = Filter.Any.named("North")))
            illegal { you.plays(pathway) }
            val back = PlayLand(you.id, pathway.id, asBackFace = true)
            you.legalActions.filterIsInstance<PlayLand>() shouldBe listOf(back)
            you.takes { back }
            pathway.name shouldBe "South"
        }
        fact("play anything from hand") {
            val (land, bear) = you.holds(land()) to you.holds(creature(1, 1))
            you.does(Effects.CantPlayCardsFromHand())
            illegal { you.plays(land) }
            illegal { you.casts(bear) }
        }
        fact("be a target") {
            you.does(Effects.ProhibitTargeting(*TargetingKind.entries.toTypedArray()))
            illegal { opponent.casts(damageSpell(1), you) }
        }
        fact("play this card, land or spell, until their next turn") {
            for (card in listOf(land(), creature(1, 1))) {
                val held = you.hasInGraveyard(card)
                you.does(held) { Effects.ReturnToHand(it) then Effects.CantPlayCardsFromHand(it, Duration.UntilAffectedOwnersNextTurn) }
                illegal { if (card.typeLine.isLand) you.plays(held) else you.casts(held) }
            }
        }
    }

    section("Loyalty abilities") {
        fun walker() = planeswalker(5) { loyaltyAbility(+1) { effect = gainLife() } }
        fact("not at all") {
            val jace = you.controls(walker())
            you.does(you) { Effects.CantActivateLoyaltyAbilities(it) }
            illegal { you.activates(jace) }
        }
        fact("more often") {
            val jace = you.controls(walker())
            you.does(Effects.ExtraLoyaltyActivations(2))
            repeat(2) { you.activates(jace); resolve() }
            illegal { you.activates(jace) }
        }
        fact("additional uses of one loyalty ability do not unlock another") {
            val walker = you.controls(planeswalker(5) {
                loyaltyAbility(0) { effect = Effects.AdditionalUsesOfThisLoyaltyAbility(2) }
                loyaltyAbility(+1) { effect = gainLife() }
            })
            you.activates(walker, index = 0)
            resolve()
            illegal { you.activates(walker, index = 1) }
            you.activates(walker, index = 0)
            resolve()
            illegal { you.activates(walker, index = 1) }
        }
        fact("more often, for just one planeswalker") {
            val jace = you.controls(walker())
            you.does(jace) { Effects.AllowLoyaltyActivationsThisTurn(2, it) }
            repeat(2) { you.activates(jace); resolve() }
            illegal { you.activates(jace) }
        }
    }

    section("Free, cheaper and different spells") {
        val bear = creature(2, 2, cost = "{3}")
        fact("cost less or more this turn") {
            you.does(Effects.ReduceSpellCosts(creatures, Amount.Fixed(2)))
            you.casts(bear, paying = "{1}")
            resolve()
            you.does(Effects.IncreaseSpellCosts(Amount.Fixed(1)))
            you.casts(bear, paying = "{2}")
        }
        fact("a chosen name is fixed for every caster when the discount resolves") {
            val trick = instant("{3}") { effect = gainLife() }
            you.hasOnTopOfLibrary(trick)
            you.does(Effects.Pipeline {
                val name = chooseCardName()
                run(Effects.ReduceSpellCosts(Filter.Any.namedFromVariable(name), Amount.Fixed(1), player = Player.Each))
            })
            chooseOption(trick.name)
            illegal { you.casts(bear, paying = "{2}") }
            you.casts(trick, paying = "{2}")
            opponent.casts(trick, paying = "{2}")
        }
        fact("cost less, but not for others") {
            you.does(Effects.ReduceSpellCosts(Filter.Any, Amount.Fixed(2)))
            val trick = instant("{3}") { effect = gainLife() }
            you.casts(trick, paying = "{1}")
            illegal { opponent.casts(trick, paying = "{1}") }
        }
        rule("708.4", "cost less or more face down, if every spell or face-down ones do") {
            val hidden = creature(5, 5, cost = "{9}") { morph = "{1}" }
            you.does(Effects.ReduceSpellCosts(Filter.Instant, Amount.Fixed(2)))
            illegal { you.casts(hidden, paying = "{1}") { copy(castFaceDown = true) } }
            you.does(Effects.ReduceSpellCosts(Filter.Creature.faceDown(), Amount.Fixed(2)))
            you.resolves(hidden, paying = "{1}") { copy(castFaceDown = true) }
            you.does(Effects.IncreaseSpellCosts(Amount.Fixed(1)))
            you.casts(hidden, paying = "{2}") { copy(castFaceDown = true) }
        }
        rule("708.4", "the next face-down one costs less, and a face-up one leaves that waiting") {
            val hidden = creature(5, 5, cost = "{9}") { morph = "{1}" }
            you.does(Effects.ReduceNextSpellCost(Amount.Fixed(2), Filter.Any.faceDown()))
            you.resolves(hidden, paying = "{9}")
            you.resolves(hidden, paying = "{1}") { copy(castFaceDown = true) }
            you.resolves(hidden, paying = "{3}") { copy(castFaceDown = true) }
        }
        fact("cost nothing this turn") {
            you.does(Effects.GrantFreeCastThisTurn())
            you.casts(bear, paying = "") { copy(useWithoutPayingManaCost = true) }
        }
        fact("the next one can't be countered") {
            you.does(Effects.MakeNextSpellUncounterable())
            val spell = you.casts(bear)
            opponent.resolves(counterSpell, spell)
            spell.onBattlefield shouldBe true
        }
        fact("the next one has a keyword, or affinity") {
            you.does(Effects.GrantNextSpellKeyword(Keyword.CONVOKE))
            val helper = you.controls(creature(1, 1))
            you.casts(bear, paying = "{2}") {
                copy(alternativePayment = AlternativePaymentChoice(convokedCreatures = mapOf(helper.id to ConvokePayment())))
            }
            resolve()
            you.controls(artifact())
            you.does(Effects.GrantNextSpellAffinity())
            you.casts(artifact("{3}"), paying = "{2}")
        }
        fact("the next one goes somewhere else afterwards") {
            you.does(Effects.GrantNextSpellResolveDestination(AfterResolveDestination.HAND))
            you.resolves(spell(gainLife(), "{1}")).zone shouldBe Zone.HAND
        }
        fact("cast as though they had flash") {
            you.does(Effects.GrantFlashToSpells())
            advanceTo(Step.UPKEEP, opponent)
            opponent.does(Effects.GrantFlashToSpells())
            opponent.casts(bear)
        }
        fact("spells that can't be countered this turn") {
            you.does(Effects.GrantSpellsCantBeCountered())
            val spell = you.casts(bear)
            opponent.resolves(counterSpell, spell)
            spell.onBattlefield shouldBe true
        }
        rule("611.2c", "spells that can't be countered this turn, even one already on the stack") {
            val early = you.casts(bear)
            you.casts(spell(Effects.GrantSpellsCantBeCountered(spellFilter = Filter.Any)))
            resolveTop()
            opponent.resolves(counterSpell, early)
            early.onBattlefield shouldBe true
        }
        fact("one spell paid with mana of any type") {
            you.does(Effects.SpendAnyManaTypeForOneSpell())
            you.casts(creature(1, 1, cost = "{G}"), paying = "{R}")
        }
        rule("702.40a", "a keyword for all spells of a kind") {
            you.does(Effects.GrantSpellKeyword(Keyword.STORM, Filter.Instant))
            you.does(gainLife()) // the third spell this turn
            you.life shouldBe 20 + 2
        }
        fact("only the next spell costs less") {
            you.does(Effects.ReduceNextSpellCost(DynamicAmounts.fixed(1)))
            you.casts(spell(gainLife(), "{2}"), paying = "{1}")
            illegal { you.casts(spell(gainLife(), "{2}"), paying = "{1}") }
        }
        fact("the next card played, as though it had flash") {
            advanceTo(Step.BEGIN_COMBAT)
            you.does(Effects.GrantFlashToNextCardPlayed(Filter.Creature))
            you.resolves(creature(1, 1)).onBattlefield shouldBe true
            illegal { you.casts(creature(1, 1)) }
        }
    }

    section("Casting from the graveyard") {
        val bolt = spell(gainLife(3), "{1}")
        fact("flashback, for its mana cost") {
            val card = you.hasInGraveyard(bolt)
            you.does(card) { Effects.GrantFlashback(it) }
            you.casts(card, paying = "{1}", with = via(AlternativeCostType.FLASHBACK))
            resolve()
            card.zone shouldBe Zone.EXILE
        }
        fact("harmonize, escape and embalm") {
            val card = you.hasInGraveyard(bolt)
            you.does(card) { Effects.GrantHarmonize(it) }
            you.casts(card, paying = "{1}", with = via(AlternativeCostType.HARMONIZE))
            resolve()
            you.life shouldBe 23
            val escapee = you.hasInGraveyard(bolt)
            you.does(escapee) { Effects.GrantEscape(it) }
            you.casts(escapee, paying = "{1}", with = via(AlternativeCostType.ESCAPE))
            resolve()
            you.life shouldBe 26
            val mummy = you.hasInGraveyard(creature(2, 2, cost = "{1}"))
            you.does(mummy) { Effects.GrantEmbalm(it) }
            you.activates(mummy, paying = "{1}")
            resolve()
            you.tokens.single().stats shouldBe (2 to 2)
        }
    }

    section("Other mana effects") {
        fact("unspent mana lost, or kept between steps") {
            you.addMana("{R}{G}")
            you.does(Effects.RetainUnspentMana(Color.RED))
            advanceTo(Step.BEGIN_COMBAT)
            listOf(you.pool.red, you.pool.green) shouldBe listOf(1, 0)
            you.does(Effects.LoseUnspentMana())
            you.floatingMana shouldBe 0
        }
        fact("a payment demanded while resolving") {
            you.does(Effects.MayPay(cost = Effects.PayMana("{2}"), then = gainLife()))
            you.life shouldBe 20
            you.addMana("{2}")
            you.does(Effects.MayPay(cost = Effects.PayMana("{2}"), then = gainLife()))
            if (decision is YesNoDecision) yes()
            if (decision != null) pay()
            you.life shouldBe 21
        }
        fact("one mana of each color among permanents, or in any combination") {
            you.controls(creature(1, 1, cost = "{R}{G}"))
            you.does(Effects.AddOneManaOfEachColorAmong(creatures))
            listOf(you.pool.red, you.pool.green) shouldBe listOf(1, 1)
        }
        rule("605.3b", "a permanent's controller is made to activate its mana ability") {
            val forest = opponent.controls(land("Basic Land — Forest"))
            you.does(forest) { Effects.ActivateManaAbility(it) }
            forest.isTapped shouldBe true
            opponent.floatingMana shouldBe 1
        }
    }
})
