package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.ManaExpiry

val QoNosQuartermaster = card("Qo'noS Quartermaster") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Klingon Warrior"
    power = 2
    toughness = 2
    oracleText = "Menace\n" +
        "Whenever this creature attacks, add one mana of any color. Until end of turn, you don't lose this " +
        "mana as steps and phases end."

    keywords(Keyword.MENACE)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.AddAnyColorMana(DynamicAmounts.fixed(1), expiry = ManaExpiry.END_OF_TURN)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "74"
        artist = "Lordigan"
        flavorText = "\"If you want a plan, call on a human. If you are ready to *act*, call on me.\""
        imageUri = "https://cards.scryfall.io/normal/front/b/a/ba1b5338-f73c-4f59-88bc-4f1ea6331171.jpg?1793197391"
        ruling("2026-10-07", "Qo'noS Quartermaster's triggered ability isn't a mana ability. It uses the stack and can be responded to.")
    }
}
