package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Liability = card("Liability") {
    manaCost = "{1}{B}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment"
    oracleText = "Whenever a nontoken permanent is put into a player's graveyard from the battlefield, that player " +
        "loses 1 life."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Permanent.nontoken()).dies()
        effect = Effects.LoseLife(1, EffectTarget.PlayerRef(Player.OwnerOfTriggeringEntity))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "144"
        artist = "Christopher Moeller"
        flavorText = "Gerrard realized that the helpless woman they'd rescued from Rath was nothing of the sort."
        imageUri = "https://cards.scryfall.io/normal/front/0/b/0b07c66d-5f37-4098-b7e6-03e6c684806b.jpg?1783945950"
    }
}
