package com.wingedsheep.engine.mechanics

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.UnlockRoomDoor
import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.handlers.continuations.entityIdToChosenTarget
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.RoomComponent
import com.wingedsheep.engine.state.components.identity.RoomFaceId
import com.wingedsheep.engine.state.components.identity.roomDoors
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.CardLayout
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe

/**
 * A split card's mana value, colors and types by zone: both halves combined everywhere but the stack
 * (CR 709.4, 202.3d), the half being cast on it (CR 709.3b), both again for a fused spell (CR
 * 709.4d), and a Room permanent's unlocked halves on the battlefield (CR 709.5).
 */
class SplitCardCharacteristicsTest : FunSpec({

    // {1}{R} // {2}{U}{U}: mana value 6, red and blue, an instant and a sorcery.
    val split = card("Spark // Flood") {
        layout = CardLayout.SPLIT
        keywords(Keyword.FUSE)
        face("Spark") {
            manaCost = "{1}{R}"
            typeLine = "Instant"
            spell { effect = Effects.GainLife(1) }
        }
        face("Flood") {
            manaCost = "{2}{U}{U}"
            typeLine = "Sorcery"
            spell { effect = Effects.GainLife(2) }
        }
    }

    // {1}{B} // {2}{G}{G}: mana value 6, black and green.
    val room = card("Cellar // Garden") {
        layout = CardLayout.SPLIT
        face("Cellar") {
            manaCost = "{1}{B}"
            typeLine = "Enchantment — Room"
        }
        face("Garden") {
            manaCost = "{2}{G}{G}"
            typeLine = "Enchantment — Room"
        }
    }

    fun onAnEnchantment(name: String, cost: String, effect: com.wingedsheep.sdk.scripting.effects.Effect) = card(name) {
        manaCost = cost
        typeLine = "Instant"
        spell {
            target(TargetObject(filter = TargetFilter(GameObjectFilter.Enchantment)))
            this.effect = effect
        }
    }
    val bounce = onAnEnchantment("Test Bounce", "{U}", Effects.ReturnToHand(EffectTarget.ContextTarget(0)))
    val copier = onAnEnchantment("Test Copier", "{U}", Effects.CreateTokenCopyOfTarget(EffectTarget.ContextTarget(0)))
    val counter = card("Test Counter") {
        manaCost = "{U}"
        typeLine = "Instant"
        spell {
            target(TargetFilter.SpellOnStack)
            effect = Effects.CounterSpell()
        }
    }
    val raise = card("Test Raise") {
        manaCost = "{B}"
        typeLine = "Sorcery"
        spell {
            target(TargetObject(filter = TargetFilter(GameObjectFilter.Enchantment, zone = Zone.GRAVEYARD)))
            effect = Effects.PutOntoBattlefield(EffectTarget.ContextTarget(0))
        }
    }

    // {3}{W} // {W}: shares no half with [room].
    val otherRoom = card("Attic // Porch") {
        layout = CardLayout.SPLIT
        face("Attic") {
            manaCost = "{3}{W}"
            typeLine = "Enchantment — Room"
        }
        face("Porch") {
            manaCost = "{W}"
            typeLine = "Enchantment — Room"
        }
    }
    // Two targets: the first becomes a copy of the second until end of turn.
    val mimic = card("Test Mimic") {
        manaCost = "{U}"
        typeLine = "Instant"
        spell {
            val copy = target(TargetObject(filter = TargetFilter(GameObjectFilter.Enchantment)))
            val original = target(TargetObject(filter = TargetFilter(GameObjectFilter.Enchantment)))
            effect = Effects.EachPermanentBecomesCopyOfTarget(
                target = original, affected = copy, duration = Duration.EndOfTurn,
            )
        }
    }
    val plain = card("Plain Enchantment") {
        manaCost = "{2}"
        typeLine = "Enchantment"
    }

    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(split, room, otherRoom, mimic, plain, bounce, copier, counter, raise))
        initMirrorMatch(deck = Deck.of("Swamp" to 40), skipMulligans = true)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.card(id: EntityId): CardComponent = state.getEntity(id)!!.get<CardComponent>()!!
    fun GameTestDriver.unlocked(id: EntityId) = state.getEntity(id)!!.get<RoomComponent>()!!.unlocked
    fun GameTestDriver.shouldRead(id: EntityId, manaValue: Int, vararg colors: Color) {
        card(id).manaValue shouldBe manaValue
        card(id).colors shouldBe colors.toSet()
    }
    fun GameTestDriver.mana(p: EntityId) = Color.entries.forEach { giveMana(p, it, 4) }
    fun GameTestDriver.castOn(p: EntityId, spell: String, target: EntityId) {
        mana(p)
        submitSuccess(CastSpell(p, putCardInHand(p, spell), targets = listOf(entityIdToChosenTarget(state, target))))
        bothPass()
    }
    fun GameTestDriver.castRoom(p: EntityId, half: Int): EntityId {
        mana(p)
        return putCardInHand(p, room.name).also {
            submitSuccess(CastSpell(p, it, faceIndex = half))
            bothPass()
        }
    }

    test("in a hand and a graveyard a split card has both halves' mana value, colors and types") {
        val d = driver()
        val p = d.activePlayer!!
        for (id in listOf(d.putCardInHand(p, split.name), d.putCardInGraveyard(p, split.name))) {
            d.shouldRead(id, 6, Color.RED, Color.BLUE)
            d.card(id).typeLine.cardTypes shouldBe setOf(CardType.INSTANT, CardType.SORCERY)

            val evaluator = PredicateEvaluator(d.cardRegistry)
            fun matches(filter: GameObjectFilter) =
                evaluator.matches(d.state, d.state.projectedState, id, filter, PredicateContext(controllerId = p))
            matches(GameObjectFilter.Any.withColor(Color.BLUE)) shouldBe true
            matches(GameObjectFilter.Any.manaValueAtMost(5)) shouldBe false
            matches(GameObjectFilter.Any.manaValueAtMost(6)) shouldBe true
            matches(GameObjectFilter.Multicolored) shouldBe true
        }
    }

    test("a half on the stack has only its own characteristics, and the countered card has both again") {
        val d = driver()
        val p = d.activePlayer!!
        d.mana(p)
        val id = d.putCardInHand(p, split.name)
        d.submitSuccess(CastSpell(p, id, faceIndex = 0))
        d.shouldRead(id, 2, Color.RED)
        d.card(id).typeLine.cardTypes shouldBe setOf(CardType.INSTANT)

        d.castOn(p, counter.name, id)
        (id in d.getGraveyard(p)) shouldBe true
        d.shouldRead(id, 6, Color.RED, Color.BLUE)
    }

    test("a fused spell has both halves combined") {
        val d = driver()
        val p = d.activePlayer!!
        d.mana(p)
        val id = d.putCardInHand(p, split.name)
        d.submitSuccess(CastSpell(p, id, castFused = true))
        d.shouldRead(id, 6, Color.RED, Color.BLUE)
    }

    test("a Room spell has the half being cast, and the permanent gains each half as it unlocks") {
        val d = driver()
        val p = d.activePlayer!!
        d.mana(p)
        val id = d.putCardInHand(p, room.name)
        d.shouldRead(id, 6, Color.BLACK, Color.GREEN)

        d.submitSuccess(CastSpell(p, id, faceIndex = 1))
        d.shouldRead(id, 4, Color.GREEN)
        d.bothPass()
        d.unlocked(id) shouldBe setOf(RoomFaceId("Garden"))
        d.shouldRead(id, 4, Color.GREEN)
        d.state.projectedState.getColors(id) shouldBe setOf(Color.GREEN.name)

        d.mana(p)
        d.submitSuccess(UnlockRoomDoor(p, id, RoomFaceId("Cellar")))
        d.shouldRead(id, 6, Color.BLACK, Color.GREEN)
    }

    test("a Room returned to hand has both halves' costs, whichever door was unlocked") {
        val d = driver()
        val p = d.activePlayer!!
        val id = d.castRoom(p, half = 0)
        d.shouldRead(id, 2, Color.BLACK)
        d.castOn(p, bounce.name, id)
        (id in d.getHand(p)) shouldBe true
        d.shouldRead(id, 6, Color.BLACK, Color.GREEN)

        // Cast again by the other half: the first visit's unlocked door doesn't come back.
        d.mana(p)
        d.submitSuccess(CastSpell(p, id, faceIndex = 1))
        d.bothPass()
        d.unlocked(id) shouldBe setOf(RoomFaceId("Garden"))
        d.shouldRead(id, 4, Color.GREEN)
    }

    test("a Room put onto the battlefield has both doors locked, so no mana value and no colors") {
        val d = driver()
        val p = d.activePlayer!!
        val id = d.putCardInGraveyard(p, room.name)
        d.castOn(p, raise.name, id)
        (id in d.state.getBattlefield()) shouldBe true
        d.unlocked(id).shouldBeEmpty()
        d.shouldRead(id, 0)

        d.mana(p)
        d.submitSuccess(UnlockRoomDoor(p, id, RoomFaceId("Cellar")))
        d.shouldRead(id, 2, Color.BLACK)
    }

    test("a token copy of a Room has both halves, locked") {
        val d = driver()
        val p = d.activePlayer!!
        val id = d.castRoom(p, half = 0)
        d.castOn(p, copier.name, id)
        val token = d.state.getBattlefield().single { it != id && d.card(it).name == room.name }
        d.unlocked(token).shouldBeEmpty()
        d.shouldRead(token, 0)
        d.shouldRead(id, 2, Color.BLACK)

        d.mana(p)
        d.submitSuccess(UnlockRoomDoor(p, token, RoomFaceId("Garden")))
        d.shouldRead(token, 4, Color.GREEN)
    }

    fun GameTestDriver.becomesCopy(p: EntityId, copy: EntityId, original: EntityId) {
        mana(p)
        val targets = listOf(copy, original).map { entityIdToChosenTarget(state, it) }
        submitSuccess(CastSpell(p, putCardInHand(p, mimic.name), targets = targets))
        bothPass()
    }
    fun GameTestDriver.unlockActions(p: EntityId, id: EntityId) =
        legalActions(p).mapNotNull { it.action as? UnlockRoomDoor }.filter { it.roomId == id }

    test("a permanent that stops being a copy of a Room has no doors left") {
        val d = driver()
        val p = d.activePlayer!!
        val original = d.castRoom(p, half = 0)
        val mirror = d.putPermanentOnBattlefield(p, plain.name)
        d.becomesCopy(p, mirror, original)
        d.shouldRead(mirror, 0)
        d.mana(p)
        d.submitSuccess(UnlockRoomDoor(p, mirror, RoomFaceId("Garden")))
        d.shouldRead(mirror, 4, Color.GREEN)

        d.passPriorityUntil(Step.PRECOMBAT_MAIN, d.getOpponent(p))
        d.passPriorityUntil(Step.PRECOMBAT_MAIN, p)
        d.card(mirror).name shouldBe plain.name
        d.shouldRead(mirror, 2)
        d.state.getEntity(mirror)!!.roomDoors shouldBe null
        d.mana(p)
        d.unlockActions(p, mirror).shouldBeEmpty()
        d.unlockActions(p, original).map { it.faceId } shouldBe listOf(RoomFaceId("Garden"))
        d.submitExpectFailure(UnlockRoomDoor(p, mirror, RoomFaceId("Cellar")))
    }

    test("a Room that becomes a copy of another keeps which side is unlocked") {
        val d = driver()
        val p = d.activePlayer!!
        val copy = d.castRoom(p, half = 1)
        val original = d.putPermanentOnBattlefield(p, otherRoom.name)
        d.becomesCopy(p, copy, original)
        d.unlocked(copy) shouldBe setOf(RoomFaceId("Porch"))
        d.shouldRead(copy, 1, Color.WHITE)

        d.passPriorityUntil(Step.PRECOMBAT_MAIN, d.getOpponent(p))
        d.unlocked(copy) shouldBe setOf(RoomFaceId("Garden"))
        d.shouldRead(copy, 4, Color.GREEN)
    }

    test("a countered Room spell has both halves' costs again") {
        val d = driver()
        val p = d.activePlayer!!
        d.mana(p)
        val id = d.putCardInHand(p, room.name)
        d.submitSuccess(CastSpell(p, id, faceIndex = 0))
        d.shouldRead(id, 2, Color.BLACK)
        d.castOn(p, counter.name, id)
        (id in d.getGraveyard(p)) shouldBe true
        d.shouldRead(id, 6, Color.BLACK, Color.GREEN)
    }
})
