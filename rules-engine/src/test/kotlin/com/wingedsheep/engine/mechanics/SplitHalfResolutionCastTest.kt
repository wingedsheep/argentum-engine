package com.wingedsheep.engine.mechanics

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.akh.cards.InsultInjury
import com.wingedsheep.mtg.sets.definitions.inv.cards.WaxWane
import com.wingedsheep.mtg.sets.definitions.mrd.cards.IsochronScepter
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.SuccessCriterion
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * A split card cast while an ability resolves (a copy, cascade, discover) is cast as one half
 * (CR 709.3), so somebody has to say which: the caster is asked whenever both halves could be cast,
 * and a half that can't be cast is never offered.
 */
class SplitHalfResolutionCastTest : FunSpec({

    val discover = card("Test Discover") {
        manaCost = "{0}"
        typeLine = "Sorcery"
        spell { effect = Effects.Discover(6) }
    }
    val cascade = card("Test Cascade") {
        manaCost = "{5}"
        typeLine = "Sorcery"
        keywords(Keyword.CASCADE)
        spell { effect = Effects.GainLife(1) }
        triggeredAbility {
            trigger = Triggers.self.isCast()
            effect = Effects.Cascade
        }
    }
    val enchantment = card("Test Enchantment") {
        manaCost = "{1}"
        typeLine = "Enchantment"
    }
    // "Copy target card in your graveyard. You may cast the copy. If you do, you lose 2 life."
    val payingCopy = card("Test Paying Copy") {
        manaCost = "{0}"
        typeLine = "Sorcery"
        spell {
            val original = target(TargetFilter(GameObjectFilter.Any.ownedByYou(), zone = Zone.GRAVEYARD))
            effect = Effects.Pipeline {
                val copy = copyCard(original)
                run(Effects.May(Effects.IfYouDo(
                    action = Effects.CastFromCollection(copy, storeCastTo = "castCopy"),
                    then = Effects.LoseLife(2, EffectTarget.Controller),
                    successCriterion = SuccessCriterion.CollectionNonEmpty("castCopy"),
                )))
            }
        }
    }
    val freeFromHand = card("Test Free From Hand") {
        manaCost = "{0}"
        typeLine = "Sorcery"
        spell {
            effect = Effects.Pipeline {
                castOneForFree(gather(CardSource.FromZone(Zone.HAND, Player.You, GameObjectFilter.Sorcery)))
            }
        }
    }
    val scepterAbility = IsochronScepter.activatedAbilities.single().id

    fun driver(): GameTestDriver {
        val d = GameTestDriver()
        d.registerCards(TestCards.all + listOf(WaxWane, InsultInjury, IsochronScepter, discover, cascade, enchantment, payingCopy, freeFromHand))
        d.initMirrorMatch(deck = Deck.of("Swamp" to 40), skipMulligans = true, startingPlayer = 0)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return d
    }

    fun GameTestDriver.chooseHalf(name: String, offered: List<String>) {
        val question = pendingDecision.shouldBeInstanceOf<ChooseOptionDecision>()
        question.options shouldContainExactly offered
        submitDecision(player1, OptionChosenResponse(question.id, question.options.indexOf(name))).error shouldBe null
    }

    fun GameTestDriver.resolveAll() {
        var guard = 0
        while (pendingDecision == null && state.stack.isNotEmpty() && guard++ < 10) bothPass()
    }

    /** A Scepter with Wax // Wane imprinted, its ability resolving up to "you may cast the copy". */
    fun GameTestDriver.copyWaxWane() {
        val card = putCardInHand(player1, "Wax // Wane")
        val inHand = putCardInHand(player1, "Isochron Scepter")
        giveColorlessMana(player1, 4)
        castSpell(player1, inHand).error shouldBe null
        resolveAll()
        submitYesNo(player1, true).error shouldBe null
        submitCardSelection(player1, listOf(card)).error shouldBe null
        submit(ActivateAbility(player1, findPermanent(player1, "Isochron Scepter")!!, scepterAbility)).error shouldBe null
        bothPass()
        submitYesNo(player1, true).error shouldBe null
    }

    fun GameTestDriver.castFree(name: String, mana: Int): EntityId {
        val spell = putCardInHand(player1, name)
        if (mana > 0) giveColorlessMana(player1, mana)
        castSpell(player1, spell).outcome shouldBe Outcome.Done
        resolveAll()
        submitYesNo(player1, true).error shouldBe null
        return spell
    }

    test("the caster of a copied split card chooses its half") {
        val d = driver()
        d.putCreatureOnBattlefield(d.player1, "Grizzly Bears")
        val aura = d.putPermanentOnBattlefield(d.player2, "Test Enchantment")
        d.copyWaxWane()

        d.chooseHalf("Wane", offered = listOf("Wax", "Wane"))
        d.submitTargetSelection(d.player1, listOf(aura)).error shouldBe null
        d.resolveAll()

        d.getGraveyardCardNames(d.player2) shouldContain "Test Enchantment"
        withClue("the imprinted card stays exiled") { d.getExileCardNames(d.player1) shouldBe listOf("Wax // Wane") }
    }

    test("with only one half castable, it is cast without a question") {
        val d = driver()
        val bears = d.putCreatureOnBattlefield(d.player1, "Grizzly Bears")
        d.copyWaxWane()

        d.submitTargetSelection(d.player1, listOf(bears)).error shouldBe null
        d.resolveAll()
        d.state.projectedState.getPower(bears) shouldBe 4
    }

    test("with neither half castable, nothing is cast") {
        val d = driver()
        d.copyWaxWane()

        d.pendingDecision shouldBe null
        d.state.stack.isEmpty() shouldBe true
        d.getExileCardNames(d.player1) shouldBe listOf("Wax // Wane")
    }

    test("the chosen half's own cost is paid, and \"if you do\" sees the cast") {
        val d = driver()
        val bears = d.putCreatureOnBattlefield(d.player1, "Grizzly Bears")
        d.putPermanentOnBattlefield(d.player2, "Test Enchantment")
        val original = d.putCardInGraveyard(d.player1, "Wax // Wane")
        val spell = d.putCardInHand(d.player1, "Test Paying Copy")
        d.giveMana(d.player1, Color.GREEN, 1)
        d.castSpellWithTargets(
            d.player1, spell, listOf(ChosenTarget.Card(original, d.player1, Zone.GRAVEYARD))
        ).error shouldBe null
        d.resolveAll()
        d.submitYesNo(d.player1, true).error shouldBe null

        d.chooseHalf("Wax", offered = listOf("Wax", "Wane"))
        d.submitTargetSelection(d.player1, listOf(bears)).error shouldBe null
        withClue("{G} was spent on Wax") {
            d.state.getEntity(d.player1)!!.get<ManaPoolComponent>()!!.green shouldBe 0
        }
        d.getLifeTotal(d.player1) shouldBe 18
        d.resolveAll()
        d.state.projectedState.getPower(bears) shouldBe 4
    }

    test("a split card found by cascade is cast as the chosen half") {
        val d = driver()
        val bears = d.putCreatureOnBattlefield(d.player1, "Grizzly Bears")
        val aura = d.putPermanentOnBattlefield(d.player2, "Test Enchantment")
        d.putCardOnTopOfLibrary(d.player1, "Wax // Wane")
        d.castFree("Test Cascade", mana = 5)

        d.chooseHalf("Wax", offered = listOf("Wax", "Wane"))
        d.submitTargetSelection(d.player1, listOf(bears)).error shouldBe null
        d.resolveAll()

        d.state.projectedState.getPower(bears) shouldBe 4
        (aura in d.state.getBattlefield()) shouldBe true
        d.getGraveyardCardNames(d.player1) shouldContain "Wax // Wane"
    }

    test("cascade bottoms a split card with no castable half") {
        val d = driver()
        d.putCardOnTopOfLibrary(d.player1, "Wax // Wane")
        d.castFree("Test Cascade", mana = 5)
        d.resolveAll()

        d.pendingDecision shouldBe null
        d.getExileCardNames(d.player1) shouldNotContain "Wax // Wane"
        d.getGraveyardCardNames(d.player1) shouldNotContain "Wax // Wane"
    }

    test("a split card found by discover is cast as the chosen half") {
        val d = driver()
        d.putCreatureOnBattlefield(d.player1, "Grizzly Bears")
        val aura = d.putPermanentOnBattlefield(d.player2, "Test Enchantment")
        d.putCardOnTopOfLibrary(d.player1, "Wax // Wane")
        d.castFree("Test Discover", mana = 0)

        d.chooseHalf("Wane", offered = listOf("Wax", "Wane"))
        d.submitTargetSelection(d.player1, listOf(aura)).error shouldBe null
        d.resolveAll()
        d.getGraveyardCardNames(d.player2) shouldContain "Test Enchantment"
    }

    test("an aftermath half isn't offered outside a graveyard (CR 702.127a)") {
        val d = driver()
        d.putCreatureOnBattlefield(d.player1, "Grizzly Bears")
        d.putCardOnTopOfLibrary(d.player1, "Insult // Injury")
        d.castFree("Test Discover", mana = 0)

        withClue("Insult is the only half that can be cast from exile") { d.pendingDecision shouldBe null }
        d.resolveAll()
        d.state.pendingDecision shouldBe null
        d.getGraveyardCardNames(d.player1) shouldContain "Insult // Injury"
    }

    test("an optional spell choice doesn't offer an aftermath half from hand either") {
        val d = driver()
        d.putCreatureOnBattlefield(d.player1, "Grizzly Bears")
        val split = d.putCardInHand(d.player1, "Insult // Injury")
        d.castSpell(d.player1, d.putCardInHand(d.player1, "Test Free From Hand")).error shouldBe null
        d.resolveAll()
        d.submitCardSelection(d.player1, listOf(split)).error shouldBe null

        withClue("Insult is the only face, so no face question") { d.pendingDecision shouldBe null }
        d.resolveAll()
        d.getGraveyardCardNames(d.player1) shouldContain "Insult // Injury"
    }
})
