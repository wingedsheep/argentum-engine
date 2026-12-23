package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.cumulativeUpkeep
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ColdSnap = card("Cold Snap") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "Cumulative upkeep {2} (At the beginning of your upkeep, put an age counter on this permanent, " +
        "then sacrifice it unless you pay its upkeep cost for each age counter on it.)\n" +
        "At the beginning of each player's upkeep, this enchantment deals damage to that player equal to " +
        "the number of snow lands they control."

    cumulativeUpkeep(ManaCost.parse("{2}"))

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.UPKEEP)
        effect = Effects.DealDamage(
            DynamicAmounts.battlefield(Player.ActivePlayer, GameObjectFilter.Land.snow()).count(),
            EffectTarget.PlayerRef(Player.ActivePlayer)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "17"
        artist = "Randy Gallegos"
        flavorText = "Who knows from whence the winter comes?"
        imageUri = "https://cards.scryfall.io/normal/front/8/1/81b87a58-b20c-4f38-afa3-59d398195740.jpg?1783947527"
    }
}
