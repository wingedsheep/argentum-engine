package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val NantukoShrine = card("Nantuko Shrine") {
    manaCost = "{1}{G}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "Whenever a player casts a spell, that player creates X 1/1 green Squirrel creature tokens, where " +
        "X is the number of cards in all graveyards with the same name as that spell."

    triggeredAbility {
        trigger = Triggers.anyPlayer.casts()
        val matches = GameObjectFilter.Any.sharingNameWith(EffectTarget.TriggeringEntity)
        effect = Effects.CreateToken(
            count = DynamicAmounts.count(Player.Each, Zone.GRAVEYARD, matches),
            power = 1, toughness = 1,
            colors = setOf(Color.GREEN), creatureTypes = setOf("Squirrel"),
            controller = EffectTarget.PlayerRef(Player.TriggeringPlayer)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "256"
        artist = "Rebecca Guay"
        imageUri = "https://cards.scryfall.io/normal/front/4/b/4b66bab3-ee6f-4f74-bbc1-8099c9c4904b.jpg?1783945214"
    }
}
