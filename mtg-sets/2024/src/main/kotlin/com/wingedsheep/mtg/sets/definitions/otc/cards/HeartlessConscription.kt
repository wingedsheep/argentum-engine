package com.wingedsheep.mtg.sets.definitions.otc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.MayPlayExpiry

val HeartlessConscription = card("Heartless Conscription") {
    manaCost = "{6}{B}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Exile all creatures. For each card exiled this way, you may play that card for as long as it " +
        "remains exiled, and mana of any type can be spent to cast that spell. Exile Heartless Conscription."

    spell {
        effect = Effects.Pipeline {
            val cards = moveTracked(gather(GameObjectFilter.Creature), CardDestination.ToZone(Zone.EXILE))
            run(Effects.GrantMayPlayFromExile(cards, MayPlayExpiry.Permanent, withAnyManaType = true))
        }
        selfExile()
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "21"
        artist = "Eli Minaya"
        flavorText = "\"History remembers the conquerors, not the bones they stand on.\"\n—Gonti"
        imageUri = "https://cards.scryfall.io/normal/front/5/2/52fc4862-b57b-42d7-be8b-d9915a0bb4fd.jpg?1783911966"
        ruling("2024-04-12", "If any of the cards are land cards (perhaps because they were lands that had become creatures), you can play them from exile, following the normal timing rules for playing lands.")
        ruling("2024-04-12", "You pay all costs and follow all normal timing rules for cards played from exile this way. For example, if the exiled card is a creature card without flash, you may cast it only during your main phase while the stack is empty.")
    }
}
