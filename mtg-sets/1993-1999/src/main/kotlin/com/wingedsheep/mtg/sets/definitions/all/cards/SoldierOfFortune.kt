package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val SoldierOfFortune = card("Soldier of Fortune") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Creature — Human Mercenary"
    power = 1
    toughness = 1
    oracleText = "{R}, {T}: Target player shuffles their library."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{R}"), Costs.Tap)
        val t = target(Targets.Player)
        effect = Effects.ShuffleLibrary(target = t)
        description = "{R}, {T}: Target player shuffles their library."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "80"
        artist = "Douglas Shuler"
        flavorText = "\"Loyalty to coin alone is loyalty nonetheless.\"\n—General Varchild"
        imageUri = "https://cards.scryfall.io/normal/front/3/7/37c05f46-2081-4ebb-a758-894ac040ea2a.jpg?1783947175"
    }
}
