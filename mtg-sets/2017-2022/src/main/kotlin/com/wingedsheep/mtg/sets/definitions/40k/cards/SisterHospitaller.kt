package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SisterHospitaller = card("Sister Hospitaller") {
    manaCost = "{4}{W}{B}"
    colorIdentity = "WB"
    typeLine = "Creature — Human Cleric"
    power = 3
    toughness = 2
    oracleText = "Medicus Ministorum — When this creature enters, return target creature card from your graveyard " +
        "to the battlefield. You gain life equal to its mana value."

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter.CreatureInYourGraveyard)
        effect = Effects.Move(t, Zone.BATTLEFIELD, fromZone = Zone.GRAVEYARD) then
            Effects.GainLife(DynamicAmounts.manaValueOf(t))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "141★"
        artist = "Games Workshop"
        flavorText = "\"Ours is to honour the martyr, tend the fallen, defend the innocent, and walk always in the light.\"\n—*The Hospitaller's Book of Hours*"
        imageUri = "https://cards.scryfall.io/normal/front/6/9/69ae36ca-683b-4557-9c2a-130db4150152.jpg?1783920834"
        ruling("2022-10-07", "Use the mana value of the card as it last existed in the graveyard to determine the amount of life you gain.")
    }
}
