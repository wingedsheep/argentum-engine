package com.wingedsheep.mtg.sets.definitions.sth.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SacredGround = card("Sacred Ground") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "Whenever a spell or ability an opponent controls causes a land to be put into your graveyard from " +
        "the battlefield, return that card to the battlefield."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Land.ownedByYou()).dies(movedByOpponentEffect = true)
        effect = Effects.PutOntoBattlefield(EffectTarget.TriggeringEntity, fromZone = Zone.GRAVEYARD)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "12"
        artist = "Terese Nielsen"
        flavorText = "\"That which knows itself cannot be shaped to another's will.\"\n—Oracle *en*-Vec"
        imageUri = "https://cards.scryfall.io/normal/front/3/7/37ae4b01-a9c1-4eec-9204-78cb2508e0df.jpg?1783946573"
    }
}
