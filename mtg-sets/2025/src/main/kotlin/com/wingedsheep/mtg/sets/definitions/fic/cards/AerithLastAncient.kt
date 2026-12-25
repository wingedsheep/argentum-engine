package com.wingedsheep.mtg.sets.definitions.fic.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val AerithLastAncient = card("Aerith, Last Ancient") {
    manaCost = "{2}{G}{W}"
    colorIdentity = "WG"
    typeLine = "Legendary Creature — Human Cleric Druid"
    power = 3
    toughness = 5
    oracleText = "Lifelink\n" +
        "Raise — At the beginning of your end step, if you gained life this turn, return target creature " +
        "card from your graveyard to your hand. If you gained 7 or more life this turn, return that card " +
        "to the battlefield instead."

    keywords(Keyword.LIFELINK)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        interveningIf = Conditions.YouGainedLifeThisTurn
        val t = target(TargetFilter.CreatureInYourGraveyard)
        effect = Effects.If(Conditions.YouGainedLifeThisTurnAtLeast(7),
            Effects.Move(t, Zone.BATTLEFIELD, fromZone = Zone.GRAVEYARD),
            Effects.ReturnToHandFromGraveyard(t)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "76"
        artist = "Marta Nael"
        flavorText = "\"Right here, right now, I need to know I did everything I could.\""
        imageUri = "https://cards.scryfall.io/normal/front/d/0/d041a51c-9a28-4b32-9da3-0f06807959f1.jpg?1783906349"
        ruling("2025-06-06", "Aerith's last ability checks at the moment it would trigger to see if you gained life this turn. If you didn't, the ability won't trigger at all. Once your end step begins, it's too late to gain life in order to cause this ability to trigger. However, the last part of the ability will check how much life you've gained as the ability resolves, so if you've only gained 5 life this turn by the time the end step comes around, you could still gain 2 more life while this ability is on the stack in order to return the target creature card to the battlefield instead of your hand.")
    }
}
