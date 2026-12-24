package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.unearthAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val SolemnDoomguide = card("Solemn Doomguide") {
    manaCost = "{3}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Tiefling Cleric"
    power = 4
    toughness = 5
    oracleText = "Flying\n" +
        "Each creature card in your graveyard that's a Cleric, Rogue, Warrior, and/or Wizard has unearth " +
        "{1}{B}. ({1}{B}: Return the card to the battlefield. The creature gains haste. Exile it at the " +
        "beginning of the next end step or if it would leave the battlefield. Unearth only as a sorcery.)"

    keywords(Keyword.FLYING)

    staticAbility {
        ability = GrantActivatedAbility(
            ability = unearthAbility(ManaCost.parse("{1}{B}")),
            filter = GroupFilter(GameObjectFilter.Creature.withAnySubtype("Cleric", "Rogue", "Warrior", "Wizard").ownedByYou()), recipientZone = Zone.GRAVEYARD
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "625"
        artist = "Micah Epstein"
        imageUri = "https://cards.scryfall.io/normal/front/5/a/5a013f6d-e8ac-4fed-8e9f-a616881b0404.jpg?1783922533"
    }
}
