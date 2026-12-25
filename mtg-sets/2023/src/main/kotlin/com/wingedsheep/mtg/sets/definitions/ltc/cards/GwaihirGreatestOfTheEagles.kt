package com.wingedsheep.mtg.sets.definitions.ltc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedTriggeredAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val GwaihirGreatestOfTheEagles = card("Gwaihir, Greatest of the Eagles") {
    manaCost = "{4}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Bird Noble"
    power = 5
    toughness = 5
    oracleText = "Flying\n" +
        "Whenever Gwaihir attacks, target attacking creature gains flying until end of turn.\n" +
        "At the beginning of each end step, if you gained 3 or more life this turn, create a 3/3 white " +
        "Bird creature token with flying and \"Whenever this token attacks, target attacking creature gains " +
        "flying until end of turn.\""

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        val t = target(TargetFilter.AttackingCreature)
        effect = Effects.GrantKeyword(Keyword.FLYING, t)
    }

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.END)
        interveningIf = Conditions.YouGainedLifeThisTurnAtLeast(3)
        effect = Effects.CreateToken(
            power = 3, toughness = 3, count = 1,
            creatureTypes = setOf("Bird"),
            colors = setOf(Color.WHITE),
            keywords = setOf(Keyword.FLYING),
            triggeredAbilities = listOf(grantedTriggeredAbility {
                trigger = Triggers.self.attacks()
                val t = target(TargetFilter.AttackingCreature)
                effect = Effects.GrantKeyword(Keyword.FLYING, t)
            }),
            imageUri = "https://cards.scryfall.io/normal/front/5/6/561341f5-3eb1-4f52-8dee-668a60e091be.jpg?1783916064"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "15"
        artist = "Jesper Ejsing"
        imageUri = "https://cards.scryfall.io/normal/front/9/c/9c17c3bb-aa20-43b0-8a28-b46a18b060ef.jpg?1783916034"
        ruling("2023-06-16", "Gwaihir, Greatest of the Eagles's ability looks at how much life you've gained in the turn, even if it wasn't on the battlefield when you gained life. It doesn't care if you also lost life, even if you lost more life than you gained.")
        ruling("2023-06-16", "You create just one Bird token, no matter how much life you've gained past 3 life.")
        ruling("2023-06-16", "If you haven't gained 3 or more life by the time an end step begins, Gwaihir, Greatest of the Eagles's ability won't trigger at all.")
    }
}
