package com.wingedsheep.engine.mechanics.layers

import com.wingedsheep.engine.event.GrantedStaticAbility
import com.wingedsheep.engine.handlers.DynamicAmountEvaluator
import com.wingedsheep.engine.mechanics.durations.GrantDurationGate
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Supertype
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.StaticAbility
import com.wingedsheep.sdk.scripting.ReplaceColoredMana
import com.wingedsheep.engine.state.EntityMap
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.state.components.identity.faceUpCardDefinition
import com.wingedsheep.engine.state.components.identity.isCopyOfSpell
import com.wingedsheep.engine.state.components.stack.SpellOnStackComponent

private val allCreatureTypes = Subtype.ALL_CREATURE_TYPES.toSet()

/**
 * An active "this object is also the chosen creature type" (or "every creature type") grant that
 * reaches **beyond** the battlefield (the Conspiracy / Leyline of Transformation / Maskwood Nexus clause "The same is true for creature
 * spells you control and creature cards you own that aren't on the battlefield").
 *
 * Built by [StateProjector] from each battlefield `GrantChosenSubtype` / `IsAllCreatureTypes` whose cross-zone flags are
 * set, then consulted by every subtype read-site for objects that have no battlefield projection
 * entry (spells on the stack, cards in hand/library/graveyard/exile/command) via
 * [ProjectedState.withCrossZoneSubtypes]. Battlefield permanents are unaffected — they get the
 * type through normal Layer 4 projection.
 *
 * @property controllerId The granting permanent's controller — the player who "controls" the
 *   affected spells and "owns" the affected cards (the asymmetry is in the card text).
 * @property subtypes The creature types granted: the one chosen as the granting permanent entered
 *   (Leyline of Transformation), or every creature type (Maskwood Nexus).
 * @property includeControlledSpells Grant reaches creature spells [controllerId] controls (stack).
 * @property includeOwnedCardsOutsideBattlefield Grant reaches creature cards [controllerId] owns in
 *   any non-battlefield, non-stack zone.
 * @property replacesCreatureTypes The objects lose their other creature types (Conspiracy).
 */
data class CrossZoneSubtypeGrant(
    val controllerId: EntityId,
    val subtypes: Set<String>,
    val includeControlledSpells: Boolean,
    val includeOwnedCardsOutsideBattlefield: Boolean,
    val replacesCreatureTypes: Boolean = false,
    /** Which objects the grant reaches, as the given state describes them; null for creature spells and cards. */
    val eligible: ((GameState, EntityId) -> Boolean)? = null
) {
    internal fun reaches(state: GameState, entityId: EntityId, card: CardComponent): Boolean =
        eligible?.invoke(state, entityId) ?: card.typeLine.isCreature
}

/**
 * The off-battlefield half of a `ModifyStats` ([Modification.ModifyPowerToughness.crossZone]): the
 * spells [playerId] controls and the cards that player owns outside the battlefield that are
 * [eligible] get [power]/[toughness] (The Muckslinger Gang).
 */
class CrossZoneStatBonus(
    val playerId: EntityId,
    val power: Int,
    val toughness: Int,
    val includeControlledSpells: Boolean,
    val includeOwnedCardsOutsideBattlefield: Boolean,
    val eligible: (GameState, EntityId) -> Boolean,
)

/**
 * Projected values for an entity after all effects are applied.
 */
data class ActiveEnchantmentRestriction(
    val sourceId: EntityId,
    val auras: com.wingedsheep.sdk.scripting.GameObjectFilter,
    val exceptSource: Boolean,
    val survivesSourceAbilityRemoval: Boolean = false
)

/**
 * One sparing protection grant behind a `PROTECTION_FROM_*` keyword: the permanent whose effect
 * granted it and which attachments that effect doesn't remove. See [ProjectedValues.protectionSpares].
 */
data class ProtectionSparing(
    val sourceId: EntityId,
    val spares: com.wingedsheep.sdk.scripting.ProtectionSpares
)

data class ProjectedValues(
    val power: Int? = null,
    val toughness: Int? = null,
    /**
     * The object's *base* power — its power after copy effects, characteristic-defining abilities
     * and effects that set power (layers 1 through 7b), before any 7c modification, counter or
     * 7e switch. Null until layer 7 has run (an intermediate projection built before it), and for
     * objects with no power.
     */
    val basePower: Int? = null,
    /** The toughness sibling of [basePower]. */
    val baseToughness: Int? = null,
    val name: String? = null,
    val hasNonlegendaryCreatureNames: Boolean = false,
    val keywords: Set<String> = emptySet(),
    /**
     * How many continuous effects granted each `RENOWN_<n>` / `ABSORB_<n>` (or bare `EXALTED` / `VANISHING`) string in [keywords] since the last "loses all abilities" or removal of that
     * keyword. [keywords] is a set, so two "attacking creatures you control have renown 1" grants
     * leave one `RENOWN_1`; this keeps the second instance, which CR 702.112c makes a second
     * trigger. Printed keywords are not counted. Read it through [ProjectedState.grantedKeywordInstances],
     * which gates on the keyword still being in [keywords].
     */
    val grantedKeywordInstances: Map<String, Int> = emptyMap(),
    /** Point-of-use abilities lowered through GrantStaticAbility, with duplicate instances retained. */
    val staticAbilities: List<com.wingedsheep.sdk.scripting.StaticAbility> = emptyList(),
    /**
     * Parallel to [staticAbilities]: the source of the continuous effect that gave each entry —
     * the holder itself for its own (printed or resolved-effect-gained) abilities, the granting
     * permanent for a [com.wingedsheep.sdk.scripting.GrantStaticAbility]. Lets a point-of-use
     * read date the ability by the later of holder and granter (CR 613.7a).
     */
    val staticAbilitySourceIds: List<EntityId> = emptyList(),
    /**
     * Replacement effects the object has through a [com.wingedsheep.sdk.scripting.GrantReplacementEffect]
     * (Layer 6) — beside, never instead of, its printed ones. Read through
     * [com.wingedsheep.engine.state.GameState.activeReplacementSource].
     */
    val replacementEffects: List<com.wingedsheep.sdk.scripting.ReplacementEffect> = emptyList(),
    val enchantmentRestrictions: List<ActiveEnchantmentRestriction> = emptyList(),
    /**
     * For each `PROTECTION_FROM_*` keyword in [keywords] held *only* by grants that spare some
     * attachments ("This effect doesn't remove this Aura"), those grants. A keyword absent here
     * has at least one ordinary holder — printed, or a grant that spares nothing — and removes
     * every attachment with its quality. Read through [ProjectedState.protectionRemovesAttachment].
     */
    val protectionSpares: Map<String, List<ProtectionSparing>> = emptyMap(),
    /**
     * Keywords this object "can't have or gain" (a [Modification.RemoveKeyword] with
     * `prohibitsGain`). Read through [ProjectedState.cantGainKeyword]: a resolving grant of one of
     * these is never created for this object (Archetype rulings), so it stays off even after the
     * prohibition ends.
     */
    val prohibitedKeywords: Set<String> = emptySet(),
    val colors: Set<String> = emptySet(),
    val types: Set<String> = emptySet(),
    val subtypes: Set<String> = emptySet(),
    val controllerId: EntityId? = null,
    val isFaceDown: Boolean = false,
    val isSuspected: Boolean = false,
    val cantAttack: Boolean = false,
    /** Attacking doesn't cause it to tap — a rule modification, not vigilance (Johan). */
    val attacksWithoutTapping: Boolean = false,
    /** Lethal damage to it is judged by its power rather than its toughness (Zilortha) — a rule modification. */
    val lethalDamageByPower: Boolean = false,
    val canAttackAsThoughHasty: Boolean = false,
    val hastyAttackDefenders: Set<EntityId> = emptySet(),
    val cantBlock: Boolean = false,
    val cantBeTurnedFaceUp: Boolean = false,
    val mustAttack: Boolean = false,
    val mustAttackPlayer: Boolean = false,
    /**
     * Players this creature must attack someone other than, if able — one entry per requirement
     * ([Modification.SetMustAttackOtherThan]); a player named twice stays twice.
     */
    val mustAttackOtherThan: List<EntityId> = emptyList(),
    /**
     * Objects this creature must attack if able — one entry per requirement
     * ([Modification.SetMustAttackDefender], Gideon Jura). Read at declaration by
     * `DirectedAttackRequirements`, which drops an object that has since left or changed zones.
     */
    val mustAttackDefenders: List<com.wingedsheep.engine.state.ObjectRef> = emptyList(),
    val mustBlock: Boolean = false,
    val cantBeBlockedExceptByFilters: List<com.wingedsheep.sdk.scripting.GameObjectFilter> = emptyList(),
    val canOnlyBlockCreaturesWithFilters: List<com.wingedsheep.sdk.scripting.GameObjectFilter> = emptyList(),
    val additionalBlockCount: Int = 0,
    /** Extra life every mana ability of this permanent costs to activate (Thran Portal). */
    val manaAbilityLifeTax: Int = 0,
    val lostAllAbilities: Boolean = false,
    /**
     * The latest timestamp among the "loses all abilities" effects applied to this object, or null
     * when none applied. Lets a grant that records its own layer-6 timestamp
     * ([com.wingedsheep.engine.event.GrantedTriggeredAbility.timestamp]) tell an earlier removal,
     * which it survives, from a later one, which strips it (CR 613.7).
     */
    val lostAllAbilitiesTimestamp: Long? = null,
    /** [lostAllAbilitiesTimestamp] over the effects that didn't spare mana abilities ([keepsManaAbilities]). */
    val lostManaAbilitiesTimestamp: Long? = null,
    /**
     * The layer-6 timestamp of this permanent's working "Cards in graveyards lose all abilities"
     * ([Modification.RemoveGraveyardAbilities]), or null. Read through
     * [ProjectedState.hasLostAbilitiesInGraveyard].
     */
    val removesGraveyardAbilitiesAt: Long? = null,
    /**
     * The working "cards you own that aren't on the battlefield have [keyword]" grants of this
     * permanent (Teferi, Mage of Zhalfir). Read through [ProjectedState.offBattlefieldKeywordRules].
     */
    val offBattlefieldKeywordGrants: List<Modification.GrantKeywordOffBattlefield> = emptyList(),
    /**
     * True when every "loses all abilities" effect on this object spared its mana abilities
     * (Blood Sun: "all lands lose all abilities except mana abilities"). Only meaningful with
     * [lostAllAbilities]; readers of mana abilities ask [ProjectedState.hasLostManaAbilities].
     */
    val keepsManaAbilities: Boolean = false,
    /** See [Modification.GrantExileOnDeathAbility]. */
    val hasExileOnDeathAbility: Boolean = false,
    /** See [Modification.GrantUnprojectedAbility]. */
    val hasUnprojectedAbility: Boolean = false,
    /**
     * True when a continuous effect SET this permanent's basic land types (Blood Moon,
     * Zhao's "nonbasic lands are Mountains", Spreading Seas, …). Such effects grant the
     * new type's intrinsic mana ability (CR 305.7), which survives even a lose-all-abilities
     * effect from the same source — unlike the intrinsic mana of a land's printed subtype,
     * which Imprisoned in the Moon does remove.
     */
    val basicLandTypesSetByEffect: Boolean = false
)

/**
 * One off-battlefield color reach (a `SetColors` or `GrantChosenColor` static's `offBattlefield`):
 * objects whose controller (a spell) or owner (a card outside the battlefield) is in [players] and
 * that [eligible] accepts have exactly [colors] — or, when [additive], [colors] in addition to the
 * ones they already have (Painter's Servant).
 */
class OffBattlefieldColorRule(
    val players: Set<EntityId>,
    val colors: Set<String>,
    /** The permanent whose static this is, for source-relative predicates in [eligibility]. */
    val sourceId: EntityId,
    /** Which objects the rule reaches, for callers that only hold a card definition. */
    val eligibility: GameObjectFilter,
    val eligible: (EntityId) -> Boolean,
    /** "In addition to its other colors": add [colors] rather than set them. */
    val additive: Boolean = false
) {
    /** The colors an object reached by this rule has, given the [current] ones before it applies. */
    fun applyTo(current: Set<String>): Set<String> = if (additive) current + colors else colors
}

/**
 * One working [Modification.GrantKeywordOffBattlefield]: the cards [ownerId] owns off the
 * battlefield that match [eligibility] have [keyword]. [sourceId] is the permanent granting it.
 */
class OffBattlefieldKeywordRule(
    val ownerId: EntityId,
    val keyword: String,
    val eligibility: GameObjectFilter,
    val sourceId: EntityId,
    /** Whether the object, as the given state describes it, matches [eligibility]. */
    val eligible: (GameState, EntityId) -> Boolean,
)

/**
 * The full projected game state.
 */
class ProjectedState(
    internal val baseState: GameState,
    projectedValues: Map<EntityId, ProjectedValues>,
    /**
     * Active cross-zone "is the chosen type" grants (Conspiracy / Leyline of Transformation).
     * Empty for virtually every game state, so [withCrossZoneSubtypes] short-circuits to no-op.
     */
    val crossZoneSubtypeGrants: List<CrossZoneSubtypeGrant> = emptyList(),
    /**
     * Card types granted to **non-battlefield** objects (spells on the stack, cards in
     * hand/library/graveyard/exile/command) by cross-zone `GrantCardType`s — Encroaching
     * Mycosynth's "the same is true for permanent spells you control and nonland permanent cards
     * you own that aren't on the battlefield". Resolved eagerly by `StateProjector`; empty for
     * virtually every game state. Battlefield permanents get the type through Layer 4 instead.
     */
    private val crossZoneCardTypes: Map<EntityId, Set<String>> = emptyMap(),
    /**
     * Colors set on **non-battlefield** objects by a `SetColors` static's off-battlefield reach —
     * Mycosynth Lattice's "All cards that aren't on the battlefield, spells, and permanents are
     * colorless" — and added by a `GrantChosenColor` one (Painter's Servant), as additive rules. In
     * layer order; empty for virtually every game state. Read lazily per object, so
     * a spell mid-resolution (popped off the stack list, still a spell) is reached too.
     */
    val offBattlefieldColorRules: List<OffBattlefieldColorRule> = emptyList(),
    /**
     * Keywords granted to cards **off the battlefield** (Teferi, Mage of Zhalfir). Empty for
     * virtually every game state. Read lazily per object, so a card judged as the face it is about
     * to be cast as is matched by that face.
     */
    val offBattlefieldKeywordRules: List<OffBattlefieldKeywordRule> = emptyList(),
    private val outsideStats: List<CrossZoneStatBonus> = emptyList(),
    /** See [ProjectionReuse.readsOnlyPermanents]. */
    internal val readsOnlyPermanents: Boolean = false,
    private val outsideAmounts: DynamicAmountEvaluator? = null
) {
    private val projectedValues: ProjectedValuesMap = ProjectedValuesMap.of(projectedValues)

    /** Only a cast or activation with targets needs the battlefield's target requirements. */
    internal val requiredTargetSubtypes by lazy(LazyThreadSafetyMode.PUBLICATION) {
        buildList<Pair<EntityId, String>> {
            for (id in baseState.getBattlefield()) {
                for (ability in getStaticAbilities(id)) {
                    if (ability is com.wingedsheep.sdk.scripting.OpponentsMustTargetSubtype) {
                        val controller = getController(id) ?: baseState.getEntity(id)?.get<ControllerComponent>()?.playerId ?: continue
                        add(controller to ability.subtype)
                    }
                }
            }
        }
    }

    /** Both cast enumerators and validation share this count for the current projection. */
    internal val stickerKickerGrants by lazy(LazyThreadSafetyMode.PUBLICATION) {
        buildMap<EntityId, Int> {
            for (id in baseState.getBattlefield()) {
                val count = getStaticAbilities(id).count { it == com.wingedsheep.sdk.scripting.GrantStickerKicker }
                if (count == 0) continue
                val seat = getController(id) ?: continue
                put(seat, (get(seat) ?: 0) + count)
            }
        }
    }

    /** Additional nonmana costs read at announcement (CR 601.2f, 602.2b). */
    internal val symbolTaxes by lazy(LazyThreadSafetyMode.PUBLICATION) {
        buildList<com.wingedsheep.sdk.scripting.SacrificePerManaSymbol> {
            for (id in baseState.getBattlefield()) {
                for (ability in getStaticAbilities(id)) {
                    if (ability is com.wingedsheep.sdk.scripting.SacrificePerManaSymbol) add(ability)
                }
            }
        }
    }

    /** The board's `CantAttackUnlessPermanentCost` statics, gathered on first use by `AttackPermanentCosts`. */
    internal var attackPermanentCosts:
        List<com.wingedsheep.engine.mechanics.combat.CombatStaticScan.Entry<com.wingedsheep.sdk.scripting.CantAttackUnlessPermanentCost>>? = null

    /** Combat tap costs are consulted for every candidate attacker and blocker. */
    internal var combatTapCosts:
        List<com.wingedsheep.engine.mechanics.combat.CombatStaticScan.Entry<com.wingedsheep.sdk.scripting.CantAttackOrBlockUnlessPay>>? = null

    private var damageColorMask: Set<String>? = null

    /** Only damage prevention, protection and damage replacement see this view of the colors.
     * Triggers inspecting the source, targeting, etc. continue to use its actual colors. */
    internal fun damageColors(colors: Set<String>): Set<String> {
        if (colors.isEmpty()) return colors
        val mask = damageColorMask ?: buildSet {
            for (holder in baseState.getBattlefield()) {
                for (ability in getStaticAbilities(holder)) {
                    if (ability is com.wingedsheep.sdk.scripting.ColorlessDamageSources) {
                        ability.colors.mapTo(this) { it.name }
                    }
                }
            }
        }.also { damageColorMask = it }
        return if (mask.isNotEmpty() && colors.any { it in mask }) emptySet() else colors
    }

    /** This projection as that of [state], for which [ProjectionReuse] has found it still holds. */
    internal fun carriedTo(state: GameState): ProjectedState =
        ProjectedState(
            state, projectedValues, outsideStats = outsideStats, readsOnlyPermanents = true,
            outsideAmounts = outsideAmounts
        ).also {
            it.battlefieldByController = battlefieldByController
            // The permanents' definitions, faces and granted statics are the same too.
            it.knownStaticHolders = knownStaticHolders?.takeIf { known -> known.state === baseState }
                ?.let { known -> StaticHolders(state, known.cardRegistry, known.holders) }
        }

    /**
     * The colors of any object, in any zone: its projected colors on the battlefield, else the
     * colors an off-battlefield `SetColors` gives it, else its printed colors. The one read for
     * "what color is this" wherever the object may be a spell or a card off the battlefield —
     * reading `CardComponent.colors` directly misses Mycosynth Lattice.
     */
    fun colorsOf(entityId: EntityId): Set<String> {
        projectedValues.find(entityId)?.let { return it.colors }
        offBattlefieldColors(entityId)?.let { return it }
        return baseState.getEntity(entityId)
            ?.get<com.wingedsheep.engine.state.components.identity.CardComponent>()
            ?.colors?.mapTo(linkedSetOf()) { it.name } ?: emptySet()
    }

    /** [colorsOf] as [Color]s. */
    fun colorSetOf(entityId: EntityId): Set<Color> = colorsOf(entityId).mapNotNullTo(linkedSetOf()) { name ->
        Color.entries.firstOrNull { it.name == name }
    }

    /**
     * The off-battlefield color override for [entityId], or null when none applies: the last rule,
     * in layer order, that reaches it — a spell its controller's rule reaches, a card outside the
     * battlefield its owner's rule reaches.
     */
    fun offBattlefieldColors(entityId: EntityId): Set<String>? {
        if (offBattlefieldColorRules.isEmpty() || projectedValues.containsKey(entityId)) return null
        val container = baseState.getEntity(entityId) ?: return null
        val card = container.get<com.wingedsheep.engine.state.components.identity.CardComponent>() ?: return null
        val spell = container.get<com.wingedsheep.engine.state.components.stack.SpellOnStackComponent>()
        val player = if (spell != null) {
            container.get<com.wingedsheep.engine.state.components.identity.ControllerComponent>()?.playerId ?: spell.casterId
        } else {
            if (entityId in baseState.getBattlefield()) return null
            card.ownerId
        }
        var result: Set<String>? = null
        for (rule in offBattlefieldColorRules) {
            if (player in rule.players && rule.eligible(entityId)) {
                result = rule.applyTo(result ?: card.colors.mapTo(linkedSetOf()) { it.name })
            }
        }
        return result
    }

    /**
     * The colors a spell printed with [printed] has as [casterId] casts it: [printed], unless an
     * off-battlefield `SetColors` reaching that player's spells sets them (Mycosynth Lattice) or a
     * `GrantChosenColor` adds to them (Painter's Servant). For
     * callers that judge a spell from its definition before or while it is cast; [entityId] is the
     * card being cast, needed only by a rule whose reach is filtered.
     */
    fun spellColors(casterId: EntityId, printed: Set<Color>, entityId: EntityId? = null): Set<Color> {
        var result = printed
        for (rule in offBattlefieldColorRules) {
            if (casterId !in rule.players) continue
            val reaches = rule.eligibility.cardPredicates.isEmpty() || (entityId != null && rule.eligible(entityId))
            if (reaches) result = rule.applyTo(result.mapTo(linkedSetOf()) { it.name })
                .mapNotNullTo(linkedSetOf()) { name -> Color.entries.firstOrNull { it.name == name } }
        }
        return result
    }

    /**
     * The card types a cross-zone `GrantCardType` adds to a non-battlefield object (see
     * [crossZoneCardTypes]). Read by `PredicateEvaluator`'s type predicates for objects with no
     * projection entry, so a Mycosynth-granted artifact drives "artifact spell" / "artifact card"
     * checks everywhere a filter is evaluated.
     */
    fun crossZoneGrantedCardTypes(entityId: EntityId): Set<String> = crossZoneCardTypes[entityId] ?: emptySet()

    /**
     * The keywords an off-battlefield `GrantKeyword` gives [entityId], a card in any zone but the
     * battlefield or a spell that is a card (a copy of a spell isn't one). [state] is the state
     * describing the object, which may carry the characteristics it is about to be cast with. A
     * graveyard card under a newer "Cards in graveyards lose all abilities" has none.
     */
    fun offBattlefieldGrantedKeywords(state: GameState, entityId: EntityId): Set<String> {
        if ((offBattlefieldKeywordRules.isEmpty() && state.stickerSheets.isEmpty()) ||
            projectedValues.containsKey(entityId)
        ) return emptySet()
        val container = state.getEntity(entityId) ?: return emptySet()
        val ownerId = container.get<CardComponent>()?.ownerId ?: return emptySet()
        if (entityId in state.getBattlefield() || container.isCopyOfSpell()) return emptySet()
        val granted = offBattlefieldKeywordRules
            .filter {
                it.ownerId == ownerId && it.eligible(state, entityId) && !graveyardGrantFromLost(entityId, it.sourceId)
            }
            .mapTo(linkedSetOf()) { it.keyword }
        for (item in container.get<com.wingedsheep.engine.state.components.identity.StickersComponent>()?.placed.orEmpty()) {
            if (item.kind != com.wingedsheep.sdk.model.StickerKind.ABILITY || graveyardGrantLost(entityId, item.timestamp)) continue
            val script = com.wingedsheep.sdk.dsl.StickerAbilities.get(item.number, item.slot)
            script.keywords.mapTo(granted) { it.name }
            script.script.staticAbilities.filterIsInstance<com.wingedsheep.sdk.scripting.GrantKeyword>().mapTo(granted) { it.keyword }
        }
        return granted
    }

    fun getBaseState(): GameState = baseState

    /**
     * [subtypes] — the ones a **non-battlefield** object (a creature spell on the stack, or a creature
     * card in hand/library/graveyard/exile/command) has of itself — after the cross-zone
     * [CrossZoneSubtypeGrant]s that reach it, in the order Layer 4 applies them. Battlefield permanents
     * come back unchanged: they get the type via normal Layer 4 projection ([getSubtypes]).
     *
     * Read by the subtype predicates in `PredicateEvaluator`
     * for objects with no projection entry, so a Leyline-granted type drives type-matters checks
     * (targeting "a Zombie spell" / "a Zombie card in your graveyard", search filters, …).
     */
    fun withCrossZoneSubtypes(state: GameState, entityId: EntityId, subtypes: Set<String>): Set<String> =
        applySubtypeGrants(crossZoneGrantsOn(state, entityId), subtypes)

    /**
     * [subtypes] — the ones the face being cast has of itself — after the cross-zone grants over
     * [casterId]'s creature spells. For what looks at a spell while it is being cast (cost modifiers,
     * restricted mana), when the card may still sit in the zone it is cast from (CR 601.2a, 601.2f).
     */
    fun spellSubtypes(casterId: EntityId, isCreature: Boolean, subtypes: Set<String>): Set<String> =
        if (crossZoneSubtypeGrants.isEmpty() || !isCreature) subtypes
        else applySubtypeGrants(
            crossZoneSubtypeGrants.filter { it.includeControlledSpells && it.controllerId == casterId }, subtypes
        )

    private fun applySubtypeGrants(grants: List<CrossZoneSubtypeGrant>, subtypes: Set<String>): Set<String> =
        grants.fold(subtypes) { current, grant ->
            (if (grant.replacesCreatureTypes) current - allCreatureTypes else current) + grant.subtypes
        }

    private fun crossZoneGrantsOn(state: GameState, entityId: EntityId): List<CrossZoneSubtypeGrant> {
        if (crossZoneSubtypeGrants.isEmpty()) return emptyList()
        val container = state.getEntity(entityId) ?: return emptyList()
        val card = container.get<CardComponent>() ?: return emptyList()

        return if (state.isSpellOnStack(entityId)) {
            // A spell's controller is its ControllerComponent if present, else its caster.
            val controller = container.get<ControllerComponent>()?.playerId
                ?: container.get<SpellOnStackComponent>()?.casterId
                ?: return emptyList()
            crossZoneSubtypeGrants.filter { it.includeControlledSpells && it.controllerId == controller && it.reaches(state, entityId, card) }
        } else {
            // Battlefield permanents are covered by Layer 4 projection, not this overlay.
            if (entityId in state.getBattlefield()) return emptyList()
            val owner = card.ownerId ?: return emptyList()
            crossZoneSubtypeGrants.filter { it.includeOwnedCardsOutsideBattlefield && it.controllerId == owner && it.reaches(state, entityId, card) }
        }
    }

    /** Layer 7c applies to spells by controller and to cards in other zones by owner. */
    internal fun creatureStatBonus(entityId: EntityId, power: Boolean): Int {
        if (outsideStats.isEmpty() || entityId in baseState.getBattlefield()) return 0
        val container = baseState.getEntity(entityId) ?: return 0
        val card = container.get<CardComponent>() ?: return 0
        val caster = container.get<SpellOnStackComponent>()?.casterId
        val player = caster ?: card.ownerId
        return outsideStats.sumOf {
            val reached = it.playerId == player &&
                (if (caster != null) it.includeControlledSpells else it.includeOwnedCardsOutsideBattlefield) &&
                it.eligible(baseState, entityId)
            if (!reached) 0 else if (power) it.power else it.toughness
        }
    }

    /**
     * The part of the bonus [casterId]'s spells get, for what looks at the spell [spellId] is becoming
     * while it may still sit in the zone it is cast from. The spell-side twin of [spellSubtypes].
     */
    internal fun spellStatBonus(casterId: EntityId, spellId: EntityId, power: Boolean): Int =
        outsideStats.sumOf {
            if (it.playerId != casterId || !it.includeControlledSpells || !it.eligible(baseState, spellId)) 0
            else if (power) it.power else it.toughness
        }

    private fun creatureStatOutsideBattlefield(entityId: EntityId, power: Boolean): Int? {
        if (creatureStatBonus(entityId, power) == 0 && (baseState.stickerSheets.isEmpty() ||
                baseState.getEntity(entityId)?.has<com.wingedsheep.engine.state.components.identity.StickersComponent>() != true)
        ) return null
        // The same calculation as target predicates, including characteristic-defining abilities,
        // ability loss in graveyards and counters carried into another zone.
        return outsideAmounts?.offBattlefieldStat(baseState, entityId, power, this)
    }

    fun getPower(entityId: EntityId): Int? = projectedValues.find(entityId)?.power ?: creatureStatOutsideBattlefield(entityId, true)

    /** See [ProjectedValues.basePower]. */
    fun getBasePower(entityId: EntityId): Int? = projectedValues.find(entityId)?.basePower

    /** See [ProjectedValues.baseToughness]. */
    fun getBaseToughness(entityId: EntityId): Int? = projectedValues.find(entityId)?.baseToughness

    fun getToughness(entityId: EntityId): Int? = projectedValues.find(entityId)?.toughness ?: creatureStatOutsideBattlefield(entityId, false)

    /**
     * The object's projected name, if a continuous effect has overwritten it (CR 612.8 —
     * Layer 3 text-changing, e.g. Witness Protection's [Modification.SetName]). Null when no
     * such effect is active; callers should fall back to [com.wingedsheep.engine.state.components.identity.CardComponent.name].
     */
    fun getName(entityId: EntityId): String? = projectedValues.find(entityId)?.name

    /** A printed saddle cost and a granted saddle cost are alternatives. */
    fun saddleRequirement(entityId: EntityId, definition: com.wingedsheep.sdk.model.CardDefinition?): Int? {
        val printed = if (hasLostAllAbilities(entityId)) null else definition?.keywordAbilities
            ?.filterIsInstance<com.wingedsheep.sdk.scripting.KeywordAbility.Numeric>()
            ?.filter { it.keyword == Keyword.SADDLE }?.minOfOrNull { it.n }
        val granted = getKeywords(entityId).mapNotNull {
            if (it.startsWith("SADDLE_")) it.substringAfter('_').toIntOrNull() else null
        }.minOrNull()
        return listOfNotNull(printed, granted).minOrNull()
    }

    fun getKeywords(entityId: EntityId): Set<String> = projectedValues.find(entityId)?.keywords ?: emptySet()

    /**
     * Every "bands with other [quality]" keyword (CR 702.22b) some permanent has. Empty in
     * virtually every game; computed once per projection for the client's per-card band
     * qualities rather than re-scanning the battlefield for each card.
     */
    val bandsWithOtherInPlay: Set<String> by lazy {
        projectedValues.values.asSequence()
            .flatMap { it.keywords.asSequence() }
            .filter { com.wingedsheep.sdk.scripting.KeywordAbility.BandsWithOther.isBandsWithOther(it) }
            .toSet()
    }

    /**
     * Every `CANT_BE_TARGETED_BY_*` keyword some permanent has — the projected form of
     * `CantBeTargetedBy` qualities, among others. Empty in virtually every game; computed once per
     * projection so a targeting attempt can skip its per-candidate check when nothing could block it.
     */
    val cantBeTargetedByKeywordsInPlay: Set<String> by lazy {
        projectedValues.values.asSequence()
            .flatMap { it.keywords.asSequence() }
            .filter { it.startsWith("CANT_BE_TARGETED_BY_") }
            .toSet()
    }

    fun hasKeyword(entityId: EntityId, keyword: String): Boolean =
        getKeywords(entityId).contains(keyword)

    /** Whether [entityId] "can't have or gain" [keyword] — see [ProjectedValues.prohibitedKeywords]. */
    fun cantGainKeyword(entityId: EntityId, keyword: String): Boolean =
        projectedValues.find(entityId)?.prohibitedKeywords?.contains(keyword) == true

    /**
     * Whether [entityId]'s protection keyword [keyword] would remove [attachmentId] from it under
     * the unattached-attachment state-based action (CR 704.5m/n): it has the keyword, and not
     * every effect giving it spares this attachment ([com.wingedsheep.sdk.scripting.ProtectionSpares]).
     * Sparing is per effect — one ordinary holder of the same keyword still removes it.
     */
    fun protectionRemovesAttachment(
        entityId: EntityId,
        keyword: String,
        attachmentId: EntityId,
        attachmentIsAura: Boolean
    ): Boolean {
        if (!hasKeyword(entityId, keyword)) return false
        val grants = projectedValues.find(entityId)?.protectionSpares?.get(keyword) ?: return true
        return grants.any { grant ->
            when (grant.spares) {
                com.wingedsheep.sdk.scripting.ProtectionSpares.NONE -> true
                com.wingedsheep.sdk.scripting.ProtectionSpares.SELF -> grant.sourceId != attachmentId
                com.wingedsheep.sdk.scripting.ProtectionSpares.AURAS -> !attachmentIsAura
                com.wingedsheep.sdk.scripting.ProtectionSpares.CONTROLLED_ATTACHMENTS ->
                    getController(grant.sourceId) != getController(attachmentId)
            }
        }
    }

    /**
     * The number of instances of the granted keyword string [keyword] the object has — one per
     * continuous effect that granted it (see [ProjectedValues.grantedKeywordInstances]), zero when
     * the projected keywords don't hold it. A string present without a tally (put there by a path
     * other than a keyword grant) counts once.
     */
    fun grantedKeywordInstances(entityId: EntityId, keyword: String): Int {
        val values = projectedValues.find(entityId) ?: return 0
        if (keyword !in values.keywords) return 0
        return maxOf(1, values.grantedKeywordInstances[keyword] ?: 0)
    }

    /**
     * How many continuous effects granted [keyword] to the object — the raw tally behind
     * [grantedKeywordInstances], zero when no grant put it there (it is printed). Each keyword counter
     * is a grant of its own. For keywords whose instances also come from elsewhere, e.g. exalted and vanishing.
     */
    fun keywordGrantCount(entityId: EntityId, keyword: String): Int {
        val values = projectedValues.find(entityId) ?: return 0
        if (keyword !in values.keywords) return 0
        return values.grantedKeywordInstances[keyword] ?: 0
    }

    fun hasKeyword(entityId: EntityId, keyword: Keyword): Boolean =
        getKeywords(entityId).containsKeyword(keyword)

    fun hasKeyword(entityId: EntityId, flag: com.wingedsheep.sdk.core.AbilityFlag): Boolean =
        hasKeyword(entityId, flag.name)

    /**
     * Whether counters can be put on this object, per "[this] can't have counters put on it"
     * effects (e.g. Blossombind). Centralizes the prohibition so every counter-placing path —
     * effects (AddCounters, DoubleCounters, ...) and costs (Blight) alike — agrees. CR 614.17b:
     * because the event can't happen, a player can't even choose to pay a cost that includes it,
     * so blight target pools must exclude such creatures rather than silently dropping the counter.
     *
     * Players answer here too: a player can't get counters while a `LockPlayerCountersEffect` lock
     * on them holds (Suncleanser) or a `PlayersCantGetCounters` static covers them (Solemnity) —
     * players aren't projected, so both are read through `GameState.cantGetCounters`.
     */
    fun canReceiveCounters(entityId: EntityId): Boolean =
        !hasKeyword(entityId, com.wingedsheep.sdk.core.AbilityFlag.CANT_RECEIVE_COUNTERS) &&
            !baseState.cantGetCounters(entityId)

    /**
     * Whether counters of [counterType] can be put on this object: neither the all-kinds
     * prohibition above nor a kind-scoped one ("can't have +1/+1 counters put on them" —
     * Blightbeetle) applies. Every path that places a known kind asks this one.
     */
    fun canReceiveCounters(entityId: EntityId, counterType: com.wingedsheep.sdk.core.CounterType): Boolean =
        !hasKeyword(entityId, com.wingedsheep.sdk.core.AbilityFlag.CANT_RECEIVE_COUNTERS) &&
            !hasKeyword(entityId, cantReceiveCountersKeyword(counterType)) &&
            !baseState.cantGetCounters(entityId, counterType)

    /** A prohibited removal cannot pay for a move or consume the stun replacement. */
    fun canRemoveCounters(entityId: EntityId, counterType: com.wingedsheep.sdk.core.CounterType): Boolean =
        counterType != com.wingedsheep.sdk.core.CounterType.STUN ||
            !hasKeyword(entityId, com.wingedsheep.sdk.core.AbilityFlag.CANT_REMOVE_STUN_COUNTERS)

    companion object {
        /** The projected keyword a kind-scoped `CantReceiveCounters` grants: `CANT_RECEIVE_COUNTERS_<KIND>`. */
        fun cantReceiveCountersKeyword(counterType: com.wingedsheep.sdk.core.CounterType): String =
            "${com.wingedsheep.sdk.core.AbilityFlag.CANT_RECEIVE_COUNTERS.name}_${counterType.name}"
    }

    /**
     * Whether this permanent can become suspected, per "can't become suspected" effects (Airtight
     * Alibi). Read by the one shared suspect implementation (`SuspectExecutor`), so it gates the
     * whole designation — status, menace and can't-block together — from every source that could
     * suspect: a spell, a triggered ability, or a creature's own attack trigger.
     *
     * Not the same question as [isSuspected]: a creature already suspected when the prohibition
     * arrives stays suspected (the flag stops it *becoming* suspected, it doesn't un-suspect —
     * that's `RemoveSuspectedEffect`, which Airtight Alibi's own enters trigger also does).
     */
    fun canBecomeSuspected(entityId: EntityId): Boolean =
        !hasKeyword(entityId, com.wingedsheep.sdk.core.AbilityFlag.CANT_BECOME_SUSPECTED)

    fun getColors(entityId: EntityId): Set<String> = projectedValues.find(entityId)?.colors ?: emptySet()

    fun hasColor(entityId: EntityId, color: Color): Boolean =
        getColors(entityId).contains(color.name)

    /** Whether any permanent has the projected [type], found once per projection. */
    fun anyHasType(type: String): Boolean = projectedValues.anyHasType(type)

    /** Whether any permanent [hasKeyword], found once per projection. */
    fun anyHasKeyword(keyword: Keyword): Boolean = projectedValues.anyHasKeyword(keyword)

    fun getTypes(entityId: EntityId): Set<String> = projectedValues.find(entityId)?.types ?: emptySet()

    fun hasType(entityId: EntityId, type: String): Boolean =
        getTypes(entityId).contains(type)

    fun isCreature(entityId: EntityId): Boolean = hasType(entityId, "CREATURE")

    fun isPlaneswalker(entityId: EntityId): Boolean = hasType(entityId, "PLANESWALKER")

    /** CR 310 — a battle: it has defense counters, a protector, and can be attacked. */
    fun isBattle(entityId: EntityId): Boolean = hasType(entityId, "BATTLE")

    fun isLegendary(entityId: EntityId): Boolean = hasType(entityId, "LEGENDARY")

    /** CR 205.4g — a snow permanent; its mana is the only mana that pays `{S}` (CR 107.4h). */
    fun isSnow(entityId: EntityId): Boolean = hasType(entityId, "SNOW")

    /** CR 205.4f — a world permanent, subject to the world rule (CR 704.5k). */
    fun isWorld(entityId: EntityId): Boolean = hasType(entityId, "WORLD")

    /**
     * Subtypes in any zone. A battlefield projection is authoritative even when empty, since
     * type changes can remove all printed types, including those supplied by Changeling.
     * Use the caller’s [state] for other zones because it may model an alternate spell face.
     */
    fun subtypesOf(state: GameState, entityId: EntityId): Set<String> {
        projectedValues.find(entityId)?.let { return it.subtypes }
        val card = state.getEntity(entityId)?.get<CardComponent>() ?: return emptySet()
        val printed = card.typeLine.subtypes
        val changeling = Keyword.CHANGELING in card.baseKeywords
        val own = when {
            changeling && printed.all { it.value in allCreatureTypes } -> allCreatureTypes
            !changeling && printed.isEmpty() -> emptySet()
            !changeling && printed.size == 1 -> setOf(printed.first().value)
            else -> buildSet {
                printed.forEach { add(it.value) }
                if (changeling) addAll(allCreatureTypes)
            }
        }
        return withCrossZoneSubtypes(state, entityId, own)
    }

    fun getSubtypes(entityId: EntityId): Set<String> = projectedValues.find(entityId)?.subtypes ?: emptySet()

    /**
     * Supertypes projected onto this entity (e.g. LEGENDARY). Supertypes are stored in the same
     * projected [types] set as card types, so they are isolated by name here for protection checks.
     */
    fun getSupertypes(entityId: EntityId): Set<String> =
        Supertype.fromProjectedTypes(getTypes(entityId)).mapTo(mutableSetOf()) { it.name }

    fun hasSubtype(entityId: EntityId, subtype: String): Boolean =
        getSubtypes(entityId).any { it.equals(subtype, ignoreCase = true) }

    fun isFaceDown(entityId: EntityId): Boolean = projectedValues.find(entityId)?.isFaceDown == true

    fun isSuspected(entityId: EntityId): Boolean = projectedValues.find(entityId)?.isSuspected == true

    fun canAttackAsThoughHasty(entityId: EntityId): Boolean = projectedValues.find(entityId)?.canAttackAsThoughHasty == true
    fun hastyAttackDefenders(entityId: EntityId): Set<EntityId> = projectedValues.find(entityId)?.hastyAttackDefenders.orEmpty()

    fun cantAttack(entityId: EntityId): Boolean = projectedValues.find(entityId)?.cantAttack == true

    fun attacksWithoutTapping(entityId: EntityId): Boolean = projectedValues.find(entityId)?.attacksWithoutTapping == true

    fun cantBlock(entityId: EntityId): Boolean = projectedValues.find(entityId)?.cantBlock == true

    /**
     * The total marked damage at which [entityId] has been dealt lethal damage (CR 120.6, 704.5g):
     * its toughness — or its power, under a "lethal damage … is determined by their power rather
     * than their toughness" rule modification (Zilortha, Strength Incarnate). Under that rule a
     * creature with 0 or less power still needs at least 1 damage marked, since 704.5g only
     * destroys a creature that has damage marked on it.
     */
    fun lethalDamageThreshold(entityId: EntityId): Int {
        val values = projectedValues.find(entityId) ?: return 0
        return if (values.lethalDamageByPower) maxOf(values.power ?: 0, 1) else values.toughness ?: 0
    }

    fun cantBeTurnedFaceUp(entityId: EntityId): Boolean =
        projectedValues.find(entityId)?.cantBeTurnedFaceUp == true

    fun mustAttack(entityId: EntityId): Boolean = projectedValues.find(entityId)?.mustAttack == true

    fun mustAttackPlayer(entityId: EntityId): Boolean = projectedValues.find(entityId)?.mustAttackPlayer == true

    fun mustAttackOtherThan(entityId: EntityId): List<EntityId> =
        projectedValues.find(entityId)?.mustAttackOtherThan.orEmpty()

    fun mustAttackDefenders(entityId: EntityId): List<com.wingedsheep.engine.state.ObjectRef> =
        projectedValues.find(entityId)?.mustAttackDefenders.orEmpty()

    fun mustBlock(entityId: EntityId): Boolean = projectedValues.find(entityId)?.mustBlock == true

    fun getCantBeBlockedExceptByFilters(entityId: EntityId): List<com.wingedsheep.sdk.scripting.GameObjectFilter> =
        projectedValues.find(entityId)?.cantBeBlockedExceptByFilters ?: emptyList()

    fun getCanOnlyBlockCreaturesWithFilters(entityId: EntityId): List<com.wingedsheep.sdk.scripting.GameObjectFilter> =
        projectedValues.find(entityId)?.canOnlyBlockCreaturesWithFilters ?: emptyList()

    fun getAdditionalBlockCount(entityId: EntityId): Int =
        projectedValues.find(entityId)?.additionalBlockCount ?: 0

    /**
     * The additional life each mana ability of [entityId] costs to activate — Thran Portal's
     * [com.wingedsheep.sdk.scripting.ManaAbilitiesCostAdditionalLife]. 0 for nearly everything.
     */
    fun getManaAbilityLifeTax(entityId: EntityId): Int =
        projectedValues.find(entityId)?.manaAbilityLifeTax ?: 0

    fun getStaticAbilities(entityId: EntityId): List<com.wingedsheep.sdk.scripting.StaticAbility> =
        projectedValues.find(entityId)?.staticAbilities ?: emptyList()

    /** See [ProjectedValues.replacementEffects]. */
    fun getGrantedReplacementEffects(entityId: EntityId): List<com.wingedsheep.sdk.scripting.ReplacementEffect> =
        projectedValues.find(entityId)?.replacementEffects ?: emptyList()

    /**
     * The ids of the effect sources behind [getStaticAbilities], index for index — see
     * [ProjectedValues.staticAbilitySourceIds].
     */
    fun getStaticAbilitySourceIds(entityId: EntityId): List<EntityId> =
        projectedValues.find(entityId)?.staticAbilitySourceIds ?: emptyList()

    fun hasLostAllAbilities(entityId: EntityId): Boolean =
        projectedValues.find(entityId)?.lostAllAbilities == true

    /**
     * Whether the abilities printed on this permanent's card are gone: it lost all abilities, or it is
     * face down (CR 708.2). Every reader of what a permanent's card says it does asks this.
     */
    fun hasNoPrintedAbilities(entityId: EntityId): Boolean =
        projectedValues.find(entityId)?.let { it.lostAllAbilities || it.isFaceDown } == true

    /**
     * Whether this object's own mana abilities (CR 605.1a) are gone: it lost all abilities and no
     * "except mana abilities" clause spared them. Every reader of a permanent's mana abilities asks
     * this rather than [hasLostAllAbilities], which also covers Blood Sun's lands.
     *
     * A face-down permanent has none of its printed abilities either (CR 708.2), so it answers true:
     * a face-down Zoetic Cavern or Rattleclaw Mystic is not a mana source. Granted ones are kept.
     */
    fun hasLostManaAbilities(entityId: EntityId): Boolean =
        projectedValues.find(entityId)?.let { it.isFaceDown || (it.lostAllAbilities && !it.keepsManaAbilities) } == true

    /**
     * Whether an ability the permanent [entityId] was granted at [grantTimestamp] is gone: a "loses
     * all abilities" effect with a later timestamp took it (CR 613.7). A null timestamp is an ability
     * of the object itself kept in a grant store (a token's own mana ability, a copy exception), gone
     * with any removal and while the object is face down (CR 708.2). A removal that spares mana abilities (Blood Sun) leaves an [isManaAbility]
     * grant. Readers of the activated, state-triggered and keyword grant stores ask this, or the shared
     * [GrantDurationGate] check built on it.
     */
    fun abilityGrantLost(entityId: EntityId, grantTimestamp: Long?, isManaAbility: Boolean = false): Boolean {
        if (grantTimestamp == null && projectedValues.find(entityId)?.isFaceDown == true) return true
        val lostAt =
            if (isManaAbility) projectedValues.find(entityId)?.lostManaAbilitiesTimestamp else abilitiesStrippedAt(entityId)
        return !GrantDurationGate.survivesAbilityLoss(grantTimestamp, lostAt)
    }

    /**
     * The static abilities resolved effects handed out ([GameState.grantedStaticAbilities]) that
     * work right now: each one's "for as long as …" duration holds, and its holder still has it. A
     * later "loses all abilities" effect takes a gained ability (CR 613.7), as a later "Cards in
     * graveyards lose all abilities" takes a graveyard card's; a record mirroring a token's own
     * static goes with any removal and while the token is face down. What an effect only states about
     * the object ("can't be blocked this turn") is no ability of it (CR 113.12) and stays, and so
     * does a rule a player holds. A token's own static reads as its text now does (CR 612.4), any other
     * as it was given (CR 612.3), so a reader changes no word. Every point-of-use reader of granted
     * statics asks this, never the raw store.
     */
    val liveStaticGrants: List<GrantedStaticAbility> by lazy(LazyThreadSafetyMode.NONE) {
        val grants = if (baseState.stickerSheets.isEmpty()) baseState.grantedStaticAbilities
            else baseState.grantedStaticAbilities + baseState.stickerGrants.statics
        if (grants.isEmpty()) grants else grants.filter { grant ->
            if (grant.startsAfterTurn != null &&
                (baseState.turnNumber <= grant.startsAfterTurn || !baseState.isActiveTurnFor(grant.entityId))
            ) return@filter false
            GrantDurationGate.holds(baseState, grant.entityId, grant.sourceId, grant.duration, grant.durationPlayer, this) &&
                (!grant.isAbility || !abilityGrantLost(grant.entityId, grant.layerTimestamp) &&
                    !graveyardGrantLost(grant.entityId, grant.layerTimestamp))
        }.map { it.asItReads(baseState) }
    }

    /** A production replacement follows the ability's controller, even when it adds mana to
     * someone else's pool. Only mana-producing effects and the payment planner need this view. */
    private val coloredManaReplacements by lazy(LazyThreadSafetyMode.PUBLICATION) {
        buildMap<EntityId, Color> {
            for (id in baseState.getBattlefield()) {
                for (ability in getStaticAbilities(id)) {
                    if (ability is ReplaceColoredMana) put(getController(id) ?: continue, ability.color)
                }
            }
            for (grant in liveStaticGrants) {
                val rule = grant.ability as? ReplaceColoredMana ?: continue
                val holder = grant.entityId
                if (holder in baseState.turnOrder) put(holder, rule.color)
            }
        }
    }

    internal fun coloredManaReplacement(controller: EntityId): Color? = coloredManaReplacements[controller]

    /** The [liveStaticGrants] held by [entityId]. */
    fun liveStaticGrantsOn(entityId: EntityId): List<StaticAbility> =
        if (liveStaticGrants.isEmpty()) emptyList()
        else liveStaticGrants.filter { it.entityId == entityId }.map { it.ability }

    /**
     * [abilityGrantLost] for an ability a static of [granterId] — a permanent or an emblem — gives a
     * group the permanent [entityId] is in ("Creatures you control have '{T}: …'"). The effect has the
     * granter's timestamp, or [staticGainedAt] when the granter gained that static later (CR 613.7a).
     */
    fun abilityGrantFromLost(
        entityId: EntityId,
        granterId: EntityId,
        isManaAbility: Boolean,
        staticGainedAt: Long? = null,
    ): Boolean {
        if (!hasLostAllAbilities(entityId)) return false
        val granterAt = LayerTimestamps.of(baseState, granterId)
        return abilityGrantLost(entityId, maxOf(granterAt, staticGainedAt ?: granterAt), isManaAbility)
    }

    /**
     * The timestamp at which cards in graveyards lost all abilities (Yixlid Jailer), or null when
     * nothing is doing that: the latest of the working "Cards in graveyards lose all abilities"
     * effects. An ability such a card gained later survives (CR 613.7).
     */
    val graveyardAbilitiesLostAt: Long? by lazy(LazyThreadSafetyMode.NONE) {
        projectedValues.values.maxOfOrNull { it.removesGraveyardAbilitiesAt ?: Long.MIN_VALUE }
            ?.takeIf { it != Long.MIN_VALUE }
    }

    /** [graveyardAbilitiesLostAt] for the one battlefield permanent [entityId], or null if it removes nothing. */
    fun removesGraveyardAbilitiesAt(entityId: EntityId): Long? = projectedValues.find(entityId)?.removesGraveyardAbilitiesAt

    /**
     * Whether [entityId] is a card in a graveyard that has lost the abilities printed on it.
     *
     * Separate from [hasLostAllAbilities], which is about permanents and stays false here: a card
     * leaving a graveyard still enters with its own replacement effects, and one put there from the
     * battlefield still has its "dies" triggers (they look back), so each reader of an ability that
     * functions *in* the graveyard asks this one explicitly. Abilities the card was granted go
     * through [graveyardGrantLost], which compares timestamps.
     */
    fun hasLostAbilitiesInGraveyard(entityId: EntityId): Boolean =
        graveyardAbilitiesLostAt != null && baseState.logicalZone(entityId)?.zoneType == Zone.GRAVEYARD

    /**
     * Whether an ability granted to the graveyard card [entityId] at [grantTimestamp] is gone: the
     * removal came later (CR 613.7). A null timestamp is a grant that recorded none, read as older.
     */
    fun graveyardGrantLost(entityId: EntityId, grantTimestamp: Long?): Boolean {
        val lostAt = graveyardAbilitiesLostAt ?: return false
        return lostAt > (grantTimestamp ?: Long.MIN_VALUE) && hasLostAbilitiesInGraveyard(entityId)
    }

    /**
     * [graveyardGrantLost] for an ability the battlefield permanent [granterId] gives a group of
     * graveyard cards ("Each artifact creature card in your graveyard has encore"): its effect has
     * the granter's own timestamp (CR 613.7a).
     */
    fun graveyardGrantFromLost(entityId: EntityId, granterId: EntityId): Boolean =
        graveyardAbilitiesLostAt != null && graveyardGrantLost(
            entityId,
            baseState.getEntity(granterId)
                ?.get<com.wingedsheep.engine.state.components.battlefield.TimestampComponent>()?.timestamp
        )

    /**
     * The timestamp of the latest "loses all abilities" effect on [entityId], or null when it has
     * its abilities. See [ProjectedValues.lostAllAbilitiesTimestamp].
     */
    fun abilitiesStrippedAt(entityId: EntityId): Long? =
        projectedValues.find(entityId)?.takeIf { it.lostAllAbilities }?.let { it.lostAllAbilitiesTimestamp ?: Long.MAX_VALUE }

    /** See [Modification.GrantExileOnDeathAbility]. */
    fun hasExileOnDeathAbility(entityId: EntityId): Boolean =
        projectedValues.find(entityId)?.hasExileOnDeathAbility == true

    /** See [ProjectedValues.basicLandTypesSetByEffect]. */
    fun hasBasicLandTypesSetByEffect(entityId: EntityId): Boolean =
        projectedValues.find(entityId)?.basicLandTypesSetByEffect == true

    fun getController(entityId: EntityId): EntityId? = projectedValues.find(entityId)?.controllerId

    fun getProjectedValues(entityId: EntityId): ProjectedValues? = projectedValues.find(entityId)

    fun getAllProjectedValues(): Map<EntityId, ProjectedValues> = projectedValues

    fun getBattlefieldControlledBy(playerId: EntityId): List<EntityId> =
        (battlefieldByController ?: baseState.getBattlefield().groupBy(::getController).also { battlefieldByController = it })[playerId]
            .orEmpty()

    @Volatile
    private var battlefieldByController: Map<EntityId?, List<EntityId>>? = null

    /**
     * The face-up permanents whose card has any static ability in [cardRegistry], at whatever Class
     * level or behind whatever door, or that hold one a continuous effect gave them, in battlefield
     * order. Permission and grant scans ask about every candidate source in turn; walking only these
     * keeps that from being quadratic in the size of the board. A superset: whether each static is
     * live is the caller's question.
     */
    internal fun staticAbilityHolders(state: GameState, cardRegistry: com.wingedsheep.engine.registry.CardRegistry): List<EntityId> {
        knownStaticHolders?.let { if (it.state === state && it.cardRegistry === cardRegistry) return it.holders }
        val holders = state.abilitySources().filter { id ->
            val definition = state.faceUpCardDefinition(id, cardRegistry) ?: return@filter false
            definition.script.mayHaveStatics() || definition.cardFaces.any { it.script.mayHaveStatics() } ||
                getStaticAbilities(id).isNotEmpty() ||
                state.getEntity(id)?.get<CardComponent>()?.copyStaticAbilities?.isNotEmpty() == true
        }
        knownStaticHolders = StaticHolders(state, cardRegistry, holders)
        return holders
    }

    private fun com.wingedsheep.sdk.model.CardScript.mayHaveStatics(): Boolean =
        staticAbilities.isNotEmpty() || classLevels.any { it.staticAbilities.isNotEmpty() }

    private class StaticHolders(
        val state: GameState,
        val cardRegistry: com.wingedsheep.engine.registry.CardRegistry,
        val holders: List<EntityId>,
    )

    @Volatile
    private var knownStaticHolders: StaticHolders? = null
}

/**
 * The projection as it stands partway through the layers, for judging a condition, filter or dynamic
 * amount against updated types, controllers and so on.
 *
 * Each permanent is copied when it is first read, since most questions concern one or two of them.
 * So ask everything before changing [projectedValues] again: a permanent first read after a change
 * shows the change.
 */
internal fun buildIntermediateProjectedState(
    state: GameState,
    projectedValues: Map<EntityId, MutableProjectedValues>
): ProjectedState = ProjectedState(state, SnapshotOnRead(projectedValues))

/** Every projected permanent's values. A type of its own so the many reads of it don't box the id as [Map.get] does. */
private sealed class ProjectedValuesMap : AbstractMap<EntityId, ProjectedValues>() {
    abstract fun find(id: EntityId): ProjectedValues?
    open fun anyHasType(type: String): Boolean = values.any { type in it.types }
    open fun anyHasKeyword(keyword: Keyword): Boolean = values.any { it.keywords.containsKeyword(keyword) }
    override fun get(key: EntityId): ProjectedValues? = find(key)

    companion object {
        fun of(map: Map<EntityId, ProjectedValues>): ProjectedValuesMap =
            map as? ProjectedValuesMap ?: FinishedValues(map)
    }
}

/** The outcome of a whole projection, in the order of [source]. */
private class FinishedValues(source: Map<EntityId, ProjectedValues>) : ProjectedValuesMap() {
    private val ids: Array<EntityId?> = source.keys.toTypedArray()
    private val found: Array<ProjectedValues> = source.values.toTypedArray()
    private val index: IntArray = EntityMap.indexOf(ids)

    override val size: Int get() = ids.size
    override fun containsKey(key: EntityId): Boolean = EntityMap.positionOf(key, ids, index) >= 0
    override fun find(id: EntityId): ProjectedValues? {
        val at = EntityMap.positionOf(id, ids, index)
        return if (at < 0) null else found[at]
    }

    @Volatile
    private var typesInPlay: Set<String>? = null

    @Volatile
    private var keywordsInPlay: Set<String>? = null

    override fun anyHasType(type: String): Boolean =
        type in (typesInPlay ?: found.flatMapTo(HashSet()) { it.types }.also { typesInPlay = it })

    override fun anyHasKeyword(keyword: Keyword): Boolean =
        (keywordsInPlay ?: found.flatMapTo(HashSet()) { it.keywords }.also { keywordsInPlay = it }).containsKeyword(keyword)

    override val values: Collection<ProjectedValues> get() = found.asList()
    override val entries: Set<Map.Entry<EntityId, ProjectedValues>>
        get() = ids.indices.associate { ids[it]!! to found[it] }.entries
}

/** [source] with each entry copied on first read, in the same order. */
private class SnapshotOnRead(private val source: Map<EntityId, MutableProjectedValues>) : ProjectedValuesMap() {
    private val taken = HashMap<EntityId, ProjectedValues>()

    override val size: Int get() = source.size
    override fun containsKey(key: EntityId): Boolean = source.containsKey(key)
    override fun find(id: EntityId): ProjectedValues? =
        taken[id] ?: source[id]?.snapshot()?.also { taken[id] = it }

    override val entries: Set<Map.Entry<EntityId, ProjectedValues>>
        get() = source.keys.associateWith { getValue(it) }.entries
}

/**
 * Whether a projected keyword-string set gives its object [keyword] — either the bare name or the
 * numeric `<KEYWORD>_<n>` form printed and granted numeric keywords project as (printed toxic 2 is
 * `TOXIC_2`, "gains toxic 1" adds `TOXIC_1`). "A creature with toxic" asks about the keyword, not
 * any particular N, so both forms answer it; `PROTECTION_FROM_RED` and friends don't, because only
 * a digit suffix is a numeric instance.
 */
fun Set<String>.containsKeyword(keyword: Keyword): Boolean {
    val name = keyword.name
    if (name in this) return true
    if (isEmpty()) return false
    return any { it.isNumericInstanceOf(name) }
}

/**
 * A filter such as "a creature with hexproof" includes every variant of the keyword (CR 702.11).
 * Targeting checks [containsKeyword] for unconditional hexproof and tests each quality against
 * the source separately. Protection variants likewise count once for a filter such as Akroma's.
 */
internal fun Set<String>.matchesKeywordPredicate(keyword: Keyword): Boolean = when (keyword) {
    Keyword.HEXPROOF -> keyword.name in this || any { it.startsWith("HEXPROOF_FROM_") }
    Keyword.PROTECTION -> keyword.name in this || any { it.startsWith("PROTECTION_FROM_") }
    else -> containsKeyword(keyword)
}

/** Whether this projected keyword string is [keywordName]'s numeric `<KEYWORD>_<n>` form. */
private fun String.isNumericInstanceOf(keywordName: String): Boolean {
    val digits = keywordName.length + 1
    if (length <= digits || this[digits - 1] != '_' || !startsWith(keywordName)) return false
    for (i in digits until length) if (!this[i].isDigit()) return false
    return true
}
