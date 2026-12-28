package com.wingedsheep.engine.core

import com.wingedsheep.engine.mechanics.targeting.TypeQualityProtection
import com.wingedsheep.engine.mechanics.targeting.SourceKind
import com.wingedsheep.engine.registry.PrintingRegistry
import com.wingedsheep.engine.state.ComponentContainer
import com.wingedsheep.engine.state.components.identity.*
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.model.PrintingRef
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.ProtectionScope
import com.wingedsheep.sdk.scripting.RedirectZoneChange

/**
 * Builds the per-entity [ComponentContainer] for a card from its [CardDefinition].
 *
 * Extracted from [GameInitializer] so the same characteristic-copying logic (identity, owner,
 * controller, plus the keyword-derived [ProtectionComponent] / [HasMorphAbilityComponent] /
 * [HexproofFromComponent] / [ToxicComponent] decorations) is shared between game setup
 * (libraries / command zone) and minting a token from a bare definition (Momir's random-creature
 * copy — see [com.wingedsheep.engine.handlers.effects.token.TokenFromDefinition]). Keeping one
 * builder means a definition-derived component added here is never silently missing on a minted
 * token.
 */
object CardEntityFactory {

    /**
     * @param printingRef When non-null and resolvable in [printingRegistry], the per-entity
     *   [CardComponent] image URIs and definition id are taken from the chosen printing rather
     *   than the canonical [CardDefinition.metadata]. Null (the common case, and always for tokens)
     *   uses the canonical metadata.
     */
    fun create(
        cardDef: CardDefinition,
        ownerId: EntityId,
        printingRef: PrintingRef? = null,
        printingRegistry: PrintingRegistry? = null,
    ): ComponentContainer {
        // Resolve the chosen printing (if pinned by the deck entry) so we can stamp the
        // printing's art onto the per-entity CardComponent. When no override resolves, we
        // fall back to the canonical CardDefinition metadata — the legacy behaviour.
        val printing = printingRef?.let { printingRegistry?.getPrinting(it) }
        val attraction = cardDef.metadata.attractionFaces.let { faces ->
            faces[printingRef?.collectorNumber] ?: faces[cardDef.metadata.collectorNumber]
        }

        // Use Name#SetCode-CollectorNumber as the definition ID when available, so that
        // cards with the same name but different art variants (basic lands across sets)
        // resolve back to the correct CardDefinition via CardRegistry.
        // SetCode is included to avoid collisions between sets that share collector numbers
        // (e.g., Khans and Dominaria both use 250-269 for basic lands). Keep the oracle
        // definition's registered identity: a PrintingRef changes presentation only. Using the
        // chosen reprint's coordinates here would make ability lookups miss when its canonical
        // CardDefinition lives in another set.
        val effectiveSetCode = cardDef.setCode
        val effectiveCollectorNumber = cardDef.metadata.collectorNumber
        val definitionId = effectiveCollectorNumber?.let { cn ->
            if (effectiveSetCode != null) "${cardDef.name}#$effectiveSetCode-$cn"
            else "${cardDef.name}#$cn"
        } ?: cardDef.name

        var container = ComponentContainer.of(
            CardComponent(
                cardDefinitionId = definitionId,
                name = cardDef.name,
                manaCost = cardDef.manaCost,
                typeLine = cardDef.typeLine,
                oracleText = cardDef.oracleText,
                baseStats = cardDef.creatureStats,
                baseKeywords = cardDef.keywords,
                baseFlags = cardDef.flags,
                colors = cardDef.colors,
                ownerId = ownerId,
                spellEffect = cardDef.spellEffect,
                imageUri = attraction?.imageUri ?: printing?.imageUri ?: cardDef.metadata.imageUri,
                attractionLights = attraction?.lights.orEmpty(),
                backFaceImageUri = printing?.backFaceImageUri
                    ?: cardDef.backFace?.metadata?.imageUri
                    // Modal DFC backs aren't a separate CardDefinition; their art rides on the face.
                    ?: cardDef.cardFaces.firstOrNull { it.imageUri != null }?.imageUri,
                // The set whose art this entity presents. `definitionId` above keeps the *oracle*
                // definition's set on purpose, so this is the only place the pinned reprint's set
                // survives onto the entity — and it's what makes a reprint mint its own set's tokens.
                printingSetCode = printing?.setCode ?: cardDef.setCode,
                hasNonManaActivatedAbility = cardDef.hasNonManaActivatedAbility,
                hasActivatedAbility = cardDef.hasActivatedAbility,
                hasCycling = cardDef.hasCycling,
                hasKicker = cardDef.hasKicker,
                hasDoctorsCompanion = KeywordAbility.doctorsCompanion() in cardDef.keywordAbilities,
                // Original-printing set (canonical, not the pinned printing) — "originally printed in X".
                originalSetCode = cardDef.setCode,
                hasAdventure = cardDef.isAdventure,
                isDoubleFaced = cardDef.isDoubleFaced,
            ),
            OwnerComponent(ownerId),
            ControllerComponent(ownerId)
        )

        return applyDefinitionDecorations(container, cardDef)
    }

    /**
     * Attach every component derived purely from a [CardDefinition]'s printed characteristics —
     * "can't be countered/copied", morph, protection, card-intrinsic self-redirects, hexproof-from,
     * Toxic N.
     *
     * Split out of [create] because several places mint card entities without going through it:
     * the scenario builders (`ScenarioTestBase`, `ScenarioBuilderService`, `GameTestDriver`) build
     * their own `CardComponent` for a hand/battlefield card. They all call this so a decoration
     * added here can never be silently missing on one of those paths — which would show up as a
     * card quietly losing an ability only in scenario tests or the scenario editor.
     */
    fun applyDefinitionDecorations(
        container: ComponentContainer,
        cardDef: CardDefinition
    ): ComponentContainer {
        var result = container
        cardDef.flipSide?.let { alternative ->
            val front = result.get<CardComponent>()!!
            if (front.flipSide == null) {
                val back = create(alternative, requireNotNull(front.ownerId))
                    .get<CardComponent>()!!.copy(cardDefinitionId = alternative.name,
                        manaCost = front.manaCost, colors = front.colors)
                result = result.with(front.copy(flipSide = back))
            }
        }

        // "[This] is also a Cleric, Rogue, Warrior, and Wizard" (Tajuru Paragon) is a CDA (CR 604.3):
        // it defines the card's subtypes in every zone, so it rides the entity's own type line —
        // read by every in-hand / graveyard / stack subtype check — rather than a layer-4 effect.
        if (cardDef.selfDefinedSubtypes.isNotEmpty()) {
            val card = result.get<CardComponent>()!!
            if (!card.typeLine.subtypes.containsAll(cardDef.selfDefinedSubtypes)) {
                result = result.with(card.copy(typeLine = card.typeLine.copy(
                    subtypes = card.typeLine.subtypes + cardDef.selfDefinedSubtypes)))
            }
        }

        cardDef.creatureOutsideBattlefield?.let { extra ->
            val card = result.get<CardComponent>()!!
            result = result.with(card.copy(
                creatureOutsideBattlefield = extra,
                typeLine = cardDef.characteristicTypeLine,
                baseStats = extra.stats,
            ))
        }

        if (cardDef.script.cantBeCountered) {
            result = result.with(CantBeCounteredComponent)
        }

        if (cardDef.script.cantBeCopied) {
            result = result.with(com.wingedsheep.engine.state.components.identity.CantBeCopiedComponent)
        }

        if (cardDef.keywordAbilities.any { it is KeywordAbility.Morph }) {
            result = result.with(HasMorphAbilityComponent)
        }

        // Disguise (CR 702.168) rides the card entity in every zone for the same reason morph does:
        // "creatures you control with disguise" is asked of a face-**up** permanent, where the
        // runtime MorphDataComponent that describes a turn-up procedure does not exist.
        if (cardDef.keywordAbilities.any { it is KeywordAbility.Disguise }) {
            result = result.with(
                com.wingedsheep.engine.state.components.identity.HasDisguiseAbilityComponent
            )
        }

        // Madness (CR 702.35a). The static half functions while the card is in a player's *hand*,
        // so the cost has to ride the card entity in every zone rather than be looked up from the
        // battlefield — see [MadnessComponent].
        (cardDef.keywordAbilities.firstOrNull { it is KeywordAbility.Madness } as? KeywordAbility.Madness)
            ?.let { result = result.with(MadnessComponent(it.cost, it.payLife)) }

        // Statics that function from outside the battlefield (CR 113.6b — Anger's "as long as this
        // is in your graveyard", eminence's "as long as this is in the command zone"). Lowered once
        // here so the projector and the cost calculator read them straight off the card in that
        // zone — see [ZoneStaticEffectsComponent].
        com.wingedsheep.engine.mechanics.layers.StaticAbilityHandler
            .lowerZoneScoped(cardDef.script.staticAbilities)
            ?.let { result = result.with(it) }

        val dredgeAmounts = cardDef.keywordAbilities.filterIsInstance<KeywordAbility.Dredge>().map { it.amount }
        if (dredgeAmounts.isNotEmpty()) result = result.with(DredgeComponent(dredgeAmounts))

        protectionComponentFor(cardDef)?.let { result = result.with(it) }

        // Card-intrinsic "would be put into [zone] from anywhere → redirect instead" self-replacements
        // (Darksteel Colossus, Progenitus, Wilt-Leaf Liege). Carried on the card entity so they
        // function in every zone, not just on the battlefield — see [SelfZoneRedirectComponent].
        val selfRedirects = cardDef.script.replacementEffects
            .filterIsInstance<RedirectZoneChange>()
            .filter { it.selfOnly }
        if (selfRedirects.isNotEmpty()) {
            result = result.with(SelfZoneRedirectComponent(selfRedirects))
        }

        hexproofFromComponentFor(cardDef)?.let { result = result.with(it) }

        return applyNumericKeywords(result, cardDef.keywordAbilities.filterIsInstance<KeywordAbility.Numeric>() +
            result.get<CardComponent>()?.copyNumericKeywords.orEmpty())
    }

    /**
     * Attach the components printed numeric keywords live on. Split out of
     * [applyDefinitionDecorations] for the inline token path, whose numeric keywords come from
     * `CreateTokenEffect.numericKeywords` rather than a [CardDefinition] ("a 3/3 Beast token with
     * toxic 1").
     */
    fun applyNumericKeywords(
        container: ComponentContainer,
        numericKeywords: List<KeywordAbility.Numeric>
    ): ComponentContainer {
        if (numericKeywords.isEmpty()) return container
        var result = container

        // Toxic N (702.164). Multiple instances stack per Rule 702.164b — sum across
        // any printed Toxic abilities so the projector can emit a single TOXIC_<n>.
        val toxicAmount = numericKeywords
            .filter { it.keyword == Keyword.TOXIC }
            .sumOf { it.n }
        if (toxicAmount > 0) {
            result = result.with(ToxicComponent(toxicAmount))
        }

        // Every other numeric keyword's printed N (bushido N), summed per keyword the same way,
        // for EntityNumericProperty.KeywordValue — see [NumericKeywordValuesComponent].
        val numericValues = numericKeywords
            .filter { it.keyword != Keyword.TOXIC && it.amount == null }
            .groupBy({ it.keyword }, { it.n })
            .mapValues { (_, ns) -> ns.sum() }
        val dynamicValues = numericKeywords
            .mapNotNull { numeric -> numeric.amount?.let { numeric.keyword to it } }
            .groupBy({ it.first }, { it.second })
        if (numericValues.isNotEmpty() || dynamicValues.isNotEmpty()) {
            result = result.with(NumericKeywordValuesComponent(numericValues, dynamicValues))
        }

        return result
    }

    /**
     * The printed protection keywords of [cardDef] as a [ProtectionComponent], or null when it
     * prints none. Built at entity creation and re-derived on every face change (flip, transform)
     * and on every copy by `withFaceIntrinsicComponents`, since a new face can gain or lose
     * protection (Tok-Tok, Volcano Born) and a copy has the copied object's (CR 707.2).
     */
    fun protectionComponentFor(cardDef: CardDefinition): ProtectionComponent? {
        val protections = cardDef.keywordAbilities.filterIsInstance<KeywordAbility.Protection>()
        if (protections.isEmpty()) return null
        val protectionColors = protections.flatMap { p ->
            when (val s = p.scope) {
                is ProtectionScope.Color -> listOf(s.color)
                is ProtectionScope.Colors -> s.colors
                else -> emptyList()
            }
        }.toSet()
        val protectionSubtypes = protections.mapNotNull {
            (it.scope as? ProtectionScope.Subtype)?.quality()
        }.toSet()
        val protectionSupertypes = protections.mapNotNull {
            (it.scope as? ProtectionScope.Supertype)?.let { s -> TypeQualityProtection.quality(s.supertype, s.cardType) }
        }.toSet()
        // "Protection from instants" (Emrakul, the Promised End). Normalized to the uppercase card
        // type name here so the projector can emit `PROTECTION_FROM_CARDTYPE_<TYPE>` — the same
        // keyword the *granted* card-type protections (Sword of Wealth and Power, Pippin) project,
        // so every consumer downstream already honors it.
        val protectionCardTypes = protections.mapNotNull {
            (it.scope as? ProtectionScope.CardType)?.cardType?.uppercase()
        }.toSet()
        // "Protection from spells and from permanents that were cast this turn" (Emrakul, the World
        // Anew) — source-kind qualities, enforced through [SourceKindProtection].
        val protectionSourceKinds = protections.mapNotNull { SourceKind.of(it.scope) }.toSet()
        val protectionMonocolored = protections.any { it.scope == ProtectionScope.Monocolored }
        val protectionMulticolored = protections.any { it.scope == ProtectionScope.Multicolored }
        // "Protection from mana value 3 or greater" (Mistmeadow Skulk).
        val protectionManaValues = protections.mapNotNull { it.scope as? ProtectionScope.ManaValue }.toSet()
        val withCounters = protections.mapNotNull { it.scope as? ProtectionScope.WithCounter }.toSet()
        val protectionEverything = protections.any { it.scope == ProtectionScope.Everything }
        if (protectionColors.isEmpty() && protectionSubtypes.isEmpty() &&
            protectionSupertypes.isEmpty() && protectionCardTypes.isEmpty() && protectionSourceKinds.isEmpty() &&
            !protectionMonocolored && !protectionMulticolored && protectionManaValues.isEmpty() && withCounters.isEmpty() && !protectionEverything
        ) return null
        return ProtectionComponent(
            protectionColors, protectionSubtypes, protectionSupertypes, protectionCardTypes, protectionSourceKinds,
            protectionMulticolored, protectionManaValues, protectionEverything, protectionMonocolored, withCounters
        )
    }

    /**
     * The printed "hexproof from [quality]" keywords of [cardDef] (CR 702.11d) as a
     * [HexproofFromComponent], or null when it prints none. Stamped and re-derived beside
     * [protectionComponentFor].
     *
     * Only the scopes the rules engine enforces are
     * carried: colors (`HEXPROOF_FROM_<COLOR>`), non-colors (`HEXPROOF_FROM_NON_<COLOR>`),
     * mono-/multicolored (`HEXPROOF_FROM_MONOCOLORED` / `_MULTICOLORED`), card types
     * (`HEXPROOF_FROM_CARDTYPE_<TYPE>`) and source kinds (`HEXPROOF_FROM_SOURCEKIND_<KIND>`, see
     * [SourceKindProtection]).
     * The keyword rejects every other [ProtectionScope] at construction.
     */
    fun hexproofFromComponentFor(cardDef: CardDefinition): HexproofFromComponent? {
        val hexproofScopes = cardDef.keywordAbilities
            .filterIsInstance<KeywordAbility.Hexproof>()
            .map { it.scope }
        val hexproofColors = hexproofScopes.flatMap { s ->
            when (s) {
                is ProtectionScope.Color -> listOf(s.color)
                is ProtectionScope.Colors -> s.colors
                else -> emptyList()
            }
        }.toSet()
        val hexproofCardTypes = hexproofScopes.filterIsInstance<ProtectionScope.CardType>()
            .map { it.cardType.uppercase() }
            .toSet()
        val hexproofNonColors = hexproofScopes.filterIsInstance<ProtectionScope.NonColor>()
            .map { it.color }
            .toSet()
        val hexproofSourceKinds = hexproofScopes.mapNotNull { SourceKind.of(it) }.toSet()
        val hexproofMonocolored = ProtectionScope.Monocolored in hexproofScopes
        val hexproofMulticolored = ProtectionScope.Multicolored in hexproofScopes
        if (hexproofColors.isEmpty() && hexproofCardTypes.isEmpty() &&
            hexproofNonColors.isEmpty() && hexproofSourceKinds.isEmpty() &&
            !hexproofMonocolored && !hexproofMulticolored
        ) return null
        return HexproofFromComponent(
            hexproofColors, hexproofCardTypes, hexproofNonColors, hexproofSourceKinds,
            monocolored = hexproofMonocolored,
            multicolored = hexproofMulticolored,
        )
    }
}
