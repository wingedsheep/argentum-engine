package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val StickTogether = card("Stick Together") {
    manaCost = "{3}{W}{W}"
    colorIdentity = "W"
    typeLine = "Sorcery"
    oracleText = "Each player chooses a party from among creatures they control, then sacrifices the rest. (To " +
        "choose a party, choose up to one each of Cleric, Rogue, Warrior, and Wizard.)"

    spell {
        effect = Effects.Pipeline {
            val creatures = gather(GameObjectFilter.Creature)
            val party = chooseOnePerCategory(creatures, listOf(GameObjectFilter.Creature.withSubtype("Cleric"), GameObjectFilter.Creature.withSubtype("Rogue"), GameObjectFilter.Creature.withSubtype("Warrior"), GameObjectFilter.Creature.withSubtype("Wizard")), distinctPicks = true, optional = true)
            sacrifice(exclude(creatures, party))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "611"
        artist = "Dave Greco"
        imageUri = "https://cards.scryfall.io/normal/front/a/0/a0870aef-cae2-4670-a866-28cad523ca39.jpg?1783922540"
    }
}
