package com.wingedsheep.sdk.dsl

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.PipelineBuilder.Companion.namedPattern
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.CompositeEffect
import com.wingedsheep.sdk.scripting.effects.CreateDelayedTriggerEffect
import com.wingedsheep.sdk.scripting.effects.CreateTokenEffect
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.effects.GrantPlayWithoutPayingCostEffect
import com.wingedsheep.sdk.scripting.effects.MayPlayExpiry
import com.wingedsheep.sdk.scripting.effects.MoveToZoneEffect
import com.wingedsheep.sdk.scripting.effects.ShuffleLibraryEffect
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.values.DynamicAmount

/**
 * Effect patterns for exile operations: exile-and-return, linked exile,
 * exile-as-replacement, and token replacement after removal.
 */
object ExilePatterns {

    fun exileUntilEndStep(target: EffectTarget): Effect = CompositeEffect(
        listOf(
            MoveToZoneEffect(target, Zone.EXILE),
            CreateDelayedTriggerEffect(
                step = Step.END,
                effect = MoveToZoneEffect(target, Zone.BATTLEFIELD)
            )
        )
    )

    fun exileGroupAndLink(
        filter: GroupFilter,
        storeAs: String = "linked_exile"
    ): CompositeEffect = namedPattern {
        exile(gather(filter.other(), name = storeAs), linkToSource = true)
    }

    /**
     * Gather everything in the source's linked-exile pile and move it to [destination] — the shared
     * shape behind every "return the exiled card(s)" clause. The destination is a parameter rather
     * than three near-identical recipes: [returnLinkedExileToHand] and
     * [returnLinkedExileToZoneExiledFrom] are thin facades over this with a different
     * [CardDestination]. The consolidation preserves the effect trees the previous separate recipes
     * built — same `storeAs` keys, same `underOwnersControl` — which is what the two pinning tests
     * in `ReturnLinkedExileToZoneExiledFromTest` check.
     */
    fun returnLinkedExile(
        destination: CardDestination = CardDestination.ToZone(Zone.BATTLEFIELD),
        underOwnersControl: Boolean = false,
        storeAs: String = "linked_return"
    ): CompositeEffect = namedPattern {
        val linked = gather(CardSource.FromLinkedExile(), name = storeAs)
        move(linked, destination, underOwnersControl = underOwnersControl)
    }

    fun returnLinkedExileToHand(storeAs: String = "linked_return_hand"): CompositeEffect =
        returnLinkedExile(
            destination = CardDestination.ToZone(Zone.HAND),
            storeAs = storeAs
        )

    /**
     * Return each linked-exiled card to **the zone it was exiled from** (CR 610.3), under its
     * owner's control when that zone is the battlefield (CR 610.3c). The return half of an
     * exile-until clause whose exile half can reach more than one zone.
     */
    fun returnLinkedExileToZoneExiledFrom(
        storeAs: String = "linked_return_origin"
    ): CompositeEffect = returnLinkedExile(
        destination = CardDestination.ToZoneExiledFrom(),
        underOwnersControl = true,
        storeAs = storeAs
    )

    fun takeFromLinkedExile(storeAs: String = "linked_take"): CompositeEffect = namedPattern {
        val card = gather(CardSource.FromLinkedExile(count = 1), name = storeAs)
        move(card, CardDestination.ToZone(Zone.HAND), unlinkFromSource = true)
    }

    /**
     * Impulse draw: exile the top [count] cards of your library, then grant permission to play
     * those cards until [expiry] (default end of turn). The played cards still cost their mana;
     * for the "play it without paying its mana cost" variant compose with
     * [GrantPlayWithoutPayingCostEffect] (see [shuffleAndExileTopPlayFree]).
     *
     * Named MTG mechanic ("impulse draw") with multiple users — Irascible Wolverine (1),
     * Annie Flash, the Veteran (2), etc.
     *
     * [player] is whose library is exiled from and who may play the cards — "you" by default;
     * `Player.TriggeringPlayer` for "*they* exile the top card of *their* library. *They* may play
     * it this turn" (Urabrask, Heretic Praetor's replaced draw).
     */
    fun impulse(
        count: Int = 1,
        expiry: MayPlayExpiry = MayPlayExpiry.EndOfTurn,
        storeAs: String = "impulseExiled",
        player: Player = Player.You
    ): Effect = impulse(DynamicAmount.Fixed(count), expiry, storeAs, player)

    /**
     * Impulse draw whose card count is computed at resolution — "exile *that many* cards from the
     * top of your library" (Virtue of Courage, where the count is the noncombat damage just dealt).
     */
    fun impulse(
        count: DynamicAmount,
        expiry: MayPlayExpiry = MayPlayExpiry.EndOfTurn,
        storeAs: String = "impulseExiled",
        player: Player = Player.You
    ): Effect = namedPattern {
        impulseCards(count, expiry, storeAs, player)
    }

    private fun PipelineBuilder.impulseCards(
        count: DynamicAmount, expiry: MayPlayExpiry, name: String, player: Player
    ): CollectionSlot {
        val cards = gather(CardSource.TopOfLibrary(count, player), name = name)
        exile(cards)
        val recipient = if (player == Player.You) EffectTarget.Controller else EffectTarget.PlayerRef(player)
        run(Effects.GrantMayPlayFromExile(cards, expiry, recipient = recipient))
        return cards
    }

    fun shuffleAndExileTopPlayFree(): Effect = namedPattern {
        run(ShuffleLibraryEffect())
        val card = impulseCards(DynamicAmount.Fixed(1), MayPlayExpiry.EndOfTurn, "exiledCard", Player.You)
        run(Effects.GrantPlayWithoutPayingCost(card))
    }

    fun exileAndReplaceWithToken(
        target: EffectTarget,
        power: Int,
        toughness: Int,
        colors: Set<Color> = emptySet(),
        creatureTypes: Set<String>,
        keywords: Set<Keyword> = emptySet()
    ): CompositeEffect = CompositeEffect(
        listOf(
            MoveToZoneEffect(target, Zone.EXILE),
            CreateTokenEffect(
                power = power,
                toughness = toughness,
                colors = colors,
                creatureTypes = creatureTypes,
                keywords = keywords,
                controller = EffectTarget.TargetController
            )
        )
    )

    fun destroyAndReplaceWithToken(
        target: EffectTarget,
        power: Int,
        toughness: Int,
        colors: Set<Color> = emptySet(),
        creatureTypes: Set<String>,
        keywords: Set<Keyword> = emptySet()
    ): CompositeEffect = CompositeEffect(
        listOf(
            MoveToZoneEffect(target, Zone.GRAVEYARD, byDestruction = true),
            CreateTokenEffect(
                power = power,
                toughness = toughness,
                colors = colors,
                creatureTypes = creatureTypes,
                keywords = keywords,
                controller = EffectTarget.TargetController
            )
        )
    )
}
