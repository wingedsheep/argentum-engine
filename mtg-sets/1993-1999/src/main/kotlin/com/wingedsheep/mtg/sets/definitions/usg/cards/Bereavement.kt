package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Bereavement = card("Bereavement") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment"
    oracleText = "Whenever a green creature dies, its controller discards a card."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.withColor(Color.GREEN)).dies()
        effect = Patterns.Hand.discardCards(1, EffectTarget.PlayerRef(Player.TriggeringPlayer))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "117"
        artist = "Andrew Goldhawk"
        flavorText = "\"Grief is as useless as love.\"\n—Gix, Yawgmoth praetor"
        imageUri = "https://cards.scryfall.io/normal/front/0/6/06a1e5f5-a164-4359-bae1-e5dfd4801688.jpg?1783946350"
        ruling("2004-10-04", "If the player has no cards in hand, this has no effect.")
    }
}
