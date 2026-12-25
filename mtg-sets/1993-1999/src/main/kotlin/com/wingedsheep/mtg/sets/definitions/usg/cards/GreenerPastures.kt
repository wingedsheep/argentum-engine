package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GreenerPastures = card("Greener Pastures") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "At the beginning of each player's upkeep, if that player controls more lands than each other " +
        "player, the player creates a 1/1 green Saproling creature token."

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.UPKEEP)
        interveningIf = Conditions.PlayerHasMoreThanEachOtherPlayer(Player.ActivePlayer, DynamicAmounts.count(Player.You, Zone.BATTLEFIELD, GameObjectFilter.Land))
        effect = Effects.CreateToken(
            count = 1,
            power = 1,
            toughness = 1,
            colors = setOf(Color.GREEN),
            creatureTypes = setOf("Saproling"),
            controller = EffectTarget.PlayerRef(Player.ActivePlayer)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "258"
        artist = "Heather Hudson"
        imageUri = "https://cards.scryfall.io/normal/front/5/5/55c3222e-ac18-4f57-9c9e-50deb0a69db3.jpg?1783946315"
        ruling("2004-10-04", "The ability does not trigger unless the player has more lands at the beginning of upkeep. This is checked again on resolution, and if the player does not still have more lands, no token is generated.")
    }
}
