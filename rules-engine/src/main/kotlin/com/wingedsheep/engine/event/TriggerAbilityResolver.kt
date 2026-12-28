package com.wingedsheep.engine.event

import com.wingedsheep.engine.state.components.identity.triggersWithNotes
import com.wingedsheep.engine.state.components.identity.hasHiddenText
import com.wingedsheep.engine.mechanics.matchesStaticGroup
import com.wingedsheep.engine.state.components.identity.TextChanges
import com.wingedsheep.engine.state.components.identity.TextReplacementComponent
import com.wingedsheep.engine.state.components.identity.withTextChangesOf
import com.wingedsheep.engine.mechanics.battle.Battles
import com.wingedsheep.engine.mechanics.durations.GrantDurationGate
import com.wingedsheep.engine.state.components.stack.EntitySnapshot
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.SuppressesWardForGroupComponent
import com.wingedsheep.engine.state.components.battlefield.ParadigmComponent
import com.wingedsheep.engine.state.components.battlefield.SuspendedComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.engine.state.components.identity.FaceDownModeComponent
import com.wingedsheep.engine.state.components.identity.RingBearerComponent
import com.wingedsheep.engine.state.components.battlefield.AttachmentsComponent
import com.wingedsheep.engine.state.components.battlefield.ClassLevelComponent
import com.wingedsheep.engine.state.components.identity.RoomComponent
import com.wingedsheep.engine.state.components.player.TheRingComponent
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AbilityId
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.Fading
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.GrantWard
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.TriggerBinding
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.Vanishing
import com.wingedsheep.sdk.scripting.effects.WardCost
import com.wingedsheep.sdk.scripting.effects.WardCounterEffect
import com.wingedsheep.sdk.scripting.filters.unified.Scope
import com.wingedsheep.sdk.scripting.text.TextReplacer
import com.wingedsheep.sdk.scripting.text.applyTextReplacement

/**
 * Resolves triggered abilities for entities by checking the AbilityRegistry,
 * CardRegistry, granted abilities, and static-granted abilities.
 */
class TriggerAbilityResolver(
    private val cardRegistry: CardRegistry,
    private val abilityRegistry: AbilityRegistry,
    private val predicateEvaluator: PredicateEvaluator
) {
    private val conditionEvaluator = predicateEvaluator.conditions
    /**
     * Get triggered abilities for a card, checking both the AbilityRegistry
     * and falling back to the CardRegistry for card definitions.
     *
     * [textReplacement] changes the words of the abilities the entity has of its own, and of no
     * ability it was granted (CR 612.3): those read as whatever granted them reads.
     */
    fun getTriggeredAbilities(
        entityId: EntityId,
        cardDefinitionId: String,
        state: GameState,
        statics: BattlefieldStaticsIndex = BattlefieldStaticsIndex.build(state, cardRegistry, predicateEvaluator = predicateEvaluator),
        textReplacement: TextReplacementComponent? = TextChanges.of(state, entityId),
        /**
         * The Aura/Equipment-granted triggered abilities to use instead of reading the live
         * attachments — a departed permanent's, frozen on its exit snapshot ([LookBackGrants]).
         */
        attachmentGrants: List<TriggeredAbility>? = null,
        stickerGrants: List<TriggeredAbility>? = null,
        /**
         * The triggered abilities other permanents' battlefield-wide statics granted it, to use
         * instead of matching it against [statics]' providers — a departed permanent's, frozen on
         * its exit snapshot ([LookBackGrants.groupGrantedTriggers]).
         */
        groupGrants: List<TriggeredAbility>? = null,
        /**
         * Whether the object has abilities of its own — printed, copied, or given to itself. One that
         * is face down (CR 708.2) or lost them all has only what others give it and keep giving it.
         */
        ownAbilities: Boolean = hasOwnAbilities(state, entityId),
    ): List<TriggeredAbility> {
        // This runs for every permanent each time triggers are detected, and most permanents have
        // none of what the helpers below look for. So the object is read once here, and a helper is
        // only called when the object has what it is about.
        val container = state.getEntity(entityId)
        val card = container?.get<CardComponent>()
        val cardDef = cardRegistry.getCard(cardDefinitionId)
        val hasPrintedStatics = cardDef == null || card?.cardDefinitionId != cardDefinitionId ||
            cardDef.script.staticAbilities.isNotEmpty() || cardDef.script.classLevels.isNotEmpty()

        // First check the AbilityRegistry (for manually registered abilities)
        val registryAbilities = abilityRegistry.getTriggeredAbilities(entityId, cardDefinitionId)
        val base = if (!ownAbilities) {
            emptyList()
        } else if (registryAbilities.isNotEmpty()) {
            registryAbilities
        } else {
            // Fall back to looking up from CardRegistry, including class-level-gated abilities
            val classLevel = container?.get<ClassLevelComponent>()?.currentLevel
            val topLevel = cardDef?.script?.effectiveTriggeredAbilities(classLevel) ?: emptyList()
            val roomAbilities = getRoomFaceTriggeredAbilities(entityId, cardDef, state)
            if (roomAbilities.isEmpty()) topLevel else topLevel + roomAbilities
        }

        // Merge in any temporarily granted triggered abilities (e.g., from Commando Raid).
        // [GrantDurationGate] is the per-read half of a "for as long as …" grant: Makeshift
        // Mannequin's sacrifice rider lasts only while the mannequin counter is there, and the
        // counter can leave between two state-based-action passes. The one-way latch that stops a
        // re-added counter resurrecting the grant lives in EndedDurationExpiryCheck.
        val strippedAt = state.projectedState.abilitiesStrippedAt(entityId)
        val grantedAbilities = getResolvedGrants(entityId, state, strippedAt, textReplacement)

        // Merge in triggered abilities granted by static abilities on other permanents
        // (e.g., Hunter Sliver granting provoke to all Slivers)
        // The index includes every battlefield/soulbond provider this scan can use.
        val staticGrantedAbilities = groupGrants
            ?: if (statics.triggerGrantProviders.isEmpty()) emptyList()
            else getStaticGrantedFromProviders(entityId, state, statics.triggerGrantProviders, strippedAt)
        val attachedGrantedAbilities = attachmentGrants
            ?: getAttachedGrantedTriggeredAbilities(entityId, state, statics)
        // "This creature has '<triggered ability>' [as long as …]" — a Scope.Self GrantTriggeredAbility
        // on the permanent's own definition, optionally gated by a ConditionalStaticAbility.
        val selfGrantedAbilities =
            if (ownAbilities && hasPrintedStatics) getSelfGrantedTriggeredAbilities(entityId, state, textReplacement) else emptyList()

        // Generate ward triggered abilities from intrinsic keyword abilities and GrantWard
        val mayHaveWard = hasPrintedStatics || cardDef?.keywordAbilities?.any { it is KeywordAbility.Ward } == true ||
            card?.copyWardCosts?.isNotEmpty() == true || container?.has<FaceDownComponent>() == true ||
            statics.wardGrantProviders.isNotEmpty() || statics.attachmentsOn(entityId).isNotEmpty() ||
            state.projectedState.liveStaticGrants.isNotEmpty()
        val wardAbilities =
            if (mayHaveWard) getWardTriggeredAbilities(entityId, cardDefinitionId, state, statics, textReplacement) else emptyList()

        // Flanking (CR 702.25) is a keyword-derived triggered ability, synthesized for any
        // creature that has the keyword (intrinsic or granted).
        val hasTriggeredKeyword = state.projectedState.getKeywords(entityId).any { keyword ->
            TRIGGERED_KEYWORDS.any { keyword.startsWith(it) }
        }
        val flankingAbilities =
            if (hasTriggeredKeyword) getFlankingTriggeredAbilities(entityId, cardDefinitionId, state, ownAbilities) else emptyList()

        val ringBearerAbilities =
            if (container?.has<RingBearerComponent>() == true) getRingBearerAbilities(entityId, state) else emptyList()

        // A suspended card (CR 702.62) gains the owner's-upkeep countdown and the last-counter
        // cast ability while it carries the marker. Component-driven, so it works for an arbitrary card
        // with no printed suspend (e.g. a spell exiled by Taigam, Master Opportunist).
        val suspendAbilities = getSuspendTriggeredAbilities(entityId, state)
        val paradigmAbilities = getParadigmTriggeredAbilities(entityId, state)

        // Every Siege on the battlefield has the defeat trigger (CR 310.12b), printed on none of
        // them. Derived from the projected subtypes, so a permanent that becomes a Siege gains it
        // and one that stops being a Siege loses it.
        val siegeAbilities = getSiegeDefeatAbilities(entityId, state)

        // Vanishing N (CR 702.63) — the upkeep countdown and the last-counter sacrifice are
        // intrinsic to the keyword, printed on no card as separate lines. Derived from the
        // projected keywords, so granted vanishing works and "loses all abilities" strips it.
        val vanishingAbilities =
            if (hasTriggeredKeyword) getVanishingTriggeredAbilities(entityId, cardDefinitionId, state, ownAbilities) else emptyList()
        val fadingAbilities =
            if (hasTriggeredKeyword) getFadingTriggeredAbilities(entityId, cardDefinitionId, state, ownAbilities) else emptyList()

        // Fabricate N (CR 702.123) — the enters-the-battlefield choice is intrinsic to the keyword,
        // printed on no card as a separate line. Same derivation shape as vanishing.
        val fabricateAbilities =
            if (hasTriggeredKeyword) getFabricateTriggeredAbilities(entityId, cardDefinitionId, state) else emptyList()

        // Renown N (CR 702.112) — the combat-damage trigger is intrinsic to the keyword, printed
        // on no card as a separate line. One trigger per printed instance (gated on the projected
        // keyword) plus one per granted `RENOWN_<n>` instance (Aragorn, Hornburg Hero).
        val renownAbilities =
            if (hasTriggeredKeyword) getRenownTriggeredAbilities(entityId, cardDefinitionId, state) else emptyList()

        // Bushido N (CR 702.45), rampage N (CR 702.23) and afflict N (CR 702.130) — the combat
        // trigger is intrinsic to the keyword, printed on no card as a separate line. Printed
        // instances as renown; a granted `BUSHIDO_<n>` (Sensei Golden-Tail) / `RAMPAGE_<n>` (Rapid
        // Fire) adds one more trigger.
        val bushidoAbilities =
            if (hasTriggeredKeyword) getBushidoTriggeredAbilities(entityId, cardDefinitionId, state) else emptyList()
        val rampageAbilities =
            if (hasTriggeredKeyword) getRampageTriggeredAbilities(entityId, cardDefinitionId, state) else emptyList()
        val afflictAbilities =
            if (hasTriggeredKeyword) getAfflictTriggeredAbilities(entityId, cardDefinitionId, state) else emptyList()

        // Exalted (CR 702.83) — one "attacks alone" pump per instance: the printed keyword plus
        // one per exalted counter (CR 122.1b).
        val exaltedAbilities =
            if (hasTriggeredKeyword) getExaltedTriggeredAbilities(entityId, cardDefinitionId, state, ownAbilities) else emptyList()

        // Myriad (CR 702.116) — one "copy attacking each other opponent" trigger per instance.
        val myriadAbilities =
            if (hasTriggeredKeyword) getMyriadTriggeredAbilities(entityId, cardDefinitionId, state, ownAbilities) else emptyList()

        // Ingest (CR 702.115) — one "that player exiles the top card of their library" combat
        // damage trigger per instance.
        val ingestAbilities =
            if (hasTriggeredKeyword) getIngestTriggeredAbilities(entityId, cardDefinitionId, state, ownAbilities) else emptyList()

        // Granted offspring (CR 702.175a) — a spell that gained offspring as it was cast and had the
        // cost paid becomes a permanent with the token-copy trigger no card prints.
        val grantedOffspringAbilities = getGrantedOffspringAbilities(entityId, state)

        // Blitz (CR 702.152a) — "when this permanent dies, draw a card" while its blitz cost was paid.
        val blitzAbilities = getBlitzTriggeredAbilities(entityId, state)

        // Most permanents have none of these, so nothing is built until one turns up.
        var allGranted: ArrayList<TriggeredAbility>? = null
        fun grant(abilities: List<TriggeredAbility>) {
            if (abilities.isEmpty()) return
            (allGranted ?: ArrayList<TriggeredAbility>().also { allGranted = it }).addAll(abilities)
        }
        grant(grantedAbilities)
        if (stickerGrants != null) {
            grant(stickerGrants)
        } else if (state.stickerSheets.isNotEmpty()) {
            grant(state.stickerGrants.triggered.filter {
                it.entityId == entityId && GrantDurationGate.triggeredGrantLive(state, it, strippedAt)
            }.map { it.ability })
        }
        grant(staticGrantedAbilities)
        grant(attachedGrantedAbilities)
        grant(selfGrantedAbilities)
        grant(wardAbilities)
        grant(flankingAbilities)
        grant(ringBearerAbilities)
        grant(suspendAbilities)
        grant(paradigmAbilities)
        grant(siegeAbilities)
        grant(vanishingAbilities)
        grant(fadingAbilities)
        grant(fabricateAbilities)
        grant(renownAbilities)
        grant(bushidoAbilities)
        grant(rampageAbilities)
        grant(afflictAbilities)
        grant(exaltedAbilities)
        grant(myriadAbilities)
        grant(ingestAbilities)
        grant(grantedOffspringAbilities)
        grant(blitzAbilities)
        val copyAbilities = when {
            ownAbilities -> card?.copyTriggeredAbilities.orEmpty()
            strippedAt == null && container?.hasHiddenText == true ->
                container.get<FaceDownModeComponent>()?.triggersWithNotes().orEmpty()
            else -> emptyList()
        }
        val intrinsic = (if (copyAbilities.isEmpty()) base else base + copyAbilities).applyTextReplacement(textReplacement)
        return allGranted?.let { intrinsic + it } ?: intrinsic
    }

    /** See the `ownAbilities` parameter of [getTriggeredAbilities]. */
    internal fun hasOwnAbilities(state: GameState, entityId: EntityId): Boolean =
        !state.projectedState.hasLostAllAbilities(entityId) &&
            state.getEntity(entityId)?.hasHiddenText != true

    /**
     * Grant suspend's two exile triggers ([com.wingedsheep.sdk.scripting.Suspend.exileAbilities]:
     * the upkeep countdown and the last-counter cast) to any card carrying the [SuspendedComponent]
     * marker. Both function only in exile (`activeZones == {EXILE}`), so they are inert anywhere
     * else and harmless to return universally.
     */
    private fun getSuspendTriggeredAbilities(entityId: EntityId, state: GameState): List<TriggeredAbility> =
        if (state.getEntity(entityId)?.has<SuspendedComponent>() == true) {
            com.wingedsheep.sdk.scripting.Suspend.exileAbilities
        } else {
            emptyList()
        }

    /**
     * Grant [com.wingedsheep.sdk.scripting.Offspring.tokenCopyAbility] to a permanent whose cast
     * paid a *granted* offspring cost — [com.wingedsheep.sdk.scripting.ChoiceSlot.OFFSPRING] in its
     * durable cast choices ([com.wingedsheep.sdk.scripting.GrantOffspringToOwnSpells], Zinnia,
     * Valley's Voice). Keyed off the payment, not the granter, so the trigger fires even if the
     * granter left before the spell resolved; a permanent that has lost all abilities as it enters
     * doesn't have it (the offspring rulings). The bag is stripped when the permanent leaves the
     * battlefield, and a token copy doesn't inherit it, so the copy never triggers again.
     */
    private fun getGrantedOffspringAbilities(entityId: EntityId, state: GameState): List<TriggeredAbility> {
        val choices = state.getEntity(entityId)
            ?.get<com.wingedsheep.engine.state.components.battlefield.CastChoicesComponent>()
            ?: return emptyList()
        if (com.wingedsheep.sdk.scripting.ChoiceSlot.OFFSPRING !in choices.chosen) return emptyList()
        if (state.projectedState.hasLostAllAbilities(entityId)) return emptyList()
        return listOf(com.wingedsheep.sdk.scripting.Offspring.tokenCopyAbility)
    }

    /**
     * Grant [com.wingedsheep.sdk.scripting.Blitz.diesDrawAbility] to a permanent carrying the
     * [com.wingedsheep.engine.state.components.battlefield.BlitzedComponent] marker, unless it has
     * lost all abilities — the trigger is an ability of the permanent (CR 702.152a). The marker is
     * stripped as the permanent leaves, so a departed one's comes from its exit snapshot instead
     * ([getDepartedTriggeredAbilities]).
     */
    private fun getBlitzTriggeredAbilities(entityId: EntityId, state: GameState): List<TriggeredAbility> =
        if (state.getEntity(entityId)?.has<com.wingedsheep.engine.state.components.battlefield.BlitzedComponent>() == true &&
            !state.projectedState.hasLostAllAbilities(entityId)
        ) {
            listOf(com.wingedsheep.sdk.scripting.Blitz.diesDrawAbility)
        } else {
            emptyList()
        }

    /**
     * Grant [com.wingedsheep.sdk.scripting.Sieges.defeatAbility] to every Siege on the battlefield
     * (CR 310.12b) — the "when it's defeated, exile it, then you may cast it transformed" half of
     * the reminder text, which no Siege actually prints.
     *
     * Keyed off [Battles.isSiege], i.e. the *projected* card types and subtypes, so it follows a
     * type-changing effect in both directions. A permanent that has lost all abilities keeps it:
     * the defeat trigger is an intrinsic ability of the battle type, not of the card, so a Siege
     * turned into an ability-less permanent that is still a Siege is still defeated when its last
     * defense counter comes off.
     */
    private fun getSiegeDefeatAbilities(entityId: EntityId, state: GameState): List<TriggeredAbility> =
        if (Battles.isSiege(state, entityId)) {
            listOf(com.wingedsheep.sdk.scripting.Sieges.defeatAbility)
        } else {
            emptyList()
        }

    /**
     * Grant [com.wingedsheep.sdk.scripting.Paradigm.recastAbility] to any card carrying the
     * [ParadigmComponent] marker. The ability functions only in exile (`activeZones == {EXILE}`), so
     * it is inert anywhere else and harmless to return universally.
     */
    private fun getParadigmTriggeredAbilities(entityId: EntityId, state: GameState): List<TriggeredAbility> =
        if (state.getEntity(entityId)?.has<ParadigmComponent>() == true) {
            listOf(com.wingedsheep.sdk.scripting.Paradigm.recastAbility)
        } else {
            emptyList()
        }

    /**
     * The Ring emblem's cumulative triggered abilities (CR 701.54c) for [entityId] when it is a
     * player's Ring-bearer. "Is your Ring-bearer" requires the creature to be under that owner's
     * control (CR 701.54e), so a Ring-bearer that changed controllers contributes nothing. The
     * subset of abilities is gated by the owner's tempt count (see [TheRingAbilities]).
     */
    private fun getRingBearerAbilities(entityId: EntityId, state: GameState): List<TriggeredAbility> {
        val bearer = state.getEntity(entityId)?.get<RingBearerComponent>() ?: return emptyList()
        // CR 701.54e: read the *projected* controller — a Ring-bearer stolen by a control-changing
        // effect is no longer "your Ring-bearer," so it stops contributing the emblem's abilities.
        if (state.projectedState.getController(entityId) != bearer.ownerId) return emptyList()
        val temptCount = state.getEntity(bearer.ownerId)?.get<TheRingComponent>()?.temptCount ?: return emptyList()
        return TheRingAbilities.abilitiesFor(temptCount)
    }

    /**
     * The triggered abilities resolved effects gave [entityId] that are still live, less those lost
     * to a "loses all abilities" effect at [strippedAt] ([GrantDurationGate.triggeredGrantLive]).
     * [ownText] changes only those that are really its own ([GrantedTriggeredAbility.abilityWith]).
     */
    private fun getResolvedGrants(
        entityId: EntityId,
        state: GameState,
        strippedAt: Long?,
        ownText: TextReplacer?,
    ): List<TriggeredAbility> =
        if (state.grantedTriggeredAbilities.isEmpty()) emptyList() else buildList {
            for (grant in state.grantedTriggeredAbilities) {
                if (grant.entityId == entityId && GrantDurationGate.triggeredGrantLive(state, grant, strippedAt)) {
                    add(grant.abilityWith(ownText))
                }
            }
        }

    /**
     * Static-granted triggered abilities ("other blue creatures you control have '…'") from the
     * pre-computed battlefield providers — see [GroupGrantedTriggers].
     */
    private fun getStaticGrantedFromProviders(
        entityId: EntityId,
        state: GameState,
        grantProviders: List<TriggerIndex.GrantProviderEntry>,
        strippedAt: Long?,
    ): List<TriggeredAbility> = GroupGrantedTriggers.of(state, entityId, grantProviders, predicateEvaluator, strippedAt)

    /**
     * The permanents whose `GrantTriggeredAbility` static granted the triggered ability [abilityId]
     * to [entityId], in attachment (reverse-index) order — empty when [abilityId] is one of
     * [entityId]'s own printed abilities. Populates
     * [com.wingedsheep.engine.handlers.EffectContext.granterId] so a granted ability can reference
     * its granter (CR 201.5a) — e.g. Dire Blunderbuss's "sacrifice an artifact other than Dire
     * Blunderbuss". Only inspects the entity's own attachments (the Equipment/Aura grant case) via
     * the maintained [AttachmentsComponent] reverse index, so it is O(1) for the un-attached
     * majority and never scans the whole battlefield.
     *
     * Returns a *list* rather than a single id so two identical granters attached to the same
     * creature (two copies of the same Equipment, granting the same `abilityId`) can be told apart:
     * the caller matches the N fired triggers 1:1 onto these N granters instead of collapsing them
     * onto whichever attachment happens to come first.
     */
    fun resolveGranterIds(state: GameState, entityId: EntityId, abilityId: AbilityId): List<EntityId> {
        val attachments = state.getEntity(entityId)?.get<AttachmentsComponent>()?.attachedIds ?: return emptyList()
        val granters = mutableListOf<EntityId>()
        for (attachmentId in attachments) {
            val container = state.getEntity(attachmentId) ?: continue
            if (container.has<FaceDownComponent>()) continue
            val cardDefId = container.get<CardComponent>()?.cardDefinitionId ?: continue
            val cardDef = cardRegistry.getCard(cardDefId) ?: continue
            val classLevel = container.get<ClassLevelComponent>()?.currentLevel
            for (ability in cardDef.script.effectiveStaticAbilities(classLevel)) {
                val grant = when (ability) {
                    is GrantTriggeredAbility -> ability
                    is ConditionalStaticAbility -> ability.ability as? GrantTriggeredAbility
                    else -> null
                } ?: continue
                if (grant.filter.scope !is Scope.AttachedTo) continue
                if (grant.ability.id == abilityId) {
                    granters.add(attachmentId)
                    break
                }
            }
        }
        return granters
    }

    private fun getAttachedGrantedTriggeredAbilities(
        entityId: EntityId,
        state: GameState,
        statics: BattlefieldStaticsIndex
    ): List<TriggeredAbility> =
        AttachmentGrantedTriggers.of(state, entityId, statics.attachmentsOn(entityId), cardRegistry, conditionEvaluator)

    /**
     * Triggered abilities a permanent grants to *itself* through a [Scope.Self]
     * [GrantTriggeredAbility] static ability on its own definition — i.e. "this creature has
     * '<triggered ability>'". When the grant is wrapped in a [ConditionalStaticAbility]
     * ("… as long as <condition>"), the ability is contributed only while the gating condition
     * holds, evaluated with this permanent as the source. Fire Nation Cadets uses this to carry
     * [firebendingAttackTrigger] only while a Lesson card is in its controller's graveyard.
     *
     * Unlike [getStaticGrantedFromProviders] (battlefield-scoped lord/sliver grants) and
     * [getAttachedGrantedTriggeredAbilities] (Aura/Equipment grants), this reads the source's own
     * static abilities and toggles with the condition each time triggers are computed, so the grant
     * appears and disappears live as the condition changes.
     */
    private fun getSelfGrantedTriggeredAbilities(
        entityId: EntityId,
        state: GameState,
        ownText: TextReplacer?,
    ): List<TriggeredAbility> {
        val container = state.getEntity(entityId) ?: return emptyList()
        if (container.has<FaceDownComponent>()) return emptyList()
        val card = container.get<CardComponent>() ?: return emptyList()
        val cardDef = cardRegistry.getCard(card.cardDefinitionId) ?: return emptyList()
        val classLevel = container.get<ClassLevelComponent>()?.currentLevel
        val staticAbilities = cardDef.script.effectiveStaticAbilities(classLevel).applyTextReplacement(ownText)
        if (staticAbilities.isEmpty()) return emptyList()

        val result = mutableListOf<TriggeredAbility>()
        for (ability in staticAbilities) {
            when (ability) {
                is GrantTriggeredAbility ->
                    if (ability.filter.scope is Scope.Self) result.add(ability.ability)

                // Conditional grants are read by ConditionalSelfGrants below: live here, and frozen
                // onto the exit snapshot for a permanent that has left (CR 603.10a).
                is ConditionalStaticAbility -> {}

                // "This permanent has all activated and triggered abilities of the last chosen card
                // exiled with it" (Koh, the Face Stealer): the chosen card's triggered abilities fire
                // from this permanent, so it gains e.g. the chosen creature's attack/ETB/dies triggers.
                is com.wingedsheep.sdk.scripting.HasAbilitiesOfChosenLinkedExiledCard ->
                    if (ability.grantTriggered) {
                        result.addAll(
                            com.wingedsheep.engine.legalactions.utils.chosenLinkedExiledTriggeredAbilities(
                                state, entityId, cardRegistry
                            )
                        )
                    }

                else -> {}
            }
        }
        result += ConditionalSelfGrants.active(state, entityId, cardRegistry, conditionEvaluator, ownText)
        return result
    }

    /**
     * The departed permanent's own triggered abilities, plus the grants frozen on its exit snapshot
     * ([LookBackGrants]) — its conditional self-grants and the triggered abilities its Auras,
     * Equipment and lords granted it — the ability set a dies / leaves-the-battlefield trigger looks back to
     * (CR 603.10a). The live read can't supply those: the permanent is gone and has no controller to
     * evaluate a condition against, and its attachments may have left or changed by now.
     *
     * A permanent that left with no abilities of its own ([EntitySnapshot.abilitiesStrippedAt]), or
     * face down, still has the ones it gained after the effect that took them (CR 613.7).
     */
    fun getDepartedTriggeredAbilities(
        event: com.wingedsheep.engine.core.ZoneChangeEvent,
        cardDefinitionId: String,
        state: GameState,
        statics: BattlefieldStaticsIndex,
    ): List<TriggeredAbility> {
        val lastKnown = event.lastKnown
        // Being face down takes the printed abilities, never a gained one, whenever it was gained.
        val strippedAt = lastKnown?.abilitiesStrippedAt ?: Long.MIN_VALUE.takeIf { lastKnown?.wasFaceDown == true }
        if (lastKnown != null && strippedAt != null) {
            return lastKnown.copyTriggeredAbilities + lastKnown.stickerTriggers +
                getResolvedGrants(event.entityId, state, strippedAt, lastKnown.textChanges) +
                (lastKnown.lookBackGrants?.groupGrantedTriggers
                    ?: getStaticGrantedFromProviders(event.entityId, state, statics.triggerGrantProviders, strippedAt)) +
                lastKnown.lookBackGrants?.attachmentGrantedTriggers.orEmpty()
        }
        val currentCopyAbilityIds = state.getEntity(event.entityId)?.get<CardComponent>()
            ?.copyTriggeredAbilities.orEmpty().mapTo(HashSet()) { it.id }
        val live = getTriggeredAbilities(
            event.entityId, cardDefinitionId, state, statics, event.lastKnown?.textChanges,
            // A snapshot is the look-back: an attachment still on the battlefield now may not
            // have been there as the permanent left, and one that left with it is gone.
            // This is the object that left; the state of whatever came back under its id says nothing.
            ownAbilities = true,
            stickerGrants = event.lastKnown?.stickerTriggers,
            attachmentGrants = event.lastKnown?.let { it.lookBackGrants?.attachmentGrantedTriggers.orEmpty() },
            // The lord grants it had as it left, not those of whatever is on the battlefield now:
            // a granter dying alongside it still granted them (CR 603.10a).
            groupGrants = event.lastKnown?.lookBackGrants?.groupGrantedTriggers,
        ).filterNot { it.id in currentCopyAbilityIds } + event.lastKnown?.copyTriggeredAbilities.orEmpty() +
            // A blitzed permanent's draw trigger, looked back to off the snapshot (CR 603.10a).
            listOfNotNull(com.wingedsheep.sdk.scripting.Blitz.diesDrawAbility.takeIf { event.lastKnown?.wasBlitzed == true }) +
            // The keyword is a permanent's only while it is one, so the live read above can't have had it.
            if (event.entityId !in state.getBattlefield() &&
                com.wingedsheep.sdk.core.Keyword.FABRICATE.name in event.lastKnown?.keywords.orEmpty()
            ) printedFabricateAbilities(cardDefinitionId) else emptyList()
        val frozenIds = event.lastKnown?.lookBackGrants?.conditionalSelfGrantIds ?: return live
        val liveIds = live.mapTo(HashSet()) { it.id }
        return live + ConditionalSelfGrants.byIds(cardDefinitionId, frozenIds, cardRegistry, event.lastKnown?.textChanges)
            .filter { it.id !in liveIds }
    }

    /**
     * Generate ward triggered abilities for an entity.
     *
     * Checks two sources:
     * 1. Intrinsic ward — normally from the card's keywordAbilities (KeywordAbility.Ward), but for
     *    a *face-down* permanent from its [FaceDownModeComponent] instead: CR 708.2 says a
     *    face-down permanent has no characteristics beyond those listed by the rules that made it
     *    face down, so the printed card's ward is suppressed, and disguise (CR 702.168a) / cloak
     *    (CR 701.58a) contribute ward {2} of their own.
     * 2. Ward granted by GrantWard static abilities on other permanents or on an emblem — these are external
     *    continuous effects rather than characteristics of the object, so they keep applying to a
     *    face-down permanent.
     *
     * A "loses all abilities" effect takes the intrinsic ward whenever it came, and a gained or granted
     * one when it came later than that grant (CR 613.7).
     *
     * Each found ward produces a TriggeredAbility that fires on BecomesTargetEvent
     * by an opponent, with a WardCounterEffect for the appropriate cost.
     *
     * [ownText] changes the words of the intrinsic ward; a granted one reads as its granter does (CR 612.3).
     */
    internal fun getWardTriggeredAbilities(
        entityId: EntityId,
        cardDefinitionId: String,
        state: GameState,
        statics: BattlefieldStaticsIndex = BattlefieldStaticsIndex.build(state, cardRegistry, predicateEvaluator = predicateEvaluator),
        ownText: TextReplacer? = TextChanges.of(state, entityId),
    ): List<TriggeredAbility> {
        val result = mutableListOf<TriggeredAbility>()

        val targetContainer = state.getEntity(entityId) ?: return result
        if (!targetContainer.has<CardComponent>()) return result
        val projected = state.projectedState

        // Check suppression before generating any ward triggers — suppresses both intrinsic
        // and granted ward (Nowhere to Run: "Ward abilities of those creatures don't trigger.")
        if (isWardSuppressed(entityId, state, projected, statics)) return result

        // 1. Intrinsic ward — from the face-down characteristic-defining effect while face down,
        // from the card definition otherwise.
        if (projected.hasLostAllAbilities(entityId)) {
            // None of its own left.
        } else if (targetContainer.hasHiddenText) {
            targetContainer.get<FaceDownModeComponent>()?.mode?.faceDownWard?.let {
                result.add(createWardTriggeredAbility(it, "facedown"))
            }
        } else {
            targetContainer.get<CardComponent>()!!.copyWardCosts.forEachIndexed { index, cost ->
                result.add(createWardTriggeredAbility(cost, "copy_$index").withText(ownText))
            }
            val cardDef = cardRegistry.getCard(cardDefinitionId)
            if (cardDef != null) {
                for (ka in cardDef.keywordAbilities) {
                    if (ka is KeywordAbility.Ward) {
                        result.add(createWardTriggeredAbility(ka.cost, "intrinsic").withText(ownText))
                    }
                }
                // "This creature has ward {N} [as long as <condition>]" — a Scope.Self GrantWard on
                // its own definition (The Tarrasque, Yuna). The layer system already projects the
                // WARD keyword through the grant; the trigger has to be built here too, with the
                // condition read the same way the projection reads it (this permanent as source).
                val classLevel = targetContainer.get<ClassLevelComponent>()?.currentLevel
                cardDef.script.effectiveStaticAbilities(classLevel).applyTextReplacement(ownText).forEachIndexed { index, ability ->
                    val ward = when (ability) {
                        is GrantWard -> ability
                        is ConditionalStaticAbility -> (ability.ability as? GrantWard)?.takeIf {
                            val controllerId = projected.getController(entityId)
                            controllerId != null && conditionEvaluator.evaluate(
                                state, ability.condition, EffectContext(sourceId = entityId, controllerId = controllerId)
                            )
                        }
                        else -> null
                    }
                    if (ward != null && ward.filter.scope is Scope.Self) {
                        result.add(createWardTriggeredAbility(ward.cost, "self_$index"))
                    }
                }
            }
        }

        // 1b. Ward this permanent gained from a resolved effect — "until end of turn, this land
        // becomes a 7/7 blue Giant creature with ward {3}" (Hall of Storm Giants) composes the
        // animation with a Scope.Self GrantWard handed over by GrantStaticAbilityEffect. The layer
        // system already projects the WARD keyword through that record, so the trigger needs the
        // projected keyword too.
        if (projected.liveStaticGrants.isNotEmpty() && projected.hasKeyword(entityId, Keyword.WARD)) {
            projected.liveStaticGrants.forEach { grant ->
                if (grant.entityId != entityId || grant.layerTimestamp == null) return@forEach
                val ward = grant.ability as? GrantWard ?: return@forEach
                if (ward.filter.scope !is Scope.Self) return@forEach
                result.add(createWardTriggeredAbility(ward.cost, "gained_${grant.layerTimestamp}"))
            }
        }

        // 2. Ward granted by battlefield-scoped GrantWard static abilities. The grants themselves
        // were collected in one battlefield walk (see BattlefieldStaticsIndex); all that is left
        // per entity is matching it against each grant's filter.
        for (provider in statics.wardGrantProviders) {
            val ability = provider.grant
            val permanentId = provider.sourceId
            val sourceControllerId = provider.sourceControllerId

            if (!predicateEvaluator.matchesStaticGroup(state, projected, permanentId, entityId, ability.filter, sourceControllerId)) continue
            if (projected.abilityGrantFromLost(entityId, permanentId, isManaAbility = false, provider.gainedAt)) continue

            result.add(createWardTriggeredAbility(ability.cost, "granted_${permanentId.value}"))
        }

        // 3. Ward granted by attach-scoped GrantWard static abilities (Auras/Equipment)
        for (permanentId in statics.attachmentsOn(entityId)) {
            val container = state.getEntity(permanentId) ?: continue

            val card = container.get<CardComponent>() ?: continue
            if (container.has<FaceDownComponent>() || projected.hasLostAllAbilities(permanentId)) continue
            if (projected.abilityGrantFromLost(entityId, permanentId, isManaAbility = false)) continue

            val sourceDef = cardRegistry.getCard(card.cardDefinitionId) ?: continue
            val classLevel = container.get<ClassLevelComponent>()?.currentLevel
            val allStaticAbilities = sourceDef.script.effectiveStaticAbilities(classLevel).withTextChangesOf(state, permanentId)

            for (ability in allStaticAbilities) {
                val ward = when (ability) {
                    is GrantWard -> if (ability.filter.scope is Scope.AttachedTo) ability else continue
                    is ConditionalStaticAbility -> {
                        val conditionalWard = ability.ability as? GrantWard ?: continue
                        if (conditionalWard.filter.scope !is Scope.AttachedTo) continue
                        val controllerId = state.projectedState.getController(permanentId) ?: continue
                        val context = EffectContext(
                            sourceId = permanentId,
                            controllerId = controllerId,
                        )
                        if (conditionEvaluator.evaluate(state, ability.condition, context)) conditionalWard else continue
                    }
                    else -> continue
                }
                result.add(createWardTriggeredAbility(ward.cost, "attached_${permanentId.value}"))
            }
        }

        return result
    }

    private fun TriggeredAbility.withText(text: TextReplacer?): TriggeredAbility =
        if (text == null) this else applyTextReplacement(text)

    /**
     * Triggered abilities contributed by *unlocked* faces of a Room permanent (CR 709.5).
     *
     * Locked halves are suppressed: their script's triggered abilities don't appear in the
     * permanent's effective ability set. As soon as a face is unlocked (via cast-time ETB
     * or the unlock special action), that face's abilities become active.
     *
     * Excludes "When you unlock this door" abilities ([EventPattern.DoorUnlockedEvent] triggers):
     * those are detected separately by [com.wingedsheep.engine.event.TriggerDetector.detectDoorUnlockedTriggers]
     * because the matcher is face-aware (only the unlocked face's "when you unlock this door"
     * fires, not other already-unlocked faces').
     */
    private fun getRoomFaceTriggeredAbilities(
        entityId: EntityId,
        cardDef: com.wingedsheep.sdk.model.CardDefinition?,
        state: GameState
    ): List<TriggeredAbility> {
        if (cardDef == null) return emptyList()
        val room = state.getEntity(entityId)?.get<RoomComponent>() ?: return emptyList()
        if (room.unlocked.isEmpty()) return emptyList()
        val result = mutableListOf<TriggeredAbility>()
        for (face in cardDef.cardFaces) {
            val faceId = com.wingedsheep.engine.state.components.identity.RoomFaceId(face.name)
            if (faceId !in room.unlocked) continue
            for (ability in face.script.effectiveTriggeredAbilities(null)) {
                if (ability.trigger is EventPattern.DoorUnlockedEvent) continue
                result.add(ability)
            }
        }
        return result
    }

    /**
     * Flanking (CR 702.25a) as a keyword-derived triggered ability. Any creature that has
     * [Keyword.FLANKING] — intrinsically printed or granted — gets the synthesized
     * [com.wingedsheep.sdk.scripting.Flanking.blockedByNonFlankerTrigger], the same way ward and
     * suspend abilities are derived rather than authored per card. The projected keyword check
     * respects "loses all abilities" (the keyword is stripped in projection) and any effect that
     * grants flanking. The trigger's own "becomes blocked by a creature without flanking" filter
     * excludes flanking blockers. Each instance, printed or granted, triggers separately (CR 702.25b).
     */
    private fun getFlankingTriggeredAbilities(
        entityId: EntityId,
        cardDefinitionId: String,
        state: GameState,
        ownAbilities: Boolean
    ): List<TriggeredAbility> {
        val keyword = com.wingedsheep.sdk.core.Keyword.FLANKING
        val projected = state.projectedState
        if (!projected.hasKeyword(entityId, keyword)) return emptyList()
        val printed = if (ownAbilities && cardRegistry.getCard(cardDefinitionId)?.keywords?.contains(keyword) == true) 1 else 0
        val grants = projected.keywordGrantCount(entityId, keyword.name)
        val trigger = com.wingedsheep.sdk.scripting.Flanking.blockedByNonFlankerTrigger
        return List(maxOf(printed + grants, 1)) { index ->
            if (index == 0) trigger else trigger.copy(id = com.wingedsheep.sdk.scripting.AbilityId("flanking-$index"))
        }
    }

    /**
     * Vanishing N (CR 702.63) as two keyword-derived triggered abilities: the upkeep countdown
     * and the last-time-counter sacrifice (both CR 702.63a). A vanishing card prints one keyword
     * line and a reminder, never these two abilities, so the engine supplies them — the same shape
     * as flanking, ward and the Siege defeat trigger.
     *
     * Keyed on the *projected* keyword, which buys three things at once: a token created "with
     * vanishing 3" and a creature that *gains* vanishing both count down, and a permanent that has
     * lost all abilities stops counting down (the keyword is stripped in projection) — matching
     * CR 702.63a, where all three vanishing abilities are abilities of the permanent.
     *
     * **One countdown and one sacrifice per instance** (CR 702.63c, "each works separately"): the
     * printed instances (unless the object has lost its own abilities), plus one per continuous
     * effect that granted bare vanishing (projection tallies them — a Maelstrom Djinn turned face
     * up twice has two), and at least one while the projected keyword is there at all.
     *
     * The N-carrying half — "enters with N time counters" — is not here: it is a replacement
     * effect applied at entry from the printed [com.wingedsheep.sdk.scripting.KeywordAbility.Numeric],
     * see `EntersWithReplacements`.
     */
    private fun getVanishingTriggeredAbilities(
        entityId: EntityId,
        cardDefinitionId: String,
        state: GameState,
        ownAbilities: Boolean,
    ): List<TriggeredAbility> =
        (0 until keywordInstances(Keyword.VANISHING, entityId, cardDefinitionId, state, ownAbilities, Vanishing::printedInstances))
            .flatMap { listOf(Vanishing.upkeepCountdown(it), Vanishing.lastCounterSacrifice(it)) }

    /** Fading N (CR 702.32a): the upkeep countdown, once per instance, found the same way as vanishing's. */
    private fun getFadingTriggeredAbilities(
        entityId: EntityId,
        cardDefinitionId: String,
        state: GameState,
        ownAbilities: Boolean,
    ): List<TriggeredAbility> =
        (0 until keywordInstances(Keyword.FADING, entityId, cardDefinitionId, state, ownAbilities, Fading::printedInstances))
            .map { Fading.upkeepCountdown(it) }

    /** How many times the permanent has [keyword]: none unless it is projected, else printed plus granted. */
    private fun keywordInstances(
        keyword: Keyword,
        entityId: EntityId,
        cardDefinitionId: String,
        state: GameState,
        ownAbilities: Boolean,
        printedInstances: (com.wingedsheep.sdk.model.CardDefinition) -> Int,
    ): Int {
        val projected = state.projectedState
        if (!projected.hasKeyword(entityId, keyword)) return 0
        val printed = if (!ownAbilities) 0 else cardRegistry.getCard(cardDefinitionId)?.let(printedInstances) ?: 0
        return maxOf(printed + projected.keywordGrantCount(entityId, keyword.name), 1)
    }

    /**
     * Fabricate N (CR 702.123) as the keyword-derived enters-the-battlefield ability it is. A
     * fabricate card prints one keyword line and a reminder, never the ability itself, so the
     * engine supplies it — the same shape as vanishing, flanking, ward and the Siege defeat
     * trigger. See [com.wingedsheep.sdk.scripting.Fabricate] for the modal shape and why CR
     * 702.123a's "you may … if you don't …" is modeled as the reminder line's choose-one.
     *
     * **Two sources, deliberately.** The *gate* is the projected keyword, so a permanent that has
     * lost all abilities has no fabricate trigger; the *parameter* is the printed
     * [KeywordAbility.Numeric], because a projected keyword set carries no N. Nothing in the corpus
     * grants fabricate to a permanent that doesn't print it, so the two never disagree.
     *
     * **One trigger per printed instance**, not one per summed N — CR 702.123b: *"If a permanent
     * has multiple instances of fabricate, each triggers separately."*
     */
    private fun getFabricateTriggeredAbilities(
        entityId: EntityId,
        cardDefinitionId: String,
        state: GameState,
    ): List<TriggeredAbility> {
        if (!state.projectedState.hasKeyword(entityId, com.wingedsheep.sdk.core.Keyword.FABRICATE)) {
            return emptyList()
        }
        return printedFabricateAbilities(cardDefinitionId)
    }

    private fun printedFabricateAbilities(cardDefinitionId: String): List<TriggeredAbility> {
        val cardDef = cardRegistry.getCard(cardDefinitionId) ?: return emptyList()
        return com.wingedsheep.sdk.scripting.Fabricate.printedCounts(cardDef)
            .mapIndexed { instance, n ->
                com.wingedsheep.sdk.scripting.Fabricate.etbChoice(n, instance)
            }
    }

    /**
     * Renown N (CR 702.112) as the keyword-derived triggered ability it is. A renown card prints
     * one keyword line and a reminder, never the ability itself, so the engine supplies it — the
     * same shape as fabricate, vanishing, flanking, ward and the Siege defeat trigger. See
     * [com.wingedsheep.sdk.scripting.Renown] for why "if it isn't renowned" is an intervening-`if`
     * rather than a check inside the effect.
     *
     * **Printed and granted, derived apart**:
     * - **Printed**: gated on the projected *bare* `RENOWN` keyword (so a creature that has lost
     *   all abilities has no printed renown trigger), N from the printed [KeywordAbility.Numeric].
     * - **Granted**: each projected `RENOWN_<n>` (Aragorn, Hornburg Hero) carries its own N and
     *   needs no printed source. Projection keeps distinct Ns apart and tallies identical grants
     *   ([com.wingedsheep.engine.mechanics.layers.ProjectedState.grantedKeywordInstances]), so
     *   two "have renown 1" grants derive two triggers — never one fused renown 2.
     *
     * **One trigger per instance**, not one per summed N — CR 702.112c: *"If a creature has
     * multiple instances of renown, each triggers separately."* The first to resolve makes the
     * creature renowned and the rest find their intervening-`if` false.
     */
    private fun getRenownTriggeredAbilities(
        entityId: EntityId,
        cardDefinitionId: String,
        state: GameState,
    ): List<TriggeredAbility> {
        val projected = state.projectedState
        val keywords = projected.getKeywords(entityId)
        if (keywords.isEmpty()) return emptyList()
        val printed = if (com.wingedsheep.sdk.core.Keyword.RENOWN.name in keywords) {
            cardRegistry.getCard(cardDefinitionId)
                ?.let(com.wingedsheep.sdk.scripting.Renown::printedCounts)
                .orEmpty()
                .mapIndexed { instance, n -> com.wingedsheep.sdk.scripting.Renown.combatDamageTrigger(n, instance) }
        } else {
            emptyList()
        }
        if (keywords.none { com.wingedsheep.sdk.scripting.Renown.grantedN(it) != null }) return printed
        // Sorted so the granted instances' ability ids are stable across projections.
        val grantedNs = keywords.mapNotNull { com.wingedsheep.sdk.scripting.Renown.grantedN(it)?.let { n -> it to n } }
            .sortedBy { it.second }
            .flatMap { (keyword, n) -> List(projected.grantedKeywordInstances(entityId, keyword)) { n } }
        return printed + grantedNs.mapIndexed { instance, n ->
            com.wingedsheep.sdk.scripting.Renown.combatDamageTrigger(n, instance, granted = true)
        }
    }

    /**
     * Bushido N (CR 702.45) as the keyword-derived triggered ability it is — the shape of
     * [getRenownTriggeredAbilities], except that granted bushido sums into one trigger. See
     * [com.wingedsheep.sdk.scripting.Bushido].
     *
     * - **Printed**: gated on the projected bare `BUSHIDO` keyword (stripped by "loses all
     *   abilities"), one trigger per printed instance (CR 702.45b), N from the printed
     *   [KeywordAbility.Numeric].
     * - **Granted**: a projected `BUSHIDO_<n>` carries its own N, so it needs no printed source;
     *   projection sums repeated grants into one string, so this adds a single trigger for the
     *   total.
     */
    private fun getBushidoTriggeredAbilities(
        entityId: EntityId,
        cardDefinitionId: String,
        state: GameState,
    ): List<TriggeredAbility> = getNumericKeywordTriggeredAbilities(
        entityId, cardDefinitionId, state, com.wingedsheep.sdk.core.Keyword.BUSHIDO,
        printedCounts = com.wingedsheep.sdk.scripting.Bushido::printedCounts,
        trigger = com.wingedsheep.sdk.scripting.Bushido::trigger,
        count = com.wingedsheep.sdk.scripting.values.DynamicAmount::Fixed,
    )

    /**
     * Rampage N (CR 702.23) — the same printed + granted derivation as bushido. See
     * [com.wingedsheep.sdk.scripting.Rampage].
     */
    private fun getRampageTriggeredAbilities(
        entityId: EntityId,
        cardDefinitionId: String,
        state: GameState,
    ): List<TriggeredAbility> = getNumericKeywordTriggeredAbilities(
        entityId, cardDefinitionId, state, com.wingedsheep.sdk.core.Keyword.RAMPAGE,
        printedCounts = com.wingedsheep.sdk.scripting.Rampage::printedCounts,
        trigger = com.wingedsheep.sdk.scripting.Rampage::trigger,
        count = { it },
    )

    /**
     * Afflict N (CR 702.130) — the same printed derivation as bushido: one "becomes blocked,
     * defending player loses N life" trigger per printed instance (CR 702.130b) while the projected
     * bare `AFFLICT` keyword survives. See [com.wingedsheep.sdk.scripting.Afflict].
     */
    private fun getAfflictTriggeredAbilities(
        entityId: EntityId,
        cardDefinitionId: String,
        state: GameState,
    ): List<TriggeredAbility> = getNumericKeywordTriggeredAbilities(
        entityId, cardDefinitionId, state, com.wingedsheep.sdk.core.Keyword.AFFLICT,
        printedCounts = com.wingedsheep.sdk.scripting.Afflict::printedCounts,
        trigger = com.wingedsheep.sdk.scripting.Afflict::trigger,
        count = { it },
    )

    /**
     * The shared shape of a numeric keyword whose triggered ability the engine derives (bushido,
     * rampage, afflict): one trigger per printed instance while the projected bare [keyword] survives, plus
     * one for the summed N of every projected granted `<KEYWORD>_<n>`.
     */
    private inline fun <N> getNumericKeywordTriggeredAbilities(
        entityId: EntityId,
        cardDefinitionId: String,
        state: GameState,
        keyword: com.wingedsheep.sdk.core.Keyword,
        printedCounts: (com.wingedsheep.sdk.model.CardDefinition) -> List<N>,
        trigger: (n: N, instance: Int, granted: Boolean) -> TriggeredAbility,
        count: (Int) -> N,
    ): List<TriggeredAbility> {
        val keywords = state.projectedState.getKeywords(entityId)
        if (keywords.isEmpty()) return emptyList()
        val name = keyword.name
        val printed = if (name in keywords) {
            cardRegistry.getCard(cardDefinitionId)
                ?.let(printedCounts)
                .orEmpty()
                .mapIndexed { instance, n -> trigger(n, instance, false) }
        } else {
            emptyList()
        }
        val prefix = "${name}_"
        val grantedN = keywords.sumOf { if (it.startsWith(prefix)) it.removePrefix(prefix).toIntOrNull() ?: 0 else 0 }
        return if (grantedN > 0) printed + trigger(count(grantedN), 0, true) else printed
    }

    /**
     * Exalted (CR 702.83) as the keyword-derived triggered ability it is — see
     * [com.wingedsheep.sdk.scripting.Exalted]. Gated on the projected keyword; the instance count
     * is the printed keyword (unless all abilities are lost), plus one per exalted counter, plus one
     * per static grant (projection tallies them — two Sublime Archangels give each other creature
     * two instances), and at least one while the projected keyword is there at all.
     */
    private fun getExaltedTriggeredAbilities(
        entityId: EntityId,
        cardDefinitionId: String,
        state: GameState,
        ownAbilities: Boolean,
    ): List<TriggeredAbility> {
        val projected = state.projectedState
        if (!projected.hasKeyword(entityId, com.wingedsheep.sdk.core.Keyword.EXALTED)) return emptyList()
        val counters = state.getEntity(entityId)
            ?.get<com.wingedsheep.engine.state.components.battlefield.CountersComponent>()
            ?.getCount(com.wingedsheep.sdk.core.CounterType.EXALTED) ?: 0
        val printed = if (ownAbilities &&
            cardRegistry.getCard(cardDefinitionId)?.keywords?.contains(com.wingedsheep.sdk.core.Keyword.EXALTED) == true
        ) 1 else 0
        val granted = projected.keywordGrantCount(entityId, com.wingedsheep.sdk.core.Keyword.EXALTED.name)
        val instances = maxOf(printed + counters + granted, 1)
        return List(instances) { com.wingedsheep.sdk.scripting.Exalted.trigger(it) }
    }

    /**
     * Myriad (CR 702.116) as the keyword-derived triggered ability it is — see
     * [com.wingedsheep.sdk.scripting.Myriad]. Gated on the projected keyword; one trigger per
     * printed instance (CR 702.116b) unless all abilities are lost, and exactly one when the
     * keyword is present only through a static grant.
     */
    private fun getMyriadTriggeredAbilities(
        entityId: EntityId,
        cardDefinitionId: String,
        state: GameState,
        ownAbilities: Boolean,
    ): List<TriggeredAbility> {
        val projected = state.projectedState
        if (!projected.hasKeyword(entityId, com.wingedsheep.sdk.core.Keyword.MYRIAD)) return emptyList()
        val printed = if (!ownAbilities) 0 else
            cardRegistry.getCard(cardDefinitionId)?.let { com.wingedsheep.sdk.scripting.Myriad.printedCount(it) } ?: 0
        return List(maxOf(printed, 1)) { com.wingedsheep.sdk.scripting.Myriad.trigger(it) }
    }

    /**
     * Ingest (CR 702.115) as the keyword-derived triggered ability it is — see
     * [com.wingedsheep.sdk.scripting.Ingest]. The same shape as myriad: gated on the projected
     * keyword; one trigger per printed instance (CR 702.115b) unless all abilities are lost, and
     * exactly one when the keyword is present only through a static grant.
     */
    private fun getIngestTriggeredAbilities(
        entityId: EntityId,
        cardDefinitionId: String,
        state: GameState,
        ownAbilities: Boolean,
    ): List<TriggeredAbility> {
        val projected = state.projectedState
        if (!projected.hasKeyword(entityId, com.wingedsheep.sdk.core.Keyword.INGEST)) return emptyList()
        val printed = if (!ownAbilities) 0 else
            cardRegistry.getCard(cardDefinitionId)?.let { com.wingedsheep.sdk.scripting.Ingest.printedCount(it) } ?: 0
        return List(maxOf(printed, 1)) { com.wingedsheep.sdk.scripting.Ingest.trigger(it) }
    }

    private fun createWardTriggeredAbility(cost: WardCost, source: String): TriggeredAbility {
        return TriggeredAbility(
            id = AbilityId("ward_$source"),
            trigger = EventPattern.BecomesTargetEvent(byOpponent = true),
            binding = TriggerBinding.SELF,
            effect = WardCounterEffect(cost)
        )
    }

    /**
     * Returns true if any permanent on the battlefield suppresses ward triggers for [entityId]
     * (e.g. Nowhere to Run). The [GroupFilter] stored on [SuppressesWardForGroupComponent] is
     * evaluated with the suppressor's controller as the "you" context — for a filter like
     * `AllCreaturesOpponentsControl` that already restricts matches to creatures the
     * suppressor's opponents control, so no additional opponent check is needed here.
     */
    private fun isWardSuppressed(
        entityId: EntityId,
        state: GameState,
        projected: com.wingedsheep.engine.mechanics.layers.ProjectedState,
        statics: BattlefieldStaticsIndex
    ): Boolean {
        return statics.wardSuppressors.any { suppressor ->
            val suppressorId = suppressor.sourceId
            suppressor.filters.any { group ->
                predicateEvaluator.matchesStaticGroup(state, projected, suppressorId, entityId, group, suppressor.sourceControllerId)
            }
        }
    }

    private companion object {
        /**
         * The keywords whose triggered ability is synthesized here. A projected keyword string is one
         * of these names, or one followed by a number for a granted `BUSHIDO_<n>` kind.
         */
        val TRIGGERED_KEYWORDS = listOf(
            Keyword.FLANKING, Keyword.VANISHING, Keyword.FADING, Keyword.FABRICATE, Keyword.RENOWN, Keyword.BUSHIDO,
            Keyword.RAMPAGE, Keyword.AFFLICT, Keyword.EXALTED, Keyword.MYRIAD, Keyword.INGEST,
        ).map { it.name }
    }
}
