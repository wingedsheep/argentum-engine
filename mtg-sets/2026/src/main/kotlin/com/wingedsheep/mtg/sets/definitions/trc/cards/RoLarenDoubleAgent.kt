package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val RoLarenDoubleAgent = card("Ro Laren, Double Agent") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Bajoran Rogue Officer"
    power = 3
    toughness = 2
    oracleText = "Seek out — Whenever you draw your second card each turn, Ro Laren deals 2 damage to each opponent.\n" +
        "{1}, {T}, Discard a card: Draw a card."

    triggeredAbility {
        trigger = Triggers.you.drawsNth(2)
        effect = Effects.DealDamage(2, EffectTarget.PlayerRef(Player.EachOpponent))
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.Tap, Costs.DiscardCard)
        effect = Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "75"
        artist = "David Auden Nash"
        flavorText = "Ten years in the Cardassian camps couldn't break Ro's spirit. She wouldn't stop fighting just because the Federation asked politely."
        imageUri = "https://cards.scryfall.io/normal/front/e/3/e3f8d2fa-397f-4a3f-b273-dcc322015743.jpg?1793111753"
        ruling("2026-10-07", "A permanent with a seek out ability doesn't need to have been under your control when the first card is drawn for its ability to trigger. As long as you control it when you draw your second card in a turn, that ability will trigger.")
    }
}
