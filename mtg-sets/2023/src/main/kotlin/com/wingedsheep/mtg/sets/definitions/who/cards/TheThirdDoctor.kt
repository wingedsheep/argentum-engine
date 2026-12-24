package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.effects.EffectChoice
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player

val TheThirdDoctor = card("The Third Doctor") {
    manaCost = "{2}{G}{U}"
    colorIdentity = "UG"
    typeLine = "Legendary Creature — Time Lord Doctor"
    power = 2
    toughness = 2
    oracleText = "Trample\n" +
        "The Third Doctor gets +1/+1 for each noncreature token you control.\n" +
        "When The Third Doctor enters, create your choice of a Clue token, a Food token, or a Treasure token."

    keywords(Keyword.TRAMPLE)

    staticAbility {
        ability = GrantDynamicStats(powerBonus = DynamicAmounts.battlefield(Player.You, (GameObjectFilter.Permanent and GameObjectFilter.Noncreature).token()).count(), toughnessBonus = DynamicAmounts.battlefield(Player.You, (GameObjectFilter.Permanent and GameObjectFilter.Noncreature).token()).count(), filter = GroupFilter.source())
    }

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.ChooseAction(listOf(
            EffectChoice("Clue", Effects.Investigate()),
            EffectChoice("Food", Effects.CreateFood()),
            EffectChoice("Treasure", Effects.CreateTreasure())
        ))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "162"
        artist = "Ekaterina Burmak"
        flavorText = "\"It's rather a pity, in a way. Now the universe is down to 699 wonders.\""
        imageUri = "https://cards.scryfall.io/normal/front/2/9/2934f5e5-2274-4de7-a8c7-ca034f1fec29.jpg?1783914621"
        ruling("2023-10-13", "Unlike other creature types in Magic that are each only one word, the two words \"Time Lord\" represent a single creature subtype. Time Lord is the only two-word creature type.")
        ruling("2023-10-13", "If an effect instructs you to choose a creature type, you may choose Time Lord.")
        ruling("2023-10-13", "Neither \"Time\" nor \"Lord\" are creature types. Some older cards were printed with the subtype \"Lord,\" but all of those cards have updated Oracle card text that removed that type.")
        ruling("2024-11-08", "Food is an artifact type. Even though it appears on some creatures, it's never a creature type.")
        ruling("2024-11-08", "Whatever you do, don't eat the delicious cards.")
        ruling("2024-11-08", "You can't sacrifice a Food to pay multiple costs. For example, you can't sacrifice a Food token to activate its own ability and also to activate Maraleaf Rider's ability.")
    }
}
