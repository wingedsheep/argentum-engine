package com.wingedsheep.mtg.sets.definitions.woc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithDynamicCounters
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.effects.CardSource

val KnickknackOuphe = card("Knickknack Ouphe") {
    manaCost = "{X}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Ouphe"
    power = 1
    toughness = 1
    oracleText = "This creature enters with X +1/+1 counters on it.\n" +
        "When this creature enters, reveal the top X cards of your library. You may put any number of Aura " +
        "cards with mana value X or less from among them onto the battlefield. Then put all cards revealed " +
        "this way that weren't put onto the battlefield on the bottom of your library in a random order."

    replacementEffect(EntersWithDynamicCounters(count = DynamicAmounts.castX()))

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            val revealed = gather(CardSource.TopOfLibrary(DynamicAmounts.castX()), revealed = true)
            val chosen = chooseAnyNumber(
                revealed,
                filter = GameObjectFilter.Enchantment.withSubtype("Aura").manaValueAtMostDynamic(DynamicAmounts.castX()),
                prompt = "Choose Auras to put onto the battlefield"
            )
            move(chosen, CardDestination.ToZone(Zone.BATTLEFIELD))
            toLibraryBottom(filter(revealed, GameObjectFilter.Any.currentlyIn(Zone.LIBRARY)), order = CardOrder.Random)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "18"
        artist = "Iris Compiet"
        imageUri = "https://cards.scryfall.io/normal/front/0/8/08fe7e9c-7c3b-435f-bc0d-e380e6b852c0.jpg?1783914984"
        ruling("2023-09-01", "An Aura put onto the battlefield this way doesn't target anything (so it could be attached to an opponent's permanent with hexproof, for example), but the Aura's enchant ability restricts what it can be attached to. If the Aura can't legally be attached to anything, you can't choose to put it onto the battlefield at all.")
    }
}
