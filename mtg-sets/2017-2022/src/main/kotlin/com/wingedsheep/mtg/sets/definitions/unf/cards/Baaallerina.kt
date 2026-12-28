package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.model.StickerKind
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Baaallerina = card("Baaallerina") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Sheep Performer"
    power = 3
    toughness = 3
    oracleText = "Flying\n" +
        "When this creature enters, you may put a name sticker on a nonland permanent you own.\n" +
        "{2}{U}: Another target creature with a name sticker on it gains flying until end of turn."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.PutSticker(StickerKind.NAME)
    }

    activatedAbility {
        cost = Costs.Mana("{2}{U}")
        val creature = target(TargetFilter.OtherCreature.withSticker(StickerKind.NAME))
        effect = Effects.GrantKeyword(Keyword.FLYING, creature)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "35"
        artist = "April Prime"
        flavorText = "Cute as a mutton."
        imageUri = "https://cards.scryfall.io/normal/front/d/b/db5b2911-5b22-4847-a570-c16ce719d9b4.jpg?1783920601"
    }
}
