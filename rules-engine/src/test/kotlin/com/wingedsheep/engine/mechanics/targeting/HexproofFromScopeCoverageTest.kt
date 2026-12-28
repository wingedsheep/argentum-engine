package com.wingedsheep.engine.mechanics.targeting

import com.wingedsheep.engine.core.CardEntityFactory
import com.wingedsheep.engine.mechanics.layers.PrintedKeywordQualities
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.scripting.GrantHexproofFromToGroup
import com.wingedsheep.sdk.scripting.GrantProtectionFromToGroup
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.ProtectionScope
import com.wingedsheep.sdk.scripting.ChoiceSlot
import com.wingedsheep.engine.state.ComponentContainer
import com.wingedsheep.engine.state.components.battlefield.ChoiceValue
import com.wingedsheep.engine.state.components.battlefield.withCastChoice
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * The SDK's [GrantHexproofFromToGroup.isSupported] and the engine's [HexproofFromRules.keywordsFor]
 * say the same thing twice — which scopes have a projected `HEXPROOF_FROM_*` keyword. If they drift,
 * a grant the SDK accepts projects nothing and the hexproof silently does nothing. Pin them together
 * for every [ProtectionScope] kind. For the protection twin, every scope
 * [GrantProtectionFromToGroup.isSupported] accepts must have a [ProtectionKeywords.keywordsFor] keyword.
 */
class HexproofFromScopeCoverageTest : FunSpec({

    val samples: List<ProtectionScope> = listOf(
        ProtectionScope.Color(Color.WHITE),
        ProtectionScope.Colors(setOf(Color.BLUE, Color.BLACK)),
        ProtectionScope.NonColor(Color.GREEN),
        ProtectionScope.Multicolored,
        ProtectionScope.Monocolored,
        ProtectionScope.CardType("INSTANT"),
        ProtectionScope.CardType("Creature", com.wingedsheep.sdk.scripting.predicates.ControllerPredicate.ControlledByOpponent),
        ProtectionScope.Subtype("Goblin"),
        ProtectionScope.Supertype("LEGENDARY"),
        ProtectionScope.Everything,
        ProtectionScope.EachOpponent,
        ProtectionScope.Spells,
        ProtectionScope.ColoredSpells,
        ProtectionScope.PermanentsCastThisTurn,
        ProtectionScope.NoncreaturePermanents,
        ProtectionScope.MultipleCreatureTypes,
        ProtectionScope.RingBearers,
        ProtectionScope.WithCounter(com.wingedsheep.sdk.core.CounterType.CORRUPTION),
        ProtectionScope.ActivatedAbilities,
        ProtectionScope.TriggeredAbilities,
        ProtectionScope.ChosenCardType(),
        ProtectionScope.ChosenSubtype(),
        ProtectionScope.ChosenCardName(),
        ProtectionScope.ManaValueParity(com.wingedsheep.sdk.scripting.Parity.ODD),
        ProtectionScope.ManaValue(com.wingedsheep.sdk.scripting.conditions.ComparisonOperator.NEQ, 3),
    )

    // A granting permanent that chose "Instant" and "Goblin" as it entered — what a source-bound scope reads.
    val chooser = ComponentContainer()
        .withCastChoice(ChoiceSlot.CARD_TYPE, ChoiceValue.TextChoice("Instant"))
        .withCastChoice(ChoiceSlot.CREATURE_TYPE, ChoiceValue.TextChoice("Goblin"))

    test("the samples cover every ProtectionScope kind") {
        samples.map { it::class }.toSet() shouldBe ProtectionScope::class.sealedSubclasses.toSet()
    }

    test("a scope the SDK accepts for a hexproof grant is exactly one the engine projects") {
        samples.forEach { scope ->
            withClue(scope) {
                GrantHexproofFromToGroup.isSupported(scope) shouldBe HexproofFromRules.keywordsFor(scope).isNotEmpty()
            }
        }
    }

    test("a scope the SDK accepts for a protection grant is one the engine projects") {
        samples.filter { GrantProtectionFromToGroup.isSupported(it) }.forEach { scope ->
            withClue(scope) {
                val bound = ProtectionKeywords.resolveChosen(scope, chooser)
                (bound != null && ProtectionKeywords.keywordsFor(bound).isNotEmpty()) shouldBe true
            }
        }
    }

    test("a printed keyword the SDK accepts is one the engine enforces") {
        samples.forEach { scope ->
            withClue(scope) {
                val hexproof = runCatching { KeywordAbility.Hexproof(scope) }.isSuccess
                hexproof shouldBe HexproofFromRules.keywordsFor(scope).isNotEmpty()
                runCatching { KeywordAbility.Protection(scope) }.onSuccess { printed ->
                    val card = CardDefinition.creature("Warded", ManaCost.ZERO, emptySet(), 1, 1).copy(keywordAbilities = listOf(printed))
                    val projected = mutableSetOf<String>()
                    CardEntityFactory.protectionComponentFor(card)
                        ?.let { PrintedKeywordQualities.protections(ComponentContainer().with(it), projected) }
                    projected + setOfNotNull(printed.keyword?.name) shouldBe ProtectionKeywords.keywordsFor(scope)
                }
            }
        }
    }

    test("a single color or card type keeps its own protection-grant spelling") {
        GrantProtectionFromToGroup.isSupported(ProtectionScope.Color(Color.WHITE)) shouldBe false
        GrantProtectionFromToGroup.isSupported(ProtectionScope.CardType("INSTANT")) shouldBe false
    }
})
