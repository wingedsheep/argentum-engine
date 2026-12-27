package com.wingedsheep.mtg.sets.definitions.unk.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val LiteralDelverOfSecrets = card("Literal Delver of Secrets") {
    manaCost = "{5}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Human Insect"
    power = 3
    toughness = 2
    oracleText = "Delve (702.66a Delve is a static ability that functions while the spell with delve is on the stack. \"Delve\" means \"For each generic mana in this spell's total cost, you may exile a card from your graveyard rather than pay that mana.\")\n" +
        "Flying"

    keywords(Keyword.DELVE, Keyword.FLYING)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "20250801"
        artist = ""
        imageUri = "https://cards.scryfall.io/normal/front/2/f/2f2b15f1-56f3-4410-a710-fd7f63d5e499.jpg?1797259602"
    }
}
