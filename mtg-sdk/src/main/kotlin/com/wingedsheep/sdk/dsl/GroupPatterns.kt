package com.wingedsheep.sdk.dsl

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.PipelineBuilder.Companion.namedPattern
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.CompositeEffect
import com.wingedsheep.sdk.scripting.effects.DealDamageEffect
import com.wingedsheep.sdk.scripting.effects.ForEachEffect
import com.wingedsheep.sdk.scripting.effects.ForEachPlayerEffect
import com.wingedsheep.sdk.scripting.effects.GainControlEffect
import com.wingedsheep.sdk.scripting.effects.GrantKeywordEffect
import com.wingedsheep.sdk.scripting.effects.ModifyStatsEffect
import com.wingedsheep.sdk.scripting.effects.MoveToZoneEffect
import com.wingedsheep.sdk.scripting.effects.MoveType
import com.wingedsheep.sdk.scripting.effects.RemoveKeywordEffect
import com.wingedsheep.sdk.scripting.effects.TapUntapEffect
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import com.wingedsheep.sdk.scripting.values.EntityNumericProperty

/**
 * Effect patterns for bulk operations on filtered groups of permanents:
 * tap/untap, return, destroy, grant/remove keywords, modify stats, deal damage,
 * and gain control.
 */
object GroupPatterns {

    fun untapGroup(filter: GroupFilter = GroupFilter.AllCreatures): ForEachEffect =
        Effects.ForEachInGroup(filter) { TapUntapEffect(it, tap = false) }

    fun tapAll(filter: GroupFilter): ForEachEffect =
        Effects.ForEachInGroup(filter) { TapUntapEffect(it, tap = true) }

    fun returnAllToHand(filter: GroupFilter): CompositeEffect = namedPattern {
        toHand(gather(filter, name = "returnAllToHand_gathered"))
    }

    fun destroyAll(filter: GroupFilter, noRegenerate: Boolean = false): ForEachEffect =
        Effects.ForEachInGroup(filter, noRegenerate) { MoveToZoneEffect(it, Zone.GRAVEYARD, byDestruction = true) }

    fun destroyAllPipeline(
        filter: GameObjectFilter,
        noRegenerate: Boolean = false,
        storeDestroyedAs: String? = null,
        excludeTriggering: Boolean = false
    ): CompositeEffect = namedPattern {
        val cards = gather(filter, excludeTriggering = excludeTriggering, name = "destroyAll_gathered")
        move(
            cards, CardDestination.ToZone(Zone.GRAVEYARD), moveType = MoveType.Destroy,
            noRegenerate = noRegenerate, storeMovedAs = storeDestroyedAs?.let(::CollectionSlot)
        )
    }

    /**
     * "Each permanent matching [filter] is sacrificed by its controller." Gather → move via
     * [MoveType.Sacrifice] (emits `PermanentsSacrificedEvent`, routes to each card's owner
     * graveyard — CR 701.21). [excludeTriggering] excludes the source/triggering entity, for the
     * "except for ~" wording (Golgothian Sylex sparing itself).
     */
    fun sacrificeAllPipeline(
        filter: GameObjectFilter,
        excludeTriggering: Boolean = false
    ): CompositeEffect = namedPattern {
        val cards = gather(
            filter, excludeSelf = excludeTriggering, excludeTriggering = excludeTriggering,
            name = "sacrificeAll_gathered"
        )
        sacrifice(cards)
    }

    /**
     * "Destroy the creature with the least power" (Drop of Honey). Gathers every creature tied
     * for the global minimum power, lets the controller pick one (auto-selected when there's a
     * single minimum, a choice on a tie — CR: "if two or more are tied, you choose"), and
     * destroys it. The minimum is taken over every creature, but one with indestructible is never
     * a candidate: a destructible creature tied with it must be picked instead, and if every
     * least-power creature is indestructible nothing is destroyed (Porphyry Nodes rulings).
     */
    fun destroyLeastPowerCreature(
        noRegenerate: Boolean = false
    ): CompositeEffect = namedPattern {
        val least = gather(
            GameObjectFilter.Creature.hasLeastPowerAmongAllCreatures().withoutKeyword(Keyword.INDESTRUCTIBLE),
            name = "leastPower_gathered"
        )
        val chosen = chooseExactly(
            1, least, name = "leastPower_chosen", useTargetingUI = true,
            prompt = "Choose a creature with the least power to destroy"
        )
        destroy(chosen, noRegenerate)
    }

    /**
     * "Destroy all creatures blocking or blocked by it" (Abu Ja'far). Gathers the source's
     * last-known combat pairing (CR 509) — captured on the leaves-battlefield event because the
     * live cross-references are gone by the time a dies trigger resolves — and destroys those
     * still on the battlefield.
     */
    fun destroyCombatPairedWithSourcePipeline(
        noRegenerate: Boolean = false
    ): CompositeEffect = namedPattern {
        destroy(gather(CardSource.LastKnownCombatPairedWithSource, name = "combatPaired_gathered"), noRegenerate)
    }

    fun destroyAllAndAttachedPipeline(
        filter: GameObjectFilter,
        noRegenerate: Boolean = false
    ): CompositeEffect = namedPattern {
        val cards = gather(filter, includeAttachments = true, name = "destroyAllAttached_gathered")
        destroy(cards, noRegenerate)
    }

    fun grantKeywordToAll(
        keyword: Keyword,
        filter: GroupFilter,
        duration: Duration = Duration.EndOfTurn
    ): ForEachEffect =
        Effects.ForEachInGroup(filter) { GrantKeywordEffect(keyword.name, it, duration) }

    /**
     * "Creatures you control get +3/+3 and gain trample until end of turn." — Overrun's shape: one
     * group, two things said about it.
     *
     * **One pass, not [modifyStatsForAll] composed with [grantKeywordToAll].** Twenty cards were
     * written as that composition and it is subtly wrong: two `ForEachInGroup`s gather the group
     * twice, so a filter the first pass can change — anything reading power or toughness, e.g.
     * "creatures with power 2 or less" — matches a different set the second time. The printed
     * sentence names its group once, and so does this.
     *
     * Argentum Assay's grammar builds exactly this shape for the sentence, so a card written the
     * other way shows up in the differential.
     */
    fun pumpAndGrantToAll(
        power: Int,
        toughness: Int,
        keyword: Keyword,
        filter: GroupFilter,
        duration: Duration = Duration.EndOfTurn
    ): ForEachEffect = pumpAndGrantToAll(
        DynamicAmount.Fixed(power), DynamicAmount.Fixed(toughness), keyword, filter, duration
    )

    fun pumpAndGrantToAll(
        power: DynamicAmount,
        toughness: DynamicAmount,
        keyword: Keyword,
        filter: GroupFilter,
        duration: Duration = Duration.EndOfTurn
    ): ForEachEffect = Effects.ForEachInGroup(filter) { permanent ->
        ModifyStatsEffect(power, toughness, permanent, duration) then
            GrantKeywordEffect(keyword.name, permanent, duration)
    }

    fun removeKeywordFromAll(
        keyword: Keyword,
        filter: GroupFilter,
        duration: Duration = Duration.EndOfTurn
    ): ForEachEffect =
        Effects.ForEachInGroup(filter) { RemoveKeywordEffect(keyword.name, it, duration) }

    fun modifyStatsForAll(
        power: Int,
        toughness: Int,
        filter: GroupFilter,
        duration: Duration = Duration.EndOfTurn
    ): ForEachEffect =
        modifyStatsForAll(DynamicAmount.Fixed(power), DynamicAmount.Fixed(toughness), filter, duration)

    fun modifyStatsForAll(
        power: DynamicAmount,
        toughness: DynamicAmount,
        filter: GroupFilter,
        duration: Duration = Duration.EndOfTurn
    ): ForEachEffect =
        Effects.ForEachInGroup(filter) { ModifyStatsEffect(power, toughness, it, duration) }

    /**
     * Double the power and toughness of every permanent matching [filter] until [duration].
     *
     * Each affected creature gets +X/+Y where X is its power and Y its toughness *as the
     * effect begins to apply* — read per-entity from projected state via
     * [EffectTarget.IterationEntity]. Because it resolves to a fixed +X/+Y modification,
     * the bonus is locked in when the effect resolves (it does not re-double as P/T later
     * changes), and negative power doubles correctly (a -2/3 creature gets -2/+0). This
     * applies as a power/toughness *modification* in layer 7 (the +N/+N sublayer), not a
     * "set" effect, matching the standard "double its power and toughness" ruling.
     *
     * The reusable shape behind every "double the power and toughness" card — e.g.
     * Roar of Endless Song, Unnatural Growth.
     */
    fun doublePowerAndToughnessForAll(
        filter: GroupFilter,
        duration: Duration = Duration.EndOfTurn
    ): ForEachEffect =
        modifyStatsForAll(
            power = DynamicAmount.EntityProperty(EffectTarget.IterationEntity, EntityNumericProperty.Power),
            toughness = DynamicAmount.EntityProperty(EffectTarget.IterationEntity, EntityNumericProperty.Toughness),
            filter = filter,
            duration = duration
        )

    fun dealDamageToAll(amount: Int, filter: GroupFilter): ForEachEffect =
        dealDamageToAll(DynamicAmount.Fixed(amount), filter)

    fun dealDamageToAll(amount: DynamicAmount, filter: GroupFilter): ForEachEffect =
        Effects.ForEachInGroup(filter) { DealDamageEffect(amount, it) }

    fun gainControlOfGroup(
        filter: GroupFilter = GroupFilter.AllCreatures,
        duration: Duration = Duration.EndOfTurn
    ): ForEachEffect = Effects.ForEachInGroup(filter) { GainControlEffect(it, duration) }

    /**
     * "Each player returns a permanent they control to its owner's hand." Per-player
     * Gather → Select(1) → Move(hand), in active-player-first order.
     */
    fun eachPlayerReturnsPermanentToHand(): ForEachEffect = ForEachPlayerEffect(
        players = Player.ActivePlayerFirst,
        effects = namedPattern {
            val permanents = gather(CardSource.ControlledPermanents(Player.You), name = "permanents")
            val chosen = chooseExactly(
                1, permanents, name = "chosen", prompt = "Choose a permanent to return to its owner's hand"
            )
            toHand(chosen)
        }.effects
    )
}
