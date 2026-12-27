package com.wingedsheep.engine.state.permissions

import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.conditions.Condition
import kotlinx.serialization.Serializable

/**
 * A "you may play this card" permission held in [com.wingedsheep.engine.state.GameState].
 *
 * Permissions live as a list on the game state — like
 * [com.wingedsheep.engine.mechanics.layers.ActiveFloatingEffect] for continuous P/T effects —
 * and read sites query the list rather than inspect the card.
 *
 * Why a list instead of a stamp:
 * - The same permission may apply to multiple cards (Mind's Desire storm, Cruelclaw exile pile).
 * - Conditions (Possibility Technician's "if you control a Kavu") must re-evaluate at every read,
 *   not just when the permission is granted.
 * - The granting permanent may leave play before the permission expires; the permission's
 *   lifecycle is owned by the game state, not the card.
 *
 * @param id Unique id for this permission, used for targeted removal (consume on cast, etc.).
 * @param cardIds Which cards this permission applies to. Read sites do their own zone check —
 *   a permission targeting an exiled card is irrelevant once the card moves to the graveyard.
 * @param controllerId Who may play the cards.
 * @param sourceId Granting permanent / spell, for trigger-context reconstruction. Required when
 *   [condition] is set so source-keyed conditions (`SourceHas*`, `SourceIs*`) can resolve
 *   correctly; optional otherwise.
 * @param condition Optional gate re-evaluated on every query. When present, the permission is
 *   only honored while the condition holds.
 * @param withAnyManaType If true, mana of any type can be spent to cast (Taster of Wares).
 * @param spendAsAnyColor Which mana may be spent as though it were mana of any color to cast —
 *   colorless (Abstruse Appropriation) or mana from snow sources (Draugr Necromancer); read into
 *   [com.wingedsheep.engine.mechanics.mana.SpellPaymentContext.spendAsAnyColor].
 * @param entersTapped Which cards played via this permission enter the battlefield tapped — a
 *   land played or a permanent spell cast through it, when the card matches (Lightstall
 *   Inquisitor's "each land played this way enters tapped", Kaldring, the Rimestaff's "if you do,
 *   it enters tapped"). Enforced on top of the played card's own entry, independent of its script;
 *   read through [mayPlayEntersTappedRiders] and matched against the permanent as it enters.
 * @param permanent If true, the permission is not auto-removed at end of turn cleanup. Permanent
 *   permissions are removed explicitly (e.g., when their card resolves). Non-permanent grants
 *   expire via [expiresAfterTurn].
 * @param expiresAfterTurn Turn number after whose cleanup this permission is removed. `null`
 *   plus `permanent=false` means "remove at the next end-of-turn cleanup."
 * @param timestamp Monotonic timestamp from [com.wingedsheep.engine.state.GameState.timestamp]
 *   for ordering equal permissions.
 */
@Serializable
data class MayPlayPermission(
    val id: EntityId,
    val cardIds: Set<EntityId>,
    val controllerId: EntityId,
    val sourceId: EntityId? = null,
    val condition: Condition? = null,
    val withAnyManaType: Boolean = false,
    /** "Spend mana as though it were mana of any color" — colored pips relaxed, `{C}` kept (CR 609.4b). */
    val withAnyManaColor: Boolean = false,
    val spendAsAnyColor: com.wingedsheep.sdk.scripting.effects.ManaSpentAsAnyColor? = null,
    /**
     * If true, cards played via this permission may be cast at instant speed — "as though they
     * had flash" (CR 702.8) — even if they are sorceries, creatures, or other non-instant cards.
     * Read by the from-exile cast enumerator and the cast handler's timing check; combined with a
     * turn-scoped [condition] this expresses "During your turn, you may cast … as though they had
     * flash" (Azula, Cunning Usurper). Does not waive any cost.
     */
    val asThoughFlash: Boolean = false,
    val entersTapped: com.wingedsheep.sdk.scripting.GameObjectFilter? = null,
    val permanent: Boolean = false,
    val expiresAfterTurn: Int? = null,
    /** The qualifying turn is also when permission first becomes available. */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val onlyOnClosingTurn: Boolean = false,
    /**
     * When set together with [expiresAfterTurn], the window closes as this step *begins* on the
     * first qualifying turn — the same floor plus active-player guard cleanup uses — rather than
     * at that turn's cleanup. "Until your next end step" (Rocco, Street Chef; Ob Nixilis, Captive
     * Kingpin) ends as the end step starts, so the card can't be played during it. Removed by
     * [com.wingedsheep.engine.core.CleanupPhaseManager.expireStepKeyedPermissions] on entry to the
     * step; cleanup still removes it if the step was skipped that turn. Null for windows that end
     * at cleanup.
     */
    val expiresAtStep: com.wingedsheep.sdk.core.Step? = null,
    /**
     * When set, playing a card granted by this permission emits a
     * [com.wingedsheep.engine.core.CardPlayedFromPermissionEvent] carrying this id, which
     * fires a linked event-based delayed triggered ability — the "When you play a card this
     * way, …" rider (Fires of Mount Doom). The rider's [DelayedTriggeredAbility] shares this
     * id. Null when the grant has no rider.
     */
    val riderLinkId: String? = null,
    /**
     * Whose turn ends a turn-keyed window ([expiresAfterTurn]), when that differs from
     * [controllerId]. Defaults to null → the window keys off [controllerId] (the normal
     * single-player impulse case, where the player who may play the cards is the same player
     * whose "next turn" closes the window).
     *
     * Memory Vessel grants each player a permission to play *their own* exiled cards
     * ([controllerId] = the card's owner) but the window lasts "until **your** next turn" — the
     * activating player's next turn, the same for everyone. Setting this to the activating player
     * makes the cleanup expiry key off that player's turn instead of each owner's.
     */
    val expiryControllerId: EntityId? = null,
    /**
     * When true, this permission is revoked as soon as its [sourceId] grants another
     * `supersededBySameSource` permission — i.e. the source exiles another card. Models
     * "you may play that card until you exile another card with this [permanent]" (Superior
     * Foes of Spider-Man): only the source's most-recently-exiled card stays playable, and
     * the superseded card remains in exile but can no longer be played. Set together with
     * [permanent] = true (the window otherwise persists across turns) by
     * [com.wingedsheep.engine.handlers.effects.library.GrantMayPlayFromExileExecutor] when the
     * grant carries `MayPlayExpiry.UntilSourceExilesAnother`.
     */
    val supersededBySameSource: Boolean = false,
    /**
     * When true, this permission lasts only for as long as its "you" still controls [sourceId] —
     * "you may cast it for as long as you control this creature" (Taster of Wares). "You" is
     * [expiryControllerId] when set and [controllerId] otherwise, the same resolution the turn-keyed
     * window uses. For this flag the granting executor always pins [expiryControllerId] to the
     * player whose ability granted the permission, so the window measures against them even under
     * an `ownerControls` grouping, where [controllerId] is each card's owner — an owner does not
     * control the source, so keying the window off them would revoke the grant immediately.
     *
     * Enforced by revocation, not by a gate: [com.wingedsheep.engine.mechanics.sba.permanent
     * .EndedDurationExpiryCheck] deletes the permission on the first state-based check after the
     * source leaves the battlefield or its projected controller changes. Deleting rather than
     * gating is what makes the window one-way, as CR 611.2b requires — a gate would silently
     * reopen if the source came back or control reverted.
     *
     * Set together with [permanent] = true (the window is not turn-keyed, so cleanup must not
     * take it first) by [com.wingedsheep.engine.handlers.effects.library
     * .GrantMayPlayFromExileExecutor] when the grant carries
     * [com.wingedsheep.sdk.scripting.effects.MayPlayExpiry.WhileYouControlSource]. Meaningless
     * without a [sourceId]; the executor refuses to build such a permission.
     */
    val endsWhenSourceUncontrolled: Boolean = false,
    /**
     * When true, this permission lasts only for as long as [sourceId] is **on the battlefield** —
     * "for as long as this permanent remains on the battlefield", regardless of who controls it and
     * regardless of who holds the permission.
     *
     * The controller-blind sibling of [endsWhenSourceUncontrolled], and the difference is
     * load-bearing rather than cosmetic: Shared Fate grants play permission to *every* player,
     * including opponents who never control the enchantment, so a window keyed to "you control the
     * source" would revoke each opponent's grant on the first state-based check. Because the window
     * reads only the source's zone, a control change leaves the permission alone — right for a
     * grant that models a static ability, which keeps functioning under a new controller.
     *
     * Enforced the same way and for the same reason: [com.wingedsheep.engine.mechanics.sba.permanent
     * .EndedDurationExpiryCheck] deletes rather than gates, so the latch is one-way (CR 611.2b) and
     * the source returning cannot revive it. Set together with [permanent] = true by
     * [com.wingedsheep.engine.handlers.effects.library.GrantMayPlayFromExileExecutor] when the grant
     * carries [com.wingedsheep.sdk.scripting.effects.MayPlayExpiry.WhileSourceOnBattlefield].
     * Meaningless without a [sourceId]; the executor refuses to build such a permission.
     */
    val endsWhenSourceLeavesBattlefield: Boolean = false,
    /**
     * The granting permanent as the object it was when a source-keyed window
     * ([endsWhenSourceUncontrolled] / [endsWhenSourceLeavesBattlefield]) opened. A source that left
     * and came back is a new object (CR 400.7), so the window closes even when both moves happened
     * within one resolution and no state-based check ever saw the battlefield without it. Recorded
     * for a [condition] gate too, whose source-keyed tests ask about this object (Uba Mask, Goblin
     * Researcher). Null for
     * permissions that read neither, and for those saved before this was recorded, which fall back
     * to [sourceId].
     */
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val sourceObject: com.wingedsheep.engine.state.ObjectRef? = null,
    /**
     * When true, this permission authorizes casting spells only — a land among [cardIds] can
     * never be played through it. Mirrors
     * [com.wingedsheep.sdk.scripting.effects.GrantMayPlayFromExileEffect.nonLandOnly]: "cast"
     * wording (Ragavan, Nimble Pilferer) never covers a land's play-as-a-special-action (CR
     * 305.1), unlike "play" wording (Light Up the Stage). Read by the from-exile enumerator
     * before it offers a `PlayLand` action for an exiled land.
     */
    val nonLandOnly: Boolean = false,
    /**
     * When set, this permission authorizes casting the card's **alternative face** at this index
     * (`CardDefinition.cardFaces[castFaceIndex]`) instead of its primary characteristics. The
     * enumerator reads the face's cost, type line, timing, cast restrictions, and target
     * requirements, and threads the index onto the emitted `CastSpell`; the cast handler rejects
     * any other face for a permission-based cast.
     *
     * Mirrors [com.wingedsheep.sdk.scripting.effects.GrantMayPlayFromExileEffect.castFaceIndex] —
     * "you may cast it from your graveyard as an Adventure" (Mosswood Dreadknight, CR 715.3), where
     * only the Adventure face is castable and the creature face stays locked in the graveyard.
     */
    val castFaceIndex: Int? = null,
    /**
     * When true, this permission authorizes only the card's **primary** characteristics — none of
     * its alternative faces. A permission without [castFaceIndex] otherwise covers every face the
     * card can be cast as: "you may cast that card" lets an Adventurer card be cast as its Adventure
     * (CR 715.3) and a modal double-faced card as either face (CR 712.11b). The exception is the
     * Adventure's own exile — "may cast the creature later from exile" (CR 715.3d) — which grants
     * the creature half alone. Read through [authorizesFace] / [authorizesModalBack].
     */
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val primaryFaceOnly: Boolean = false,
    /**
     * When set, this permission authorizes casting only spells of this **color** — the color is
     * checked against the characteristics of the face actually being cast, not the card sitting in
     * exile. Mirrors
     * [com.wingedsheep.sdk.scripting.effects.GrantMayPlayFromExileEffect.castColorRestriction]:
     * "you may cast red spells from among them" (Chandra, Dressed to Kill's −7), whose ruling is
     * explicit that a modal double-faced card's blue back face may **not** be cast this way even
     * though the exiled card itself is red. Read by the from-exile enumerator and independently
     * enforced by the cast handler.
     */
    val castColorRestriction: com.wingedsheep.sdk.core.Color? = null,
    /**
     * When set, this permission authorizes casting only spells with exactly this many colors,
     * checked against the face being cast like [castColorRestriction]. Mirrors
     * [com.wingedsheep.sdk.scripting.effects.GrantMayPlayFromExileEffect.castColorCount]
     * (Meeting of the Five).
     */
    val castColorCount: Int? = null,
    /**
     * When set, this permission authorizes casting only spells with at least one of these card
     * types, checked against the face being cast like [castColorRestriction]. Mirrors
     * [com.wingedsheep.sdk.scripting.effects.GrantMayPlayFromExileEffect.castSpellTypes]
     * ("you may cast it if it's a creature spell" — Vivien, Champion of the Wilds).
     */
    val castSpellTypes: Set<com.wingedsheep.sdk.core.CardType>? = null,
    /** Extra affinity on a spell cast via this permission, in addition to any printed instances. */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val affinityFor: com.wingedsheep.sdk.core.CardType? = null,
    val genericCostReduction: Int = 0,
    /** Durnan grants undaunted until the card leaves exile. Count opponents when casting. */
    val grantsUndaunted: Boolean = false,
    /**
     * When true, a cast authorized by this permission puts the card on the stack **transformed** —
     * back face up (CR 712.8c), so the back face supplies the spell's characteristics, targets, and
     * the permanent it becomes. The front face still supplies nothing but the card's identity.
     *
     * Mirrors [com.wingedsheep.sdk.scripting.effects.CastFromCollectionWithoutPayingCostEffect
     * .castTransformed]: "exile it, then you may cast it transformed without paying its mana cost"
     * (CR 310.12b, the Siege defeat trigger). Distinct from [castFaceIndex], which selects an
     * alternative *face* of a multi-face card (an Adventure, a split half) — a transforming
     * double-faced card's back face is `CardDefinition.backFace`, not a `cardFaces` entry, and it
     * goes on the stack as the same card turned over rather than as a separate half.
     *
     * Ignored for a card with no back face, so it is safe on a permission covering a mixed pile.
     */
    val castTransformed: Boolean = false,
    /**
     * When true, this permission authorizes casting the card **face down** as a 2/2 creature spell
     * (CR 708.4) even though it has no morph or disguise — the permission is what allows it.
     * Mirrors [com.wingedsheep.sdk.scripting.effects.CastFromCollectionWithoutPayingCostEffect
     * .castFaceDown] (Illusionary Mask); the cast it authorizes carries `CastSpell.castFaceDown`.
     */
    val castFaceDown: Boolean = false,
    /**
     * With [castFaceDown]: the spell cast through this permission puts Illusionary Mask's
     * turns-face-up-instead rider on the permanent it becomes
     * ([com.wingedsheep.engine.state.components.identity.TurnsFaceUpInsteadComponent]).
     */
    val turnsFaceUpInstead: Boolean = false,
    /**
     * How many more plays this permission authorises across the whole group; null is unlimited.
     * Each card in [cardIds] cast or played through it spends one, and spending the last revokes it
     * for the rest of the group — "you may cast an instant or sorcery spell from among those cards"
     * (Chandra, Hope's Beacon: 1), "you may play up to two of those cards" (March of Reckless Joy: 2).
     * Seeded from [com.wingedsheep.sdk.scripting.effects.GrantMayPlayFromExileEffect.maxPlays].
     * Spent by [spendCappedMayPlayFor] at the cast site (`SpellCaster`) and the land-play site
     * (`PlayLandHandler`), regardless of [permanent]; a card leaving exile any other way only drops
     * that card, as for an ordinary grant.
     */
    val playsRemaining: Int? = null,
    /** Only a free-cast action may use or consume this permission. */
    val withoutPayingManaCost: Boolean = false,
    /**
     * Nonland types each spell already cast could occupy. Null for ordinary permissions.
     * Keep all choices available until a later spell forces the assignment, so an artifact
     * creature never locks out a second creature if the artifact slot was also available.
     */
    val castTypeHistory: List<Set<String>>? = null,
    /**
     * When true, this permission is a derived `MayPlayCardsFromExile(oncePerTurn = true)` grant
     * (Evelyn, the Covetous): a play through it spends [sourceId]'s once-per-turn allowance, marked
     * with `MayCastFromLinkedExileUsedThisTurnComponent`, and a spent granter derives no permission
     * for the rest of the turn. See [oncePerTurnGranterToSpend].
     */
    val oncePerTurn: Boolean = false,
    val timestamp: Long,
    /** Additional cards covered while the grant remains live, sharing its play budget. */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val includeMatchingExiledCards: com.wingedsheep.sdk.scripting.GameObjectFilter? = null,
) {
    /**
     * Whether this permission's spell riders ([castColorRestriction], [castColorCount],
     * [castSpellTypes]) allow casting a face whose colors are [castColors] and whose card types are
     * [castTypes]. The from-zone enumerator, the authoritative cast validator and the cast-zone
     * resolver all ask this, with the characteristics of the face actually being cast.
     */
    fun authorizesSpell(
        castColors: Set<com.wingedsheep.sdk.core.Color>,
        castTypes: Set<com.wingedsheep.sdk.core.CardType>,
    ): Boolean =
        (castColorRestriction == null || castColorRestriction in castColors) &&
            (castColorCount == null || castColors.size == castColorCount) &&
            (castSpellTypes == null || castSpellTypes.any { it in castTypes }) &&
            (castTypeHistory == null || com.wingedsheep.engine.mechanics.targeting.OnePerCardType
                .canAssignDistinct(castTypeHistory + listOf(nonlandTypes(castTypes))))

    internal fun nonlandTypes(types: Set<com.wingedsheep.sdk.core.CardType>): Set<String> =
        types.filterNot { it == com.wingedsheep.sdk.core.CardType.LAND }.mapTo(mutableSetOf()) { it.name }

    /**
     * Whether this permission lets its holder cast [cardDef] as `cardFaces[faceIndex]` (null: the
     * primary characteristics). [castFaceIndex] pins one face; [primaryFaceOnly] and a
     * [castTransformed] grant (whose cast face is the back, chosen elsewhere) pin the primary;
     * otherwise every face the card can be cast as is covered (CR 712.11b / 715.3) —
     * [com.wingedsheep.engine.mechanics.AlternativeFaceCasts.spellFaceIndices].
     */
    fun authorizesFace(faceIndex: Int?, cardDef: com.wingedsheep.sdk.model.CardDefinition?): Boolean = when {
        castFaceIndex != null -> faceIndex == castFaceIndex
        primaryFaceOnly || castTransformed -> faceIndex == null
        else -> faceIndex == null ||
            faceIndex in com.wingedsheep.engine.mechanics.AlternativeFaceCasts.spellFaceIndices(cardDef)
    }

    /**
     * Whether this permission lets its holder cast a modal double-faced card as its permanent back
     * face (CR 712.11b) — the back lives in `CardDefinition.backFace`, not `cardFaces`, so it is
     * asked apart from [authorizesFace].
     */
    val authorizesModalBack: Boolean
        get() = castFaceIndex == null && !primaryFaceOnly && !castTransformed && !castFaceDown

    init {
        // gateOpen falls back sourceId ?: cardId when building the EffectContext, which would
        // make SourceHas* / SourceIs* conditions silently misfire (they'd read the exiled card
        // as the source). Require a real sourceId whenever a condition is attached.
        require(condition == null || sourceId != null) {
            "MayPlayPermission with a condition must specify sourceId (condition: ${condition!!.description})"
        }
        // The "for as long as you control it" window is evaluated entirely from sourceId; without
        // one it could never close, which is the opposite of what the duration says.
        require(!endsWhenSourceUncontrolled || sourceId != null) {
            "MayPlayPermission with endsWhenSourceUncontrolled must specify sourceId"
        }
        // Same reasoning as above: the "while the source is on the battlefield" window is
        // evaluated entirely from sourceId, so without one it could never close.
        require(!endsWhenSourceLeavesBattlefield || sourceId != null) {
            "MayPlayPermission with endsWhenSourceLeavesBattlefield must specify sourceId"
        }
    }
}
