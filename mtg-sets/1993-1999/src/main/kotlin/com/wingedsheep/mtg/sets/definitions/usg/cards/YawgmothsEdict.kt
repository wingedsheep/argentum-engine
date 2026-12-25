package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val YawgmothsEdict = card("Yawgmoth's Edict") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment"
    oracleText = "Whenever an opponent casts a white spell, that player loses 1 life and you gain 1 life."

    triggeredAbility {
        trigger = Triggers.anOpponent.casts(GameObjectFilter.Any.withColor(Color.WHITE))
        effect = Effects.LoseLife(1, EffectTarget.PlayerRef(Player.TriggeringPlayer)) then Effects.GainLife(1)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "170"
        artist = "Scott Kirschner"
        flavorText = "\"Phyrexia's purity permits no other.\"\n—Xantcha, Phyrexian outcast"
        imageUri = "https://cards.scryfall.io/normal/front/3/f/3f16be4b-4540-476a-b3ac-7442507ed314.jpg?1783946335"
    }
}
