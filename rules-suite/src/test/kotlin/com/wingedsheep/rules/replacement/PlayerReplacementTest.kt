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
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.*
import io.kotest.matchers.collections.*
import io.kotest.matchers.string.shouldContain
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
        rule("614.1a", "add one of any kind to permanents your team controls", players = 4, format = Format.TwoHeadedGiant()) {
            you.controls(replacing(ModifyCounterPlacement(
                appliesTo = CounterPlacementEvent(recipient = Recipient.Object(Filter.Permanent.yourTeamControls()))
            )))
            val lands = seats.map { it.controls(land()) }
            for (target in lands) {
                thirdPlayer.does(target) { Effects.AddCounters(CounterType.CHARGE, 2, it) }
            }
            lands.map { it.counters(CounterType.CHARGE) } shouldBe listOf(3, 3, 2, 2)
        }
        fact("a suspended card isn't a permanent, so it gets no extra time counter") {
            you.controls(replacing(ModifyCounterPlacement(
                appliesTo = CounterPlacementEvent(recipient = Recipient.Object(Filter.Permanent.yourTeamControls()))
            )))
            val cards = listOf(you, opponent).map { it.hasInExile(creature(1, 1)) }
            for (card in cards) you.does(card) { Effects.Suspend(it, 2) }
            cards.map { it.counters(CounterType.TIME) } shouldBe listOf(2, 2)
        }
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
        rule("616.1", "you have the one more made first, so that it is multiplied with the rest") {
            you.controls(replacing(oneMoreTreasure))
            you.controls(replacing(MultiplyTokenCreation()))
            you.does(Effects.CreateTreasure(1))
            you.made("Treasure") shouldBe (1 + 1) * 2
        }
        rule("616.1", "that many more are multiplied once with the rest, whichever of them the multiplier names") {
            you.controls(replacing(CreateAdditionalToken("Frog", scale = AdditionalTokenScale.PER_MATCHING_TOKEN)))
            you.controls(replacing(MultiplyTokenCreation(3, making(creatures))))
            you.does(Effects.CreateTokensTogether(Effects.CreateTreasure(1), Effects.CreateToken(1, 1, creatureTypes = setOf("Rat"))))
            (you.made("Treasure") to you.creatures.size) shouldBe (1 to (1 + 2) * 3)
        }
    }

    section("Twice as many, by whatever instruction, each entering with its own choices") {
        val picksColor = creature(2, 2) { replacementEffect(EntersWithChoice(ChoiceType.COLOR)) }
        /** With a doubler of yours, [make] creates two copies of your creature. */
        fun Section.twoCopies(words: String, make: Game.(Obj) -> Unit) = rule("614.1a", words) {
            you.controls(replacing(MultiplyTokenCreation()))
            for ((model, choices) in listOf(bear to 0, picksColor to 2)) {
                val before = you.tokens.size
                make(you.controls(model))
                repeat(choices) { chooseColor(Color.RED) }
                resolve()
                decision shouldBe null
                you.tokens.size shouldBe before + 2
            }
        }
        twoCopies("copies of a creature you choose") { model ->
            you.does(Effects.CreateTokenCopyOfChosenPermanent(Filter.Creature.nontoken()))
            if (decision is SelectCardsDecision) choose(model)
        }
        twoCopies("copies of the equipped creature") { model ->
            val sword = you.controls(equipment { activatedAbility { cost = Costs.Free; effect = Effects.CreateTokenCopyOfTarget(EffectTarget.EquippedCreature) } })
            you.does(sword, model) { e, c -> Effects.AttachTargetEquipmentToCreature(e, c) }
            you.activates(sword, index = 1)
            resolve()
        }
        rule("303.7a", "Auras, though of two Roles only the later stays") {
            you.controls(replacing(MultiplyTokenCreation()))
            you.does(you.controls(land())) { Effects.CreateAuraToken("Settlement", it) }
            you.tokens.size shouldBe 2
            you.controls(enchantment { triggeredAbility { trigger = Triggers.a(Filter.Enchantment).enters(); effect = gainLife() } })
            you.does(you.controls(bear)) { Effects.CreateRoleToken("Monster Role", it) }
            resolve()
            you.tokens.map { it.name } shouldBe listOf("Settlement", "Settlement", "Monster Role")
            you.life shouldBe 22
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
        /** You make a copy of each other permanent the opponent controls, oldest first. */
        val copyTheirs = Effects.ForEachInGroup(Group(Filter.Permanent.opponentControls())) { Effects.CreateTokenCopyOfTarget(it) }
        val counterDoubler = creature(1, 1) {
            replacementEffect(ScaleCounterPlacement(appliesTo = EventPattern.CounterPlacementEvent(counterType = null, recipient = Recipient.PermanentYouControl)))
        }
        fun saga(text: CardBuilder.() -> Unit = {}) = permanent("Enchantment — Saga") { (1..4).forEach { sagaChapter(it) { effect = Effects.Nothing } }; text() }
        rule("614.12", "one that doubles counters doubles neither the loyalty nor the lore counters of the rest") {
            opponent.controls(counterDoubler)
            opponent.controls(planeswalker(3))
            opponent.controls(saga())
            opponent.controls(saga { replacementEffect(EntersWithChoice(ChoiceType.COLOR)) })
            you.does(copyTheirs)
            chooseColor(Color.RED)
            resolve()
            you.tokens.map { it.counters(CounterType.LOYALTY) to it.counters(CounterType.LORE) } shouldBe listOf(0 to 0, 3 to 0, 0 to 1, 0 to 1)
            you.does(opponent.controls(planeswalker(3))) { Effects.CreateTokenCopyOfTarget(it) }
            you.tokens.last().counters(CounterType.LOYALTY) shouldBe 6
        }
        rule("614.12", "nor the counters riot gives the rest, their own or given to them") {
            for (granted in listOf(false, true)) {
                if (granted) you.controls(static(GrantKeyword(Keyword.RIOT, Group(creatures.youControl()))))
                val doubler = opponent.controls(counterDoubler)
                val rioter = opponent.controls(if (granted) bear else creature(2, 2) { riot() })
                you.does(copyTheirs)
                while (decision != null) chooseOption("counter")
                resolve()
                you.tokens.map { it.counters() } shouldBe if (granted) listOf(1, 1) else listOf(0, 1)
                you.does(Effects.DestroyAll(creatures))
                listOf(doubler, rioter).none { it.onBattlefield } shouldBe true
            }
        }
        rule("614.12", "one that forbids counters keeps neither lore counters nor riot's from the rest") {
            you.controls(static(GrantKeyword(Keyword.RIOT, Group(creatures.youControl()))))
            opponent.controls(static(CantReceiveCounters(Group(Filter.Permanent.youControl()))))
            opponent.controls(saga())
            opponent.controls(saga { replacementEffect(EntersWithChoice(ChoiceType.COLOR)) })
            opponent.controls(bear)
            you.does(copyTheirs)
            chooseColor(Color.RED)
            chooseOption("counter")
            resolve()
            you.tokens.map { it.counters(CounterType.LORE) to it.counters() } shouldBe listOf(0 to 0, 1 to 0, 1 to 0, 0 to 1)
            (you.tokens.last() has Keyword.HASTE) shouldBe false
            you.does(opponent.controls(saga())) { Effects.CreateTokenCopyOfTarget(it) }
            you.tokens.last().counters(CounterType.LORE) shouldBe 0
        }

        /** The next time creatures enter this turn, they enter as copies of [model]. */
        fun Game.nextEnterAs(model: Obj) = you.does(model) {
            Effects.GrantReplacementEffect(EntersAsCopy(optional = false, copyOf = it, appliesTo = entering), EffectTarget.Self, Duration.NextUse("creatures enter"))
        }
        rule("614.1c", "the next time creatures enter, all of them do so as copies of another, and then no more") {
            nextEnterAs(opponent.controls(creature(7, 7)))
            repeat(2) { you.controls(bear) }
            you.does(Effects.ForEachInGroup(Group(creatures.youControl())) { Effects.CreateTokenCopyOfTarget(it) } then Effects.CreateToken(1, 1, creatureTypes = setOf("Rat")))
            you.tokens.map { it.stats } shouldBe listOf(7 to 7, 7 to 7, 1 to 1)
        }
        rule("614.1c", "all of them, and then no more, when they are asked something on the way") {
            nextEnterAs(opponent.controls(creature(7, 7) { replacementEffect(EntersWithChoice(ChoiceType.COLOR)) }))
            repeat(2) { you.controls(bear) }
            you.does(Effects.ForEachInGroup(Group(creatures.youControl())) { Effects.CreateTokenCopyOfTarget(it) } then Effects.CreateToken(1, 1, creatureTypes = setOf("Rat")))
            repeat(2) { chooseColor(Color.RED) }
            resolve()
            you.tokens.map { it.stats } shouldBe listOf(7 to 7, 7 to 7, 1 to 1)
        }

        /** "As long as you control three or more creatures, this has 'When this enters, you get {E}.'" */
        fun CardBuilder.inCompany() = staticAbility {
            ability = ConditionalStaticAbility(
                GrantTriggeredAbility(grantedTriggeredAbility { trigger = Triggers.self.enters(); effect = Effects.GetEnergy(1) }, Group.source()),
                Conditions.YouControlAtLeast(3, creatures),
            )
        }
        for ((words, last) in listOf("" to bear, ", also when the last is asked something" to creature(2, 2) { replacementEffect(EntersWithChoice(ChoiceType.COLOR)) })) {
            rule("603.6a", "the first has an enters ability it has only among three creatures$words") {
                opponent.controls(creature(1, 1) { inCompany() })
                opponent.controls(bear)
                opponent.controls(last)
                you.does(copyTheirs)
                if (last !== bear) chooseColor(Color.RED)
                resolve()
                you.counters(CounterType.ENERGY) shouldBe 1
            }
        }
        rule("603.6a", "each sees the others enter, also when a question comes between them") {
            val watcher: CardBuilder.() -> Unit = { triggeredAbility { trigger = Triggers.another(creatures).enters(); effect = Effects.GetEnergy(1) } }
            opponent.controls(creature(1, 1, text = watcher))
            opponent.controls(creature(1, 1) { watcher(); replacementEffect(EntersWithDevour(1)) })
            you.controls(creature(3, 3))
            you.does(Effects.ForEachInGroup(Group(creatures.opponentControls())) { Effects.CreateTokenCopyOfTarget(it) })
            choose()
            resolve()
            you.counters(CounterType.ENERGY) shouldBe 2
        }

        val devourer = creature(5, 5) { replacementEffect(EntersWithDevour(1)) }
        rule("614.13a", "none is offered another to devour, nor as the price to enter") {
            opponent.controls(bear)
            opponent.controls(devourer)
            opponent.controls(creature(6, 6) { replacementEffect(EntersOnlyIfPaid(Costs.pay.Sacrifice(Filter.Creature))) })
            you.does(copyTheirs)
            decision shouldBe null
            you.tokens.map { it.stats } shouldBe listOf(2 to 2, 5 to 5)
        }
        rule("614.13a", "what is made with a token that devours by its own text isn't offered to it") {
            repeat(2) { opponent.controls(bear) }
            you.does(Effects.ForEachInGroup(Group(creatures)) { Effects.CreateToken(3, 3, creatureTypes = setOf("Dragon"), devour = EntersWithDevour(1)) })
            decision shouldBe null
            you.tokens.size shouldBe 2
        }
        rule("614.12a", "none is offered another as the creature it copies, or chooses as it enters") {
            val old = you.hasInGraveyard(bear)
            val clone = you.hasInGraveyard(creature(0, 1) { replacementEffect(EntersAsCopy()) })
            val friend = you.hasInGraveyard(creature(3, 3) { replacementEffect(EntersWithChoice(ChoiceType.CREATURE_ON_BATTLEFIELD)) })
            you.does(Effects.Pipeline {
                run(Effects.ForEachInCollection(gather(Zone.GRAVEYARD, filter = creatures), Effects.CreateTokenCopyOfTarget(EffectTarget.IterationEntity)))
            })
            decision shouldBe null
            listOf(old, clone, friend).all { it.inGraveyard } shouldBe true
            you.tokens.map { it.stats } shouldBe listOf(2 to 2, 0 to 1, 3 to 3)
        }
        rule("303.4f", "none is offered another to enchant") {
            val old = opponent.controls(bear)
            you.resolves(aura { staticAbility { ability = ModifyStats(1, 1) } }, old)
            you.does(Effects.ForEachInGroup(Group(Filter.Permanent)) { Effects.CreateTokenCopyOfTarget(it) })
            pending<ChooseTargetsDecision>().legalTargets.values.flatten() shouldBe listOf(old.id)
            chooseTargets(old)
            old.stats shouldBe (4 to 4)
        }

        /** You copy the opponent's [devourer], which devours [meal], and then what else they control. */
        fun Game.youCopyDevouring(meal: Obj, saving: Boolean = false) {
            you.does(copyTheirs)
            if (saving) saveAndLoad()
            choose(meal)
        }
        for (saving in listOf(false, true)) {
            rule("614.4", "a doubler the first devours still doubles the rest${if (saving) ", in a saved game" else ""}") {
                val doubler = you.controls(with(MultiplyTokenCreation()))
                opponent.controls(devourer)
                opponent.controls(bear)
                youCopyDevouring(doubler, saving)
                doubler.onBattlefield shouldBe false
                you.tokens.map { it.stats } shouldBe listOf(6 to 6, 5 to 5, 2 to 2, 2 to 2)
                you.does(twoTokens)
                you.tokens.size shouldBe 6
            }
        }
        rule("614.12", "what the first devours still has the rest enter tapped, and with counters, if it did before") {
            val lord = you.controls(creature(1, 1) {
                replacementEffect(PermanentsEnterTapped(entering))
                replacementEffect(EntersWithCounters(count = 1, otherOnly = true))
            })
            you.controls(replacing(CreateAdditionalToken("Frog")))
            opponent.controls(devourer)
            opponent.controls(bear)
            opponent.controls(creature(3, 3) { replacementEffect(EntersWithCounters(count = 2, selfOnly = true, condition = Conditions.YouControl(creatures.nontoken()))) })
            youCopyDevouring(lord)
            lord.onBattlefield shouldBe false
            you.creatures.map { it.isTapped } shouldBe List(you.creatures.size) { true }
            you.tokens.filter { it.name != "Frog" }.map { it.counters() } shouldBe listOf(2, 1, 3)
        }
        fact("how many is settled before the first devours one of those counted") {
            val meals = List(2) { you.controls(bear) }
            opponent.controls(devourer)
            opponent.controls(artifact())
            you.does(Effects.ForEachInGroup(Group(Filter.Permanent.opponentControls())) {
                Effects.CreateTokenCopyOfTarget(it, count = DynamicAmounts.battlefield(Player.You, creatures).count())
            })
            choose(meals[0])
            choose(meals[1])
            you.tokens.size shouldBe 4
        }
        rule("608.2h", "one the first devours is still copied") {
            you.controls(devourer)
            val meal = you.controls(bear)
            you.does(Effects.ForEachInGroup(Group(creatures)) { Effects.CreateTokenCopyOfTarget(it) })
            choose(meal)
            you.tokens.map { it.stats to it.counters() } shouldBe listOf((6 to 6) to 1, (2 to 2) to 0)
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
        life("lose twice as much, when they pay it", ModifyLifeLoss(2), Effects.PayLife(2), life = 16)
        life("lose twice as much, when it's set lower", ModifyLifeLoss(2), Effects.SetLifeTotal(15, EffectTarget.Controller), life = 10)
        rule("608.2h", "gain twice as much when everyone's is set to the highest, which the others don't follow") {
            you.controls(replacing(ModifyLifeGain()))
            you.life = 10
            you.does(Effects.SetLifeTotal(
                DynamicAmounts.greatestAmongPlayers(DynamicAmounts.lifeTotal(Player.You), Player.Each), EffectTarget.PlayerRef(Player.Each)))
            listOf(you.life, opponent.life) shouldBe listOf(30, 20)
        }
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
        for (explicit in listOf(false, true)) {
            fact("choose between a one-use grant and a permanent for ${if (explicit) "an explicit" else "a lethal"} loss") {
                you.controls(enchantment {
                    replacementEffect(ReplaceGameLossWith(Effects.Exile(EffectTarget.Self) then Effects.SetLifeTotal(8)))
                })
                you.resolves(instant {
                    effect = Effects.GrantReplacementEffect(
                        ReplaceGameLossWith(Effects.SetLifeTotal(3)), duration = Duration.NextUse("you would lose")
                    )
                })
                if (explicit) you.does(Effects.LoseGame()) else opponent.resolves(damageSpell(20), you)
                chooseOption(if (explicit) 0 else 1)
                you.life shouldBe if (explicit) 8 else 3
                you.does(Effects.LoseGame())
                you.life shouldBe if (explicit) 3 else 8
                you.does(Effects.LoseGame())
                you.hasLost shouldBe true
            }
        }
        /** Two sources that each save you by exiling themselves, dealt a loss of all your life. */
        fun Game.twoShields() = List(2) {
            you.controls(creature(2, 2) {
                replacementEffect(ReplaceGameLossWith(Effects.Exile(EffectTarget.Self, fromZone = Zone.BATTLEFIELD) then Effects.SetLifeTotal(7)))
            })
        }
        fun loseAllLife() = Effects.LoseLife(20, EffectTarget.Controller)
        rule("104.3a", "concede while choosing a replacement, and the game is over") {
            twoShields()
            you.does(loseAllLife())
            pending<ChooseOptionDecision>().playerId shouldBe you.id
            driver.submit(Concede(you.id)).error shouldBe null
            state.gameOver shouldBe true
            state.winnerId shouldBe opponent.id
        }
        rule("104.3a", "the player choosing a replacement can leave a game that goes on", players = 3) {
            twoShields()
            you.does(loseAllLife())
            driver.submit(Concede(you.id)).error shouldBe null
            you.hasLost shouldBe true
            decision shouldBe null
            state.gameOver shouldBe false
        }
        rule("104.3a", "another player can concede while the choice stays open", players = 3) {
            val shields = twoShields()
            you.does(loseAllLife())
            driver.submit(Concede(thirdPlayer.id)).error shouldBe null
            pending<ChooseOptionDecision>().playerId shouldBe you.id
            state.gameOver shouldBe false
            chooseOption(0)
            you.life shouldBe 7
            shields.count { it.onBattlefield } shouldBe 1
        }
        for (exile in listOf(true, false)) {
            rule("704.3", "a chosen source dying in the same pass goes to ${if (exile) "exile" else "the graveyard"} if you like") {
                val shields = twoShields()
                you.does(shields[0]) { Effects.DealDamage(2, it) then loseAllLife() }
                val question = pending<ChooseOptionDecision>()
                chooseOption(question.optionCardIds!!.entries.single { it.value == listOf(shields[0].id) }.key)
                if (exile) yes() else no()
                you.life shouldBe 7
                shields.map { it.zone } shouldBe listOf(if (exile) Zone.EXILE else Zone.GRAVEYARD, Zone.BATTLEFIELD)
            }
        }
        fact("the next loss this turn is replaced only once, even after the spell is exiled") {
            you.hasOnTopOfLibrary(artifact())
            you.resolves(instant {
                effect = Effects.GrantReplacementEffect(
                    ReplaceGameLossWith(Effects.DrawCards(1) then Effects.SetLifeTotal(1)),
                    duration = Duration.NextUse("you would lose the game")
                ) then Effects.Exile(EffectTarget.Self)
            })
            opponent.resolves(damageSpell(20), you)
            listOf(you.life, you.hand.size, you.exile.size) shouldBe listOf(1, 1, 1)
            opponent.resolves(damageSpell(1), you)
            you.hasLost shouldBe true
        }
        fact("gained, no longer, though it can still be exchanged") {
            you.controls(replacing(PreventLifeGain(EventPattern.LifeGainEvent(player = Player.Each), replacesOnly = true)))
            opponent.life = 10
            opponent.does(gainLife())
            you.does(opponent) { Effects.ExchangeLifeTotals(target = it) }
            listOf(you.life, opponent.life) shouldBe listOf(10, 10)
        }
        fun Game.exchangesWithToughness(toughness: Int): Pair<Int, Int?> {
            val tree = you.controls(creature(0, toughness) {
                activatedAbility { cost = Costs.Free; effect = Effects.ExchangeLifeAndStat(stat = CreatureStat.TOUGHNESS) }
            })
            you.activates(tree)
            resolve()
            return you.life to tree.toughness
        }
        rule("701.12g", "lost twice over, when exchanged for a lower toughness") {
            you.controls(replacing(ModifyLifeLoss(2)))
            exchangesWithToughness(13) shouldBe (6 to 20)
        }
        rule("119.7", "not exchanged for a higher toughness, when it can't be gained") {
            you.controls(replacing(PreventLifeGain()))
            exchangesWithToughness(25) shouldBe (20 to 25)
        }
        rule("119.8", "not exchanged for a lower toughness, when it can't be lost") {
            you.controls(static(PlayersCantLoseLife()))
            exchangesWithToughness(13) shouldBe (20 to 13)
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

    section("Life a spell or ability makes its controller gain") {
        val loseItInstead = replacing(ReplaceLifeGainWith(
            Effects.LoseLife(DynamicAmounts.replacementLifeGainAmount(), EffectTarget.PlayerRef(Player.TriggeringPlayer)),
            LifeGainEvent(Player.Each, cause = LifeChangeCause.OwnSpellOrAbility),
        ))
        val lifelinker = creature(3, 3, Keyword.LIFELINK)

        /** What [happens] while an opponent controls the replacement leaves you and them at [life], from 20 each. */
        fun Section.instead(words: String, life: Pair<Int, Int>, cr: String? = null, happens: Game.() -> Unit) {
            val body: Game.() -> Unit = {
                opponent.controls(loseItInstead)
                happens()
                (you.life to opponent.life) shouldBe life
            }
            if (cr == null) fact(words, body = body) else rule(cr, words, body = body)
        }

        instead("is lost, from a spell", life = 17 to 20) { you.does(gainLife(3)) }
        instead("is lost, from an activated ability, whoever controls it", life = 20 to 17) {
            opponent.activates(opponent.controls(artifact { activatedAbility { cost = Costs.Free; effect = gainLife(3) } }))
            resolve()
        }
        instead("is lost, from a triggered ability", life = 17 to 20) {
            you.resolves(artifact { triggeredAbility { trigger = Triggers.self.enters(); effect = gainLife(3) } })
        }
        instead("is lost, from a delayed triggered ability", life = 17 to 20) {
            you.does(Effects.CreateDelayedTrigger(gainLife(3), step = Step.END))
            you.life shouldBe 20
            advanceTo(Step.END)
            resolve()
        }
        instead("is lost, from a static ability's replacement", life = 18 to 20) {
            you.controls(replacing(ReplaceDrawWith(gainLife(2))))
            you.does(Effects.DrawCards(1))
        }
        instead("is lost, from what a static ability makes them gain rather than lose", life = 19 to 20) {
            you.controls(replacing(GainLifeInsteadOfLosingLife(LifeLossOrigin.RADIATION)))
            opponent.does(you) { Effects.AddCounters(CounterType.RAD, 1, it) }
            advanceTo(Step.UPKEEP, opponent)
            advanceTo(Step.DRAW, you)
            you.hasOnTopOfLibrary(bear)
            advanceTo(Step.PRECOMBAT_MAIN, you)
            resolve()
        }
        instead("is lost, from a static ability's addition to a creature dying", life = 18 to 20) {
            you.controls(replacing(RedirectZoneChangeWith(
                newDestination = Zone.EXILE, additionalEffect = gainLife(2),
                appliesTo = EventPattern.ZoneChangeEvent(Filter.Creature.opponentControls(), from = Zone.BATTLEFIELD, to = Zone.GRAVEYARD),
            )))
            opponent.resolves(destroySpell, opponent.controls(bear))
        }
        for ((first, life) in listOf(0 to 17, 1 to 20)) {
            instead("is lost or not gained at all, as they choose${if (first == 0) "" else " otherwise"}", life = life to 20, cr = "616.1") {
                opponent.controls(replacing(PreventLifeGain(LifeGainEvent(Player.Each), replacesOnly = true)))
                you.does(gainLife(3))
                chooseOption(first)
                resolve()
            }
        }
        instead("is lost only by its controller, when each player may gain life", life = 17 to 23) {
            you.does(Effects.ForEachPlayer(Player.Each, Effects.May(gainLife(3))))
            saveAndLoad()
            yes()
            saveAndLoad()
            yes()
        }
        instead("is lost only by its controller, when each player gains life", life = 17 to 23) {
            you.does(Effects.GainLife(3, EffectTarget.PlayerRef(Player.Each)))
        }
        instead("is lost only by its controller, when each player does it in turn", life = 17 to 23) {
            you.does(Effects.ForEachPlayer(Player.Each, gainLife(3)))
        }
        instead("is gained as usual by another player", life = 20 to 23) {
            you.does(opponent) { Effects.GainLife(3, it) }
        }
        instead("is gained as usual by another player, to pay a cost", life = 20 to 23) {
            you.resolves(instant(text = { additionalCost(Costs.additional.OthersGainLife(3)) }) { effect = Effects.Nothing })
        }
        instead("is gained as usual by another player, who wins it in an auction", life = 20 to 23) {
            you.does(Effects.OpenLifeBid(onWin = gainLife(5), participant = Player.Each, openingBid = 0, anyWinner = true))
            yes()
            chooseNumber(2)
            no()
            resolve()
        }
        instead("is lost by the owner of what it exiles, only when that's its controller", life = 16 to 24) {
            for (owner in seats) you.does(owner.controls(bear)) { Effects.GainLife(4, EffectTarget.PlayerRef(Player.OwnerOf("target creature"))) }
        }
        instead("is lost, when it drains", life = 17 to 17) { you.does(Effects.DrainLife(3)) }
        instead("is lost, when it sets their life total higher", life = 10 to 20, cr = "119.5") {
            you.does(Effects.SetLifeTotal(30, EffectTarget.Controller))
        }
        instead("is lost, when it exchanges life totals", life = 14 to 20, cr = "701.12c") {
            opponent.life = 26
            you.does(opponent) { Effects.ExchangeLifeTotals(target = it) }
        }
        instead("isn't what the other player gains in the exchange", life = 14 to 20, cr = "701.12c") {
            opponent.life = 14
            you.does(opponent) { Effects.ExchangeLifeTotals(target = it) }
        }
        instead("is lost, when it redistributes life totals", life = 14 to 20) {
            opponent.life = 26
            you.does(Effects.RedistributeLifeTotals())
            chooseOption(0)
        }
        instead("is lost, when it exchanges a life total with a toughness", life = 15 to 20, cr = "701.12g") {
            val tree = you.controls(creature(0, 25) {
                activatedAbility { cost = Costs.Free; effect = Effects.ExchangeLifeAndStat(stat = CreatureStat.TOUGHNESS) }
            })
            you.activates(tree)
            resolve()
            tree.stats shouldBe (0 to 20)
        }
        instead("is lost, from lifelink on damage a spell deals", life = 17 to 17, cr = "120.3f") {
            you.resolves(instant(text = { keywords(Keyword.LIFELINK) }) { effect = Effects.DealDamage(3, EffectTarget.PlayerRef(Player.EachOpponent)) })
        }
        instead("is lost, from lifelink on damage a creature's ability deals", life = 17 to 17, cr = "120.3f") {
            you.activates(you.controls(creature(3, 3, Keyword.LIFELINK) {
                activatedAbility { cost = Costs.Free; effect = Effects.DealDamage(3, EffectTarget.PlayerRef(Player.EachOpponent)) }
            }))
            resolve()
        }
        instead("is lost, from lifelink, once the damage is changed as chosen", life = 13 to 13, cr = "120.3f") {
            you.controls(replacing(DoubleDamage(appliesTo = DamageEvent())))
            you.controls(replacing(ModifyDamageAmount(1, appliesTo = DamageEvent())))
            you.casts(instant(text = { keywords(Keyword.LIFELINK) }) { effect = Effects.DealDamage(3, EffectTarget.PlayerRef(Player.EachOpponent)) })
            advanceToDecision()
            saveAndLoad()
            chooseOption(0)
            resolve()
        }
        instead("is lost, from lifelink on damage divided as it's dealt", life = 17 to 20, cr = "120.3f") {
            val dealer = you.controls(lifelinker)
            val pack = List(2) { opponent.controls(creature(1, 9, type = "Creature — Wolf")) }
            you.does(dealer) { Effects.Pipeline { run(Effects.DistributeDamageAmongCollection(Amount.Fixed(3), gather(Filter.Creature.withSubtype("Wolf")), it)) } }
            distribute(pack[0] to 1, pack[1] to 2)
        }
        for (dealer in listOf("their own", "another player's")) {
            instead("is gained from lifelink in a fight only when the spell is $dealer", life = if (dealer == "their own") 17 to 20 else 23 to 20, cr = "120.3f") {
                val mine = you.controls(lifelinker)
                val theirs = opponent.controls(creature(0, 9))
                (if (dealer == "their own") you else opponent).does(mine, theirs) { a, b -> Effects.Fight(a, b) }
            }
        }
        instead("isn't what lifelink on combat damage gives", life = 23 to 17, cr = "510.2") {
            attack(you.controls(lifelinker))
            combatDamage()
        }
        val preventToGain = Effects.PreventDamage(amount = Amount.Fixed(3), gainLifeFromPrevented = true)
        instead("is lost, for a spell's damage their spell prevents", life = 17 to 20) {
            you.does(preventToGain)
            opponent.resolves(damageSpell(3), you)
        }
        instead("is lost, for combat damage their spell prevents", life = 17 to 20) {
            val attacker = opponent.controls(creature(3, 3))
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            you.does(preventToGain)
            attack(attacker)
            combatDamage()
        }
        for ((first, life) in listOf(0 to 14, 1 to 17)) {
            rule("616.1", "is ${if (first == 0) "doubled and then lost" else "lost, with nothing left to double"}, as they choose") {
                you.controls(replacing(ModifyLifeGain(2)))
                opponent.controls(loseItInstead)
                you.does(Effects.GainLife(3, EffectTarget.PlayerRef(Player.Each)))
                chooseOption(first)
                resolve()
                (you.life to opponent.life) shouldBe (life to 23)
            }
            rule("616.1", "is ${if (first == 0) "doubled and then lost" else "lost, with nothing left to double"}, from a lifelink spell") {
                you.controls(replacing(ModifyLifeGain(2)))
                opponent.controls(loseItInstead)
                you.resolves(instant(text = { keywords(Keyword.LIFELINK) }) { effect = Effects.DealDamage(3, EffectTarget.PlayerRef(Player.EachOpponent)) })
                chooseOption(first)
                resolve()
                (you.life to opponent.life) shouldBe (life to 17)
            }
        }
        rule("616.1", "isn't what combat lifelink gives, once they order what else changes it") {
            you.controls(replacing(ModifyLifeGain(2)))
            you.controls(replacing(ModifyLifeGain(1, 1)))
            opponent.controls(loseItInstead)
            attack(you.controls(lifelinker))
            advanceToDecision()
            saveAndLoad()
            chooseOption(0)
            combatDamage()
            you.life shouldBe 27
        }
        rule("614.5", "is lost once, whatever else would make them lose it") {
            repeat(2) { you.controls(loseItInstead) }
            you.controls(replacing(ReplaceLifeGainWith(
                Effects.LoseLife(DynamicAmounts.replacementLifeGainAmount(), EffectTarget.PlayerRef(Player.TriggeringPlayer)),
                LifeGainEvent(Player.EachOpponent),
            )))
            opponent.does(gainLife(3))
            chooseOption(0)
            resolve()
            opponent.life shouldBe 17
        }
        fact("can be all that changes in amount") {
            you.controls(replacing(ModifyLifeGain(2, appliesTo = LifeGainEvent(Player.You, cause = LifeChangeCause.OwnSpellOrAbility))))
            you.does(gainLife(3))
            opponent.does(you) { Effects.GainLife(3, it) }
            you.life shouldBe 29
        }
        fact("can be all that isn't gained") {
            you.controls(replacing(ModifyLifeGain(multiplier = 0, appliesTo = LifeGainEvent(Player.You, cause = LifeChangeCause.OwnSpellOrAbility))))
            you.does(gainLife(3))
            you.life shouldBe 20
            opponent.does(you) { Effects.GainLife(3, it) }
            you.life shouldBe 23
            shouldThrow<IllegalArgumentException> { PreventLifeGain(LifeGainEvent(cause = LifeChangeCause.OwnSpellOrAbility)) }
        }
        fact("can't narrow what one or more players lose at once") {
            shouldThrow<IllegalArgumentException> { Triggers.you.losesLife(batch = true, cause = LifeChangeCause.OwnSpellOrAbility) }
        }
        fact("can be all that sets off an ability") {
            you.controls(enchantment { countsEach(Triggers.you.gainsLife(cause = LifeChangeCause.OwnSpellOrAbility)) })
            opponent.does(you) { Effects.GainLife(3, it) }
            attack(you.controls(lifelinker))
            combatDamage()
            you.counters(CounterType.ENERGY) shouldBe 0
            you.does(gainLife(3))
            you.counters(CounterType.ENERGY) shouldBe 1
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
        fact("a card off the library of an opponent the drawing player picks, for each card", players = 3) {
            you.controls(replacing(ReplaceDrawWith(
                Effects.Pipeline {
                    run(Effects.ChooseOpponent())
                    exile(gather(CardSource.TopOfLibrary(1, Player.ChosenOpponent)))
                },
                appliesTo = EventPattern.DrawEvent(Player.Each),
            )))
            thirdPlayer.does(Effects.DrawCards(2))
            for (picked in listOf(opponent, you)) {
                decision!!.playerId shouldBe thirdPlayer.id
                chooseOption("$picked")
            }
            resolve()
            listOf(you, opponent, thirdPlayer).map { it.exile.size } shouldBe listOf(1, 1, 0)
            thirdPlayer.hand.size shouldBe 0
        }
        fact("an empty-library replacement puts counters on its source for each remaining draw") {
            val source = you.controls(creature(1, 1) {
                replacementEffect(ReplaceDrawWith(
                    replacementEffect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 5, EffectTarget.Self),
                    restrictions = listOf(Exists(player = Player.You, zone = Zone.LIBRARY, negate = true))
                ))
            })
            you.does(Patterns.Library.mill(you.library.size - 1))
            you.does(Effects.DrawCards(3))
            you.hand.size shouldBe 1
            source.counters() shouldBe 10
            you.hasLost shouldBe false
        }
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
        fact("nothing at all, if you like: the offer is to skip the draw") {
            you.controls(replacing(ReplaceDrawWith(Effects.Nothing, optional = true)))
            you.does(Effects.DrawCards(1))
            pending<YesNoDecision>().prompt shouldContain "you may skip that draw instead"
            yes()
            you.hand.size shouldBe 0
        }
        val doubler = replacing(ReplaceDrawWith(Effects.DrawCards(2)))
        val offer = replacing(ReplaceDrawWith(gainLife(), optional = true))
        for (inDrawStep in listOf(false, true)) {
            val where = if (inDrawStep) "in your draw step" else "from a spell"
            rule("616.1", "one you must use before one you may, which is then offered for both its draws, $where") {
                listOf(doubler, offer).forEach { you.controls(it) }
                if (inDrawStep) {
                    advanceToNextTurn()
                    advanceTo(Step.UPKEEP, whose = you)
                    advanceToDecision()
                } else you.does(Effects.DrawCards(1))
                val hand = you.hand.size
                chooseOption(doubler.name)
                yes()
                no()
                (you.life to you.hand.size) shouldBe (21 to hand + 1)
                decision shouldBe null
                advanceTo(Step.END)
            }
        }
        rule("616.1", "one you may use before one you must, which then has nothing left to replace") {
            listOf(doubler, offer).forEach { you.controls(it) }
            you.does(Effects.DrawCards(1))
            chooseOption(offer.name)
            Triple(decision, you.life, you.hand.size) shouldBe Triple(null, 21, 0)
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
