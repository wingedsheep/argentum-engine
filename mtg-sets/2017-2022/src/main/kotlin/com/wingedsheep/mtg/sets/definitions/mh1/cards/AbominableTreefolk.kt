package com.wingedsheep.mtg.sets.definitions.mh1.cards

import com.wingedsheep.sdk.core.AbilityFlag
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

val AbominableTreefolk = card("Abominable Treefolk") {
    manaCost = "{2}{G}{U}"
    colorIdentity = "GU"
    typeLine = "Snow Creature — Treefolk"
    oracleText = "Trample\n" +
        "Abominable Treefolk's power and toughness are each equal to the number of snow permanents you control.\n" +
        "When this creature enters, tap target creature an opponent controls. That creature doesn't untap during its controller's next untap step."

    keywords(Keyword.TRAMPLE)
    dynamicStats(DynamicAmounts.battlefield(Player.You, GameObjectFilter.Permanent.snow()).count())

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter.CreatureOpponentControls)
        effect = Effects.Tap(t) then
            Effects.GrantKeyword(AbilityFlag.DOESNT_UNTAP, t, Duration.UntilAfterAffectedControllersNextUntap())
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "194"
        artist = "Jonas De Ro"
        imageUri = "https://cards.scryfall.io/normal/front/1/e/1eddb834-ea01-44e2-afca-bd9a4ebbdb94.jpg?1783933086"
        ruling("2019-06-14", "As long as Abominable Treefolk is on the battlefield, its first ability will count itself, so it'll be at least 1/1.")
        ruling("2019-06-14", "The ability that defines Abominable Treefolk's power and toughness works in all zones, not just the battlefield.")
        ruling("2019-06-14", "Abominable Treefolk's last ability can target a creature that's already tapped. That creature won't untap during its controller's next untap step.")
    }
}
