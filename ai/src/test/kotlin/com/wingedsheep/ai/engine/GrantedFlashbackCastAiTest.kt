package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.CardIntent
import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.SynergyAxes
import com.wingedsheep.ai.engine.knowledge.SynergyAxis
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.GameAction
import com.wingedsheep.engine.core.PassPriority
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.jud.cards.ShamansTrance
import com.wingedsheep.mtg.sets.definitions.ody.cards.Firebolt
import com.wingedsheep.mtg.sets.definitions.pip.cards.DesdemonaFreedomsEdge
import com.wingedsheep.mtg.sets.definitions.sos.cards.Flashback
import com.wingedsheep.mtg.sets.definitions.tdm.cards.SongcrafterMage
import com.wingedsheep.mtg.sets.definitions.tsp.cards.DralnuLichLord
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.model.Deck
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.doubles.shouldBeGreaterThan
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * "Target instant or sorcery card in your graveyard gains flashback until end of turn" (Dralnu,
 * Lich Lord's {T}, the SOS instant Flashback) is spent on the cast it makes legal: the grant alone
 * changes nothing the board evaluator scores, so the line is worth what casting the granted card
 * right after is worth ([Strategist]'s granted-cast follow-ups). Where that cast is legal and
 * affordable the AI grants and then casts; where the granted card can't be cast before the grant
 * ends (a sorcery on the opponent's turn) the grant buys nothing and the AI keeps its card.
 */
class GrantedFlashbackCastAiTest : FunSpec({

    fun driver(): GameTestDriver = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(DralnuLichLord, Flashback))
        initMirrorMatch(Deck.of("Mountain" to 40), skipMulligans = true, startingPlayer = 0)
    }

    fun GameTestDriver.name(action: GameAction): String? = when (action) {
        is CastSpell -> state.getEntity(action.cardId)?.get<CardComponent>()?.name
        is ActivateAbility -> state.getEntity(action.sourceId)?.get<CardComponent>()?.name
        else -> null
    }

    test("Dralnu grants flashback to Lightning Bolt, not Divination beside it, and the AI then casts it for lethal") {
        val d = driver().apply { passPriorityUntil(Step.PRECOMBAT_MAIN) }
        val dralnu = d.putCreatureOnBattlefield(d.player1, "Dralnu, Lich Lord")
        d.removeSummoningSickness(dralnu)
        d.putPermanentOnBattlefield(d.player1, "Mountain")
        d.putCardInGraveyard(d.player1, "Divination")
        val bolt = d.putCardInGraveyard(d.player1, "Lightning Bolt")
        d.setLifeTotal(d.player2, 3)

        val ai = AIPlayer.create(d.cardRegistry, d.player1, AiProfile.LIVE)
        val grant = ai.chooseAction(d.state)
        withClue("chose $grant") {
            d.name(grant) shouldBe "Dralnu, Lich Lord"
            (grant as ActivateAbility).targets.single().shouldBeInstanceOf<ChosenTarget.Card>().cardId shouldBe bolt
        }
        d.submitSuccess(grant)
        d.bothPass()

        val cast = ai.chooseAction(d.state)
        withClue("chose $cast") { (cast as? CastSpell)?.cardId shouldBe bolt }
        d.submitSuccess(cast)
        d.bothPass()
        d.getLifeTotal(d.player2) shouldBe 0
    }

    test("the AI casts Flashback on Lightning Bolt when the bolt it makes castable is lethal") {
        val d = driver().apply { passPriorityUntil(Step.PRECOMBAT_MAIN) }
        repeat(2) { d.putPermanentOnBattlefield(d.player1, "Mountain") }
        d.putCardInHand(d.player1, "Flashback")
        d.putCardInGraveyard(d.player1, "Lightning Bolt")
        d.setLifeTotal(d.player2, 3)

        val action = AIPlayer.create(d.cardRegistry, d.player1, AiProfile.LIVE).chooseAction(d.state)
        withClue("chose $action") { d.name(action) shouldBe "Flashback" }
    }

    test("on the opponent's turn the AI keeps Flashback when the only card it could grant is a sorcery") {
        val d = driver().apply { passPriorityUntil(Step.END, activePlayer = player2) }
        repeat(4) { d.putPermanentOnBattlefield(d.player1, "Mountain") }
        d.putCardInHand(d.player1, "Flashback")
        d.putCardInGraveyard(d.player1, "Divination")
        d.passPriority(d.player2)

        val action = AIPlayer.create(d.cardRegistry, d.player1, AiProfile.LIVE).chooseAction(d.state)
        withClue("chose $action") { action.shouldBeInstanceOf<PassPriority>() }
    }

    test("the audit knows when to spend a granted flashback, harmonize or escape, and what each grant is for") {
        val registry = GameTestDriver().apply {
            registerCards(TestCards.all + listOf(DralnuLichLord, Flashback, SongcrafterMage, DesdemonaFreedomsEdge))
        }.cardRegistry
        for (name in listOf("Dralnu, Lich Lord", "Flashback", "Songcrafter Mage", "Desdemona, Freedom's Edge")) {
            val card = registry.requireCard(name)
            val reading = AiReadingAudit.read(card)
            withClue("$name: $reading") { reading.flags shouldBe emptyList() }
            CardIntentAnalyzer.analyze(card).tags shouldContain IntentTag.RECURSION
        }
    }

    test("the AI opens another graveyard for a lethal flashback and casts it") {
        val d = GameTestDriver().apply {
            registerCards(TestCards.all + listOf(ShamansTrance, Firebolt))
            initMirrorMatch(Deck.of("Divination" to 40), skipMulligans = true, startingPlayer = 0)
            passPriorityUntil(Step.PRECOMBAT_MAIN)
        }
        repeat(8) { d.putPermanentOnBattlefield(d.player1, "Mountain") }
        val access = d.putCardInHand(d.player1, ShamansTrance.name)
        val burn = d.putCardInGraveyard(d.player2, Firebolt.name)
        d.setLifeTotal(d.player2, 2)
        val ai = AIPlayer.create(d.cardRegistry, d.player1, AiProfile.LIVE)
        val grant = ai.chooseAction(d.state)
        (grant as? CastSpell)?.cardId shouldBe access
        d.submitSuccess(grant)
        d.bothPass()
        val cast = ai.chooseAction(d.state)
        (cast as? CastSpell)?.cardId shouldBe burn
        d.submitSuccess(cast)
        d.bothPass()
        d.getLifeTotal(d.player2) shouldBe 0
    }

    test("using other graveyards reads as recursion and denial without rewarding self-mill") {
        val card = ShamansTrance
        val tags = CardIntentAnalyzer.analyze(card).tags
        tags shouldContain IntentTag.RECURSION
        tags shouldContain IntentTag.GRAVEYARD_HATE
        SynergyAxes.of(card).rewards shouldNotContain SynergyAxis.GRAVEYARD
        AiReadingAudit.read(card).flags shouldBe emptyList()
        val blank = card.copy(name = "Blank graveyard spell", script = card.script.copy(spellEffect = Effects.Nothing))
        LimitedCardRater.heuristicRate(card) shouldBeGreaterThan LimitedCardRater.heuristicRate(blank)
    }

    test("Dralnu's repeatable flashback grant is priced in play like the trigger twin's recursion") {
        val dralnu = CardIntentAnalyzer.analyze(DralnuLichLord)
        dralnu.staticPriorValue shouldBe CardIntent.UNKNOWN.staticPriorValue + 1.0
    }
})
