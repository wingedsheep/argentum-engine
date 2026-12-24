package com.wingedsheep.mtg.sets.definitions.cmd.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MartyrsBond = card("Martyr's Bond") {
    manaCost = "{4}{W}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "Whenever this enchantment or another nonland permanent you control is put into a graveyard from " +
        "the battlefield, each opponent sacrifices a permanent of their choice that shares a card type " +
        "with it."

    triggeredAbility {
        trigger = Triggers.self.dies()
        effect = Effects.Sacrifice(
            filter = GameObjectFilter.Permanent.sharingCardTypeWith(EffectTarget.TriggeringEntity),
            target = EffectTarget.PlayerRef(Player.EachOpponent)
        )
    }

    triggeredAbility {
        trigger = Triggers.another(GameObjectFilter.NonlandPermanent.youControl()).dies()
        effect = Effects.Sacrifice(
            filter = GameObjectFilter.Permanent.sharingCardTypeWith(EffectTarget.TriggeringEntity),
            target = EffectTarget.PlayerRef(Player.EachOpponent)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "19"
        artist = "Ryan Pancoast"
        flavorText = "\"Our lives are connected by divine law. The truth of this will be made evident in time.\"\n—Zedruu the Greathearted"
        imageUri = "https://cards.scryfall.io/normal/front/2/f/2ff99e85-bfb7-4c8c-a8e1-3b0618ffe479.jpg?1783941251"
        ruling("2011-09-22", "If Martyr’s Bond and other nonland permanents are put into the graveyard from the battlefield at the same time, Martyr’s Bond will trigger for itself and each of those other nonland permanents.")
        ruling("2011-09-22", "Each opponent must sacrifice only one permanent for each trigger, even if the nonland permanent you controlled that went to the graveyard had multiple types. For example, if an artifact creature you control is put into a graveyard from the battlefield, each opponent sacrifices exactly one artifact or creature, and that permanent doesn’t need to be an artifact creature.")
    }
}
