package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBlock
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val FoulFamiliar = card("Foul Familiar") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Spirit"
    power = 3
    toughness = 1
    oracleText = "This creature can't block.\n" +
        "{B}, Pay 1 life: Return this creature to its owner's hand."

    staticAbility {
        ability = CantBlock()
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{B}"), Costs.PayLife(1))
        effect = Effects.Move(EffectTarget.Self, Zone.HAND)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "126"
        artist = "Anson Maddocks"
        flavorText = "\"Serve me, and live forever.\"\n—Lim-Dûl, the Necromancer"
        imageUri = "https://cards.scryfall.io/normal/front/8/b/8bad3541-8e40-4a2f-ac9d-f7b61f3d75a1.jpg?1783947502"
        ruling("2004-10-04", "The ability can only be activated while this card is on the battlefield.")
    }
}
