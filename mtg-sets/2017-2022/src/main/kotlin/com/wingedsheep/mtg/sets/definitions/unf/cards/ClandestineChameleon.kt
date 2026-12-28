package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ShareStickerAbilities
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ClandestineChameleon = card("Clandestine Chameleon") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Lizard Guest"
    power = 4
    toughness = 3
    oracleText = "When Clandestine Chameleon enters, you get {TK}{TK}, then you may put a sticker on a nonland permanent you own.\n" +
        "Clandestine Chameleon has all abilities of ability stickers on other permanents you own and cards in your graveyard."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.AddCounters(CounterType.TICKET, 2, EffectTarget.Controller) then
            Effects.PutSticker()
    }

    staticAbility { ability = ShareStickerAbilities() }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "134"
        artist = "Dave Greco"
        imageUri = "https://cards.scryfall.io/normal/front/e/7/e7c7254a-68fd-4841-9f88-ebf54d5e9731.jpg?1783920556"
        ruling("2022-10-07", "As ability stickers are added to other permanents you own or cards in your graveyard, Clandestine Chameleon will gain the corresponding abilities. Similarly, Clandestine Chameleon will lose abilities as those stickers are removed or those permanents and/or cards go to zones other than the battlefield or graveyard.")
        ruling("2022-10-07", "Although Clandestine Chameleon has the abilities of ability stickers on other permanents you own and cards in your graveyard, it is not stickered unless there’s actually a sticker on it.")
        ruling("2022-10-07", "It doesn’t matter if the permanent or card with the ability sticker has lost the ability due to another effect. As long as it still has the sticker on it, Clandestine Chameleon will have the ability of that sticker anyway.")
    }
}
