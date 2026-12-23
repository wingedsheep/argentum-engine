package com.wingedsheep.mtg.sets.definitions.c20.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantFlashToSpellType
import com.wingedsheep.sdk.scripting.PlayersCantCastSpells
import com.wingedsheep.sdk.scripting.references.Player

val TidalBarracuda = card("Tidal Barracuda") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Fish"
    power = 3
    toughness = 4
    oracleText = "Any player may cast spells as though they had flash.\n" +
        "Your opponents can't cast spells during your turn."

    staticAbility {
        ability = GrantFlashToSpellType(filter = GameObjectFilter.Any, controllerOnly = false)
    }

    staticAbility {
        ability = PlayersCantCastSpells(affected = Player.EachOpponent, condition = Conditions.IsYourTurn)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "39"
        artist = "Uriah Voth"
        flavorText = "It lurks in the spaces between moments."
        imageUri = "https://cards.scryfall.io/normal/front/a/a/aacdf4c2-9bc8-400a-8ffc-d6597d8d7da9.jpg?1783931218"
        ruling("2020-04-17", "If an effect says that an opponent may cast a spell during your turn, Tidal Barracuda’s restriction overrules that permission.")
        ruling("2020-04-17", "Tidal Barracuda’s first ability doesn’t grant flash to any objects. It just changes when spells can be cast.")
        ruling("2020-04-17", "Tidal Barracuda’s abilities apply only while Tidal Barracuda is on the battlefield. Notably, its first ability doesn’t apply to Tidal Barracuda as you’re casting it.")
        ruling("2020-04-17", "Your opponents can still activate abilities during your turn.")
        ruling("2020-04-17", "Once a player announces that they’re casting a spell, players can’t try to remove Tidal Barracuda to make it so that spell couldn’t be cast at that time. Spells cast as though they had flash will still resolve if able, even if Tidal Barracuda is no longer on the battlefield at that time.")
    }
}
