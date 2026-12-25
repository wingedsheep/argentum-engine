package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination

val ThePromiseOfKahless = card("The Promise of Kahless") {
    manaCost = "{4}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "You may sacrifice a Klingon or Warrior. If you do, return all other Klingon and Warrior creature " +
        "cards from your graveyard to the battlefield."

    spell {
        effect = Effects.Pipeline {
            val choices = gather(GameObjectFilter.Permanent.youControl().withAnySubtype("Klingon", "Warrior"))
            val offered = chooseUpTo(1, choices, prompt = "You may sacrifice a Klingon or Warrior", useTargetingUI = true)
            ifNotEmpty(offered) {
                sacrifice(offered)
                val fallen = gather(Zone.GRAVEYARD, filter = GameObjectFilter.Creature.withAnySubtype("Klingon", "Warrior"))
                move(exclude(fallen, offered), CardDestination.ToZone(Zone.BATTLEFIELD))
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "61"
        artist = "Zezhou Chen"
        flavorText = "\"I will go now to Sto-Vo-Kor. But I promise one day I will return.\" Kahless pointed to a star in the sky. \"Look for me there, on that point of light.\""
        imageUri = "https://cards.scryfall.io/normal/front/a/8/a88d16b6-c241-48a4-b35a-c219b4bfd750.jpg?1793196907"
    }
}
