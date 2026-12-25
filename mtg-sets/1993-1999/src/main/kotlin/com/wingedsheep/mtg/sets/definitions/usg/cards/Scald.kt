package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Scald = card("Scald") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "Whenever a player taps an Island for mana, this enchantment deals 1 damage to that player."

    triggeredAbility {
        trigger = Triggers.anyPlayer.tapsLandForMana(GameObjectFilter.Land.withSubtype("Island"))
        effect = Effects.DealDamage(1, EffectTarget.PlayerRef(Player.TriggeringPlayer))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "211"
        artist = "Adam Rex"
        flavorText = "\"Shiv may be surrounded by water, but the mountains go far deeper.\"\n—Fire Eye, viashino bey"
        imageUri = "https://cards.scryfall.io/normal/front/5/f/5ff97d4b-301f-4ade-a6df-2667dff566c2.jpg?1783946326"
    }
}
