package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val BlacksmithsSkill = card("Blacksmith's Skill") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Target permanent gains hexproof and indestructible until end of turn. If it's an artifact creature, it gets +2/+2 until end of turn."

    spell {
        val x = target(TargetFilter.Permanent)
        effect = Effects.GrantHexproof(x) then
            Effects.GrantKeyword(Keyword.INDESTRUCTIBLE, x) then
            Effects.If(Conditions.TargetMatchesFilter(GameObjectFilter.ArtifactCreature, x), Effects.ModifyStats(2, 2, x))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "6"
        artist = "Jason A. Engle"
        flavorText = "Before he was subjugated by demonic forces, Dakkon was a master smith of unrivaled artistry."
        imageUri = "https://cards.scryfall.io/normal/front/3/1/31506792-d0ab-4c13-9ab8-6fa433220dbf.jpg?1783926896"
        ruling("2021-06-18", "Blacksmith's Skill checks whether the permanent is an artifact creature when it resolves. If the target isn't an artifact creature when the spell is cast but becomes one before the spell resolves, it will get +2/+2.")
    }
}
