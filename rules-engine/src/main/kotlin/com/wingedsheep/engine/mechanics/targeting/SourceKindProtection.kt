package com.wingedsheep.engine.mechanics.targeting

import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.handlers.TargetingSourceType
import com.wingedsheep.engine.mechanics.ManaValues
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.WasCastComponent
import com.wingedsheep.engine.state.components.battlefield.EnteredThisTurnComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.RingBearerComponent
import com.wingedsheep.engine.state.components.stack.SpellOnStackComponent
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.Parity
import com.wingedsheep.sdk.scripting.ProtectionScope
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import kotlinx.serialization.Serializable
import com.wingedsheep.engine.state.components.stack.EntitySnapshot

/**
 * A protection/hexproof quality read straight off the source when protection is checked, rather
 * than off its projected colours and types: spells, permanents that were cast this turn,
 * Ring-bearers, activated abilities, triggered abilities, and the parity of its mana value
 * (CR 702.16a — the quality "can be any characteristic value or information").
 */
@Serializable
enum class SourceKind(val phrase: String) {
    SPELL("spells"),
    NONCREATURE_PERMANENT("noncreature permanents"),
    MULTIPLE_CREATURE_TYPES("creatures with two or more creature types"),
    COLORED_SPELL("colored spells"),
    PERMANENT_CAST_THIS_TURN("permanents that were cast this turn"),
    RING_BEARER("Ring-bearers"),
    ACTIVATED_ABILITY("activated abilities"),
    TRIGGERED_ABILITY("triggered abilities"),
    ODD_MANA_VALUE("each odd mana value"),
    EVEN_MANA_VALUE("each even mana value");

    companion object {
        /** The source kind a [ProtectionScope] names, or null for a characteristic scope. */
        fun of(scope: ProtectionScope): SourceKind? = when (scope) {
            ProtectionScope.NoncreaturePermanents -> NONCREATURE_PERMANENT
            ProtectionScope.MultipleCreatureTypes -> MULTIPLE_CREATURE_TYPES
            ProtectionScope.Spells -> SPELL
            ProtectionScope.ColoredSpells -> COLORED_SPELL
            ProtectionScope.PermanentsCastThisTurn -> PERMANENT_CAST_THIS_TURN
            ProtectionScope.RingBearers -> RING_BEARER
            ProtectionScope.ActivatedAbilities -> ACTIVATED_ABILITY
            ProtectionScope.TriggeredAbilities -> TRIGGERED_ABILITY
            is ProtectionScope.ManaValueParity -> parity(scope.parity)
            else -> null
        }

        fun parity(parity: Parity): SourceKind = when (parity) {
            Parity.ODD -> ODD_MANA_VALUE
            Parity.EVEN -> EVEN_MANA_VALUE
        }
    }
}

/**
 * The one reading of [SourceKind] protection and hexproof, shared by every place that enforces
 * protection (targeting, target re-validation on resolution, damage prevention, attachment and
 * blocking) so the legs can't drift apart.
 *
 * The qualities are projected like every other protection scope — `PROTECTION_FROM_SOURCEKIND_<K>`
 * and `HEXPROOF_FROM_SOURCEKIND_<K>` — so losing all abilities drops them with the rest.
 */
object SourceKindProtection {

    // Asked of every candidate target and blocker, so the names are built once.
    private val PROTECTION_KEYWORDS = SourceKind.entries.map { "PROTECTION_FROM_SOURCEKIND_${it.name}" }
    private val HEXPROOF_KEYWORDS = SourceKind.entries.map { "HEXPROOF_FROM_SOURCEKIND_${it.name}" }

    fun protectionKeyword(kind: SourceKind): String = PROTECTION_KEYWORDS[kind.ordinal]

    fun hexproofKeyword(kind: SourceKind): String = HEXPROOF_KEYWORDS[kind.ordinal]

    private val spellTypeKeywords = CardType.entries.associateWith { ProtectionScope.CardType(it.name, spellsOnly = true).protectionKeyword() }

    /** A spell before it goes on the stack still has its card types. The caller establishes
     * spell status separately so this never treats an ability from an instant as an instant spell. */
    private fun protectedSpellType(state: GameState, protectedId: EntityId, sourceId: EntityId): CardType? {
        val keywords = state.projectedState.getKeywords(protectedId)
        if (keywords.isEmpty()) return null
        return state.getEntity(sourceId)?.get<CardComponent>()?.typeLine?.cardTypes
            ?.firstOrNull { spellTypeKeywords.getValue(it) in keywords }
    }

    private const val MANA_VALUE_PREFIX = "PROTECTION_FROM_MANAVALUE_"

    /**
     * The projected keyword for "protection from mana value <comparison> <value>"
     * ([ProtectionScope.ManaValue]) — `PROTECTION_FROM_MANAVALUE_GTE_3`, `PROTECTION_FROM_MANAVALUE_NEQ_2`.
     * Not a [SourceKind]: a threshold names an open-ended set of mana values, so it is matched
     * against the source's mana value rather than looked up by kind.
     */
    fun manaValueKeyword(scope: ProtectionScope.ManaValue): String =
        "$MANA_VALUE_PREFIX${scope.comparison.name}_${scope.value}"

    /** Parses a [manaValueKeyword] back into its scope, or null for any other keyword. */
    private fun manaValueScope(keyword: String): ProtectionScope.ManaValue? {
        if (!keyword.startsWith(MANA_VALUE_PREFIX)) return null
        val parts = keyword.substring(MANA_VALUE_PREFIX.length).split('_')
        if (parts.size != 2) return null
        val op = ComparisonOperator.entries.firstOrNull { it.name == parts[0] } ?: return null
        val value = parts[1].toIntOrNull() ?: return null
        return ProtectionScope.ManaValue(op, value)
    }

    /**
     * True when [protectedId] has a mana-value protection that [manaValue] matches. A source with
     * no mana value (an emblem, or a spell whose {X} is still unchosen) matches nothing.
     */
    private fun protectedFromManaValue(state: GameState, protectedId: EntityId, manaValue: Int?): Boolean {
        if (manaValue == null) return false
        return state.projectedState.getKeywords(protectedId).any { keyword ->
            manaValueScope(keyword)?.matches(manaValue) == true
        }
    }

    /** A spell: a card on the stack as a spell (CR 112.1), or a copy of one. */
    fun isSpell(state: GameState, entityId: EntityId): Boolean =
        state.getEntity(entityId)?.has<SpellOnStackComponent>() == true

    /** A spell (see [isSpell]) that is one or more colors (CR 105.2). */
    fun isColoredSpell(state: GameState, entityId: EntityId): Boolean =
        isSpell(state, entityId) && isColored(state, entityId)

    /**
     * Whether [entityId] is one or more colors — its own (or an off-battlefield SetColors')
     * colors for a spell, read the same way the colour protection legs read a spell's colors.
     */
    private fun isColored(state: GameState, entityId: EntityId): Boolean =
        state.projectedState.colorsOf(entityId).isNotEmpty()

    /**
     * A permanent that was cast this turn: on the battlefield, entered this turn, and entered by
     * resolving as a cast spell — the cast-origin markers are only written on that path and are
     * stripped when it leaves, so a blinked, reanimated, or token permanent doesn't qualify.
     */
    fun isPermanentCastThisTurn(state: GameState, entityId: EntityId): Boolean {
        if (entityId !in state.getBattlefield()) return false
        val container = state.getEntity(entityId) ?: return false
        if (!container.has<EnteredThisTurnComponent>()) return false
        return container.has<WasCastComponent>()
    }

    internal fun permanentCounters(state: GameState, id: EntityId): Map<CounterType, Int> =
        if (id in state.getBattlefield()) state.getEntity(id)?.get<CountersComponent>()?.counters.orEmpty()
        else emptyMap()

    private fun protectedFromCounters(state: GameState, id: EntityId, counters: Map<CounterType, Int>): Boolean =
        counters.any { (type, count) ->
            count > 0 && state.projectedState.hasKeyword(id, ProtectionScope.WithCounter(type).protectionKeyword())
        }

    /**
     * A Ring-bearer (CR 701.54): on the battlefield, carrying the designation, and controlled by
     * the player who chose it — the same reading as `StatePredicate.IsRingBearer`, so a stolen
     * Ring-bearer stops being one for protection too.
     */
    fun isRingBearer(state: GameState, entityId: EntityId): Boolean {
        if (entityId !in state.getBattlefield()) return false
        val bearer = state.getEntity(entityId)?.get<RingBearerComponent>() ?: return false
        return state.projectedState.getController(entityId) == bearer.ownerId
    }

    /**
     * [sourceId]'s mana value (CR 202.3), or null for a source without one (an emblem, a vanished
     * id). A face-down permanent's is 0 (CR 708.2a, 202.3a). A spell's {X} counts as the number chosen for
     * it (CR 202.3e): read off the stack object once it is there, or from [announcedX] while the
     * spell is still being cast and its targets are being checked.
     */
    fun manaValue(state: GameState, sourceId: EntityId, announcedX: Int? = null): Int? {
        val card = state.getEntity(sourceId)?.get<CardComponent>() ?: return null
        if (sourceId in state.getBattlefield() && state.projectedState.isFaceDown(sourceId)) return 0
        val pendingX = if (announcedX != null && sourceId !in state.stack &&
            card.manaValueOverride == null && card.manaCost.hasX
        ) announcedX * card.manaCost.xCount else 0
        return ManaValues.of(state, sourceId, card) + pendingX
    }

    /**
     * The mana value a spell or ability from [sourceId] carries as a targeting source: a spell's
     * own (null while its {X} is unchosen — see [spellManaValueKind]), an ability its source's.
     */
    private fun targetingManaValue(
        state: GameState,
        sourceId: EntityId,
        targetingSourceType: TargetingSourceType,
        announcedX: Int?
    ): Int? {
        if (targetingSourceType != TargetingSourceType.SPELL) return manaValue(state, sourceId)
        val card = state.getEntity(sourceId)?.get<CardComponent>() ?: return null
        val xUnchosen = announcedX == null && sourceId !in state.stack &&
            card.manaValueOverride == null && card.manaCost.hasX
        return if (xUnchosen) null else manaValue(state, sourceId, announcedX)
    }

    /** The mana-value parity kind of [sourceId], or null when it has no mana value. */
    private fun manaValueKind(state: GameState, sourceId: EntityId, announcedX: Int? = null): SourceKind? =
        manaValue(state, sourceId, announcedX)?.let { mv -> SourceKind.parity(if (mv % 2 == 0) Parity.EVEN else Parity.ODD) }

    /**
     * A spell's mana-value parity kind — or none while its {X} is still unchosen: legal-target
     * enumeration runs before X is announced, so it stays permissive (as `PredicateEvaluator`
     * does for an unbound X) and the cast's own validation re-checks with the announced value.
     */
    private fun spellManaValueKind(state: GameState, sourceId: EntityId, announcedX: Int?): SourceKind? {
        val card = state.getEntity(sourceId)?.get<CardComponent>() ?: return null
        val xUnchosen = announcedX == null && sourceId !in state.stack &&
            card.manaValueOverride == null && card.manaCost.hasX
        return if (xUnchosen) null else manaValueKind(state, sourceId, announcedX)
    }

    private val creatureTypes = com.wingedsheep.sdk.core.Subtype.ALL_CREATURE_TYPES.toHashSet()

    /**
     * The kind a permanent is by its card types alone: noncreature, or a creature with two or more
     * creature types. Null for anything else, including objects that aren't permanents.
     */
    internal fun permanentKind(state: GameState, id: EntityId, snapshot: EntitySnapshot? = null): SourceKind? {
        val creature: Boolean
        val subtypes: Set<String>
        if (snapshot != null) {
            if (snapshot.battlefieldEntryTimestamp == null) return null
            creature = snapshot.typeLine?.cardTypes?.contains(CardType.CREATURE) == true
            subtypes = snapshot.subtypes
        } else {
            if (id !in state.getBattlefield()) return null
            creature = state.projectedState.isCreature(id)
            subtypes = state.projectedState.getSubtypes(id)
        }
        return when {
            !creature -> SourceKind.NONCREATURE_PERMANENT
            subtypes.count { it in creatureTypes } >= 2 -> SourceKind.MULTIPLE_CREATURE_TYPES
            else -> null
        }
    }

    /** The object kinds — those that describe [sourceId] itself rather than a spell-or-ability. */
    private fun objectKinds(state: GameState, sourceId: EntityId): Set<SourceKind> = buildSet {
        permanentKind(state, sourceId)?.let(::add)
        if (isPermanentCastThisTurn(state, sourceId)) add(SourceKind.PERMANENT_CAST_THIS_TURN)
        if (isRingBearer(state, sourceId)) add(SourceKind.RING_BEARER)
        manaValueKind(state, sourceId)?.let(::add)
    }

    /** A departed source can have ceased to exist or become a different object with the same id. */
    private fun objectKinds(state: GameState, snapshot: EntitySnapshot): Set<SourceKind> = buildSet {
        permanentKind(state, snapshot.entityId, snapshot)?.let(::add)
        if (snapshot.wasCast && snapshot.enteredOnTurn == state.turnNumber) add(SourceKind.PERMANENT_CAST_THIS_TURN)
        if (snapshot.wasRingBearer) add(SourceKind.RING_BEARER)
        snapshot.manaValue?.let { add(SourceKind.parity(if (it % 2 == 0) Parity.EVEN else Parity.ODD)) }
    }

    /**
     * The kinds a spell or ability from [sourceId] has *as a targeting source*. A spell is known
     * from [targetingSourceType] (at cast time the card is still in hand, not yet on the stack);
     * an unknown type falls back to the source being a spell on the stack. Abilities additionally
     * carry their source's object qualities — "permanent cast this turn", "Ring-bearer" — (CR
     * 702.16b: "abilities from a source with the stated quality"). A spell carries its own mana
     * value's parity, counting [announcedX] while it is still being cast.
     */
    fun targetingKinds(
        state: GameState,
        sourceId: EntityId?,
        targetingSourceType: TargetingSourceType,
        announcedX: Int? = null,
        sourceSnapshot: EntitySnapshot? = null
    ): Set<SourceKind> = buildSet {
        when (targetingSourceType) {
            TargetingSourceType.SPELL -> {
                add(SourceKind.SPELL)
                if (sourceId != null && isColored(state, sourceId)) add(SourceKind.COLORED_SPELL)
            }
            TargetingSourceType.ACTIVATED_ABILITY -> add(SourceKind.ACTIVATED_ABILITY)
            TargetingSourceType.TRIGGERED_ABILITY -> add(SourceKind.TRIGGERED_ABILITY)
            TargetingSourceType.ANY -> if (sourceId != null && isSpell(state, sourceId)) {
                add(SourceKind.SPELL)
                if (isColored(state, sourceId)) add(SourceKind.COLORED_SPELL)
            }
        }
        when {
            sourceSnapshot != null -> addAll(objectKinds(state, sourceSnapshot))
            sourceId == null -> Unit
            targetingSourceType == TargetingSourceType.SPELL -> spellManaValueKind(state, sourceId, announcedX)?.let(::add)
            else -> addAll(objectKinds(state, sourceId))
        }
    }

    /**
     * Why [targetId] can't be targeted by a spell or ability from [sourceId] controlled by
     * [casterId], or null. Protection (CR 702.16b) blocks every controller; hexproof from a
     * quality (CR 702.11d) only opponents, and yields to hexproof suppression (CR 702.11e).
     */
    fun targetingError(
        state: GameState,
        targetId: EntityId,
        sourceId: EntityId?,
        casterId: EntityId,
        targetingSourceType: TargetingSourceType,
        predicateEvaluator: PredicateEvaluator,
        announcedX: Int? = null,
        sourceSnapshot: EntitySnapshot? = null
    ): String? {
        if (targetId !in state.getBattlefield()) return null
        val name = state.getEntity(targetId)?.get<CardComponent>()?.name ?: "target"
        // A departed source retains its own qualities even after the card re-enters.
        val departed = sourceSnapshot?.takeIf {
            it.entityId == sourceId && (sourceId !in state.getBattlefield() ||
                it.objectRef?.let(state::isCurrentObject) == false)
        }
        val counters = departed?.counters ?: sourceId?.let { permanentCounters(state, it) }.orEmpty()
        if (protectedFromCounters(state, targetId, counters)) {
            return "$name has protection from a permanent with this counter"
        }
        val manaValue = if (departed != null) departed.manaValue
            else sourceId?.let { targetingManaValue(state, it, targetingSourceType, announcedX) }
        if (protectedFromManaValue(state, targetId, manaValue)) {
            return "$name has protection from mana value $manaValue"
        }
        val kinds = targetingKinds(state, sourceId, targetingSourceType, announcedX, departed)
        if (kinds.isEmpty()) return null
        if (sourceId != null && SourceKind.SPELL in kinds) {
            protectedSpellType(state, targetId, sourceId)?.let {
                return "$name has protection from ${it.displayName.lowercase()} spells"
            }
        }
        val projected = state.projectedState
        kinds.firstOrNull { projected.hasKeyword(targetId, protectionKeyword(it)) }
            ?.let { return "$name has protection from ${it.phrase}" }
        val hexproof = kinds.firstOrNull { projected.hasKeyword(targetId, hexproofKeyword(it)) } ?: return null
        if (!HexproofSuppression.hexproofStops(state, projected, targetId, casterId, predicateEvaluator)) return null
        return "$name has hexproof from ${hexproof.phrase}"
    }

    /**
     * True when [protectedId] has protection from [sourceId] as an *object* — the damage,
     * attachment and blocking legs (CR 702.16c–f). Only [SourceKind.SPELL] and the object kinds
     * ([SourceKind.PERMANENT_CAST_THIS_TURN], [SourceKind.RING_BEARER], the mana-value parities)
     * describe objects; ability kinds never match here.
     */
    fun isProtectedFromObject(state: GameState, protectedId: EntityId, sourceId: EntityId?, sourceSnapshot: EntitySnapshot? = null): Boolean {
        if (sourceSnapshot != null) {
            val projected = state.projectedState
            return protectedFromCounters(state, protectedId, sourceSnapshot.counters) ||
                protectedFromManaValue(state, protectedId, sourceSnapshot.manaValue) ||
                objectKinds(state, sourceSnapshot).any { projected.hasKeyword(protectedId, protectionKeyword(it)) }
        }
        if (sourceId == null) return false
        val projected = state.projectedState
        if (isSpell(state, sourceId) && (projected.hasKeyword(protectedId, protectionKeyword(SourceKind.SPELL)) ||
                protectedSpellType(state, protectedId, sourceId) != null)
        ) return true
        if (projected.hasKeyword(protectedId, protectionKeyword(SourceKind.COLORED_SPELL)) && isColoredSpell(state, sourceId)) return true
        if (protectedFromCounters(state, protectedId, permanentCounters(state, sourceId))) return true
        if (protectedFromManaValue(state, protectedId, manaValue(state, sourceId))) return true
        return objectKinds(state, sourceId).any { projected.hasKeyword(protectedId, protectionKeyword(it)) }
    }
}
