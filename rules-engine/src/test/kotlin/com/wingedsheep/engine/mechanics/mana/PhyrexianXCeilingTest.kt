package com.wingedsheep.engine.mechanics.mana

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.ChooseNumberDecision
import com.wingedsheep.engine.core.CycleCard
import com.wingedsheep.engine.core.PaymentStrategy
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.PayLifeForColoredMana
import com.wingedsheep.sdk.scripting.PlayersCantPayLifeForCosts
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * The X ceiling of a cost with Phyrexian pips: each pip may be paid with 2 life instead of mana
 * (CR 107.4f), which leaves one more mana for {X}, as long as the player has the life (CR 119.4).
 */
class PhyrexianXCeilingTest : FunSpec({
    val spell = card("Phyrexian X Sorcery") {
        manaCost = "{X}{B/P}"; typeLine = "Sorcery"
        spell { effect = Effects.DrawCards(1) }
    }
    val twoPips = card("Two Pip X Sorcery") {
        manaCost = "{X}{B/P}{R/P}"; typeLine = "Sorcery"
        spell { effect = Effects.DrawCards(1) }
    }
    val plain = card("Black X Sorcery") {
        manaCost = "{X}{B}"; typeLine = "Sorcery"
        spell { effect = Effects.DrawCards(1) }
    }
    val doubleX = card("Double X Sorcery") {
        manaCost = "{X}{X}{B/P}"; typeLine = "Sorcery"
        spell { effect = Effects.DrawCards(1) }
    }
    val abilitySource = card("Phyrexian X Engine") {
        manaCost = "{1}"; typeLine = "Artifact"
        activatedAbility { cost = Costs.Mana("{X}{B/P}"); effect = Effects.GainLife(1) }
    }
    val lifeForBlack = card("Life For Black") {
        manaCost = "{1}"; typeLine = "Artifact"
        staticAbility { ability = PayLifeForColoredMana(Color.BLACK) }
    }
    val lifeLock = card("Life Cost Lock") {
        manaCost = "{3}"; typeLine = "Artifact"
        staticAbility { ability = PlayersCantPayLifeForCosts(excludeManaAbilities = true) }
    }
    val cycler = card("X Cycler") {
        manaCost = "{5}"; typeLine = "Sorcery"
        spell { effect = Effects.DrawCards(1) }
        keywordAbility(KeywordAbility.cycling("{X}{B/P}"))
    }

    val harmonized = card("Harmonized X Sorcery") {
        manaCost = "{X}{B}"; typeLine = "Sorcery"
        spell { effect = Effects.DrawCards(1) }
        keywordAbility(KeywordAbility.harmonize("{X}{B/P}"))
    }

    fun setup(land: String = "Forest", lands: Int = 3, life: Int = 20) = GameTestDriver().apply {
        registerCards(TestCards.all)
        registerCards(listOf(spell, twoPips, plain, doubleX, abilitySource, lifeForBlack, lifeLock, cycler, harmonized))
        initMirrorMatch(Deck.of("Forest" to 40), skipMulligans = true, startingPlayer = 0)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
        setLifeTotal(player1, life)
        repeat(lands) { putPermanentOnBattlefield(player1, land) }
    }
    fun GameTestDriver.ceiling(cardId: EntityId): Int? =
        legalActions(player1).single { (it.action as? CastSpell)?.cardId == cardId }.maxAffordableX
    fun GameTestDriver.ceilingOf(name: String): Int? = ceiling(putCardInHand(player1, name))

    test("every land can pay X when life pays the pip, and the cast takes 2 life") {
        val d = setup()
        val id = d.putCardInHand(d.player1, spell.name)
        d.ceiling(id) shouldBe 3
        d.submit(CastSpell(d.player1, id, xValue = 3, paymentStrategy = PaymentStrategy.AutoPay)).error shouldBe null
        d.getLifeTotal(d.player1) shouldBe 18
    }
    test("a pip the lands could make is paid with life only when X needs its mana") {
        val full = setup(land = "Swamp")
        val a = full.putCardInHand(full.player1, spell.name)
        full.ceiling(a) shouldBe 3
        full.submit(CastSpell(full.player1, a, xValue = 3, paymentStrategy = PaymentStrategy.AutoPay)).error shouldBe null
        full.getLifeTotal(full.player1) shouldBe 18

        val spare = setup(land = "Swamp")
        val b = spare.putCardInHand(spare.player1, spell.name)
        spare.submit(CastSpell(spare.player1, b, xValue = 2, paymentStrategy = PaymentStrategy.AutoPay)).error shouldBe null
        spare.getLifeTotal(spare.player1) shouldBe 20
    }
    test("an X past the ceiling is refused") {
        val d = setup()
        val id = d.putCardInHand(d.player1, spell.name)
        d.submitExpectFailure(CastSpell(d.player1, id, xValue = 4, paymentStrategy = PaymentStrategy.AutoPay)).error shouldNotBe null
    }
    test("a player without 2 life keeps the pip's mana") {
        setup(land = "Swamp", life = 1).ceilingOf(spell.name) shouldBe 2
    }
    test("exactly 2 life pays one pip, and 3 life pays only one of two") {
        setup(land = "Swamp", life = 2).ceilingOf(spell.name) shouldBe 3
        setup(land = "Swamp", life = 3).ceilingOf(twoPips.name) shouldBe 2
        setup(land = "Swamp", life = 4).ceilingOf(twoPips.name) shouldBe 3
    }
    test("a player who can't pay life for costs gets no credit") {
        val d = setup(land = "Swamp")
        d.putPermanentOnBattlefield(d.player2, lifeLock.name)
        d.ceilingOf(spell.name) shouldBe 2
    }
    test("an ordinary coloured pip gets no credit, unless a permanent lets life pay it") {
        setup(land = "Swamp").ceilingOf(plain.name) shouldBe 2
        val d = setup(land = "Swamp")
        d.putPermanentOnBattlefield(d.player1, lifeForBlack.name)
        d.ceilingOf(plain.name) shouldBe 3
    }
    test("the freed mana is still charged once per X symbol") {
        setup(lands = 4).ceilingOf(doubleX.name) shouldBe 2
        setup(lands = 5).ceilingOf(doubleX.name) shouldBe 2
    }
    test("an activated ability: the offer, the engine's own X question and the payment agree") {
        val d = setup()
        val source = d.putPermanentOnBattlefield(d.player1, abilitySource.name)
        val offer = d.legalActions(d.player1).single { (it.action as? ActivateAbility)?.sourceId == source }
        offer.maxAffordableX shouldBe 3
        val action = offer.action as ActivateAbility

        d.submit(action.copy(xValue = null))
        (d.state.pendingDecision as ChooseNumberDecision).maxValue shouldBe 3
    }
    test("an activated ability pays the pip with life when X takes every land") {
        val d = setup()
        val source = d.putPermanentOnBattlefield(d.player1, abilitySource.name)
        val action = d.legalActions(d.player1).map { it.action }.single { (it as? ActivateAbility)?.sourceId == source }
        d.submit((action as ActivateAbility).copy(xValue = 3)).error shouldBe null
        d.getLifeTotal(d.player1) shouldBe 18
    }
    test("a harmonize cost's X credits the pip, and the cast takes 2 life") {
        val d = setup()
        val id = d.putCardInGraveyard(d.player1, harmonized.name)
        val offer = d.legalActions(d.player1).single { (it.action as? CastSpell)?.cardId == id }
        offer.maxAffordableX shouldBe 3
        d.submit((offer.action as CastSpell).copy(xValue = 3)).error shouldBe null
        d.getLifeTotal(d.player1) shouldBe 18
    }
    test("a payment that doesn't take life for its pips keeps the mana ceiling") {
        val d = setup(land = "Swamp")
        val id = d.putCardInHand(d.player1, cycler.name)
        d.legalActions(d.player1).single { (it.action as? CycleCard)?.cardId == id }.maxAffordableX shouldBe 2
    }
})
