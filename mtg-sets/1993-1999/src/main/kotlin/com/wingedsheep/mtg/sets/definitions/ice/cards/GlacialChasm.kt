package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.cumulativeUpkeepLife
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantAttack
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.PreventDamage
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val GlacialChasm = card("Glacial Chasm") {
    colorIdentity = ""
    typeLine = "Land"
    oracleText = "Cumulative upkeep—Pay 2 life. (At the beginning of your upkeep, put an age counter on this " +
        "permanent, then sacrifice it unless you pay its upkeep cost for each age counter on it.)\n" +
        "When this land enters, sacrifice a land.\n" +
        "Creatures you control can't attack.\n" +
        "Prevent all damage that would be dealt to you."

    cumulativeUpkeepLife(2)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.SacrificeOwn(GameObjectFilter.Land)
    }

    staticAbility {
        ability = CantAttack(GroupFilter.AllCreaturesYouControl)
    }

    replacementEffect(
        PreventDamage(
            amount = null,
            appliesTo = EventPattern.DamageEvent(recipient = Recipient.You)
        )
    )

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "353"
        artist = "Liz Danforth"
        imageUri = "https://cards.scryfall.io/normal/front/3/d/3d23f800-7a6f-40e3-b242-9f5955e47a75.jpg?1783947452"
        ruling("2008-08-01", "When Glacial Chasm's \"enters\" ability resolves, if you don't control any other lands, you must sacrifice Glacial Chasm itself.")
    }
}
