package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.rollout.FastDecisionResponder
import com.wingedsheep.engine.core.CancelDecisionResponse
import com.wingedsheep.engine.core.CardsSelectedResponse
import com.wingedsheep.engine.core.ChooseColorDecision
import com.wingedsheep.engine.core.ChooseNumberDecision
import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.DecisionContext
import com.wingedsheep.engine.core.DecisionPhase
import com.wingedsheep.engine.core.ManaSourceOption
import com.wingedsheep.engine.core.ManaSourcesSelectedResponse
import com.wingedsheep.engine.core.OrderObjectsDecision
import com.wingedsheep.engine.core.ReorderLibraryDecision
import com.wingedsheep.engine.core.SearchCardInfo
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.core.TargetRequirementInfo
import com.wingedsheep.engine.core.TargetsResponse
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.core.YesNoResponse
import com.wingedsheep.engine.handlers.actions.decision.DecisionValidators
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

class TrivialDecisionsTest : FunSpec({

    val player = EntityId.of("player")
    val first = EntityId.of("first")
    val second = EntityId.of("second")
    val context = DecisionContext(phase = DecisionPhase.RESOLUTION)

    test("structurally forced decisions produce validator-approved responses") {
        val decisions = listOf(
            ChooseTargetsDecision(
                id = "targets",
                playerId = player,
                prompt = "Choose",
                context = context,
                targetRequirements = listOf(
                    TargetRequirementInfo(index = 0, description = "first target"),
                ),
                legalTargets = mapOf(0 to listOf(first)),
            ),
            SelectCardsDecision(
                id = "cards",
                playerId = player,
                prompt = "Choose",
                context = context,
                options = listOf(first),
                minSelections = 1,
                maxSelections = 1,
            ),
            ChooseOptionDecision(
                id = "option",
                playerId = player,
                prompt = "Choose",
                context = context,
                options = listOf("Only option"),
            ),
            // "You may discard a creature card" with none in hand: asked, but only "no" is legal.
            YesNoDecision(
                id = "yesno",
                playerId = player,
                prompt = "You may discard a creature card",
                context = context,
                yesAvailable = false,
            ),
            ChooseColorDecision(
                id = "color",
                playerId = player,
                prompt = "Choose",
                context = context,
                availableColors = setOf(Color.BLUE),
            ),
            ChooseNumberDecision(
                id = "number",
                playerId = player,
                prompt = "Choose",
                context = context,
                minValue = 3,
                maxValue = 3,
            ),
            OrderObjectsDecision(
                id = "order",
                playerId = player,
                prompt = "Order",
                context = context,
                objects = listOf(first),
            ),
            ReorderLibraryDecision(
                id = "library-order",
                playerId = player,
                prompt = "Order",
                context = context,
                cards = listOf(first),
                cardInfo = mapOf(first to SearchCardInfo("Card", "", "Land")),
            ),
        )

        for (decision in decisions) {
            val response = TrivialDecisions.responseFor(decision)
            response.shouldNotBeNull()
            DecisionValidators.validate(decision, response, GameState()) shouldBe null
        }
    }

    test("an optional pick with nothing to pick from is forced to select nothing") {
        val decision = SelectCardsDecision(
            id = "reveal",
            playerId = player,
            prompt = "You may reveal a Dragon card from your hand",
            context = context,
            options = emptyList(),
            minSelections = 0,
            maxSelections = 1,
        )

        val response = TrivialDecisions.responseFor(decision)
        response.shouldBeInstanceOf<CardsSelectedResponse>()
        response.selectedCards shouldBe emptyList()
        DecisionValidators.validate(decision, response, GameState()) shouldBe null

        // One eligible card under an "up to one" is a real choice: take it or not.
        TrivialDecisions.responseFor(decision.copy(options = listOf(first))).shouldBeNull()
    }

    test("a lone target is not forced when cancellation or declining is legal") {
        val cancellable = ChooseTargetsDecision(
            id = "target",
            playerId = player,
            prompt = "Choose",
            context = context,
            targetRequirements = listOf(TargetRequirementInfo(index = 0, description = "target")),
            legalTargets = mapOf(0 to listOf(first)),
            canCancel = true,
        )
        val targetResponse = TargetsResponse(cancellable.id, mapOf(0 to listOf(first)))
        val cancelResponse = CancelDecisionResponse(cancellable.id)

        DecisionValidators.validate(cancellable, targetResponse) shouldBe null
        DecisionValidators.validate(cancellable, cancelResponse) shouldBe null
        TrivialDecisions.responseFor(cancellable).shouldBeNull()

        val optional = cancellable.copy(
            id = "optional-target",
            canCancel = false,
            targetRequirements = listOf(
                TargetRequirementInfo(index = 0, description = "up to one target", minTargets = 0),
            ),
        )
        DecisionValidators.validate(optional, TargetsResponse(optional.id, emptyMap())) shouldBe null
        TrivialDecisions.responseFor(optional).shouldBeNull()
    }

    test("a lone target with a state-dependent legality cap is not guessed without state") {
        val decision = ChooseTargetsDecision(
            id = "aggregate-target",
            playerId = player,
            prompt = "Choose",
            context = context,
            targetRequirements = listOf(
                TargetRequirementInfo(
                    index = 0,
                    description = "target with limited total mana value",
                    totalCap = 0,
                    totalCapLabel = "mana value",
                    targetValues = mapOf(first to 0),
                ),
            ),
            legalTargets = mapOf(0 to listOf(first)),
        )

        TrivialDecisions.responseFor(decision).shouldBeNull()
    }

    test("singleton target groups remain nontrivial when cross-group independence is not represented") {
        val decision = ChooseTargetsDecision(
            id = "multiple-target-groups",
            playerId = player,
            prompt = "Choose",
            context = context,
            targetRequirements = listOf(
                TargetRequirementInfo(index = 0, description = "first target"),
                TargetRequirementInfo(index = 1, description = "another target"),
            ),
            legalTargets = mapOf(0 to listOf(first), 1 to listOf(second)),
        )

        // The original TargetRequirement objects may impose cross-slot distinctness (for example,
        // TargetOther), but ChooseTargetsDecision exposes no such field to this state-free helper.
        TrivialDecisions.responseFor(decision).shouldBeNull()
    }

    test("a yes/no is forced only when yes is impossible, and then the answer is no") {
        val may = YesNoDecision(id = "may", playerId = player, prompt = "You may discard a creature card", context = context)
        TrivialDecisions.responseFor(may).shouldBeNull()
        TrivialDecisions.responseFor(may.copy(yesAvailable = false)) shouldBe YesNoResponse("may", false)
        DecisionValidators.validate(may.copy(yesAvailable = false), YesNoResponse("may", true), GameState()).shouldNotBeNull()
    }

    test("a mana payment is forced only when paying is impossible, and then the answer is decline") {
        val pay = SelectManaSourcesDecision(
            id = "pay", playerId = player, prompt = "Pay {1} or your spell will be countered", context = context,
            availableSources = emptyList(), requiredCost = "{1}", autoPaySuggestion = emptyList(), canDecline = true,
        )
        TrivialDecisions.responseFor(pay).shouldBeNull()
        val impossible = pay.copy(payAvailable = false)
        TrivialDecisions.responseFor(impossible) shouldBe ManaSourcesSelectedResponse("pay", declined = true)
        DecisionValidators.validate(impossible, ManaSourcesSelectedResponse("pay", autoPay = true), GameState()).shouldNotBeNull()
        DecisionValidators.validate(impossible, ManaSourcesSelectedResponse("pay", declined = true), GameState()).shouldBeNull()
    }

    test("a lone option is not forced when the decision can be cancelled") {
        val decision = ChooseOptionDecision(
            id = "option",
            playerId = player,
            prompt = "Choose",
            context = context,
            options = listOf("Only option"),
            canCancel = true,
        )

        DecisionValidators.validate(decision, CancelDecisionResponse(decision.id)) shouldBe null
        TrivialDecisions.responseFor(decision).shouldBeNull()
    }

    test("selecting every card is not forced when order is a player choice") {
        val decision = SelectCardsDecision(
            id = "ordered-cards",
            playerId = player,
            prompt = "Choose an order",
            context = context,
            options = listOf(first, second),
            minSelections = 2,
            maxSelections = 2,
            ordered = true,
        )

        DecisionValidators.validate(decision, CardsSelectedResponse(decision.id, listOf(first, second))) shouldBe null
        DecisionValidators.validate(decision, CardsSelectedResponse(decision.id, listOf(second, first))) shouldBe null
        TrivialDecisions.responseFor(decision).shouldBeNull()
    }

    test("selecting every one of several distinct options when that many are required is forced") {
        val decision = SelectCardsDecision(
            id = "shared-card-selection",
            playerId = player,
            prompt = "Choose two",
            context = context,
            options = listOf(first, second),
            minSelections = 2,
            maxSelections = 2,
        )

        // Without selectionLimits an option may be named only once, so naming both is the only
        // legal answer (#3340: a selection over hidden cards is asked even when it is forced).
        DecisionValidators.validate(
            decision,
            CardsSelectedResponse(decision.id, listOf(first, first)),
        ).shouldNotBeNull()
        val forced = TrivialDecisions.responseFor(decision).shouldBeInstanceOf<CardsSelectedResponse>()
        forced.selectedCards shouldBe listOf(first, second)
    }

    test("an allocation that may repeat an option is not forced") {
        val decision = SelectCardsDecision(
            id = "counter-allocation",
            playerId = player,
            prompt = "Remove two counters",
            context = context,
            options = listOf(first, second),
            minSelections = 2,
            maxSelections = 2,
            selectionLimits = mapOf(first to 2, second to 2),
        )

        // Repeated IDs carry multiplicity here: two counters from the first permanent is legal too.
        DecisionValidators.validate(
            decision,
            CardsSelectedResponse(decision.id, listOf(first, first)),
        ) shouldBe null
        TrivialDecisions.responseFor(decision).shouldBeNull()
    }

    test("state-dependent card constraints are not guessed without state") {
        val decision = SelectCardsDecision(
            id = "constrained-cards",
            playerId = player,
            prompt = "Choose",
            context = context,
            options = listOf(first),
            minSelections = 1,
            maxSelections = 1,
            onePerCardType = true,
        )

        TrivialDecisions.responseFor(decision).shouldBeNull()
    }

    test("an auto-pay suggestion remains rollout policy rather than forced infrastructure") {
        val landOne = ManaSourceOption(first, "Island", setOf(Color.BLUE), producesColorless = false)
        val landTwo = ManaSourceOption(second, "Island", setOf(Color.BLUE), producesColorless = false)
        val decision = SelectManaSourcesDecision(
            id = "mana",
            playerId = player,
            prompt = "Pay {U}",
            context = context,
            availableSources = listOf(landOne, landTwo),
            requiredCost = "{U}",
            autoPaySuggestion = listOf(first),
            canDecline = true,
        )
        val auto = ManaSourcesSelectedResponse(decision.id, autoPay = true)
        val manual = ManaSourcesSelectedResponse(decision.id, selectedSources = listOf(second))
        val decline = ManaSourcesSelectedResponse(decision.id, declined = true)

        DecisionValidators.validate(decision, auto) shouldBe null
        DecisionValidators.validate(decision, manual) shouldBe null
        DecisionValidators.validate(decision, decline) shouldBe null
        TrivialDecisions.responseFor(decision).shouldBeNull()

        val rollout = FastDecisionResponder().respond(GameState(), decision, player)
        rollout.shouldBeInstanceOf<ManaSourcesSelectedResponse>()
        rollout.autoPay shouldBe true
    }
})
