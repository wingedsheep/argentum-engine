package com.wingedsheep.mtg.sets.definitions.afc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player

val MinnWilyIllusionist = card("Minn, Wily Illusionist") {
    manaCost = "{1}{U}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Creature — Gnome Wizard"
    power = 1
    toughness = 3
    oracleText = "Whenever you draw your second card each turn, create a 1/1 blue Illusion creature token with " +
        "\"This token gets +1/+0 for each other Illusion you control.\"\n" +
        "Whenever an Illusion you control dies, you may put a permanent card with mana value less than or " +
        "equal to that creature's power from your hand onto the battlefield."

    triggeredAbility {
        trigger = Triggers.you.drawsNth(2)
        effect = Effects.CreateToken(
            power = 1, toughness = 1, colors = setOf(Color.BLUE), creatureTypes = setOf("Illusion"),
            staticAbilities = listOf(GrantDynamicStats(
                filter = GroupFilter.source(),
                powerBonus = DynamicAmounts.battlefield(Player.You, GameObjectFilter.Permanent.withSubtype("Illusion"), excludeSelf = true).count(),
                toughnessBonus = DynamicAmounts.fixed(0)
            )),
            imageUri = "https://cards.scryfall.io/normal/front/4/2/42a6bc0b-e76d-4c45-b39d-0186d9bc9c42.jpg?1783926352"
        )
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Permanent.withSubtype("Illusion").youControl()).dies()
        effect = Effects.Pipeline {
            val cards = gather(Zone.HAND, Player.You, GameObjectFilter.Permanent.manaValueAtMostDynamic(DynamicAmounts.triggeringPower()))
            val chosen = chooseUpTo(1, from = cards, prompt = "Put a permanent onto the battlefield")
            move(chosen, CardDestination.ToZone(Zone.BATTLEFIELD))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "16"
        artist = "Dmitry Burmak"
        imageUri = "https://cards.scryfall.io/normal/front/4/e/4eec1d87-1007-44a1-a45d-0623816de681.jpg?1783926254"
        ruling("2021-07-23", "Minn's last ability uses the Illusion's power the last time it existed on the battlefield to determine what cards you may put onto the battlefield.")
    }
}
