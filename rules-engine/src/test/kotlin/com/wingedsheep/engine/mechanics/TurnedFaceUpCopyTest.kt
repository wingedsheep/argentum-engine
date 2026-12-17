package com.wingedsheep.engine.mechanics

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.mechanics.layers.StaticAbilityHandler
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.core.TurnFaceUp
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.core.engineSerializersModule
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.CopyHistoryComponent
import com.wingedsheep.engine.state.components.identity.CopyOfComponent
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.engine.state.components.identity.MorphDataComponent
import com.wingedsheep.engine.state.components.identity.RevertCopyWhenTurnedFaceDownComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedTriggeredAbility
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.ChoiceType
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.EntryCharacteristics
import com.wingedsheep.sdk.scripting.ModeOption
import com.wingedsheep.sdk.scripting.EntersAsCopy
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CopyExceptions
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.serialization.json.Json

/**
 * [EntersAsCopy.alsoAsTurnedFaceUp] with [Duration.UntilTurnedFaceDown] — "As this creature enters
 * or is turned face up, you may choose another creature on the battlefield. If you do, until this
 * creature is turned face down, it becomes a copy of that creature" (Vesuvan Shapeshifter).
 *
 * The choice is part of turning face up (CR 614.1e) and is made before state-based actions; the
 * permanent becomes the copy without entering, so the copied creature's enters triggers don't fire
 * but its "when this is turned face up" ones do. Turning face down ends the copy first, so the
 * permanent is face down as its own card and turns up for its own morph cost — while a permanent
 * copy (Clone) keeps applying underneath and lends only the copied creature's morph, if any.
 */
class TurnedFaceUpCopyTest : FunSpec({

    val shifter = card("Copy Up Test Shifter") {
        manaCost = "{2}"
        typeLine = "Creature — Shapeshifter"
        power = 0
        toughness = 0
        val faceDownTrigger = grantedTriggeredAbility {
            trigger = Triggers.you.beginningOf(Step.UPKEEP)
            description = "At the beginning of your upkeep, you may turn this creature face down."
            effect = Effects.May(Effects.TurnFaceDown(EffectTarget.Self), sourceRequiredZone = Zone.BATTLEFIELD)
        }
        replacementEffect(
            EntersAsCopy(
                exceptions = CopyExceptions(addedTriggeredAbilities = listOf(faceDownTrigger)),
                duration = Duration.UntilTurnedFaceDown,
                alsoAsTurnedFaceUp = true,
            )
        )
        morph = "{2}"
    }
    val bear = card("Copy Up Test Bear") {
        typeLine = "Creature — Bear"
        power = 3
        toughness = 3
    }
    val herald = card("Copy Up Test Herald") {
        typeLine = "Creature — Cleric"
        power = 1
        toughness = 4
        triggeredAbility {
            trigger = Triggers.self.enters()
            effect = Effects.GainLife(5)
        }
    }
    val unveiler = card("Copy Up Test Unveiler") {
        typeLine = "Creature — Wizard"
        power = 2
        toughness = 2
        triggeredAbility {
            trigger = Triggers.self.turnedFaceUp()
            effect = Effects.GainLife(3)
        }
    }
    val wizardWatcher = card("Copy Up Test Watcher") {
        typeLine = "Creature — Human"
        power = 1
        toughness = 1
        triggeredAbility {
            trigger = Triggers.you.permanentTurnedFaceUp(GameObjectFilter.Creature.withSubtype("Wizard"))
            effect = Effects.GainLife(2)
        }
    }
    val morpher = card("Copy Up Test Morpher") {
        manaCost = "{2}"
        typeLine = "Creature — Shapeshifter"
        power = 2
        toughness = 2
        replacementEffect(
            EntersWithChoice(
                ChoiceType.MODE,
                modeOptions = listOf(
                    ModeOption("5/1", "5/1", becomes = EntryCharacteristics(5, 1)),
                    ModeOption("1/5", "1/5", becomes = EntryCharacteristics(1, 5)),
                ),
                alsoAsTurnedFaceUp = true,
            )
        )
        morph = "{2}"
    }
    val cloner = card("Copy Up Test Cloner") {
        manaCost = "{0}"
        typeLine = "Creature — Shapeshifter"
        power = 0
        toughness = 0
        replacementEffect(EntersAsCopy())
    }
    val turnUp = card("Copy Up Test Reveal") {
        manaCost = "{0}"
        typeLine = "Instant"
        spell {
            val t = target(TargetFilter.Creature)
            effect = Effects.TurnFaceUp(t)
        }
    }
    val turnDown = card("Copy Up Test Conceal") {
        manaCost = "{0}"
        typeLine = "Instant"
        spell {
            val t = target(TargetFilter.Creature)
            effect = Effects.TurnFaceDown(t)
        }
    }

    fun driver() = GameTestDriver().also {
        it.registerCards(TestCards.all + listOf(shifter, bear, herald, unveiler, wizardWatcher, morpher, cloner, turnUp, turnDown))
        it.initMirrorMatch(Deck.of("Forest" to 40), skipMulligans = true, startingPlayer = 0)
        it.passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.name(id: EntityId) = state.getEntity(id)!!.get<CardComponent>()!!.name
    fun GameTestDriver.faceDown(id: EntityId) = state.getEntity(id)!!.has<FaceDownComponent>()
    fun GameTestDriver.size(id: EntityId) =
        state.projectedState.getPower(id) to state.projectedState.getToughness(id)

    fun GameTestDriver.castShifter(faceDown: Boolean = false): EntityId {
        val id = putCardInHand(player1, shifter.name)
        giveColorlessMana(player1, 3)
        submit(CastSpell(player1, id, castFaceDown = faceDown)).error shouldBe null
        bothPass()
        return id
    }

    fun GameTestDriver.copy(choice: EntityId?) {
        val question = pendingDecision.shouldBeInstanceOf<SelectCardsDecision>()
        question.playerId shouldBe player1
        question.minSelections shouldBe 0
        submitCardSelection(player1, listOfNotNull(choice)).error shouldBe null
    }

    /** A face-down [card], with Illusionary Mask's "turned face up instead" rider. */
    fun GameTestDriver.maskedFaceDown(player: EntityId, card: String): EntityId {
        val id = putCreatureOnBattlefield(player, card)
        removeSummoningSickness(id)
        val handler = StaticAbilityHandler(cardRegistry)
        replaceState(state.updateEntity(id) { c -> FaceUpInstead.stamp(c, handler, cardRegistry).with(FaceDownComponent) })
        return id
    }

    fun GameTestDriver.cast(name: String, target: EntityId) {
        castSpell(player1, putCardInHand(player1, name), listOf(target)).error shouldBe null
        bothPass()
    }

    test("entering, it may become a copy of another creature, whose enters abilities apply") {
        val d = driver()
        val heraldId = d.putCreatureOnBattlefield(d.player2, herald.name)
        val bearId = d.putCreatureOnBattlefield(d.player2, bear.name)
        val id = d.putCardInHand(d.player1, shifter.name)
        d.giveColorlessMana(d.player1, 2)
        d.castSpell(d.player1, id).error shouldBe null
        d.bothPass()
        d.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>().options shouldContainExactlyInAnyOrder
            listOf(heraldId, bearId)
        d.copy(heraldId)
        d.bothPass()
        d.name(id) shouldBe herald.name
        d.getLifeTotal(d.player1) shouldBe 25
        d.state.getEntity(id)!!.has<RevertCopyWhenTurnedFaceDownComponent>() shouldBe true
    }

    test("declining the copy leaves a 0/0 that dies") {
        val d = driver()
        d.putCreatureOnBattlefield(d.player2, bear.name)
        val id = d.putCardInHand(d.player1, shifter.name)
        d.giveColorlessMana(d.player1, 2)
        d.castSpell(d.player1, id).error shouldBe null
        d.bothPass()
        d.copy(null)
        d.state.getBattlefield() shouldNotContain id
    }

    test("cast face down, it chooses nothing as it enters") {
        val d = driver()
        d.putCreatureOnBattlefield(d.player2, bear.name)
        val id = d.castShifter(faceDown = true)
        d.pendingDecision.shouldBeNull()
        d.faceDown(id) shouldBe true
        d.size(id) shouldBe (2 to 2)
    }

    test("turned face up for its morph cost, it may copy another creature without entering") {
        val d = driver()
        val heraldId = d.putCreatureOnBattlefield(d.player2, herald.name)
        val id = d.castShifter(faceDown = true)
        d.giveColorlessMana(d.player1, 2)
        d.submit(TurnFaceUp(d.player1, id)).error shouldBe null
        withClue("the permanent itself is never offered") {
            d.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>().options shouldNotContain id
        }
        d.copy(heraldId)
        d.name(id) shouldBe herald.name
        d.size(id) shouldBe (1 to 4)
        d.bothPass()
        withClue("the copied creature's enters trigger doesn't fire: nothing entered") {
            d.getLifeTotal(d.player1) shouldBe 20
        }
    }

    test("turned face up into a copy, the copied creature's turned-face-up trigger fires") {
        val d = driver()
        val unveilerId = d.putCreatureOnBattlefield(d.player2, unveiler.name)
        val id = d.castShifter(faceDown = true)
        d.giveColorlessMana(d.player1, 2)
        d.submit(TurnFaceUp(d.player1, id)).error shouldBe null
        d.copy(unveilerId)
        d.state.stack.size shouldBe 1
        d.bothPass()
        d.getLifeTotal(d.player1) shouldBe 23
    }

    test("a watcher reading face-up characteristics sees the copy, once") {
        val d = driver()
        val unveilerId = d.putCreatureOnBattlefield(d.player2, unveiler.name)
        d.putCreatureOnBattlefield(d.player1, wizardWatcher.name)
        val id = d.castShifter(faceDown = true)
        d.giveColorlessMana(d.player1, 2)
        d.submit(TurnFaceUp(d.player1, id)).error shouldBe null
        withClue("nothing triggers while it is still choosing") { d.state.stack.size shouldBe 0 }
        d.copy(unveilerId)
        withClue("the copied Wizard's own trigger and the watcher's, each once") { d.state.stack.size shouldBe 2 }
        d.bothPass()
        d.bothPass()
        d.getLifeTotal(d.player1) shouldBe 25
    }

    test("turned face down, the copy ends: it is face down as its own card and turns up for its own morph") {
        val d = driver()
        val bearId = d.putCreatureOnBattlefield(d.player2, bear.name)
        val heraldId = d.putCreatureOnBattlefield(d.player2, herald.name)
        val id = d.castShifter(faceDown = true)
        d.cast(turnUp.name, id)
        d.copy(bearId)
        d.name(id) shouldBe bear.name

        d.cast(turnDown.name, id)
        d.faceDown(id) shouldBe true
        d.size(id) shouldBe (2 to 2)
        val entity = d.state.getEntity(id)!!
        entity.get<CardComponent>()!!.name shouldBe shifter.name
        entity.has<CopyOfComponent>() shouldBe false
        entity.has<CopyHistoryComponent>() shouldBe false
        entity.has<RevertCopyWhenTurnedFaceDownComponent>() shouldBe false
        entity.get<MorphDataComponent>().shouldNotBeNull()

        d.giveColorlessMana(d.player1, 2)
        d.submit(TurnFaceUp(d.player1, id)).error shouldBe null
        withClue("turned face up again, it chooses anew") { d.copy(heraldId) }
        d.name(id) shouldBe herald.name
    }

    test("the copy's upkeep trigger turns it face down") {
        val d = driver()
        val bearId = d.putCreatureOnBattlefield(d.player2, bear.name)
        val id = d.putCardInHand(d.player1, shifter.name)
        d.giveColorlessMana(d.player1, 2)
        d.castSpell(d.player1, id).error shouldBe null
        d.bothPass()
        d.copy(bearId)
        d.passPriorityUntil(Step.UPKEEP, d.player1)
        d.state.stack.size shouldBe 1
        d.bothPass()
        d.pendingDecision.shouldBeInstanceOf<YesNoDecision>()
        d.submitYesNo(d.player1, true).error shouldBe null
        d.faceDown(id) shouldBe true
        d.state.getEntity(id)!!.get<CardComponent>()!!.name shouldBe shifter.name
    }

    test("a permanent copy of the copy gets the upkeep trigger but not the morph") {
        val d = driver()
        val bearId = d.putCreatureOnBattlefield(d.player2, bear.name)
        val id = d.castShifter(faceDown = true)
        d.cast(turnUp.name, id)
        d.copy(bearId)

        val clone = d.putCardInHand(d.player1, cloner.name)
        d.castSpell(d.player1, clone).error shouldBe null
        d.bothPass()
        d.submitCardSelection(d.player1, listOf(id)).error shouldBe null
        d.name(clone) shouldBe bear.name

        d.passPriorityUntil(Step.UPKEEP, d.player1)
        withClue("the Clone copied the upkeep trigger along with the bear") { d.state.stack.size shouldBe 2 }
        repeat(2) {
            d.bothPass()
            d.pendingDecision.shouldBeInstanceOf<YesNoDecision>()
            d.submitYesNo(d.player1, false).error shouldBe null
        }
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        d.cast(turnDown.name, clone)
        d.faceDown(clone) shouldBe true
        withClue("a Clone's copy is permanent: it stays a copy of the bear underneath, which has no morph") {
            d.state.getEntity(clone)!!.get<CardComponent>()!!.name shouldBe bear.name
            d.state.getEntity(clone)!!.get<MorphDataComponent>().shouldBeNull()
        }
    }

    test("the question and its held turn-up survive a save and load") {
        val d = driver()
        val unveilerId = d.putCreatureOnBattlefield(d.player2, unveiler.name)
        val id = d.castShifter(faceDown = true)
        d.cast(turnUp.name, id)
        val json = Json { serializersModule = engineSerializersModule; allowStructuredMapKeys = true }
        d.replaceState(json.decodeFromString<GameState>(json.encodeToString(GameState.serializer(), d.state)))
        d.copy(unveilerId)
        d.name(id) shouldBe unveiler.name
        d.state.getBattlefield() shouldContain id
        d.bothPass()
        d.getLifeTotal(d.player1) shouldBe 23
    }

    test("a copied creature's own as-turned-face-up choice is asked next") {
        val d = driver()
        val morpherId = d.putCreatureOnBattlefield(d.player2, morpher.name)
        val id = d.castShifter(faceDown = true)
        d.cast(turnUp.name, id)
        d.copy(morpherId)
        val question = d.pendingDecision.shouldBeInstanceOf<ChooseOptionDecision>()
        question.playerId shouldBe d.player1
        d.submitDecision(d.player1, OptionChosenResponse(question.id, question.options.indexOf("5/1"))).error shouldBe null
        d.size(id) shouldBe (5 to 1)
    }

    test("turned face up together with another choosing creature, the copy's trigger still sees what it became") {
        val d = driver()
        d.putCreatureOnBattlefield(d.player2, unveiler.name)
        val other = d.maskedFaceDown(d.player1, morpher.name)
        val id = d.maskedFaceDown(d.player1, shifter.name)
        d.passPriorityUntil(Step.DECLARE_ATTACKERS)
        d.declareAttackers(d.player1, listOf(other, id), d.player2).error shouldBe null
        repeat(2) {
            when (val q = d.pendingDecision) {
                is ChooseOptionDecision ->
                    d.submitDecision(d.player1, OptionChosenResponse(q.id, q.options.indexOf("1/5"))).error shouldBe null
                is SelectCardsDecision ->
                    d.submitCardSelection(d.player1, listOf(d.findPermanent(d.player2, unveiler.name)!!)).error shouldBe null
                else -> error("expected a turn-up question, got $q")
            }
        }
        d.name(id) shouldBe unveiler.name
        d.size(other) shouldBe (1 to 5)
        withClue("the copied Unveiler's turned-face-up trigger fired") {
            d.state.stack.size shouldBe 1
            d.bothPass()
            d.getLifeTotal(d.player1) shouldBe 23
        }
    }
})
