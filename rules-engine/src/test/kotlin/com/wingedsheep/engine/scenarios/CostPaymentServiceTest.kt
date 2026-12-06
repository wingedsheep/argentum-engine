package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.DecisionContext
import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.Suspension
import com.wingedsheep.engine.core.CardsRevealedEvent
import com.wingedsheep.engine.core.EngineServices
import com.wingedsheep.engine.core.CardsSelectedResponse
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.core.YesNoResponse
import com.wingedsheep.engine.mechanics.cost.CostPaymentContext
import com.wingedsheep.engine.mechanics.cost.CostPaymentService
import com.wingedsheep.engine.mechanics.cost.PaymentResult
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.LifeTotalComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.scripting.costs.CostAtom
import com.wingedsheep.sdk.scripting.costs.PayCost
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.nulls.shouldNotBeNull
import com.wingedsheep.engine.core.ManaSourcesSelectedResponse
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Phase 1 of the PayCost-payment unification (see backlog/paycost-payment-unification.md):
 * the shared [CostPaymentService] that owns affordability + payment for all ten [PayCost] variants.
 *
 * The service is not yet wired into any consumer, so these tests drive it directly: build a board,
 * call [CostPaymentService.canAfford] / [CostPaymentService.pay], then submit the decision through the
 * real [com.wingedsheep.engine.core.ActionProcessor] so the [com.wingedsheep.engine.core.CostPaymentContinuation]
 * resumes exactly as it will in production.
 */
class CostPaymentServiceTest : ScenarioTestBase() {

    private fun bfCardByName(state: GameState, playerId: EntityId, name: String): EntityId =
        state.getBattlefield(playerId).first { state.getEntity(it)?.get<CardComponent>()?.name == name }

    init {

        // -----------------------------------------------------------------------------------------
        // Mana
        // -----------------------------------------------------------------------------------------

        test("Mana: canAfford follows available mana; paying taps a source") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Test Goblin Scout") // the cost's source ({R} creature)
                .withLandsOnBattlefield(1, "Forest", 1)
                .build()
            val service = CostPaymentService(EngineServices(cardRegistry))
            val source = bfCardByName(game.state, game.player1Id, "Test Goblin Scout")
            val forest = bfCardByName(game.state, game.player1Id, "Forest")

            service.canAfford(game.state, game.player1Id, Costs.pay.Mana(ManaCost.parse("{G}")), source).shouldBeTrue()
            service.canAfford(game.state, game.player1Id, Costs.pay.Mana(ManaCost.parse("{U}")), source).shouldBeFalse()

            val pending = service.pay(game.state, game.player1Id, Costs.pay.Mana(ManaCost.parse("{G}")), source)
            pending.shouldBeInstanceOf<PaymentResult.Pending>()
            game.state = pending.state
            game.submitDecision(YesNoResponse(pending.pendingDecision.id, true))

            // Agreeing to a mana cost now opens the source window (CR 605.3a) instead of handing
            // the cost straight to the auto-tap solver. Auto-pay picks the Forest.
            val sources = game.state.pendingDecision.shouldBeInstanceOf<SelectManaSourcesDecision>()
            sources.availableSources.map { it.entityId } shouldBe listOf(forest)
            game.submitDecision(ManaSourcesSelectedResponse(sources.id, autoPay = true))

            game.state.getEntity(forest)!!.has<TappedComponent>().shouldBeTrue()
        }

        test("Mana: a Treasure auto-pay refuses can still be picked by hand in the source window") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Test Goblin Scout")
                .withCardOnBattlefield(1, "Treasure")
                .build()
            val service = CostPaymentService(EngineServices(cardRegistry))
            val source = bfCardByName(game.state, game.player1Id, "Test Goblin Scout")
            val treasure = bfCardByName(game.state, game.player1Id, "Treasure")

            // The solver won't auto-tap a Treasure (paying its sacrifice sub-cost silently isn't
            // something auto-pay may do), but the cost is affordable and the window offers it.
            service.canAfford(game.state, game.player1Id, Costs.pay.Mana(ManaCost.parse("{G}")), source).shouldBeTrue()

            val pending = service.pay(game.state, game.player1Id, Costs.pay.Mana(ManaCost.parse("{G}")), source)
                as PaymentResult.Pending
            game.state = pending.state
            game.submitDecision(YesNoResponse(pending.pendingDecision.id, true))

            val window = game.state.pendingDecision.shouldBeInstanceOf<SelectManaSourcesDecision>()
            window.availableSources.single().requiresSacrifice.shouldBeTrue()
            window.autoPaySuggestion.shouldBeEmpty()

            game.submitDecision(
                ManaSourcesSelectedResponse(window.id, selectedSources = listOf(treasure))
            )

            // Sacrificed for the mana, and the cost is paid.
            game.state.getBattlefield(game.player1Id) shouldNotContain treasure
            game.state.getZone(ZoneKey(game.player1Id, Zone.GRAVEYARD)) shouldContain treasure
        }

        test("Mana: declining leaves the source untapped and runs onDeclined") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Test Goblin Scout")
                .withLandsOnBattlefield(1, "Forest", 1)
                .withCardInLibrary(1, "Forest")
                .build()
            val service = CostPaymentService(EngineServices(cardRegistry))
            val source = bfCardByName(game.state, game.player1Id, "Test Goblin Scout")
            val forest = bfCardByName(game.state, game.player1Id, "Forest")

            val pending = service.pay(
                game.state, game.player1Id, Costs.pay.Mana(ManaCost.parse("{G}")), source,
                CostPaymentContext(onDeclined = Effects.DrawCards(1))
            ) as PaymentResult.Pending
            game.state = pending.state
            game.submitDecision(YesNoResponse(pending.pendingDecision.id, false))

            game.state.getEntity(forest)!!.has<TappedComponent>().shouldBeFalse()
            game.state.getHand(game.player1Id).size shouldBe 1 // drew from onDeclined
        }

        // -----------------------------------------------------------------------------------------
        // OwnManaCost
        // -----------------------------------------------------------------------------------------

        test("OwnManaCost: resolves to the source's printed cost and pays it") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Test Goblin Scout") // printed cost {R}
                .withLandsOnBattlefield(1, "Mountain", 1)
                .build()
            val service = CostPaymentService(EngineServices(cardRegistry))
            val source = bfCardByName(game.state, game.player1Id, "Test Goblin Scout")
            val mountain = bfCardByName(game.state, game.player1Id, "Mountain")

            service.canAfford(game.state, game.player1Id, PayCost.OwnManaCost, source).shouldBeTrue()

            val pending = service.pay(game.state, game.player1Id, PayCost.OwnManaCost, source) as PaymentResult.Pending
            game.state = pending.state
            game.submitDecision(YesNoResponse(pending.pendingDecision.id, true))
            game.submitDecision(
                ManaSourcesSelectedResponse(game.state.pendingDecision!!.id, autoPay = true)
            )

            game.state.getEntity(mountain)!!.has<TappedComponent>().shouldBeTrue()
        }

        test("OwnManaCost: unaffordable without the right mana") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Test Goblin Scout")
                .build()
            val service = CostPaymentService(EngineServices(cardRegistry))
            val source = bfCardByName(game.state, game.player1Id, "Test Goblin Scout")

            service.canAfford(game.state, game.player1Id, PayCost.OwnManaCost, source).shouldBeFalse()
            service.pay(game.state, game.player1Id, PayCost.OwnManaCost, source)
                .shouldBeInstanceOf<PaymentResult.Unaffordable>()
        }

        // -----------------------------------------------------------------------------------------
        // PayLife (CR 119.4)
        // -----------------------------------------------------------------------------------------

        test("PayLife: canAfford uses CR 119.4 (life >= amount); paying deducts life") {
            val game = scenario().withPlayers().withLifeTotal(1, 5)
                .withCardOnBattlefield(1, "Test Goblin Scout")
                .build()
            val service = CostPaymentService(EngineServices(cardRegistry))
            val source = bfCardByName(game.state, game.player1Id, "Test Goblin Scout")

            service.canAfford(game.state, game.player1Id, Costs.pay.PayLife(5), source).shouldBeTrue() // exactly enough
            service.canAfford(game.state, game.player1Id, Costs.pay.PayLife(6), source).shouldBeFalse()

            val pending = service.pay(game.state, game.player1Id, Costs.pay.PayLife(3), source) as PaymentResult.Pending
            game.state = pending.state
            game.submitDecision(YesNoResponse(pending.pendingDecision.id, true))

            game.state.getEntity(game.player1Id)!!.get<LifeTotalComponent>()!!.life shouldBe 2
        }

        test("PayLife: declining keeps life unchanged") {
            val game = scenario().withPlayers().withLifeTotal(1, 5)
                .withCardOnBattlefield(1, "Test Goblin Scout")
                .build()
            val service = CostPaymentService(EngineServices(cardRegistry))
            val source = bfCardByName(game.state, game.player1Id, "Test Goblin Scout")

            val pending = service.pay(game.state, game.player1Id, Costs.pay.PayLife(3), source) as PaymentResult.Pending
            game.state = pending.state
            game.submitDecision(YesNoResponse(pending.pendingDecision.id, false))

            game.state.getEntity(game.player1Id)!!.get<LifeTotalComponent>()!!.life shouldBe 5
        }

        // -----------------------------------------------------------------------------------------
        // Discard
        // -----------------------------------------------------------------------------------------

        test("Discard: selecting the card moves it to the graveyard; declining keeps it in hand") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Forest")
                .withCardOnBattlefield(1, "Test Goblin Scout")
                .build()
            val service = CostPaymentService(EngineServices(cardRegistry))
            val source = bfCardByName(game.state, game.player1Id, "Test Goblin Scout")
            val card = game.state.getHand(game.player1Id).first()
            val cost = Costs.pay.Discard(GameObjectFilter.Any, 1)

            service.canAfford(game.state, game.player1Id, cost, source).shouldBeTrue()

            // Paid
            val paid = service.pay(game.state, game.player1Id, cost, source) as PaymentResult.Pending
            game.state = paid.state
            game.submitDecision(CardsSelectedResponse(paid.pendingDecision.id, listOf(card)))
            game.state.getZone(ZoneKey(game.player1Id, Zone.GRAVEYARD)) shouldContain card
            game.state.getHand(game.player1Id).shouldBe(emptyList())
        }

        test("Discard: declining keeps the card in hand") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Forest")
                .withCardOnBattlefield(1, "Test Goblin Scout")
                .build()
            val service = CostPaymentService(EngineServices(cardRegistry))
            val source = bfCardByName(game.state, game.player1Id, "Test Goblin Scout")
            val card = game.state.getHand(game.player1Id).first()

            val pending = service.pay(game.state, game.player1Id, Costs.pay.Discard(GameObjectFilter.Any, 1), source) as PaymentResult.Pending
            game.state = pending.state
            game.submitDecision(CardsSelectedResponse(pending.pendingDecision.id, emptyList()))
            game.state.getHand(game.player1Id) shouldContain card
        }

        test("Discard: unaffordable with an empty hand") {
            val game = scenario().withPlayers().withCardOnBattlefield(1, "Test Goblin Scout").build()
            val service = CostPaymentService(EngineServices(cardRegistry))
            val source = bfCardByName(game.state, game.player1Id, "Test Goblin Scout")
            service.canAfford(game.state, game.player1Id, Costs.pay.Discard(GameObjectFilter.Any, 1), source).shouldBeFalse()
            service.pay(game.state, game.player1Id, Costs.pay.Discard(GameObjectFilter.Any, 1), source)
                .shouldBeInstanceOf<PaymentResult.Unaffordable>()
        }

        test("Discard (random): paying discards a card at random") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Forest")
                .withCardOnBattlefield(1, "Test Goblin Scout")
                .build()
            val service = CostPaymentService(EngineServices(cardRegistry))
            val source = bfCardByName(game.state, game.player1Id, "Test Goblin Scout")
            val card = game.state.getHand(game.player1Id).first()

            val pending = service.pay(game.state, game.player1Id, Costs.pay.Discard(GameObjectFilter.Any, 1, random = true), source) as PaymentResult.Pending
            game.state = pending.state
            game.submitDecision(YesNoResponse(pending.pendingDecision.id, true))
            game.state.getZone(ZoneKey(game.player1Id, Zone.GRAVEYARD)) shouldContain card
        }

        // -----------------------------------------------------------------------------------------
        // Exile
        // -----------------------------------------------------------------------------------------

        test("Exile: from graveyard moves the chosen card to exile") {
            val game = scenario().withPlayers()
                .withCardInGraveyard(1, "Forest")
                .withCardOnBattlefield(1, "Test Goblin Scout")
                .build()
            val service = CostPaymentService(EngineServices(cardRegistry))
            val source = bfCardByName(game.state, game.player1Id, "Test Goblin Scout")
            val card = game.state.getZone(ZoneKey(game.player1Id, Zone.GRAVEYARD)).first()
            val cost = Costs.pay.Exile(GameObjectFilter.Any, Zone.GRAVEYARD, 1)

            service.canAfford(game.state, game.player1Id, cost, source).shouldBeTrue()
            val pending = service.pay(game.state, game.player1Id, cost, source) as PaymentResult.Pending
            game.state = pending.state
            game.submitDecision(CardsSelectedResponse(pending.pendingDecision.id, listOf(card)))
            game.state.getZone(ZoneKey(game.player1Id, Zone.EXILE)) shouldContain card
        }

        // -----------------------------------------------------------------------------------------
        // RevealCard
        // -----------------------------------------------------------------------------------------

        test("RevealCard: paying reveals the card but leaves it in hand") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Forest")
                .withCardOnBattlefield(1, "Test Goblin Scout")
                .build()
            val service = CostPaymentService(EngineServices(cardRegistry))
            val source = bfCardByName(game.state, game.player1Id, "Test Goblin Scout")
            val card = game.state.getHand(game.player1Id).first()
            val cost = Costs.pay.RevealCard(GameObjectFilter.Any, 1)

            service.canAfford(game.state, game.player1Id, cost, source).shouldBeTrue()
            val pending = service.pay(game.state, game.player1Id, cost, source) as PaymentResult.Pending
            game.state = pending.state
            val result = game.submitDecision(CardsSelectedResponse(pending.pendingDecision.id, listOf(card)))

            game.state.getHand(game.player1Id) shouldContain card // stays in hand
            result.events.any { it is CardsRevealedEvent }.shouldBeTrue()
        }

        // -----------------------------------------------------------------------------------------
        // Sacrifice
        // -----------------------------------------------------------------------------------------

        test("Sacrifice: paying sacrifices the chosen permanent") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Test Goblin Scout") // the cost's source
                .withCardOnBattlefield(1, "Savannah Lions") // the fodder
                .build()
            val service = CostPaymentService(EngineServices(cardRegistry))
            val source = bfCardByName(game.state, game.player1Id, "Test Goblin Scout")
            val fodder = bfCardByName(game.state, game.player1Id, "Savannah Lions")
            val cost = Costs.pay.Sacrifice(GameObjectFilter.Any, 1)

            service.canAfford(game.state, game.player1Id, cost, source).shouldBeTrue()
            val pending = service.pay(game.state, game.player1Id, cost, source) as PaymentResult.Pending
            game.state = pending.state
            game.submitDecision(CardsSelectedResponse(pending.pendingDecision.id, listOf(fodder)))

            game.state.getBattlefield(game.player1Id) shouldContain source // source untouched
            game.state.getZone(ZoneKey(game.player1Id, Zone.GRAVEYARD)) shouldContain fodder
        }

        // The `excludeSelf` contract, checked on the three paths that must agree about it:
        // affordability, the prompt's candidate options, and the resumer's final validation.
        // A blanket source exclusion used to make a self-inclusive cost falsely unaffordable on a
        // board holding only the source (github.com/wingedsheep/argentum-engine/issues/1880).

        test("Sacrifice: excludeSelf=false — the source alone can pay its own cost") {
            val game = scenario().withPlayers().withCardOnBattlefield(1, "Test Goblin Scout").build()
            val service = CostPaymentService(EngineServices(cardRegistry))
            val source = bfCardByName(game.state, game.player1Id, "Test Goblin Scout")
            val cost = Costs.pay.Sacrifice(GameObjectFilter.Any, 1)

            service.canAfford(game.state, game.player1Id, cost, source).shouldBeTrue()
            val pending = service.pay(game.state, game.player1Id, cost, source) as PaymentResult.Pending
            pending.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>()
                .options shouldBe listOf(source)

            game.state = pending.state
            game.submitDecision(CardsSelectedResponse(pending.pendingDecision.id, listOf(source)))
            game.state.getBattlefield(game.player1Id) shouldNotContain source
            game.state.getZone(ZoneKey(game.player1Id, Zone.GRAVEYARD)) shouldContain source
        }

        test("Sacrifice: excludeSelf=true — the source is unaffordable and never offered") {
            val game = scenario().withPlayers().withCardOnBattlefield(1, "Test Goblin Scout").build()
            val service = CostPaymentService(EngineServices(cardRegistry))
            val source = bfCardByName(game.state, game.player1Id, "Test Goblin Scout")
            val cost = Costs.pay.SacrificeAnother(GameObjectFilter.Any, 1)

            service.canAfford(game.state, game.player1Id, cost, source).shouldBeFalse()
            service.pay(game.state, game.player1Id, cost, source)
                .shouldBeInstanceOf<PaymentResult.Unaffordable>()
        }

        test("Sacrifice: excludeSelf=true keeps the source out of the prompt's options") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Test Goblin Scout")
                .withCardOnBattlefield(1, "Savannah Lions")
                .build()
            val service = CostPaymentService(EngineServices(cardRegistry))
            val source = bfCardByName(game.state, game.player1Id, "Test Goblin Scout")
            val fodder = bfCardByName(game.state, game.player1Id, "Savannah Lions")

            val pending = service.pay(
                game.state, game.player1Id, Costs.pay.SacrificeAnother(GameObjectFilter.Any, 1), source
            ) as PaymentResult.Pending
            pending.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>()
                .options shouldBe listOf(fodder)
        }

        test("Sacrifice: excludeSelf=true rejects a client picking the source anyway") {
            // Final validation and the offered domain are the same rule: because the prompt's
            // options come from the source-relative candidate list, a response naming the excluded
            // source is rejected and the decision stays pending instead of being paid.
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Test Goblin Scout")
                .withCardOnBattlefield(1, "Savannah Lions")
                .build()
            val service = CostPaymentService(EngineServices(cardRegistry))
            val source = bfCardByName(game.state, game.player1Id, "Test Goblin Scout")
            val fodder = bfCardByName(game.state, game.player1Id, "Savannah Lions")

            val pending = service.pay(
                game.state, game.player1Id, Costs.pay.SacrificeAnother(GameObjectFilter.Any, 1), source
            ) as PaymentResult.Pending
            game.state = pending.state
            val rejected = game.submitDecision(CardsSelectedResponse(pending.pendingDecision.id, listOf(source)))

            rejected.error.shouldNotBeNull()
            game.state.getBattlefield(game.player1Id) shouldContain source // not sacrificed
            game.state.pendingDecision?.id shouldBe pending.pendingDecision.id // still pending

            // The same decision accepts the candidate it *did* offer.
            game.submitDecision(CardsSelectedResponse(pending.pendingDecision.id, listOf(fodder)))
            game.state.getZone(ZoneKey(game.player1Id, Zone.GRAVEYARD)) shouldContain fodder
        }

        // -----------------------------------------------------------------------------------------
        // ReturnToHand
        // -----------------------------------------------------------------------------------------

        test("ReturnToHand: paying returns the chosen permanent to hand") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Test Goblin Scout")
                .withCardOnBattlefield(1, "Savannah Lions")
                .build()
            val service = CostPaymentService(EngineServices(cardRegistry))
            val source = bfCardByName(game.state, game.player1Id, "Test Goblin Scout")
            val fodder = bfCardByName(game.state, game.player1Id, "Savannah Lions")
            val cost = Costs.pay.ReturnToHand(GameObjectFilter.Any, 1)

            service.canAfford(game.state, game.player1Id, cost, source).shouldBeTrue()
            val pending = service.pay(game.state, game.player1Id, cost, source) as PaymentResult.Pending
            game.state = pending.state
            game.submitDecision(CardsSelectedResponse(pending.pendingDecision.id, listOf(fodder)))

            game.state.getHand(game.player1Id) shouldContain fodder
            game.state.getBattlefield(game.player1Id).contains(fodder).shouldBeFalse()
        }

        // -----------------------------------------------------------------------------------------
        // Tap
        // -----------------------------------------------------------------------------------------

        test("Tap: paying taps the chosen untapped permanent; tapped ones aren't eligible") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Test Goblin Scout")
                .withCardOnBattlefield(1, "Savannah Lions") // untapped fodder
                .build()
            val service = CostPaymentService(EngineServices(cardRegistry))
            val source = bfCardByName(game.state, game.player1Id, "Test Goblin Scout")
            val fodder = bfCardByName(game.state, game.player1Id, "Savannah Lions")
            val cost = Costs.pay.Tap(GameObjectFilter.Any, 1)

            service.canAfford(game.state, game.player1Id, cost, source).shouldBeTrue()
            val pending = service.pay(game.state, game.player1Id, cost, source) as PaymentResult.Pending
            game.state = pending.state
            game.submitDecision(CardsSelectedResponse(pending.pendingDecision.id, listOf(fodder)))

            game.state.getEntity(fodder)!!.has<TappedComponent>().shouldBeTrue()
        }

        test("Tap: unaffordable when every permanent, including the source, is already tapped") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Test Goblin Scout", tapped = true)
                .withCardOnBattlefield(1, "Savannah Lions", tapped = true)
                .build()
            val service = CostPaymentService(EngineServices(cardRegistry))
            val source = bfCardByName(game.state, game.player1Id, "Test Goblin Scout")
            service.canAfford(game.state, game.player1Id, Costs.pay.Tap(GameObjectFilter.Any, 1), source).shouldBeFalse()
        }

        test("Tap: the source itself is an eligible candidate when the cost doesn't say 'another'") {
            // "Tap an untapped permanent you control" (Command Bridge, Sunshot Militia's cost
            // shape) has no "other" — the untapped source may pay its own cost.
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Test Goblin Scout")
                .withCardOnBattlefield(1, "Savannah Lions", tapped = true)
                .build()
            val service = CostPaymentService(EngineServices(cardRegistry))
            val source = bfCardByName(game.state, game.player1Id, "Test Goblin Scout")
            service.canAfford(game.state, game.player1Id, Costs.pay.Tap(GameObjectFilter.Any, 1), source).shouldBeTrue()
        }

        test("Tap: excludeSelf=true — the untapped source is unaffordable and never offered") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Test Goblin Scout")
                .withCardOnBattlefield(1, "Savannah Lions", tapped = true)
                .build()
            val service = CostPaymentService(EngineServices(cardRegistry))
            val source = bfCardByName(game.state, game.player1Id, "Test Goblin Scout")
            val cost = Costs.pay.TapAnother(GameObjectFilter.Any, 1)

            service.canAfford(game.state, game.player1Id, cost, source).shouldBeFalse()
            service.pay(game.state, game.player1Id, cost, source)
                .shouldBeInstanceOf<PaymentResult.Unaffordable>()
        }

        // -----------------------------------------------------------------------------------------
        // RemoveCounters
        // -----------------------------------------------------------------------------------------

        test("RemoveCounters self: yes/no continuation removes counters from the source") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Test Goblin Scout")
                .build()
            val service = CostPaymentService(EngineServices(cardRegistry))
            val source = bfCardByName(game.state, game.player1Id, "Test Goblin Scout")
            game.state = game.state.updateEntity(source) {
                it.with(CountersComponent(mapOf(CounterType.PLUS_ONE_PLUS_ONE to 1)))
            }
            val cost = PayCost.Atom(
                CostAtom.RemoveCounters(
                    counterType = CounterType.PLUS_ONE_PLUS_ONE,
                    count = DynamicAmount.Fixed(1),
                    self = true
                )
            )

            service.canAfford(game.state, game.player1Id, cost, source).shouldBeTrue()
            val pending = service.pay(game.state, game.player1Id, cost, source) as PaymentResult.Pending
            game.state = pending.state
            game.submitDecision(YesNoResponse(pending.pendingDecision.id, true))

            game.state.getEntity(source)!!.get<CountersComponent>()!!
                .getCount(CounterType.PLUS_ONE_PLUS_ONE) shouldBe 0
        }

        test("typed counter payment exposes capacities and removes three counters from one permanent") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Test Goblin Scout")
                .withCardOnBattlefield(1, "Savannah Lions")
                .withCardOnBattlefield(2, "Savannah Lions")
                .build()
            val service = CostPaymentService(EngineServices(cardRegistry))
            val source = bfCardByName(game.state, game.player1Id, "Test Goblin Scout")
            val target = bfCardByName(game.state, game.player1Id, "Savannah Lions")
            val opponent = bfCardByName(game.state, game.player2Id, "Savannah Lions")
            game.state = game.state.updateEntity(target) {
                it.with(CountersComponent(mapOf(CounterType.STUN to 3, CounterType.PLUS_ONE_PLUS_ONE to 2)))
            }.updateEntity(opponent) { it.with(CountersComponent(mapOf(CounterType.STUN to 10))) }
            val cost = Costs.pay.RemoveCounters(count = 3, counterType = CounterType.STUN)
            val pending = service.pay(game.state, game.player1Id, cost, source) as PaymentResult.Pending
            val decision = pending.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>()
            decision.useTargetingUI.shouldBeTrue()
            decision.options shouldBe listOf(target)
            decision.selectionLimits shouldBe mapOf(target to 3)
            val validate = com.wingedsheep.engine.handlers.actions.decision.DecisionValidators
            validate.validate(decision, CardsSelectedResponse(decision.id, listOf(target)))
                .shouldNotBeNull()
            validate.validate(decision, CardsSelectedResponse(decision.id, emptyList())) shouldBe null
            validate.validate(decision, CardsSelectedResponse(decision.id, List(3) { target })) shouldBe null
            game.state = pending.state
            game.submitDecision(CardsSelectedResponse(decision.id, List(3) { target }))
            val counters = game.state.getEntity(target)!!.get<CountersComponent>()!!
            counters.getCount(CounterType.STUN) shouldBe 0
            counters.getCount(CounterType.PLUS_ONE_PLUS_ONE) shouldBe 2
            game.state.getEntity(opponent)!!.get<CountersComponent>()!!.getCount(CounterType.STUN) shouldBe 10
        }

        test("typed counter payment supports split allocations and rejects exceeding a permanent capacity") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Test Goblin Scout")
                .withCardOnBattlefield(1, "Savannah Lions")
                .build()
            val source = bfCardByName(game.state, game.player1Id, "Test Goblin Scout")
            val other = bfCardByName(game.state, game.player1Id, "Savannah Lions")
            game.state = game.state.updateEntity(source) {
                it.with(CountersComponent(mapOf(CounterType.STUN to 1)))
            }.updateEntity(other) { it.with(CountersComponent(mapOf(CounterType.STUN to 2))) }
            val service = CostPaymentService(EngineServices(cardRegistry))
            val pending = service.pay(game.state, game.player1Id,
                Costs.pay.RemoveCounters(count = 3, counterType = CounterType.STUN), source) as PaymentResult.Pending
            val decision = pending.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>()
            decision.selectionLimits shouldBe mapOf(source to 1, other to 2)
            val encoded = kotlinx.serialization.json.Json.encodeToString(SelectCardsDecision.serializer(), decision)
            val decoded = kotlinx.serialization.json.Json.decodeFromString(SelectCardsDecision.serializer(), encoded)
            decoded.selectionLimits shouldBe decision.selectionLimits
            com.wingedsheep.engine.handlers.actions.decision.DecisionValidators.validate(
                decoded, CardsSelectedResponse(decoded.id, listOf(source, other, other))
            ) shouldBe null
            com.wingedsheep.engine.handlers.actions.decision.DecisionValidators.validate(
                decision, CardsSelectedResponse(decision.id, listOf(source, source, other))
            ).shouldNotBeNull()
            game.state = pending.state
            game.submitDecision(CardsSelectedResponse(decision.id, listOf(source, other, other)))
            game.state.getEntity(source)!!.get<CountersComponent>()!!.getCount(CounterType.STUN) shouldBe 0
            game.state.getEntity(other)!!.get<CountersComponent>()!!.getCount(CounterType.STUN) shouldBe 0
        }

        test("RemoveCounters any-type: yes/no continuation auto-resolves the removal") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Test Goblin Scout")
                .withCardOnBattlefield(1, "Savannah Lions")
                .build()
            val service = CostPaymentService(EngineServices(cardRegistry))
            val source = bfCardByName(game.state, game.player1Id, "Test Goblin Scout")
            val target = bfCardByName(game.state, game.player1Id, "Savannah Lions")
            game.state = game.state.updateEntity(target) {
                it.with(CountersComponent(mapOf(CounterType.STUN to 1)))
            }
            val cost = PayCost.Atom(
                CostAtom.RemoveCounters(
                    count = DynamicAmount.Fixed(1),
                    filter = GameObjectFilter.Creature
                )
            )

            service.canAfford(game.state, game.player1Id, cost, source).shouldBeTrue()
            val pending = service.pay(game.state, game.player1Id, cost, source) as PaymentResult.Pending
            game.state = pending.state
            game.submitDecision(YesNoResponse(pending.pendingDecision.id, true))

            game.state.getEntity(target)!!.get<CountersComponent>()!!
                .getCount(CounterType.STUN) shouldBe 0
        }

        // -----------------------------------------------------------------------------------------
        // Choice (recursion: an option that itself needs input)
        // -----------------------------------------------------------------------------------------

        test("Choice: picking a sub-cost recurses into it and pays it") {
            val game = scenario().withPlayers().withLifeTotal(1, 10)
                .withCardInHand(1, "Forest")
                .withCardOnBattlefield(1, "Test Goblin Scout")
                .build()
            val service = CostPaymentService(EngineServices(cardRegistry))
            val source = bfCardByName(game.state, game.player1Id, "Test Goblin Scout")
            val card = game.state.getHand(game.player1Id).first()
            val cost = Costs.pay.Choice(listOf(Costs.pay.PayLife(3), Costs.pay.Discard(GameObjectFilter.Any, 1)))

            service.canAfford(game.state, game.player1Id, cost, source).shouldBeTrue()

            // Pick option index 1 (discard) → recurse into the discard selection.
            val choice = service.pay(game.state, game.player1Id, cost, source) as PaymentResult.Pending
            game.state = choice.state
            game.submitDecision(OptionChosenResponse(choice.pendingDecision.id, 1))
            // The recursion left a fresh card-selection decision pending.
            game.state.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>()
            game.submitDecision(CardsSelectedResponse(game.state.pendingDecision!!.id, listOf(card)))

            game.state.getZone(ZoneKey(game.player1Id, Zone.GRAVEYARD)) shouldContain card
            game.state.getEntity(game.player1Id)!!.get<LifeTotalComponent>()!!.life shouldBe 10 // life path untouched
        }

        test("Choice: the trailing 'Don't pay' option declines and runs onDeclined") {
            val game = scenario().withPlayers().withLifeTotal(1, 10)
                .withCardInHand(1, "Forest")
                .withCardInLibrary(1, "Forest")
                .withCardOnBattlefield(1, "Test Goblin Scout")
                .build()
            val service = CostPaymentService(EngineServices(cardRegistry))
            val source = bfCardByName(game.state, game.player1Id, "Test Goblin Scout")
            val cost = Costs.pay.Choice(listOf(Costs.pay.PayLife(3), Costs.pay.Discard(GameObjectFilter.Any, 1)))

            val pending = service.pay(
                game.state, game.player1Id, cost, source,
                CostPaymentContext(onDeclined = Effects.DrawCards(1))
            ) as PaymentResult.Pending
            game.state = pending.state
            // Two affordable options + the trailing "Don't pay" at index 2.
            game.submitDecision(OptionChosenResponse(pending.pendingDecision.id, 2))

            game.state.getEntity(game.player1Id)!!.get<LifeTotalComponent>()!!.life shouldBe 10
            game.state.getHand(game.player1Id).size shouldBe 2 // original Forest + drawn card
        }

        // -----------------------------------------------------------------------------------------
        // Follow-up effects
        // -----------------------------------------------------------------------------------------

        test("onPaid runs after a successful payment") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Test Goblin Scout")
                .withCardOnBattlefield(1, "Savannah Lions")
                .withCardInLibrary(1, "Forest")
                .build()
            val service = CostPaymentService(EngineServices(cardRegistry))
            val source = bfCardByName(game.state, game.player1Id, "Test Goblin Scout")
            val fodder = bfCardByName(game.state, game.player1Id, "Savannah Lions")

            val pending = service.pay(
                game.state, game.player1Id, Costs.pay.Sacrifice(GameObjectFilter.Any, 1), source,
                CostPaymentContext(onPaid = Effects.DrawCards(1))
            ) as PaymentResult.Pending
            game.state = pending.state
            game.submitDecision(CardsSelectedResponse(pending.pendingDecision.id, listOf(fodder)))

            game.state.getZone(ZoneKey(game.player1Id, Zone.GRAVEYARD)) shouldContain fodder
            game.state.getHand(game.player1Id).size shouldBe 1 // onPaid drew a card
        }

        // -----------------------------------------------------------------------------------------
        // Serialization — the continuation must round-trip (it rides GameState across a pause).
        // -----------------------------------------------------------------------------------------

        test("CostPaymentContinuation round-trips through the engine serializers module") {
            val json = kotlinx.serialization.json.Json {
                serializersModule = com.wingedsheep.engine.core.engineSerializersModule
                encodeDefaults = true
            }
            val original = Suspension(
                question = ChooseOptionDecision(
                    id = "payment-choice",
                    playerId = EntityId.of("player-1"),
                    prompt = "Choose a cost to pay",
                    context = DecisionContext(sourceId = EntityId.of("src"), sourceName = "Test Goblin Scout"),
                    options = listOf("Pay 3 life", "Discard a card")
                ),
                answer = com.wingedsheep.engine.core.CostPaymentContinuation(
                    payerId = EntityId.of("player-1"),
                    sourceId = EntityId.of("src"),
                    sourceName = "Test Goblin Scout",
                    cost = Costs.pay.Choice(listOf(Costs.pay.PayLife(3), Costs.pay.Discard(GameObjectFilter.Any, 1))),
                    onPaid = Effects.DrawCards(1),
                    onDeclined = Effects.GainLife(2)
                )
            )
            val encoded = json.encodeToString(com.wingedsheep.engine.core.ContinuationFrame.serializer(), original)
            val decoded = json.decodeFromString(com.wingedsheep.engine.core.ContinuationFrame.serializer(), encoded)
            decoded shouldBe original
        }
    }
}
