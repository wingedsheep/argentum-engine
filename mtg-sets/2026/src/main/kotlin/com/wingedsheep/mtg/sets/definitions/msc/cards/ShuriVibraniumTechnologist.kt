package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.mode
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.ModalEffect

val ShuriVibraniumTechnologist = card("Shuri, Vibranium Technologist") {
    manaCost = "{2}{W/U}"
    colorIdentity = "WU"
    typeLine = "Legendary Creature — Human Artificer Hero"
    power = 2
    toughness = 2
    oracleText = "Vigilance\n" +
        "When Shuri enters, choose one —\n" +
        "• Create a 1/1 colorless Robot Hero artifact creature token with flying.\n" +
        "• Draw a card."

    keywords(Keyword.VIGILANCE)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = ModalEffect.chooseOne(
            mode("Create a 1/1 colorless Robot Hero artifact creature token with flying") {
                effect = Effects.CreateToken(
                            power = 1, toughness = 1, count = 1,
                            creatureTypes = setOf("Robot", "Hero"),
                            keywords = setOf(Keyword.FLYING),
                            artifactToken = true,
                        )
            },
            mode("Draw a card") {
                effect = Effects.DrawCards(1)
            }
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "746"
        artist = "Lauren Brown"
        flavorText = "\"Vibranium is the heart of Wakanda, and I have always been able to feel that heartbeat.\""
        imageUri = "https://cards.scryfall.io/normal/front/3/3/33795ef2-2215-4a69-9127-25ef252db684.jpg?1783903030"
    }
}
