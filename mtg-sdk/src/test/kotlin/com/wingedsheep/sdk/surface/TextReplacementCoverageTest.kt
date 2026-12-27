package com.wingedsheep.sdk.surface

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.ManaSymbol
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.text.TextReplaceable
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import java.lang.classfile.ClassFile
import java.lang.classfile.ClassModel
import java.lang.classfile.instruction.FieldInstruction
import java.lang.classfile.instruction.InvokeInstruction
import java.lang.reflect.Field
import java.lang.reflect.Modifier
import java.lang.reflect.ParameterizedType
import java.lang.reflect.Type
import java.lang.reflect.WildcardType

/**
 * A text-changing effect (Artificial Evolution, Mind Bend) rewrites a card by asking each SDK type to
 * rewrite its children, and [TextReplaceable]'s default is "nothing to rewrite". A type that holds a
 * color, a creature type, a filter, an amount or a nested effect and forgets one of them silently keeps
 * the printed word: "can't be blocked by Elves" keeps saying Elves. This makes forgetting fail, per field.
 */
class TextReplacementCoverageTest : FunSpec({

    test("every SDK type rewrites every field that can hold a word") {
        val forgotten = wordTypes
            .filter(::isRewritten)
            .flatMap { type ->
                val read = fieldsReadByRewrite(type)
                type.instanceFields().filter { holdsWord(it) && it.name !in read }.map { "${nameOf(type)}.${it.name}" }
            }
            .filterNot { it in notWords || it in namesAMechanic }
            .sorted()
        withClue("Rewrite in applyTextReplacement, or name the reason in notWords:\n${forgotten.joinToString("\n")}") {
            forgotten.shouldBeEmpty()
        }
    }

    test("every SDK type that can hold a word can be rewritten") {
        val stuck = wordTypes.filter { it.`package`.name.startsWith("com.wingedsheep.sdk.scripting") }.filterNot(::isRewritten).map(::nameOf).filterNot { it in notWhole }.sorted()
        withClue("Make these TextReplaceable, or name the reason in notWhole:\n${stuck.joinToString("\n")}") {
            stuck.shouldBeEmpty()
        }
    }

    test("the exceptions still exist") {
        val fields = wordTypes.flatMap { type -> type.instanceFields().map { "${nameOf(type)}.${it.name}" } }
        (notWords.keys - fields.toSet()).shouldBeEmpty()
        (namedByFilter - fields.toSet()).shouldBeEmpty()
        (namesAMechanic - fields.toSet()).shouldBeEmpty()
        (notWhole.keys - wordTypes.map(::nameOf).toSet()).shouldBeEmpty()
    }
})

/** Fields that hold a color or a type but no word of the card's text, with the reason (CR 612.2). */
private val notWords: Map<String, String> = mapOf(
    "AddManaEffect.color" to "prints a mana symbol",
    "AddDynamicManaEffect.allowedColors" to "prints mana symbols",
    "AdditionalManaOnTap.color" to "prints a mana symbol",
    "AdditionalManaOnSourceTap.color" to "prints a mana symbol",
    "ManaColorSet.Specific.colors" to "prints mana symbols",
    "PayLifeForColoredMana.color" to "\"for each {B} in a cost\"",
    "PayDynamicManaCostEffect.rewardedColors" to "\"for each {B} or {R} spent this way\"",
    "DynamicAmount.ManaSpentOnX.color" to "\"the amount of {B} spent on X\"",
    "OverrideEnchantedLandManaColor.color" to "the color chosen as the Aura entered",
    "EntersWithCharacteristics.creatureSubtypes" to "the assimilate keyword supplies Borg",
    "CardPredicate.HasBasicLandType.landType" to "one of the five answers to \"a basic land type\"",
    "GroupFilter.chosenSubtypeKey" to "names a stored choice",
    "KeywordAbility.CompanionAbility.condition" to "read of the deck, before the game",
)

/** Keyword fields that name a mechanic (ninjutsu, wither, convoke), never a landwalk: the only keywords with a word inside. */
private val namesAMechanic: Set<String> = setOf(
    "ActivatedAbility.keyword",
    "AddDynamicCountersEffect.fromKeyword",
    "BlockingAssumption.BlockerHas.keyword",
    "CastFromCollectionWithoutPayingCostEffect.castUsing",
    "DamageAsThoughSourceHad.keyword",
    "DynamicAmount.DraftCount.removedKeyword",
    "EmitKeywordCostPaidEventEffect.keyword",
    "EmitKeywordCounterEventEffect.keyword",
    "EntityNumericProperty.KeywordValue.keyword",
    "EventPattern.AbilityActivatedEvent.keywords",
    "EventPattern.KeywordCostPaidEvent.keyword",
    "FreeKeywordCosts.keyword",
    "GrantEvasionKeywordEffect.keyword",
    "GrantKeywordToOwnSpells.keyword",
    "GrantKeywordVariantsSharedByGroupEffect.keyword",
    "GrantNextSpellKeywordEffect.keyword",
    "GrantSpellKeywordEffect.keyword",
    "IterationSpace.KeywordCounterKinds.keywords",
    "ManaRestriction.SpellsWithKeywordOnly.keyword",
    "MayCastSelfFromZones.castUsing",
    "ModifyCounterPlacement.fromKeyword",
    "ModifySpellCost.castUsing",
    "PayOrSufferEffect.keyword",
    "ReduceActivatedAbilityCost.keyword",
    "SuppressTargetingKeywordForGroup.keyword",
    "TriggeringEntityWasCast.castUsing",
) + SdkSurface.classes
    // Each parameterized ability's own keyword.
    .filter { type -> type != KeywordAbility.Simple::class.java && type.instanceFields().any { it.name == "keyword" } }
    .map { "${nameOf(it)}.keyword" }.filter { it.startsWith("KeywordAbility.") }

/** Types nothing rewrites as a whole, with the reason. */
private val notWhole: Map<String, String> = mapOf(
    "ClassLevelAbility" to "each ability is read on its own",
    "SagaChapterAbility" to "read as the chapter's triggered ability",
    "AlternativePaymentChoice" to "the player's choice, not text",
    "ConvokePayment" to "the player's choice, not text",
    "BeginOnBattlefield" to "read of the opening hand",
    "CompanionCondition.DistinctNames" to "read of the deck",
    "CompanionCondition.EachCard" to "read of the deck",
    "CompanionCondition.ShareACardType" to "read of the deck",
)

/** Effects whose object can be named by a filter ([EffectTarget.GroupRef], [EffectTarget.LastDamageSourceController]). */
private val namedByFilter = setOf(
    "DealDamageEffect.target", "MoveChosenCountersToTargetEffect.source", "MoveUntilSourceLeavesEffect.target",
)

/** Text spelled as a string: a projected keyword, a color, a creature type or a basic land type, or a choice of those. */
private val spelled = Regex(
    "keyword|color|subtype|creatureType|landType|excludedTypes|replacementType|retainedTypes|quality|options", RegexOption.IGNORE_CASE
)

/** Symbols are never words (CR 612.2), so a cost holds none. */
private val symbols = listOf(ManaCost::class.java, ManaSymbol::class.java)

private val sdkTypes = SdkSurface.classes.filter { type ->
    !type.isEnum && type != Subtype::class.java && symbols.none { it.isAssignableFrom(type) }
}

/** The SDK types that hold a word, directly or in something they hold. */
private val wordTypes: Set<Class<*>> = run {
    val found = linkedSetOf<Class<*>>()
    while (found.addAll(sdkTypes.filter { it !in found && it.instanceFields().any { field -> holdsWord(field, found) } })) Unit
    found
}

private fun Class<*>.instanceFields() = declaredFields.filterNot { Modifier.isStatic(it.modifiers) }

private fun nameOf(type: Class<*>) = type.name.removePrefix(type.`package`.name + ".").replace('$', '.')

private fun holdsWord(field: Field, found: Set<Class<*>> = wordTypes): Boolean =
    "${nameOf(field.declaringClass)}.${field.name}" in namedByFilter || holdsWord(field.genericType, found) ||
        ("java.lang.String" in field.genericType.typeName && spelled.containsMatchIn(field.name))

private fun holdsWord(type: Type, found: Set<Class<*>>): Boolean = when (type) {
    is ParameterizedType -> type.actualTypeArguments.any { holdsWord(it, found) }
    is WildcardType -> type.upperBounds.any { holdsWord(it, found) }
    Color::class.java, Subtype::class.java, Keyword::class.java -> true
    // Every other effect names its object without words: namedByFilter.
    EffectTarget::class.java -> false
    is Class<*> -> type.name.startsWith("com.wingedsheep.sdk") && found.any { type.isAssignableFrom(it) }
    else -> false
}

private const val REWRITE = "applyTextReplacement"

private fun isRewritten(type: Class<*>) = type.methods.any { it.name == REWRITE }

/** The fields [type]'s rewrite reads, itself or through a helper of its own, its family's or its file's. */
private fun fieldsReadByRewrite(type: Class<*>): Set<String> {
    val read = mutableSetOf<String>()
    val visited = mutableSetOf<Pair<String, String>>()
    fun visit(owner: Class<*>, method: String) {
        if (!visited.add(owner.name to method) || method.startsWith("copy")) return
        val calls = bytecode(owner).methods()
            .filter { it.methodName().stringValue() == method }
            .flatMap { it.code().map { code -> code.toList() }.orElse(emptyList()) }
        for (call in calls) when (call) {
            is FieldInstruction -> if (call.owner().asInternalName() == type.internalName) read += call.name().stringValue()
            is InvokeInstruction -> {
                val name = call.name().stringValue()
                val target = call.owner().asInternalName()
                val next = (type.family() + owner).find { it.internalName == target } ?: helperFile(target) ?: continue
                if (name.startsWith("get")) read += name.removePrefix("get").replaceFirstChar { it.lowercase() }
                visit(next, name)
            }
            else -> Unit
        }
    }
    type.family().forEach { visit(it, REWRITE) }
    return read
}

private val Class<*>.internalName get() = name.replace('.', '/')

private fun Class<*>.family(): List<Class<*>> =
    listOf(this) + (listOfNotNull(superclass) + interfaces).filter { it.name.startsWith("com.wingedsheep.sdk") && it != TextReplaceable::class.java }
        .flatMap { it.family() }

private fun helperFile(internalName: String): Class<*>? = internalName
    .takeIf { it.startsWith("com/wingedsheep/sdk/scripting/") && it.endsWith("Kt") }
    ?.let { Class.forName(it.replace('/', '.')) }

private val parsed = mutableMapOf<Class<*>, ClassModel>()

private fun bytecode(type: Class<*>): ClassModel = parsed.getOrPut(type) {
    type.getResourceAsStream("/${type.internalName}.class")!!.use { ClassFile.of().parse(it.readBytes()) }
}
