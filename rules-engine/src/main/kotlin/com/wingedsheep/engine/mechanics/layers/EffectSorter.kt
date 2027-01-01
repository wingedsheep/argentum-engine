package com.wingedsheep.engine.mechanics.layers

import com.wingedsheep.sdk.core.Keyword

/**
 * The earliest layer each multi-layer effect applies in, and the earliest each of its sets of
 * objects is used in (CR 613.6).
 */
internal class EffectStarts(effects: Iterable<ContinuousEffect>) {
    private val firstLayers = HashMap<EffectGroup, Layer>()
    private val firstLayersOfSets = HashMap<AffectedGroup, Layer>()

    init {
        effects.forEach(::add)
    }

    fun add(effect: ContinuousEffect) {
        val affected = effect.affectedGroup ?: return
        firstLayers.merge(affected.effect, effect.layer, ::minOf)
        firstLayersOfSets.merge(affected, effect.layer, ::minOf)
    }

    /**
     * Whether [effect] is part of one that began to apply before Layer 6. It goes on "even if the
     * ability generating the effect is removed during this process" (CR 613.6), so no change of
     * abilities can end it.
     */
    fun startedBeforeAbility(effect: ContinuousEffect): Boolean =
        effect.group?.let(firstLayers::get)?.isBeforeAbility() == true

    /**
     * Whether the objects [effect] applies to were settled before Layer 6, so that no change of
     * abilities can move them. A part of an effect that [startedBeforeAbility] may still name objects
     * no earlier part did ("this creature is black and creatures with flying have haste").
     */
    fun choseObjectsBeforeAbility(effect: ContinuousEffect): Boolean =
        effect.affectedGroup?.let(firstLayersOfSets::get)?.isBeforeAbility() == true

    companion object {
        /** [startedBeforeAbility] for one of the effects [printed] on a single permanent. */
        fun startsBeforeAbility(effect: ContinuousEffectData, printed: List<ContinuousEffectData>): Boolean =
            effect.groupId != null && printed.any { it.groupId == effect.groupId && it.layer.isBeforeAbility() }

        private fun Layer.isBeforeAbility() = ordinal < Layer.ABILITY.ordinal
    }
}

/**
 * Sorts continuous effects by layer, sublayer, dependency, and timestamp (Rule 613).
 */
internal class EffectSorter {

    fun sortByLayerAndDependency(
        effects: List<ContinuousEffect>
    ): List<ContinuousEffect> {
        val byLayer = effects.groupBy { it.layer }
        val starts = EffectStarts(effects)
        val result = mutableListOf<ContinuousEffect>()

        for (layer in Layer.entries) {
            val layerEffects = byLayer[layer] ?: continue

            if (layer == Layer.TEXT || layer == Layer.TYPE) {
                // TypeLayerPass finds Layer 4's dependencies by trial application as it applies it.
                result.addAll(layerEffects.sortedBy { it.timestamp })
            } else if (layer == Layer.POWER_TOUGHNESS) {
                val bySublayer = layerEffects.groupBy { it.sublayer }
                for (sublayer in Sublayer.entries) {
                    val sublayerEffects = bySublayer[sublayer] ?: continue
                    result.addAll(sortByDependencyAndTimestamp(sublayerEffects, starts))
                }
            } else {
                result.addAll(sortByDependencyAndTimestamp(layerEffects, starts))
            }
        }

        return result
    }

    private fun sortByDependencyAndTimestamp(
        effects: List<ContinuousEffect>,
        starts: EffectStarts
    ): List<ContinuousEffect> {
        if (effects.size <= 1) return effects

        val dependencies = mutableMapOf<ContinuousEffect, Set<ContinuousEffect>>()

        for (effectA in effects) {
            val dependsOn = mutableSetOf<ContinuousEffect>()
            val started = starts.startedBeforeAbility(effectA)
            val readKeywords = keywordsRead(effectA, starts)
            for (effectB in effects) {
                if (effectA === effectB) continue
                if (dependsOn(effectA, effectB, starts, started, readKeywords)) {
                    dependsOn.add(effectB)
                }
            }
            dependencies[effectA] = dependsOn
        }

        // Topological sort with timestamp as tiebreaker
        // Use identity-based tracking to avoid deduplicating equal-but-distinct effects
        val result = mutableListOf<ContinuousEffect>()
        val remaining = effects.toMutableList()

        while (remaining.isNotEmpty()) {
            val ready = remaining.filter { effect ->
                dependencies[effect]?.none { dep -> remaining.any { it === dep } } ?: true
            }.sortedBy { it.timestamp }

            if (ready.isEmpty()) {
                result.addAll(remaining.sortedBy { it.timestamp })
                break
            }

            val next = ready.first()
            result.add(next)
            remaining.removeAt(remaining.indexOfFirst { it === next })
        }

        return result
    }

    private fun dependsOn(
        effectA: ContinuousEffect,
        effectB: ContinuousEffect,
        starts: EffectStarts,
        started: Boolean,
        readKeywords: Set<Keyword>
    ): Boolean {
        // Independent grants (e.g. bestow's enchant ability) are not regenerated by their source.
        // A later ability removal must erase them; keep timestamp order for those grants.
        // A static grant also depends on a removal that strips its *source* (CR 613.8a: applying
        // the removal changes the grant's existence) — StateProjector then drops the grant. One that
        // is part of an effect [started] before Layer 6 goes on without its ability (CR 613.6), so
        // that removal is no dependency of it either.
        // A removal that only strips its *recipients* is no dependency: timestamps order the two
        // (CR 613.7), so Humility takes the flying an older Levitation gave. At one timestamp the
        // removal goes first: "Enchanted creature loses all abilities and has '…'".
        if (effectA.fromStaticAbility && effectB.modification is Modification.RemoveAllAbilities &&
            (effectA.modification.isAbilityGrant() || effectA.modification.isKeywordProhibition())) {
            if (!started && effectA.sourceId in effectB.affectedEntities ||
                effectA.timestamp == effectB.timestamp &&
                effectA.affectedEntities.any { it in effectB.affectedEntities }) return true
            // A holder's effect from a granted static also exists only while its *granter* keeps
            // its abilities (a Rune stripped of its abilities stops the Equipment's trample), or while
            // the grant goes on without them (CR 613.6).
            if (effectA.grantedBy != null && !effectA.grantStartedBeforeAbility &&
                effectA.grantedBy in effectB.affectedEntities) return true
        }
        // "Creatures lose all abilities" is itself an ability its permanent can lose to another such
        // effect, and then never applies. Two that take each other's are a loop: timestamps (CR 613.8b).
        // Again not once it has [started] (CR 613.6).
        if (!started && effectA.fromStaticAbility && effectB.modification is Modification.RemoveAllAbilities &&
            (effectA.modification as? Modification.RemoveAllAbilities)?.rulesTextOnly == false &&
            effectA.sourceId != effectB.sourceId && effectA.sourceId in effectB.affectedEntities) return true
        // "You control enchanted creature" gives it to whoever controls the Aura, so it waits for an
        // effect that changes who that is.
        if (effectA.modification == Modification.ChangeControllerToSourceController &&
            effectB.layer == Layer.CONTROL && effectA.sourceId in effectB.affectedEntities) return true
        // An effect whose affected set reads keywords ("creatures with flying have vigilance"),
        // or whose existence is gated by a condition reading them ("has indestructible as long as
        // it has defender"), depends on a same-layer effect that grants or removes one of those
        // keywords (CR 613.8a): applying that one changes what this one applies to or whether it
        // applies. StateProjector re-resolves the keyword-reading set when it applies, and
        // EffectApplicator evaluates the conditions against the projection built so far.
        if (readKeywords.isNotEmpty() && changesKeywords(effectB.modification, readKeywords)) return true
        // "Creatures with no abilities" likewise depends on anything that gives or takes an ability.
        // Two such effects would depend on each other, a loop that timestamps settle (CR 613.8b).
        if (effectB.layer == Layer.ABILITY && readsAbilityPresence(effectA, starts) &&
            !readsAbilityPresence(effectB, starts)) return true
        return false
    }

    /**
     * Keywords [effect]'s affected set, source condition or grant condition reads. A set chosen
     * before Layer 6 is already locked and reads nothing any more (CR 613.6).
     */
    private fun keywordsRead(effect: ContinuousEffect, starts: EffectStarts): Set<Keyword> {
        val fromFilter = effect.affectsFilter?.takeUnless { starts.choseObjectsBeforeAbility(effect) }?.let { keywordsReadBy(it) }.orEmpty()
        val fromSource = effect.sourceCondition?.let { keywordsReadBy(it) }.orEmpty()
        val fromGrant = effect.grantCondition?.let { keywordsReadBy(it) }.orEmpty()
        return if (fromSource.isEmpty() && fromGrant.isEmpty()) fromFilter else fromFilter + fromSource + fromGrant
    }

    private fun readsAbilityPresence(effect: ContinuousEffect, starts: EffectStarts): Boolean =
        effect.affectsFilter?.let(::readsAbilityPresence) == true && !starts.choseObjectsBeforeAbility(effect) ||
            effect.sourceCondition?.let(::readsAbilityPresence) == true ||
            effect.grantCondition?.let(::readsAbilityPresence) == true

    private fun changesKeywords(modification: Modification, keywords: Set<Keyword>): Boolean = when (modification) {
        is Modification.GrantKeyword -> keywords.any { modification.keyword.isKeyword(it) }
        is Modification.RemoveKeyword -> keywords.any { modification.keyword.isKeyword(it) }
        is Modification.RemoveAllAbilities,
        Modification.GrantLandwalkFromChosen,
        is Modification.GrantKeywordsOfCards -> true
        else -> false
    }

    /** Whether a projected keyword string is [keyword], bare or numeric (`RAMPAGE_2`) — see [containsKeyword]. */
    private fun String.isKeyword(keyword: Keyword): Boolean =
        this == keyword.name || (startsWith("${keyword.name}_") && length > keyword.name.length + 1 &&
            substring(keyword.name.length + 1).all(Char::isDigit))
}
