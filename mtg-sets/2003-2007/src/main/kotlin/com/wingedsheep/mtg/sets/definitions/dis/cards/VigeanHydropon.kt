package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.graft
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantAttack
import com.wingedsheep.sdk.scripting.CantBlock

val VigeanHydropon = card("Vigean Hydropon") {
    manaCost = "{1}{G}{U}"
    colorIdentity = "GU"
    typeLine = "Creature — Plant Mutant"
    power = 0
    toughness = 0
    oracleText = "Graft 5 (This creature enters with five +1/+1 counters on it. Whenever another creature enters, " +
        "you may move a +1/+1 counter from this creature onto it.)\n" +
        "This creature can't attack or block."

    graft(5)

    staticAbility {
        ability = CantAttack()
    }

    staticAbility {
        ability = CantBlock()
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "135"
        artist = "Anthony S. Waters"
        flavorText = "Fruits of magic, roots in science."
        imageUri = "https://cards.scryfall.io/normal/front/6/3/6373aedc-4385-4608-bfbc-1937d6528d28.jpg?1783943392"
        ruling("2006-05-01", "Even though this creature can't attack, it doesn't have defender.")
    }
}
