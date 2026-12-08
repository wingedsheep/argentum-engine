package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.PlayLand
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.combat.AttackingComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.engine.state.components.identity.TokenComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.tokens.PredefinedTokens
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.engine.core.ColorChosenResponse
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.ChoiceType
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.EntersAsCopy
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.RedirectEntryController
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe

/**
 * [RedirectEntryController] filtered to creatures — "if a creature would enter the battlefield
 * under an opponent's control, it enters under your control instead" (Gather Specimens) — at every
 * entry seam other than token creation (covered with the token form in [TokenControllerRedirectTest]):
 * a resolving creature spell, a card put onto the battlefield, a face-down entry, a land creature
 * played, and an as-enters choice the new controller makes. A noncreature entrant isn't touched.
 */
class EntryControllerRedirectTest : FunSpec({

    val creatureRedirect = RedirectEntryController(
        EventPattern.ZoneChangeEvent(filter = GameObjectFilter.Creature, to = Zone.BATTLEFIELD)
    )
    val gatherer = card("Test Specimen Gatherer") {
        typeLine = "Enchantment"
        replacementEffect(creatureRedirect)
    }
    val gather = card("Test Gather Specimens") {
        manaCost = "{0}"
        typeLine = "Instant"
        spell { effect = Effects.GrantReplacementEffect(creatureRedirect, EffectTarget.Self, Duration.EndOfTurn) }
    }
    val greeter = card("Test Redirect Greeter") {
        manaCost = "{0}"
        typeLine = "Creature — Human"
        power = 2
        toughness = 2
        triggeredAbility {
            trigger = Triggers.self.enters()
            effect = Effects.GainLife(3)
        }
    }
    val relic = card("Test Redirect Relic") {
        manaCost = "{0}"
        typeLine = "Artifact"
    }
    val clone = card("Test Redirect Clone") {
        manaCost = "{0}"
        typeLine = "Creature — Shapeshifter"
        power = 0
        toughness = 0
        replacementEffect(EntersAsCopy())
    }
    val chameleon = card("Test Redirect Chameleon") {
        manaCost = "{0}"
        typeLine = "Creature — Lizard"
        power = 1
        toughness = 1
        replacementEffect(EntersWithChoice(ChoiceType.COLOR))
    }
    val arbor = card("Test Redirect Arbor") {
        typeLine = "Land Creature — Forest Dryad"
        power = 1
        toughness = 1
    }
    fun spell(name: String, effect: Effect) = card(name) {
        manaCost = "{0}"
        typeLine = "Sorcery"
        spell { this.effect = effect }
    }
    val reanimate = card("Test Redirect Reanimate") {
        manaCost = "{0}"
        typeLine = "Sorcery"
        spell {
            val t = target(TargetFilter.CreatureInGraveyard)
            effect = Effects.PutOntoBattlefieldFromGraveyard(t)
        }
    }
    val manifest = spell("Test Redirect Manifest", Patterns.Library.manifest())
    val soldierAndTreasure = spell(
        "Test Redirect Soldier And Treasure",
        Effects.CreateTokensTogether(
            Effects.CreateTreasure(),
            Effects.CreateToken(1, 1, setOf(Color.WHITE), setOf("Soldier"))
        )
    )

    // "Creatures you control enter as a copy of this creature" (Essence of the Wild's shape).
    val essence = card("Test Redirect Essence") {
        manaCost = "{0}"
        typeLine = "Creature — Avatar"
        power = 6
        toughness = 6
        replacementEffect(
            EntersAsCopy(
                optional = false,
                copyOf = EffectTarget.Self,
                appliesTo = EventPattern.ZoneChangeEvent(filter = GameObjectFilter.Creature.youControl(), to = Zone.BATTLEFIELD),
            )
        )
    }
    // "Whenever this attacks, put a creature card from your hand onto the battlefield tapped and attacking."
    val summoner = card("Test Redirect Summoner") {
        manaCost = "{0}"
        typeLine = "Creature — Human Soldier"
        power = 2
        toughness = 2
        triggeredAbility {
            trigger = Triggers.self.attacks()
            effect = Patterns.Hand.putFromHand(filter = GameObjectFilter.Creature, count = 1, entersAttacking = true)
        }
    }
    // A modal DFC whose front is a creature and whose back is a land.
    val mammoth = CardDefinition.modalDoubleFacedLand(
        frontFace = card("Test Redirect Mammoth") {
            manaCost = "{0}"
            typeLine = "Creature — Elephant"
            power = 3
            toughness = 3
        },
        backFace = card("Test Redirect Valley") { typeLine = "Land" },
    )

    val testCards = listOf(
        gatherer, gather, greeter, relic, clone, chameleon, arbor, reanimate, manifest, soldierAndTreasure,
        essence, summoner, mammoth, PredefinedTokens.Treasure
    )

    fun driver(): GameTestDriver = GameTestDriver().also { d ->
        d.registerCards(TestCards.all + testCards)
        d.initMirrorMatch(Deck.of("Plains" to 40), skipMulligans = true, startingPlayer = 0)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.resolveStack() {
        var guard = 0
        while (state.stack.isNotEmpty() && pendingDecision == null && guard++ < 20) {
            passPriority(state.priorityPlayerId!!).error.shouldBeNull()
        }
    }

    fun GameTestDriver.castAndResolve(caster: EntityId, spellName: String) {
        castSpell(caster, putCardInHand(caster, spellName)).error.shouldBeNull()
        resolveStack()
    }

    fun GameState.controllerOf(id: EntityId): EntityId? = getEntity(id)?.get<ControllerComponent>()?.playerId

    fun GameState.named(name: String): List<EntityId> = getBattlefield().filter {
        getEntity(it)?.get<CardComponent>()?.name == name
    }

    test("an opponent's creature spell enters under the redirecting player's control, and its enters trigger is theirs") {
        val d = driver()
        d.putPermanentOnBattlefield(d.player2, gatherer.name)
        d.castAndResolve(d.player1, greeter.name)
        val greeterId = d.state.named(greeter.name).single()
        d.state.controllerOf(greeterId) shouldBe d.player2
        d.state.getBattlefield(d.player2).contains(greeterId) shouldBe true
        d.getLifeTotal(d.player2) shouldBe 23
        d.getLifeTotal(d.player1) shouldBe 20
        // Still the caster's card.
        d.state.getEntity(greeterId)?.get<CardComponent>()?.ownerId shouldBe d.player1
    }

    test("the redirecting player's own creatures are unaffected") {
        val d = driver()
        d.putPermanentOnBattlefield(d.player1, gatherer.name)
        d.castAndResolve(d.player1, greeter.name)
        d.state.controllerOf(d.state.named(greeter.name).single()) shouldBe d.player1
    }

    test("a noncreature permanent isn't redirected") {
        val d = driver()
        d.putPermanentOnBattlefield(d.player2, gatherer.name)
        d.castAndResolve(d.player1, relic.name)
        d.state.controllerOf(d.state.named(relic.name).single()) shouldBe d.player1
    }

    test("a granted redirect from a resolved instant applies to the caster's opponents for the turn") {
        val d = driver()
        // The active player passes, so the opponent can cast the instant on this turn.
        d.passPriority(d.player1).error.shouldBeNull()
        d.castAndResolve(d.player2, gather.name)
        d.castAndResolve(d.player1, greeter.name)
        d.state.controllerOf(d.state.named(greeter.name).single()) shouldBe d.player2
    }

    test("a creature put onto the battlefield from a graveyard enters under the redirecting player") {
        val d = driver()
        d.putPermanentOnBattlefield(d.player2, gatherer.name)
        val dead = d.putCardInGraveyard(d.player1, greeter.name)
        d.castSpellWithTargets(
            d.player1, d.putCardInHand(d.player1, reanimate.name),
            listOf(ChosenTarget.Card(dead, d.player1, Zone.GRAVEYARD))
        ).error.shouldBeNull()
        d.resolveStack()
        d.state.controllerOf(d.state.named(greeter.name).single()) shouldBe d.player2
        d.getLifeTotal(d.player2) shouldBe 23
    }

    test("a face-down entry is a 2/2 creature, so it is redirected even when the card isn't a creature") {
        val d = driver()
        d.putPermanentOnBattlefield(d.player2, gatherer.name)
        d.putCardOnTopOfLibrary(d.player1, relic.name)
        d.castAndResolve(d.player1, manifest.name)
        val faceDown = d.state.getBattlefield().single { d.state.getEntity(it)?.has<FaceDownComponent>() == true }
        d.state.controllerOf(faceDown) shouldBe d.player2
    }

    test("an as-enters copy choice is made by the new controller") {
        val d = driver()
        d.putPermanentOnBattlefield(d.player2, gatherer.name)
        val bear = d.putCreatureOnBattlefield(d.player2, greeter.name)
        d.castSpell(d.player1, d.putCardInHand(d.player1, clone.name)).error.shouldBeNull()
        d.resolveStack()
        val decision = d.pendingDecision.shouldNotBeNull()
        decision.playerId shouldBe d.player2
        d.submitCardSelection(d.player2, listOf(bear)).error.shouldBeNull()
        d.resolveStack()
        val copies = d.state.named(greeter.name)
        copies.size shouldBe 2
        copies.forEach { d.state.controllerOf(it) shouldBe d.player2 }
    }

    test("an as-enters color choice is made by the new controller") {
        val d = driver()
        d.putPermanentOnBattlefield(d.player2, gatherer.name)
        d.castSpell(d.player1, d.putCardInHand(d.player1, chameleon.name)).error.shouldBeNull()
        d.resolveStack()
        val decision = d.pendingDecision.shouldNotBeNull()
        decision.playerId shouldBe d.player2
        d.submitDecision(d.player2, ColorChosenResponse(decision.id, Color.BLUE)).error.shouldBeNull()
        d.resolveStack()
        d.state.controllerOf(d.state.named(chameleon.name).single()) shouldBe d.player2
    }

    test("a land creature played enters under the redirecting player; the land drop is the player's") {
        val d = driver()
        d.putPermanentOnBattlefield(d.player2, gatherer.name)
        d.playLand(d.player1, d.putCardInHand(d.player1, arbor.name)).error.shouldBeNull()
        d.state.controllerOf(d.state.named(arbor.name).single()) shouldBe d.player2
    }

    test("a batch of tokens is redirected per token kind: the creature token moves, the Treasure stays") {
        val d = driver()
        d.putPermanentOnBattlefield(d.player2, gatherer.name)
        d.castAndResolve(d.player1, soldierAndTreasure.name)
        val tokens = d.state.getBattlefield().filter { d.state.getEntity(it)?.has<TokenComponent>() == true }
        tokens.size shouldBe 2
        tokens.forEach { id ->
            val name = d.state.getEntity(id)?.get<CardComponent>()?.name
            d.state.controllerOf(id) shouldBe (if (name == "Treasure") d.player1 else d.player2)
        }
    }

    test("two opposing redirects send the creature back to its original controller") {
        val d = driver()
        d.putPermanentOnBattlefield(d.player1, gatherer.name)
        d.putPermanentOnBattlefield(d.player2, gatherer.name)
        d.castAndResolve(d.player1, greeter.name)
        d.state.controllerOf(d.state.named(greeter.name).single()) shouldBe d.player1
        d.state.getBattlefield(d.player2).filter { it in d.state.named(greeter.name) }.shouldBeEmpty()
    }

    test("the redirecting player's \"creatures you control enter as a copy\" applies to a redirected spell") {
        val d = driver()
        d.putPermanentOnBattlefield(d.player2, gatherer.name)
        d.putCreatureOnBattlefield(d.player2, essence.name)
        d.castAndResolve(d.player1, greeter.name)
        d.state.named(greeter.name).shouldBeEmpty()
        val essences = d.state.named(essence.name)
        essences.size shouldBe 2
        essences.forEach { d.state.controllerOf(it) shouldBe d.player2 }
    }

    test("a creature put onto the battlefield attacking under a non-attacking player enters tapped, not attacking") {
        val d = driver()
        d.putPermanentOnBattlefield(d.player2, gatherer.name)
        val attacker = d.putCreatureOnBattlefield(d.player1, summoner.name).also { d.removeSummoningSickness(it) }
        val card = d.putCardInHand(d.player1, greeter.name)
        d.passPriorityUntil(Step.DECLARE_ATTACKERS)
        d.declareAttackers(d.player1, listOf(attacker), d.player2).error.shouldBeNull()
        d.resolveStack()
        if (d.pendingDecision != null) {
            d.submitCardSelection(d.player1, listOf(card)).error.shouldBeNull()
            d.resolveStack()
        }
        d.state.controllerOf(card) shouldBe d.player2
        d.state.getEntity(card)!!.has<TappedComponent>() shouldBe true
        d.state.getEntity(card)!!.has<AttackingComponent>() shouldBe false
    }

    test("a modal DFC played as its land face is judged by that face, not its creature front") {
        val d = driver()
        d.putPermanentOnBattlefield(d.player2, gatherer.name)
        val mdfc = d.putCardInHand(d.player1, "Test Redirect Mammoth")
        d.submit(PlayLand(d.player1, mdfc, asBackFace = true)).error.shouldBeNull()
        d.state.controllerOf(mdfc) shouldBe d.player1
    }
})
