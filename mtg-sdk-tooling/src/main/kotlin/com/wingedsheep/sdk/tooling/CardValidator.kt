package com.wingedsheep.sdk.tooling

import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.effects.SuccessCriterion
import com.wingedsheep.sdk.serialization.CardSerialization
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive

/**
 * Post-deserialization validation for CardDefinition objects.
 *
 * Catches errors that the type system can't, such as:
 * - Creatures without stats
 * - Aura/Equipment consistency
 * - SuccessCriterion.Auto on action shapes it can't infer
 * - Structural dataflow mistakes — see [CardLinter]: pipeline-variable reads with no writer,
 *   target indices / `BoundVariable` names that don't resolve against the owning ability's
 *   requirements, choice-slot reads with no declaration, unused stores.
 */
object CardValidator {

    fun validate(card: CardDefinition): List<CardValidationError> {
        val errors = mutableListOf<CardValidationError>()

        validateCreatureStats(card, errors)
        validateAuraConsistency(card, errors)
        validateEquipmentConsistency(card, errors)
        validateEntryCounterNumbers(card, errors)
        validateGiftKeyword(card, errors)
        validateSuccessCriteria(card, errors)
        errors.addAll(CardLinter.lint(card))

        return errors
    }

    /**
     * Every `Gate.DoAction` whose criterion is [SuccessCriterion.Auto] must wrap an action
     * shape Auto can actually infer ([SuccessCriterion.Auto.canInfer]). Unknown shapes used
     * to fall through to "it happened" (fail-open); now they are a card-load error asking
     * for an explicit criterion.
     *
     * The card is scanned via its serialized JSON tree rather than a hand-maintained
     * effect-container walk, so `DoAction` gates are found wherever they sit — spell
     * effects, triggered/activated abilities, modes, faces, granted abilities — including
     * containers added after this validator was written.
     */
    private fun validateSuccessCriteria(card: CardDefinition, errors: MutableList<CardValidationError>) {
        val tree = CardSerialization.json.encodeToJsonElement(CardDefinition.serializer(), card)
        forEachJsonObject(tree) { obj ->
            if (obj["type"]?.jsonPrimitive?.contentOrNull != "Gate.DoAction") return@forEachJsonObject
            // encodeDefaults=false: an absent successCriterion field IS the Auto default.
            val criterion = obj["successCriterion"]
            val isAuto = criterion == null ||
                (criterion as? JsonObject)?.get("type")?.jsonPrimitive?.contentOrNull == "SuccessCriterion.Auto"
            if (!isAuto) return@forEachJsonObject

            val actionJson = obj["action"] ?: return@forEachJsonObject
            val action = CardSerialization.json.decodeFromJsonElement(Effect.serializer(), actionJson)
            if (!SuccessCriterion.Auto.canInfer(action)) {
                errors.add(
                    CardValidationError.UninferableSuccessCriterion(
                        cardName = card.name,
                        message = "'${card.name}' has an \"if you do\" gate (Gate.DoAction) whose action " +
                            "('${action.description}') has no shape SuccessCriterion.Auto can infer success from " +
                            "(terminal collection move to a zone, or a single move of Self). " +
                            "Specify an explicit criterion (SuccessCriterion.Always / CollectionNonEmpty)."
                    )
                )
            }
        }
    }

    /** Depth-first visit of every [JsonObject] in [element], including nested arrays. */
    private fun forEachJsonObject(element: JsonElement, visit: (JsonObject) -> Unit) {
        when (element) {
            is JsonObject -> {
                visit(element)
                element.values.forEach { forEachJsonObject(it, visit) }
            }
            is JsonArray -> element.forEach { forEachJsonObject(it, visit) }
            else -> {}
        }
    }

    private fun validateCreatureStats(card: CardDefinition, errors: MutableList<CardValidationError>) {
        if (card.typeLine.isCreature && card.creatureStats == null) {
            errors.add(
                CardValidationError.MissingCreatureStats(
                    cardName = card.name,
                    message = "Creature '${card.name}' is missing power/toughness"
                )
            )
        }
    }

    private fun validateAuraConsistency(card: CardDefinition, errors: MutableList<CardValidationError>) {
        if (card.script.auraTarget != null && !card.typeLine.isAura) {
            errors.add(
                CardValidationError.AuraMissingSubtype(
                    cardName = card.name,
                    message = "Card '${card.name}' has auraTarget but type line doesn't include Aura subtype"
                )
            )
        }
        if (card.typeLine.isAura && card.script.auraTarget == null) {
            errors.add(
                CardValidationError.AuraMissingTarget(
                    cardName = card.name,
                    message = "Card '${card.name}' has Aura subtype but no auraTarget defined in script"
                )
            )
        }
    }

    private fun validateEquipmentConsistency(card: CardDefinition, errors: MutableList<CardValidationError>) {
        if (card.equipCost != null && !card.typeLine.isEquipment) {
            errors.add(
                CardValidationError.EquipmentMissingSubtype(
                    cardName = card.name,
                    message = "Card '${card.name}' has equipCost but type line doesn't include Equipment subtype"
                )
            )
        }
        // A fortify ability attaches only a Fortification (CR 702.67a, 301.6); on anything else it
        // takes the mana and attaches nothing.
        if (card.activatedAbilities.any { it.isFortifyAbility } && !card.typeLine.isFortification) {
            errors.add(
                CardValidationError.FortificationMissingSubtype(
                    cardName = card.name,
                    message = "Card '${card.name}' has a fortify ability but type line doesn't include Fortification subtype"
                )
            )
        }
    }

    /**
     * A planeswalker and a battle each have an intrinsic "enters with this many counters" ability
     * keyed off a number printed on the card — loyalty (CR 306.5b) and defense (CR 310.4b). Omitting
     * the number is silently fatal in the same way for both: the permanent enters with zero counters
     * and state-based actions bin it immediately (CR 704.5i / 704.5v/w), so both are checked here.
     */
    private fun validateEntryCounterNumbers(card: CardDefinition, errors: MutableList<CardValidationError>) {
        if (card.isPlaneswalker && card.startingLoyalty == null) {
            errors.add(
                CardValidationError.MissingPlaneswalkerLoyalty(
                    cardName = card.name,
                    message = "Planeswalker '${card.name}' is missing startingLoyalty"
                )
            )
        }
        if (card.isBattle && card.startingDefense == null) {
            errors.add(
                CardValidationError.MissingBattleDefense(
                    cardName = card.name,
                    message = "Battle '${card.name}' is missing startingDefense"
                )
            )
        }
    }

    /**
     * `KeywordAbility.Gift` only works on a permanent. On a permanent, gift's second ability is a
     * triggered ability that functions on the battlefield (CR 702.174b), which is what the
     * `gift(kind)` DSL derives and what stamps `ChoiceSlot.GIFT_PROMISED` durably. An instant or
     * sorcery instead has "if this spell's gift cost was paid, [effect]" as part of its own
     * resolution — there is no permanent to trigger off and nothing to stamp, so the keyword would
     * offer a `CastWithGift` action whose promise is silently dropped and whose
     * `Conditions.GiftWasPromised` reads false. Those cards use `Patterns.Mechanic.giftSpell`.
     */
    private fun validateGiftKeyword(card: CardDefinition, errors: MutableList<CardValidationError>) {
        val hasGift = card.keywordAbilities.any { it is KeywordAbility.Gift }
        if (hasGift && !card.typeLine.isPermanent) {
            errors.add(
                CardValidationError.GiftKeywordOnNonPermanent(
                    cardName = card.name,
                    message = "'${card.name}' is not a permanent, so KeywordAbility.Gift can never " +
                        "trigger (CR 702.174b). Use Patterns.Mechanic.giftSpell for instants and sorceries."
                )
            )
        }
    }
}

/**
 * Severity of a validation finding. [ERROR]s are structural mistakes that make part of the card
 * a silent no-op (the corpus gate fails on them); [WARNING]s are legal-but-suspicious patterns
 * (cross-resolution reads, unused stores) surfaced for review without failing the build.
 */
enum class LintSeverity { ERROR, WARNING }

/**
 * Validation errors found during card validation.
 */
sealed interface CardValidationError {
    val cardName: String
    val message: String
    val severity: LintSeverity get() = LintSeverity.ERROR

    data class MissingCreatureStats(
        override val cardName: String,
        override val message: String
    ) : CardValidationError

    data class InvalidTargetIndex(
        override val cardName: String,
        val index: Int,
        val maxIndex: Int,
        override val message: String
    ) : CardValidationError

    data class AuraMissingTarget(
        override val cardName: String,
        override val message: String
    ) : CardValidationError

    data class AuraMissingSubtype(
        override val cardName: String,
        override val message: String
    ) : CardValidationError

    data class EquipmentMissingSubtype(
        override val cardName: String,
        override val message: String
    ) : CardValidationError

    data class FortificationMissingSubtype(
        override val cardName: String,
        override val message: String
    ) : CardValidationError

    data class MissingPlaneswalkerLoyalty(
        override val cardName: String,
        override val message: String
    ) : CardValidationError

    data class MissingBattleDefense(
        override val cardName: String,
        override val message: String
    ) : CardValidationError

    data class UninferableSuccessCriterion(
        override val cardName: String,
        override val message: String
    ) : CardValidationError

    /** A pipeline-variable read whose name is written nowhere on the card — a typo / silent no-op. */
    data class UnresolvedPipelineRead(
        override val cardName: String,
        override val message: String
    ) : CardValidationError

    /** A read whose only writer comes later in the same resolution's pipeline. */
    data class PipelineReadBeforeWrite(
        override val cardName: String,
        override val message: String
    ) : CardValidationError {
        override val severity: LintSeverity get() = LintSeverity.WARNING
    }

    /** A read satisfied only by a writer in a different ability's resolution. */
    data class CrossScopePipelineRead(
        override val cardName: String,
        override val message: String
    ) : CardValidationError {
        override val severity: LintSeverity get() = LintSeverity.WARNING
    }

    /** An explicitly named store that no step on the card ever reads. */
    data class OrphanPipelineWrite(
        override val cardName: String,
        override val message: String
    ) : CardValidationError {
        override val severity: LintSeverity get() = LintSeverity.WARNING
    }

    /** A `BoundVariable` name that matches no target-requirement id in the owning ability. */
    data class UnknownTargetBinding(
        override val cardName: String,
        override val message: String
    ) : CardValidationError

    /**
     * A bare `BoundVariable` read of a target requirement that spans more than one slot of the
     * chosen-target list ("two target creatures", "one or two target …", `unlimited`, a
     * `dynamicMaxCount`). Those targets are keyed per slot, so the bare binding resolves to nothing
     * and the effect silently does nothing — read them with `ForEachTargetEffect` over
     * `EffectTarget.ContextTarget(0)` instead.
     */
    data class MultiSlotTargetBinding(
        override val cardName: String,
        override val message: String
    ) : CardValidationError

    /** A choice-slot read (`CastChoiceMade`, `HasChosenColor`, …) with no declaring ability. */
    data class UndeclaredChoiceSlotRead(
        override val cardName: String,
        override val message: String
    ) : CardValidationError

    /** `KeywordAbility.Gift` on an instant or sorcery, where it can never trigger (CR 702.174b). */
    data class GiftKeywordOnNonPermanent(
        override val cardName: String,
        override val message: String
    ) : CardValidationError

    /** A `SourceChosenModeIs` id that matches no declared `EntersWithChoice` mode option. */
    data class UnknownModeId(
        override val cardName: String,
        override val message: String
    ) : CardValidationError

    /**
     * A string field whose name follows the pipeline-variable naming conventions but whose
     * `(type, field)` pair is not classified in [CardLinter]'s dataflow registry — classify
     * it (READ/WRITE + namespace) or list it as a known non-dataflow field.
     */
    data class UnclassifiedDataflowField(
        override val cardName: String,
        override val message: String
    ) : CardValidationError

    /**
     * A `TargetChooser` target requirement in a context that doesn't route the selection to the
     * named player. `Opponent` and `ControllingOpponent` are honored on activated and triggered
     * abilities and on a non-modal spell's printed targets (each pins the deciding opponent before
     * raising the decision), `Random` on abilities only (the engine draws the target),
     * `TriggeringPlayer` and `ControllerOfTriggeringEntity` on triggered ones only. Anywhere else (a
     * mode, a kicker target, a saga chapter) the controller would silently pick the target instead. Fail at card
     * load rather than mis-resolve.
     */
    data class UnsupportedOpponentChooser(
        override val cardName: String,
        override val message: String
    ) : CardValidationError

    /**
     * A `TargetObject` whose dynamic target count matches no printed wording: "X target …" is exact
     * (`dynamicMinCount` = `dynamicMaxCount`), "up to X target …" is `dynamicMaxCount` + `optional`.
     * See `CardLinter.checkDynamicTargetCounts` for the rejected shapes.
     */
    data class AmbiguousDynamicTargetCount(
        override val cardName: String,
        override val message: String
    ) : CardValidationError

    /**
     * An `EntityMatches` condition naming an entity role the `ConditionEvaluator` doesn't
     * dispatch (anything outside Self / EnchantedPermanent / EnchantedCreature / EquippedCreature /
     * ContextTarget / TriggeringEntity / SacrificedAsCost / …). The evaluator answers `false` for such a role, so the
     * condition would be a silent constant — fail at card load instead.
     */
    data class UnsupportedEntityMatchesRole(
        override val cardName: String,
        override val message: String
    ) : CardValidationError

    /**
     * An `EntityMatches` over a sacrificed permanent (`SacrificedAsCost`) whose filter uses a predicate
     * the record kept of that permanent can't answer. The evaluator would read it as "no".
     */
    data class UnansweredByLastKnownInformation(
        override val cardName: String,
        override val message: String
    ) : CardValidationError

    /**
     * A `GroupFilter` scoped to `Scope.AttachedTo` ("enchanted/equipped creature") on a card that
     * can never be attached to anything. The engine resolves attach-scope only by walking the
     * permanents attached to a host, so on a non-Aura/non-Equipment the filter matches nothing and
     * whatever it gated is a silent no-op.
     */
    data class AttachedScopeGrantOnNonAttachment(
        override val cardName: String,
        override val message: String
    ) : CardValidationError

    /**
     * A trigger about the enchanted/equipped permanent whose effect names that permanent as the
     * attachment's *current* host. The Aura or Equipment can move before the trigger resolves, and
     * the effect then lands on a permanent the trigger never saw.
     */
    data class AttachedTriggerRereadsHost(
        override val cardName: String,
        override val message: String
    ) : CardValidationError

    /**
     * A face that lists `Keyword.PROWESS` without the noncreature-cast trigger that makes it do
     * anything — the keyword alone is display-only; the `prowess()` builder adds both.
     */
    data class ProwessWithoutTrigger(
        override val cardName: String,
        override val message: String
    ) : CardValidationError

    /**
     * A `GrantActivatedAbility` or `GrantTriggeredAbility` that is a direct part of a
     * `CompositeStaticAbility`. No reader looks for one there, so the ability is never offered or
     * never triggers.
     */
    data class UnreadAbilityGrantInComposite(
        override val cardName: String,
        override val message: String
    ) : CardValidationError

    /**
     * `Player.Candidate` where no player or object is under consideration, so it names nobody: a count
     * reads 0 and a comparison with it is always the same.
     */
    data class UnboundCandidate(
        override val cardName: String,
        override val message: String
    ) : CardValidationError

    /** A face that lists `Keyword.CASCADE` without the "when you cast this spell" trigger that cascades. */
    data class CascadeWithoutTrigger(
        override val cardName: String,
        override val message: String
    ) : CardValidationError

    /**
     * An activated ability that adds mana without `isManaAbility = true`. CR 605.1a makes the
     * classification a consequence of the ability rather than a choice, and the engine keys the
     * whole tap-for-mana pipeline off the flag — so an unflagged one silently uses the stack and
     * is invisible to the mana solver.
     */
    data class UnflaggedManaAbility(
        override val cardName: String,
        override val message: String
    ) : CardValidationError

    /**
     * The mirror of [UnflaggedManaAbility]: an activated ability flagged `isManaAbility = true`
     * that CR 605.1a disqualifies — it targets, it is a loyalty ability, or its cost or effect
     * moves a card to or from a library. The library clause entered 605.1a in the August 7, 2026
     * update, which is what makes this direction worth failing on: a card can be correctly flagged
     * when written and be wrong later, and nothing about the flag is visible at a glance.
     */
    data class MisflaggedManaAbility(
        override val cardName: String,
        override val message: String
    ) : CardValidationError
}
