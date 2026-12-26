package com.wingedsheep.rules.replacement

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
import com.wingedsheep.sdk.scripting.EventPattern.*
import com.wingedsheep.sdk.scripting.effects.LifeLossOrigin

/** Replacement effects about counters, tokens, life, cards and the game itself. */
class PlayerReplacementTest : RulesTest({

    val creatures = Filter.Creature
    val bear = creature(2, 2)
    val twoTokens = Effects.CreateToken(1, 1, count = 2, creatureTypes = setOf("Rat"))

    section("Counters") {
        /** Two +1/+1 counters put on your creature become [total] with [effect]. */
        fun Section.twoCounters(words: String, effect: ReplacementEffect, total: Int) = fact(words) {
            you.controls(replacing(effect))
            val bear = you.controls(bear)
            you.does(bear) { Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 2, it) }
            bear.counters() shouldBe total
        }
        twoCounters("one more", ModifyCounterPlacement(), total = 3)
        twoCounters("twice as many", ScaleCounterPlacement(), total = 4)
        twoCounters("half as many", ScaleCounterPlacement(CounterPlacementScale.HALF_ROUNDED_DOWN), total = 1)
        fact("only one, and no more this turn") {
            you.controls(replacing(CapCounterPlacementThisTurn()))
            repeat(2) { opponent.does(you) { Effects.AddCounters(CounterType.POISON, 3, it) } }
            you.counters(CounterType.POISON) shouldBe 1
        }
        rule("614.1a", "twice as many, but only from effects") {
            you.controls(replacing(ScaleCounterPlacement(
                appliesTo = EventPattern.CounterPlacementEvent(counterType = null, recipient = Recipient.PermanentYouControl), effectsOnly = true,
            )))
            val walker = you.controls(planeswalker(3) { loyaltyAbility(1) { effect = gainLife() } })
            you.activates(walker)
            resolve()
            walker.counters(CounterType.LOYALTY) shouldBe 4
            you.does(walker) { Effects.AddCounters(CounterType.LOYALTY, 1, it) }
            walker.counters(CounterType.LOYALTY) shouldBe 6
        }
        rule("614.1a", "twice as many from effects, but not from counters put on as a cost") {
            you.controls(replacing(ScaleCounterPlacement(
                appliesTo = EventPattern.CounterPlacementEvent(counterType = null, recipient = Recipient.PermanentYouControl), effectsOnly = true,
            )))
            val bear = you.controls(bear)
            you.does(bear) { Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, it, asCost = true) }
            bear.counters() shouldBe 1
            you.does(bear) { Effects.AddDynamicCounters(CounterType.PLUS_ONE_PLUS_ONE, Amount.Fixed(2), it, asCost = true) }
            bear.counters() shouldBe 3
            you.does(bear) { Effects.AddDynamicCounters(CounterType.PLUS_ONE_PLUS_ONE, Amount.Fixed(2), it) }
            bear.counters() shouldBe 7
        }
    }

    section("Tokens") {
        fun Section.twoTokens(words: String, effect: ReplacementEffect, count: Int) = fact(words) {
            you.controls(replacing(effect))
            you.does(twoTokens)
            you.tokens.size shouldBe count
        }
        twoTokens("twice as many", MultiplyTokenCreation(), count = 4)
        twoTokens("a different one besides", CreateAdditionalToken("Food"), count = 3)
        fact("twice as many copies, but only yours") {
            val copy: (EffectTarget) -> Effect = { Effects.CreateTokenCopyOfTarget(it) }
            val rock = you.controls(artifact())
            opponent.controls(replacing(MultiplyTokenCreation()))
            you.does(rock, copy)
            you.tokens.size shouldBe 1
            you.controls(replacing(MultiplyTokenCreation()))
            you.does(rock, copy)
            you.tokens.size shouldBe 3
        }
        fact("other ones instead") {
            you.controls(replacing(ReplaceTokenCreationWithToken(listOf(Effects.CreateToken(5, 5, creatureTypes = setOf("Dragon"))))))
            you.does(twoTokens)
            you.tokens.map { it.stats } shouldBe listOf(5 to 5, 5 to 5)
        }
        fact("copies of the enchanted creature instead") {
            you.resolves(aura { replacementEffect(ReplaceTokenCreationWithCopy(optional = false)) }, you.controls(creature(7, 7)))
            you.does(twoTokens)
            you.tokens.map { it.stats } shouldBe listOf(7 to 7, 7 to 7)
        }
        fact("copies of a creature you choose instead") {
            val giant = you.controls(creature(7, 7))
            you.controls(replacing(ReplaceTokenCreationWithCopy(optional = false, chooseCopy = Filter.Creature)))
            you.does(Effects.CreateToken(1, 1, creatureTypes = setOf("Bear")))
            if (decision != null) choose(giant)
            you.tokens.single().stats shouldBe (7 to 7)
        }
        fact("with one more of another kind, tapped if they are") {
            you.controls(replacing(CreateAdditionalToken("Food", appliesTo = EventPattern.TokenCreationEvent(tokenFilter = Filter.Artifact.withSubtype("Treasure")),
                inheritTapped = true, scale = AdditionalTokenScale.PER_MATCHING_TOKEN)))
            you.does(Effects.CreateTreasure(2, tapped = true))
            you.tokens.size shouldBe 4
            you.tokens.all { it.isTapped } shouldBe true
        }
        fact("other ones instead, if you like") {
            you.controls(replacing(ReplaceTokenCreationWithToken(listOf(Effects.CreateToken(5, 5, creatureTypes = setOf("Dragon"))), optional = true)))
            you.does(twoTokens)
            chooseOption(0)
            you.tokens.map { it.stats } shouldBe listOf(5 to 5, 5 to 5)
        }
        fact("copies of what it enchants instead, if you like, once each turn") {
            you.resolves(aura { replacementEffect(ReplaceTokenCreationWithCopy(optional = true)) }, you.controls(creature(7, 7)))
            you.does(twoTokens)
            yes()
            you.does(twoTokens)
            you.tokens.map { it.power } shouldBe listOf(7, 7, 1, 1)
        }
        rule("614.1a", "yours alone, when each player makes one") {
            you.controls(replacing(ReplaceTokenCreationWithToken(listOf(Effects.CreateToken(5, 5, creatureTypes = setOf("Dragon"))), appliesTo = EventPattern.TokenCreationEvent(controller = Player.You), optional = true)))
            opponent.does(Effects.CreateToken(1, 1, creatureTypes = setOf("Soldier"), controller = EffectTarget.PlayerRef(Player.Each)))
            chooseOption(0)
            resolve()
            seats.map { seat -> seat.tokens.map { it.stats } } shouldBe listOf(listOf(5 to 5), listOf(1 to 1))
        }
    }

    section("One more, or twice as many, of the tokens a filter names") {
        val treasure = Filter.Artifact.withSubtype("Treasure")
        fun making(kind: Filter) = EventPattern.TokenCreationEvent(tokenFilter = kind)
        val oneMoreTreasure = CreateAdditionalToken("Treasure", appliesTo = making(treasure))
        fun Seat.made(name: String) = tokens.count { it.name == name }

        rule("614.5", "one more Treasure is one more for the event, for however many creatures one is made") {
            you.controls(replacing(oneMoreTreasure))
            repeat(3) { you.controls(bear) }
            you.does(Effects.ForEachInGroup(Group(creatures)) { Effects.CreateTreasure(1) })
            you.tokens.size shouldBe 4
            you.does(twoTokens)
            you.tokens.size shouldBe 6
        }
        rule("614.1a", "three times as many creature tokens leaves other tokens alone") {
            you.controls(replacing(MultiplyTokenCreation(3, making(creatures))))
            you.does(Effects.CreateTreasure(1))
            you.tokens.size shouldBe 1
            you.does(twoTokens)
            you.tokens.size shouldBe 7
            you.does(you.controls(artifact())) { Effects.CreateTokenCopyOfTarget(it) }
            you.tokens.size shouldBe 8
            you.does(opponent.controls(bear)) { Effects.CreateTokenCopyOfTarget(it) }
            you.tokens.size shouldBe 11
        }
        rule("614.1a", "three times as many of the creatures only, when one event makes both") {
            you.controls(replacing(MultiplyTokenCreation(3, making(creatures))))
            you.does(Effects.CreateTokensTogether(Effects.CreateTreasure(1), Effects.CreateToken(1, 1, creatureTypes = setOf("Rat"))))
            (you.made("Treasure") to you.creatures.size) shouldBe (1 to 3)
        }
        rule("616.2", "it applies once other replacements have made creature tokens of them, and only once") {
            you.controls(replacing(MultiplyTokenCreation(3, making(creatures))))
            you.controls(replacing(ReplaceTokenCreationWithToken(listOf(Effects.CreateToken(5, 5, creatureTypes = setOf("Dragon"))))))
            you.does(Effects.CreateTreasure(1))
            you.tokens.map { it.stats } shouldBe List(3) { 5 to 5 }
            you.does(Effects.CreateToken(1, 1, creatureTypes = setOf("Rat")))
            you.tokens.map { it.stats } shouldBe List(6) { 5 to 5 }
        }
        rule("616.2", "it applies once the tokens are copies of a creature instead") {
            you.controls(replacing(MultiplyTokenCreation(3, making(creatures))))
            you.resolves(aura { replacementEffect(ReplaceTokenCreationWithCopy(optional = false)) }, you.controls(creature(7, 7)))
            you.does(Effects.CreateTreasure(1))
            you.tokens.map { it.stats } shouldBe List(3) { 7 to 7 }
        }
        rule("616.2", "three times as many creature tokens includes the one added to a token of another kind") {
            you.controls(replacing(MultiplyTokenCreation(3, making(creatures))))
            you.controls(replacing(CreateAdditionalToken("Frog", appliesTo = making(treasure))))
            you.does(Effects.CreateTreasure(1))
            (you.made("Treasure") to you.creatures.size) shouldBe (1 to 3)
        }
    }

    section("Tokens made for each of several things are made at once") {
        fun with(effect: ReplacementEffect) = creature(1, 1) { replacementEffect(effect) }
        val entering = EventPattern.ZoneChangeEvent(filter = Filter.Creature.youControl(), to = Zone.BATTLEFIELD)
        /** You make a copy of each creature, oldest first: the opponent's [first], then their 2/2. */
        fun Game.youCopy(first: CardDefinition) {
            opponent.controls(first)
            opponent.controls(bear)
            you.does(Effects.ForEachInGroup(Group(creatures)) { Effects.CreateTokenCopyOfTarget(it) })
        }

        rule("614.4", "a doubler made first doesn't double the rest") {
            youCopy(with(MultiplyTokenCreation()))
            you.tokens.map { it.stats } shouldBe listOf(1 to 1, 2 to 2)
            you.does(twoTokens)
            you.tokens.size shouldBe 6
        }
        rule("614.4", "a doubler already there doubles each of them, copied itself or not") {
            you.controls(with(MultiplyTokenCreation()))
            you.controls(bear)
            you.does(Effects.ForEachInGroup(Group(creatures)) { Effects.CreateTokenCopyOfTarget(it) })
            you.tokens.map { it.stats } shouldBe listOf(1 to 1, 1 to 1, 2 to 2, 2 to 2)
        }
        rule("614.4", "a doubler goes on for all of them when the first takes its abilities away") {
            you.controls(replacing(MultiplyTokenCreation()))
            youCopy(creature(1, 1) { staticAbility { ability = LoseAllAbilities(Group(Filter.Enchantment.youControl())) } })
            you.tokens.size shouldBe 4
            you.does(twoTokens)
            you.tokens.size shouldBe 6
        }
        rule("614.4", "one that makes other tokens instead doesn't replace the rest") {
            youCopy(with(ReplaceTokenCreationWithToken(listOf(Effects.CreateToken(5, 5, creatureTypes = setOf("Dragon"))))))
            you.tokens.map { it.stats } shouldBe listOf(1 to 1, 2 to 2)
        }
        rule("614.4", "one that makes copies of a creature instead doesn't replace the rest") {
            youCopy(with(ReplaceTokenCreationWithCopy(optional = false, chooseCopy = Filter.Creature)))
            decision shouldBe null
            you.tokens.map { it.stats } shouldBe listOf(1 to 1, 2 to 2)
        }
        rule("614.4", "one that takes tokens from opponents doesn't take the one the next player makes") {
            val thief = you.hasInGraveyard(with(RedirectEntryController()))
            you.does(thief) { Effects.ForEachPlayer(Player.Each, listOf(Effects.CreateTokenCopyOfTarget(it))) }
            seats.map { it.tokens.size } shouldBe listOf(1, 1)
        }
        rule("614.12", "one that has creatures enter tapped doesn't tap the rest") {
            youCopy(with(PermanentsEnterTapped(entering)))
            you.tokens.map { it.isTapped } shouldBe listOf(false, false)
        }
        rule("614.12", "one that has creatures enter with a counter gives the rest none") {
            youCopy(with(EntersWithCounters(count = 1, otherOnly = true)))
            you.tokens.map { it.counters() } shouldBe listOf(0, 0)
            you.does(Effects.CreateToken(1, 1, creatureTypes = setOf("Rat")))
            you.tokens.map { it.counters() } shouldBe listOf(0, 0, 1)
        }
        rule("614.12", "one that has creatures enter as a copy of it leaves the rest alone") {
            youCopy(with(EntersAsCopy(optional = false, copyOf = EffectTarget.Self, appliesTo = entering)))
            you.tokens.map { it.stats } shouldBe listOf(1 to 1, 2 to 2)
        }
        rule("614.12", "one that gives creatures riot gives the rest none as they enter") {
            youCopy(creature(1, 1) { staticAbility { ability = GrantKeyword(Keyword.RIOT, Group(Filter.Creature.youControl(), excludeSelf = true)) } })
            decision shouldBe null
            you.tokens.map { it.counters() } shouldBe listOf(0, 0)
        }
        rule("614.12", "two copies made by one instruction don't modify each other, across a choice either") {
            val lord = opponent.controls(creature(1, 1) {
                replacementEffect(EntersWithChoice(ChoiceType.COLOR))
                replacementEffect(PermanentsEnterTapped(entering))
                replacementEffect(EntersWithCounters(count = 1, otherOnly = true))
            })
            you.does(lord) { Effects.CreateTokenCopyOfTarget(it, count = 2) }
            repeat(2) { chooseColor(Color.RED) }
            you.tokens.map { it.isTapped to it.counters() } shouldBe listOf(false to 0, false to 0)
        }
        rule("614.4", "nor does the loop forget it across a choice") {
            opponent.controls(creature(1, 1) {
                replacementEffect(EntersWithChoice(ChoiceType.COLOR))
                replacementEffect(MultiplyTokenCreation())
            })
            opponent.controls(bear)
            you.does(Effects.ForEachInGroup(Group(creatures)) { Effects.CreateTokenCopyOfTarget(it) })
            chooseColor(Color.RED)
            resolve()
            you.tokens.map { it.stats } shouldBe listOf(1 to 1, 2 to 2)
        }
        fact("how many and how big is settled before any of them is there") {
            repeat(2) { you.controls(bear) }
            val yours = DynamicAmounts.battlefield(Player.You, creatures).count()
            you.does(Effects.ForEachInGroup(Group(creatures)) { Effects.CreateDynamicToken(yours, yours, creatureTypes = setOf("Rat")) })
            you.tokens.map { it.stats } shouldBe listOf(2 to 2, 2 to 2)
            you.does(Effects.ForEachInGroup(Group(creatures.token())) { Effects.CreateToken(yours, 1, 1, creatureTypes = setOf("Bat")) })
            you.tokens.size shouldBe 2 + 2 * 4
        }
        rule("614.4", "separate instructions are separate: a doubler from the first doubles the second") {
            val doubler = opponent.controls(with(MultiplyTokenCreation()))
            you.does(doubler) { Effects.CreateTokenCopyOfTarget(it) then twoTokens }
            you.tokens.size shouldBe 5
        }
    }

    section("Life") {
        fun Section.life(words: String, effect: ReplacementEffect, change: Effect, life: Int) = fact(words) {
            you.controls(replacing(effect))
            you.does(change)
            you.life shouldBe life
        }
        life("gain twice as much", ModifyLifeGain(), gainLife(2), life = 24)
        life("gain none", PreventLifeGain(), gainLife(2), life = 20)
        life("gain something else", ReplaceLifeGainWith(Effects.LoseLife(1, EffectTarget.Controller)), gainLife(2), life = 19)
        life("not be set higher, when they gain none", PreventLifeGain(), Effects.SetLifeTotal(30, EffectTarget.Controller), life = 20)
        life("lose twice as much", ModifyLifeLoss(2), Effects.LoseLife(2, EffectTarget.Controller), life = 16)
        fact("gain what radiation would take") {
            you.controls(replacing(GainLifeInsteadOfLosingLife(LifeLossOrigin.RADIATION)))
            opponent.does(you) { Effects.AddCounters(CounterType.RAD, 1, it) }
            advanceTo(Step.UPKEEP, opponent)
            advanceTo(Step.DRAW, you)
            val top = you.hasOnTopOfLibrary(bear)
            advanceTo(Step.PRECOMBAT_MAIN, you)
            resolve()
            top.inGraveyard shouldBe true
            you.life shouldBe 21
        }
        fact("never below 1 from damage") {
            you.controls(replacing(LifeLossFloor()))
            opponent.resolves(damageSpell(30), you)
            you.life shouldBe 1
        }
        fact("never below 7 from damage, unless it was already") {
            you.controls(replacing(LifeLossFloor(7)))
            opponent.resolves(damageSpell(30), you)
            you.life shouldBe 7
            you.does(Effects.LoseLife(2, EffectTarget.Controller)) // losing life isn't damage
            opponent.resolves(damageSpell(3), you)
            you.life shouldBe 2
        }
        fact("something else rather than 0") {
            you.controls(replacing(ReplaceLifeReductionToZero(Effects.SetLifeTotal(7))))
            opponent.resolves(damageSpell(30), you)
            you.life shouldBe 7
        }
        fact("exile cards from the library rather than pay life") {
            you.controls(replacing(ReplaceLifePaymentWithLibraryExile()))
            you.activates(you.controls(artifact { activatedAbility { cost = Costs.PayLife(3); effect = Effects.DrawCards(0) } }))
            listOf(you.life, you.exile.size) shouldBe listOf(20, 3)
        }
        rule("614.1a", "something else rather than lose the game") {
            you.controls(enchantment {
                replacementEffect(ReplaceGameLossWith(Effects.Exile(EffectTarget.Self) then Effects.SetLifeTotal(20)))
            })
            opponent.resolves(damageSpell(30), you)
            you.life shouldBe 20
            opponent.resolves(damageSpell(30), you)
            you.hasLost shouldBe true
        }
        fact("gained, no longer, though it can still be exchanged") {
            you.controls(replacing(PreventLifeGain(EventPattern.LifeGainEvent(player = Player.Each), replacesOnly = true)))
            opponent.life = 10
            opponent.does(gainLife())
            you.does(opponent) { Effects.ExchangeLifeTotals(target = it) }
            listOf(you.life, opponent.life) shouldBe listOf(10, 10)
        }
        rule("616.1", "from a lifelink spell too, in the order its controller picks") {
            you.controls(replacing(ModifyLifeGain(multiplier = 2)))
            you.controls(replacing(ModifyLifeGain(multiplier = 1, modifier = 1)))
            you.resolves(instant(text = { keywords(Keyword.LIFELINK) }) { effect = Effects.DealDamage(3, EffectTarget.PlayerRef(Player.EachOpponent)) })
            chooseOption(0)
            resolve()
            (opponent.life to you.life) shouldBe (17 to 27)
        }
    }

    section("Drawing, discarding and searching") {
        fun Section.draw2(words: String, effect: ReplacementEffect, hand: Int, life: Int = 20) = fact(words) {
            you.controls(replacing(effect))
            you.does(Effects.DrawCards(2))
            listOf(you.hand.size, you.life) shouldBe listOf(hand, life)
        }
        draw2("one more", ModifyDrawAmount(1), hand = 3)
        draw2("not at all", PreventDraw(), hand = 0)
        draw2("something else, for each card", ReplaceDrawWith(gainLife()), hand = 0, life = 22)
        fact("discarded onto the library") {
            val card = you.holds(bear)
            you.controls(replacing(OptionalEffectDiscardDestination(CardDestination.ToZone(Zone.LIBRARY, placement = ZonePlacement.Top))))
            you.does(Effects.Discard(1))
            chooseOption(pending<ChooseOptionDecision>().options.indexOfFirst { "library" in it.lowercase() })
            you.library.first() shouldBe card
        }
        rule("701.23f", "a search reaches only the top cards") {
            you.controls(replacing(LimitLibrarySearch(SearchLibraryEvent(Player.EachOpponent), topCount = 2)))
            val prize = opponent.hasOnTopOfLibrary(bear)
            repeat(2) { opponent.hasOnTopOfLibrary(artifact()) }
            opponent.does(Patterns.Library.searchLibrary(creatures))
            pending<SelectCardsDecision>().options shouldBe emptyList()
            choose()
        }
        fact("something else, if you like, in your draw step") {
            you.controls(replacing(ReplaceDrawWith(gainLife(), optional = true, restrictions = listOf(Conditions.IsInStep(Step.DRAW)))))
            you.does(Effects.DrawCards(1))
            (decision to you.hand.size) shouldBe (null to 1)
            advanceToNextTurn()
            advanceTo(Step.UPKEEP, whose = you)
            advanceToDecision()
            yes()
            (you.life to you.hand.size) shouldBe (21 to 1)
        }
        rule("616.1", "two that draw one more while your hand is empty: only the first draw finds it empty") {
            repeat(2) { you.controls(replacing(ReplaceDrawWith(Effects.DrawCards(2) then Effects.LoseLife(1, EffectTarget.Controller), restrictions = listOf(Conditions.EmptyHand)))) }
            you.does(Patterns.Hand.discardHand())
            you.does(Effects.DrawCards(1))
            if (decision is ChooseOptionDecision) chooseOption(0)
            (you.hand.size to you.life) shouldBe (3 to 18)
        }
        fact("something else only if two or more cards would be drawn at once") {
            you.controls(replacing(ReplaceDrawWith(gainLife(), appliesTo = EventPattern.DrawCardsEvent(Player.EachOpponent, amount = 2))))
            val hand = opponent.hand.size
            opponent.does(Effects.DrawCards(1))
            (opponent.hand.size to you.life) shouldBe (hand + 1 to 20)
            opponent.does(Effects.DrawCards(2))
            opponent.hand.size shouldBe hand + 1
        }
        rule("614.11", "the draw of the draw step goes to someone else") {
            advanceTo(Step.UPKEEP, whose = opponent)
            you.does(opponent) { Effects.ReplaceDrawsThisTurn(Effects.DrawCards(1), player = it) }
            val (mine, theirs) = you.hand.size to opponent.hand.size
            advanceTo(Step.PRECOMBAT_MAIN)
            (you.hand.size - mine to opponent.hand.size - theirs) shouldBe (1 to 0)
        }
    }

    section("Keyword actions") {
        rule("701.22a", "scry, surveil or mill more") {
            you.controls(replacing(ModifyKeywordActionAmount(MillEvent(), multiplier = 2)))
            you.does(Patterns.Library.mill(2))
            you.graveyard.size shouldBe 5 // and the spell
            you.controls(replacing(ModifyKeywordActionAmount(ScryEvent(), modifier = 1)))
            you.does(Effects.Scry(1))
            pending<SelectCardsDecision>().options.size shouldBe 2
        }
        rule("701.34a", "proliferate twice") {
            val bear = you.controls(bear).withCounters(CounterType.PLUS_ONE_PLUS_ONE, 1)
            you.controls(replacing(RepeatKeywordAction(2, EventPattern.ProliferatedEvent())))
            you.does(Effects.Proliferate())
            repeat(2) { choose(bear) }
            bear.counters() shouldBe 3
        }
        rule("701.50a", "draw a card first, then connive") {
            you.controls(replacing(ModifyKeywordAction(gainLife(), ConnivedEvent(creatures.youControl()))))
            you.does(you.controls(bear)) { Effects.Connive(target = it) }
            you.life shouldBe 21
        }
        rule("701.48a", "do something else instead, even from the graveyard") {
            you.hasInGraveyard(creature(2, 2) {
                replacementEffect(ReplaceKeywordAction(gainLife(), LearnEvent(), activeZones = setOf(Zone.GRAVEYARD)))
            })
            you.does(Patterns.Mechanic.learn())
            you.life shouldBe 21
        }
        rule("701.25a", "surveil more") {
            you.controls(replacing(ModifyKeywordActionAmount(EventPattern.SurveilEvent(), modifier = 2)))
            you.does(Effects.Surveil(1))
            pending<SelectCardsDecision>().options.size shouldBe 3
        }
        rule("701.48a", "something else instead, if you like") {
            you.controls(replacing(ReplaceKeywordAction(gainLife(), LearnEvent(), optional = true)))
            you.does(Patterns.Mechanic.learn())
            yes()
            you.life shouldBe 21
        }
        rule("701.22a", "draw instead of scrying, without looking at anything") {
            you.controls(replacing(ReplaceKeywordAction(replacementEffect = Effects.DrawCards(DynamicAmounts.xValue()), appliesTo = EventPattern.ScryEvent())))
            val hand = you.hand.size
            you.does(Effects.Scry(2))
            (decision to you.hand.size) shouldBe (null to hand + 2)
        }
        rule("701.44a", "scry first, then explore") {
            you.controls(replacing(ModifyKeywordAction(prefixEffect = Effects.Scry(1), appliesTo = EventPattern.ExploredEvent(filter = Filter.Creature.youControl()))))
            val scout = you.controls(creature(1, 1))
            you.does(scout) { Effects.Explore(it) }
            decision shouldNotBe null
            scout.counters() shouldBe 0
        }
    }

    section("Countering and destroying") {
        fact("a spell that would be countered is exiled") {
            you.controls(replacing(ExileCounteredSpellInstead(then = gainLife())))
            val spell = opponent.casts(spell(gainLife()))
            you.resolves(counterSpell, spell)
            spell.zone shouldBe Zone.EXILE
            you.life shouldBe 21
        }
        rule("701.19b", "a permanent that would be destroyed regenerates") {
            val troll = you.controls(creature(2, 2) { replacementEffect(RegenerateInsteadOfDestruction()) })
            opponent.resolves(destroySpell, troll)
            listOf(troll.onBattlefield, troll.isTapped) shouldBe listOf(true, true)
        }
        rule("614.1a", "a permanent that would be destroyed does something else") {
            you.controls(replacing(ReplaceDestructionWith(gainLife(), DestroyEvent(creatures.youControl()))))
            val bear = you.controls(bear)
            opponent.resolves(destroySpell, bear)
            bear.onBattlefield shouldBe true
            you.life shouldBe 21
        }
    }

    section("Turns") {
        rule("500.7", "extra turns are skipped") {
            you.controls(replacing(SkipExtraTurns()))
            you.does(Effects.TakeExtraTurn())
            advanceTo(Step.UPKEEP)
            activePlayer shouldBe opponent
        }
        rule("614.10", "a turn may be skipped for something else") {
            val vault = opponent.controls(artifact {
                replacementEffect(OptionalSkipTurnWith(Effects.Untap(EffectTarget.Self), restrictions = listOf(Conditions.SourceIsTapped)))
            }, tapped = true)
            repeat(30) { if (decision == null) pass() }
            chooseOption(pending<ChooseOptionDecision>().options.indexOfFirst { "skip" in it.lowercase() })
            advanceTo(Step.UPKEEP)
            activePlayer shouldBe you
            vault.isTapped shouldBe false
        }
    }
})
