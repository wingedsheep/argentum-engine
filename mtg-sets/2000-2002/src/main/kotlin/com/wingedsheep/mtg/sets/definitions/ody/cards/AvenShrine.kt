package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AvenShrine = card("Aven Shrine") {
    manaCost = "{1}{W}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "Whenever a player casts a spell, that player gains X life, where X is the number of cards in all " +
        "graveyards with the same name as that spell."

    triggeredAbility {
        trigger = Triggers.anyPlayer.casts()
        effect = Effects.GainLife(
            DynamicAmounts.count(
                Player.Each, Zone.GRAVEYARD, GameObjectFilter.Any.sharingNameWith(EffectTarget.TriggeringEntity)
            ),
            EffectTarget.PlayerRef(Player.TriggeringPlayer)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "9"
        artist = "Wayne England"
        imageUri = "https://cards.scryfall.io/normal/front/9/8/9890be7f-35af-43b7-b255-25be4ff20dc0.jpg?1783945282"
    }
}
