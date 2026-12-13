package com.wingedsheep.engine.mechanics

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.core.TurnFaceUp
import com.wingedsheep.engine.core.TurnFaceUpEvent
import com.wingedsheep.engine.core.engineSerializersModule
import com.wingedsheep.engine.mechanics.layers.StaticAbilityHandler
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.ChoiceType
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.EntryCharacteristics
import com.wingedsheep.sdk.scripting.ModeOption
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.serialization.json.Json

/**
 * [EntersWithChoice.alsoAsTurnedFaceUp] — "As this creature enters or is turned face up, it becomes
 * your choice of …". The choice is part of turning face up (CR 614.1e), so it is made before
 * state-based actions on every route that turns a permanent face up, and never as it's put onto the
 * battlefield face down. The morph special action is covered by the card's own scenario test.
 */
class TurnedFaceUpChoiceTest : FunSpec({

    val shifter = card("Turn Up Test Shifter") {
        manaCost = "{2}"
        typeLine = "Creature — Shapeshifter"
        power = 0
        toughness = 0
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
    val turnUp = card("Turn Up Test Reveal") {
        manaCost = "{0}"
        typeLine = "Instant"
        spell {
            val t = target(TargetFilter.Creature)
            effect = Effects.TurnFaceUp(t) then Effects.GainLife(DynamicAmounts.targetPower(0))
        }
    }
    val turnDown = card("Turn Up Test Conceal") {
        manaCost = "{0}"
        typeLine = "Instant"
        spell {
            val t = target(TargetFilter.Creature)
            effect = Effects.TurnFaceDown(t)
        }
    }
    val muzzle = card("Turn Up Test Muzzle") {
        manaCost = "{0}"
        typeLine = "Instant"
        spell {
            val t = target(TargetFilter.Creature)
            effect = Effects.RemoveAllAbilities(t)
        }
    }
    val steal = card("Turn Up Test Steal") {
        manaCost = "{0}"
        typeLine = "Instant"
        spell {
            val t = target(TargetFilter.Creature)
            effect = Effects.GainControl(t)
        }
    }
    val firstStriker = card("Turn Up Test Knight") {
        typeLine = "Creature — Knight"
        power = 3
        toughness = 3
        keywords(Keyword.FIRST_STRIKE)
    }
    val tapPulse = card("Turn Up Test Tap Pulse") {
        manaCost = "{0}"
        typeLine = "Instant"
        spell {
            val t = target(TargetFilter.Creature)
            effect = Effects.Tap(t)
        }
    }
    val bolt = card("Turn Up Test Bolt") {
        manaCost = "{0}"
        typeLine = "Instant"
        spell {
            val t = target(TargetFilter.Creature)
            effect = Effects.DealDamage(3, t)
        }
    }

    fun driver() = GameTestDriver().also {
        it.registerCards(TestCards.all + listOf(shifter, turnUp, turnDown, muzzle, steal, firstStriker, tapPulse, bolt))
        it.initMirrorMatch(Deck.of("Forest" to 40), skipMulligans = true, startingPlayer = 0)
        it.passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    /** A face-down Shifter, with Illusionary Mask's "turned face up instead" rider when [masked]. */
    fun GameTestDriver.faceDownShifter(player: EntityId, masked: Boolean = false): EntityId {
        val id = putCreatureOnBattlefield(player, shifter.name)
        removeSummoningSickness(id)
        val handler = StaticAbilityHandler(cardRegistry)
        replaceState(state.updateEntity(id) { c ->
            (if (masked) FaceUpInstead.stamp(c, handler, cardRegistry) else c).with(FaceDownComponent)
        })
        return id
    }

    fun GameTestDriver.faceDown(id: EntityId) = state.getEntity(id)!!.has<FaceDownComponent>()
    fun GameTestDriver.size(id: EntityId) =
        state.projectedState.getPower(id) to state.projectedState.getToughness(id)

    fun GameTestDriver.cast(name: String, target: EntityId) {
        castSpell(player1, putCardInHand(player1, name), listOf(target)).error shouldBe null
        bothPass()
    }

    fun GameTestDriver.choose(player: EntityId, size: String) {
        val question = pendingDecision.shouldBeInstanceOf<ChooseOptionDecision>()
        question.playerId shouldBe player
        question.options shouldBe listOf("5/1", "1/5")
        submitDecision(player, OptionChosenResponse(question.id, question.options.indexOf(size))).error shouldBe null
    }

    test("an effect turning it face up asks before the next instruction, which reads the chosen power") {
        val d = driver()
        val id = d.faceDownShifter(d.player2)
        d.cast(turnUp.name, id)

        withClue("the creature's controller chooses, not the spell's") { d.choose(d.player2, "5/1") }
        d.faceDown(id) shouldBe false
        d.size(id) shouldBe (5 to 1)
        d.getLifeTotal(d.player1) shouldBe 25
        d.pendingDecision.shouldBeNull()
    }

    test("a stolen creature's new controller chooses when an effect turns it face up") {
        val d = driver()
        val id = d.faceDownShifter(d.player2)
        d.cast(steal.name, id)
        d.cast(turnUp.name, id)
        d.choose(d.player1, "1/5")
        d.size(id) shouldBe (1 to 5)
    }

    test("only a stolen creature's new controller can turn it face up for its morph cost") {
        val d = driver()
        val id = d.putCardInHand(d.player1, shifter.name)
        d.giveColorlessMana(d.player1, 5)
        d.submit(CastSpell(d.player1, id, castFaceDown = true)).error shouldBe null
        d.bothPass()
        d.giveColorlessMana(d.player2, 2)
        d.passPriority(d.player1)
        d.castSpell(d.player2, d.putCardInHand(d.player2, steal.name), listOf(id)).error shouldBe null
        d.bothPass()

        d.submitExpectFailure(TurnFaceUp(d.player1, id))
        d.passPriority(d.player1)
        d.submit(TurnFaceUp(d.player2, id)).error shouldBe null
        d.choose(d.player2, "5/1")
        d.size(id) shouldBe (5 to 1)
    }

    test("turned face up only as it is dealt first-strike damage, it chooses and the active player gets priority") {
        val d = driver()
        val attacker = d.putCreatureOnBattlefield(d.player1, firstStriker.name)
        d.removeSummoningSickness(attacker)
        val blocker = d.faceDownShifter(d.player2, masked = true)
        d.passPriorityUntil(Step.DECLARE_ATTACKERS)
        d.declareAttackers(d.player1, listOf(attacker), d.player2).error shouldBe null
        d.passPriorityUntil(Step.DECLARE_BLOCKERS)
        d.declareBlockers(d.player2, mapOf(blocker to listOf(attacker))).error shouldBe null
        d.bothPass()
        d.choose(d.player2, "1/5")
        d.state.getBattlefield() shouldContain blocker
        d.assertStep(Step.FIRST_STRIKE_COMBAT_DAMAGE)
        d.assertPriority(d.player1)
    }

    test("the question survives a save and load") {
        val d = driver()
        val id = d.faceDownShifter(d.player1)
        d.cast(turnUp.name, id)
        val json = Json { serializersModule = engineSerializersModule; allowStructuredMapKeys = true }
        d.replaceState(json.decodeFromString<GameState>(json.encodeToString(GameState.serializer(), d.state)))
        d.choose(d.player1, "1/5")
        d.size(id) shouldBe (1 to 5)
    }

    test("turned face down and face up again, it chooses anew") {
        val d = driver()
        val id = d.faceDownShifter(d.player1)
        d.cast(turnUp.name, id)
        d.choose(d.player1, "5/1")
        d.cast(turnDown.name, id)
        withClue("a face-down creature is a 2/2 whatever it chose") { d.size(id) shouldBe (2 to 2) }
        d.cast(turnUp.name, id)
        d.choose(d.player1, "1/5")
        d.size(id) shouldBe (1 to 5)
    }

    test("a creature that lost its abilities makes no choice") {
        val d = driver()
        val id = d.faceDownShifter(d.player1)
        d.cast(muzzle.name, id)
        d.cast(turnUp.name, id)
        d.pendingDecision.shouldBeNull()
        withClue("a star/star creature that chose nothing is a 0/0") {
            d.state.getBattlefield() shouldNotContain id
        }
    }

    test("turned face up by becoming tapped, it chooses and ends up tapped") {
        val d = driver()
        val id = d.faceDownShifter(d.player1, masked = true)
        d.cast(tapPulse.name, id)
        d.choose(d.player1, "1/5")
        d.size(id) shouldBe (1 to 5)
        d.isTapped(id) shouldBe true
    }

    test("turned face up by noncombat damage, it is asked once and a 1/5 survives 3 damage") {
        val d = driver()
        val id = d.faceDownShifter(d.player1, masked = true)
        d.cast(bolt.name, id)
        d.choose(d.player1, "1/5")
        d.pendingDecision.shouldBeNull()
        d.state.getBattlefield() shouldContain id
    }

    test("turned face up as it attacks, it deals the chosen power") {
        val d = driver()
        val id = d.faceDownShifter(d.player1, masked = true)
        d.passPriorityUntil(Step.DECLARE_ATTACKERS)
        d.declareAttackers(d.player1, listOf(id), d.player2).error shouldBe null
        d.choose(d.player1, "5/1")
        d.passPriorityUntil(Step.DECLARE_BLOCKERS)
        d.declareNoBlockers(d.player2)
        d.passPriorityUntil(Step.POSTCOMBAT_MAIN)
        d.assertLifeTotal(d.player2, 15)
    }

    for ((size, attackerDies, blockerDies) in listOf(Triple("5/1", true, true), Triple("1/5", false, false))) {
        test("a blocker turned face up as it would assign combat damage chooses first, then assigns as a $size") {
            val d = driver()
            val attacker = d.putCreatureOnBattlefield(d.player1, "Centaur Courser")
            d.removeSummoningSickness(attacker)
            val blocker = d.faceDownShifter(d.player2, masked = true)
            d.passPriorityUntil(Step.DECLARE_ATTACKERS)
            d.declareAttackers(d.player1, listOf(attacker), d.player2).error shouldBe null
            d.passPriorityUntil(Step.DECLARE_BLOCKERS)
            d.declareBlockers(d.player2, mapOf(blocker to listOf(attacker))).error shouldBe null
            val events = d.bothPass().events

            events.filterIsInstance<TurnFaceUpEvent>().size shouldBe 1
            withClue("no damage has been dealt while the choice is open") {
                d.state.getBattlefield() shouldContain attacker
            }
            d.choose(d.player2, size)
            d.pendingDecision.shouldBeNull()
            (attacker !in d.state.getBattlefield()) shouldBe attackerDies
            (blocker !in d.state.getBattlefield()) shouldBe blockerDies
            withClue("the active player gets priority in the combat damage step") {
                d.assertStep(Step.COMBAT_DAMAGE)
                d.assertPriority(d.player1)
            }
        }
    }
})
