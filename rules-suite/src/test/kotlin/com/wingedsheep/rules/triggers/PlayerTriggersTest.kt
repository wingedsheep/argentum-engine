package com.wingedsheep.rules.triggers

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
import com.wingedsheep.engine.state.components.identity.RoomFaceId

/** What sets off triggers about what a player does. */
class PlayerTriggersTest : RulesTest({

    val creatures = Filter.Creature
    val bear = creature(2, 2)

    section("Cards") {
        fires("you draw your second card each turn", Triggers.you.drawsNth(2)) { you.does(Effects.DrawCards(3)) }
        for (draws in 2..3) {
            fires("a player draws their second card each turn, once, when one resolution draws $draws one at a time",
                Triggers.anyPlayer.drawsNth(2), theirs = 1) {
                you.does(Effects.Composite(List(draws) { Effects.DrawCards(1) }))
            }
        }
        fires("either half of an \"or\" that counts draws, when one resolution draws one at a time",
            Triggers.or(Triggers.you.drawsNth(2), Triggers.you.gainsLife())) {
            you.does(Effects.Composite(List(3) { Effects.DrawCards(1) }))
        }
        fact("a card in a graveyard sees you draw your third card when one resolution draws one at a time") {
            val watcher = creature(1, 1) {
                triggeredAbility {
                    trigger = Triggers.you.drawsNth(3)
                    effect = Effects.GetEnergy(1)
                    triggerZones = setOf(Zone.GRAVEYARD)
                }
            }
            you.hasInGraveyard(watcher)
            you.does(Effects.Composite(List(4) { Effects.DrawCards(1) }))
            resolve()
            you.counters(CounterType.ENERGY) shouldBe 1
        }
        fires("you reveal the first card you draw", Triggers.you.revealsFirstDraw(), times = 0) { you.does(Effects.DrawCards(1)) }
        fact("you reveal the first card you draw with this") {
            you.controls(enchantment { staticAbility { ability = RevealFirstDrawEachTurn() }; countsEach(Triggers.you.revealsFirstDraw()) })
            you.does(Effects.DrawCards(2))
            resolve()
            you.counters(CounterType.ENERGY) shouldBe 1
        }
        rule("603.2c", "enchanted player draws, once for each card, which may set off their own Aura in turn") {
            val possession = aura {
                keywords(Keyword.FLASH)
                auraTarget = Targets.Opponent
                triggeredAbility { trigger = Triggers.player(Player.EnchantedPlayer).draws(); effect = Effects.May(Effects.DrawCards(1)) }
            }
            you.resolves(possession, opponent)
            opponent.resolves(possession, you)
            val before = seats.map { it.hand.size }
            opponent.does(Effects.DrawCards(2))
            for ((seat, draws) in listOf(you to true, opponent to true, you to false, you to false)) {
                resolve()
                decision!!.playerId shouldBe seat.id
                if (draws) yes() else no()
            }
            resolve()
            decision shouldBe null
            seats.map { it.hand.size }.zip(before) { now, then -> now - then } shouldBe listOf(1, 3)
        }
        fires("you cycle a card", Triggers.you.cycles()) {
            val card = you.holds(creature(1, 1) { keywordAbility(KeywordAbility.cycling("{0}")) })
            you.takes { CycleCard(it, card.id, PaymentStrategy.FromPool) }
        }
        fires("you scry, not surveil", Triggers.you.scries()) {
            you.does(Effects.Scry(1)); choose()
            you.does(Effects.Surveil(1)); choose()
        }
        fires("you surveil", Triggers.you.surveils()) { you.does(Effects.Surveil(1)); choose() }
        fires("you scry or surveil", Triggers.you.scriesOrSurveils(), times = 2) {
            you.does(Effects.Scry(1)); choose()
            you.does(Effects.Surveil(1)); choose()
        }
        fires("you shuffle", Triggers.you.shufflesLibrary()) { you.does(Effects.ShuffleLibrary()) }
        fires("you play a land", Triggers.you.playsLand()) { you.plays(you.holds(land())) }
        fact("a land that watches for another land being played ignores itself") {
            val watcher = land { countsEach(Triggers.you.playsLand(excludeSelf = true)) }
            you.controls(watcher)
            you.plays(you.holds(watcher))
            resolve()
            you.counters(CounterType.ENERGY) shouldBe 1
        }
        fires("you foretell a card", Triggers.you.foretells()) {
            val card = you.holds(creature(1, 1) { keywordAbility(KeywordAbility.foretell("{0}")) })
            you.takes("{2}") { ForetellCard(it, card.id, PaymentStrategy.FromPool) }
        }
        fires("you discover", Triggers.you.discovers()) {
            you.hasOnTopOfLibrary(creature(1, 1, cost = "{1}"))
            you.does(Effects.Discover(3))
            if (decision is YesNoDecision) yes() else chooseOption(0)
        }
    }

    section("Abilities") {
        fires("you activate an ability", Triggers.you.activatesAbility()) {
            you.activates(you.controls(artifact { activatedAbility { cost = Costs.Free; effect = gainLife() } }))
        }
        fires("attacking triggers an ability of yours", Triggers.you.attackTriggersAbility()) {
            attack(you.controls(creature(1, 1) { triggeredAbility { trigger = Triggers.self.attacks(); effect = gainLife() } }))
        }
        fires("you choose a mode", Triggers.you.facesADilemma()) {
            you.casts(instant { modal { mode("Gain 1 life", gainLife()); mode("Draw a card", Effects.DrawCards(1)) } }) { copy(chosenModes = listOf(0)) }
        }
        fires("a Saga's final chapter resolves", Triggers.you.sagaChapterResolves(finalOnly = true)) {
            you.resolves(permanent("Enchantment — Saga") { sagaChapter(1) { effect = gainLife() } })
        }
        fires("a Saga's final chapter with targets resolves", Triggers.you.sagaChapterResolves(finalOnly = true)) {
            val bears = List(2) { you.controls(creature(2, 2)) }
            you.casts(permanent("Enchantment — Saga") {
                sagaChapter(1) { val t = target(TargetFilter.Creature); effect = Effects.Tap(t) }
            })
            resolveTop()
            chooseTargets(bears.first())
            resolve()
        }
        fires("you commit a crime", Triggers.you.commitsCrime()) { you.does(opponent) { Effects.LoseLife(1, it) } }
        fires("you commit a crime, which copying an ability isn't", Triggers.you.commitsCrime()) {
            val pinger = you.controls(artifact { activatedAbility { val t = target(Targets.Player); cost = Costs.Free; effect = Effects.DealDamage(1, t) } })
            you.activates(pinger, opponent)
            resolveTop() // the trigger, leaving the ability it was for
            you.casts(instant {
                val t = target(TargetFilter.SpellOrAbilityOnStack)
                effect = Effects.CopyTargetSpellOrAbility(t)
            }, obj(state.stack.last()))
            resolveTop()
            chooseTargets(opponent)
            resolve()
            opponent.life shouldBe 18
        }
        fires("you give a gift", Triggers.you.givesAGift()) {
            you.resolves(creature(2, 2) { gift(GiftKind.CARD) }) { copy(giftRecipient = opponent.id) }
        }
        fires("your first upkeep of the game begins", Triggers.you.beginningOfFirstUpkeep(), times = 0, theirs = 1) {
            repeat(4) { advanceToNextTurn() }
        }
    }

    section("The first upkeep of the game") {
        fires("only one, not each player's own", Triggers.anyPlayer.beginningOfFirstUpkeep(), times = 0, theirs = 0) {
            repeat(4) { advanceToNextTurn() }
        }
    }

    section("Keyword actions") {
        fires("you investigate", Triggers.you.investigates()) { you.does(Effects.Investigate()) }
        fires("you clash", Triggers.you.clashes(), theirs = 1) {
            you.does(Patterns.Mechanic.clash())
            repeat(4) { if (decision is ChooseOptionDecision) chooseOption(0) else if (decision is SelectCardsDecision) choose() else if (decision is YesNoDecision) no() }
        }
        fires("you forage", Triggers.you.forages()) {
            repeat(3) { you.hasInGraveyard(bear) }
            you.does(Patterns.Mechanic.forage())
            if (decision is ChooseOptionDecision) chooseOption(0)
            if (decision is SelectCardsDecision) choose(*you.graveyard.take(3).toTypedArray())
        }
        fires("you manifest dread", Triggers.you.manifestsDread()) {
            you.does(Patterns.Library.manifestDread())
            choose(you.library.first())
        }
        fires("you collect evidence", Triggers.you.collectsEvidence()) {
            val clue = you.hasInGraveyard(creature(1, 1, cost = "{3}"))
            you.does(Effects.CollectEvidence(3))
            if (decision is YesNoDecision) yes()
            if (decision is SelectCardsDecision) choose(clue)
        }
        fires("a creature of yours explores", Triggers.a(creatures).explores(), theirs = 1) {
            you.hasOnTopOfLibrary(land())
            you.does(you.controls(bear)) { Effects.Explore(it) }
        }
        fires("you exert a creature", Triggers.you.exerts()) {
            you.activates(you.controls(creature(1, 1) { activatedAbility { cost = Costs.Exert; effect = gainLife() } }))
        }
        fires("you exploit a creature", Triggers.you.exploits()) {
            val fodder = you.controls(bear)
            you.casts(creature(2, 2) { exploit() })
            resolve()
            if (decision is YesNoDecision) yes()
            if (decision is SelectCardsDecision) choose(fodder)
        }
        for ((words, helped) in listOf("mana" to false, "a tapped artifact" to true)) fires("you waterbend, for $words", Triggers.you.bends(setOf(BendType.WATER))) {
            val leaper = you.controls(creature(1, 1) { activatedAbility { cost = Costs.Mana("{1}"); hasWaterbend = true; effect = gainLife() } })
            val rock = you.controls(artifact())
            if (helped) you.activates(leaper) { copy(alternativePayment = AlternativePaymentChoice(tapForGenericPermanents = setOf(rock.id))) }
            else you.activates(leaper, paying = "{1}")
        }
        fires("you waterbend, to cast a card from exile", Triggers.you.bends(setOf(BendType.WATER))) {
            val card = you.hasInExile(instant("{U}") { effect = gainLife() })
            you.does(card) { Effects.Pipeline { run(Effects.WaterbendCastFromExile(gather(CardSource.ChosenTargets))) } }
            val helper = you.controls(artifact())
            you.casts(card, paying = "") { copy(alternativePayment = AlternativePaymentChoice(tapForGenericPermanents = setOf(helper.id))) }
        }
        fires("you bend", Triggers.you.bends()) { you.does(you.controls(land())) { Effects.Earthbend(1, it) } }
        val (air, earth) = BendType.AIR to BendType.EARTH
        for ((bend, times) in listOf(air to 1, earth to 0)) fires("you ${bend.name.lowercase()}bend, having airbent", Triggers.you.bends(setOf(bend)), times) {
            you.does(you.controls(bear)) { Effects.Airbend() }
            you.does(Effects.AirbendAll(creatures)) // there is none left
        }
        fires("you roll a high enough die", Triggers.you.rollsDie(minimumResult = 1)) { you.does(Effects.RollDice()) }
        fires("damage to you is prevented", Triggers.you.damagePrevented()) {
            you.does(Effects.PreventNextDamage(1, EffectTarget.Controller))
            opponent.casts(damageSpell(1), you)
        }
        fun explored(card: CardDefinition): Game.() -> Unit = {
            you.hasOnTopOfLibrary(card)
            you.does(you.controls(creature(1, 1))) { Effects.Explore(it) }
            if (decision != null) yes()
        }
        val aCreature = Triggers.a(Filter.Creature)
        fires("a creature explores a land", aCreature.explores(ExploreReveal.LAND), theirs = 1, event = explored(land()))
        fires("a creature explores a nonland card", aCreature.explores(ExploreReveal.NONLAND), theirs = 1, event = explored(artifact()))
        fires("not a land", aCreature.explores(ExploreReveal.NONLAND), times = 0, event = explored(land()))
    }

    section("Designations and side quests") {
        fires("you become the monarch", Triggers.you.becomesTheMonarch()) { you.does(Effects.BecomeMonarch()) }
        fires("the Ring tempts you", Triggers.you.isTemptedByTheRing()) {
            val bearer = you.controls(bear)
            you.does(Effects.TheRingTemptsYou())
            choose(bearer)
        }
        fires("you venture into the dungeon", Triggers.you.venturesIntoTheDungeon()) {
            you.does(Effects.VentureIntoTheDungeon())
            chooseOption("Tomb of Annihilation")
        }
        fires("you complete a dungeon", Triggers.you.completesADungeon()) {
            completeADungeon()
        }
        fires("you solve a Case", Triggers.you.solvesACase()) {
            you.controls(permanent("Enchantment — Case") { toSolve(Conditions.YouControl(Filter.Enchantment)) })
            advanceTo(Step.END)
        }
        fires("you unlock a door, and then the whole Room", Triggers.you.fullyUnlocksARoom(), times = 2) {
            val room = you.holds(card("Cellar // Loft") {
                layout = CardLayout.SPLIT
                face("Cellar") { manaCost = "{0}"; typeLine = "Enchantment — Room"
                    triggeredAbility { trigger = Triggers.self.doorUnlocked(); effect = Effects.GetEnergy(1) } }
                face("Loft") { manaCost = "{0}"; typeLine = "Enchantment — Room" }
            })
            you.casts(room, paying = "") { copy(faceIndex = 0) }
            resolve()
            you.counters(CounterType.ENERGY) shouldBe 1
            you.takes { UnlockRoomDoor(it, room.id, RoomFaceId("Loft"), PaymentStrategy.FromPool) }
        }
    }
})
