package com.wingedsheep.mtg.sets.definitions.c18.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.CollectionSlot
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val VarinaLichQueen = card("Varina, Lich Queen") {
    manaCost = "{1}{W}{U}{B}"
    colorIdentity = "WUB"
    typeLine = "Legendary Creature — Zombie Wizard"
    power = 4
    toughness = 4
    oracleText = "Whenever you attack with one or more Zombies, draw that many cards, then discard that many cards. " +
        "You gain that much life.\n" +
        "{2}, Exile two cards from your graveyard: Create a tapped 2/2 black Zombie creature token."

    triggeredAbility {
        trigger = Triggers.you.attacks(with = GameObjectFilter.Creature.withSubtype("Zombie"))
        val count = DynamicAmounts.distinctEntitiesIn(CollectionSlot.TriggerCaptured)
        effect = Effects.DrawCards(count) then Effects.Discard(count) then Effects.GainLife(count)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.ExileFromGraveyard(2))
        effect = Effects.CreateToken(
            power = 2, toughness = 2,
            colors = setOf(Color.BLACK),
            creatureTypes = setOf("Zombie"),
            tapped = true,
            imageUri = "https://cards.scryfall.io/normal/front/f/a/faa2e829-fa71-426b-b71f-dfa021786531.jpg?1783934355",
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "48"
        artist = "Igor Kieryluk"
        imageUri = "https://cards.scryfall.io/normal/front/7/1/715af497-ea9d-440e-90eb-5da45a61c1ac.jpg?1783934327"
        ruling("2018-07-13", "The number of cards you discard and the amount of life you gain are both equal to the number of Zombies you attack with, even if you draw a different number of cards somehow.")
        ruling("2018-07-13", "Varina's first ability counts the number of Zombies you attacked with, even if some of those Zombies leave combat before the triggered ability resolves.")
    }
}
