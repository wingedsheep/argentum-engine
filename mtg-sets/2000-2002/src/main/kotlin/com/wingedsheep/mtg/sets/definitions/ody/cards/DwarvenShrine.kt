package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DwarvenShrine = card("Dwarven Shrine") {
    manaCost = "{1}{R}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "Whenever a player casts a spell, this enchantment deals X damage to that player, where X is twice " +
        "the number of cards in all graveyards with the same name as that spell."

    triggeredAbility {
        trigger = Triggers.anyPlayer.casts()
        val copies = DynamicAmounts.count(
            Player.Each, Zone.GRAVEYARD, GameObjectFilter.Any.sharingNameWith(EffectTarget.TriggeringEntity)
        )
        effect = Effects.DealDamage(copies * 2, EffectTarget.PlayerRef(Player.TriggeringPlayer))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "187"
        artist = "Matt Cavotta"
        imageUri = "https://cards.scryfall.io/normal/front/8/5/85197997-5e1a-46ce-8f0d-6da5ce297baf.jpg?1783945232"
    }
}
