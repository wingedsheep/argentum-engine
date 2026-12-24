package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility

val NecronMonolith = card("Necron Monolith") {
    manaCost = "{7}"
    colorIdentity = ""
    typeLine = "Artifact — Vehicle"
    power = 7
    toughness = 7
    oracleText = "Flying, indestructible\n" +
        "Eternity Gate — Whenever this Vehicle attacks, mill three cards. For each creature card milled " +
        "this way, create a 2/2 black Necron Warrior artifact creature token.\n" +
        "Crew 4 (Tap any number of creatures you control with total power 4 or more: This Vehicle becomes " +
        "an artifact creature until end of turn.)"

    keywords(Keyword.FLYING, Keyword.INDESTRUCTIBLE)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.Pipeline {
            val creatures = filter(mill(3), GameObjectFilter.Creature)
            run(Effects.CreateToken(
                    power = 2, toughness = 2, count = creatures.count,
                    creatureTypes = setOf("Necron", "Warrior"),
                    colors = setOf(Color.BLACK),
                    artifactToken = true,
                imageUri = "https://cards.scryfall.io/normal/front/0/b/0b7f1064-04aa-4b32-adc5-f7733e056287.jpg?1783920661"
            ))
        }
    }

    keywordAbility(KeywordAbility.crew(4))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "161"
        artist = "Anthony Devine"
        imageUri = "https://cards.scryfall.io/normal/front/9/b/9b1ecad3-8cec-4a18-9401-6eebc7feeacc.jpg?1783920816"
    }
}
