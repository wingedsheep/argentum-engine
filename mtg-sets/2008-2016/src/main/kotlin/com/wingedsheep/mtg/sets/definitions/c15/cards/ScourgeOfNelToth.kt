package com.wingedsheep.mtg.sets.definitions.c15.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.MayCastSelfFromZones

val ScourgeOfNelToth = card("Scourge of Nel Toth") {
    manaCost = "{5}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Zombie Dragon"
    power = 6
    toughness = 6
    oracleText = "Flying\n" +
        "You may cast this creature from your graveyard by paying {B}{B} and sacrificing two creatures " +
        "rather than paying its mana cost."

    keywords(Keyword.FLYING)

    staticAbility {
        ability = MayCastSelfFromZones(
            zones = listOf(Zone.GRAVEYARD),
            alternativeManaCost = ManaCost.parse("{B}{B}"),
            additionalCost = Costs.additional.SacrificePermanent(GameObjectFilter.Creature, count = 2),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "21"
        artist = "Mark Winters"
        flavorText = "\"May all the cairns of Jund be toppled.\"\n—Meren of Clan Nel Toth"
        imageUri = "https://cards.scryfall.io/normal/front/f/c/fc0647d4-ec7a-4c92-bf54-3a17e2bb0c23.jpg?1783938113"
        ruling("2015-11-04", "Casting Scourge of Nel Toth from your graveyard by paying the alternative cost doesn’t change when you can cast it. You can cast it only at the normal time you could cast a creature spell.")
        ruling("2015-11-04", "If you cast Scourge of Nel Toth from your graveyard, it is a spell and can be countered.")
        ruling("2015-11-04", "As soon as you start to cast Scourge of Nel Toth from your graveyard, it moves to the stack. At that point, it’s too late for an opponent to prevent you from casting it by removing it from your graveyard. It’s also too late for players to try to destroy the creatures you sacrifice to pay for the spell.")
    }
}
