package com.wingedsheep.engine.mechanics

import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.DamageComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.tokens.PredefinedTokens
import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.CardScript
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AbilityId
import com.wingedsheep.sdk.scripting.ActivatedAbility
import com.wingedsheep.sdk.scripting.CantBeBlockedByMoreThan
import com.wingedsheep.sdk.scripting.DonorCards
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.HasAllActivatedAbilitiesOfCards
import com.wingedsheep.sdk.scripting.LoseAllAbilities
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.StaticAbility
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.predicates.CardPredicate
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * `CardPredicate.HasNoAbilities` reads the object as it is now: abilities it gained or lost count,
 * and a quality an effect merely states doesn't (CR 113.12). Probed through a layer-7 "creatures
 * with no abilities get +2/+2", so the in-projection reading is the one under test.
 */
class NoAbilitiesTest : FunSpec({
    fun static(name: String, text: String, vararg abilities: StaticAbility, type: String = "Enchantment") = card(name) {
        typeLine = type
        oracleText = text
        abilities.forEach { staticAbility { ability = it } }
    }

    val lastWords = TriggeredAbility.create(
        id = AbilityId("last-words"), trigger = Triggers.self.dies(), effect = Effects.GainLife(1))
    val everyone = GroupFilter(Filters.Creature)
    val pump = static("Plain Pump", "Creatures with no abilities get +2/+2.",
        ModifyStats(2, 2, GroupFilter(Filters.CreatureWithNoAbilities)))
    val flyer = card("Plain Flyer") {
        typeLine = "Creature — Bird"; power = 2; toughness = 2; oracleText = "Flying"; keywords(Keyword.FLYING)
    }
    val talker = card("Plain Talker") {
        typeLine = "Creature — Human"; power = 2; toughness = 2
        oracleText = "When this creature enters, you gain 1 life."
        triggeredAbility { trigger = Triggers.self.enters(); effect = Effects.GainLife(1) }
    }
    val reminded = card("Plain Reminder") {
        typeLine = "Creature — Human"; power = 2; toughness = 2; oracleText = "(This creature is only here to be read.)"
    }
    val mute = static("Mute All", "All creatures lose all abilities.", LoseAllAbilities(everyone))
    val rust = static("Rust All", "All artifacts lose all abilities.",
        LoseAllAbilities(GroupFilter(GameObjectFilter.Artifact)))
    val triggerLord = static("Trigger Lord", "Creatures have \"When this creature dies, you gain 1 life.\"",
        GrantTriggeredAbility(lastWords, everyone), type = "Artifact")
    val tapLord = static("Tap Lord", "Creatures have \"{T}: You gain 1 life.\"",
        GrantActivatedAbility(ActivatedAbility(id = AbilityId("tap-for-life"), cost = Costs.Tap, effect = Effects.GainLife(1)), everyone), type = "Artifact")
    val graveLord = static("Grave Lord", "Creatures have all activated abilities of creature cards in your graveyard.",
        HasAllActivatedAbilitiesOfCards(DonorCards.YOUR_GRAVEYARD, Filters.Creature, everyone))
    val tapper = card("Plain Tapper") {
        typeLine = "Creature — Human"; power = 1; toughness = 1; oracleText = "{T}: You gain 1 life."
        activatedAbility { cost = Costs.Tap; effect = Effects.GainLife(1) }
    }
    val wings = static("Plain Wings", "Creatures with no abilities have flying.",
        GrantKeyword(Keyword.FLYING, GroupFilter(Filters.CreatureWithNoAbilities)))

    fun driver(vararg board: CardDefinition) = GameTestDriver().apply {
        registerCards(TestCards.all + PredefinedTokens.allTokens + listOf(pump, flyer, talker, reminded, mute, rust, triggerLord, tapLord, graveLord, tapper, wings))
        initMirrorMatch(Deck.of("Forest" to 40))
        passPriorityUntil(Step.PRECOMBAT_MAIN)
        board.forEach { putPermanentOnBattlefield(activePlayer!!, it.name) }
    }

    fun GameTestDriver.creature(name: String) = putCreatureOnBattlefield(activePlayer!!, name)
    fun GameTestDriver.power(id: EntityId) = state.projectedState.getPower(id)
    fun GameTestDriver.run(effect: Effect, on: EntityId? = null) {
        val result = services.effectExecutorRegistry.execute(
            state, effect,
            EffectContext(sourceId = on, controllerId = activePlayer!!, targets = listOfNotNull(on).map { ChosenTarget.Permanent(it) })
        )
        result.error shouldBe null
        replaceState(result.state)
    }
    val it0 = EffectTarget.ContextTarget(0)

    test("printed abilities: any text counts, reminder text doesn't") {
        val d = driver(pump)
        d.power(d.creature("Grizzly Bears")) shouldBe 4
        d.power(d.creature(flyer.name)) shouldBe 2
        d.power(d.creature(talker.name)) shouldBe 2
        d.power(d.creature(reminded.name)) shouldBe 4
    }

    test("a creature that loses all abilities qualifies, and stops when they come back") {
        val d = driver(pump)
        val bird = d.creature(flyer.name)
        val human = d.creature(talker.name)
        val muted = d.putPermanentOnBattlefield(d.activePlayer!!, mute.name)
        d.power(bird) shouldBe 4
        d.power(human) shouldBe 4
        d.moveToGraveyard(muted)
        d.power(bird) shouldBe 2
        d.power(human) shouldBe 2
    }

    test("losing its only keyword leaves a creature with no abilities") {
        val d = driver(pump)
        val bird = d.creature(flyer.name)
        d.run(Effects.RemoveKeyword(Keyword.FLYING, it0), bird)
        d.power(bird) shouldBe 4
        val human = d.creature(talker.name)
        d.run(Effects.RemoveKeyword(Keyword.FLYING, it0), human)
        d.power(human) shouldBe 2
    }

    test("a gained keyword, from an effect or a counter, is an ability") {
        val d = driver(pump)
        val bears = d.creature("Grizzly Bears")
        d.run(Effects.GrantKeyword(Keyword.TRAMPLE, it0, Duration.EndOfTurn), bears)
        d.power(bears) shouldBe 2
        val counted = d.creature("Grizzly Bears")
        d.addComponent(counted, CountersComponent().withAdded(CounterType.FLYING, 1))
        d.power(counted) shouldBe 2
    }

    test("triggered and activated abilities granted by a static count, and stop with it") {
        for (lord in listOf(triggerLord, tapLord)) {
            val d = driver(pump)
            val bears = d.creature("Grizzly Bears")
            val granter = d.putPermanentOnBattlefield(d.activePlayer!!, lord.name)
            d.power(bears) shouldBe 2
            val rusted = d.putPermanentOnBattlefield(d.activePlayer!!, rust.name)
            d.power(bears) shouldBe 4
            d.moveToGraveyard(rusted)
            d.power(bears) shouldBe 2
            d.moveToGraveyard(granter)
            d.power(bears) shouldBe 4
        }
    }

    test("a donor pool grants an ability only once it holds an activated ability") {
        val d = driver(pump, graveLord)
        val bears = d.creature("Grizzly Bears")
        d.putCardInGraveyard(d.activePlayer!!, talker.name)
        d.power(bears) shouldBe 4
        d.putCardInGraveyard(d.activePlayer!!, tapper.name)
        d.power(bears) shouldBe 2
    }

    test("abilities a resolved effect gave count until they end") {
        val d = driver(pump)
        val bears = d.creature("Grizzly Bears")
        d.run(Effects.GrantTriggeredAbility(
            lastWords, it0, Duration.EndOfTurn), bears)
        d.power(bears) shouldBe 2
        d.passPriorityUntil(Step.UPKEEP)
        d.power(bears) shouldBe 4
    }

    test("an emblem's activated grant counts for the creatures it names") {
        val d = driver(pump)
        val mine = d.creature("Grizzly Bears")
        val theirs = d.putCreatureOnBattlefield(d.getOpponent(d.activePlayer!!), "Grizzly Bears")
        d.run(Effects.CreatePermanentEmblem(
            groupFilter = GroupFilter(Filters.Creature.youControl()),
            grantedActivatedAbilities = listOf(
                ActivatedAbility(id = AbilityId("emblem-tap"), cost = Costs.Tap, effect = Effects.GainLife(1))),
            emblemDescription = "Creatures you control have \"{T}: You gain 1 life.\""))
        d.power(mine) shouldBe 2
        d.power(theirs) shouldBe 4
    }

    test("damage becomes lethal when a gained ability ends the bonus") {
        val d = driver(pump)
        val bears = d.creature("Grizzly Bears")
        d.addComponent(bears, DamageComponent(3))
        d.passPriorityUntil(Step.BEGIN_COMBAT)
        (bears in d.state.getBattlefield()) shouldBe true
        d.run(Effects.GrantKeyword(Keyword.TRAMPLE, it0, Duration.EndOfTurn), bears)
        d.passPriorityUntil(Step.END)
        (bears in d.state.getBattlefield()) shouldBe false
    }

    test("a gained static is an ability, the same restriction merely stated is not") {
        val d = driver(pump)
        val gained = d.creature("Grizzly Bears")
        val stated = d.creature("Grizzly Bears")
        d.run(Effects.GrantStaticAbility(CantBeBlockedByMoreThan(1), it0), gained)
        d.run(Effects.GrantStaticAbility(CantBeBlockedByMoreThan(1), it0, gainsAbility = false), stated)
        d.power(gained) shouldBe 2
        d.power(stated) shouldBe 4
    }

    test("\"can't be blocked this turn\" is a stated quality") {
        val d = driver(pump)
        val bears = d.creature("Grizzly Bears")
        d.run(Effects.GrantKeyword(AbilityFlag.CANT_BE_BLOCKED, it0), bears)
        d.power(bears) shouldBe 4
    }

    test("a face-down creature has no abilities whatever its face says") {
        val d = driver(pump)
        val human = d.creature(talker.name)
        d.addComponent(human, FaceDownComponent)
        d.power(human) shouldBe 4
    }

    test("tokens: created with abilities they have them, created plain they don't") {
        val d = driver(pump)
        fun mint(type: String, effect: Effect): EntityId {
            val before = d.state.getBattlefield().toSet()
            d.run(effect)
            return (d.state.getBattlefield() - before).single()
        }
        d.power(mint("Soldier", Effects.CreateToken(power = 1, toughness = 1, creatureTypes = setOf("Soldier")))) shouldBe 3
        d.power(mint("Bird", Effects.CreateToken(power = 1, toughness = 1, creatureTypes = setOf("Bird"),
            keywords = setOf(Keyword.FLYING)))) shouldBe 1
        val singer = mint("Bard", Effects.CreateToken(power = 1, toughness = 1, creatureTypes = setOf("Bard"),
            triggeredAbilities = listOf(lastWords)))
        d.power(singer) shouldBe 1
        val blocker = mint("Wall", Effects.CreateToken(power = 1, toughness = 1, creatureTypes = setOf("Wall"),
            staticAbilities = listOf(CantBeBlockedByMoreThan(1))))
        d.power(blocker) shouldBe 1
        d.putPermanentOnBattlefield(d.activePlayer!!, mute.name)
        d.power(singer) shouldBe 3
        d.power(blocker) shouldBe 3
    }

    test("a predefined token keeps the abilities its definition prints") {
        val d = driver()
        val before = d.state.getBattlefield().toSet()
        d.run(Effects.CreateTreasure(1))
        val treasure = (d.state.getBattlefield() - before).single()
        d.services.predicateEvaluator.matchesCardPredicate(
            d.state, d.state.projectedState, treasure, CardPredicate.HasNoAbilities) shouldBe false
    }

    test("every predefined token with an ability says so in its text") {
        val d = driver()
        PredefinedTokens.allTokens
            .filter { it.keywords.isNotEmpty() || it.keywordAbilities.isNotEmpty() || it.script != CardScript.EMPTY }
            .filter {
                val token = d.putPermanentOnBattlefield(d.activePlayer!!, it.name)
                d.services.predicateEvaluator.matchesCardPredicate(
                    d.state, d.state.projectedState, token, CardPredicate.HasNoAbilities)
            }
            .map { it.name } shouldBe emptyList()
    }

    test("gaining an ability in layer 6 for having none is settled before layer 7") {
        val d = driver(pump, wings, wings)
        val bears = d.creature("Grizzly Bears")
        val human = d.creature(talker.name)
        d.state.projectedState.hasKeyword(bears, Keyword.FLYING) shouldBe true
        d.state.projectedState.hasKeyword(human, Keyword.FLYING) shouldBe false
        d.power(bears) shouldBe 2
        // Losing everything makes the talker eligible for the older "have flying" too (CR 613.8a).
        d.putPermanentOnBattlefield(d.activePlayer!!, mute.name)
        d.state.projectedState.hasKeyword(human, Keyword.FLYING) shouldBe true
    }
})
