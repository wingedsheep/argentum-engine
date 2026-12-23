package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val Reparations = card("Reparations") {
    manaCost = "{1}{W}{U}"
    colorIdentity = "WU"
    typeLine = "Enchantment"
    oracleText = "Whenever an opponent casts a spell that targets you or a creature you control, you may draw a card."

    triggeredAbility {
        trigger = Triggers.anOpponent.casts(
            GameObjectFilter.Any.targetsPlayer(Player.You) or
                GameObjectFilter.Any.targetsMatching(GameObjectFilter.Creature.youControl())
        )
        effect = Effects.May(Effects.DrawCards(1))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "278"
        artist = "Douglas Shuler"
        flavorText = "\"Sorry I burned down your village. Here's some gold.\""
        imageUri = "https://cards.scryfall.io/normal/front/0/a/0a9edf28-79c0-42a5-af0f-6df9c3a1f546.jpg?1783947049"
    }
}
