package com.wingedsheep.engine.mechanics

import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.legalactions.LegalAction
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.view.ClientStateTransformer
import com.wingedsheep.mtg.sets.definitions.akh.cards.CommitMemory
import com.wingedsheep.mtg.sets.definitions.blb.cards.FestivalOfEmbers
import com.wingedsheep.mtg.sets.definitions.dom.cards.MuldrothaTheGravetide
import com.wingedsheep.mtg.sets.definitions.dsk.cards.BottomlessPoolLockerRoom
import com.wingedsheep.mtg.sets.definitions.dtk.cards.HedonistsTrove
import com.wingedsheep.mtg.sets.definitions.eld.cards.EmberethShieldbreaker
import com.wingedsheep.mtg.sets.definitions.iko.cards.LurrusOfTheDreamDen
import com.wingedsheep.mtg.sets.definitions.inv.cards.WaxWane
import com.wingedsheep.mtg.sets.definitions.ons.cards.FutureSight
import com.wingedsheep.mtg.sets.definitions.thb.cards.UnderworldBreach
import com.wingedsheep.mtg.sets.definitions.trk.cards.ScottyMiracleWorker
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantMayCastFromLinkedExile
import com.wingedsheep.sdk.scripting.GraveyardCardsHaveCastKeyword
import com.wingedsheep.sdk.scripting.GraveyardCastKeyword
import com.wingedsheep.sdk.scripting.MayCastWithoutPayingManaCost
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe

/**
 * A split card cast from anywhere but the hand is cast as one half, judged and priced as that half
 * alone (CR 709.3a): "If a split card gains flashback, you pay only the cost of the half you're
 * casting" (Snapcaster Mage), and likewise for escape (Underworld Breach).
 */
class SplitHalfZoneCastTest : FunSpec({

    val flashbackLord = card("Test Flashback Lord") {
        manaCost = "{0}"
        typeLine = "Enchantment"
        staticAbility { ability = GraveyardCardsHaveCastKeyword(GraveyardCastKeyword.Flashback, GameObjectFilter.InstantOrSorcery) }
    }
    val mayhemLord = card("Test Mayhem Lord") {
        manaCost = "{0}"
        typeLine = "Enchantment"
        staticAbility { ability = GraveyardCardsHaveCastKeyword(GraveyardCastKeyword.Mayhem, GameObjectFilter.InstantOrSorcery) }
    }
    val discard = card("Test Discard") {
        manaCost = "{0}"
        typeLine = "Sorcery"
        spell { effect = Effects.Discard(1) }
    }
    fun granting(name: String, effect: (com.wingedsheep.sdk.scripting.targets.EffectTarget) -> com.wingedsheep.sdk.scripting.effects.Effect) =
        card(name) {
            manaCost = "{0}"
            typeLine = "Sorcery"
            spell { this.effect = effect(target(TargetFilter.InstantOrSorceryInGraveyard.ownedByYou())) }
        }
    val giveFlashback = granting("Test Give Flashback") { Effects.GrantFlashback(it) }
    val giveFreeFlashback = granting("Test Give Free Flashback") { Effects.GrantFlashback(it, cost = ManaCost.parse("{0}")) }
    val giveHarmonize = granting("Test Give Harmonize") { Effects.GrantHarmonize(it) }
    val impulse = card("Test Impulse") {
        manaCost = "{0}"
        typeLine = "Sorcery"
        spell { effect = Effects.Pipeline { impulse(1) } }
    }
    val enchantment = card("Test Enchantment") {
        manaCost = "{1}"
        typeLine = "Enchantment"
    }

    val cheapTrove = card("Test Cheap Trove") {
        manaCost = "{0}"
        typeLine = "Enchantment"
        triggeredAbility {
            trigger = Triggers.self.enters()
            effect = Effects.Pipeline {
                exile(gather(CardSource.FromZone(Zone.GRAVEYARD, Player.You)), linkToSource = true)
            }
        }
        staticAbility { ability = GrantMayCastFromLinkedExile(filter = GameObjectFilter.Nonland.manaValueAtMost(1)) }
    }

    val freeCheapSpells = card("Test Free Cheap Spells") {
        manaCost = "{0}"
        typeLine = "Enchantment"
        staticAbility {
            ability = MayCastWithoutPayingManaCost(
                controllerOnly = true, spellFilter = GameObjectFilter.Any.manaValueAtMost(1), fromZones = setOf(Zone.EXILE, Zone.LIBRARY),
            )
        }
    }

    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(
            WaxWane, CommitMemory, BottomlessPoolLockerRoom, EmberethShieldbreaker, UnderworldBreach, ScottyMiracleWorker,
            FutureSight, HedonistsTrove, MuldrothaTheGravetide, LurrusOfTheDreamDen, FestivalOfEmbers,
            flashbackLord, mayhemLord, discard, giveFlashback, giveFreeFlashback, giveHarmonize, impulse, enchantment, cheapTrove, freeCheapSpells,
        ))
        initMirrorMatch(deck = Deck.of("Swamp" to 40), skipMulligans = true, startingPlayer = 0)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    /** Wax needs a creature to target and Wane an enchantment, so both halves have one. */
    fun GameTestDriver.waxWaneTargets(): EntityId {
        putCreatureOnBattlefield(player1, "Grizzly Bears")
        return putPermanentOnBattlefield(player2, "Test Enchantment")
    }

    fun GameTestDriver.resolveAll() {
        var guard = 0
        while (pendingDecision == null && state.stack.isNotEmpty() && guard++ < 10) bothPass()
    }

    fun GameTestDriver.casts(card: EntityId): List<LegalAction> =
        legalActions(player1).filter { (it.action as? CastSpell)?.cardId == card }

    fun GameTestDriver.prices(card: EntityId) = casts(card).map { (it.action as CastSpell).faceIndex to it.manaCostString }

    fun GameTestDriver.half(card: EntityId, face: Int): CastSpell =
        casts(card).single { it.affordable && (it.action as CastSpell).faceIndex == face }.action as CastSpell

    fun GameTestDriver.grant(spell: String, card: EntityId) {
        submitSuccess(CastSpell(player1, putCardInHand(player1, spell), targets = listOf(ChosenTarget.Card(card, player1, Zone.GRAVEYARD))))
        resolveAll()
    }

    test("a graveyard's flashback costs the half being cast, and the spell is then exiled") {
        val d = driver()
        val aura = d.waxWaneTargets()
        d.putPermanentOnBattlefield(d.player1, "Test Flashback Lord")
        val split = d.putCardInGraveyard(d.player1, "Wax // Wane")
        d.giveMana(d.player1, Color.WHITE, 1)

        d.prices(split) shouldContainExactlyInAnyOrder listOf(0 to "{G}", 1 to "{W}")
        withClue("{W} pays for Wane only") { d.casts(split).filter { it.affordable }.map { it.description } shouldBe listOf("Cast Wane (Flashback)") }

        d.submitSuccess(d.half(split, 1).copy(targets = listOf(ChosenTarget.Permanent(aura))))
        d.resolveAll()
        d.getGraveyardCardNames(d.player2) shouldContain "Test Enchantment"
        d.getExile(d.player1) shouldContain split
    }

    test("the card can't be cast whole for a granted flashback") {
        val d = driver()
        val aura = d.waxWaneTargets()
        d.putPermanentOnBattlefield(d.player1, "Test Flashback Lord")
        val split = d.putCardInGraveyard(d.player1, "Wax // Wane")
        d.giveMana(d.player1, Color.WHITE, 1)
        d.giveMana(d.player1, Color.GREEN, 1)
        d.submitExpectFailure(d.half(split, 1).copy(faceIndex = null, targets = listOf(ChosenTarget.Permanent(aura))))
    }

    test("flashback granted to the card itself costs the half being cast") {
        val d = driver()
        val aura = d.waxWaneTargets()
        val split = d.putCardInGraveyard(d.player1, "Wax // Wane")
        d.grant("Test Give Flashback", split)
        d.giveMana(d.player1, Color.WHITE, 1)

        d.prices(split) shouldContainExactlyInAnyOrder listOf(0 to "{G}", 1 to "{W}")
        d.submitSuccess(d.half(split, 1).copy(targets = listOf(ChosenTarget.Permanent(aura))))
        d.resolveAll()
        d.getExile(d.player1) shouldContain split
    }

    test("a flashback with a cost of its own costs that for either half") {
        val d = driver()
        val aura = d.waxWaneTargets()
        val split = d.putCardInGraveyard(d.player1, "Wax // Wane")
        d.grant("Test Give Free Flashback", split)

        d.prices(split) shouldContainExactlyInAnyOrder listOf(0 to "{0}", 1 to "{0}")
        d.submitSuccess(d.half(split, 1).copy(targets = listOf(ChosenTarget.Permanent(aura))))
        d.resolveAll()
        d.getExile(d.player1) shouldContain split
    }

    test("harmonize costs the half being cast") {
        val d = driver()
        val aura = d.waxWaneTargets()
        val split = d.putCardInGraveyard(d.player1, "Wax // Wane")
        d.grant("Test Give Harmonize", split)
        d.giveMana(d.player1, Color.WHITE, 1)

        d.prices(split) shouldContainExactlyInAnyOrder listOf(0 to "{G}", 1 to "{W}")
        d.submitSuccess(d.half(split, 1).copy(targets = listOf(ChosenTarget.Permanent(aura))))
        d.resolveAll()
        d.getExile(d.player1) shouldContain split
    }

    test("mayhem costs the half being cast, and the card goes back to the graveyard") {
        val d = driver()
        val aura = d.waxWaneTargets()
        d.putPermanentOnBattlefield(d.player1, "Test Mayhem Lord")
        val split = d.putCardInHand(d.player1, "Wax // Wane")
        d.submitSuccess(CastSpell(d.player1, d.putCardInHand(d.player1, "Test Discard")))
        d.resolveAll()
        d.submitCardSelection(d.player1, listOf(split)).error shouldBe null
        d.giveMana(d.player1, Color.WHITE, 1)

        d.prices(split) shouldContainExactlyInAnyOrder listOf(0 to "{G}", 1 to "{W}")
        d.submitSuccess(d.half(split, 1).copy(targets = listOf(ChosenTarget.Permanent(aura))))
        d.resolveAll()
        d.getGraveyard(d.player1) shouldContain split
    }

    test("escape costs the half being cast plus the cards") {
        val d = driver()
        val aura = d.waxWaneTargets()
        d.putPermanentOnBattlefield(d.player1, "Underworld Breach")
        val split = d.putCardInGraveyard(d.player1, "Wax // Wane")
        val others = List(3) { d.putCardInGraveyard(d.player1, "Swamp") }
        d.giveMana(d.player1, Color.WHITE, 1)

        d.prices(split) shouldContainExactlyInAnyOrder listOf(0 to "{G}", 1 to "{W}")
        d.submitSuccess(d.half(split, 1).copy(
            targets = listOf(ChosenTarget.Permanent(aura)),
            additionalCostPayment = AdditionalCostPayment(exiledCards = others),
        ))
        d.resolveAll()
        d.getGraveyardCardNames(d.player2) shouldContain "Test Enchantment"
        d.getGraveyard(d.player1) shouldBe listOf(split)
    }

    test("an escaped Adventure costs the Adventure's mana cost") {
        val d = driver()
        val artifact = d.putPermanentOnBattlefield(d.player2, "Hedonist's Trove")
        val rock = d.putPermanentOnBattlefield(d.player2, "Artifact Creature")
        d.putPermanentOnBattlefield(d.player1, "Underworld Breach")
        val knight = d.putCardInGraveyard(d.player1, "Embereth Shieldbreaker")
        val others = List(3) { d.putCardInGraveyard(d.player1, "Swamp") }
        d.giveMana(d.player1, Color.RED, 1)

        d.prices(knight) shouldContainExactlyInAnyOrder listOf(null to "{1}{R}", 0 to "{R}")
        d.submitSuccess(d.half(knight, 0).copy(
            targets = listOf(ChosenTarget.Permanent(rock)),
            additionalCostPayment = AdditionalCostPayment(exiledCards = others),
        ))
        d.resolveAll()
        d.getGraveyard(d.player2) shouldContain rock
        d.getPermanents(d.player2) shouldContain artifact
    }

    test("beam me up costs the half being cast") {
        val d = driver()
        val aura = d.waxWaneTargets()
        val bears = d.findPermanent(d.player1, "Grizzly Bears")!!
        d.putCreatureOnBattlefield(d.player1, "Scotty, Miracle Worker")
        val split = d.putCardInGraveyard(d.player1, "Wax // Wane")
        d.giveMana(d.player1, Color.WHITE, 1)

        d.prices(split) shouldContainExactlyInAnyOrder listOf(0 to "{G}", 1 to "{W}")
        d.submitSuccess(d.half(split, 1).copy(
            targets = listOf(ChosenTarget.Permanent(aura)),
            additionalCostPayment = AdditionalCostPayment(bouncedPermanents = listOf(bears)),
        ))
        d.resolveAll()
        d.getExile(d.player1) shouldContain split
    }

    test("a split card exiled to be played is cast as either half") {
        val d = driver()
        val aura = d.waxWaneTargets()
        val split = d.putCardOnTopOfLibrary(d.player1, "Wax // Wane")
        d.submitSuccess(CastSpell(d.player1, d.putCardInHand(d.player1, "Test Impulse")))
        d.resolveAll()
        d.giveMana(d.player1, Color.WHITE, 1)

        d.prices(split) shouldContainExactlyInAnyOrder listOf(0 to "{G}", 1 to "{W}")
        d.submitSuccess(d.half(split, 1).copy(targets = listOf(ChosenTarget.Permanent(aura))))
        d.resolveAll()
        d.getGraveyard(d.player1) shouldContain split
    }

    test("an aftermath half is never offered from exile or the library") {
        val d = driver()
        d.putCreatureOnBattlefield(d.player2, "Grizzly Bears")
        d.putPermanentOnBattlefield(d.player1, "Future Sight")
        val split = d.putCardOnTopOfLibrary(d.player1, "Commit // Memory")
        d.giveMana(d.player1, Color.BLUE, 12)
        d.prices(split) shouldBe listOf(0 to "{3}{U}")

        d.submitSuccess(CastSpell(d.player1, d.putCardInHand(d.player1, "Test Impulse")))
        d.resolveAll()
        d.getExile(d.player1) shouldContain split
        d.prices(split) shouldBe listOf(0 to "{3}{U}")
    }

    test("an effect that casts from the graveyard reaches either half of an aftermath card") {
        val d = driver()
        d.putCreatureOnBattlefield(d.player2, "Grizzly Bears")
        d.putPermanentOnBattlefield(d.player1, "Festival of Embers")
        val split = d.putCardInGraveyard(d.player1, "Commit // Memory")
        d.giveMana(d.player1, Color.BLUE, 12)
        withClue("Memory by its own aftermath, and either half by the Festival for 1 life") {
            d.casts(split).map { Triple((it.action as CastSpell).faceIndex, it.manaCostString, it.additionalLifeCost) } shouldContainExactlyInAnyOrder
                listOf(Triple(1, "{4}{U}{U}", 0), Triple(0, "{3}{U}", 1), Triple(1, "{4}{U}{U}", 1))
        }
    }

    test("the top card of the library is cast as either half") {
        val d = driver()
        val aura = d.waxWaneTargets()
        d.putPermanentOnBattlefield(d.player1, "Future Sight")
        val split = d.putCardOnTopOfLibrary(d.player1, "Wax // Wane")
        d.giveMana(d.player1, Color.WHITE, 1)
        d.giveMana(d.player1, Color.GREEN, 1)

        d.prices(split) shouldContainExactlyInAnyOrder listOf(0 to "{G}", 1 to "{W}")
        d.submitSuccess(d.half(split, 1).copy(targets = listOf(ChosenTarget.Permanent(aura))))
        d.resolveAll()
        d.getGraveyard(d.player1) shouldContain split
    }

    test("a card exiled with a permanent is cast as either half") {
        val d = driver()
        val aura = d.waxWaneTargets()
        val split = d.putCardInGraveyard(d.player2, "Wax // Wane")
        d.giveMana(d.player1, Color.BLACK, 7)
        d.submitSuccess(CastSpell(d.player1, d.putCardInHand(d.player1, "Hedonist's Trove")))
        d.resolveAll()
        if (d.pendingDecision != null) d.submitTargetSelection(d.player1, listOf(d.player2)).error shouldBe null
        d.resolveAll()
        d.giveMana(d.player1, Color.WHITE, 1)

        d.casts(split).filter { it.affordable }.map { it.description } shouldBe listOf("Cast Wane")
        d.submitSuccess(d.half(split, 1).copy(targets = listOf(ChosenTarget.Permanent(aura))))
        d.resolveAll()
        d.getGraveyard(d.player2) shouldContain split
    }

    test("a mana value cap on cards exiled with a permanent judges the half") {
        val d = driver()
        val aura = d.waxWaneTargets()
        val split = d.putCardInGraveyard(d.player1, "Wax // Wane") // mana value 2, each half 1
        d.submitSuccess(CastSpell(d.player1, d.putCardInHand(d.player1, "Test Cheap Trove")))
        d.resolveAll()
        d.getExile(d.player1) shouldContain split
        d.giveMana(d.player1, Color.WHITE, 1)

        d.prices(split) shouldContainExactlyInAnyOrder listOf(0 to "{G}", 1 to "{W}")
        d.submitSuccess(d.half(split, 1).copy(targets = listOf(ChosenTarget.Permanent(aura))))
    }

    test("Muldrotha casts a Room by either door") {
        val d = driver()
        d.putCreatureOnBattlefield(d.player1, "Muldrotha, the Gravetide")
        val room = d.putCardInGraveyard(d.player1, "Bottomless Pool // Locker Room")
        d.giveMana(d.player1, Color.BLUE, 1)

        d.prices(room) shouldContainExactlyInAnyOrder listOf(0 to "{U}", 1 to "{4}{U}")
        d.submitSuccess(d.half(room, 0))
        d.resolveAll()
        d.getPermanents(d.player1) shouldContain room
    }

    test("a permission for cheap spells judges the half's mana value, not the card's") {
        // Lurrus: "a permanent spell with mana value 2 or less". Bottomless Pool is 1, the card 6.
        val d = driver()
        d.putCreatureOnBattlefield(d.player1, "Lurrus of the Dream-Den")
        val room = d.putCardInGraveyard(d.player1, "Bottomless Pool // Locker Room")
        d.giveMana(d.player1, Color.BLUE, 5)

        d.prices(room) shouldBe listOf(0 to "{U}")
        d.submitSuccess(d.half(room, 0))
        d.resolveAll()
        d.getPermanents(d.player1) shouldContain room
    }

    /** The faces offered for free by a permission covering mana value 1: each half is 1, the card 2. */
    fun GameTestDriver.freeFaces(card: EntityId) =
        casts(card).filter { it.affordable && (it.action as CastSpell).useWithoutPayingManaCost }.map { (it.action as CastSpell).faceIndex }

    test("a free cast of cheap spells from the library judges the half's mana value") {
        val d = driver()
        val aura = d.waxWaneTargets()
        d.putPermanentOnBattlefield(d.player1, "Future Sight")
        d.putPermanentOnBattlefield(d.player1, "Test Free Cheap Spells")
        val split = d.putCardOnTopOfLibrary(d.player1, "Wax // Wane")

        d.freeFaces(split) shouldContainExactlyInAnyOrder listOf(0, 1)
        d.submitSuccess(d.half(split, 1).copy(targets = listOf(ChosenTarget.Permanent(aura))))
        d.resolveAll()
        d.getGraveyard(d.player1) shouldContain split
    }

    test("a free cast of cheap spells from exile judges the half's mana value") {
        val d = driver()
        val aura = d.waxWaneTargets()
        d.putPermanentOnBattlefield(d.player1, "Test Free Cheap Spells")
        val split = d.putCardOnTopOfLibrary(d.player1, "Wax // Wane")
        d.submitSuccess(CastSpell(d.player1, d.putCardInHand(d.player1, "Test Impulse")))
        d.resolveAll()

        d.freeFaces(split) shouldContainExactlyInAnyOrder listOf(0, 1)
        d.submitSuccess(d.half(split, 1).copy(targets = listOf(ChosenTarget.Permanent(aura))))
        d.resolveAll()
        d.getGraveyard(d.player1) shouldContain split
    }

    test("the badge for a granted flashback shows each half's cost") {
        val d = driver()
        val split = d.putCardInGraveyard(d.player1, "Wax // Wane")
        d.grant("Test Give Flashback", split)
        val view = ClientStateTransformer(d.cardRegistry, predicateEvaluator = PredicateEvaluator(cardRegistry = d.cardRegistry))
            .transform(d.state, d.player1)
        view.cards.getValue(split).activeEffects.single { it.effectId == "granted_kw_FLASHBACK" }.description shouldBe
            "Flashback {G} or Flashback {W}"
    }
})
