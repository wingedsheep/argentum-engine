package com.wingedsheep.mtg.sets.definitions.mh1.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val RuinationRioter = card("Ruination Rioter") {
    manaCost = "{R}{G}"
    colorIdentity = "GR"
    typeLine = "Creature — Human Berserker"
    power = 2
    toughness = 2
    oracleText = "When this creature dies, you may have it deal damage to any target equal to the number of land cards in your graveyard."

    triggeredAbility {
        trigger = Triggers.self.dies()
        val t = target(Targets.Any)
        effect = Effects.May(Effects.DealDamage(DynamicAmounts.count(Player.You, Zone.GRAVEYARD, GameObjectFilter.Land), t))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "213"
        artist = "Dmitry Burmak"
        flavorText = "\"Those urbanist cobble-roaches won't know what hit them!\""
        imageUri = "https://cards.scryfall.io/normal/front/5/a/5a00ac82-a884-40c4-9d09-3190a1099726.jpg?1783933080"
    }
}
