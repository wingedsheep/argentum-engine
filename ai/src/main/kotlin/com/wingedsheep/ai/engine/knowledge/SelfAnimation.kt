package com.wingedsheep.ai.engine.knowledge

import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.scripting.CompositeStaticAbility
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.GrantCardType
import com.wingedsheep.sdk.scripting.GrantSubtype
import com.wingedsheep.sdk.scripting.SetBasePowerToughnessStatic
import com.wingedsheep.sdk.scripting.StaticAbility
import com.wingedsheep.sdk.scripting.filters.unified.Scope

/**
 * Reads a non-creature permanent that makes *itself* a creature through its own statics — "this
 * artifact is a 5/5 Golem artifact creature as long as you control three or more artifacts"
 * (Rusted Relic), "during turns other than yours, this artifact is a 2/3 Gargoyle artifact
 * creature with flying" (Warden of the Wall): a [GrantCardType] `CREATURE` on the source beside a
 * [SetBasePowerToughnessStatic] on the source, usually each gated by a [ConditionalStaticAbility].
 *
 * While the condition holds the projection makes it a creature and the board evaluator prices it
 * as one. The rest of the time it was an unreadable permanent (0.5) however big the creature behind
 * the condition; this reading prices those turns as a share of the body, [CONDITIONAL_SHARE] when
 * a condition gates it — the same share as a Vehicle whose crew is on board. A keyword it grants
 * itself (Warden's flying) is left to the intent prior, which already reads a self-grant, so the
 * body is priced bare rather than paying for the keyword twice.
 */
internal object SelfAnimation {
    /** Share of the body a self-animating permanent is worth while its condition is off. */
    const val CONDITIONAL_SHARE = 0.5

    data class Body(val power: Int, val toughness: Int, val conditional: Boolean) {
        val share: Double get() = if (conditional) CONDITIONAL_SHARE else 1.0
    }

    /** The creature [card] makes itself, or null when it has no self-animation with a set base P/T. */
    fun body(card: CardDefinition): Body? {
        // A planeswalker that becomes a creature (Gideon Blackblade) is priced as a planeswalker.
        if (card.isPlaneswalker) return null
        val statics = card.script.staticAbilities
        val inner = statics.flatMap(::unwrap)
        if (inner.none { it is GrantCardType && it.cardType == "CREATURE" && it.filter.scope == Scope.Self }) return null
        val stats = inner.filterIsInstance<SetBasePowerToughnessStatic>().firstOrNull { it.filter.scope == Scope.Self }
            ?: return null
        val power = stats.power ?: card.creatureStats?.basePower ?: return null
        val toughness = stats.toughness ?: card.creatureStats?.baseToughness ?: return null
        val conditional = statics.any { it is ConditionalStaticAbility && unwrap(it.ability).any(::isAnimationPart) }
        return Body(power, toughness, conditional)
    }

    /**
     * Whether [static] is one of the pieces of a self-animation — the creature type, a subtype,
     * the base P/T on the source. Part of the body it becomes, the way a printed creature's
     * keywords are, rather than an ability a reader missed.
     */
    fun isAnimationPart(static: StaticAbility): Boolean = when (static) {
        is GrantCardType -> static.cardType == "CREATURE" && static.filter.scope == Scope.Self
        is GrantSubtype -> static.filter.scope == Scope.Self
        is SetBasePowerToughnessStatic -> static.filter.scope == Scope.Self
        else -> false
    }

    /** The leaf statics under any [ConditionalStaticAbility] / [CompositeStaticAbility] wrapping. */
    private fun unwrap(static: StaticAbility): List<StaticAbility> = when (static) {
        is ConditionalStaticAbility -> unwrap(static.ability)
        is CompositeStaticAbility -> static.abilities.flatMap(::unwrap)
        else -> listOf(static)
    }
}
