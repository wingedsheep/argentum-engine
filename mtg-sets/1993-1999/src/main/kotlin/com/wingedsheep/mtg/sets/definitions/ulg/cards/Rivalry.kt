package com.wingedsheep.mtg.sets.definitions.ulg.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Rivalry = card("Rivalry") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "At the beginning of each player's upkeep, if that player controls more lands than each other " +
        "player, this enchantment deals 2 damage to them."

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.UPKEEP)
        interveningIf = Conditions.PlayerHasMost(
            Player.ActivePlayer, DynamicAmounts.battlefield(Player.You, GameObjectFilter.Land).count(), includeTies = false
         )
        effect = Effects.DealDamage(2, EffectTarget.PlayerRef(Player.ActivePlayer))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "90"
        artist = "Brian Snõddy"
        flavorText = "The goblins revered it; the viashino defended it. Only Urza understood it."
        imageUri = "https://cards.scryfall.io/normal/front/3/b/3b79677b-d5b9-47c7-a5f5-45446d5cddff.jpg?1783946233"
        ruling("2004-10-04", "This ability will only trigger if the player controls more lands at the beginning of upkeep. This condition is checked again at the start of resolution, and if not true, then nothing happens.")
    }
}
