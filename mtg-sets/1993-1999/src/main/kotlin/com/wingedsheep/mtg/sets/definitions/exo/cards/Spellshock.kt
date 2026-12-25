package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Spellshock = card("Spellshock") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "Whenever a player casts a spell, this enchantment deals 2 damage to that player."

    triggeredAbility {
        trigger = Triggers.anyPlayer.casts()
        effect = Effects.DealDamage(2, EffectTarget.PlayerRef(Player.TriggeringPlayer))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "104"
        artist = "Thomas M. Baxa"
        flavorText = "A snap of fingers, a snap of teeth."
        imageUri = "https://cards.scryfall.io/normal/front/5/2/52db2a78-e1c5-4732-a4ee-04b4c540edbe.jpg?1783946507"
        ruling("2004-10-04", "It affects all players, including you.")
    }
}
