package com.wingedsheep.engine.handlers.effects

import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.handlers.predicates.*
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.*
import com.wingedsheep.engine.state.components.combat.*
import com.wingedsheep.engine.state.components.identity.*
import com.wingedsheep.engine.state.components.stack.*
import com.wingedsheep.sdk.model.EntityId

/**
 * Everything last-known information needs about the permanent [entityId], read off [state] while it is
 * still on the battlefield. Null for anything that isn't a card.
 *
 * What made a permanent leave decides which [state] that is: for a permanent leaving on its own the
 * one just before its move, and for one of several leaving at once the one before any of them moved
 * ([com.wingedsheep.engine.event.LookBackGrants.permanent]).
 */
internal fun captureDeparture(
    state: GameState,
    entityId: EntityId,
    cardRegistry: CardRegistry,
    predicateEvaluator: PredicateEvaluator,
): EntitySnapshot? {
    val container = state.getEntity(entityId) ?: return null
    val cardComponent = container.get<CardComponent>() ?: return null
    val countersComponent = container.get<CountersComponent>()
    val lastKnownCounters = countersComponent?.counters?.filterValues { it > 0 } ?: emptyMap()
    val projected = state.projectedState
    val lastKnownPower = projected.getPower(entityId)
    val lastKnownToughness = projected.getToughness(entityId)
    // Capture the projected typeLine so leaves-battlefield triggers see types/subtypes
    // granted by continuous effects (e.g., Ygra makes other creatures Food artifacts).
    val lastKnownTypeLine = projectedTypeLine(state, entityId, cardComponent.typeLine)
    // Capture projected keywords so dies/leaves triggers can check keyword filters
    // (e.g., Jackdaw Savior: "whenever a creature you control with flying dies").
    val lastKnownKeywords = projected.getKeywords(entityId)
    // Capture whether the entity had its abilities stripped at leaving time so the
    // dies / leaves-battlefield look-back drops the abilities it had lost
    // (e.g., Xu-Ifit reanimating Festering Goblin without its "When this dies" trigger).
    val lastKnownLostAllAbilities = projected.hasLostAllAbilities(entityId)
    val lastKnownAttachedTo = container.get<AttachedToComponent>()?.targetId
    // CR 509 combat pairing, captured before the cross-references are torn down: the
    // creatures blocking this one (its BlockedComponent) and the creatures it was blocking
    // (its BlockingComponent). Read by "destroy all creatures blocking or blocked by it".
    val blockingThis = container.get<BlockedComponent>()?.blockerIds ?: emptyList()
    val blockedByThis = container.get<BlockingComponent>()?.blockedAttackerIds ?: emptyList()
    val lastKnownBlockingOrBlockedByIds = (blockingThis + blockedByThis).distinct()
    // Whether it was still an attacking creature as it left (CR 506.4), captured before
    // cleanupCombatReferences strips the live AttackingComponent — "draw a card if it was
    // attacking" (Garna, Bloodfist of Keld) resolves after the death, so it can only read
    // last known information (CR 608.2h).
    val lastKnownWasAttacking = container.has<AttackingComponent>()
    val lastKnownWasBlocking = container.has<BlockingComponent>()
    // …and *what* it was attacking. CR 802.2a keeps naming a defending player after the
    // creature "is no longer attacking" — the player it *was* attacking before it left
    // combat — so an ability that outlives its own attacking source still has an answer.
    // Mindstab Thrull sacrifices itself before the defending player discards.
    val lastKnownAttackedDefenderId = container.get<AttackingComponent>()?.defenderId
    val lastKnownWasToken = container.has<TokenComponent>()
    // Which permanent minted this one — a token is gone from state by the time a
    // leaves-the-battlefield trigger gates (CR 704.5d), so "when the token leaves the
    // battlefield" (Dance of Many) can only recognise *its own* token from here.
    val lastKnownCreatedBy = container
        .get<CreatedByComponent>()?.creatorId
    val lastKnownDamageDealtByPlayers =
        container.get<DamageDealtByPlayersThisTurnComponent>()?.perPlayer ?: emptyMap()
    val lastKnownDamageSources =
        container.get<DamagedBySourcesThisTurnComponent>()
            ?.sources ?: emptySet()
    // A card is turned face up as it leaves the battlefield for a graveyard (CR 708.9), and
    // the battlefield entity is gone by trigger-gating time either way, so "whenever a
    // face-down creature you control dies" (Yarus, Roar of the Old Gods) has to read this
    // as last-known information (CR 608.2h).
    val lastKnownWasFaceDown = container
        .has<FaceDownComponent>()

    // Was this permanent equipped / enchanted as it left? The live attachment links are torn
    // down by the exit cleanup below (CR 704.5m/n), so "modified/equipped/enchanted creature
    // leaves the battlefield" triggers must freeze it here as last-known information (CR 608.2h).
    val lastKnownAttachments =
        attachmentLkiOf(state, entityId)
    val lastKnownAttachmentIds = lastKnownAttachments.map { it.entityId }
    val lastKnownAttachedTypeLines = lastKnownAttachmentIds.mapNotNull { attachId ->
        state.getEntity(attachId)
            ?.get<CardComponent>()?.typeLine
    }
    val lastKnownWasEquipped = lastKnownAttachedTypeLines.any { it.isEquipment }
    val lastKnownWasEnchanted = lastKnownAttachmentIds.any {
        isAura(state, state.projectedState, it)
    }
    // "Modified" counts only Auras its controller controls (CR 700.9), so freeze the live answer
    // rather than rebuilding it from wasEquipped/wasEnchanted, which ignore the Aura's controller.
    val lastKnownWasModified =
        isModified(state, state.projectedState, entityId)

    return EntitySnapshot(
        entityId = entityId,
        objectRef = state.objectRef(entityId),
        stickers = container.get<com.wingedsheep.engine.state.components.identity.StickersComponent>()?.placed.orEmpty(),
        stickerTriggers = com.wingedsheep.engine.state.components.stack.stickerTriggersOf(state, entityId),
        name = lastKnownName(container, state.projectedState, entityId),
        battlefieldEntryTimestamp = container.get<BattlefieldEntryTimestampComponent>()?.timestamp,
        manaValue = permanentManaValue(state, entityId),
        timesMutated = timesMutatedOf(state, entityId).takeIf { it > 0 },
        damagedCreatureIds = creaturesDamagedBy(state, entityId),
        power = lastKnownPower,
        toughness = lastKnownToughness,
        basePower = state.projectedState.getBasePower(entityId),
        baseToughness = state.projectedState.getBaseToughness(entityId),
        colors = state.projectedState.getColors(entityId),
        removedGraveyardAbilitiesAt = state.projectedState.removesGraveyardAbilitiesAt(entityId),
        // Mirror the projected type line's subtypes into the snapshot's own `subtypes`
        // field so it carries the same meaning here as on the `fromProjection` path.
        // Read by `TriggeringEntityWas` ("if it wasn't a Demon" — Infernal Vessel),
        // which must see continuous-effect-granted types, not just printed ones.
        subtypes = lastKnownTypeLine.subtypes.mapTo(mutableSetOf()) { it.value },
        supertypes = state.projectedState.getSupertypes(entityId),
        // Control-changing effects live in Layer 2 of the projection and never touch the base
        // component, so the projected controller comes first (CR 608.2h).
        controllerId = projected.getController(entityId)
            ?: container.get<ControllerComponent>()?.playerId
            ?: cardComponent.ownerId,
        ownerId = cardComponent.ownerId,
        counters = lastKnownCounters,
        keywords = lastKnownKeywords,
        lostAllAbilities = lastKnownLostAllAbilities,
        lostAllAbilitiesTimestamp = state.projectedState.abilitiesStrippedAt(entityId),
        typeLine = lastKnownTypeLine,
        landManaTypes = if (projected.hasType(entityId, "LAND"))
            com.wingedsheep.engine.mechanics.mana.LandManaColorInspector.typesLandCouldProduce(
                state, projected, entityId, cardRegistry, predicateEvaluator
            ) else null,
        cardDefinitionId = cardComponent.cardDefinitionId,
        numberChoices = numberChoicesOf(state, entityId),
        textChoices = textChoicesOf(state, entityId),
        colorChoices = colorChoicesOf(state, entityId),
        notedCardNames = notedCardNamesOf(state, entityId),
        copiableCard = container.copiableCardComponent(),
        copiableNumericKeywords = container.copiableNumericKeywords(cardRegistry),
        copiableDoubleFaced = container.copiableDoubleFacedComponent { it },
        textChanges = TextChanges.of(state, entityId),
        attachedTo = lastKnownAttachedTo,
        attachedToRef = lastKnownAttachedTo?.let(state::objectRef),
        wasEquipped = lastKnownWasEquipped,
        attachmentIds = lastKnownAttachmentIds,
        attachments = lastKnownAttachments,
        wasEnchanted = lastKnownWasEnchanted,
        wasModified = lastKnownWasModified,
        wasCast = container.has<WasCastComponent>(),
        castBy = container.get<WasCastComponent>()?.castBy,
        castUsing = container.get<WasCastComponent>()?.castUsing,
        sacrificedToCast = container.get<WasCastComponent>()?.sacrificed.orEmpty(),
        wasRingBearer = com.wingedsheep.engine.mechanics.targeting.SourceKindProtection.isRingBearer(state, entityId),
        wasMonstrous = container.has<MonstrousComponent>(),
        castFromZone = castFromZoneOf(container),
        enteredFromZone = container.get<
            EnteredFromZoneComponent
            >()?.zone,
        blockingOrBlockedByIds = lastKnownBlockingOrBlockedByIds,
        wasAttacking = lastKnownWasAttacking,
        hadToAttack = container.get<AttackingComponent>()?.hadToAttack == true,
        wasGoaded = projected.isCreature(entityId) &&
            com.wingedsheep.engine.mechanics.combat.GoadRules(state, cardRegistry, predicateEvaluator)
                .isGoaded(entityId),
        wasBlocking = lastKnownWasBlocking,
        wasAttackingOrBlockingAlone = attackingOrBlockingAlone(state, entityId),
        wasBlockedThisTurn = container.get<CombatPartnersThisTurnComponent>()?.becameBlocked == true,
        wasTapped = container.has<TappedComponent>(),
        attackedDefenderId = lastKnownAttackedDefenderId,
        wasToken = lastKnownWasToken,
        createdBy = lastKnownCreatedBy,
        damageDealtByPlayers = lastKnownDamageDealtByPlayers,
        damageSources = lastKnownDamageSources,
        wasFaceDown = lastKnownWasFaceDown,
        hadExchangedText = container.has<com.wingedsheep.engine.state.components.identity.TextBoxExchangeComponent>(),
        wasTurnedFaceUpThisTurn = container.has<TurnedFaceUpThisTurnComponent>(),
        wasBlitzed = container.has<BlitzedComponent>(),
        enteredOnTurn = state.turnNumber.takeIf {
            container.has<EnteredThisTurnComponent>()
        },
        chosenCreature = container.chosenCreatureChoice(),
        copyTriggeredAbilities = captureCopyTriggeredAbilities(state, entityId),
        statusWords = predicateEvaluator.statusWordsOf(state, entityId),
    )
}
