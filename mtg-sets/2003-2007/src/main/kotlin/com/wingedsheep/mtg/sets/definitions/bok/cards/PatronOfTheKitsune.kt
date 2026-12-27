package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility

val PatronOfTheKitsune = card("Patron of the Kitsune") {
    manaCost = "{4}{W}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Spirit"
    power = 5
    toughness = 6
    oracleText = "Fox offering (You may cast this spell any time you could cast an instant by sacrificing a Fox and paying the difference in mana costs between this and the sacrificed Fox. Mana cost includes color.)\n" +
        "Whenever a creature attacks, you may gain 1 life."

    keywordAbility(KeywordAbility.offering("Fox"))

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature).attacks()
        effect = Effects.May(Effects.GainLife(1))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "19"
        artist = "Ben Thompson"
        imageUri = "https://cards.scryfall.io/normal/front/1/0/102ee72e-5fb8-4059-9dfa-98004e222c27.jpg?1783944211"
        ruling("2005-02-01", "You may gain life when any creatures are declared as attackers, not just for attacking creatures you control.")
        ruling("2005-02-01", "You may gain one life per attacking creature when the ability resolves during each declare attackers step.")
    }
}
