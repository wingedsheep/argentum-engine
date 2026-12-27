package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val YukoraThePrisoner = card("Yukora, the Prisoner") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Creature — Demon Spirit"
    power = 5
    toughness = 5
    oracleText = "When Yukora leaves the battlefield, sacrifice all non-Ogre creatures you control."

    triggeredAbility {
        trigger = Triggers.self.leaves()
        effect = Effects.SacrificeAll(GameObjectFilter.Creature.notSubtype(Subtype("Ogre")).youControl())
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "90"
        artist = "Tony Szczudlo"
        flavorText = "It took ninety-nine monks to weave the spell that trapped Yukora. Upon the death of the ninety-nine, the spell was broken, and the demon returned to the mortal world seeking vengeance for its imprisonment."
        imageUri = "https://cards.scryfall.io/normal/front/5/4/54aeca31-1175-4d2d-adc3-e3682d7e9e07.jpg?1783944193"
    }
}
