package com.wingedsheep.engine.mechanics.layers

import com.wingedsheep.engine.handlers.ConditionEvaluationContext
import com.wingedsheep.engine.handlers.ConditionEvaluator
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.linkedexile.LinkedExileLookup
import com.wingedsheep.engine.legalactions.utils.donorCards
import com.wingedsheep.engine.mechanics.AbilityPresence
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.chosenCardName
import com.wingedsheep.engine.state.components.battlefield.chosenColor
import com.wingedsheep.engine.state.components.battlefield.chosenCreatureType
import com.wingedsheep.engine.state.components.battlefield.chosenLandType
import com.wingedsheep.engine.state.components.battlefield.entitiesChoice
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.CommanderComponent
import com.wingedsheep.engine.state.components.identity.CommanderRegistryComponent
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.KeywordCardPool
import com.wingedsheep.sdk.scripting.KeywordFamily
import com.wingedsheep.sdk.scripting.ProtectionQualities
import com.wingedsheep.sdk.scripting.ProtectionSpares
import com.wingedsheep.sdk.model.EntityId

/**
 * Applies continuous effects and counters to mutable projected values.
 */
internal class EffectApplicator(
    /**
     * Source conditions are evaluated while the projection is still being built, so this is
     * [StateProjector]'s non-reentrant evaluator: reaching for the canonical lazy
     * GameState.projectedState here would re-enter the projector's initializer and recurse until
     * the stack overflows (e.g. a Layer-7 conditional P/T static ability whose source condition
     * counts creatures via a battlefield aggregate). Its empty default projection falls back to
     * base CardComponent values, exactly as CDA resolution does.
     */
    private val conditionEvaluator: ConditionEvaluator
) {
    private val dynamicAmountEvaluator = conditionEvaluator.amounts

    /**
     * Adds a granted keyword string. A numeric grant `<KEYWORD>_<n>` (granted toxic, granted
     * bushido) is *summed* into any `<KEYWORD>_<m>` already there rather than added beside it: the
     * projected keyword set can't hold two equal strings, so two "gains toxic 1" grants — or a
     * printed toxic 2 plus a granted toxic 2 — would otherwise collapse to one and lose the N the
     * readers sum (CR 702.164b's total toxic value, `KeywordValue`).
     *
     * Crew, renown and absorb are the exceptions: each `<KEYWORD>_<n>` is a separate ability,
     * not a share of one total (a Vehicle with crew 3 that gains crew 1 can be crewed for 1, not 4;
     * renown 1 twice is two triggers, CR 702.112c, not one renown 2; each absorb applies
     * separately, CR 702.64c), so distinct Ns sit side by side. Renown and absorb grants are also tallied in [MutableProjectedValues.grantedKeywordInstances],
     * because the set alone can't tell one "has renown 1" grant from two — and unlike crew, the
     * number of those instances matters. Exalted, flanking and vanishing are tallied the same way:
     * each grant of one is its own triggered ability, so two "other creatures you control have
     * exalted" statics give a creature two instances, and a Maelstrom Djinn turned face up twice
     * has two vanishing countdowns (CR 702.63c).
     */
    /** "Hexproof from [quality]" is a hexproof ability (CR 702.11d), so "can't have hexproof" covers it. */
    private fun prohibited(values: MutableProjectedValues, keyword: String): Boolean =
        keyword in values.prohibitedKeywords ||
            (keyword.startsWith(HEXPROOF_FROM_PREFIX) && Keyword.HEXPROOF.name in values.prohibitedKeywords)

    private fun addKeyword(values: MutableProjectedValues, keyword: String) {
        // "Can't have or gain [keyword]" (Modification.RemoveKeyword.prohibitsGain) beats any grant.
        if (prohibited(values, keyword)) return
        values.protectionSpares.remove(keyword)
        val keywords = values.keywords
        val split = keyword.lastIndexOf('_')
        val n = if (split > 0) keyword.substring(split + 1).toIntOrNull() else null
        val tallied = keyword.startsWith(RENOWN_PREFIX) || keyword.startsWith(ABSORB_PREFIX)
        if (n == null || tallied || keyword.startsWith(CREW_PREFIX)) {
            keywords.add(keyword)
            if (tallied || keyword == EXALTED_KEYWORD || keyword == VANISHING_KEYWORD || keyword == FADING_KEYWORD || keyword == FLANKING_KEYWORD) {
                values.grantedKeywordInstances.merge(keyword, 1, Int::plus)
            }
            return
        }
        val prefix = keyword.substring(0, split + 1)
        val existing = keywords.firstOrNull { it.startsWith(prefix) && it.substring(prefix.length).toIntOrNull() != null }
        if (existing == null) {
            keywords.add(keyword)
        } else {
            keywords.remove(existing)
            keywords.add(prefix + (existing.substring(prefix.length).toInt() + n))
        }
    }

    /**
     * Adds a protection keyword from a grant that spares some attachments, keeping
     * [MutableProjectedValues.protectionSpares] to the keywords no ordinary source holds: a sparing
     * grant of a keyword already held by an ordinary source changes nothing, and an ordinary grant
     * ([addKeyword]) drops the keyword's sparing record.
     */
    private fun addProtection(values: MutableProjectedValues, keyword: String, spares: ProtectionSpares, sourceId: EntityId) {
        if (spares == ProtectionSpares.NONE) {
            // Each protected mana value is a distinct quality. Adding two numeric suffixes
            // would replace both protections with one from a different mana value.
            if (keyword !in values.prohibitedKeywords) {
                values.keywords.add(keyword)
                values.protectionSpares.remove(keyword)
            }
            return
        }
        val sparing = ProtectionSparing(sourceId, spares)
        if (values.keywords.add(keyword)) values.protectionSpares[keyword] = mutableListOf(sparing)
        else values.protectionSpares[keyword]?.add(sparing)
    }

    /**
     * Adds protection keywords from an ordinary source — one that spares nothing — as a set: a
     * numbered protection ("mana value other than N") is one quality, never summed as [addKeyword]
     * would. An ordinary holder ends any sparing record for those keywords.
     */
    private fun addOrdinaryProtections(values: MutableProjectedValues, keywords: Collection<String>) {
        values.keywords.addAll(keywords)
        keywords.forEach(values.protectionSpares::remove)
    }

    /** The protections of one grant: [addOrdinaryProtections], or [addProtection] for each when it [spares] any. */
    private fun addProtections(values: MutableProjectedValues, keywords: Collection<String>, spares: ProtectionSpares, sourceId: EntityId) {
        if (spares == ProtectionSpares.NONE) addOrdinaryProtections(values, keywords)
        else keywords.forEach { addProtection(values, it, spares, sourceId) }
    }

    /**
     * Whether [effect]'s own condition holds and the permanent that granted its ability, if any,
     * still does so, judged over the projection built so far.
     */
    fun conditionsHold(
        effect: ContinuousEffect,
        state: GameState,
        projectedValues: Map<EntityId, MutableProjectedValues>
    ): Boolean {
        val sourceCondition = effect.sourceCondition
        if (sourceCondition != null) {
            val sourceValues = projectedValues[effect.sourceId]
            val ctx = ConditionEvaluationContext.Projection(
                sourceId = effect.sourceId,
                sourceValues = sourceValues,
                projectedValues = projectedValues,
                fallbackControllerId = effect.controllerId
            )
            if (!conditionEvaluator.evaluate(state, sourceCondition, ctx)) return false
        }
        val grantedBy = effect.grantedBy
        if (grantedBy != null) {
            val granterValues = projectedValues[grantedBy]
            if (!effect.grantStartedBeforeAbility && granterValues?.lostAllAbilities == true) return false
            val grantCondition = effect.grantCondition
            if (grantCondition != null && !conditionEvaluator.evaluate(state, grantCondition,
                    ConditionEvaluationContext.Projection(grantedBy, granterValues, projectedValues))) return false
        }
        return true
    }

    private fun grantProtectionFromControlledColors(
        mod: Modification.GrantProtectionFromControlledColors,
        effect: ContinuousEffect,
        state: GameState,
        projectedValues: Map<EntityId, MutableProjectedValues>,
        values: MutableProjectedValues,
    ) {
        // Protection from the colors of permanents the source's controller controls
        // (e.g., Pledge of Loyalty). Read the projected controller + projected colors
        // so color-changing effects (Layer 5) are reflected; colorless permanents add
        // no color.
        val sourceController = projectedValues[effect.sourceId]?.controllerId
            ?: state.getEntity(effect.sourceId)?.get<ControllerComponent>()?.playerId
        if (sourceController != null) {
            val colors = mutableSetOf<String>()
            when (mod.qualities) {
                ProtectionQualities.PERMANENT_COLORS -> for (other in projectedValues.values) {
                    if (other.controllerId == sourceController) colors.addAll(other.colors)
                }
                ProtectionQualities.MISSING_COMMANDER_COLORS -> {
                    val commanders = state.getEntity(sourceController)?.get<CommanderRegistryComponent>()?.commanderIds.orEmpty()
                    val identity = commanders.flatMap { id ->
                        state.getEntity(id)?.get<CommanderComponent>()?.colorIdentity.orEmpty()
                    }
                    // Without a commander the quality is undefined and grants nothing (CR 903.4f).
                    if (commanders.isNotEmpty()) for (color in com.wingedsheep.sdk.core.Color.entries) {
                        if (color !in identity) colors.add(color.name)
                    }
                }
                ProtectionQualities.ARTIFACT_MANA_VALUES -> for ((id, other) in projectedValues) {
                    if (other.controllerId != sourceController || "ARTIFACT" !in other.types) continue
                    val card = state.getEntity(id)?.get<CardComponent>() ?: continue
                    val mv = com.wingedsheep.engine.mechanics.ManaValues.of(state, id, card)
                    addProtection(values, "PROTECTION_FROM_MANAVALUE_EQ_$mv", mod.spares, effect.sourceId)
                }
            }
            // One grant per color, however many permanents share it.
            for (colorName in colors) {
                addProtection(values, "PROTECTION_FROM_$colorName", mod.spares, effect.sourceId)
            }
        }
    }

    /** The objects whose keywords a [Modification.GrantKeywordsOfCards] shares. */
    private fun keywordDonors(
        cards: KeywordCardPool,
        effect: ContinuousEffect,
        state: GameState,
        projectedValues: Map<EntityId, MutableProjectedValues>,
    ): List<EntityId> = when (cards) {
        KeywordCardPool.OPPOSING_CREATURES_WITH_DIFFERENT_NAME -> {
            val source = projectedValues[effect.sourceId]
            val controller = source?.controllerId ?: effect.controllerId
            val name = source?.name ?: state.getEntity(effect.sourceId)?.get<CardComponent>()?.name
            val opponents = controller?.let(state::getOpponents).orEmpty()
            state.getBattlefield().filter { id ->
                val donor = projectedValues[id] ?: return@filter false
                val donorName = donor.name ?: state.getEntity(id)?.get<CardComponent>()?.name
                "CREATURE" in donor.types && donor.controllerId in opponents && donorName != name
            }
        }
        KeywordCardPool.CREATURE_CARDS_IN_GRAVEYARDS -> if (
            // Yixlid Jailer: those cards have no keywords left to share.
            projectedValues.values.any { it.removesGraveyardAbilitiesAt != null }
        ) emptyList() else state.turnOrder.flatMap { playerId ->
            state.getGraveyard(playerId).filter {
                state.getEntity(it)?.get<CardComponent>()?.typeLine?.isCreature == true
            }
        }
        KeywordCardPool.CREATURE_CARDS_IN_EXILE -> state.turnOrder.flatMap { playerId ->
            state.getExile(playerId).filter { id ->
                val card = state.getEntity(id) ?: return@filter false
                !card.has<com.wingedsheep.engine.state.components.identity.FaceDownComponent>() &&
                    card.get<CardComponent>()?.typeLine?.isCreature == true
            }
        }
        KeywordCardPool.CRAFT_MATERIALS -> state.getEntity(effect.sourceId)
            ?.get<com.wingedsheep.engine.state.components.battlefield.CraftedFromExiledComponent>()
            ?.exiledIds.orEmpty().filter { id -> state.turnOrder.any { id in state.getExile(it) } }
        KeywordCardPool.CARDS_EXILED_WITH_SOURCE ->
            LinkedExileLookup.exiledCards(state, effect.sourceId)
        // Soulflayer: the payment record, wherever those cards are now ("was
        // exiled" is history). "Creature card" is the card's own type line.
        KeywordCardPool.CREATURE_CARDS_EXILED_WITH_DELVE ->
            state.getEntity(effect.sourceId)
                ?.entitiesChoice(com.wingedsheep.sdk.scripting.ChoiceSlot.DELVED_CARDS)
                ?.entityIds
                ?.filter { state.getEntity(it)?.get<CardComponent>()?.typeLine?.isCreature == true }
                .orEmpty()
        // Those cards aren't in the game: [removedFromDraftKeywords] reads the notes about them.
        KeywordCardPool.CREATURE_CARDS_REMOVED_FROM_DRAFT -> emptyList()
    }

    /** What [mod] shares of the keywords [playerId] noted for creature cards removed from the draft. */
    private fun removedFromDraftKeywords(mod: Modification.GrantKeywordsOfCards, state: GameState, playerId: EntityId?): Set<String> {
        val notes = playerId?.let(state::getEntity)
            ?.get<com.wingedsheep.engine.state.components.player.DraftNotesComponent>()?.notes ?: return emptySet()
        val hexproof = KeywordFamily.HEXPROOF in mod.families
        return buildSet {
            notes.creatureKeywords.values.flatten()
                .filter { it.name in mod.keywords || (hexproof && it == Keyword.HEXPROOF) }
                .mapTo(this) { it.name }
            if (hexproof) notes.creatureHexproofFrom.values.flatten()
                .flatMapTo(this, com.wingedsheep.engine.mechanics.targeting.HexproofFromRules::keywordsFor)
        }
    }

    fun applyEffect(
        effect: ContinuousEffect,
        state: GameState,
        projectedValues: MutableMap<EntityId, MutableProjectedValues>,
        restrictionSurvivesSourceAbilityRemoval: Boolean = false
    ) {
        if (!conditionsHold(effect, state, projectedValues)) return

        // A donor pool is the same for every recipient, so it's read once.
        val unprojected = effect.modification as? Modification.GrantUnprojectedAbility
        val donorPool by lazy(LazyThreadSafetyMode.NONE) {
            unprojected?.donated?.let { donated ->
                donorCards(
                    state, effect.sourceId, conditionEvaluator.predicates, donated.donors, donated.cardFilter,
                    buildIntermediateProjectedState(state, projectedValues)
                ).map { it.second }
            }
        }
        val grantsAbility by lazy(LazyThreadSafetyMode.NONE) {
            donorPool?.any(AbilityPresence::hasActivatedAbilityToDonate) ?: true
        }
        val grantsManaAbility by lazy(LazyThreadSafetyMode.NONE) {
            donorPool?.any(AbilityPresence::hasManaAbilityToDonate) ?: (unprojected?.isManaAbility == true)
        }
        for (entityId in effect.affectedEntities) {
            val values = projectedValues.getOrPut(entityId) { MutableProjectedValues() }

            when (val mod = effect.modification) {
                is Modification.SetPowerToughness -> {
                    if (mod.creaturesOnly && "CREATURE" !in values.types) continue
                    values.power = mod.power
                    values.toughness = mod.toughness
                }
                is Modification.SetPowerToughnessDynamic -> {
                    // The dynamic value *is* the base P/T, recomputed on every projection pass:
                    // either an effect-granted "base power is equal to …" (CR 613.4b, layer 7b) or
                    // a star/star CDA (CR 604.3), which CR 613.4a actually puts in layer 7a but
                    // which this engine lowers into SET_VALUES alongside the 7b sets — see the
                    // KDoc on Modification.SetPowerToughnessDynamic.
                    // Fall back to the effect's captured controller when the source has left the
                    // battlefield (its ControllerComponent is gone) — Titania's Song's until-EOT
                    // linger keeps animating after the enchantment leaves.
                    val controllerId = projectedValues[effect.sourceId]?.controllerId
                        ?: state.getEntity(effect.sourceId)?.get<ControllerComponent>()?.playerId
                        ?: effect.controllerId
                    // CR 208.3a: an effect setting the base P/T of a *noncreature* permanent is
                    // still created, it just "doesn't do anything unless that permanent becomes a
                    // creature". Layer 4 has already been applied into `values.types` by the time
                    // we get here and the gate is re-asked on every pass, so a Vehicle crewed later
                    // in the turn does pick the value up. Note the fixed SetPower / SetToughness /
                    // SetPowerToughness branches below write unconditionally — this is the one
                    // place the dynamic and fixed base-P/T sets genuinely diverge.
                    if (controllerId != null && "CREATURE" in values.types) {
                        val context = EffectContext(
                            sourceId = effect.sourceId,
                            controllerId = controllerId,
                            affectedEntityId = entityId
                        )
                        val intermediateProjected = buildIntermediateProjectedState(state, projectedValues)
                        // A null half means "leave that stat alone" — the same semantics as
                        // SetBaseStatsEffect's null power/toughness, so "base power is equal to X"
                        // does not silently zero the printed toughness.
                        // Both are read before either is written: the snapshot is taken on read.
                        val power = mod.power?.let { dynamicAmountEvaluator.evaluate(state, it, context, intermediateProjected) }
                        val toughness = mod.toughness?.let { dynamicAmountEvaluator.evaluate(state, it, context, intermediateProjected) }
                        power?.let { values.power = it }
                        toughness?.let { values.toughness = it }
                    }
                }
                is Modification.SetPower -> {
                    values.power = mod.power
                }
                is Modification.SetToughness -> {
                    values.toughness = mod.toughness
                }
                is Modification.ModifyPowerToughness -> {
                    // CR 208.3: noncreature permanents have no power/toughness, even if printed
                    // values appear on them (e.g., a Vehicle that isn't currently a creature).
                    // P/T modifications apply only while the affected permanent is a creature.
                    if ("CREATURE" in values.types) {
                        values.power = (values.power ?: 0) + mod.powerMod
                        values.toughness = (values.toughness ?: 0) + mod.toughnessMod
                    }
                }
                is Modification.SwitchPowerToughness -> {
                    val p = values.power
                    val t = values.toughness
                    values.power = t
                    values.toughness = p
                }
                is Modification.SetName -> {
                    if (mod.addNonlegendaryCreatureNames) {
                        values.hasNonlegendaryCreatureNames = true
                    } else {
                        val name = mod.name ?: state.getEntity(effect.sourceId)?.chosenCardName()
                        if (name != null) {
                            if (mod.insertAfter == null) {
                                values.name = name
                                values.hasNonlegendaryCreatureNames = false
                            } else {
                                val base = values.name ?: state.getEntity(entityId)?.let { com.wingedsheep.engine.mechanics.ObjectNames.unstickered(it) }
                                values.name = com.wingedsheep.engine.state.components.identity.insertName(base, name, mod.insertAfter)
                            }
                        }
                    }
                }
                is Modification.GrantKeyword -> {
                    addKeyword(values, mod.keyword)
                    // Changeling grants all creature types (Rule 702.73)
                    if (mod.keyword == Keyword.CHANGELING.name) {
                        values.subtypes.addAll(com.wingedsheep.sdk.core.Subtype.ALL_CREATURE_TYPES)
                    }
                }
                is Modification.PreventEnchantment -> {
                    values.enchantmentRestrictions.add(ActiveEnchantmentRestriction(
                        effect.sourceId, mod.auras, mod.exceptSource, restrictionSurvivesSourceAbilityRemoval
                    ))
                }
                is Modification.RemoveKeyword -> {
                    if (mod.prohibitsGain) values.prohibitedKeywords.add(mod.keyword)
                    values.keywords.remove(mod.keyword)
                    values.protectionSpares.remove(mod.keyword)
                    values.grantedKeywordInstances.remove(mod.keyword)
                    // CR 702.11e: losing hexproof loses every "hexproof from [quality]" too.
                    if (mod.keyword == Keyword.HEXPROOF.name) {
                        values.keywords.removeAll { it.startsWith(HEXPROOF_FROM_PREFIX) }
                    }
                    // CR 702.22b: losing banding loses every "bands with other" ability too, and
                    // the family name itself means "loses all 'bands with other' abilities".
                    if (mod.keyword == Keyword.BANDING.name ||
                        mod.keyword == KeywordAbility.BandsWithOther.FAMILY_KEYWORD
                    ) {
                        values.keywords.removeAll { KeywordAbility.BandsWithOther.isBandsWithOther(it) }
                    }
                }
                is Modification.GrantLandwalkFromChosen -> {
                    val chosenLandType = state.getEntity(effect.sourceId)
                        ?.chosenLandType()
                    val landwalk = when (chosenLandType) {
                        com.wingedsheep.sdk.core.Subtype.PLAINS.value -> Keyword.PLAINSWALK
                        com.wingedsheep.sdk.core.Subtype.ISLAND.value -> Keyword.ISLANDWALK
                        com.wingedsheep.sdk.core.Subtype.SWAMP.value -> Keyword.SWAMPWALK
                        com.wingedsheep.sdk.core.Subtype.MOUNTAIN.value -> Keyword.MOUNTAINWALK
                        com.wingedsheep.sdk.core.Subtype.FOREST.value -> Keyword.FORESTWALK
                        else -> null
                    }
                    if (landwalk != null) {
                        addKeyword(values, landwalk.name)
                    }
                }
                is Modification.ChangeColor -> {
                    values.colors.clear()
                    values.colors.addAll(mod.colors)
                }
                is Modification.AddColor -> {
                    values.colors.addAll(mod.colors)
                }
                is Modification.AddChosenColor -> {
                    val chosenColor = state.getEntity(effect.sourceId)
                        ?.chosenColor()
                    if (chosenColor != null) {
                        values.colors.add(chosenColor.name)
                    }
                }
                is Modification.AddType -> {
                    values.types.add(mod.type)
                }
                is Modification.AddSubtype -> {
                    values.types.add(mod.subtype)
                    values.subtypes.add(mod.subtype)
                }
                is Modification.AddChosenSubtype -> {
                    // The cross-zone flags on the modification are read by StateProjector to build
                    // ProjectedState.crossZoneSubtypeGrants; Layer 4 projection here only ever
                    // touches battlefield permanents, so they're irrelevant to this branch.
                    // "The chosen type" is whichever type the source chose as it entered: a
                    // creature type (Adaptive Automaton) or a basic land type (Thran Portal, whose
                    // new land type then carries its intrinsic mana ability, CR 305.6).
                    val source = state.getEntity(effect.sourceId)
                    val creatureType = source?.chosenCreatureType()
                    val chosenType = creatureType ?: source?.chosenLandType()
                    if (creatureType != null && mod.replacesCreatureTypes) {
                        val creatureTypes = com.wingedsheep.sdk.core.Subtype.ALL_CREATURE_TYPES.toSet()
                        values.subtypes.removeAll { it in creatureTypes }
                        values.types.removeAll { it in creatureTypes }
                    }
                    if (chosenType != null) {
                        values.types.add(chosenType)
                        values.subtypes.add(chosenType)
                    }
                }
                is Modification.AddAllCreatureTypes -> {
                    values.subtypes.addAll(com.wingedsheep.sdk.core.Subtype.ALL_CREATURE_TYPES)
                }
                is Modification.RemoveType -> {
                    values.types.remove(mod.type)
                    values.removedCardTypes.add(mod.type)
                }
                is Modification.RemoveSubtype -> {
                    values.types.removeAll { it.equals(mod.subtype, ignoreCase = true) }
                    values.subtypes.removeAll { it.equals(mod.subtype, ignoreCase = true) }
                }
                is Modification.SetCreatureSubtypes -> {
                    val creatureTypes = com.wingedsheep.sdk.core.Subtype.ALL_CREATURE_TYPES.toSet()
                    values.subtypes.removeAll { it in creatureTypes }
                    values.types.removeAll { it in creatureTypes }
                    values.subtypes.addAll(mod.subtypes)
                    values.types.addAll(mod.subtypes)
                }
                is Modification.SetCreatureSubtypesFrom -> {
                    // "Has the creature types of [that object]" (Duplicant). Same replace-only-the-
                    // creature-types semantics as SetCreatureSubtypes above (CR 205.1a — non-creature
                    // subtypes are untouched), but the set is read from the referenced object on every
                    // projection pass instead of being baked in at conversion time.
                    //
                    // The reference is resolved against a bare EffectContext rooted at the *effect's*
                    // source, which is all LinkedExiledCard needs — see ProjectionScopedAmounts for
                    // why the context-scoped references can't be used here. The referenced card is in
                    // exile and has no projection entry, so its printed creature types are the right
                    // (and only) read.
                    val creatureTypes = com.wingedsheep.sdk.core.Subtype.ALL_CREATURE_TYPES.toSet()
                    val controllerId = projectedValues[effect.sourceId]?.controllerId
                        ?: state.getEntity(effect.sourceId)?.get<ControllerComponent>()?.playerId
                        ?: effect.controllerId
                    val donorId = controllerId?.let {
                        com.wingedsheep.engine.handlers.effects.TargetResolutionUtils.resolveEntity(
                            mod.source,
                            EffectContext(
                                sourceId = effect.sourceId,
                                controllerId = it,
                                affectedEntityId = entityId
                            ),
                            state
                        )
                    }
                    val donorTypes = donorId
                        ?.let { state.getEntity(it)?.get<CardComponent>() }
                        ?.typeLine?.subtypes.orEmpty()
                        .map { it.value }
                        .filter { it in creatureTypes }
                    val newTypes = donorTypes.toSet() + mod.retainedTypes
                    values.subtypes.removeAll { it in creatureTypes }
                    values.types.removeAll { it in creatureTypes }
                    values.subtypes.addAll(newTypes)
                    values.types.addAll(newTypes)
                }
                is Modification.SetBasicLandTypes -> {
                    // Rule 305.7: the land loses *all* its old land types (Desert, Gate, Urza's…),
                    // not only the basic ones; non-land subtypes (Dryad Arbor's Dryad) stay.
                    val landTypes = com.wingedsheep.sdk.core.Subtype.ALL_LAND_TYPES
                    values.subtypes.removeAll { it in landTypes }
                    values.types.removeAll { it in landTypes }
                    values.subtypes.addAll(mod.subtypes)
                    values.types.addAll(mod.subtypes)
                    // The new type's intrinsic mana ability survives a same-source lose-all-
                    // abilities effect (Blood Moon / Zhao). See ProjectedValues.basicLandTypesSetByEffect.
                    values.basicLandTypesSetByEffect = true
                    if (mod.subtypes.isNotEmpty()) values.lostRulesTextToLandType = true
                }
                is Modification.SetBasicLandTypesFromChosen -> {
                    val chosenLandType = state.getEntity(effect.sourceId)
                        ?.chosenLandType()
                    if (chosenLandType != null) {
                        val landTypes = com.wingedsheep.sdk.core.Subtype.ALL_LAND_TYPES
                        values.subtypes.removeAll { it in landTypes }
                        values.types.removeAll { it in landTypes }
                        values.subtypes.add(chosenLandType)
                        values.types.add(chosenLandType)
                        values.basicLandTypesSetByEffect = true
                        values.lostRulesTextToLandType = true
                    }
                }
                is Modification.SetCardTypes -> {
                    val cardTypeStrings = setOf("CREATURE", "ARTIFACT", "ENCHANTMENT", "LAND", "PLANESWALKER", "INSTANT", "SORCERY", "BATTLE", "KINDRED")
                    val lostAType = values.types.any { it in cardTypeStrings && it !in mod.types }
                    values.types.removeAll { it in cardTypeStrings }
                    values.types.addAll(mod.types)
                    // CR 205.1a: subtypes correlated with a removed card type go with it, unless they
                    // are also subtypes of a type the object still has (an enchantment creature
                    // turned into an enchantment keeps Aura/Saga, loses its creature types).
                    if (lostAType) {
                        val orphaned = values.subtypes.filter { subtype ->
                            val owners = com.wingedsheep.sdk.core.Subtype.correlatedCardTypes(subtype)
                            owners.isNotEmpty() && owners.none { it.name in values.types }
                        }
                        values.subtypes.removeAll(orphaned.toSet())
                        values.types.removeAll(orphaned.toSet())
                    }
                }
                is Modification.SetAllSubtypes -> {
                    values.subtypes.clear()
                    values.subtypes.addAll(mod.subtypes)
                }
                is Modification.ChangeController -> {
                    values.controllerId = mod.newControllerId
                }
                is Modification.ChangeControllerToHolder -> {
                    state.designationHolder(mod.designation)?.let { values.controllerId = it }
                }
                is Modification.ChangeControllerToSourceController -> {
                    val sourceController = state.getEntity(effect.sourceId)
                        ?.get<ControllerComponent>()?.playerId
                    if (sourceController != null) {
                        values.controllerId = sourceController
                    }
                }
                is Modification.GrantProtectionFromColor -> {
                    addProtection(values, "PROTECTION_FROM_${mod.color}", mod.spares, effect.sourceId)
                }
                is Modification.GrantProtectionFromCardType -> {
                    addProtection(values, "PROTECTION_FROM_CARDTYPE_${mod.cardType.uppercase()}", mod.spares, effect.sourceId)
                }
                is Modification.GrantProtectionFromChosenColor -> {
                    val chosenColor = state.getEntity(effect.sourceId)
                        ?.chosenColor()
                    if (chosenColor != null) {
                        addProtection(values, "PROTECTION_FROM_${chosenColor.name}", mod.spares, effect.sourceId)
                    }
                }
                is Modification.GrantHexproofFromOwnColors -> {
                    for (colorName in values.colors) {
                        addKeyword(values, HEXPROOF_FROM_PREFIX + colorName)
                    }
                }
                is Modification.GrantHexproofFrom -> {
                    mod.keywords.forEach { addKeyword(values, it) }
                }
                is Modification.GrantProtectionFrom -> {
                    addProtections(values, mod.keywords, mod.spares, effect.sourceId)
                }
                is Modification.GrantProtectionFromChosen -> {
                    com.wingedsheep.engine.mechanics.targeting.ProtectionKeywords
                        .resolveChosen(mod.scope, state.getEntity(effect.sourceId))
                        ?.let {
                            val keywords = com.wingedsheep.engine.mechanics.targeting.ProtectionKeywords.keywordsFor(it)
                            addProtections(values, keywords, mod.spares, effect.sourceId)
                        }
                }
                is Modification.GrantProtectionFromControlledColors ->
                    grantProtectionFromControlledColors(mod, effect, state, projectedValues, values)
                is Modification.GrantProtectionFromLinkedExiledCardTypes -> {
                    // Protection from each card type of the cards exiled with the source (Imprint,
                    // CR 702.15 — Mirror Golem). The card-type twin of the controlled-colors branch
                    // above: the *set* of qualities comes from game state rather than the card text.
                    // Card types are read off the exiled card's own type line — an exiled card is
                    // never on the battlefield, so there is no projection entry to consult, and no
                    // layer rewrites a card's types in exile.
                    for (exiledId in LinkedExileLookup.exiledCards(state, effect.sourceId)) {
                        val typeLine = state.getEntity(exiledId)?.get<CardComponent>()?.typeLine ?: continue
                        addOrdinaryProtections(values, typeLine.cardTypes.map { "PROTECTION_FROM_CARDTYPE_${it.name}" })
                    }
                }
                is Modification.GrantKeywordsOfCards -> {
                    // Cairn Wanderer / Eater of Virtue. A card in a graveyard or in exile has no
                    // projection entry and nothing on the battlefield can grant it an ability, so
                    // its keywords are its printed ones: the same base keywords and printed
                    // protections the projector starts a permanent from.
                    val pool = keywordDonors(mod.cards, effect, state, projectedValues)
                    val landwalk = KeywordFamily.LANDWALK in mod.families
                    val hexproof = KeywordFamily.HEXPROOF in mod.families
                    if (mod.cards == KeywordCardPool.CREATURE_CARDS_REMOVED_FROM_DRAFT) {
                        val controller = projectedValues[effect.sourceId]?.controllerId ?: effect.controllerId
                        removedFromDraftKeywords(mod, state, controller).forEach { addKeyword(values, it) }
                    }
                    for (cardId in pool) {
                        val container = state.getEntity(cardId) ?: continue
                        val required = mod.requiredCounter
                        if (required != null && (container.get<CountersComponent>()?.getCount(required) ?: 0) == 0) continue
                        // A battlefield donor shares its current abilities, including granted ones.
                        if (mod.cards == KeywordCardPool.OPPOSING_CREATURES_WITH_DIFFERENT_NAME) {
                            val current = projectedValues[cardId]?.keywords ?: continue
                            for (keyword in mod.keywords) {
                                if (keyword in current) addKeyword(values, keyword)
                            }
                            if (KeywordFamily.COLOR_PROTECTION in mod.families) {
                                for (color in com.wingedsheep.sdk.core.Color.entries) {
                                    val quality = "PROTECTION_FROM_${color.name}"
                                    if (quality in current) addKeyword(values, quality)
                                }
                            }
                            continue
                        }
                        val card = container.get<CardComponent>() ?: continue
                        for (keyword in card.baseKeywords) {
                            if (keyword.name in mod.keywords ||
                                (landwalk && keyword in Keyword.LANDWALK) ||
                                (hexproof && keyword == Keyword.HEXPROOF)
                            ) {
                                addKeyword(values, keyword.name)
                            }
                        }
                        if (KeywordFamily.PROTECTION in mod.families) {
                            val protections = mutableSetOf<String>()
                            PrintedKeywordQualities.protections(container, protections)
                            addOrdinaryProtections(values, protections)
                        }
                        if (hexproof) PrintedKeywordQualities.hexproofFroms(container, values.keywords)
                    }
                }
                is Modification.CanAttackAsThoughHasty -> {
                    if (mod.defendingPlayers == com.wingedsheep.sdk.scripting.references.Player.EachOpponent) {
                        projectedValues[effect.sourceId]?.controllerId?.let { controller ->
                            values.hastyAttackDefenders = values.hastyAttackDefenders + state.getOpponents(controller)
                        }
                    } else values.canAttackAsThoughHasty = true
                }
                is Modification.SetCantAttack -> {
                    if (!com.wingedsheep.engine.mechanics.optout.StaticEffectOptOuts.ignored(
                            state, values.controllerId, effect.sourceId
                        )) values.cantAttack = true
                }
                is Modification.SetAttacksWithoutTapping -> {
                    values.attacksWithoutTapping = true
                }
                is Modification.SetLethalDamageByPower -> {
                    values.lethalDamageByPower = true
                }
                is Modification.SetSuspected -> {
                    values.isSuspected = true
                }
                is Modification.SetCantBlock -> {
                    if (!com.wingedsheep.engine.mechanics.optout.StaticEffectOptOuts.ignored(
                            state, values.controllerId, effect.sourceId
                        )) values.cantBlock = true
                }
                is Modification.SetCantBeBlocked -> {
                    // A rules effect, not a gained ability: no "can't gain" prohibition applies to it.
                    values.keywords.add(com.wingedsheep.sdk.core.AbilityFlag.CANT_BE_BLOCKED.name)
                }
                is Modification.SetAssignsNoCombatDamage -> {
                    // Likewise a rules effect.
                    values.keywords.add(com.wingedsheep.sdk.core.AbilityFlag.ASSIGNS_NO_COMBAT_DAMAGE.name)
                }
                is Modification.SetCantBeTurnedFaceUp -> {
                    values.cantBeTurnedFaceUp = true
                }
                is Modification.SetMustAttack -> {
                    values.mustAttack = true
                }
                is Modification.SetMustAttackPlayer -> {
                    values.mustAttack = true
                    values.mustAttackPlayer = true
                }
                is Modification.SetMustAttackOtherThan -> {
                    values.mustAttack = true
                    values.mustAttackOtherThan.add(mod.playerId)
                }
                is Modification.SetMustAttackDefender -> {
                    values.mustAttackDefenders.add(mod.defender)
                }
                is Modification.SetMustBlock -> {
                    values.mustBlock = true
                }
                is Modification.CanBlockAdditional -> {
                    val dynamic = mod.dynamicCount
                    if (dynamic == null) {
                        values.additionalBlockCount += mod.count
                    } else {
                        val controllerId = projectedValues[effect.sourceId]?.controllerId
                            ?: state.getEntity(effect.sourceId)?.get<ControllerComponent>()?.playerId
                        if (controllerId != null) {
                            val context = EffectContext(
                                sourceId = effect.sourceId,
                                controllerId = controllerId,
                                affectedEntityId = entityId
                            )
                            val intermediateProjected = buildIntermediateProjectedState(state, projectedValues)
                            values.additionalBlockCount +=
                                dynamicAmountEvaluator.evaluate(state, dynamic, context, intermediateProjected).coerceAtLeast(0)
                        }
                    }
                }
                is Modification.ManaAbilitiesCostLife -> {
                    values.manaAbilityLifeTax += mod.amount
                }
                is Modification.CantBeBlockedExceptBy -> {
                    values.cantBeBlockedExceptByFilters.add(mod.blockerFilter)
                }
                is Modification.CanOnlyBlockCreaturesWith -> {
                    values.canOnlyBlockCreaturesWithFilters.add(mod.blockerFilter)
                }
                is Modification.ModifyPowerToughnessDynamic -> {
                    val controllerId = projectedValues[effect.sourceId]?.controllerId
                        ?: state.getEntity(effect.sourceId)?.get<ControllerComponent>()?.playerId
                    // See ModifyPowerToughness above: P/T mods apply only to creatures.
                    if (controllerId != null && "CREATURE" in values.types) {
                        val intermediateProjected = buildIntermediateProjectedState(state, projectedValues)
                        val context = EffectContext(
                            sourceId = effect.sourceId,
                            controllerId = controllerId,
                            affectedEntityId = entityId,
                            defendingPlayerId = com.wingedsheep.engine.handlers.effects.TargetResolutionUtils
                                .defendingPlayerOfAttacker(state, entityId, intermediateProjected)
                        )
                        val powerMod = dynamicAmountEvaluator.evaluate(state, mod.powerBonus, context, intermediateProjected)
                        val toughnessMod = dynamicAmountEvaluator.evaluate(state, mod.toughnessBonus, context, intermediateProjected)
                        values.power = (values.power ?: 0) + powerMod
                        values.toughness = (values.toughness ?: 0) + toughnessMod
                    }
                }
                is Modification.GrantStaticAbility -> {
                    values.staticAbilities.add(mod.ability)
                    values.staticAbilitySourceIds.add(effect.sourceId)
                }
                is Modification.GrantReplacementEffect -> values.replacementEffects.add(mod.replacement)
                is Modification.RemoveAllAbilities -> {
                    values.keywords.clear()
                    values.protectionSpares.clear()
                    values.grantedKeywordInstances.clear()
                    values.staticAbilities.clear()
                    values.staticAbilitySourceIds.clear()
                    values.replacementEffects.clear()
                    values.manaAbilityLifeTax = 0
                    // Mana abilities survive only while every removal so far spared them: a full
                    // removal before or after "except mana abilities" takes them too.
                    values.keepsManaAbilities = mod.exceptManaAbilities &&
                        (!values.lostAllAbilities || values.keepsManaAbilities)
                    values.lostAllAbilities = true
                    values.lostAllAbilitiesTimestamp =
                        maxOf(values.lostAllAbilitiesTimestamp ?: effect.timestamp, effect.timestamp)
                    if (!mod.exceptManaAbilities) values.lostManaAbilitiesTimestamp =
                        maxOf(values.lostManaAbilitiesTimestamp ?: effect.timestamp, effect.timestamp)
                    values.hasExileOnDeathAbility = false
                    if (!mod.exceptManaAbilities) values.hasUnprojectedManaAbility = false
                    values.hasUnprojectedAbility = values.hasUnprojectedManaAbility
                }
                is Modification.GrantKeywordOffBattlefield -> {
                    // The effect marks its own source; it changes nothing about a permanent.
                    values.offBattlefieldKeywordGrants += mod
                }
                is Modification.RemoveGraveyardAbilities -> {
                    // Marked by StateProjector before Layer 6; it changes nothing about a permanent.
                }
                is Modification.GrantExileOnDeathAbility -> {
                    values.hasExileOnDeathAbility = true
                }
                is Modification.GrantUnprojectedAbility -> {
                    if (grantsAbility) values.hasUnprojectedAbility = true
                    if (grantsManaAbility) values.hasUnprojectedManaAbility = true
                }
                is Modification.NoOp -> {
                    // No-op: effect doesn't modify projected state
                }
            }
        }
    }

    fun applyCounters(
        state: GameState,
        projectedValues: MutableMap<EntityId, MutableProjectedValues>
    ) {
        for (entityId in state.getBattlefield()) {
            val container = state.getEntity(entityId) ?: continue
            val counters = container.get<CountersComponent>() ?: continue

            val values = projectedValues.getOrPut(entityId) { MutableProjectedValues() }

            // Stat counters (CR 122.1a — a +X/+Y counter adds X to power and Y to toughness; layer
            // 7c per CR 613.4c). Every printed size sums the same way, so read each kind's delta off
            // its id rather than enumerating them: -0/-2 is a distinct kind from two -0/-1s.
            var powerMod = 0
            var toughnessMod = 0
            for ((type, count) in counters.counters) {
                val (power, toughness) = type.ptDelta ?: continue
                powerMod += power * count
                toughnessMod += toughness * count
            }

            if (powerMod != 0) {
                values.power = (values.power ?: 0) + powerMod
            }
            if (toughnessMod != 0) {
                values.toughness = (values.toughness ?: 0) + toughnessMod
            }
        }
    }
}

/** Prefix of a granted crew keyword ([com.wingedsheep.sdk.scripting.KeywordAbility.grantedCrew]); see `addKeyword`. */
private val CREW_PREFIX = "${com.wingedsheep.sdk.core.Keyword.CREW.name}_"

/** Prefix of a granted renown keyword ([com.wingedsheep.sdk.scripting.KeywordAbility.grantedRenown]); see `addKeyword`. */
private val RENOWN_PREFIX = "${com.wingedsheep.sdk.core.Keyword.RENOWN.name}_"

/** Prefix of a granted absorb keyword ([com.wingedsheep.sdk.scripting.KeywordAbility.grantedAbsorb]); see `addKeyword`. */
private const val HEXPROOF_FROM_PREFIX = "HEXPROOF_FROM_"
private val ABSORB_PREFIX = "${com.wingedsheep.sdk.core.Keyword.ABSORB.name}_"
private val EXALTED_KEYWORD = com.wingedsheep.sdk.core.Keyword.EXALTED.name
private val VANISHING_KEYWORD = com.wingedsheep.sdk.core.Keyword.VANISHING.name
private val FADING_KEYWORD = com.wingedsheep.sdk.core.Keyword.FADING.name
private val FLANKING_KEYWORD = com.wingedsheep.sdk.core.Keyword.FLANKING.name
