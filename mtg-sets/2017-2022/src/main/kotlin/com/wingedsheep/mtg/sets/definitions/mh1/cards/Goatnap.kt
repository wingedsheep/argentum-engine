package com.wingedsheep.mtg.sets.definitions.mh1.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Goatnap = card("Goatnap") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Gain control of target creature until end of turn. Untap that creature. It gains haste until end of turn. If that creature is a Goat, it also gets +3/+0 until end of turn."

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.GainControl(t, Duration.EndOfTurn) then
            Effects.Untap(t) then
            Effects.GrantKeyword(Keyword.HASTE, t) then
            Effects.If(
                condition = Conditions.TargetMatchesFilter(GameObjectFilter.Any.withSubtype("Goat"), t),
                then = Effects.ModifyStats(3, 0, t)
            )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "126"
        artist = "Mark Zug"
        flavorText = "\"The steering horns ain't steering!\""
        imageUri = "https://cards.scryfall.io/normal/front/7/0/709d4928-e976-4c7c-ba09-cce95d1797b2.jpg?1783933112"
        ruling("2019-06-14", "To determine whether the target creature gets +3/+0, look at its creature types after you've gained control of it, untapped it, and given it haste. If it's not a Goat at this time, it won't get +3/+0, even if it becomes a Goat later in the turn. If it is a Goat, it gets +3/+0, even if it stops being a Goat later in the turn.")
        ruling("2019-06-14", "Goat is a creature type. You won't see this creature type printed on creatures in this set, but keep in mind that creatures with the changeling ability are Goats.")
        ruling("2019-06-14", "Goatnap can target any creature, even one that's untapped or one you already control.")
        ruling("2025-11-17", "Goatnap can target any creature, even one that's untapped or one you already control.")
        ruling("2025-11-17", "Goat is a creature type. Keep in mind that creatures with the changeling ability are Goats. (Whether they're \"goated\" or not is too subjective for this ruling to address.)")
        ruling("2025-11-17", "To determine whether the target creature gets +3/+0, look at its creature types after you've gained control of it, untapped it, and given it haste. If it's not a Goat at this time, it won't get +3/+0, even if it becomes a Goat later in the turn. If it is a Goat, it gets +3/+0, even if it stops being a Goat later in the turn.")
    }
}
