package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.mechanics.squad
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SpaceMarineDevastator = card("Space Marine Devastator") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Astartes Warrior"
    power = 3
    toughness = 3
    oracleText = "Squad {2} (As an additional cost to cast this spell, you may pay {2} any number of times. When " +
        "this creature enters, create that many tokens that are copies of it.)\n" +
        "Grav-cannon — When this creature enters, destroy up to one target artifact or enchantment."

    squad("{2}")

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter(GameObjectFilter.Artifact or GameObjectFilter.Enchantment), optional = true)
        effect = Effects.Destroy(t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "14"
        artist = "Games Workshop"
        imageUri = "https://cards.scryfall.io/normal/front/4/a/4a821438-2b60-421e-9fd2-3ce3ec958eb7.jpg?1783920945"
        ruling("2022-10-07", "The tokens created by the squad ability aren't \"cast,\" so any abilities that trigger when a spell is cast won't trigger for the copies.")
        ruling("2022-10-07", "You may pay the squad cost any number of times. You will get a token that is a copy of that permanent for each time you paid the squad cost.")
        ruling("2022-10-07", "If, for some reason, the creature doesn't have the squad ability when it's on the battlefield, the ability won't trigger, even if you've paid the squad cost one or more times.")
        ruling("2022-10-07", "If the spell is countered, the squad ability will not trigger, and no tokens will be created.")
    }
}
