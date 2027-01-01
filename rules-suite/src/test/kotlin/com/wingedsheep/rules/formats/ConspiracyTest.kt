package com.wingedsheep.rules.formats

import com.wingedsheep.engine.core.*
import com.wingedsheep.engine.legalactions.MeaningfulActionFilter
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.rules.support.*
import com.wingedsheep.sdk.core.*
import com.wingedsheep.sdk.core.Format
import com.wingedsheep.sdk.dsl.*
import com.wingedsheep.sdk.model.*
import com.wingedsheep.sdk.scripting.*
import com.wingedsheep.sdk.scripting.filters.unified.*
import com.wingedsheep.sdk.scripting.predicates.CardPredicate
import com.wingedsheep.sdk.scripting.references.*
import com.wingedsheep.sdk.scripting.values.*
import io.kotest.matchers.shouldBe
import com.wingedsheep.sdk.scripting.GameObjectFilter as Filter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter as Group

private fun conspiracyCard(rules: Conspiracy = Conspiracy(), text: CardBuilder.() -> Unit = {}) =
    permanent("Conspiracy", cost = "") { conspiracy = rules; text() }

/** A conspiracy with hidden agenda. */
private fun agenda(text: CardBuilder.() -> Unit = {}) = conspiracyCard(Conspiracy(hiddenNames = 1), text)

private fun CardBuilder.fromCommandZone(rule: StaticAbility) = staticAbility {
    activeZones = setOf(Zone.COMMAND)
    ability = rule
}

private infix fun CardDefinition.naming(named: CardDefinition) = this to ConspiracyChoice(name, listOf(named.name))
private infix fun CardDefinition.choosing(number: Int) = this to ConspiracyChoice(name, number = number)
private val CardDefinition.faceUp get() = this to ConspiracyChoice(name)

/** A rule of a game you begin with [conspiracies] in your command zone. */
private fun RulesTest.Section.startingWith(
    vararg conspiracies: Pair<CardDefinition, ConspiracyChoice>,
    cr: String,
    behaviour: String,
    knowing: List<CardDefinition> = emptyList(),
    entirePool: Boolean = false,
    openingHands: Boolean = false,
    players: Int = 2,
    format: Format = Format.Standard,
    body: Game.() -> Unit,
) = rule(
    cr, behaviour, players, format, openingHands = openingHands,
    alsoExisting = conspiracies.map { it.first }.distinct() + knowing,
    draft = DraftSetup(conspiracies.map { it.second }, entirePool = entirePool), body = body,
)

private val Game.conspiracies get() = you.zone(Zone.COMMAND)
private fun Obj.isFaceDown() = game.state.getEntity(id)?.has<FaceDownComponent>() == true
private fun Game.reveal() = conspiracies.forEach { agenda -> you.takes { TurnFaceUp(it, agenda.id) } }
private val Seat.energy get() = counters(CounterType.ENERGY)

class ConspiracyTest : RulesTest({
    val bear = creature(2, 2, cost = "{1}{G}")
    val zap = spell(gainLife())
    val named = Filter.Any.namedFromChosenComponent()
    val namedCreatures = Filter.Creature.youControl().namedFromChosenComponent()
    fun anyColorMana() = grantedActivatedAbility { cost = Costs.Tap; effect = Effects.AddAnyColorMana(); manaAbility = true }
    fun onLifeGain() = TriggeredAbility.create(trigger = Triggers.you.gainsLife(), effect = Effects.GetEnergy(1))

    rule("905.4", "conspiracies begin in the command zone separately from the deck and affect game setup") {
        val setup = conspiracyCard(Conspiracy(
            startsGame = true, numberChoices = listOf(1, 2), excludesBasics = true, startingHand = 5, needsEntirePool = true
        ))
        val hidden = agenda()
        val library = artifact()
        listOf(setup, hidden, library).forEach(::register)
        val deck = Deck(List(40) { library.name })
        val draft = DraftSetup(listOf((setup choosing 1).second, (hidden naming library).second), entirePool = true)
        driver.initGame(deck, deck, startingPlayer = 1, draftSetup = draft)
        driver.activePlayer shouldBe driver.player1
        driver.getHandSize(driver.player1) shouldBe 5
        val command = state.getZone(driver.player1, Zone.COMMAND)
        command.map { state.getEntity(it)?.has<FaceDownComponent>() } shouldBe listOf(false, true)
        driver.submitSuccess(TurnFaceUp(driver.player1, command.last()))
        state.getEntity(command.last())?.has<FaceDownComponent>() shouldBe false
        state.stack.size shouldBe 0
    }

    section("A hidden agenda does nothing until it is revealed") {
        startingWith(agenda { fromCommandZone(GrantKeyword(Keyword.HASTE, Group(namedCreatures))) } naming bear,
            cr = "702.106c", behaviour = "to creatures of the chosen name", knowing = listOf(bear)) {
            val mine = you.controls(bear)
            val other = you.controls(creature(1, 1))
            val theirs = opponent.controls(bear)
            fun hasty() = listOf(mine, other, theirs).map { it has Keyword.HASTE }
            hasty() shouldBe listOf(false, false, false)
            reveal()
            stackSize shouldBe 0
            hasty() shouldBe listOf(true, false, false)
            illegal { reveal() }
        }
        startingWith(agenda { fromCommandZone(GrantKeyword(Keyword.HASTE, Group(namedCreatures))) } naming bear,
            cr = "613.7j", behaviour = "and then counts from when it was revealed", knowing = listOf(bear)) {
            val before = you.controls(bear)
            val after = you.controls(bear)
            you.does(before) { Effects.RemoveAllAbilities(it) }
            reveal()
            you.does(after) { Effects.RemoveAllAbilities(it) }
            listOf(before, after).map { it has Keyword.HASTE } shouldBe listOf(true, false)
        }
        startingWith(agenda { staticAbility { ability = GrantTriggeredAbility(onLifeGain(), Group(namedCreatures)) } } naming bear,
            cr = "315.5", behaviour = "as a triggered ability of theirs", knowing = listOf(bear)) {
            you.controls(bear)
            you.does(gainLife())
            you.energy shouldBe 0
            reveal()
            you.does(gainLife())
            you.energy shouldBe 1
        }
        startingWith(agenda { staticAbility { ability = GrantActivatedAbility(anyColorMana(), Group(namedCreatures)) } } naming bear,
            cr = "315.5", behaviour = "as a mana ability of theirs, which then pays for spells", knowing = listOf(bear)) {
            val source = you.controls(bear)
            val blue = you.holds(spell(gainLife(), "{U}"))
            illegal { you.takes { CastSpell(it, blue.id) } }
            reveal()
            you.takes { CastSpell(it, blue.id) }
            source.isTapped shouldBe true
        }
        startingWith(agenda { fromCommandZone(ModifySpellCost(SpellCostTarget.YouCast(named), CostModification.ReduceGeneric(1))) } naming bear,
            cr = "601.2f", behaviour = "to the cost of spells of that name", knowing = listOf(bear)) {
            illegal { you.casts(bear, paying = "{G}") }
            reveal()
            legal { you.casts(bear, paying = "{G}") }
            illegal { you.casts(creature(2, 2, cost = "{1}{G}"), paying = "{G}") }
        }
        startingWith(agenda {
            replacementEffect(EntersWithCounters(count = 1, appliesTo = EventPattern.ZoneChangeEvent(filter = namedCreatures, to = Zone.BATTLEFIELD)))
        } naming bear, cr = "614.1c", behaviour = "to how they enter", knowing = listOf(bear)) {
            you.resolves(bear).counters() shouldBe 0
            reveal()
            you.resolves(bear).counters() shouldBe 1
        }
        startingWith(agenda {
            triggeredAbility { triggerZones = setOf(Zone.COMMAND); trigger = Triggers.you.casts(named); effect = Effects.GetEnergy(1) }
        } naming zap, cr = "315.5", behaviour = "as a triggered ability of its own", knowing = listOf(zap)) {
            you.resolves(zap)
            you.energy shouldBe 0
            reveal()
            you.resolves(zap)
            you.does(gainLife())
            you.energy shouldBe 1
        }
        val pair = conspiracyCard(Conspiracy(hiddenNames = 2)) {
            fun casting(slot: ChoiceSlot, energy: Int) = triggeredAbility {
                triggerZones = setOf(Zone.COMMAND)
                trigger = Triggers.you.casts(Filter.Any.namedFromChosenComponent(slot))
                effect = Effects.GetEnergy(energy)
            }
            casting(ChoiceSlot.CARD_NAME, 1)
            casting(ChoiceSlot.SECOND_CARD_NAME, 10)
        }
        startingWith(pair to ConspiracyChoice(pair.name, listOf(bear.name, zap.name)),
            cr = "702.106f", behaviour = "with either of two chosen names, each told apart", knowing = listOf(bear, zap)) {
            you.resolves(bear)
            you.energy shouldBe 0
            reveal()
            you.resolves(bear)
            you.energy shouldBe 1
            you.resolves(zap)
            you.energy shouldBe 11
        }
        startingWith(agenda { fromCommandZone(SpendAnyManaTypeForSpells(named, asThoughAnyColor = true)) } naming bear,
            cr = "609.4b", behaviour = "to the colors of mana that pay for spells of that name", knowing = listOf(bear)) {
            illegal { you.casts(bear, paying = "{U}{U}") }
            reveal()
            legal { you.casts(bear, paying = "{U}{U}") }
            illegal { you.casts(creature(2, 2, cost = "{1}{G}"), paying = "{U}{U}") }
        }
        startingWith(agenda { staticAbility { ability = GrantTriggeredAbility(onLifeGain(), Group(namedCreatures)) } } naming bear,
            cr = "613.1f", behaviour = "to whether a creature has abilities", knowing = listOf(bear)) {
            val plain = you.controls(bear)
            val tap = targeting(TargetFilter(Filter.Creature.withCardPredicate(CardPredicate.HasNoAbilities))) { Effects.Tap(it) }
            legal { you.casts(tap, plain) }
            reveal()
            illegal { you.casts(tap, plain) }
        }
    }

    section("Revealing an agenda") {
        startingWith(agenda() naming bear, cr = "116.2j", behaviour = "is a special action for whenever its controller has priority", knowing = listOf(bear)) {
            advanceTo(Step.PRECOMBAT_MAIN, whose = opponent)
            opponent.casts(zap)
            givePriorityTo(you)
            MeaningfulActionFilter.shouldAutoPass(state, you.id, driver.legalActions(you.id)) shouldBe false
            reveal()
            (stackSize to state.priorityPlayerId) shouldBe (1 to you.id)
        }
        val left = agenda()
        startingWith(left naming bear, cr = "702.106e", behaviour = "happens by itself as its controller leaves the game", knowing = listOf(bear), players = 3) {
            advanceTo(Step.PRECOMBAT_MAIN, whose = opponent)
            val hidden = conspiracies.single()
            driver.submitSuccess(Concede(you.id)).events.filterIsInstance<CardsRevealedEvent>()
                .single { hidden.id in it.cardIds }.cardNames shouldBe listOf(left.name)
        }
        val ended = agenda()
        startingWith(ended naming bear, cr = "702.106e", behaviour = "happens by itself as the game ends", knowing = listOf(bear)) {
            val hidden = conspiracies.single()
            driver.submitSuccess(Concede(opponent.id)).events.filterIsInstance<CardsRevealedEvent>()
                .single { hidden.id in it.cardIds }.cardNames shouldBe listOf(ended.name)
        }
        startingWith(agenda() naming bear, cr = "728.2", behaviour = "is undone by a restart, which leaves it in the command zone", knowing = listOf(bear)) {
            val revealed = conspiracies.single()
            reveal()
            you.does(Effects.RestartGame())
            chooseOption(bear.name)
            val fresh = conspiracies.single()
            (fresh != revealed) shouldBe true
            fresh.isFaceDown() shouldBe true
        }
        startingWith(agenda { fromCommandZone(GrantKeyword(Keyword.HASTE, Group(namedCreatures))) } naming zap,
            cr = "728.1", behaviour = "names a card anew when the game restarts", knowing = listOf(bear, zap)) {
            val hand = you.hand.toSet()
            you.does(Effects.RestartGame())
            // Nothing of the new game exists before the choice, which only its owner knows about.
            pending<ChooseOptionDecision>().playerId shouldBe you.id
            state.pendingQuestionIsPrivate shouldBe true
            (you.hand.toSet() == hand) shouldBe true
            chooseOption(bear.name)
            decision shouldBe null
            val mine = you.controls(bear)
            reveal()
            (mine has Keyword.HASTE) shouldBe true
        }
        startingWith(
            conspiracyCard(Conspiracy(hiddenNames = 2)).let { it to ConspiracyChoice(it.name, listOf(bear.name, zap.name)) },
            conspiracyCard(Conspiracy(numberChoices = listOf(1, 2, 3))) choosing 1,
            cr = "702.106f", behaviour = "asks for two different names, and a number for a conspiracy that wants one", knowing = listOf(bear, zap)
        ) {
            you.does(Effects.RestartGame())
            chooseOption(zap.name)
            (zap.name in pending<ChooseOptionDecision>().options) shouldBe false
            chooseOption(bear.name)
            chooseOption("3")
            decision shouldBe null
            conspiracies.map { state.getEntity(it.id)?.get<ConspiracyComponent>()?.choice }
                .map { it?.names to it?.number } shouldBe listOf(listOf(zap.name, bear.name) to null, emptyList<String>() to 3)
        }
    }

    section("Casting rules") {
        val ploy = conspiracyCard(Conspiracy(numberChoices = listOf(1, 2, 3))) {
            fromCommandZone(SpendAnyManaTypeForSpells(
                Filter.Creature.manaValueEqualsDynamic(DynamicAmounts.castChoice(ChoiceSlot.CHOSEN_NUMBER)), asThoughAnyColor = true
            ))
        }
        startingWith(ploy choosing 3, cr = "609.4b", behaviour = "any color for spells of the chosen mana value, X included") {
            legal { you.casts(creature(1, 1, cost = "{2}{G}"), paying = "{U}{U}{U}") }
            illegal { you.casts(creature(1, 1, cost = "{1}{G}"), paying = "{U}{U}") }
            val hydra = creature(1, 1, cost = "{X}{G}")
            illegal { you.casts(hydra, x = 1, paying = "{U}{U}") }
            legal { you.casts(hydra, x = 2, paying = "{U}{U}{U}") }
        }
        val firstForLess = conspiracyCard {
            fromCommandZone(ModifySpellCost(
                SpellCostTarget.YouCast(Filter.Creature), CostModification.ReduceGeneric(1), gating = CostGating.NthOfTypePerTurn(1)
            ))
        }
        startingWith(firstForLess.faceUp, cr = "601.2f", behaviour = "less for just the first creature spell each turn") {
            you.resolves(bear, paying = "{G}")
            illegal { you.casts(bear, paying = "{G}") }
            legal { you.casts(bear) }
        }
        startingWith(firstForLess.faceUp, cr = "708.4", behaviour = "less for a creature spell cast face down, which is then the first") {
            val spy = creature(5, 5, cost = "{6}") { keywordAbility(KeywordAbility.morph("{1}")) }
            you.resolves(spy, paying = "{2}") { copy(castFaceDown = true) }
            illegal { you.casts(bear, paying = "{G}") }
        }
        startingWith(conspiracyCard { fromCommandZone(PlayersCantCastSpells(affected = Player.You, spellFilter = Filter.InstantOrSorcery)) }.faceUp,
            cr = "101.2", behaviour = "no instants or sorceries for its controller") {
            illegal { you.casts(zap) }
            illegal { you.casts(sorcery { effect = gainLife() }) }
            legal { you.casts(bear) }
            legal { opponent.casts(zap) }
        }
    }

    section("Setting up the game") {
        val worldly = conspiracyCard(Conspiracy(needsEntirePool = true)) {
            staticAbility { ability = GrantActivatedAbility(anyColorMana(), Group(Filter.Land.youControl())) }
        }
        startingWith(worldly.faceUp, cr = "315.5a", behaviour = "a grant that asks for the entire card pool works once all of it is used", entirePool = true) {
            you.controls(land())
            you.takes { CastSpell(it, you.holds(spell(gainLife(), "{B}")).id) }
            resolve()
            you.life shouldBe 21
        }
        startingWith(worldly.faceUp, cr = "315.5a", behaviour = "a grant that asks for the entire card pool does nothing without it") {
            you.controls(land())
            illegal { you.takes { CastSpell(it, you.holds(spell(gainLife(), "{B}")).id) } }
        }
        startingWith(worldly.faceUp, cr = "106.7", behaviour = "what lands could produce includes what a conspiracy grants them", entirePool = true) {
            you.controls(land())
            you.does(Effects.AddManaOfChoice(ManaColorSet.LandsCouldProduce(LandControllerScope.YOU)))
            pending<ChooseColorDecision>().availableColors shouldBe Color.entries.toSet()
            chooseColor(Color.RED)
            you.pool.red shouldBe 1
        }

        // A starting hand of five, then one of seven.
        val hands = conspiracyCard(Conspiracy(additionalHands = 1, startingHand = 5))
        fun Game.eventsOf(action: GameAction): List<GameEvent> = driver.submit(action).also { it.error shouldBe null }.events
        fun List<GameEvent>.returned() = filterIsInstance<ZoneChangeEvent>().filter { it.fromZone == Zone.HAND && it.toZone == Zone.LIBRARY }.map { it.entityId }.toSet()
        fun List<GameEvent>.shuffles() = filterIsInstance<LibraryShuffledEvent>().map { it.cause }.toSet()

        startingWith(hands.faceUp, cr = "315.5a", behaviour = "all but one of several opening hands is shuffled away, for all to see", openingHands = true) {
            val drawn = you.hand
            drawn.size shouldBe 12
            illegal { submit(KeepHand(you.id, handIndex = 2)) }
            val events = eventsOf(KeepHand(you.id, handIndex = 1))
            you.hand shouldBe drawn.drop(5)
            you.library.size shouldBe 33
            events.returned() shouldBe drawn.take(5).map { it.id }.toSet()
            events.shuffles() shouldBe setOf(ShuffleCause.GAME_SETUP)
        }
        startingWith(hands.faceUp, cr = "103.5", behaviour = "a mulligan starts from the chosen one and draws a single starting hand", openingHands = true) {
            val drawn = you.hand
            val events = eventsOf(TakeMulligan(you.id, handIndex = 1))
            you.hand.size shouldBe 5
            events.returned() shouldBe drawn.map { it.id }.toSet()
            events.shuffles() shouldBe setOf(ShuffleCause.GAME_SETUP, ShuffleCause.MULLIGAN)
            illegal { submit(KeepHand(you.id, handIndex = 1)) }
        }
        startingWith(hands.faceUp, cr = "103.5b", behaviour = "a card that exiles a hand to redraw it does so only from the chosen one", openingHands = true) {
            you.hand.last().putInto(Zone.LIBRARY)
            you.holds(artifact { flags(AbilityFlag.EXILE_HAND_BEFORE_MULLIGAN) })
            val drawn = you.hand
            illegal { submit(TakeMulligan(you.id, exileAndRedraw = true, handIndex = 0)) }
            submit(TakeMulligan(you.id, exileAndRedraw = true, handIndex = 1))
            you.exile.toSet() shouldBe drawn.drop(5).toSet()
            you.hand.size shouldBe 7
            illegal { submit(KeepHand(you.id, handIndex = 1)) }
        }

        fun exile(words: String, kind: DraftAbility, revealed: Int) = fact(words) {
            val source = creature(1, 1) { draftAbility = kind }
            val aside = List(3) { creature(1, 1) }
            (aside + source).forEach(::register)
            val deck = Deck(List(37) { Game.filler.name } + List(3) { source.name }, sideboard = aside.map { CardEntry(it.name) })
            driver.initGame(deck, deck, draftSetup = DraftSetup(exiled = mapOf(kind to aside.map { it.name })))
            driver.getExileCardNames(driver.player1).toSet() shouldBe aside.map { it.name }.toSet()
            val announced = driver.events.filterIsInstance<CardsRevealedEvent>().single()
            announced.cardNames shouldBe List(revealed) { source.name }
            announced.cardIds.size shouldBe 0
        }
        exile("each revealed copy may exile one drafted card before decks are shuffled", DraftAbility.CALLER_OF_THE_UNTAMED, revealed = 3)
        exile("a single revealed copy may exile them all", DraftAbility.VOLATILE_CHIMERA, revealed = 1)
    }

    section("The first upkeep") {
        fun CardBuilder.atFirstUpkeep(spec: TriggerSpec) =
            triggeredAbility { triggerZones = setOf(Zone.COMMAND); trigger = spec; effect = Effects.GetEnergy(1) }
        fun RulesTest.Section.upkeeps(words: String, spec: TriggerSpec, times: Int, players: Int, format: Format = Format.Standard) =
            startingWith(conspiracyCard { atFirstUpkeep(spec) }.faceUp, cr = "503.1a", behaviour = words, players = players, format = format) {
                repeat(2 * players) { advanceToNextTurn() }
                you.energy shouldBe times
            }
        val theFirst = Triggers.anyPlayer.beginningOfFirstUpkeep()
        val eachOthers = Triggers.player(Player.EachOtherPlayer).beginningOfFirstUpkeep()
        upkeeps("happens once in a duel", theFirst, times = 1, players = 2)
        upkeeps("happens once for teammates who share it", theFirst, times = 1, players = 4, format = Format.TwoHeadedGiant())
        upkeeps("of each other player happens once for each of them", eachOthers, times = 2, players = 3)
    }
})
