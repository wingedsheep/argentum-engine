package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val GuildswornProwler = card("Guildsworn Prowler") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Tiefling Rogue Assassin"
    power = 2
    toughness = 1
    oracleText = "Deathtouch\n" +
        "When this creature dies, if it wasn't blocking, draw a card."

    keywords(Keyword.DEATHTOUCH)

    triggeredAbility {
        trigger = Triggers.self.dies()
        interveningIf = Conditions.Not(Conditions.SourceMatches(GameObjectFilter.Creature.blocking()))
        effect = Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "130"
        artist = "Fariba Khamseh"
        flavorText = "\"Of course it's part of my plan. Who do you think started the bar fight?\""
        imageUri = "https://cards.scryfall.io/normal/front/d/7/d7efb10f-c760-431c-8ac6-904965d850dc.jpg?1783922760"
    }
}
