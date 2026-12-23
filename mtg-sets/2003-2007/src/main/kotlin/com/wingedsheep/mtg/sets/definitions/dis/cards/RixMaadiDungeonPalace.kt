package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.references.Player

val RixMaadiDungeonPalace = card("Rix Maadi, Dungeon Palace") {
    colorIdentity = "BR"
    typeLine = "Land"
    oracleText = "{T}: Add {C}.\n" +
        "{1}{B}{R}, {T}: Each player discards a card. Activate only as a sorcery."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddColorlessMana(1)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}{B}{R}"), Costs.Tap)
        effect = Effects.ForEachPlayer(Player.Each, Effects.Discard(1))
        timing = TimingRule.SorcerySpeed
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "179"
        artist = "Martina Pilcerova"
        flavorText = "Even miles away, if you put your ear to the sewer vents, you can hear the screams and the tempestuous laughter."
        imageUri = "https://cards.scryfall.io/normal/front/c/0/c0f56ce7-1974-417e-a4cb-c9d9a9509039.jpg?1783943377"
        ruling("2006-05-01", "When the second ability resolves, first the active player chooses a card to discard, then the nonactive player chooses, then all chosen cards are discarded at the same time. No one sees what the other players are discarding before deciding which cards to discard.")
    }
}
