package com.wingedsheep.engine.handlers.effects.copy

import com.wingedsheep.engine.core.CardEntityFactory
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.ComponentContainer
import com.wingedsheep.engine.state.components.identity.copiableNumericKeywords
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.handlers.effects.permanent.types.withIntrinsicQualitiesOf
import com.wingedsheep.engine.state.components.identity.HexproofFromComponent
import com.wingedsheep.engine.state.components.identity.NumericKeywordValuesComponent
import com.wingedsheep.engine.state.components.identity.ProtectionComponent
import com.wingedsheep.engine.state.components.identity.SelfZoneRedirectComponent
import com.wingedsheep.engine.state.components.identity.ToxicComponent
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.TypeLine
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.CharacteristicValue
import com.wingedsheep.sdk.model.CreatureStats
import com.wingedsheep.sdk.scripting.ActivatedAbility
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.CopyExceptions

/**
 * The one place that turns a [CopyExceptions] into an actual modification of copied characteristics
 * (CR 707.9 — "the copy effect may specify that the copy has certain values").
 *
 * The copy paths that route through here:
 *
 *  - [com.wingedsheep.engine.handlers.effects.permanent.types.EachPermanentBecomesCopyOfTargetExecutor]
 *    — an existing permanent becomes a copy (Mirrorform, Fleeting Reflection, Absorbing Man).
 *  - [com.wingedsheep.engine.handlers.effects.token.CreateTokenCopyOfTargetExecutor] — a token copy
 *    of a targeted permanent is minted (Molten Duplication, Ardyn, Shelob).
 *  - [com.wingedsheep.engine.handlers.effects.token.CreateTokenCopyOfSourceExecutor] — a token copy
 *    of the ability's own source (Vaultborn Tyrant, Ran and Shaw).
 *  - [com.wingedsheep.engine.handlers.continuations.ModalAndCloneContinuationResumer]'s
 *    `EntersAsCopy` path — a permanent or spell entering as a copy (Clone, Sakashima, Mockingbird).
 *
 * They used to carry independent implementations of the same type-line arithmetic, which is why
 * "except it isn't legendary" and "except it's a creature in addition to its other types" worked on
 * tokens and silently did nothing on permanents. Keeping the arithmetic here means a new exception
 * is written once and every path above gets it.
 *
 * [com.wingedsheep.engine.handlers.effects.token.CreateTokenCopyOfEquippedCreatureExecutor]
 * (Helm of the Host) also routes its nonlegendary exception here, so it applies to both flip halves.
 * Spell copies also route through here via [com.wingedsheep.engine.mechanics.stack.StackPlacement]
 * before placement, including characteristics used by prospective-copy target checks.
 *
 * Copiable values only: everything applied here lives on the [CardComponent], so it is itself
 * copiable (a later copy of the copy sees it) and it lasts exactly as long as the copy does.
 * Counters, tapped state, attachments and non-copy continuous effects are untouched — they live on
 * other components.
 */
object CopyExceptionApplier {

    /**
     * “Except it has this ability.” Keep the activation id stable across repeated copies.
     * Copying itself or a permanent with that same ability adds another instance, which
     * needs a distinct id so both can be activated.
     */
    internal fun withRetainedAbility(
        base: CardComponent,
        ability: ActivatedAbility,
        registry: CardRegistry
    ): CardComponent {
        val printed = registry.getCard(base.cardDefinitionId)?.activatedAbilities.orEmpty()
        val occupied = (printed + base.copyActivatedAbilities).mapTo(mutableSetOf()) { it.id }
        var id = ability.id
        var index = base.copyActivatedAbilities.size
        while (id in occupied) id = ability.id.qualifiedBy("copy_act:${index++}")
        return base.withAddedActivations(listOf(ability.copy(id = id))).copy(
            flipSide = base.flipSide?.let { withRetainedAbility(it, ability, registry) }
        )
    }

    /** Extend the face's intrinsic ability flags using the same criteria as CardDefinition. */
    private fun CardComponent.withAddedActivations(added: List<ActivatedAbility>): CardComponent {
        if (added.isEmpty()) return this
        return copy(
            copyActivatedAbilities = copyActivatedAbilities + added,
            hasActivatedAbility = hasActivatedAbility || added.any {
                it.activateFromZone == Zone.BATTLEFIELD || it.activateFromZone == Zone.GRAVEYARD
            },
            hasNonManaActivatedAbility = hasNonManaActivatedAbility || added.any {
                !it.isManaAbility && !it.isPlaneswalkerAbility && it.activateFromZone == Zone.BATTLEFIELD
            }
        )
    }

    /**
     * The type line a copy of [base] ends up with. Split out so callers that need to know what the
     * copy *will* be before building it (the Aura-token host choice, which must know whether the
     * copy is still an Aura) ask the same question the applier answers.
     *
     * Order matters on the supertype axis: additions first, then removals, so a supertype named in
     * both is removed — "it's legendary" and "it isn't legendary" can't both be true, and the
     * removal is the more specific clause.
     *
     * Card types and subtypes behave the same way as each other: an override is a clause that states
     * the whole type line (CR 205.1a), so it replaces the copied types *and* supersedes an addition
     * on the same axis — an "in addition to its other types" clause (CR 205.1b) and a replacing one
     * can't both be printed on the same characteristic.
     *
     * [CopyExceptions.conditional] clauses are then folded in, each tested against the type line
     * built so far ("if it's a creature" asks about the copy, not the copied object).
     */
    fun typeLine(base: TypeLine, exceptions: CopyExceptions): TypeLine =
        exceptions.conditional.fold(flatTypeLine(base, exceptions)) { line, clause ->
            if (clause.cardType in line.cardTypes) flatTypeLine(line, clause.exceptions) else line
        }

    private fun flatTypeLine(base: TypeLine, exceptions: CopyExceptions): TypeLine = base.copy(
        supertypes = base.supertypes + exceptions.addedSupertypes - exceptions.removedSupertypes,
        cardTypes = exceptions.overrideCardTypes ?: (base.cardTypes + exceptions.addedCardTypes),
        // Replacing the card types drops subtypes of lost types, but leaves compatible
        // ones (an Equipment creature copied as an artifact Vehicle keeps Equipment).
        subtypes = exceptions.overrideSubtypes ?: run {
            val types = exceptions.overrideCardTypes
            val retained = if (types == null) base.subtypes else base.subtypes.filterTo(mutableSetOf()) {
                val associated = Subtype.correlatedCardTypes(it.value)
                associated.isEmpty() || associated.any { type -> type in types }
            }
            retained + exceptions.addedSubtypes
        },
    )

    /**
     * Apply [exceptions] to the copied card characteristics in [base], returning the
     * [CardComponent] the copy should present. [base] is the copy *source's* component; the caller
     * is responsible for anything that isn't a copiable characteristic (owner, controller, token
     * marker, revert markers).
     *
     * A no-op fast path when the exceptions are empty, so a plain copy allocates nothing.
     *
     * [CopyExceptions.conditional] clauses apply afterwards, in order, each only when the copy built
     * so far has the clause's card type — a flip side is tested on its own type line.
     */
    fun apply(
        base: CardComponent,
        exceptions: CopyExceptions,
        resolvingTrigger: com.wingedsheep.sdk.scripting.TriggeredAbility? = null,
        copierColors: Set<com.wingedsheep.sdk.core.Color> = emptySet(),
        copierStats: CreatureStats? = null,
    ): CardComponent {
        if (exceptions.isEmpty) return base
        if (exceptions.conditional.isNotEmpty()) {
            val flat = apply(base, exceptions.copy(conditional = emptyList()), resolvingTrigger, copierColors, copierStats)
            return exceptions.conditional.fold(flat) { copy, clause -> applyIf(copy, clause, copierColors, copierStats) }
        }
        if (exceptions.numericKeywordsIfAbsent.isNotEmpty()) {
            val added = exceptions.numericKeywordsIfAbsent.filterNot { it.keyword in base.baseKeywords }
            return apply(base, exceptions.copy(
                addedNumericKeywords = exceptions.addedNumericKeywords + added,
                addedKeywords = exceptions.addedKeywords + added.map { it.keyword },
                numericKeywordsIfAbsent = emptyList()
            ), resolvingTrigger, copierColors, copierStats)
        }
        val addedTriggers = exceptions.addedTriggeredAbilities +
            if (exceptions.retainResolvingTriggeredAbility && resolvingTrigger != null) listOf(resolvingTrigger)
            else emptyList()
        val typeLine = typeLine(base.typeLine, exceptions)
        val activated = exceptions.addedActivatedAbilities.mapIndexed { index, ability ->
            ability.copy(id = ability.id.qualifiedBy("copy_act:${base.copyActivatedAbilities.size + index}"))
        }
        return base.withAddedActivations(activated).copy(
            flipSide = base.flipSide?.let { apply(it, exceptions, resolvingTrigger, copierColors, copierStats) },
            copyNumericKeywords = base.copyNumericKeywords + exceptions.addedNumericKeywords,
            copyStaticAbilities = base.copyStaticAbilities + exceptions.addedStaticAbilities,
            name = exceptions.nameOverride ?: base.name,
            // Each instance gets its own identity, including two copies of a once-per-turn
            // trigger. Plain subsequent copies retain these ids rather than adding instances.
            copyTriggeredAbilities = base.copyTriggeredAbilities + addedTriggers.mapIndexed { index, ability ->
                ability.copy(id = ability.id.qualifiedBy("copy:${base.copyTriggeredAbilities.size + index}"))
            },
            typeLine = typeLine,
            // "Its power and toughness are equal to this creature's" keeps the copier's own base
            // P/T — a prototyped copier's included (CR 718.3b). No copier (a minted token): unchanged.
            baseStats = if (exceptions.retainPowerToughness && copierStats != null) copierStats
                else baseStats(base.baseStats, typeLine, exceptions),
            // Color is already derived from the indicator/CDA in the stored characteristics.
            // A color exception also omits the copied color-defining keyword (CR 707.9d).
            baseKeywords = (if (exceptions.retainColors || exceptions.overrideColors != null ||
                exceptions.addedColors.isNotEmpty()) base.baseKeywords - Keyword.DEVOID
                else base.baseKeywords) + exceptions.addedKeywords - exceptions.removedKeywords,
            colors = if (exceptions.retainColors) copierColors
                else exceptions.overrideColors ?: (base.colors + exceptions.addedColors),
            // "…and it has no mana cost" (Embalm / Eternalize, CR 702.128a) — mana value 0, and
            // that 0 is itself a copiable value.
            manaCost = if (exceptions.noManaCost) ManaCost.ZERO else base.manaCost,
            startingLoyaltyOverride = exceptions.startingLoyalty ?: base.startingLoyaltyOverride,
        )
    }

    private fun applyIf(
        copy: CardComponent,
        clause: CopyExceptions.IfCardType,
        copierColors: Set<com.wingedsheep.sdk.core.Color>,
        copierStats: CreatureStats?,
    ): CardComponent {
        val face = if (clause.cardType in copy.typeLine.cardTypes)
            apply(copy.copy(flipSide = null), clause.exceptions, copierColors = copierColors, copierStats = copierStats)
        else copy.copy(flipSide = null)
        return face.copy(flipSide = copy.flipSide?.let { applyIf(it, clause, copierColors, copierStats) })
    }

    /**
     * Stamp the components keyword abilities live on onto [copy], a newly made token or spell copy
     * that so far has only its copied [CardComponent]. An existing object that turns into a copy uses
     * [withCopyIdentity]; one entering as a copy, `withIntrinsicComponentsOf`.
     *
     * Printed protection, hexproof-from and self-redirects are the ones the copied definition
     * prints (CR 707.2); without a [registry] they are read off [source], which already has them.
     *
     * Numeric-keyword values: the N of every numeric keyword the
     * copied object [source] has (toxic N, bushido N — the N is part of the ability, so it is a
     * copiable value, CR 707.2) plus [exceptions]' `addedNumericKeywords`.
     *
     * Those values don't live on the [CardComponent] — printed numeric keywords are seeded at
     * entity creation into [ToxicComponent] / [NumericKeywordValuesComponent] — so a copy path that
     * builds its entity from a copied [CardComponent] alone silently loses them. Reading them off
     * [source]'s components (rather than its definition) is what makes a copy of a copy right: the
     * first copy's components already carry its own exception-added values. A flipped source is
     * different: its active components describe the alternative half, while a new token enters
     * upright. Rebuild that half from its definition and frozen copy-added abilities instead.
     */
    fun withKeywordComponents(
        copy: ComponentContainer,
        source: ComponentContainer,
        exceptions: CopyExceptions,
        registry: com.wingedsheep.engine.registry.CardRegistry? = null,
    ): ComponentContainer {
        val numeric = source.copiableNumericKeywords(registry) + exceptions.addedNumericKeywords +
            exceptions.numericKeywordsIfAbsent.filterNot { it.keyword in source.get<CardComponent>()?.baseKeywords.orEmpty() }
        val withNumeric = CardEntityFactory.applyNumericKeywords(
            copy.without<ToxicComponent>().without<NumericKeywordValuesComponent>(),
            numeric,
        )
        if (registry != null) {
            return withNumeric.withIntrinsicQualitiesOf(withNumeric.get<CardComponent>() ?: return withNumeric, registry)
        }
        var result = withNumeric
        source.get<ProtectionComponent>()?.let { result = result.with(it) }
        source.get<HexproofFromComponent>()?.let { result = result.with(it) }
        source.get<SelfZoneRedirectComponent>()?.let { result = result.with(it) }
        return result
    }

    /**
     * Base P/T after a "he's a 4/4" clause. Unlike a plain `copy(power = …)` this *creates* base
     * stats when the copied object had none: Absorbing Man copying a land becomes "a legendary 4/4
     * Human Villain creature in addition to its other types", so the 4/4 has to come from nowhere.
     * A half-specified override keeps the copied value on the other half.
     *
     * It creates them only when the copy's [typeLine] (other exceptions applied) is a creature:
     * a copy effect can't give a P/T to a permanent whose copiable values have neither a creature
     * type nor a printed P/T (CR 208.3). Mindlink Mech copying a crewing animated land ("except
     * it's 4/3, it's a Vehicle artifact") is a noncreature with no P/T, so the crew effect that
     * makes it a creature leaves it 0/0 — the card's own ruling.
     */
    private fun baseStats(base: CreatureStats?, typeLine: TypeLine, exceptions: CopyExceptions): CreatureStats? {
        val power = exceptions.powerOverride
        val toughness = exceptions.toughnessOverride
        if (power == null && toughness == null) return base
        if (base == null && !typeLine.isCreature) return null
        return CreatureStats(
            power = power?.let { CharacteristicValue.Fixed(it) }
                ?: base?.power
                ?: CharacteristicValue.Fixed(0),
            toughness = toughness?.let { CharacteristicValue.Fixed(it) }
                ?: base?.toughness
                ?: CharacteristicValue.Fixed(0),
        )
    }
}
