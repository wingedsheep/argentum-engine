package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

val EpistolaryLibrarian = card("Epistolary Librarian") {
    manaCost = "{2}{W}{U}"
    colorIdentity = "WU"
    typeLine = "Creature — Astartes Wizard"
    power = 3
    toughness = 4
    oracleText = "Veil of Time — Whenever this creature attacks, you may cast a spell with mana value X or less " +
        "from your hand without paying its mana cost, where X is the number of attacking creatures."

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.Pipeline {
            val hand = gather(CardSource.FromZone(Zone.HAND, Player.You, GameObjectFilter.Nonland))
            castOneForFree(
                hand, filter = GameObjectFilter.Any.manaValueAtMostDynamic(
                    DynamicAmounts.battlefield(Player.Each, GameObjectFilter.Creature.attacking()).count()
                )
            )
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "118"
        artist = "Games Workshop"
        flavorText = "\"Bolters? Chainswords? All fine weapons, however I wield a far more dangerous power.\""
        imageUri = "https://cards.scryfall.io/normal/front/c/1/c109ab72-2293-4c7e-bc68-62da268d2562.jpg?1783920853"
        ruling("2022-10-07", "In Two-Headed giant and other formats where multiple players can attack at the same time, Epistolary Librarian's triggered ability counts all attacking creatures, even those controlled by other players.")
    }
}
