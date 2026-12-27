package com.wingedsheep.rules.effects

import com.wingedsheep.engine.core.*
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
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
import io.kotest.matchers.string.shouldNotContain
import com.wingedsheep.sdk.scripting.GameObjectFilter as Filter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter as Group
/**
 * Words changed in a replacement effect, in a spell, and in what something entering says.
 * The other abilities are in [CharacteristicsTest].
 */
class ChangedTextTest : RulesTest({

    val (red, blue, green) = listOf(Color.RED, Color.BLUE, Color.GREEN)
    val creatures = Filter.Creature
    fun cost(vararg colors: Color) = colors.joinToString("") { "{${it.symbol}}" }
    fun bear(vararg colors: Color, text: CardBuilder.() -> Unit = {}) = creature(2, 2, cost = cost(*colors).ifEmpty { "{0}" }, text = text)
    fun of(color: Color) = Filter.Creature.withColor(color)
    fun spells(color: Color) = Filter.Any.withColor(color)
    fun control(color: Color) = Conditions.YouControl(of(color))
    fun lifePer(color: Color) = Effects.GainLife(DynamicAmounts.battlefield(Player.You, of(color)).count())
    fun swirl() = enchantment { replacementEffect(EntersWithChoice(ChoiceType.COLOR)); staticAbility { ability = ChangeAllColorWordsToChosenColor } }

    fun Game.recolor(it: Obj, from: Color, to: Color, duration: Duration = Duration.EndOfTurn) {
        you.does(it) { Effects.ChangeWordInText(setOf(TextWordCategory.COLOR_WORD), it, duration) }
        changeWord(from.displayName, to.displayName)
    }
    /** Red to blue, then green to red: so "green" now says red, and would say blue if a word changed twice. */
    fun Game.reword(it: Obj, duration: Duration = Duration.EndOfTurn) {
        recolor(it, red, blue, duration)
        recolor(it, green, red, duration)
    }
    fun Game.everyWordBecomes(color: Color): Obj = you.casts(swirl()).also { resolve(); chooseColor(color) }
    /** Whether [asked] of the game, which is left as it was. */
    fun <T> Game.wouldBe(asked: () -> T): T {
        val before = state
        return try { asked() } finally { driver.replaceState(before) }
    }
    fun Game.refuses(move: () -> Unit) = wouldBe { try { move(); false } catch (_: IllegalMove) { true } }
    /** Those of red, blue and green [reached]; the game is the same each time. */
    fun Game.colors(reached: (Color) -> Boolean) = listOf(red, blue, green).filter { wouldBe { reached(it) } }
    fun Game.gained(act: () -> Unit): Int {
        val before = you.life
        act()
        resolve()
        return you.life - before
    }

    section("In a replacement effect") {
        /** [effect] says green, and applies to red alone once its permanent is [reword]ed. */
        fun Section.replaces(words: String, effect: ReplacementEffect, applied: Game.(Color) -> Boolean) = rule("612.2", words) {
            reword(you.controls(replacing(effect)))
            colors { applied(it) } shouldBe listOf(red)
        }
        replaces("what damage it prevents", PreventDamage(appliesTo = EventPattern.DamageEvent(Recipient.You, spells(green)))) {
            you.resolves(damageSpell(3, cost(it)), you)
            you.life == 20
        }
        replaces("what damage it doubles", DoubleDamage(appliesTo = EventPattern.DamageEvent(Recipient.Any, spells(green)))) {
            you.resolves(damageSpell(3, cost(it)), opponent)
            opponent.life == 14
        }
        replaces("when you draw another card", ModifyDrawAmount(1, restrictions = listOf(control(green)))) {
            you.controls(bear(it))
            you.does(Effects.DrawCards(1))
            you.hand.size == 2
        }
        replaces("when you gain more life", ModifyLifeGain(restrictions = listOf(control(green)))) {
            you.controls(bear(it))
            gained { you.does(gainLife()) } == 2
        }
        replaces("what enters with a counter", EntersWithCounters(count = 1, appliesTo = EventPattern.ZoneChangeEvent(of(green), to = Zone.BATTLEFIELD))) {
            you.resolves(bear(it)).counters() == 1
        }
        rule("114.5", "but not in an emblem's, which is neither a spell nor a permanent") {
            you.does(Effects.CreatePermanentEmblem(ownedReplacementEffects = listOf(ModifyLifeGain(restrictions = listOf(control(red)))), emblemDescription = "An emblem"))
            everyWordBecomes(blue)
            colors { you.controls(bear(it)); gained { you.does(gainLife()) } == 2 } shouldBe listOf(red)
        }
    }

    section("As it enters") {
        /** [card] says green, and is [reword]ed as a spell: as it enters, only red counts. */
        fun Section.enters(words: String, card: CardDefinition, counted: Game.(Obj, Color) -> Boolean) = rule("614.12", words) {
            val spell = you.casts(card)
            reword(spell)
            colors { counted(spell, it) } shouldBe listOf(red)
        }
        fun with(effect: ReplacementEffect) = creature(1, 1) { replacementEffect(effect) }
        /** As [enters], for an entry that reads which creature you control and asks nothing. */
        fun Section.reads(words: String, effect: ReplacementEffect, counted: Game.(Obj) -> Boolean) = enters(words, with(effect)) { it, color ->
            you.controls(bear(color))
            resolve()
            counted(it)
        }
        reads("whether it enters tapped", EntersTapped(unlessCondition = control(green))) { !it.isTapped }
        reads("whether it enters with a counter", EntersWithCounters(count = 1, selfOnly = true, condition = control(green))) { it.counters() == 1 }
        reads("how many counters it enters with", EntersWithDynamicCounters(count = DynamicAmounts.battlefield(Player.You, of(green)).count())) { it.counters() == 1 }
        reads("whether it enters with haste", EntersWithAbilities(listOf(Keyword.HASTE), control(green), selfOnly = true)) { it has Keyword.HASTE }
        reads("whether it enters as something else", EntersAs(EntersWithCharacteristics(addedSubtypes = setOf(Subtype("Elf"))), control(green), selfOnly = true)) { "Elf" in it.subtypes }
        reads("what happens as it enters", OnEnterRun(lifePer(green))) { you.life == 21 }
        reads("whether it enters at all", RedirectZoneChange(
            Zone.EXILE, EventPattern.ZoneChangeEvent(to = Zone.BATTLEFIELD), selfOnly = true, restrictions = listOf(control(green)),
        )) { it.zone == Zone.EXILE }
        rule("614.12", "the color it enters with, once") {
            for (entry in listOf(EntersWithCharacteristics(addedColors = setOf(green)), EntersWithCharacteristics(overrideColors = setOf(green)))) {
                val spell = you.casts(with(EntersAs(entry, selfOnly = true)))
                reword(spell)
                resolve()
                spell.colors shouldBe setOf("RED")
            }
        }
        rule("614.12", "the creature types it enters with instead of its own, once") {
            fun type(name: String) = Subtype(name)
            val spell = you.casts(creature(1, 1, type = "Creature — Human") {
                replacementEffect(EntersAs(EntersWithCharacteristics(creatureSubtypes = emptySet(), addedSubtypes = setOf(type("Elf"), type("Goblin"))), selfOnly = true))
            })
            for ((from, to) in listOf("Elf" to "Beast", "Goblin" to "Elf")) {
                you.does(spell) { Effects.ChangeCreatureTypeText(it) }
                changeWord(from, to)
            }
            resolve()
            spell.subtypes shouldBe setOf("Beast", "Elf")
        }
        enters("what it devours", with(EntersWithDevour(1, sacrificeFilter = of(green)))) { it, color ->
            val fodder = you.controls(bear(color))
            resolve()
            if (decision != null) choose(fodder)
            it.counters() == 1
        }
        enters("what may be revealed", with(EntersWithRevealCounters(spells(green), countersPerReveal = 1))) { it, color ->
            val held = you.holds(bear(color))
            resolve()
            // A hidden hand is asked about even with nothing to reveal.
            if (held.id in pending<SelectCardsDecision>().options) choose(held) else choose()
            it.counters() == 1
        }
        enters("what it costs to enter", with(EntersOnlyIfPaid(Costs.pay.Sacrifice(of(green))))) { it, color ->
            val fodder = you.controls(bear(color))
            resolve()
            if (decision is YesNoDecision) yes()
            if (decision != null) choose(fodder)
            it.onBattlefield
        }
        enters("what it can copy", with(EntersAsCopy(copyFilter = of(green)))) { it, color ->
            val model = you.controls(creature(5, 5, cost = cost(color)))
            resolve()
            if (decision != null) choose(model)
            it.power == 5
        }
        rule("707.9", "what a copy is besides, once: its color, and the abilities it adds") {
            val clone = you.casts(with(EntersAsCopy(
                additionalColors = setOf(green),
                exceptions = CopyExceptions(addedStaticAbilities = listOf(GrantProtection(green, Group.source()))),
            )))
            reword(clone)
            val model = you.controls(bear())
            resolve()
            choose(model)
            clone.colors shouldBe setOf("RED")
            colors { refuses { you.casts(damageSpell(0, cost(it)), clone) } } shouldBe listOf(red)
        }
        rule("614.12", "the colors it offers") {
            val equity = you.casts(creature(1, 1) { replacementEffect(EntersWithChoice(ChoiceType.COLOR, allowedColors = setOf(red, green))) })
            recolor(equity, red, blue)
            resolve()
            pending<ChooseColorDecision>().availableColors shouldBe setOf(blue, green)
        }
        fact("a spell not changed by the time it enters is read as printed") {
            you.controls(bear(green))
            you.resolves(with(EntersTapped(unlessCondition = control(green)))).isTapped shouldBe false
        }

        /** What enters tapped unless you control a red creature, once every color word is blue. */
        fun Section.everyWay(way: String, enter: Game.(CardDefinition) -> Obj) = rule("614.12", "every word is changed already for $way") {
            everyWordBecomes(blue)
            colors { you.controls(bear(it)); !enter(with(EntersTapped(unlessCondition = control(red)))).isTapped } shouldBe listOf(blue)
        }
        everyWay("a spell") { you.resolves(it) }
        everyWay("what comes back from a graveyard") { card ->
            you.hasInGraveyard(card).also { you.does(it) { c -> Effects.PutOntoBattlefieldFromGraveyard(c) } }
        }
        everyWay("a land you play") { card ->
            you.holds(land { card.script.replacementEffects.forEach { replacementEffect(it) } }).also { you.plays(it) }
        }
        everyWay("a token") { card ->
            you.does(opponent.hasInGraveyard(card)) { Effects.CreateTokenCopyOfTarget(it) }
            you.tokens.single()
        }
    }

    section("In a state trigger") {
        rule("612.2", "what it can target") {
            val source = you.controls(enchantment {
                stateTriggeredAbility {
                    condition = Conditions.YouControl(Filter.Artifact)
                    targets(TargetFilter(of(red)), count = 1, optional = true)
                    effect = Effects.IfYouDo(
                        Effects.SacrificeTarget(EffectTarget.Self),
                        Effects.Pipeline { destroy(gather(CardSource.ChosenTargets)) },
                        successCriterion = SuccessCriterion.PermanentsSacrificed
                    )
                }
            })
            val (asPrinted, asChanged) = opponent.controls(bear(red)) to opponent.controls(bear(blue))
            recolor(source, red, blue)
            you.casts(artifact())
            resolveTop()
            pending<ChooseTargetsDecision>().legalTargetsFor(0, emptyMap()) shouldBe listOf(asChanged.id)
            chooseTargets(asChanged)
            resolve()
            (asPrinted.onBattlefield to asChanged.inGraveyard) shouldBe (true to true)
        }
    }

    section("In what it costs to cast") {
        val idle = Effects.Nothing
        fun sacrifice(color: Color = red) = Costs.additional.SacrificePermanent(of(color))
        fun card(text: CardBuilder.() -> Unit) = creature(1, 1, cost = "{9}", text = text)

        /** [spell] says red. Once every color word is blue, [paid] with a creature of each color, it takes a blue one alone. */
        fun Section.costs(words: String, spell: CardDefinition, from: Zone = Zone.HAND, paid: (Obj) -> CastSpell.() -> CastSpell) = rule("612.2", words) {
            val card = if (from == Zone.HAND) you.holds(spell) else you.hasInGraveyard(spell)
            everyWordBecomes(blue)
            colors { color ->
                val fodder = you.controls(bear(color))
                !refuses { you.casts(card, paying = "", with = paid(fodder)) }
            } shouldBe listOf(blue)
        }
        fun by(type: AlternativeCostType): (Obj) -> CastSpell.() -> CastSpell = { via(type, costs(sacrificing = listOf(it))) }
        costs("its additional cost", instant(text = { additionalCost(sacrifice()) }) { effect = idle }) {
            { copy(additionalCostPayment = costs(sacrificing = listOf(it))) }
        }
        costs("the cost of a mode", instant { modal(chooseCount = 1) {
            mode("Nothing") { effect = idle; additionalCosts = listOf(sacrifice()) }
            mode("Nothing") { effect = idle; additionalCosts = listOf(sacrifice()) }
        } }) { { copy(chosenModes = listOf(0), additionalCostPayment = costs(sacrificing = listOf(it))) } }
        costs("its kicker cost", instant(text = { keywordAbility(KeywordAbility.OptionalAdditionalCost(additionalCost = sacrifice())) }) { effect = idle }) {
            paying(ChoiceSlot.KICKED, costs = costs(sacrificing = listOf(it)))
        }
        costs("its evoke cost", card { keywordAbility(KeywordAbility.Evoke(ManaCost.ZERO, sacrifice())) }, paid = by(AlternativeCostType.EVOKE))
        costs("its warp cost", card { keywordAbility(KeywordAbility.Warp(ManaCost.ZERO, sacrifice())) }, paid = by(AlternativeCostType.WARP))
        costs("its blitz cost", card { keywordAbility(KeywordAbility.Blitz(ManaCost.ZERO, sacrifice())) }, paid = by(AlternativeCostType.BLITZ))
        costs("its flashback cost", instant("{9}", text = { keywordAbility(KeywordAbility.flashback("{0}", sacrifice())) }) { effect = idle },
            Zone.GRAVEYARD, by(AlternativeCostType.FLASHBACK))
        costs("its escape cost", card { keywordAbility(KeywordAbility.escape("{0}", sacrifice())) }, Zone.GRAVEYARD, by(AlternativeCostType.ESCAPE))
        val dismissal = instant("{9}", text = {
            selfAlternativeCost = SelfAlternativeCost(ManaCost.ZERO, listOf(sacrifice()), condition = Conditions.OpponentControls(of(green)))
        }) { effect = idle }
        rule("612.2", "its alternative cost, and when that may be paid") {
            val spell = you.holds(dismissal)
            everyWordBecomes(blue)
            fun Game.casts(asked: Color, given: Color): Boolean {
                opponent.controls(bear(asked))
                val fodder = you.controls(bear(given))
                return !refuses { you.casts(spell, paying = "", with = by(AlternativeCostType.SELF_ALTERNATIVE)(fodder)) }
            }
            colors { casts(asked = it, given = blue) } shouldBe listOf(blue)
            colors { casts(asked = blue, given = it) } shouldBe listOf(blue)
        }
        rule("612.2", "but not in the cost another permanent gave it") {
            val card = you.hasInGraveyard(instant("{9}") { effect = idle })
            you.does(card) { Effects.GrantFlashback(it, cost = ManaCost.ZERO, additionalCost = sacrifice()) }
            everyWordBecomes(blue)
            colors { color ->
                val fodder = you.controls(bear(color))
                !refuses { you.casts(card, paying = "", with = by(AlternativeCostType.FLASHBACK)(fodder)) }
            } shouldBe listOf(red)
        }
    }

    section("But not in what allows it to be cast") {
        rule("601.3", "only if you control a red creature, asked before it is a spell") {
            val spell = you.holds(instant { castOnlyIf(control(red)); effect = Effects.Nothing })
            everyWordBecomes(blue)
            colors { you.controls(bear(it)); !refuses { you.casts(spell) } } shouldBe listOf(red)
        }
    }

    section("As it gains a level") {
        rule("612.2", "what happens as this Class becomes that level") {
            val school = you.resolves(permanent("Enchantment — Class") {
                classLevel(2, "{0}") { triggeredAbility { trigger = Triggers.self.enters(); effect = lifePer(green) } }
            })
            reword(school)
            colors { color ->
                you.controls(bear(color))
                val up = driver.legalActions(you.id).map { it.action }.filterIsInstance<ActivateAbility>().single { it.sourceId == school.id }
                gained { you.takes { up } } == 1
            } shouldBe listOf(red)
        }
    }

    section("As it is turned face up") {
        rule("702.37e", "what its morph cost would be if it were face up, changed or changed back") {
            val spy = you.casts(creature(2, 2, cost = "{5}") { morphCost = Costs.pay.RevealCard(spells(red)) }, paying = "{3}") { copy(castFaceDown = true) }
            resolve()
            fun paid() = colors { color ->
                val card = you.holds(bear(color))
                if (refuses { you.takes { TurnFaceUp(it, spy.id) } }) return@colors false
                you.takes { TurnFaceUp(it, spy.id) }
                if (decision is SelectCardsDecision) choose(card)
                state.getEntity(spy.id)!!.get<FaceDownComponent>() == null
            }
            paid() shouldBe listOf(red)
            val swirl = everyWordBecomes(blue)
            paid() shouldBe listOf(blue)
            you.does(swirl) { Effects.Destroy(it) }
            paid() shouldBe listOf(red)
        }
        rule("708.11", "what it can become a copy of") {
            val shifter = you.casts(creature(0, 1, cost = "{5}") {
                replacementEffect(EntersAsCopy(copyFilter = of(red), alsoAsTurnedFaceUp = true, duration = Duration.UntilTurnedFaceDown))
                morph = "{1}"
            }, paying = "{3}") { copy(castFaceDown = true) }
            resolve()
            everyWordBecomes(blue)
            colors { color ->
                val model = you.controls(creature(7, 7, cost = cost(color)))
                you.takes("{1}") { TurnFaceUp(it, shifter.id, PaymentStrategy.FromPool) }
                if (decision != null) choose(model)
                shifter.power == 7
            } shouldBe listOf(blue)
        }
    }

    section("In what an Aura enchants") {
        rule("303.4c", "it falls off what it can no longer enchant") {
            val held = you.controls(bear(red))
            val grip = you.resolves(aura(enchants = TargetFilter(of(red))), held)
            recolor(grip, red, blue)
            grip.inGraveyard shouldBe true
        }
        rule("303.4c", "and stays on what it still can, its word changed once") {
            val held = you.controls(bear(red, green))
            val grip = you.resolves(aura(enchants = TargetFilter(of(green))), held)
            reword(grip)
            grip.onBattlefield shouldBe true
        }
        rule("608.2b", "it doesn't resolve on a target its changed text doesn't allow") {
            val (one, both) = you.controls(bear(green)) to you.controls(bear(green, red))
            for (host in listOf(one, both)) {
                val grip = you.casts(aura(enchants = TargetFilter(of(green))), host)
                reword(grip)
                resolve()
                grip.onBattlefield shouldBe (host == both)
            }
        }
        rule("614.12", "and what comes back is attached as every color word reads") {
            val hosts = listOf(red, blue).map { you.controls(bear(it)) }
            val grip = you.hasInGraveyard(aura(enchants = TargetFilter(of(red))))
            everyWordBecomes(blue)
            you.does(grip) { Effects.PutOntoBattlefieldFromGraveyard(it) }
            if (decision != null) { illegal { choose(hosts[0]) }; choose(hosts[1]) }
            grip.onBattlefield shouldBe true
            you.does(hosts[0]) { Effects.Destroy(it) }
            grip.onBattlefield shouldBe true
        }
    }

    section("In a spell") {
        fun exiling() = targeting(TargetFilter(of(green))) { Effects.Exile(it) }

        rule("608.2b", "what it targets, which it then needs to resolve") {
            val (one, both) = opponent.controls(bear(green)) to opponent.controls(bear(green, red))
            for (it in listOf(one, both)) {
                reword(you.casts(exiling(), it))
                resolve()
            }
            (one.zone to both.zone) shouldBe (Zone.BATTLEFIELD to Zone.EXILE)
        }
        rule("608.2c", "what it does, however it was cast") {
            val kicked = instant("{1}", text = { keywordAbility(KeywordAbility.kicker("{1}")) }) { effect = Effects.Nothing; kickerEffect = lifePer(green) }
            val overloaded = instant("{1}", text = { keywordAbility(KeywordAbility.overload("{2}")) }) {
                val it = target(TargetFilter.Creature); effect = Effects.Destroy(it); overloadEffect = lifePer(green)
            }
            val cleaved = instant("{1}", text = { keywordAbility(KeywordAbility.cleave("{2}")) }) { effect = Effects.Nothing; cleaveEffect = lifePer(green) }
            for ((card, how) in listOf(
                kicked to paying(ChoiceSlot.KICKED), overloaded to via(AlternativeCostType.OVERLOAD), cleaved to via(AlternativeCostType.CLEAVE),
            )) {
                reword(you.casts(card, paying = "{2}", with = how))
                colors { you.controls(bear(it)); gained { } == 1 } shouldBe listOf(red)
                resolve()
            }
        }
        rule("602.1", "what its own ability, activated on the stack, costs and targets, once") {
            for (cost in listOf(Costs.TapPermanents(1, of(green)), Costs.ReturnToHand(of(green)), Costs.ExileFromGraveyard(1, of(green)))) {
                val spell = you.casts(instant(text = { activatedAbility {
                    this.cost = cost
                    activateFromZone = Zone.STACK
                    effect = Effects.Exile(target(TargetFilter(of(green)).opponentControls()))
                } }) { effect = Effects.Nothing })
                reword(spell)
                fun offered() = you.legalActions.any { it is ActivateAbility && it.sourceId == spell.id }
                fun pay(color: Color) = if (cost == Costs.ExileFromGraveyard(1, of(green))) you.hasInGraveyard(bear(color)) else you.controls(bear(color))
                colors { opponent.controls(bear(red)); pay(it); offered() } shouldBe listOf(red)
                colors { opponent.controls(bear(it)); pay(red); offered() } shouldBe listOf(red)
                resolve()
            }
        }
        rule("702.47c", "the text spliced onto it too") {
            val rider = you.holds(instant("{5}", "Instant — Arcane", { splice("{1}") }) { effect = lifePer(green) })
            val spell = you.casts(instant("{1}", "Instant — Arcane") { effect = lifePer(green) }, paying = "{2}") { copy(splicedCardIds = listOf(rider.id)) }
            reword(spell)
            colors { you.controls(bear(it)); gained { } == 2 } shouldBe listOf(red)
        }
        rule("611.2a", "and in the permanent it becomes, until that leaves") {
            val knight = you.casts(creature(1, 1) { keywordAbility(KeywordAbility.protectionFrom(red)) })
            recolor(knight, red, blue, Duration.Permanent)
            resolve()
            colors { refuses { you.casts(damageSpell(0, cost(it)), knight) } } shouldBe listOf(blue)
            you.does(knight) { Effects.ReturnToHand(it) }
            you.resolves(knight)
            colors { refuses { you.casts(damageSpell(0, cost(it)), knight) } } shouldBe listOf(red)
        }

        rule("601.2c", "what it can target when an effect casts it, or one of its modes") {
            fun modal() = instant("{9}") { modal(chooseCount = 1) {
                mode("Exile a creature") { val it = target(TargetFilter(of(red))); effect = Effects.Exile(it) }
                mode("Exile a creature") { val it = target(TargetFilter(of(red))); effect = Effects.Exile(it) then gainLife() }
            } }
            fun plain() = targeting(TargetFilter(of(red)), "{9}") { Effects.Exile(it) }
            everyWordBecomes(blue)
            for (spell in listOf(plain(), modal())) colors { color ->
                val bear = opponent.controls(bear(color))
                you.hasInGraveyard(spell)
                you.does(Effects.Pipeline { run(Effects.CastFromCollectionWithoutPayingCost(gather(Zone.GRAVEYARD, filter = Filter.Any.manaValueAtLeast(9)))) })
                if (decision is ChooseModeDecision) chooseMode(0)
                if (decision is ChooseOptionDecision) chooseOption(0)
                if (decision is ChooseTargetsDecision) chooseTargets(bear)
                resolve()
                bear.zone == Zone.EXILE
            } shouldBe listOf(blue)
        }
        rule("601.2f", "what it costs for what it can target") {
            val spell = you.holds(instant("{3}", text = {
                staticAbility { ability = ModifySpellCost(SpellCostTarget.SelfCast, CostModification.ReduceGenericBy(CostReductionSource.FixedIfAnyTargetMatches(3, creatures.powerAtLeast(4)))) }
            }) { val it = target(TargetFilter(of(red))); effect = Effects.Exile(it) })
            everyWordBecomes(blue)
            colors { opponent.controls(creature(4, 4, cost = cost(it))); you.canCast(spell) } shouldBe listOf(blue)
        }

        /** The spell says "target green creature", and [change] picks its new target once it says red. */
        fun Section.retargets(how: String, change: Game.(Obj, Obj) -> Unit) = rule("115.7a", "its new target must fit its changed text $how") {
            val first = opponent.controls(bear(green, red))
            val spell = you.casts(exiling(), first)
            reword(spell)
            colors { color ->
                val other = opponent.controls(bear(color))
                try { change(spell, other) } catch (_: IllegalMove) { return@colors false }
                resolve()
                other.zone == Zone.EXILE
            } shouldBe listOf(red)
        }
        fun Game.pick(other: Obj) { if (decision != null) choose(other) }
        retargets("by one means") { spell, other -> you.does(spell) { Effects.ChangeSpellTarget() }; pick(other) }
        retargets("or another") { spell, other -> you.does(spell) { Effects.ChangeTarget(spell = it) }; pick(other) }
        retargets("or all at once") { spell, other ->
            you.does(spell) { Effects.ChangeTriggeringObjectTargets(spell = it, allOrNone = true) }
            pick(other)
        }
        fun Section.meddled(how: String, retarget: () -> Effect) = rule("115.7a", "or $how as it is cast") {
            you.controls(enchantment { triggeredAbility { trigger = Triggers.you.casts(spells(green)); effect = retarget() } })
            val first = opponent.controls(bear(green))
            val spell = you.casts(exiling().copy(manaCost = ManaCost.parse("{G}")), first)
            reword(spell)
            colors { color ->
                val other = opponent.controls(bear(color))
                resolveTop()
                try { pick(other) } catch (_: IllegalMove) { return@colors false }
                resolve()
                other.zone == Zone.EXILE
            } shouldBe listOf(red)
        }
        meddled("at random") { Effects.ReselectTargetRandomly() }
        meddled("by whoever may") { Effects.ChangeTriggeringObjectTargets() }
    }

    section("In landwalk and creature types") {
        fun Section.says(words: String, body: Game.() -> Unit) = rule("612.2", words, body = body)
        fun Game.islandsBecomeSwamps(it: Obj) {
            you.does(it) { Effects.ChangeWordInText(setOf(TextWordCategory.BASIC_LAND_TYPE), it) }
            changeWord("Island", "Swamp")
        }
        fun walker(keyword: Keyword) = creature(2, 2, keyword)
        fun acting(effect: Effect) = creature(1, 1) { activatedAbility { cost = Costs.Free; this.effect = effect } }

        says("which landwalkers it reads, those with and those without") {
            val lord = you.controls(creature(1, 1) {
                staticAbility { ability = ModifyStats(2, 0, Group(creatures.withKeyword(Keyword.ISLANDWALK))) }
                staticAbility { ability = ModifyStats(0, 5, Group(creatures.withoutKeyword(Keyword.ISLANDWALK))) }
            })
            val (island, swamp) = you.controls(walker(Keyword.ISLANDWALK)) to you.controls(walker(Keyword.SWAMPWALK))
            islandsBecomeSwamps(lord)
            island.stats shouldBe (2 to 7)
            swamp.stats shouldBe (4 to 2)
        }
        says("the landwalk of the token it makes, or of what it becomes") {
            val maker = you.controls(acting(Effects.CreateToken(1, 1, creatureTypes = setOf("Goblin"), keywords = setOf(Keyword.ISLANDWALK))))
            islandsBecomeSwamps(maker)
            you.activates(maker)
            resolve()
            val token = you.tokens.single()
            (token has Keyword.SWAMPWALK) shouldBe true
            (token has Keyword.ISLANDWALK) shouldBe false
            val mage = you.controls(acting(Effects.BecomeCreature(EffectTarget.Self, 3, 3, keywords = setOf(Keyword.ISLANDWALK))))
            islandsBecomeSwamps(mage)
            you.activates(mage)
            resolve()
            listOf(Keyword.ISLANDWALK, Keyword.SWAMPWALK).filter { mage has it } shouldBe listOf(Keyword.SWAMPWALK)
        }
        says("the creature type that can't be chosen") {
            val crafter = you.controls(acting(Effects.BecomeCreatureType(EffectTarget.Self, excludedTypes = listOf("Wall"))))
            you.does(crafter) { Effects.ChangeCreatureTypeText(it) }
            changeWord("Wall", "Elf")
            you.activates(crafter)
            resolve()
            val offered = pending<ChooseOptionDecision>().options
            listOf("Wall", "Elf").filter { it in offered } shouldBe listOf("Wall")
        }
        says("or that can't be, for a whole group") {
            val sorcerer = you.controls(acting(Patterns.CreatureType.becomeChosenTypeAllCreatures(excludedTypes = listOf("Wall"))))
            you.does(sorcerer) { Effects.ChangeCreatureTypeText(it) }
            changeWord("Wall", "Elf")
            you.activates(sorcerer)
            resolve()
            val offered = pending<ChooseOptionDecision>().options
            listOf("Wall", "Elf").filter { it in offered } shouldBe listOf("Wall")
        }
        says("the creature types to choose from") {
            val killer = you.controls(acting(Effects.SecretlyChooseCreatureType(listOf("Human", "Goblin"))))
            you.does(killer) { Effects.ChangeCreatureTypeText(it) }
            changeWord("Goblin", "Elf")
            you.activates(killer)
            resolve()
            pending<ChooseOptionDecision>().options shouldContainExactlyInAnyOrder listOf("Human", "Elf")
        }
    }

    section("But not in text that prints no word for a land type") {
        fun Section.unchanged(words: String, body: Game.() -> Unit) = rule("612.2", words, body = body)
        fun Game.islandsBecomeSwamps(it: Obj) {
            you.does(it) { Effects.ChangeWordInText(setOf(TextWordCategory.BASIC_LAND_TYPE), it) }
            changeWord("Island", "Swamp")
        }
        fun acting(effect: Effect) = creature(1, 1) { activatedAbility { cost = Costs.Free; this.effect = effect } }

        unchanged("every basic land type") {
            val omen = you.controls(static(GrantAdditionalTypesToGroup(Group(Filter.Land.youControl()), addSubtypes = Subtype.ALL_BASIC_LAND_TYPES.toList())))
            val wastes = you.controls(land())
            islandsBecomeSwamps(omen)
            wastes.subtypes shouldBe Subtype.ALL_BASIC_LAND_TYPES
        }
        unchanged("or those types given one at a time") {
            val wastes = you.controls(land())
            val bender = you.controls(acting(Effects.ForEachInGroup(Group(Filter.Land.youControl()), Effects.Composite(
                Subtype.ALL_BASIC_LAND_TYPES.map { Effects.AddSubtype(it, EffectTarget.IterationEntity, fixedWord = true) }))))
            islandsBecomeSwamps(bender)
            you.activates(bender)
            resolve()
            wastes.subtypes shouldBe Subtype.ALL_BASIC_LAND_TYPES
        }
        unchanged("the type lands of a chosen type become") {
            val terrain = you.controls(static(SetLandTypesForGroup(Group(Filter.Land.withSubtype("Forest", fixedWord = true)), setOf("Island"), fixedWord = true)))
            val forest = you.controls(land("Basic Land — Forest"))
            you.does(terrain) { Effects.ChangeWordInText(TextWordCategory.entries.toSet(), it) }
            changeWord("Forest", "Plains")
            islandsBecomeSwamps(terrain)
            forest.subtypes shouldBe setOf("Island")
        }
        unchanged("losing all landwalk abilities") {
            val walker = you.controls(creature(2, 2, Keyword.ISLANDWALK, Keyword.SNOW_SWAMPWALK, Keyword.LEGENDARY_LANDWALK))
            val heim = you.controls(acting(Effects.ForEachInGroup(Group(creatures), Effects.RemoveAllLandwalk(EffectTarget.IterationEntity))))
            islandsBecomeSwamps(heim)
            you.activates(heim)
            resolve()
            Keyword.LANDWALK.filter { walker has it } shouldBe emptyList()
        }
        unchanged("sharing a landwalk ability") {
            you.controls(creature(2, 2, Keyword.ISLANDWALK))
            val effort = you.controls(acting(Effects.Composite(Keyword.LANDWALK.map {
                Effects.If(Conditions.ControlCreatureWithKeyword(it, fixedWord = true), Effects.GrantKeyword(it, EffectTarget.Self, fixedWord = true))
            })))
            islandsBecomeSwamps(effort)
            you.activates(effort)
            resolve()
            Keyword.LANDWALK.filter { effort has it } shouldBe listOf(Keyword.ISLANDWALK)
        }
        unchanged("landwalk of the type of each land you control") {
            you.controls(land("Basic Land — Island"))
            val walker = you.controls(creature(2, 2) {
                for ((type, walk) in listOf("Island" to Keyword.ISLANDWALK, "Swamp" to Keyword.SWAMPWALK)) staticAbility {
                    condition = Conditions.YouControl(Filter.Land.withSubtype(type, fixedWord = true))
                    ability = GrantKeyword(walk, Group.source(), fixedWord = true)
                }
            })
            islandsBecomeSwamps(walker)
            Keyword.LANDWALK.filter { walker has it } shouldBe listOf(Keyword.ISLANDWALK)
        }
        unchanged("landwalk of the type of the land sacrificed") {
            val island = you.controls(land("Basic Land — Island"))
            val digger = you.controls(creature(2, 2) {
                activatedAbility {
                    cost = Costs.Sacrifice(Filter.Land)
                    effect = Effects.Composite(listOf("Island" to Keyword.ISLANDWALK, "Swamp" to Keyword.SWAMPWALK).map { (type, walk) ->
                        Effects.If(Conditions.SacrificedHadSubtype(type, fixedWord = true), Effects.GrantKeyword(walk, EffectTarget.Self, fixedWord = true))
                    })
                }
            })
            islandsBecomeSwamps(digger)
            you.activates(digger) { copy(costPayment = costs(sacrificing = listOf(island))) }
            resolve()
            Keyword.LANDWALK.filter { digger has it } shouldBe listOf(Keyword.ISLANDWALK)
        }
    }

    section("But not in text that prints no color word") {
        fun Section.unchanged(words: String, body: Game.() -> Unit) = rule("612.2", words, body = body)
        fun Game.guarded(it: Obj) = Color.entries.count { color -> refuses { you.casts(damageSpell(0, "{${color.symbol}}"), it) } }

        unchanged("protection from each color") {
            val champion = you.controls(creature(2, 2) {
                staticAbility { ability = GrantProtectionFromToGroup(ProtectionScope.Colors(Color.entries.toSet()), Group.source()) }
            })
            everyWordBecomes(blue)
            guarded(champion) shouldBe 5
        }
        unchanged("or that a spell gives") {
            val bear = you.controls(bear())
            everyWordBecomes(blue)
            you.does(bear) { Effects.GrantProtectionFromEachColor(it) }
            guarded(bear) shouldBe 5
        }
        unchanged("protection from each of its colors") {
            you.controls(enchantment {
                for (color in Color.entries) staticAbility {
                    ability = GrantProtection(color, Group(creatures.withColor(color, fixedColor = true)), fixedColor = true)
                }
            })
            val (green, gold) = opponent.controls(bear(green)) to opponent.controls(bear(red, green))
            everyWordBecomes(blue)
            (guarded(green) to guarded(gold)) shouldBe (1 to 2)
            guarded(opponent.controls(bear())) shouldBe 0
        }
        unchanged("hexproof from each color") {
            val breaker = opponent.controls(creature(2, 2) { keywordAbility(KeywordAbility.Hexproof(ProtectionScope.Colors(Color.entries.toSet()))) })
            everyWordBecomes(blue)
            guarded(breaker) shouldBe 5
        }
        unchanged("being all colors") {
            you.controls(static(SetColors(Color.entries.toSet(), Group.AllCreaturesYouControl)))
            val bear = you.controls(bear())
            everyWordBecomes(blue)
            bear.colors.size shouldBe 5
        }
        unchanged("being the chosen color") {
            you.casts(enchantment {
                replacementEffect(EntersWithChoice(ChoiceType.COLOR))
                for (color in Color.entries) staticAbility {
                    condition = Conditions.CastChoiceIs(ChoiceSlot.COLOR, color.name)
                    ability = SetColors(setOf(color), Group.AllCreatures, fixedColor = true)
                }
            })
            resolve()
            chooseColor(red)
            val bear = you.controls(bear(green))
            everyWordBecomes(blue)
            bear.colors shouldBe setOf("RED")
        }
        unchanged("the most common color") {
            val shared = Conditions.Any(*Color.entries.map {
                Conditions.All(Conditions.SourceMatches(Filter.Any.withColor(it, fixedColor = true)), Conditions.ColorIsMostCommon(it, fixedColor = true))
            }.toTypedArray())
            val loner = you.controls(bear(red) { staticAbility { condition = Conditions.Not(shared); ability = ModifyStats(3, 3, Group.source()) } })
            opponent.controls(bear(green))
            opponent.controls(bear(green))
            everyWordBecomes(blue)
            loner.power shouldBe 5
            opponent.controls(bear(red))
            loner.power shouldBe 2
        }
        unchanged("sharing a color") {
            val shared = Conditions.Any(*Color.entries.map { Conditions.AnyPlayerControls(creatures.notColor(it, fixedColor = true), negate = true) }.toTypedArray())
            val bear = you.controls(bear(red))
            you.controls(enchantment { staticAbility { condition = shared; ability = ModifyStats(2, 2, Group.AllCreatures) } })
            everyWordBecomes(blue)
            bear.power shouldBe 4
            you.controls(bear(green))
            bear.power shouldBe 2
        }
        unchanged("two cards that share a color") {
            everyWordBecomes(blue)
            fun repeats(vararg milled: Color): Boolean = wouldBe {
                milled.forEach { you.hasOnTopOfLibrary(bear(it)) }
                you.does(Effects.Pipeline {
                    val cards = mill(2)
                    val shared = Color.entries.map { Conditions.CompareAmounts(
                        DynamicAmounts.distinctEntitiesIn(filter(cards, Filter.Any.withColor(it, fixedColor = true))), ComparisonOperator.EQ, 2) }
                    run(Effects.If(Conditions.Any(*shared.toTypedArray()), gainLife()))
                })
                you.life == 21
            }
            (repeats(red, red) to repeats(red, green)) shouldBe (true to false)
        }
    }

    section("Of a face-down card, whose words nobody is told") {
        fun Section.hides(asked: String, first: String, change: (EffectTarget) -> Effect) = rule("708.2a", "when $asked is chosen") {
            val masked = creature(2, 2, cost = "{5}", type = "Creature — Zombie", name = "Masked Duelist") {
                oracleText = "Protection from green. Forestwalk. Other Zombies get +1/+1."
                morph = "{1}"
            }
            val spell = you.casts(masked, paying = "{3}") { copy(castFaceDown = true) }
            repeat(2) { // A spell, then the permanent it became.
                wouldBe {
                    you.does(spell) { change(it) }
                    val question = pending<ChooseReplacementDecision>()
                    question.prompt shouldNotContain "Masked"
                    question.fromOptions.first() shouldBe first
                    question.fromMetadata.filter { "On " in it.description.orEmpty() }.shouldBeEmpty()
                    question.defaultFromIndex shouldBe null
                }
                resolve()
            }
        }
        hides("a color word", "White") { Effects.ChangeWordInText(setOf(TextWordCategory.COLOR_WORD), it) }
        hides("a land type", "Plains") { Effects.ChangeWordInText(setOf(TextWordCategory.BASIC_LAND_TYPE), it) }
        hides("either", "White") { Effects.ChangeWordInText(TextWordCategory.entries.toSet(), it) }
        hides("a creature type", Subtype.ALL_CREATURE_TYPES.first()) { Effects.ChangeCreatureTypeText(it) }
    }

    section("In a copy") {
        rule("707.2", "the word it was printed with: a token or a permanent that becomes one") {
            val fan = you.controls(creature(3, 3) { triggeredAbility { trigger = Triggers.you.casts(spells(red)); effect = gainLife() } })
            recolor(fan, red, blue, Duration.Permanent)
            you.does(fan) { Effects.CreateTokenCopyOfTarget(it) }
            you.casts(creature(0, 1) { replacementEffect(EntersAsCopy()) })
            resolve()
            choose(fan)
            listOf(red, blue, green).map { gained { you.casts(spell(Effects.Nothing, cost(it))) } } shouldBe listOf(2, 1, 0)
        }
        fun exiling() = targeting(TargetFilter(of(red))) { Effects.Exile(it) }
        rule("707.10c", "the word its spell was printed with, for its new target") {
            val first = opponent.controls(bear(red, blue))
            val spell = you.casts(exiling(), first)
            recolor(spell, red, blue)
            colors { color ->
                val other = opponent.controls(bear(color))
                you.does(spell) { Effects.CopyTargetSpell(it) }
                try { chooseTargets(other) } catch (_: IllegalMove) { return@colors false }
                resolve()
                other.zone == Zone.EXILE
            } shouldBe listOf(red)
        }
        /** Once every color word is blue, a copy [copied] of a spell that says red can go to a blue creature alone. */
        fun Section.everyCopy(how: String, copied: Game.(Obj, Obj) -> Unit) = rule("707.10c", "or as every color word reads by then, $how") {
            val first = opponent.controls(bear(red, blue))
            everyWordBecomes(blue)
            colors { color ->
                val other = opponent.controls(bear(color))
                try { copied(first, other) } catch (_: IllegalMove) { return@colors false }
                resolve()
                other.zone == Zone.EXILE
            } shouldBe listOf(blue)
        }
        everyCopy("one of one spell") { first, other ->
            you.does(you.casts(exiling(), first)) { Effects.CopyTargetSpell(it) }
            chooseTargets(other)
        }
        everyCopy("one of each") { first, other ->
            val spell = you.casts(exiling(), first)
            you.resolves(instant { targets(TargetFilter.SpellOnStack, count = 2, minCount = 1); effect = Effects.CopyEachTargetSpell() }, spell)
            chooseTargets(other)
        }
        everyCopy("one for each other thing it could target") { first, other ->
            you.controls(enchantment { triggeredAbility { trigger = Triggers.you.casts(Filter.Instant); effect = Effects.CopyForEachOtherPossibleTarget(creatures) } })
            you.resolves(exiling(), first)
            if (decision != null) choose(other)
        }
    }

    section("In the order the changes were made") {
        fun Game.guards(knight: Obj) = colors { refuses { you.casts(damageSpell(0, cost(it)), knight) } }
        fun Game.knight() = you.controls(creature(1, 1) { keywordAbility(KeywordAbility.protectionFrom(red)) })
        rule("613.7", "one made before every word was changed reads the text first") {
            val knight = knight()
            recolor(knight, green, blue, Duration.Permanent)
            everyWordBecomes(green)
            guards(knight) shouldBe listOf(green)
        }
        rule("613.7", "one made after reads what the others left") {
            val knight = knight()
            everyWordBecomes(green)
            recolor(knight, green, blue, Duration.Permanent)
            guards(knight) shouldBe listOf(blue)
        }
        rule("613.7", "and a third change comes last again") {
            val knight = knight()
            everyWordBecomes(green)
            recolor(knight, green, blue, Duration.Permanent)
            everyWordBecomes(red)
            guards(knight) shouldBe listOf(red)
        }
    }
})
