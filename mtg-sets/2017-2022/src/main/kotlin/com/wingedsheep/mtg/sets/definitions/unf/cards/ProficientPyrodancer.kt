package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.model.StickerKind
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ProficientPyrodancer = card("Proficient Pyrodancer") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Human Performer"
    power = 2
    toughness = 3
    oracleText = "When this creature enters, you may put an art sticker on a nonland permanent you own.\n" +
        "{2}{R}: Another target creature with an art sticker on it gets +2/+0 and gains menace until end of turn."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.PutSticker(StickerKind.ART)
    }

    activatedAbility {
        cost = Costs.Mana("{2}{R}")
        val creature = target(TargetFilter.OtherCreature.withSticker(StickerKind.ART))
        effect = Effects.ModifyStats(2, 0, creature) then
            Effects.GrantKeyword(Keyword.MENACE, creature)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "120"
        artist = "John Thacker"
        flavorText = "When she performed, she was on fire, but in a good way."
        imageUri = "https://cards.scryfall.io/normal/front/9/e/9e10062a-4406-478d-a594-0be78a982c76.jpg?1783920563"
    }
}
