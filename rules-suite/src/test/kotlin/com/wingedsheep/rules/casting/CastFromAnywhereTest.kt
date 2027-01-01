package com.wingedsheep.rules.casting

import com.wingedsheep.engine.core.*
import com.wingedsheep.rules.support.*
import com.wingedsheep.rules.support.Target as Aim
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
import com.wingedsheep.sdk.core.Format
import com.wingedsheep.sdk.scripting.GameObjectFilter as Filter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter as Group
import com.wingedsheep.sdk.scripting.values.DynamicAmount as Amount

/**
 * Every shape a spell comes in, cast from every place a spell can be cast from. Each cast is also checked against the
 * moves on offer, so a shape that a zone's offers forget fails here.
 */
class CastFromAnywhereTest : RulesTest({
    section("Freerunning") {
        val runner = creature(2, 2, cost = "{5}") { freerunning("{1}") }
        val alternative = via(AlternativeCostType.SELF_ALTERNATIVE)
        rule("702.173a", "combat damage by an Assassin counts after it leaves") {
            val card = you.holds(runner)
            val assassin = you.controls(creature(2, 2, type = "Creature — Assassin"))
            illegal { you.casts(card, paying = "{1}", with = alternative) }
            attack(assassin)
            combatDamage()
            you.does(assassin) { Effects.Destroy(it) }
            you.resolves(card, paying = "{1}", with = alternative)
        }
        rule("702.173a", "the Assassin's controller can pay a nonmana cost, the damaged player cannot") {
            val trick = instant("{4}", text = {
                freerunning(Costs.additional.ReturnToHand(Filter.Creature.withColor(Color.BLUE)))
            }) { effect = Effects.GainLife(1) }
            val assassin = creature(2, 2, type = "Creature — Assassin", cost = "{U}")
            val mine = you.controls(assassin)
            val theirs = opponent.controls(assassin)
            attack(mine)
            combatDamage()
            fun returnCost(obj: Obj) = via(AlternativeCostType.SELF_ALTERNATIVE, costs(returning = listOf(obj)))
            illegal { opponent.casts(trick, paying = "", with = returnCost(theirs)) }
            you.resolves(trick, paying = "", with = returnCost(mine))
            mine.zone shouldBe Zone.HAND
            you.life shouldBe 21
        }
        val leader = creature(2, 2, type = "Legendary Creature — Soldier", cost = "{1}") { keywords(Keyword.HASTE) }
        rule("903.3", "a commander qualifies without being an Assassin", format = Format.Commander(), commander = leader) {
            val commander = obj(state.getZone(you.id, Zone.COMMAND).single())
            you.resolves(commander)
            attack(commander)
            combatDamage()
            you.resolves(runner, paying = "{1}", with = alternative)
        }
        rule("702.173a", "combat damage from an ordinary creature is insufficient") {
            attack(you.controls(creature(2, 2)))
            combatDamage()
            illegal { you.casts(runner, paying = "{1}", with = alternative) }
        }
        for ((place, put) in listOf<Pair<String, Game.(CardDefinition) -> Obj>>(
            "hand" to { you.holds(it) },
            "graveyard" to { you.controls(static(MayCastFromGraveyard(Filter.Any))); you.hasInGraveyard(it) },
        )) rule("107.3a", "a freerunning cost with {X} asks for X, from the $place") {
            val card = put(sorcery("{5}", text = { freerunning("{X}{R}") }) { effect = Effects.GainLife(DynamicAmounts.xValue()) })
            attack(you.controls(creature(2, 2, type = "Creature — Assassin")))
            combatDamage()
            you.addMana("{X}{R}", x = 3)
            val offer = driver.legalActions(you.id).single { it.affordable && (it.action as? CastSpell)?.cardId == card.id }
            (offer.hasXCost to offer.maxAffordableX) shouldBe (true to 3)
            submit((offer.action as CastSpell).copy(xValue = 3))
            resolve()
            you.life shouldBe 23
        }
    }

    /** A [card] that gains life when it resolves, and how to cast it for [paying] with a creature in play to aim at. */
    class Shape(val name: String, val card: CardDefinition, val paying: String, val targets: Boolean = false, val face: String? = null, val with: CastSpell.() -> CastSpell = { this })

    val split = card("Left // Right") {
        layout = CardLayout.SPLIT
        face("Left") { manaCost = "{1}"; typeLine = "Instant"; spell { effect = gainLife() } }
        face("Right") {
            manaCost = "{2}"; typeLine = "Instant"
            spell { val it = target(TargetFilter.Creature); effect = Effects.Tap(it) then gainLife() }
        }
    }
    val dragon = creature(4, 4, cost = "{4}") {
        omen("Strike") { manaCost = "{1}"; typeLine = "Instant — Omen"; spell { effect = gainLife() } }
    }
    val celebrant = creature(2, 1, cost = "{2}") {
        modalBack("Silence") { manaCost = "{1}"; typeLine = "Instant"; spell { val it = target(TargetFilter.Creature); effect = Effects.Tap(it) then gainLife() } }
    }
    val knight = creature(2, 1, cost = "{2}") {
        adventure("Quest") { manaCost = "{1}"; typeLine = "Sorcery — Adventure"; spell { val it = target(TargetFilter.Creature); effect = Effects.Tap(it) then gainLife() } }
    }
    val shapes = listOf(
        Shape("a spell without targets", spell(gainLife(), "{1}"), "{1}"),
        Shape("a spell with a target", targeting(TargetFilter.Creature, "{1}") { Effects.Tap(it) then gainLife() }, "{1}", targets = true),
        Shape("an Aura", aura("{1}") { triggeredAbility { trigger = Triggers.self.enters(); effect = gainLife() } }, "{1}", targets = true),
        Shape("an X spell", instant("{X}{1}") { effect = gainLife() }, "{X}{1}") { copy(xValue = 2) },
        Shape("an X spell with a target", targeting(TargetFilter.Creature, "{X}{1}") { Effects.Tap(it) then gainLife() }, "{X}{1}", targets = true) { copy(xValue = 2) },
        Shape("a kicked spell", instant("{1}", text = { keywordAbility(KeywordAbility.kicker("{2}")) }) { effect = gainLife() }, "{3}", with = paying(ChoiceSlot.KICKED)),
        Shape(
            "a kicked spell with a target",
            instant("{1}", text = { keywordAbility(KeywordAbility.kicker("{2}")) }) { val it = target(TargetFilter.Creature); effect = Effects.Tap(it) then gainLife() },
            "{3}", targets = true, with = paying(ChoiceSlot.KICKED),
        ),
        Shape("chosen modes", instant("{1}") { modal(chooseCount = 1) { mode("Gain", gainLife()); mode("Draw", Effects.DrawCards(1)) } }, "{1}") { copy(chosenModes = listOf(0)) },
        Shape("one half of a split card", split, "{1}", face = "Left") { copy(faceIndex = 0) },
        Shape("the other half, with a target", split, "{2}", targets = true, face = "Right") { copy(faceIndex = 1) },
        Shape("an Omen", dragon, "{1}", face = "Strike") { copy(faceIndex = 0) },
        Shape("an Adventure", knight, "{1}", targets = true, face = "Quest") { copy(faceIndex = 0) },
        Shape("the back of a modal double-faced card", celebrant, "{1}", targets = true, face = "Silence") { copy(faceIndex = 0) },
    )

    val conditional = instant("{1}") { castOnlyIf(Conditions.YouControl(Filter.Artifact.token())); effect = gainLife() }
    fun Game.onlyWithAnArtifact(card: Obj, paying: String, with: CastSpell.() -> CastSpell) {
        illegal { you.casts(card, paying = paying, with = with) }
        you.does(Effects.CreateTreasure(1))
        you.resolves(card, paying = paying, with = with)
        you.life shouldBe 21
    }

    fun both(first: CastSpell.() -> CastSpell, second: CastSpell.() -> CastSpell): CastSpell.() -> CastSpell = { first().second() }

    fun Section.castFrom(place: String, with: CastSpell.() -> CastSpell = { this }, free: Boolean = false, except: (Shape) -> Boolean = { false }, put: Game.(CardDefinition) -> Obj) {
        for (shape in shapes.filterNot(except)) fact("$place: ${shape.name}") {
            val aim = opponent.controls(creature(0, 9))
            val card = put(shape.card)
            val targets = if (shape.targets) arrayOf<Aim>(aim) else emptyArray()
            you.resolves(card, *targets, x = if ("{X}" in shape.paying) 2 else null, paying = if (free) "" else shape.paying, with = both(shape.with, with))
            you.life shouldBe 21
        }
        rule("601.3", "$place: a spell with a condition, only while that is true") { onlyWithAnArtifact(put(conditional), if (free) "" else "{1}", with) }
    }

    /** Answers whatever the engine asks to cast a [shape] it found, until the spell has resolved. */
    fun Game.finishCasting(shape: Shape, aim: Obj) {
        repeat(6) {
            when (val asked = decision) {
                null -> { resolve(); if (decision == null) return }
                is YesNoDecision -> yes()
                is ChooseTargetsDecision -> chooseTargets(aim)
                is ChooseNumberDecision -> chooseNumber(asked.minValue)
                is ChooseModeDecision -> chooseMode(0)
                is ChooseOptionDecision -> chooseOption(shape.face ?: "Gain")
                else -> error("Unexpected question: $asked")
            }
        }
    }

    val zonePermissions = listOf<Pair<String, Game.(CardDefinition) -> Obj>>(
        "the graveyard" to { you.controls(static(MayCastFromGraveyard(Filter.Any))); you.hasInGraveyard(it) },
        "the top of the library" to { you.controls(static(PlayLandsAndCastFilteredFromTopOfLibrary(Filter.Any))); you.hasOnTopOfLibrary(it) },
        "exile" to { you.controls(static(MayPlayCardsFromExile(Filter.Any))); you.hasInExile(it) },
    )
    val cardPermissions = listOf<Pair<String, Game.(CardDefinition) -> Obj>>(
        "exile, this turn" to { shape ->
            you.hasInExile(shape).also { card -> you.does(card) { Effects.Pipeline { run(Effects.GrantMayPlayFromExile(gather(CardSource.ChosenTargets))) } } }
        },
        "exiled with a permanent" to { shape ->
            val vault = you.controls(artifact {
                staticAbility { ability = GrantMayCastFromLinkedExile() }
                activatedAbility { cost = Costs.Free; val it = target(TargetFilter.CardInGraveyard); effect = Effects.ExileLinkedToSource(it) }
            })
            you.hasInGraveyard(shape).also { you.activates(vault, it); resolve() }
        },
    )

    section("Paid for with something other than its mana cost") {
        for ((place, put) in zonePermissions + cardPermissions) {
            fun helped(delved: List<Obj>, convoked: Obj): CastSpell.() -> CastSpell = {
                copy(alternativePayment = AlternativePaymentChoice(delvedCards = delved.map { it.id }, convokedCreatures = mapOf(convoked.id to ConvokePayment(Color.GREEN))))
            }
            fun Game.delvable(spell: Obj) = you.graveyard.filter { it.id != spell.id }
            rule("702.66a", "$place: delve and convoke, beside mana") {
                val card = put(instant("{3}{G}", text = { keywords(Keyword.DELVE, Keyword.CONVOKE) }) {
                    val it = target(TargetFilter.Creature); effect = Effects.Tap(it) then gainLife()
                })
                val aim = opponent.controls(creature(0, 9))
                val elf = you.controls(creature(1, 1, cost = "{G}"))
                you.controls(land("Basic Land — Forest"))
                if (delvable(card).isEmpty()) you.hasInGraveyard(land()) // what granted the permission may be there already
                you.canCast(card) shouldBe false
                you.hasInGraveyard(land())
                you.canCast(card) shouldBe true
                you.resolves(card, aim, paying = "{1}", with = helped(delvable(card), elf))
                you.life shouldBe 21
            }
            rule("702.66a", "$place: delve and convoke alone, for a spell no mana can be spent on") {
                val card = put(creature(8, 8, Keyword.CONVOKE, Keyword.DELVE, cost = "{2}{B/G}") { castManaSources = Filter.None })
                val elf = you.controls(creature(1, 1, cost = "{G}"))
                repeat(3) { you.controls(land("Basic Land — Forest")) }
                if (delvable(card).isEmpty()) you.hasInGraveyard(land())
                you.canCast(card) shouldBe false
                you.hasInGraveyard(land())
                you.canCast(card) shouldBe true
                you.resolves(card, paying = "", with = helped(delvable(card), elf))
                card.onBattlefield shouldBe true
            }
            rule("118.9", "$place: its own other cost, which a spell without a mana cost needs") {
                val own = via(AlternativeCostType.SELF_ALTERNATIVE)
                val card = put(instant("", text = { selfAlternativeCost = SelfAlternativeCost(ManaCost.parse("{R}"), condition = Conditions.YouControl(Filter.Artifact.token())) }) {
                    val it = target(TargetFilter.Creature); effect = Effects.Tap(it) then gainLife()
                })
                val aim = opponent.controls(creature(0, 9))
                you.controls(land("Basic Land — Mountain"))
                you.canCast(card) shouldBe false
                you.does(Effects.CreateTreasure(1))
                illegal { you.casts(card, aim, paying = "") }
                you.resolves(card, aim, paying = "{R}", with = own)
                you.life shouldBe 21
            }
        }
        rule("702.66a", "delve pays no colored symbol, even when any mana may be spent on it") {
            you.controls(static(MayPlayCardsFromExile(Filter.Any, withAnyManaType = true)))
            val card = you.hasInExile(instant("{1}{G}", text = { keywords(Keyword.DELVE) }) { effect = gainLife() })
            repeat(2) { you.hasInGraveyard(land()) }
            you.canCast(card) shouldBe false
            you.addMana("{R}")
            givePriorityTo(you)
            you.canCast(card) shouldBe true
        }
        rule("107.3a", "a card exiled for its own other cost sets X, from a graveyard as from hand") {
            you.controls(static(MayCastFromGraveyard(Filter.Any)))
            val shoal = you.hasInGraveyard(instant("{X}{G}{G}", text = {
                selfAlternativeCost = SelfAlternativeCost(ManaCost.ZERO, additionalCosts = listOf(
                    Costs.additional.ExileCards(filter = Filter.Any.withColor(Color.GREEN).manaValueEqualsX(), fromZone = CostZone.HAND)))
            }) { effect = Effects.GainLife(DynamicAmounts.xValue()) })
            val payer = you.holds(creature(3, 3, cost = "{2}{G}"))
            you.legalActions.filterIsInstance<CastSpell>().filter { it.cardId == shoal.id }.map { it.xValue } shouldBe listOf(3)
            you.resolves(shoal, x = 3, paying = "", with = via(AlternativeCostType.SELF_ALTERNATIVE, costs(exiling = listOf(payer))))
            (you.life to payer.zone) shouldBe (23 to Zone.EXILE)
        }
        rule("702.66a", "a card its permission exiles can't be delved as well") {
            you.controls(static(MayCastFromGraveyard(Filter.Any, additionalCost = Costs.additional.ExileCards(count = 1, fromZone = CostZone.GRAVEYARD))))
            val card = you.hasInGraveyard(instant("{1}", text = { keywords(Keyword.DELVE) }) { effect = gainLife() })
            you.hasInGraveyard(land())
            you.canCast(card) shouldBe false
            you.hasInGraveyard(land())
            you.canCast(card) shouldBe true
        }
    }

    section("By a permission for the zone") {
        for ((place, put) in zonePermissions) castFrom(place, put = put)
    }

    section("Face down, from any zone the 2/2 could be cast from") {
        val creatures = Filter.Creature
        val faceDown: CastSpell.() -> CastSpell = { copy(castFaceDown = true) }
        val hidden = creature(5, 5, cost = "{6}{R}", type = "Creature — Bear") { morph = "{1}" }
        fun Game.castHidden(card: Obj, paying: String = "{3}") {
            you.resolves(card, paying = paying, with = faceDown)
            card.stats shouldBe (2 to 2)
        }
        rule("702.37c", "the top of your library") {
            you.controls(static(CastSpellTypesFromTopOfLibrary(creatures)))
            castHidden(you.hasOnTopOfLibrary(hidden))
        }
        rule("702.168b", "the top of your library, with disguise") {
            you.controls(static(CastSpellTypesFromTopOfLibrary(creatures)))
            castHidden(you.hasOnTopOfLibrary(creature(5, 5, cost = "{6}") { keywordAbility(KeywordAbility.disguise("{1}")) }))
        }
        rule("702.37c", "the graveyard") {
            you.controls(static(MayCastFromGraveyard(creatures, lifeCost = 1)))
            val card = you.hasInGraveyard(hidden)
            you.resolves(card, paying = "{3}") { copy(castFaceDown = true, graveyardLifeCost = 1) }
            (card.stats to you.life) shouldBe ((2 to 2) to 19)
        }
        rule("702.37c", "exile") {
            val card = you.hasInExile(hidden)
            you.does(card) { Effects.Pipeline { run(Effects.GrantMayPlayFromExile(gather(CardSource.ChosenTargets))) } }
            castHidden(card)
        }
        rule("708.4", "not by a permission for the card's color or type") {
            you.controls(static(CastSpellTypesFromTopOfLibrary(creatures.withColor(Color.RED))))
            you.controls(static(CastSpellTypesFromTopOfLibrary(creatures.withSubtype(Subtype.BEAR))))
            val card = you.hasOnTopOfLibrary(hidden)
            illegal { you.casts(card, paying = "{3}", with = faceDown) }
            you.resolves(card, paying = "{6}{R}")
        }
        rule("118.9a", "not by a permission to cast it for free, which is another alternative cost") {
            you.controls(static(PlayFromTopWithAlternativeCost(withoutPayingManaCost = true)))
            val card = you.hasOnTopOfLibrary(hidden)
            illegal { you.casts(card, paying = "{3}", with = faceDown) }
            illegal { you.casts(card, paying = "", with = faceDown) }
        }
        rule("903.8", "the command zone, with the commander tax", format = Format.Commander(),
            commander = hidden.copy(typeLine = TypeLine.parse("Legendary Creature — Bear"))) {
            val card = obj(state.getZone(you.id, Zone.COMMAND).single())
            castHidden(card)
            opponent.resolves(destroySpell, card)
            yes()
            castHidden(card, "{5}")
        }
    }

    section("By a permission for the card") {
        for ((place, put) in cardPermissions) castFrom(place, put = put)
        rule("716.3", "for its Adventure alone, when that is all it says") {
            val knight = you.controls(creature(3, 2, cost = "{1}") {
                triggeredAbility {
                    trigger = Triggers.self.dies()
                    effect = Effects.Pipeline {
                        run(Effects.GrantMayPlayFromExile(gather(CardSource.FromZone(Zone.GRAVEYARD, Player.You, Filter.Any.sourceItself())), castFaceIndex = 0))
                    }
                }
                adventure("Whispers") { manaCost = "{2}"; typeLine = "Sorcery — Adventure"; spell { effect = gainLife() } }
            })
            you.resolves(destroySpell, knight)
            illegal { you.casts(knight, paying = "{1}") }
            you.resolves(knight, paying = "{2}") { copy(faceIndex = 0) }
            (you.life to knight.zone) shouldBe (21 to Zone.EXILE)
        }
    }

    section("For free") {
        val priced = { it: Shape -> "X" in it.name || "kicked" in it.name }
        val unpaid: CastSpell.() -> CastSpell = { copy(useWithoutPayingManaCost = true) }
        castFrom("exile", free = true, except = priced) { shape ->
            you.hasInExile(shape).also { card ->
                you.does(card) { Effects.Pipeline { val it = gather(CardSource.ChosenTargets); run(Effects.GrantMayPlayFromExile(it)); run(Effects.GrantPlayWithoutPayingCost(it)) } }
            }
        }
        castFrom("the top of the library", free = true, except = priced) {
            you.controls(static(PlayFromTopWithAlternativeCost(withoutPayingManaCost = true)))
            you.hasOnTopOfLibrary(it)
        }
        castFrom("the hand", with = unpaid, free = true, except = priced) { you.controls(static(MayCastWithoutPayingManaCost(controllerOnly = true))); you.holds(it) }
        rule("118.9a", "not for the card's own other cost as well") {
            val mastery = instant("{3}{R}", text = { selfAlternativeCost = SelfAlternativeCost(ManaCost.parse("{R}")) }) {
                effect = Effects.If(Conditions.SelfAlternativeCostWasPaid, gainLife(5), gainLife())
            }
            you.controls(static(MayCastWithoutPayingManaCost()))
            val card = you.holds(mastery)
            illegal { you.casts(card, paying = "{R}") { via(AlternativeCostType.SELF_ALTERNATIVE)().copy(useWithoutPayingManaCost = true) } }
            you.resolves(card, paying = "") { copy(useWithoutPayingManaCost = true) }
            you.life shouldBe 21
        }
        rule("601.3", "only by the player whose next spell was made free") {
            you.does(Effects.GrantNextSpellFreeCast())
            val theirs = opponent.holds(instant("{5}") { effect = gainLife() })
            opponent.canCast(theirs) shouldBe false
            illegal { opponent.casts(theirs, paying = "") { copy(useWithoutPayingManaCost = true) } }
            you.resolves(you.holds(instant("{5}") { effect = gainLife() }), paying = "") { copy(useWithoutPayingManaCost = true) }
            you.life shouldBe 21
        }
        rule("118.9", "an alternative cost may bind X to the mana value of a card exiled from hand") {
            val spell = instant("{X}{G}{G}", text = {
                selfAlternativeCost = SelfAlternativeCost(ManaCost.ZERO, additionalCosts = listOf(
                    Costs.additional.ExileCards(filter = Filter.Any.withColor(Color.GREEN).manaValueEqualsX(), fromZone = CostZone.HAND)
                ))
            }) { effect = Effects.GainLife(DynamicAmounts.xValue()) }
            val card = you.holds(spell)
            val payer = you.holds(creature(2, 2, cost = "{2}{G}"))
            you.legalActions.filterIsInstance<CastSpell>()
                .filter { it.cardId == card.id && it.alternativeCostType == AlternativeCostType.SELF_ALTERNATIVE }
                .map { it.xValue } shouldBe listOf(3)
            val alternative = via(AlternativeCostType.SELF_ALTERNATIVE, costs(exiling = listOf(payer)))
            illegal { you.casts(card, paying = "", x = 4, with = alternative) }
            you.resolves(card, paying = "", x = 3, with = alternative)
            (you.life to payer.zone) shouldBe (23 to Zone.EXILE)
            you.resolves(spell, x = 2, paying = "{2}{G}{G}")
            you.life shouldBe 25
        }
        rule("118.9", "with a card of the right color, exiled from hand") {
            val will = instant("{3}{U}{U}", text = {
                selfAlternativeCost = SelfAlternativeCost(ManaCost.parse("{0}"), additionalCosts = listOf(Costs.additional.ExileCards(count = 1, filter = Filter.Any.withColor(Color.BLUE), fromZone = CostZone.HAND)))
            }) { effect = gainLife() }
            val card = you.holds(will)
            val (red, blue) = you.holds(creature(1, 1, cost = "{R}")) to you.holds(creature(1, 1, cost = "{U}"))
            illegal { you.casts(card, paying = "", with = via(AlternativeCostType.SELF_ALTERNATIVE, costs(exiling = listOf(red)))) }
            you.resolves(card, paying = "", with = via(AlternativeCostType.SELF_ALTERNATIVE, costs(exiling = listOf(blue))))
            (you.life to blue.zone) shouldBe (21 to Zone.EXILE)
        }
    }

    section("By a keyword for the card") {
        val notInstant = { it: Shape -> it.name in setOf("an Aura", "an Omen", "an Adventure", "the back of a modal double-faced card") }
        castFrom("flashback", with = via(AlternativeCostType.FLASHBACK), except = notInstant) {
            you.controls(static(GraveyardCardsHaveCastKeyword(GraveyardCastKeyword.Flashback, Filter.Instant)))
            you.hasInGraveyard(it)
        }
        castFrom("mayhem", with = via(AlternativeCostType.MAYHEM), except = notInstant) {
            you.controls(static(GraveyardCardsHaveCastKeyword(GraveyardCastKeyword.Mayhem, Filter.Instant)))
            you.holds(it).also { you.does(Effects.Discard(1)) }
        }
    }

    section("By a keyword it has") {
        /** [shape] with [keyword] at the price it normally has. */
        fun Section.castWith(name: String, way: AlternativeCostType, from: Seat.(CardDefinition) -> Obj, only: (Shape) -> Boolean, keyword: (String) -> KeywordAbility) {
            for (shape in shapes.filter { "kicked" !in it.name && it.face == null && only(it) }) fact("$name: ${shape.name}") {
                val aim = opponent.controls(creature(0, 9))
                val card = you.from(shape.card.copy(keywordAbilities = shape.card.keywordAbilities + keyword(shape.paying)))
                val targets = if (shape.targets) arrayOf<Aim>(aim) else emptyArray()
                you.canCast(card) shouldBe false
                you.resolves(card, *targets, x = if ("{X}" in shape.paying) 2 else null, paying = shape.paying, with = both(shape.with, via(way)))
                you.life shouldBe 21
            }
            rule("601.3", "$name: a spell with a condition, only while that is true") {
                onlyWithAnArtifact(you.from(conditional.copy(keywordAbilities = listOf(keyword("{1}")))), "{1}", via(way))
            }
        }
        val instants = { it: Shape -> it.name != "an Aura" }
        castWith("flashback", AlternativeCostType.FLASHBACK, Seat::hasInGraveyard, instants, KeywordAbility::flashback)
        castWith("harmonize", AlternativeCostType.HARMONIZE, Seat::hasInGraveyard, instants, KeywordAbility::harmonize)
        castWith("escape", AlternativeCostType.ESCAPE, Seat::hasInGraveyard, { true }) { KeywordAbility.escape(it) }
        castWith("warp", AlternativeCostType.WARP, Seat::holds, { !instants(it) }, KeywordAbility::warp)
        rule("702.146a", "disturb: an Aura on the back") {
            val aim = opponent.controls(creature(0, 9))
            val card = you.hasInGraveyard(CardDefinition.doubleFacedPermanent(
                creature(1, 1, cost = "{5}") { disturb("{1}") },
                aura("") { triggeredAbility { trigger = Triggers.self.enters(); effect = gainLife() } },
            ))
            you.canCast(card) shouldBe false
            you.resolves(card, aim, paying = "{1}", with = via(AlternativeCostType.DISTURB))
            you.life shouldBe 21
        }
    }

    section("As an effect resolves") {
        fun Section.castBy(effect: String, except: (Shape) -> Boolean = { false }, cast: Game.() -> Unit) {
            for (shape in shapes.filterNot { "kicked" in it.name || except(it) }) fact("$effect: ${shape.name}") {
                val aim = opponent.controls(creature(0, 9))
                you.hasOnTopOfLibrary(shape.card)
                cast()
                finishCasting(shape, aim)
                you.life shouldBe 21
            }
        }
        castBy("discover") { you.does(Effects.Discover(9)) }
        castBy("cascade") {
            you.casts(creature(3, 3, cost = "{9}") { triggeredAbility { trigger = Triggers.self.isCast(); effect = Effects.Cascade } })
            resolveTop()
        }
        rule("702.85a", "cascade can't cast the side that costs as much as its own spell") {
            val aim = opponent.controls(creature(0, 9))
            you.hasOnTopOfLibrary(creature(2, 1, cost = "{2}") {
                adventure("Ordeal") { manaCost = "{3}"; typeLine = "Sorcery — Adventure"; spell { val it = target(TargetFilter.Creature); effect = Effects.Destroy(it) } }
            })
            you.casts(creature(3, 3, cost = "{3}") { triggeredAbility { trigger = Triggers.self.isCast(); effect = Effects.Cascade } })
            resolveTop()
            yes()
            decision shouldBe null
            resolve()
            (aim.onBattlefield to you.creatures.size) shouldBe (true to 2)
        }
        fact("half of a split card counts as one of up to N spells") {
            opponent.controls(creature(0, 9))
            val cards = List(2) { you.hasInGraveyard(split) }
            you.does(Effects.Pipeline { castSpellsForFree(gather(Zone.GRAVEYARD, filter = Filter.Instant), maxCasts = 1) })
            choose(cards[0])
            chooseOption("Left")
            decision shouldBe null
            resolve()
            you.life shouldBe 21
        }
        castBy("a card found in a zone") {
            you.does(Effects.Pipeline { run(Effects.CastFromCollectionWithoutPayingCost(gather(CardSource.TopOfLibrary(Amount.Fixed(1))))) })
        }
        rule("118.9", "a card with suspend, at once for its suspend cost") {
            you.addMana("{1}")
            val spell = you.holds(sorcery("{9}", text = { keywordAbility(KeywordAbility.suspend("{1}", 4)) }) { effect = gainLife() })
            you.does(Effects.Pipeline { run(Effects.CastForSuspendCost(chooseUpTo(1, gather(Zone.HAND), filter = Filter.Any.withKeyword(Keyword.SUSPEND)))) })
            choose(spell)
            if (decision is YesNoDecision) yes()
            resolve()
            you.life shouldBe 21
            (spell.inGraveyard to you.floatingMana) shouldBe (true to 0)
        }
        castBy("a card found, for its cost") {
            you.addMana("{9}")
            you.does(Effects.Pipeline { run(Effects.CastFromCollection(gather(CardSource.TopOfLibrary(Amount.Fixed(1))))) })
        }
    }

    fun Game.asksX() = pending<ChooseNumberDecision>().let { it.minValue..it.maxValue }
    fun Game.castTopCard(cast: (CollectionSlot) -> Effect = { Effects.CastFromCollectionWithoutPayingCost(it) }) =
        you.does(Effects.Pipeline { run(cast(gather(CardSource.TopOfLibrary(Amount.Fixed(1))))) })

    /** Ways an effect casts the top card of the library without paying its mana cost. */
    val ways = mapOf<String, Game.() -> Unit>(
        "discover" to { you.does(Effects.Discover(9)); yes() },
        "cascade" to {
            you.casts(creature(3, 3, cost = "{9}") { triggeredAbility { trigger = Triggers.self.isCast(); effect = Effects.Cascade } })
            resolveTop()
            yes()
        },
        "a card found in a zone" to { castTopCard() },
    )

    section("As an effect resolves, by discarding X cards") {
        fun discarding(cost: AdditionalCost = Costs.additional.DiscardVariableCards(), mana: String = "{2}") =
            instant(mana, text = { additionalCost(cost) }) { effect = Effects.GainLife(DynamicAmounts.xValue()) }

        for ((name, cast) in ways) {
            rule("601.2b", "$name: you announce X, then discard exactly that many") {
                val cards = List(3) { you.holds(land()) }
                you.hasOnTopOfLibrary(discarding())
                cast()
                asksX() shouldBe 0..3
                chooseNumber(2)
                with(pending<SelectCardsDecision>()) { Triple(minSelections, maxSelections, options.size) shouldBe Triple(2, 2, 3) }
                choose(cards[0], cards[2])
                cards.map { it.inGraveyard } shouldBe listOf(true, false, true)
                resolve()
                you.life shouldBe 22
            }
            rule("601.2c", "$name: X comes before the X targets, and is no more than there are") {
                val bears = List(2) { opponent.controls(creature(1, 1)) }
                val cards = List(3) { you.holds(land()) }
                you.hasOnTopOfLibrary(instant("{2}", text = { additionalCost(Costs.additional.DiscardVariableCards()) }) {
                    val chosen = targets(TargetFilter.Creature.opponentControls(), exactly = DynamicAmounts.xValue())
                    effect = Effects.ForEachTargetOf(chosen, Effects.Destroy(EffectTarget.IterationEntity))
                })
                cast()
                asksX() shouldBe 0..2
                chooseNumber(1)
                with(pending<ChooseTargetsDecision>().targetRequirements.single()) { (minTargets to maxTargets) shouldBe (1 to 1) }
                chooseTargets(bears[1])
                choose(cards[0])
                resolve()
                (bears.map { it.onBattlefield } to you.hand.size) shouldBe (listOf(true, false) to 2)
            }
        }
        fact("none, or the whole hand, without asking which") {
            repeat(2) { you.holds(land()) }
            you.hasOnTopOfLibrary(discarding())
            castTopCard()
            chooseNumber(0)
            resolve()
            (you.life to you.hand.size) shouldBe (20 to 2)
            you.hasOnTopOfLibrary(discarding())
            castTopCard()
            chooseNumber(2)
            decision shouldBe null
            resolve()
            (you.life to you.hand.size) shouldBe (22 to 0)
        }
        fact("of a kind: no more than you hold, and which is asked even if there is no other") {
            you.holds(land())
            val bear = you.holds(creature(1, 1))
            you.hasOnTopOfLibrary(discarding(Costs.additional.DiscardVariableCards(filter = Filter.Creature)))
            castTopCard()
            asksX() shouldBe 0..1
            chooseNumber(1)
            choose(bear)
            resolve()
            (you.life to bear.inGraveyard) shouldBe (21 to true)
        }
        rule("701.9b", "at random: only X is asked") {
            repeat(3) { you.holds(land()) }
            you.hasOnTopOfLibrary(discarding(Costs.additional.DiscardVariableCards(random = true)))
            castTopCard()
            asksX() shouldBe 0..3
            chooseNumber(2)
            decision shouldBe null
            you.hand.size shouldBe 1
            resolve()
            you.life shouldBe 22
        }
        rule("601.2h", "a card discarded to cast it at all is not one of the X") {
            val cards = List(3) { you.holds(land()) }
            you.hasOnTopOfLibrary(discarding())
            castTopCard { Effects.CastFromCollectionByPaying(it, Costs.additional.DiscardCards()) }
            asksX() shouldBe 0..2
            chooseNumber(1)
            choose(cards[0])
            pending<SelectCardsDecision>().options shouldBe listOf(cards[1].id, cards[2].id)
            choose(cards[1])
            resolve()
            (you.life to you.hand) shouldBe (21 to listOf(cards[2]))
        }
        rule("601.2h", "not at all without the fewest cards it takes") {
            for (random in listOf(false, true)) {
                val card = you.hasOnTopOfLibrary(discarding(Costs.additional.DiscardVariableCards(minCount = 1, filter = Filter.Creature, random = random)))
                you.does(Effects.Discover(9))
                yes()
                decision shouldBe null
                resolve()
                (you.life to card.zone) shouldBe (20 to Zone.HAND)
            }
        }
        rule("107.3b", "an {X} in its mana cost is 0 for free, and paid for as well otherwise") {
            repeat(3) { you.holds(land()) }
            you.hasOnTopOfLibrary(discarding(mana = "{X}{1}"))
            castTopCard()
            asksX() shouldBe 0..0
            chooseNumber(0)
            resolve()
            (you.life to you.hand.size) shouldBe (20 to 3)
            you.addMana("{3}")
            you.hasOnTopOfLibrary(discarding(mana = "{X}{1}"))
            castTopCard { Effects.CastFromCollection(it) }
            asksX() shouldBe 0..2
            chooseNumber(2)
            choose(you.hand[0], you.hand[1])
            resolve()
            Triple(you.life, you.hand.size, you.floatingMana) shouldBe Triple(22, 1, 0)
        }
        rule("115.5", "cast from the graveyard, it isn't one of its own X targets") {
            val (other, card) = you.hasInGraveyard(land()) to you.hasInGraveyard(instant("{2}", text = { additionalCost(Costs.additional.DiscardVariableCards()) }) {
                val chosen = targets(TargetFilter.CardInGraveyard, exactly = DynamicAmounts.xValue())
                effect = Effects.ForEachTargetOf(chosen, Effects.ReturnToHand(EffectTarget.IterationEntity))
            })
            repeat(2) { you.holds(land()) }
            you.does(Effects.Pipeline { run(Effects.CastFromCollectionWithoutPayingCost(gather(CardSource.FromZone(Zone.GRAVEYARD, Player.You, Filter.Instant)))) })
            asksX() shouldBe 0..1
            chooseNumber(1)
            pending<ChooseTargetsDecision>().legalTargets.values.single() shouldBe listOf(other.id)
            chooseTargets(other)
            choose(you.hand[0])
            resolve()
            (other.zone to card.zone) shouldBe (Zone.HAND to Zone.GRAVEYARD)
        }
    }

    section("As an effect resolves, for a cost with an X") {
        fun draining(cost: AdditionalCost, mana: String = "{2}") =
            instant(mana, text = { additionalCost(cost) }) { effect = Effects.LoseLife(DynamicAmounts.xValue(), EffectTarget.PlayerRef(Player.EachOpponent)) }

        /** A [cost] you can pay with X up to [most], once [ready]; [pay] picks what an X of 2 takes from it, and [paid] says whether it took that. */
        class XCost<T>(val name: String, val cost: AdditionalCost, val most: Int, val ready: Game.() -> T, val pay: Game.(T) -> Unit, val paid: Game.(T) -> Boolean) {
            fun Game.check(cast: Game.() -> Unit) {
                val board = ready()
                you.hasOnTopOfLibrary(draining(cost))
                cast()
                asksX() shouldBe 0..most
                chooseNumber(2)
                pay(board)
                decision shouldBe null
                paid(board) shouldBe true
                resolve()
                opponent.life shouldBe 18
            }
        }
        val bears: Game.() -> List<Obj> = { List(3) { you.controls(creature(1, 1)) } }
        val twoOfThem: Game.(List<Obj>) -> Unit = { choose(it[0], it[2]) }
        val costs = listOf(
            XCost("sacrificing X creatures", Costs.additional.SacrificeX(Filter.Creature), 3, bears, twoOfThem) { all -> all.map { it.inGraveyard } == listOf(true, false, true) },
            XCost("returning X creatures", Costs.additional.ReturnXToHand(Filter.Creature), 3, bears, twoOfThem) { all -> all.map { it.zone } == listOf(Zone.HAND, Zone.BATTLEFIELD, Zone.HAND) },
            XCost("exiling X cards from your graveyard", Costs.additional.ExileVariableCards(minCount = 0), 3, { List(3) { you.hasInGraveyard(land()) } }, twoOfThem) { all ->
                all.map { it.zone } == listOf(Zone.EXILE, Zone.GRAVEYARD, Zone.EXILE)
            },
            XCost("paying X life", Costs.additional.PayXLife(), 20, {}, {}) { you.life == 18 },
            XCost("paying X energy", Costs.additional.PayPlayerCounters(CounterType.ENERGY, DynamicAmounts.xValue()), 3, { you.does(Effects.GetEnergy(3)) }, {}) { you.counters(CounterType.ENERGY) == 1 },
            XCost("blighting X", Costs.additional.BlightVariable(), 4, { listOf(you.controls(creature(1, 4)), you.controls(creature(3, 3))) }, { choose(it[1]) }) { all ->
                all.map { it.stats } == listOf(1 to 4, 1 to 1)
            },
            XCost(
                "removing X counters", Costs.additional.RemoveXCounters(CounterType.PLUS_ONE_PLUS_ONE, Filter.Creature), 5,
                { listOf(3, 2).map { you.controls(creature(1, 1)).withCounters(CounterType.PLUS_ONE_PLUS_ONE, it) } }, { choose(it[0], it[1]) },
            ) { all -> all.map { it.counters() } == listOf(2, 1) },
            XCost("collecting evidence X", AdditionalCost.Atom(CostAtom.CollectEvidence(DynamicAmounts.xValue())), 4, { listOf("{1}", "{3}").map { you.hasInGraveyard(artifact(it)) } }, { choose(it[1]) }) { all ->
                all.map { it.zone } == listOf(Zone.GRAVEYARD, Zone.EXILE)
            },
        )
        for ((way, cast) in ways) for (cost in costs) {
            rule("601.2b", "$way: ${cost.name}, X announced first") { with(cost) { check(cast) } }
        }
        rule("107.3a", "sacrificing something with mana value X: X is one of theirs") {
            val (small, big) = you.controls(artifact("{1}")) to you.controls(artifact("{4}"))
            val spare = you.controls(artifact("{4}"))
            you.hasOnTopOfLibrary(draining(Costs.additional.SacrificePermanent(Filter.Artifact.manaValueEqualsX())))
            castTopCard()
            asksX() shouldBe 1..4
            illegal { chooseNumber(2) }
            chooseNumber(4)
            pending<SelectCardsDecision>().options shouldBe listOf(big.id, spare.id)
            choose(big)
            resolve()
            Triple(opponent.life, small.onBattlefield, big.inGraveyard) shouldBe Triple(16, true, true)
        }
        fact("X counters from one creature, or all there are, without asking which") {
            val bear = you.controls(creature(1, 1)).withCounters(CounterType.PLUS_ONE_PLUS_ONE, 3)
            you.hasOnTopOfLibrary(draining(Costs.additional.RemoveXCounters(CounterType.PLUS_ONE_PLUS_ONE, Filter.Creature)))
            castTopCard()
            chooseNumber(2)
            decision shouldBe null
            bear.counters() shouldBe 1
        }
        fact("sacrificing or tapping any number: you choose which, or none") {
            for (cost in listOf(Costs.additional.SacrificePermanents(Filter.Creature), Costs.additional.TapPermanentsVariable(Filter.Creature))) {
                val creatures = List(2) { you.controls(creature(1, 1)) }
                fun spent() = creatures.map { it.isTapped || it.inGraveyard }
                for (picked in listOf(emptyList(), listOf(creatures[1]))) {
                    you.hasOnTopOfLibrary(draining(cost))
                    castTopCard()
                    with(pending<SelectCardsDecision>()) { (minSelections to maxSelections) shouldBe (0 to 2) }
                    choose(*picked.toTypedArray())
                    resolve()
                    spent() shouldBe creatures.map { it in picked }
                }
                creatures.filter { it.onBattlefield }.forEach { you.does(it) { bear -> Effects.Exile(bear) } }
            }
        }
        rule("119.4", "life paid to cast it at all is not part of X") {
            you.hasOnTopOfLibrary(draining(Costs.additional.PayXLife()))
            castTopCard { Effects.CastFromCollectionByPaying(it, Costs.additional.PayLife(5)) }
            asksX() shouldBe 0..15
            chooseNumber(14)
            resolve()
            (you.life to opponent.life) shouldBe (1 to 6)
        }
        rule("601.2h", "a creature sacrificed to cast it at all is not one of the X") {
            val creatures = List(3) { you.controls(creature(1, 1)) }
            you.hasOnTopOfLibrary(draining(Costs.additional.SacrificeX(Filter.Creature)))
            castTopCard { Effects.CastFromCollectionByPaying(it, Costs.additional.SacrificePermanent(Filter.Creature)) }
            asksX() shouldBe 0..2
            chooseNumber(1)
            choose(creatures[0])
            pending<SelectCardsDecision>().options shouldBe listOf(creatures[1].id, creatures[2].id)
            choose(creatures[1])
            resolve()
            (you.creatures to opponent.life) shouldBe (listOf(creatures[2]) to 19)
        }
        rule("601.2h", "a card exiled to cast it at all is not one of the X") {
            val cards = List(3) { you.hasInGraveyard(land()) }
            you.hasOnTopOfLibrary(draining(Costs.additional.ExileVariableCards(minCount = 0)))
            castTopCard { Effects.CastFromCollectionByPaying(it, Costs.additional.ExileCards(count = 1)) }
            asksX() shouldBe 0..2
            chooseNumber(1)
            choose(cards[0])
            choose(cards[1])
            resolve()
            (cards.map { it.zone } to opponent.life) shouldBe (listOf(Zone.EXILE, Zone.EXILE, Zone.GRAVEYARD) to 19)
        }
        rule("107.3b", "an {X} it doesn't pay is 0, so the cost takes nothing") {
            repeat(2) { you.hasInGraveyard(land()) }
            you.hasOnTopOfLibrary(draining(Costs.additional.ExileVariableCards(minCount = 0), mana = "{X}{1}"))
            castTopCard()
            asksX() shouldBe 0..0
            chooseNumber(0)
            resolve()
            opponent.life shouldBe 20
        }
        for ((way, cast) in ways) rule("107.3b", "$way: an {X} it doesn't pay takes no life either") {
            you.hasOnTopOfLibrary(draining(Costs.additional.PayXLife(), mana = "{X}{1}"))
            cast()
            asksX() shouldBe 0..0
            chooseNumber(0)
            resolve()
            (you.life to opponent.life) shouldBe (20 to 20)
        }
        rule("119.4", "an {X} it does pay is no more than the life there is to pay it with") {
            you.life = 3
            you.hasOnTopOfLibrary(draining(Costs.additional.PayXLife(), mana = "{X}{1}"))
            you.addMana("{9}")
            you.does(Effects.Pipeline { run(Effects.CastFromCollection(gather(CardSource.TopOfLibrary(Amount.Fixed(1))))) })
            asksX() shouldBe 0..3
            chooseNumber(2)
            resolve()
            (you.life to opponent.life) shouldBe (1 to 18)
        }
        for ((way, cast) in ways) rule("601.2b", "$way: not at all when X can't be as much as the cost asks") {
            val bear = opponent.controls(creature(1, 1))
            you.does(Effects.SetLifeTotal(2))
            for (targets in listOf(false, true)) {
                val card = you.hasOnTopOfLibrary(instant("{2}", text = { additionalCost(Costs.additional.PayXLife(minCount = 3)) }) {
                    effect = if (targets) Effects.Destroy(target(TargetFilter.Creature)) else gainLife()
                })
                cast()
                decision shouldBe null
                resolve()
                Triple(you.life, bear.onBattlefield, card.zone) shouldBe Triple(2, true, if (way == "discover") Zone.HAND else Zone.LIBRARY)
            }
        }
        for ((way, cast) in ways) rule("601.2c", "$way: X decides what can be a target") {
            val row = (1..3).map { opponent.controls(creature(0, 9, cost = "{$it}")) }
            you.hasOnTopOfLibrary(instant("{2}", text = { additionalCost(Costs.additional.PayXLife()) }) {
                effect = Effects.Destroy(target(TargetFilter(Filter.Creature.manaValueAtMostX())))
            })
            cast()
            chooseNumber(2)
            pending<ChooseTargetsDecision>().legalTargets.values.single() shouldBe listOf(row[0].id, row[1].id)
            chooseTargets(row[1])
            resolve()
            (row.map { it.onBattlefield } to you.life) shouldBe (listOf(true, false, true) to 18)
        }
        for ((way, cast) in ways) rule("107.3c", "$way: an X an opponent defines is one of theirs, not between them", players = 3) {
            fun counting(targets: Boolean) = instant("{X}") {
                xDefinedByOpponent = DynamicAmounts.count(Player.You, Zone.BATTLEFIELD, Filter.Creature)
                val aim = if (targets) target(TargetFilter.Creature) else null
                effect = Effects.GainLife(DynamicAmounts.xValue()).let { if (aim == null) it else Effects.Tap(aim) then it }
            }
            val bear = opponent.controls(creature(1, 1))
            repeat(3) { thirdPlayer.controls(creature(1, 1)) }
            for (targets in listOf(false, true)) {
                you.hasOnTopOfLibrary(counting(targets))
                cast()
                asksX() shouldBe 1..3
                illegal { chooseNumber(2) }
                chooseNumber(3)
                if (targets) chooseTargets(bear)
                resolve()
            }
            you.life shouldBe 26
        }
    }

    section("From the command zone") {
        for (shape in shapes.filter { it.name in setOf("an Omen", "an Adventure", "the back of a modal double-faced card") }) {
            val commander = shape.card.copy(typeLine = TypeLine.parse("Legendary Creature — Elf"))
            rule("903.8", shape.name, format = Format.Commander(), commander = commander) {
                val aim = opponent.controls(creature(0, 9))
                val card = obj(state.getZone(you.id, Zone.COMMAND).single())
                you.resolves(card, *(if (shape.targets) arrayOf<Aim>(aim) else emptyArray()), paying = shape.paying, with = shape.with)
                you.life shouldBe 41
            }
        }
        val picky = creature(1, 1, cost = "{1}", type = "Legendary Creature — Elf") {
            spell { castOnlyIf(Conditions.YouControl(Filter.Artifact.token())) }
            triggeredAbility { trigger = Triggers.self.enters(); effect = gainLife() }
        }
        rule("601.3", "a spell with a condition, only while that is true", format = Format.Commander(), commander = picky) {
            val card = obj(state.getZone(you.id, Zone.COMMAND).single())
            illegal { you.casts(card, paying = "{1}") }
            you.does(Effects.CreateTreasure(1))
            you.resolves(card, paying = "{1}")
            you.life shouldBe 41
        }
        val shroud = creature(5, 5, cost = "{1}", type = "Legendary Creature — Angel") { commanderTaxLife = 2 }
        rule("119.4", "a tax in life, only if you have it", format = Format.Commander(), commander = shroud) {
            val card = obj(state.getZone(you.id, Zone.COMMAND).single())
            you.resolves(card, paying = "{1}")
            opponent.resolves(destroySpell, card)
            yes()
            you.does(Effects.SetLifeTotal(1))
            illegal { you.casts(card, paying = "{1}") }
            you.does(Effects.SetLifeTotal(3))
            you.resolves(card, paying = "{1}")
            you.life shouldBe 1
        }
    }

    section("In another form, a spell with a condition") {
        val withATreasure = Conditions.YouControl(Filter.Artifact.token())
        fun Section.form(name: String, card: CardDefinition, from: Seat.(CardDefinition) -> Obj, paying: String, with: Game.() -> (CastSpell.() -> CastSpell)) =
            rule("601.3", "$name, only while that is true") {
                val spell = you.from(card)
                val how = with()
                illegal { you.casts(spell, paying = paying, with = how) }
                you.does(Effects.CreateTreasure(1))
                you.casts(spell, paying = paying, with = how)
            }
        form("with aftermath", card("Heads // Tails") {
            layout = CardLayout.SPLIT
            face("Heads") { manaCost = "{5}"; typeLine = "Instant"; spell { effect = gainLife() } }
            face("Tails") { manaCost = "{1}"; typeLine = "Instant"; keywords(Keyword.AFTERMATH); spell { castOnlyIf(withATreasure); effect = gainLife() } }
        }, Seat::hasInGraveyard, "{1}") { { copy(faceIndex = 1) } }
        form("as an Adventure", creature(2, 1, cost = "{5}") {
            adventure("Errand") { manaCost = "{1}"; typeLine = "Sorcery — Adventure"; spell { castOnlyIf(withATreasure); effect = gainLife() } }
        }, Seat::holds, "{1}") { { copy(faceIndex = 0) } }
        form("disturbed", CardDefinition.doubleFacedCreature(creature(1, 1, cost = "{5}") { disturb("{1}"); spell { castOnlyIf(withATreasure) } }, creature(3, 2, cost = "")), Seat::hasInGraveyard, "{1}") { via(AlternativeCostType.DISTURB) }
        form("dashed", creature(3, 1, cost = "{5}") { dash = "{1}"; spell { castOnlyIf(withATreasure) } }, Seat::holds, "{1}") { via(AlternativeCostType.DASH) }
        form("conspired", sorcery("{R}", text = { keywordAbility(KeywordAbility.Conspire) }) { castOnlyIf(withATreasure); effect = gainLife() }, Seat::holds, "{R}") {
            val red = List(2) { you.controls(creature(1, 1, cost = "{R}")).id }
            ({ copy(conspiredCreatures = red) })
        }
    }
})
