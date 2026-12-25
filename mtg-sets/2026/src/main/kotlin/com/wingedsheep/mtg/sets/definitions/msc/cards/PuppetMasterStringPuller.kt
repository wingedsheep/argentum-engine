package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val PuppetMasterStringPuller = card("Puppet Master, String Puller") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Human Artificer Villain"
    power = 2
    toughness = 4
    oracleText = "Whenever you attack, goad target creature an opponent controls. It can't block this turn. (Until " +
        "your next turn, that creature attacks each combat if able and attacks a player other than you if " +
        "able.)\n" +
        "Whenever one or more goaded creatures deal combat damage to one of your opponents, create a " +
        "Treasure token."

    triggeredAbility {
        trigger = Triggers.you.attacks()
        val t = target(TargetFilter.CreatureOpponentControls)
        effect = Effects.Goad(t) then Effects.CantBlock(t)
    }

    triggeredAbility {
        trigger = Triggers.oneOrMore(GameObjectFilter.Creature.goaded()).dealCombatDamageToAnOpponent(anyController = true)
        effect = Effects.CreateTreasure()
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "59"
        artist = "John Tyler Christopher"
        imageUri = "https://cards.scryfall.io/normal/front/a/b/ab888daa-1161-4917-bca0-efd5c430b2d9.jpg?1783903279"
    }
}
