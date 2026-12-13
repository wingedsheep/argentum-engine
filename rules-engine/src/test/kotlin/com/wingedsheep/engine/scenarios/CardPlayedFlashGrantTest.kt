package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.core.PaymentStrategy
import com.wingedsheep.engine.core.PlayLand
import com.wingedsheep.engine.core.SuspendCardFromHand
import com.wingedsheep.engine.state.components.player.FlashGrant
import com.wingedsheep.engine.state.components.player.FlashGrantsComponent
import com.wingedsheep.engine.state.components.player.PlayerEffectRemoval
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantFlashToSpellType
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.PlayFromTopOfLibrary
import com.wingedsheep.sdk.scripting.RestrictSpellsCastPerTurn
import com.wingedsheep.sdk.scripting.effects.FlashGrantScope
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Flash grants over cards *played* — `Effects.GrantFlashToNextCardPlayed`, scope
 * [FlashGrantScope.CARDS_PLAYED] (Scout's Warning) — and how every flash grant treats a card cast face
 * down. What a next-spell grant does for an ordinary cast is pinned in [NextSpellFlashGrantTest].
 *
 *  - Playing a card is casting it or playing it as a land (CR 701.18b), so a land creature may be
 *    played at instant speed — on its player's own turn with a land play left (CR 305.2b, 305.3).
 *  - Whichever matching card is played first spends the grant, needed or not.
 *  - A spell cast face down is a nameless, colorless 2/2 creature for such effects (CR 708.4).
 */
class CardPlayedFlashGrantTest : FunSpec({

    val landCreature = card("Test Land Creature") {
        typeLine = "Land Creature — Dryad"
        power = 1
        toughness = 1
    }
    val bear = card("Test Bear") {
        manaCost = "{G}"
        typeLine = "Creature — Bear"
        power = 2
        toughness = 2
        keywordAbility(KeywordAbility.suspend("{G}", 2))
    }
    val morphArtifact = card("Test Morph Artifact") {
        manaCost = "{4}"
        typeLine = "Artifact"
        oracleText = "Morph {3}"
        morph = "{3}"
    }
    val morphSliver = card("Test Morph Sliver") {
        manaCost = "{1}{G}"
        typeLine = "Creature — Sliver"
        power = 2
        toughness = 2
        oracleText = "Morph {3}"
        morph = "{3}"
    }
    val warning = card("Test Warning") {
        manaCost = "{W}"
        typeLine = "Instant"
        spell { effect = Effects.GrantFlashToNextCardPlayed(GameObjectFilter.Creature) }
    }
    fun granter(name: String, filter: GameObjectFilter) = card(name) {
        manaCost = "{4}"
        typeLine = "Artifact"
        staticAbility { ability = GrantFlashToSpellType(filter, controllerOnly = true) }
    }
    val orrery = granter("Test Orrery", GameObjectFilter.Any)
    val sliverGranter = granter("Test Sliver Granter", GameObjectFilter.Any.withSubtype(Subtype("Sliver")))

    val firstCreatureGranter = card("Test First Creature Granter") {
        manaCost = "{4}"
        typeLine = "Artifact"
        staticAbility {
            ability = GrantFlashToSpellType(GameObjectFilter.Creature, controllerOnly = true, nthOfTypePerTurn = 1)
        }
    }
    val ruleOfLaw = card("Test Rule of Law") {
        manaCost = "{2}{W}"
        typeLine = "Enchantment"
        staticAbility { ability = RestrictSpellsCastPerTurn(maxPerTurn = 1) }
    }
    val topPlayer = card("Test Top Player") {
        manaCost = "{4}"
        typeLine = "Artifact"
        staticAbility { ability = PlayFromTopOfLibrary }
    }

    fun driver(): GameTestDriver = GameTestDriver().also {
        it.registerCards(
            TestCards.all + listOf<CardDefinition>(
                landCreature, bear, morphArtifact, morphSliver, warning, orrery, sliverGranter,
                firstCreatureGranter, ruleOfLaw, topPlayer
            )
        )
        it.initMirrorMatch(deck = Deck.of("Plains" to 40), startingPlayer = 0)
    }

    fun GameTestDriver.grants(player: EntityId) =
        state.getEntity(player)?.get<FlashGrantsComponent>()?.grants ?: emptyList()

    fun GameTestDriver.warn(player: EntityId) {
        val card = putCardInHand(player, "Test Warning")
        giveMana(player, Color.WHITE, 1)
        submitSuccess(CastSpell(player, card, paymentStrategy = PaymentStrategy.FromPool))
        bothPass()
    }

    fun GameTestDriver.offersLand(player: EntityId, card: EntityId) =
        legalActions(player).any { (it.action as? PlayLand)?.cardId == card }

    fun GameTestDriver.offersFaceDown(player: EntityId, card: EntityId) =
        legalActions(player).any { (it.action as? CastSpell)?.let { c -> c.cardId == card && c.castFaceDown } == true }

    fun GameTestDriver.castFaceDown(player: EntityId, card: EntityId): Outcome {
        giveColorlessMana(player, 3)
        return submit(CastSpell(player, card, castFaceDown = true, paymentStrategy = PaymentStrategy.FromPool)).outcome
    }

    test("the effect reads as the printed sentence and records a one-shot cards-played grant") {
        Effects.GrantFlashToNextCardPlayed(GameObjectFilter.Creature).description shouldBe
            "The next creature card you play this turn can be played as though it had flash"
        val d = driver()
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        d.warn(d.player1)
        d.grants(d.player1) shouldBe listOf(
            FlashGrant(
                GameObjectFilter.Creature, PlayerEffectRemoval.EndOfTurn,
                nextSpellOnly = true, scope = FlashGrantScope.CARDS_PLAYED
            )
        )
    }

    test("a land creature may be played in the end step, spending the grant; other lands may not") {
        val d = driver()
        val p1 = d.player1
        d.passPriorityUntil(Step.END)
        val dryad = d.putCardInHand(p1, "Test Land Creature")
        val plains = d.putCardInHand(p1, "Plains")
        d.offersLand(p1, dryad) shouldBe false
        d.playLand(p1, dryad).error shouldNotBe null

        d.warn(p1)
        d.offersLand(p1, dryad) shouldBe true
        d.offersLand(p1, plains) shouldBe false
        d.playLand(p1, plains).error shouldNotBe null

        d.playLand(p1, dryad).error shouldBe null
        d.findPermanent(p1, "Test Land Creature") shouldBe dryad
        d.grants(p1) shouldBe emptyList()
    }

    test("it may be played over a spell on the stack, during the main phase") {
        val d = driver()
        val p1 = d.player1
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        d.warn(p1)
        val dryad = d.putCardInHand(p1, "Test Land Creature")
        val second = d.putCardInHand(p1, "Test Warning")
        d.giveMana(p1, Color.WHITE, 1)
        d.submitSuccess(CastSpell(p1, second, paymentStrategy = PaymentStrategy.FromPool))

        d.offersLand(p1, dryad) shouldBe true
        d.playLand(p1, dryad).error shouldBe null
        d.assertStackSize(1)
    }

    test("not without priority, not on another player's turn, and not past the turn's land play") {
        val d = driver()
        val p1 = d.player1
        val p2 = d.player2
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        d.playLand(p1, d.putCardInHand(p1, "Plains")).error shouldBe null
        d.passPriorityUntil(Step.END)
        d.warn(p1)
        val mine = d.putCardInHand(p1, "Test Land Creature")
        d.offersLand(p1, mine) shouldBe false
        d.playLand(p1, mine).error shouldBe "You have already played a land this turn"

        d.passPriority(p1)
        d.warn(p2)
        d.passPriority(p1)
        val theirs = d.putCardInHand(p2, "Test Land Creature")
        d.offersLand(p2, theirs) shouldBe false
        d.playLand(p2, theirs).error shouldBe "You can only play lands on your turn"
    }

    test("without priority it can't be played") {
        val d = driver()
        val p1 = d.player1
        d.passPriorityUntil(Step.END)
        d.warn(p1)
        val dryad = d.putCardInHand(p1, "Test Land Creature")
        d.passPriority(p1)
        d.playLand(p1, dryad).error shouldNotBe null
    }

    test("a land creature played at sorcery speed still spends the grant, an ordinary land doesn't") {
        val d = driver()
        val p1 = d.player1
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        d.warn(p1)
        val before = d.state
        d.playLand(p1, d.putCardInHand(p1, "Plains")).error shouldBe null
        d.grants(p1).size shouldBe 1

        d.replaceState(before)
        d.playLand(p1, d.putCardInHand(p1, "Test Land Creature")).error shouldBe null
        d.grants(p1) shouldBe emptyList()
    }

    test("a creature spell spends it, so the land creature then has to wait") {
        val d = driver()
        val p1 = d.player1
        d.passPriorityUntil(Step.END)
        d.warn(p1)
        val dryad = d.putCardInHand(p1, "Test Land Creature")
        val spell = d.putCardInHand(p1, "Test Bear")
        d.giveMana(p1, Color.GREEN, 1)
        d.submitSuccess(CastSpell(p1, spell, paymentStrategy = PaymentStrategy.FromPool))
        d.grants(p1) shouldBe emptyList()
        d.offersLand(p1, dryad) shouldBe false
        d.playLand(p1, dryad).error shouldNotBe null
    }

    test("suspending a creature card uses the timing without spending the grant (ruling)") {
        val d = driver()
        val p1 = d.player1
        d.passPriorityUntil(Step.END)
        d.warn(p1)
        val spell = d.putCardInHand(p1, "Test Bear")
        d.giveMana(p1, Color.GREEN, 1)
        d.submit(SuspendCardFromHand(p1, spell, PaymentStrategy.FromPool)).error shouldBe null
        d.grants(p1).size shouldBe 1
    }

    test("a grant over spells cast never reaches a land") {
        val d = driver()
        val p1 = d.player1
        d.passPriorityUntil(Step.END)
        d.addComponent(p1, FlashGrantsComponent(listOf(FlashGrant(GameObjectFilter.Any, nextSpellOnly = true))))
        val dryad = d.putCardInHand(p1, "Test Land Creature")
        d.offersLand(p1, dryad) shouldBe false
        d.playLand(p1, dryad).error shouldNotBe null
    }

    test("a lasting cards-played grant isn't spent by a land play") {
        val d = driver()
        val p1 = d.player1
        d.passPriorityUntil(Step.END)
        val lasting = FlashGrant(GameObjectFilter.Creature, scope = FlashGrantScope.CARDS_PLAYED)
        d.addComponent(p1, FlashGrantsComponent(listOf(lasting)))
        d.playLand(p1, d.putCardInHand(p1, "Test Land Creature")).error shouldBe null
        d.grants(p1) shouldBe listOf(lasting)
    }

    test("a noncreature card cast face down is a creature card played: it gains flash and spends the grant") {
        val d = driver()
        val p1 = d.player1
        d.passPriorityUntil(Step.END)
        val artifact = d.putCardInHand(p1, "Test Morph Artifact")
        d.offersFaceDown(p1, artifact) shouldBe false
        d.castFaceDown(p1, artifact) shouldNotBe Outcome.Done

        d.warn(p1)
        d.offersFaceDown(p1, artifact) shouldBe true
        // Face up it is no creature card: neither castable now nor shown greyed out.
        d.legalActions(p1).none { (it.action as? CastSpell)?.let { c -> c.cardId == artifact && !c.castFaceDown } == true } shouldBe true
        d.castFaceDown(p1, artifact) shouldBe Outcome.Done
        d.grants(p1) shouldBe emptyList()
    }

    test("a static over all spells covers a face-down cast (Vedalken Orrery)") {
        val d = driver()
        val p1 = d.player1
        d.putPermanentOnBattlefield(p1, "Test Orrery")
        d.passPriorityUntil(Step.END)
        val artifact = d.putCardInHand(p1, "Test Morph Artifact")
        d.offersFaceDown(p1, artifact) shouldBe true
        d.castFaceDown(p1, artifact) shouldBe Outcome.Done
    }

    test("a Sliver card cast face down is no Sliver spell") {
        val d = driver()
        val p1 = d.player1
        d.putPermanentOnBattlefield(p1, "Test Sliver Granter")
        d.passPriorityUntil(Step.END)
        val sliver = d.putCardInHand(p1, "Test Morph Sliver")
        d.offersFaceDown(p1, sliver) shouldBe false
        d.castFaceDown(p1, sliver) shouldNotBe Outcome.Done
        d.giveMana(p1, Color.GREEN, 2)
        d.submit(CastSpell(p1, sliver, paymentStrategy = PaymentStrategy.FromPool)).outcome shouldBe Outcome.Done
    }

    test("a face-down cast is the turn's first creature spell for a first-spell grant (Radagast)") {
        val d = driver()
        val p1 = d.player1
        d.putPermanentOnBattlefield(p1, "Test First Creature Granter")
        d.passPriorityUntil(Step.END)
        val first = d.putCardInHand(p1, "Test Morph Artifact")
        val second = d.putCardInHand(p1, "Test Morph Sliver")
        d.offersFaceDown(p1, second) shouldBe true
        d.castFaceDown(p1, first) shouldBe Outcome.Done
        d.bothPass()

        d.offersFaceDown(p1, second) shouldBe false
        d.castFaceDown(p1, second) shouldNotBe Outcome.Done
        d.giveMana(p1, Color.GREEN, 2)
        d.submit(CastSpell(p1, second, paymentStrategy = PaymentStrategy.FromPool)).outcome shouldNotBe Outcome.Done
    }

    test("a spent spell-per-turn limit withholds the face-down offer") {
        val d = driver()
        val p1 = d.player1
        d.putPermanentOnBattlefield(p1, "Test Orrery")
        d.putPermanentOnBattlefield(p1, "Test Rule of Law")
        d.passPriorityUntil(Step.END)
        val artifact = d.putCardInHand(p1, "Test Morph Artifact")
        d.offersFaceDown(p1, artifact) shouldBe true
        d.castFaceDown(p1, artifact) shouldBe Outcome.Done
        d.bothPass()
        d.offersFaceDown(p1, d.putCardInHand(p1, "Test Morph Sliver")) shouldBe false
    }

    test("the top of the library follows the same timing: a land creature, a face-down cast, no plain land") {
        val d = driver()
        val p1 = d.player1
        d.putPermanentOnBattlefield(p1, "Test Top Player")
        d.passPriorityUntil(Step.END)
        d.warn(p1)
        val plains = d.putCardOnTopOfLibrary(p1, "Plains")
        d.offersLand(p1, plains) shouldBe false
        val artifact = d.putCardOnTopOfLibrary(p1, "Test Morph Artifact")
        d.offersFaceDown(p1, artifact) shouldBe true
        val dryad = d.putCardOnTopOfLibrary(p1, "Test Land Creature")
        d.offersLand(p1, dryad) shouldBe true
        d.playLand(p1, dryad).error shouldBe null
        d.grants(p1) shouldBe emptyList()
        d.offersFaceDown(p1, artifact) shouldBe false
    }
})
