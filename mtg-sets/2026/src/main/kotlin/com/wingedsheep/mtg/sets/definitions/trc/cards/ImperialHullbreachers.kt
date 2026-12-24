package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.mechanics.squad
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ImperialHullbreachers = card("Imperial Hullbreachers") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Klingon Warrior"
    power = 2
    toughness = 2
    oracleText = "Squad {2} (As an additional cost to cast this spell, you may pay {2} any number of times. When " +
        "this creature enters, create that many tokens that are copies of it.)\n" +
        "Flying\n" +
        "Battle cry (Whenever this creature attacks, each other attacking creature gets +1/+0 until end of " +
        "turn.)"

    squad("{2}")

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.ForEachInGroup(GroupFilter(GameObjectFilter.Creature.attacking(), excludeSelf = true), Effects.ModifyStats(1, 0, EffectTarget.IterationEntity))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "18"
        artist = "Joan Piqué Llorens"
        imageUri = "https://cards.scryfall.io/normal/front/9/0/90b3d401-5585-4a55-9388-fe5153e290e1.jpg?1793196862"
        ruling("2026-10-07", "If, for some reason, the permanent doesn't have the squad ability when it's on the battlefield, the ability won't trigger, even if you've paid the squad cost one or more times.")
        ruling("2026-10-07", "If the spell is countered, the squad ability will not trigger, and no tokens will be created.")
        ruling("2026-10-07", "If the spell resolves but the permanent with squad leaves the battlefield before its squad ability resolves, you'll still create the token copies.")
        ruling("2026-10-07", "You may pay the squad cost any number of times. You will create a token that is a copy of that permanent for each time you paid the squad cost. If you paid the squad cost multiple times, the tokens will all enter the battlefield simultaneously.")
        ruling("2026-10-07", "The tokens created by the squad ability aren't \"cast,\" so any abilities that trigger when a spell is cast won't trigger for the copies.")
    }
}
