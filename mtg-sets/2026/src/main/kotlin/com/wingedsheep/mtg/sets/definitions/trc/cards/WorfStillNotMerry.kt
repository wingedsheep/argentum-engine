package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.EnteringAttackDefender
import com.wingedsheep.sdk.scripting.references.Player

val WorfStillNotMerry = card("Worf, Still Not Merry") {
    manaCost = "{3}{R}{W}"
    colorIdentity = "WR"
    typeLine = "Legendary Creature — Klingon Warrior Officer"
    power = 5
    toughness = 5
    oracleText = "Whenever Worf attacks, for each attacking non-Faerie creature, create a tapped and attacking 1/1 " +
        "blue Faerie creature token with flying."

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.CreateToken(
            power = 1, toughness = 1, count = DynamicAmounts.battlefield(Player.Each, GameObjectFilter.Creature.attacking().notSubtype(Subtype("Faerie"))).count(),
            creatureTypes = setOf("Faerie"),
            colors = setOf(Color.BLUE),
            keywords = setOf(Keyword.FLYING),
            tapped = true, attacking = true, attackDefender = EnteringAttackDefender.CONTROLLER_CHOOSES,
            imageUri = "https://cards.scryfall.io/normal/front/d/1/d1c0556e-ba3c-4a8e-b704-8eaa7c4dba1c.jpg?1783908591"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "186"
        artist = "Alexander Gering"
        imageUri = "https://cards.scryfall.io/normal/front/b/4/b4902c9d-0608-4a77-bfee-48703bc25c70.jpg?1793187661"
    }
}
