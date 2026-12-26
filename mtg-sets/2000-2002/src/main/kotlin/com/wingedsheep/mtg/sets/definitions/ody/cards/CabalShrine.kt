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

val CabalShrine = card("Cabal Shrine") {
    manaCost = "{1}{B}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment"
    oracleText = "Whenever a player casts a spell, that player discards X cards, where X is the number of cards in " +
        "all graveyards with the same name as that spell."

    triggeredAbility {
        trigger = Triggers.anyPlayer.casts()
        val count = DynamicAmounts.count(
            Player.Each, Zone.GRAVEYARD, GameObjectFilter.Any.sharingNameWith(EffectTarget.TriggeringEntity)
        )
        effect = Effects.Discard(count, EffectTarget.PlayerRef(Player.TriggeringPlayer))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "121"
        artist = "Ben Thompson"
        imageUri = "https://cards.scryfall.io/normal/front/d/d/dd376a52-5dfd-49f3-a520-537cd4527439.jpg?1783945251"
    }
}
