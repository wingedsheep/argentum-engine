package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val RescuerChwinga = card("Rescuer Chwinga") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Elemental Spirit"
    power = 2
    toughness = 2
    oracleText = "Flash\n" +
        "Natural Shelter — When this creature enters, you may return another permanent you control to its " +
        "owner's hand."

    keywords(Keyword.FLASH)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            val chosen = chooseUpTo(1, gather(GameObjectFilter.Permanent.youControl().notSourceItself()), useTargetingUI = true)
            run(Effects.ReturnToHand(chosen.asTarget))
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "39"
        artist = "Nils Hamm"
        flavorText = "Fortunately for lost travelers, chwingas' curiosity often gets the better of their shyness."
        imageUri = "https://cards.scryfall.io/normal/front/7/3/73b17c29-c796-460b-a0c6-7638fb80e397.jpg?1783922805"
    }
}
