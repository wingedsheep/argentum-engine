package com.wingedsheep.mtg.sets.definitions.woc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility

val TegwyllsScouring = card("Tegwyll's Scouring") {
    manaCost = "{4}{B}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "You may cast this spell as though it had flash by tapping three untapped creatures you control " +
        "with flying in addition to paying its other costs.\n" +
        "Destroy all creatures. Create three 1/1 black Faerie Rogue creature tokens with flying."

    keywordAbility(
        KeywordAbility.flashKicker(Costs.additional.TapPermanents(3, GameObjectFilter.Creature.withKeyword(Keyword.FLYING)))
    )

    spell {
        effect = Effects.DestroyAll(GameObjectFilter.Creature) then Effects.CreateToken(
            power = 1, toughness = 1, count = 3,
            creatureTypes = setOf("Faerie", "Rogue"),
            colors = setOf(Color.BLACK),
            keywords = setOf(Keyword.FLYING),
            imageUri = "https://cards.scryfall.io/normal/front/d/6/d680c3f1-a3c0-4f38-8958-2402612c8dd1.jpg?1783914993"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "16"
        artist = "Campbell White"
        flavorText = "\"Your season has ended. We are eternal.\""
        imageUri = "https://cards.scryfall.io/normal/front/8/c/8c50b2f9-036d-424c-9661-5cb56b8cddfd.jpg?1783914986"
    }
}
