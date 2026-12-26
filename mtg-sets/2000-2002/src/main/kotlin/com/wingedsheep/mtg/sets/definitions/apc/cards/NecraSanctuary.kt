package com.wingedsheep.mtg.sets.definitions.apc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val NecraSanctuary = card("Necra Sanctuary") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment"
    oracleText = "At the beginning of your upkeep, if you control a green or white permanent, target player loses 1 " +
        "life. If you control a green permanent and a white permanent, that player loses 3 life instead."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        val first = Conditions.YouControl(GameObjectFilter.Permanent.withColor(Color.GREEN))
        val second = Conditions.YouControl(GameObjectFilter.Permanent.withColor(Color.WHITE))
        interveningIf = Conditions.Any(first, second)
        val t = target(Targets.Player)
        effect = Effects.If(Conditions.All(first, second),
            Effects.LoseLife(3, t),
            Effects.LoseLife(1, t)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "45"
        artist = "Eric Peterson"
        imageUri = "https://cards.scryfall.io/normal/front/5/a/5a0bf165-d7eb-4ae6-b30a-4e9fd55f401d.jpg?1783945349"
        ruling("2004-10-04", "It can make a player lose 0, 1, or 3 life, but never 4.")
        ruling("2004-10-04", "One permanent that is both white and green will cause the player to be affected by the lose 3 life portion.")
    }
}
