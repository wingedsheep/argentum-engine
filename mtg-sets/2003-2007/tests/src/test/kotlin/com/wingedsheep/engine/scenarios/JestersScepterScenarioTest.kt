package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.ExecutionResult
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.legalactions.LegalActionEnumerator
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.CardLayout
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Jester's Scepter: the name comparison is made on resolution, against the card the cost moved as
 * it was then — wherever that card has gone since.
 */
class JestersScepterScenarioTest : ScenarioTestBase() {

    private fun trinket(name: String) = card(name) {
        manaCost = "{0}"
        typeLine = "Instant"
        spell { effect = Effects.GainLife(1) }
    }

    private val split = card("Test Hit // Test Run") {
        layout = CardLayout.SPLIT
        face("Test Hit") { manaCost = "{0}"; typeLine = "Instant"; spell { effect = Effects.GainLife(1) } }
        face("Test Run") { manaCost = "{0}"; typeLine = "Instant"; spell { effect = Effects.GainLife(2) } }
    }
    private val bear = card("Test Bear") {
        manaCost = "{0}"; typeLine = "Creature — Bear"; power = 2; toughness = 2
    }
    private val shape = card("Test Shape") {
        manaCost = "{0}"; typeLine = "Creature — Shapeshifter"; power = 1; toughness = 1
        oracleText = "Morph {0}"
        morph = "{0}"
        keywords(Keyword.FLASH)
    }
    private val raise = card("Test Raise") {
        manaCost = "{0}"; typeLine = "Instant"
        spell { effect = Effects.PutOntoBattlefieldUnderYourControl(target(TargetFilter.CardInGraveyard)) }
    }
    private val scoop = card("Test Scoop") {
        manaCost = "{0}"; typeLine = "Instant"
        spell { effect = Effects.ReturnToHand(target(TargetFilter.CardInGraveyard)) }
    }

    private val donate = card("Test Donate") {
        manaCost = "{0}"; typeLine = "Instant"
        spell {
            val artifact = target(TargetFilter.Artifact)
            effect = Effects.GiveControl(artifact, target(Targets.Player))
        }
    }

    private val abilityId get() = cardRegistry.getCard("Jester's Scepter")!!.activatedAbilities.single().id

    /** Player 1's Scepter has entered, exiling the top five of [victim]'s library, which is [library]. */
    private fun scepter(library: List<String>, vararg hand: String, victim: Int = 2, leyline: Boolean = false): TestGame {
        var builder = scenario().withPlayers("Alice", "Bob")
            .withCardInHand(1, "Jester's Scepter")
            .withLandsOnBattlefield(1, "Island", 12)
            .withActivePlayer(1).inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        hand.forEach { builder = builder.withCardInHand(1, it) }
        library.forEach { builder = builder.withCardInLibrary(victim, it) }
        if (leyline) builder = builder.withCardOnBattlefield(1, "Leyline of the Void")
        return builder.build().apply {
            castSpell(1, "Jester's Scepter").error.shouldBeNull()
            resolveStack()
            selectTargets(listOf(if (victim == 1) player1Id else player2Id)).error.shouldBeNull()
            resolveStack()
        }
    }

    private fun TestGame.nameOf(id: EntityId) = state.getEntity(id)?.get<CardComponent>()?.name

    private fun TestGame.exiled(name: String, player: Int = 2): EntityId =
        state.getExile(if (player == 1) player1Id else player2Id).first { nameOf(it) == name }

    private fun TestGame.inHand(name: String): EntityId = findCardsInHand(1, name).first()

    private fun TestGame.scepterId() = findPermanent("Jester's Scepter")!!

    private fun TestGame.counter(spell: EntityId, paying: EntityId?): ExecutionResult = execute(
        ActivateAbility(
            player1Id, scepterId(), abilityId, targets = listOf(ChosenTarget.Spell(spell)),
            costPayment = paying?.let { AdditionalCostPayment(exiledCards = listOf(it)) },
        )
    )

    /** The names [viewer] can read among the exiled cards. */
    private fun TestGame.exileNames(viewer: Int): List<String> =
        getClientState(viewer).cards.values.filter { it.zone?.zoneType == Zone.EXILE }.map { it.revealedName ?: it.name }

    private fun TestGame.canActivate(): Boolean =
        LegalActionEnumerator.create(cardRegistry).enumerate(state, player1Id)
            .any { (it.action as? ActivateAbility)?.sourceId == scepterId() && it.affordable }

    private val five = listOf("Test Alpha", "Test Beta", "Test Bear", "Test Shape", "Test Hit // Test Run")

    init {
        cardRegistry.register(listOf(trinket("Test Alpha"), trinket("Test Beta"), split, bear, shape, raise, scoop, donate))

        test("the top five cards are exiled face down, and only the Scepter's controller may look") {
            val game = scepter(five + List(2) { "Forest" })
            game.state.getExile(game.player2Id) shouldHaveSize 5
            game.librarySize(2) shouldBe 2
            game.state.getExile(game.player2Id).all { game.state.getEntity(it)!!.has<FaceDownComponent>() } shouldBe true
            val real = game.state.getExile(game.player2Id).map { game.nameOf(it)!! }
            game.exileNames(1) shouldContainExactlyInAnyOrder real
            game.exileNames(2).filter { it in real } shouldBe emptyList()
        }

        test("a library of fewer than five cards is exiled whole; an empty pile can't pay") {
            val game = scepter(listOf("Test Alpha"), "Test Alpha", "Test Beta")
            game.librarySize(2) shouldBe 0
            game.state.getExile(game.player2Id) shouldHaveSize 1
            game.castSpell(1, "Test Beta").error.shouldBeNull()
            game.canActivate() shouldBe true
            game.counter(game.state.stack.last(), game.exiled("Test Alpha")).error.shouldBeNull()
            game.resolveStack()

            game.state = game.state.updateEntity(game.scepterId()) { it.without<TappedComponent>() }
            game.castSpell(1, "Test Alpha").error.shouldBeNull()
            game.canActivate() shouldBe false
            game.counter(game.state.stack.last(), null).error shouldNotBe null
        }

        test("you may target yourself") {
            val game = scepter(five, "Test Alpha", victim = 1)
            game.castSpell(1, "Test Alpha").error.shouldBeNull()
            game.counter(game.state.stack.last(), game.exiled("Test Beta", player = 1)).error.shouldBeNull()
            game.isInGraveyard(1, "Test Beta") shouldBe true
        }

        test("a spell with another name can be targeted and isn't countered, but the card has moved face up") {
            val game = scepter(five, "Test Alpha")
            val life = game.getLifeTotal(1)
            game.castSpell(1, "Test Alpha").error.shouldBeNull()
            val beta = game.exiled("Test Beta")
            game.counter(game.state.stack.last(), beta).error.shouldBeNull()
            game.state.getGraveyard(game.player2Id) shouldBe listOf(beta)
            game.state.getEntity(beta)!!.has<FaceDownComponent>() shouldBe false
            game.getClientState(2).cards.getValue(beta).name shouldBe "Test Beta"
            game.resolveStack()
            game.getLifeTotal(1) shouldBe life + 1
        }

        test("a spell with the same name is countered, and the activation asks which card to put away") {
            val game = scepter(five, "Test Alpha")
            val life = game.getLifeTotal(1)
            game.castSpell(1, "Test Alpha").error.shouldBeNull()
            game.counter(game.state.stack.last(), null).error.shouldBeNull()
            val alpha = game.exiled("Test Alpha")
            game.getPendingDecision().shouldBeInstanceOf<SelectCardsDecision>().options shouldHaveSize 5
            game.selectCards(listOf(alpha)).error.shouldBeNull()
            game.resolveStack()
            game.getLifeTotal(1) shouldBe life
            game.isInGraveyard(1, "Test Alpha") shouldBe true
            game.isInGraveyard(2, "Test Alpha") shouldBe true
        }

        test("the card leaving the graveyard in response changes nothing") {
            val game = scepter(five, "Test Alpha", "Test Scoop")
            val life = game.getLifeTotal(1)
            game.castSpell(1, "Test Alpha").error.shouldBeNull()
            val alpha = game.exiled("Test Alpha")
            game.counter(game.state.stack.last(), alpha).error.shouldBeNull()
            game.castSpellTargetingGraveyardCard(1, "Test Scoop", 2, "Test Alpha").error.shouldBeNull()
            game.passPriority(); game.passPriority()
            game.isInHand(2, "Test Alpha") shouldBe true
            game.resolveStack()
            game.getLifeTotal(1) shouldBe life
        }

        test("a Clone put onto the battlefield in response is still compared by the name it had") {
            val game = scepter(listOf("Clone"), "Clone", "Test Bear", "Test Raise")
            game.castSpell(1, "Test Bear").error.shouldBeNull()
            game.resolveStack()
            game.castSpell(1, "Clone").error.shouldBeNull()
            val spell = game.state.stack.last()
            val clone = game.exiled("Clone")
            game.counter(spell, clone).error.shouldBeNull()
            game.castSpellTargetingGraveyardCard(1, "Test Raise", 2, "Clone").error.shouldBeNull()
            game.passPriority(); game.passPriority()
            game.selectCards(listOf(game.findPermanent("Test Bear")!!)).error.shouldBeNull()
            withClue("the reanimated Clone is a Bear now") { game.nameOf(clone) shouldBe "Test Bear" }
            game.resolveStack()
            game.state.getGraveyard(game.player1Id).contains(spell) shouldBe true
        }

        test("the card Leyline of the Void keeps in exile is still compared, and can't pay again") {
            val game = scepter(listOf("Test Alpha"), "Test Alpha", leyline = true)
            val life = game.getLifeTotal(1)
            game.castSpell(1, "Test Alpha").error.shouldBeNull()
            game.counter(game.state.stack.last(), game.exiled("Test Alpha")).error.shouldBeNull()
            game.graveyardSize(2) shouldBe 0
            withClue("it is a new object, exiled face up") { game.exileNames(2) shouldBe listOf("Test Alpha") }
            game.resolveStack()
            game.getLifeTotal(1) shouldBe life
            game.state = game.state.updateEntity(game.scepterId()) { it.without<TappedComponent>() }
            game.canActivate() shouldBe false
        }

        for (half in 0..1) test("a split card has both names: half $half of it is countered") {
            val game = scepter(five, split.name)
            val life = game.getLifeTotal(1)
            val spell = game.inHand(split.name)
            game.execute(CastSpell(game.player1Id, spell, faceIndex = half)).error.shouldBeNull()
            game.counter(spell, game.exiled(split.name)).error.shouldBeNull()
            game.resolveStack()
            game.getLifeTotal(1) shouldBe life
        }

        test("losing control of the Scepter: you keep looking, its new controller doesn't start to") {
            val game = scepter(five, "Test Donate")
            val real = game.state.getExile(game.player2Id).map { game.nameOf(it)!! }
            game.execute(
                CastSpell(
                    game.player1Id, game.inHand("Test Donate"),
                    targets = listOf(ChosenTarget.Permanent(game.scepterId()), ChosenTarget.Player(game.player2Id)),
                )
            ).error.shouldBeNull()
            game.resolveStack()
            game.state.projectedState.getController(game.scepterId()) shouldBe game.player2Id
            game.exileNames(1) shouldContainExactlyInAnyOrder real
            game.exileNames(2).filter { it in real } shouldBe emptyList()
        }

        test("a face-down spell has no name") {
            val game = scepter(five, "Test Shape")
            val shape = game.inHand("Test Shape")
            game.execute(CastSpell(game.player1Id, shape, castFaceDown = true)).error.shouldBeNull()
            game.counter(shape, game.exiled("Test Shape")).error.shouldBeNull()
            game.resolveStack()
            game.state.getBattlefield().contains(shape) shouldBe true
            game.state.getGraveyard(game.player1Id) shouldNotContain shape
        }
    }
}
