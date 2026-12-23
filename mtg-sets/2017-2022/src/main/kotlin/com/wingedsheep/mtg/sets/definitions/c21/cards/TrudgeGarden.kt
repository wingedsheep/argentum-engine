package com.wingedsheep.mtg.sets.definitions.c21.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val TrudgeGarden = card("Trudge Garden") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "Whenever you gain life, you may pay {2}. If you do, create a 4/4 green Fungus Beast creature " +
        "token with trample."

    triggeredAbility {
        trigger = Triggers.you.gainsLife()
        effect = Effects.MayPay(
            Effects.PayMana("{2}"),
            Effects.CreateToken(
                power = 4,
                toughness = 4,
                colors = setOf(Color.GREEN),
                creatureTypes = setOf("Fungus", "Beast"),
                keywords = setOf(Keyword.TRAMPLE),
                imageUri = "https://cards.scryfall.io/normal/front/b/f/bfaa2850-3846-4c6a-8e08-937645db3752.jpg?1783927199",
            ),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "69"
        artist = "Adam Paquette"
        flavorText = "\"Sure, trudges smell like soggy death, but the mushrooms on their backs are the tastiest delicacy in Sedgemoor!\"\n—Gyome, Witherbloom chef"
        imageUri = "https://cards.scryfall.io/normal/front/f/0/f0c2aa0a-479a-4eb2-8656-d8aaa1c0d7f7.jpg?1783927585"
        ruling("2021-04-16", "An ability that triggers \"whenever you gain life\" triggers just once for each life-gaining event, no matter how much life you gain.")
        ruling("2021-04-16", "You may only pay {2} once for each life gain event.")
        ruling("2021-04-16", "Each creature with lifelink dealing combat damage causes a separate life-gaining event. For example, if two creatures you control with lifelink deal combat damage at the same time, a \"whenever you gain life\" ability will trigger twice. However, if a single creature you control with lifelink deals combat damage to multiple creatures, players, and/or planeswalkers at the same time (perhaps because it has trample or was blocked by more than one creature), the ability will trigger only once.")
        ruling("2021-04-16", "If you gain an amount of life \"for each\" of something, that life is gained as one event and the ability will trigger only once.")
    }
}
