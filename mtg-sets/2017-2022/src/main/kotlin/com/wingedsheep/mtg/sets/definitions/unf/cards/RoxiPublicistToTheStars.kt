package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.plus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.model.StickerKind
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val RoxiPublicistToTheStars = card("Roxi, Publicist to the Stars") {
    manaCost = "{2}{U}{R}"
    colorIdentity = "RU"
    typeLine = "Legendary Creature — Human Employee"
    toughness = 4
    oracleText = "Flying\n" +
        "Roxi's power is equal to the number of permanents you control with an art sticker plus the number of cards in your graveyard with an art sticker.\n" +
        "When Roxi enters, distribute up to two art stickers among one or two nonland permanents you own."

    keywords(Keyword.FLYING)

    val art = GameObjectFilter.Any.withSticker(StickerKind.ART)
    dynamicPower(
        DynamicAmounts.count(Player.You, Zone.BATTLEFIELD, art) +
            DynamicAmounts.count(Player.You, Zone.GRAVEYARD, art)
    )

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.PutSticker(StickerKind.ART, whenPlaced = Effects.PutSticker(StickerKind.ART))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "177"
        artist = "Dmitry Burmak"
        imageUri = "https://cards.scryfall.io/normal/front/f/7/f7999a76-35b0-43de-8d13-8fc0d447a9d1.jpg?1783920537"
        ruling("2022-10-07", "The ability that defines Roxi's power functions in all zones, not just the battlefield. If Roxi is on the battlefield or in your graveyard and it has an art sticker, it counts toward the total.")
        ruling("2022-10-07", "Roxi's enters-the-battlefield ability allows you to put two art stickers on a single permanent you own or one art sticker on each of two permanents you own.")
    }
}
