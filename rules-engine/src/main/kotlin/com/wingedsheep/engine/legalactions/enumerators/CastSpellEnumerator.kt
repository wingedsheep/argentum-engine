package com.wingedsheep.engine.legalactions.enumerators

import com.wingedsheep.engine.core.AlternativeCostType
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.handlers.actions.spell.chosenKickersLabel
import com.wingedsheep.engine.handlers.actions.spell.DistinctColorX
import com.wingedsheep.sdk.scripting.XManaPayment
import com.wingedsheep.engine.handlers.actions.spell.optionalCostDeclarations
import com.wingedsheep.engine.handlers.actions.spell.optionalCostsAdditionalPaid
import com.wingedsheep.engine.handlers.actions.spell.optionalCostsManaPaid
import com.wingedsheep.engine.handlers.actions.spell.usesOptionalSpellText
import com.wingedsheep.engine.handlers.effects.AnnouncedDivision
import com.wingedsheep.engine.legalactions.ActionEnumerator
import com.wingedsheep.engine.legalactions.AdditionalCostData
import com.wingedsheep.engine.legalactions.EnumerationContext
import com.wingedsheep.engine.legalactions.LegalAction
import com.wingedsheep.engine.legalactions.ModalEnumerationMode
import com.wingedsheep.engine.legalactions.ModalLegalEnumeration
import com.wingedsheep.engine.legalactions.TapForGenericPermanentData
import com.wingedsheep.engine.legalactions.TapForPowerCreatureData
import com.wingedsheep.engine.legalactions.TargetInfo
import com.wingedsheep.engine.legalactions.surfacedRequirements
import com.wingedsheep.engine.legalactions.utils.TargetEnumerationUtils
import com.wingedsheep.engine.mechanics.AftermathCasts
import com.wingedsheep.engine.mechanics.BipartiteMatching
import com.wingedsheep.engine.mechanics.CastCharacteristics
import com.wingedsheep.engine.mechanics.EscalateCosts
import com.wingedsheep.engine.mechanics.ModalChooseCounts
import com.wingedsheep.engine.mechanics.ModalDfcCasts
import com.wingedsheep.engine.mechanics.SpliceCasts
import com.wingedsheep.engine.mechanics.withCastingCostsOf
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AdditionalCost
import com.wingedsheep.sdk.scripting.CardCostAction
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import com.wingedsheep.sdk.scripting.costs.CostAtom
import com.wingedsheep.sdk.scripting.ChoiceSlot
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.dsl.giftKeyword
import com.wingedsheep.sdk.scripting.effects.DividedDamageEffect
import com.wingedsheep.sdk.scripting.effects.Mode
import com.wingedsheep.sdk.scripting.effects.ModalEffect
import com.wingedsheep.engine.mechanics.cost.ManaSymbolCosts
import com.wingedsheep.engine.mechanics.cost.VariablePermanentsCost
import com.wingedsheep.engine.mechanics.cost.spell.AnyNumberForCostReductionCostKind
import com.wingedsheep.engine.mechanics.cost.spell.CostLegs
import com.wingedsheep.engine.mechanics.cost.spell.PutCountersOnPermanentCostKind
import com.wingedsheep.engine.mechanics.cost.spell.SpellCostEnumeration
import com.wingedsheep.engine.mechanics.cost.spell.SpellCostOffer
import com.wingedsheep.engine.mechanics.cost.spell.SpellCosts
import com.wingedsheep.engine.mechanics.cost.spell.VariablePermanentsCostKind
import com.wingedsheep.engine.mechanics.mana.CostCalculator
import com.wingedsheep.engine.mechanics.mana.ManaSource
import com.wingedsheep.engine.mechanics.mana.SpellPaymentContext
import com.wingedsheep.engine.mechanics.mana.TapForGeneric
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.state.components.identity.CommanderComponent
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.state.components.identity.LifeTotalComponent
import com.wingedsheep.engine.mechanics.mana.spellPaymentContextFor
import com.wingedsheep.engine.mechanics.mana.spellSubtypesOf
import com.wingedsheep.sdk.model.CardLayout

/**
 * Enumerates legal CastSpell actions for spells in hand.
 *
 * Handles all casting complexity: additional costs, alternative costs,
 * self-alternative costs, convoke, delve, X costs, modal spells,
 * targeting, auto-select player targets, and kicker.
 */
class CastSpellEnumerator(
    private val predicateEvaluator: PredicateEvaluator
) : ActionEnumerator {

    companion object {
        /**
         * Every cast `actionType` a gift promise can ride along with (CR 702.174a). Gift is an
         * *additional* cost, so it applies no matter which cost path pays the mana cost — a plain
         * cast, an alternative cost (evoke / impending / miracle / …), a free cast, kicker, or a
         * modal cast. `CastFaceDown` is excluded: a face-down permanent is cast as a 2/2 with no
         * abilities and no name (CR 708.2), so it has no gift cost to promise.
         */
        private val GIFT_EXPANDABLE_CAST_TYPES = setOf(
            "CastSpell",
            "CastSpellMode",
            "CastSpellModal",
            "CastWithAlternativeCost",
            "CastWithoutPayingManaCost",
            "CastWithKicker",
            "CastWithCasualty",
            "CastWithConspire",
        )


    }

    override fun enumerate(context: EnumerationContext): List<LegalAction> {
        val result = mutableListOf<LegalAction>()
        val state = context.state
        val playerId = context.playerId

        // Memory Vessel: "they can't play cards from their hand." Every card iterated here is in
        // a hand zone, so skipping the player's own hand enforces the restriction without touching
        // exile/graveyard casts (those are enumerated by CastFromZoneEnumerator /
        // ZoneActivatedAbilityEnumerator). Another player's hand the player may play from (Sen
        // Triplets' PlayFromHandOf) is not "their hand", and is walked the same way as their own.
        // Avatar's Wrath's "can't cast spells from anywhere other than their hands" shuts another
        // player's hand too (CastPermissionUtils' hand-only rule reads the caster's own hand).
        val openHands = if (context.restrictedToHandCasting) emptyList()
        else com.wingedsheep.engine.legalactions.utils.HandPlayGrants.cardsInOpenHands(state, playerId)
        val hand = if (context.cantPlayCardsFromHand) openHands
        else if (openHands.isEmpty()) state.getHand(playerId)
        else state.getHand(playerId) + openHands
        if (hand.isEmpty()) return result

        // A card whose only legal casts right now are flash-carrying alternative costs — a granted
        // one (Primal Prayers) or the card's own (Qasali Ambusher) — runs the whole primary-face
        // path below, and everything that path added other than those alternative casts is pruned
        // once the card is done: those casts have no timing permission of their own.
        var altFlashOnly: AltFlashOnly? = null
        fun pruneAltFlashOnly() {
            val only = altFlashOnly ?: return
            val added = result.subList(only.fromIndex, result.size)
            added.removeAll { legal ->
                val cast = legal.action as? CastSpell
                cast == null || !cast.useAlternativeCost || cast.alternativeCostType !in only.flashTypes
            }
            altFlashOnly = null
        }

        // --- Normal spell casting ---
        for (cardId in hand) {
            pruneAltFlashOnly()
            val cardComponent = state.getEntity(cardId)?.get<CardComponent>() ?: continue
            if (cardComponent.typeLine.isLand) {
                // A land's primary characteristics are *played*, not cast (PlayLandEnumerator
                // handles that). But a land//spell Adventure (FIN Towns — "Land — Town //
                // Sorcery — Adventure", CR 715) still exposes a castable Adventure spell face
                // from hand. Enumerate that face, then skip the normal cast path below, which
                // never applies to a land. When the Adventure resolves it exiles itself and
                // grants permission to *play the land* from exile (StackResolver / CR 715.3d).
                if (!context.cantCastSpell(cardId)) {
                    val landCardDef = context.cardRegistry.getCard(cardComponent.name)
                    if (landCardDef != null &&
                        (landCardDef.layout == com.wingedsheep.sdk.model.CardLayout.ADVENTURE ||
                            landCardDef.layout == com.wingedsheep.sdk.model.CardLayout.OMEN ||
                            landCardDef.layout == com.wingedsheep.sdk.model.CardLayout.MODAL_DFC) &&
                        landCardDef.cardFaces.isNotEmpty() &&
                        context.legality.castRestrictionsMet(
                            state, playerId, landCardDef.script.castRestrictions, cardId
                        )
                    ) {
                        // The land primary is always an available alternative, so surface the
                        // spell face even when unaffordable (grayed out in the drag-to-play menu).
                        enumerateSecondaryFace(
                            context, cardId, landCardDef, cardComponent, result,
                            primaryFaceAffordable = true
                        )
                    }
                }
                continue
            }

            // Skip this spell if the player can't cast it — a blanket lock, Mana Maze color
            // sharing, or a blanket PlayersCantCastSpells (all routed through one chokepoint; a
            // filtered one reads the cast face, so it prunes the final offers instead).
            if (context.cantCastSpell(cardId)) continue

            // Look up card definition for target requirements and cast restrictions
            val cardDef = context.cardRegistry.getCard(cardComponent.name)?.withCastingCostsOf(context.state, cardId) ?: continue

            // "Spend only mana produced by <sources> to cast this spell" (Myr Superion): every
            // affordability check and auto-tap preview for this card runs inside the same restricted
            // view the handler validates and pays in (CastCostPayer.manaSourceRestriction). The view
            // only adds a mana-source frame and sets aside non-matching floating mana, so the target
            // and cast-restriction checks below read it unchanged.
            @Suppress("NAME_SHADOWING")
            val state = cardDef.script.castManaSources?.let { sources ->
                com.wingedsheep.engine.mechanics.mana.ManaSourceRestrictedPayment.open(
                    state, playerId, sources,
                    com.wingedsheep.engine.handlers.EffectContext(sourceId = cardId, controllerId = playerId),
                    context.predicateEvaluator,
                ).state
            } ?: state

            // Check cast restrictions first
            val castRestrictions = cardDef.script.castRestrictions
            if (!context.legality.castRestrictionsMet(state, playerId, castRestrictions, cardId)) {
                // "Cast this spell only if …" printed on one face doesn't bind the other (CR 715.3b):
                // Unlikely Meeting is castable without the two Doctors Twice Upon a Time wants.
                if (cardDef.cardFaces.isNotEmpty() && (cardDef.layout == com.wingedsheep.sdk.model.CardLayout.ADVENTURE ||
                        cardDef.layout == com.wingedsheep.sdk.model.CardLayout.OMEN ||
                        cardDef.layout == com.wingedsheep.sdk.model.CardLayout.MODAL_DFC)
                ) enumerateSecondaryFace(context, cardId, cardDef, cardComponent, result, primaryFaceAffordable = false)
                continue
            }

            // Split-layout cards (CR 709) — Phase 2 minimal handling.
            //
            // A split card fans out into one cast option per face (CR 709.3a — only the chosen
            // half goes on the stack and is evaluated for legality). Each face has its own
            // mana cost, so we emit one CastSpell action per face with `faceIndex = i` and the
            // face's printed cost.
            //
            // Targeted instant/sorcery split halves are supported (the Invasion split cards —
            // Pain // Suffering, Stand // Deliver, Wax // Wane — read their face's
            // `targetRequirements` in CastSpellHandler). Modal effects, alternative costs, blight,
            // behold, kicker, and convoke on a split half are not yet wired up.
            // Adventure (CR 715) and modal DFC (CR 712) both expose a secondary spell face that
            // is castable from hand alongside the primary characteristics. Emit one cast option
            // for that face, then fall through so the surrounding code also enumerates the
            // primary (creature) face. The secondary face carries its own mana cost, type line,
            // target requirements, and spell effect; the primary face uses the card's top-level
            // fields. (MODAL_DFC, ADVENTURE, and OMEN differ only at resolution — exile-then-recast
            // for Adventure, shuffle-into-library for Omen, plain graveyard for modal DFC — which
            // is handled in StackResolver, not here.)
            // When true, the secondary (spell) face of an Adventure/Omen/modal-DFC card is
            // affordable. The primary-face logic below reads this so that, when the primary
            // (creature) face itself is unaffordable, it can still surface a grayed-out
            // placeholder — keeping both faces in the drag-to-play action menu.
            var secondaryFaceAffordable = false
            if ((cardDef.layout == com.wingedsheep.sdk.model.CardLayout.ADVENTURE ||
                    cardDef.layout == com.wingedsheep.sdk.model.CardLayout.OMEN ||
                    cardDef.layout == com.wingedsheep.sdk.model.CardLayout.MODAL_DFC) &&
                cardDef.cardFaces.isNotEmpty()
            ) {
                // Approximate primary-face affordability (plain mana only — convoke/delve/alt
                // costs are ignored here; a false negative just means we don't surface a
                // grayed-out secondary face in those rare cases). Used by enumerateSecondaryFace
                // to decide whether an unaffordable secondary face is still worth showing.
                val primaryFaceCost = context.costCalculator.calculateMinPossibleCost(state, cardDef, playerId, cardId)
                val primaryFaceAffordable = context.canPayForSpell(state, primaryFaceCost, context.paymentFor(cardId))
                secondaryFaceAffordable = enumerateSecondaryFace(
                    context, cardId, cardDef, cardComponent, result,
                    primaryFaceAffordable = primaryFaceAffordable
                )
                // A free-cast source judges the face being cast, not the card, as it does a split half.
                val face = cardDef.cardFaces.first()
                if (context.freeCastPermissionFor(cardId, castAs = context.costCalculator.faceCharacteristics(cardDef, face))) {
                    val offered = result.size
                    SplitFaceCastOffers.offer(context, cardId, cardDef, 0, face, result,
                        descriptionSuffix = " without paying its mana cost", useWithoutPayingManaCost = true)
                    if (result.drop(offered).any { it.affordable }) secondaryFaceAffordable = true
                }
                // Don't `continue` — let the surrounding loop also enumerate the primary face.
            }

            // Modal DFC whose back face is a *permanent* (CR 712.11b) — the Marvel Super Heroes
            // hero cycle. That back lives in `backFace` rather than `cardFaces`, because it needs
            // P/T and battlefield abilities, so it is not a "secondary spell face" and gets its own
            // offer: cast the card transformed for the back face's own mana cost. Falls through to
            // the primary face below, exactly like the branch above — both faces stay castable.
            if (ModalDfcCasts.castFace(cardDef) != null) {
                enumerateModalBackFace(context, cardId, cardDef, result)
            }

            if (cardDef.layout == com.wingedsheep.sdk.model.CardLayout.SPLIT && cardDef.cardFaces.isNotEmpty()) {
                offerSplitFaces(context, cardId, cardDef, result)
                continue
            }

            // CR 202.1b/118.6: a card printed with genuinely no mana cost (Ancestral Vision,
            // suspend-only cards) represents an unpayable cost and can't be cast normally — only
            // through an alternative cost or a "play without paying its mana cost" effect
            // (Suspend, a may-play grant, etc.), all of which are enumerated elsewhere
            // (CastFromZoneEnumerator, SuspendEnumerator). Gated on the DSL-authored
            // `hasNoManaCost` flag, not on `manaCost` itself: a printed {0} parses to a non-empty
            // one-symbol cost and stays normally castable, but plenty of test-fixture cards
            // construct `ManaCost.ZERO` directly as shorthand for "free" — `hasNoManaCost` only
            // reflects a genuinely blank cost string in the real card DSL. A battlefield
            // `MayCastWithoutPayingManaCost` permission is one of the ways that CAN cast it (As
            // Foretold's ruling: a spell with no mana cost has mana value 0), so such a card stays
            // in the loop with only its free variant on offer — `canAfford` is forced false below. So does
            // one with an alternative cost of its own (CR 118.9: Asmoranomardicadaistinaculdacar).
            if (cardDef.hasNoManaCost && cardDef.script.selfAlternativeCost == null &&
                !context.freeCastPermissionFor(cardId)) continue

            // Check timing - sorcery-speed spells need main phase, empty stack, your turn
            val isInstant = cardComponent.typeLine.isInstant
            val hasFlash = cardDef.keywords.contains(Keyword.FLASH)
            val grantedFlash = hasFlash || context.castPermissionUtils.hasGrantedFlash(state, cardId, context.playerId)
            // The granted alternative costs that cover this card; each is offered as its own cast.
            // Two sources of the same cost are one choice.
            var coveringAltGrants = context.alternativeCastingCosts.filter { grant ->
                context.costCalculator.alternativeCastingCostCovers(state, grant, cardDef)
            }.map { it.forSpell(cardDef) }.distinctBy { it.copy(sourceId = null, spellFilter = GameObjectFilter.Any) }
            val flashSpellTarget = cardDef.script.conditionalFlashTarget.takeIf {
                !isInstant && !grantedFlash && !context.canPlaySorcerySpeed
            }
            if (!isInstant && !grantedFlash && !context.canPlaySorcerySpeed && flashSpellTarget == null) {
                val flashTypes = buildSet {
                    // A flash rider times only the cast that uses its own grant.
                    coveringAltGrants = coveringAltGrants.filter { it.asThoughFlash }
                    if (coveringAltGrants.isNotEmpty()) add(AlternativeCostType.GRANTED)
                    if (cardDef.script.selfAlternativeCost?.asThoughFlash == true) add(AlternativeCostType.SELF_ALTERNATIVE)
                }
                if (flashTypes.isEmpty()) continue
                altFlashOnly = AltFlashOnly(cardId, result.size, flashTypes)
            }

            // Check additional cost payability — each cost kind contributes its candidates to one
            // combined offer and says whether it can be paid.
            val additionalCosts = cardDef.script.additionalCosts + ManaSymbolCosts.spell(state, cardDef.manaCost)
            val offer = SpellCostOffer()
            val costEnv = SpellCostEnumeration(context, cardId)
            if (!SpellCosts.enumerateAll(costEnv, additionalCosts, offer)) continue
            val blightOrPayCost = offer.blightOrPayCost
            val orPayCost = offer.orPayCost
            val collectEvidenceCost = offer.collectEvidenceCost

            // Calculate effective cost after reductions (e.g., Goblin Warchief).
            // Uses minimum possible cost so target-conditional reductions (e.g., Dire Downdraft)
            // mark the spell as castable when a valid discounted target exists.
            // An either/or additional cost ("sacrifice a creature or pay {3}{B}") is priced per way
            // of paying it: the mana half is an additional cost, so the reductions apply to it too
            // (CR 601.2f). The ordinary cast pays every mana half (leg 0).
            val costLegs = if (blightOrPayCost != null || orPayCost != null) CostLegs.of(additionalCosts) else null
            val blightLeg = costLegs?.indexOfFirst { it.blight != null && it.insteadOfMana.isEmpty() }?.takeIf { it >= 0 }
            val orPayLeg = costLegs?.indexOfFirst { it.blight == null && it.insteadOfMana.isNotEmpty() }?.takeIf { it >= 0 }
            fun pricingFor(leg: Int?) = (if (leg == null) context.costCalculator else context.costCalculator.withCostLeg(leg))
                .priceByTargets(state, cardDef, playerId, cardId, withTable = !context.skipAutoTapPreview)
            val mainPricing = pricingFor(costLegs?.let { 0 })
            var castPricing = mainPricing
            // Generic reduction the printed generic can't absorb pays the announced X instead
            // (CR 601.2f) — Spectral Denial's discounts raise its X ceiling.
            val xCredit = context.costCalculator.minPossibleXCredit(state, cardDef, playerId, cardId, mainPricing.min)

            // The largest "costs {N} less for each … this way" discount, for the affordability check.
            // A candidate that is itself a counted mana source (a mana dork tapped or sacrificed for
            // the discount) can't also make its mana, so it is worth N − 1 over the sources already
            // counted, not N. What the printed generic can't absorb pays the announced X instead
            // (CR 601.2f), so it raises the X ceiling below — a March with two white cards to exile
            // reaches X + 4.
            val reducingCost = offer.reducingCost
            var reducingXCredit = 0
            var offerReduction = offer.counterReduction
            castPricing = castPricing.reducedBy(offer.counterReduction)
            if (reducingCost != null && offer.reducingCandidates.isNotEmpty()) {
                val maxReduction = maxOfferReduction(context, offer)
                val genericBefore = castPricing.open.genericAmount
                offer.reducingGenericBefore = genericBefore
                offerReduction += maxReduction
                castPricing = castPricing.reducedBy(maxReduction)
                if (castPricing.open.hasX) {
                    reducingXCredit = maxReduction - (genericBefore - castPricing.open.genericAmount)
                }
            }

            // The blight and or-pay legs' own prices, with the same "costs less for each" discount.
            val blightPricing = blightLeg?.let(::pricingFor)?.reducedBy(offerReduction)
            val orPayPricing = orPayLeg?.let(::pricingFor)?.reducedBy(offerReduction)
            val blightBasePricing = blightPricing ?: castPricing
            val blightBaseCost = blightBasePricing.min
            val orPayBaseCost = (orPayPricing ?: castPricing).min

            // Spell-level waterbend additional cost (Avatar: The Last Airbender). A *mandatory*
            // waterbend amount is always part of the cost: a fixed {N}, or a literal {X} for the
            // "waterbend {X}" shape (Crashing Wave, Foggy Swamp Visions) — the spell carries no
            // printed {X}, so the waterbend cost is what makes it X-carrying. The tap-to-help
            // reduction is reflected in the affordability check below (and capped at N client-side).
            val spellWaterbend = cardDef.script.spellWaterbend
            val mandatoryWaterbend = spellWaterbend != null && !spellWaterbend.optional
            val waterbendPermanents = if (spellWaterbend != null) {
                context.costUtils.findTapForGenericPermanents(state, playerId, TapForGeneric.WATERBEND)
            } else emptyList()
            if (mandatoryWaterbend) {
                val waterbend = ManaCost.parse(if (spellWaterbend.isX) "{X}" else "{${spellWaterbend.amount}}")
                castPricing = castPricing.adjusted { it + waterbend }
            }
            val effectiveCost = castPricing.min

            // Check mana affordability (including Convoke/Delve if available).
            // Convoke and Delve can be printed on the card or granted at runtime by a
            // battlefield permanent (e.g., Eirdu's "Creature spells you cast have convoke.").
            val hasConvoke = context.grantedKeywordResolver.hasKeyword(state, playerId, cardDef, Keyword.CONVOKE, cardId)
            val convokeCreatures = if (hasConvoke) {
                context.costUtils.findConvokeCreatures(state, playerId)
            } else null

            // Build spell context for conditional mana restriction awareness. Every affordability
            // check below takes it, so eligible restricted floating mana (Ashling, Rimebound's
            // MV4+ mana) counts — including on the convoke/delve/waterbend tap-to-help paths.
            val spellContext = context.paymentFor(cardId, cardComponent)

            // Improvise (CR 702.126) — printed, or granted at runtime by a battlefield permanent
            // (Ironheart, Clever Champion: "Noncreature spells you cast have improvise"). Unlike
            // waterbend it is not an additional cost (CR 702.126b), so nothing is added to the
            // cost here; the taps just help pay the generic already in it, artifacts only.
            val hasImprovise = context.grantedKeywordResolver.hasKeyword(state, playerId, cardDef, Keyword.IMPROVISE, cardId)
            val improviseArtifacts = if (hasImprovise) {
                context.costUtils.findTapForGenericPermanents(state, playerId, TapForGeneric.IMPROVISE)
            } else emptyList()

            val hasDelve = context.grantedKeywordResolver.hasKeyword(state, playerId, cardDef, Keyword.DELVE, cardId)
            val delveCards = if (hasDelve) {
                context.costUtils.findDelveCards(state, playerId)
            } else null
            // When no mana may be spent the creature taps and graveyard cards must cover
            // the entire cost together. Delve only pays what remains of the generic portion.
            val afterConvoke = if (cardDef.script.castManaSources == GameObjectFilter.None) {
                effectiveCost.reduceByConvoke(convokeCreatures.orEmpty().map { it.colors })
            } else null
            val minDelveNeeded = if (hasDelve && afterConvoke != null) afterConvoke.genericAmount
            else if (hasDelve && delveCards != null && delveCards.isNotEmpty()) {
                context.costUtils.calculateMinDelveNeeded(
                    state, playerId, effectiveCost, delveCards,
                    precomputedSources = context.availableManaSources, spellContext = spellContext
                )
            } else null

            // "You can spend mana of any type to cast [these] spells" (Vizier of the Menagerie), or
            // "as though it were mana of any color" (Oath of Nissa — a {C} pip stays colorless):
            // relax the requirements for *payment* only. `effectiveCost` stays the printed
            // cost so the client keeps showing {2}{G} rather than a misleading {3}.
            val payableCost = context.castPermissionUtils
                .relaxSpellCostColorsIfAny(state, playerId, cardId, effectiveCost)

            // For Convoke/Delve spells, check if affordable with alternative payment help
            val cachedSources = context.availableManaSources
            // Improvise can ride along on a convoke or delve spell — the grant is by card type
            // ("Noncreature spells you cast have improvise"), and every delve spell and most
            // convoke spells are noncreature, so the combination is ordinary rather than exotic.
            // `CastSpellHandler` already applies convoke/delve and then improvise in sequence, so
            // affordability has to consider both together or a legal cast is never offered at all
            // (an unaffordable cast is dropped, not greyed out). Evaluated as an extra disjunct
            // rather than folded into the calls above: an artifact that taps for more than {1}
            // (Arc Reactor) is worth more as a mana source than as an improvise tap, so the
            // no-taps configuration has to stay reachable on its own.
            val improviseHelp = improviseArtifacts.takeIf { hasImprovise && it.isNotEmpty() }.orEmpty()
            // Spending mana as any color does not turn colored symbols into costs a helper can pay.
            val withAssist = if (effectiveCost.genericAmount > 0) {
                payableCost.reduceGeneric(minOf(effectiveCost.genericAmount, context.assistReach(spellContext)))
            } else payableCost
            val canAfford = !cardDef.hasNoManaCost && if (afterConvoke != null) {
                afterConvoke.reduceGeneric(delveCards.orEmpty().size).isEmpty()
            } else canPayWithHelp(
                context, state, withAssist, spellContext,
                convokeCreatures = if (hasConvoke) convokeCreatures.orEmpty() else emptyList(),
                delveCards = if (hasDelve) delveCards.orEmpty() else emptyList(),
                waterbendTaps = if (mandatoryWaterbend) waterbendPermanents.take(spellWaterbend.amount) else null,
                improviseHelp = improviseHelp,
            )

            // Check alternative casting cost affordability (e.g., Jodah's {W}{U}{B}{R}{G}, or
            // Conspiracy Unraveler's "collect evidence 10" in the grant's non-mana half). Both
            // halves of the grant must be payable — a `{0}` mana half is trivially affordable, so
            // the non-mana half is the whole gate for a purely non-mana grant.
            val grantedAltCosts = coveringAltGrants.filter { grant ->
                if (cardDef.manaCost.hasX && cardDef.script.xMinimum > 0 && !grant.manaCost.hasX) return@filter false
                val altEffective = context.costCalculator.calculateMinPossibleCost(state, cardDef, playerId, cardId, baseCost = grant.manaCost)
                context.canPayForSpell(state, altEffective, context.paymentFor(cardId)) &&
                    grant.additionalCosts.all { cost ->
                        if (cost is AdditionalCost.PayLifeEqualToManaValueOfSpell) context.canPayLife(cardDef.manaCost.cmc)
                        else canPayAdditionalCostForAlternative(context, state, playerId, cardId, cost)
                    }
            }
            val canAffordAlternative = grantedAltCosts.isNotEmpty()

            // Check self-alternative cost (e.g., Zahid's {3}{U} + tap an artifact)
            val selfAltCost = availableSelfAlternative(context, cardDef, cardId)
            // "Spend only mana produced by <sources> to cast it this way" (Security Rhox): judge the
            // mana half — and its auto-tap preview below — inside the same restricted view the
            // handler validates and pays in (CastCostPayer.manaSourceRestriction).
            val selfAltPayState = selfAltCost?.manaSources?.let { sources ->
                com.wingedsheep.engine.mechanics.mana.ManaSourceRestrictedPayment.open(
                    state, playerId, sources,
                    com.wingedsheep.engine.handlers.EffectContext(sourceId = cardId, controllerId = playerId),
                    context.predicateEvaluator,
                ).state
            } ?: state
            val selfAltCosts = selfAltCost?.additionalCosts?.takeIf { it.isNotEmpty() }
                ?.let { additionalCostPresentation(costEnv, it) }
            val canAffordSelfAlternative = if (selfAltCost != null) {
                val selfAltMana = selfAltCost.manaCost
                val selfAltEffective = context.costCalculator.calculateMinPossibleCost(state, cardDef, playerId, cardId, baseCost = selfAltMana)
                val canPayMana = context.manaSolver.canPay(selfAltPayState, playerId, selfAltEffective, spellContext = context.paymentFor(cardId), precomputedSources = cachedSources)
                canPayMana && selfAltCosts?.first != false
            } else false

            // Check evoke cost (alternative cost from Evoke keyword)
            val evokeAbility = cardDef.keywordAbilities.filterIsInstance<KeywordAbility.Evoke>().firstOrNull()
            val canAffordEvoke = if (evokeAbility != null) {
                val evokeMana = context.costCalculator.calculateMinPossibleCost(state, cardDef, playerId, cardId, baseCost = evokeAbility.cost)
                context.canPayForSpell(state, evokeMana, context.paymentFor(cardId)) &&
                    evokeAbility.additionalCost.let { cost ->
                        cost == null || canPayAdditionalCostForAlternative(context, state, playerId, cardId, cost)
                    }
            } else false

            // Check impending cost (alternative cost from Impending keyword)
            val impendingAbility = cardDef.keywordAbilities.filterIsInstance<KeywordAbility.Impending>().firstOrNull()
            val canAffordImpending = if (impendingAbility != null) {
                val impendingMana = context.costCalculator.calculateMinPossibleCost(state, cardDef, playerId, cardId, baseCost = impendingAbility.cost)
                context.canPayForSpell(state, impendingMana, context.paymentFor(cardId))
            } else false

            val canAffordRetargeted = canAffordRetargetedAlternative(context, state, cardDef, cardId)

            // Check blight path affordability (base cost without the extra mana, but needs a creature)
            val canAffordBlightPath = if (blightOrPayCost != null && offer.blightCreatures.isNotEmpty()) {
                context.canPayForSpell(state, blightBaseCost, spellContext)
            } else false

            // Check the or-pay leg path's affordability (base cost without the extra mana, but needs
            // enough candidates for the leg cost's own selection — permanents to sacrifice, cards to
            // discard/exile/behold, …).
            val canAffordOrPayPath = if (orPayCost != null &&
                SpellCosts.canPayFrom(costEnv, orPayCost.cost, offer.orPayTargets)
            ) {
                context.canPayForSpell(state, orPayBaseCost, spellContext)
            } else false

            // A `MayCastWithoutPayingManaCost` battlefield permission (e.g. Weftwalking) makes the
            // spell affordable for {0} when its gates are open. Emitted by its own branch below;
            // don't continue out before reaching it.
            // A free cast still owes the cost increases (CR 601.2f), so price it before offering it.
            // A free cast waives only the mana cost: the mana half of an either/or is still owed.
            val freeCastPermitted = context.freeCastPermissionFor(cardId)
            fun freeCastPricingFor(leg: Int?) = (if (leg == null) context.costCalculator else context.costCalculator.withCostLeg(leg))
                .openPrice(state, playerId, cardId) {
                    it.calculateFreeCastCost(state, cardDef, playerId, fromZone = com.wingedsheep.sdk.core.Zone.HAND, spellId = cardId)
                }
            val freeCastPricing = if (freeCastPermitted) freeCastPricingFor(costLegs?.let { 0 }) else null
            val freeCastCost = freeCastPricing?.min
            val canAffordFreeCast = freeCastCost != null && context.canPayMana(freeCastCost, spellContext)
            // The free cast of each non-mana leg, when that leg can be paid.
            val freeBlightPricing = if (freeCastPermitted && blightLeg != null && offer.blightCreatures.isNotEmpty()) {
                freeCastPricingFor(blightLeg).takeIf { context.canPayMana(it.min, spellContext) }
            } else null
            val freeBlightCost = freeBlightPricing?.min
            val freeOrPayCost = if (freeCastPermitted && orPayLeg != null && orPayCost != null &&
                SpellCosts.canPayFrom(costEnv, orPayCost.cost, offer.orPayTargets)
            ) {
                freeCastPricingFor(orPayLeg).min.takeIf { context.canPayMana(it, spellContext) }
            } else null
            if (!canAfford && !canAffordAlternative && !canAffordSelfAlternative && !canAffordEvoke && !canAffordImpending && !canAffordRetargeted && !canAffordBlightPath && !canAffordOrPayPath && !canAffordFreeCast &&
                freeBlightCost == null && freeOrPayCost == null) {
                // The primary face can't be paid for by any path. Normally we skip it entirely.
                // But if this is an Adventure/Omen/modal-DFC card whose *secondary* face is
                // affordable, surface a grayed-out placeholder for the primary face so the
                // drag-to-play menu shows both faces — the player picks the affordable one or
                // cancels, instead of the menu silently auto-firing the only enumerated option.
                if (secondaryFaceAffordable) {
                    result.add(LegalAction(
                        actionType = "CastSpell",
                        description = "Cast ${cardComponent.name}",
                        action = CastSpell(playerId, cardId),
                        affordable = false,
                        manaCostString = effectiveCost.toString(),
                    ))
                }
                continue
            }

            val targetReqs = buildList {
                if (flashSpellTarget != null) add(flashSpellTarget) else {
                    addAll(cardDef.script.targetRequirements)
                    cardDef.script.castAuraTarget?.let { add(it) }
                }
            }

            // What each legal target would add to a target-derived collect-evidence threshold
            // ("collect evidence X, where X is the total mana value of the permanents this spell
            // targets"). Built only for the one cost shape that needs it — enumerating targets is
            // the expensive part of this loop, and every other spell would pay for a map nothing
            // reads. `mustDifferFromEarlier` and per-requirement caps don't matter here: the client
            // prices whatever set the targeting step let it choose.
            val evidenceTargetWeights: Map<EntityId, Int> =
                if (collectEvidenceCost != null &&
                    com.wingedsheep.engine.handlers.costs.CostAtomAmounts
                        .dependsOnTargets(collectEvidenceCost.amount)
                ) {
                    context.targetUtils.buildSpellTargetInfos(state, playerId, targetReqs, cardId)
                        .flatMap { it.validTargets }
                        .distinct()
                        .associateWith { state.getEntity(it)?.get<CardComponent>()?.manaValue ?: 0 }
                } else emptyMap()

            // Build additional cost info for the client
            val costInfo = buildAdditionalCostData(
                additionalCosts, offer, evidenceTargetWeights, state, playerId, cardId
            )

            // Compute the "… or pay {N}" cast paths — one extra legal action each, carrying the
            // base cost (without the alternative mana) plus that leg's own selection prompt.
            fun orPayPath(
                label: String,
                baseCost: ManaCost,
                legCostInfo: AdditionalCostData,
                pricing: CostCalculator.TargetPricedCost? = null,
                free: Boolean = false,
            ) = OrPayPath(
                label = if (free) "Free, $label" else label,
                manaCostString = baseCost.toString().ifEmpty { "{0}" },
                manaCostByTargetCount = pricing?.byCountStrings(),
                autoTapPreview = if (context.skipAutoTapPreview) null else if (baseCost.isEmpty()) emptyList() else {
                    context.manaSolver.solve(state, playerId, baseCost, spellContext = context.paymentFor(cardId), precomputedSources = cachedSources)
                        ?.sources?.map { it.entityId }
                },
                costInfo = legCostInfo,
                free = free,
            )

            val blightCostInfo = blightOrPayCost?.let {
                AdditionalCostData(
                    description = "creature to blight",
                    costType = "Blight",
                    validBlightTargets = offer.blightCreatures,
                    blightAmount = it.blightAmount
                )
            }
            val blightPathInfo = if (canAffordBlightPath && blightOrPayCost != null && blightCostInfo != null) {
                orPayPath(
                    label = "Blight ${blightOrPayCost.blightAmount}",
                    baseCost = blightBaseCost,
                    legCostInfo = blightCostInfo,
                    pricing = blightPricing,
                )
            } else null
            val freeBlightPathInfo = if (freeBlightCost != null && blightOrPayCost != null && blightCostInfo != null) {
                orPayPath("Blight ${blightOrPayCost.blightAmount}", freeBlightCost, blightCostInfo, free = true)
            } else null

            // The leg reuses its own cost's client picker ("SacrificePermanent", "DiscardCard",
            // "Behold", …), so a plain sacrifice/discard/exile/behold cost and the or-pay variant
            // drive the exact same selection UI.
            val orPayPathInfo = if (canAffordOrPayPath && orPayCost != null) {
                SpellCosts.present(costEnv, orPayCost.cost, offer.orPayTargets)?.let { (label, legCostInfo) ->
                    orPayPath(label = label, baseCost = orPayBaseCost, legCostInfo = legCostInfo, pricing = orPayPricing)
                }
            } else null
            val freeOrPayPathInfo = if (freeOrPayCost != null && orPayCost != null) {
                SpellCosts.present(costEnv, orPayCost.cost, offer.orPayTargets)?.let { (label, legCostInfo) ->
                    orPayPath(label, freeOrPayCost, legCostInfo, free = true)
                }
            } else null

            // Every or-pay leg emits the same shape of extra cast action, so the emission sites
            // below just loop over them. A free cast (Omniscience, Weftwalking) offers each leg too.
            val orPayPaths = listOfNotNull(blightPathInfo, orPayPathInfo) +
                listOfNotNull(freeBlightPathInfo, freeOrPayPathInfo)

            // Calculate X cost info if the spell has X in its cost (printed, or the waterbend {X}
            // folded in above).
            val counterMaxX = SpellCosts.additionalCostMaxX(costEnv, additionalCosts, manaHasX = effectiveCost.hasX)
            val hasXCost = effectiveCost.hasX || counterMaxX != null
            val manaMaxX: Int? = if (effectiveCost.hasX) {
                maxManaX(
                    context, state, cardDef, cardId, effectiveCost, spellContext,
                    delveCards = delveCards.orEmpty(),
                    waterbendPermanents = if (spellWaterbend?.isX == true) waterbendPermanents else emptyList(),
                    convokeCreatures = convokeCreatures.orEmpty(),
                    improviseArtifacts = improviseArtifacts,
                    xCredit = xCredit + reducingXCredit + context.assistReach(spellContext),
                )
            } else null

            val affordableX = listOfNotNull(manaMaxX, counterMaxX).minOrNull()
            // Outside a sorcery-speed window, a flash that hangs on the announced X ("as though it
            // had flash if X is 3 or less", Silver Scrutiny) caps the X the offer may carry — the
            // cast-time re-check rejects anything above it.
            val instantSpeedViaOwnCondition = !isInstant && !hasFlash && !context.canPlaySorcerySpeed &&
                cardDef.script.conditionalFlash != null && altFlashOnly?.cardId != cardId
            val maxAffordableX = if (instantSpeedViaOwnCondition && affordableX != null) {
                context.castPermissionUtils.maxFlashX(state, cardId, playerId, affordableX) ?: continue
            } else affordableX

            // Always include mana cost string for cast actions
            val manaCostString = effectiveCost.toString()

            // A spell priced per target — "costs {W}{U} more for each target beyond the first"
            // (Officious Interrogation), "spells you cast cost {1} less for each target" (Hinata,
            // Dawn-Crowned): `effectiveCost` above is only the cheapest reachable target count.
            // Price every count, with this offer's own adjustments, so the client settles targeting
            // before a manual mana-source pick and charges the count actually chosen — the same
            // reason an X cost forces its `xSelection` phase first.
            val manaCostByTargetCount = castPricing.byCountStrings()

            // Compute auto-tap preview for UI highlighting (skipped in ACTIONS_ONLY mode).
            //
            // The solver runs against the worst-case *remaining* cost the player can be
            // on the hook for after a legal delve choice — i.e. the full effective cost
            // minus the minimum delve reduction that makes the spell affordable
            // (`minDelveNeeded`, 0 when the spell is affordable without any delve at all).
            // That gives an exact solve for the largest land set any legal cast might
            // need; the client's `trimAutoTapPreview` prunes the list as the player
            // delves past the minimum. The engine re-solves on submit anyway —
            // `CastPaymentProcessor.explicitPay` taps only the minimum subset needed
            // after the alt-payment reduction is actually applied.
            val autoTapPreview = if (context.skipAutoTapPreview || afterConvoke != null) null else {
                // Solve against `payableCost`, not `effectiveCost` — under Vizier of the Menagerie
                // the off-color solve is exactly what the player will actually tap.
                val costForPreview = if (hasDelve && minDelveNeeded != null && minDelveNeeded > 0) {
                    payableCost.reduceGeneric(minDelveNeeded)
                } else {
                    payableCost
                }
                context.manaSolver.solve(state, playerId, costForPreview, spellContext = context.paymentFor(cardId), precomputedSources = cachedSources)
                    ?.sources?.map { it.entityId }
            }

            // The division the spell announces as it is cast (CR 601.2d) — divided damage, a
            // divided prevention shield, or a counter division. A board-derived total is known now (a cast-time capture reads its own
            // amount); one that reads X is re-priced per offer once X is fixed
            // ([expandSacrificeDefinedX]). A counter pool that reads a mana-paid X can't be priced
            // before X is chosen, so it isn't offered here and divides at resolution instead.
            val spellEffect = cardDef.script.spellEffect
            val division = AnnouncedDivision.ofSpell(spellEffect)
            val totalDamageToDistribute = division?.let {
                AnnouncedDivision.total(
                    state, it,
                    com.wingedsheep.engine.handlers.EffectContext(sourceId = cardId, controllerId = playerId),
                    context.predicateEvaluator.amounts,
                    cardDef.script.castTimeCaptures
                )
            }
            val requiresDamageDistribution = division != null && (AnnouncedDivision.mustBeAnnouncedAtCast(division) ||
                (!cardDef.manaCost.hasX && (totalDamageToDistribute ?: 0) > 0))
            val minDamagePerTarget = division?.takeIf { requiresDamageDistribution }?.let(AnnouncedDivision::minPerTarget)
            val distributionUnit = division?.takeIf { requiresDamageDistribution }?.let(AnnouncedDivision::unit)
            val distributionTargetGroup = division?.takeIf { requiresDamageDistribution }
                ?.let { AnnouncedDivision.groupIndex(it, cardDef.script.targetRequirements) }

            // Compute alternative cost info for this spell (Jodah-style GrantAlternativeCastingCost).
            // The grants kept above are the affordable ones, so each one's non-mana half is payable too and
            // rides along as the client's picker payload — the same [SelfAltCostResult] shape the
            // card's own alternative cost uses, so the two paths emit one kind of cast action.
            val grantedAltOffers = priceGrantedOffers(context, state, cardDef, cardId, grantedAltCosts, costInfo)

            // Compute self-alternative cost info (e.g., Zahid)
            val selfAltCostResult = if (canAffordSelfAlternative && selfAltCost != null) {
                priceSelfAlternative(context, state, selfAltPayState, cardDef, cardId, selfAltCost, selfAltCosts?.second)
            } else null

            // Compute evoke cost info
            val evokeCostResult = if (canAffordEvoke && evokeAbility != null) {
                priceEvoke(context, state, cardDef, cardId, evokeAbility)
            } else null

            // Compute impending cost info
            val impendingCostResult = if (canAffordImpending && impendingAbility != null) {
                priceImpending(context, state, cardDef, cardId, impendingAbility)
            } else null

            // Free cast via `MayCastWithoutPayingManaCost` (e.g. Weftwalking) — its own variant,
            // parallel to [grantedAltOffers], so the player can pick it over Jodah-style
            // `GrantAlternativeCastingCost` and over any keyword alt (flashback, harmonize, warp,
            // evoke, impending) when both are legal (CR 118.9a — only one alternative cost may
            // apply to a cast, and which one is the player's choice). Routes through
            // [CastSpell.useWithoutPayingManaCost].
            val freeCastResult = if (freeCastCost != null && canAffordFreeCast) {
                SelfAltCostResult(
                    manaCostString = freeCastCost.toString().ifEmpty { "{0}" },
                    autoTapPreview = if (context.skipAutoTapPreview) null else if (freeCastCost.isEmpty()) emptyList() else
                        context.manaSolver.solve(state, playerId, freeCastCost, spellContext = spellContext, precomputedSources = cachedSources)
                            ?.sources?.map { it.entityId },
                    // Waiving the mana cost leaves mandatory additional costs in place, so the free
                    // variant carries the same selection prompt as the paid cast — e.g. Abhorrent
                    // Oculus's six-card graveyard exile under Omniscience.
                    additionalCostInfo = costInfo
                )
            } else null

            // Everything the emission below reads, once every way of paying for this face is priced.
            val primaryFace = PrimaryFaceOffer(
                state = state,
                cardId = cardId,
                cardComponent = cardComponent,
                canAfford = canAfford,
                targetReqs = targetReqs,
                castPricing = castPricing,
                spellContext = spellContext,
                hasXCost = hasXCost,
                maxAffordableX = maxAffordableX,
                costInfo = costInfo,
                hasConvoke = hasConvoke,
                convokeCreatures = convokeCreatures,
                hasDelve = hasDelve,
                delveCards = delveCards,
                minDelveNeeded = minDelveNeeded,
                manaCostString = manaCostString,
                manaCostByTargetCount = manaCostByTargetCount,
                autoTapPreview = autoTapPreview,
                requiresDamageDistribution = requiresDamageDistribution,
                totalDamageToDistribute = totalDamageToDistribute,
                minDamagePerTarget = minDamagePerTarget,
                distributionUnit = distributionUnit,
                distributionTargetGroup = distributionTargetGroup,
                grantedAltOffers = grantedAltOffers,
                selfAltCostResult = selfAltCostResult,
                evokeCostResult = evokeCostResult,
                impendingCostResult = impendingCostResult,
                freeCastResult = freeCastResult,
                freeCastPricing = freeCastPricing,
                orPayPaths = orPayPaths,
                blightOrPayCost = blightOrPayCost,
                blightCreatures = offer.blightCreatures,
                blightBasePricing = blightBasePricing,
                blightPathInfo = blightPathInfo,
                freeBlightPricing = freeBlightPricing,
            )
            val modalEffect = spellEffect as? ModalEffect
            when {
                modalEffect?.modeChooser == com.wingedsheep.sdk.scripting.references.Player.ChosenOpponent ->
                    emitUntargetedCasts(context, primaryFace, result)
                modalEffect != null -> emitModalCasts(context, primaryFace, modalEffect, result)
                targetReqs.isNotEmpty() -> emitTargetedCasts(context, primaryFace, result)
                else -> emitUntargetedCasts(context, primaryFace, result)
            }
        }
        pruneAltFlashOnly()

        // --- Kicker ---
        enumerateKicker(context, hand, result)

        // --- Splice onto [quality] (CR 702.47) ---
        enumerateSplice(context, hand, result)

        // --- Cleave (CR 702.148) ---
        enumerateCleave(context, hand, result)

        // --- Overload (CR 702.96) ---
        enumerateOverload(context, hand, result)

        // --- Awaken (CR 702.113) ---
        enumerateAwaken(context, hand, result)

        // --- Conspire ---
        enumerateConspire(context, hand, result)

        // --- Casualty ---
        enumerateCasualty(context, hand, result)

        return expandLifeGainRecipient(context, expandGiftPromise(
            context,
            applyImproviseMetadata(
                context,
                applySpellWaterbendMetadata(
                    context,
                    priceDivisionByX(context, expandPaymentDefinedX(context, expandChoiceAdditionalCosts(context, askAdditionalCostX(context, result))))
                )
            )
        ))
    }

    /**
     * The offers that pay something other than the mana cost — nothing at all, the card's own other
     * cost, one another permanent gives it (Dream Halls) — with the X of the additional costs they
     * still owe (CR 118.9d): "discard X cards" is announced however the spell is paid for.
     */
    private fun askAdditionalCostX(context: EnumerationContext, offers: List<LegalAction>): List<LegalAction> {
        return offers.map { offer ->
            val cast = (offer.action as? CastSpell)
                ?.takeIf { !offer.hasXCost && !it.castFaceDown && (it.useAlternativeCost || it.useWithoutPayingManaCost) } ?: return@map offer
            val card = context.state.getEntity(cast.cardId)?.get<CardComponent>() ?: return@map offer
            val cardDef = context.cardRegistry.getCard(card.cardDefinitionId)?.withCastingCostsOf(context.state, cast.cardId) ?: return@map offer
            val maxX = SpellCosts.additionalCostMaxX(
                SpellCostEnumeration(context, cast.cardId), context.additionalCosts.owedAdditionalCosts(context.state, cast, cardDef),
                manaHasX = false, beside = CastCharacteristics.costsBesidePrintedX(cardDef, cast),
            ) ?: return@map offer
            offer.copy(hasXCost = true, maxAffordableX = maxX)
        }
    }

    // Stages of [enumerate], kept out of its body so it stays below HotSpot's 8000-byte limit for JIT
    // compilation (see MethodSizeTest).

    /** A hand spell's primary face with each way of paying for it already priced. */
    private class PrimaryFaceOffer(
        val state: GameState,
        val cardId: EntityId,
        val cardComponent: CardComponent,
        val canAfford: Boolean,
        val targetReqs: List<com.wingedsheep.sdk.scripting.targets.TargetRequirement>,
        val castPricing: CostCalculator.TargetPricedCost,
        val spellContext: SpellPaymentContext,
        val hasXCost: Boolean,
        val maxAffordableX: Int?,
        val costInfo: AdditionalCostData?,
        val hasConvoke: Boolean,
        val convokeCreatures: List<com.wingedsheep.engine.legalactions.ConvokeCreatureData>?,
        val hasDelve: Boolean,
        val delveCards: List<com.wingedsheep.engine.legalactions.DelveCardData>?,
        val minDelveNeeded: Int?,
        val manaCostString: String,
        val manaCostByTargetCount: Map<Int, String>?,
        val autoTapPreview: List<EntityId>?,
        val requiresDamageDistribution: Boolean,
        val totalDamageToDistribute: Int?,
        val minDamagePerTarget: Int?,
        val distributionUnit: String?,
        val distributionTargetGroup: Int?,
        val grantedAltOffers: List<GrantedAltOffer>,
        val selfAltCostResult: SelfAltCostResult?,
        val evokeCostResult: SelfAltCostResult?,
        val impendingCostResult: SelfAltCostResult?,
        val freeCastResult: SelfAltCostResult?,
        val freeCastPricing: CostCalculator.TargetPricedCost?,
        val orPayPaths: List<OrPayPath>,
        val blightOrPayCost: AdditionalCost.BlightOrPay?,
        val blightCreatures: List<EntityId>,
        val blightBasePricing: CostCalculator.TargetPricedCost,
        val blightPathInfo: OrPayPath?,
        val freeBlightPricing: CostCalculator.TargetPricedCost?,
    )

    /** One action per mode for choose-one spells, or a single modal action for the client to drive. */
    private fun emitModalCasts(
        context: EnumerationContext,
        face: PrimaryFaceOffer,
        modalEffect: ModalEffect,
        result: MutableList<LegalAction>,
    ) {
        val playerId = context.playerId
        val state = face.state
        val cardId = face.cardId
        val cardComponent = face.cardComponent
        val canAfford = face.canAfford
        val castPricing = face.castPricing
        val spellContext = face.spellContext
        val hasXCost = face.hasXCost
        val maxAffordableX = face.maxAffordableX
        val costInfo = face.costInfo
        val hasConvoke = face.hasConvoke
        val convokeCreatures = face.convokeCreatures
        val hasDelve = face.hasDelve
        val delveCards = face.delveCards
        val minDelveNeeded = face.minDelveNeeded
        val manaCostString = face.manaCostString
        val autoTapPreview = face.autoTapPreview
        val freeCastResult = face.freeCastResult
        val freeCastPricing = face.freeCastPricing
        val blightOrPayCost = face.blightOrPayCost
        val blightCreatures = face.blightCreatures
        val blightBasePricing = face.blightBasePricing
        val blightPathInfo = face.blightPathInfo
        val freeBlightPricing = face.freeBlightPricing
        val freeBlightCost = freeBlightPricing?.min
        val cachedSources = context.availableManaSources

        // Modal spells: choose-1 emits one LegalAction per mode so the opponent
        // sees which mode was picked on the stack. Choose-N emits a single
        // CastSpellModal action with a [ModalLegalEnumeration] payload and lets
        // the client drive the cast-time mode/target decision loop (rules 601.2b–c,
        // 700.2a). Choose-N cartesian enumeration would blow up for allowRepeat
        // (Escalate/Spree) and for wide target pools.
        // Build the cast variants we'll emit. For modal spells with
        // `chooseAllIfBlightPaid` + `BlightOrPay`, the pay path locks in the
        // printed `minChooseCount` (typically "choose one") while the blight
        // path forces choosing every mode — so the two paths surface as
        // separate legal actions with different mana cost / cost info.
        val modalVariants = buildList {
            if (canAfford) {
                val payChooseCount = if (modalEffect.chooseAllIfBlightPaid) {
                    modalEffect.minChooseCount
                } else {
                    modalEffect.chooseCount
                }
                add(
                    ModalCastVariant(
                        effect = modalEffect.copy(
                            chooseCount = payChooseCount,
                            minChooseCount = modalEffect.minChooseCount
                        ),
                        basePricing = castPricing,
                        additionalCostInfo = costInfo,
                        manaCostString = manaCostString,
                        autoTapPreview = autoTapPreview,
                        descriptionSuffix = ""
                    )
                )
            }
            if (modalEffect.chooseAllIfBlightPaid &&
                blightOrPayCost != null &&
                blightPathInfo != null
            ) {
                val all = modalEffect.modes.size
                add(
                    ModalCastVariant(
                        effect = modalEffect.copy(
                            chooseCount = all,
                            minChooseCount = all
                        ),
                        basePricing = blightBasePricing,
                        additionalCostInfo = blightPathInfo.costInfo,
                        manaCostString = blightPathInfo.manaCostString,
                        autoTapPreview = blightPathInfo.autoTapPreview,
                        descriptionSuffix = " (Blight ${blightOrPayCost.blightAmount})"
                    )
                )
            }
            // Free cast (Omniscience, Weftwalking, …) of a modal spell: the same mode
            // choice as the paid cast (CR 700.2a — modes are still chosen), with only the
            // mana cost waived. Per-mode and escalate mana are additional costs and still
            // owed, which [computeModeEnumeration] adds on top of [freeCastPricing].
            if (freeCastResult != null && freeCastPricing != null) {
                val payChooseCount = if (modalEffect.chooseAllIfBlightPaid) {
                    modalEffect.minChooseCount
                } else {
                    modalEffect.chooseCount
                }
                add(
                    ModalCastVariant(
                        effect = modalEffect.copy(
                            chooseCount = payChooseCount,
                            minChooseCount = modalEffect.minChooseCount
                        ),
                        basePricing = freeCastPricing,
                        additionalCostInfo = freeCastResult.additionalCostInfo,
                        manaCostString = freeCastResult.manaCostString,
                        autoTapPreview = freeCastResult.autoTapPreview,
                        descriptionSuffix = " (Free)",
                        free = true
                    )
                )
            }
            // Blight is an additional cost, so it stays payable on a free cast and still
            // unlocks every mode (Pyrrhic Strike under Omniscience): priced at the blight
            // leg's own free cost.
            if (freeBlightPricing != null && freeBlightCost != null && modalEffect.chooseAllIfBlightPaid && blightOrPayCost != null) {
                val all = modalEffect.modes.size
                add(
                    ModalCastVariant(
                        effect = modalEffect.copy(chooseCount = all, minChooseCount = all),
                        basePricing = freeBlightPricing,
                        additionalCostInfo = AdditionalCostData(
                            description = "creature to blight",
                            costType = "Blight",
                            validBlightTargets = blightCreatures,
                            blightAmount = blightOrPayCost.blightAmount
                        ),
                        manaCostString = freeBlightCost.toString().ifEmpty { "{0}" },
                        autoTapPreview = if (context.skipAutoTapPreview) null else if (freeBlightCost.isEmpty()) emptyList() else
                            context.manaSolver.solve(state, playerId, freeBlightCost, spellContext = spellContext, precomputedSources = cachedSources)
                                ?.sources?.map { it.entityId },
                        descriptionSuffix = " (Free, Blight ${blightOrPayCost.blightAmount})",
                        free = true
                    )
                )
            }
        }

        for (variant in modalVariants) {
        val variantEffect = variant.effect
        val modeEnumerations = variantEffect.modes.mapIndexed { modeIndex, mode ->
            computeModeEnumeration(
                context = context,
                cardId = cardId,
                playerId = playerId,
                modeIndex = modeIndex,
                mode = mode,
                basePricing = variant.basePricing,
                cardLevelAdditionalCostInfo = variant.additionalCostInfo,
                baseAutoTapPreview = variant.autoTapPreview,
                spellContext = spellContext,
                cachedSources = cachedSources,
                priceModeByTargets = variantEffect.chooseCount == 1,
            )
        }

        if (variantEffect.chooseCount == 1) {
            for (modeEnum in modeEnumerations) {
                if (!modeEnum.available) continue

                val modeIndex = modeEnum.modeIndex
                val mode = modeEnum.mode
                val modeTargetReqs = mode.targetRequirements
                val modeTargetInfos = modeEnum.targetInfos

                if (modeTargetReqs.isNotEmpty()) {
                    val firstReq = modeTargetReqs.first()
                    val firstInfo = modeTargetInfos.first()

                    // Check for auto-select (single player target, single valid choice)
                    val canAutoSelect = modeTargetReqs.size == 1 &&
                        TargetEnumerationUtils.shouldAutoSelectPlayerTarget(firstReq, firstInfo.validTargets)

                    if (canAutoSelect) {
                        val autoTarget = ChosenTarget.Player(firstInfo.validTargets.first())
                        result.add(LegalAction(
                            actionType = "CastSpellMode",
                            description = mode.description + variant.descriptionSuffix,
                            action = CastSpell(
                                playerId,
                                cardId,
                                targets = listOf(autoTarget),
                                chosenModes = listOf(modeIndex),
                                modeTargetsOrdered = listOf(listOf(autoTarget)),
                                useWithoutPayingManaCost = variant.free
                            ),
                            hasXCost = hasXCost && !variant.free,
                            maxAffordableX = if (variant.free) null else maxAffordableX,
                            additionalCostInfo = modeEnum.additionalCostInfo,
                            hasConvoke = hasConvoke && !variant.free,
                            convokeCreatures = if (variant.free) null else convokeCreatures,
                            hasDelve = hasDelve && !variant.free,
                            delveCards = if (variant.free) null else delveCards,
                            minDelveNeeded = if (variant.free) null else minDelveNeeded,
                            manaCostString = modeEnum.manaCostString,
                            manaCostByTargetCount = modeEnum.manaCostByTargetCount,
                            autoTapPreview = modeEnum.autoTapPreview
                        ))
                    } else {
                        result.add(LegalAction(
                            actionType = "CastSpellMode",
                            description = mode.description + variant.descriptionSuffix,
                            action = CastSpell(playerId, cardId, chosenModes = listOf(modeIndex), useWithoutPayingManaCost = variant.free),
                            validTargets = firstInfo.validTargets,
                            requiresTargets = true,
                            targetCount = firstInfo.maxTargets,
                            minTargets = firstInfo.minTargets,
                            targetDescription = firstInfo.description,
                            targetRequirements = modeTargetInfos.surfacedRequirements(),
                            xConstrainsTargetManaValue = firstInfo.xConstrainsManaValue,
                            xConstrainsTargetManaValueExactly = firstInfo.xConstrainsManaValueExactly,
                            xConstrainsTargetPower = firstInfo.xConstrainsPower,
                            xConstrainsTargetPowerAtMost = firstInfo.xConstrainsPowerAtMost,
                            xConstrainsTargetCount = firstInfo.xConstrainsCount,
                            xConstrainsTargetCountExactly = firstInfo.xConstrainsCountExactly,
                            hasXCost = hasXCost && !variant.free,
                            maxAffordableX = if (variant.free) null else maxAffordableX,
                            additionalCostInfo = modeEnum.additionalCostInfo,
                            hasConvoke = hasConvoke && !variant.free,
                            convokeCreatures = if (variant.free) null else convokeCreatures,
                            hasDelve = hasDelve && !variant.free,
                            delveCards = if (variant.free) null else delveCards,
                            minDelveNeeded = if (variant.free) null else minDelveNeeded,
                            manaCostString = modeEnum.manaCostString,
                            manaCostByTargetCount = modeEnum.manaCostByTargetCount,
                            autoTapPreview = modeEnum.autoTapPreview
                        ))
                    }
                } else {
                    // Mode has no targets
                    result.add(LegalAction(
                        actionType = "CastSpellMode",
                        description = mode.description + variant.descriptionSuffix,
                        action = CastSpell(playerId, cardId, chosenModes = listOf(modeIndex), useWithoutPayingManaCost = variant.free),
                        hasXCost = hasXCost && !variant.free,
                        maxAffordableX = if (variant.free) null else maxAffordableX,
                        additionalCostInfo = modeEnum.additionalCostInfo,
                        hasConvoke = hasConvoke && !variant.free,
                        convokeCreatures = if (variant.free) null else convokeCreatures,
                        hasDelve = hasDelve && !variant.free,
                        delveCards = if (variant.free) null else delveCards,
                        minDelveNeeded = if (variant.free) null else minDelveNeeded,
                        manaCostString = modeEnum.manaCostString,
                        autoTapPreview = modeEnum.autoTapPreview
                    ))
                }
            }
        } else {
            // Choose-N (> 1): emit a single LegalAction carrying the per-mode
            // enumeration. The client drives cast-time mode + target selection.
            val enumerationModes = modeEnumerations.map { modeEnum ->
                ModalEnumerationMode(
                    index = modeEnum.modeIndex,
                    description = modeEnum.mode.description,
                    available = modeEnum.available,
                    additionalManaCost = modeEnum.mode.additionalManaCost,
                    additionalCostInfo = modeEnum.additionalCostInfo,
                    targetRequirements = modeEnum.targetInfos
                )
            }
            val unavailableIndices = enumerationModes
                .filterNot { it.available }
                .map { it.index }

            // Escalate with a non-mana cost (CR 702.120a): the caster can only reach as
            // many modes as they can pay for — three modes on Collective Brutality wants
            // two cards in hand to discard. Cap the offered maximum the same way the mana
            // escalate is capped by [canPayModeSelection], and hand the client the cost
            // data so it can prompt for one extra mode's payment per mode chosen.
            val escalatePayability = EscalateCosts.payability(
                state, playerId, cardId, variantEffect, context.costUtils, context.predicateEvaluator
            )
            // What the *undeclared* cast can actually reach: a cast-time count gated on a
            // declaration that wasn't made ("...choose both instead" with no teamwork)
            // yields 1..1 here, which is what the handler will enforce on the submit.
            val plainCounts = effectiveModalChooseCounts(
                context, variantEffect, cardId, playerId, declaredCostSlot = null
            )
            val effectiveChooseCount = if (escalatePayability == null) plainCounts.last
                else minOf(plainCounts.last, 1 + escalatePayability.maxExtraModes)
            val effectiveMinChooseCount = minOf(plainCounts.first, effectiveChooseCount)

            // A mode with no legal target can't be chosen (CR 700.2a), so the cast is only
            // offerable when enough modes are available to satisfy the floor. `allowRepeat`
            // is exempt: one available mode can legally fill every pick (CR 700.2d).
            val availableModeCount = enumerationModes.count { it.available }
            val requiredModeCount = if (variantEffect.allowRepeat) 1 else effectiveMinChooseCount
            if (availableModeCount >= requiredModeCount && availableModeCount > 0) {
                result.add(LegalAction(
                    actionType = "CastSpellModal",
                    description = "Cast ${cardComponent.name}${variant.descriptionSuffix}",
                    action = CastSpell(playerId, cardId, useWithoutPayingManaCost = variant.free),
                    hasXCost = hasXCost && !variant.free,
                    maxAffordableX = if (variant.free) null else maxAffordableX,
                    additionalCostInfo = variant.additionalCostInfo,
                    hasConvoke = hasConvoke && !variant.free,
                    convokeCreatures = if (variant.free) null else convokeCreatures,
                    hasDelve = hasDelve && !variant.free,
                    delveCards = if (variant.free) null else delveCards,
                    minDelveNeeded = if (variant.free) null else minDelveNeeded,
                    manaCostString = variant.manaCostString,
                    autoTapPreview = variant.autoTapPreview,
                    modalEnumeration = ModalLegalEnumeration(
                        chooseCount = effectiveChooseCount,
                        minChooseCount = effectiveMinChooseCount,
                        allowRepeat = variantEffect.allowRepeat,
                        additionalManaCostPerExtraMode = variantEffect.additionalManaCostPerExtraMode,
                        additionalCostPerExtraMode = escalatePayability?.costData,
                        modes = enumerationModes,
                        unavailableIndices = unavailableIndices
                    )
                ))
            }
        }
        }
    }

    /** One action per way of paying for a spell with targets, when all of them can be met. */
    private fun emitTargetedCasts(
        context: EnumerationContext,
        face: PrimaryFaceOffer,
        result: MutableList<LegalAction>,
    ) {
        val playerId = context.playerId
        val state = face.state
        val cardId = face.cardId
        val cardComponent = face.cardComponent
        val canAfford = face.canAfford
        val targetReqs = face.targetReqs
        val hasXCost = face.hasXCost
        val maxAffordableX = face.maxAffordableX
        val costInfo = face.costInfo
        val hasConvoke = face.hasConvoke
        val convokeCreatures = face.convokeCreatures
        val hasDelve = face.hasDelve
        val delveCards = face.delveCards
        val minDelveNeeded = face.minDelveNeeded
        val manaCostString = face.manaCostString
        val manaCostByTargetCount = face.manaCostByTargetCount
        val autoTapPreview = face.autoTapPreview
        val requiresDamageDistribution = face.requiresDamageDistribution
        val totalDamageToDistribute = face.totalDamageToDistribute
        val minDamagePerTarget = face.minDamagePerTarget
        val distributionUnit = face.distributionUnit
        val distributionTargetGroup = face.distributionTargetGroup
        val grantedAltOffers = face.grantedAltOffers
        val selfAltCostResult = face.selfAltCostResult
        val evokeCostResult = face.evokeCostResult
        val impendingCostResult = face.impendingCostResult
        val freeCastResult = face.freeCastResult
        val orPayPaths = face.orPayPaths

        // Spell requires targets - find valid targets for all requirements
        val targetReqInfos = context.targetUtils.buildSpellTargetInfos(state, playerId, targetReqs, cardId)

        // Check if all requirements can be satisfied
        val allRequirementsSatisfied = context.targetUtils.allRequirementsSatisfied(targetReqInfos)

        val firstReq = targetReqs.first()
        val firstReqInfo = targetReqInfos.first()

        // Only add the action if all requirements can be satisfied
        if (allRequirementsSatisfied) {
            // Check if we can auto-select player targets (single target, single valid choice)
            val canAutoSelect = targetReqs.size == 1 &&
                TargetEnumerationUtils.shouldAutoSelectPlayerTarget(firstReq, firstReqInfo.validTargets)

            if (canAutoSelect) {
                // Auto-select the single valid player target
                val autoSelectedTarget = ChosenTarget.Player(firstReqInfo.validTargets.first())
                if (canAfford) {
                    result.add(LegalAction(
                        actionType = "CastSpell",
                        description = "Cast ${cardComponent.name}",
                        action = CastSpell(playerId, cardId, targets = listOf(autoSelectedTarget)),
                        hasXCost = hasXCost,
                        maxAffordableX = maxAffordableX,
                        additionalCostInfo = costInfo,
                        hasConvoke = hasConvoke,
                        convokeCreatures = convokeCreatures,
                        hasDelve = hasDelve,
                        delveCards = delveCards,
                        minDelveNeeded = minDelveNeeded,
                        manaCostString = manaCostString,
                        manaCostByTargetCount = manaCostByTargetCount,
                        requiresDamageDistribution = requiresDamageDistribution,
                        totalDamageToDistribute = totalDamageToDistribute,
                        minDamagePerTarget = minDamagePerTarget,
                        distributionUnit = distributionUnit,
                        distributionTargetGroup = distributionTargetGroup,
                        autoTapPreview = autoTapPreview
                    ))
                }
                for (offer in grantedAltOffers) {
                    result.add(LegalAction(
                        actionType = "CastWithAlternativeCost",
                        description = "Cast ${cardComponent.name} (${offer.label})",
                        action = CastSpell(playerId, cardId, targets = listOf(autoSelectedTarget), useAlternativeCost = true, alternativeCostType = AlternativeCostType.GRANTED, alternativeCostSource = offer.sourceId),
                        manaCostString = offer.cost.manaCostString,
                        manaCostByTargetCount = offer.cost.manaCostByTargetCount,
                        additionalCostInfo = offer.cost.additionalCostInfo,
                        requiresDamageDistribution = requiresDamageDistribution,
                        totalDamageToDistribute = totalDamageToDistribute,
                        minDamagePerTarget = minDamagePerTarget,
                        distributionUnit = distributionUnit,
                        distributionTargetGroup = distributionTargetGroup,
                        autoTapPreview = offer.cost.autoTapPreview
                    ))
                }
                if (selfAltCostResult != null) {
                    result.add(LegalAction(
                        actionType = "CastWithAlternativeCost",
                        description = "Cast ${cardComponent.name} (${selfAltCostResult.label})",
                        action = CastSpell(playerId, cardId, targets = listOf(autoSelectedTarget), useAlternativeCost = true, alternativeCostType = AlternativeCostType.SELF_ALTERNATIVE),
                        manaCostString = selfAltCostResult.manaCostString,
                        manaCostByTargetCount = selfAltCostResult.manaCostByTargetCount,
                        additionalCostInfo = selfAltCostResult.additionalCostInfo,
                        requiresDamageDistribution = requiresDamageDistribution,
                        totalDamageToDistribute = totalDamageToDistribute,
                        minDamagePerTarget = minDamagePerTarget,
                        distributionUnit = distributionUnit,
                        distributionTargetGroup = distributionTargetGroup,
                        autoTapPreview = selfAltCostResult.autoTapPreview
                    ))
                }
                if (evokeCostResult != null) {
                    result.add(LegalAction(
                        actionType = "CastWithAlternativeCost",
                        description = "Evoke ${cardComponent.name} (${evokeCostResult.label})",
                        action = CastSpell(playerId, cardId, targets = listOf(autoSelectedTarget), useAlternativeCost = true, alternativeCostType = AlternativeCostType.EVOKE),
                        manaCostString = evokeCostResult.manaCostString,
                        manaCostByTargetCount = evokeCostResult.manaCostByTargetCount,
                        additionalCostInfo = evokeCostResult.additionalCostInfo,
                        autoTapPreview = evokeCostResult.autoTapPreview
                    ))
                }
                if (impendingCostResult != null) {
                    result.add(LegalAction(
                        actionType = "CastWithAlternativeCost",
                        description = "Impending ${cardComponent.name} (${impendingCostResult.manaCostString})",
                        action = CastSpell(playerId, cardId, targets = listOf(autoSelectedTarget), useAlternativeCost = true, alternativeCostType = AlternativeCostType.IMPENDING),
                        manaCostString = impendingCostResult.manaCostString,
                        manaCostByTargetCount = impendingCostResult.manaCostByTargetCount,
                        autoTapPreview = impendingCostResult.autoTapPreview
                    ))
                }
                if (freeCastResult != null) {
                    result.add(LegalAction(
                        actionType = "CastWithoutPayingManaCost",
                        description = "Cast ${cardComponent.name} (Free)",
                        action = CastSpell(playerId, cardId, targets = listOf(autoSelectedTarget), useWithoutPayingManaCost = true),
                        manaCostString = freeCastResult.manaCostString,
                        additionalCostInfo = freeCastResult.additionalCostInfo,
                        requiresDamageDistribution = requiresDamageDistribution,
                        totalDamageToDistribute = totalDamageToDistribute,
                        minDamagePerTarget = minDamagePerTarget,
                        distributionUnit = distributionUnit,
                        distributionTargetGroup = distributionTargetGroup,
                        autoTapPreview = freeCastResult.autoTapPreview
                    ))
                }
                for (path in orPayPaths) {
                    result.add(LegalAction(
                        actionType = if (path.free) "CastWithoutPayingManaCost" else "CastSpell",
                        description = "Cast ${cardComponent.name} (${path.label})",
                        action = CastSpell(playerId, cardId, targets = listOf(autoSelectedTarget), useWithoutPayingManaCost = path.free),
                        additionalCostInfo = path.costInfo,
                        manaCostString = path.manaCostString,
                        manaCostByTargetCount = path.manaCostByTargetCount,
                        requiresDamageDistribution = requiresDamageDistribution,
                        totalDamageToDistribute = totalDamageToDistribute,
                        minDamagePerTarget = minDamagePerTarget,
                        distributionUnit = distributionUnit,
                        distributionTargetGroup = distributionTargetGroup,
                        autoTapPreview = path.autoTapPreview
                    ))
                }
            } else {
                if (canAfford) {
                    result.add(LegalAction(
                        actionType = "CastSpell",
                        description = "Cast ${cardComponent.name}",
                        action = CastSpell(playerId, cardId),
                        validTargets = firstReqInfo.validTargets,
                        requiresTargets = true,
                        targetCount = firstReqInfo.maxTargets,
                        minTargets = firstReqInfo.minTargets,
                        targetDescription = firstReqInfo.description,
                        targetRequirements = targetReqInfos.surfacedRequirements(),
                        xConstrainsTargetManaValue = firstReqInfo.xConstrainsManaValue,
                        xConstrainsTargetManaValueExactly = firstReqInfo.xConstrainsManaValueExactly,
                        xConstrainsTargetPower = firstReqInfo.xConstrainsPower,
                        xConstrainsTargetPowerAtMost = firstReqInfo.xConstrainsPowerAtMost,
                        xConstrainsTargetCount = firstReqInfo.xConstrainsCount,
                        xConstrainsTargetCountExactly = firstReqInfo.xConstrainsCountExactly,
                        hasXCost = hasXCost,
                        maxAffordableX = maxAffordableX,
                        additionalCostInfo = costInfo,
                        hasConvoke = hasConvoke,
                        convokeCreatures = convokeCreatures,
                        hasDelve = hasDelve,
                        delveCards = delveCards,
                        minDelveNeeded = minDelveNeeded,
                        manaCostString = manaCostString,
                        manaCostByTargetCount = manaCostByTargetCount,
                        requiresDamageDistribution = requiresDamageDistribution,
                        totalDamageToDistribute = totalDamageToDistribute,
                        minDamagePerTarget = minDamagePerTarget,
                        distributionUnit = distributionUnit,
                        distributionTargetGroup = distributionTargetGroup,
                        autoTapPreview = autoTapPreview
                    ))
                }
                for (offer in grantedAltOffers) {
                    result.add(LegalAction(
                        actionType = "CastWithAlternativeCost",
                        description = "Cast ${cardComponent.name} (${offer.label})",
                        action = CastSpell(playerId, cardId, useAlternativeCost = true, alternativeCostType = AlternativeCostType.GRANTED, alternativeCostSource = offer.sourceId),
                        validTargets = firstReqInfo.validTargets,
                        requiresTargets = true,
                        targetCount = firstReqInfo.maxTargets,
                        minTargets = firstReqInfo.minTargets,
                        targetDescription = firstReqInfo.description,
                        targetRequirements = targetReqInfos.surfacedRequirements(),
                        xConstrainsTargetManaValue = firstReqInfo.xConstrainsManaValue,
                        xConstrainsTargetManaValueExactly = firstReqInfo.xConstrainsManaValueExactly,
                        xConstrainsTargetPower = firstReqInfo.xConstrainsPower,
                        xConstrainsTargetPowerAtMost = firstReqInfo.xConstrainsPowerAtMost,
                        xConstrainsTargetCount = firstReqInfo.xConstrainsCount,
                        xConstrainsTargetCountExactly = firstReqInfo.xConstrainsCountExactly,
                        manaCostString = offer.cost.manaCostString,
                        manaCostByTargetCount = offer.cost.manaCostByTargetCount,
                        additionalCostInfo = offer.cost.additionalCostInfo,
                        requiresDamageDistribution = requiresDamageDistribution,
                        totalDamageToDistribute = totalDamageToDistribute,
                        minDamagePerTarget = minDamagePerTarget,
                        distributionUnit = distributionUnit,
                        distributionTargetGroup = distributionTargetGroup,
                        autoTapPreview = offer.cost.autoTapPreview
                    ))
                }
                if (selfAltCostResult != null) {
                    result.add(LegalAction(
                        actionType = "CastWithAlternativeCost",
                        description = "Cast ${cardComponent.name} (${selfAltCostResult.label})",
                        action = CastSpell(playerId, cardId, useAlternativeCost = true, alternativeCostType = AlternativeCostType.SELF_ALTERNATIVE),
                        validTargets = firstReqInfo.validTargets,
                        requiresTargets = true,
                        targetCount = firstReqInfo.maxTargets,
                        minTargets = firstReqInfo.minTargets,
                        targetDescription = firstReqInfo.description,
                        targetRequirements = targetReqInfos.surfacedRequirements(),
                        xConstrainsTargetManaValue = firstReqInfo.xConstrainsManaValue,
                        xConstrainsTargetManaValueExactly = firstReqInfo.xConstrainsManaValueExactly,
                        xConstrainsTargetPower = firstReqInfo.xConstrainsPower,
                        xConstrainsTargetPowerAtMost = firstReqInfo.xConstrainsPowerAtMost,
                        xConstrainsTargetCount = firstReqInfo.xConstrainsCount,
                        xConstrainsTargetCountExactly = firstReqInfo.xConstrainsCountExactly,
                        manaCostString = selfAltCostResult.manaCostString,
                        manaCostByTargetCount = selfAltCostResult.manaCostByTargetCount,
                        additionalCostInfo = selfAltCostResult.additionalCostInfo,
                        requiresDamageDistribution = requiresDamageDistribution,
                        totalDamageToDistribute = totalDamageToDistribute,
                        minDamagePerTarget = minDamagePerTarget,
                        distributionUnit = distributionUnit,
                        distributionTargetGroup = distributionTargetGroup,
                        autoTapPreview = selfAltCostResult.autoTapPreview
                    ))
                }
                if (evokeCostResult != null) {
                    result.add(LegalAction(
                        actionType = "CastWithAlternativeCost",
                        description = "Evoke ${cardComponent.name} (${evokeCostResult.label})",
                        action = CastSpell(playerId, cardId, useAlternativeCost = true, alternativeCostType = AlternativeCostType.EVOKE),
                        validTargets = firstReqInfo.validTargets,
                        requiresTargets = true,
                        targetCount = firstReqInfo.maxTargets,
                        minTargets = firstReqInfo.minTargets,
                        targetDescription = firstReqInfo.description,
                        targetRequirements = targetReqInfos.surfacedRequirements(),
                        xConstrainsTargetManaValue = firstReqInfo.xConstrainsManaValue,
                        xConstrainsTargetManaValueExactly = firstReqInfo.xConstrainsManaValueExactly,
                        xConstrainsTargetPower = firstReqInfo.xConstrainsPower,
                        xConstrainsTargetPowerAtMost = firstReqInfo.xConstrainsPowerAtMost,
                        xConstrainsTargetCount = firstReqInfo.xConstrainsCount,
                        xConstrainsTargetCountExactly = firstReqInfo.xConstrainsCountExactly,
                        manaCostString = evokeCostResult.manaCostString,
                        manaCostByTargetCount = evokeCostResult.manaCostByTargetCount,
                        additionalCostInfo = evokeCostResult.additionalCostInfo,
                        autoTapPreview = evokeCostResult.autoTapPreview
                    ))
                }
                if (impendingCostResult != null) {
                    result.add(LegalAction(
                        actionType = "CastWithAlternativeCost",
                        description = "Impending ${cardComponent.name} (${impendingCostResult.manaCostString})",
                        action = CastSpell(playerId, cardId, useAlternativeCost = true, alternativeCostType = AlternativeCostType.IMPENDING),
                        validTargets = firstReqInfo.validTargets,
                        requiresTargets = true,
                        targetCount = firstReqInfo.maxTargets,
                        minTargets = firstReqInfo.minTargets,
                        targetDescription = firstReqInfo.description,
                        targetRequirements = targetReqInfos.surfacedRequirements(),
                        xConstrainsTargetManaValue = firstReqInfo.xConstrainsManaValue,
                        xConstrainsTargetManaValueExactly = firstReqInfo.xConstrainsManaValueExactly,
                        xConstrainsTargetPower = firstReqInfo.xConstrainsPower,
                        xConstrainsTargetPowerAtMost = firstReqInfo.xConstrainsPowerAtMost,
                        xConstrainsTargetCount = firstReqInfo.xConstrainsCount,
                        xConstrainsTargetCountExactly = firstReqInfo.xConstrainsCountExactly,
                        manaCostString = impendingCostResult.manaCostString,
                        manaCostByTargetCount = impendingCostResult.manaCostByTargetCount,
                        autoTapPreview = impendingCostResult.autoTapPreview
                    ))
                }
                if (freeCastResult != null) {
                    result.add(LegalAction(
                        actionType = "CastWithoutPayingManaCost",
                        description = "Cast ${cardComponent.name} (Free)",
                        action = CastSpell(playerId, cardId, useWithoutPayingManaCost = true),
                        validTargets = firstReqInfo.validTargets,
                        requiresTargets = true,
                        targetCount = firstReqInfo.maxTargets,
                        minTargets = firstReqInfo.minTargets,
                        targetDescription = firstReqInfo.description,
                        targetRequirements = targetReqInfos.surfacedRequirements(),
                        xConstrainsTargetManaValue = firstReqInfo.xConstrainsManaValue,
                        xConstrainsTargetManaValueExactly = firstReqInfo.xConstrainsManaValueExactly,
                        xConstrainsTargetPower = firstReqInfo.xConstrainsPower,
                        xConstrainsTargetPowerAtMost = firstReqInfo.xConstrainsPowerAtMost,
                        xConstrainsTargetCount = firstReqInfo.xConstrainsCount,
                        xConstrainsTargetCountExactly = firstReqInfo.xConstrainsCountExactly,
                        manaCostString = freeCastResult.manaCostString,
                        additionalCostInfo = freeCastResult.additionalCostInfo,
                        requiresDamageDistribution = requiresDamageDistribution,
                        totalDamageToDistribute = totalDamageToDistribute,
                        minDamagePerTarget = minDamagePerTarget,
                        distributionUnit = distributionUnit,
                        distributionTargetGroup = distributionTargetGroup,
                        autoTapPreview = freeCastResult.autoTapPreview
                    ))
                }
                for (path in orPayPaths) {
                    result.add(LegalAction(
                        actionType = if (path.free) "CastWithoutPayingManaCost" else "CastSpell",
                        description = "Cast ${cardComponent.name} (${path.label})",
                        action = CastSpell(playerId, cardId, useWithoutPayingManaCost = path.free),
                        validTargets = firstReqInfo.validTargets,
                        requiresTargets = true,
                        targetCount = firstReqInfo.maxTargets,
                        minTargets = firstReqInfo.minTargets,
                        targetDescription = firstReqInfo.description,
                        targetRequirements = targetReqInfos.surfacedRequirements(),
                        xConstrainsTargetManaValue = firstReqInfo.xConstrainsManaValue,
                        xConstrainsTargetManaValueExactly = firstReqInfo.xConstrainsManaValueExactly,
                        xConstrainsTargetPower = firstReqInfo.xConstrainsPower,
                        xConstrainsTargetPowerAtMost = firstReqInfo.xConstrainsPowerAtMost,
                        xConstrainsTargetCount = firstReqInfo.xConstrainsCount,
                        xConstrainsTargetCountExactly = firstReqInfo.xConstrainsCountExactly,
                        additionalCostInfo = path.costInfo,
                        manaCostString = path.manaCostString,
                        manaCostByTargetCount = path.manaCostByTargetCount,
                        requiresDamageDistribution = requiresDamageDistribution,
                        totalDamageToDistribute = totalDamageToDistribute,
                        minDamagePerTarget = minDamagePerTarget,
                        distributionUnit = distributionUnit,
                        distributionTargetGroup = distributionTargetGroup,
                        autoTapPreview = path.autoTapPreview
                    ))
                }
            }
        }
    }

    /** One action per way of paying for a spell without targets. */
    private fun emitUntargetedCasts(
        context: EnumerationContext,
        face: PrimaryFaceOffer,
        result: MutableList<LegalAction>,
    ) {
        val playerId = context.playerId
        val cardId = face.cardId
        val cardComponent = face.cardComponent
        val canAfford = face.canAfford
        val hasXCost = face.hasXCost
        val maxAffordableX = face.maxAffordableX
        val costInfo = face.costInfo
        val hasConvoke = face.hasConvoke
        val convokeCreatures = face.convokeCreatures
        val hasDelve = face.hasDelve
        val delveCards = face.delveCards
        val minDelveNeeded = face.minDelveNeeded
        val manaCostString = face.manaCostString
        val autoTapPreview = face.autoTapPreview
        val grantedAltOffers = face.grantedAltOffers
        val selfAltCostResult = face.selfAltCostResult
        val evokeCostResult = face.evokeCostResult
        val impendingCostResult = face.impendingCostResult
        val freeCastResult = face.freeCastResult
        val orPayPaths = face.orPayPaths

        // No targets required
        if (canAfford) {
            result.add(LegalAction(
                actionType = "CastSpell",
                description = "Cast ${cardComponent.name}",
                action = CastSpell(playerId, cardId),
                hasXCost = hasXCost,
                maxAffordableX = maxAffordableX,
                additionalCostInfo = costInfo,
                hasConvoke = hasConvoke,
                convokeCreatures = convokeCreatures,
                hasDelve = hasDelve,
                delveCards = delveCards,
                minDelveNeeded = minDelveNeeded,
                manaCostString = manaCostString,
                autoTapPreview = autoTapPreview
            ))
        }
        for (offer in grantedAltOffers) {
            result.add(LegalAction(
                actionType = "CastWithAlternativeCost",
                description = "Cast ${cardComponent.name} (${offer.label})",
                action = CastSpell(playerId, cardId, useAlternativeCost = true, alternativeCostType = AlternativeCostType.GRANTED, alternativeCostSource = offer.sourceId),
                manaCostString = offer.cost.manaCostString,
                manaCostByTargetCount = offer.cost.manaCostByTargetCount,
                additionalCostInfo = offer.cost.additionalCostInfo,
                autoTapPreview = offer.cost.autoTapPreview
            ))
        }
        if (selfAltCostResult != null) {
            result.add(LegalAction(
                actionType = "CastWithAlternativeCost",
                description = "Cast ${cardComponent.name} (${selfAltCostResult.label})",
                action = CastSpell(playerId, cardId, useAlternativeCost = true, alternativeCostType = AlternativeCostType.SELF_ALTERNATIVE),
                manaCostString = selfAltCostResult.manaCostString,
                manaCostByTargetCount = selfAltCostResult.manaCostByTargetCount,
                additionalCostInfo = selfAltCostResult.additionalCostInfo,
                autoTapPreview = selfAltCostResult.autoTapPreview
            ))
        }
        if (evokeCostResult != null) {
            result.add(LegalAction(
                actionType = "CastWithAlternativeCost",
                description = "Evoke ${cardComponent.name} (${evokeCostResult.label})",
                action = CastSpell(playerId, cardId, useAlternativeCost = true, alternativeCostType = AlternativeCostType.EVOKE),
                manaCostString = evokeCostResult.manaCostString,
                manaCostByTargetCount = evokeCostResult.manaCostByTargetCount,
                additionalCostInfo = evokeCostResult.additionalCostInfo,
                autoTapPreview = evokeCostResult.autoTapPreview
            ))
        }
        if (impendingCostResult != null) {
            result.add(LegalAction(
                actionType = "CastWithAlternativeCost",
                description = "Impending ${cardComponent.name} (${impendingCostResult.manaCostString})",
                action = CastSpell(playerId, cardId, useAlternativeCost = true, alternativeCostType = AlternativeCostType.IMPENDING),
                manaCostString = impendingCostResult.manaCostString,
                manaCostByTargetCount = impendingCostResult.manaCostByTargetCount,
                autoTapPreview = impendingCostResult.autoTapPreview
            ))
        }
        if (freeCastResult != null) {
            result.add(LegalAction(
                actionType = "CastWithoutPayingManaCost",
                description = "Cast ${cardComponent.name} (Free)",
                action = CastSpell(playerId, cardId, useWithoutPayingManaCost = true),
                manaCostString = freeCastResult.manaCostString,
                additionalCostInfo = freeCastResult.additionalCostInfo,
                autoTapPreview = freeCastResult.autoTapPreview
            ))
        }
        for (path in orPayPaths) {
            result.add(LegalAction(
                actionType = if (path.free) "CastWithoutPayingManaCost" else "CastSpell",
                description = "Cast ${cardComponent.name} (${path.label})",
                action = CastSpell(playerId, cardId, useWithoutPayingManaCost = path.free),
                additionalCostInfo = path.costInfo,
                manaCostString = path.manaCostString,
                manaCostByTargetCount = path.manaCostByTargetCount,
                autoTapPreview = path.autoTapPreview
            ))
        }
    }

    /** Each castable half of a split card, plus the fused cast when it has fuse. */
    private fun offerSplitFaces(
        context: EnumerationContext,
        cardId: EntityId,
        cardDef: CardDefinition,
        result: MutableList<LegalAction>,
    ) {
        cardDef.cardFaces.forEachIndexed { faceIndex, face ->
            // An aftermath half can't be cast from hand (CR 702.127a) — it is offered from
            // the graveyard by CastFromZoneEnumerator instead.
            if (AftermathCasts.isAftermath(face)) return@forEachIndexed
            SplitFaceCastOffers.offer(context, cardId, cardDef, faceIndex, face, result)
            // A free-cast source judges the half being cast, not the card (CR 709.3a).
            if (context.freeCastPermissionFor(cardId, castAs = context.costCalculator.faceCharacteristics(cardDef, face))) {
                SplitFaceCastOffers.offer(context, cardId, cardDef, faceIndex, face, result,
                    descriptionSuffix = " without paying its mana cost", useWithoutPayingManaCost = true)
            }
        }
        if (com.wingedsheep.engine.mechanics.SplitSpellCasts.hasFuse(cardDef)) {
            val fused = com.wingedsheep.engine.mechanics.SplitSpellCasts.fusedDefinition(cardDef)
            val face = cardDef.cardFaces.first().copy(name = cardDef.name,
                manaCost = fused.manaCost, typeLine = fused.typeLine, script = fused.script,
                keywords = fused.keywords, oracleText = fused.oracleText)
            SplitFaceCastOffers.offer(context, cardId, fused, null, face, result,
                descriptionSuffix = " (fused)", castFused = true)
            // Judge the free-cast source's filter against the fused spell, as the validator does.
            if (context.costCalculator.hasFreeCastPermission(context.state, context.playerId, fused, com.wingedsheep.sdk.core.Zone.HAND)) {
                SplitFaceCastOffers.offer(context, cardId, fused, null, face, result,
                    descriptionSuffix = " (fused) without paying its mana cost", castFused = true,
                    useWithoutPayingManaCost = true)
            }
        }
    }

    /** Cleave, overload and awaken each change the set of targets and get their own cast offers. */
    private fun canAffordRetargetedAlternative(
        context: EnumerationContext,
        state: GameState,
        cardDef: CardDefinition,
        cardId: EntityId,
    ): Boolean {
        val playerId = context.playerId
        val cachedSources = context.availableManaSources
        // Check cleave cost (CR 702.148 — alternative cost from the Cleave keyword). Emitted as
        // its own legal action below since paying it swaps in the brackets-removed target set.
        val cleaveAbility = cardDef.keywordAbilities.filterIsInstance<KeywordAbility.Cleave>().firstOrNull()
        val canAffordCleave = if (cleaveAbility != null) {
            val cleaveMana = context.costCalculator.priceByTargets(
                state, cardDef, playerId, cardId, baseCost = cleaveAbility.cost, withTable = false,
                requirements = cardDef.script.cleaveTargetRequirements.ifEmpty { cardDef.script.targetRequirements } +
                    listOfNotNull(cardDef.script.castAuraTarget),
            ).min
            context.canPayForSpell(state, cleaveMana, context.paymentFor(cardId))
        } else false

        // Overload (CR 702.96) — likewise its own legal action below (untargeted).
        val overloadAbility = cardDef.keywordAbilities.filterIsInstance<KeywordAbility.Overload>().firstOrNull()
        val canAffordOverload = if (overloadAbility != null) {
            val overloadMana = context.costCalculator.priceByTargets(
                state, cardDef, playerId, cardId, baseCost = overloadAbility.cost, withTable = false,
                requirements = listOfNotNull(cardDef.script.castAuraTarget),
            ).min
            context.canPayForSpell(state, overloadMana, context.paymentFor(cardId))
        } else false

        // Awaken (CR 702.113) — likewise its own legal action below (adds the land target).
        val awakenAbility = cardDef.keywordAbilities.filterIsInstance<KeywordAbility.Awaken>().firstOrNull()
        val canAffordAwaken = if (awakenAbility != null) {
            val awakenMana = context.costCalculator.priceByTargets(
                state, cardDef, playerId, cardId, baseCost = awakenAbility.cost, withTable = false,
                requirements = cardDef.script.targetRequirements + awakenAbility.landTarget,
            ).min
            context.canPayForSpell(state, awakenMana, context.paymentFor(cardId))
        } else false

        return canAffordCleave || canAffordOverload || canAffordAwaken
    }

    /** Whether mana, plus whichever of these ways of helping to pay the spell has, covers [payableCost]. */
    private fun canPayWithHelp(
        context: EnumerationContext,
        state: GameState,
        payableCost: ManaCost,
        spellContext: SpellPaymentContext,
        convokeCreatures: List<com.wingedsheep.engine.legalactions.ConvokeCreatureData>,
        delveCards: List<com.wingedsheep.engine.legalactions.DelveCardData>,
        waterbendTaps: List<TapForGenericPermanentData>?,
        improviseHelp: List<TapForGenericPermanentData>,
    ): Boolean {
        val playerId = context.playerId
        val cachedSources = context.availableManaSources
        // Any assist is already taken off [payableCost].
        val manaCovers = context.manaSolver.canPay(state, playerId, payableCost, spellContext = spellContext, precomputedSources = cachedSources)
        return if (convokeCreatures.isNotEmpty()) {
            manaCovers ||
                context.costUtils.canAffordWithConvoke(
                    state, playerId, payableCost, convokeCreatures,
                    precomputedSources = cachedSources, spellContext = spellContext
                ) ||
                (improviseHelp.isNotEmpty() && context.costUtils.canAffordWithConvoke(
                    state, playerId, payableCost, convokeCreatures,
                    precomputedSources = cachedSources, spellContext = spellContext,
                    tapForGenericPermanents = improviseHelp
                ))
        } else if (delveCards.isNotEmpty()) {
            manaCovers ||
                context.costUtils.canAffordWithDelve(
                    state, playerId, payableCost, delveCards,
                    precomputedSources = cachedSources, spellContext = spellContext
                ) ||
                (improviseHelp.isNotEmpty() && context.costUtils.canAffordWithDelve(
                    state, playerId, payableCost, delveCards,
                    precomputedSources = cachedSources, spellContext = spellContext,
                    tapForGenericPermanents = improviseHelp
                ))
        } else if (waterbendTaps != null) {
            // payableCost already includes the mandatory waterbend {N}; taps can cover up to {N}.
            manaCovers ||
                context.costUtils.canAffordWithTapForGeneric(
                    state, playerId, payableCost,
                    waterbendTaps,
                    precomputedSources = cachedSources, spellContext = spellContext
                )
        } else if (improviseHelp.isNotEmpty()) {
            // CR 702.126a: each tapped artifact pays {1} of the *generic* in the total cost,
            // so the colored pips still have to come from mana.
            manaCovers ||
                context.costUtils.canAffordWithTapForGeneric(
                    state, playerId, payableCost, improviseHelp,
                    precomputedSources = cachedSources, spellContext = spellContext
                )
        } else {
            manaCovers
        }
    }

    /** The largest X the player's mana, plus every way of helping to pay, can cover for this spell. */
    private fun maxManaX(
        context: EnumerationContext,
        state: GameState,
        cardDef: CardDefinition,
        cardId: EntityId,
        effectiveCost: ManaCost,
        spellContext: SpellPaymentContext,
        delveCards: List<com.wingedsheep.engine.legalactions.DelveCardData>,
        waterbendPermanents: List<TapForGenericPermanentData>,
        convokeCreatures: List<com.wingedsheep.engine.legalactions.ConvokeCreatureData>,
        improviseArtifacts: List<TapForGenericPermanentData>,
        xCredit: Int,
    ): Int? {
        val playerId = context.playerId
        val cachedSources = context.availableManaSources
        // Pass the spell context so floating restricted mana this spell may spend
        // (e.g. "only to cast instant and sorcery spells") raises the X ceiling.
        val availableSources = context.manaSolver.getAvailableManaCount(state, playerId, precomputedSources = cachedSources, spellContext = spellContext)
        // Each delve card pays for one generic mana, so it raises the
        // X ceiling exactly like an additional mana source would.
        val delveAvailable = delveCards.size
        // For waterbend {X}, each tappable artifact/creature pays {1} of the X generic, so
        // it raises the X ceiling like an extra mana source.
        val waterbendAvailable = waterbendPermanents.size
        // Convoke (CR 702.51a) pays generic mana of the *total* cost, which includes the
        // announced X (CR 601.2f), so each convoke creature raises the ceiling by one — the
        // payer charges the leftover against the X mana (`CastCostTotaller.paymentXValue`).
        // Kept an upper bound that never over-offers: a creature that is itself a counted
        // mana source (a mana dork) is already in `availableSources` and is skipped —
        // it taps once, for mana or for convoke, not both — and each Springleaf Drum-style
        // source, counted there as +1 by tapping *some* creature, costs one convoke
        // creature back.
        val convokeAvailable = if (convokeCreatures.isNotEmpty()) {
            val manaSourceIds = cachedSources.mapTo(HashSet()) { it.entityId }
            val drumSources = cachedSources.count { it.tapPermanentsSubCost != null }
            (convokeCreatures.count { it.entityId !in manaSourceIds } - drumSources).coerceAtLeast(0)
        } else 0
        // Improvise (CR 702.126a) pays generic mana of the *total* cost too, X included —
        // the Whir of Invention ruling: "if you ... choose X to be 3, the total cost is
        // {3}{U}{U}{U}. If you tap two artifacts, you'll have to pay {1}{U}{U}{U}." The payer
        // credits taps past the printed generic against the X mana, so each artifact raises
        // the ceiling by one; an artifact that is itself a counted mana source is skipped.
        val improviseAvailable = if (improviseArtifacts.isNotEmpty()) {
            val manaSourceIds = cachedSources.mapTo(HashSet()) { it.entityId }
            improviseArtifacts.count { it.entityId !in manaSourceIds }
        } else 0
        val fixedCost = context.manaSolver.leastManaOwed(state, playerId, effectiveCost)
        val xSymbolCount = effectiveCost.xCount.coerceAtLeast(1)
        // A modifier keyed to mana value starts or stops matching as the X grows (CR
        // 202.3e) — Spectacle Mage's discount reaches an X the X-blind price can't.
        return context.costCalculator.maxAffordableX(
            state, cardDef, playerId, cardId, xCount = xSymbolCount,
            payable = availableSources + delveAvailable + waterbendAvailable + convokeAvailable + improviseAvailable + xCredit - fixedCost,
        )
    }

    /** One offer per granted alternative cost, priced and labelled for its cast button. */
    private fun priceGrantedOffers(
        context: EnumerationContext,
        state: GameState,
        cardDef: CardDefinition,
        cardId: EntityId,
        grants: List<CostCalculator.AlternativeCastingCostGrant>,
        costInfo: AdditionalCostData?,
    ): List<GrantedAltOffer> = grants.map { grant ->
        val info = priceGrantedAlternative(context, state, cardDef, cardId, grant, costInfo)
        // What the cast button reads. `manaCostString` stays a *parseable* mana cost — the
        // client substitutes X into it, counts generic pips and drives the mana-source phase
        // off it — so the grant's non-mana costs ("collect evidence 10", "pay {E}") are named
        // here, after whatever mana is still owed.
        val nonMana = grant.additionalCosts.map { it.description.replaceFirstChar { c -> c.lowercaseChar() } }
        val label = (listOf(info.manaCostString).filter { nonMana.isEmpty() || it != "{0}" } + nonMana)
            .joinToString(", ")
        GrantedAltOffer(grant.sourceId, info, if (grant.asEvokeFromHand) "evoke $label" else label)
    }

    private fun priceGrantedAlternative(
        context: EnumerationContext,
        state: GameState,
        cardDef: CardDefinition,
        cardId: EntityId,
        grantedAltCost: CostCalculator.AlternativeCastingCostGrant,
        spellCostInfo: AdditionalCostData?,
    ): SelfAltCostResult {
        val playerId = context.playerId
        val cachedSources = context.availableManaSources
        val altEffectivePricing = context.costCalculator.priceByTargets(
            state, cardDef, playerId, cardId, baseCost = grantedAltCost.manaCost, withTable = !context.skipAutoTapPreview,
        )
        val altEffective = altEffectivePricing.min
        val altPreview = if (context.skipAutoTapPreview) null else {
            context.manaSolver.solve(state, playerId, altEffective, spellContext = context.paymentFor(cardId), precomputedSources = cachedSources)
                ?.sources?.map { it.entityId }
        }
        val altAddlCostInfo = grantedAltCost.additionalCosts.firstNotNullOfOrNull { cost ->
            additionalCostInfoForAlternative(context, state, playerId, cardId, cost)
        }
        val lifeInfo = if (AdditionalCost.PayLifeEqualToManaValueOfSpell in grantedAltCost.additionalCosts) {
            payLifeData(cardDef.manaCost.cmc, null)
        } else null
        return SelfAltCostResult(
            manaCostString = altEffective.toString(),
            manaCostByTargetCount = altEffectivePricing.byCountStrings(),
            autoTapPreview = altPreview,
            // The spell's own additional costs are owed on top of an alternative cost (CR 118.9d).
            additionalCostInfo = withOthers(withOthers(lifeInfo, altAddlCostInfo), spellCostInfo),
        )
    }

    private fun priceSelfAlternative(
        context: EnumerationContext,
        state: GameState,
        selfAltPayState: GameState,
        cardDef: CardDefinition,
        cardId: EntityId,
        selfAltCost: com.wingedsheep.sdk.scripting.SelfAlternativeCost,
        addlCostInfo: AdditionalCostData?,
    ): SelfAltCostResult {
        val playerId = context.playerId
        val cachedSources = context.availableManaSources
        val selfAltMana = selfAltCost.manaCost
        val selfAltEffectivePricing = context.costCalculator.priceByTargets(
            state, cardDef, playerId, cardId, baseCost = selfAltMana, withTable = !context.skipAutoTapPreview,
        )
        val selfAltEffective = selfAltEffectivePricing.min
        val selfAltPreview = if (context.skipAutoTapPreview) null else {
            context.manaSolver.solve(selfAltPayState, playerId, selfAltEffective, spellContext = context.paymentFor(cardId), precomputedSources = cachedSources)
                ?.sources?.map { it.entityId }
        }
        return SelfAltCostResult(
            manaCostString = selfAltEffective.toString(),
            manaCostByTargetCount = selfAltEffectivePricing.byCountStrings(),
            autoTapPreview = selfAltPreview,
            additionalCostInfo = addlCostInfo,
            // A free alternative whose non-mana half has no picker to show it ("pay 4 life",
            // "have an opponent gain 3 life") names that half instead of reading "{0}".
            label = selfAltCost.manaSources?.let { "$selfAltEffective, ${it.description} mana only" }
                ?: selfAltCost.additionalCosts
                    .takeIf { it.isNotEmpty() && addlCostInfo == null && selfAltEffective.cmc == 0 && !selfAltEffective.hasX }
                    ?.joinToString(", ") { it.description.replaceFirstChar { c -> c.lowercaseChar() } }
                // "…without paying its mana cost" (Qasali Ambusher, Once Upon a Time):
                // `ManaCost.ZERO` prints as nothing, so name it like any other free cast.
                ?: selfAltEffective.toString().ifEmpty { "Free" },
        )
    }

    private fun priceEvoke(
        context: EnumerationContext,
        state: GameState,
        cardDef: CardDefinition,
        cardId: EntityId,
        evokeAbility: KeywordAbility.Evoke,
    ): SelfAltCostResult {
        val playerId = context.playerId
        val cachedSources = context.availableManaSources
        val evokeManaPricing = context.costCalculator.priceByTargets(
            state, cardDef, playerId, cardId, baseCost = evokeAbility.cost, withTable = !context.skipAutoTapPreview,
        )
        val evokeMana = evokeManaPricing.min
        val evokePreview = if (context.skipAutoTapPreview) null else {
            context.manaSolver.solve(state, playerId, evokeMana, spellContext = context.paymentFor(cardId), precomputedSources = cachedSources)
                ?.sources?.map { it.entityId }
        }
        val evokeExtra = evokeAbility.additionalCost
        return SelfAltCostResult(
            manaCostString = evokeMana.toString(),
            manaCostByTargetCount = evokeManaPricing.byCountStrings(),
            autoTapPreview = evokePreview,
            additionalCostInfo = evokeExtra?.let { additionalCostInfoForAlternative(context, state, playerId, cardId, it) },
            // A purely non-mana evoke cost names the cost ("exile a green card from your
            // hand") rather than a meaningless "{0}".
            label = when {
                evokeExtra == null -> evokeMana.toString()
                evokeMana.cmc == 0 && !evokeMana.hasX -> evokeExtra.description.replaceFirstChar { it.lowercaseChar() }
                else -> "$evokeMana, ${evokeExtra.description.replaceFirstChar { it.lowercaseChar() }}"
            },
        )
    }

    private fun priceImpending(
        context: EnumerationContext,
        state: GameState,
        cardDef: CardDefinition,
        cardId: EntityId,
        impendingAbility: KeywordAbility.Impending,
    ): SelfAltCostResult {
        val playerId = context.playerId
        val cachedSources = context.availableManaSources
        val impendingManaPricing = context.costCalculator.priceByTargets(
            state, cardDef, playerId, cardId, baseCost = impendingAbility.cost, withTable = !context.skipAutoTapPreview,
        )
        val impendingMana = impendingManaPricing.min
        val impendingPreview = if (context.skipAutoTapPreview) null else {
            context.manaSolver.solve(state, playerId, impendingMana, spellContext = context.paymentFor(cardId), precomputedSources = cachedSources)
                ?.sources?.map { it.entityId }
        }
        return SelfAltCostResult(
            manaCostString = impendingMana.toString(),
            manaCostByTargetCount = impendingManaPricing.byCountStrings(),
            autoTapPreview = impendingPreview,
            additionalCostInfo = null
        )
    }

    /**
     * Post-process: a card's own alternative cost "have **an opponent** gain N life" (Invigorate), or
     * the same as the splice cost of a card spliced onto it (Roar of Jukai),
     * makes the caster name the opponent as the cost is paid (CR 601.2h). With one opponent who can gain
     * life the cast stands as it is and the handler pays that opponent; with several, each
     * such cast is *replaced* by one twin per such opponent, pre-filling
     * [AdditionalCostPayment.lifeGainRecipient] — the gift pattern, so the pick needs no new client
     * prompt. Replaced rather than kept so no cast reaches the handler without a recipient.
     */
    private fun expandLifeGainRecipient(
        context: EnumerationContext,
        actions: List<LegalAction>
    ): List<LegalAction> {
        val state = context.state
        val out = mutableListOf<LegalAction>()
        for (la in actions) {
            val cs = la.action as? CastSpell
            if (cs == null || cs.additionalCostPayment?.lifeGainRecipient != null) {
                out.add(la)
                continue
            }
            val ownCosts = cs.takeIf { it.useAlternativeCost && it.alternativeCostType == AlternativeCostType.SELF_ALTERNATIVE }
                ?.let { state.getEntity(it.cardId)?.get<CardComponent>()?.name }
                ?.let { context.cardRegistry.getCard(it) }
                ?.script?.selfAlternativeCost?.additionalCosts.orEmpty()
            val spliceCosts = cs.splicedCardIds
                .mapNotNull { SpliceCasts.spliceOf(state, it, context.cardRegistry)?.additionalCost }
            val cost = (ownCosts + spliceCosts)
                .firstNotNullOfOrNull { (it as? AdditionalCost.OthersGainLife)?.takeIf { c -> !c.eachOtherPlayer } }
            val opponents = cost?.let {
                com.wingedsheep.engine.mechanics.cost.spell.OthersGainLifeCostKind.eligibleOpponents(state, cs.playerId)
            }
            if (opponents == null || opponents.size < 2) {
                out.add(la)
                continue
            }
            for (opponentId in opponents) {
                val opponentName = state.getEntity(opponentId)
                    ?.get<com.wingedsheep.engine.state.components.identity.PlayerComponent>()?.name ?: "opponent"
                val payment = (cs.additionalCostPayment ?: AdditionalCostPayment.NONE).copy(lifeGainRecipient = opponentId)
                // The label names the cost only for a free alternative; a taxed one reads "({1})",
                // so the opponent is appended there rather than substituted.
                val generic = cost.description.replaceFirstChar { it.lowercaseChar() }
                val named = "have $opponentName gain ${cost.amount} life"
                out.add(la.copy(
                    description = if (generic in la.description) la.description.replace(generic, named)
                        else "${la.description} ($named)",
                    action = cs.copy(additionalCostPayment = payment)
                ))
            }
        }
        return out
    }

    /**
     * Post-process: offer the **gift** additional cost (CR 702.174a, Bloomburrow) as its own cast
     * variant — "as an additional cost to cast this spell, you may choose an opponent".
     *
     * The promise costs nothing and changes neither the mana cost nor the targets, so each cast is
     * simply cloned into a `CastWithGift` twin carrying the promised opponent (one per opponent, so
     * multiplayer picks the recipient as part of the cost). Keeping it a *cast* choice is the whole
     * point: a gift permanent's gift is a "when this enters, if its gift cost was paid" trigger
     * (CR 702.174b), so asking at resolution would ask after the permanent already entered.
     *
     * The unpromised cast is kept alongside — gift is optional (CR 702.174a "you *may* choose").
     *
     * Every cost path is expanded, not just the plain cast: an additional cost is chosen and paid
     * regardless of which alternative cost pays the mana (CR 601.2b, 601.2f–h), so a gift permanent
     * cast for free (Omniscience) or for an alternative cost must still be promisable. Only
     * *affordable* casts are expanded, so an unpayable cast doesn't spawn a greyed-out gift twin per
     * opponent.
     */
    private fun expandGiftPromise(
        context: EnumerationContext,
        actions: List<LegalAction>
    ): List<LegalAction> {
        val state = context.state
        val out = mutableListOf<LegalAction>()
        for (la in actions) {
            out.add(la)
            val cs = la.action as? CastSpell ?: continue
            if (!la.affordable ||
                la.actionType !in GIFT_EXPANDABLE_CAST_TYPES ||
                cs.giftRecipient != null
            ) continue
            val name = state.getEntity(cs.cardId)?.get<CardComponent>()?.name
            val gift = name?.let { context.cardRegistry.getCard(it) }?.giftKeyword() ?: continue

            val opponents = state.getOpponents(cs.playerId)
            for (opponentId in opponents) {
                val suffix = if (opponents.size == 1) {
                    "Gift ${gift.kind.label}"
                } else {
                    val opponentName = state.getEntity(opponentId)
                        ?.get<com.wingedsheep.engine.state.components.identity.PlayerComponent>()?.name
                    "Gift ${gift.kind.label} to ${opponentName ?: "opponent"}"
                }
                out.add(la.copy(
                    actionType = "CastWithGift",
                    description = "${la.description} ($suffix)",
                    action = cs.copy(giftRecipient = opponentId)
                ))
            }
        }
        return out
    }

    /**
     * Post-process: expand each normal-cost cast of a card carrying a cost-vs-cost
     * [AdditionalCost.Choice] into **one legal action per payable option**, each carrying that
     * option's [AdditionalCostData] picker (SacrificePermanent / DiscardCard / ExileFromGraveyard).
     * The caster picks the option by choosing which action to play, then the existing per-cost picker
     * drives the selection — no new client UI (the same multi-action pattern Forage and the `*OrPay`
     * costs use). Modeled on [applySpellWaterbendMetadata] so it stays out of the branchy per-target
     * emission above.
     *
     * The plain base action is *replaced* (not kept): a mandatory choice cost can't be skipped, so the
     * un-expanded action — which would let the spell resolve without paying the additional cost — must
     * not survive. Only the primary "CastSpell" cast is expanded; alternative/free-cast variants pay
     * printed additional costs through the cast-time selection pause instead (CR 601.2f).
     */
    private fun expandChoiceAdditionalCosts(
        context: EnumerationContext,
        actions: List<LegalAction>
    ): List<LegalAction> {
        val state = context.state
        val out = mutableListOf<LegalAction>()
        for (la in actions) {
            val cs = la.action as? CastSpell
            val choice = if (cs != null && la.actionType == "CastSpell" && la.affordable) {
                val name = state.getEntity(cs.cardId)?.get<CardComponent>()?.name
                name?.let { context.cardRegistry.getCard(it)?.withCastingCostsOf(state, cs.cardId) }
                    ?.let { CastCharacteristics.scriptForCast(it, cs).additionalCosts }
                    ?.filterIsInstance<AdditionalCost.Choice>()?.firstOrNull()
            } else null
            if (cs == null || choice == null) {
                out.add(la)
                continue
            }
            // One action per payable option; if none is payable the card is dropped (uncastable).
            for ((index, option) in choice.options.withIndex()) {
                val info = com.wingedsheep.engine.handlers.costs.ChoiceCostResolver
                    .optionCostInfo(state, cs.playerId, option, context.costUtils, cs.cardId) ?: continue
                out.add(la.copy(
                    description = "${la.description} (${info.description})",
                    action = choice.choiceSlot?.let { slot ->
                        cs.copy(additionalCostChoices = cs.additionalCostChoices + (slot to index))
                    } ?: cs,
                    additionalCostInfo = info
                ))
            }
        }
        return out
    }

    /**
     * A cost paid by exiling a card from hand or sacrificing a permanent can determine X.
     * For a sacrifice cost pinned to X — "As an additional cost
     * to cast this spell, sacrifice an artifact or creature with mana value X" (Nahiri's Sacrifice)
     * — with no `{X}` in its mana cost. X is announced with the spell (CR 107.3a) and the only
     * values worth announcing are the mana values of the permanents that could pay, so each cast is
     * fanned out into **one offer per distinct payable mana value**: the offer carries that X on its
     * [CastSpell.xValue], narrows the sacrifice picker to the permanents of exactly that mana value,
     * and fixes everything X drives — the divided-damage total (CR 601.2d, announced right after
     * targets) and an X-driven target cap. The client never chooses X itself; picking the offer is
     * choosing X. The validator re-checks the sacrifice against the announced X.
     */
    private fun expandPaymentDefinedX(
        context: EnumerationContext,
        actions: List<LegalAction>
    ): List<LegalAction> {
        val state = context.state
        val out = mutableListOf<LegalAction>()
        for (la in actions) {
            val cs = la.action as? CastSpell
            // For an alternative paid by exiling a card of mana value X, only offer X values
            // that can be paid, with the corresponding subset of the otherwise unbound pool.
            val info = la.additionalCostInfo
            if (cs?.alternativeCostType == AlternativeCostType.SELF_ALTERNATIVE &&
                cs.xValue == null && info?.costType == "ExileFromHand"
            ) {
                val definition = state.getEntity(cs.cardId)?.get<CardComponent>()?.name?.let(context.cardRegistry::getCard)
                val definedByExile = definition?.script?.selfAlternativeCost?.additionalCosts?.any {
                    val atom = (it as? AdditionalCost.Atom)?.atom as? CostAtom.ExileFrom
                    atom != null && TargetEnumerationUtils.filterUsesManaValueEqualsX(atom.filter)
                }
                if (definedByExile == true) {
                    for ((x, payers) in info.validExileTargets.groupBy { state.getEntity(it)?.get<CardComponent>()?.manaValue }) {
                        if (x == null || payers.size < info.exileMinCount) continue
                        out.add(la.copy(
                            description = "${la.description} (X=$x)",
                            action = cs.copy(xValue = x),
                            additionalCostInfo = info.copy(validExileTargets = payers),
                        ))
                    }
                    continue
                }
            }
            val sacInfo = info?.takeIf { it.costType == "SacrificePermanent" }
            val cardDef = if (cs != null && sacInfo != null && cs.xValue == null) {
                state.getEntity(cs.cardId)?.get<CardComponent>()?.name?.let { context.cardRegistry.getCard(it)?.withCastingCostsOf(state, cs.cardId) }
            } else null
            val castManaCost = cs?.faceIndex?.let { cardDef?.cardFaces?.getOrNull(it)?.manaCost } ?: cardDef?.manaCost
            val sacCost = cardDef?.takeIf { castManaCost?.hasX == false }
                ?.let { CastCharacteristics.scriptForCast(it, cs!!).additionalCosts }
                ?.firstNotNullOfOrNull { (it as? AdditionalCost.Atom)?.atom as? CostAtom.Sacrifice }
                ?.takeIf { TargetEnumerationUtils.filterUsesManaValueEqualsX(it.filter) }
            if (cs == null || sacInfo == null || cardDef == null || sacCost == null) {
                out.add(la)
                continue
            }
            val projected = state.projectedState
            val candidates = sacInfo.validSacrificeTargets
            val xValues = (candidates.mapNotNull { state.getEntity(it)?.get<CardComponent>()?.manaValue } + 0)
                .distinct().sorted()
            val divided = (if (cs.faceIndex != null) null else cardDef.script.spellEffect) as? DividedDamageEffect
            for (x in xValues) {
                val predicateContext = PredicateContext(controllerId = cs.playerId, xValue = x)
                val payers = candidates.filter {
                    context.predicateEvaluator.matches(state, projected, it, sacCost.filter, predicateContext)
                }
                if (payers.size < sacCost.count) continue
                val total = divided?.let { effect ->
                    effect.dynamicTotal?.let { amount ->
                        context.predicateEvaluator.amounts.evaluate(
                            state, amount,
                            com.wingedsheep.engine.handlers.EffectContext(sourceId = cs.cardId, controllerId = cs.playerId, xValue = x)
                        ).coerceAtLeast(0)
                    } ?: effect.totalDamage
                }
                val requirements = la.targetRequirements?.map { info ->
                    if (info.xConstrainsCount) info.copy(
                        maxTargets = minOf(info.validTargets.size, x),
                        minTargets = if (info.xConstrainsCountExactly) x else info.minTargets,
                        xConstrainsCount = false,
                        xConstrainsCountExactly = false,
                    )
                    else info
                }
                val capped = la.xConstrainsTargetCount
                val validTargetCount = la.validTargets?.size ?: la.targetCount
                // "X target …" needs X distinct legal targets (CR 601.2c); this X can't be cast.
                if (la.xConstrainsTargetCountExactly && validTargetCount < x) continue
                out.add(la.copy(
                    description = "${la.description} (X=$x)",
                    action = cs.copy(xValue = x),
                    additionalCostInfo = sacInfo.copy(validSacrificeTargets = payers),
                    totalDamageToDistribute = total ?: la.totalDamageToDistribute,
                    targetRequirements = requirements,
                    targetCount = if (capped) minOf(validTargetCount, x) else la.targetCount,
                    minTargets = when {
                        la.xConstrainsTargetCountExactly -> x
                        capped -> minOf(la.minTargets, x)
                        else -> la.minTargets
                    },
                    xConstrainsTargetCount = false,
                    xConstrainsTargetCountExactly = false,
                ))
            }
        }
        return out
    }

    /**
     * Post-process: a spell with `{X}` in its mana cost whose announced division reads that X —
     * "X damage divided as you choose among up to two target creatures and/or planeswalkers. If X
     * is 6 or more, … twice X damage divided … instead" (Shatterskull Smashing). The caster
     * announces X before choosing targets and dividing (CR 601.2b, 601.2d), so no single total can
     * be offered up front: each offer carries [LegalAction.totalDamageByX], the total for every X
     * from its `minX` to its `maxAffordableX`, and the client divides the entry for the X it chose.
     * A total that doesn't move with X (Meteor Swarm's 8) gets no table. The validator evaluates
     * the same amount with the announced X ([CastValidator]).
     */
    private fun priceDivisionByX(
        context: EnumerationContext,
        actions: List<LegalAction>
    ): List<LegalAction> = actions.map { la ->
        val cs = la.action as? CastSpell
        // The cost of a division can also be life (Fire Covenant). Its own picker announces
        // X before targeting and reads these totals in exactly the same way as a mana-paid X.
        val maxX = if (la.hasXCost) la.maxAffordableX else
            la.additionalCostInfo?.takeIf { it.costType == "PayXLife" }?.payXLifeMaxX
        if (cs == null || !la.requiresDamageDistribution || maxX == null || cs.xValue != null) {
            return@map la
        }
        val cardDef = context.state.getEntity(cs.cardId)?.get<CardComponent>()?.name
            ?.let { context.cardRegistry.getCard(it) } ?: return@map la
        val script = CastCharacteristics.scriptForCast(cardDef, cs)
        val spellEffect = script.kickerSpellEffect?.takeIf { cs.declaredCostSlot.usesOptionalSpellText } ?: script.spellEffect
        val division = AnnouncedDivision.ofSpell(spellEffect) ?: return@map la
        val byX = (la.minX..maxX).associateWith { x ->
            AnnouncedDivision.total(
                context.state, division,
                com.wingedsheep.engine.handlers.EffectContext(sourceId = cs.cardId, controllerId = cs.playerId, xValue = x),
                context.predicateEvaluator.amounts,
                script.castTimeCaptures
            )
        }
        if (byX.values.distinct().size <= 1) la else la.copy(totalDamageByX = byX)
    }

    /**
     * Post-process: surface the spell-level waterbend additional cost (Avatar: The Last Airbender)
     * on the cast actions already enumerated. A *mandatory* waterbend cost (whose {N} is already
     * folded into the action's cost and affordability upstream) just gains the tap metadata and the
     * `wasWaterbendPaid` flag. An *optional* "you may waterbend {N}" keeps its no-waterbend action
     * and gains a second, paid variant costing {N} more — offered only when affordable with mana
     * plus up to {N} taps. The `{X}` shape (Crashing Wave, Foggy Swamp Visions) is a *mandatory*
     * cost whose {X} is already folded into the cast action upstream (so it reads as X-carrying);
     * here it just gains the tap metadata, with [LegalAction.tapForGenericAmount] left null so the
     * client caps taps at the chosen X.
     */
    private fun applySpellWaterbendMetadata(
        context: EnumerationContext,
        actions: List<LegalAction>
    ): List<LegalAction> {
        val state = context.state
        val out = mutableListOf<LegalAction>()
        for (la in actions) {
            val cs = la.action as? CastSpell
            val cardDef = if (cs != null && la.actionType == "CastSpell") {
                val name = state.getEntity(cs.cardId)?.get<CardComponent>()?.name
                name?.let { context.cardRegistry.getCard(it) }
            } else null
            val wb = cardDef?.script?.spellWaterbend
            if (cs == null || cardDef == null || wb == null) {
                out.add(la)
                continue
            }
            val perms = context.costUtils.findTapForGenericPermanents(state, cs.playerId, TapForGeneric.WATERBEND)
            // The tap cap N the client enforces: a fixed amount, or null for "waterbend {X}"
            // (the client uses the chosen xValue).
            val waterbendCap = if (wb.isX) null else wb.amount
            if (!wb.optional) {
                // Mandatory: {N}/{X} is already in la.manaCostString; attach tap metadata + paid flag.
                out.add(la.copy(
                    hasTapForGeneric = true,
                    tapForGenericPermanents = perms,
                    tapForGenericAmount = waterbendCap,
                    tapForGenericLabel = TapForGeneric.WATERBEND.label,
                    action = cs.copy(wasWaterbendPaid = true)
                ))
            } else {
                // Optional: keep the unpaid action, then add a paid variant when affordable.
                out.add(la)
                val baseCost = la.manaCostString?.let { ManaCost.parse(it) }
                if (!la.affordable || baseCost == null) continue
                val waterbend = ManaCost.parse("{${wb.amount}}")
                // Mana a minimum added to the unpaid cast is made up by the waterbend mana.
                val pricing = context.costCalculator.priceByTargets(state, cardDef, cs.playerId, cs.cardId, withTable = false)
                val paidCost = if (pricing.shortfall > 0) pricing.adjusted { it + waterbend }.min else baseCost + waterbend
                val affordablePaid = context.costUtils.canAffordWithTapForGeneric(
                    state, cs.playerId, paidCost, perms.take(wb.amount),
                    precomputedSources = context.availableManaSources,
                    // Eligible conditional floating mana counts toward the paid variant too.
                    spellContext = state.getEntity(cs.cardId)?.get<CardComponent>()
                        ?.let { context.paymentFor(cs.cardId, it) }
                )
                if (!affordablePaid) continue
                out.add(la.copy(
                    description = la.description + " (waterbend {${wb.amount}})",
                    manaCostString = paidCost.toString(),
                    hasTapForGeneric = true,
                    tapForGenericPermanents = perms,
                    tapForGenericAmount = waterbendCap,
                    tapForGenericLabel = TapForGeneric.WATERBEND.label,
                    // The unpaid action's auto-tap preview was solved for the cheaper base cost;
                    // it would pre-select too few lands for the paid {base+N}. Clear it so the
                    // client recomputes the preview against the higher paid cost.
                    autoTapPreview = null,
                    action = cs.copy(wasWaterbendPaid = true)
                ))
            }
        }
        return out
    }

    /**
     * Enumerates a "Cast with Conspire" variant for each spell in hand that has Conspire
     * (printed or granted by a permanent in play via [GrantKeywordToOwnSpells]) and for which
     * the caster controls at least two untapped creatures whose projected colors overlap with
     * the spell's. The two-creature selection is submitted as [CastSpell.conspiredCreatures].
     *
     * Skip colorless spells — a color-sharing creature cannot exist for them (CR 702.78).
     */
    private fun enumerateConspire(
        context: EnumerationContext,
        hand: List<EntityId>,
        result: MutableList<LegalAction>
    ) {
        val state = context.state
        val playerId = context.playerId
        if (context.cantCastSpells) return

        val projected = state.projectedState

        for (cardId in hand) {
            val cardComponent = state.getEntity(cardId)?.get<CardComponent>() ?: continue
            if (cardComponent.typeLine.isLand) continue

            val cardDef = context.cardRegistry.getCard(cardComponent.name)?.withCastingCostsOf(state, cardId) ?: continue
            if (!context.grantedKeywordResolver.hasKeyword(state, playerId, cardDef, Keyword.CONSPIRE, cardId)) continue
            // A per-spell restriction (e.g. Mana Maze) removes the conspire variant for this card
            // even though the blanket check above passed.
            if (context.cantCastSpell(cardId)) continue

            val spellColors = state.projectedState.spellColors(playerId, cardDef.colors, cardId)
            if (spellColors.isEmpty()) continue

            // Check timing (same rules as normal cast)
            val isInstant = cardComponent.typeLine.isInstant
            val hasFlash = cardDef.keywords.contains(Keyword.FLASH)
            val grantedFlash = hasFlash || context.castPermissionUtils.hasGrantedFlash(state, cardId, context.playerId)
            if (!isInstant && !grantedFlash && !context.canPlaySorcerySpeed) continue

            val castRestrictions = cardDef.script.castRestrictions
            if (castRestrictions.isNotEmpty() && !context.legality.castRestrictionsMet(state, playerId, castRestrictions, cardId)) continue

            // Gather controlled, untapped creatures that share at least one color with the spell.
            val eligibleTapTargets = mutableListOf<EntityId>()
            for (permId in state.getBattlefield()) {
                val permContainer = state.getEntity(permId) ?: continue
                if (projected.getController(permId) != playerId) continue
                if (!projected.isCreature(permId)) continue
                if (permContainer.has<com.wingedsheep.engine.state.components.battlefield.TappedComponent>()) continue
                if (spellColors.none { projected.hasColor(permId, it) }) continue
                eligibleTapTargets.add(permId)
            }
            if (eligibleTapTargets.size < 2) continue

            val pricing = context.costCalculator.priceByTargets(
                state, cardDef, playerId, cardId, withTable = !context.skipAutoTapPreview,
            )
            val baseCost = pricing.min
            val costByTargetCount = pricing.byCountStrings()
            val spellContext = context.paymentFor(cardId, cardComponent)
            val canAfford = context.canPayForSpell(state, baseCost, spellContext)
            val autoTapPreview = if (context.skipAutoTapPreview) null else {
                context.manaSolver.solve(state, playerId, baseCost, spellContext = spellContext, precomputedSources = context.availableManaSources)
                    ?.sources?.map { it.entityId }
            }

            val targetReqs = buildList {
                addAll(cardDef.script.targetRequirements)
                cardDef.script.castAuraTarget?.let { add(it) }
            }

            val conspireCostInfo = AdditionalCostData(
                description = "Tap two untapped creatures you control that share a color with this spell",
                costType = "Conspire",
                validTapTargets = eligibleTapTargets,
                tapCount = 2
            )

            if (targetReqs.isNotEmpty()) {
                val targetReqInfos = context.targetUtils.buildSpellTargetInfos(state, playerId, targetReqs, cardId)
                val allRequirementsSatisfied = context.targetUtils.allRequirementsSatisfied(targetReqInfos)
                if (!allRequirementsSatisfied) continue
                val firstReqInfo = targetReqInfos.first()
                result.add(LegalAction(
                    actionType = "CastWithConspire",
                    description = "Cast ${cardComponent.name} (Conspire)",
                    action = CastSpell(playerId, cardId),
                    validTargets = firstReqInfo.validTargets,
                    requiresTargets = true,
                    targetCount = firstReqInfo.maxTargets,
                    minTargets = firstReqInfo.minTargets,
                    targetDescription = firstReqInfo.description,
                    targetRequirements = targetReqInfos.surfacedRequirements(),
                    affordable = canAfford,
                    manaCostString = baseCost.toString(),
                    manaCostByTargetCount = costByTargetCount,
                    autoTapPreview = autoTapPreview,
                    additionalCostInfo = conspireCostInfo
                ))
            } else {
                result.add(LegalAction(
                    actionType = "CastWithConspire",
                    description = "Cast ${cardComponent.name} (Conspire)",
                    action = CastSpell(playerId, cardId),
                    affordable = canAfford,
                    manaCostString = baseCost.toString(),
                    manaCostByTargetCount = costByTargetCount,
                    autoTapPreview = autoTapPreview,
                    additionalCostInfo = conspireCostInfo
                ))
            }
        }
    }

    /**
     * Enumerates a "Cast with Casualty" variant for each spell in hand that has Casualty (printed
     * via [com.wingedsheep.sdk.scripting.KeywordAbility.Casualty] or granted by a permanent via
     * [GrantKeywordToOwnSpells] with a [GrantKeywordToOwnSpells.keywordParameter]) and for which the
     * caster controls at least one creature whose projected power meets the threshold. The chosen
     * creature is submitted as [CastSpell.casualtyCreature] (CR 702.153).
     */
    private fun enumerateCasualty(
        context: EnumerationContext,
        hand: List<EntityId>,
        result: MutableList<LegalAction>
    ) {
        val state = context.state
        val playerId = context.playerId
        if (context.cantCastSpells) return

        val projected = state.projectedState

        for (cardId in hand) {
            val cardComponent = state.getEntity(cardId)?.get<CardComponent>() ?: continue
            if (cardComponent.typeLine.isLand) continue

            val cardDef = context.cardRegistry.getCard(cardComponent.name)?.withCastingCostsOf(state, cardId) ?: continue
            val casualty = context.grantedKeywordResolver.casualty(state, playerId, cardDef, cardId) ?: continue
            // Casualty X: any creature whose power is at least 0 can pay for some X.
            val threshold = casualty.threshold ?: 0
            if (context.cantCastSpell(cardId)) continue

            // Timing (same rules as a normal cast).
            val isInstant = cardComponent.typeLine.isInstant
            val hasFlash = cardDef.keywords.contains(Keyword.FLASH)
            val grantedFlash = hasFlash || context.castPermissionUtils.hasGrantedFlash(state, cardId, context.playerId)
            if (!isInstant && !grantedFlash && !context.canPlaySorcerySpeed) continue

            val castRestrictions = cardDef.script.castRestrictions
            if (castRestrictions.isNotEmpty() && !context.legality.castRestrictionsMet(state, playerId, castRestrictions, cardId)) continue

            // Gather controlled creatures whose projected power meets the threshold.
            val eligibleSacrifices = mutableListOf<EntityId>()
            for (permId in state.getBattlefield()) {
                if (projected.getController(permId) != playerId) continue
                if (!projected.isCreature(permId)) continue
                if ((projected.getPower(permId) ?: 0) < threshold) continue
                if (!com.wingedsheep.engine.mechanics.cost.SacrificeCostLegality.canSacrificeForCost(state, permId)) continue
                eligibleSacrifices.add(permId)
            }
            if (eligibleSacrifices.isEmpty()) continue

            val pricing = context.costCalculator.priceByTargets(
                state, cardDef, playerId, cardId, withTable = !context.skipAutoTapPreview,
            )
            val baseCost = pricing.min
            val costByTargetCount = pricing.byCountStrings()
            val spellContext = context.paymentFor(cardId, cardComponent)
            val canAfford = context.canPayForSpell(state, baseCost, spellContext)
            val autoTapPreview = if (context.skipAutoTapPreview) null else {
                context.manaSolver.solve(state, playerId, baseCost, spellContext = spellContext, precomputedSources = context.availableManaSources)
                    ?.sources?.map { it.entityId }
            }

            val targetReqs = buildList {
                addAll(cardDef.script.targetRequirements)
                cardDef.script.castAuraTarget?.let { add(it) }
            }

            val thresholdText = casualty.threshold?.toString() ?: "X"
            val casualtyCostInfo = AdditionalCostData(
                description = "Sacrifice a creature with power $thresholdText or greater",
                costType = "Casualty",
                validSacrificeTargets = eligibleSacrifices,
                sacrificeCount = 1,
                sacrificeMinPowerIsX = casualty.isVariable
            )
            // Casualty X announces X with the cast (CR 601.2b); the largest X any eligible
            // creature pays for is the cap, and the sacrifice picker narrows to power >= X.
            val maxCasualtyX = if (casualty.isVariable) {
                eligibleSacrifices.maxOf { projected.getPower(it) ?: 0 }
            } else null

            if (targetReqs.isNotEmpty()) {
                val targetReqInfos = context.targetUtils.buildSpellTargetInfos(state, playerId, targetReqs, cardId)
                if (!context.targetUtils.allRequirementsSatisfied(targetReqInfos)) continue
                val firstReqInfo = targetReqInfos.first()
                result.add(LegalAction(
                    actionType = "CastWithCasualty",
                    description = "Cast ${cardComponent.name} (Casualty $thresholdText)",
                    action = CastSpell(playerId, cardId),
                    validTargets = firstReqInfo.validTargets,
                    requiresTargets = true,
                    targetCount = firstReqInfo.maxTargets,
                    minTargets = firstReqInfo.minTargets,
                    targetDescription = firstReqInfo.description,
                    targetRequirements = targetReqInfos.surfacedRequirements(),
                    affordable = canAfford,
                    manaCostString = baseCost.toString(),
                    manaCostByTargetCount = costByTargetCount,
                    autoTapPreview = autoTapPreview,
                    additionalCostInfo = casualtyCostInfo,
                    hasXCost = maxCasualtyX != null,
                    maxAffordableX = maxCasualtyX
                ))
            } else {
                result.add(LegalAction(
                    actionType = "CastWithCasualty",
                    description = "Cast ${cardComponent.name} (Casualty $thresholdText)",
                    action = CastSpell(playerId, cardId),
                    affordable = canAfford,
                    manaCostString = baseCost.toString(),
                    manaCostByTargetCount = costByTargetCount,
                    autoTapPreview = autoTapPreview,
                    additionalCostInfo = casualtyCostInfo,
                    hasXCost = maxCasualtyX != null,
                    maxAffordableX = maxCasualtyX
                ))
            }
        }
    }

    /**
     * Enumerates kicked spell actions for cards with Kicker or KickerWithAdditionalCost.
     */
    /**
     * Offer **splice onto [quality]** (CR 702.47) as its own cast variant: "You may reveal this card
     * from your hand as you cast a [quality] spell. If you do, that spell gains the text of this card's
     * rules text and you pay [cost] as an additional cost to cast that spell."
     *
     * Splicing is a choice made *as the spell is cast* (CR 601.2b), and it changes both the total cost
     * and the set of targets to pick, so it can't be deferred to resolution — it has to be a distinct
     * cast option. One `CastWithSplice` action is emitted per (eligible spell, splice card in hand)
     * pair, priced at the spell's cost plus that card's splice cost and target-checked against the
     * union of both cards' requirements. The plain cast stays alongside: splice is optional.
     *
     * Two deliberate bounds, both rules-safe:
     *  - **One splice card per emitted action.** The engine handles arbitrarily many spliced cards
     *    (`CastSpell.splicedCardIds` is an ordered list, validated and resolved as such), but
     *    enumerating every *subset* of splice cards in hand is exponential. Multi-splice is therefore
     *    representable and legal, just not surfaced as a one-click action.
     *  - **The normal cost and the spell's own alternative cost only** (the Shoals: "exile a green card
     *    with mana value X from your hand rather than pay this spell's mana cost"). No printed Arcane
     *    spell has a kicker, so crossing splices with the other variants buys nothing.
     *
     * CR 702.47b's "you can't choose to use a splice ability if you can't make the required choices
     * (targets, etc.)" is enforced by requiring every merged target requirement to be satisfiable.
     */
    private fun enumerateSplice(
        context: EnumerationContext,
        hand: List<EntityId>,
        result: MutableList<LegalAction>
    ) {
        val state = context.state
        val playerId = context.playerId

        for (cardId in hand) {
            val cardComponent = state.getEntity(cardId)?.get<CardComponent>() ?: continue
            if (cardComponent.typeLine.isLand) continue
            if (context.cantCastSpell(cardId)) continue

            val cardDef = context.cardRegistry.getCard(cardComponent.name)?.withCastingCostsOf(state, cardId) ?: continue
            val spellSubtypes = cardDef.characteristicTypeLine.subtypes.map { it.value }
            val instantOrSorcery = cardDef.characteristicTypeLine.let { it.isInstant || it.isSorcery }
            if (spellSubtypes.isEmpty() && !instantOrSorcery) continue

            // Splice grants no timing permission of its own — the spell is cast at its normal timing.
            val isInstant = cardComponent.typeLine.isInstant
            val grantedFlash = cardDef.keywords.contains(Keyword.FLASH) ||
                context.castPermissionUtils.hasGrantedFlash(state, cardId, context.playerId)
            if (!isInstant && !grantedFlash && !context.canPlaySorcerySpeed) continue

            val castRestrictions = cardDef.script.castRestrictions
            if (castRestrictions.isNotEmpty() &&
                !context.legality.castRestrictionsMet(state, playerId, castRestrictions, cardId)
            ) continue

            val candidates = SpliceCasts.candidates(
                state, playerId, cardId, spellSubtypes, context.cardRegistry, instantOrSorcery
            )
            if (candidates.isEmpty()) continue

            val spellContext = context.paymentFor(cardId, cardComponent)

            // A splice cost is additional, so it is owed on top of whichever cost pays for the spell.
            val ways = listOf(null) + listOfNotNull(availableSelfAlternative(context, cardDef, cardId)?.takeIf { it.manaSources == null })
            val costEnv = SpellCostEnumeration(context, cardId)

            for (candidate in candidates) for (alternative in ways) {
                // The main spell's own requirements first, then the spliced text's (CR 702.47d) — the
                // same order the cast handler and the stack resolver slice the flat target list by.
                val targetReqs = buildList {
                    addAll(cardDef.script.targetRequirements)
                    cardDef.script.castAuraTarget?.let { add(it) }
                    addAll(candidate.definition.script.targetRequirements)
                }
                // Priced by target count over the spliced spell's whole target set.
                val pricing = context.costCalculator.priceByTargets(
                    state, cardDef, playerId, cardId, requirements = targetReqs.ifEmpty { null },
                    baseCost = alternative?.manaCost ?: cardDef.manaCost,
                    withTable = !context.skipAutoTapPreview,
                )
                val splicedPricing = pricing.adjusted { it + candidate.splice.cost }
                val splicedCost = splicedPricing.min
                val costByTargetCount = splicedPricing.byCountStrings()
                // Both the main spell and the revealed card can ask for nonmana payments.
                // The alternative's leads, where [expandPaymentDefinedX] looks for a cost that sets X.
                val payments = alternative?.additionalCosts.orEmpty() + cardDef.script.additionalCosts +
                    listOfNotNull(candidate.splice.additionalCost)
                val (payable, costInfo) = additionalCostPresentation(costEnv, payments)
                val canAfford = payable && context.manaSolver.canPay(
                    state, playerId, splicedCost,
                    spellContext = spellContext,
                    precomputedSources = context.availableManaSources
                )
                if (alternative != null && !canAfford) continue
                val maxAffordableX = if (!splicedCost.hasX) null else maxManaX(
                    context, state, cardDef, cardId, splicedCost, spellContext,
                    delveCards = emptyList(), waterbendPermanents = emptyList(), convokeCreatures = emptyList(),
                    improviseArtifacts = emptyList(), xCredit = 0,
                )
                val autoTapPreview = if (context.skipAutoTapPreview) null else {
                    context.manaSolver.solve(
                        state, playerId, splicedCost,
                        spellContext = spellContext,
                        precomputedSources = context.availableManaSources
                    )?.sources?.map { it.entityId }
                }

                val rather = alternative?.additionalCosts.orEmpty()
                    .joinToString("") { ", " + it.description.replaceFirstChar { c -> c.lowercaseChar() } }
                val description = "Cast ${cardComponent.name} (Splice ${candidate.name}$rather)"
                val spliceAction = CastSpell(
                    playerId, cardId, splicedCardIds = listOf(candidate.cardId),
                    useAlternativeCost = alternative != null,
                    alternativeCostType = if (alternative != null) AlternativeCostType.SELF_ALTERNATIVE else null
                )

                if (targetReqs.isEmpty()) {
                    result.add(LegalAction(
                        actionType = "CastWithSplice",
                        description = description,
                        action = spliceAction,
                        additionalCostInfo = costInfo,
                        hasXCost = splicedCost.hasX,
                        maxAffordableX = maxAffordableX,
                        affordable = canAfford,
                        manaCostString = splicedCost.toString(),
                        manaCostByTargetCount = costByTargetCount,
                        autoTapPreview = autoTapPreview
                    ))
                    continue
                }

                val targetReqInfos = context.targetUtils.buildSpellTargetInfos(state, playerId, targetReqs, cardId)
                // CR 702.47b — no splice at all if the added text's choices can't be made.
                if (!context.targetUtils.allRequirementsSatisfied(targetReqInfos)) continue
                val firstReqInfo = targetReqInfos.first()

                result.add(LegalAction(
                    actionType = "CastWithSplice",
                    description = description,
                    action = spliceAction,
                    additionalCostInfo = costInfo,
                    hasXCost = splicedCost.hasX,
                    maxAffordableX = maxAffordableX,
                    xConstrainsTargetManaValue = firstReqInfo.xConstrainsManaValue,
                    xConstrainsTargetManaValueExactly = firstReqInfo.xConstrainsManaValueExactly,
                    xConstrainsTargetPower = firstReqInfo.xConstrainsPower,
                    xConstrainsTargetCount = firstReqInfo.xConstrainsCount,
                    xConstrainsTargetCountExactly = firstReqInfo.xConstrainsCountExactly,
                    validTargets = firstReqInfo.validTargets,
                    requiresTargets = true,
                    targetCount = firstReqInfo.maxTargets,
                    minTargets = firstReqInfo.minTargets,
                    targetDescription = firstReqInfo.description,
                    targetRequirements = targetReqInfos.surfacedRequirements(),
                    affordable = canAfford,
                    manaCostString = splicedCost.toString(),
                    manaCostByTargetCount = costByTargetCount,
                    autoTapPreview = autoTapPreview
                ))
            }
        }
    }

    /**
     * The spell's own alternative cost, unless it is offered only **if** a condition holds and it
     * doesn't (Blasphemous Edict). Mirrored in CastSpellHandler's authorization, so the permission
     * can't outlive the enumeration that offered it.
     */
    private fun availableSelfAlternative(
        context: EnumerationContext,
        cardDef: CardDefinition,
        cardId: EntityId
    ): com.wingedsheep.sdk.scripting.SelfAlternativeCost? = cardDef.script.selfAlternativeCost?.takeIf { alt ->
        val condition = alt.condition ?: return@takeIf true
        context.conditionEvaluator.evaluate(
            context.state, condition,
            com.wingedsheep.engine.handlers.EffectContext(sourceId = cardId, controllerId = context.playerId)
        )
    }

    /**
     * The ways to cast [cardId] that an optional cost can ride: the whole card (null), and each half
     * of a split card or the instant or sorcery side of an adventurer or Omen, which a permanent can
     * grant replicate to (Djinn Illuminatus).
     */
    private fun castableFaces(context: EnumerationContext, cardId: EntityId): List<Int?> {
        val def = context.state.getEntity(cardId)?.get<CardComponent>()
            ?.let { context.cardRegistry.getCard(it.name) } ?: return emptyList()
        return when (def.layout) {
            CardLayout.SPLIT -> def.cardFaces.indices.toList<Int?>()
            CardLayout.ADVENTURE, CardLayout.OMEN, CardLayout.MODAL_DFC -> listOf<Int?>(null) + def.cardFaces.indices
            else -> listOf(null)
        }
    }

    private fun enumerateKicker(
        context: EnumerationContext,
        hand: List<EntityId>,
        result: MutableList<LegalAction>
    ) {
        val state = context.state
        val playerId = context.playerId
        val offspringGrants = com.wingedsheep.engine.mechanics.OffspringGrants.grants(state, playerId, context.cardRegistry, context.predicateEvaluator)

        for ((cardId, faceIndex) in hand.flatMap { id -> castableFaces(context, id).map { id to it } }) {
            val printed = state.getEntity(cardId)?.get<CardComponent>() ?: continue
            if (context.cantCastSpell(cardId)) continue
            val wholeCard = context.cardRegistry.getCard(printed.name)?.withCastingCostsOf(state, cardId) ?: continue
            val face = faceIndex?.let { wholeCard.cardFaces[it] }
            val cardComponent = face?.let { printed.copy(name = it.name, typeLine = it.typeLine, manaCost = it.manaCost) } ?: printed
            if (cardComponent.typeLine.isLand) continue
            val cardDef = face?.let { context.costCalculator.faceCharacteristics(wholeCard, it) } ?: wholeCard
            val optionalCosts = com.wingedsheep.engine.mechanics.OffspringGrants.effectiveOptionalCosts(
                state, cardId, wholeCard, playerId, context.cardRegistry, context.predicateEvaluator, faceIndex, offspringGrants
            )
                .let { costs -> if (face == null) costs else costs.filter { it.declaredSlot == ChoiceSlot.REPLICATED } }
            if (optionalCosts.isEmpty()) continue

            // Card-level gates, checked before the per-slot loop so an unplayable card is skipped
            // whole — including the unaffordable-normal-cast fallback at the bottom, which must not
            // advertise a cast the timing rules forbid outright.
            val isInstant = cardComponent.typeLine.isInstant
            val hasFlash = cardDef.keywords.contains(Keyword.FLASH)
            val grantedFlash = hasFlash || context.castPermissionUtils.hasGrantedFlash(state, cardId, context.playerId)
            if (!isInstant && !grantedFlash && optionalCosts.none { it.grantsFlashTiming } &&
                !context.canPlaySorcerySpeed
            ) continue

            val castRestrictions = cardDef.script.castRestrictions
            if (castRestrictions.isNotEmpty() && !context.legality.castRestrictionsMet(state, playerId, castRestrictions, cardId)) continue

            // One cast variant per mechanic riding the optional-additional-cost rail, keyed by the
            // slot it declares: kicker/multikicker/offspring stamp KICKED, bargain stamps BARGAINED
            // (CR 702.166b). Grouping by slot keeps them separate cast options rather than one
            // conflated "kicked" cast. A card listing two kicker costs ("Kicker [A] and/or [B]",
            // CR 702.33b) gets one variant per combination — [A], [B], both — carried on the action
            // as `declaredCostIndices`.
            // The permission waives the base mana cost only. Paying replicate remains optional
            // on either route, and the cast must carry the route whose price we offered.
            val declarations = optionalCostDeclarations(optionalCosts)
            val free = if (cardDef.script.xMinimum == 0 && context.freeCastPermissionFor(cardId, castAs = cardDef)) {
                declarations.filter { it.slot == ChoiceSlot.REPLICATED }
            } else emptyList()
            for ((declaration, freeBase) in declarations.map { it to false } + free.map { it to true }) {
                val (declaredSlot, kickers, declaredIndices) = declaration
                // A repeatable cost (replicate, CR 702.56a) is announced with a count (CR 601.2b),
                // so each affordable count is its own cast variant — "Replicate ×2" — and the count
                // rides the action as `declaredCostTimes`. Affordability only falls as the count
                // rises, so the first unaffordable count past one ends the run; a once-only cost
                // has the single count 1.
                val menu = OptionalCostMenu(kickers, context, cardId, cardDef)
                while (true) {
                    val plan = menu.next() ?: break
                    val times = plan.total
                    val second = plan.second
                    val additionalCostKicker = kickers.firstOrNull { it.additionalCost != null }
                    val offspringAbility = kickers.firstOrNull { it.keyword == Keyword.OFFSPRING }
                    val collectEvidenceAtom = (
                        (additionalCostKicker?.additionalCost as? AdditionalCost.Atom)?.atom
                        ) as? CostAtom.CollectEvidence

                    // Re-check timing per slot: the flash unlock belongs to the mechanic that prints it
                    // (Ghitu Fire's pay-{2}-more clause), so a bargain variant on the same card must not
                    // ride a kicker's instant-speed permission.
                    val flashKicker = kickers.any { it.manaCost != null && it.keyword != Keyword.OFFSPRING && it.grantsFlashTiming } ||
                        additionalCostKicker?.grantsFlashTiming == true
                    if (!isInstant && !grantedFlash && !flashKicker && !context.canPlaySorcerySpeed) continue

                    // Calculate kicked/offspring cost. The base cost is priced *for this branch*: a
                    // "costs {2} less to cast if it's bargained" reduction (Hamlet Glutton) is gated on the
                    // declaration, so it only applies to the variant that declares it.
                    // Priced by target count against the kicked spell's own requirements.
                    val optionalMana = optionalCostsManaPaid(
                        kickers.filter { it.keyword != Keyword.OFFSPRING }, times, second, plan.counts
                    ) ?: offspringAbility?.manaCost
                    // A waived printed X also fixes X in the granted replicate cost.
                    val kickedManaCost = if (freeBase && cardDef.manaCost.hasX && cardDef.script.xDefinedByOpponent == null)
                        optionalMana?.withXAs(0) else optionalMana
                    val kickedPricing = priceKickedCast(
                        context, cardId, cardDef, declaredSlot, kickedManaCost,
                        fromZone = null, baseCost = if (freeBase) ManaCost.ZERO else cardDef.manaCost,
                    )
                    val targetReqs = kickedPricing.targetRequirements
                    val kickedCost = kickedPricing.cost
                    val kickedCostByTargetCount = kickedPricing.costByTargetCount
                    val kickedSpellContext = context.paymentFor(cardId, cardComponent, isKicked = declaredSlot == ChoiceSlot.KICKED)
                    val canAffordKickedMana = context.canPayForSpell(state, kickedCost, kickedSpellContext)
                    val kickedCostString = kickedCost.toString()
                    val kickedAutoTapPreview = if (context.skipAutoTapPreview) null else {
                        context.manaSolver.solve(state, playerId, kickedCost, spellContext = kickedSpellContext, precomputedSources = context.availableManaSources)
                            ?.sources?.map { it.entityId }
                    }

                    // Kicker {X} (e.g. Verdeloth the Ancient): the kicked cost carries {X}, so the
                    // client must prompt for X exactly like a base-cost X spell. The chosen X flows
                    // through CastSpell.xValue → SpellOnStackComponent.xValue → the ETB event's
                    // xValue, which "create X tokens" reads via DynamicAmount.XValue.
                    val kickedHasXCost = kickedCost.hasX
                    val kickedMaxAffordableX: Int? = if (!kickedHasXCost) null
                    else if (kickers.any { it.xPayment == XManaPayment.DISTINCT_COLORS }) {
                        DistinctColorX.maximum(kickedCost, kickedPricing.xCredit) { context.canPayForSpell(state, it, kickedSpellContext) }
                    } else {
                        val availableSources = context.manaSolver.getAvailableManaCount(state, playerId, precomputedSources = context.availableManaSources, spellContext = kickedSpellContext)
                        // The kicker adds to the cost, never to the mana value: only a printed {X}
                        // moves a mana-value modifier (CR 202.3e).
                        context.costCalculator.maxAffordableX(
                            state, cardDef, playerId, cardId,
                            payable = availableSources + kickedPricing.xCredit - context.manaSolver.leastManaOwed(state, playerId, kickedCost), xCount = kickedCost.xCount,
                        )
                    }
                    // "Kicker {X}. X can't be 0" (Thieving Skydiver): the kicked cast floors X, so a
                    // variant whose ceiling is below the floor can't be cast.
                    val kickedMinX = if (kickedHasXCost) kickers.maxOf { it.minimumXValue } else 0

                    // Check additional cost payability (e.g., sacrifice a creature)
                    var kickerCostInfo: AdditionalCostData? = null
                    var canPayKickerAdditionalCost = true
                    val kickerAdditionalCost = optionalCostsAdditionalPaid(kickers, times, second, plan.counts)
                    if (declaredSlot == ChoiceSlot.REPLICATED) {
                        // A granted instance can appear on a spell with its own mandatory costs.
                        // Present the whole payment so e.g. sacrificing a creature is still required.
                        val owed = cardDef.script.additionalCosts + ManaSymbolCosts.spell(state, cardDef.manaCost) +
                            listOfNotNull(kickerAdditionalCost)
                        if (owed.isNotEmpty()) {
                            val (payable, info) = additionalCostPresentation(SpellCostEnumeration(context, cardId), owed)
                            canPayKickerAdditionalCost = payable
                            kickerCostInfo = info
                        }
                    } else if (kickerAdditionalCost != null) {
                        when (val atom = (kickerAdditionalCost as? AdditionalCost.Atom)?.atom) {
                            // "Tap any number of creatures you control with total power N or more"
                            // — Teamwork N (CR 702.194a). The candidate pool and the threshold are
                            // the crew/saddle payload; the caster's chosen ids come back as
                            // `additionalCostPayment.variableCostPermanents`.
                            is CostAtom.VariablePermanents -> {
                                val projected = state.projectedState
                                val candidates = VariablePermanentsCost.candidates(state, playerId, atom, predicateEvaluator = predicateEvaluator)
                                // The cost info is published even when the threshold is out of
                                // reach, so the greyed-out variant still tells the player what
                                // teamwork would ask for; affordability is the separate flag.
                                canPayKickerAdditionalCost = VariablePermanentsCost.canPay(state, playerId, atom, predicateEvaluator = predicateEvaluator)
                                kickerCostInfo = AdditionalCostData(
                                    description = atom.description.replaceFirstChar { it.uppercase() },
                                    costType = "TapForTotalPower",
                                    tapForPowerRequired = atom.minMeasure,
                                    tapForPowerCreatures = candidates.map { creatureId ->
                                        TapForPowerCreatureData(
                                            entityId = creatureId,
                                            name = state.getEntity(creatureId)?.get<CardComponent>()?.name ?: "Unknown",
                                            power = projected.getPower(creatureId) ?: 0
                                        )
                                    }
                                )
                            }
                            // Every other cost is offered through its own kind's picker: payable when its
                            // candidates can pay it (collect evidence consults its resolver — CR 701.59b —
                            // since its pool is the whole graveyard), presented the way it would be alone.
                            else -> {
                                val env = SpellCostEnumeration(context, cardId)
                                val (payable, costInfo) = additionalCostPresentation(env, listOf(kickerAdditionalCost))
                                canPayKickerAdditionalCost = payable
                                kickerCostInfo = costInfo
                            }
                        }
                    }

                    val canAffordKicked = canAffordKickedMana && canPayKickerAdditionalCost
                    if (!canAffordKicked && times > 1) continue
                    if (canAffordKicked) menu.offerMore(plan)
                    val canAffordKickedX = canAffordKicked && (!kickedHasXCost || (kickedMaxAffordableX ?: 0) >= kickedMinX)

                    // Build target info — use kickerTargetRequirements if available

                    // The printed name of what's being paid — "Bargained" for bargain, "Offspring" /
                    // "with Flash" / "Kicked" for the kicker family. The client shows this verbatim.
                    val kickLabel = when {
                        declaredSlot == ChoiceSlot.BARGAINED -> "Bargained"
                        // A non-mana entwine cost isn't in the price chip, so the label names it:
                        // "Entwined — Sacrifice three lands" (Betrayal of Flesh).
                        declaredSlot == ChoiceSlot.ENTWINED ->
                            additionalCostKicker?.additionalCost?.description
                                ?.let { "Entwined — ${it.replaceFirstChar { c -> c.uppercase() }}" } ?: "Entwined"
                        // Likewise a non-mana buyback cost: "Buyback — Sacrifice three Islands" (Walk the Aeons).
                        declaredSlot == ChoiceSlot.BOUGHT_BACK ->
                            additionalCostKicker?.additionalCost?.description
                                ?.let { "Buyback — ${it.replaceFirstChar { c -> c.uppercase() }}" } ?: "Buyback"
                        // An unnamed optional additional cost names what it pays ("Sacrifice an artifact").
                        declaredSlot == ChoiceSlot.ADDITIONAL_COST_PAID ->
                            additionalCostKicker?.additionalCost?.description?.replaceFirstChar { it.uppercase() }
                                ?: "Additional cost"
                        declaredSlot == ChoiceSlot.REPLICATED -> "Replicate"
                        declaredSlot == ChoiceSlot.SQUAD -> "Squad"
                        // Collect evidence names the amount, because the amount is the whole choice —
                        // "Collect evidence 6" reads the way the card is printed, where a bare
                        // "Evidence" would not (CR 701.59).
                        declaredSlot == ChoiceSlot.EVIDENCE_COLLECTED ->
                            collectEvidenceAtom
                                ?.description?.replaceFirstChar { it.uppercase() }
                                ?: "Collect evidence"
                        // Teamwork prints its N, so the variant reads "Cast X (Teamwork 2)".
                        declaredSlot == ChoiceSlot.TEAMWORK ->
                            additionalCostKicker?.displayPrefix ?: "Teamwork"
                        offspringAbility != null -> "Offspring"
                        flashKicker -> "with Flash"
                        // Which of "Kicker [A] and/or [B]" this variant pays — "Kicked {G}",
                        // "Kicked {1}{U}", "Kicked {G} + {1}{U}" (CR 702.33b).
                        declaredIndices.isNotEmpty() ->
                            chosenKickersLabel(kickers)
                        else -> "Kicked"
                    }
                    // "Replicate ×2" — the count is the whole choice for a repeatable cost.
                    val castLabel = (if (freeBase) "Free base, " else "") + menu.label(kickLabel, plan)
                    val cast = CastSpell(
                        playerId, cardId, faceIndex = faceIndex, useWithoutPayingManaCost = freeBase,
                        declaredCostSlot = declaredSlot, declaredCostTimes = times, declaredSecondCostTimes = second,
                        declaredCostIndices = declaredIndices, additionalCostPayment = plan.extra,
                    )

                    // The damage or damage prevention the kicked spell effect divides as it is cast
                    val kickerSpellEffect = cardDef.script.kickerSpellEffect?.takeIf { declaredSlot.usesOptionalSpellText }
                        ?: cardDef.script.spellEffect
                    val kickerDivision = AnnouncedDivision.ofSpell(kickerSpellEffect)
                        ?.takeIf(AnnouncedDivision::mustBeAnnouncedAtCast)
                    val kickerRequiresDamageDistribution = kickerDivision != null
                    val kickerTotalDamage = kickerDivision?.let {
                        AnnouncedDivision.total(
                            state, it, EffectContext(sourceId = cardId, controllerId = playerId),
                            context.predicateEvaluator.amounts, cardDef.script.castTimeCaptures
                        )
                    }
                    val kickerMinDamagePerTarget = kickerDivision?.let(AnnouncedDivision::minPerTarget)
                    val kickerDistributionUnit = kickerDivision?.let(AnnouncedDivision::unit)
                    val kickerDistributionTargetGroup = kickerDivision?.let {
                        AnnouncedDivision.groupIndex(it, targetReqs)
                    }

                    // A *modal* spell cast with an optional additional cost declared — the "Choose one.
                    // If this spell was cast using teamwork, choose both instead" shape (CR 702.194b).
                    // The card-level target requirements are empty on a modal spell (each mode carries
                    // its own), so without this the declared variant would be advertised as a plain
                    // no-mode cast and every submit would fail validation with "Too few modes chosen".
                    // Emitted as the same `CastSpellModal` payload the undeclared cast uses, plus the
                    // declaration and this branch's cost info; the client collects modes and then the
                    // teamwork payment, exactly as it already does for the blight-path modal variant.
                    //
                    // The advertised range is what [ModalChooseCounts] says *this* declaration reaches
                    // (1..1 without teamwork, 2..2 with), the same authority the cast handler
                    // validates against — so the client is never offered a count the server rejects.
                    val kickerModalEffect = kickerSpellEffect as? ModalEffect
                    if (kickerModalEffect != null) {
                        val kickerModeEnumerations = kickerModalEffect.modes.mapIndexed { modeIndex, mode ->
                            computeModeEnumeration(
                                context = context,
                                cardId = cardId,
                                playerId = playerId,
                                modeIndex = modeIndex,
                                mode = mode,
                                basePricing = kickedPricing.pricing,
                                cardLevelAdditionalCostInfo = kickerCostInfo,
                                baseAutoTapPreview = kickedAutoTapPreview,
                                spellContext = kickedSpellContext,
                                cachedSources = context.availableManaSources,
                                priceModeByTargets = kickerModalEffect.chooseCount == 1,
                                declaredCostSlot = declaredSlot,
                                declaredManaCost = kickedManaCost,
                            )
                        }
                        // The declaration is what moves the mode count, so evaluate it with *this* slot
                        // in context — teamwork declared yields the printed "choose both", on both ends
                        // of the range, because "instead" makes it mandatory rather than an allowance.
                        val kickerCounts = effectiveModalChooseCounts(
                            context, kickerModalEffect, cardId, playerId, declaredCostSlot = declaredSlot
                        )
                        // A mode with no legal target can't be chosen (CR 700.2a), so the declared
                        // variant is only castable when enough modes are available to satisfy the
                        // floor; offering it with fewer (the old gate only dropped it when *every* mode
                        // was unavailable) advertises a cast that can never be completed — Murdock's
                        // Crusade's teamwork variant with no mana-value-4 enchantment on the
                        // battlefield. `allowRepeat` is exempt: one available mode can legally fill
                        // every pick (CR 700.2d).
                        val availableModeCount = kickerModeEnumerations.count { it.available }
                        val requiredModeCount = if (kickerModalEffect.allowRepeat) 1 else kickerCounts.first
                        if (availableModeCount < requiredModeCount || availableModeCount == 0) continue
                        result.add(LegalAction(
                            actionType = "CastSpellModal",
                            description = "Cast ${cardComponent.name} ($castLabel)",
                            action = cast,
                            affordable = canAffordKickedX,
                            manaCostString = kickedCostString,
                            manaCostByTargetCount = kickedCostByTargetCount,
                            autoTapPreview = kickedAutoTapPreview,
                            additionalCostInfo = kickerCostInfo,
                            hasXCost = kickedHasXCost,
                            maxAffordableX = kickedMaxAffordableX,
                            minX = kickedMinX,
                            modalEnumeration = ModalLegalEnumeration(
                                chooseCount = kickerCounts.last,
                                minChooseCount = kickerCounts.first,
                                allowRepeat = kickerModalEffect.allowRepeat,
                                modes = kickerModeEnumerations.map { modeEnum ->
                                    ModalEnumerationMode(
                                        index = modeEnum.modeIndex,
                                        description = modeEnum.mode.description,
                                        available = modeEnum.available,
                                        additionalManaCost = modeEnum.mode.additionalManaCost,
                                        additionalCostInfo = modeEnum.additionalCostInfo,
                                        targetRequirements = modeEnum.targetInfos
                                    )
                                },
                                unavailableIndices = kickerModeEnumerations
                                    .filterNot { it.available }
                                    .map { it.modeIndex }
                            )
                        ))
                        continue
                    }

                    if (targetReqs.isNotEmpty()) {
                        // The declaration — and its count — is announced before targets (CR 601.2b,
                        // 601.2c), so a count reading it ("another target for each time this spell
                        // was kicked") is offered for *this* variant's count.
                        val targetReqInfos = context.targetUtils.buildSpellTargetInfos(
                            state, playerId, targetReqs, cardId, declaredCostSlot = declaredSlot, declaredCostTimes = times
                        )
                        val allRequirementsSatisfied = context.targetUtils.allRequirementsSatisfied(targetReqInfos)
                        if (allRequirementsSatisfied) {
                            val firstReq = targetReqs.first()
                            val firstReqInfo = targetReqInfos.first()

                            val canAutoSelect = targetReqs.size == 1 &&
                                TargetEnumerationUtils.shouldAutoSelectPlayerTarget(firstReq, firstReqInfo.validTargets)

                            if (canAutoSelect) {
                                val autoSelectedTarget = ChosenTarget.Player(firstReqInfo.validTargets.first())
                                result.add(LegalAction(
                                    actionType = "CastWithKicker",
                                    description = "Cast ${cardComponent.name} ($castLabel)",
                                    action = cast.copy(targets = listOf(autoSelectedTarget)),
                                    affordable = canAffordKickedX,
                                    manaCostString = kickedCostString,
                                    manaCostByTargetCount = kickedCostByTargetCount,
                                    autoTapPreview = kickedAutoTapPreview,
                                    additionalCostInfo = kickerCostInfo,
                                    hasXCost = kickedHasXCost,
                                    maxAffordableX = kickedMaxAffordableX,
                                    minX = kickedMinX,
                                    requiresDamageDistribution = kickerRequiresDamageDistribution,
                                    totalDamageToDistribute = kickerTotalDamage,
                                    minDamagePerTarget = kickerMinDamagePerTarget,
                                    distributionUnit = kickerDistributionUnit,
                                    distributionTargetGroup = kickerDistributionTargetGroup
                                ))
                            } else {
                                result.add(LegalAction(
                                    actionType = "CastWithKicker",
                                    description = "Cast ${cardComponent.name} ($castLabel)",
                                    action = cast,
                                    validTargets = firstReqInfo.validTargets,
                                    requiresTargets = true,
                                    targetCount = firstReqInfo.maxTargets,
                                    minTargets = firstReqInfo.minTargets,
                                    targetDescription = firstReqInfo.description,
                                    targetRequirements = targetReqInfos.surfacedRequirements(),
                                    affordable = canAffordKickedX,
                                    manaCostString = kickedCostString,
                                    manaCostByTargetCount = kickedCostByTargetCount,
                                    autoTapPreview = kickedAutoTapPreview,
                                    additionalCostInfo = kickerCostInfo,
                                    hasXCost = kickedHasXCost,
                                    maxAffordableX = kickedMaxAffordableX,
                                    minX = kickedMinX,
                                    requiresDamageDistribution = kickerRequiresDamageDistribution,
                                    totalDamageToDistribute = kickerTotalDamage,
                                    minDamagePerTarget = kickerMinDamagePerTarget,
                                    distributionUnit = kickerDistributionUnit,
                                    distributionTargetGroup = kickerDistributionTargetGroup
                                ))
                            }
                        }
                    } else {
                        result.add(LegalAction(
                            actionType = "CastWithKicker",
                            description = "Cast ${cardComponent.name} ($castLabel)",
                            action = cast,
                            affordable = canAffordKickedX,
                            manaCostString = kickedCostString,
                            manaCostByTargetCount = kickedCostByTargetCount,
                            autoTapPreview = kickedAutoTapPreview,
                            additionalCostInfo = kickerCostInfo,
                            hasXCost = kickedHasXCost,
                            maxAffordableX = kickedMaxAffordableX,
                            minX = kickedMinX
                        ))
                    }
                }
            }

            if (face != null) continue // the plain cast of a face is offered with the card's other faces

            // If normal cast is not affordable but the optional-cost cast is (unlikely), ensure the
            // normal cast still shows as unaffordable. Priced with no declaration, so a
            // "costs less if it's bargained" reduction doesn't leak into the plain cast.
            val undeclaredPricing = context.costCalculator.priceByTargets(
                state, cardDef, playerId, cardId, withTable = !context.skipAutoTapPreview,
            )
            val undeclaredCost = undeclaredPricing.min
            if (!context.canPayForSpell(state, undeclaredCost, context.paymentFor(cardId))) {
                result.add(LegalAction(
                    actionType = "CastSpell",
                    description = "Cast ${cardComponent.name}",
                    action = CastSpell(playerId, cardId),
                    affordable = false,
                    manaCostString = undeclaredCost.toString(),
                    manaCostByTargetCount = undeclaredPricing.byCountStrings(),
                ))
            }
        }
    }

    /**
     * Enumerates the cleave cast (CR 702.148) for cards with the Cleave keyword. Cleave is an
     * *alternative* cost, so it emits a `CastWithAlternativeCost` legal action tagged
     * [AlternativeCostType.CLEAVE] — mirroring evoke/impending — but as its own pass (like
     * [enumerateKicker]) because paying it removes the bracketed text and can therefore change the
     * spell's legal target set (e.g. Fierce Retribution's "target [attacking] creature" widens to
     * "target creature"). The brackets-removed target requirements come from
     * [com.wingedsheep.sdk.model.CardScript.cleaveTargetRequirements]; when a card declares none, the
     * cleave variant is untargeted or targets identically to the base and this reuses the printed
     * requirements.
     */
    private fun enumerateCleave(
        context: EnumerationContext,
        hand: List<EntityId>,
        result: MutableList<LegalAction>
    ) = enumerateTextChangingAlternativeCost(
        context, hand, result, AlternativeCostType.CLEAVE, "Cleave",
        costOf = { def -> def.keywordAbilities.filterIsInstance<KeywordAbility.Cleave>().firstOrNull()?.cost },
        targetRequirementsOf = { def ->
            def.script.cleaveTargetRequirements.ifEmpty { def.script.targetRequirements }
        },
    )

    /**
     * Enumerates the overload cast (CR 702.96): the same alternative-cost pass as [enumerateCleave],
     * but "target" becomes "each", so the overloaded spell has no target requirements at all
     * (CR 702.96b) — it is castable even when nothing could legally be targeted.
     */
    private fun enumerateOverload(
        context: EnumerationContext,
        hand: List<EntityId>,
        result: MutableList<LegalAction>
    ) = enumerateTextChangingAlternativeCost(
        context, hand, result, AlternativeCostType.OVERLOAD, "Overload",
        costOf = { def -> def.keywordAbilities.filterIsInstance<KeywordAbility.Overload>().firstOrNull()?.cost },
        targetRequirementsOf = { emptyList() },
    )

    /**
     * Enumerates the awaken cast (CR 702.113a): the same alternative-cost pass as [enumerateCleave],
     * but paying it *adds* a target — the awaken ability's "target land you control", after the
     * spell's own targets (CR 702.113b) — so it is offered only while you control a land.
     */
    private fun enumerateAwaken(
        context: EnumerationContext,
        hand: List<EntityId>,
        result: MutableList<LegalAction>
    ) = enumerateTextChangingAlternativeCost(
        context, hand, result, AlternativeCostType.AWAKEN, "Awaken",
        costOf = { def -> def.keywordAbilities.filterIsInstance<KeywordAbility.Awaken>().firstOrNull()?.cost },
        targetRequirementsOf = { def ->
            val awaken = def.keywordAbilities.filterIsInstance<KeywordAbility.Awaken>().first()
            def.script.targetRequirements + awaken.landTarget
        },
    )

    /**
     * One pass over [hand] for a keyword alternative cost whose payment changes the spell's text and
     * therefore its target set (cleave, overload): emits a `CastWithAlternativeCost` action tagged
     * [type], priced at [costOf] and targeted by [targetRequirementsOf] (plus any Aura target).
     */
    private fun enumerateTextChangingAlternativeCost(
        context: EnumerationContext,
        hand: List<EntityId>,
        result: MutableList<LegalAction>,
        type: AlternativeCostType,
        label: String,
        costOf: (com.wingedsheep.sdk.model.CardDefinition) -> com.wingedsheep.sdk.core.ManaCost?,
        targetRequirementsOf: (com.wingedsheep.sdk.model.CardDefinition) -> List<com.wingedsheep.sdk.scripting.targets.TargetRequirement>,
    ) {
        val state = context.state
        val playerId = context.playerId

        for (cardId in hand) {
            val cardComponent = state.getEntity(cardId)?.get<CardComponent>() ?: continue
            if (cardComponent.typeLine.isLand) continue
            if (context.cantCastSpell(cardId)) continue

            val cardDef = context.cardRegistry.getCard(cardComponent.name)?.withCastingCostsOf(state, cardId) ?: continue
            val variantCost = costOf(cardDef) ?: continue

            // Timing — the alternative cost doesn't change when the spell can be cast; instants keep flash timing,
            // sorceries stay sorcery-speed.
            val isInstant = cardComponent.typeLine.isInstant
            val grantedFlash = cardDef.keywords.contains(Keyword.FLASH) || context.castPermissionUtils.hasGrantedFlash(state, cardId, context.playerId)
            if (!isInstant && !grantedFlash && !context.canPlaySorcerySpeed) continue

            // Check cast restrictions
            val castRestrictions = cardDef.script.castRestrictions
            if (castRestrictions.isNotEmpty() && !context.legality.castRestrictionsMet(state, playerId, castRestrictions, cardId)) continue

            // Alternative mana cost (CR 118.9c — mana value is still computed from the printed cost,
            // not this one; only affordability uses it).
            // Target requirements for the text-changed variant — and what it's priced per target by.
            val targetReqs = buildList {
                addAll(targetRequirementsOf(cardDef))
                cardDef.script.castAuraTarget?.let { add(it) }
            }
            val variantPricing = context.costCalculator.priceByTargets(
                state, cardDef, playerId, cardId, baseCost = variantCost, requirements = targetReqs,
                withTable = !context.skipAutoTapPreview,
            )
            val altCost = variantPricing.min
            val variantCostByTargetCount = variantPricing.byCountStrings()
            val canAffordVariant = context.canPayForSpell(state, altCost, context.paymentFor(cardId))
            val variantCostString = altCost.toString()
            val variantAutoTapPreview = if (context.skipAutoTapPreview) null else {
                context.manaSolver.solve(state, playerId, altCost, spellContext = context.paymentFor(cardId), precomputedSources = context.availableManaSources)
                    ?.sources?.map { it.entityId }
            }

            // A cleave cost can itself carry {X} (Lantern Flare — cleave {X}{R}{W}). The printed
            // mode may bind X from board state, but the cleave mode's X is chosen and paid, so the
            // client must be prompted for it. Compute the affordable X ceiling exactly as the
            // printed X-cost path does (available mana minus the fixed portion, divided by the X
            // symbol count). `action.xValue` then flows through validation → payment → resolution
            // unchanged, so the resolving effect's `DynamicAmount.XValue` reads the chosen X.
            val variantHasX = altCost.hasX
            val variantMaxAffordableX: Int? = if (variantHasX) {
                val spellContext = context.paymentFor(cardId)?.copy(hasXInCost = altCost.hasX, costSymbols = altCost.symbols.toSet())
                val availableSources = context.manaSolver.getAvailableManaCount(
                    state, playerId, precomputedSources = context.availableManaSources, spellContext = spellContext
                )
                val fixedCost = context.manaSolver.leastManaOwed(state, playerId, altCost)
                val xSymbolCount = altCost.xCount.coerceAtLeast(1)
                ((availableSources - fixedCost) / xSymbolCount).coerceAtLeast(0)
            } else null

            if (targetReqs.isNotEmpty()) {
                val targetReqInfos = context.targetUtils.buildSpellTargetInfos(state, playerId, targetReqs, cardId)
                if (!context.targetUtils.allRequirementsSatisfied(targetReqInfos)) continue
                val firstReq = targetReqs.first()
                val firstReqInfo = targetReqInfos.first()

                val canAutoSelect = targetReqs.size == 1 &&
                    TargetEnumerationUtils.shouldAutoSelectPlayerTarget(firstReq, firstReqInfo.validTargets)

                if (canAutoSelect) {
                    val autoSelectedTarget = ChosenTarget.Player(firstReqInfo.validTargets.first())
                    result.add(LegalAction(
                        actionType = "CastWithAlternativeCost",
                        description = "$label ${cardComponent.name} ($variantCostString)",
                        action = CastSpell(playerId, cardId, targets = listOf(autoSelectedTarget), useAlternativeCost = true, alternativeCostType = type),
                        affordable = canAffordVariant,
                        manaCostString = variantCostString,
                        manaCostByTargetCount = variantCostByTargetCount,
                        hasXCost = variantHasX,
                        maxAffordableX = variantMaxAffordableX,
                        autoTapPreview = variantAutoTapPreview
                    ))
                } else {
                    result.add(LegalAction(
                        actionType = "CastWithAlternativeCost",
                        description = "$label ${cardComponent.name} ($variantCostString)",
                        action = CastSpell(playerId, cardId, useAlternativeCost = true, alternativeCostType = type),
                        validTargets = firstReqInfo.validTargets,
                        requiresTargets = true,
                        targetCount = firstReqInfo.maxTargets,
                        minTargets = firstReqInfo.minTargets,
                        targetDescription = firstReqInfo.description,
                        targetRequirements = targetReqInfos.surfacedRequirements(),
                        affordable = canAffordVariant,
                        manaCostString = variantCostString,
                        manaCostByTargetCount = variantCostByTargetCount,
                        hasXCost = variantHasX,
                        maxAffordableX = variantMaxAffordableX,
                        autoTapPreview = variantAutoTapPreview
                    ))
                }
            } else {
                result.add(LegalAction(
                    actionType = "CastWithAlternativeCost",
                    description = "$label ${cardComponent.name} ($variantCostString)",
                    action = CastSpell(playerId, cardId, useAlternativeCost = true, alternativeCostType = type),
                    affordable = canAffordVariant,
                    manaCostString = variantCostString,
                    manaCostByTargetCount = variantCostByTargetCount,
                    hasXCost = variantHasX,
                    maxAffordableX = variantMaxAffordableX,
                    autoTapPreview = variantAutoTapPreview
                ))
            }
        }
    }

    /**
     * Whether the caster can pay one non-mana half of an **alternative** casting cost — a card's own
     * evoke ability or a battlefield-granted
     * [com.wingedsheep.sdk.scripting.GrantAlternativeCastingCost] (Conspiracy Unraveler's "collect
     * evidence 10 rather than pay the mana cost").
     *
     * An alternative cost's two halves are one cost, so the path is offered only when *both* are
     * payable. Routed through [SpellCosts.canPayFrom] rather than counting candidates,
     * because a sum-gated cost's pool size says nothing about whether it can be reached.
     */
    private fun canPayAdditionalCostForAlternative(
        context: EnumerationContext,
        state: GameState,
        playerId: EntityId,
        cardId: EntityId,
        cost: AdditionalCost,
    ): Boolean {
        val env = SpellCostEnumeration(context, cardId)
        return SpellCosts.canPayFrom(env, cost, SpellCosts.candidates(env, cost))
    }

    /**
     * The client picker payload for one non-mana half of an alternative casting cost, or null when
     * the cost carries no selection a picker could drive. Companion to
     * [canPayAdditionalCostForAlternative], off the same seam so affordability and the payload can
     * never disagree about which cost is being paid.
     */
    private fun additionalCostInfoForAlternative(
        context: EnumerationContext,
        state: GameState,
        playerId: EntityId,
        cardId: EntityId,
        cost: AdditionalCost,
    ): AdditionalCostData? {
        val env = SpellCostEnumeration(context, cardId)
        return SpellCosts.present(env, cost, SpellCosts.candidates(env, cost))?.second
    }

    /**
     * Builds the AdditionalCostData for the client based on what additional costs the spell requires.
     */
    private fun buildAdditionalCostData(
        additionalCosts: List<AdditionalCost>,
        offer: SpellCostOffer,
        evidenceTargetWeights: Map<EntityId, Int> = emptyMap(),
        state: GameState? = null,
        payerId: EntityId? = null,
        castCardId: EntityId? = null
    ): AdditionalCostData? {
        val collectEvidenceCost = offer.collectEvidenceCost
        val blightVariableCost = offer.blightVariableCost
        val payXLifeCost = offer.payXLifeCost
        // Collect evidence N as a *mandatory* cast cost. Priced through the same resolver every
        // other collect-evidence context uses, so the picker, the reachability gate and the exile
        // can't drift. What is specific here is that the threshold may not be known yet: a
        // target-derived one is published as 0 plus `exileWeightPerTarget`, and the client adds up
        // whichever targets the caster actually chooses (CR 601.2c → 601.2f).
        if (collectEvidenceCost != null && state != null && payerId != null) {
            val dependsOnTargets = com.wingedsheep.engine.handlers.costs.CostAtomAmounts
                .dependsOnTargets(collectEvidenceCost.amount)
            val known = com.wingedsheep.engine.handlers.costs.CostAtomAmounts
                .evaluate(state, collectEvidenceCost.amount)
            val candidates = com.wingedsheep.engine.handlers.costs.CollectEvidenceResolver
                .candidates(state, payerId, excludeCardId = castCardId, predicateEvaluator = predicateEvaluator)
            return com.wingedsheep.engine.handlers.costs.CollectEvidenceResolver
                .costInfo(candidates, known)
                ?.let { info ->
                    if (!dependsOnTargets) info else info.copy(
                        description = "Collect evidence X — exile cards from your graveyard with " +
                            "total mana value equal to the total mana value of this spell's targets",
                        exileWeightPerTarget = evidenceTargetWeights,
                    )
                }
        }
        // "Exile any number of cards from your graveyard with N or more <measure> among them" as a
        // mandatory cast cost: the same resolver prices the picker, the gate and the exile.
        val totalExileCost = additionalCosts.firstNotNullOfOrNull {
            (it as? AdditionalCost.Atom)?.atom as? CostAtom.ExileFromGraveyardForTotal
        }
        if (totalExileCost != null && state != null && payerId != null) {
            return com.wingedsheep.engine.handlers.costs.GraveyardTotalExileResolver
                .costInfo(state, payerId, totalExileCost, excludeCardId = castCardId, predicateEvaluator = predicateEvaluator)
        }
        if (blightVariableCost != null) {
            return AdditionalCostData(
                description = blightVariableCost.description,
                costType = "BlightVariable",
                validBlightTargets = offer.blightVariableCreatures,
                blightVariableMaxX = offer.blightVariableMaxX
            )
        }
        if (payXLifeCost != null) {
            return AdditionalCostData(
                description = payXLifeCost.description,
                costType = "PayXLife",
                payXLifeMaxX = offer.payXLifeMaxX
            )
        }
        // "You may sacrifice any number of Spirits" (Devouring Greed), "tap any number of untapped
        // creatures you control" (Burn at the Stake). With no candidate there is nothing to pick,
        // and a zero-floor cost is paid by choosing none.
        val variablePermanentsCost = offer.variablePermanentsCost
        if (variablePermanentsCost != null && offer.variablePermanentsTargets.isNotEmpty()) {
            return VariablePermanentsCostKind.variableData(variablePermanentsCost, offer.variablePermanentsTargets)
        }
        // Every selection cost the spell carries is offered — "discard a card and sacrifice a
        // creature" asks for both (CR 601.2h). The first leads; the rest ride in `alsoRequired`.
        val selections = buildList {
            val reducingCost = offer.reducingCost
            if (reducingCost != null && offer.reducingCandidates.isNotEmpty()) {
                add(AnyNumberForCostReductionCostKind.data(reducingCost, offer.reducingCandidates, offer.reducingGenericBefore))
            }
            if (offer.sacrificeTargets.isNotEmpty()) {
                val sacCost = additionalCosts.firstNotNullOfOrNull { (it as? AdditionalCost.Atom)?.atom as? CostAtom.Sacrifice }
                add(AdditionalCostData(
                    description = sacCost?.description?.replaceFirstChar { it.uppercase() } ?: "Sacrifice a creature",
                    costType = "SacrificePermanent",
                    validSacrificeTargets = offer.sacrificeTargets,
                    sacrificeCount = sacCost?.count ?: 1
                ))
            }
            if (offer.exileTargets.isNotEmpty()) {
                val exileCostDesc = additionalCosts
                    .filterIsInstance<AdditionalCost.VariableCards>()
                    .firstOrNull { it.action == CardCostAction.EXILE }?.description
                    ?: additionalCosts
                        .firstNotNullOfOrNull { (it as? AdditionalCost.Atom)?.atom as? CostAtom.ExileFrom }
                        ?.description?.replaceFirstChar { it.uppercase() }
                    ?: "Exile cards from your graveyard"
                add(AdditionalCostData(
                    description = exileCostDesc,
                    costType = "ExileFromGraveyard",
                    validExileTargets = offer.exileTargets,
                    exileMinCount = offer.exileMinCount,
                    // A variable exile ("exile X cards") takes any number up to the pool; a fixed
                    // one ("exile a card", a processor's "put a card … from exile") takes exactly
                    // its count, which is all payment validation accepts.
                    exileMaxCount = if (com.wingedsheep.engine.mechanics.cost.spell.SpellCosts.flattenComposites(additionalCosts).any {
                            it is AdditionalCost.VariableCards && it.action == CardCostAction.EXILE
                        }
                    ) offer.exileTargets.size else offer.exileMinCount,
                    countIsX = offer.exileCountIsX,
                ))
            }
            if (offer.discardTargets.isNotEmpty()) {
                val discardCost = additionalCosts.firstNotNullOfOrNull { (it as? AdditionalCost.Atom)?.atom as? CostAtom.Discard }
                add(AdditionalCostData(
                    description = offer.discardDescription
                        ?: discardCost?.description?.replaceFirstChar { it.uppercase() } ?: "Discard a card",
                    costType = "DiscardCard",
                    validDiscardTargets = offer.discardTargets,
                    discardCount = offer.discardCount,
                    discardMaxCount = offer.discardMaxCount,
                    countIsX = offer.discardCountIsX,
                ))
            }
            if (offer.bounceTargets.isNotEmpty()) {
                val bounceCost = additionalCosts.firstNotNullOfOrNull { (it as? AdditionalCost.Atom)?.atom as? CostAtom.ReturnToHand }
                add(AdditionalCostData(
                    description = bounceCost?.description?.replaceFirstChar { it.uppercase() } ?: "Return a permanent you control to its owner's hand",
                    // "BouncePermanent" is the bounce picker's costType everywhere else (activated
                    // abilities, Sneak, Web-slinging); "ReturnToHand" matches no client phase.
                    costType = "BouncePermanent",
                    validBounceTargets = offer.bounceTargets,
                    bounceCount = offer.bounceCount,
                    countIsX = bounceCost?.exactly != null
                ))
            }
            if (offer.tapTargets.isNotEmpty()) {
                val tapCostAtom = additionalCosts.firstNotNullOfOrNull { (it as? AdditionalCost.Atom)?.atom as? CostAtom.TapPermanents }
                add(AdditionalCostData(
                    description = tapCostAtom?.description?.replaceFirstChar { it.uppercase() } ?: "Tap permanents you control",
                    costType = "TapPermanents",
                    validTapTargets = offer.tapTargets,
                    tapCount = offer.tapCount
                ))
            }
            if (offer.revealTargets.isNotEmpty()) {
                val revealCostAtom = additionalCosts.firstNotNullOfOrNull {
                    (it as? AdditionalCost.Atom)?.atom as? CostAtom.RevealFromHand
                }
                add(AdditionalCostData(
                    description = revealCostAtom?.description?.replaceFirstChar { it.uppercase() }
                        ?: "Reveal a card from your hand",
                    costType = "RevealCard",
                    validRevealTargets = offer.revealTargets,
                    revealCount = offer.revealCount
                ))
            }
            val counterPlacementCost = offer.counterPlacementCost
            if (counterPlacementCost != null && offer.counterPlacementTargets.isNotEmpty()) {
                add(PutCountersOnPermanentCostKind.data(counterPlacementCost, offer.counterPlacementTargets))
            }
            if (offer.beholdTargets.isNotEmpty()) {
                val flatCosts = additionalCosts.flatMap { if (it is AdditionalCost.Composite) it.steps else listOf(it) }
                val beholdCost = flatCosts.filterIsInstance<AdditionalCost.Behold>().firstOrNull()
                val chooseCost = flatCosts.filterIsInstance<AdditionalCost.ChooseEntity>().firstOrNull()
                add(AdditionalCostData(
                    description = chooseCost?.description ?: beholdCost?.description ?: "Behold a card",
                    costType = if (chooseCost != null) "ChooseEntity" else "Behold",
                    validBeholdTargets = offer.beholdTargets,
                    beholdCount = offer.beholdCount
                ))
            }
        }
        return selections.firstOrNull()?.copy(alsoRequired = selections.drop(1))
    }

    /**
     * One extra cast action for the non-mana leg of an "… or pay {N}" additional cost
     * ([AdditionalCost.OrPay] / [AdditionalCost.BlightOrPay]):
     * the spell's base cost *without* the alternative mana, plus that leg's own selection prompt.
     * The pay path needs nothing extra — it is the ordinary cast action, whose cost already carries
     * the alternative mana.
     *
     * @property label Parenthesised suffix on the action description ("Sacrifice", "Blight 2", …).
     */
    private data class OrPayPath(
        val label: String,
        val manaCostString: String,
        val manaCostByTargetCount: Map<Int, String>?,
        val autoTapPreview: List<EntityId>?,
        val costInfo: AdditionalCostData,
        /** A cast without paying its mana cost: only the leg's additional costs are owed. */
        val free: Boolean = false,
    )

    /** One permanent's granted alternative cost for a spell ([AlternativeCostType.GRANTED]), priced and labelled. */
    private class GrantedAltOffer(val sourceId: EntityId?, val cost: SelfAltCostResult, val label: String)

    /**
     * Internal data holder for self-alternative cost computation results.
     */
    private data class SelfAltCostResult(
        val manaCostString: String,
        val autoTapPreview: List<EntityId>?,
        val additionalCostInfo: AdditionalCostData?,
        /** The alternative cost per number of different targets, when a modifier counts them. */
        val manaCostByTargetCount: Map<Int, String>? = null,
        /** Button text: the cost, plus whose mana pays it when the alternative restricts that. */
        val label: String = manaCostString,
    )

    /**
     * Internal per-mode enumeration snapshot for modal spells.
     *
     * Captures affordability, additional-cost payability, target infos, and
     * rendering fields for a single printed mode. Shared between the choose-1
     * and choose-N emission paths.
     */
    /**
     * One emit-variant of a modal cast (rule 601.2b). Modal spells whose
     * additional-cost choice changes the number of modes the player must pick
     * (e.g., Pyrrhic Strike: blight path forces choosing every mode) surface as
     * separate `LegalAction`s — one per cost path — each with its own effective
     * `chooseCount`/`minChooseCount`, mana cost, additional-cost info, and
     * description suffix.
     */
    private data class ModalCastVariant(
        val effect: ModalEffect,
        val basePricing: CostCalculator.TargetPricedCost,
        val additionalCostInfo: AdditionalCostData?,
        val manaCostString: String,
        val autoTapPreview: List<EntityId>?,
        val descriptionSuffix: String,
        /** Cast via a "without paying its mana cost" permission ([CastSpell.useWithoutPayingManaCost]). */
        val free: Boolean = false
    )

    /**
     * The mode counts the cast handler will accept for this modal spell under the declaration
     * [declaredCostSlot] (null for a plain, undeclared cast).
     *
     * Thin wrapper over [ModalChooseCounts] — the same authority `CastSpellHandler` validates
     * against — so an advertised cast is one the handler would take. `blightPaid` is always false
     * here: the blight path is declared through `additionalCostPayment` at submit time rather than
     * through a [ChoiceSlot], and the enumerator already surfaces it as its own pre-narrowed
     * [ModalCastVariant].
     */
    private fun effectiveModalChooseCounts(
        context: EnumerationContext,
        modalEffect: ModalEffect,
        cardId: EntityId,
        playerId: EntityId,
        declaredCostSlot: ChoiceSlot?
    ): IntRange = ModalChooseCounts.forCast(
        state = context.state,
        modalEffect = modalEffect,
        cardId = cardId,
        controllerId = playerId,
        declaredCostSlot = declaredCostSlot,
        blightPaid = false,
        conditionEvaluator = context.conditionEvaluator
    )

    private data class ModeEnumeration(
        val modeIndex: Int,
        val mode: Mode,
        val effectiveCost: ManaCost,
        val manaCostString: String,
        val manaCostByTargetCount: Map<Int, String>?,
        val canAffordMana: Boolean,
        val canPayAdditionalCosts: Boolean,
        val additionalCostInfo: AdditionalCostData?,
        val autoTapPreview: List<EntityId>?,
        val targetInfos: List<TargetInfo>,
        val allTargetRequirementsSatisfied: Boolean
    ) {
        /** True when this mode is both payable and has its target requirements satisfied (700.2a). */
        val available: Boolean
            get() = canAffordMana && canPayAdditionalCosts && allTargetRequirementsSatisfied
    }

    /**
     * Compute a [ModeEnumeration] for a single printed mode.
     *
     * Evaluates per-mode cost deltas ([Mode.additionalManaCost]), per-mode additional
     * costs ([Mode.additionalCosts]), and target legality. Always returns an
     * enumeration — callers decide whether `available = false` means "skip this mode"
     * (choose-1) or "offer it greyed-out / non-pickable" (choose-N, rules 700.2a).
     */
    private fun computeModeEnumeration(
        context: EnumerationContext,
        cardId: EntityId,
        playerId: EntityId,
        modeIndex: Int,
        mode: Mode,
        basePricing: CostCalculator.TargetPricedCost,
        cardLevelAdditionalCostInfo: AdditionalCostData?,
        baseAutoTapPreview: List<EntityId>?,
        spellContext: SpellPaymentContext,
        cachedSources: List<ManaSource>,
        // A choose-one mode is the whole selection, so a per-target modifier prices it by its own
        // targets. A choose-N mode is only part of one: [basePricing] is already the cheapest
        // reachable combination, and the combination's targets are priced at cast time.
        priceModeByTargets: Boolean = true,
        // The optional cost [basePricing] includes: reductions reach its mana too.
        declaredCostSlot: ChoiceSlot? = null,
        declaredManaCost: ManaCost? = null,
    ): ModeEnumeration {
        val state = context.state

        // A modifier that reads the spell's targets — counted per target (Hinata, Dawn-Crowned) or a
        // discount for targeting something (Spellwild Ouphe) — prices each mode by its own targets.
        // [basePricing] was priced at the spell's cheapest mode, and target counts only move
        // the generic, so this mode owes the generic difference on top — per target count, too.
        val cardDef = state.getEntity(cardId)?.get<CardComponent>()?.name?.let { context.cardRegistry.getCard(it) }
        val calculator = context.costCalculator.withDeclaredMana(declaredManaCost)
        val modePricing = cardDef?.takeIf { priceModeByTargets && calculator.pricedByTargets(state, it, playerId) }?.let {
            calculator.priceByTargets(state, it, playerId, cardId, requirements = mode.targetRequirements,
                declaredCostSlot = declaredCostSlot)
        }
        val cheapestMode = if (modePricing != null) {
            calculator.priceByTargets(state, cardDef, playerId, cardId, withTable = false,
                declaredCostSlot = declaredCostSlot).open.cmc
        } else null
        val baseEffectiveCost = basePricing.min
        val modeExtraManaCost = mode.additionalManaCost?.let(ManaCost::parse)
        // The offer's own cost for a target set priced at [cost], with the mode's mana on top.
        fun offered(cost: ManaCost) = context.costCalculator
            .increaseGenericCost(basePricing.open, cost.cmc - (cheapestMode ?: cost.cmc))
            .let { if (modeExtraManaCost != null) it + modeExtraManaCost else it }
        val offeredPricing = (modePricing ?: basePricing).adjusted(::offered)
        val modeEffectiveCost = offeredPricing.min
        val modeCostByTargetCount = if (context.skipAutoTapPreview || modePricing == null) null else offeredPricing.byCountStrings()
        val modeChangesCost = modeExtraManaCost != null || modeEffectiveCost != baseEffectiveCost
        val canAffordMana = if (modeChangesCost) {
            context.manaSolver.canPay(
                state, playerId, modeEffectiveCost,
                spellContext = spellContext,
                precomputedSources = cachedSources
            )
        } else {
            true // base cost already checked upstream
        }

        val modeAdditionalCosts = mode.additionalCosts
        val modeOffer = SpellCostOffer()
        val canPayAdditionalCosts = modeAdditionalCosts == null ||
            SpellCosts.enumerateAll(SpellCostEnumeration(context, cardId), modeAdditionalCosts, modeOffer)

        val modeCostInfo = if (modeAdditionalCosts != null) {
            // A forage additional cost on a mode (e.g. Feed the Cycle's forage mode) surfaces the
            // forage cost picker so the player chooses which cards to exile / Food to sacrifice,
            // rather than the cost resolving silently. Prefer the exile mode when both are payable.
            if (modeAdditionalCosts.any { it is AdditionalCost.Forage }) {
                com.wingedsheep.engine.handlers.costs.ForageCostResolver.costInfos(
                    com.wingedsheep.engine.handlers.costs.ForageCostResolver.candidates(state, playerId)
                ).firstOrNull()
            } else {
                buildAdditionalCostData(modeAdditionalCosts, modeOffer)
            }
        } else {
            cardLevelAdditionalCostInfo
        }

        val modeManaCostString = modeEffectiveCost.toString()
        val modeAutoTapPreview = if (context.skipAutoTapPreview) null
        else if (modeChangesCost) {
            context.manaSolver.solve(state, playerId, modeEffectiveCost, spellContext = context.paymentFor(cardId), precomputedSources = cachedSources)
                ?.sources?.map { it.entityId }
        } else {
            baseAutoTapPreview
        }

        val modeTargetReqs = mode.targetRequirements
        val modeTargetInfos = if (modeTargetReqs.isNotEmpty()) {
            context.targetUtils.buildSpellTargetInfos(state, playerId, modeTargetReqs, cardId,
                wholeAnnouncement = priceModeByTargets)
        } else {
            emptyList()
        }
        val allTargetRequirementsSatisfied = modeTargetReqs.isEmpty() ||
            context.targetUtils.allRequirementsSatisfied(modeTargetInfos)

        return ModeEnumeration(
            modeIndex = modeIndex,
            mode = mode,
            effectiveCost = modeEffectiveCost,
            manaCostString = modeManaCostString,
            manaCostByTargetCount = modeCostByTargetCount,
            canAffordMana = canAffordMana,
            canPayAdditionalCosts = canPayAdditionalCosts,
            additionalCostInfo = modeCostInfo,
            autoTapPreview = modeAutoTapPreview,
            targetInfos = modeTargetInfos,
            allTargetRequirementsSatisfied = allTargetRequirementsSatisfied
        )
    }

    // =========================================================================
    // Split face (CR 709)
    // =========================================================================

    // =========================================================================
    // Secondary spell face (Adventure CR 715 / modal DFC CR 712)
    // =========================================================================

    /**
     * Emit a [LegalAction] for casting the secondary spell face of an Adventure or modal DFC card
     * from hand. The card's primary (creature) face is enumerated by the surrounding loop's normal
     * cast path; this method only adds the alternative-characteristics cast that uses
     * [CastSpell.faceIndex] = 0.
     *
     * Supports mana cost (including an {X} in the face's own cost), instant/sorcery timing, and
     * per-face target requirements. The face's own additional costs (Allure of Power's "sacrifice
     * a creature") gate the offer and ride on it as the same [AdditionalCostData] picker the
     * primary cast publishes — only the face is evaluated (CR 715.3a / 720.3a).
     *
     * @param primaryFaceAffordable Whether the card's primary (creature) face is affordable.
     *        When the secondary face is unaffordable but the primary is affordable, a grayed-out
     *        placeholder for the secondary face is still emitted so the drag-to-play menu shows
     *        both faces.
     * @return True if an *affordable* secondary-face cast was emitted. The caller uses this to
     *        decide whether to emit a grayed-out placeholder for an unaffordable primary face.
     */
    /**
     * Offer the **back** face of a modal DFC whose back is a permanent (CR 712.11b) as a second
     * cast option from hand — Jennifer Walters // The Sensational She-Hulk and the rest of the
     * Marvel Super Heroes hero cycle.
     *
     * Deliberately shaped like `CastFromZoneEnumerator.enumerateDisturb`, because it is the same
     * engine path: the card goes on the stack **transformed**, so everything except the cost is
     * read off the back face — its card types decide the timing (CR 712.11c: only the face being
     * cast is evaluated), its target requirements and `auraTarget` decide what must be chosen, and
     * its name labels the offer, since the player is picking "cast The Sensational She-Hulk", not
     * "cast Jennifer Walters". The cost is that face's own printed mana cost (CR 712.8f gives a
     * modal back face its own mana value), run through the same battlefield cost-modifier pipeline
     * as any other cast.
     *
     * Casting the back face grants no timing permission of its own, so a permanent back is
     * sorcery-speed unless it has flash, its own or granted to that face.
     *
     * The caller has already applied the two whole-card gates — `cantCastSpell` and the front-face
     * `castRestrictions` — and skipped this card entirely if either failed, so neither is re-checked
     * here. Per CR 712.11c only the face being cast is evaluated, so a back face with a cast
     * restriction of its own would need its own check; none of the cycle has one.
     */
    private fun enumerateModalBackFace(
        context: EnumerationContext,
        cardId: EntityId,
        cardDef: CardDefinition,
        result: MutableList<LegalAction>,
    ) {
        val back = ModalDfcCasts.castFace(cardDef) ?: return
        val state = context.state
        val playerId = context.playerId

        if (!context.castTimingAllows(cardId, back)) return

        val description = "Cast ${back.name}"
        val backAction = CastSpell(
            playerId, cardId,
            useAlternativeCost = true,
            alternativeCostType = AlternativeCostType.MODAL_BACK_FACE
        )

        // Only the back face is evaluated (CR 712.11c), so modifiers judge the back, not the front.
        val pricing = context.costCalculator.priceByTargets(
            state, back, playerId, cardId, withTable = !context.skipAutoTapPreview, card = cardDef,
        )
        val effectiveCost = pricing.min
        val costString = effectiveCost.toString()
        val costByTargetCount = pricing.byCountStrings()

        val canAfford = context.canPayForSpell(state, effectiveCost, context.paymentForFace(cardId, back))
        if (!canAfford) {
            // Surface it grayed out rather than dropping it: both faces belong in the
            // drag-to-play menu so the choice is deliberate (same reasoning as a spell back).
            result.add(
                LegalAction(
                    actionType = "CastModalBackFace",
                    description = description,
                    action = backAction,
                    affordable = false,
                    manaCostString = costString,
                    manaCostByTargetCount = costByTargetCount,
                    sourceZone = "HAND"
                )
            )
            return
        }

        val targetReqs = buildList {
            addAll(back.script.targetRequirements)
            back.script.castAuraTarget?.let { add(it) }
        }
        val autoTapPreview = if (context.skipAutoTapPreview) null else {
            context.manaSolver
                .solve(state, playerId, effectiveCost, spellContext = context.paymentForFace(cardId, back), precomputedSources = context.availableManaSources)
                ?.sources?.map { it.entityId }
        }

        if (targetReqs.isEmpty()) {
            result.add(
                LegalAction(
                    actionType = "CastModalBackFace",
                    description = description,
                    action = backAction,
                    manaCostString = costString,
                    manaCostByTargetCount = costByTargetCount,
                    autoTapPreview = autoTapPreview,
                    sourceZone = "HAND"
                )
            )
            return
        }

        val targetInfos = context.targetUtils.buildSpellTargetInfos(state, playerId, targetReqs, cardId)
        if (!context.targetUtils.allRequirementsSatisfied(targetInfos)) return
        val firstInfo = targetInfos.first()
        result.add(
            LegalAction(
                actionType = "CastModalBackFace",
                description = description,
                action = backAction,
                validTargets = firstInfo.validTargets,
                requiresTargets = true,
                targetCount = firstInfo.maxTargets,
                minTargets = firstInfo.minTargets,
                targetDescription = firstInfo.description,
                targetRequirements = targetInfos.surfacedRequirements(),
                manaCostString = costString,
                manaCostByTargetCount = costByTargetCount,
                autoTapPreview = autoTapPreview,
                sourceZone = "HAND"
            )
        )
    }

    private fun enumerateSecondaryFace(
        context: EnumerationContext,
        cardId: EntityId,
        cardDef: CardDefinition,
        cardComponent: CardComponent,
        result: MutableList<LegalAction>,
        primaryFaceAffordable: Boolean,
    ): Boolean {
        val state = context.state
        val playerId = context.playerId
        val face = cardDef.cardFaces.firstOrNull() ?: return false
        state.getEntity(playerId) ?: return false
        if (!context.legality.castRestrictionsMet(state, playerId, face.script.castRestrictions, cardId)) return false

        val faceDef = context.costCalculator.faceCharacteristics(cardDef, face)
        if (!context.castTimingAllows(cardId, faceDef)) return false

        // Priced as the face alone (CR 715.3b), by the face's own target count.
        val pricing = context.costCalculator.priceByTargets(
            state, faceDef, playerId, cardId,
            withTable = !context.skipAutoTapPreview, card = cardDef,
        )
        val cachedSources = context.availableManaSources
        // The face's own additional costs, enumerated like the primary cast's: an unpayable one
        // makes the face uncastable, a payable one publishes its picker on the offer.
        val faceCosts = face.script.additionalCosts + ManaSymbolCosts.spell(state, faceDef.manaCost)
        val costOffer = SpellCostOffer()
        val costsPayable = SpellCosts.enumerateAll(SpellCostEnumeration(context, cardId), faceCosts, costOffer)
        // The face's own "costs {N} less for each … this way" discount (Awaken the Blood Avatar),
        // at its largest — the same affordability bound the primary cast uses.
        val offerReduction = maxOfferReduction(context, costOffer)
        val offeredPricing = pricing.reducedBy(offerReduction)
        val effectiveCost = offeredPricing.min
        val costByTargetCount = offeredPricing.byCountStrings()
        val costInfo = if (costsPayable && faceCosts.isNotEmpty()) {
            buildAdditionalCostData(faceCosts, costOffer, state = state, payerId = playerId, castCardId = cardId)
        } else null
        // Same payment context `CastSpellHandler.validatePayment` builds for this cast, so
        // conditional mana ("spend only to cast …") is judged identically on both sides and the
        // X ceiling below can never offer more than validation will accept.
        val spellContext = context.paymentFor(cardId, cardComponent)
        // Relaxed for payment only: the offer keeps showing the printed cost.
        val payableCost = context.castPermissionUtils.relaxSpellCostColorsIfAny(
            state, playerId, cardId, effectiveCost, CastSpell(playerId, cardId, faceIndex = 0)
        )
        val canAfford = costsPayable && (context.canPayForSpell(state, effectiveCost, spellContext) ||
            payableCost != effectiveCost && context.canPayForSpell(state, payableCost, spellContext))
        if (!canAfford) {
            // Secondary face is unaffordable. If the primary face is affordable, still surface
            // this face as a grayed-out option so the drag-to-play menu presents both and the
            // player can choose deliberately or cancel (rather than auto-firing the primary).
            if (primaryFaceAffordable) {
                result.add(
                    LegalAction(
                        actionType = "CastSpell",
                        description = "Cast ${face.name}",
                        action = CastSpell(playerId, cardId, faceIndex = 0),
                        affordable = false,
                        manaCostString = effectiveCost.toString(),
                        manaCostByTargetCount = costByTargetCount,
                    )
                )
            }
            return false
        }

        val targetReqs = face.script.targetRequirements
        val autoTapPreview = if (context.skipAutoTapPreview) null else {
            context.manaSolver
                .solve(state, playerId, payableCost, spellContext = context.paymentFor(cardId), precomputedSources = cachedSources)
                ?.sources?.map { it.entityId }
        }
        val manaCostString = effectiveCost.toString()

        // {X} in the *face's* mana cost (An Unexpected Party // At the Door — "{X}{2}{W}, Create X
        // 2/2 red Dwarf creature tokens"). Without these two fields the client never opens the
        // X picker, so the face casts at X = 0 and the spell does nothing. The ceiling is the
        // plain-mana one the primary cast path computes; convoke/delve/waterbend are not wired
        // for secondary faces, so none of their ceiling contributions apply here.
        val hasXCost = effectiveCost.hasX
        val maxAffordableX: Int? = if (hasXCost) {
            val availableSources = context.manaSolver.getAvailableManaCount(
                state, playerId, precomputedSources = cachedSources, spellContext = spellContext
            )
            context.costCalculator.maxAffordableX(
                state, faceDef, playerId, cardId,
                payable = availableSources - context.manaSolver.leastManaOwed(state, playerId, effectiveCost), xCount = effectiveCost.xCount,
            )
        } else null

        if (targetReqs.isEmpty()) {
            result.add(
                LegalAction(
                    actionType = "CastSpell",
                    description = "Cast ${face.name}",
                    action = CastSpell(playerId, cardId, faceIndex = 0),
                    hasXCost = hasXCost,
                    maxAffordableX = maxAffordableX,
                    manaCostString = manaCostString,
                    manaCostByTargetCount = costByTargetCount,
                    autoTapPreview = autoTapPreview,
                    additionalCostInfo = costInfo,
                )
            )
            return true
        }

        val targetInfos = context.targetUtils.buildSpellTargetInfos(state, playerId, targetReqs, cardId)
        if (!context.targetUtils.allRequirementsSatisfied(targetInfos)) return false
        val firstInfo = targetInfos.first()
        result.add(
            LegalAction(
                actionType = "CastSpell",
                description = "Cast ${face.name}",
                action = CastSpell(playerId, cardId, faceIndex = 0),
                validTargets = firstInfo.validTargets,
                requiresTargets = true,
                targetCount = firstInfo.maxTargets,
                minTargets = firstInfo.minTargets,
                targetDescription = firstInfo.description,
                targetRequirements = targetInfos.surfacedRequirements(),
                xConstrainsTargetManaValue = firstInfo.xConstrainsManaValue,
                xConstrainsTargetManaValueExactly = firstInfo.xConstrainsManaValueExactly,
                xConstrainsTargetPower = firstInfo.xConstrainsPower,
                xConstrainsTargetPowerAtMost = firstInfo.xConstrainsPowerAtMost,
                xConstrainsTargetCount = firstInfo.xConstrainsCount,
                xConstrainsTargetCountExactly = firstInfo.xConstrainsCountExactly,
                hasXCost = hasXCost,
                maxAffordableX = maxAffordableX,
                manaCostString = manaCostString,
                manaCostByTargetCount = costByTargetCount,
                autoTapPreview = autoTapPreview,
                additionalCostInfo = costInfo,
            )
        )
        return true
    }
}

/**
 * A hand card castable right now only through flash-carrying alternative costs: the casts added
 * from [fromIndex] on that aren't one of [flashTypes] are pruned once the card is done.
 */
private class AltFlashOnly(val cardId: EntityId, val fromIndex: Int, val flashTypes: Set<AlternativeCostType>)

/** A kicked (or otherwise optional-cost-declared) cast's price, by target count. */
internal class KickedCastPricing(
    val pricing: CostCalculator.TargetPricedCost,
    /** Generic reductions left to cover X after paying the fixed part of the cost. */
    val xCredit: Int,
    /** The kicked spell's target requirements — its kicker targets when it has them, plus an Aura target. */
    val targetRequirements: List<com.wingedsheep.sdk.scripting.targets.TargetRequirement>,
) {
    val cost: ManaCost get() = pricing.min
    val costByTargetCount: Map<Int, String>? get() = pricing.byCountStrings()
}

/**
 * Price a cast that declares [declaredSlot] (kicker, bargain, offspring, …) against the kicked
 * spell's own target requirements. Include [kickedManaCost] before applying reductions to the
 * total cost. Shared by the hand and other-zone kicker offers.
 */
internal fun priceKickedCast(
    context: EnumerationContext,
    cardId: EntityId,
    cardDef: CardDefinition,
    declaredSlot: ChoiceSlot?,
    kickedManaCost: ManaCost?,
    fromZone: com.wingedsheep.sdk.core.Zone? = null,
    baseCost: ManaCost = cardDef.manaCost,
    castUsing: Keyword? = null,
): KickedCastPricing {
    val state = context.state
    val playerId = context.playerId
    val script = cardDef.script
    val ownTargets = script.kickerTargetRequirements.takeIf { declaredSlot.usesOptionalSpellText && it.isNotEmpty() }
        ?: script.targetRequirements
    val targetReqs = ownTargets + listOfNotNull(script.castAuraTarget)
    fun priceAt(x: Int?) = context.costCalculator.withDeclaredMana(
        if (x == null) kickedManaCost else kickedManaCost?.withXAs(x)
    ).priceByTargets(
        state, cardDef, playerId, cardId, baseCost = if (x == null) baseCost else baseCost.withXAs(x),
        requirements = targetReqs.ifEmpty { null }, withTable = x == null && !context.skipAutoTapPreview,
        fromZone = fromZone, declaredCostSlot = declaredSlot, castUsing = castUsing,
    )
    val pricing = priceAt(null)
    // The reductions reach a printed {X} and a kicker's alike; X that must stay apart takes none.
    val credit = if (script.xManaRestriction.isEmpty()) context.costCalculator.xCredit(pricing.min) { priceAt(it).min } else pricing.shortfall
    return KickedCastPricing(pricing, credit, targetReqs)
}

/**
 * The largest generic discount [offer]'s "costs {N} less for each … this way" cost can give.
 * A candidate that is itself a counted mana source (a mana dork tapped or sacrificed for the
 * discount) can't also make its mana, so it is worth N − 1 over the sources already counted.
 */
internal fun maxOfferReduction(context: EnumerationContext, offer: SpellCostOffer): Int {
    val reducingCost = offer.reducingCost ?: return 0
    if (offer.reducingCandidates.isEmpty()) return 0
    val manaSourceIds = context.availableManaSources.mapTo(HashSet()) { it.entityId }
    val sourceCandidates = offer.reducingCandidates.count { it in manaSourceIds }
    return (offer.reducingCandidates.size - sourceCandidates) * reducingCost.reductionPerUnit +
        sourceCandidates * (reducingCost.reductionPerUnit - 1).coerceAtLeast(0)
}

/**
 * Whether [costs] can be paid, and the picker the cast offer publishes for them. Every leaf of a
 * combined cost has its own selection channel and affordability gate: the first leaf's picker
 * leads, the rest ride in `alsoRequired` (CR 601.2h pays them all).
 */
internal fun additionalCostPresentation(
    env: SpellCostEnumeration,
    costs: List<AdditionalCost>,
): Pair<Boolean, AdditionalCostData?> {
    val leaves = SpellCosts.flattenComposites(costs)
    // Enumeration aggregates life and player-counter payments across the complete cost.
    var payable = SpellCosts.enumerateAll(env, leaves, SpellCostOffer())
    val selections = leaves.mapNotNull { leaf ->
        val candidates = SpellCosts.candidates(env, leaf)
        if (!SpellCosts.canPayFrom(env, leaf, candidates)) payable = false
        SpellCosts.present(env, leaf, candidates)?.second
    }
    // A filtered discard and another discard can draw on overlapping pools. Every slot
    // needs a different card, even when each picker alone has enough candidates.
    if (payable && selections.size > 1) {
        val discards = selections.filter { it.discardCount > 0 }
        if (discards.size > 1) {
            val slots = discards.flatMap { cost -> List(cost.discardCount) { cost.validDiscardTargets } }
            payable = BipartiteMatching.canSaturateLeft(slots.indices.toList(), slots.flatten().distinct()) { i, card ->
                card in slots[i]
            }
        }
    }
    return payable to selections.firstOrNull()?.copy(alsoRequired = selections.drop(1))
}
