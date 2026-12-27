package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val YomijiWhoBarsTheWay = card("Yomiji, Who Bars the Way") {
    manaCost = "{5}{W}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Spirit"
    power = 4
    toughness = 4
    oracleText = "Whenever a legendary permanent other than Yomiji is put into a graveyard from the battlefield, return that card to its owner's hand."

    triggeredAbility {
        trigger = Triggers.another(GameObjectFilter.Permanent.legendary()).dies()
        effect = Effects.Move(EffectTarget.TriggeringEntity, Zone.HAND, fromZone = Zone.GRAVEYARD)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "30"
        artist = "Hideaki Takamura"
        flavorText = "\"As I died, I rejoiced. I would see my family again. But then I woke up back on the battlefield. Back in Kamigawa. Back in hell.\"\n—Kenzo the Hardhearted"
        imageUri = "https://cards.scryfall.io/normal/front/f/6/f611af49-3c59-4365-a398-93f7e05ff0d0.jpg?1783944208"
        ruling("2005-02-01", "Yomiji's ability triggers whenever any legendary permanent is put into a graveyard from the battlefield, not just legendary creatures.")
        ruling("2005-02-01", "Yomiji's ability triggers even if Yomiji is going to the graveyard at the same time as the other legendary permanent.")
    }
}
