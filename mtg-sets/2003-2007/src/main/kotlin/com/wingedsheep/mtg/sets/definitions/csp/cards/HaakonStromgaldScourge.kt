package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.MayCastFromGraveyard
import com.wingedsheep.sdk.scripting.MayCastSelfFromZones
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val HaakonStromgaldScourge = card("Haakon, Stromgald Scourge") {
    manaCost = "{1}{B}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Creature — Zombie Knight"
    power = 3
    toughness = 3
    oracleText = "You may cast this card from your graveyard, but not from anywhere else.\n" +
        "As long as Haakon is on the battlefield, you may cast Knight spells from your graveyard.\n" +
        "When Haakon dies, you lose 2 life."

    spell {
        castOnlyIf(Conditions.SourceInZone(Zone.GRAVEYARD))
    }

    staticAbility {
        ability = MayCastSelfFromZones(zones = listOf(Zone.GRAVEYARD))
    }

    staticAbility {
        ability = MayCastFromGraveyard(filter = GameObjectFilter.Any.withSubtype("Knight"))
    }

    triggeredAbility {
        trigger = Triggers.self.dies()
        effect = Effects.LoseLife(2, EffectTarget.Controller)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "61"
        artist = "Mark Zug"
        imageUri = "https://cards.scryfall.io/normal/front/1/0/10a7101e-e6c7-40d6-82cb-daa84701d1f8.jpg?1783943349"
        ruling("2006-07-15", "While Haakon is in your graveyard, you may cast it. This follows the normal rules and timing for casting a creature spell; the only difference is what zone Haakon is being cast from. The spell goes on the stack. You have to pay Haakon's mana cost and any applicable additional costs. The same applies for Knight cards you cast from your graveyard while Haakon is on the battlefield.")
        ruling("2006-07-15", "Haakon can't be cast from your hand. It can't be cast from any zone other than your graveyard, even if an effect such as that of Spelljack or Muse Vessel would otherwise allow you to.")
    }
}
