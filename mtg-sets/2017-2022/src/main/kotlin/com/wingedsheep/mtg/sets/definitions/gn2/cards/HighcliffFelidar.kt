package com.wingedsheep.mtg.sets.definitions.gn2.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.scripting.effects.CollectionFilter
import com.wingedsheep.sdk.scripting.references.Player

val HighcliffFelidar = card("Highcliff Felidar") {
    manaCost = "{5}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Cat Beast"
    power = 5
    toughness = 5
    oracleText = "Vigilance\n" +
        "When this creature enters, for each opponent, choose a creature with the greatest power among creatures that player controls. Destroy those creatures."

    keywords(Keyword.VIGILANCE)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            val chosen = collectFrom(Player.EachOpponent) {
                val creatures = gather(GameObjectFilter.Creature.youControl())
                val greatest = filter(creatures, CollectionFilter.GreatestPower)
                chooseExactly(1, greatest, chooser = Chooser.SourceController, prompt = "Choose a creature to destroy")
            }
            destroy(chosen)
        }
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "1"
        artist = "Kimonas Theodossiou"
        flavorText = "Once the felidar has marked you as prey, there's no point in running."
        imageUri = "https://cards.scryfall.io/normal/front/e/c/ecbeac44-9392-4522-8ff5-87079386bd0a.jpg?1783931668"
    }
}
