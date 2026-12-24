package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val KrugeGenesisSeeker = card("Kruge, Genesis Seeker") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Klingon Officer"
    power = 2
    toughness = 2
    oracleText = "Whenever Kruge attacks, attacking Klingons you control get +1/+1 until end of turn."

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Patterns.Group.modifyStatsForAll(1, 0, GroupFilter(GameObjectFilter.Creature.youControl().withSubtype("Klingon").attacking()))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "165"
        artist = "Flavio Greco Paglia"
        flavorText = "The Genesis Planet was dangerous. It provided Kruge with an amusing thrill."
        imageUri = "https://cards.scryfall.io/normal/front/9/1/9158819b-3961-49b6-a167-fff1a5504b8a.jpg?1785981139"
    }
}
