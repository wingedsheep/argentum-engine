package com.wingedsheep.mtg.sets.definitions.afc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.GrantWard
import com.wingedsheep.sdk.scripting.effects.WardCost

val WingedBoots = card("Winged Boots") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Artifact — Equipment"
    oracleText = "Equipped creature has flying and ward {4}. (Whenever equipped creature becomes the target of a " +
        "spell or ability an opponent controls, counter it unless that player pays {4}.)\n" +
        "Equip {1}"

    staticAbility {
        ability = GrantKeyword(Keyword.FLYING)
    }

    staticAbility {
        ability = GrantWard(WardCost.Mana("{4}"))
    }

    equipAbility("{1}")

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "20"
        artist = "Kim Sokol"
        flavorText = "Get carried away."
        imageUri = "https://cards.scryfall.io/normal/front/d/1/d1aa5f8a-e965-45db-8957-f5c3fe3f2ebb.jpg?1783926251"
        ruling("2021-07-23", "If a player casts a spell that targets multiple permanents their opponent controls with ward, each of those ward abilities will trigger. If that player doesn't pay for all of them, the spell will be countered.")
    }
}
