package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.AdditionalManaOnSourceTap
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val WintersNight = card("Winter's Night") {
    manaCost = "{R}{G}{W}"
    colorIdentity = "WRG"
    typeLine = "World Enchantment"
    oracleText = "Whenever a player taps a snow land for mana, that player adds one mana of any type that land " +
        "produced. That land doesn't untap during its controller's next untap step."

    staticAbility {
        ability = AdditionalManaOnSourceTap(
            sourceFilter = GameObjectFilter.Land.snow(),
            rider = Effects.GrantKeyword(
                AbilityFlag.DOESNT_UNTAP,
                EffectTarget.TriggeringEntity,
                Duration.UntilAfterAffectedControllersNextUntap(),
            ),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "114"
        artist = "Rob Alexander"
        imageUri = "https://cards.scryfall.io/normal/front/7/f/7f020ebc-4950-4407-8cb8-7630cad226f6.jpg?1783947164"
        ruling("2008-10-01", "If a land affected by Winter's Night is untapped at the time its controller's next untap step begins, the \"doesn't untap\" effect doesn't do anything. It won't apply at some later time when that land is tapped.")
        ruling("2008-10-01", "Winter's Night doesn't track the lands' controllers. If an affected land changes controllers before its old controller's next untap step, Winter's Night will prevent it from being untapped during its new controller's next untap step.")
        ruling("2008-10-01", "This has the supertype world. When a world permanent enters, any world permanents that were already on the battlefield are put into their owners' graveyards. This is a state-based action called the \"world rule.\" The new world permanent stays on the battlefield. If two world permanents enter at the same time, they're both put into their owners' graveyards.")
    }
}
