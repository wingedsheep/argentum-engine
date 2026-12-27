package com.wingedsheep.gameserver.scenario

import com.wingedsheep.engine.core.CardsRevealedEvent
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.KeepHand
import com.wingedsheep.engine.core.TakeMulligan
import com.wingedsheep.engine.core.TurnFaceUp
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.view.ClientStateTransformer
import com.wingedsheep.mtg.sets.MtgSetCatalog
import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.CardEntry
import com.wingedsheep.sdk.model.ConspiracyChoice
import com.wingedsheep.sdk.model.DraftAbility
import com.wingedsheep.sdk.model.DraftNotes
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.DraftSetup
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/** Use the printed cards so command-zone behavior and the Limited setup contract are tested together. */
class ConspiracyGameTest : FunSpec({
    val pool by lazy {
        val names = setOf("Forest", "Island", "Grizzly Bears", "Llanowar Elves", "Divination", "Giant Growth", "Arcane Savant", "Serum Powder")
        MtgSetCatalog.all.flatMap { it.cards + it.basicLands }.filter { it.script.conspiracy != null || it.name in names }
    }

    fun game(vararg choices: ConspiracyChoice, mulligans: Boolean = false, start: Int = 0) = GameTestDriver().apply {
        registerCards(pool)
        val deck = Deck(List(40) { "Grizzly Bears" })
        initGame(deck, deck, skipMulligans = !mulligans, startingPlayer = start, draftSetup = DraftSetup(choices.toList()))
        if (!mulligans) passPriorityUntil(Step.PRECOMBAT_MAIN)
    }
    fun agenda(card: String, name: String = "Grizzly Bears") = ConspiracyChoice(card, listOf(name))
    fun GameTestDriver.reveal() {
        state.getZone(player1, Zone.COMMAND).forEach { id ->
            if (state.getEntity(id)?.has<com.wingedsheep.engine.state.components.identity.FaceDownComponent>() == true) {
                submitSuccess(TurnFaceUp(player1, id))
            }
        }
    }

    test("CR 702.106 — only the owner can see or turn up a hidden agenda, and the grant starts at reveal") {
        val driver = game(agenda("Immediate Action"))
        with(driver) {
            val id = state.getZone(player1, Zone.COMMAND).single()
            val bears = putCreatureOnBattlefield(player1, "Grizzly Bears")
            val view = ClientStateTransformer(cardRegistry, predicateEvaluator = services.predicateEvaluator)
            view.transform(state, player1).cards.getValue(id).chosenCardName shouldBe "Grizzly Bears"
            val hidden = view.transform(state, player2).cards.getValue(id)
            hidden.chosenCardName shouldBe null
            hidden.isFaceDown shouldBe true
            hidden.imageUri shouldBe null
            view.transform(state, player1, isSpectator = true).cards.getValue(id).chosenCardName shouldBe null
            state.projectedState.hasKeyword(bears, Keyword.HASTE) shouldBe false
            legalActions(player1).any { it.action == TurnFaceUp(player1, id) } shouldBe true
            submitExpectFailure(TurnFaceUp(player2, id))
            reveal()
            state.stack.size shouldBe 0
            state.projectedState.hasKeyword(bears, Keyword.HASTE) shouldBe true
            view.transform(state, player2).cards.getValue(id).chosenCardName shouldBe "Grizzly Bears"
            submitExpectFailure(TurnFaceUp(player1, id))
        }
    }

    test("CR 103.1c — Power Play supersedes the starting seat") {
        game(ConspiracyChoice("Power Play"), start = 1).run { activePlayer shouldBe player1 }
    }

    test("Backup Plan hands are disjoint and only the selected seven remain before play") {
        val plan = ConspiracyChoice("Backup Plan")
        game(plan, plan, mulligans = true).run {
            val hands = getHand(player1)
            hands.toSet().size shouldBe 21
            submitExpectFailure(KeepHand(player1, 3))
            submitSuccess(KeepHand(player1, 1))
            getHand(player1) shouldBe hands.subList(7, 14)
            state.getZone(player1, Zone.LIBRARY).size shouldBe 33
        }
    }

    test("Sovereign's Realm also sets the London mulligan redraw size") {
        game(ConspiracyChoice("Sovereign's Realm"), mulligans = true).run {
            getHandSize(player1) shouldBe 5
            submitSuccess(TakeMulligan(player1))
            getHandSize(player1) shouldBe 5
        }
    }

    test("Brago's Favor discounts a named spell and Muzzio's Preparations modifies its entry") {
        game(agenda("Brago's Favor"), agenda("Muzzio's Preparations")).run {
            giveMana(player1, Color.GREEN)
            val id = getHand(player1).first()
            submitExpectFailure(CastSpell(player1, id))
            reveal()
            castSpell(player1, id).error shouldBe null
            bothPass()
            state.getEntity(id)?.get<CountersComponent>()?.getCount(CounterType.PLUS_ONE_PLUS_ONE) shouldBe 1
        }
    }

    test("Hymn of the Wilds locks nonpermanent spells and discounts just the first creature") {
        game(ConspiracyChoice("Hymn of the Wilds")).run {
            val first = getHand(player1).first()
            giveMana(player1, Color.GREEN, 2)
            castSpell(player1, first).error shouldBe null
            bothPass()
            // One mana remains. A second Bear needs two.
            submitExpectFailure(CastSpell(player1, getHand(player1).first()))
            giveMana(player1, Color.BLUE, 3)
            val spell = putCardInHand(player1, "Divination")
            submitExpectFailure(CastSpell(player1, spell))
            legalActions(player1).any { (it.action as? CastSpell)?.cardId == spell } shouldBe false
            findPermanent(player1, "Grizzly Bears") shouldBe first
        }
    }

    for (choice in listOf(agenda("Unexpected Potential"), ConspiracyChoice("Emissary's Ploy", manaValue = 2))) {
        test("${choice.card} permits off-color mana on the chosen spell") {
            game(choice).run {
                reveal()
                repeat(2) { putLandOnBattlefield(player1, "Island") }
                castSpell(player1, getHand(player1).first()).error shouldBe null
            }
        }
    }

    test("Pregame exiles reveal their source without leaking a face-down removal or library identity") {
        GameTestDriver().run {
            registerCards(pool)
            val deck = Deck(
                cards = List(39) { "Grizzly Bears" } + "Arcane Savant",
                sideboard = listOf(CardEntry("Divination"))
            )
            val setup = DraftSetup(
                exiled = mapOf(DraftAbility.ARCANE_SAVANT to listOf("Divination")),
                notes = DraftNotes(removed = mapOf(DraftAbility.COGWORK_GRINDER to listOf("Llanowar Elves")))
            )
            initGame(deck, deck, draftSetup = setup)
            val announcement = events.filterIsInstance<CardsRevealedEvent>().single()
            announcement.cardNames shouldBe listOf("Arcane Savant")
            announcement.cardIds.size shouldBe 0
            val view = ClientStateTransformer(cardRegistry, predicateEvaluator = services.predicateEvaluator)
            val public = view.transform(state, player2)
            val notes = public.players.single { it.playerId == player1 }.draftNotes.joinToString()
            notes.contains("Arcane Savant") shouldBe true
            notes.contains("Llanowar Elves") shouldBe false
            notes.contains("1 removed face down") shouldBe true
            public.cards.getValue(state.getZone(player1, Zone.EXILE).single()).name shouldBe "Divination"
        }
    }

    test("Serum Powder exiles only the chosen Backup Plan hand and the next decision has one hand") {
        GameTestDriver().run {
            registerCards(pool)
            val deck = Deck(List(40) { "Serum Powder" })
            val setup = DraftSetup(listOf(ConspiracyChoice("Backup Plan")))
            initGame(deck, deck, skipMulligans = false, draftSetup = setup)
            val hands = getHand(player1)
            submitSuccess(TakeMulligan(player1, exileAndRedraw = true, handIndex = 1))
            state.getZone(player1, Zone.EXILE).toSet() shouldBe hands.drop(7).toSet()
            getHandSize(player1) shouldBe 7
            submitExpectFailure(KeepHand(player1, 1))
        }
    }

    test("Weight Advantage projects from the command zone") {
        game(ConspiracyChoice("Weight Advantage")).run {
            val id = putCreatureOnBattlefield(player1, "Grizzly Bears")
            state.projectedState.hasKeyword(id, AbilityFlag.ASSIGNS_COMBAT_DAMAGE_AS_TOUGHNESS) shouldBe true
        }
    }

    for (card in listOf("Double Stroke", "Iterative Analysis")) {
        test("$card triggers on casting the named spell only after the agenda is turned up") {
            game(agenda(card, "Divination")).run {
                reveal()
                val spell = putCardInHand(player1, "Divination")
                giveMana(player1, Color.BLUE, 3)
                castSpell(player1, spell).error shouldBe null
                state.stack.size shouldBe 2
            }
        }
    }

    test("Secret Summoning triggers when a named creature enters") {
        game(agenda("Secret Summoning")).run {
            reveal()
            giveMana(player1, Color.GREEN, 2)
            castSpell(player1, getHand(player1).first()).error shouldBe null
            bothPass()
            state.stack.size shouldBe 1
        }
    }

    test("Secrets of Paradise grants its named creatures a mana ability visible to the payment solver") {
        game(agenda("Secrets of Paradise")).run {
            val bears = putCreatureOnBattlefield(player1, "Grizzly Bears")
            removeSummoningSickness(bears)
            val cost = com.wingedsheep.sdk.core.ManaCost.parse("{U}")
            services.manaSolver.canPay(state, player1, cost) shouldBe false
            reveal()
            services.manaSolver.canPay(state, player1, cost) shouldBe true
        }
    }

    test("Echoing Boon sees a matching target when the spell is cast") {
        game(agenda("Echoing Boon")).run {
            val bears = putCreatureOnBattlefield(player1, "Grizzly Bears")
            reveal()
            giveMana(player1, Color.GREEN)
            castSpell(player1, putCardInHand(player1, "Giant Growth"), listOf(bears)).error shouldBe null
            state.stack.size shouldBe 2
        }
    }

    test("Natural Unity grants a beginning of combat trigger to the named creature") {
        game(agenda("Natural Unity")).run {
            putCreatureOnBattlefield(player1, "Grizzly Bears")
            reveal()
            giveMana(player1, Color.GREEN)
            passPriorityUntil(Step.BEGIN_COMBAT)
            state.stack.size shouldBe 1
        }
    }

    test("Adriana's Valor watches a named attacker") {
        game(agenda("Adriana's Valor")).run {
            val id = putCreatureOnBattlefield(player1, "Grizzly Bears")
            removeSummoningSickness(id)
            reveal()
            passPriorityUntil(Step.DECLARE_ATTACKERS)
            giveMana(player1, Color.WHITE)
            declareAttackers(player1, listOf(id), player2).error shouldBe null
            state.stack.size shouldBe 1
        }
    }

    test("Summoner's Bond pairs two names in either direction") {
        val pair = listOf("Grizzly Bears", "Llanowar Elves")
        for (name in pair) game(ConspiracyChoice("Summoner's Bond", pair)).run {
            reveal()
            giveMana(player1, Color.GREEN, 2)
            putCardOnTopOfLibrary(player1, pair.single { it != name })
            castSpell(player1, putCardInHand(player1, name)).error shouldBe null
            state.stack.size shouldBe 2
        }
    }

    test("Worldknit supplies all colors only if the entire drafted pool was used") {
        for (all in listOf(false, true)) GameTestDriver().run {
            registerCards(pool)
            val deck = Deck(List(40) { "Grizzly Bears" })
            val draft = DraftSetup(listOf(ConspiracyChoice("Worldknit")), entirePool = all)
            initGame(deck, deck, draftSetup = draft)
            passPriorityUntil(Step.PRECOMBAT_MAIN)
            putLandOnBattlefield(player1, "Forest")
            services.manaSolver.canPay(state, player1, com.wingedsheep.sdk.core.ManaCost.parse("{B}")) shouldBe all
        }
    }

    test("Hold the Perimeter gives each controller their own token at that player's first upkeep") {
        game(ConspiracyChoice("Hold the Perimeter")).run {
            fun tokens() = state.getBattlefield().map { getCardName(it) }
            tokens().size shouldBe 1
            tokens().single()?.contains("Soldier") shouldBe true
            passPriorityUntil(Step.PRECOMBAT_MAIN, player2)
            val goblin = state.getBattlefield().single { getCardName(it)?.contains("Goblin") == true }
            state.projectedState.getController(goblin) shouldBe player2
            passPriorityUntil(Step.PRECOMBAT_MAIN, player1)
            tokens().size shouldBe 2
        }
    }

    test("Incendiary Dissent adds an activated ability to creatures of the chosen name") {
        game(agenda("Incendiary Dissent")).run {
            val id = putCreatureOnBattlefield(player1, "Grizzly Bears")
            giveMana(player1, Color.RED)
            reveal()
            legalActions(player1).any {
                (it.action as? com.wingedsheep.engine.core.ActivateAbility)?.sourceId == id
            } shouldBe true
        }
    }

    test("Sentinel Dispatch triggers on the first upkeep only") {
        game(ConspiracyChoice("Sentinel Dispatch")).run {
            fun constructs() = state.getBattlefield().count { state.getEntity(it)?.get<CardComponent>()?.name?.contains("Construct") == true }
            constructs() shouldBe 1
            passPriorityUntil(Step.PRECOMBAT_MAIN, player2)
            constructs() shouldBe 1
        }
    }
})
