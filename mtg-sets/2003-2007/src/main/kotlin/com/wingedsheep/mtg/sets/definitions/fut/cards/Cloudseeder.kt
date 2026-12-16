package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CanOnlyBlockCreaturesWith
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Cloudseeder
 * {1}{U}
 * Creature — Faerie Spellshaper
 * 1/1
 * Flying
 * {U}, {T}, Discard a card: Create a 1/1 blue Faerie creature token named Cloud Sprite. It has
 * flying and "This token can block only creatures with flying."
 *
 * The Goldmeadow Lookout spellshaper shape with an Ominous Roost token: the block restriction rides
 * on the token as a [CanOnlyBlockCreaturesWith] static ability. The token copies only what the text
 * says, not the printed Cloud Sprite card, so it has no mana cost (mana value 0).
 */
val Cloudseeder = card("Cloudseeder") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Faerie Spellshaper"
    power = 1
    toughness = 1
    oracleText = "Flying\n{U}, {T}, Discard a card: Create a 1/1 blue Faerie creature token named Cloud Sprite. " +
        "It has flying and \"This token can block only creatures with flying.\""

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{U}"), Costs.Tap, Costs.DiscardCard)
        effect = Effects.CreateToken(
            power = 1,
            toughness = 1,
            colors = setOf(Color.BLUE),
            creatureTypes = setOf("Faerie"),
            keywords = setOf(Keyword.FLYING),
            name = "Cloud Sprite",
            staticAbilities = listOf(
                CanOnlyBlockCreaturesWith(blockerFilter = GameObjectFilter.Creature.withKeyword(Keyword.FLYING)),
            ),
            imageUri = "https://cards.scryfall.io/normal/front/4/a/4a2144f2-d4be-419e-bfca-116cedfdf18b.jpg?1783927697",
        )
        description = "{U}, {T}, Discard a card: Create a 1/1 blue Faerie creature token named Cloud Sprite. " +
            "It has flying and \"This token can block only creatures with flying.\""
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "33"
        artist = "Tsutomu Kawade"
        imageUri = "https://cards.scryfall.io/normal/front/7/2/727f9f4b-a8b6-47bd-9830-e69d118fe671.jpg?1783943122"
        ruling("2021-03-19", "Unlike the card Cloud Sprite, the token has no mana cost. Its mana value is 0.")
    }
}
