package com.wingedsheep.rules.coverage

import com.wingedsheep.mtg.sets.MtgSetCatalog
import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.scripting.effects.Effect
import java.io.File
import java.lang.reflect.Field
import java.lang.reflect.Modifier
import java.util.Collections
import java.util.IdentityHashMap
import java.util.concurrent.ConcurrentHashMap
import java.util.jar.JarFile

/**
 * The engine's vocabulary, and how much of it the suite's own cards use.
 *
 * Everything a card can say is made of two things, and after a full run [unused] is what no test touched:
 *  - **Building blocks**: the leaves of the sealed SDK types (an effect, a static ability, a trigger
 *    event, a condition, a cost, a filter predicate). All of them need a rule.
 *  - **Options**: the values of the enums they take, their on/off switches, and the details they may
 *    leave out. Those need a rule as soon as one real card uses them.
 *
 * [record] walks a card a test puts into a game and notes both, so nothing can hide: a new building
 * block shows up here the moment it compiles, a new option the moment a card is written with it.
 */
object Vocabulary {
    private const val SDK = "com.wingedsheep.sdk."
    private val used = Words()

    /** Notes every SDK type and option reachable from [root]: a card, or a value handed straight to the engine. */
    fun record(root: Any) = used.record(root)

    val unused: List<String>
        get() {
            val leaves = sdkClasses().filter { it.isSealed }.flatMap(::leavesOf).toSet()
            val real = Words().apply { MtgSetCatalog.all.forEach { set -> set.cards.forEach(::record) } }
            return ((leaves - used.leaves).map(::label) +
                (real.options - used.options).filter { it.substringBefore('.') !in PARAMETERS }.map { "Option: $it" })
                .filter { it !in EXEMPT }.sorted()
        }

    private class Words {
        val leaves: MutableSet<Class<*>> = ConcurrentHashMap.newKeySet()
        val options: MutableSet<String> = ConcurrentHashMap.newKeySet()

        fun record(root: Any) {
            val seen = Collections.newSetFromMap(IdentityHashMap<Any, Boolean>())
            val queue = ArrayDeque(listOf(root))
            while (queue.isNotEmpty()) {
                val value = queue.removeLast()
                if (!seen.add(value)) continue
                when (value) {
                    is Enum<*> -> if (value.declaringJavaClass.name.startsWith(SDK)) options += option(value)
                    is String -> flagNames[value]?.let { options += it }
                    is Iterable<*> -> value.filterNotNullTo(queue)
                    is Map<*, *> -> { value.keys.filterNotNullTo(queue); value.values.filterNotNullTo(queue) }
                    else -> if (value.javaClass.name.startsWith(SDK)) {
                        leaves += value.javaClass
                        for (field in fieldsOf(value.javaClass)) {
                            val held = field.get(value) ?: continue
                            if (held is Boolean) options += "${nameOf(field.declaringClass)}.${field.name} = $held" else queue += held
                        }
                    }
                }
            }
        }
    }

    private fun option(value: Enum<*>) = "${value.declaringJavaClass.simpleName}.${value.name}"

    /** Keyword-granting text holds its [AbilityFlag] by name. */
    private val flagNames = AbilityFlag.entries.associate { it.name to option(it) }

    private fun nameOf(type: Class<*>) = type.name.substringAfterLast('.').replace('$', '.')

    /** `Effect: DrawCardsEffect`, i.e. the sealed family and the leaf's own name. */
    private fun label(leaf: Class<*>): String {
        var root: Class<*> = leaf
        while (true) {
            root = (listOfNotNull(root.superclass) + root.interfaces)
                .firstOrNull { it.isSealed && it.name.startsWith(SDK) } ?: break
        }
        return "${root.simpleName}: ${nameOf(leaf)}"
    }

    private val fieldCache = ConcurrentHashMap<Class<*>, List<Field>>()

    private fun fieldsOf(type: Class<*>) = fieldCache.getOrPut(type) {
        generateSequence(type) { it.superclass }.takeWhile { it.name.startsWith(SDK) }
            .flatMap { it.declaredFields.asSequence() }
            .filter { !Modifier.isStatic(it.modifiers) && (!it.type.isPrimitive || it.type == Boolean::class.javaPrimitiveType) }
            .onEach { it.isAccessible = true }
            .toList()
    }

    private fun leavesOf(type: Class<*>): List<Class<*>> =
        if (type.isSealed) type.permittedSubclasses.flatMap(::leavesOf) else listOf(type)

    private fun sdkClasses(): List<Class<*>> {
        val location = File(Effect::class.java.protectionDomain.codeSource.location.toURI())
        val names = if (location.isDirectory) {
            location.walk().filter { it.extension == "class" }
                .map { it.relativeTo(location).path.removeSuffix(".class").replace(File.separatorChar, '.') }.toList()
        } else {
            JarFile(location).use { jar ->
                jar.entries().toList().filter { it.name.endsWith(".class") }
                    .map { it.name.removeSuffix(".class").replace('/', '.') }
            }
        }
        return names.map { Class.forName(it, false, Effect::class.java.classLoader) }
    }

    /** Options the engine only passes along or compares, so one value works as well as the next. */
    private val PARAMETERS = setOf("ManaType", "Phase", "Step", "Rarity", "ScryfallMetadata")

    /**
     * Leaves no card can carry, because only the engine builds them while carrying out a keyword or
     * a special action. Each names the rule elsewhere in this suite that depends on it.
     */
    val EXEMPT: Map<String, String> = mapOf(
        "Duration: Duration.WhileSourceEncodedOnAffected" to "cipher",
        "Effect: BecomeCrewedEffect" to "crewing a Vehicle",
        "Effect: EmitClashedEventEffect" to "the trigger 'you clash'",
        "Effect: EmitConnivedEventEffect" to "the trigger 'a creature connives'",
        "Effect: EmitDiscoveredEventEffect" to "the trigger 'you discover'",
        "Effect: EmitExploredEventEffect" to "the trigger 'a creature explores'",
        "Effect: EmitKeywordCostPaidEventEffect" to "the triggers for foraging and collecting evidence",
        "Effect: EmitScriedEventEffect" to "the trigger 'you scry'",
        "Effect: EmitSurveiledEventEffect" to "the trigger 'you surveil'",
        "Effect: EncodeOnCreatureEffect" to "cipher",
        "Effect: LevelUpClassEffect" to "Classes gaining a level",
        "Effect: MarkEnduringReturnEffect" to "enduring",
        "Effect: ResumeDelayedSpellEffect" to "a spell exiled with delay counters",
        "Effect: StormCopyEffect" to "storm",
        "Effect: WardCounterEffect" to "ward",
        "Effect: WarpExileEffect" to "warp",
        "Condition: SourceForetoldOnPriorTurn" to "foretell",
        "Condition: SourcePlottedOnPriorTurn" to "plot",
        "EffectTarget: EffectTarget.SpecificEntity" to "delayed triggers that remember an object",
        "Gate: Gate.OnceEachTurn" to "'do this only once each turn'",
        "ManaRestriction: ManaRestriction.SpecificCard" to "spending noted mana",
        "Scope: Scope.Specific" to "effects on 'that creature' or what this is attached to",
        "EventPattern: EventPattern.CardPlayedFromPermissionEvent" to "playing a card from exile",
        "EventPattern: EventPattern.StateConditionMetEvent" to "state triggers",
    )
}
