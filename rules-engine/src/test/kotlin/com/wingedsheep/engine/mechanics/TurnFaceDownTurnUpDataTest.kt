package com.wingedsheep.engine.mechanics

import com.wingedsheep.engine.core.TurnFaceUp
import com.wingedsheep.engine.handlers.effects.FaceDownTurnUp
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.engine.state.components.identity.MorphDataComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.CardLayout
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.FaceDownMode
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe

/**
 * [com.wingedsheep.engine.handlers.effects.permanent.types.TurnFaceDownExecutor] — a face-up
 * permanent turned face down by an effect (Backslide, Ixidron) gets its turn-up data re-derived
 * from the card: only a printed morph (CR 702.37e) or disguise (CR 702.168d) ability turns it back
 * up. It never inherits a manifest route, and a permanent with neither stays face down.
 * CR 708.2b (already face down), 712.13 (double-faced) and 713.7 (meld cards, melded or not)
 * make the effect do nothing.
 */
class TurnFaceDownTurnUpDataTest : FunSpec({

    val morphBear = card("Turn Down Test Morph Bear") {
        manaCost = "{1}{G}"
        typeLine = "Creature — Bear"
        power = 2
        toughness = 2
        morph = "{1}"
    }
    val megamorphBear = card("Turn Down Test Megamorph Bear") {
        manaCost = "{1}{G}"
        typeLine = "Creature — Bear"
        power = 2
        toughness = 2
        morph = "{2}"
        morphFaceUpEffect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }
    val disguiseBear = card("Turn Down Test Disguise Bear") {
        manaCost = "{1}{G}"
        typeLine = "Creature — Bear"
        power = 2
        toughness = 2
        keywordAbility(KeywordAbility.disguise("{2}"))
    }
    val vanillaBear = card("Turn Down Test Vanilla Bear") {
        manaCost = "{1}{G}"
        typeLine = "Creature — Bear"
        power = 3
        toughness = 3
    }
    val meldPart = card("Turn Down Test Meld Half") {
        manaCost = "{2}"
        typeLine = "Creature — Angel"
        power = 2
        toughness = 2
    }
    val meldResult = card("Turn Down Test Meld Whole") {
        typeLine = "Creature — Angel"
        power = 8
        toughness = 8
        meldOf("Turn Down Test Meld Half", "Turn Down Test Meld Other Half")
    }
    val modalCreature = vanillaBear.copy(
        name = "Turn Down Test Modal Front", layout = CardLayout.MODAL_DFC,
        backFace = vanillaBear.copy(name = "Turn Down Test Modal Back")
    )
    val conceal = card("Turn Down Test Conceal") {
        manaCost = "{0}"
        typeLine = "Instant"
        spell {
            val t = target(TargetFilter.Creature)
            effect = Effects.TurnFaceDown(t)
        }
    }

    fun driver() = GameTestDriver().also {
        it.registerCards(TestCards.all + listOf(morphBear, megamorphBear, disguiseBear, vanillaBear, meldPart, meldResult, modalCreature, conceal))
        it.initMirrorMatch(Deck.of("Forest" to 40), skipMulligans = true, startingPlayer = 0)
        it.passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.conceal(target: EntityId) {
        castSpell(player1, putCardInHand(player1, conceal.name), listOf(target)).error shouldBe null
        bothPass()
    }

    fun GameTestDriver.isFaceDown(id: EntityId) = state.getEntity(id)!!.has<FaceDownComponent>()
    fun GameTestDriver.size(id: EntityId) =
        state.projectedState.getPower(id) to state.projectedState.getToughness(id)

    test("a morph creature that entered face up can be turned back up for its morph cost") {
        val d = driver()
        val id = d.putCreatureOnBattlefield(d.player1, morphBear.name)
        d.state.getEntity(id)!!.get<MorphDataComponent>().shouldBeNull()

        d.conceal(id)
        d.isFaceDown(id) shouldBe true
        d.size(id) shouldBe (2 to 2)
        val data = d.state.getEntity(id)!!.get<MorphDataComponent>().shouldNotBeNull()
        data.procedures.map { it.mechanic } shouldBe listOf(FaceDownMode.MORPH)

        d.giveColorlessMana(d.player1, 1)
        d.submit(TurnFaceUp(d.player1, id)).error shouldBe null
        d.isFaceDown(id) shouldBe false
    }

    test("megamorph keeps its +1/+1 counter rider when turned back up") {
        val d = driver()
        val id = d.putCreatureOnBattlefield(d.player1, megamorphBear.name)
        d.conceal(id)
        d.giveColorlessMana(d.player1, 2)
        d.submit(TurnFaceUp(d.player1, id)).error shouldBe null
        d.size(id) shouldBe (3 to 3)
    }

    test("a disguise creature turned face down by an effect is turned up for its disguise cost, without ward") {
        val d = driver()
        val id = d.putCreatureOnBattlefield(d.player1, disguiseBear.name)
        d.conceal(id)
        d.state.getEntity(id)!!.get<MorphDataComponent>()!!.procedures.map { it.mechanic } shouldBe
            listOf(FaceDownMode.DISGUISE)
        withClue("ward {2} belongs to a disguised (cast face down) permanent, not one turned down") {
            d.state.projectedState.getKeywords(id).none { it.contains("WARD") } shouldBe true
        }
        d.giveColorlessMana(d.player1, 2)
        d.submit(TurnFaceUp(d.player1, id)).error shouldBe null
        d.isFaceDown(id) shouldBe false
    }

    test("a creature with no morph or disguise turned face down can't be turned face up") {
        val d = driver()
        val id = d.putCreatureOnBattlefield(d.player1, vanillaBear.name)
        d.conceal(id)
        d.isFaceDown(id) shouldBe true
        d.size(id) shouldBe (2 to 2)
        d.state.getEntity(id)!!.get<MorphDataComponent>().shouldBeNull()
        d.giveColorlessMana(d.player1, 5)
        d.submitExpectFailure(TurnFaceUp(d.player1, id))
    }

    test("a manifested creature turned face up and then face down loses the manifest route") {
        val d = driver()
        val id = d.putCreatureOnBattlefield(d.player1, vanillaBear.name)
        val manifestData = FaceDownTurnUp.dataFor(d.cardRegistry.getCard(vanillaBear.name), vanillaBear.name, FaceDownMode.MANIFEST)!!
        d.replaceState(d.state.updateEntity(id) { it.with(FaceDownComponent).with(manifestData) })
        d.giveMana(d.player1, Color.GREEN, 1)
        d.giveColorlessMana(d.player1, 1)
        d.submit(TurnFaceUp(d.player1, id)).error shouldBe null
        d.isFaceDown(id) shouldBe false

        d.conceal(id)
        d.isFaceDown(id) shouldBe true
        d.state.getEntity(id)!!.get<MorphDataComponent>().shouldBeNull()
        d.giveColorlessMana(d.player1, 5)
        d.submitExpectFailure(TurnFaceUp(d.player1, id))
    }

    test("turning a face-down creature face down does nothing (CR 708.2b)") {
        val d = driver()
        val id = d.putCreatureOnBattlefield(d.player1, morphBear.name)
        d.conceal(id)
        val before = d.state.getEntity(id)!!.get<MorphDataComponent>()
        d.conceal(id)
        d.isFaceDown(id) shouldBe true
        d.state.getEntity(id)!!.get<MorphDataComponent>() shouldBe before
    }

    test("a modal double-faced permanent can't be turned face down (CR 712.13)") {
        val d = driver()
        val id = d.putCreatureOnBattlefield(d.player1, modalCreature.name)
        d.conceal(id)
        d.isFaceDown(id) shouldBe false
    }

    test("a meld card that hasn't melded can't be turned face down (CR 713.7)") {
        val d = driver()
        val id = d.putCreatureOnBattlefield(d.player1, meldPart.name)
        d.conceal(id)
        d.isFaceDown(id) shouldBe false
    }

    test("a double-faced permanent can't be turned face down (CR 712.13)") {
        val d = driver()
        val id = d.putCreatureOnBattlefield(d.player1, "Test DFC Front")
        d.conceal(id)
        d.isFaceDown(id) shouldBe false
        d.state.getEntity(id)!!.get<MorphDataComponent>().shouldBeNull()
    }
})
