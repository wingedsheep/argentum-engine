package com.wingedsheep.mtg.sets.definitions.zen.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.conditions.WasKicked
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Vampire's Bite
 * {B}
 * Instant
 * Kicker {2}{B}
 * Target creature gets +3/+0 until end of turn. If this spell was kicked, that creature gains
 * lifelink until end of turn.
 */
val VampiresBite = card("Vampire's Bite") {
    manaCost = "{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "Kicker {2}{B} (You may pay an additional {2}{B} as you cast this spell.)\n" +
        "Target creature gets +3/+0 until end of turn. If this spell was kicked, that creature gains " +
        "lifelink until end of turn. (Damage dealt by the creature also causes its controller to gain " +
        "that much life.)"

    keywordAbility(KeywordAbility.kicker("{2}{B}"))

    spell {
        val creature = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(3, 0, creature) then
            Effects.If(WasKicked, Effects.GrantKeyword(Keyword.LIFELINK, creature))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "117"
        artist = "Christopher Moeller"
        imageUri = "https://cards.scryfall.io/normal/front/6/4/6460a752-e5a7-4fd0-9ae5-e0773b86f19b.jpg?1783942147"
    }
}
