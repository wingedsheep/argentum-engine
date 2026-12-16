package com.wingedsheep.engine.mechanics

import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.TargetsResponse
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.ecl.cards.BogslithersEmbrace
import com.wingedsheep.mtg.sets.definitions.ddj.cards.GoblinElectromancer
import com.wingedsheep.mtg.sets.definitions.ecl.cards.CinderStrike
import com.wingedsheep.mtg.sets.definitions.ecl.cards.PyrrhicStrike
import com.wingedsheep.mtg.sets.definitions.mid.cards.EatenAlive
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.collections.shouldContainAll
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * A spell cast while an effect resolves (cascade, discover, "cast it without paying its mana cost")
 * still announces how it pays an either/or additional cost (CR 601.2b): "sacrifice a creature or
 * pay {3}{B}", "blight 1 or pay {3}", "you may blight 1". No client sent a payment, so the caster is
 * asked before anything is paid; the mana half is still owed by a free cast (CR 601.2f).
 */
class ResolutionCastCostLegTest : FunSpec({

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
    val discover = card("Test Discover") {
        manaCost = "{0}"
        typeLine = "Sorcery"
        spell { effect = Effects.Discover(6) }
    }

    // "You may cast a sorcery card from your graveyard without paying its mana cost."
    val freeFromGraveyard = card("Test Free From Graveyard") {
        manaCost = "{0}"
        typeLine = "Instant"
        spell {
            effect = Effects.Pipeline {
                castOneForFree(gather(CardSource.FromZone(Zone.GRAVEYARD, Player.You, GameObjectFilter.Sorcery)))
            }
        }
    }

    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(EatenAlive, BogslithersEmbrace, CinderStrike, PyrrhicStrike, GoblinElectromancer, cascade, discover, freeFromGraveyard))
        initMirrorMatch(deck = Deck.of("Swamp" to 40), skipMulligans = true, startingPlayer = 0)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.manaLeft(): Int = state.getEntity(player1)?.get<ManaPoolComponent>()?.total ?: 0

    fun GameTestDriver.resolveAll() {
        var guard = 0
        while (pendingDecision == null && state.stack.isNotEmpty() && guard++ < 10) bothPass()
    }

    /** Cast [name] for its {5} (or {0}), add [black] mana, and accept its "you may cast" offer. */
    fun GameTestDriver.castFree(name: String, mana: Int, black: Int) {
        val spell = putCardInHand(player1, name)
        if (mana > 0) giveColorlessMana(player1, mana)
        castSpell(player1, spell).error shouldBe null
        if (black > 0) giveMana(player1, Color.BLACK, black)
        resolveAll()
        submitYesNo(player1, true).error shouldBe null
    }

    fun GameTestDriver.chooseLeg(name: String, offered: List<String>) {
        val question = pendingDecision.shouldBeInstanceOf<ChooseOptionDecision>()
        question.options shouldContainExactly offered
        submitDecision(player1, OptionChosenResponse(question.id, question.options.indexOf(name))).error shouldBe null
    }

    test("a cascaded Eaten Alive asks for the sacrifice or the mana, and the sacrifice costs no mana") {
        val d = driver()
        val victim = d.putCreatureOnBattlefield(d.player2, "Grizzly Bears")
        val fodder = d.putCreatureOnBattlefield(d.player1, "Grizzly Bears")
        d.putCardOnTopOfLibrary(d.player1, "Eaten Alive")
        d.castFree("Test Cascade", mana = 5, black = 4)

        d.submitTargetSelection(d.player1, listOf(victim)).error shouldBe null
        d.chooseLeg("Sacrifice a creature", offered = listOf("Pay {3}{B}", "Sacrifice a creature"))
        d.resolveAll()

        d.getGraveyard(d.player1) shouldContain fodder
        d.getExile(d.player2) shouldContain victim
        d.manaLeft() shouldBe 4
    }

    test("choosing the mana half pays {3}{B} and keeps the creature") {
        val d = driver()
        val victim = d.putCreatureOnBattlefield(d.player2, "Grizzly Bears")
        val keeper = d.putCreatureOnBattlefield(d.player1, "Grizzly Bears")
        d.putCardOnTopOfLibrary(d.player1, "Eaten Alive")
        d.castFree("Test Cascade", mana = 5, black = 4)

        d.submitTargetSelection(d.player1, listOf(victim)).error shouldBe null
        d.chooseLeg("Pay {3}{B}", offered = listOf("Pay {3}{B}", "Sacrifice a creature"))
        d.resolveAll()

        (keeper in d.state.getBattlefield()) shouldBe true
        d.getExile(d.player2) shouldContain victim
        d.manaLeft() shouldBe 0
    }

    test("with two creatures the sacrifice half asks which one") {
        val d = driver()
        val victim = d.putCreatureOnBattlefield(d.player2, "Grizzly Bears")
        val first = d.putCreatureOnBattlefield(d.player1, "Grizzly Bears")
        val second = d.putCreatureOnBattlefield(d.player1, "Grizzly Bears")
        d.putCardOnTopOfLibrary(d.player1, "Eaten Alive")
        d.castFree("Test Cascade", mana = 5, black = 0)

        // No mana for the other half, so the sacrifice is the only way: no question about it.
        d.submitTargetSelection(d.player1, listOf(victim)).error shouldBe null
        d.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>().options shouldContainExactlyInAnyOrder listOf(first, second)
        d.submitCardSelection(d.player1, listOf(second)).error shouldBe null
        d.resolveAll()

        d.getGraveyard(d.player1) shouldContain second
        (first in d.state.getBattlefield()) shouldBe true
        d.getExile(d.player2) shouldContain victim
    }

    test("with no creature to sacrifice the mana half is taken without a question") {
        val d = driver()
        val victim = d.putCreatureOnBattlefield(d.player2, "Grizzly Bears")
        d.putCardOnTopOfLibrary(d.player1, "Eaten Alive")
        d.castFree("Test Cascade", mana = 5, black = 4)

        d.submitTargetSelection(d.player1, listOf(victim)).error shouldBe null
        d.resolveAll()

        d.pendingDecision shouldBe null
        d.getExile(d.player2) shouldContain victim
        d.manaLeft() shouldBe 0
    }

    test("a discovered Bogslither's Embrace can blight instead of paying {3}") {
        val d = driver()
        val victim = d.putCreatureOnBattlefield(d.player2, "Grizzly Bears")
        val mine = d.putCreatureOnBattlefield(d.player1, "Grizzly Bears")
        d.putCardOnTopOfLibrary(d.player1, "Bogslither's Embrace")
        d.castFree("Test Discover", mana = 0, black = 3)

        d.submitTargetSelection(d.player1, listOf(victim)).error shouldBe null
        d.chooseLeg("Blight 1", offered = listOf("Pay {3}", "Blight 1"))
        d.resolveAll()

        d.state.projectedState.getToughness(mine) shouldBe 1
        d.getExile(d.player2) shouldContain victim
        d.manaLeft() shouldBe 3
    }

    test("an optional blight is offered beside paying nothing, and paying it is seen by the spell") {
        val d = driver()
        val victim = d.putCreatureOnBattlefield(d.player2, "Centaur Courser")
        val mine = d.putCreatureOnBattlefield(d.player1, "Grizzly Bears")
        d.putCardOnTopOfLibrary(d.player1, "Cinder Strike")
        d.castFree("Test Discover", mana = 0, black = 0)

        d.submitTargetSelection(d.player1, listOf(victim)).error shouldBe null
        d.chooseLeg("Blight 1", offered = listOf("Pay no additional cost", "Blight 1"))
        d.resolveAll()

        d.state.projectedState.getToughness(mine) shouldBe 1
        d.state.getBattlefield() shouldNotContain victim
    }

    test("declining the optional blight deals the smaller damage") {
        val d = driver()
        val victim = d.putCreatureOnBattlefield(d.player2, "Centaur Courser")
        val mine = d.putCreatureOnBattlefield(d.player1, "Grizzly Bears")
        d.putCardOnTopOfLibrary(d.player1, "Cinder Strike")
        d.castFree("Test Discover", mana = 0, black = 0)

        d.submitTargetSelection(d.player1, listOf(victim)).error shouldBe null
        d.chooseLeg("Pay no additional cost", offered = listOf("Pay no additional cost", "Blight 1"))
        d.resolveAll()

        d.state.projectedState.getToughness(mine) shouldBe 2
        d.state.getBattlefield() shouldContain victim
    }
    test("a card an effect casts from the graveyard announces its half too") {
        val d = driver()
        val victim = d.putCreatureOnBattlefield(d.player2, "Grizzly Bears")
        val fodder = d.putCreatureOnBattlefield(d.player1, "Grizzly Bears")
        val eaten = d.putCardInGraveyard(d.player1, "Eaten Alive")
        d.giveMana(d.player1, Color.BLACK, 4)
        d.castSpell(d.player1, d.putCardInHand(d.player1, "Test Free From Graveyard")).error shouldBe null
        d.resolveAll()
        d.submitCardSelection(d.player1, listOf(eaten)).error shouldBe null

        d.submitTargetSelection(d.player1, listOf(victim)).error shouldBe null
        d.chooseLeg("Sacrifice a creature", offered = listOf("Pay {3}{B}", "Sacrifice a creature"))
        d.resolveAll()

        d.getGraveyard(d.player1) shouldContain fodder
        d.getExile(d.player2) shouldContain victim
        d.manaLeft() shouldBe 4
    }

    test("a cost reducer is counted when judging whether the mana half is payable") {
        val d = driver()
        val victim = d.putCreatureOnBattlefield(d.player2, "Grizzly Bears")
        val keeper = d.putCreatureOnBattlefield(d.player1, "Grizzly Bears")
        d.putCreatureOnBattlefield(d.player1, "Goblin Electromancer")
        d.putCardOnTopOfLibrary(d.player1, "Eaten Alive")
        // The Electromancer takes {1} off the cascade spell too. {2}{B} is all the reduced mana
        // half needs; the printed {3}{B} would be out of reach.
        d.castFree("Test Cascade", mana = 4, black = 3)

        d.submitTargetSelection(d.player1, listOf(victim)).error shouldBe null
        d.chooseLeg("Pay {3}{B}", offered = listOf("Pay {3}{B}", "Sacrifice a creature"))
        d.resolveAll()

        (keeper in d.state.getBattlefield()) shouldBe true
        d.getExile(d.player2) shouldContain victim
        d.manaLeft() shouldBe 0
    }

    test("with two creatures the blight half asks which one gets the counters") {
        val d = driver()
        val victim = d.putCreatureOnBattlefield(d.player2, "Grizzly Bears")
        val first = d.putCreatureOnBattlefield(d.player1, "Centaur Courser")
        val second = d.putCreatureOnBattlefield(d.player1, "Centaur Courser")
        d.putCardOnTopOfLibrary(d.player1, "Bogslither's Embrace")
        d.castFree("Test Discover", mana = 0, black = 0)

        // No mana for {3}: blight is the only way, so it is taken without a question.
        d.submitTargetSelection(d.player1, listOf(victim)).error shouldBe null
        d.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>().options shouldContainExactlyInAnyOrder listOf(first, second)
        d.submitCardSelection(d.player1, listOf(second)).error shouldBe null
        d.resolveAll()

        d.state.projectedState.getToughness(second) shouldBe 2
        d.state.projectedState.getToughness(first) shouldBe 3
        d.getExile(d.player2) shouldContain victim
    }

    test("a discovered Pyrrhic Strike that announces its blight chooses both modes") {
        val d = driver()
        val enchantment = d.putPermanentOnBattlefield(d.player2, "Test Enchantment")
        val courser = d.putCreatureOnBattlefield(d.player2, "Centaur Courser")
        val mine = d.putCreatureOnBattlefield(d.player1, "Centaur Courser")
        d.putCardOnTopOfLibrary(d.player1, "Pyrrhic Strike")
        d.castFree("Test Discover", mana = 0, black = 0)

        d.chooseLeg("Blight 2", offered = listOf("Pay no additional cost", "Blight 2"))
        repeat(2) {
            val modes = d.pendingDecision.shouldBeInstanceOf<ChooseOptionDecision>()
            modes.options shouldNotContain "Done"
            d.submitDecision(d.player1, OptionChosenResponse(modes.id, 0)).error shouldBe null
        }
        var guard = 0
        while (guard++ < 5) {
            val decision = d.pendingDecision as? ChooseTargetsDecision ?: break
            val req = decision.targetRequirements.first()
            val pick = listOf(enchantment, courser).first { it in decision.legalTargets[req.index].orEmpty() }
            d.submitDecision(d.player1, TargetsResponse(decision.id, mapOf(req.index to listOf(pick)))).error shouldBe null
        }
        d.resolveAll()

        d.state.projectedState.getToughness(mine) shouldBe 1
        d.getGraveyard(d.player2) shouldContainAll listOf(enchantment, courser)
    }
})
