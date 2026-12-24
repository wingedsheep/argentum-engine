package com.wingedsheep.mtg.sets.definitions.c14.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.ChooseCreatureTypeEffect
import com.wingedsheep.sdk.scripting.references.Player

val GraveSifter = card("Grave Sifter") {
    manaCost = "{5}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elemental Beast"
    power = 5
    toughness = 7
    oracleText = "When this creature enters, each player chooses a creature type and returns any number of cards of " +
        "that type from their graveyard to their hand."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            val (returning) = forEachPlayerCollecting(Player.ActivePlayerFirst) {
                run(ChooseCreatureTypeEffect)
                val graveyard = gather(CardSource.FromZone(Zone.GRAVEYARD, Player.You))
                val chosen = chooseAnyNumber(
                    from = graveyard,
                    matchChosenCreatureType = true,
                    prompt = "Return any number of cards of the chosen creature type to your hand",
                )
                listOf(chosen)
            }
            toHand(returning)
        }
        description = "When this creature enters, each player chooses a creature type and returns any number of cards of that type from their graveyard to their hand."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "44"
        artist = "Jesper Ejsing"
        flavorText = "It claws at the earth in a vain attempt to reclaim what it once was."
        imageUri = "https://cards.scryfall.io/normal/front/5/9/598fe7f1-bcc2-4909-9933-06bf02372adc.jpg?1783938865"
        ruling("2014-11-07", "The creature type each player chooses applies only to that player. For example, if another player chose Elf, you wouldn’t return Elf cards to your hand unless you also chose Elf (or if an Elf card in your graveyard also had the creature type you chose).")
    }
}
