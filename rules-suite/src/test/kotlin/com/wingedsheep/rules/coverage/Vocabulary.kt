package com.wingedsheep.rules.coverage

import com.wingedsheep.sdk.scripting.effects.Effect
import java.io.File
import java.lang.reflect.Modifier
import java.util.Collections
import java.util.IdentityHashMap
import java.util.concurrent.ConcurrentHashMap
import java.util.jar.JarFile

/**
 * The engine's vocabulary, and how much of it the suite's own cards use.
 *
 * Everything a card can say is a leaf of a sealed SDK type: an effect, a static ability, a trigger
 * event, a condition, a cost, a filter predicate. [record] walks a card a test puts into a game and
 * notes every leaf in it, so after a full run [unused] is what no test touched. A leaf can't
 * hide: a new one shows up here the moment it compiles.
 */
object Vocabulary {
    private const val SDK = "com.wingedsheep.sdk."
    private val used: MutableSet<Class<*>> = ConcurrentHashMap.newKeySet()

    val leaves: Set<Class<*>> by lazy {
        sdkClasses().filter { it.isSealed }.flatMap(::leavesOf).toSet()
    }

    val unused: List<String>
        get() = (leaves - used).map(::label).filter { it !in EXEMPT }.sorted()

    /** Notes every SDK type reachable from [root]: a card, or a value handed straight to the engine. */
    fun record(root: Any) {
        val seen = Collections.newSetFromMap(IdentityHashMap<Any, Boolean>())
        val queue = ArrayDeque(listOf(root))
        while (queue.isNotEmpty()) {
            val value = queue.removeLast()
            if (!seen.add(value)) continue
            when (value) {
                is Iterable<*> -> value.filterNotNullTo(queue)
                is Map<*, *> -> { value.keys.filterNotNullTo(queue); value.values.filterNotNullTo(queue) }
                else -> if (value.javaClass.name.startsWith(SDK)) {
                    used += value.javaClass
                    fieldsOf(value.javaClass).mapNotNullTo(queue) { it.get(value) }
                }
            }
        }
    }

    /** `Effect: DrawCardsEffect`, i.e. the sealed family and the leaf's own name. */
    private fun label(leaf: Class<*>): String {
        var root: Class<*> = leaf
        while (true) {
            root = (listOfNotNull(root.superclass) + root.interfaces)
                .firstOrNull { it.isSealed && it.name.startsWith(SDK) } ?: break
        }
        return "${root.simpleName}: ${leaf.name.substringAfterLast('.').replace('$', '.')}"
    }

    private val fieldCache = ConcurrentHashMap<Class<*>, List<java.lang.reflect.Field>>()

    private fun fieldsOf(type: Class<*>) = fieldCache.getOrPut(type) {
        generateSequence(type) { it.superclass }.takeWhile { it.name.startsWith(SDK) }
            .flatMap { it.declaredFields.asSequence() }
            .filter { !Modifier.isStatic(it.modifiers) && !it.type.isPrimitive }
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
