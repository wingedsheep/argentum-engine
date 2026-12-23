package com.wingedsheep.engine.mechanics.combat.rules

import com.wingedsheep.engine.mechanics.combat.matchesCombatGroup
import com.wingedsheep.engine.mechanics.targeting.TypeQualityProtection
import com.wingedsheep.engine.mechanics.targeting.OpponentCardTypeProtection
import com.wingedsheep.engine.mechanics.targeting.SourceKindProtection
import com.wingedsheep.engine.mechanics.targeting.ColorProtection
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.mechanics.layers.SerializableModification
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.CantBeBlockedBy
import com.wingedsheep.sdk.scripting.CantBeBlockedExceptBy
import com.wingedsheep.sdk.scripting.CantBeBlockedIfCastSpellType
import com.wingedsheep.sdk.scripting.CantBeBlockedIfDefenderControls
import com.wingedsheep.sdk.scripting.CantBeBlockedUnlessDefenderSharesCreatureType
import com.wingedsheep.sdk.scripting.CantBeBlockedWhilePropertyAtMost
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.Scope
import com.wingedsheep.sdk.scripting.CantBeBlockedByCreaturesWithLessPower
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.values.EntityNumericProperty

/**
 * Unblockable: Cannot be blocked at all (CANT_BE_BLOCKED flag).
 */
class UnblockableRule : BlockEvasionRule {
    override fun check(ctx: BlockCheckContext): String? {
        if (ctx.projected.hasKeyword(ctx.attackerId, com.wingedsheep.sdk.core.AbilityFlag.CANT_BE_BLOCKED)) {
            val attackerName = ctx.publicName(ctx.attackerId)
            return "$attackerName can't be blocked"
        }
        return null
    }
}

/**
 * Flying: Can only be blocked by creatures with flying or reach (CR 702.9b) — or by a creature that
 * can block this attacker as though it had reach ([BlockAsThough]).
 */
class FlyingRule(
    private val predicateEvaluator: PredicateEvaluator
) : BlockEvasionRule {
    override fun check(ctx: BlockCheckContext): String? {
        if (ctx.projected.hasKeyword(ctx.attackerId, Keyword.FLYING)) {
            val canBlockFlying = ctx.projected.hasKeyword(ctx.blockerId, Keyword.FLYING) ||
                BlockAsThough.blockerHas(ctx.state, ctx.blockerId, ctx.attackerId, Keyword.REACH, ctx.cardRegistry, predicateEvaluator)
            if (!canBlockFlying) {
                val blockerName = ctx.publicName(ctx.blockerId)
                val attackerName = ctx.publicName(ctx.attackerId)
                return "$blockerName cannot block $attackerName (flying)"
            }
        }
        return null
    }
}

/**
 * Horsemanship: Can only be blocked by creatures with horsemanship.
 */
class HorsemanshipRule : BlockEvasionRule {
    override fun check(ctx: BlockCheckContext): String? {
        if (ctx.projected.hasKeyword(ctx.attackerId, Keyword.HORSEMANSHIP)) {
            if (!ctx.projected.hasKeyword(ctx.blockerId, Keyword.HORSEMANSHIP)) {
                val blockerName = ctx.publicName(ctx.blockerId)
                val attackerName = ctx.publicName(ctx.attackerId)
                return "$blockerName cannot block $attackerName (horsemanship)"
            }
        }
        return null
    }
}

/**
 * Shadow: shadow and non-shadow creatures can't block one another.
 *
 * CR 702.28b — "A creature with shadow can't be blocked by creatures without shadow, and a
 * creature without shadow can't be blocked by creatures with shadow." Both halves matter: the
 * reminder text on every shadow card reads "can block **or be blocked by** only creatures with
 * shadow", so a shadow blocker is just as restricted as a shadow attacker. A [BlockAsThough]
 * permission can change either side for one pair (Heartwood Dryad, Aetherflame Wall).
 */
class ShadowRule(
    private val predicateEvaluator: PredicateEvaluator
) : BlockEvasionRule {
    override fun check(ctx: BlockCheckContext): String? {
        val attackerHasShadow: Boolean
        val blockerHasShadow: Boolean
        if (ctx.projected.hasKeyword(ctx.attackerId, Keyword.SHADOW)) {
            // "Can block creatures with shadow as though it had shadow / as though they didn't have
            // shadow" ([BlockAsThough]) changes what each side counts as for this pair only. Only a
            // shadow attacker is read with them, so the common no-shadow pair never scans statics.
            attackerHasShadow = BlockAsThough.attackerHas(
                ctx.state, ctx.attackerId, ctx.blockerId, Keyword.SHADOW, ctx.cardRegistry, predicateEvaluator
            )
            blockerHasShadow = BlockAsThough.blockerHas(
                ctx.state, ctx.blockerId, ctx.attackerId, Keyword.SHADOW, ctx.cardRegistry, predicateEvaluator
            )
        } else {
            attackerHasShadow = false
            blockerHasShadow = ctx.projected.hasKeyword(ctx.blockerId, Keyword.SHADOW)
        }
        if (attackerHasShadow == blockerHasShadow) return null
        val blockerName = ctx.publicName(ctx.blockerId)
        val attackerName = ctx.publicName(ctx.attackerId)
        return "$blockerName cannot block $attackerName (shadow)"
    }
}

/**
 * Skulk (CR 702.118b): a creature with skulk can't be blocked by creatures with greater power.
 *
 * Both powers are read from projected state as blockers are declared, so a pump or shrink on either
 * side before then changes the answer, and once blocked a later power change doesn't undo the block
 * (CR 509.1 checks restrictions only at declaration). Multiple instances are redundant (CR 702.118c).
 */
class SkulkRule : BlockEvasionRule {
    override fun check(ctx: BlockCheckContext): String? {
        if (!ctx.projected.hasKeyword(ctx.attackerId, Keyword.SKULK)) return null
        val attackerPower = ctx.projected.getPower(ctx.attackerId) ?: 0
        val blockerPower = ctx.projected.getPower(ctx.blockerId) ?: 0
        if (blockerPower <= attackerPower) return null
        val blockerName = ctx.publicName(ctx.blockerId)
        val attackerName = ctx.publicName(ctx.attackerId)
        return "$blockerName cannot block $attackerName (skulk: power $blockerPower is greater than $attackerPower)"
    }
}

/**
 * Fear: Can only be blocked by artifact creatures or black creatures.
 */
class FearRule : BlockEvasionRule {
    override fun check(ctx: BlockCheckContext): String? {
        if (ctx.projected.hasKeyword(ctx.attackerId, Keyword.FEAR)) {
            val blockerCard = ctx.state.getEntity(ctx.blockerId)?.get<CardComponent>() ?: return null
            val isArtifactCreature = ctx.projected.hasType(ctx.blockerId, "ARTIFACT")
            val isBlackCreature = Color.BLACK in ctx.projected.colorSetOf(ctx.blockerId)
            if (!isArtifactCreature && !isBlackCreature) {
                val attackerName = ctx.publicName(ctx.attackerId)
                return "${ctx.publicName(ctx.blockerId)} cannot block $attackerName (fear)"
            }
        }
        return null
    }
}

/**
 * Intimidate: Can only be blocked by artifact creatures and/or creatures that share a color with it.
 *
 * CR 702.13b — "A creature with intimidate can't be blocked except by artifact creatures and/or
 * creatures that share a color with it." Both halves of the test read *projected* characteristics:
 * a creature turned artifact or recoloured by a continuous effect satisfies the exception, and a
 * colorless intimidator (nothing to share) can only be blocked by artifact creatures.
 */
class IntimidateRule : BlockEvasionRule {
    override fun check(ctx: BlockCheckContext): String? {
        if (!ctx.projected.hasKeyword(ctx.attackerId, Keyword.INTIMIDATE)) return null

        if (ctx.projected.hasType(ctx.blockerId, "ARTIFACT")) return null

        val attackerColors = ctx.projected.getColors(ctx.attackerId)
        val blockerColors = ctx.projected.getColors(ctx.blockerId)
        if (attackerColors.any { it in blockerColors }) return null

        val blockerName = ctx.publicName(ctx.blockerId)
        val attackerName = ctx.publicName(ctx.attackerId)
        return "$blockerName cannot block $attackerName (intimidate)"
    }
}

/**
 * Landwalk (CR 702.14): cannot be blocked if the defending player controls a land of that type —
 * unless a [com.wingedsheep.sdk.scripting.SuppressLandwalkForGroup] lets the attacker be blocked
 * as though it didn't have that landwalk ([LandwalkSuppression]).
 */
class LandwalkRule(
    private val predicateEvaluator: PredicateEvaluator
) : BlockEvasionRule {
    private val landwalkToSubtype = mapOf(
        Keyword.SNOW_PLAINSWALK to Subtype.PLAINS,
        Keyword.SNOW_ISLANDWALK to Subtype.ISLAND,
        Keyword.SNOW_SWAMPWALK to Subtype.SWAMP,
        Keyword.SNOW_MOUNTAINWALK to Subtype.MOUNTAIN,
        Keyword.SNOW_FORESTWALK to Subtype.FOREST,
        Keyword.FORESTWALK to Subtype.FOREST,
        Keyword.SWAMPWALK to Subtype.SWAMP,
        Keyword.ISLANDWALK to Subtype.ISLAND,
        Keyword.MOUNTAINWALK to Subtype.MOUNTAIN,
        Keyword.PLAINSWALK to Subtype.PLAINS,
        Keyword.DESERTWALK to Subtype.DESERT
    )

    override fun check(ctx: BlockCheckContext): String? {
        // The suppression scan runs only once a landwalk would actually apply.
        val suppressed by lazy(LazyThreadSafetyMode.NONE) {
            LandwalkSuppression.suppressedLandwalks(ctx.state, ctx.attackerId, ctx.cardRegistry, predicateEvaluator)
        }
        val attackerName = { ctx.publicName(ctx.attackerId) }
        for ((landwalkKeyword, landSubtype) in landwalkToSubtype) {
            if (ctx.projected.hasKeyword(ctx.attackerId, landwalkKeyword) &&
                playerControlsLandWithSubtype(ctx, landSubtype, landwalkKeyword.name.startsWith("SNOW_")) &&
                landwalkKeyword !in suppressed
            ) {
                return "${attackerName()} has ${landwalkKeyword.displayName} and cannot be blocked"
            }
        }
        // Nonbasic landwalk (CR 702.14 family): unblockable while the defending player controls any
        // land that isn't a basic land.
        if (ctx.projected.hasKeyword(ctx.attackerId, Keyword.NONBASIC_LANDWALK) &&
            playerControlsNonbasicLand(ctx) &&
            Keyword.NONBASIC_LANDWALK !in suppressed
        ) {
            return "${attackerName()} has ${Keyword.NONBASIC_LANDWALK.displayName} and cannot be blocked"
        }
        // Legendary landwalk (CR 702.14c): unblockable while the defending player controls a
        // legendary land. Supertypes are read off the projection so a granted "legendary" counts.
        if (ctx.projected.hasKeyword(ctx.attackerId, Keyword.LEGENDARY_LANDWALK) &&
            playerControlsLegendaryLand(ctx) &&
            Keyword.LEGENDARY_LANDWALK !in suppressed
        ) {
            return "${attackerName()} has ${Keyword.LEGENDARY_LANDWALK.displayName} and cannot be blocked"
        }
        return null
    }

    private fun playerControlsLegendaryLand(ctx: BlockCheckContext): Boolean =
        ctx.projected.getBattlefieldControlledBy(ctx.defendingPlayer).any { entityId ->
            ctx.projected.hasType(entityId, "LAND") && ctx.projected.isLegendary(entityId)
        }

    private fun playerControlsNonbasicLand(ctx: BlockCheckContext): Boolean =
        ctx.projected.getBattlefieldControlledBy(ctx.defendingPlayer).any { entityId ->
            ctx.projected.hasType(entityId, "LAND") && !ctx.projected.hasType(entityId, "BASIC")
        }

    private fun playerControlsLandWithSubtype(ctx: BlockCheckContext, landSubtype: Subtype, snow: Boolean): Boolean =
        ctx.projected.getBattlefieldControlledBy(ctx.defendingPlayer).any { entityId ->
            ctx.projected.hasType(entityId, "LAND") && ctx.projected.hasSubtype(entityId, landSubtype.value) &&
                (!snow || ctx.projected.isSnow(entityId))
        }

}

/**
 * CantBeBlockedBy: Cannot be blocked by creatures matching a GameObjectFilter.
 * Unified rule replacing CantBeBlockedBySubtypeRule, CantBeBlockedByPowerRule,
 * CantBeBlockedByPowerOrLessRule, and the previously missing CantBeBlockedByColor handling.
 */
class CantBeBlockedByRule(
    private val predicateEvaluator: PredicateEvaluator
) : BlockEvasionRule {
    override fun check(ctx: BlockCheckContext): String? {
        // Printed restrictions — none while the attacker is face down or has lost all its
        // abilities, or for tokens/copies without a registered definition; the granted form
        // below still applies.
        val attackerController = ctx.projected.getController(ctx.attackerId) ?: return null
        val printed = ctx.printedStatics(ctx.attackerId)
            .mapNotNull { static ->
                when {
                    static is CantBeBlockedBy -> static
                    static is ConditionalStaticAbility && static.ability is CantBeBlockedBy -> {
                        val context = EffectContext(sourceId = ctx.attackerId, controllerId = attackerController)
                        (static.ability as CantBeBlockedBy).takeIf {
                            predicateEvaluator.conditions.evaluate(ctx.state, static.condition, context, ctx.projected)
                        }
                    }
                    else -> null
                }
            }
            .filter { it.filter.scope is Scope.Self }
        // Granted (floating) restrictions land in state.grantedStaticAbilities keyed to the
        // attacker — e.g. Cavern Stomper's "{3}{G}: this creature can't be blocked by creatures
        // with power 2 or less this turn" grants CantBeBlockedBy to itself via
        // Effects.GrantStaticAbility, which the printed-only read above misses.
        val granted = ctx.projected.liveStaticGrantsOn(ctx.attackerId)
            .filterIsInstance<CantBeBlockedBy>()
        val restrictions = printed + granted + hostScopedRestrictions(ctx)
        if (restrictions.isEmpty()) return null

        val predicateContext = PredicateContext(controllerId = attackerController, sourceId = ctx.attackerId)

        for (restriction in restrictions) {
            if (predicateEvaluator.matches(
                    ctx.state, ctx.projected, ctx.blockerId, restriction.blockerFilter, predicateContext
                )
            ) {
                val blockerName = ctx.publicName(ctx.blockerId)
                return "$blockerName cannot block ${ctx.publicName(ctx.attackerId)} (${restriction.description})"
            }
        }
        return null
    }

    private fun hostScopedRestrictions(ctx: BlockCheckContext): List<CantBeBlockedBy> =
        hostScopedStatics<CantBeBlockedBy>(ctx, predicateEvaluator) { it.filter }.map { it.second }
}

/**
 * Attacker-side statics of type [T] projected onto the attacker by a battlefield permanent through the static's
 * [com.wingedsheep.sdk.scripting.filters.unified.GroupFilter] — an Equipment or Aura whose
 * "equipped/enchanted creature can't be blocked by …" clause lives on the attachment, not on
 * the attacker's own card (Blazing Torch, Artifact Ward), or a permanent that hands the
 * restriction to a whole battlefield group (Wall Crawl's Spiders, Storm, Windrider's "creatures
 * with flying can't block creatures you control"). Mirrors the host-scoped `MustBeBlocked` scan
 * in `BlockPhaseManager`: the filter's scope is resolved relative to the permanent carrying the
 * static, and the attacker must also satisfy the filter's base filter.
 *
 * The host is **not** skipped when it is itself the attacker: a `Scope.Battlefield` group
 * clause on a creature covers that creature too whenever it matches the group ("creatures you
 * control" includes the creature saying so). `Scope.Self` is excluded here because each rule
 * reads the attacker's own printed statics itself, and `excludeSelf` on the group filter
 * is honored so an "other creatures you control …" clause still leaves the host out.
 */
internal inline fun <reified T : com.wingedsheep.sdk.scripting.StaticAbility> hostScopedStatics(
    ctx: BlockCheckContext,
    predicateEvaluator: PredicateEvaluator,
    filterOf: (T) -> com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
): List<Pair<EntityId, T>> {
    val result = mutableListOf<Pair<EntityId, T>>()
    for (hostId in ctx.state.getBattlefield()) {
        for (ability in ctx.printedStatics(hostId).filterIsInstance<T>()) {
            val filter = filterOf(ability)
            if (filter.scope == Scope.Self) continue
            val hostController = ctx.projected.getController(hostId) ?: continue
            val baseMatches = predicateEvaluator.matchesCombatGroup(
                ctx.state, ctx.projected, hostId, ctx.attackerId, filter, hostController
            )
            if (baseMatches) result.add(hostId to ability)
        }
    }
    return result
}

/**
 * CantBlockSpecificAttacker: this blocker can't block *this one* attacker (floating effect).
 *
 * The restriction mirror of provoke's `MustBlockSpecificAttacker`, and unlike the blanket
 * `SetCantBlock` it is pairwise — the blocker is free to block every other attacker, so it can't
 * be a projected per-creature flag. Screeching Griffin's "{R}: Target creature can't block this
 * creature this turn"; the floating effect's affectedEntities holds the blocker and the
 * modification holds the attacker it may not block.
 */
class CantBlockSpecificAttackerRule : BlockEvasionRule {
    override fun check(ctx: BlockCheckContext): String? {
        val forbidden = ctx.state.floatingEffects.any { floatingEffect ->
            val modification = floatingEffect.effect.modification
            modification is SerializableModification.CantBlockSpecificAttacker &&
                modification.attackerId == ctx.attackerId &&
                ctx.blockerId in floatingEffect.effect.affectedEntities
        }
        if (!forbidden) return null

        val blockerName = ctx.publicName(ctx.blockerId)
        val attackerName = ctx.publicName(ctx.attackerId)
        return "$blockerName can't block $attackerName this turn"
    }
}

/**
 * CantBeBlockedExceptByColor: Can only be blocked by creatures of the specified color (floating effect).
 */
class CantBeBlockedExceptByColorRule : BlockEvasionRule {
    override fun check(ctx: BlockCheckContext): String? {
        val colorRestriction = ctx.state.floatingEffects
            .filter { floatingEffect ->
                floatingEffect.effect.modification is SerializableModification.CantBeBlockedExceptByColor &&
                    ctx.attackerId in floatingEffect.effect.affectedEntities
            }
            .map { it.effect.modification as SerializableModification.CantBeBlockedExceptByColor }
            .firstOrNull()
            ?: return null

        val blockerCard = ctx.state.getEntity(ctx.blockerId)?.get<CardComponent>() ?: return null
        val requiredColor = Color.valueOf(colorRestriction.color)
        if (requiredColor !in ctx.projected.colorSetOf(ctx.blockerId)) {
            val attackerName = ctx.publicName(ctx.attackerId)
            return "${ctx.publicName(ctx.blockerId)} cannot block $attackerName (can only be blocked by ${requiredColor.displayName.lowercase()} creatures)"
        }
        return null
    }
}

/**
 * CantBeBlockedByColor: Cannot be blocked by creatures of the specified color (floating effect).
 */
class CantBeBlockedByColorRule : BlockEvasionRule {
    override fun check(ctx: BlockCheckContext): String? {
        val colorRestriction = ctx.state.floatingEffects
            .filter { floatingEffect ->
                floatingEffect.effect.modification is SerializableModification.CantBeBlockedByColor &&
                    ctx.attackerId in floatingEffect.effect.affectedEntities
            }
            .map { it.effect.modification as SerializableModification.CantBeBlockedByColor }
            .firstOrNull()
            ?: return null

        val blockerCard = ctx.state.getEntity(ctx.blockerId)?.get<CardComponent>() ?: return null
        val forbiddenColor = Color.valueOf(colorRestriction.color)
        if (forbiddenColor in ctx.projected.colorSetOf(ctx.blockerId)) {
            val attackerName = ctx.publicName(ctx.attackerId)
            return "${ctx.publicName(ctx.blockerId)} cannot block $attackerName (can't be blocked by ${forbiddenColor.displayName.lowercase()} creatures)"
        }
        return null
    }
}

/**
 * CantBeBlockedExceptBy: Can only be blocked by creatures matching a GameObjectFilter.
 *
 * Reads from projected state so it works for tokens (no registered CardDefinition) as
 * well as printed cards. The static ability `CantBeBlockedExceptBy(blockerFilter, filter)`
 * is converted by [StaticAbilityHandler] into [Modification.CantBeBlockedExceptBy] and
 * applied via continuous effects.
 */
class CantBeBlockedExceptByRule(
    private val predicateEvaluator: PredicateEvaluator
) : BlockEvasionRule {
    override fun check(ctx: BlockCheckContext): String? {
        val filters = ctx.projected.getCantBeBlockedExceptByFilters(ctx.attackerId)
        if (filters.isEmpty()) return null

        val attackerController = ctx.projected.getController(ctx.attackerId) ?: return null
        val predicateContext = PredicateContext(controllerId = attackerController, sourceId = ctx.attackerId)

        for (filter in filters) {
            if (predicateEvaluator.matches(
                    ctx.state, ctx.projected, ctx.blockerId, filter, predicateContext
                )
            ) continue


            val attackerName = ctx.publicName(ctx.attackerId)
            val blockerName = ctx.publicName(ctx.blockerId)
            return "$blockerName cannot block $attackerName (can't be blocked except by ${filter.description})"
        }
        return null
    }
}

/**
 * CantBeBlockedUnlessDefenderSharesCreatureType: Attacker can't be blocked unless
 * the defending player controls N+ creatures sharing a creature type (e.g. Graxiplon).
 */
class CantBeBlockedUnlessDefenderSharesCreatureTypeRule : BlockEvasionRule {
    override fun check(ctx: BlockCheckContext): String? {
        val restriction = ctx.printedStatics(ctx.attackerId)
            .filterIsInstance<CantBeBlockedUnlessDefenderSharesCreatureType>().firstOrNull()
            ?: return null

        if (!defenderHasEnoughSharedCreatureTypes(ctx, restriction.minSharedCount)) {
            return "${ctx.publicName(ctx.attackerId)} can't be blocked unless you control ${restriction.minSharedCount} or more creatures that share a creature type"
        }
        return null
    }

    private fun defenderHasEnoughSharedCreatureTypes(ctx: BlockCheckContext, minCount: Int): Boolean {
        val creatures = ctx.projected.getBattlefieldControlledBy(ctx.defendingPlayer).filter { entityId ->
            ctx.projected.isCreature(entityId)
        }

        val subtypeCounts = mutableMapOf<String, Int>()
        for (entityId in creatures) {
            for (subtype in ctx.projected.getSubtypes(entityId)) {
                subtypeCounts[subtype] = (subtypeCounts[subtype] ?: 0) + 1
            }
        }
        return subtypeCounts.values.any { it >= minCount }
    }
}

/**
 * CantBeBlockedIfDefenderControls: Attacker can't be blocked while the **defending player**
 * controls at least N permanents matching a filter — the landwalk shape generalized past land
 * types (Neurok Spy: "can't be blocked as long as defending player controls an artifact").
 *
 * Counts against [BlockCheckContext.defendingPlayer], the seat this attacker attacks, so a shared-team
 * attack at a player with no matching permanent stays blockable even when their teammate has one. The candidate set comes from projected state
 * ([ProjectedState.getBattlefieldControlledBy]) and each candidate is matched with the projection in
 * hand, so a permanent that only *became* an artifact (Ensoul Artifact, March of the Machines) counts
 * and control-changing effects are honored. The filter is evaluated with the defender bound as
 * "you", so an unscoped filter such as `GameObjectFilter.Artifact` reads "an artifact the defending
 * player controls" without the card having to spell out a controller predicate.
 */
class CantBeBlockedIfDefenderControlsRule(
    private val predicateEvaluator: PredicateEvaluator
) : BlockEvasionRule {
    override fun check(ctx: BlockCheckContext): String? {
        // Printed evasion is off while face down or ability-less; a granted one still applies.
        val printed = ctx.printedStatics(ctx.attackerId)
            .filterIsInstance<CantBeBlockedIfDefenderControls>()
            .filter { it.filter.scope is Scope.Self }
        val granted = ctx.projected.liveStaticGrantsOn(ctx.attackerId)
            .filterIsInstance<CantBeBlockedIfDefenderControls>()
        val abilities = printed + granted
        if (abilities.isEmpty()) return null

        val predicateContext = PredicateContext(
            controllerId = ctx.defendingPlayer,
            sourceId = ctx.attackerId
        )
        for (ability in abilities) {
            if (ability.landwalk && LandwalkSuppression.suppressedLandwalks(
                    ctx.state, ctx.attackerId, ctx.cardRegistry, predicateEvaluator
                ).containsAll(Keyword.LANDWALK)
            ) continue
            val matches = ctx.projected.getBattlefieldControlledBy(ctx.defendingPlayer).count { entityId ->
                predicateEvaluator.matches(
                    ctx.state, ctx.projected, entityId, ability.permanentFilter, predicateContext
                )
            }
            if (matches >= ability.minCount) {
                return "${ctx.publicName(ctx.attackerId)} ${ability.description}"
            }
        }
        return null
    }
}

/**
 * Protection from color: Attacker can't be blocked by creatures of a color it has protection from.
 */
class ProtectionFromColorRule : BlockEvasionRule {
    override fun check(ctx: BlockCheckContext): String? {
        val attackerName = ctx.publicName(ctx.attackerId)
        val blockerName = ctx.publicName(ctx.blockerId)

        val quality = ColorProtection.matchedQuality(ctx.projected, ctx.attackerId, ctx.projected.getColors(ctx.blockerId))
            ?: return null
        return "$attackerName has protection from ${ColorProtection.describe(quality)} and can't be blocked by $blockerName"
    }
}

/**
 * Protection from each opponent: Attacker can't be blocked by creatures controlled by
 * any of its controller's opponents (Rule 702.16e).
 */
class ProtectionFromEachOpponentRule : BlockEvasionRule {
    override fun check(ctx: BlockCheckContext): String? {
        if (!ctx.projected.hasKeyword(ctx.attackerId, "PROTECTION_FROM_EACH_OPPONENT")) return null

        val attackerController = ctx.projected.getController(ctx.attackerId) ?: return null
        val blockerController = ctx.projected.getController(ctx.blockerId) ?: return null
        if (blockerController == attackerController) return null

        val attackerName = ctx.publicName(ctx.attackerId)
        val blockerName = ctx.publicName(ctx.blockerId)
        return "$attackerName has protection from each of its controller's opponents and can't be blocked by $blockerName"
    }
}

/**
 * Protection from a card type your opponents control (CR 702.16f): an attacker with protection
 * from creatures your opponents control can't be blocked by a creature an opponent of its
 * controller controls (Crypsis).
 */
class ProtectionFromOpponentsCardTypeRule : BlockEvasionRule {
    override fun check(ctx: BlockCheckContext): String? {
        val type = OpponentCardTypeProtection.matchedType(
            ctx.state, ctx.projected, ctx.attackerId,
            ctx.projected.getTypes(ctx.blockerId), ctx.projected.getController(ctx.blockerId)
        ) ?: return null
        val attackerName = ctx.publicName(ctx.attackerId)
        val blockerName = ctx.publicName(ctx.blockerId)
        return "$attackerName has protection from ${OpponentCardTypeProtection.describe(type)} and can't be blocked by $blockerName"
    }
}

/**
 * Protection from a kind of source (CR 702.16f): an attacker with protection from permanents that
 * were cast this turn can't be blocked by a creature cast this turn (Emrakul, the World Anew).
 */
class ProtectionFromSourceKindRule : BlockEvasionRule {
    override fun check(ctx: BlockCheckContext): String? {
        if (!SourceKindProtection.isProtectedFromObject(ctx.state, ctx.attackerId, ctx.blockerId)) return null
        val attackerName = ctx.publicName(ctx.attackerId)
        val blockerName = ctx.publicName(ctx.blockerId)
        return "$attackerName has protection from permanents that were cast this turn and can't be blocked by $blockerName"
    }
}

/**
 * Protection from a subtype or supertype, optionally narrowed to a card type: the attacker can't
 * be blocked by creatures of that quality ("protection from Goblins", "from legendary creatures",
 * "from God creatures").
 */
class ProtectionFromTypeQualityRule : BlockEvasionRule {
    override fun check(ctx: BlockCheckContext): String? {
        val quality = TypeQualityProtection.matchedQuality(ctx.projected, ctx.attackerId, ctx.blockerId) ?: return null
        val attackerName = ctx.publicName(ctx.attackerId)
        val blockerName = ctx.publicName(ctx.blockerId)
        return "$attackerName has protection from $quality and can't be blocked by $blockerName"
    }
}

/**
 * Protection from card type: Attacker can't be blocked by creatures whose card type it has
 * protection from (e.g. "protection from creatures"). Used by Pippin, Guard of the Citadel.
 */
class ProtectionFromCardTypeRule : BlockEvasionRule {
    override fun check(ctx: BlockCheckContext): String? {
        val attackerName = ctx.publicName(ctx.attackerId)
        val blockerName = ctx.publicName(ctx.blockerId)

        for (cardType in ctx.projected.getTypes(ctx.blockerId)) {
            if (ctx.projected.hasKeyword(ctx.attackerId, "PROTECTION_FROM_CARDTYPE_${cardType.uppercase()}")) {
                return "$attackerName has protection from ${cardType.lowercase()}s and can't be blocked by $blockerName"
            }
        }
        return null
    }
}

/**
 * CanOnlyBlockCreaturesWith: Blocker can only block creatures matching a filter
 * (e.g. Realm of Koh's Spirit token: "can't block ... non-Spirit creatures").
 *
 * Reads from projected state so it works for tokens (which have no registered
 * CardDefinition) and honors continuous effects on both blocker and attacker.
 */
class CanOnlyBlockCreaturesWithRule(
    private val predicateEvaluator: PredicateEvaluator
) : BlockEvasionRule {
    override fun check(ctx: BlockCheckContext): String? {
        if (ctx.state.getEntity(ctx.blockerId)?.has<FaceDownComponent>() == true) return null
        val filters = ctx.projected.getCanOnlyBlockCreaturesWithFilters(ctx.blockerId)
        if (filters.isEmpty()) return null

        val blockerController = ctx.projected.getController(ctx.blockerId) ?: return null
        val predicateContext = PredicateContext(
            controllerId = blockerController,
            sourceId = ctx.blockerId
        )

        for (filter in filters) {
            if (!predicateEvaluator.matches(
                    ctx.state, ctx.projected, ctx.attackerId, filter, predicateContext
                )
            ) {
                val blockerName = ctx.publicName(ctx.blockerId)
                return "$blockerName can block only ${filter.description}"
            }
        }
        return null
    }
}

/**
 * CantBlockCreaturesWithGreaterPower: Blocker can't block creatures whose power exceeds
 * the blocker's power (e.g. Spitfire Handler).
 */
class CantBlockCreaturesWithGreaterPowerRule : BlockEvasionRule {
    override fun check(ctx: BlockCheckContext): String? {
        // Face-down or ability-less creatures have no printed restriction.
        val restriction = ctx.printedStatics(ctx.blockerId)
            .filterIsInstance<com.wingedsheep.sdk.scripting.CantBlockCreaturesWithGreaterPower>().firstOrNull()
            ?: return null

        if (restriction.filter.scope !is com.wingedsheep.sdk.scripting.filters.unified.Scope.Self) return null

        val blockerPower = ctx.projected.getPower(ctx.blockerId) ?: 0
        val attackerPower = ctx.projected.getPower(ctx.attackerId) ?: 0

        if (attackerPower > blockerPower) {
            val attackerName = ctx.publicName(ctx.attackerId)
            return "${ctx.publicName(ctx.blockerId)} can't block $attackerName (power $attackerPower is greater than ${ctx.publicName(ctx.blockerId)}'s power $blockerPower)"
        }
        return null
    }
}

/**
 * CantBeBlockedByCreaturesWithLessPower: creatures whose power is less than the *source's* power
 * can't block the creatures the static covers. Self-scoped (Formation Breaker, Howlgeist) the
 * source is the attacker; group-scoped (Champion of Lambholt's "creatures with power less than
 * this creature's power can't block creatures you control") the threshold is the host's projected
 * power, read through [hostScopedStatics]. The attacker-side dual of
 * [CantBlockCreaturesWithGreaterPowerRule].
 */
class CantBeBlockedByCreaturesWithLessPowerRule(
    private val predicateEvaluator: PredicateEvaluator
) : BlockEvasionRule {
    override fun check(ctx: BlockCheckContext): String? {
        // Face-down or ability-less creatures have no printed restriction.
        val own = ctx.printedStatics(ctx.attackerId)
            .filterIsInstance<CantBeBlockedByCreaturesWithLessPower>()
            .filter { it.filter.scope is Scope.Self }
            .map { ctx.attackerId }
        val hosts = hostScopedStatics<CantBeBlockedByCreaturesWithLessPower>(ctx, predicateEvaluator) { it.filter }
            .map { it.first }
        val blockerPower = ctx.projected.getPower(ctx.blockerId) ?: 0
        for (sourceId in (own + hosts).distinct()) {
            val sourcePower = ctx.projected.getPower(sourceId) ?: 0
            if (blockerPower < sourcePower) {
                val blockerName = ctx.publicName(ctx.blockerId)
                return "$blockerName can't block ${ctx.publicName(ctx.attackerId)} " +
                    "(power $blockerPower is less than ${ctx.publicName(sourceId)}'s power $sourcePower)"
            }
        }
        return null
    }
}

/**
 * CantBeBlockedWhilePropertyAtMost: Attacker can't be blocked while its projected power (or
 * toughness) is at most N — Tetsuko Umezawa, Fugitive granting it across its controller's
 * creatures, Stature, Size Shifter granting it only to herself.
 *
 * Scans the attacking player's battlefield for permanents with the ability; a `Scope.Self` filter
 * narrows that to the attacker being the source itself. `StateProjector` already grants
 * CANT_BE_BLOCKED for the same condition and [UnblockableRule] runs first, so in practice this rule
 * exists to name *why* in the rejection message.
 */
class CantBeBlockedWhilePropertyAtMostRule : BlockEvasionRule {
    override fun check(ctx: BlockCheckContext): String? {
        val attackerController = ctx.projected.getController(ctx.attackerId) ?: return null
        val attackerPower = ctx.projected.getPower(ctx.attackerId) ?: return null
        val attackerToughness = ctx.projected.getToughness(ctx.attackerId) ?: return null

        // Scan the attacking player's battlefield for permanents with this ability
        for (entityId in ctx.projected.getBattlefieldControlledBy(attackerController)) {
            for (ability in ctx.printedStatics(entityId).filterIsInstance<CantBeBlockedWhilePropertyAtMost>()) {
                if (ability.filter.scope is Scope.Self && entityId != ctx.attackerId) continue
                val checks = ability.properties
                val qualifies =
                    (EntityNumericProperty.Power in checks && attackerPower <= ability.maxValue) ||
                        (EntityNumericProperty.Toughness in checks && attackerToughness <= ability.maxValue)
                if (qualifies) {
                    val attackerName = ctx.publicName(ctx.attackerId)
                    return "$attackerName can't be blocked (${ability.propertyDescription} ${ability.maxValue} or less)"
                }
            }
        }
        return null
    }
}

/**
 * CantBeBlockedIfCastSpellType: Can't be blocked if the attacker's controller
 * has cast a spell matching the filter this turn (e.g., Relic Runner + historic).
 */
class CantBeBlockedIfCastSpellTypeRule(
    private val predicateEvaluator: com.wingedsheep.engine.handlers.PredicateEvaluator
) : BlockEvasionRule {
    override fun check(ctx: BlockCheckContext): String? {
        val restriction = ctx.printedStatics(ctx.attackerId)
            .filterIsInstance<CantBeBlockedIfCastSpellType>().firstOrNull()
            ?: return null

        val attackerController = ctx.projected.getController(ctx.attackerId) ?: return null
        val records = ctx.state.spellsCastThisTurnByPlayer[attackerController] ?: return null

        if (records.any { predicateEvaluator.matchesFilter(it, restriction.spellFilter) }) {
            return "${ctx.publicName(ctx.attackerId)} can't be blocked (controller cast a ${restriction.spellFilter.description} spell this turn)"
        }
        return null
    }
}

/**
 * Ring-bearer evasion (CR 701.54c): a player's Ring-bearer can't be blocked by creatures with
 * power greater than the Ring-bearer's power. Driven by the [RingBearerComponent] designation
 * rather than a card static ability, and only while the bearer is still controlled by its
 * designator (CR 701.54e). The dual of [CantBlockCreaturesWithGreaterPowerRule].
 */
class RingBearerCantBeBlockedByGreaterPowerRule : BlockEvasionRule {
    override fun check(ctx: BlockCheckContext): String? {
        val bearer = ctx.state.getEntity(ctx.attackerId)
            ?.get<com.wingedsheep.engine.state.components.identity.RingBearerComponent>() ?: return null
        if (ctx.projected.getController(ctx.attackerId) != bearer.ownerId) return null

        val bearerPower = ctx.projected.getPower(ctx.attackerId) ?: 0
        val blockerPower = ctx.projected.getPower(ctx.blockerId) ?: 0
        if (blockerPower > bearerPower) {
            val attackerName = ctx.publicName(ctx.attackerId)
            val blockerName = ctx.publicName(ctx.blockerId)
            return "$blockerName can't block $attackerName (power $blockerPower is greater than the Ring-bearer's power $bearerPower)"
        }
        return null
    }
}

/**
 * Default set of block evasion rules, ordered for efficient short-circuiting.
 */
fun defaultBlockEvasionRules(
    predicateEvaluator: PredicateEvaluator
): List<BlockEvasionRule> = listOf(
    UnblockableRule(),
    FlyingRule(predicateEvaluator),
    HorsemanshipRule(),
    ShadowRule(predicateEvaluator),
    SkulkRule(),
    FearRule(),
    IntimidateRule(),
    LandwalkRule(predicateEvaluator),
    CantBeBlockedByRule(predicateEvaluator),
    CantBlockSpecificAttackerRule(),
    CantBeBlockedExceptByColorRule(),
    CantBeBlockedByColorRule(),
    CantBeBlockedExceptByRule(predicateEvaluator),
    CantBeBlockedExceptByCollectionRule(predicateEvaluator),
    CantBeBlockedUnlessDefenderSharesCreatureTypeRule(),
    CantBeBlockedIfDefenderControlsRule(predicateEvaluator),
    CantBeBlockedWhilePropertyAtMostRule(),
    CantBeBlockedIfCastSpellTypeRule(predicateEvaluator),
    ProtectionFromColorRule(),
    ProtectionFromTypeQualityRule(),
    ProtectionFromCardTypeRule(),
    ProtectionFromEachOpponentRule(),
    ProtectionFromOpponentsCardTypeRule(),
    ProtectionFromSourceKindRule(),
    CanOnlyBlockCreaturesWithRule(predicateEvaluator),
    CantBlockCreaturesWithGreaterPowerRule(),
    CantBeBlockedByCreaturesWithLessPowerRule(predicateEvaluator),
    RingBearerCantBeBlockedByGreaterPowerRule()
)
