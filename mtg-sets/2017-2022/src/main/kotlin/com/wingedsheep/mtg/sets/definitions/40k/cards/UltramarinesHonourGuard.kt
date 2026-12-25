package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.mechanics.squad
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val UltramarinesHonourGuard = card("Ultramarines Honour Guard") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Astartes Warrior"
    power = 2
    toughness = 2
    oracleText = "Squad {2} (As an additional cost to cast this spell, you may pay {2} any number of times. When " +
        "this creature enters, create that many tokens that are copies of it.)\n" +
        "Other creatures you control get +1/+1."

    squad("{2}")

    staticAbility {
        ability = ModifyStats(1, 1, GroupFilter.OtherCreaturesYouControl)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "18★"
        artist = "Games Workshop"
        imageUri = "https://cards.scryfall.io/normal/front/0/7/07114048-6fab-4d73-850e-1f0158a04e7d.jpg?1783920940"
        ruling("2022-10-07", "The tokens created by the squad ability aren't \"cast,\" so any abilities that trigger when a spell is cast won't trigger for the copies.")
        ruling("2022-10-07", "If the spell is countered, the squad ability will not trigger, and no tokens will be created.")
        ruling("2022-10-07", "You may pay the squad cost any number of times. You will get a token that is a copy of that permanent for each time you paid the squad cost.")
        ruling("2022-10-07", "If, for some reason, the creature doesn't have the squad ability when it's on the battlefield, the ability won't trigger, even if you've paid the squad cost one or more times.")
    }
}
