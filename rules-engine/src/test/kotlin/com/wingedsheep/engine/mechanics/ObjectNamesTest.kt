package com.wingedsheep.engine.mechanics

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.mechanics.stack.StackPlacement
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.RoomComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.TypeLine
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.CardFace
import com.wingedsheep.sdk.model.CardLayout
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe

/** Which names an object has in each zone (CR 201.2a, 709.3b, 709.4a, 709.5, 716.3b). */
class ObjectNamesTest : ScenarioTestBase() {
    private val split = card("Names Left // Names Right") {
        layout = CardLayout.SPLIT
        keywords(Keyword.FUSE)
        face("Names Left") {
            manaCost = "{0}"; typeLine = "Instant"
            spell { effect = Effects.DrawCards(1) }
        }
        face("Names Right") {
            manaCost = "{0}"; typeLine = "Instant"
            spell { effect = Effects.GainLife(1) }
        }
    }
    private val room = card("Names Hall // Names Vault") {
        layout = CardLayout.SPLIT
        face("Names Hall") { manaCost = "{0}"; typeLine = "Enchantment — Room"; oracleText = "Test." }
        face("Names Vault") { manaCost = "{0}"; typeLine = "Enchantment — Room"; oracleText = "Test." }
    }
    private val instant = card("Names Instant") {
        manaCost = "{0}"; typeLine = "Instant"
        spell { effect = Effects.DrawCards(1) }
    }
    private val bounce = card("Names Bounce") {
        manaCost = "{0}"; typeLine = "Instant"
        spell { effect = Effects.ReturnToHand(target(TargetFilter.Permanent)) }
    }
    private val adventurer = card("Names Adventurer") {
        manaCost = "{0}"; typeLine = "Creature — Bear"; power = 2; toughness = 2
    }.copy(
        layout = CardLayout.ADVENTURE,
        cardFaces = listOf(CardFace("Names Adventure", ManaCost.ZERO, TypeLine.parse("Instant"), script = instant.script)),
    )

    private fun board(vararg names: String): TestGame = names.fold(scenario().withPlayers("Caster", "Opponent")) { b, name -> b.withCardInHand(1, name) }
        .withCardInLibrary(1, "Plains").withCardInLibrary(2, "Plains")
        .withActivePlayer(1).inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN).build()

    private fun TestGame.inHand(name: String): EntityId =
        state.getHand(player1Id).first { state.getEntity(it)?.get<CardComponent>()?.name == name }

    private fun TestGame.isNamed(id: EntityId, name: String): Boolean = PredicateEvaluator(cardRegistry = cardRegistry).matches(
        state, state.projectedState, id, GameObjectFilter.Any.named(name), PredicateContext(controllerId = player1Id)
    )

    init {
        cardRegistry.register(listOf(split, room, instant, bounce, adventurer))

        test("sharing a name takes one name in common, whichever side is split") {
            ObjectNames.share("Wear // Tear", "Tear") shouldBe true
            ObjectNames.share("Tear", "Wear // Tear") shouldBe true
            ObjectNames.share("Wear // Tear", "Tear // Torn") shouldBe true
            ObjectNames.share("Wear // Tear", "Wea") shouldBe false
            ObjectNames.share("", "") shouldBe false
            ObjectNames.share(null, null) shouldBe false
        }

        test("a split card in hand has both names; one half on the stack, and its copy, only its own") {
            val game = board(split.name)
            val id = game.inHand(split.name)
            game.isNamed(id, "Names Left") shouldBe true
            game.isNamed(id, "Names Right") shouldBe true

            game.execute(CastSpell(game.player1Id, id, faceIndex = 1)).error.shouldBeNull()
            game.isNamed(id, "Names Left") shouldBe false
            game.isNamed(id, "Names Right") shouldBe true

            game.state = StackPlacement.putSpellCopy(game.state, id).state
            val copy = game.state.stack.last { it != id }
            game.isNamed(copy, "Names Left") shouldBe false
            game.isNamed(copy, "Names Right") shouldBe true

            game.resolveStack()
            game.isNamed(id, "Names Left") shouldBe true
        }

        test("a fused spell has both names") {
            val game = board(split.name)
            val id = game.inHand(split.name)
            game.execute(CastSpell(game.player1Id, id, castFused = true)).error.shouldBeNull()
            game.isNamed(id, "Names Left") shouldBe true
            game.isNamed(id, "Names Right") shouldBe true
        }

        test("an Adventure has its own name on the stack and the card's everywhere else") {
            val game = board(adventurer.name)
            val id = game.inHand(adventurer.name)
            game.isNamed(id, "Names Adventure") shouldBe false
            game.execute(CastSpell(game.player1Id, id, faceIndex = 0)).error.shouldBeNull()
            game.isNamed(id, "Names Adventure") shouldBe true
            game.isNamed(id, adventurer.name) shouldBe false
            game.resolveStack()
            game.isNamed(id, "Names Adventure") shouldBe false
            game.isNamed(id, adventurer.name) shouldBe true
        }

        test("a Room has the names of its unlocked doors") {
            val game = board(room.name)
            val id = game.inHand(room.name)
            game.execute(CastSpell(game.player1Id, id, faceIndex = 0)).error.shouldBeNull()
            game.isNamed(id, "Names Vault") shouldBe false
            game.resolveStack()
            game.isNamed(id, "Names Hall") shouldBe true
            game.isNamed(id, "Names Vault") shouldBe false

            val doors = game.state.getEntity(id)!!.get<RoomComponent>()!!
            fun unlocked(doors: RoomComponent) { game.state = game.state.updateEntity(id) { it.with(doors) } }
            unlocked(doors.copy(unlocked = doors.faces.map { it.id }.toSet()))
            game.isNamed(id, "Names Vault") shouldBe true
            unlocked(doors.copy(unlocked = emptySet()))
            game.isNamed(id, "Names Hall") shouldBe false
            ObjectNames.of(game.state.getEntity(id)!!).shouldBeNull()
        }

        test("a Room returned to hand has both names again") {
            val game = board(room.name, bounce.name)
            val id = game.inHand(room.name)
            game.execute(CastSpell(game.player1Id, id, faceIndex = 0)).error.shouldBeNull()
            game.resolveStack()
            game.isNamed(id, "Names Vault") shouldBe false
            game.castSpell(1, bounce.name, id).error.shouldBeNull()
            game.resolveStack()
            game.isInHand(1, room.name) shouldBe true
            game.isNamed(id, "Names Hall") shouldBe true
            game.isNamed(id, "Names Vault") shouldBe true
        }
    }
}
