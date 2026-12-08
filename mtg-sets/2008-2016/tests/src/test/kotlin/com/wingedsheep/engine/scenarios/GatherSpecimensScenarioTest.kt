package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.state.components.identity.TokenComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.ala.cards.DragonFodder
import com.wingedsheep.mtg.sets.definitions.conflux.cards.BrackwaterElemental
import com.wingedsheep.mtg.sets.definitions.ala.cards.ElvishVisionary
import com.wingedsheep.mtg.sets.definitions.ala.cards.GatherSpecimens
import com.wingedsheep.mtg.sets.definitions.lea.cards.GrizzlyBears
import com.wingedsheep.mtg.sets.definitions.mh2.cards.StrikeItRich
import com.wingedsheep.mtg.sets.definitions.ody.cards.Zombify
import com.wingedsheep.mtg.sets.tokens.PredefinedTokens
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Gather Specimens (Shards of Alara #45) — {3}{U}{U}{U} Instant.
 *
 * "If a creature would enter the battlefield under an opponent's control this turn, it enters under
 * your control instead."
 *
 * The rulings are the spec: an opponent's creature spell resolves but enters under your control
 * (and its enters trigger is yours); creatures put onto the battlefield by other means and creature
 * tokens are taken too, a noncreature token isn't; your own creatures are untouched; it lasts the
 * turn; and two opposing players' Gather Specimens leave the creature with its original controller.
 */
class GatherSpecimensScenarioTest : FunSpec({

    fun driver(): GameTestDriver = GameTestDriver().apply {
        registerCards(
            TestCards.all + listOf(
                GatherSpecimens, ElvishVisionary, GrizzlyBears, Zombify, DragonFodder, StrikeItRich, BrackwaterElemental,
                PredefinedTokens.Treasure
            )
        )
        initMirrorMatch(deck = Deck.of("Island" to 60), startingLife = 20)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.resolveStack() {
        var guard = 0
        while (!isPaused && state.stack.isNotEmpty() && guard++ < 20) bothPass()
    }

    fun GameTestDriver.controllerOf(id: EntityId) = state.getEntity(id)?.get<ControllerComponent>()?.playerId

    fun GameTestDriver.named(name: String) = state.getBattlefield().filter {
        state.getEntity(it)?.get<CardComponent>()?.name == name
    }

    /** [player] casts Gather Specimens and it resolves. Off their own turn, the active player passes to them first. */
    fun GameTestDriver.gather(player: EntityId) {
        if (activePlayer != player) passPriority(activePlayer!!).error shouldBe null
        val spell = putCardInHand(player, "Gather Specimens")
        giveMana(player, Color.BLUE, 6)
        castSpell(player, spell).error shouldBe null
        resolveStack()
    }

    fun GameTestDriver.cast(player: EntityId, name: String, color: Color, mana: Int) {
        val spell = putCardInHand(player, name)
        giveMana(player, color, mana)
        castSpell(player, spell).error shouldBe null
        resolveStack()
    }

    test("an opponent's creature spell enters under your control, and its enters trigger is yours") {
        val d = driver()
        val active = d.activePlayer!!
        val gatherer = d.getOpponent(active)
        d.gather(gatherer)

        val handBefore = d.getHandSize(gatherer)
        d.cast(active, "Elvish Visionary", Color.GREEN, 2)

        val visionary = d.named("Elvish Visionary").single()
        d.controllerOf(visionary) shouldBe gatherer
        d.state.getEntity(visionary)?.get<CardComponent>()?.ownerId shouldBe active
        d.getHandSize(gatherer) shouldBe handBefore + 1
    }

    test("an opponent's creature returned from the graveyard enters under your control") {
        val d = driver()
        val active = d.activePlayer!!
        val gatherer = d.getOpponent(active)
        d.gather(gatherer)

        val bears = d.putCardInGraveyard(active, "Grizzly Bears")
        val zombify = d.putCardInHand(active, "Zombify")
        d.giveMana(active, Color.BLACK, 4)
        d.castSpellWithTargets(active, zombify, listOf(ChosenTarget.Card(bears, active, Zone.GRAVEYARD))).error shouldBe null
        d.resolveStack()

        d.controllerOf(d.named("Grizzly Bears").single()) shouldBe gatherer
    }

    test("an opponent's creature tokens come under your control; a Treasure stays theirs") {
        val d = driver()
        val active = d.activePlayer!!
        val gatherer = d.getOpponent(active)
        d.gather(gatherer)

        d.cast(active, "Dragon Fodder", Color.RED, 2)
        d.cast(active, "Strike It Rich", Color.RED, 1)

        val tokens = d.state.getBattlefield().filter { d.state.getEntity(it)?.has<TokenComponent>() == true }
        val goblins = tokens.filter { d.state.getEntity(it)?.get<CardComponent>()?.name?.contains("Goblin") == true }
        goblins.size shouldBe 2
        goblins.forEach { d.controllerOf(it) shouldBe gatherer }
        val treasure = tokens.single { d.state.getEntity(it)?.get<CardComponent>()?.name == "Treasure" }
        d.controllerOf(treasure) shouldBe active
    }

    test("your own creatures enter under your control as usual") {
        val d = driver()
        val active = d.activePlayer!!
        d.gather(active)
        d.cast(active, "Grizzly Bears", Color.GREEN, 2)
        d.controllerOf(d.named("Grizzly Bears").single()) shouldBe active
    }

    test("the effect ends at end of turn") {
        val d = driver()
        val active = d.activePlayer!!
        val opponent = d.getOpponent(active)
        d.gather(active)

        d.passPriorityUntil(Step.PRECOMBAT_MAIN, opponent)
        d.cast(opponent, "Grizzly Bears", Color.GREEN, 2)
        d.controllerOf(d.named("Grizzly Bears").single()) shouldBe opponent
    }

    test("two opposing players' Gather Specimens leave the creature with its original controller") {
        val d = driver()
        val active = d.activePlayer!!
        val opponent = d.getOpponent(active)
        d.gather(active)
        d.gather(opponent)

        d.cast(active, "Grizzly Bears", Color.GREEN, 2)
        d.controllerOf(d.named("Grizzly Bears").single()) shouldBe active
    }

    test("an opponent's unearthed creature enters under your control, and their end-step exile still exiles it") {
        val d = driver()
        val active = d.activePlayer!!
        val gatherer = d.getOpponent(active)
        d.gather(gatherer)

        val elemental = d.putCardInGraveyard(active, "Brackwater Elemental")
        d.giveMana(active, Color.BLUE, 3)
        d.submit(
            ActivateAbility(
                playerId = active, sourceId = elemental,
                abilityId = BrackwaterElemental.activatedAbilities.first().id,
            )
        ).error shouldBe null
        d.resolveStack()
        d.controllerOf(d.named("Brackwater Elemental").single()) shouldBe gatherer

        // The delayed "exile it at the beginning of the next end step" stays the unearther's.
        d.passPriorityUntil(Step.END)
        d.resolveStack()
        d.named("Brackwater Elemental").size shouldBe 0
        d.getExileCardNames(active).contains("Brackwater Elemental") shouldBe true
    }
})
