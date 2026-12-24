package com.wingedsheep.mtg.sets.definitions.yotj.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SapphireCollector = card("Sapphire Collector") {
    manaCost = "{2}{R}"
    colorIdentity = "UR"
    typeLine = "Creature — Human Mercenary"
    power = 3
    toughness = 3
    oracleText = "Prowess\n" +
        "When you cast your second noncreature spell in a turn, conjure a card named Mox Sapphire into " +
        "your hand. This ability triggers only once.\n" +
        "{2}{U}: Target instant or sorcery card in your graveyard gains flashback until end of turn. The " +
        "flashback cost is equal to its mana cost."

    keywords(Keyword.PROWESS)

    triggeredAbility {
        trigger = Triggers.you.castsNth(2, GameObjectFilter.Noncreature)
        triggersOnce = true
        effect = Effects.Conjure("Mox Sapphire")
    }

    activatedAbility {
        cost = Costs.Mana("{2}{U}")
        val t = target(TargetFilter.InstantOrSorceryInYourGraveyard)
        effect = Effects.GrantFlashback(t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "13"
        artist = "Francis Tneh"
        flavorText = "\"Anger punishes the arrogant.\"\n—Amulet inscription"
        imageUri = "https://cards.scryfall.io/normal/front/2/8/28f4b5fe-6b46-4e91-9714-c68b547a56b7.jpg?1793878077"
    }
}
