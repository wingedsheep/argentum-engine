package com.wingedsheep.engine.mechanics

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.legalactions.LegalAction
import com.wingedsheep.engine.state.components.identity.CommanderComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.blb.cards.FestivalOfEmbers
import com.wingedsheep.mtg.sets.definitions.blc.cards.ZinniaValleysVoice
import com.wingedsheep.mtg.sets.definitions.dgm.cards.MelekIzzetParagon
import com.wingedsheep.mtg.sets.definitions.dtk.cards.HedonistsTrove
import com.wingedsheep.mtg.sets.definitions.eld.cards.EmberethShieldbreaker
import com.wingedsheep.mtg.sets.definitions.hob.cards.MyPrecious
import com.wingedsheep.mtg.sets.definitions.stx.cards.ExtusOriqOverlord
import com.wingedsheep.mtg.sets.definitions.war.cards.BolassCitadel
import com.wingedsheep.mtg.sets.definitions.fin.cards.MidgarCityOfMako
import com.wingedsheep.mtg.sets.definitions.mid.cards.LierDiscipleOfTheDrowned
import com.wingedsheep.mtg.sets.definitions.ons.cards.FutureSight
import com.wingedsheep.mtg.sets.definitions.stx.cards.AugmenterPugilist
import com.wingedsheep.mtg.sets.definitions.tdm.cards.StormshriekFeral
import com.wingedsheep.mtg.sets.definitions.trk.cards.ScottyMiracleWorker
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GraveyardCardsHaveCastKeyword
import com.wingedsheep.sdk.scripting.GraveyardCastKeyword
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe

/**
 * A permission to cast from outside the hand judges the spell the card would be, not the card
 * (CR 601.3e): with Melek "you may cast Chop Down but not Giant Killer", and Lier's flashback casts
 * Stomp but not Bonecrusher Giant (ruling 2025-10-02).
 */
class AlternativeFaceZoneCastTest : FunSpec({

    val mayhemLord = card("Test Mayhem Lord") {
        manaCost = "{0}"
        typeLine = "Enchantment"
        staticAbility { ability = GraveyardCardsHaveCastKeyword(GraveyardCastKeyword.Mayhem, GameObjectFilter.Nonland) }
    }
    val discard = card("Test Discard") {
        manaCost = "{0}"
        typeLine = "Sorcery"
        spell { effect = Effects.Discard(1) }
    }

    val impulse = card("Test Impulse") {
        manaCost = "{0}"
        typeLine = "Sorcery"
        spell { effect = Effects.Pipeline { impulse(1) } }
    }

    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(
            EmberethShieldbreaker, StormshriekFeral, AugmenterPugilist, MidgarCityOfMako, LierDiscipleOfTheDrowned, ScottyMiracleWorker,
            MelekIzzetParagon, FutureSight, FestivalOfEmbers, HedonistsTrove, ZinniaValleysVoice, MyPrecious, ExtusOriqOverlord, BolassCitadel, mayhemLord, discard, impulse,
        ))
        initMirrorMatch(deck = Deck.of("Swamp" to 40), skipMulligans = true, startingPlayer = 0)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.resolveAll() {
        var guard = 0
        while (pendingDecision == null && state.stack.isNotEmpty() && guard++ < 10) bothPass()
    }

    fun GameTestDriver.casts(card: EntityId): List<LegalAction> =
        legalActions(player1).filter { (it.action as? CastSpell)?.cardId == card }

    fun GameTestDriver.prices(card: EntityId) = casts(card).map { (it.action as CastSpell).faceIndex to it.manaCostString }

    fun GameTestDriver.face(card: EntityId, face: Int?): CastSpell =
        casts(card).single { it.affordable && (it.action as CastSpell).faceIndex == face }.action as CastSpell

    test("flashback granted to instant and sorcery cards casts a creature card's Adventure, not the creature") {
        val d = driver()
        val rock = d.putPermanentOnBattlefield(d.player2, "Artifact Creature")
        d.putCreatureOnBattlefield(d.player1, "Lier, Disciple of the Drowned")
        val knight = d.putCardInGraveyard(d.player1, "Embereth Shieldbreaker")
        d.giveMana(d.player1, Color.RED, 3)

        d.prices(knight) shouldBe listOf(0 to "{R}")
        val flashback = d.face(knight, 0).copy(targets = listOf(ChosenTarget.Permanent(rock)))
        d.submitExpectFailure(flashback.copy(faceIndex = null, targets = emptyList()))

        d.submitSuccess(flashback)
        d.resolveAll()
        d.getGraveyard(d.player2) shouldContain rock
        // Exiled on an adventure: the creature is still castable from there (CR 715.3d).
        d.getExile(d.player1) shouldContain knight
        d.submitSuccess(d.face(knight, null))
        d.resolveAll()
        d.getPermanents(d.player1) shouldContain knight
    }

    test("an Omen cast with flashback is exiled, not shuffled into the library") {
        val d = driver()
        d.putCreatureOnBattlefield(d.player1, "Lier, Disciple of the Drowned")
        val dragon = d.putCardInGraveyard(d.player1, "Stormshriek Feral")
        d.giveMana(d.player1, Color.RED, 5)

        d.prices(dragon) shouldBe listOf(0 to "{1}{R}")
        d.submitSuccess(d.face(dragon, 0))
        d.resolveAll()
        d.submitCardSelection(d.player1, listOf(d.getHand(d.player1).first())).error shouldBe null
        d.resolveAll()
        d.getExile(d.player1) shouldContain dragon
        d.casts(dragon) shouldBe emptyList()
    }

    test("flashback reaches the sorcery side of a modal double-faced creature card") {
        val d = driver()
        val lier = d.putCreatureOnBattlefield(d.player1, "Lier, Disciple of the Drowned")
        val pugilist = d.putCardInGraveyard(d.player1, "Augmenter Pugilist")
        d.giveMana(d.player1, Color.BLUE, 5)
        d.giveMana(d.player1, Color.GREEN, 3)

        d.prices(pugilist) shouldBe listOf(0 to "{3}{U}{U}")
        d.submitSuccess(d.face(pugilist, 0).copy(targets = listOf(ChosenTarget.Permanent(lier))))
        d.resolveAll()
        d.getExile(d.player1) shouldContain pugilist
    }

    test("flashback reaches a land card's Adventure") {
        val d = driver()
        d.putCreatureOnBattlefield(d.player1, "Lier, Disciple of the Drowned")
        val midgar = d.putCardInGraveyard(d.player1, "Midgar, City of Mako")
        d.giveMana(d.player1, Color.BLACK, 3)
        d.prices(midgar) shouldBe listOf(0 to "{2}{B}")
        d.submitSuccess(d.face(midgar, 0))
    }

    test("mayhem on every nonland card costs the creature's or the Adventure's mana cost") {
        val d = driver()
        val rock = d.putPermanentOnBattlefield(d.player2, "Artifact Creature")
        d.putPermanentOnBattlefield(d.player1, "Test Mayhem Lord")
        val knight = d.putCardInHand(d.player1, "Embereth Shieldbreaker")
        d.submitSuccess(CastSpell(d.player1, d.putCardInHand(d.player1, "Test Discard")))
        d.resolveAll()
        d.submitCardSelection(d.player1, listOf(knight)).error shouldBe null
        d.giveMana(d.player1, Color.RED, 1)

        d.prices(knight) shouldContainExactlyInAnyOrder listOf(null to "{1}{R}", 0 to "{R}")
        d.submitSuccess(d.face(knight, 0).copy(targets = listOf(ChosenTarget.Permanent(rock))))
        d.resolveAll()
        d.getExile(d.player1) shouldContain knight
    }

    test("beam me up casts the Adventure but not the creature") {
        val d = driver()
        val rock = d.putPermanentOnBattlefield(d.player2, "Artifact Creature")
        val bears = d.putCreatureOnBattlefield(d.player1, "Grizzly Bears")
        d.putCreatureOnBattlefield(d.player1, "Scotty, Miracle Worker")
        val knight = d.putCardInGraveyard(d.player1, "Embereth Shieldbreaker")
        d.giveMana(d.player1, Color.RED, 3)

        d.prices(knight) shouldBe listOf(0 to "{R}")
        d.submitSuccess(d.face(knight, 0).copy(
            targets = listOf(ChosenTarget.Permanent(rock)),
            additionalCostPayment = AdditionalCostPayment(bouncedPermanents = listOf(bears)),
        ))
        d.resolveAll()
        d.getExile(d.player1) shouldContain knight
    }

    test("instant and sorcery spells from the graveyard include the Adventure") {
        val d = driver()
        val rock = d.putPermanentOnBattlefield(d.player2, "Artifact Creature")
        d.putPermanentOnBattlefield(d.player1, "Festival of Embers")
        val knight = d.putCardInGraveyard(d.player1, "Embereth Shieldbreaker")
        d.giveMana(d.player1, Color.RED, 3)

        d.prices(knight) shouldBe listOf(0 to "{R}")
        d.submitSuccess(d.face(knight, 0).copy(targets = listOf(ChosenTarget.Permanent(rock))))
        d.getLifeTotal(d.player1) shouldBe 19
        d.resolveAll()
        d.getGraveyard(d.player2) shouldContain rock
    }

    test("instant and sorcery spells from the library top are the Adventure, not the creature") {
        val d = driver()
        val rock = d.putPermanentOnBattlefield(d.player2, "Artifact Creature")
        d.putCreatureOnBattlefield(d.player1, "Melek, Izzet Paragon")
        val knight = d.putCardOnTopOfLibrary(d.player1, "Embereth Shieldbreaker")
        d.giveMana(d.player1, Color.RED, 3)

        d.prices(knight) shouldBe listOf(0 to "{R}")
        d.submitSuccess(d.face(knight, 0).copy(targets = listOf(ChosenTarget.Permanent(rock))))
    }

    test("playing the library's top card offers the creature and its Adventure") {
        val d = driver()
        val rock = d.putPermanentOnBattlefield(d.player2, "Artifact Creature")
        d.putPermanentOnBattlefield(d.player1, "Future Sight")
        val knight = d.putCardOnTopOfLibrary(d.player1, "Embereth Shieldbreaker")
        d.giveMana(d.player1, Color.RED, 1)

        d.prices(knight) shouldContain (0 to "{R}")
        d.submitSuccess(d.face(knight, 0).copy(targets = listOf(ChosenTarget.Permanent(rock))))
        d.resolveAll()
        d.getExile(d.player1) shouldContain knight
    }

    test("offspring is offered for the creature, never for its Adventure") {
        val d = driver()
        d.putPermanentOnBattlefield(d.player2, "Artifact Creature")
        d.putPermanentOnBattlefield(d.player1, "Future Sight")
        d.putCreatureOnBattlefield(d.player1, "Zinnia, Valley's Voice")
        val knight = d.putCardOnTopOfLibrary(d.player1, "Embereth Shieldbreaker")

        fun offspring() = d.casts(knight).filter { it.actionType == "CastWithKicker" && it.affordable }
        d.giveMana(d.player1, Color.RED, 1)
        offspring() shouldBe emptyList()
        d.giveMana(d.player1, Color.RED, 3)
        offspring().map { (it.action as CastSpell).faceIndex to it.manaCostString } shouldBe listOf(null to "{3}{R}")
    }

    test("a commander is cast from the command zone as its Adventure, with the commander tax") {
        val d = driver()
        val rock = d.putPermanentOnBattlefield(d.player2, "Artifact Creature")
        val knight = d.putCardInCommandZone(d.player1, "Embereth Shieldbreaker")
        d.addComponent(knight, CommanderComponent(ownerId = d.player1, castsFromCommandZone = 1))
        d.giveMana(d.player1, Color.RED, 3)

        d.prices(knight) shouldContain (0 to "{2}{R}")
        d.submitSuccess(d.face(knight, 0).copy(targets = listOf(ChosenTarget.Permanent(rock))))
        d.state.getEntity(knight)!!.get<CommanderComponent>()!!.castsFromCommandZone shouldBe 2
        d.resolveAll()
        d.getGraveyard(d.player2) shouldContain rock
    }

    /** Allure of Power, My Precious's Adventure: "As an additional cost to cast this spell, sacrifice a creature." */
    fun GameTestDriver.allureNeedsASacrifice(ring: EntityId) {
        giveMana(player1, Color.BLACK, 2)
        casts(ring).filter { it.affordable && (it.action as CastSpell).faceIndex == 0 } shouldBe emptyList()

        val bears = putCreatureOnBattlefield(player1, "Grizzly Bears")
        val offer = casts(ring).single { it.affordable && (it.action as CastSpell).faceIndex == 0 }
        // The client opens a picker only for the leading cost.
        offer.additionalCostInfo!!.validSacrificeTargets shouldContain bears
        submitSuccess((offer.action as CastSpell).copy(additionalCostPayment = AdditionalCostPayment(sacrificedPermanents = listOf(bears))))
        getGraveyard(player1) + getExile(player1) shouldContain bears
    }

    test("an Adventure's own additional cost is asked for from the library, the graveyard and the command zone") {
        driver().apply {
            putPermanentOnBattlefield(player1, "Future Sight")
            allureNeedsASacrifice(putCardOnTopOfLibrary(player1, "My Precious"))
        }
        driver().apply {
            putPermanentOnBattlefield(player1, "Festival of Embers")
            allureNeedsASacrifice(putCardInGraveyard(player1, "My Precious"))
        }
        driver().apply {
            val ring = putCardInCommandZone(player1, "My Precious")
            addComponent(ring, CommanderComponent(ownerId = player1))
            allureNeedsASacrifice(ring)
        }
    }

    test("an Adventure's own additional cost is asked for from exile") {
        driver().apply {
            val ring = putCardOnTopOfLibrary(player1, "My Precious")
            submitSuccess(CastSpell(player1, putCardInHand(player1, "Test Impulse")))
            resolveAll()
            allureNeedsASacrifice(ring)
        }
    }

    test("a spell paid for with life still asks for its own additional cost") {
        driver().apply {
            putPermanentOnBattlefield(player1, "Bolas's Citadel")
            val ring = putCardOnTopOfLibrary(player1, "My Precious")
            allureNeedsASacrifice(ring)
            getLifeTotal(player1) shouldBe 18
        }
    }

    test("Awaken the Blood Avatar counts the creatures it can sacrifice, with the commander tax") {
        val d = driver()
        val extus = d.putCardInCommandZone(d.player1, "Extus, Oriq Overlord")
        d.addComponent(extus, CommanderComponent(ownerId = d.player1, castsFromCommandZone = 1))
        val fodder = List(2) { d.putCreatureOnBattlefield(d.player1, "Grizzly Bears") }
        d.giveMana(d.player1, Color.BLACK, 3)
        d.giveMana(d.player1, Color.RED, 2)
        d.casts(extus).filter { it.affordable } shouldBe emptyList()

        d.giveMana(d.player1, Color.RED, 1) // {8}{B}{R} less {4}
        val offer = d.casts(extus).single { it.affordable }
        (offer.action as CastSpell).faceIndex shouldBe 0
        offer.additionalCostInfo!!.genericBeforeReduction shouldBe 8
        d.submitSuccess((offer.action as CastSpell).copy(additionalCostPayment = AdditionalCostPayment(sacrificedPermanents = fodder)))
    }
})
