package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.identity.TokenComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.som.cards.PrototypePortal
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Prototype Portal (SOM #195) — "Imprint — When this artifact enters, you may exile an artifact
 * card from your hand. {X}, {T}: Create a token that's a copy of the exiled card. X is the mana
 * value of that card."
 *
 * Soul Foundry's defined-X shape, plus the Portal's own ruling that the ability can't be activated
 * at all when no card is exiled with it (X is undefined) — an activation gate read off the
 * linked-exile pile, which must ignore a card that has since left exile.
 */
class PrototypePortalScenarioTest : FunSpec({

    val portalAbility = PrototypePortal.activatedAbilities.single().id

    fun driver(): GameTestDriver {
        val d = GameTestDriver()
        d.registerCards(TestCards.all)
        d.initMirrorMatch(deck = Deck.of("Swamp" to 40), skipMulligans = true, startingPlayer = 0)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return d
    }

    fun GameTestDriver.castPortal(): EntityId {
        val inHand = putCardInHand(player1, "Prototype Portal")
        giveColorlessMana(player1, 4)
        castSpell(player1, inHand).error shouldBe null
        repeat(4) { if (state.pendingDecision == null) bothPass() }
        return findPermanent(player1, "Prototype Portal")!!
    }

    fun GameTestDriver.portalActions(portal: EntityId) =
        legalActions(player1).filter {
            val a = it.action
            a is ActivateAbility && a.sourceId == portal && a.abilityId == portalAbility
        }

    test("imprints an artifact card and mints a token copy for its mana value, with no X prompt") {
        val d = driver()
        val juggernaut = d.putCardInHand(d.player1, "Juggernaut") // {4} — mana value 4
        d.putCardInHand(d.player1, "Ornithopter") // {0} — a second artifact, so the choice is real
        val portal = d.castPortal()

        d.submitYesNo(d.player1, true).error shouldBe null
        d.submitCardSelection(d.player1, listOf(juggernaut)).error shouldBe null
        d.getExileCardNames(d.player1) shouldBe listOf("Juggernaut")

        withClue("the printed {X} is offered as the imprinted card's mana value") {
            val action = d.portalActions(portal).single()
            action.manaCostString shouldBe "{4}"
            action.hasXCost shouldBe false
        }

        d.giveColorlessMana(d.player1, 4)
        d.submit(ActivateAbility(d.player1, portal, portalAbility)).error shouldBe null
        d.state.pendingDecision shouldBe null
        d.bothPass()

        val token = d.getCreatures(d.player1).single { d.getCardName(it) == "Juggernaut" }
        d.state.getEntity(token)!!.has<TokenComponent>() shouldBe true
        withClue("the imprinted card stays exiled — the Portal copies, it doesn't spend") {
            d.getExileCardNames(d.player1) shouldBe listOf("Juggernaut")
        }
    }

    test("only artifact cards can be imprinted") {
        val d = driver()
        val bears = d.putCardInHand(d.player1, "Grizzly Bears")
        val portal = d.castPortal()

        d.submitYesNo(d.player1, true).error shouldBe null

        d.getExileCardNames(d.player1) shouldBe emptyList()
        d.findCardInHand(d.player1, "Grizzly Bears") shouldBe bears
        withClue("nothing exiled, so the ability can't be activated") {
            d.portalActions(portal) shouldBe emptyList()
        }
    }

    test("declining the imprint leaves an ability that can't be activated — X is undefined") {
        val d = driver()
        d.putCardInHand(d.player1, "Juggernaut")
        val portal = d.castPortal()

        d.submitYesNo(d.player1, false).error shouldBe null
        d.getExileCardNames(d.player1) shouldBe emptyList()

        d.giveColorlessMana(d.player1, 4)
        d.portalActions(portal) shouldBe emptyList()
        d.submit(ActivateAbility(d.player1, portal, portalAbility)).error shouldNotBe null
    }

    test("once the imprinted card leaves exile, the ability can't be activated") {
        val d = driver()
        val juggernaut = d.putCardInHand(d.player1, "Juggernaut")
        val portal = d.castPortal()

        d.submitYesNo(d.player1, true).error shouldBe null
        d.submitCardSelection(d.player1, listOf(juggernaut)).error shouldBe null
        d.portalActions(portal).size shouldBe 1

        // Riftsweeper's role in the ruling: the card is no longer exiled with the Portal.
        d.moveToGraveyard(juggernaut)

        d.giveColorlessMana(d.player1, 4)
        d.portalActions(portal) shouldBe emptyList()
    }

    test("if the imprinted card leaves exile while the ability is on the stack, no token is created") {
        val d = driver()
        val juggernaut = d.putCardInHand(d.player1, "Juggernaut")
        val portal = d.castPortal()

        d.submitYesNo(d.player1, true).error shouldBe null
        d.submitCardSelection(d.player1, listOf(juggernaut)).error shouldBe null

        d.giveColorlessMana(d.player1, 4)
        d.submit(ActivateAbility(d.player1, portal, portalAbility)).error shouldBe null
        d.moveToGraveyard(juggernaut)
        d.bothPass()

        d.getCreatures(d.player1) shouldBe emptyList()
    }
})
