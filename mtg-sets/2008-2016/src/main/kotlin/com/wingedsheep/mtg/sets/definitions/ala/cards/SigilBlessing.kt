package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Sigil Blessing
 * {G}{W}
 * Instant
 * Until end of turn, target creature you control gets +3/+3 and other creatures you control get +1/+1.
 *
 * "Other" is relative to the target, so the group pump uses [GroupFilter.excludeTarget]. The group is
 * gathered once at resolution and each member gets its own end-of-turn pump, so creatures that enter
 * later this turn get nothing.
 */
val SigilBlessing = card("Sigil Blessing") {
    manaCost = "{G}{W}"
    colorIdentity = "GW"
    typeLine = "Instant"
    oracleText = "Until end of turn, target creature you control gets +3/+3 and other creatures you control get +1/+1."

    spell {
        val t = target(TargetFilter.CreatureYouControl)
        effect = Effects.ModifyStats(3, 3, t) then
            Patterns.Group.modifyStatsForAll(
                1, 1,
                GroupFilter(GameObjectFilter.Creature.youControl(), excludeTarget = true)
            )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "195"
        artist = "Matt Stewart"
        flavorText = "\"For unwavering commitment and unflinching strength, the Order of the White Orchid confers its sigil. Rise, knight-captain, and do your duty.\""
        imageUri = "https://cards.scryfall.io/normal/front/8/a/8ae9ce20-d283-4d29-8140-bc4cf8de66df.jpg?1783942539"
    }
}
