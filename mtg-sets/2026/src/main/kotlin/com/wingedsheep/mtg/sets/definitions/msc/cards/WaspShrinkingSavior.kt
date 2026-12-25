package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val WaspShrinkingSavior = card("Wasp, Shrinking Savior") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Creature — Human Hero"
    power = 1
    toughness = 3
    oracleText = "Flying\n" +
        "Whenever Wasp attacks, up to one other target creature gets -3/-0 until your next turn. Then draw " +
        "a card for each creature with power less than 0 on the battlefield."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        val t = target(TargetFilter.Creature.other(), optional = true)
        effect = Effects.ModifyStats(-3, 0, t, Duration.UntilYourNextTurn) then
            Effects.DrawCards(DynamicAmounts.battlefield(Player.Each, GameObjectFilter.Creature.powerAtMost(-1)).count())
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "646"
        artist = "Ryan Pancoast"
        flavorText = "\"I guess someone needs a little more negative reinforcement.\""
        imageUri = "https://cards.scryfall.io/normal/front/a/d/ad66392c-f117-4dfd-8ea1-86291e7e4ce5.jpg?1783903065"
    }
}
