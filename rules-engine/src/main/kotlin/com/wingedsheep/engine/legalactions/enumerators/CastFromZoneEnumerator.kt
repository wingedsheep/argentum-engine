package com.wingedsheep.engine.legalactions.enumerators

import com.wingedsheep.engine.mechanics.mana.CostCalculator
import com.wingedsheep.engine.mechanics.GraveyardPlay
import com.wingedsheep.engine.mechanics.cost.ManaSymbolCosts
import com.wingedsheep.engine.handlers.effects.AnnouncedDivision
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.mechanics.BeamMeUp
import com.wingedsheep.engine.mechanics.withCastingCostsOf
import com.wingedsheep.engine.state.LifePaymentPurpose

import com.wingedsheep.engine.state.components.battlefield.controlledActiveStaticAbilities
import com.wingedsheep.engine.handlers.actions.spell.chosenKickersLabel
import com.wingedsheep.engine.handlers.actions.spell.DistinctColorX
import com.wingedsheep.sdk.scripting.XManaPayment
import com.wingedsheep.engine.handlers.actions.spell.usesOptionalSpellText
import com.wingedsheep.engine.handlers.actions.spell.optionalCostDeclarations
import com.wingedsheep.engine.handlers.actions.spell.optionalCostsManaPaid
import com.wingedsheep.engine.legalactions.surfacedRequirements
import com.wingedsheep.engine.handlers.TargetingSourceType
import com.wingedsheep.engine.mechanics.cost.PlayerCounterPayment
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.core.AlternativeCostType
import com.wingedsheep.engine.state.ComponentContainer
import com.wingedsheep.sdk.model.CardLayout
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.engine.state.permissions.MayPlayPermission
import com.wingedsheep.engine.state.permissions.StaticMayPlayGrants
import com.wingedsheep.engine.mechanics.AlternativeFaceCasts
import com.wingedsheep.engine.mechanics.ModalDfcCasts
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.GraveyardCastRiderSelection
import com.wingedsheep.engine.core.PlayLand
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.legalactions.ActionEnumerator
import com.wingedsheep.engine.legalactions.AdditionalCostData
import com.wingedsheep.engine.legalactions.ConvokeCreatureData
import com.wingedsheep.engine.legalactions.DelveCardData
import com.wingedsheep.engine.legalactions.EnumerationContext
import com.wingedsheep.engine.legalactions.LegalAction
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.state.components.battlefield.MayCastFromGraveyardUsedThisTurnComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.CommanderComponent
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.engine.state.permissions.activeMayPlayFor
import com.wingedsheep.engine.state.permissions.hasMayPlayFor
import com.wingedsheep.engine.state.permissions.oncePerTurnGranterToSpend
import com.wingedsheep.engine.state.components.player.MayCastCreaturesFromGraveyardWithForageComponent
import com.wingedsheep.engine.state.components.identity.PlayWithAdditionalCostComponent
import com.wingedsheep.engine.state.components.identity.PlayWithCostIncreaseComponent
import com.wingedsheep.engine.state.components.identity.PlayWithFixedAlternativeManaCostComponent
import com.wingedsheep.engine.state.components.identity.PlayWithoutPayingCostComponent
import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.legalactions.utils.TargetEnumerationUtils
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.GrantMayCastFromLinkedExile
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.AdditionalCost
import com.wingedsheep.sdk.scripting.costs.CostAtom
import com.wingedsheep.sdk.scripting.CastThisWayExile
import com.wingedsheep.sdk.scripting.ChoiceSlot
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.MayCastFromGraveyard
import com.wingedsheep.engine.state.components.identity.emblemStaticAbilitiesOf
import com.wingedsheep.sdk.scripting.MayCastSelfFromZones
import com.wingedsheep.engine.handlers.actions.spell.CastAdditionalCosts
import com.wingedsheep.engine.handlers.actions.spell.CastCostTotaller
import com.wingedsheep.engine.handlers.actions.spell.CastSourceRoute
import com.wingedsheep.engine.handlers.actions.spell.CastZoneResolver
import com.wingedsheep.engine.mechanics.FaceDownSpell
import com.wingedsheep.engine.mechanics.mana.AlternativePaymentHandler
import com.wingedsheep.engine.mechanics.DisturbCasts
import com.wingedsheep.engine.mechanics.FlashTypeGrants
import com.wingedsheep.engine.mechanics.FlashbackGrants
import com.wingedsheep.engine.mechanics.AftermathCasts
import com.wingedsheep.engine.mechanics.CastCharacteristics
import com.wingedsheep.engine.mechanics.cost.spell.CostLeg
import com.wingedsheep.engine.mechanics.cost.spell.CostLegs
import com.wingedsheep.engine.mechanics.HarmonizeGrants
import com.wingedsheep.engine.mechanics.cost.spell.SpellCostEnumeration
import com.wingedsheep.engine.mechanics.cost.spell.SpellCostOffer
import com.wingedsheep.engine.mechanics.cost.spell.SpellCosts
import com.wingedsheep.engine.mechanics.MayhemGrants
import com.wingedsheep.engine.mechanics.EscapeCasts
import com.wingedsheep.engine.mechanics.WarpGrants
import com.wingedsheep.engine.mechanics.mana.SpellPaymentContext
import com.wingedsheep.engine.mechanics.mana.spellPaymentContextFor
import com.wingedsheep.engine.mechanics.mana.spellSubtypesOf
import com.wingedsheep.engine.mechanics.mana.TapForGeneric
import com.wingedsheep.engine.state.components.stack.ChosenTarget

/**
 * Enumerates spells and lands castable/playable from non-hand zones:
 * - Top of library (PlayFromTopOfLibrary, CastSpellTypesFromTopOfLibrary)
 * - Exile (MayPlayPermission on the GameState)
 * - Linked exile (GrantMayCastFromLinkedExile)
 * - Intrinsic zone cast (MayCastSelfFromZones, e.g. Squee)
 * - Graveyard permanents (MayPlayPermanentsFromGraveyard, e.g. Muldrotha)
 */
class CastFromZoneEnumerator(
    private val predicateEvaluator: PredicateEvaluator
) : ActionEnumerator {

    override fun enumerate(context: EnumerationContext): List<LegalAction> =
        com.wingedsheep.engine.mechanics.StickerKicker.offers(context, ::enumeratePriced)

    private fun enumeratePriced(context: EnumerationContext): List<LegalAction> = offerEachCostLeg(context, enumerateRoutes(context))

    /**
     * A spell with an either/or additional cost (Eaten Alive's "sacrifice a creature or pay {3}{B}")
     * is offered once per way of paying it, as a hand cast is: the routes run again for each leg, so
     * its mana, affordability and picker are that leg's. A leg that can't be paid is left out, unless
     * none can; then the first stands for the card, greyed.
     */
    private fun offerEachCostLeg(context: EnumerationContext, offers: List<LegalAction>): List<LegalAction> {
        fun legsOf(offer: LegalAction): List<CostLeg> {
            val action = (offer.action as? CastSpell)?.takeIf { !it.castFaceDown } ?: return emptyList()
            val card = context.state.getEntity(action.cardId)?.get<CardComponent>() ?: return emptyList()
            val definition = context.cardRegistry.getCard(card.cardDefinitionId)?.withCastingCostsOf(context.state, action.cardId) ?: return emptyList()
            return CostLegs.of(CastCharacteristics.scriptForCast(definition, action).additionalCosts)
        }
        val legCount = offers.maxOfOrNull { legsOf(it).size } ?: 0
        if (legCount <= 1) return offers

        val perLeg = (0 until legCount).flatMap { index ->
            val legContext = context.withCostLeg(index)
            enumerateRoutes(legContext).mapNotNull { offer ->
                val leg = legsOf(offer).takeIf { it.size > 1 }?.getOrNull(index) ?: return@mapNotNull null
                val action = offer.action as CastSpell
                val label = legLabel(SpellCostEnumeration(legContext, action.cardId), leg)
                action to offer.copy(
                    description = if (label == null) offer.description else "${offer.description} ($label)",
                    action = action.copy(additionalCostChoices = action.additionalCostChoices + leg.choices),
                )
            }
        }
        return offers.filter { legsOf(it).size <= 1 } +
            perLeg.groupBy({ it.first }, { it.second }).values.flatMap { legs ->
                legs.filter { it.affordable }.ifEmpty { legs.take(1) }
            }
    }

    /** What [leg] pays, as the suffix of its offer ("Sacrifice", "Blight 2"); null for the mana. */
    private fun legLabel(env: SpellCostEnumeration, leg: CostLeg): String? = buildList {
        leg.blight?.let { add("Blight ${it.blightAmount}") }
        leg.insteadOfMana.mapNotNullTo(this) { SpellCosts.present(env, it, SpellCosts.candidates(env, it))?.first }
        leg.options.mapTo(this) { it.description.replaceFirstChar(Char::uppercase) }
    }.joinToString(", ").ifEmpty { null }

    private fun enumerateRoutes(context: EnumerationContext): List<LegalAction> {
        val result = mutableListOf<LegalAction>()
        val state = context.state
        val playerId = context.playerId

        // Hand casts for a keyword alternative cost — Avatar's Wrath's hand-only restriction below
        // doesn't reach them.
        enumerateDash(context, result)
        enumerateSurge(context, result)
        enumerateProwl(context, result)

        // Avatar's Wrath: "your opponents can't cast spells from anywhere other than their hands."
        // Every path this enumerator offers is a non-hand cast (library top, exile, linked exile,
        // graveyard, flashback, harmonize, command zone), so suppress the whole enumerator while
        // the player is restricted to hand-only casting. Hand casts (CastSpellEnumerator) are
        // unaffected; CastSpellHandler re-checks this authoritatively.
        if (context.restrictedToHandCasting) return result

        // Every library whose top card a permission opens: the player's own, plus any other player's
        // under a permission scoped to that library (Xanathar, Guild Kingpin).
        for (libraryOwnerId in context.state.turnOrder) {
            enumerateTopOfLibrary(context, result, libraryOwnerId)
        }
        val zones = CastZoneResolver(context.cardRegistry, context.conditionEvaluator, context.legality)
        val linkedExileCardIds = enumerateExileCards(context, result, zones)
        enumerateLinkedExile(context, result, linkedExileCardIds)
        enumerateIntrinsicZoneCast(context, result, linkedExileCardIds)
        enumerateGraveyardPermanents(context, result)
        enumerateGraveyardCreaturesWithForage(context, result)
        enumerateFlashback(context, result)
        enumerateBeamMeUp(context, result)
        enumerateAftermath(context, result)
        enumerateHarmonize(context, result)
        enumerateMayhem(context, result)
        enumerateEscape(context, result)
        enumerateDisturb(context, result)
        enumerateGraveyardCast(context, result)
        enumerateWarp(context, result)
        enumerateBlitz(context, result)
        enumerateCommandZone(context, result)
        enumerateKickerForZoneCasts(context, result, zones)

        offerTopLibraryRiderChoice(context, zones, result)

        val costs = com.wingedsheep.engine.handlers.actions.spell.CastAdditionalCosts(
            context.cardRegistry, context.costCalculator, zones, context.predicateEvaluator
        )
        // Improvise on a cast from exile, the graveyard or the command zone — printed, or granted
        // (Archway of Innovation's "the next spell you cast this turn has improvise" applies from
        // any zone) — gets the same tap-to-help metadata as a hand cast.
        return applyImproviseMetadata(context, withPaymentHelp(context, expandLifeGainRecipient(context, result.flatMap { expandExileDefinedX(context, it) ?: listOf(it) })), creditAffordability = true).map { offer ->
            val action = offer.action as? CastSpell ?: return@map offer
            val card = state.getEntity(action.cardId)?.get<CardComponent>() ?: return@map offer
            val cardDef = context.cardRegistry.getCard(card.cardDefinitionId)?.withCastingCostsOf(state, action.cardId)
            val owed = costs.owedAdditionalCosts(state, action, cardDef)
            val counterMaxX = SpellCosts.additionalCostMaxX(
                SpellCostEnumeration(context, action.cardId), owed, manaHasX = offer.hasXCost,
                beside = cardDef?.takeIf { !offer.hasXCost }?.let { CastCharacteristics.costsBesidePrintedX(it, action) },
            )
            val hasXCost = offer.hasXCost || counterMaxX != null
            val payableX = listOfNotNull(offer.maxAffordableX.takeIf { offer.hasXCost }, counterMaxX).minOrNull()
            // A flash that hangs on the announced X (Silver Scrutiny) caps it outside sorcery speed,
            // as it does for a hand cast, unless the permission to play the card gives flash itself.
            val flashHangsOnX = payableX != null && !context.canPlaySorcerySpeed && action.faceIndex == null &&
                cardDef?.script?.conditionalFlash != null && !card.typeLine.isInstant && !FlashTypeGrants.hasPrintedFlash(state, action.cardId, cardDef) &&
                state.activeMayPlayFor(action.cardId, playerId, context.conditionEvaluator, context.cardRegistry).none { it.asThoughFlash }
            val maxAffordableX = if (flashHangsOnX) {
                context.castPermissionUtils.maxFlashX(state, action.cardId, playerId, payableX) ?: payableX
            } else payableX
            // "If you cast this spell this way, X can't be 0" (Light Up the Night): the flashback
            // route floors X, so an offer whose ceiling is below the floor can't be cast.
            val minX = maxOf(offer.minX, action.flashbackAbility?.minimumXValue ?: 0)
            // "Spend only mana produced by <sources> to cast this spell" (Myr Superion): re-judge the
            // offer's mana inside the restricted view the handler pays in, so a cast from another
            // zone isn't offered on mana it can't spend.
            val restrictedView = cardDef?.script?.castManaSources
                ?.takeIf { !action.useWithoutPayingManaCost }
                ?.let { sources ->
                    com.wingedsheep.engine.mechanics.mana.ManaSourceRestrictedPayment.open(
                        state, playerId, sources,
                        com.wingedsheep.engine.handlers.EffectContext(sourceId = action.cardId, controllerId = playerId),
                        context.predicateEvaluator,
                    ).state
                }
            val restrictedCost = offer.manaCostString?.let { com.wingedsheep.sdk.core.ManaCost.parse(it) }
                ?.takeIf { restrictedView != null && !it.isEmpty() }
            val sourceRestrictedAffordable = restrictedCost == null ||
                (cardDef?.script?.castManaSources == GameObjectFilter.None &&
                    restrictedCost.reduceByConvoke(offer.convokeCreatures.orEmpty().map { it.colors })
                        .reduceGeneric(offer.delveCards.orEmpty().size).isEmpty()) ||
                context.manaSolver.canPay(restrictedView!!, playerId, restrictedCost, spellContext = context.paymentFor(action.cardId), precomputedSources = context.availableManaSources)
            val restrictedPreview = if (restrictedCost == null || offer.autoTapPreview == null) offer.autoTapPreview
                else context.manaSolver.solve(restrictedView!!, playerId, restrictedCost, spellContext = context.paymentFor(action.cardId), precomputedSources = context.availableManaSources)
                    ?.sources?.map { it.entityId }
            offer.copy(
                affordable = offer.affordable && sourceRestrictedAffordable &&
                    PlayerCounterPayment.canAffordSpell(state, playerId, owed, action.cardId) &&
                    (!hasXCost || (maxAffordableX ?: 0) >= minX),
                hasXCost = hasXCost,
                maxAffordableX = maxAffordableX,
                minX = minX,
                autoTapPreview = restrictedPreview,
            )
        } + enumerateFaceDown(context, zones)
    }

    /** The creatures and graveyard cards that can help pay for a spell (CR 702.51a, 702.66a); null without the keyword. */
    private class PaymentHelp(
        val convokers: List<ConvokeCreatureData>?,
        val delve: List<DelveCardData>?,
        /** No mana can be spent on the spell, so these have to pay for all of it (Hogaak). */
        val noMana: Boolean,
    )

    /** [owed] is what the cast exiles besides: a graveyard card pays for one of the two. */
    private fun paymentHelp(context: EnumerationContext, cast: CastSpell, owed: AdditionalCostData?): PaymentHelp? {
        val card = context.state.getEntity(cast.cardId)?.get<CardComponent>() ?: return null
        val definition = CastCharacteristics.definitionForCast(
            context.cardRegistry.getCard(card.cardDefinitionId)?.withCastingCostsOf(context.state, cast.cardId), cast,
        ) ?: return null
        fun has(keyword: Keyword) =
            context.grantedKeywordResolver.hasKeyword(context.state, context.playerId, definition, keyword, cast.cardId)
        return PaymentHelp(
            convokers = if (has(Keyword.CONVOKE)) context.costUtils.findConvokeCreatures(context.state, context.playerId) else null,
            delve = if (has(Keyword.DELVE)) {
                // The spell is on the stack before any part of its cost can be paid.
                val cards = context.costUtils.findDelveCards(context.state, context.playerId).filterNot { it.entityId == cast.cardId }
                if (cards.size > graveyardCardsExiled(context, owed)) cards else emptyList()
            } else null,
            noMana = definition.script.castManaSources == GameObjectFilter.None,
        )
    }

    /** How many cards of the player's graveyard [owed] exiles, at least. */
    private fun graveyardCardsExiled(context: EnumerationContext, owed: AdditionalCostData?): Int {
        if (owed == null) return 0
        val graveyard = context.state.getGraveyard(context.playerId)
        return (listOf(owed) + owed.alsoRequired)
            .filter { it.validExileTargets.isNotEmpty() && it.validExileTargets.all(graveyard::contains) }
            .sumOf { it.exileMinCount }
    }

    /**
     * Whether the player can pay [cost] for [cast] with mana, convoke and delve together. [owed] is
     * what the cast costs besides. A [printedPrice] is the card's own mana cost, which can't be paid
     * when it has none (CR 118.6). [generic] is the generic mana in it, all that delve and assist can
     * pay: spending mana as any color writes colored symbols as generic, but they stay colored.
     */
    private fun canPayCast(
        context: EnumerationContext,
        cast: CastSpell,
        cost: ManaCost,
        payment: SpellPaymentContext?,
        owed: AdditionalCostData? = null,
        printedPrice: Boolean = false,
        generic: Int = cost.genericAmount,
    ): Boolean {
        val state = context.state
        val printed = state.getEntity(cast.cardId)?.get<CardComponent>()?.let { context.cardRegistry.getCard(it.cardDefinitionId) }
        if (printedPrice && cast.faceIndex == null && printed?.hasNoManaCost == true) return false
        val payableWithMana = context.canPayForSpell(state, cost, payment, assistLimit = generic)
        if (payableWithMana && printed?.script?.castManaSources != GameObjectFilter.None) return true
        val help = paymentHelp(context, cast, owed) ?: return payableWithMana
        val delvable = (help.delve.orEmpty().size - graveyardCardsExiled(context, owed)).coerceIn(0, generic.coerceAtLeast(0))
        val afterDelve = cost.reduceGeneric(delvable)
        if (help.noMana) {
            return cost.reduceByConvoke(help.convokers.orEmpty().map { it.colors }).reduceGeneric(delvable).isEmpty()
        }
        return (delvable > 0 && context.canPayForSpell(state, afterDelve, payment, assistLimit = generic - delvable)) ||
            (!help.convokers.isNullOrEmpty() && context.costUtils.canAffordWithConvoke(
                state, context.playerId, afterDelve, help.convokers,
                precomputedSources = context.availableManaSources, spellContext = payment,
            ))
    }

    /** Attaches the creatures and cards that can help pay to every paid cast, whichever route offers it. */
    private fun withPaymentHelp(context: EnumerationContext, offers: List<LegalAction>): List<LegalAction> = offers.map { offer ->
        val cast = offer.action as? CastSpell ?: return@map offer
        if (!offer.affordable || cast.castFaceDown || cast.useWithoutPayingManaCost ||
            context.state.getEntity(cast.cardId)?.get<PlayWithoutPayingCostComponent>()?.controllerId == context.playerId
        ) return@map offer
        val cost = offer.manaCostString?.let(ManaCost::parse)?.takeIf { it.cmc > 0 || it.hasX } ?: return@map offer
        val help = paymentHelp(context, cast, offer.additionalCostInfo) ?: return@map offer
        if (help.convokers == null && help.delve == null) return@map offer
        val minDelve = help.delve?.let { cards ->
            if (help.noMana) cost.reduceByConvoke(help.convokers.orEmpty().map { it.colors }).genericAmount
            else if (cards.isEmpty()) null
            else context.costUtils.calculateMinDelveNeeded(
                context.state, context.playerId, cost, cards, precomputedSources = context.availableManaSources,
                spellContext = context.paymentFor(
                    cast.cardId, isDisturbCast = cast.alternativeCostType == AlternativeCostType.DISTURB,
                    isFlashbackCast = cast.alternativeCostType == AlternativeCostType.FLASHBACK,
                )?.copy(spendAsAnyColor = context.state.activeMayPlayFor(
                    cast.cardId, context.playerId, context.conditionEvaluator, context.cardRegistry,
                ).firstNotNullOfOrNull { it.spendAsAnyColor }),
            )
        }
        offer.copy(
            hasConvoke = help.convokers != null,
            convokeCreatures = help.convokers,
            hasDelve = help.delve != null,
            delveCards = help.delve,
            minDelveNeeded = minDelve,
            autoTapPreview = offer.autoTapPreview.takeUnless { help.noMana },
        )
    }

    // =========================================================================
    // Command zone (Commander format)
    // =========================================================================

    /**
     * Enumerate casts of cards in the player's command zone tagged with [CommanderComponent].
     * Cost calculation already accounts for commander tax via `CostCalculator.priceByTargets`
     * with `fromZone = Zone.COMMAND`. Modeled on [enumerateIntrinsicZoneCast] (Squee-shaped).
     */
    private fun enumerateCommandZone(
        context: EnumerationContext,
        result: MutableList<LegalAction>,
    ) {
        val state = context.state
        val playerId = context.playerId
        val commandZone = state.getZone(ZoneKey(playerId, Zone.COMMAND))
        if (commandZone.isEmpty()) return

        // A commander is cast as itself or as its Adventure, Omen or modal spell face. A modal card's
        // permanent back isn't offered from here.
        val commanders = commandZone.filter { state.getEntity(it)?.get<CommanderComponent>()?.ownerId == playerId }
        for (form in castForms(context, commanders, fromGraveyard = false)) {
            val cardId = form.cardId
            val cardComponent = form.card
            // Lands don't normally exist in the command zone, but skip defensively.
            if (cardComponent.typeLine.isLand) continue

            val cardDef = form.spell ?: continue

            if (!context.castTimingAllows(cardId, form.castAs)) continue
            if (context.cantCastSpell(cardId)) continue

            val taxLife = cardDef.script.commanderTaxLife?.let { life ->
                life * (state.getEntity(cardId)?.get<CommanderComponent>()?.castsFromCommandZone ?: 0)
            } ?: 0
            if (taxLife > 0 && !state.canPayLife(playerId, taxLife, LifePaymentPurpose.CAST_SPELL)) continue
            val spellContext = context.paymentFor(cardId)
            val castRestrictions = cardDef.script.castRestrictions
            if (!context.legality.castRestrictionsMet(state, playerId, castRestrictions, cardId)) continue

            val listedPricing = context.costCalculator.priceByTargets(
                state, cardDef, playerId, cardId, withTable = !context.skipAutoTapPreview, fromZone = Zone.COMMAND,
                card = form.printed ?: cardDef,
            )
            val owed = owedCosts(context, form, listedPricing.open)
            if (owed.payable) offerOtherCosts(
                context, result, Zone.COMMAND, CastSpell(playerId, cardId, faceIndex = form.faceIndex), cardDef, owed.info,
            )
            val pricing = listedPricing.reducedBy(owed.maxReduction)
            val effectiveCost = pricing.min
            val costByTargetCount = pricing.byCountStrings()
            val cachedSources = context.availableManaSources
            val canAfford = owed.payable && canPayCast(
                context, CastSpell(playerId, cardId, faceIndex = form.faceIndex), effectiveCost, form.payment, owed.info, printedPrice = true,
            )

            val targetReqs = buildList {
                addAll(cardDef.script.targetRequirements)
                cardDef.script.castAuraTarget?.let { add(it) }
            }

            val manaCostString = effectiveCost.toString()
            val hasXCost = effectiveCost.hasX
            val maxAffordableX: Int? = if (hasXCost) {
                val availableSources = context.manaSolver.getAvailableManaCount(
                    state, playerId, precomputedSources = cachedSources, spellContext = spellContext,
                )
                context.costCalculator.maxAffordableX(
                    state, cardDef, playerId, cardId, payable = availableSources + context.assistReach(form.payment) - context.manaSolver.leastManaOwed(state, playerId, effectiveCost),
                    xCount = effectiveCost.xCount, fromZone = Zone.COMMAND,
                )
            } else null
            val autoTapPreview = if (context.skipAutoTapPreview) null else {
                context.manaSolver.solve(state, playerId, effectiveCost, spellContext = form.payment, precomputedSources = cachedSources)
                    ?.sources?.map { it.entityId }
            }

            if (targetReqs.isNotEmpty()) {
                val targetInfos = context.targetUtils.buildTargetInfos(state, playerId, targetReqs, sourceId = cardId, targetingSourceType = TargetingSourceType.SPELL)
                val allSatisfied = context.targetUtils.allRequirementsSatisfied(targetInfos)
                if (canAfford && allSatisfied) {
                    val firstReq = targetReqs.first()
                    val firstInfo = targetInfos.first()
                    result.add(
                        LegalAction(
                            actionType = "CastSpell",
                            description = "Cast ${cardComponent.name}",
                            action = CastSpell(playerId, cardId, faceIndex = form.faceIndex),
                            validTargets = firstInfo.validTargets,
                            requiresTargets = true,
                            targetCount = firstInfo.maxTargets,
                            minTargets = firstInfo.minTargets,
                            targetDescription = firstReq.description,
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
                            sourceZone = "COMMAND",
                            additionalCostInfo = owed.info,
                        )
                    )
                }
            } else if (canAfford) {
                result.add(
                    LegalAction(
                        actionType = "CastSpell",
                        description = "Cast ${cardComponent.name}",
                        action = CastSpell(playerId, cardId, faceIndex = form.faceIndex),
                        hasXCost = hasXCost,
                        maxAffordableX = maxAffordableX,
                        manaCostString = manaCostString,
                        manaCostByTargetCount = costByTargetCount,
                        autoTapPreview = autoTapPreview,
                        sourceZone = "COMMAND",
                        additionalCostInfo = owed.info,
                    )
                )
            }
        }
    }


    /** The alternative costs a cast a route allows can be paid with instead of the mana cost. */
    private fun offerOtherCosts(
        context: EnumerationContext,
        result: MutableList<LegalAction>,
        zone: Zone,
        cast: CastSpell,
        spell: CardDefinition,
        otherCosts: AdditionalCostData?,
        /** What this route changes about a mana cost: a tax, or mana spent as though of another color. */
        permitted: (ManaCost) -> ManaCost = { it },
    ) {
        offerLifePayment(context, result, zone, cast, spell, otherCosts)
        offerSelfAlternative(context, result, zone, cast, spell, otherCosts, permitted)
    }

    /**
     * The card's own alternative cost ("you may pay {B/R} to cast this spell"), which works wherever
     * the card may be cast from (CR 118.9). A route that is an alternative cost itself can't be
     * combined with it (CR 118.9a), and another face doesn't have it.
     */
    private fun offerSelfAlternative(
        context: EnumerationContext,
        result: MutableList<LegalAction>,
        zone: Zone,
        cast: CastSpell,
        spell: CardDefinition,
        otherCosts: AdditionalCostData?,
        permitted: (ManaCost) -> ManaCost,
    ) {
        if (cast.useAlternativeCost || cast.useWithoutPayingManaCost || cast.faceIndex != null ||
            cast.graveyardCastRider?.additionalCost is AdditionalCost.PayLifeEqualToManaValueOfSpell
        ) return
        val alternative = SelfAlternativeCasts.available(context, spell, cast.cardId) ?: return
        val action = cast.copy(useAlternativeCost = true, alternativeCostType = AlternativeCostType.SELF_ALTERNATIVE)
        if (result.any { it.action == action }) return
        val ownCosts = alternative.additionalCosts.takeIf { it.isNotEmpty() }
            ?.let { additionalCostPresentation(SpellCostEnumeration(context, cast.cardId), it) }
        if (ownCosts?.first == false) return
        val costs = withOthers(ownCosts?.second, otherCosts)
        val payingIn = SelfAlternativeCasts.payingIn(context, alternative, cast.cardId)
        val offer = SelfAlternativeCasts.price(context, payingIn, spell, cast.cardId, alternative, ownCosts?.second, zone, permitted)
        val payment = context.paymentFor(cast.cardId)
        val payable = if (alternative.manaSources != null) context.canPayForSpell(payingIn, offer.cost, payment, assistLimit = offer.generic)
            else canPayCast(context, action, offer.cost, payment, costs, generic = offer.generic)
        if (!payable) return
        val requirements = spell.script.targetRequirements + listOfNotNull(spell.script.castAuraTarget)
        val targets = context.targetUtils.buildTargetInfos(
            context.state, context.playerId, requirements, sourceId = cast.cardId, targetingSourceType = TargetingSourceType.SPELL,
        )
        if (!context.targetUtils.allRequirementsSatisfied(targets)) return
        val first = targets.firstOrNull()
        result.add(LegalAction(
            actionType = "CastWithAlternativeCost",
            description = "Cast ${spell.name} (${offer.label})",
            action = action,
            sourceZone = zone.name,
            validTargets = first?.validTargets,
            requiresTargets = first != null,
            targetCount = first?.maxTargets ?: 0,
            minTargets = first?.minTargets ?: 0,
            xConstrainsTargetManaValue = first?.xConstrainsManaValue ?: false,
            xConstrainsTargetManaValueExactly = first?.xConstrainsManaValueExactly ?: false,
            xConstrainsTargetPower = first?.xConstrainsPower ?: false,
            xConstrainsTargetPowerAtMost = first?.xConstrainsPowerAtMost ?: false,
            xConstrainsTargetCount = first?.xConstrainsCount ?: false,
            xConstrainsTargetCountExactly = first?.xConstrainsCountExactly ?: false,
            targetDescription = requirements.firstOrNull()?.description,
            targetRequirements = targets.surfacedRequirements(),
            hasXCost = offer.maxAffordableX != null,
            maxAffordableX = offer.maxAffordableX,
            manaCostString = freeCostString(offer.cost),
            manaCostByTargetCount = offer.manaCostByTargetCount,
            autoTapPreview = offer.autoTapPreview,
            additionalCostInfo = costs,
        ))
    }

    /**
     * An alternative cost from another effect doesn't itself authorize casting a card from this
     * zone. Only add this option after the zone's normal timing, permission and additional cost
     * checks. The life payment replaces the base mana cost, leaving taxes and other costs intact.
     */
    private fun offerLifePayment(
        context: EnumerationContext,
        result: MutableList<LegalAction>,
        zone: Zone,
        cast: CastSpell,
        spell: CardDefinition,
        otherCosts: AdditionalCostData?,
    ) {
        if (cast.useAlternativeCost || cast.useWithoutPayingManaCost || spell.script.xMinimum > 0) return
        val grant = context.alternativeCastingCosts.firstOrNull {
            !it.asEvokeFromHand && it.additionalCosts.singleOrNull() is AdditionalCost.PayLifeEqualToManaValueOfSpell &&
                it.manaCost == ManaCost.ZERO &&
                context.costCalculator.alternativeCastingCostCovers(context.state, it, spell)
        } ?: return
        if (!context.canPayLife(spell.manaCost.cmc + cast.graveyardLifeCost)
        ) return
        val action = cast.copy(useAlternativeCost = true, alternativeCostType = AlternativeCostType.GRANTED,
            alternativeCostSource = grant.sourceId)
        if (result.any { it.action == action }) return
        val price = context.freeCastCost(spell, zone, cast.cardId)
        if (!context.canPayMana(price)) return
        val requirements = spell.script.targetRequirements + listOfNotNull(spell.script.castAuraTarget)
        val targets = context.targetUtils.buildTargetInfos(
            context.state, context.playerId, requirements, sourceId = cast.cardId, targetingSourceType = TargetingSourceType.SPELL,
        )
        if (!context.targetUtils.allRequirementsSatisfied(targets)) return
        val first = targets.firstOrNull()
        result.add(LegalAction(
            actionType = "CastWithAlternativeCost",
            description = "Cast ${spell.name} (pay ${spell.manaCost.cmc} life)",
            action = action,
            sourceZone = zone.name,
            validTargets = first?.validTargets,
            requiresTargets = first != null,
            targetCount = first?.maxTargets ?: 0,
            minTargets = first?.minTargets ?: 0,
            targetDescription = requirements.firstOrNull()?.description,
            targetRequirements = targets.surfacedRequirements(),
            manaCostString = freeCostString(price),
            autoTapPreview = freeCostPreview(context, price),
            additionalCostInfo = payLifeData(spell.manaCost.cmc, otherCosts),
        ))
    }

    // =========================================================================
    // Top of library
    // =========================================================================

    private fun enumerateTopOfLibrary(
        context: EnumerationContext,
        result: MutableList<LegalAction>,
        libraryOwnerId: EntityId,
    ) {
        val topCardId = context.state.getLibrary(libraryOwnerId).firstOrNull() ?: return
        for (form in castForms(context, topCardId, fromGraveyard = false)) {
            enumerateTopOfLibrary(context, result, libraryOwnerId, form)
        }
    }

    private fun enumerateTopOfLibrary(
        context: EnumerationContext,
        result: MutableList<LegalAction>,
        libraryOwnerId: EntityId,
        form: CastForm,
    ) {
        val state = context.state
        val playerId = context.playerId
        // Only a [PlayFromTopWithAlternativeCost] can name another player's library; every other
        // top-of-library permission opens its holder's own.
        val ownLibrary = libraryOwnerId == playerId

        val canPlayAllFromTop = if (ownLibrary) {
            context.castPermissionUtils.hasPlayFromTopOfLibrary(state, playerId)
        } else {
            context.castPermissionUtils.playFromTopAlternativeCost(state, playerId, libraryOwnerId) != null
        }
        // One entry per granting permanent: a source-relative filter (Cemetery Illuminator's
        // "shares a card type with a card exiled with this creature") has to be evaluated against
        // the permanent that granted it, so the pairs can't be folded into a single filter.
        val castFromTopGrants = if (ownLibrary && !canPlayAllFromTop) {
            context.castPermissionUtils.getCastFromTopOfLibraryGrants(state, playerId)
        } else emptyList()
        val castFilteredFromTopFilters = if (ownLibrary && !canPlayAllFromTop) {
            context.castPermissionUtils.getCastFilteredFromTopOfLibraryFilters(state, playerId)
        } else emptyList()

        val topCardId = form.cardId
        val topCardComponent = form.card
        val topCardDef = form.spell
        // Another player's top card is reachable only through a grant whose filter it matches —
        // the same check the cast and land-play handlers make (CastZoneResolver.topOfLibraryAlternativeGrant).
        if (!ownLibrary && canPlayAllFromTop &&
            context.castPermissionUtils.playFromTopAlternativeCost(state, playerId, libraryOwnerId)?.filter?.let { filter ->
                !context.predicateEvaluator.matches(
                    form.announced, form.announced.projectedState, topCardId, filter, PredicateContext(controllerId = playerId)
                )
            } == true
        ) return
        // Per card, not per player: a land permission can be narrowed by a filter (Isu's snow lands).
        val canPlayLandsFromTop = canPlayAllFromTop ||
            (ownLibrary && context.castPermissionUtils.hasPlayLandsFromTopOfLibrary(state, playerId, topCardId))

        if (!canPlayAllFromTop && castFromTopGrants.isEmpty() && !canPlayLandsFromTop && castFilteredFromTopFilters.isEmpty()) return

        // Land on top of library (PlayFromTopOfLibrary or PlayLandsAndCastFilteredFromTopOfLibrary)
        if (canPlayLandsFromTop && topCardComponent.typeLine.isLand && context.canPlayLand &&
            context.landTimingAllows(topCardId) && !context.cantPlayLand(topCardId)
        ) {
            result.add(
                LegalAction(
                    actionType = "PlayLand",
                    description = "Play ${topCardComponent.name}",
                    action = PlayLand(playerId, topCardId),
                    sourceZone = "LIBRARY"
                )
            )
        }

        // Non-land spell on top of library
        val matchingCastFromTopGrants = castFromTopGrants.filter { grant ->
            context.predicateEvaluator.matches(
                form.announced, form.announced.projectedState, topCardId, grant.filter,
                PredicateContext(controllerId = playerId, sourceId = grant.sourceId)
            )
        }
        val castFilteredFromTopMatches = castFilteredFromTopFilters.any { filter ->
            context.predicateEvaluator.matches(
                form.announced, form.announced.projectedState, topCardId, filter, PredicateContext(controllerId = playerId)
            )
        }
        val topCardMatchesFilter = canPlayAllFromTop || matchingCastFromTopGrants.isNotEmpty() || castFilteredFromTopMatches
        // Falco Spara: a costed cast-from-top permission owes its additional cost only when no
        // cost-free permission covers the card (mirrors CastZoneResolver.topOfLibraryGrantAdditionalCost).
        val costFreeTopCast = canPlayAllFromTop || castFilteredFromTopMatches ||
            matchingCastFromTopGrants.any { it.additionalCost == null } ||
            state.hasMayPlayFor(topCardId, playerId, context.conditionEvaluator, context.cardRegistry)
        val topGrantAdditionalCost = if (costFreeTopCast) null else matchingCastFromTopGrants.firstNotNullOfOrNull { it.additionalCost }

        if (!topCardComponent.typeLine.isLand && topCardMatchesFilter) {
            // Check timing
            if (context.castTimingAllows(topCardId, form.castAs)) {
                // Check cast restrictions
                val castRestrictions = topCardDef?.script?.castRestrictions ?: emptyList()
                if (context.legality.castRestrictionsMet(state, playerId, castRestrictions, topCardId)) {
                    // Gwenom: a spell cast from the top under a PlayFromTopWithAlternativeCost
                    // permission pays no mana and instead pays life equal to its mana value.
                    val topAltCost = context.castPermissionUtils.playFromTopAlternativeCost(state, playerId, libraryOwnerId)
                        ?.takeIf { grant ->
                            val grantFilter = grant.filter
                            grantFilter == null || context.predicateEvaluator.matches(
                                form.announced, form.announced.projectedState, topCardId, grantFilter,
                                PredicateContext(controllerId = playerId)
                            )
                        }
                    val freeCastFromTop = topAltCost?.withoutPayingManaCost == true
                    val payLifeMv = topAltCost?.additionalCost is AdditionalCost.PayLifeEqualToManaValueOfSpell
                    val lifeForThisCard = if (payLifeMv) topCardComponent.manaCost.cmc else 0
                    val lifeAffordable = !payLifeMv || context.canPayLife(lifeForThisCard)
                    val listedTopPricing = topCardDef?.let {
                        context.costCalculator.priceByTargets(
                            state, it, playerId, topCardId, withTable = !context.skipAutoTapPreview,
                            fromZone = Zone.LIBRARY, card = form.printed ?: it,
                        )
                    }
                    val owed = owedCosts(context, form, listedTopPricing?.open, topGrantAdditionalCost)
                    if (owed.payable && topAltCost == null && topCardDef != null && !context.cantCastSpell(topCardId)) {
                        offerOtherCosts(
                            context, result, Zone.LIBRARY,
                            CastSpell(playerId, topCardId, faceIndex = form.faceIndex), topCardDef, owed.info,
                        )
                    }
                    val grantCostInfo = owed.info
                    val canPayGrantCost = owed.payable
                    val topAltAdditionalCostInfo = if (payLifeMv) {
                        payLifeData(lifeForThisCard, owed.info)
                    } else grantCostInfo
                    val topPricing = listedTopPricing?.reducedBy(owed.maxReduction)
                    val topEffectiveCost = topPricing?.min ?: topCardComponent.manaCost
                    val topCostByTargetCount = topPricing?.byCountStrings()
                    // "You can spend mana of any type to cast [these] spells" (Vizier of the
                    // Menagerie — whose own second ability is what makes a creature spell castable
                    // from here in the first place), or "as though it were mana of any color" (Oath of
                    // Nissa's planeswalker spells). Relaxed for payment only; the displayed
                    // `manaCostString` below stays the printed cost.
                    // Xanathar's "spend mana as though it were mana of any color to cast spells
                    // this way" relaxes the colored pips only (CR 609.4b).
                    val topPayableCost = context.castPermissionUtils
                        .relaxSpellCostColorsIfAny(state, playerId, topCardId, topEffectiveCost,
                            CastSpell(playerId, topCardId, faceIndex = form.faceIndex))
                        .let { if (topAltCost?.withAnyManaColor == true) it.relaxColoredRequirements() else it }
                    val cachedSources = context.availableManaSources
                    // A free cast still owes the cost increases (CR 601.2f).
                    val topFreeCost by lazy { context.freeCastCost(topCardDef, Zone.LIBRARY, topCardId) }
                    val canAfford = (if (freeCastFromTop) context.canPayMana(topFreeCost) else
                        canPayCast(
                            context, CastSpell(playerId, topCardId, faceIndex = form.faceIndex), topPayableCost, form.payment, owed.info,
                            printedPrice = true, generic = topEffectiveCost.genericAmount,
                        )) &&
                        lifeAffordable && canPayGrantCost
                    // A battlefield `MayCastWithoutPayingManaCost` source whose zones include the
                    // library (One with the Multiverse) frees this cast. Offered as its own variant
                    // (CR 118.9a) alongside the pay path; X is treated as 0 (CR 107.3b). Not stacked
                    // on a top-of-library alternative cost, which is already the cast's alternative.
                    val freeCastFromSource = ownLibrary && topAltCost == null &&
                        context.freeCastPermissionFor(topCardId, Zone.LIBRARY, form.castAs) && context.canPayMana(topFreeCost)
                    val targetReqs = buildList {
                        addAll(topCardDef?.script?.targetRequirements ?: emptyList())
                        topCardDef?.script?.castAuraTarget?.let { add(it) }
                    }
                    val targetInfos = if (targetReqs.isNotEmpty() && (canAfford || freeCastFromSource)) {
                        context.targetUtils.buildTargetInfos(state, playerId, targetReqs, sourceId = topCardId, targetingSourceType = TargetingSourceType.SPELL)
                    } else emptyList()
                    val targetsSatisfied = targetReqs.isEmpty() || context.targetUtils.allRequirementsSatisfied(targetInfos)

                    fun castAction(free: Boolean, manaCostString: String, hasXCost: Boolean, maxAffordableX: Int?, autoTapPreview: List<EntityId>?): LegalAction {
                        val action = CastSpell(playerId, topCardId, faceIndex = form.faceIndex, useWithoutPayingManaCost = free)
                        // Gwenom's pay-life cast and a free cast pay no mana cost to price per target.
                        val costByTargetCount = if (free || freeCastFromTop) null else topCostByTargetCount
                        val description = if (free) "Cast ${topCardComponent.name} (Free)" else "Cast ${topCardComponent.name}"
                        // A permission's additional cost (Falco Spara) is still owed on a free cast;
                        // Gwenom's pay-life is the alternative cost a free cast replaces.
                        val additionalCostInfo = if (free) grantCostInfo else topAltAdditionalCostInfo
                        if (targetReqs.isEmpty()) {
                            return LegalAction(
                                actionType = "CastSpell",
                                description = description,
                                action = action,
                                hasXCost = hasXCost,
                                maxAffordableX = maxAffordableX,
                                manaCostString = manaCostString,
                                manaCostByTargetCount = costByTargetCount,
                                autoTapPreview = autoTapPreview,
                                sourceZone = "LIBRARY",
                                additionalCostInfo = additionalCostInfo
                            )
                        }
                        val firstReq = targetReqs.first()
                        val firstInfo = targetInfos.first()
                        return LegalAction(
                            actionType = "CastSpell",
                            description = description,
                            action = action,
                            validTargets = firstInfo.validTargets,
                            requiresTargets = true,
                            targetCount = firstInfo.maxTargets,
                            minTargets = firstInfo.minTargets,
                            targetDescription = firstReq.description,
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
                            sourceZone = "LIBRARY",
                            additionalCostInfo = additionalCostInfo
                        )
                    }

                    if (canAfford && targetsSatisfied) {
                        val manaCostString = if (freeCastFromTop) freeCostString(topFreeCost) else topEffectiveCost.toString()
                        val hasXCost = topEffectiveCost.hasX
                        val maxAffordableX: Int? = if (hasXCost) {
                            val availableSources = context.manaSolver.getAvailableManaCount(state, playerId, precomputedSources = cachedSources)
                            val payable = availableSources + context.assistReach(form.payment) - context.manaSolver.leastManaOwed(state, playerId, topEffectiveCost)
                            // An alternative cost replaces the printed one the X-aware pricing reads.
                            if (topCardDef == null || topAltCost != null) {
                                (payable / topEffectiveCost.xCount.coerceAtLeast(1)).coerceAtLeast(0)
                            } else context.costCalculator.maxAffordableX(
                                state, topCardDef, playerId, topCardId, payable = payable,
                                xCount = topEffectiveCost.xCount, fromZone = Zone.LIBRARY,
                            )
                        } else null
                        val autoTapPreview = if (context.skipAutoTapPreview) null else {
                            context.manaSolver.solve(state, playerId, if (freeCastFromTop) topFreeCost else topPayableCost, spellContext = form.payment, precomputedSources = cachedSources)
                                ?.sources?.map { it.entityId }
                        }
                        result.add(castAction(free = false, manaCostString, hasXCost, maxAffordableX, autoTapPreview))
                    }
                    if (freeCastFromSource && canPayGrantCost && targetsSatisfied) {
                        result.add(castAction(free = true, freeCostString(topFreeCost), hasXCost = false, maxAffordableX = null,
                            autoTapPreview = freeCostPreview(context, topFreeCost)))
                    }
                }
            }
        }
    }

    // =========================================================================
    // Face down
    // =========================================================================

    /**
     * Morph (CR 702.37c) and disguise (CR 702.168b) cast a card face down from any zone it could be
     * cast from. What the permission has to cover is the face-down spell, a 2/2 creature (CR 708.4):
     * "creature spells from the top of your library" does whatever the card is, and a permission for
     * instants never does. Casts from hand are [MorphCastEnumerator]'s.
     */
    private fun enumerateFaceDown(context: EnumerationContext, zones: CastZoneResolver): List<LegalAction> {
        if (context.cantCastSpells) return emptyList()
        val state = context.state
        val playerId = context.playerId
        val reachable = buildList<Pair<EntityId, Zone>> {
            for (owner in state.turnOrder) {
                state.getLibrary(owner).firstOrNull()?.let { add(it to Zone.LIBRARY) }
                state.getGraveyard(owner).mapTo(this) { it to Zone.GRAVEYARD }
                state.getExile(owner).mapTo(this) { it to Zone.EXILE }
            }
            state.getZone(ZoneKey(playerId, Zone.COMMAND)).mapTo(this) { it to Zone.COMMAND }
            if (state.mayPlayPermissions.any { it.controllerId == playerId } ||
                StaticMayPlayGrants.coversZone(state, playerId, Zone.SIDEBOARD, context.cardRegistry, context.conditionEvaluator)
            ) state.getZone(ZoneKey(playerId, Zone.SIDEBOARD)).mapTo(this) { it to Zone.SIDEBOARD }
        }
        val payment = SpellPaymentContext.faceDownCast(isFromHand = false)
        val totals by lazy {
            CastCostTotaller(
                context.cardRegistry, context.costCalculator, AlternativePaymentHandler(context.grantedKeywordResolver),
                zones, context.predicateEvaluator,
            )
        }
        val owedCosts by lazy { CastAdditionalCosts(context.cardRegistry, context.costCalculator, zones, context.predicateEvaluator) }
        return reachable.flatMap { (cardId, zone) ->
            val card = state.getEntity(cardId)?.get<CardComponent>() ?: return@flatMap emptyList()
            val cardDef = context.cardRegistry.getCard(card.cardDefinitionId) ?: return@flatMap emptyList()
            if (!FaceDownSpell.hasFaceDownCast(cardDef) || state.projectedState.hasLostAbilitiesInGraveyard(cardId)) return@flatMap emptyList()
            if (!context.canPlaySorcerySpeed &&
                !context.castPermissionUtils.hasGrantedFlash(state, cardId, playerId, castFaceDown = true)
            ) return@flatMap emptyList()
            if (zones.castOnlyForAnotherCost(state, playerId, cardId)) return@flatMap emptyList()
            faceDownCasts(state, zones, CastSpell(playerId, cardId, castFaceDown = true), cardDef, zone).mapNotNull { cast ->
                if (context.castPermissionUtils.reasonCannotCast(state, playerId, cardId, cast) != null) return@mapNotNull null
                val cost = totals.totalCost(
                    state, cast.copy(stickerKicks = context.costCalculator.stickerKicks), cardDef, card, playForFree = false,
                    castingFromCommandZone = zone == Zone.COMMAND,
                ) ?: return@mapNotNull null
                val env = SpellCostEnumeration(context, cardId)
                val owed = SpellCosts.flattenComposites(owedCosts.owedAdditionalCosts(state, cast, cardDef))
                    .map { it to SpellCosts.candidates(env, it) }
                val payable = context.canPayLife(cast.graveyardLifeCost) && SpellCosts.enumerateAll(env, owed.map { it.first }, SpellCostOffer()) &&
                    owed.all { (term, choices) -> SpellCosts.canPayFrom(env, term, choices) }
                LegalAction(
                    actionType = "CastFaceDown",
                    description = "Cast ${card.name} face-down",
                    action = cast,
                    affordable = payable && context.manaSolver.canPay(
                        state, playerId, cost, spellContext = payment, precomputedSources = context.availableManaSources,
                    ),
                    manaCostString = cost.toString(),
                    autoTapPreview = if (context.skipAutoTapPreview) null else context.manaSolver.solve(
                        state, playerId, cost, spellContext = payment, precomputedSources = context.availableManaSources,
                    )?.sources?.map { it.entityId },
                    sourceZone = zone.name,
                    additionalLifeCost = cast.graveyardLifeCost,
                    additionalCostInfo = owed.firstNotNullOfOrNull { (term, choices) -> SpellCosts.present(env, term, choices)?.second },
                )
            }
        }
    }

    /** [cast] by each permission that covers it: a graveyard grant is chosen with the cast (CR 601.2b), the others aren't. */
    private fun faceDownCasts(
        state: GameState, zones: CastZoneResolver, cast: CastSpell, cardDef: CardDefinition, zone: Zone,
    ): List<CastSpell> {
        val route = zones.routeOutsideHand(state, cast)
        val spell = FaceDownSpell.proposed(state, cast.cardId)
        val grants = if (zone != Zone.GRAVEYARD) emptyList() else zones.applicableMayCastFromGraveyardGrants(
            spell, cast.playerId, cast.cardId, spell.getEntity(cast.cardId)?.get<CardComponent>() ?: return emptyList(),
        ).map { cast.copy(graveyardLifeCost = it.lifeCost, graveyardCastRider = riderOf(it)) }.distinct()
        val ungranted = route != null && route != CastSourceRoute.GRAVEYARD_PERMISSION &&
            (route != CastSourceRoute.EXILE_PERMISSION || zones.mayPlayCoversFaceDown(state, cast, cardDef))
        return if (ungranted) listOf(cast) + grants else grants
    }

    /** Which graveyard permission a cast goes through, by what it does to the spell. */
    private fun riderOf(permission: MayCastFromGraveyard) = GraveyardCastRiderSelection(
        permission.entersWithCounter, permission.addedSubtypeOnEntry, permission.exileCastThisWay,
        permission.additionalCost, permission.grantedAbilityOnEntry, permission.withAnyManaColor, permission.exileOnLeave, permission.entersTapped
    )

    // =========================================================================
    // Cards from exile (MayPlayPermission)
    // =========================================================================

    private fun enumerateExileCards(
        context: EnumerationContext,
        result: MutableList<LegalAction>,
        zones: CastZoneResolver,
    ): MutableSet<EntityId> {
        val state = context.state
        val playerId = context.playerId
        val linkedExileCardIds = mutableSetOf<EntityId>()

        // Check all players' exile zones because cards like Villainous Wealth exile from
        // an opponent's library (cards stay in their owner's exile zone). Graveyards
        // are included so per-card grants that leave the discarded card in the graveyard
        // (e.g. Malcolm, Alluring Scoundrel) are castable without a detour through exile.
        val exileCandidates = state.turnOrder.flatMap { pid -> state.getExile(pid).map { it to "EXILE" } }
        val graveyardCandidates = state.turnOrder.flatMap { pid -> state.getGraveyard(pid).map { it to "GRAVEYARD" } }
        // "You may play a card you own from outside the game this turn" (Wish): the player's own
        // sideboard (CR 400.11a) under a stored permission, or under a static grant reaching it (The
        // Holodeck). Only their own — "a card you own". A Limited sideboard is the whole unplayed
        // pool, so skip it outright without a grant.
        val sideboardCandidates = if (
            state.mayPlayPermissions.none { it.controllerId == playerId } &&
            !StaticMayPlayGrants.coversZone(state, playerId, Zone.SIDEBOARD, context.cardRegistry, context.conditionEvaluator)
        ) emptyList()
        else state.getZone(ZoneKey(playerId, Zone.SIDEBOARD)).map { it to "SIDEBOARD" }
        for ((cardId, sourceZoneLabel) in exileCandidates + graveyardCandidates + sideboardCandidates) {
            val container = state.getEntity(cardId) ?: continue
            val permissions = state.activeMayPlayFor(cardId, playerId, context.conditionEvaluator, context.cardRegistry)
            if (permissions.isEmpty()) continue
            val playForFree = container.get<PlayWithoutPayingCostComponent>()?.controllerId == playerId
            val runtimeAdditionalCost = container.get<PlayWithAdditionalCostComponent>()
                ?.takeIf { it.controllerId == playerId }
            val runtimeCostIncrease = container.get<PlayWithCostIncreaseComponent>()
                ?.takeIf { it.appliesTo(state, playerId) }
            val cardComponent = container.get<CardComponent>() ?: continue

            // Land with play permission — skipped when every applicable permission is
            // nonLandOnly ("you may cast that card" wording never covers a land's play-as-a-
            // special-action, CR 305.1; only "you may play" wording does).
            if (cardComponent.typeLine.isLand && permissions.any { !it.nonLandOnly } && !context.cantPlayLand(cardId)) {
                result.add(
                    LegalAction(
                        actionType = "PlayLand",
                        description = "Play ${cardComponent.name}",
                        action = PlayLand(playerId, cardId),
                        affordable = context.canPlayLand && context.landTimingAllows(cardId),
                        sourceZone = sourceZoneLabel
                    )
                )
            }

            // Non-land spell with play permission
            if (!cardComponent.typeLine.isLand) {
                val start = result.size
                if (context.cantCastSpell(cardId)) {
                    val costString = if (playForFree) "{0}" else cardComponent.manaCost.toString()
                    result.add(
                        LegalAction(
                            actionType = "CastSpell",
                            description = "Cast ${cardComponent.name}",
                            action = CastSpell(playerId, cardId),
                            affordable = false,
                            manaCostString = costString,
                            sourceZone = sourceZoneLabel
                        )
                    )
                } else {
                    val cardDef = context.cardRegistry.getCard(cardComponent.name)?.withCastingCostsOf(state, cardId)
                    for (option in exileCastFaceOptions(container, cardDef, permissions, fromGraveyard = sourceZoneLabel == "GRAVEYARD")) {
                        // The face this offer casts. A prepare-spell copy (Secrets of Strixhaven) is
                        // cast as the card's prepare spell, face 0; a permission pinning a face ("cast
                        // it from your graveyard as an Adventure" — Mosswood Dreadknight) offers only
                        // that face; any other permission offers every face the card can be cast as —
                        // its Adventure or either face of a modal DFC, say — each
                        // read for its own timing, restrictions, cost, and targets.
                        val prepareCopyFaceIndex: Int? = option.faceIndex
                        val prepareFace = prepareCopyFaceIndex?.let { cardDef?.cardFaces?.getOrNull(it) }
                        // The characteristics this cast is judged by: the face, the modal back, or the card.
                        val castDef: CardDefinition? = when {
                            cardDef != null && prepareFace != null -> context.costCalculator.faceCharacteristics(cardDef, prepareFace)
                            option.modalBack != null -> option.modalBack
                            else -> cardDef
                        }
                        // "You may cast red spells from among them" (Chandra, Dressed to Kill −7): the
                        // colour is checked against the face actually being cast, not the exiled card,
                        // so a red MDFC's blue back face stays uncastable through this permission. A
                        // permission with no restriction authorizes any colour, and only *one* of the
                        // applicable permissions needs to authorize the cast.
                        val castColors = state.projectedState.spellColors(
                            playerId,
                            prepareFace?.manaCost?.colors ?: castDef?.colors ?: cardComponent.manaCost.colors,
                            cardId,
                        )
                        val castName = if (castDef != null && castDef !== cardDef) castDef.name else cardComponent.name
                        val effectiveScript = castDef?.script
                        val effectiveTypeLine = if (castDef != null && castDef !== cardDef) castDef.typeLine else cardComponent.typeLine
                        // "Cast it if it's a creature spell" (Vivien, Champion of the Wilds) is the
                        // same face-level check on card types: an Adventurer's instant half is not a
                        // creature spell.
                        if (permissions.none { it.authorizesSpell(castColors, effectiveTypeLine.cardTypes) }) {
                            continue
                        }
                        // The CastSpell this offer submits: the face index, or the modal-back selector.
                        fun castAction(free: Boolean = false): CastSpell =
                            if (option.modalBack != null) CastSpell(
                                playerId, cardId, useAlternativeCost = true,
                                alternativeCostType = AlternativeCostType.MODAL_BACK_FACE,
                                useWithoutPayingManaCost = free,
                            ) else CastSpell(
                                playerId, cardId, faceIndex = prepareCopyFaceIndex, useWithoutPayingManaCost = free,
                                useOtherFixedCost = option.useOtherFixedCost,
                            )
                        // A may-play permission with an "as though it had flash" rider (Azula, Cunning
                        // Usurper) unlocks instant-speed casting of even a sorcery/creature exiled with it.
                        val grantsFlashTiming = permissions.any { it.asThoughFlash }
                        val hasCorrectTiming = grantsFlashTiming || context.castTimingAllows(cardId, castDef.takeIf { it !== cardDef })
                        val castRestrictions = effectiveScript?.castRestrictions ?: emptyList()
                        val meetsRestrictions = context.legality.castRestrictionsMet(state, playerId, castRestrictions, cardId)
                        val castZone = when (sourceZoneLabel) {
                            "EXILE" -> Zone.EXILE
                            "SIDEBOARD" -> Zone.SIDEBOARD
                            else -> Zone.GRAVEYARD
                        }
                        // The paid cast, priced by its target count (a prepare-spell copy is its face).
                        // A fixed alternative cost (below) replaces this price, so it carries no table.
                        val runtimeFixedAltCost = container.get<PlayWithFixedAlternativeManaCostComponent>()
                            ?.takeIf { it.appliesTo(state, playerId) }
                        val paidPricing = if (playForFree || cardDef == null || castDef == null) null else
                            context.costCalculator.priceByTargets(
                                state,
                                castDef,
                                playerId, cardId,
                                withTable = !context.skipAutoTapPreview && runtimeFixedAltCost == null,
                                fromZone = castZone, card = cardDef,
                            )
                        // A free cast still owes the cost increases (CR 601.2f).
                        val basePaidPricing = if (playForFree) {
                            context.freeCastPricing(
                                castDef,
                                castZone,
                                cardId,
                            )
                        } else paidPricing ?: CostCalculator.TargetPricedCost(cardComponent.manaCost, null)
                        // Airbend / foretell / madness: a fixed alternative cost ({2}) is paid *instead
                        // of* the printed cost (CR 118.9) — it replaces the base, and cost increases and
                        // reductions apply to it (CR 601.2f), exactly as CastCostTotaller prices the cast.
                        // A stamp that prices faces apart (Dream Devourer's granted foretell) charges this face's.
                        val fixedAltCost = runtimeFixedAltCost?.costFor(
                            castName.takeIf { castDef !== cardDef }, option.useOtherFixedCost,
                        )
                        val basePricing = if (!playForFree && fixedAltCost != null && castDef != null && cardDef != null) {
                            context.costCalculator.openPrice(state, playerId, cardId) {
                                it.calculateEffectiveCost(
                                    state,
                                    castDef,
                                    playerId,
                                    fromZone = castZone,
                                    baseCost = fixedAltCost,
                                    card = cardDef,
                                    spellId = cardId,
                                )
                            }
                        } else if (!playForFree && fixedAltCost != null) {
                            CostCalculator.TargetPricedCost(fixedAltCost, null)
                        } else {
                            basePaidPricing
                        }
                        // Mana of any type / color: either the may-play permission itself carries the
                        // rider (Taster of Wares, Tinybones; Stolen Strategy) or a blanket static covers
                        // this spell wherever it is cast from (Vizier of the Menagerie; Oath of Nissa).
                        val blanketRelaxation = context.castPermissionUtils.spellManaRelaxation(state, playerId, cardId, castAction())
                        val anyManaType = permissions.any { it.withAnyManaType } ||
                            blanketRelaxation == com.wingedsheep.engine.legalactions.utils.SpellManaRelaxation.ANY_TYPE
                        val anyManaColor = permissions.any { it.withAnyManaColor } ||
                            blanketRelaxation == com.wingedsheep.engine.legalactions.utils.SpellManaRelaxation.ANY_COLOR
                        // "Unless it targets a creature you control" (Mavinda): targets aren't chosen
                        // yet, so price the cheapest cast — waived when one of the spell's legal targets
                        // (any mode's, for a modal spell) matches; CastCostTotaller charges it against
                        // the targets actually chosen.
                        val offeredCostIncrease = runtimeCostIncrease?.takeUnless { tax ->
                            val waiver = tax.unlessAnyTargetMatches ?: return@takeUnless false
                            castDef != null &&
                                context.costCalculator.anyLegalTargetMatches(state, castDef, playerId, cardId, waiver)
                        }
                        // "As though it were mana of any color" (Stolen Strategy) relaxes only the
                        // colored pips — a {C} pip still needs colorless (CR 609.4b).
                        fun permitted(cost: ManaCost): ManaCost {
                            val relaxed = when {
                                anyManaType -> cost.relaxColors()
                                anyManaColor -> cost.relaxColoredRequirements()
                                else -> cost
                            }
                            return if (offeredCostIncrease != null) relaxed + offeredCostIncrease.cost else relaxed
                        }
                        val listedPricing = basePricing.adjusted(::permitted)
                        // The spell's own additional costs; the permission's is added below.
                        val printedOwed = owedCosts(context, cardId, castDef, listedPricing.open)
                        val effectiveCost = listedPricing.reducedBy(printedOwed.maxReduction).min
                        val costString = if (playForFree) freeCostString(effectiveCost) else effectiveCost.toString()
                        val costByTargetCount = paidPricing?.adjusted(::permitted)
                            ?.reducedBy(printedOwed.maxReduction)?.byCountStrings()
                        // Hama, the Bloodbender: the fixed alternative cost is a *waterbend* cost, so its
                        // whole generic can be paid by tapping artifacts/creatures. Fold the tap help into
                        // affordability (CR 701.67); the tap metadata is attached to the emitted actions
                        // by the post-pass at the end of this method.
                        val fixedAltWaterbend = runtimeFixedAltCost?.takeIf { !playForFree && it.waterbend }
                        val castComponent = if (prepareFace != null && castDef != null) cardComponent.asFace(castDef) else cardComponent
                        val spellContext = context.paymentFor(cardId, castComponent, colors = if (prepareFace != null) castColors else state.projectedState.colorSetOf(cardId))?.copy(spendAsAnyColor = permissions.firstNotNullOfOrNull { it.spendAsAnyColor })
                        val canAfford = if (playForFree) context.canPayMana(effectiveCost, spellContext) else
                            canPayCast(
                                context, castAction(), effectiveCost, spellContext, printedOwed.info,
                                printedPrice = fixedAltCost == null && option.modalBack == null,
                                generic = basePricing.reducedBy(printedOwed.maxReduction).min.genericAmount +
                                    (offeredCostIncrease?.cost?.genericAmount ?: 0),
                            ) ||
                            (fixedAltWaterbend != null && context.costUtils.canAffordWithTapForGeneric(
                                state, playerId, effectiveCost,
                                context.costUtils.findTapForGenericPermanents(state, playerId, TapForGeneric.WATERBEND)
                                    .take(fixedAltWaterbend.fixedCost.genericAmount),
                                precomputedSources = context.availableManaSources,
                                spellContext = spellContext
                            ))

                        // Calculate X cost info if the spell has X in its cost (cost still paid even with may-play)
                        val hasXCost = !playForFree && effectiveCost.hasX
                        val maxAffordableX: Int? = if (hasXCost) {
                            val availableSources = context.manaSolver.getAvailableManaCount(state, playerId, precomputedSources = context.availableManaSources)
                            val payable = availableSources + context.assistReach(spellContext) - context.manaSolver.leastManaOwed(state, playerId, effectiveCost)
                            if (castDef == null || runtimeFixedAltCost != null) {
                                (payable / effectiveCost.xCount.coerceAtLeast(1)).coerceAtLeast(0)
                            } else context.costCalculator.maxAffordableX(
                                state,
                                castDef,
                                playerId, cardId, payable = payable, xCount = effectiveCost.xCount, fromZone = castZone,
                            )
                        } else null

                        // Build additional cost info from runtime component
                        val runtimeCostInfo = runtimeAdditionalCost?.let { comp ->
                            buildRuntimeAdditionalCostInfo(state, playerId, cardId, comp)
                        }
                        val exileAdditionalCostInfo = withOthers(runtimeCostInfo, printedOwed.info)
                        val canPayAdditionalCost = printedOwed.payable && (runtimeCostInfo == null ||
                            checkRuntimeAdditionalCostAffordability(state, playerId, cardId, runtimeAdditionalCost, context.reservedLife))

                        // A battlefield `MayCastWithoutPayingManaCost(fromZones = setOf(EXILE))` source
                        // (Warped Space) lets this exile spell be cast for {0}. Offered as its own
                        // variant (CR 118.9a) alongside the pay path; X is treated as 0 (CR 107.3b).
                        // Excludes prepare-spell copies and cards already granted a free play.
                        val paidCastAllowed = permissions.any { !it.withoutPayingManaCost }
                        if (paidCastAllowed && !playForFree && runtimeFixedAltCost == null && hasCorrectTiming && meetsRestrictions &&
                            canPayAdditionalCost && castDef != null
                        ) offerOtherCosts(context, result, castZone, castAction(), castDef, exileAdditionalCostInfo, ::permitted)
                        val freeFromExileCost by lazy { context.freeCastCost(castDef, Zone.EXILE, cardId) }
                        val grantedFreeCast = permissions.any { it.withoutPayingManaCost }
                        val freeCastFromExile = !playForFree &&
                            (grantedFreeCast || prepareCopyFaceIndex == null || cardDef?.isSplit == true) && option.modalBack == null &&
                            hasCorrectTiming && meetsRestrictions && canPayAdditionalCost &&
                            (grantedFreeCast || context.freeCastPermissionFor(cardId, Zone.EXILE, castDef)) &&
                            context.canPayMana(freeFromExileCost, spellContext)

                        if (paidCastAllowed && hasCorrectTiming && meetsRestrictions && canAfford && canPayAdditionalCost) {
                            val targetReqs = buildList {
                                addAll(effectiveScript?.targetRequirements ?: emptyList())
                                effectiveScript?.castAuraTarget?.let { add(it) }
                            }
                            val autoTapPreview = if (playForFree) freeCostPreview(context, effectiveCost, spellContext)
                                else paidCostPreview(context, effectiveCost, spellContext)

                            if (targetReqs.isNotEmpty()) {
                                val targetInfos = context.targetUtils.buildTargetInfos(state, playerId, targetReqs, sourceId = cardId, targetingSourceType = TargetingSourceType.SPELL)
                                val allSatisfied = context.targetUtils.allRequirementsSatisfied(targetInfos)
                                if (allSatisfied) {
                                    val firstReq = targetReqs.first()
                                    val firstInfo = targetInfos.first()
                                    result.add(
                                        LegalAction(
                                            actionType = "CastSpell",
                                            description = "Cast ${castName}",
                                            action = castAction(),
                                            validTargets = firstInfo.validTargets,
                                            requiresTargets = true,
                                            targetCount = firstInfo.maxTargets,
                                            minTargets = firstInfo.minTargets,
                                            targetDescription = firstReq.description,
                                            targetRequirements = targetInfos.surfacedRequirements(),
                                            xConstrainsTargetManaValue = firstInfo.xConstrainsManaValue,
                                            xConstrainsTargetManaValueExactly = firstInfo.xConstrainsManaValueExactly,
                                            xConstrainsTargetPower = firstInfo.xConstrainsPower,
                                            xConstrainsTargetPowerAtMost = firstInfo.xConstrainsPowerAtMost,
                                            xConstrainsTargetCount = firstInfo.xConstrainsCount,
                                            xConstrainsTargetCountExactly = firstInfo.xConstrainsCountExactly,
                                            manaCostString = costString,
                                            manaCostByTargetCount = costByTargetCount,
                                            hasXCost = hasXCost,
                                            maxAffordableX = maxAffordableX,
                                            autoTapPreview = autoTapPreview,
                                            sourceZone = sourceZoneLabel,
                                            additionalCostInfo = exileAdditionalCostInfo
                                        )
                                    )
                                }
                            } else {
                                result.add(
                                    LegalAction(
                                        actionType = "CastSpell",
                                        description = "Cast ${castName}",
                                        action = castAction(),
                                        manaCostString = costString,
                                        manaCostByTargetCount = costByTargetCount,
                                        hasXCost = hasXCost,
                                        maxAffordableX = maxAffordableX,
                                        autoTapPreview = autoTapPreview,
                                        sourceZone = sourceZoneLabel,
                                        additionalCostInfo = exileAdditionalCostInfo
                                    )
                                )
                            }
                        } else if (!freeCastFromExile) {
                            // Can't cast right now — show as unaffordable (unless a free-from-exile
                            // cast is available below, which is the affordable path the player wants).
                            result.add(
                                LegalAction(
                                    actionType = "CastSpell",
                                    description = "Cast ${castName}",
                                    action = castAction(),
                                    affordable = false,
                                    manaCostString = costString,
                                    manaCostByTargetCount = costByTargetCount,
                                    hasXCost = hasXCost,
                                    maxAffordableX = maxAffordableX,
                                    sourceZone = sourceZoneLabel,
                                    additionalCostInfo = exileAdditionalCostInfo,
                                )
                            )
                        }

                        // Warped Space: emit the {0} free-from-exile variant (its own action so the
                        // player chooses it over the pay path — CR 118.9a).
                        if (freeCastFromExile) {
                            val freeTargetReqs = buildList {
                                addAll(effectiveScript?.targetRequirements ?: emptyList())
                                effectiveScript?.castAuraTarget?.let { add(it) }
                            }
                            if (freeTargetReqs.isNotEmpty()) {
                                val freeTargetInfos = context.targetUtils.buildTargetInfos(state, playerId, freeTargetReqs, sourceId = cardId, targetingSourceType = TargetingSourceType.SPELL)
                                if (context.targetUtils.allRequirementsSatisfied(freeTargetInfos)) {
                                    val firstReq = freeTargetReqs.first()
                                    val firstInfo = freeTargetInfos.first()
                                    result.add(
                                        LegalAction(
                                            actionType = "CastSpell",
                                            description = "Cast ${castName} (Free)",
                                            action = castAction(free = true),
                                            validTargets = firstInfo.validTargets,
                                            requiresTargets = true,
                                            targetCount = firstInfo.maxTargets,
                                            minTargets = firstInfo.minTargets,
                                            targetDescription = firstReq.description,
                                            targetRequirements = freeTargetInfos.surfacedRequirements(),
                                            manaCostString = freeCostString(freeFromExileCost),
                                            autoTapPreview = freeCostPreview(context, freeFromExileCost, spellContext),
                                            sourceZone = sourceZoneLabel, additionalCostInfo = exileAdditionalCostInfo
                                        )
                                    )
                                }
                            } else {
                                result.add(
                                    LegalAction(
                                        actionType = "CastSpell",
                                        description = "Cast ${castName} (Free)",
                                        action = castAction(free = true),
                                        manaCostString = freeCostString(freeFromExileCost),
                                        autoTapPreview = freeCostPreview(context, freeFromExileCost, spellContext),
                                        sourceZone = sourceZoneLabel, additionalCostInfo = exileAdditionalCostInfo
                                    )
                                )
                            }
                        }
                    }
                }
                // An unspecified cast would spend the per-type allowance. Keep the competing
                // play offer selectable, including its alternate faces and payment variants.
                if (sourceZoneLabel == "GRAVEYARD" && permissions.any { it.oncePerTurn } &&
                    zones.hasMayPlayPermanentFromGraveyardPermission(state, playerId, cardId, cardComponent)
                ) {
                    val source = state.oncePerTurnGranterToSpend(cardId, playerId, context.conditionEvaluator, context.cardRegistry) ?: continue
                    val selection = GraveyardCastRiderSelection(oncePerTurnPlaySource = source)
                    for (index in start until result.size) {
                        val offer = result[index]
                        val cast = offer.action as? CastSpell ?: continue
                        result[index] = offer.copy(
                            description = "${offer.description} (use once-per-turn play)",
                            action = cast.copy(graveyardCastRider = selection),
                        )
                    }
                }
            }
        }

        // Hama, the Bloodbender: attach waterbend tap metadata to every from-exile cast whose fixed
        // alternative cost is a waterbend cost, so the client surfaces the tap-to-help option and the
        // eligible permanents (mirrors CastSpellEnumerator.applySpellWaterbendMetadata for spell-level
        // waterbend). The handler reads the waterbend flag off the card component, so no action-field
        // change is needed beyond the display metadata.
        for (i in result.indices) {
            val la = result[i]
            val cs = la.action as? CastSpell ?: continue
            if (la.actionType != "CastSpell") continue
            val fixedAlt = state.getEntity(cs.cardId)
                ?.get<PlayWithFixedAlternativeManaCostComponent>()
                ?.takeIf { it.controllerId == playerId && it.waterbend } ?: continue
            result[i] = result[i].copy(
                hasTapForGeneric = true,
                tapForGenericPermanents =
                    context.costUtils.findTapForGenericPermanents(state, playerId, TapForGeneric.WATERBEND),
                tapForGenericAmount = fixedAlt.fixedCost.genericAmount,
                tapForGenericLabel = TapForGeneric.WATERBEND.label
            )
        }

        return linkedExileCardIds
    }

    /**
     * One way an exile/graveyard may-play cast can be offered: as `cardFaces[faceIndex]` (null: the
     * card's primary characteristics), or as a modal DFC's permanent back face ([modalBack]).
     */
    private data class ExileCastFace(
        val faceIndex: Int?, val modalBack: CardDefinition? = null, val useOtherFixedCost: Boolean = false,
    )

    /**
     * The faces [permissions] let this card be cast as. A prepare-spell copy is its prepare spell
     * (face 0). Otherwise every face the card has — the primary, an Adventure / Omen / modal spell
     * face, a modal DFC's permanent back, or just the halves of a split card
     * (CR 709.3; an aftermath half only from a graveyard) — kept when some permission authorizes
     * it ([MayPlayPermission.authorizesFace] / [MayPlayPermission.authorizesModalBack]); a face a
     * permission pins is a candidate whatever the layout.
     */
    private fun exileCastFaceOptions(
        container: ComponentContainer,
        cardDef: CardDefinition?,
        permissions: List<MayPlayPermission>,
        fromGraveyard: Boolean,
    ): List<ExileCastFace> {
        if (container.has<com.wingedsheep.engine.state.components.battlefield.PreparedSpellCopyComponent>() &&
            cardDef?.layout == CardLayout.PREPARE
        ) return listOf(ExileCastFace(0))
        val faceIndices = buildSet {
            addAll(AlternativeFaceCasts.spellFaceIndices(cardDef))
            permissions.mapNotNullTo(this) { p -> p.castFaceIndex?.takeIf { cardDef?.cardFaces?.getOrNull(it) != null } }
        }
        return buildList {
            if (cardDef?.isSplit != true && permissions.any { it.authorizesFace(null, cardDef) }) {
                add(ExileCastFace(null))
                if (container.get<PlayWithFixedAlternativeManaCostComponent>()?.otherFixedCost != null) {
                    add(ExileCastFace(null, useOtherFixedCost = true))
                }
            }
            faceIndices.sorted()
                .filter { fromGraveyard || !AftermathCasts.isAftermathFace(cardDef, it) }
                .filter { i -> permissions.any { it.authorizesFace(i, cardDef) } }
                .forEach { add(ExileCastFace(it)) }
            ModalDfcCasts.castFace(cardDef)
                ?.takeIf { permissions.any { it.authorizesModalBack } }
                ?.let { add(ExileCastFace(null, it)) }
        }
    }

    // =========================================================================
    // Linked exile (GrantMayCastFromLinkedExile)
    // =========================================================================

    private fun enumerateLinkedExile(
        context: EnumerationContext,
        result: MutableList<LegalAction>,
        linkedExileCardIds: MutableSet<EntityId>
    ) {
        val state = context.state
        val playerId = context.playerId

        // Which permanents grant, and which of their exiled cards they admit, is the legality
        // kernel's answer — the same one CastSpellHandler and the client view read.
        for (granter in context.legality.linkedExileGranters(state, playerId)) {
            val entityId = granter.granterId
            val grantAbility = granter.ability

            for (exiledId in granter.exiledIds) {
                // Skip if already handled by a direct MayPlayPermission — but only when its
                // gate is open. A closed conditional gate must fall through so the linked-exile
                // path remains a viable independent permission source.
                if (state.hasMayPlayFor(exiledId, playerId, context.conditionEvaluator, context.cardRegistry)) continue

                // Ownership, "exiled this turn", mana-value cap and card filter, judged on the spell.
                val forms = castForms(context, exiledId, fromGraveyard = false)
                    .filter { context.legality.linkedExileAdmits(it.announced, playerId, granter, exiledId) }
                if (forms.isEmpty()) continue

                // Verify card is actually in exile
                val inExile = state.turnOrder.any { pid -> exiledId in state.getZone(ZoneKey(pid, Zone.EXILE)) }
                if (!inExile) continue
                if (exiledId in linkedExileCardIds) continue
                linkedExileCardIds.add(exiledId)

                for (form in forms) {
                    enumerateLinkedExileCast(context, result, grantAbility, form)
                }
            }
        }
    }

    /** Offers one form of a card a linked-exile [grantAbility] admits. */
    private fun enumerateLinkedExileCast(
        context: EnumerationContext,
        result: MutableList<LegalAction>,
        grantAbility: com.wingedsheep.sdk.scripting.GrantMayCastFromLinkedExile,
        form: CastForm,
    ) {
        val state = context.state
        val playerId = context.playerId
        val exiledId = form.cardId
        val exiledCard = form.card

        // Lands in linked exile cannot be cast (oracle says "spells")
        if (exiledCard.typeLine.isLand) return

        val exiledCardDef = form.spell
        if (context.cantCastSpell(exiledId)) {
            result.add(
                LegalAction(
                    actionType = "CastSpell",
                    description = "Cast ${exiledCard.name}",
                    action = CastSpell(playerId, exiledId, faceIndex = form.faceIndex),
                    affordable = false,
                    manaCostString = exiledCard.manaCost.toString(),
                    sourceZone = "EXILE"
                )
            )
        } else {
            val hasCorrectTiming = context.castTimingAllows(exiledId, form.castAs)
            val castRestrictions = exiledCardDef?.script?.castRestrictions ?: emptyList()
            val meetsRestrictions = context.legality.castRestrictionsMet(state, playerId, castRestrictions, exiledId)
            val freeCastFromGranter = grantAbility.withoutPayingManaCost
            val listedPricing = if (freeCastFromGranter || exiledCardDef == null) null else
                context.costCalculator.priceByTargets(
                    state, exiledCardDef, playerId, exiledId,
                    withTable = !context.skipAutoTapPreview, fromZone = Zone.EXILE, card = form.printed ?: exiledCardDef,
                )
            // The spell's own additional costs plus the granter's ("remove three counters from your creatures").
            val owed = owedCosts(context, form, listedPricing?.open, grantAbility.additionalCost)
            // "…and mana of any type can be spent to cast that spell" (Null Summoner,
            // CR 609.4b) — the same relaxation CastCostPayer applies at payment.
            val relaxation = if (grantAbility.withAnyManaType) com.wingedsheep.engine.legalactions.utils.SpellManaRelaxation.ANY_TYPE
                else if (grantAbility.withAnyManaColor) com.wingedsheep.engine.legalactions.utils.SpellManaRelaxation.ANY_COLOR
                else context.castPermissionUtils.spellManaRelaxation(
                    state, playerId, exiledId, CastSpell(playerId, exiledId, faceIndex = form.faceIndex)
                )
            fun permitted(cost: ManaCost): ManaCost = relaxation?.relax(cost) ?: cost
            if (!freeCastFromGranter && hasCorrectTiming && meetsRestrictions && owed.payable && exiledCardDef != null) {
                offerOtherCosts(
                    context, result, Zone.EXILE,
                    CastSpell(playerId, exiledId, faceIndex = form.faceIndex), exiledCardDef, owed.info, ::permitted,
                )
            }
            val pricing = listedPricing?.reducedBy(owed.maxReduction)
            val effectiveCost = if (freeCastFromGranter) null else permitted(pricing?.min ?: exiledCard.manaCost)
            val costString = effectiveCost?.toString() ?: "0"
            val costByTargetCount = pricing?.byCount?.mapValues { permitted(it.value).toString() }
            val canAfford = effectiveCost == null ||
                canPayCast(
                    context, CastSpell(playerId, exiledId, faceIndex = form.faceIndex), effectiveCost, form.payment, owed.info,
                    printedPrice = true, generic = (pricing?.min ?: exiledCard.manaCost).genericAmount,
                )

            // "Pay life equal to its mana value rather than pay its mana cost" (Valgavoth):
            // the life cost is per-card (the cast card's mana value), so its affordability
            // and display are computed here rather than once-per-granter.
            val payLifeMv = grantAbility.additionalCost is AdditionalCost.PayLifeEqualToManaValueOfSpell
            val lifeForThisCard = if (payLifeMv) exiledCard.manaCost.cmc else 0
            val lifeAffordable = !payLifeMv || context.canPayLife(lifeForThisCard)
            val perCardAdditionalCostInfo = if (payLifeMv) {
                payLifeData(lifeForThisCard, owed.info)
            } else {
                owed.info
            }

            val fullyAffordable = hasCorrectTiming && meetsRestrictions && canAfford &&
                owed.payable && lifeAffordable
            if (fullyAffordable) {
                val targetReqs = buildList {
                    addAll(exiledCardDef?.script?.targetRequirements ?: emptyList())
                    exiledCardDef?.script?.castAuraTarget?.let { add(it) }
                }
                val autoTapPreview = effectiveCost?.let { paidCostPreview(context, it) }
                if (targetReqs.isNotEmpty()) {
                    val targetInfos = context.targetUtils.buildTargetInfos(state, playerId, targetReqs, sourceId = exiledId, targetingSourceType = TargetingSourceType.SPELL)
                    val allSatisfied = context.targetUtils.allRequirementsSatisfied(targetInfos)
                    if (allSatisfied) {
                        val firstReq = targetReqs.first()
                        val firstInfo = targetInfos.first()
                        result.add(
                            LegalAction(
                                actionType = "CastSpell",
                                description = "Cast ${exiledCard.name}",
                                action = CastSpell(playerId, exiledId, faceIndex = form.faceIndex),
                                validTargets = firstInfo.validTargets,
                                requiresTargets = true,
                                targetCount = firstInfo.maxTargets,
                                minTargets = firstInfo.minTargets,
                                targetDescription = firstReq.description,
                                targetRequirements = targetInfos.surfacedRequirements(),
                                xConstrainsTargetManaValue = firstInfo.xConstrainsManaValue,
                                xConstrainsTargetManaValueExactly = firstInfo.xConstrainsManaValueExactly,
                                xConstrainsTargetPower = firstInfo.xConstrainsPower,
                                xConstrainsTargetPowerAtMost = firstInfo.xConstrainsPowerAtMost,
                                xConstrainsTargetCount = firstInfo.xConstrainsCount,
                                xConstrainsTargetCountExactly = firstInfo.xConstrainsCountExactly,
                                manaCostString = costString,
                                manaCostByTargetCount = costByTargetCount,
                                autoTapPreview = autoTapPreview,
                                sourceZone = "EXILE",
                                additionalCostInfo = perCardAdditionalCostInfo
                            )
                        )
                    }
                } else {
                    result.add(
                        LegalAction(
                            actionType = "CastSpell",
                            description = "Cast ${exiledCard.name}",
                            action = CastSpell(playerId, exiledId, faceIndex = form.faceIndex),
                            manaCostString = costString,
                            manaCostByTargetCount = costByTargetCount,
                            autoTapPreview = autoTapPreview,
                            sourceZone = "EXILE",
                            additionalCostInfo = perCardAdditionalCostInfo
                        )
                    )
                }
            } else {
                result.add(
                    LegalAction(
                        actionType = "CastSpell",
                        description = "Cast ${exiledCard.name}",
                        action = CastSpell(playerId, exiledId, faceIndex = form.faceIndex),
                        affordable = false,
                        manaCostString = costString,
                        manaCostByTargetCount = costByTargetCount,
                        sourceZone = "EXILE",
                        additionalCostInfo = perCardAdditionalCostInfo
                    )
                )
            }
        }
    }

    /** What casting a [CastForm] owes besides its mana. */
    private class OwedCosts(
        val info: AdditionalCostData?,
        val payable: Boolean,
        /** The most generic mana its "costs {N} less for each … this way" cost can take off. */
        val maxReduction: Int,
    )

    /**
     * The additional costs printed on the spell being cast plus the [permissionCost] of what lets it
     * be cast from here. [listedCost] is its mana cost before any discount picked while casting
     * (Awaken the Blood Avatar's sacrifices), which the picker counts down from.
     */
    private fun owedCosts(
        context: EnumerationContext,
        form: CastForm,
        listedCost: ManaCost?,
        permissionCost: AdditionalCost? = null,
    ): OwedCosts = owedCosts(context, form.cardId, form.spell, listedCost, permissionCost)

    private fun owedCosts(
        context: EnumerationContext,
        cardId: EntityId,
        spell: CardDefinition?,
        listedCost: ManaCost?,
        permissionCost: AdditionalCost? = null,
    ): OwedCosts = owedCosts(context, cardId, spell, listedCost, listOfNotNull(permissionCost))

    /**
     * Read off the shared spell-cost seam, so every cost kind brings its own picker and affordability
     * check. Every picker the cast owes is published — the first leads, the rest ride in
     * `alsoRequired` — so an escape spell that also prints "discard a card" (Big Score under
     * Underworld Breach) asks for both the discard and the escape exile (CR 601.2h). When the pass
     * prices one [CostLeg], that leg's costs replace the spell's either/or.
     *
     * One of [oneOfGoesElsewhere] pays another part of the cast (beam me up's returned creature), so it
     * can't also be one of the picks a "costs {N} less for each" counts.
     */
    private fun owedCosts(
        context: EnumerationContext,
        cardId: EntityId,
        spell: CardDefinition?,
        listedCost: ManaCost?,
        permissionCosts: List<AdditionalCost>,
        oneOfGoesElsewhere: List<EntityId> = emptyList(),
    ): OwedCosts {
        val script = spell?.script?.additionalCosts.orEmpty() +
            spell?.let { ManaSymbolCosts.spell(context.state, it.manaCost) }.orEmpty()
        val leg = context.costCalculator.costLeg?.let { CostLegs.of(script).getOrNull(it) }
        val printed = leg?.costs ?: script
        if (printed.isEmpty() && permissionCosts.isEmpty() && leg?.blight == null) return OwedCosts(null, payable = true, maxReduction = 0)
        val env = SpellCostEnumeration(context, cardId)
        val (payable, pickers) = additionalCostPresentation(env, printed + permissionCosts)
        val offer = SpellCostOffer()
        SpellCosts.enumerateAll(env, listOfNotNull(leg?.blight) + printed, offer)
        if (oneOfGoesElsewhere.isNotEmpty() && offer.reducingCandidates.containsAll(oneOfGoesElsewhere)) {
            // Giving up a mana source costs the discount least ([maxOfferReduction]).
            val sources = context.availableManaSources.mapTo(HashSet()) { it.entityId }
            offer.reducingCandidates -= oneOfGoesElsewhere.firstOrNull { it in sources } ?: oneOfGoesElsewhere.first()
        }
        val blight = leg?.blight?.let {
            AdditionalCostData(
                description = "creature to blight", costType = "Blight",
                validBlightTargets = offer.blightCreatures, blightAmount = it.blightAmount,
            )
        }
        val life = leg?.options.orEmpty().firstNotNullOfOrNull { (it as? AdditionalCost.Atom)?.atom as? CostAtom.PayLife }?.let {
            AdditionalCostData(description = it.description.replaceFirstChar(Char::uppercase), costType = "PayLife")
        }
        val info = withOthers(blight, withOthers(life, pickers))
        return OwedCosts(
            info?.countingFrom(listedCost),
            payable && (blight == null || blight.validBlightTargets.isNotEmpty()),
            maxOfferReduction(context, offer),
        )
    }

    /** This payload with its per-pick discount counting down from [listedCost]. */
    private fun AdditionalCostData.countingFrom(listedCost: ManaCost?): AdditionalCostData = copy(
        genericBeforeReduction = if (reductionPerPick > 0) listedCost?.genericAmount else genericBeforeReduction,
        alsoRequired = alsoRequired.map { it.countingFrom(listedCost) },
    )

    // =========================================================================
    // Intrinsic MayCastSelfFromZones (e.g., Squee, the Immortal)
    // =========================================================================

    private fun enumerateIntrinsicZoneCast(
        context: EnumerationContext,
        result: MutableList<LegalAction>,
        linkedExileCardIds: Set<EntityId>
    ) {
        val state = context.state
        val playerId = context.playerId

        for (zone in listOf(Zone.GRAVEYARD, Zone.EXILE)) {
            val zoneCards = if (zone == Zone.GRAVEYARD) context.graveyardForPlay else state.getZone(ZoneKey(playerId, zone))
            for (cardId in zoneCards) {
                val container = state.getEntity(cardId) ?: continue
                // Skip cards already handled by a direct MayPlayPermission (gate-open only;
                // a closed conditional gate must fall through to intrinsic cast permission)
                // or linked exile.
                if (zone == Zone.EXILE && state.hasMayPlayFor(cardId, playerId, context.conditionEvaluator, context.cardRegistry)) continue
                if (zone == Zone.EXILE && cardId in linkedExileCardIds) continue
                // A card exiled face down has no characteristics (CR 406.3a), so its own
                // "you may cast this card from exile" doesn't function (Eternal Scourge ruling).
                if (container.has<FaceDownComponent>()) continue
                val cardComponent = container.get<CardComponent>() ?: continue
                val cardDef = context.cardRegistry.getCard(cardComponent.name)?.withCastingCostsOf(state, cardId) ?: continue
                // The card grants its own cast-from-zone permission only if some MayCastSelfFromZones
                // names this zone AND its optional condition (e.g. Undead Sprinter's "a non-Zombie
                // creature died this turn") currently holds in the casting player's context. A
                // permission restricted to one casting ability (`castUsing`, "using its bestow
                // ability") is offered by that ability's own enumerator, never as an ordinary cast.
                val zoneCastAbility = com.wingedsheep.engine.mechanics.StickerGrants
                    .castingPermissions(state, cardId, cardDef)
                    .firstOrNull { ability ->
                        zone in ability.zones && ability.castUsing == null && (ability.condition == null ||
                            context.conditionEvaluator.evaluate(
                                state,
                                ability.condition!!,
                                com.wingedsheep.engine.handlers.EffectContext(
                                    sourceId = cardId, controllerId = playerId
                                )
                            ))
                    }
                if (zoneCastAbility == null) continue

                // Only non-land spells (Squee is a creature)
                if (cardComponent.typeLine.isLand) continue

                // The card's own printed additional costs (Skaab Ruinator's "exile three creature
                // cards from your graveyard") plus any cost bundled with the permission (Alien
                // Symbiosis: "by discarding a card in addition to paying its other costs").
                fun owed(listedCost: ManaCost?) = owedCosts(context, cardId, cardDef, listedCost, zoneCastAbility.additionalCost)

                val sourceZoneName = zone.name
                // A priced permission is announced as its own alternative cost, so the same card
                // keeps any plain-cast route another permission (Muldrotha) gives it.
                val zoneCast = if (zoneCastAbility.alternativeManaCost != null) {
                    CastSpell(playerId, cardId, useAlternativeCost = true, alternativeCostType = AlternativeCostType.SELF_ZONE)
                } else {
                    CastSpell(playerId, cardId)
                }
                if (context.cantCastSpell(cardId)) {
                    result.add(
                        LegalAction(
                            actionType = "CastSpell",
                            description = "Cast ${cardComponent.name}",
                            action = zoneCast,
                            affordable = false,
                            manaCostString = (zoneCastAbility.alternativeManaCost ?: cardComponent.manaCost).toString(),
                            sourceZone = sourceZoneName,
                            additionalCostInfo = owed(null).info
                        )
                    )
                } else {
                    val hasCorrectTiming = context.castTimingAllows(cardId)
                    val castRestrictions = cardDef.script.castRestrictions
                    val meetsRestrictions = context.legality.castRestrictionsMet(state, playerId, castRestrictions, cardId)
                    // A permission that names its own price pays it rather than the mana cost.
                    val listedPricing = context.costCalculator.priceByTargets(
                        state, cardDef, playerId, cardId, baseCost = zoneCastAbility.alternativeManaCost ?: cardDef.manaCost,
                        withTable = !context.skipAutoTapPreview, fromZone = zone,
                        zonePermissionModification = zoneCastAbility.costModification,
                    )
                    val owed = owed(listedPricing.open)
                    if (hasCorrectTiming && meetsRestrictions && owed.payable) {
                        offerOtherCosts(context, result, zone, zoneCast, cardDef, owed.info)
                    }
                    val pricing = listedPricing.reducedBy(owed.maxReduction)
                    val effectiveCost = pricing.min
                    val costString = effectiveCost.toString()
                    val costByTargetCount = pricing.byCountStrings()
                    val canAfford = canPayCast(
                        context, zoneCast, effectiveCost, context.paymentFor(cardId), owed.info,
                        printedPrice = zoneCastAbility.alternativeManaCost == null,
                    )

                    if (hasCorrectTiming && meetsRestrictions && canAfford && owed.payable) {
                        val targetReqs = buildList {
                            addAll(cardDef.script.targetRequirements)
                            cardDef.script.castAuraTarget?.let { add(it) }
                        }
                        val autoTapPreview = paidCostPreview(context, effectiveCost)

                        if (targetReqs.isNotEmpty()) {
                            val targetInfos = context.targetUtils.buildTargetInfos(state, playerId, targetReqs, sourceId = cardId, targetingSourceType = TargetingSourceType.SPELL)
                            val allSatisfied = context.targetUtils.allRequirementsSatisfied(targetInfos)
                            if (allSatisfied) {
                                val firstReq = targetReqs.first()
                                val firstInfo = targetInfos.first()
                                result.add(
                                    LegalAction(
                                        actionType = "CastSpell",
                                        description = "Cast ${cardComponent.name}",
                                        action = zoneCast,
                                        validTargets = firstInfo.validTargets,
                                        requiresTargets = true,
                                        targetCount = firstInfo.maxTargets,
                                        minTargets = firstInfo.minTargets,
                                        targetDescription = firstReq.description,
                                        targetRequirements = targetInfos.surfacedRequirements(),
                                        xConstrainsTargetManaValue = firstInfo.xConstrainsManaValue,
                                        xConstrainsTargetManaValueExactly = firstInfo.xConstrainsManaValueExactly,
                                        xConstrainsTargetPower = firstInfo.xConstrainsPower,
                                        xConstrainsTargetPowerAtMost = firstInfo.xConstrainsPowerAtMost,
                                        xConstrainsTargetCount = firstInfo.xConstrainsCount,
                                        xConstrainsTargetCountExactly = firstInfo.xConstrainsCountExactly,
                                        manaCostString = costString,
                                        manaCostByTargetCount = costByTargetCount,
                                        autoTapPreview = autoTapPreview,
                                        sourceZone = sourceZoneName,
                                        additionalCostInfo = owed.info
                                    )
                                )
                            }
                        } else {
                            result.add(
                                LegalAction(
                                    actionType = "CastSpell",
                                    description = "Cast ${cardComponent.name}",
                                    action = zoneCast,
                                    manaCostString = costString,
                                    manaCostByTargetCount = costByTargetCount,
                                    autoTapPreview = autoTapPreview,
                                    sourceZone = sourceZoneName,
                                    additionalCostInfo = owed.info
                                )
                            )
                        }
                    } else {
                        result.add(
                            LegalAction(
                                actionType = "CastSpell",
                                description = "Cast ${cardComponent.name}",
                                action = zoneCast,
                                affordable = false,
                                manaCostString = costString,
                                manaCostByTargetCount = costByTargetCount,
                                sourceZone = sourceZoneName,
                                additionalCostInfo = owed.info
                            )
                        )
                    }
                }
            }
        }
    }

    // =========================================================================
    // Graveyard permanents (MayPlayPermanentsFromGraveyard / Muldrotha)
    // =========================================================================

    private fun enumerateGraveyardPermanents(
        context: EnumerationContext,
        result: MutableList<LegalAction>
    ) {
        val state = context.state
        val playerId = context.playerId

        // Only the active player can use Muldrotha-style permissions
        if (!state.isActiveTurnFor(playerId)) return

        val graveyardCards = context.graveyardForPlay
        for (form in castForms(context, graveyardCards, fromGraveyard = true)) {
            val cardId = form.cardId
            val cardComponent = form.card

            // Only permanent spells (not lands — handled in PlayLandEnumerator; not instant/sorcery)
            if (cardComponent.typeLine.isLand) continue
            if (!cardComponent.typeLine.isPermanent) continue

            val permanentTypes = cardComponent.typeLine.cardTypes.filter { type ->
                type.isPermanent && context.castPermissionUtils.hasGraveyardPlayPermissionForType(state, playerId, type.name)
            }
            if (permanentTypes.isEmpty()) continue

            val cardDef = form.spell ?: continue
            val start = result.size

            if (context.cantCastSpell(cardId)) {
                result.add(
                    LegalAction(
                        actionType = "CastSpell",
                        description = "Cast ${cardComponent.name}",
                        action = CastSpell(playerId, cardId, faceIndex = form.faceIndex),
                        affordable = false,
                        manaCostString = cardComponent.manaCost.toString(),
                        sourceZone = "GRAVEYARD"
                    )
                )
            } else {
                val hasCorrectTiming = context.castTimingAllows(cardId, form.castAs)
                val castRestrictions = cardDef.script.castRestrictions
                val meetsRestrictions = context.legality.castRestrictionsMet(state, playerId, castRestrictions, cardId)
                val listedPricing = context.costCalculator.priceByTargets(
                    state, cardDef, playerId, cardId, withTable = !context.skipAutoTapPreview, fromZone = Zone.GRAVEYARD, card = form.printed ?: cardDef,
                )
                val owed = owedCosts(context, form, listedPricing.open)
                if (hasCorrectTiming && meetsRestrictions && owed.payable) {
                    offerOtherCosts(
                        context, result, Zone.GRAVEYARD,
                        CastSpell(playerId, cardId, faceIndex = form.faceIndex), cardDef, owed.info,
                    )
                }
                val pricing = listedPricing.reducedBy(owed.maxReduction)
                val effectiveCost = pricing.min
                val costString = effectiveCost.toString()
                val costByTargetCount = pricing.byCountStrings()
                val canAfford = owed.payable && canPayCast(
                    context, CastSpell(playerId, cardId, faceIndex = form.faceIndex), effectiveCost, form.payment, owed.info, printedPrice = true,
                )

                if (hasCorrectTiming && meetsRestrictions && canAfford) {
                    val targetReqs = buildList {
                        addAll(cardDef.script.targetRequirements)
                        cardDef.script.castAuraTarget?.let { add(it) }
                    }
                    val autoTapPreview = paidCostPreview(context, effectiveCost)

                    if (targetReqs.isNotEmpty()) {
                        val targetInfos = context.targetUtils.buildTargetInfos(state, playerId, targetReqs, sourceId = cardId, targetingSourceType = TargetingSourceType.SPELL)
                        val allSatisfied = context.targetUtils.allRequirementsSatisfied(targetInfos)
                        if (allSatisfied) {
                            val firstReq = targetReqs.first()
                            val firstInfo = targetInfos.first()
                            result.add(
                                LegalAction(
                                    actionType = "CastSpell",
                                    description = "Cast ${cardComponent.name}",
                                    action = CastSpell(playerId, cardId, faceIndex = form.faceIndex),
                                    validTargets = firstInfo.validTargets,
                                    requiresTargets = true,
                                    targetCount = firstInfo.maxTargets,
                                    minTargets = firstInfo.minTargets,
                                    targetDescription = firstReq.description,
                                    targetRequirements = targetInfos.surfacedRequirements(),
                                    manaCostString = costString,
                                    manaCostByTargetCount = costByTargetCount, additionalCostInfo = owed.info,
                                    autoTapPreview = autoTapPreview,
                                    sourceZone = "GRAVEYARD"
                                )
                            )
                        }
                    } else {
                        result.add(
                            LegalAction(
                                actionType = "CastSpell",
                                description = "Cast ${cardComponent.name}",
                                action = CastSpell(playerId, cardId, faceIndex = form.faceIndex),
                                manaCostString = costString,
                                manaCostByTargetCount = costByTargetCount, additionalCostInfo = owed.info,
                                autoTapPreview = autoTapPreview,
                                sourceZone = "GRAVEYARD"
                            )
                        )
                    }
                } else {
                    result.add(
                        LegalAction(
                            actionType = "CastSpell",
                            description = "Cast ${cardComponent.name}",
                            action = CastSpell(playerId, cardId, faceIndex = form.faceIndex),
                            affordable = false,
                            manaCostString = costString,
                            manaCostByTargetCount = costByTargetCount, additionalCostInfo = owed.info,
                            sourceZone = "GRAVEYARD"
                        )
                    )
                }
            }
            // One offer per available type. A permanent may also be cast through its own
            // permission, which doesn't spend any of these allowances.
            for (index in start until result.size) {
                val offer = result[index]
                val cast = offer.action as? CastSpell ?: continue
                for ((i, type) in permanentTypes.withIndex()) {
                    val marked = offer.copy(
                        description = "${offer.description} (use ${type.name.lowercase()} allowance)",
                        action = cast.copy(graveyardCastRider = GraveyardCastRiderSelection(permanentType = type)),
                    )
                    if (i == 0) result[index] = marked else result.add(marked)
                }
            }
        }
    }

    // =========================================================================
    // Graveyard creatures with forage (Osteomancer Adept-style)
    // =========================================================================

    // =========================================================================
    // Aftermath (the aftermath half of a split card in your graveyard)
    // =========================================================================

    /**
     * Aftermath (CR 702.127a): "You may cast this half of this split card from your graveyard."
     * Offers only the aftermath half, for its own printed mana cost at the normal timing for its
     * type; the card's other half gains nothing here. The half's own target requirements and cast
     * restrictions apply, exactly as for a split half cast from hand.
     */
    private fun enumerateAftermath(
        context: EnumerationContext,
        result: MutableList<LegalAction>
    ) {
        val state = context.state
        val playerId = context.playerId
        for (cardId in context.graveyardForPlay) {
            if (state.projectedState.hasLostAbilitiesInGraveyard(cardId)) continue
            val cardComponent = state.getEntity(cardId)?.get<CardComponent>() ?: continue
            val cardDef = context.cardRegistry.getCard(cardComponent.cardDefinitionId)?.withCastingCostsOf(state, cardId) ?: continue
            if (cardDef.layout != com.wingedsheep.sdk.model.CardLayout.SPLIT) continue
            cardDef.cardFaces.forEachIndexed { faceIndex, face ->
                if (!AftermathCasts.isAftermath(face)) return@forEachIndexed
                // A may-play permission on this card already offered the same cast.
                if (result.any { it.action == CastSpell(playerId, cardId, faceIndex = faceIndex) }) return@forEachIndexed
                if (context.cantCastSpell(cardId)) return@forEachIndexed
                if (!context.legality.castRestrictionsMet(state, playerId, face.script.castRestrictions, cardId)) return@forEachIndexed
                SplitFaceCastOffers.offer(
                    context, cardId, cardDef, faceIndex, face, result,
                    sourceZone = "GRAVEYARD", descriptionSuffix = " (Aftermath)",
                )
            }
        }
    }

    // =========================================================================
    // Flashback (cards in graveyard with Flashback keyword)
    // =========================================================================

    private fun enumerateFlashback(
        context: EnumerationContext,
        result: MutableList<LegalAction>
    ) {
        for (form in castForms(context, context.graveyardForPlay, fromGraveyard = true)) {
            offerFlashback(context, result, form)
        }
    }

    private fun offerFlashback(context: EnumerationContext, result: MutableList<LegalAction>, form: CastForm) {
        val state = context.state
        val playerId = context.playerId
        val cardId = form.cardId
        val cardDef = form.spell ?: return
        val options = FlashbackGrants.availableFlashback(
            state, cardId, form.printed, playerId, context.cardRegistry, context.predicateEvaluator,
            castAs = form.castAs,
        )
        if (options.isEmpty()) return
        val flashSpellTarget = if (context.castTimingAllows(cardId, form.castAs)) null
            else cardDef.script.conditionalFlashTarget ?: return

        for (flashback in options) {
            val action = CastSpell(
                playerId, cardId, useAlternativeCost = true, alternativeCostType = AlternativeCostType.FLASHBACK,
                flashbackAbility = flashback, faceIndex = form.faceIndex,
            )
            val label = when {
                options.size == 1 -> "Flashback"
                flashback.minimumXValue > 0 -> "${flashback.description}, X ≥ ${flashback.minimumXValue}"
                else -> flashback.description
            }
            val description = "Cast ${form.card.name} ($label)"
            if (context.cantCastSpell(cardId)) {
                result.add(
                    LegalAction(
                        actionType = "CastWithFlashback",
                        description = description,
                        action = action,
                        affordable = false,
                        manaCostString = flashback.cost.toString(),
                        sourceZone = "GRAVEYARD"
                    )
                )
                continue
            }

            // Check cast restrictions
            val castRestrictions = cardDef.script.castRestrictions
            if (!context.legality.castRestrictionsMet(state, playerId, castRestrictions, cardId)) continue

            // Calculate effective flashback cost (applying cost reductions/increases)
            val listedPricing = context.costCalculator.priceByTargets(
                state, cardDef, playerId, cardId, baseCost = flashback.cost, withTable = !context.skipAutoTapPreview,
                fromZone = Zone.GRAVEYARD, castUsing = Keyword.FLASHBACK, card = form.printed ?: cardDef,
            )
            // A flashback cast owes the card's printed additional costs as well as flashback's own
            // bundled one ("its flashback cost and any additional costs").
            val owed = owedCosts(context, form, listedPricing.open, flashback.additionalCost)
            val pricing = listedPricing.reducedBy(owed.maxReduction)
            val effectiveCost = pricing.min
            val costString = effectiveCost.toString()
            val costByTargetCount = pricing.byCountStrings()
            // Flashback casts from the caster's own graveyard, so conditional mana is judged with
            // that origin (Rootcoil Creeper's "cast spells from your graveyard").
            val spellContext = context.paymentFor(cardId, colors = form.colors, isFlashbackCast = true)
            val canAfford = canPayCast(context, CastSpell(playerId, cardId, faceIndex = form.faceIndex), effectiveCost, spellContext, owed.info)
            // A flashback cost with {X} (Increasing Confusion's {X}{U}) announces X as it's cast
            // (CR 601.2b), so the offer carries the X slider and the largest X the player can pay.
            val hasXCost = effectiveCost.hasX
            val maxAffordableX: Int? = if (hasXCost) context.costCalculator.maxAffordableX(
                state, cardDef, playerId, cardId,
                payable = context.manaSolver.getAvailableManaCount(state, playerId,
                    precomputedSources = context.availableManaSources) + context.assistReach(spellContext) -
                    context.manaSolver.leastManaOwed(state, playerId, effectiveCost),
                xCount = effectiveCost.xCount, fromZone = Zone.GRAVEYARD
            ) else null

            if (!canAfford || !owed.payable) {
                result.add(
                    LegalAction(
                        actionType = "CastWithFlashback",
                        description = description,
                        action = action,
                        affordable = false,
                        manaCostString = costString,
                        manaCostByTargetCount = costByTargetCount,
                        additionalCostInfo = owed.info,
                        hasXCost = hasXCost,
                        maxAffordableX = maxAffordableX,
                        sourceZone = "GRAVEYARD"
                    )
                )
                continue
            }

            val targetReqs = buildList {
                if (flashSpellTarget != null) add(flashSpellTarget) else {
                    addAll(cardDef.script.targetRequirements)
                    cardDef.script.castAuraTarget?.let { add(it) }
                }
            }

            val autoTapPreview = if (context.skipAutoTapPreview) null else {
                context.manaSolver.solve(
                    state, playerId, effectiveCost, precomputedSources = context.availableManaSources, spellContext = spellContext
                )?.sources?.map { it.entityId }
            }

            if (targetReqs.isNotEmpty()) {
                val targetInfos = context.targetUtils.buildTargetInfos(state, playerId, targetReqs, sourceId = cardId, targetingSourceType = TargetingSourceType.SPELL)
                val allSatisfied = context.targetUtils.allRequirementsSatisfied(targetInfos)
                if (allSatisfied) {
                    val firstReq = targetReqs.first()
                    val firstInfo = targetInfos.first()
                    result.add(
                        LegalAction(
                            actionType = "CastWithFlashback",
                            description = description,
                            action = action,
                            validTargets = firstInfo.validTargets,
                            requiresTargets = true,
                            targetCount = firstInfo.maxTargets,
                            minTargets = firstInfo.minTargets,
                            targetDescription = firstReq.description,
                            targetRequirements = targetInfos.surfacedRequirements(),
                            manaCostString = costString,
                            manaCostByTargetCount = costByTargetCount,
                            additionalCostInfo = owed.info,
                            hasXCost = hasXCost,
                            maxAffordableX = maxAffordableX,
                            autoTapPreview = autoTapPreview,
                            sourceZone = "GRAVEYARD"
                        )
                    )
                }
            } else {
                result.add(
                    LegalAction(
                        actionType = "CastWithFlashback",
                        description = description,
                        action = action,
                        manaCostString = costString,
                        manaCostByTargetCount = costByTargetCount,
                        additionalCostInfo = owed.info,
                        hasXCost = hasXCost,
                        maxAffordableX = maxAffordableX,
                        autoTapPreview = autoTapPreview,
                        sourceZone = "GRAVEYARD"
                    )
                )
            }
        }
    }

    /**
     * Beam me up: one action per offer (the card's printed ability, and each granter such as
     * Scotty), each owing its mana cost plus returning a creature from that offer's pool. It grants
     * no timing permission of its own, so the spell's normal timing (or a flash grant) applies.
     */
    private fun enumerateBeamMeUp(context: EnumerationContext, result: MutableList<LegalAction>) {
        val state = context.state
        val playerId = context.playerId
        for (form in castForms(context, context.graveyardForPlay, fromGraveyard = true)) {
            val cardId = form.cardId
            val card = form.card
            val definition = form.spell ?: continue
            if (!context.castTimingAllows(cardId, form.castAs)) continue
            if (!context.legality.castRestrictionsMet(state, playerId, definition.script.castRestrictions, cardId)) continue
            val offers = BeamMeUp.options(state, cardId, playerId, context.cardRegistry, context.predicateEvaluator, form.castAs)
            for (beam in offers) {
                if (beam.creatures.isEmpty()) continue
                val listedPricing = context.costCalculator.priceByTargets(
                    state, definition, playerId, cardId, baseCost = beam.cost,
                    withTable = !context.skipAutoTapPreview, fromZone = Zone.GRAVEYARD, card = form.printed ?: definition,
                )
                val owed = owedCosts(context, cardId, definition, listedPricing.open, emptyList(), oneOfGoesElsewhere = beam.creatures)
                val pricing = listedPricing.reducedBy(owed.maxReduction)
                val mana = pricing.min
                val spellContext = context.paymentFor(cardId, card, colors = form.colors)
                val bounce = AdditionalCostData(
                    description = "a creature you control to return to its owner's hand",
                    costType = "BouncePermanent", validBounceTargets = beam.creatures, bounceCount = 1
                )
                val costInfo = withOthers(owed.info, bounce)
                val requirements = definition.script.targetRequirements
                val targets = context.targetUtils.buildTargetInfos(state, playerId, requirements, cardId, TargetingSourceType.SPELL)
                if (!context.targetUtils.allRequirementsSatisfied(targets)) continue
                val affordable = !context.cantCastSpell(cardId) && owed.payable &&
                    canPayCast(context, CastSpell(playerId, cardId, faceIndex = form.faceIndex), mana, spellContext, owed.info)
                val maxX = if (mana.hasX) context.costCalculator.maxAffordableX(
                    state, definition, playerId, cardId,
                    payable = context.manaSolver.getAvailableManaCount(state, playerId,
                        precomputedSources = context.availableManaSources) - context.manaSolver.leastManaOwed(state, playerId, mana),
                    xCount = mana.xCount, fromZone = Zone.GRAVEYARD
                ) else null
                result.add(LegalAction(
                    actionType = "CastWithAlternativeCost",
                    description = "Cast ${card.name} (Beam me up ${beam.cost}${beamSourceSuffix(state, beam)})",
                    action = CastSpell(playerId, cardId, useAlternativeCost = true,
                        alternativeCostType = AlternativeCostType.BEAM_ME_UP, beamMeUpSource = beam.sourceId, faceIndex = form.faceIndex),
                    affordable = affordable,
                    validTargets = targets.firstOrNull()?.validTargets,
                    requiresTargets = requirements.isNotEmpty(),
                    targetCount = targets.firstOrNull()?.maxTargets ?: 1,
                    minTargets = targets.firstOrNull()?.minTargets ?: requirements.firstOrNull()?.effectiveMinCount ?: 1,
                    targetDescription = requirements.firstOrNull()?.description,
                    targetRequirements = targets.surfacedRequirements(),
                    manaCostString = mana.toString(), manaCostByTargetCount = pricing.byCountStrings(),
                    hasXCost = mana.hasX, maxAffordableX = maxX,
                    additionalCostInfo = costInfo, sourceZone = "GRAVEYARD",
                    autoTapPreview = if (context.skipAutoTapPreview || !affordable) null else context.manaSolver.solve(
                        state, playerId, mana, precomputedSources = context.availableManaSources, spellContext = spellContext
                    )?.sources?.map { it.entityId }
                ))
            }
        }
    }

    /** Names the granter on a granted offer, so it reads apart from the card's printed one. */
    private fun beamSourceSuffix(state: GameState, beam: BeamMeUp.Offer): String =
        beam.sourceId?.let { state.getEntity(it)?.get<CardComponent>()?.name }?.let { " — from $it" }.orEmpty()

    // =========================================================================
    // Mayhem (cards in graveyard with the Mayhem keyword, discarded this turn)
    // =========================================================================

    /**
     * Mayhem (CR 702.187): cast a card from your graveyard for its Mayhem cost, but only if you
     * discarded it this turn. Grants no timing permission (normal timing — sorcery speed unless the
     * card is an instant or has flash) and, unlike Flashback/Harmonize, does NOT exile the spell on
     * resolution (handled by the absence of any Mayhem branch in `StackResolver`). Lands with the
     * no-cost Mayhem form (CR 702.187c, Oscorp Industries) are *played*, not cast, and are handled
     * by the land-play path — skipped here.
     */
    private fun enumerateMayhem(
        context: EnumerationContext,
        result: MutableList<LegalAction>
    ) {
        val state = context.state
        val playerId = context.playerId
        val graveyardCards = context.graveyardForPlay
        val discardedThisTurn = state.getEntity(playerId)
            ?.get<com.wingedsheep.engine.state.components.player.CardsDiscardedThisTurnComponent>()
            ?.cardIds ?: emptyList()
        if (discardedThisTurn.isEmpty()) return

        for (form in castForms(context, graveyardCards, fromGraveyard = true)) {
            val cardId = form.cardId
            // The Mayhem gate (CR 702.187b): "as long as you discarded this card this turn".
            if (cardId !in discardedThisTurn) continue

            val cardComponent = form.card
            // Lands are played (CR 702.187c), not cast — handled elsewhere.
            if (cardComponent.typeLine.isLand) continue
            val cardDef = form.spell ?: continue

            val mayhem = MayhemGrants.effectiveMayhem(
                state, cardId, form.printed, playerId, context.cardRegistry, context.predicateEvaluator,
                castAs = form.castAs,
            ) ?: continue

            // Timing: Mayhem grants no permission — instants/flash any time, else sorcery speed.
            if (!context.castTimingAllows(cardId, form.castAs)) continue

            if (context.cantCastSpell(cardId)) {
                result.add(
                    LegalAction(
                        actionType = "CastWithMayhem",
                        description = "Cast ${cardComponent.name} (Mayhem)",
                        action = CastSpell(playerId, cardId, useAlternativeCost = true, alternativeCostType = AlternativeCostType.MAYHEM, faceIndex = form.faceIndex),
                        affordable = false,
                        manaCostString = mayhem.cost.toString(),
                        sourceZone = "GRAVEYARD"
                    )
                )
                continue
            }

            val castRestrictions = cardDef.script.castRestrictions
            if (!context.legality.castRestrictionsMet(state, playerId, castRestrictions, cardId)) continue

            val listedPricing = context.costCalculator.priceByTargets(
                state, cardDef, playerId, cardId, baseCost = mayhem.cost, withTable = !context.skipAutoTapPreview,
                fromZone = Zone.GRAVEYARD, card = form.printed ?: cardDef,
            )
            val owed = owedCosts(context, form, listedPricing.open)
            val pricing = listedPricing.reducedBy(owed.maxReduction)
            val effectiveCost = pricing.min
            val costString = effectiveCost.toString()
            val costByTargetCount = pricing.byCountStrings()
            val canAfford = owed.payable && canPayCast(
                context, CastSpell(playerId, cardId, faceIndex = form.faceIndex), effectiveCost, form.payment, owed.info,
            )

            if (!canAfford) {
                result.add(
                    LegalAction(
                        actionType = "CastWithMayhem",
                        description = "Cast ${cardComponent.name} (Mayhem)",
                        action = CastSpell(playerId, cardId, useAlternativeCost = true, alternativeCostType = AlternativeCostType.MAYHEM, faceIndex = form.faceIndex),
                        affordable = false,
                        manaCostString = costString,
                        manaCostByTargetCount = costByTargetCount, additionalCostInfo = owed.info,
                        sourceZone = "GRAVEYARD"
                    )
                )
                continue
            }

            val targetReqs = buildList {
                addAll(cardDef.script.targetRequirements)
                cardDef.script.castAuraTarget?.let { add(it) }
            }

            val autoTapPreview = if (context.skipAutoTapPreview) null else {
                context.manaSolver.solve(state, playerId, effectiveCost, spellContext = form.payment, precomputedSources = context.availableManaSources)
                    ?.sources?.map { it.entityId }
            }

            if (targetReqs.isNotEmpty()) {
                val targetInfos = context.targetUtils.buildTargetInfos(state, playerId, targetReqs, sourceId = cardId, targetingSourceType = TargetingSourceType.SPELL)
                val allSatisfied = context.targetUtils.allRequirementsSatisfied(targetInfos)
                if (allSatisfied) {
                    val firstReq = targetReqs.first()
                    val firstInfo = targetInfos.first()
                    result.add(
                        LegalAction(
                            actionType = "CastWithMayhem",
                            description = "Cast ${cardComponent.name} (Mayhem)",
                            action = CastSpell(playerId, cardId, useAlternativeCost = true, alternativeCostType = AlternativeCostType.MAYHEM, faceIndex = form.faceIndex),
                            validTargets = firstInfo.validTargets,
                            requiresTargets = true,
                            targetCount = firstInfo.maxTargets,
                            minTargets = firstInfo.minTargets,
                            targetDescription = firstReq.description,
                            targetRequirements = targetInfos.surfacedRequirements(),
                            manaCostString = costString,
                            manaCostByTargetCount = costByTargetCount, additionalCostInfo = owed.info,
                            autoTapPreview = autoTapPreview,
                            sourceZone = "GRAVEYARD"
                        )
                    )
                }
            } else {
                result.add(
                    LegalAction(
                        actionType = "CastWithMayhem",
                        description = "Cast ${cardComponent.name} (Mayhem)",
                        action = CastSpell(playerId, cardId, useAlternativeCost = true, alternativeCostType = AlternativeCostType.MAYHEM, faceIndex = form.faceIndex),
                        manaCostString = costString,
                        manaCostByTargetCount = costByTargetCount, additionalCostInfo = owed.info,
                        autoTapPreview = autoTapPreview,
                        sourceZone = "GRAVEYARD"
                    )
                )
            }
        }
    }

    // =========================================================================
    // Escape (cards in graveyard with the Escape keyword)
    // =========================================================================

    /**
     * Escape (CR 702.138a): cast a card from your graveyard for its escape cost — the escape mana
     * plus the bundled non-mana half (usually "exile N other cards from your graveyard"), on top of
     * any additional costs the card itself prints. Grants no timing permission (instants and flash
     * cards any time, everything else at sorcery speed) and, like Mayhem, does NOT exile the spell
     * on resolution. The exile pool never includes the card being cast (`SpellCostEnumeration`
     * excludes it), so a graveyard holding the card and four others can't pay "exile five other".
     */
    private fun enumerateEscape(
        context: EnumerationContext,
        result: MutableList<LegalAction>
    ) {
        val state = context.state
        val playerId = context.playerId

        for (form in castForms(context, context.graveyardForPlay, fromGraveyard = true)) {
            val cardId = form.cardId
            val spell = form.spell ?: continue
            if (form.card.typeLine.isLand) continue
            // An escape costing the card's mana cost costs the Adventure's or the half's when that is cast.
            val escapeOptions = EscapeCasts.availableEscape(
                state, cardId, form.printed, playerId, context.cardRegistry, context.predicateEvaluator, form.castAs
            )
            if (escapeOptions.isEmpty() || !context.castTimingAllows(cardId, form.castAs)) continue
            for (escape in escapeOptions) {
                val action = CastSpell(playerId, cardId, useAlternativeCost = true, alternativeCostType = AlternativeCostType.ESCAPE, escapeAbility = escape, faceIndex = form.faceIndex)
                fun offer(
                    affordable: Boolean,
                    costString: String,
                    costInfo: com.wingedsheep.engine.legalactions.AdditionalCostData? = null,
                    costByTargetCount: Map<Int, String>? = null,
                ) = LegalAction(
                    actionType = "CastWithEscape",
                    description = "Cast ${spell.name} (Escape: ${escape.cost}${escape.additionalCost?.let { "; ${it.description}" }.orEmpty()})",
                    action = action,
                    affordable = affordable,
                    manaCostString = costString,
                    manaCostByTargetCount = costByTargetCount,
                    additionalCostInfo = costInfo,
                    sourceZone = "GRAVEYARD"
                )

                if (context.cantCastSpell(cardId)) {
                    result.add(offer(affordable = false, costString = escape.cost.toString()))
                    continue
                }
                if (!context.legality.castRestrictionsMet(state, playerId, spell.script.castRestrictions, cardId)) continue

                val listedPricing = context.costCalculator.priceByTargets(
                    state, spell, playerId, cardId, baseCost = escape.cost, withTable = !context.skipAutoTapPreview,
                    fromZone = Zone.GRAVEYARD, card = form.printed ?: spell,
                )
                val owed = owedCosts(context, form, listedPricing.open, escape.additionalCost)
                val pricing = listedPricing.reducedBy(owed.maxReduction)
                val effectiveCost = pricing.min
                val costString = effectiveCost.toString()
                val costByTargetCount = pricing.byCountStrings()
                val canAfford = canPayCast(context, CastSpell(playerId, cardId, faceIndex = form.faceIndex), effectiveCost, form.payment, owed.info)
                if (!canAfford || !owed.payable) {
                    result.add(offer(affordable = false, costString = costString, costInfo = owed.info, costByTargetCount = costByTargetCount))
                    continue
                }

                val autoTapPreview = if (context.skipAutoTapPreview) null else {
                    context.manaSolver.solve(state, playerId, effectiveCost, spellContext = form.payment, precomputedSources = context.availableManaSources)
                        ?.sources?.map { it.entityId }
                }
                val targetReqs = buildList {
                    addAll(spell.script.targetRequirements)
                    spell.script.castAuraTarget?.let { add(it) }
                }
                if (targetReqs.isEmpty()) {
                    result.add(offer(affordable = true, costString = costString, costInfo = owed.info, costByTargetCount = costByTargetCount).copy(autoTapPreview = autoTapPreview))
                    continue
                }
                val targetInfos = context.targetUtils.buildTargetInfos(state, playerId, targetReqs, sourceId = cardId, targetingSourceType = TargetingSourceType.SPELL)
                if (!context.targetUtils.allRequirementsSatisfied(targetInfos)) continue
                val firstReq = targetReqs.first()
                val firstInfo = targetInfos.first()
                result.add(
                    offer(affordable = true, costString = costString, costInfo = owed.info, costByTargetCount = costByTargetCount).copy(
                        validTargets = firstInfo.validTargets,
                        requiresTargets = true,
                        targetCount = firstInfo.maxTargets,
                        minTargets = firstInfo.minTargets,
                        targetDescription = firstReq.description,
                        targetRequirements = targetInfos.surfacedRequirements(),
                        autoTapPreview = autoTapPreview,
                    )
                )
            }
        }
    }

    // =========================================================================
    // Disturb (cards in graveyard with the Disturb keyword)
    // =========================================================================

    /**
     * Disturb (CR 702.146a): "You may cast this card transformed from your graveyard by paying
     * [cost] rather than its mana cost."
     *
     * Everything except the cost is read off the **back** face, because that is the face the spell
     * will have on the stack (CR 712.8c): its card types decide the timing, its target requirements
     * and `auraTarget` decide what has to be chosen (the Innistrad cycle's Aura backs enchant a
     * creature), and its name is what the offer is labelled with — the player is picking "cast this
     * as Luminous Phantom", not "cast Lunarch Veteran". The cost is the front face's disturb
     * keyword, run through the same battlefield cost-modifier pipeline as any other cast.
     *
     * Disturb grants no timing permission of its own, so a permanent back face is sorcery-speed
     * unless it has flash.
     */
    private fun enumerateDisturb(
        context: EnumerationContext,
        result: MutableList<LegalAction>
    ) {
        val state = context.state
        val playerId = context.playerId
        val graveyardCards = context.graveyardForPlay

        for (cardId in graveyardCards) {
            val container = state.getEntity(cardId) ?: continue
            val cardComponent = container.get<CardComponent>() ?: continue
            val cardDef = context.cardRegistry.getCard(cardComponent.cardDefinitionId)?.withCastingCostsOf(state, cardId) ?: continue

            if (state.projectedState.hasLostAbilitiesInGraveyard(cardId)) continue
            val disturb = DisturbCasts.printedDisturb(cardDef) ?: continue
            val backFace = DisturbCasts.castFace(cardDef) ?: continue

            if (!context.castTimingAllows(cardId, backFace)) continue

            val description = "Cast ${backFace.name} (Disturb)"
            val disturbAction = CastSpell(
                playerId, cardId,
                useAlternativeCost = true,
                alternativeCostType = AlternativeCostType.DISTURB
            )

            if (context.cantCastSpell(cardId)) {
                result.add(
                    LegalAction(
                        actionType = "CastWithDisturb",
                        description = description,
                        action = disturbAction,
                        affordable = false,
                        manaCostString = disturb.cost.toString(),
                        sourceZone = "GRAVEYARD",
                        // CR 712.8c: the spell is the back face, so the client renders the offer as it.
                        castsTransformed = true
                    )
                )
                continue
            }

            // Cast restrictions are a property of the whole card, so they are read from the front
            // face's script exactly as a normal cast of this card would.
            if (!context.legality.castRestrictionsMet(state, playerId, cardDef.script.castRestrictions, cardId)) continue

            val pricing = context.costCalculator.priceByTargets(

                state, cardDef, playerId, cardId, baseCost = disturb.cost, withTable = !context.skipAutoTapPreview,
                fromZone = Zone.GRAVEYARD,

            )

            val effectiveCost = pricing.min
            val costString = effectiveCost.toString()
            val costByTargetCount = pricing.byCountStrings()
            // Cast from the caster's own graveyard for its disturb cost — the facts "spend this
            // mana only to pay a disturb cost" / "cast spells from your graveyard" are judged by.
            // Built from the card's own component exactly as the payment path builds it.
            val spellContext = context.paymentFor(cardId, isDisturbCast = true)
            val canAfford = canPayCast(context, disturbAction, effectiveCost, spellContext)

            if (!canAfford) {
                result.add(
                    LegalAction(
                        actionType = "CastWithDisturb",
                        description = description,
                        action = disturbAction,
                        affordable = false,
                        manaCostString = costString,
                        manaCostByTargetCount = costByTargetCount,
                        sourceZone = "GRAVEYARD",
                        // CR 712.8c: the spell is the back face, so the client renders the offer as it.
                        castsTransformed = true
                    )
                )
                continue
            }

            val targetReqs = buildList {
                addAll(backFace.script.targetRequirements)
                backFace.script.castAuraTarget?.let { add(it) }
            }

            val autoTapPreview = if (context.skipAutoTapPreview) null else {
                context.manaSolver.solve(
                    state, playerId, effectiveCost, precomputedSources = context.availableManaSources, spellContext = spellContext
                )?.sources?.map { it.entityId }
            }

            if (targetReqs.isNotEmpty()) {
                val targetInfos = context.targetUtils.buildTargetInfos(state, playerId, targetReqs, sourceId = cardId, targetingSourceType = TargetingSourceType.SPELL,
                    spellSubtypes = backFace.typeLine.subtypes.mapTo(mutableSetOf()) { it.value })
                if (!context.targetUtils.allRequirementsSatisfied(targetInfos)) continue
                val firstReq = targetReqs.first()
                val firstInfo = targetInfos.first()
                result.add(
                    LegalAction(
                        actionType = "CastWithDisturb",
                        description = description,
                        action = disturbAction,
                        validTargets = firstInfo.validTargets,
                        requiresTargets = true,
                        targetCount = firstInfo.maxTargets,
                        minTargets = firstInfo.minTargets,
                        targetDescription = firstReq.description,
                        targetRequirements = targetInfos.surfacedRequirements(),
                        manaCostString = costString,
                        manaCostByTargetCount = costByTargetCount,
                        autoTapPreview = autoTapPreview,
                        sourceZone = "GRAVEYARD",
                        // CR 712.8c: the spell is the back face, so the client renders the offer as it.
                        castsTransformed = true
                    )
                )
            } else {
                result.add(
                    LegalAction(
                        actionType = "CastWithDisturb",
                        description = description,
                        action = disturbAction,
                        manaCostString = costString,
                        manaCostByTargetCount = costByTargetCount,
                        autoTapPreview = autoTapPreview,
                        sourceZone = "GRAVEYARD",
                        // CR 712.8c: the spell is the back face, so the client renders the offer as it.
                        castsTransformed = true
                    )
                )
            }
        }
    }

    // =========================================================================
    // Harmonize (cards in graveyard with Harmonize keyword)
    // =========================================================================

    private fun enumerateHarmonize(
        context: EnumerationContext,
        result: MutableList<LegalAction>
    ) {
        for (form in castForms(context, context.graveyardForPlay, fromGraveyard = true)) {
            offerHarmonize(context, result, form)
        }
    }

    private fun offerHarmonize(context: EnumerationContext, result: MutableList<LegalAction>, form: CastForm) {
        val state = context.state
        val playerId = context.playerId
        val cardId = form.cardId
        val cardDef = form.spell ?: return
        val options = HarmonizeGrants.availableHarmonize(state, cardId, form.printed, form.castAs)
        if (options.isEmpty() || !context.castTimingAllows(cardId, form.castAs)) return

        for (harmonize in options) {
            val action = CastSpell(
                playerId, cardId, useAlternativeCost = true, alternativeCostType = AlternativeCostType.HARMONIZE,
                harmonizeAbility = harmonize, faceIndex = form.faceIndex,
            )
            val label = if (options.size == 1) "Harmonize" else harmonize.description
            val description = "Cast ${form.card.name} ($label)"
            if (context.cantCastSpell(cardId)) {
                result.add(
                    LegalAction(
                        actionType = "CastWithHarmonize",
                        description = description,
                        action = action,
                        affordable = false,
                        manaCostString = harmonize.cost.toString(),
                        hasHarmonize = true,
                        sourceZone = "GRAVEYARD"
                    )
                )
                continue
            }

            val castRestrictions = cardDef.script.castRestrictions
            if (!context.legality.castRestrictionsMet(state, playerId, castRestrictions, cardId)) continue

            val listedPricing = context.costCalculator.priceByTargets(
                state, cardDef, playerId, cardId, baseCost = harmonize.cost, withTable = !context.skipAutoTapPreview,
                fromZone = Zone.GRAVEYARD, card = form.printed ?: cardDef,
            )
            val owed = owedCosts(context, form, listedPricing.open)
            val pricing = listedPricing.reducedBy(owed.maxReduction)
            val effectiveCost = pricing.min
            val costString = effectiveCost.toString()
            val costByTargetCount = pricing.byCountStrings()
            val harmonizeCreatures = context.costUtils.findHarmonizeCreatures(state, playerId)
            // Harmonize casts from the graveyard, so eligible conditional mana is judged with
            // isFromHand = false (a "cast from a non-hand zone only" restriction applies here).
            val harmonizeSpellContext = context.paymentFor(cardId, colors = form.colors)
            val canAfford = owed.payable && context.costUtils.canAffordWithHarmonize(
                state, playerId, effectiveCost, harmonizeCreatures,
                precomputedSources = context.availableManaSources, spellContext = harmonizeSpellContext
            )
            // X-cost Harmonize (e.g. Nature's Rhythm {X}{G}{G}{G}{G}): advertise X so the
            // client prompts for it. maxAffordableX folds in the best single-creature tap
            // reduction, since {X} is generic mana the tap can reduce (TDM release notes).
            val hasXCost = effectiveCost.hasX
            val maxAffordableX: Int? = if (hasXCost) {
                context.costUtils.maxAffordableXWithHarmonize(
                    state, playerId, effectiveCost, harmonizeCreatures,
                    precomputedSources = context.availableManaSources, spellContext = harmonizeSpellContext
                )
            } else null

            if (!canAfford) {
                result.add(
                    LegalAction(
                        actionType = "CastWithHarmonize",
                        description = description,
                        action = action,
                        affordable = false,
                        manaCostString = costString,
                        manaCostByTargetCount = costByTargetCount, additionalCostInfo = owed.info,
                        hasHarmonize = true,
                        harmonizeCreatures = harmonizeCreatures,
                        sourceZone = "GRAVEYARD"
                    )
                )
                continue
            }

            val targetReqs = buildList {
                addAll(cardDef.script.targetRequirements)
                cardDef.script.castAuraTarget?.let { add(it) }
            }

            if (targetReqs.isNotEmpty()) {
                val targetInfos = context.targetUtils.buildTargetInfos(state, playerId, targetReqs, sourceId = cardId, targetingSourceType = TargetingSourceType.SPELL)
                val allSatisfied = context.targetUtils.allRequirementsSatisfied(targetInfos)
                if (allSatisfied) {
                    val firstReq = targetReqs.first()
                    val firstInfo = targetInfos.first()
                    result.add(
                        LegalAction(
                            actionType = "CastWithHarmonize",
                            description = description,
                            action = action,
                            validTargets = firstInfo.validTargets,
                            requiresTargets = true,
                            targetCount = firstInfo.maxTargets,
                            minTargets = firstInfo.minTargets,
                            targetDescription = firstReq.description,
                            targetRequirements = targetInfos.surfacedRequirements(),
                            manaCostString = costString,
                            manaCostByTargetCount = costByTargetCount, additionalCostInfo = owed.info,
                            hasXCost = hasXCost,
                            maxAffordableX = maxAffordableX,
                            hasHarmonize = true,
                            harmonizeCreatures = harmonizeCreatures,
                            sourceZone = "GRAVEYARD"
                        )
                    )
                }
            } else {
                result.add(
                    LegalAction(
                        actionType = "CastWithHarmonize",
                        description = description,
                        action = action,
                        manaCostString = costString,
                        manaCostByTargetCount = costByTargetCount, additionalCostInfo = owed.info,
                        hasXCost = hasXCost,
                        maxAffordableX = maxAffordableX,
                        hasHarmonize = true,
                        harmonizeCreatures = harmonizeCreatures,
                        sourceZone = "GRAVEYARD"
                    )
                )
            }
        }
    }

    // =========================================================================
    // Warp from hand (and graveyard for warp abilities that opt in)
    // =========================================================================

    private fun enumerateWarp(
        context: EnumerationContext,
        result: MutableList<LegalAction>
    ) {
        enumerateWarpFromZone(context, result, Zone.HAND)
        enumerateWarpFromZone(context, result, Zone.GRAVEYARD)
    }

    private fun enumerateWarpFromZone(
        context: EnumerationContext,
        result: MutableList<LegalAction>,
        zone: Zone
    ) {
        val state = context.state
        val playerId = context.playerId
        val zoneCards = if (zone == Zone.GRAVEYARD) context.graveyardForPlay else state.getZone(ZoneKey(playerId, zone))
        val sourceZoneLabel = zone.name

        for (cardId in zoneCards) {
            val container = state.getEntity(cardId) ?: continue
            val cardComponent = container.get<CardComponent>() ?: continue

            // Skip lands — warp is for spells only
            if (cardComponent.typeLine.isLand) continue

            val cardDef = context.cardRegistry.getCard(cardComponent.cardDefinitionId)?.withCastingCostsOf(state, cardId) ?: continue

            // Printed warp wins; otherwise consult battlefield grants
            // ([com.wingedsheep.sdk.scripting.GrantWarpToCardsInHand]). Granted warp is
            // hand-only, so it never satisfies a graveyard pass.
            val printedWarp = cardDef.keywordAbilities.filterIsInstance<KeywordAbility.Warp>().firstOrNull()
            val warpAbility: KeywordAbility.Warp = printedWarp
                ?: if (zone == Zone.HAND) {
                    WarpGrants.effectiveWarp(
                        state, cardId, cardDef, playerId, context.cardRegistry, context.predicateEvaluator
                    ) ?: continue
                } else continue

            // Graveyard casts are only legal for warp abilities that explicitly opt in
            // (CR 702.185a — default warp is hand-only).
            if (zone == Zone.GRAVEYARD && (!warpAbility.fromGraveyard ||
                    state.projectedState.hasLostAbilitiesInGraveyard(cardId))) continue

            // Warp adds no timing permission of its own.
            if (!context.castTimingAllows(cardId)) continue

            if (context.cantCastSpell(cardId)) {
                result.add(
                    LegalAction(
                        actionType = "CastWithWarp",
                        description = "Cast ${cardComponent.name} (Warp)",
                        action = CastSpell(playerId, cardId, useAlternativeCost = true, alternativeCostType = AlternativeCostType.WARP),
                        affordable = false,
                        manaCostString = warpAbility.cost.toString(),
                        sourceZone = sourceZoneLabel
                    )
                )
                continue
            }

            // Check cast restrictions
            val castRestrictions = cardDef.script.castRestrictions
            if (!context.legality.castRestrictionsMet(state, playerId, castRestrictions, cardId)) continue

            // A warp card can always be cast two ways — its normal cost or its warp cost — and
            // which to use is the caster's choice (CR 118.9a). Surface both in the action window
            // even when only one is payable, mirroring how morph (MorphCastEnumerator) shows the
            // normal cast alongside the face-down cast. The normal cast is otherwise legal here
            // (timing, cast restrictions, and the no-cast lock have all been checked above); when
            // it's affordable, CastSpellEnumerator emits the full-featured action, so we only add a
            // greyed-out placeholder when the player can't pay the normal cost. Hand-only: there is
            // no normal cast from the graveyard.
            if (zone == Zone.HAND) {
                // Priced like CastSpellEnumerator's hand cast, so the placeholder appears exactly when that
                // offer is unaffordable.
                val normalPricing = context.costCalculator.priceByTargets(
                    state, cardDef, playerId, cardId, withTable = !context.skipAutoTapPreview,
                )
                val normalCost = normalPricing.min
                val canAffordNormal = canPayCast(context, CastSpell(playerId, cardId), normalCost, context.paymentFor(cardId), printedPrice = true)
                if (!canAffordNormal) {
                    result.add(
                        LegalAction(
                            actionType = "CastSpell",
                            description = "Cast ${cardComponent.name}",
                            action = CastSpell(playerId, cardId),
                            affordable = false,
                            manaCostString = normalCost.toString(),
                            manaCostByTargetCount = normalPricing.byCountStrings(),
                        )
                    )
                }
            }

            val listedPricing = context.costCalculator.priceByTargets(
                state, cardDef, playerId, cardId, baseCost = warpAbility.cost, withTable = !context.skipAutoTapPreview,
                fromZone = zone,
            )
            // The card's printed additional costs and warp's own ("Warp—{B}, Pay 2 life", Timeline Culler).
            val owed = owedCosts(context, cardId, cardDef, listedPricing.open, warpAbility.additionalCost)
            val pricing = listedPricing.reducedBy(owed.maxReduction)
            val effectiveCost = pricing.min
            val costString = effectiveCost.toString()
            val costByTargetCount = pricing.byCountStrings()
            val canAfford = canPayCast(context, CastSpell(playerId, cardId), effectiveCost, context.paymentFor(cardId), owed.info)

            if (!canAfford || !owed.payable) {
                result.add(
                    LegalAction(
                        actionType = "CastWithWarp",
                        description = "Cast ${cardComponent.name} (Warp)",
                        action = CastSpell(playerId, cardId, useAlternativeCost = true, alternativeCostType = AlternativeCostType.WARP),
                        affordable = false,
                        manaCostString = costString,
                        manaCostByTargetCount = costByTargetCount,
                        additionalCostInfo = owed.info,
                        sourceZone = sourceZoneLabel
                    )
                )
                continue
            }

            // The warp cost itself can contain {X} (e.g. Broodguard Elite, Warp {X}{G}).
            // Mirror the normal cast path so the client prompts for X — without this the
            // spell is cast with X = 0. Warp has no delve, so there's no delve ceiling.
            val hasXCost = effectiveCost.hasX
            val maxAffordableX: Int? = if (hasXCost) {
                val availableSources = context.manaSolver.getAvailableManaCount(
                    state, playerId, precomputedSources = context.availableManaSources
                )
                val fixedCost = context.manaSolver.leastManaOwed(state, playerId, effectiveCost)
                val xSymbolCount = effectiveCost.xCount.coerceAtLeast(1)
                ((availableSources - fixedCost) / xSymbolCount).coerceAtLeast(0)
            } else null

            val targetReqs = buildList {
                addAll(cardDef.script.targetRequirements)
                cardDef.script.castAuraTarget?.let { add(it) }
            }

            val autoTapPreview = if (context.skipAutoTapPreview) null else {
                context.manaSolver.solve(state, playerId, effectiveCost, spellContext = context.paymentFor(cardId), precomputedSources = context.availableManaSources)
                    ?.sources?.map { it.entityId }
            }

            if (targetReqs.isNotEmpty()) {
                val targetInfos = context.targetUtils.buildTargetInfos(state, playerId, targetReqs, sourceId = cardId, targetingSourceType = TargetingSourceType.SPELL)
                val allSatisfied = context.targetUtils.allRequirementsSatisfied(targetInfos)
                if (allSatisfied) {
                    val firstReq = targetReqs.first()
                    val firstInfo = targetInfos.first()
                    result.add(
                        LegalAction(
                            actionType = "CastWithWarp",
                            description = "Cast ${cardComponent.name} (Warp)",
                            action = CastSpell(playerId, cardId, useAlternativeCost = true, alternativeCostType = AlternativeCostType.WARP),
                            validTargets = firstInfo.validTargets,
                            requiresTargets = true,
                            targetCount = firstInfo.maxTargets,
                            minTargets = firstInfo.minTargets,
                            targetDescription = firstReq.description,
                            targetRequirements = targetInfos.surfacedRequirements(),
                            manaCostString = costString,
                            manaCostByTargetCount = costByTargetCount,
                            additionalCostInfo = owed.info,
                            autoTapPreview = autoTapPreview,
                            hasXCost = hasXCost,
                            maxAffordableX = maxAffordableX,
                            sourceZone = sourceZoneLabel
                        )
                    )
                }
            } else {
                result.add(
                    LegalAction(
                        actionType = "CastWithWarp",
                        description = "Cast ${cardComponent.name} (Warp)",
                        action = CastSpell(playerId, cardId, useAlternativeCost = true, alternativeCostType = AlternativeCostType.WARP),
                        manaCostString = costString,
                        manaCostByTargetCount = costByTargetCount,
                        additionalCostInfo = owed.info,
                        autoTapPreview = autoTapPreview,
                        hasXCost = hasXCost,
                        maxAffordableX = maxAffordableX,
                        sourceZone = sourceZoneLabel
                    )
                )
            }
        }
    }

    // =========================================================================
    // Dash (CR 702.109) and blitz (CR 702.152)
    // =========================================================================

    /**
     * Enumerate dash casts of hand cards. Hand-only (CR 702.109a) — no graveyard variant, no
     * granted-dash resolver yet.
     */
    private fun enumerateDash(
        context: EnumerationContext,
        result: MutableList<LegalAction>
    ) {
        for (cardId in context.state.getHand(context.playerId)) {
            val cardComponent = context.state.getEntity(cardId)?.get<CardComponent>() ?: continue
            if (cardComponent.typeLine.isLand) continue
            val cardDef = context.cardRegistry.getCard(cardComponent.cardDefinitionId)?.withCastingCostsOf(context.state, cardId) ?: continue
            val dash = cardDef.keywordAbilities.filterIsInstance<KeywordAbility.Dash>().firstOrNull() ?: continue
            enumerateKeywordAlternativeCast(
                context, result, cardId, cardComponent, cardDef, Zone.HAND,
                dash.cost, emptyList(), AlternativeCostType.DASH, "CastWithDash", "Dash"
            )
        }
    }

    /**
     * Enumerate surge casts of hand cards (CR 702.117a) — offered only once the player or a
     * teammate has cast another spell this turn, so the "Surge" button appears exactly when it is
     * legal. Hand-only, like [enumerateDash].
     */
    private fun enumerateSurge(
        context: EnumerationContext,
        result: MutableList<LegalAction>
    ) {
        val zones = com.wingedsheep.engine.handlers.actions.spell.CastZoneResolver(
            context.cardRegistry, context.conditionEvaluator, context.legality
        )
        if (context.cantPlayCardsFromHand) return
        if (!zones.surgeEnabled(context.state, context.playerId)) return
        for (cardId in context.state.getHand(context.playerId)) {
            val cardComponent = context.state.getEntity(cardId)?.get<CardComponent>() ?: continue
            if (cardComponent.typeLine.isLand) continue
            val cardDef = context.cardRegistry.getCard(cardComponent.cardDefinitionId)?.withCastingCostsOf(context.state, cardId) ?: continue
            val surge = cardDef.keywordAbilities.filterIsInstance<KeywordAbility.Surge>().firstOrNull() ?: continue
            enumerateKeywordAlternativeCast(
                context, result, cardId, cardComponent, cardDef, Zone.HAND,
                surge.cost, emptyList(), AlternativeCostType.SURGE, "CastWithSurge", "Surge"
            )
        }
    }

    /**
     * Enumerate prowl casts of hand cards (CR 702.76a) — offered only once a source the player
     * controlled dealt combat damage to a player this turn while sharing a creature type with the
     * card, so the "Prowl" button appears exactly when it is legal. Hand-only, like [enumerateSurge].
     */
    private fun enumerateProwl(
        context: EnumerationContext,
        result: MutableList<LegalAction>
    ) {
        if (context.cantPlayCardsFromHand) return
        val dealt = context.state.getEntity(context.playerId)
            ?.get<com.wingedsheep.engine.state.components.player.ProwlDamageTypesThisTurnComponent>()
        if (dealt == null || dealt.creatureTypes.isEmpty()) return
        val zones = com.wingedsheep.engine.handlers.actions.spell.CastZoneResolver(
            context.cardRegistry, context.conditionEvaluator, context.legality
        )
        for (cardId in context.state.getHand(context.playerId)) {
            val cardComponent = context.state.getEntity(cardId)?.get<CardComponent>() ?: continue
            if (cardComponent.typeLine.isLand) continue
            val cardDef = context.cardRegistry.getCard(cardComponent.cardDefinitionId)?.withCastingCostsOf(context.state, cardId) ?: continue
            val prowl = cardDef.keywordAbilities.filterIsInstance<KeywordAbility.Prowl>().firstOrNull() ?: continue
            if (!zones.prowlEnabled(context.state, context.playerId, cardId, cardComponent)) continue
            enumerateKeywordAlternativeCast(
                context, result, cardId, cardComponent, cardDef, Zone.HAND,
                prowl.cost, emptyList(), AlternativeCostType.PROWL, "CastWithProwl", "Prowl"
            )
        }
    }

    /**
     * Enumerate blitz casts (CR 702.152a): from the hand, and from the graveyard when the card's
     * `MayCastSelfFromZones(castUsing = Keyword.BLITZ)` permission reaches it (Tenacious Underdog).
     */
    private fun enumerateBlitz(
        context: EnumerationContext,
        result: MutableList<LegalAction>
    ) {
        val state = context.state
        val playerId = context.playerId
        val zones = com.wingedsheep.engine.handlers.actions.spell.CastZoneResolver(
            context.cardRegistry, context.conditionEvaluator, context.legality
        )
        val fromHand = if (context.cantPlayCardsFromHand) emptyList() else state.getHand(playerId).map { it to Zone.HAND }
        val candidates = fromHand + context.graveyardForPlay.map { it to Zone.GRAVEYARD }
        for ((cardId, zone) in candidates) {
            val cardComponent = state.getEntity(cardId)?.get<CardComponent>() ?: continue
            if (cardComponent.typeLine.isLand) continue
            val cardDef = context.cardRegistry.getCard(cardComponent.cardDefinitionId)?.withCastingCostsOf(state, cardId) ?: continue
            val instances = context.grantedKeywordResolver.blitzInstances(state, playerId, cardDef, cardId)
            if (instances.isEmpty() || !zones.hasBlitzPermission(state, playerId, cardId)) continue
            for (blitz in instances) enumerateKeywordAlternativeCast(
                context, result, cardId, cardComponent, cardDef, zone, blitz.ability.cost,
                listOfNotNull(blitz.ability.additionalCost), AlternativeCostType.BLITZ, "CastWithBlitz",
                if (instances.size == 1) "Blitz" else "Blitz ${blitz.ability.cost}", blitz.source,
            )
        }
    }

    /**
     * One card's cast for a keyword alternative cost that replaces the mana cost and otherwise
     * follows the normal casting rules — dash, blitz and surge. Same "always show both the normal cast and
     * the alternative cast" UX as [enumerateWarpFromZone], with target-requirement handling, {X} in
     * the alternative cost, and the cost's bundled non-mana half ([bundledCosts]).
     */
    private fun enumerateKeywordAlternativeCast(
        context: EnumerationContext,
        result: MutableList<LegalAction>,
        cardId: EntityId,
        cardComponent: CardComponent,
        cardDef: com.wingedsheep.sdk.model.CardDefinition,
        zone: Zone,
        alternativeCost: com.wingedsheep.sdk.core.ManaCost,
        bundledCosts: List<AdditionalCost>,
        alternativeCostType: AlternativeCostType,
        actionType: String,
        label: String,
        alternativeCostSource: EntityId? = null,
    ) {
        val state = context.state
        val playerId = context.playerId
        val description = "Cast ${cardComponent.name} ($label)"
        val cast = CastSpell(
            playerId, cardId, useAlternativeCost = true,
            alternativeCostType = alternativeCostType, alternativeCostSource = alternativeCostSource
        )

        // Permanents at sorcery speed, instants at instant speed — dash (CR 702.109a), blitz
        // (CR 702.152a) and surge (CR 702.117a) fold into the normal alternative-cost casting rules (601.2b, 601.2f–h)
        // rather than waiving timing; the dash ruling spells it out: "You can cast a creature
        // spell for its dash cost only when you otherwise could cast that creature spell."
        // Flash — printed or granted — lets it be cast whenever its controller could otherwise cast it.
        val instantSpeed = cardComponent.typeLine.isInstant || FlashTypeGrants.hasPrintedFlash(state, cardId, cardDef) ||
            context.castPermissionUtils.hasGrantedFlash(state, cardId, playerId)
        if (!instantSpeed && !context.canPlaySorcerySpeed) return

        if (context.cantCastSpell(cardId)) {
            result.add(
                LegalAction(
                    actionType = actionType,
                    description = description,
                    action = cast,
                    affordable = false,
                    manaCostString = alternativeCost.toString(),
                    sourceZone = zone.name
                )
            )
            return
        }

        val castRestrictions = cardDef.script.castRestrictions
        if (!context.legality.castRestrictionsMet(state, playerId, castRestrictions, cardId)) return

        // A card in hand can always be cast two ways — its normal cost or its alternative cost —
        // and which to use is the caster's choice (CR 118.9a / 601.2b). Surface both in the
        // action window, mirroring enumerateWarpFromZone: when the normal cast is
        // unaffordable, add a greyed-out placeholder so the player still sees it. There is no
        // normal cast from any other zone.
        if (zone == Zone.HAND) {
            // Priced like CastSpellEnumerator's hand cast, so the placeholder appears exactly when that
            // offer is unaffordable.
            val normalPricing = context.costCalculator.priceByTargets(
                state, cardDef, playerId, cardId, withTable = !context.skipAutoTapPreview,
            )
            val normalCost = normalPricing.min
            val canAffordNormal = canPayCast(context, CastSpell(playerId, cardId), normalCost, context.paymentFor(cardId), printedPrice = true)
            if (!canAffordNormal) {
                result.add(
                    LegalAction(
                        actionType = "CastSpell",
                        description = "Cast ${cardComponent.name}",
                        action = CastSpell(playerId, cardId),
                        affordable = false,
                        manaCostString = normalCost.toString(),
                        manaCostByTargetCount = normalPricing.byCountStrings(),
                    )
                )
            }
        }

        val listedPricing = context.costCalculator.priceByTargets(
            state, cardDef, playerId, cardId, baseCost = alternativeCost, withTable = !context.skipAutoTapPreview,
            fromZone = zone, castUsing = alternativeCostType.castUsing,
        )
        // The card's printed additional costs and the alternative cost's bundled non-mana half
        // (Tenacious Underdog's "Pay 2 life").
        val owed = owedCosts(context, cardId, cardDef, listedPricing.open, bundledCosts)
        val pricing = listedPricing.reducedBy(owed.maxReduction)
        val effectiveCost = pricing.min
        val costString = effectiveCost.toString()
        val costByTargetCount = pricing.byCountStrings()
        val canAffordMana = canPayCast(context, CastSpell(playerId, cardId), effectiveCost, context.paymentFor(cardId), owed.info)

        if (!canAffordMana || !owed.payable) {
            result.add(
                LegalAction(
                    actionType = actionType,
                    description = description,
                    action = cast,
                    affordable = false,
                    manaCostString = costString,
                    manaCostByTargetCount = costByTargetCount,
                    additionalCostInfo = owed.info,
                    sourceZone = zone.name
                )
            )
            return
        }

        // The alternative cost itself can contain {X} (mirrors enumerateWarpFromZone — without
        // this the client never prompts for X and the spell is cast with X = 0). Neither has
        // delve, so there's no delve ceiling.
        val hasXCost = effectiveCost.hasX
        val maxAffordableX: Int? = if (hasXCost) {
            val availableSources = context.manaSolver.getAvailableManaCount(
                state, playerId, precomputedSources = context.availableManaSources
            )
            val fixedCost = context.manaSolver.leastManaOwed(state, playerId, effectiveCost)
            val xSymbolCount = effectiveCost.xCount.coerceAtLeast(1)
            ((availableSources - fixedCost) / xSymbolCount).coerceAtLeast(0)
        } else null

        val targetReqs = buildList {
            addAll(cardDef.script.targetRequirements)
            cardDef.script.castAuraTarget?.let { add(it) }
        }

        val autoTapPreview = if (context.skipAutoTapPreview) null else {
            context.manaSolver.solve(state, playerId, effectiveCost, spellContext = context.paymentFor(cardId), precomputedSources = context.availableManaSources)
                ?.sources?.map { it.entityId }
        }

        if (targetReqs.isNotEmpty()) {
            val targetInfos = context.targetUtils.buildTargetInfos(state, playerId, targetReqs, sourceId = cardId, targetingSourceType = TargetingSourceType.SPELL)
            val allSatisfied = context.targetUtils.allRequirementsSatisfied(targetInfos)
            if (allSatisfied) {
                val firstReq = targetReqs.first()
                val firstInfo = targetInfos.first()
                result.add(
                    LegalAction(
                        actionType = actionType,
                        description = description,
                        action = cast,
                        validTargets = firstInfo.validTargets,
                        requiresTargets = true,
                        targetCount = firstInfo.maxTargets,
                        minTargets = firstInfo.minTargets,
                        targetDescription = firstReq.description,
                        targetRequirements = targetInfos.surfacedRequirements(),
                        manaCostString = costString,
                        manaCostByTargetCount = costByTargetCount,
                        autoTapPreview = autoTapPreview,
                        hasXCost = hasXCost,
                        maxAffordableX = maxAffordableX,
                        additionalCostInfo = owed.info,
                        sourceZone = zone.name
                    )
                )
            }
        } else {
            result.add(
                LegalAction(
                    actionType = actionType,
                    description = description,
                    action = cast,
                    manaCostString = costString,
                    manaCostByTargetCount = costByTargetCount,
                    autoTapPreview = autoTapPreview,
                    hasXCost = hasXCost,
                    maxAffordableX = maxAffordableX,
                    additionalCostInfo = owed.info,
                    sourceZone = zone.name
                )
            )
        }
    }

    // =========================================================================
    // Graveyard creatures with forage (Osteomancer Adept-style)
    // =========================================================================

    private fun enumerateGraveyardCreaturesWithForage(
        context: EnumerationContext,
        result: MutableList<LegalAction>
    ) {
        val state = context.state
        val playerId = context.playerId

        // Check if player has the forage-graveyard permission
        val playerEntity = state.getEntity(playerId) ?: return
        if (!playerEntity.has<MayCastCreaturesFromGraveyardWithForageComponent>()) return

        val graveyardCards = context.graveyardForPlay

        for (cardId in graveyardCards) {
            val container = state.getEntity(cardId) ?: continue
            val cardComponent = container.get<CardComponent>() ?: continue

            // Only creature spells
            if (!cardComponent.typeLine.isCreature) continue

            val cardDef = context.cardRegistry.getCard(cardComponent.name)?.withCastingCostsOf(state, cardId) ?: continue

            // Don't offer forage if it can't be paid (< 3 other graveyard cards and no Food).
            // The card being cast can't be one of the three it exiles, so it's excluded from the
            // exile pool — both for affordability and for the card-picker the client renders.
            val forageCandidates = com.wingedsheep.engine.handlers.costs.ForageCostResolver
                .candidates(state, playerId, excludeCardId = cardId)
            if (!forageCandidates.canPay) continue
            val forageModes = com.wingedsheep.engine.handlers.costs.ForageCostResolver.costInfos(forageCandidates)
            val primaryForageMode = forageModes.firstOrNull()
            val forageCast = CastSpell(playerId, cardId, graveyardCastRider = GraveyardCastRiderSelection(forage = true))

            if (context.cantCastSpell(cardId)) {
                result.add(
                    LegalAction(
                        actionType = "CastSpell",
                        description = "Cast ${cardComponent.name} (forage)",
                        action = forageCast,
                        affordable = false,
                        manaCostString = cardComponent.manaCost.toString(),
                        sourceZone = "GRAVEYARD",
                        requiresForage = true
                    )
                )
                continue
            }

            if (!context.castTimingAllows(cardId)) continue

            val castRestrictions = cardDef.script.castRestrictions
            val meetsRestrictions = context.legality.castRestrictionsMet(state, playerId, castRestrictions, cardId)
            if (!meetsRestrictions) continue

            val listedPricing = context.costCalculator.priceByTargets(
                state, cardDef, playerId, cardId, withTable = !context.skipAutoTapPreview, fromZone = Zone.GRAVEYARD,
            )
            val owed = owedCosts(context, cardId, cardDef, listedPricing.open)
            val pricing = listedPricing.reducedBy(owed.maxReduction)
            val effectiveCost = pricing.min
            val costString = effectiveCost.toString()
            val costByTargetCount = pricing.byCountStrings()
            val affordable = owed.payable && canPayCast(
                context, forageCast, effectiveCost, context.paymentFor(cardId), withOthers(primaryForageMode, owed.info), printedPrice = true,
            )

            // Affordable emissions advertise the forage cost so the client lets the player pick
            // which cards/Food to forage with (rather than the engine silently taking the first
            // three). When both modes are payable, a sibling action per mode is emitted below.
            val forageEmissionStart = result.size

            if (affordable) {
                val targetReqs = buildList {
                    addAll(cardDef.script.targetRequirements)
                    cardDef.script.castAuraTarget?.let { add(it) }
                }

                if (targetReqs.isNotEmpty()) {
                    val targetInfos = context.targetUtils.buildTargetInfos(state, playerId, targetReqs, sourceId = cardId, targetingSourceType = TargetingSourceType.SPELL)
                    val allSatisfied = context.targetUtils.allRequirementsSatisfied(targetInfos)
                    if (allSatisfied) {
                        val firstReq = targetReqs.first()
                        val firstInfo = targetInfos.first()
                        result.add(
                            LegalAction(
                                actionType = "CastSpell",
                                description = "Cast ${cardComponent.name} (forage)",
                                action = forageCast,
                                validTargets = firstInfo.validTargets,
                                requiresTargets = true,
                                targetCount = firstInfo.maxTargets,
                                minTargets = firstInfo.minTargets,
                                targetDescription = firstReq.description,
                                targetRequirements = targetInfos.surfacedRequirements(),
                                manaCostString = costString,
                                manaCostByTargetCount = costByTargetCount,
                                sourceZone = "GRAVEYARD",
                                requiresForage = true,
                                additionalCostInfo = withOthers(primaryForageMode, owed.info)
                            )
                        )
                    }
                } else {
                    result.add(
                        LegalAction(
                            actionType = "CastSpell",
                            description = "Cast ${cardComponent.name} (forage)",
                            action = forageCast,
                            manaCostString = costString,
                            manaCostByTargetCount = costByTargetCount,
                            sourceZone = "GRAVEYARD",
                            requiresForage = true,
                            additionalCostInfo = withOthers(primaryForageMode, owed.info)
                        )
                    )
                }
            } else {
                result.add(
                    LegalAction(
                        actionType = "CastSpell",
                        description = "Cast ${cardComponent.name} (forage)",
                        action = forageCast,
                        affordable = false,
                        manaCostString = costString,
                        manaCostByTargetCount = costByTargetCount,
                        sourceZone = "GRAVEYARD",
                        requiresForage = true
                    )
                )
            }

            // Emit a sibling action for the alternate forage mode (exile vs. sacrifice a Food) so
            // the player picks the mode in the action menu, mirroring the activated-ability path.
            if (affordable && forageModes.size > 1) {
                val alternateMode = forageModes[1]
                val emitted = result.subList(forageEmissionStart, result.size).toList()
                for ((offset, la) in emitted.withIndex()) {
                    if (la.action !is CastSpell || !la.affordable) continue
                    result[forageEmissionStart + offset] = la.copy(
                        description = "${la.description} — ${forageModes[0].description}"
                    )
                    result.add(
                        la.copy(
                            description = "${la.description} — ${alternateMode.description}",
                            additionalCostInfo = withOthers(alternateMode, owed.info)
                        )
                    )
                }
            }
        }
    }

    // =========================================================================
    // Cast from graveyard, optionally for an additional life cost (MayCastFromGraveyard)
    // =========================================================================

    private fun enumerateGraveyardCast(
        context: EnumerationContext,
        result: MutableList<LegalAction>
    ) {
        val state = context.state
        val playerId = context.playerId

        // Find permanents with MayCastFromGraveyard static ability.
        //
        // An `oncePerTurn` grant (Gisa and Geralf) stops offering casts once its own permanent has
        // been used this turn, so the grant is only usable while the source is unmarked — the same
        // gate `CastZoneResolver.mayCastFromGraveyardGrantApplies` applies on the handler side, and
        // the two must stay in step or the client would offer an action the handler then rejects.
        fun grantIsSpent(sourceId: EntityId, sa: MayCastFromGraveyard): Boolean =
            sa.oncePerTurn && state.getEntity(sourceId)?.has<MayCastFromGraveyardUsedThisTurnComponent>() == true

        // A permission, plus the one graveyard card it is scoped to (null = every matching card).
        // Card-scoped entries come from a grant handed to the card itself — "creature cards in your
        // graveyard gain 'You may cast this card from your graveyard'" (Case of the Uneaten Feast),
        // where the set of cards is fixed when the ability resolves (CR 611.2c) rather than being a
        // standing player-wide permission that later arrivals would also enjoy.
        val permissions = mutableListOf<GraveyardCastPermission>()
        // A grant behind a condition (Exploration Broodship's station 8+ threshold) counts only while
        // it holds. Kept in step with `CastZoneResolver.mayCastFromGraveyardGrantsWithSources`.
        for ((permId, sa) in state.controlledActiveStaticAbilities(playerId, context.cardRegistry, context.conditionEvaluator) { it is MayCastFromGraveyard }) {
            if (sa is MayCastFromGraveyard && !grantIsSpent(permId, sa)) {
                permissions.add(GraveyardCastPermission(sa, permId, scopedCardId = null))
            }
        }
        // An emblem the player has (Wrenn and Realmbreaker's −7): a player-wide permission held from
        // outside every zone. Kept in step with `CastZoneResolver.mayCastFromGraveyardGrantsWithSources`.
        for ((emblemId, sa) in state.emblemStaticAbilitiesOf(playerId)) {
            if (sa is MayCastFromGraveyard && !grantIsSpent(emblemId, sa)) {
                permissions.add(GraveyardCastPermission(sa, emblemId, scopedCardId = null))
            }
        }
        // Durational grants recorded in grantedStaticAbilities, in their two anchorings:
        // anchored to a permanent the player controls, the grant is a player-wide permission
        // (Forgotten Cellar's "you may cast spells from your graveyard this turn"); anchored to a
        // card sitting in the player's own graveyard, it is that card's own permission.
        //
        // The player-wide reading is gated on the anchor actually being *on the battlefield*, not
        // just on it having a controller. A card that reached the graveyard without passing through
        // the battlefield — milled, discarded — keeps the ControllerComponent it was minted with,
        // so a controller-only test would silently promote Case of the Uneaten Feast's per-card
        // grant into a standing "cast any creature card from your graveyard" permission, letting
        // the same card be recast every time it died.
        val battlefield = state.getBattlefield()
        val graveyard = context.graveyardForPlay
        for (grant in state.projectedState.liveStaticGrants) {
            val ability = grant.ability
            if (ability !is MayCastFromGraveyard) continue
            if (grantIsSpent(grant.entityId, ability)) continue
            val controller = state.projectedState.getController(grant.entityId)
            when {
                // Anchored to the player (The Great Work's chapter III): player-wide, and it outlives
                // the permanent whose ability created it.
                grant.entityId == playerId -> permissions.add(GraveyardCastPermission(ability, grant.entityId, null))
                grant.entityId in battlefield && controller == playerId ->
                    permissions.add(GraveyardCastPermission(ability, grant.entityId, null))
                grant.entityId in graveyard -> permissions.add(GraveyardCastPermission(ability, grant.entityId, grant.entityId))
            }
        }

        if (permissions.isEmpty()) return

        // One legal action per card per *distinct* permission (life cost + entry rider), so when two
        // grants apply to the same card (a free `Nonland` grant and The Tomb of Aclazotz's `Creature`
        // grant that adds a finality counter + Vampire) the player picks which up front — CR 601.2b —
        // instead of the handler auto-picking the rider. Keyed on (card, life cost, rider) so grants
        // that are indistinguishable to the player collapse to a single action.
        val emitted = HashSet<String>()

        // Check timing restrictions
        for ((permission, grantSourceId, scopedCardId) in permissions) {
            if (permission.duringYourTurnOnly && !state.isActiveTurnFor(playerId)) continue
            val lifeCost = permission.lifeCost
            val lifeSuffix = if (lifeCost > 0) " (pay $lifeCost life)" else ""
            // The permission's cast-this-way entry rider, recorded on the action so the handler
            // applies exactly the permission the player chose, and surfaced in the action text so the
            // options read differently when riders differ.
            val riderSelection = riderOf(permission)

            val graveyardCards = if (permission.fromAnyGraveyard || permission.topOnly) {
                GraveyardPlay.cards(state, playerId, permission.fromAnyGraveyard, permission.topOnly)
            } else graveyard
            for (form in castForms(context, graveyardCards, fromGraveyard = true)) {
                val cardId = form.cardId
                if (scopedCardId != null && cardId != scopedCardId) continue
                val cardComponent = form.card
                // A land is played, never cast (CR 305.9 — even one with another card type) — a `playsLands` grant's filter admits land
                // cards, and those plays are offered by PlayLandEnumerator instead.
                if (cardComponent.typeLine.isLand) continue
                val cardDef = form.spell ?: continue

                // Check if the spell matches the filter
                if (!context.predicateEvaluator.matches(
                        form.announced, form.announced.projectedState, cardId, permission.filter,
                        CastZoneResolver.graveyardGrantFilterContext(playerId, grantSourceId)
                    )
                ) continue

                if (!context.castTimingAllows(cardId, form.castAs)) continue

                if (context.cantCastSpell(cardId)) continue

                // Check cast restrictions
                val castRestrictions = cardDef.script.castRestrictions
                if (!context.legality.castRestrictionsMet(state, playerId, castRestrictions, cardId)) continue

                // Check life affordability (only when there is a life cost)
                // CR 810.9a — team's shared total; CR 119.8 — nor while the player can't lose life.
                if (!context.canPayLife(lifeCost)) continue

                val paysLifeInstead = permission.additionalCost is AdditionalCost.PayLifeEqualToManaValueOfSpell
                if (paysLifeInstead && (cardDef.script.xMinimum > 0 || !context.canPayLife(cardDef.manaCost.cmc))) continue
                val listedPricing = context.costCalculator.priceByTargets(
                    state, cardDef, playerId, cardId, withTable = !context.skipAutoTapPreview, fromZone = Zone.GRAVEYARD,
                    card = form.printed ?: cardDef, baseCost = if (paysLifeInstead) ManaCost.ZERO else cardDef.manaCost,
                )
                // The spell's own additional costs plus the grant's (Six's continuous retrace: "discard a
                // land card") — unpayable means no action, like an unaffordable life cost.
                val owed = owedCosts(context, form, listedPricing.open, permission.additionalCost)
                if (!owed.payable) continue
                offerOtherCosts(
                    context, result, Zone.GRAVEYARD,
                    CastSpell(playerId, cardId, graveyardLifeCost = lifeCost, graveyardCastRider = riderSelection, faceIndex = form.faceIndex),
                    cardDef, owed.info,
                )

                // Collapse permissions indistinguishable to the player (same card, life cost, rider, extra cost).
                if (!emitted.add("$cardId|${form.faceIndex}|$lifeCost|${permission.entersWithCounter}|${permission.addedSubtypeOnEntry}|${permission.exileCastThisWay}|${permission.additionalCost}|${permission.grantedAbilityOnEntry}|${permission.withAnyManaColor}|${permission.exileOnLeave}|${permission.entersTapped}")) continue

                val riderSuffix = graveyardRiderSuffix(permission, cardDef)
                val pricing = listedPricing.reducedBy(owed.maxReduction)
                fun payable(cost: ManaCost) = if (permission.withAnyManaColor) cost.relaxColoredRequirements() else cost
                val effectiveCost = payable(pricing.min)
                val costString = effectiveCost.toString()
                val costByTargetCount = pricing.byCount?.mapValues { payable(it.value).toString() }
                val canAfford = canPayCast(
                    context, CastSpell(playerId, cardId, faceIndex = form.faceIndex), effectiveCost, form.payment, owed.info,
                    printedPrice = !paysLifeInstead, generic = pricing.min.genericAmount,
                )

                if (!canAfford) {
                    result.add(
                        LegalAction(
                            actionType = "CastSpell",
                            description = "Cast ${cardComponent.name}$riderSuffix$lifeSuffix",
                            action = CastSpell(playerId, cardId, graveyardLifeCost = lifeCost, graveyardCastRider = riderSelection, faceIndex = form.faceIndex),
                            affordable = false,
                            manaCostString = costString,
                            manaCostByTargetCount = costByTargetCount,
                            sourceZone = "GRAVEYARD",
                            additionalLifeCost = lifeCost,
                            additionalCostInfo = owed.info
                        )
                    )
                    continue
                }

                val targetReqs = buildList {
                    addAll(cardDef.script.targetRequirements)
                    cardDef.script.castAuraTarget?.let { add(it) }
                }

                val autoTapPreview = if (context.skipAutoTapPreview) null else {
                    context.manaSolver.solve(state, playerId, effectiveCost, spellContext = form.payment, precomputedSources = context.availableManaSources)
                        ?.sources?.map { it.entityId }
                }

                if (targetReqs.isNotEmpty()) {
                    val targetInfos = context.targetUtils.buildTargetInfos(state, playerId, targetReqs, sourceId = cardId, targetingSourceType = TargetingSourceType.SPELL)
                    val allSatisfied = context.targetUtils.allRequirementsSatisfied(targetInfos)
                    if (allSatisfied) {
                        val firstReq = targetReqs.first()
                        val firstInfo = targetInfos.first()
                        result.add(
                            LegalAction(
                                actionType = "CastSpell",
                                description = "Cast ${cardComponent.name}$riderSuffix$lifeSuffix",
                                action = CastSpell(playerId, cardId, graveyardLifeCost = lifeCost, graveyardCastRider = riderSelection, faceIndex = form.faceIndex),
                                validTargets = firstInfo.validTargets,
                                requiresTargets = true,
                                targetCount = firstInfo.maxTargets,
                                minTargets = firstInfo.minTargets,
                                targetDescription = firstReq.description,
                                targetRequirements = targetInfos.surfacedRequirements(),
                                manaCostString = costString,
                                manaCostByTargetCount = costByTargetCount,
                                autoTapPreview = autoTapPreview,
                                sourceZone = "GRAVEYARD",
                                additionalLifeCost = lifeCost,
                                additionalCostInfo = owed.info
                            )
                        )
                    }
                } else {
                    result.add(
                        LegalAction(
                            actionType = "CastSpell",
                            description = "Cast ${cardComponent.name}$riderSuffix$lifeSuffix",
                            action = CastSpell(playerId, cardId, graveyardLifeCost = lifeCost, graveyardCastRider = riderSelection, faceIndex = form.faceIndex),
                            manaCostString = costString,
                            manaCostByTargetCount = costByTargetCount,
                            autoTapPreview = autoTapPreview,
                            sourceZone = "GRAVEYARD",
                            additionalLifeCost = lifeCost,
                            additionalCostInfo = owed.info
                        )
                    )
                }
            }
        }
    }

    /**
     * Keep distinct graveyard permissions distinguishable on both the plain and kicked offers.
     * The stack-exit replacement applies only to instants and sorceries, as in CastRecords.
     */
    private fun graveyardRiderSuffix(permission: MayCastFromGraveyard, spell: CardDefinition): String {
        val parts = buildList {
            if (permission.withAnyManaColor) add("spend mana as any color")
            permission.additionalCost?.let { add(it.description.replaceFirstChar { c -> c.lowercase() }) }
            if (spell.typeLine.isInstant || spell.typeLine.isSorcery) {
                when (permission.exileCastThisWay) {
                    CastThisWayExile.NONE -> Unit
                    CastThisWayExile.INSTEAD_OF_GRAVEYARD -> add("exile it instead of putting it into your graveyard")
                    CastThisWayExile.INSTEAD_OF_ANY_GRAVEYARD -> add("exile it instead of putting it into a graveyard")
                    CastThisWayExile.ON_ANY_STACK_EXIT -> add("exile it whenever it leaves the stack")
                }
            }
            permission.entersWithCounter?.let { add("enters with a ${it.name.lowercase()} counter") }
            permission.addedSubtypeOnEntry?.let { add("becomes a $it") }
            if (permission.exileOnLeave) add("exile it if it would leave the battlefield")
            if (permission.entersTapped) add("enters tapped")
            permission.grantedAbilityOnEntry?.let { add("gains \"${it.description}\"") }
        }
        if (parts.isEmpty()) return ""
        return " (" + parts.joinToString("; ") + ")"
    }

    /**
     * Splits each cast of the player's own top card into one offer per cast-this-way rider when the
     * permissions covering it carry different ones (Mikey & Don's counter, Thundermane Dragon's
     * haste): the spell is cast through one permission, and the caster picks which. Runs after the
     * kicker pass, so plain, free and kicked casts are all split. A face-down cast or a cast of
     * another face isn't the spell those permissions were matched against, so it is left alone.
     */
    private fun offerTopLibraryRiderChoice(
        context: EnumerationContext,
        zones: CastZoneResolver,
        result: MutableList<LegalAction>
    ) {
        val state = context.state
        val topCardId = state.getLibrary(context.playerId).firstOrNull() ?: return
        fun splits(offer: LegalAction): Boolean = (offer.action as? CastSpell)
            ?.let { it.cardId == topCardId && !it.castFaceDown && it.faceIndex == null } == true
        if (result.none(::splits)) return
        val asking = PredicateContext(controllerId = context.playerId)
        val riders = zones.findTopLibraryCastRiders(state, context.playerId, topCardId)
            .map { it.rider }.distinct()
            .filter { context.predicateEvaluator.matches(state, state.projectedState, topCardId, it.spellFilter, asking) }
        if (riders.size < 2) return
        val offers = result.flatMap { offer ->
            if (!splits(offer)) listOf(offer) else riders.map { rider ->
                offer.copy(
                    description = "${offer.description} (${rider.outcome})",
                    action = (offer.action as CastSpell).copy(topLibraryCastRider = rider),
                )
            }
        }
        result.clear()
        result.addAll(offers)
    }

    // =========================================================================
    // Kicker/offspring variants for zone casts
    // =========================================================================

    private data class ZoneCastKey(
        val cardId: EntityId,
        val faceIndex: Int?,
        val free: Boolean,
        val rider: GraveyardCastRiderSelection?,
        val lifeCost: Int,
        val keyword: KeywordAbility?,
    )

    /**
     * Post-processes the collected zone-cast results to generate kicked/offspring variants.
     * For each affordable CastSpell action already in the result list, checks if the card
     * has kicker or offspring and adds a CastWithKicker variant if so.
     */
    private fun enumerateKickerForZoneCasts(
        context: EnumerationContext,
        result: MutableList<LegalAction>,
        zones: CastZoneResolver,
    ) {
        val state = context.state
        val playerId = context.playerId
        if (context.cantCastSpells) return

        // The card's own optional costs can be added to each distinct graveyard payment.
        // Another face, such as an Adventure, has its own costs.
        val zoneCastActions = result.mapNotNull { offer ->
            val cast = offer.action as? CastSpell ?: return@mapNotNull null
            if (!offer.affordable || offer.sourceZone == null || cast.castFaceDown) return@mapNotNull null
            if (offer.actionType != "CastSpell" && cast.flashbackAbility == null && cast.harmonizeAbility == null) return@mapNotNull null
            cast to offer
        }.distinctBy { (cast, _) ->
            ZoneCastKey(cast.cardId, cast.faceIndex, cast.useWithoutPayingManaCost, cast.graveyardCastRider,
                cast.graveyardLifeCost, cast.flashbackAbility ?: cast.harmonizeAbility)
        }

        val kickerActions = mutableListOf<LegalAction>()
        val offspringGrants = com.wingedsheep.engine.mechanics.OffspringGrants.grants(state, playerId, context.cardRegistry, context.predicateEvaluator)

        for ((originalCast, originalAction) in zoneCastActions) {
            val cardId = originalCast.cardId
            val printed = state.getEntity(cardId)?.get<CardComponent>() ?: continue
            val whole = context.cardRegistry.getCard(printed.name)?.withCastingCostsOf(state, cardId) ?: continue
            val face = originalCast.faceIndex?.let { whole.cardFaces.getOrNull(it) ?: continue }
            val cardComponent = face?.let { printed.copy(name = it.name, typeLine = it.typeLine, manaCost = it.manaCost) } ?: printed
            if (cardComponent.typeLine.isLand) continue
            val cardDef = face?.let { context.costCalculator.faceCharacteristics(whole, it) } ?: whole
            val optionalCosts = com.wingedsheep.engine.mechanics.OffspringGrants.effectiveOptionalCosts(
                state, cardId, whole, playerId, context.cardRegistry, context.predicateEvaluator,
                faceIndex = originalCast.faceIndex, grants = offspringGrants
            ).let { costs -> if (face == null) costs else costs.filter { it.declaredSlot == ChoiceSlot.REPLICATED } }
            if (optionalCosts.isEmpty()) continue

            val sourceZone = originalAction.sourceZone
            val flashback = originalCast.flashbackAbility
            val harmonize = originalCast.harmonizeAbility
            // Paying life in place of mana replaces only the base cost. Kicker still costs mana.
            val baseCost = when {
                originalCast.useWithoutPayingManaCost -> ManaCost.ZERO
                flashback != null -> flashback.cost
                harmonize != null -> harmonize.cost
                originalCast.graveyardCastRider?.additionalCost is AdditionalCost.PayLifeEqualToManaValueOfSpell -> ManaCost.ZERO
                else -> cardDef.manaCost
            }
            val harmonizeCreatures = originalAction.harmonizeCreatures
            // The chosen route pays for kicker too. In particular a per-type play cannot
            // borrow another grant's permission to spend colorless mana as any color.
            val fromGraveyard = sourceZone == "GRAVEYARD"
            val route = if (fromGraveyard) zones.graveyardCastRoute(state, originalCast, cardComponent) else null
            val permissions = if (!fromGraveyard || route == CastSourceRoute.EXILE_PERMISSION) {
                state.activeMayPlayFor(cardId, playerId, context.conditionEvaluator, context.cardRegistry)
            } else emptyList()
            val spendAsAnyColor = permissions.firstNotNullOfOrNull { it.spendAsAnyColor }
            val anyType = fromGraveyard && permissions.any { it.withAnyManaType }
            val anyColor = fromGraveyard && (permissions.any { it.withAnyManaColor } ||
                (route == CastSourceRoute.GRAVEYARD_PERMISSION &&
                    zones.selectedGraveyardGrant(state, originalCast, cardComponent)?.withAnyManaColor == true))
            fun payable(cost: ManaCost) = when {
                anyType -> cost.relaxColors()
                anyColor -> cost.relaxColoredRequirements()
                else -> cost
            }

            // One variant per mechanic on the optional-additional-cost rail (kicker → KICKED,
            // bargain → BARGAINED, CR 702.166b), and one per combination of a two-kicker card's
            // kickers (CR 702.33b) — the same declarations the hand-cast enumerator offers.
            for ((declaredSlot, kickers, declaredIndices) in optionalCostDeclarations(optionalCosts)) {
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

                    // Calculate the cost for this branch — a declaration-gated reduction ("costs {2} less
                    // to cast if it's bargained") applies only to the variant that declares it.
                    // Priced by target count against the kicked spell's own requirements.
                    val optionalMana = optionalCostsManaPaid(
                        kickers.filter { it.keyword != Keyword.OFFSPRING }, times, second, plan.counts
                    ) ?: offspringAbility?.manaCost
                    // A waived printed X also fixes X in the granted replicate cost.
                    val kickedManaCost = if (originalCast.useWithoutPayingManaCost && cardDef.manaCost.hasX && cardDef.script.xDefinedByOpponent == null)
                        optionalMana?.withXAs(0) else optionalMana
                    val kickedPricing = priceKickedCast(
                        context, cardId, cardDef, declaredSlot, kickedManaCost,
                        fromZone = sourceZone?.let { zone -> Zone.entries.firstOrNull { it.name == zone } },
                        baseCost = baseCost, castUsing = originalCast.alternativeCostType?.castUsing,
                    )
                    val targetReqs = kickedPricing.targetRequirements
                    // What the plain cast owes is owed kicked too: its pickers ride along, and a discount
                    // picked while casting comes off the kicked price.
                    val castReduction = owedCosts(context, cardId, cardDef, kickedPricing.pricing.open).maxReduction
                    val castCostInfo = originalAction.additionalCostInfo?.countingFrom(kickedPricing.pricing.open)
                    val kickedOffer = kickedPricing.pricing.reducedBy(castReduction).adjusted(::payable)
                    val kickedCost = kickedOffer.min
                    val kickedCostByTargetCount = kickedOffer.byCountStrings()
                    // This enumerator only enumerates non-hand-zone casts (command, library, exile,
                    // graveyard, …) — `sourceZone` is never "HAND" here. Mark accordingly so
                    // [ManaRestriction.CastFromNonHandOnly] mana is eligible for the kicked variant.
                    val kickedSpellContext = context.paymentFor(
                        cardId, isKicked = declaredSlot == ChoiceSlot.KICKED, isFlashbackCast = flashback != null,
                    )?.copy(spendAsAnyColor = spendAsAnyColor)
                    val canAffordKickedMana = if (harmonizeCreatures != null) context.costUtils.canAffordWithHarmonize(
                        state, playerId, kickedCost, harmonizeCreatures, context.availableManaSources, kickedSpellContext,
                    ) else canPayCast(context, originalCast, kickedCost, kickedSpellContext, castCostInfo)
                    val kickedCostString = kickedCost.toString()
                    val kickedAutoTapPreview = if (context.skipAutoTapPreview) null else {
                        context.manaSolver.solve(
                            state, playerId, kickedCost,
                            spellContext = kickedSpellContext,
                            precomputedSources = context.availableManaSources
                        )?.sources?.map { it.entityId }
                    }
                    // Kicker {X} cast from another zone: the X range and the "X can't be 0" floor
                    // ride the kicked variant exactly as they do on a hand cast.
                    val kickedHasXCost = kickedCost.hasX
                    val kickedMaxAffordableX: Int? = if (!kickedHasXCost) null
                    else if (kickers.any { it.xPayment == XManaPayment.DISTINCT_COLORS }) {
                        DistinctColorX.maximum(kickedCost, kickedPricing.xCredit) { context.canPayForSpell(state, it, kickedSpellContext) }
                    } else if (harmonizeCreatures != null) context.costUtils.maxAffordableXWithHarmonize(
                        state, playerId, kickedCost, harmonizeCreatures, context.availableManaSources, kickedSpellContext,
                    ) else {
                        val availableSources = context.manaSolver.getAvailableManaCount(state, playerId, precomputedSources = context.availableManaSources, spellContext = kickedSpellContext)
                        context.costCalculator.maxAffordableX(
                            state, cardDef, playerId, cardId,
                            payable = availableSources + kickedPricing.xCredit - context.manaSolver.leastManaOwed(state, playerId, kickedCost), xCount = kickedCost.xCount,
                            fromZone = sourceZone?.let { zone -> Zone.entries.firstOrNull { it.name == zone } },
                        )
                    }
                    val kickedMinX = if (kickedHasXCost) kickers.maxOf { it.minimumXValue } else 0

                    // Check additional cost payability
                    var kickerCostInfo: AdditionalCostData? = null
                    var canPayKickerAdditionalCost = true
                    val repeatedCost = com.wingedsheep.engine.handlers.actions.spell.optionalCostsAdditionalPaid(kickers, times, second, plan.counts)
                    if (repeatedCost != null) {
                        when (val atom = (repeatedCost as? AdditionalCost.Atom)?.atom) {
                            is CostAtom.Sacrifice -> {
                                val validSacTargets = context.costUtils.findSacrificeTargets(state, playerId, atom)
                                if (validSacTargets.size < atom.count) {
                                    canPayKickerAdditionalCost = false
                                } else {
                                    kickerCostInfo = AdditionalCostData(
                                        description = atom.description.replaceFirstChar { it.uppercase() },
                                        costType = "SacrificePermanent",
                                        validSacrificeTargets = validSacTargets,
                                        sacrificeCount = atom.count
                                    )
                                }
                            }
                            // Teamwork N (CR 702.194a) — "tap any number of creatures you control with
                            // total power N or more". Mirrors the hand-cast enumerator so a teamwork
                            // spell cast from another zone (flashback, a graveyard-cast grant) offers
                            // the same candidates and threshold.
                            is CostAtom.VariablePermanents -> {
                                val projected = state.projectedState
                                val candidates = com.wingedsheep.engine.mechanics.cost.VariablePermanentsCost
                                    .candidates(state, playerId, atom, predicateEvaluator = predicateEvaluator)
                                canPayKickerAdditionalCost = com.wingedsheep.engine.mechanics.cost
                                    .VariablePermanentsCost.canPay(state, playerId, atom, predicateEvaluator = predicateEvaluator)
                                kickerCostInfo = AdditionalCostData(
                                    description = atom.description.replaceFirstChar { it.uppercase() },
                                    costType = "TapForTotalPower",
                                    tapForPowerRequired = atom.minMeasure,
                                    tapForPowerCreatures = candidates.map { creatureId ->
                                        com.wingedsheep.engine.legalactions.TapForPowerCreatureData(
                                            entityId = creatureId,
                                            name = state.getEntity(creatureId)
                                                ?.get<com.wingedsheep.engine.state.components.identity.CardComponent>()
                                                ?.name ?: "Unknown",
                                            power = projected.getPower(creatureId) ?: 0
                                        )
                                    }
                                )
                            }
                            else -> {
                                val env = SpellCostEnumeration(context, cardId)
                                val (payable, costInfo) = additionalCostPresentation(env, listOf(repeatedCost))
                                canPayKickerAdditionalCost = payable
                                kickerCostInfo = costInfo
                            }
                        }
                    }

                    val canAffordKicked = canAffordKickedMana && canPayKickerAdditionalCost
                    if (!canAffordKicked && times > 1) continue
                    if (canAffordKicked) menu.offerMore(plan)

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
                        declaredSlot == ChoiceSlot.SQUAD -> "Squad"
                        declaredSlot == ChoiceSlot.REPLICATED -> "Replicate"
                        // See CastSpellEnumerator — the amount is the choice.
                        declaredSlot == ChoiceSlot.EVIDENCE_COLLECTED ->
                            collectEvidenceAtom
                                ?.description?.replaceFirstChar { it.uppercase() }
                                ?: "Collect evidence"
                        // Teamwork prints its N, so the variant reads "Cast X (Teamwork 2)".
                        declaredSlot == ChoiceSlot.TEAMWORK ->
                            additionalCostKicker?.displayPrefix ?: "Teamwork"
                        offspringAbility != null -> "Offspring"
                        declaredIndices.isNotEmpty() ->
                            chosenKickersLabel(kickers)
                        else -> "Kicked"
                    }

                    val optionalLabel = menu.label(kickLabel, plan)
                    // The graveyard offer names the allowance or payment this cast uses.
                    val baseLabel = if (sourceZone == "GRAVEYARD") originalAction.description else "Cast ${cardComponent.name}"
                    val description = "$baseLabel ($optionalLabel)"
                    val kickedCast = originalCast.copy(
                        targets = emptyList(), declaredCostSlot = declaredSlot, declaredCostTimes = times,
                        declaredSecondCostTimes = second, declaredCostIndices = declaredIndices,
                        additionalCostPayment = originalCast.additionalCostPayment?.copy(replicatePayments = plan.counts) ?: plan.extra,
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

                    val offer = LegalAction(
                        actionType = "CastWithKicker",
                        description = description,
                        action = kickedCast,
                        affordable = canAffordKicked && (!kickedHasXCost || (kickedMaxAffordableX ?: 0) >= kickedMinX),
                        hasXCost = kickedHasXCost,
                        maxAffordableX = kickedMaxAffordableX,
                        minX = kickedMinX,
                        manaCostString = kickedCostString,
                        manaCostByTargetCount = kickedCostByTargetCount,
                        autoTapPreview = kickedAutoTapPreview,
                        hasHarmonize = originalAction.hasHarmonize,
                        harmonizeCreatures = harmonizeCreatures,
                        additionalCostInfo = withOthers(castCostInfo, kickerCostInfo),
                        requiresDamageDistribution = kickerRequiresDamageDistribution,
                        totalDamageToDistribute = kickerTotalDamage,
                        minDamagePerTarget = kickerMinDamagePerTarget,
                        distributionUnit = kickerDistributionUnit,
                        distributionTargetGroup = kickerDistributionTargetGroup,
                        sourceZone = sourceZone,
                        additionalLifeCost = originalAction.additionalLifeCost,
                    )
                    if (targetReqs.isEmpty()) {
                        kickerActions.add(offer)
                        continue
                    }
                    val targetReqInfos = context.targetUtils.buildTargetInfos(
                        state, playerId, targetReqs, sourceId = cardId, targetingSourceType = TargetingSourceType.SPELL,
                        declaredCostSlot = declaredSlot, declaredCostTimes = times,
                    )
                    if (!context.targetUtils.allRequirementsSatisfied(targetReqInfos)) continue
                    val firstReq = targetReqs.first()
                    val firstInfo = targetReqInfos.first()
                    if (targetReqs.size == 1 && TargetEnumerationUtils.shouldAutoSelectPlayerTarget(firstReq, firstInfo.validTargets)) {
                        val target = ChosenTarget.Player(firstInfo.validTargets.first())
                        kickerActions.add(offer.copy(action = kickedCast.copy(targets = listOf(target))))
                    } else {
                        kickerActions.add(offer.copy(
                            validTargets = firstInfo.validTargets,
                            requiresTargets = true,
                            targetCount = firstInfo.maxTargets,
                            minTargets = firstInfo.minTargets,
                            targetDescription = firstReq.description,
                            targetRequirements = targetReqInfos.surfacedRequirements(),
                        ))
                    }
                }
            }
        }

        result.addAll(kickerActions)
    }

    // =========================================================================
    // Runtime additional cost helpers (PlayWithAdditionalCostComponent)
    // =========================================================================

    private fun buildRuntimeAdditionalCostInfo(
        state: GameState,
        playerId: EntityId,
        cardId: EntityId,
        component: PlayWithAdditionalCostComponent
    ): AdditionalCostData? {
        val cost = component.additionalCosts.firstOrNull() ?: return null
        val discardAtom = (cost as? AdditionalCost.Atom)?.atom as? CostAtom.Discard
        return when {
            discardAtom != null -> {
                val handCards = state.getZone(ZoneKey(playerId, Zone.HAND))
                AdditionalCostData(
                    description = discardAtom.description.replaceFirstChar { it.uppercase() },
                    costType = "DiscardCard",
                    validDiscardTargets = handCards.toList(),
                    discardCount = discardAtom.count
                )
            }
            cost is AdditionalCost.PayLifeEqualToManaValueOfSpell -> {
                val amount = state.getEntity(cardId)?.get<CardComponent>()?.manaCost?.cmc ?: 0
                AdditionalCostData(description = "Pay $amount life", costType = "PayLife")
            }
            else -> AdditionalCostData(description = cost.description, costType = "Other")
        }
    }

    private fun checkRuntimeAdditionalCostAffordability(
        state: GameState,
        playerId: EntityId,
        cardId: EntityId,
        component: PlayWithAdditionalCostComponent,
        reservedLife: Int = 0,
    ): Boolean {
        for (cost in component.additionalCosts) {
            when (val atom = (cost as? AdditionalCost.Atom)?.atom) {
                is CostAtom.Discard -> {
                    val handSize = state.getZone(ZoneKey(playerId, Zone.HAND)).size
                    if (handSize < atom.count) return false
                }
                else -> if (cost is AdditionalCost.PayLifeEqualToManaValueOfSpell) {
                    val amount = state.getEntity(cardId)?.get<CardComponent>()?.manaCost?.cmc ?: 0
                    if (!state.canPayLife(playerId, amount + reservedLife, LifePaymentPurpose.CAST_SPELL)) return false
                }
            }
        }
        return true
    }

    /** A free cast's price as the client shows it: "{0}", or the increases it still owes. */
    private fun freeCostString(cost: ManaCost): String = cost.toString().ifEmpty { "{0}" }

    /**
     * The auto-tap preview for a paid cast. Beyond the highlight, a non-null preview is what makes
     * [com.wingedsheep.engine.view.LegalActionEnricher] publish the player's mana sources — without
     * it the client has nothing to offer a manual payment from.
     */
    private fun paidCostPreview(
        context: EnumerationContext,
        cost: ManaCost,
        spellContext: com.wingedsheep.engine.mechanics.mana.SpellPaymentContext? = null,
    ): List<EntityId>? = if (context.skipAutoTapPreview) null else context.manaSolver.solve(
        context.state, context.playerId, cost, spellContext = spellContext, precomputedSources = context.availableManaSources,
    )?.sources?.map { it.entityId }

    /** The auto-tap preview for a free cast — nothing to tap unless an increase applies. */
    private fun freeCostPreview(
        context: EnumerationContext,
        cost: ManaCost,
        spellContext: com.wingedsheep.engine.mechanics.mana.SpellPaymentContext? = null,
    ): List<EntityId>? = when {
        cost.isEmpty() || context.skipAutoTapPreview -> null
        else -> context.manaSolver.solve(
            context.state, context.playerId, cost, spellContext = spellContext, precomputedSources = context.availableManaSources,
        )?.sources?.map { it.entityId }
    }
}

/**
 * One [MayCastFromGraveyard] permission the graveyard-cast scan offers: the grant, the object it
 * comes from (the filter's `Self` — see `CastZoneResolver.graveyardGrantFilterContext`), and the one
 * graveyard card it is scoped to (null = every card its filter admits).
 */
private data class GraveyardCastPermission(
    val grant: MayCastFromGraveyard,
    val sourceId: EntityId,
    val scopedCardId: EntityId?,
)

/** Additional cost types the client pays without opening a picker. */
/** Paying [life] as the cast's alternative cost, with the [others] it owes. */
internal fun payLifeData(life: Int, others: AdditionalCostData?): AdditionalCostData? =
    withOthers(AdditionalCostData(description = "Pay $life life", costType = "PayLife"), others)

/**
 * One payload for what a permission charges and the [others] the spell itself asks for. A life
 * payment has no picker, and the client and the AI open one for every entry behind a leading one, so
 * whichever side it is on it is named in the first picker's description instead of taking a place.
 */
internal fun withOthers(permission: AdditionalCostData?, others: AdditionalCostData?): AdditionalCostData? = when {
    permission == null -> others
    others == null -> permission
    permission.costType in PICKERLESS_COSTS ->
        others.copy(description = "${permission.description} and ${others.description.replaceFirstChar { it.lowercase() }}")
    others.costType in PICKERLESS_COSTS -> permission.copy(
        description = "${permission.description} and ${others.description.replaceFirstChar { it.lowercase() }}",
        alsoRequired = permission.alsoRequired + others.alsoRequired,
    )
    else -> permission.copy(alsoRequired = permission.alsoRequired + others.copy(alsoRequired = emptyList()) + others.alsoRequired)
}

private val PICKERLESS_COSTS = setOf("PayLife", "Other")
