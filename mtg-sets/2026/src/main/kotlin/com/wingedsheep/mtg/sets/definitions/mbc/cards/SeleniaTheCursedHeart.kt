package com.wingedsheep.mtg.sets.definitions.mbc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.ModifyLifeGain
import com.wingedsheep.sdk.scripting.references.Player

val SeleniaTheCursedHeart = card("Selenia, the Cursed Heart") {
    manaCost = "{4}{W}{B}"
    colorIdentity = "WB"
    typeLine = "Legendary Creature — Angel Warrior"
    power = 2
    toughness = 5
    oracleText = "Flying, lifelink\n" +
        "If you would gain life, you gain twice that much life instead.\n" +
        "When Selenia dies, create a legendary black Aura Curse enchantment token named Selenia's Curse " +
        "attached to target opponent. The token has enchant player and \"If enchanted player would lose " +
        "life, they lose twice that much life instead.\""

    keywords(Keyword.FLYING, Keyword.LIFELINK)

    replacementEffect(ModifyLifeGain(multiplier = 2, appliesTo = EventPattern.LifeGainEvent(player = Player.You)))

    triggeredAbility {
        trigger = Triggers.self.dies()
        val t = target(Targets.Opponent)
        effect = Effects.CreateAuraToken("Selenia's Curse", t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "50"
        artist = "Quinton Hoover"
        imageUri = "https://cards.scryfall.io/normal/front/2/7/2733a3cf-624a-430c-97c3-1c521c9a4d57.jpg?1792741761"
    }
}
