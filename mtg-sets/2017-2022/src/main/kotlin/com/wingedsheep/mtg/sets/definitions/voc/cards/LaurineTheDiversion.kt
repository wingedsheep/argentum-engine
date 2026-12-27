package com.wingedsheep.mtg.sets.definitions.voc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.partnerWith
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val LaurineTheDiversion = card("Laurine, the Diversion") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Human Rogue"
    power = 3
    toughness = 3
    oracleText = "Partner with Kamber, the Plunderer (When this creature enters, target player may put Kamber into " +
        "their hand from their library, then shuffle.)\n" +
        "First strike\n" +
        "{2}, Sacrifice an artifact or creature: Goad target creature. (Until your next turn, that " +
        "creature attacks each combat if able and attacks a player other than you if able.)"

    partnerWith("Kamber, the Plunderer")

    keywords(Keyword.FIRST_STRIKE)

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.Sacrifice(GameObjectFilter.CreatureOrArtifact))
        val t = target(TargetFilter.Creature)
        effect = Effects.Goad(t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "25"
        artist = "Andrey Kuzinskiy"
        imageUri = "https://cards.scryfall.io/normal/front/9/0/909b3afa-a836-4b8a-9ceb-67559fe42420.jpg?1783924999"
    }
}
