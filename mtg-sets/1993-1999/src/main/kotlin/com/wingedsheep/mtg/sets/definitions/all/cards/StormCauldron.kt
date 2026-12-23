package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantAdditionalLandDrop
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val StormCauldron = card("Storm Cauldron") {
    manaCost = "{5}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "Each player may play an additional land during each of their turns.\n" +
        "Whenever a land is tapped for mana, return it to its owner's hand."

    staticAbility {
        ability = GrantAdditionalLandDrop(affected = Player.Each)
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Land).tappedForMana()
        effect = Effects.ReturnToHand(EffectTarget.TriggeringEntity)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "134"
        artist = "Dan Frazier"
        imageUri = "https://cards.scryfall.io/normal/front/1/f/1f68b531-a3f2-4830-b170-fb8a1195c149.jpg?1783947159"
        ruling("2004-10-04", "If a land is tapped for mana and sacrificed all in one action, it goes to the graveyard before the Cauldron can return it to the player’s hand.")
        ruling("2004-10-04", "If a land is tapped for mana, it is returned to its owner’s hand as a triggered ability.")
        ruling("2004-10-04", "Having multiples of these on the battlefield means you can play an additional land for each one.")
    }
}
