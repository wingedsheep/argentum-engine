package com.wingedsheep.mtg.sets.definitions.bbd.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val RushbladeCommander = card("Rushblade Commander") {
    manaCost = "{B}{R}"
    colorIdentity = "BR"
    typeLine = "Creature — Azra Warrior"
    power = 2
    toughness = 2
    oracleText = "Warriors your team controls have haste."

    staticAbility {
        ability = GrantKeyword(Keyword.HASTE, GroupFilter(GameObjectFilter.Permanent.withSubtype(Subtype.WARRIOR).yourTeamControls()))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "77"
        artist = "Gabor Szikszai"
        flavorText = "\"I like a quick victory. More time to celebrate.\""
        imageUri = "https://cards.scryfall.io/normal/front/f/6/f654a0de-50aa-448d-9bad-0870b32a0a49.jpg?1783934850"
    }
}
