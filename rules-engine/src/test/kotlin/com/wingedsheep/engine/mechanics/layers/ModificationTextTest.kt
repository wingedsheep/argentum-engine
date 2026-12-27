package com.wingedsheep.engine.mechanics.layers

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.scripting.text.TextReplaceable
import com.wingedsheep.sdk.scripting.text.TextReplacer
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe
import java.lang.classfile.ClassFile
import java.lang.classfile.instruction.FieldInstruction
import java.lang.classfile.instruction.InvokeInstruction
import java.lang.reflect.Field
import java.lang.reflect.Modifier
import java.lang.reflect.ParameterizedType
import java.lang.reflect.Type
import java.lang.reflect.WildcardType

/**
 * A static ability lowered to a [Modification] keeps the words of its card: a color, a creature or land
 * type, a filter, an amount, a nested ability. A text-changing effect on that card has to reach them
 * (CR 612.1), and [TextReplaceable]'s default is "nothing to rewrite", so a new modification that forgets
 * a word silently keeps the printed one. This makes forgetting fail, per field; TextReplacementCoverageTest
 * does the same for the SDK's types.
 */
class ModificationTextTest : FunSpec({

    test("every modification rewrites every field that can hold a word") {
        val forgotten = types.flatMap { type ->
            val read = fieldsReadByRewrite(type)
            type.instanceFields().filter { holdsWord(it) && it.name !in read }.map { "${type.simpleName}.${it.name}" }
        }.filterNot { it in notWords }.sorted()
        withClue("Rewrite in applyTextReplacement, or name the reason in notWords:\n${forgotten.joinToString("\n")}") {
            forgotten.shouldBeEmpty()
        }
    }

    test("the exceptions still exist") {
        (notWords.keys - types.flatMap { type -> type.instanceFields().map { "${type.simpleName}.${it.name}" } }.toSet()).shouldBeEmpty()
    }

    test("a modification without the changed word is the same instance") {
        val pink = object : TextReplacer {
            override fun replaceCreatureType(subtype: String) = if (subtype.equals("Elf", ignoreCase = true)) "Goblin" else subtype
            override fun replaceSubtype(subtype: Subtype) = Subtype(replaceCreatureType(subtype.value))
            override fun replaceColor(color: Color) = if (color == Color.RED) Color.BLUE else color
        }
        val untouched = listOf(
            Modification.GrantKeyword("PROTECTION_FROM_GREEN"), Modification.SetAllSubtypes(setOf("Aura")),
            Modification.ChangeColor(Color.entries.map { it.name }.toSet()), Modification.ModifyPowerToughness(1, 1),
            Modification.GrantHexproofFrom(setOf("HEXPROOF_FROM_WHITE")),
        )
        untouched.filter { it.applyTextReplacement(pink) !== it }.shouldBeEmpty()
        Modification.GrantKeyword("CANT_BE_TARGETED_BY_SUBTYPE_SPELLS_ELF").applyTextReplacement(pink) shouldBe
            Modification.GrantKeyword("CANT_BE_TARGETED_BY_SUBTYPE_SPELLS_GOBLIN")
    }
})

/** Strings that aren't a color or a subtype in the card's text, with the reason (CR 612.2). */
private val notWords: Map<String, String> = mapOf(
    "AddType.type" to "a card type",
    "RemoveType.type" to "a card type",
    "SetCardTypes.types" to "card types",
    "GrantProtectionFromCardType.cardType" to "a card type",
    "SetName.name" to "a name (CR 612.2)",
    "ContinuousEffectData.groupId" to "an engine id",
    "ChangeController.newControllerId" to "a player",
    "SetMustAttackOtherThan.playerId" to "a player",
    "SwitchPowerToughness.targetId" to "an object",
    "SetCreatureSubtypesFrom.source" to "an object",
    "GrantKeywordsOfCards.requiredCounter" to "a kind of counter",
)

private val types: List<Class<*>> = buildList {
    fun add(type: Class<*>) {
        if (type.isInterface) type.permittedSubclasses.orEmpty().forEach(::add) else add(element = type)
    }
    add(Modification::class.java)
    addAll(listOf(ContinuousEffectData::class.java, Modification.CrossZoneReach::class.java, Modification.OffBattlefieldReach::class.java))
}

private fun Class<*>.instanceFields() = declaredFields.filterNot { Modifier.isStatic(it.modifiers) }

private fun holdsWord(field: Field): Boolean = holdsWord(field.genericType)

/** Any string may spell a word here (a projected keyword, a color, a type), and so may anything rewritten itself. */
private fun holdsWord(type: Type): Boolean = when (type) {
    is ParameterizedType -> type.actualTypeArguments.any(::holdsWord)
    is WildcardType -> type.upperBounds.any(::holdsWord)
    String::class.java, Color::class.java, Subtype::class.java -> true
    is Class<*> -> TextReplaceable::class.java.isAssignableFrom(type) || type.methods.any { it.name == REWRITE }
    else -> false
}

private const val REWRITE = "applyTextReplacement"

private fun fieldsReadByRewrite(type: Class<*>): Set<String> {
    val methods = type.getResourceAsStream("/${type.name.replace('.', '/')}.class")!!.use { ClassFile.of().parse(it.readBytes()) }
        .methods().filter { it.methodName().stringValue() == REWRITE }
    return methods.flatMap { it.code().map { code -> code.toList() }.orElse(emptyList()) }.mapNotNull {
        when (it) {
            is FieldInstruction -> it.name().stringValue()
            is InvokeInstruction -> it.name().stringValue().takeIf { name -> name.startsWith("get") }
                ?.removePrefix("get")?.replaceFirstChar(Char::lowercase)
            else -> null
        }
    }.toSet()
}
