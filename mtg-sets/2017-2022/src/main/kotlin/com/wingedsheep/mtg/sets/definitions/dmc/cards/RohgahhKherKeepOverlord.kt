package com.wingedsheep.mtg.sets.definitions.dmc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val RohgahhKherKeepOverlord = card("Rohgahh, Kher Keep Overlord") {
    manaCost = "{3}{B}{R}"
    colorIdentity = "BR"
    typeLine = "Legendary Creature — Kobold Warrior"
    power = 4
    toughness = 4
    oracleText = "Other Kobolds you control get +2/+2.\n" +
        "Whenever you cast a Kobold spell, you may pay {2}. If you do, create a 4/4 red Dragon creature " +
        "token with flying.\n" +
        "Whenever you cast a Dragon spell, create a 0/1 red Kobold creature token named Kobolds of Kher Keep."

    staticAbility {
        ability = ModifyStats(2, 2, GroupFilter(GameObjectFilter.Creature.youControl().withSubtype("Kobold"), excludeSelf = true))
    }

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Any.withSubtype("Kobold"))
        effect = Effects.MayPay(ManaCost.parse("{2}"), Effects.CreateToken(
            power = 4, toughness = 4, count = 1,
            creatureTypes = setOf("Dragon"),
            colors = setOf(Color.RED),
            keywords = setOf(Keyword.FLYING),
            imageUri = "https://cards.scryfall.io/normal/front/d/1/d1cae334-1e24-48a3-83a2-0a27bc9d3b29.jpg?1783921128"
        ))
    }

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Any.withSubtype("Dragon"))
        effect = Effects.CreateToken(
            power = 0, toughness = 1, count = 1,
            creatureTypes = setOf("Kobold"),
            colors = setOf(Color.RED),
            name = "Kobolds of Kher Keep",
            imageUri = "https://cards.scryfall.io/normal/front/7/4/74f7dd3d-dbb9-4cbd-8d06-381cb6a0de33.jpg?1783921127"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "41"
        artist = "Chris Seaman"
        imageUri = "https://cards.scryfall.io/normal/front/8/4/84e87400-cc3f-4476-b177-2c36a65f277b.jpg?1783921462"
        ruling("2022-09-09", "Each of Rohgahh, Kher Keep Overlord’s last two abilities goes on the stack above the spell that caused it to trigger and resolves first. It resolves even if that spell is countered or otherwise left the stack.")
    }
}
