package com.wingedsheep.engine.mechanics

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.PaymentStrategy
import com.wingedsheep.engine.legalactions.LegalAction
import com.wingedsheep.engine.state.components.player.MayCastCreaturesFromGraveyardWithForageComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.blc.cards.ZinniaValleysVoice
import com.wingedsheep.mtg.sets.definitions.dom.cards.TorgaarFamineIncarnate
import com.wingedsheep.mtg.sets.definitions.ecl.cards.CinderStrike
import com.wingedsheep.mtg.sets.definitions.eld.cards.DeafeningSilence
import com.wingedsheep.mtg.sets.definitions.eld.cards.EmberethShieldbreaker
import com.wingedsheep.mtg.sets.definitions.eoe.cards.TimelineCuller
import com.wingedsheep.mtg.sets.definitions.hob.cards.MyPrecious
import com.wingedsheep.mtg.sets.definitions.inv.cards.ManaMaze
import com.wingedsheep.mtg.sets.definitions.lrw.cards.SilvergillAdept
import com.wingedsheep.mtg.sets.definitions.mh3.cards.LethalThrowdown
import com.wingedsheep.mtg.sets.definitions.mid.cards.EatenAlive
import com.wingedsheep.mtg.sets.definitions.mid.cards.LierDiscipleOfTheDrowned
import com.wingedsheep.mtg.sets.definitions.mkm.cards.DemandAnswers
import com.wingedsheep.mtg.sets.definitions.ons.cards.BatteringCraghorn
import com.wingedsheep.mtg.sets.definitions.ons.cards.FutureSight
import com.wingedsheep.mtg.sets.definitions.snc.cards.DuskMangler
import com.wingedsheep.mtg.sets.definitions.stx.cards.BayouGroff
import com.wingedsheep.mtg.sets.definitions.stx.cards.ExtusOriqOverlord
import com.wingedsheep.mtg.sets.definitions.thb.cards.UnderworldBreach
import com.wingedsheep.mtg.sets.definitions.trk.cards.ScottyMiracleWorker
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.MayCastSelfFromZones
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe

/**
 * What a cast is offered as is what the validator accepts: restrictions judge the spell as proposed
 * (CR 601.2e, 601.3e), and an either/or additional cost is announced with it (CR 601.2b), so each
 * way of paying one is an offer of its own from every zone.
 */
class CastOfferLegalityTest : FunSpec({

    val redSpell = card("Test Red Spell") {
        manaCost = "{R}"
        typeLine = "Sorcery"
        spell { effect = Effects.GainLife(1) }
    }
    val blackSpell = card("Test Black Spell") {
        manaCost = "{B}"
        typeLine = "Sorcery"
        spell { effect = Effects.GainLife(1) }
    }
    val graveTorgaar = card("Test Grave Torgaar") {
        manaCost = "{4}{B}"
        typeLine = "Creature — Avatar"
        power = 4
        toughness = 4
        additionalCost(TorgaarFamineIncarnate.script.additionalCosts.single())
        staticAbility { ability = MayCastSelfFromZones(listOf(Zone.GRAVEYARD)) }
    }

    val food = card("Test Food") {
        manaCost = "{1}"
        typeLine = "Artifact — Food"
    }

    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(
            DeafeningSilence, ManaMaze, EmberethShieldbreaker, MyPrecious, BatteringCraghorn, LierDiscipleOfTheDrowned, FutureSight,
            EatenAlive, DemandAnswers, LethalThrowdown, DuskMangler, CinderStrike, UnderworldBreach, TorgaarFamineIncarnate,
            ScottyMiracleWorker, ExtusOriqOverlord, TimelineCuller, BayouGroff,
            SilvergillAdept, ZinniaValleysVoice,
            redSpell, blackSpell, graveTorgaar, food,
        ))
        initMirrorMatch(deck = Deck.of("Swamp" to 40), skipMulligans = true, startingPlayer = 0)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.casts(card: EntityId): List<LegalAction> =
        legalActions(player1).filter { (it.action as? CastSpell)?.cardId == card && it.affordable }

    fun GameTestDriver.faces(card: EntityId) = casts(card).map { (it.action as CastSpell).faceIndex }

    fun GameTestDriver.prices(card: EntityId) = casts(card).map { it.additionalCostInfo?.costType to it.manaCostString }

    fun GameTestDriver.cast(name: String, color: Color) {
        giveMana(player1, color, 1)
        submitSuccess(CastSpell(player1, putCardInHand(player1, name)))
        bothPass()
    }

    // -- Restrictions read the spell as proposed --------------------------------------------------

    test("Deafening Silence stops the Adventure once a noncreature spell was cast, not the creature") {
        val d = driver()
        val rock = d.putPermanentOnBattlefield(d.player2, "Artifact Creature")
        d.putPermanentOnBattlefield(d.player1, "Deafening Silence")
        val knight = d.putCardInHand(d.player1, "Embereth Shieldbreaker")
        d.giveMana(d.player1, Color.RED, 3)
        d.faces(knight) shouldContainExactlyInAnyOrder listOf(null, 0)

        d.cast("Test Black Spell", Color.BLACK)
        d.faces(knight) shouldBe listOf(null)
        d.submitExpectFailure(CastSpell(d.player1, knight, faceIndex = 0, targets = listOf(ChosenTarget.Permanent(rock))))
        d.submitSuccess(CastSpell(d.player1, knight))
    }

    test("Mana Maze compares the colors of the Adventure, not of the card") {
        val d = driver()
        val bears = d.putCreatureOnBattlefield(d.player1, "Grizzly Bears")
        d.putPermanentOnBattlefield(d.player1, "Mana Maze")
        val ring = d.putCardInHand(d.player1, "My Precious") // colorless, with a black Adventure
        d.giveMana(d.player1, Color.BLACK, 5)

        d.cast("Test Black Spell", Color.BLACK)
        d.faces(ring) shouldBe listOf(null)
        d.submitExpectFailure(CastSpell(
            d.player1, ring, faceIndex = 0, additionalCostPayment = AdditionalCostPayment(sacrificedPermanents = listOf(bears)),
        ))

        d.cast("Test Red Spell", Color.RED)
        d.faces(ring) shouldContainExactlyInAnyOrder listOf(null, 0)
    }

    test("a face-down spell is colorless under Mana Maze") {
        val d = driver()
        d.putPermanentOnBattlefield(d.player1, "Mana Maze")
        val craghorn = d.putCardInHand(d.player1, "Battering Craghorn")
        d.giveMana(d.player1, Color.BLACK, 3)
        d.giveMana(d.player1, Color.RED, 4)
        d.cast("Test Red Spell", Color.RED)

        val offer = d.casts(craghorn).single().action as CastSpell
        offer.castFaceDown shouldBe true
        d.submitExpectFailure(offer.copy(castFaceDown = false))
        d.submitSuccess(offer)
    }

    // -- Either/or additional costs, one offer each -----------------------------------------------

    test("flashback offers Eaten Alive's sacrifice at {B} and its mana at {3}{B}{B}") {
        val d = driver()
        val victim = d.putCreatureOnBattlefield(d.player2, "Grizzly Bears")
        val lier = d.putCreatureOnBattlefield(d.player1, "Lier, Disciple of the Drowned")
        val spell = d.putCardInGraveyard(d.player1, "Eaten Alive")
        // Neither half can be paid: one greyed offer stands for the card.
        val greyed = d.legalActions(d.player1).single { (it.action as? CastSpell)?.cardId == spell }
        greyed.affordable shouldBe false
        greyed.manaCostString shouldBe "{3}{B}{B}"

        d.giveMana(d.player1, Color.BLACK, 1)
        d.prices(spell) shouldBe listOf("SacrificePermanent" to "{B}")
        val sacrifice = d.casts(spell).single()
        sacrifice.description shouldBe "Cast Eaten Alive (Flashback) (Sacrifice)"
        sacrifice.additionalCostInfo!!.validSacrificeTargets shouldBe listOf(lier)
        // Without the creature the cast owes the mana.
        val cast = (sacrifice.action as CastSpell).copy(targets = listOf(ChosenTarget.Permanent(victim)))
        d.submitExpectFailure(cast)

        d.giveMana(d.player1, Color.BLACK, 4)
        d.prices(spell) shouldContainExactlyInAnyOrder listOf("SacrificePermanent" to "{B}", null to "{3}{B}{B}")
        d.submitSuccess(cast.copy(additionalCostPayment = AdditionalCostPayment(sacrificedPermanents = listOf(lier))))
        d.bothPass()
        d.getExile(d.player2) shouldContain victim
        d.getGraveyard(d.player1) shouldContain lier
    }

    test("paying the mana of an either/or from the library top") {
        val d = driver()
        val victim = d.putCreatureOnBattlefield(d.player2, "Grizzly Bears")
        d.putPermanentOnBattlefield(d.player1, "Future Sight")
        val spell = d.putCardOnTopOfLibrary(d.player1, "Eaten Alive")
        d.giveMana(d.player1, Color.BLACK, 4)
        d.casts(spell) shouldBe emptyList()

        d.giveMana(d.player1, Color.BLACK, 1)
        d.prices(spell) shouldBe listOf(null to "{3}{B}{B}")
        d.submitSuccess((d.casts(spell).single().action as CastSpell).copy(targets = listOf(ChosenTarget.Permanent(victim))))
        d.bothPass()
        d.getExile(d.player2) shouldContain victim
    }

    test("Demand Answers asks for an artifact or a card, whichever is picked") {
        val d = driver()
        val rock = d.putPermanentOnBattlefield(d.player1, "Artifact Creature")
        d.putCreatureOnBattlefield(d.player1, "Lier, Disciple of the Drowned")
        val spell = d.putCardInGraveyard(d.player1, "Demand Answers")
        d.giveMana(d.player1, Color.RED, 2)

        d.prices(spell) shouldContainExactlyInAnyOrder listOf("SacrificePermanent" to "{1}{R}", "DiscardCard" to "{1}{R}")
        val offer = d.casts(spell).single { it.additionalCostInfo?.costType == "SacrificePermanent" }
        val hand = d.getHand(d.player1).size
        d.submitSuccess((offer.action as CastSpell).copy(additionalCostPayment = AdditionalCostPayment(sacrificedPermanents = listOf(rock))))
        d.bothPass()
        d.getGraveyard(d.player1) shouldContain rock
        d.getHand(d.player1).size shouldBe hand + 2
    }

    test("two sacrifices to choose between are told apart by the offer picked") {
        val d = driver()
        d.putCreatureOnBattlefield(d.player1, "Grizzly Bears")
        d.putCreatureOnBattlefield(d.player1, "Lier, Disciple of the Drowned")
        val spell = d.putCardInGraveyard(d.player1, "Lethal Throwdown")
        d.giveMana(d.player1, Color.BLACK, 1)
        // Nothing is modified, so only the first option can be paid; it is the one the cast names.
        val offer = d.casts(spell).single()
        (offer.action as CastSpell).additionalCostChoices.values.toList() shouldBe listOf(0)
    }

    test("Dusk Mangler's life payment is one of its offers while the player has the life") {
        val d = driver()
        d.putPermanentOnBattlefield(d.player1, "Future Sight")
        val mangler = d.putCardOnTopOfLibrary(d.player1, "Dusk Mangler")
        d.giveMana(d.player1, Color.BLACK, 7)
        d.prices(mangler).map { it.first } shouldContainExactlyInAnyOrder listOf("DiscardCard", "PayLife")

        val life = d.casts(mangler).single { it.additionalCostInfo?.costType == "PayLife" }
        life.description shouldBe "Cast Dusk Mangler (Pay 4 life)"
        d.setLifeTotal(d.player1, 3)
        d.prices(mangler).map { it.first } shouldBe listOf("DiscardCard")
        d.setLifeTotal(d.player1, 20)
        d.submitSuccess(life.action)
        d.getLifeTotal(d.player1) shouldBe 16
    }

    test("blight is offered with flashback") {
        val d = driver()
        val lier = d.putCreatureOnBattlefield(d.player1, "Lier, Disciple of the Drowned")
        val victim = d.putCreatureOnBattlefield(d.player2, "Grizzly Bears")
        val spell = d.putCardInGraveyard(d.player1, "Cinder Strike")
        d.giveMana(d.player1, Color.RED, 1)
        d.prices(spell) shouldContainExactlyInAnyOrder listOf(null to "{R}", "Blight" to "{R}")
        val offer = d.casts(spell).single { it.additionalCostInfo?.costType == "Blight" }
        offer.additionalCostInfo!!.validBlightTargets shouldBe listOf(lier)
        d.submitSuccess((offer.action as CastSpell).copy(
            targets = listOf(ChosenTarget.Permanent(victim)),
            additionalCostPayment = AdditionalCostPayment(blightTargets = listOf(lier)),
        ))
        d.state.projectedState.getPower(lier) shouldBe 2
    }

    test("escape asks for the either/or and for the cards it exiles") {
        val d = driver()
        val bears = d.putCreatureOnBattlefield(d.player1, "Grizzly Bears")
        val victim = d.putCreatureOnBattlefield(d.player2, "Grizzly Bears")
        d.putPermanentOnBattlefield(d.player1, "Underworld Breach")
        val exiled = List(3) { d.putCardInGraveyard(d.player1, "Swamp") }
        val spell = d.putCardInGraveyard(d.player1, "Eaten Alive")
        d.giveMana(d.player1, Color.BLACK, 1)

        val offer = d.casts(spell).single()
        offer.additionalCostInfo!!.costType shouldBe "SacrificePermanent"
        offer.additionalCostInfo!!.alsoRequired.map { it.costType } shouldBe listOf("ExileFromGraveyard")
        d.submitSuccess((offer.action as CastSpell).copy(
            targets = listOf(ChosenTarget.Permanent(victim)),
            additionalCostPayment = AdditionalCostPayment(sacrificedPermanents = listOf(bears), exiledCards = exiled),
        ))
    }

    // -- "Costs {2} less for each" counts toward what is affordable -------------------------------

    test("escape and a card's own graveyard permission count the creatures Torgaar can sacrifice") {
        driver().apply {
            val fodder = List(2) { putCreatureOnBattlefield(player1, "Grizzly Bears") }
            putPermanentOnBattlefield(player1, "Underworld Breach")
            val exiled = List(3) { putCardInGraveyard(player1, "Swamp") }
            val torgaar = putCardInGraveyard(player1, "Torgaar, Famine Incarnate")
            giveMana(player1, Color.BLACK, 3)
            casts(torgaar) shouldBe emptyList()
            giveMana(player1, Color.BLACK, 1) // {6}{B}{B} less {4}
            val offer = casts(torgaar).single()
            offer.manaCostString shouldBe "{2}{B}{B}"
            offer.additionalCostInfo!!.genericBeforeReduction shouldBe 6
            submitSuccess((offer.action as CastSpell).copy(
                additionalCostPayment = AdditionalCostPayment(sacrificedPermanents = fodder, exiledCards = exiled),
            ))
        }
        driver().apply {
            val fodder = List(2) { putCreatureOnBattlefield(player1, "Grizzly Bears") }
            val card = putCardInGraveyard(player1, "Test Grave Torgaar")
            giveMana(player1, Color.BLACK, 1) // {4}{B} less {4}
            val offer = casts(card).single()
            offer.manaCostString shouldBe "{B}"
            submitSuccess((offer.action as CastSpell).copy(additionalCostPayment = AdditionalCostPayment(sacrificedPermanents = fodder)))
        }
    }

    test("the creature beam me up returns doesn't count toward Awaken the Blood Avatar's discount") {
        val d = driver()
        val scotty = d.putCreatureOnBattlefield(d.player1, "Scotty, Miracle Worker")
        val bears = List(2) { d.putCreatureOnBattlefield(d.player1, "Grizzly Bears") }
        val extus = d.putCardInGraveyard(d.player1, "Extus, Oriq Overlord")
        d.giveMana(d.player1, Color.BLACK, 1)
        d.giveMana(d.player1, Color.RED, 2)
        d.casts(extus) shouldBe emptyList()

        d.giveMana(d.player1, Color.RED, 1) // {6}{B}{R} less {4}: one of the three creatures is returned
        val offer = d.casts(extus).single()
        offer.manaCostString shouldBe "{2}{B}{R}"
        d.submitSuccess((offer.action as CastSpell).copy(
            additionalCostPayment = AdditionalCostPayment(sacrificedPermanents = listOf(scotty, bears[0]), bouncedPermanents = listOf(bears[1])),
        ))
    }

    // -- Routes that left out part of what the cast owes ------------------------------------------

    test("Timeline Culler's warp isn't offered without the life it costs") {
        val d = driver()
        val culler = d.putCardInGraveyard(d.player1, "Timeline Culler")
        d.giveMana(d.player1, Color.BLACK, 1)
        val warp = d.casts(culler).single().action
        d.setLifeTotal(d.player1, 1)
        d.casts(culler) shouldBe emptyList()
        d.submitExpectFailure(warp)
        d.setLifeTotal(d.player1, 20)
        d.submitSuccess(warp)
        d.getLifeTotal(d.player1) shouldBe 18
    }

    test("a creature cast by foraging still asks for its own either/or cost") {
        val d = driver()
        d.addComponent(d.player1, MayCastCreaturesFromGraveyardWithForageComponent())
        val bears = d.putCreatureOnBattlefield(d.player1, "Grizzly Bears")
        val exiled = List(3) { d.putCardInGraveyard(d.player1, "Swamp") }
        val groff = d.putCardInGraveyard(d.player1, "Bayou Groff")
        d.giveMana(d.player1, Color.GREEN, 2)

        val offer = d.casts(groff).single()
        val pickers = offer.additionalCostInfo!!.let { listOf(it) + it.alsoRequired }
        pickers.single { it.costType == "SacrificePermanent" }.validSacrificeTargets shouldBe listOf(bears)
        d.submitSuccess((offer.action as CastSpell).copy(
            additionalCostPayment = AdditionalCostPayment(sacrificedPermanents = listOf(bears), exiledCards = exiled),
        ))
        d.getGraveyard(d.player1) shouldContain bears
        d.getExile(d.player1) shouldContainExactlyInAnyOrder exiled
    }

    test("offspring paid from the library top keeps each half of Silvergill Adept's either/or") {
        val d = driver()
        d.putPermanentOnBattlefield(d.player1, "Future Sight")
        d.putCreatureOnBattlefield(d.player1, "Zinnia, Valley's Voice")
        val merfolk = d.putCardInHand(d.player1, "Silvergill Adept")
        val adept = d.putCardOnTopOfLibrary(d.player1, "Silvergill Adept")
        d.giveMana(d.player1, Color.BLUE, 7)

        val offspring = d.casts(adept).filter { it.actionType == "CastWithKicker" }
        offspring.map { it.additionalCostInfo?.costType to it.manaCostString } shouldContainExactlyInAnyOrder
            listOf("RevealCard" to "{3}{U}", null to "{6}{U}")
        val reveal = offspring.single { it.additionalCostInfo != null }
        d.submitSuccess((reveal.action as CastSpell).copy(
            additionalCostPayment = AdditionalCostPayment(revealedCards = listOf(merfolk)),
            paymentStrategy = PaymentStrategy.FromPool,
        ))
    }

    test("foraging for Dusk Mangler and paying its life asks only for the forage") {
        val d = driver()
        d.addComponent(d.player1, MayCastCreaturesFromGraveyardWithForageComponent())
        val exiled = List(3) { d.putCardInGraveyard(d.player1, "Swamp") }
        val mangler = d.putCardInGraveyard(d.player1, "Dusk Mangler")
        d.giveMana(d.player1, Color.BLACK, 7)

        val offer = d.casts(mangler).single { (it.action as CastSpell).additionalCostChoices.values.single() == 2 }
        // The client opens a picker for every entry, and paying life has none.
        offer.additionalCostInfo!!.costType shouldBe "ExileFromGraveyard"
        offer.additionalCostInfo!!.alsoRequired shouldBe emptyList()
        offer.additionalCostInfo!!.description.endsWith("and pay 4 life") shouldBe true
        d.submitSuccess((offer.action as CastSpell).copy(additionalCostPayment = AdditionalCostPayment(exiledCards = exiled)))
        d.getLifeTotal(d.player1) shouldBe 16
    }

    test("with two ways to forage, a half that can't be paid isn't left greyed beside one that can") {
        val d = driver()
        d.addComponent(d.player1, MayCastCreaturesFromGraveyardWithForageComponent())
        d.putCreatureOnBattlefield(d.player1, "Grizzly Bears")
        d.putPermanentOnBattlefield(d.player1, "Test Food")
        repeat(3) { d.putCardInGraveyard(d.player1, "Swamp") }
        val groff = d.putCardInGraveyard(d.player1, "Bayou Groff")
        d.giveMana(d.player1, Color.GREEN, 2)

        val offers = d.legalActions(d.player1).filter { (it.action as? CastSpell)?.cardId == groff }
        offers.map { it.affordable } shouldBe listOf(true, true)
    }
})
