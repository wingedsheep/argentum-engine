package com.wingedsheep.engine.event

import com.wingedsheep.engine.core.AbilityActivatedEvent
import com.wingedsheep.engine.core.AbilityTriggeredEvent
import com.wingedsheep.engine.core.AttackersDeclaredEvent
import com.wingedsheep.engine.core.BecomesTargetEvent
import com.wingedsheep.engine.core.BlockersDeclaredEvent
import com.wingedsheep.engine.core.CardCycledEvent
import com.wingedsheep.engine.core.CardsDiscardedEvent
import com.wingedsheep.engine.core.GiftGivenEvent
import com.wingedsheep.engine.core.CardRevealedFromDrawEvent
import com.wingedsheep.engine.core.CardsDrawnEvent
import com.wingedsheep.engine.core.CountersAddedEvent
import com.wingedsheep.engine.core.CrewOrSaddleContributionEvent
import com.wingedsheep.engine.core.ControlChangedEvent
import com.wingedsheep.engine.core.DamageDealtEvent
import com.wingedsheep.engine.core.LifeChangeReason
import com.wingedsheep.engine.core.LifeChangedEvent
import com.wingedsheep.engine.core.PermanentsSacrificedEvent
import com.wingedsheep.engine.core.SpellCastEvent
import com.wingedsheep.engine.core.TappedEvent
import com.wingedsheep.engine.core.TurnFaceUpEvent
import com.wingedsheep.engine.core.UntappedEvent
import com.wingedsheep.engine.core.ZoneChangeEvent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.EventPattern as SdkGameEvent
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.TriggerBinding
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.engine.core.GameEvent as EngineGameEvent

/**
 * Categories of engine events that triggered abilities respond to.
 *
 * Used to bucket battlefield entities by which engine event types their triggers care about,
 * reducing trigger detection from O(N*M) (all permanents * all events) to O(K*M) where K
 * is typically much smaller than N (only entities with relevant triggers).
 */
enum class TriggerCategory {
    ZONE_CHANGE,
    DRAW,
    CARD_REVEALED,
    ATTACKERS_DECLARED,
    BLOCKERS_DECLARED,
    DAMAGE_RECEIVED,
    DAMAGE_PREVENTED,
    SPELL_CAST,
    SPELL_COPIED,
    SPELL_OR_ABILITY,
    LAND_PLAYED,
    CARD_CYCLED,
    TAPPED,
    UNTAPPED,
    PHASES_IN,
    PHASES_OUT,
    LIFE_GAIN,
    LIFE_LOSS,
    BECOMES_TARGET,
    TURN_FACE_UP,
    MUTATED,
    STEP,
    LIBRARY_TO_GRAVEYARD,
    ANY_TO_GRAVEYARD,
    CARDS_LEFT_GRAVEYARD,
    CARDS_EXILED_BATCH,
    SACRIFICE,
    COMBAT_DAMAGE_BATCH,
    LEAVE_WITHOUT_DYING,
    CREATURES_DIED_BATCH,
    PERMANENTS_ENTERED_BATCH,
    COUNTERS_ADDED,
    COUNTERS_REMOVED,
    GIFT_GIVEN,
    TRANSFORM,
    COMMIT_CRIME,
    CHOOSE_TARGETS,
    DISCARD,
    MILLED,
    RING_TEMPTED,
    VOTING_FINISHED,
    VENTURED,
    DUNGEON_COMPLETED,
    DESIGNATION_TAKEN,
    VARIANT_DECK,
    CLASHED,
    SCRIED,
    SPELL_COUNTERED,
    SURVEILED,
    DILEMMA_FACED,
    PROLIFERATED,
    DISCOVERED,
    EVIDENCE_COLLECTED,
    FORAGED,
    FORETOLD,
    INVESTIGATED,
    CASE_SOLVED,
    DAY_NIGHT_CHANGED,
    EXPLORED,
    CONNIVED,
    FOUGHT,
    EXPLOITED,
    TRAINED,
    KEYWORD_COST_PAID,
    EVOLVED,
    COIN_FLIPPED,
    STICKER_PLACED,
    DIE_ROLLED,
    ENLISTED,
    EXERTED,
    CHAMPIONED,
    YOU_BEND,
    MANIFESTED_DREAD,
    SEARCH_LIBRARY,
    SHUFFLE_LIBRARY,
    BECAME_SADDLED,
    BECAME_CREWED,
    BECAME_RENOWNED,
    BECAME_MONSTROUS,
    CREW_OR_SADDLE_CONTRIBUTION,
    BECOMES_ATTACHED,
    BECOMES_UNATTACHED,
    SAGA_CHAPTER_RESOLVED,
    PLAYER_LOST,
    ROOM_FULLY_UNLOCKED,
    PERMANENT_TAPPED_FOR_MANA,
    MANA_ABILITY_RESOLVED,
}

/**
 * Pre-indexed battlefield data for efficient trigger detection.
 *
 * Instead of scanning all N battlefield permanents for every event, entities are
 * bucketed by which event types their triggers respond to. Detection queries only
 * the relevant bucket, which typically contains a small fraction of permanents.
 *
 * Also indexes auras by their attachment targets and pre-computes lists of entities
 * with observer-style damage triggers, eliminating full battlefield scans in the
 * specialized detection methods.
 */
class TriggerIndex(
    private val byCategory: Map<TriggerCategory, List<IndexedEntity>>,
    val aurasByTarget: Map<EntityId, List<IndexedEntity>>,
    val grantProviders: List<GrantProviderEntry>,
    /**
     * The battlefield-wide statics every `getTriggeredAbilities` call in this pass reads. Carried
     * here so the detectors thread one instance through instead of each call rebuilding it — a
     * rebuild per call showed up at 5% of the engine profile.
     */
    val statics: BattlefieldStaticsIndex,
    val damageToYouObservers: List<IndexedEntity>,
    val subtypeDamageObservers: List<IndexedEntity>,
    val damageObservers: List<IndexedEntity>,
    val creatureDamageDeathTrackers: List<IndexedEntity>,
    /**
     * Cards in a graveyard, exile or the command zone with triggered abilities that function there
     * (CR 113.6b), each entry holding only those abilities and controlled by the card's owner.
     */
    val outsideBattlefield: List<IndexedEntity>,
) {
    /**
     * Get indexed entities that might have triggers matching the given engine event.
     * Deduplicates across categories when an event maps to multiple categories.
     */
    fun getEntitiesForEvent(event: EngineGameEvent): List<IndexedEntity> {
        val categories = engineEventCategories(event)
        if (categories.isEmpty()) return emptyList()
        if (categories.size == 1) return byCategory[categories[0]] ?: emptyList()

        val seen = HashSet<EntityId>()
        return buildList {
            for (cat in categories) {
                for (entry in byCategory[cat].orEmpty()) {
                    if (seen.add(entry.entityId)) add(entry)
                }
            }
        }
    }

    fun getEntitiesForCategory(category: TriggerCategory): List<IndexedEntity> =
        byCategory[category] ?: emptyList()

    data class IndexedEntity(
        val entityId: EntityId,
        val cardComponent: CardComponent,
        val controllerId: EntityId,
        val abilities: List<TriggeredAbility>,
    )

    /**
     * A grant provider paired with the controller and entity id of the source permanent.
     * The controller is needed to evaluate controller predicates like "you control"; the
     * entity id is needed to honor `GroupFilter.excludeSelf` ("Other creatures you control
     * have …"), so the granting permanent does not grant the ability to itself.
     */
    data class GrantProviderEntry(
        val grant: GrantTriggeredAbility,
        val sourceControllerId: EntityId,
        val sourceEntityId: EntityId,
        /**
         * A granter that has left the battlefield since: its layer timestamp and object generation
         * as it left, which its entity no longer carries ([LookBackGrants.providedTriggerGrants]).
         * Null for one on the battlefield, which is read live.
         */
        val departed: DepartedGranter? = null,
    )

    /** The look-back identity of a [GrantProviderEntry] whose granter has left the battlefield. */
    data class DepartedGranter(val layerTimestamp: Long, val generation: Long?)

    companion object {
        /**
         * Trigger categories that are consumed *only* by the dedicated batch / observer detectors
         * via [getEntitiesForCategory], never by the main per-event [getEntitiesForEvent] loop or
         * the graveyard/exile per-event passes (which route through [TriggerMatcher.matchesTrigger],
         * and that returns `false` for these batch event shapes). It is therefore safe to index
         * non-battlefield-zone entities (graveyard, exile) into these categories without risking a
         * double-fire — enabling graveyard-active recursion triggers like Killian's Confidence
         * ("Whenever one or more creatures you control deal combat damage to a player, … return this
         * card from your graveyard to your hand").
         *
         * Not the same set as "categories a batch detector reads": `TAPPED`, `UNTAPPED`,
         * `COUNTERS_ADDED` and `LIFE_LOSS` are *hybrid* — the batch pass reads them via [getEntitiesForCategory]
         * while the per-event loop reads the same category for the non-batch patterns filed under
         * it. Nothing double-fires (matching is keyed on the pattern's `batch` flag, and
         * [TriggerMatcher.matchesTrigger] returns `false` for a batch one), but a hybrid category
         * must stay out of this set: indexing non-battlefield entities into it would expose them to
         * the per-event loop too.
         */
        val NON_BATTLEFIELD_BATCH_CATEGORIES: Set<TriggerCategory> = setOf(
            TriggerCategory.COMBAT_DAMAGE_BATCH,
            TriggerCategory.LIBRARY_TO_GRAVEYARD,
            TriggerCategory.ANY_TO_GRAVEYARD,
            TriggerCategory.CARDS_LEFT_GRAVEYARD,
            TriggerCategory.SACRIFICE,
            TriggerCategory.LEAVE_WITHOUT_DYING,
            TriggerCategory.CREATURES_DIED_BATCH,
            TriggerCategory.PERMANENTS_ENTERED_BATCH,
        )

        val EMPTY = TriggerIndex(
            byCategory = emptyMap(),
            aurasByTarget = emptyMap(),
            grantProviders = emptyList(),
            statics = BattlefieldStaticsIndex.EMPTY,
            damageToYouObservers = emptyList(),
            subtypeDamageObservers = emptyList(),
            damageObservers = emptyList(),
            creatureDamageDeathTrackers = emptyList(),
            outsideBattlefield = emptyList(),
        )

        /**
         * Map a SDK trigger type to the engine event categories it responds to.
         * Only includes categories for triggers handled in the main detectTriggersForEvent loop.
         */
        fun triggerToCategories(trigger: SdkGameEvent, binding: TriggerBinding): List<TriggerCategory> {
            // ATTACHED triggers are generally handled by AttachmentTriggerDetector via the
            // aurasByTarget index. Combat exceptions need the full BlockersDeclaredEvent
            // block map that the per-entity attachment path never sees, so they stay indexed under
            // BLOCKERS_DECLARED and are handled in the main detectTriggersForEvent loop (which
            // resolves ATTACHED → the equipped/enchanted creature):
            //   - BecomesBlockedEvent, to fire once per matching blocker (Infiltration Lens)
            //   - BlocksOrBecomesBlockedByEvent, to compute the combat partner (Barrow-Blade)
            //   - BecomesUnblockedEvent, whose "isn't blocked" is a *negative* over the whole map
            //     (Farrel's Mantle)
            //   - BlockEvent with an attackerFilter, to fire once per matching blocked attacker
            //     (Shield of the Righteous)
            if (binding == TriggerBinding.ATTACHED &&
                !(trigger is SdkGameEvent.BlockEvent && trigger.attackerFilter != null) &&
                trigger !is SdkGameEvent.BecomesBlockedEvent &&
                trigger !is SdkGameEvent.BlocksOrBecomesBlockedByEvent &&
                trigger !is SdkGameEvent.Mentored &&
                trigger !is SdkGameEvent.BecomesUnblockedEvent
            ) return emptyList()

            return when (trigger) {
                is SdkGameEvent.AnyOf -> trigger.events
                    .flatMap { triggerToCategories(it, binding) }
                    .distinct()
                is SdkGameEvent.ZoneChangeEvent -> listOf(TriggerCategory.ZONE_CHANGE)
                // "Whenever you create a token" matches token-creation ZoneChangeEvents (fromZone ==
                // null), so it indexes under the same category as those events (TriggerMatcher.
                // matchesTokenCreationTrigger does the create-specific filtering).
                is SdkGameEvent.TokenCreationEvent -> listOf(TriggerCategory.ZONE_CHANGE)
                is SdkGameEvent.DrawEvent -> listOf(TriggerCategory.DRAW)
                is SdkGameEvent.NthCardDrawnEvent -> listOf(TriggerCategory.DRAW)
                is SdkGameEvent.CardRevealedFromDrawEvent -> listOf(TriggerCategory.CARD_REVEALED)
                is SdkGameEvent.AttackEvent -> listOf(TriggerCategory.ATTACKERS_DECLARED)
                is SdkGameEvent.YouAttackEvent -> listOf(TriggerCategory.ATTACKERS_DECLARED)
                is SdkGameEvent.CreaturesAttackYouEvent ->
                    listOf(if (trigger.unblocked) TriggerCategory.BLOCKERS_DECLARED else TriggerCategory.ATTACKERS_DECLARED)
                is SdkGameEvent.CreaturesAttackYourOpponentEvent -> listOf(TriggerCategory.ATTACKERS_DECLARED)
                is SdkGameEvent.BlockEvent -> listOf(TriggerCategory.BLOCKERS_DECLARED)
                is SdkGameEvent.BecomesBlockedEvent -> listOf(TriggerCategory.BLOCKERS_DECLARED)
                is SdkGameEvent.BecomesUnblockedEvent -> listOf(TriggerCategory.BLOCKERS_DECLARED)
                is SdkGameEvent.BlocksOrBecomesBlockedByEvent -> listOf(TriggerCategory.BLOCKERS_DECLARED)
                is SdkGameEvent.DamageReceivedEvent ->
                    if (trigger.source == null) listOf(TriggerCategory.DAMAGE_RECEIVED) else emptyList()
                is SdkGameEvent.SpellCastEvent -> listOf(TriggerCategory.SPELL_CAST)
                is SdkGameEvent.NthSpellCastEvent -> listOf(TriggerCategory.SPELL_CAST)
                is SdkGameEvent.SpellCopiedEvent -> listOf(TriggerCategory.SPELL_COPIED)
                is SdkGameEvent.LandPlayedEvent -> listOf(TriggerCategory.LAND_PLAYED)
                // "When you cast this spell" fires only via TriggerDetector's self-cast path while
                // the spell is on the stack — never index it against battlefield permanents, or a
                // resolved Sage of the Skies would re-fire on every later spell.
                is SdkGameEvent.CastThisSpellEvent -> emptyList()
                is SdkGameEvent.ExpendEvent -> listOf(TriggerCategory.SPELL_CAST)
                is SdkGameEvent.SpellOrAbilityOnStackEvent -> listOf(TriggerCategory.SPELL_OR_ABILITY)
                is SdkGameEvent.AbilityActivatedEvent -> listOf(TriggerCategory.SPELL_OR_ABILITY)
                is SdkGameEvent.AbilityTriggeredEvent -> listOf(TriggerCategory.SPELL_OR_ABILITY)
                is SdkGameEvent.CycleEvent -> listOf(TriggerCategory.CARD_CYCLED)
                is SdkGameEvent.TapEvent -> listOf(TriggerCategory.TAPPED)
                is SdkGameEvent.UntapEvent -> listOf(TriggerCategory.UNTAPPED)
                SdkGameEvent.PhasesOutEvent -> listOf(TriggerCategory.PHASES_OUT)
                is SdkGameEvent.PhasesInEvent -> listOf(TriggerCategory.PHASES_IN)
                is SdkGameEvent.LifeGainEvent -> listOf(TriggerCategory.LIFE_GAIN)
                is SdkGameEvent.LifeLossEvent -> listOf(TriggerCategory.LIFE_LOSS)
                is SdkGameEvent.LifePaymentEvent -> listOf(TriggerCategory.LIFE_LOSS)
                is SdkGameEvent.BecomesTargetEvent -> listOf(TriggerCategory.BECOMES_TARGET)
                is SdkGameEvent.TurnFaceUpEvent -> listOf(TriggerCategory.TURN_FACE_UP)
                is SdkGameEvent.MutateEvent -> listOf(TriggerCategory.MUTATED)
                is SdkGameEvent.CreatureTurnedFaceUpEvent -> listOf(TriggerCategory.TURN_FACE_UP)
                is SdkGameEvent.TurnBeginEvent -> emptyList() // replacement-only
                is SdkGameEvent.DestroyEvent -> emptyList() // replacement-only
                is SdkGameEvent.StepEvent -> listOf(TriggerCategory.STEP)
                is SdkGameEvent.CardsPutIntoGraveyardFromLibraryEvent -> listOf(TriggerCategory.LIBRARY_TO_GRAVEYARD)
                is SdkGameEvent.CardsPutIntoGraveyardEvent -> listOf(TriggerCategory.ANY_TO_GRAVEYARD)
                is SdkGameEvent.CardsLeftYourGraveyardEvent -> listOf(TriggerCategory.CARDS_LEFT_GRAVEYARD)
                is SdkGameEvent.CardsPutIntoExileEvent -> listOf(TriggerCategory.CARDS_EXILED_BATCH)
                is SdkGameEvent.PermanentsSacrificedEvent -> listOf(TriggerCategory.SACRIFICE)
                is SdkGameEvent.OneOrMoreDealCombatDamageToPlayerEvent -> listOf(TriggerCategory.COMBAT_DAMAGE_BATCH)
                is SdkGameEvent.OneOrMoreDealCombatDamageToYouEvent -> listOf(TriggerCategory.COMBAT_DAMAGE_BATCH)
                is SdkGameEvent.OpponentsDealtCombatDamageEvent -> listOf(TriggerCategory.COMBAT_DAMAGE_BATCH)
                is SdkGameEvent.LeaveBattlefieldWithoutDyingEvent -> listOf(TriggerCategory.LEAVE_WITHOUT_DYING)
                is SdkGameEvent.CreaturesYouControlDiedEvent -> listOf(TriggerCategory.CREATURES_DIED_BATCH)
                is SdkGameEvent.PermanentsEnteredEvent -> listOf(TriggerCategory.PERMANENTS_ENTERED_BATCH)
                is SdkGameEvent.CountersPlacedEvent -> listOf(TriggerCategory.COUNTERS_ADDED)
                is SdkGameEvent.CountersRemovedEvent -> listOf(TriggerCategory.COUNTERS_REMOVED)
                is SdkGameEvent.GiftGivenEvent -> listOf(TriggerCategory.GIFT_GIVEN)
                is SdkGameEvent.TransformEvent -> listOf(TriggerCategory.TRANSFORM)
                is SdkGameEvent.CommitCrimeEvent -> listOf(TriggerCategory.COMMIT_CRIME)
                is SdkGameEvent.TargetsChosenEvent -> listOf(TriggerCategory.CHOOSE_TARGETS)
                is SdkGameEvent.DiscardEvent -> listOf(TriggerCategory.DISCARD)
                // Also a replacement filter (ModifyKeywordActionAmount); the index only sees it on
                // triggered abilities, where it observes the CardsMilledEvent.
                is SdkGameEvent.MillEvent -> MILLED_LIST
                is SdkGameEvent.RingTemptedEvent -> RING_TEMPTED_LIST
                SdkGameEvent.VotingFinished -> VOTING_FINISHED_LIST
                is SdkGameEvent.VenturedIntoDungeonEvent -> VENTURED_LIST
                is SdkGameEvent.DungeonCompletedEvent -> DUNGEON_COMPLETED_LIST
                is SdkGameEvent.Variant -> VARIANT_DECK_LIST
                is SdkGameEvent.DesignationTakenEvent -> DESIGNATION_TAKEN_LIST
                is SdkGameEvent.ClashedEvent -> CLASHED_LIST
                is SdkGameEvent.ScriedEvent -> SCRIED_LIST
                // "Whenever a spell or ability you control counters a spell" (Baral); the same
                // pattern is Guile's replacement filter, which reads it off appliesTo instead.
                is SdkGameEvent.CounterSpellEvent -> SPELL_COUNTERED_LIST
                is SdkGameEvent.SurveiledEvent -> SURVEILED_LIST
                is SdkGameEvent.DilemmaFacedEvent -> DILEMMA_FACED_LIST
                is SdkGameEvent.ProliferatedEvent -> PROLIFERATED_LIST
                // "Whenever you scry or surveil" indexes under both buckets so either engine event
                // finds it; the matcher confirms the event is a scry or a surveil.
                is SdkGameEvent.ScriedOrSurveiledEvent -> SCRIED_OR_SURVEILED_LIST
                is SdkGameEvent.DiscoveredEvent -> DISCOVERED_LIST
                is SdkGameEvent.EvidenceCollectedEvent -> EVIDENCE_COLLECTED_LIST
                is SdkGameEvent.ForagedEvent -> FORAGED_LIST
                is SdkGameEvent.ForetoldEvent -> FORETOLD_LIST
                is SdkGameEvent.InvestigatedEvent -> INVESTIGATED_LIST
                is SdkGameEvent.CaseSolvedEvent -> CASE_SOLVED_LIST
                is SdkGameEvent.DayNightChangedEvent -> DAY_NIGHT_CHANGED_LIST
                is SdkGameEvent.ExploredEvent -> EXPLORED_LIST
                is SdkGameEvent.ConnivedEvent -> CONNIVED_LIST
                is SdkGameEvent.FoughtEvent -> FOUGHT_LIST
                is SdkGameEvent.ExploitedEvent -> EXPLOITED_LIST
                is SdkGameEvent.RandomChoiceEvent -> CHOOSE_TARGETS_LIST
                is SdkGameEvent.StickerPlaced -> STICKER_PLACED_LIST
                is SdkGameEvent.CoinFlippedEvent -> COIN_FLIPPED_LIST
                is SdkGameEvent.DieRolledEvent -> DIE_ROLLED_LIST
                is SdkGameEvent.TrainedEvent -> TRAINED_LIST
                is SdkGameEvent.KeywordCostPaidEvent -> KEYWORD_COST_PAID_LIST
                is SdkGameEvent.EvolvedEvent -> EVOLVED_LIST
                is SdkGameEvent.EnlistedEvent -> ENLISTED_LIST
                is SdkGameEvent.ExertedEvent -> EXERTED_LIST
                is SdkGameEvent.ChampionedEvent -> CHAMPIONED_LIST
                is SdkGameEvent.BendPerformedEvent -> BEND_LIST
                is SdkGameEvent.ManifestedDreadEvent -> MANIFESTED_DREAD_LIST
                is SdkGameEvent.SearchLibraryEvent -> SEARCH_LIBRARY_LIST
                is SdkGameEvent.ShuffleLibraryEvent -> SHUFFLE_LIBRARY_LIST
                is SdkGameEvent.BecameSaddledEvent -> BECAME_SADDLED_LIST
                is SdkGameEvent.BecameCrewedEvent -> BECAME_CREWED_LIST
                is SdkGameEvent.BecameRenownedEvent -> BECAME_RENOWNED_LIST
                is SdkGameEvent.BecameMonstrousEvent -> BECAME_MONSTROUS_LIST
                is SdkGameEvent.CrewsEvent,
                is SdkGameEvent.SaddlesEvent -> CREW_OR_SADDLE_CONTRIBUTION_LIST
                is SdkGameEvent.BecomesAttachedEvent -> BECOMES_ATTACHED_LIST
                is SdkGameEvent.BecomesUnattachedEvent -> BECOMES_UNATTACHED_LIST
                is SdkGameEvent.SagaChapterResolvedEvent -> SAGA_CHAPTER_RESOLVED_LIST
                is SdkGameEvent.PlayerLostGameEvent -> PLAYER_LOST_LIST
                is SdkGameEvent.DamagePreventedEvent -> if (trigger.player != null) DAMAGE_PREVENTED_LIST else emptyList()
                is SdkGameEvent.RoomFullyUnlockedEvent -> ROOM_FULLY_UNLOCKED_LIST

                // Detected by a dedicated pass in TriggerDetector or the observer detectors, which
                // need data the per-event loop doesn't carry (the source face of a door, the damage
                // source, the dying creature's damage history).
                // CardPlayedFromPermissionEvent backs linked delayed triggers only. Indexing any of
                // these here would fire them a second time. DamageReceivedEvent with a source filter
                // ("a source deals damage to this") goes to the damage detector too (branch above).
                is SdkGameEvent.BecomesPlottedEvent,
                is SdkGameEvent.CardPlayedFromPermissionEvent,
                is SdkGameEvent.ControlChangeEvent,
                is SdkGameEvent.CreatureDealtDamageBySourceDiesEvent,
                is SdkGameEvent.DealsDamageEvent,
                is SdkGameEvent.DoorUnlockedEvent -> emptyList()

                // Replacement-effect filters, never triggers: ReplacementEffectProcessor and the
                // amount modifiers read them, and TriggerMatcher returns false for each.
                is SdkGameEvent.CounterPlacementEvent,
                is SdkGameEvent.DamageEvent,
                is SdkGameEvent.DrawCardsEvent,
                is SdkGameEvent.ExtraTurnEvent,
                is SdkGameEvent.LearnEvent,
                is SdkGameEvent.ScryEvent,
                is SdkGameEvent.SurveilEvent -> emptyList()

                // Synthetic: StateTriggerPoller produces these pending triggers directly.
                is SdkGameEvent.StateConditionMetEvent -> emptyList()

                // A *non-mana* "whenever you tap a land for mana" (Forbidden Orchard) — it uses the
                // stack. A mana-adding one is a triggered mana ability (CR 605.1b), authored as
                // AdditionalManaOnSourceTap so it resolves immediately instead.
                is SdkGameEvent.PermanentTappedForMana -> PERMANENT_TAPPED_FOR_MANA_LIST
                SdkGameEvent.Mentored -> SPELL_OR_ABILITY_LIST
                // "Whenever a mana ability of this creature resolves" (Tyvar the Bellicose's grant).
                is SdkGameEvent.ManaAbilityResolved -> MANA_ABILITY_RESOLVED_LIST
            }
        }

        /**
         * Map an engine event to the trigger categories that could match in the main loop.
         */
        fun engineEventCategories(event: EngineGameEvent): List<TriggerCategory> = when (event) {
            is ZoneChangeEvent -> ZONE_CHANGE_LIST
            is CardsDrawnEvent -> DRAW_LIST
            is CardRevealedFromDrawEvent -> CARD_REVEALED_LIST
            is AttackersDeclaredEvent -> ATTACKERS_DECLARED_LIST
            is BlockersDeclaredEvent, is com.wingedsheep.engine.core.BlocksCreatedEvent -> BLOCKERS_DECLARED_LIST
            is DamageDealtEvent -> DAMAGE_RECEIVED_LIST
            is com.wingedsheep.engine.core.DamagePreventedEvent -> DAMAGE_PREVENTED_LIST
            is SpellCastEvent -> SPELL_CAST_AND_ABILITY_LIST
            is com.wingedsheep.engine.core.SpellCopiedEvent -> SPELL_COPIED_LIST
            is com.wingedsheep.engine.core.LandPlayedEvent -> LAND_PLAYED_LIST
            is AbilityActivatedEvent -> SPELL_OR_ABILITY_LIST
            is AbilityTriggeredEvent -> SPELL_OR_ABILITY_LIST
            is com.wingedsheep.engine.core.AbilityResolvedEvent ->
                if (event.mentoredCreatureId != null) SPELL_OR_ABILITY_LIST else emptyList()
            is CardCycledEvent -> CARD_CYCLED_LIST
            is TappedEvent -> TAPPED_LIST
            is UntappedEvent -> UNTAPPED_LIST
            is com.wingedsheep.engine.core.PhasedOutEvent -> PHASES_OUT_LIST
            is com.wingedsheep.engine.core.PhasedInEvent -> PHASES_IN_LIST
            is LifeChangedEvent -> when (event.reason) {
                LifeChangeReason.LIFE_GAIN -> LIFE_GAIN_LIST
                LifeChangeReason.DAMAGE, LifeChangeReason.LIFE_LOSS, LifeChangeReason.RADIATION, LifeChangeReason.PAYMENT -> LIFE_LOSS_LIST
            }
            is BecomesTargetEvent -> BECOMES_TARGET_LIST
            is TurnFaceUpEvent -> TURN_FACE_UP_LIST
            is com.wingedsheep.engine.core.MutatedEvent -> MUTATED_LIST
            is CountersAddedEvent -> COUNTERS_ADDED_LIST
            is com.wingedsheep.engine.core.CountersRemovedEvent -> COUNTERS_REMOVED_LIST
            is GiftGivenEvent -> GIFT_GIVEN_LIST
            is com.wingedsheep.engine.core.TransformedEvent -> TRANSFORM_LIST
            is com.wingedsheep.engine.core.CommitCrimeEvent -> COMMIT_CRIME_LIST
            is com.wingedsheep.engine.core.PlayerActionTakenEvent -> if (event.randomChoice) CHOOSE_TARGETS_LIST else emptyList()
            is com.wingedsheep.engine.core.TargetsChosenEvent -> CHOOSE_TARGETS_LIST
            is CardsDiscardedEvent -> DISCARD_LIST
            is com.wingedsheep.engine.core.CardsMilledEvent -> MILLED_LIST
            is com.wingedsheep.engine.core.RingTemptedEvent -> RING_TEMPTED_LIST
            is com.wingedsheep.engine.core.VotingFinishedEvent -> VOTING_FINISHED_LIST
            is com.wingedsheep.engine.core.VenturedIntoDungeonEvent -> VENTURED_LIST
            is com.wingedsheep.engine.core.DungeonCompletedEvent -> DUNGEON_COMPLETED_LIST
            is com.wingedsheep.engine.core.VariantDeckEvent ->
                if (event.kind == com.wingedsheep.sdk.scripting.VariantEventKind.ROLL) VARIANT_DECK_LIST + DIE_ROLLED_LIST
                else VARIANT_DECK_LIST
            is com.wingedsheep.engine.core.InitiativeTakenEvent -> DESIGNATION_TAKEN_LIST
            is com.wingedsheep.engine.core.MonarchChangedEvent -> DESIGNATION_TAKEN_LIST
            is com.wingedsheep.engine.core.ClashedEvent -> CLASHED_LIST
            is com.wingedsheep.engine.core.ScriedEvent -> SCRIED_LIST
            is com.wingedsheep.engine.core.SpellCounteredEvent -> SPELL_COUNTERED_LIST
            is com.wingedsheep.engine.core.SurveiledEvent -> SURVEILED_LIST
            is com.wingedsheep.engine.core.DilemmaFacedEvent -> DILEMMA_FACED_LIST
            is com.wingedsheep.engine.core.ProliferatedEvent -> PROLIFERATED_LIST
            is com.wingedsheep.engine.core.DiscoveredEvent -> DISCOVERED_LIST
            is com.wingedsheep.engine.core.EvidenceCollectedEvent -> EVIDENCE_COLLECTED_LIST
            is com.wingedsheep.engine.core.ForagedEvent -> FORAGED_LIST
            is com.wingedsheep.engine.core.ForetoldEvent -> FORETOLD_LIST
            is com.wingedsheep.engine.core.InvestigatedEvent -> INVESTIGATED_LIST
            is com.wingedsheep.engine.core.CaseSolvedEvent -> CASE_SOLVED_LIST
            is com.wingedsheep.engine.core.DayNightChangedEvent -> DAY_NIGHT_CHANGED_LIST
            is com.wingedsheep.engine.core.PermanentExploredEvent -> EXPLORED_LIST
            is com.wingedsheep.engine.core.PermanentConnivedEvent -> CONNIVED_LIST
            is com.wingedsheep.engine.core.CreatureFoughtEvent -> FOUGHT_LIST
            is com.wingedsheep.engine.core.ExploitedEvent -> EXPLOITED_LIST
            is com.wingedsheep.engine.core.StickerPlacedEvent -> STICKER_PLACED_LIST
            is com.wingedsheep.engine.core.CoinFlipEvent -> COIN_FLIPPED_LIST
            is com.wingedsheep.engine.core.DieRolledEvent -> DIE_ROLLED_LIST
            is com.wingedsheep.engine.core.DiceRolledEvent -> DIE_ROLLED_LIST
            is com.wingedsheep.engine.core.TrainedEvent -> TRAINED_LIST
            is com.wingedsheep.engine.core.KeywordCostPaidEvent -> KEYWORD_COST_PAID_LIST
            is com.wingedsheep.engine.core.EvolvedEvent -> EVOLVED_LIST
            is com.wingedsheep.engine.core.EnlistedEvent -> ENLISTED_LIST
            is com.wingedsheep.engine.core.ExertedEvent -> EXERTED_LIST
            is com.wingedsheep.engine.core.ChampionedEvent -> CHAMPIONED_LIST
            is com.wingedsheep.engine.core.BendPerformedEvent -> BEND_LIST
            is com.wingedsheep.engine.core.ManifestedDreadEvent -> MANIFESTED_DREAD_LIST
            is com.wingedsheep.engine.core.LibrarySearchedEvent -> SEARCH_LIBRARY_LIST
            is com.wingedsheep.engine.core.LibraryShuffledEvent -> SHUFFLE_LIBRARY_LIST
            is com.wingedsheep.engine.core.BecameSaddledEvent -> BECAME_SADDLED_LIST
            is com.wingedsheep.engine.core.BecameCrewedEvent -> BECAME_CREWED_LIST
            is com.wingedsheep.engine.core.BecameRenownedEvent -> BECAME_RENOWNED_LIST
            is com.wingedsheep.engine.core.BecameMonstrousEvent -> BECAME_MONSTROUS_LIST
            is CrewOrSaddleContributionEvent -> CREW_OR_SADDLE_CONTRIBUTION_LIST
            is com.wingedsheep.engine.core.PermanentAttachedEvent -> BECOMES_ATTACHED_LIST
            is com.wingedsheep.engine.core.PermanentUnattachedEvent -> BECOMES_UNATTACHED_LIST
            is com.wingedsheep.engine.core.SagaChapterResolvedEvent -> SAGA_CHAPTER_RESOLVED_LIST
            is com.wingedsheep.engine.core.PlayerLostEvent -> PLAYER_LOST_LIST
            is com.wingedsheep.engine.core.RoomFullyUnlockedEvent -> ROOM_FULLY_UNLOCKED_LIST

            // Read by a dedicated pass in TriggerDetector rather than the per-event loop:
            // sacrifice batches, control changes, plotting, door unlocks and step boundaries
            // (StepEvent triggers). CardPlayedFromPermissionEvent matches its linked delayed trigger.
            is PermanentsSacrificedEvent,
            is ControlChangedEvent,
            is com.wingedsheep.engine.core.CardPlottedEvent,
            is com.wingedsheep.engine.core.DoorUnlockedEvent,
            is com.wingedsheep.engine.core.StepChangedEvent,
            is com.wingedsheep.engine.core.CardPlayedFromPermissionEvent -> emptyList()

            // No trigger watches these today. A new "whenever …" pattern over one of them needs a
            // TriggerCategory here and a branch in TriggerMatcher.
            is com.wingedsheep.engine.core.PlayerActionPermissionsChangedEvent,
            is com.wingedsheep.engine.core.CompanionPutIntoHandEvent,
            is com.wingedsheep.engine.core.StaticEffectIgnoredEvent,
            is com.wingedsheep.engine.core.DelayedTriggerStoppedEvent,
            is com.wingedsheep.engine.core.OwnershipChangedEvent,
            is com.wingedsheep.engine.core.TurnOrderReversedEvent,
            is com.wingedsheep.engine.core.TurnEndedByEffectEvent,
            is com.wingedsheep.engine.core.GameRestartedEvent,
            is com.wingedsheep.engine.core.SubgameStartedEvent,
            is com.wingedsheep.engine.core.SubgameEndedEvent,
            is com.wingedsheep.engine.core.TurnSkippedEvent,
            is com.wingedsheep.engine.core.AbilityAutoAnsweredEvent,
            is com.wingedsheep.engine.core.TriggersOrderedAutomaticallyEvent,
            is com.wingedsheep.engine.core.AbilityCounteredEvent,
            is com.wingedsheep.engine.core.AbilityFizzledEvent,
            is com.wingedsheep.engine.core.RemovedFromCombatEvent,
            is com.wingedsheep.engine.core.AttackDefenderChangedEvent,
            is com.wingedsheep.engine.core.CardExiledWithMadnessEvent,
            is com.wingedsheep.engine.core.CardRevealedForMiracleEvent,
            is com.wingedsheep.engine.core.CardsRevealedEvent,
            is com.wingedsheep.engine.core.ClashRevealedEvent,
            is com.wingedsheep.engine.core.CitysBlessingGainedEvent,
            is com.wingedsheep.engine.core.ClassLevelChangedEvent,
            is com.wingedsheep.engine.core.CardFlippedOntoBattlefieldEvent,
            is com.wingedsheep.engine.core.CreatureDestroyedEvent,
            is com.wingedsheep.engine.core.CreatureGoadedEvent,
            is com.wingedsheep.engine.core.CreatureNoLongerGoadedEvent,
            is com.wingedsheep.engine.core.CreatureTypeChangedEvent,
            is com.wingedsheep.engine.core.VoteCastEvent,
            is com.wingedsheep.engine.core.CreatureTypeRevealedEvent,
            is com.wingedsheep.engine.core.CreatureStationedEvent,
            is com.wingedsheep.engine.core.CreaturesPairedEvent,
            is com.wingedsheep.engine.core.CreaturesUnpairedEvent,
            is com.wingedsheep.engine.core.DecisionRequestedEvent,
            is com.wingedsheep.engine.core.DecisionSubmittedEvent,
            is com.wingedsheep.engine.core.TeamBlockerChoiceEvent,
            is com.wingedsheep.engine.core.DiscardRequiredEvent,
            is com.wingedsheep.engine.core.DoorLockedEvent,
            is com.wingedsheep.engine.core.AttackDeclarationCancelledEvent,
            is com.wingedsheep.engine.core.DrawFailedEvent,
            is com.wingedsheep.engine.core.EnduringStoryGainedEvent,
            is com.wingedsheep.engine.core.GameEndedEvent,
            is com.wingedsheep.engine.core.SourceObjectsRecordedEvent,
            is com.wingedsheep.engine.core.HandLookedAtEvent,
            is com.wingedsheep.engine.core.HandRevealedEvent,
            is com.wingedsheep.engine.core.KeywordGrantedEvent,
            is com.wingedsheep.engine.core.GraveyardOrderedEvent,
            is com.wingedsheep.engine.core.LibraryReorderedEvent,
            is com.wingedsheep.engine.core.LookedAtCardsEvent,
            is com.wingedsheep.engine.core.ManaAddedEvent,
            is com.wingedsheep.engine.core.ManaSpentEvent,
            is com.wingedsheep.engine.core.ManaPoolChangedEvent,
            is com.wingedsheep.engine.core.StaticAbilityGrantedEvent,
            is com.wingedsheep.engine.core.CopiableCharacteristicsChangedEvent,
            is com.wingedsheep.engine.core.SpellXChangedEvent,
            is com.wingedsheep.engine.core.CopiableTriggeredAbilityAddedEvent,
            is com.wingedsheep.engine.core.DamagePreventionShieldCreatedEvent,
            is com.wingedsheep.engine.core.BlockerDeclarationPolicyChangedEvent,
            is com.wingedsheep.engine.core.TextChangedEvent,
            is com.wingedsheep.engine.core.TextBoxesExchangedEvent,
            is com.wingedsheep.engine.core.MaximumHandSizeReducedEvent,
            is com.wingedsheep.engine.core.MaximumHandSizeRemovedEvent,
            is com.wingedsheep.engine.core.PhaseChangedEvent,
            is com.wingedsheep.engine.core.PlayerLeftGameEvent,
            is com.wingedsheep.engine.core.PriorityChangedEvent,
            is com.wingedsheep.engine.core.ReflexiveAbilityTriggeredEvent,
            is com.wingedsheep.engine.core.ResolvedEvent,
            is com.wingedsheep.engine.core.SpeedChangedEvent,
            is com.wingedsheep.engine.core.SpellFizzledEvent,
            is com.wingedsheep.engine.core.StatsModifiedEvent,
            is com.wingedsheep.engine.core.TargetReselectedEvent,
            is com.wingedsheep.engine.core.RandomTargetChosenEvent,
            is com.wingedsheep.engine.core.CardsChosenAtRandomEvent,
            is com.wingedsheep.engine.core.SecretChoicesRevealedEvent,
            is com.wingedsheep.engine.core.OptionDrawnAtRandomEvent,
            is com.wingedsheep.engine.core.TurnChangedEvent,
            is com.wingedsheep.engine.core.ResolutionControlEvent,
            is com.wingedsheep.engine.core.TurnHijackedEvent,
            is com.wingedsheep.engine.core.TurnedFaceDownEvent -> emptyList()
            // No card triggers on a permanent flipping (CR 710); the flip is its own action.
            is com.wingedsheep.engine.core.FlippedEvent -> emptyList()

            is com.wingedsheep.engine.core.PermanentTappedForManaEvent -> PERMANENT_TAPPED_FOR_MANA_LIST
            is com.wingedsheep.engine.core.ManaAbilityResolvedEvent -> MANA_ABILITY_RESOLVED_LIST
        }

        // Pre-allocated lists to avoid allocation on every event
        private val ZONE_CHANGE_LIST = listOf(TriggerCategory.ZONE_CHANGE)
        private val DRAW_LIST = listOf(TriggerCategory.DRAW)
        private val CARD_REVEALED_LIST = listOf(TriggerCategory.CARD_REVEALED)
        private val ATTACKERS_DECLARED_LIST = listOf(TriggerCategory.ATTACKERS_DECLARED)
        private val BLOCKERS_DECLARED_LIST = listOf(TriggerCategory.BLOCKERS_DECLARED)
        private val DAMAGE_RECEIVED_LIST = listOf(TriggerCategory.DAMAGE_RECEIVED)
        private val DAMAGE_PREVENTED_LIST = listOf(TriggerCategory.DAMAGE_PREVENTED)
        private val SPELL_CAST_AND_ABILITY_LIST = listOf(TriggerCategory.SPELL_CAST, TriggerCategory.SPELL_OR_ABILITY)
        private val SPELL_COPIED_LIST = listOf(TriggerCategory.SPELL_COPIED)
        private val LAND_PLAYED_LIST = listOf(TriggerCategory.LAND_PLAYED)
        private val SPELL_OR_ABILITY_LIST = listOf(TriggerCategory.SPELL_OR_ABILITY)
        private val CARD_CYCLED_LIST = listOf(TriggerCategory.CARD_CYCLED)
        private val TAPPED_LIST = listOf(TriggerCategory.TAPPED)
        private val UNTAPPED_LIST = listOf(TriggerCategory.UNTAPPED)
        private val PHASES_OUT_LIST = listOf(TriggerCategory.PHASES_OUT)
        private val PHASES_IN_LIST = listOf(TriggerCategory.PHASES_IN)
        private val LIFE_GAIN_LIST = listOf(TriggerCategory.LIFE_GAIN)
        private val LIFE_LOSS_LIST = listOf(TriggerCategory.LIFE_LOSS)
        private val BECOMES_TARGET_LIST = listOf(TriggerCategory.BECOMES_TARGET)
        private val TURN_FACE_UP_LIST = listOf(TriggerCategory.TURN_FACE_UP)
        private val MUTATED_LIST = listOf(TriggerCategory.MUTATED)
        private val COUNTERS_ADDED_LIST = listOf(TriggerCategory.COUNTERS_ADDED)
        private val COUNTERS_REMOVED_LIST = listOf(TriggerCategory.COUNTERS_REMOVED)
        private val GIFT_GIVEN_LIST = listOf(TriggerCategory.GIFT_GIVEN)
        private val TRANSFORM_LIST = listOf(TriggerCategory.TRANSFORM)
        private val COMMIT_CRIME_LIST = listOf(TriggerCategory.COMMIT_CRIME)
        private val CHOOSE_TARGETS_LIST = listOf(TriggerCategory.CHOOSE_TARGETS)
        private val DISCARD_LIST = listOf(TriggerCategory.DISCARD)
        private val MILLED_LIST = listOf(TriggerCategory.MILLED)
        private val RING_TEMPTED_LIST = listOf(TriggerCategory.RING_TEMPTED)
        private val VOTING_FINISHED_LIST = listOf(TriggerCategory.VOTING_FINISHED)
        private val VENTURED_LIST = listOf(TriggerCategory.VENTURED)
        private val DUNGEON_COMPLETED_LIST = listOf(TriggerCategory.DUNGEON_COMPLETED)
        private val VARIANT_DECK_LIST = listOf(TriggerCategory.VARIANT_DECK)
        private val DESIGNATION_TAKEN_LIST = listOf(TriggerCategory.DESIGNATION_TAKEN)
        private val CLASHED_LIST = listOf(TriggerCategory.CLASHED)
        private val SCRIED_LIST = listOf(TriggerCategory.SCRIED)
        private val SPELL_COUNTERED_LIST = listOf(TriggerCategory.SPELL_COUNTERED)
        private val SURVEILED_LIST = listOf(TriggerCategory.SURVEILED)
        private val DILEMMA_FACED_LIST = listOf(TriggerCategory.DILEMMA_FACED)
        private val PROLIFERATED_LIST = listOf(TriggerCategory.PROLIFERATED)
        private val DISCOVERED_LIST = listOf(TriggerCategory.DISCOVERED)
        private val EVIDENCE_COLLECTED_LIST = listOf(TriggerCategory.EVIDENCE_COLLECTED)
        private val FORAGED_LIST = listOf(TriggerCategory.FORAGED)
        private val FORETOLD_LIST = listOf(TriggerCategory.FORETOLD)
        private val INVESTIGATED_LIST = listOf(TriggerCategory.INVESTIGATED)
        private val CASE_SOLVED_LIST = listOf(TriggerCategory.CASE_SOLVED)
        private val DAY_NIGHT_CHANGED_LIST = listOf(TriggerCategory.DAY_NIGHT_CHANGED)
        private val SCRIED_OR_SURVEILED_LIST = listOf(TriggerCategory.SCRIED, TriggerCategory.SURVEILED)
        private val EXPLORED_LIST = listOf(TriggerCategory.EXPLORED)
        private val CONNIVED_LIST = listOf(TriggerCategory.CONNIVED)
        private val FOUGHT_LIST = listOf(TriggerCategory.FOUGHT)
        private val EXPLOITED_LIST = listOf(TriggerCategory.EXPLOITED)
        private val STICKER_PLACED_LIST = listOf(TriggerCategory.STICKER_PLACED)
        private val COIN_FLIPPED_LIST = listOf(TriggerCategory.COIN_FLIPPED)
        private val DIE_ROLLED_LIST = listOf(TriggerCategory.DIE_ROLLED)
        private val TRAINED_LIST = listOf(TriggerCategory.TRAINED)
        private val KEYWORD_COST_PAID_LIST = listOf(TriggerCategory.KEYWORD_COST_PAID)
        private val EVOLVED_LIST = listOf(TriggerCategory.EVOLVED)
        private val ENLISTED_LIST = listOf(TriggerCategory.ENLISTED)
        private val EXERTED_LIST = listOf(TriggerCategory.EXERTED)
        private val CHAMPIONED_LIST = listOf(TriggerCategory.CHAMPIONED)
        private val BEND_LIST = listOf(TriggerCategory.YOU_BEND)
        private val MANIFESTED_DREAD_LIST = listOf(TriggerCategory.MANIFESTED_DREAD)
        private val SEARCH_LIBRARY_LIST = listOf(TriggerCategory.SEARCH_LIBRARY)
        private val SHUFFLE_LIBRARY_LIST = listOf(TriggerCategory.SHUFFLE_LIBRARY)
        private val BECAME_SADDLED_LIST = listOf(TriggerCategory.BECAME_SADDLED)
        private val BECAME_CREWED_LIST = listOf(TriggerCategory.BECAME_CREWED)
        private val BECAME_RENOWNED_LIST = listOf(TriggerCategory.BECAME_RENOWNED)
        private val BECAME_MONSTROUS_LIST = listOf(TriggerCategory.BECAME_MONSTROUS)
        private val CREW_OR_SADDLE_CONTRIBUTION_LIST =
            listOf(TriggerCategory.CREW_OR_SADDLE_CONTRIBUTION)
        private val BECOMES_ATTACHED_LIST = listOf(TriggerCategory.BECOMES_ATTACHED)
        private val BECOMES_UNATTACHED_LIST = listOf(TriggerCategory.BECOMES_UNATTACHED)
        private val SAGA_CHAPTER_RESOLVED_LIST = listOf(TriggerCategory.SAGA_CHAPTER_RESOLVED)
        private val PLAYER_LOST_LIST = listOf(TriggerCategory.PLAYER_LOST)
        private val PERMANENT_TAPPED_FOR_MANA_LIST = listOf(TriggerCategory.PERMANENT_TAPPED_FOR_MANA)
        private val MANA_ABILITY_RESOLVED_LIST = listOf(TriggerCategory.MANA_ABILITY_RESOLVED)
        private val ROOM_FULLY_UNLOCKED_LIST = listOf(TriggerCategory.ROOM_FULLY_UNLOCKED)
    }
}
