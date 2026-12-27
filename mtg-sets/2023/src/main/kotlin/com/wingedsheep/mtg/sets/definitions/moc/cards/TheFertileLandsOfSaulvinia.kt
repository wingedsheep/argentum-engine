package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.dsl.VariantEffects
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.AdditionalManaOnSourceTap
import com.wingedsheep.sdk.scripting.GameObjectFilter

val TheFertileLandsOfSaulvinia = card("The Fertile Lands of Saulvinia") {
    colorIdentity = ""
    typeLine = "Plane — Antausia"
    oracleText = "Whenever a player taps a land for mana, that player adds one mana of any type that land produced.\nWhenever chaos ensues, reveal cards from the top of your planar deck until you reveal a plane card. Chaos ensues on that plane. Then put all cards revealed this way on the bottom of your planar deck in any order."

    staticAbility {
        ability = AdditionalManaOnSourceTap(sourceFilter = GameObjectFilter.Land, color = null)
    }

    triggeredAbility {
        trigger = VariantTriggers.chaos()
        effect = VariantEffects.chaosOnNextPlane()
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "50"
        artist = "Lorenzo Lanfranconi"
        imageUri = "https://cards.scryfall.io/normal/front/f/e/fe2e52fb-4633-46c1-a48a-cde89d709e07.jpg?1783917279"
        ruling("2023-04-14", "“Chaos ensues on that plane” means that plane card’s chaos ability will trigger. The chaos ability of the current plane (namely, The Fertile Lands of Saulvinia) won’t trigger.")
    }
}
